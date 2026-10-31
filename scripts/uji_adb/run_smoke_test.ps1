param(
    [Parameter(Mandatory=$true)]
    [string]$Serial
)
$adb = "C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe"
Write-Host "Running smoke test on $Serial..."
& $adb -s $Serial shell am start -n com.djlibandro/.MainActivity
Start-Sleep -Seconds 2
& $adb -s $Serial shell dumpsys package com.djlibandro | Select-String "versionCode|versionName"
& $adb -s $Serial shell dumpsys meminfo com.djlibandro | Select-String "TOTAL"
