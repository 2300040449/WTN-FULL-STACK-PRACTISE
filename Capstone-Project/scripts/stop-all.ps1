# HMS Safe Stop Script — stops only processes recorded in .hms-pids.json
$pidFile = Join-Path (Split-Path -Parent $PSScriptRoot) '.hms-pids.json'
if (-not (Test-Path $pidFile)) {
  Write-Host "No .hms-pids.json found — nothing to stop." -ForegroundColor Yellow
  exit 0
}
$pids = Get-Content $pidFile -Raw | ConvertFrom-Json
foreach ($entry in $pids) {
  $p = Get-Process -Id $entry.pid -ErrorAction SilentlyContinue
  if ($p) {
    Stop-Process -Id $entry.pid -Force -ErrorAction SilentlyContinue
    Write-Host "Stopped $($entry.name) (PID $($entry.pid))" -ForegroundColor Green
  }
}
Remove-Item $pidFile -Force -ErrorAction SilentlyContinue
