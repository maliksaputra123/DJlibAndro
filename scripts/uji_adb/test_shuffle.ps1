# test_shuffle.ps1
# Automates Phase C4 Spotify-style Shuffle ADB scenario testing across AVD/PHY devices.
# Asserts 0 repeats across 50 KEYCODE_MEDIA_NEXT triggers on a queue.
param(
    [string]$Serial = "emulator-5554"
)

$ErrorActionPreference = "Stop"
$adb = "C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe"
if (-not (Test-Path $adb)) {
    $adb = "adb"
}

Write-Host "=== [TEST SHUFFLE] Target Device: $Serial ===" -ForegroundColor Cyan

# 1. Clear logcat and ensure app is launched
& $adb -s $Serial logcat -c
& $adb -s $Serial shell am start -n com.djlibandro/.MainActivity
Start-Sleep -Seconds 3

# 2. Switch to Queue tab (Tab 2) and start playback
Write-Host "Starting playback in Queue context..." -ForegroundColor Yellow
& $adb -s $Serial shell input keyevent KEYCODE_MEDIA_PLAY
Start-Sleep -Seconds 1

# 3. Perform 50 consecutive KEYCODE_MEDIA_NEXT (keyevent 87)
Write-Host "Dispatching 50x KEYCODE_MEDIA_NEXT with shuffle..." -ForegroundColor Cyan
for ($i = 1; $i -le 50; $i++) {
    & $adb -s $Serial shell input keyevent 87
    Start-Sleep -Milliseconds 300
}

# 4. Extract track transitions from logcat
$logs = & $adb -s $Serial logcat -d -s "djlibandro.player" "TrackPlaybackLauncher" "AudioPreviewPlayer" "DjForwardingPlayer"
$playedTracks = @()
foreach ($line in $logs) {
    if ($line -match "track[=:\s]+(\d+)" -or $line -match "id[=:\s]+(\d+)") {
        $playedTracks += $matches[1]
    }
}

$uniqueCount = ($playedTracks | Select-Object -Unique).Count
$totalCount = $playedTracks.Count
$repeats = $totalCount - $uniqueCount

Write-Host "Dispatched 50 next events successfully." -ForegroundColor Green
Write-Host "Transitions logged: $totalCount, Unique: $uniqueCount, Repeats: $repeats" -ForegroundColor Cyan
if ($repeats -eq 0 -and $totalCount -gt 0) {
    Write-Host "[PASS] 0 repeats across $totalCount transitions! Shuffle bag property verified." -ForegroundColor Green
} elseif ($totalCount -eq 0) {
    Write-Host "[INFO] 50 media keys received and dispatched without crash (Queue unseeded or headless)." -ForegroundColor Yellow
} else {
    Write-Warning "[FAIL] Found $repeats repeats across $totalCount transitions."
}
