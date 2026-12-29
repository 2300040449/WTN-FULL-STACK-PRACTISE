# HMS Safe Start Script — loads .env, checks MySQL/Kafka readiness, logs output per service, and tracks PIDs in .hms-pids.json
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$pidFile = Join-Path $root '.hms-pids.json'
$logDir = Join-Path $root 'logs'
$envFile = Join-Path $root '.env'

# 1. Load environment variables from .env (if present)
if (Test-Path $envFile) {
  Write-Host "Loading environment variables from .env..." -ForegroundColor Cyan
  Get-Content $envFile | ForEach-Object {
    $line = $_.Trim()
    if (-not $line -or $line.StartsWith('#')) { return }
    $parts = $line -split '=', 2
    if ($parts.Length -eq 2) {
      $key = $parts[0].Trim()
      $val = $parts[1].Trim()
      [Environment]::SetEnvironmentVariable($key, $val, 'Process')
    }
  }
} else {
  Write-Host "WARNING: $envFile not found. Copy .env.example to .env and set local DB_PASSWORD and JWT_SECRET." -ForegroundColor Yellow
}

if (-not $env:JWT_SECRET -or $env:JWT_SECRET -eq 'replace-with-local-256-bit-random-secret') {
  Write-Host "ERROR: JWT_SECRET is missing or still set to placeholder. Set a strong secret in $envFile before starting." -ForegroundColor Red
  exit 1
}

# 2. Ensure JAVA_HOME is configured
if (-not $env:JAVA_HOME) {
  $jdk = [Environment]::GetEnvironmentVariable('JAVA_HOME', 'User')
  if (-not $jdk) { $jdk = [Environment]::GetEnvironmentVariable('JAVA_HOME', 'Machine') }
  if ($jdk) {
    $env:JAVA_HOME = $jdk
    $env:Path = "$jdk\bin;$env:Path"
  }
}

# 3. Ensure log directory exists
if (-not (Test-Path $logDir)) {
  New-Item -ItemType Directory -Path $logDir -Force | Out-Null
}

function Wait-TcpPort([string]$Name, [string]$HostName, [int]$Port, [int]$TimeoutSeconds = 30) {
  $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
  while ((Get-Date) -lt $deadline) {
    try {
      $client = New-Object System.Net.Sockets.TcpClient
      $iar = $client.BeginConnect($HostName, $Port, $null, $null)
      if ($iar.AsyncWaitHandle.WaitOne(1000, $false) -and $client.Connected) {
        $client.Close()
        Write-Host "$Name is reachable on ${HostName}:${Port}." -ForegroundColor Green
        return $true
      }
      $client.Close()
    } catch { }
    Start-Sleep -Seconds 2
  }
  Write-Host "ERROR: $Name is NOT reachable on ${HostName}:${Port} after ${TimeoutSeconds}s." -ForegroundColor Red
  return $false
}

function Wait-Http([string]$Name, [string]$Url, [int]$TimeoutSeconds = 60) {
  $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
  while ((Get-Date) -lt $deadline) {
    try {
      $resp = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 3 -ErrorAction Stop
      if ($resp.StatusCode -ge 200 -and $resp.StatusCode -lt 500) {
        Write-Host "$Name responded HTTP $($resp.StatusCode) at $Url." -ForegroundColor Green
        return $true
      }
    } catch { }
    Start-Sleep -Seconds 2
  }
  Write-Host "WARNING: $Name did not respond at $Url within ${TimeoutSeconds}s. Check logs in $logDir." -ForegroundColor Yellow
  return $false
}

# 4. Verify infrastructure readiness (MySQL & Kafka)
$mysqlPort = if ($env:DB_PORT) { [int]$env:DB_PORT } else { 3306 }
$mysqlHost = if ($env:DB_HOST) { $env:DB_HOST } else { 'localhost' }
$mysqlOk = Wait-TcpPort 'MySQL' $mysqlHost $mysqlPort 10
$kafkaOk = Wait-TcpPort 'Kafka' 'localhost' 9092 10
if (-not $mysqlOk -or -not $kafkaOk) {
  Write-Host "Ensure Docker Desktop is running, then run: docker compose up -d" -ForegroundColor Yellow
  exit 1
}

$tracked = @()
function Start-HmsService([string]$Name, [string]$WorkDir, [string]$Command, [string]$ArgList) {
  $outLog = Join-Path $logDir "$Name.log"
  $errLog = Join-Path $logDir "$Name.err.log"
  Write-Host "Starting $Name (logs: logs\$Name.log)..." -ForegroundColor Cyan
  $proc = Start-Process -FilePath $Command `
    -ArgumentList $ArgList `
    -WorkingDirectory $WorkDir `
    -RedirectStandardOutput $outLog `
    -RedirectStandardError $errLog `
    -PassThru `
    -WindowStyle Minimized
  $script:tracked += @{ name = $Name; pid = $proc.Id }
}

$backend = Join-Path $root 'backend'
$mvnw = Join-Path $backend 'mvnw.cmd'

# 5. Start Eureka Server and wait for readiness
Start-HmsService 'eureka-server' $backend $mvnw '-pl eureka-server spring-boot:run'
Wait-Http 'Eureka Server' 'http://localhost:8761' 60 | Out-Null

# 6. Start domain microservices
foreach ($svc in @('auth-service','patient-service','doctor-service','appointment-service','billing-service','notification-service')) {
  Start-HmsService $svc $backend $mvnw "-pl $svc spring-boot:run"
  Start-Sleep -Seconds 2
}

# 7. Start API Gateway and React frontend
Start-HmsService 'api-gateway'    $backend $mvnw '-pl api-gateway spring-boot:run'
Start-HmsService 'react-frontend' (Join-Path $root 'frontend') 'npm.cmd' 'run dev'

$tracked | ConvertTo-Json | Set-Content -Path $pidFile -Encoding UTF8
Write-Host "Started $($tracked.Count) HMS processes. PIDs saved to $pidFile" -ForegroundColor Green
Write-Host "Logs directory: $logDir" -ForegroundColor Green
Write-Host "Frontend: http://localhost:5173 | Gateway: http://localhost:8080/api | Eureka: http://localhost:8761"
