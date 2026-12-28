<#
.SYNOPSIS
    Read-only Windows development environment audit script for WTN-Fullstack-Practise.
.DESCRIPTION
    Inspects OS, hardware, disk space, environment variables, and installed full-stack tools
    without modifying the system.
#>

Set-StrictMode -Version Latest
$ErrorActionPreference = 'SilentlyContinue'

function Write-Section([string]$Title) {
    Write-Host ""
    Write-Host "=== $Title ===" -ForegroundColor Cyan
}

function Test-CommandVersion([string]$Label, [string]$Command, [string]$VersionArgs) {
    $cmdInfo = Get-Command $Command -ErrorAction SilentlyContinue
    if ($null -eq $cmdInfo) {
        Write-Host ("{0,-18}: MISSING (not on PATH)" -f $Label) -ForegroundColor Yellow
        return
    }
    $output = cmd /c "$Command $VersionArgs 2>&1" | Select-Object -First 1
    if ($output) {
        Write-Host ("{0,-18}: FOUND -> {1} ({2})" -f $Label, $output.Trim(), $cmdInfo.Source) -ForegroundColor Green
    } else {
        Write-Host ("{0,-18}: FOUND -> {1}" -f $Label, $cmdInfo.Source) -ForegroundColor Green
    }
}

Write-Section "OS AND HARDWARE"
$os = Get-CimInstance Win32_OperatingSystem
$cs = Get-CimInstance Win32_ComputerSystem
$cpu = Get-CimInstance Win32_Processor | Select-Object -First 1
if ($os) {
    Write-Host "OS                : $($os.Caption) ($($os.OSArchitecture), Build $($os.BuildNumber))"
}
if ($cpu) {
    Write-Host "CPU               : $($cpu.Name) ($($cpu.NumberOfCores) cores / $($cpu.NumberOfLogicalProcessors) logical)"
}
if ($cs) {
    Write-Host "RAM               : $([math]::Round($cs.TotalPhysicalMemory / 1GB, 2)) GB"
    Write-Host "HypervisorPresent : $($cs.HypervisorPresent)"
}

Write-Section "DISK SPACE"
Get-PSDrive -PSProvider FileSystem | ForEach-Object {
    $used = [math]::Round($_.Used / 1GB, 2)
    $free = [math]::Round($_.Free / 1GB, 2)
    $total = [math]::Round(($_.Used + $_.Free) / 1GB, 2)
    Write-Host ("Drive {0}:          : {1} GB free / {2} GB total ({3} GB used)" -f $_.Name, $free, $total, $used)
}

Write-Section "ENVIRONMENT VARIABLES"
$userJavaHome = [Environment]::GetEnvironmentVariable('JAVA_HOME', 'User')
$machineJavaHome = [Environment]::GetEnvironmentVariable('JAVA_HOME', 'Machine')
Write-Host "JAVA_HOME (proc)  : $(if ($env:JAVA_HOME) { $env:JAVA_HOME } else { 'NOT SET' })"
Write-Host "JAVA_HOME (user)  : $(if ($userJavaHome) { $userJavaHome } else { 'NOT SET' })"
Write-Host "JAVA_HOME (mach)  : $(if ($machineJavaHome) { $machineJavaHome } else { 'NOT SET' })"
Write-Host "PS ExecPolicy     : $(Get-ExecutionPolicy -Scope CurrentUser)"

Write-Section "CORE TOOLS"
Test-CommandVersion "Java" "java" "-version"
Test-CommandVersion "javac" "javac" "-version"
Test-CommandVersion "Git" "git" "--version"
Test-CommandVersion "Maven (global)" "mvn" "-version"
Test-CommandVersion "Node.js" "node" "-v"
Test-CommandVersion "npm" "npm.cmd" "-v"
Test-CommandVersion "Python" "python" "--version"
Test-CommandVersion "pip" "pip" "--version"
Test-CommandVersion "winget" "winget" "--version"

Write-Section "DATABASES AND CONTAINERS"
Test-CommandVersion "MySQL CLI" "mysql" "--version"
Test-CommandVersion "PostgreSQL CLI" "psql" "--version"
Test-CommandVersion "MongoDB Server" "mongod" "--version"
Test-CommandVersion "Docker" "docker" "--version"

Write-Section "DESKTOP APPS AND SERVICES"
$mysqlCliInstalled = (Test-Path 'C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe') -or ($null -ne (Get-Command mysql -ErrorAction SilentlyContinue))
$workbenchInstalled = (Test-Path 'C:\Program Files\MySQL\MySQL Workbench*') -or (Test-Path "$env:LOCALAPPDATA\Programs\MySQL")
$checks = @(
    @{ Name = 'MySQL Server 8.4'; Found = (Test-Path 'C:\Program Files\MySQL\MySQL Server 8.4') },
    @{ Name = 'MySQL CLI binary'; Found = $mysqlCliInstalled },
    @{ Name = 'MySQL Workbench';  Found = $workbenchInstalled },
    @{ Name = 'Postman';          Found = (Test-Path "$env:LOCALAPPDATA\Postman\Postman.exe") },
    @{ Name = 'SQL Server';       Found = (Test-Path 'C:\Program Files\Microsoft SQL Server') }
)
foreach ($item in $checks) {
    $status = if ($item.Found) { "FOUND" } else { "NOT FOUND" }
    $color = if ($item.Found) { "Green" } else { "Yellow" }
    Write-Host ("{0,-18}: {1}" -f $item.Name, $status) -ForegroundColor $color
}

$services = Get-Service | Where-Object { $_.Name -match 'mysql|postgres|mongo|docker|mssql|wsl' }
if ($services) {
    Write-Host ""
    $services | Select-Object Name, Status, StartType | Format-Table -AutoSize
}

Write-Section "GIT IDENTITY"
$gitName = git config --global user.name
$gitEmail = git config --global user.email
Write-Host "user.name         : $(if ($gitName) { $gitName } else { 'NOT SET' })"
Write-Host "user.email        : $(if ($gitEmail) { $gitEmail } else { 'NOT SET' })"
Write-Host ""
Write-Host "Audit complete. No system changes were made." -ForegroundColor Cyan

