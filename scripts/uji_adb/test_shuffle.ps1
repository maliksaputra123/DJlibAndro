# test_shuffle.ps1
# Automates Phase C4 / Fix F5 Spotify-style Shuffle ADB scenario testing across AVD/PHY devices.
# Pre-seeds queue with >= 200 tracks, triggers shuffled playback, and asserts 50 distinct consecutive IDs.
param(
    [string]$Serial = "emulator-5554",
    [string]$Pkg = "com.djlibandro.debug",
    [string]$OutputDir = "_uji_adb\total_audit\2026-10-31\shuffle"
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

Write-Host "=== [TEST SHUFFLE F5] Target Device: $Serial (Pkg: $Pkg) ===" -ForegroundColor Cyan

# 1. Ensure device reachable
$state = & $adb -s $Serial get-state
if ($state -ne "device") {
    Write-Error "Device $Serial is not connected or in state '$state'"
    exit 1
}

function Get-NodeCenter {
    param(
        [string]$TargetText,
        [switch]$RequireClickableParent,
        [int]$MaxRetries = 5
    )
    for ($attempt = 1; $attempt -le $MaxRetries; $attempt++) {
        & $adb -s $Serial shell uiautomator dump /sdcard/window_dump.xml | Out-Null
        $dump = & $adb -s $Serial shell cat /sdcard/window_dump.xml
        try {
            [xml]$xml = $dump
            $xpath = "//node[@text='$TargetText' or @content-desc='$TargetText']"
            $nodes = $xml.SelectNodes($xpath)
            foreach ($node in $nodes) {
                if ($RequireClickableParent -and $node.ParentNode.clickable -ne "true") {
                    continue
                }
                if ($node.bounds -match '\[(\d+),(\d+)\]\[(\d+),(\d+)\]') {
                    $cx = [int](([int]$matches[1] + [int]$matches[3]) / 2)
                    $cy = [int](([int]$matches[2] + [int]$matches[4]) / 2)
                    return @{ X = $cx; Y = $cy; Found = $true; Bounds = $node.bounds }
                }
            }
        } catch {
            $regex = "<node\b[^>]*(?:text|content-desc)=`"$TargetText`"[^>]*bounds=`"\[(\d+),(\d+)\]\[(\d+),(\d+)\]`""
            if ($dump -match $regex) {
                $cx = [int](([int]$matches[1] + [int]$matches[3]) / 2)
                $cy = [int](([int]$matches[2] + [int]$matches[4]) / 2)
                return @{ X = $cx; Y = $cy; Found = $true; Bounds = $matches[0] }
            }
        }
        Start-Sleep -Seconds 1
    }
    return @{ X = 0; Y = 0; Found = $false }
}

# 2. Pre-seed 400 tracks (400 / 2 = 200 queue tracks)
Write-Host "Resetting app and seeding 200 Queue tracks via DatabaseSeeder..." -ForegroundColor Yellow
& $adb -s $Serial shell am force-stop $Pkg
Start-Sleep -Seconds 1
& $adb -s $Serial logcat -c
& $adb -s $Serial shell am broadcast -n $Pkg/com.djlibandro.debug.SeedBroadcastReceiver --ei count 400 --ez clear true | Out-Null

$seeded = $false
for ($s = 1; $s -le 10; $s++) {
    $seedLog = & $adb -s $Serial logcat -d -s "SeedBroadcastReceiver"
    if ($seedLog -match "Finished background seed job") {
        $seeded = $true
        break
    }
    Start-Sleep -Seconds 1
}
if (-not $seeded) {
    Write-Warning "Seed completion log not detected within 10s, proceeding..."
}

# 3. Clear logcat and launch MainActivity
& $adb -s $Serial logcat -c
& $adb -s $Serial shell am start -n $Pkg/com.djlibandro.MainActivity
Start-Sleep -Seconds 4

# Verify MainActivity process is running
$appPid = & $adb -s $Serial shell pidof $Pkg
if (-not $appPid) {
    Write-Host "Retrying MainActivity launch..." -ForegroundColor Yellow
    & $adb -s $Serial shell am start -n $Pkg/com.djlibandro.MainActivity
    Start-Sleep -Seconds 4
}

# 4. Navigate to Queue tab using dynamic uiautomator node lookup
Write-Host "Selecting Queue tab via dynamic node lookup..." -ForegroundColor Yellow
$queuePos = Get-NodeCenter -TargetText "Queue" -RequireClickableParent
if (-not $queuePos.Found) {
    Write-Error "[FAIL] Could not locate Queue tab node in window_dump.xml!"
    exit 1
}
Write-Host "Queue tab located at ($($queuePos.X), $($queuePos.Y)) Bounds: $($queuePos.Bounds)" -ForegroundColor Gray
& $adb -s $Serial shell input tap $queuePos.X $queuePos.Y
Start-Sleep -Seconds 2

# 5. Start shuffled playback by tapping Queue header Shuffle button
Write-Host "Triggering Shuffle playback via dynamic node lookup..." -ForegroundColor Cyan
$shufflePos = Get-NodeCenter -TargetText "Shuffle" -RequireClickableParent
if (-not $shufflePos.Found) {
    Write-Error "[FAIL] Could not locate Shuffle button node in window_dump.xml!"
    exit 1
}
Write-Host "Shuffle button located at ($($shufflePos.X), $($shufflePos.Y)) Bounds: $($shufflePos.Bounds)" -ForegroundColor Gray
& $adb -s $Serial shell input tap $shufflePos.X $shufflePos.Y
Start-Sleep -Seconds 2

# 6. Dispatch 50 consecutive KEYCODE_MEDIA_NEXT (keyevent 87)
Write-Host "Dispatching 50x KEYCODE_MEDIA_NEXT..." -ForegroundColor Cyan
for ($i = 1; $i -le 50; $i++) {
    & $adb -s $Serial shell input keyevent 87
    Start-Sleep -Milliseconds 400
}

# 7. Extract track transitions from logcat
$logs = & $adb -s $Serial logcat -d -s "TrackPlaybackLauncher"
$playedTracks = @()
foreach ($line in $logs) {
    if ($line -match "play track id=(\d+)") {
        $playedTracks += $matches[1]
    }
}

$totalCount = $playedTracks.Count
$uniqueCount = ($playedTracks | Select-Object -Unique).Count
$repeats = $totalCount - $uniqueCount

# 8. Save played track IDs evidence file
$evidencePath = Join-Path $OutputDir "${prefix}ids_played.txt"
$report = @"
==================================================
SHUFFLE F5 50-TRANSITION VERIFICATION REPORT
Target: $Serial ($prefix)
Timestamp: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")
Total Transitions Logged: $totalCount
Unique Tracks Played: $uniqueCount
Repeat Count: $repeats
Distinct Consecutive Ratio: $(if ($totalCount -gt 0) { [math]::Round(($uniqueCount / $totalCount) * 100, 2) } else { 0 }) %
IDs Played Sequence:
$($playedTracks -join ", ")
==================================================
"@
Set-Content -Path $evidencePath -Value $report
Write-Host "Evidence saved to: $evidencePath" -ForegroundColor Gray

# 9. Enforce failure exit codes
if ($totalCount -lt 50) {
    Write-Error "[FAIL] F5 Shuffle verification FAILED: Only $totalCount transitions logged (< 50 required)!"
    exit 1
}

if ($uniqueCount -lt 50) {
    Write-Error "[FAIL] F5 Shuffle verification FAILED: Only $uniqueCount unique tracks played (< 50 required)!"
    exit 1
}

if ($repeats -gt 0) {
    Write-Error "[FAIL] F5 Shuffle verification FAILED: Found $repeats repeats across $totalCount transitions!"
    exit 1
}

Write-Host "[PASS] SUCCESS: $uniqueCount distinct consecutive IDs played with 0 repeats across $totalCount transitions! Shuffle bag property fully verified." -ForegroundColor Green
exit 0
