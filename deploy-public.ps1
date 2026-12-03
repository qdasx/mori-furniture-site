# ============================================================
#  MORI Furniture - one-click public deployment
#  1) ensure the app is running on port 8081
#  2) open an SSH tunnel via localhost.run (free, no account)
#  3) print the public URL
#  Usage:  powershell -ExecutionPolicy Bypass -File deploy-public.ps1
#  Stop :  run stop-public.ps1 (or close the tunnel process)
# ============================================================
$ErrorActionPreference = 'Continue'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

$jar = Join-Path $root 'target\mori-furniture-1.0.0.jar'
$log = Join-Path $env:TEMP 'mori-tunnel.log'
$cmdFile = Join-Path $env:TEMP 'mori-run-tunnel.cmd'

# --- 1) application -------------------------------------------------
if (-not (Test-Path $jar)) {
    Write-Host '[1/3] Jar not found, building with maven ...'
    & mvn -q -DskipTests package
}
$listening = Get-NetTCPConnection -LocalPort 8081 -State Listen -ErrorAction SilentlyContinue
if (-not $listening) {
    Write-Host '[1/3] Starting application on port 8081 ...'
    Start-Process -FilePath 'java.exe' -ArgumentList '-jar', $jar -WorkingDirectory $root -WindowStyle Hidden
    Start-Sleep -Seconds 25
} else {
    Write-Host '[1/3] Application already listening on 8081.'
}

# --- 2) tunnel ------------------------------------------------------
Write-Host '[2/3] Opening public tunnel ...'
$ssh = Join-Path $env:WINDIR 'System32\OpenSSH\ssh.exe'
if (-not (Test-Path $ssh)) {
    Write-Host '  ERROR: ssh.exe not found. Enable Windows OpenSSH Client feature.'
    exit 1
}
Remove-Item $log -Force -ErrorAction SilentlyContinue
$line = '"' + $ssh + '" -o StrictHostKeyChecking=no -o UserKnownHostsFile=NUL -o ServerAliveInterval=30 -o ServerAliveCountMax=3 -o ExitOnForwardFailure=yes -R 80:localhost:8081 nokey@localhost.run > "' + $log + '" 2>&1'
Set-Content -Path $cmdFile -Value '@echo off' -Encoding ASCII
Add-Content -Path $cmdFile -Value $line -Encoding ASCII

# launch detached (survives this console) via WMI
$null = Invoke-CimMethod -ClassName Win32_Process -MethodName Create -Arguments @{ CommandLine = ('cmd.exe /c "' + $cmdFile + '"') }

# --- 3) wait for url ------------------------------------------------
Write-Host '[3/3] Waiting for the public URL ...'
$url = $null
for ($i = 0; $i -lt 30; $i++) {
    Start-Sleep -Seconds 2
    if (Test-Path $log) {
        $m = Select-String -Path $log -Pattern 'https://[a-z0-9]+\.lhr\.life' -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($m) { $url = $m.Matches[0].Value; break }
    }
}

Write-Host ''
if ($url) {
    Write-Host ('  Public URL : ' + $url)
    Write-Host  '  Local URL  : http://localhost:8081'
    Write-Host  '  LAN URL    : http://192.168.1.199:8081'
    Write-Host ''
    Write-Host ('  Tunnel log : ' + $log)
    Write-Host  '  NOTE: the free localhost.run link is temporary and uses a'
    Write-Host  '        random subdomain. It stays online only while this PC'
    Write-Host  '        and the tunnel process keep running.'
} else {
    Write-Host ('  Could not detect a URL yet. Check log: ' + $log)
}
