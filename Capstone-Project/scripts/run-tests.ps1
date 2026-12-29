# HMS Test Runner — executes backend Maven tests and frontend Vitest + Vite build
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot

Write-Host "=== 1. BACKEND MAVEN REACTOR TESTS ===" -ForegroundColor Cyan
$jdk = [Environment]::GetEnvironmentVariable('JAVA_HOME', 'User')
if ($jdk) {
  $env:JAVA_HOME = $jdk
  $env:Path = "$jdk\bin;$env:Path"
}
Push-Location (Join-Path $root 'backend')
.\mvnw.cmd test
$beExit = $LASTEXITCODE
Pop-Location
if ($beExit -ne 0) { exit $beExit }

Write-Host "`n=== 2. FRONTEND VITEST TESTS ===" -ForegroundColor Cyan
Push-Location (Join-Path $root 'frontend')
npm.cmd test
$feTestExit = $LASTEXITCODE
if ($feTestExit -ne 0) { Pop-Location; exit $feTestExit }

Write-Host "`n=== 3. FRONTEND PRODUCTION BUILD ===" -ForegroundColor Cyan
npm.cmd run build
$feBuildExit = $LASTEXITCODE
Pop-Location
exit $feBuildExit
