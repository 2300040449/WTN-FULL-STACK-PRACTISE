# HMS Read-Only Setup Verification Script
Write-Host "=== HMS PREREQUISITE CHECK ===" -ForegroundColor Cyan
foreach ($cmd in @('java','javac','node','npm.cmd','git','docker')) {
  $found = Get-Command $cmd -ErrorAction SilentlyContinue
  if ($found) {
    Write-Host ("{0,-12}: FOUND -> {1}" -f $cmd, $found.Source) -ForegroundColor Green
  } else {
    Write-Host ("{0,-12}: MISSING" -f $cmd) -ForegroundColor Yellow
  }
}

$envFile = Join-Path (Split-Path -Parent $PSScriptRoot) '.env'
if (Test-Path $envFile) {
  Write-Host ".env file   : PRESENT" -ForegroundColor Green
} else {
  Write-Host ".env file   : MISSING (copy .env.example to .env and fill local values)" -ForegroundColor Yellow
}
