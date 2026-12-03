# Stop the public tunnel (SSH process) and optionally the app.
$ErrorActionPreference = 'Continue'

Write-Host 'Stopping public tunnel (ssh) ...'
$n = 0
Get-Process ssh -ErrorAction SilentlyContinue | ForEach-Object { $_.Kill(); $n++ }
Write-Host ('  stopped ' + $n + ' ssh process(es).')

if ($args -contains '-App') {
    Write-Host 'Stopping application (java / port 8081) ...'
    $c = Get-NetTCPConnection -LocalPort 8081 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($c) { Stop-Process -Id $c.OwningProcess -Force -ErrorAction SilentlyContinue; Write-Host '  stopped.' }
    else { Write-Host '  nothing listening on 8081.' }
}
