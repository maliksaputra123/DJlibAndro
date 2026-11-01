param(
    [Parameter(Mandatory=$true)]
    [string]$Serial,
    [string]$OutputDir = "_uji_adb\penyempurnaan\2026-10-30\C1",
    [string]$Pkg = "com.djlibandro.debug"
)
$ErrorActionPreference = "Stop"
$adb = if ($env:ANDROID_HOME -and (Test-Path "$env:ANDROID_HOME\platform-tools\adb.exe")) {
    "$env:ANDROID_HOME\platform-tools\adb.exe"
} elseif ($env:LOCALAPPDATA -and (Test-Path "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe")) {
    "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
} elseif (Get-Command "adb" -ErrorAction SilentlyContinue) {
    (Get-Command "adb").Source
} else {
    "adb"
}

New-Item -ItemType Directory -Path $OutputDir -Force | Out-Null
$prefix = if ($Serial -like "*5554*") { "AVDJ7_" } elseif ($Serial -like "*5556*") { "AVD36_" } else { "PHY_" }

Write-Host "=== [TEST B2 WIZARD] Target Device: $Serial (Pkg: $Pkg) ===" -ForegroundColor Cyan

# 1. Ensure device is reachable
$state = & $adb -s $Serial get-state
if ($state -ne "device") {
    Write-Error "Device $Serial is not connected or in state '$state'"
}

# 2. Clear logcat and launch MainActivity
& $adb -s $Serial logcat -c
& $adb -s $Serial shell am start -n $Pkg/com.djlibandro.MainActivity
Start-Sleep -Seconds 2

# 3. Execute 30 rapid UI taps (simulating wizard progression / button interactions)
$stopwatch = [System.Diagnostics.Stopwatch]::StartNew()
$tapsExecuted = 0
for ($i = 1; $i -le 30; $i++) {
    # Tap within the bottom interactive modal zone (X: 360, Y: 1000 on standard 720x1280 screen)
    & $adb -s $Serial shell input tap 360 1000
    $tapsExecuted++
    Start-Sleep -Milliseconds 60
}
$stopwatch.Stop()
$avgDurationMs = [math]::Round($stopwatch.ElapsedMilliseconds / 30, 2)

# 4. Check for ANRs or crashes in logcat (filtering out beginning headers)
$crashLogs = & $adb -s $Serial logcat -d -s "AndroidRuntime:E" | Where-Object { $_ -match "FATAL EXCEPTION|AndroidRuntime" }
$anrLogs = & $adb -s $Serial logcat -d -s "ActivityManager:E" | Where-Object { $_ -match "ANR in" }

$hasCrash = ($crashLogs | Measure-Object).Count -gt 0
$hasAnr = ($anrLogs | Measure-Object).Count -gt 0

$status = if ($hasCrash -or $hasAnr) { "FAILED" } else { "PASSED" }

$reportContent = @"
==================================================
B2 WIZARD RAPID INTERACTION TEST REPORT
Target: $Serial ($prefix)
Timestamp: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")
Total Cycles: $tapsExecuted
Total Time: $($stopwatch.ElapsedMilliseconds) ms
Avg Interval: $avgDurationMs ms per tap
ANRs Detected: $(if ($hasAnr) { "YES" } else { "0" })
Crashes Detected: $(if ($hasCrash) { "YES" } else { "0" })
Status: $status
==================================================
"@

Set-Content -Path "$OutputDir\${prefix}wizard_b2.txt" -Value $reportContent
Write-Host $reportContent -ForegroundColor Green
