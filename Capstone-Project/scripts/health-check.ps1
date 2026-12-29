# HMS Health Check Script (read-only)
# Returns exit code 1 if any checked service is DOWN.
$ports = @(
  @{ Name = 'Eureka Server';        Port = 8761 },
  @{ Name = 'API Gateway';          Port = 8080 },
  @{ Name = 'Patient Service';      Port = 8081 },
  @{ Name = 'Doctor Service';       Port = 8082 },
  @{ Name = 'Appointment Service';  Port = 8083 },
  @{ Name = 'Auth Service';         Port = 8084 },
  @{ Name = 'Billing Service';      Port = 8085 },
  @{ Name = 'Notification Service'; Port = 8086 },
  @{ Name = 'MySQL';                Port = 3306 },
  @{ Name = 'Kafka';                Port = 9092 },
  @{ Name = 'React Frontend';       Port = 5173 }
)

$downCount = 0
foreach ($svc in $ports) {
  $open = Get-NetTCPConnection -LocalPort $svc.Port -State Listen -ErrorAction SilentlyContinue
  $status = if ($open) { 'UP' } else { 'DOWN'; $downCount++ }
  $color = if ($open) { 'Green' } else { 'Yellow' }
  Write-Host ("{0,-22} (:{1}) : {2}" -f $svc.Name, $svc.Port, $status) -ForegroundColor $color
}

if ($downCount -gt 0) {
  Write-Host "`n$downCount service(s) are currently DOWN." -ForegroundColor Red
  exit 1
}
Write-Host "`nAll HMS services are UP." -ForegroundColor Green
exit 0
