param(
    [Parameter(Mandatory=$true)]
    [string]$Serial,
    [string]$Pkg = "com.djlibandro.debug"
)
$adb = if ($env:ANDROID_HOME -and (Test-Path "$env:ANDROID_HOME\platform-tools\adb.exe")) {
    "$env:ANDROID_HOME\platform-tools\adb.exe"
} elseif ($env:LOCALAPPDATA -and (Test-Path "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe")) {
    "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
} elseif (Get-Command "adb" -ErrorAction SilentlyContinue) {
    (Get-Command "adb").Source
} else {
    "adb"
}
Write-Host "Running smoke test on $Serial (Pkg: $Pkg)..."
& $adb -s $Serial shell am start -n $Pkg/com.djlibandro.MainActivity
Start-Sleep -Seconds 2
& $adb -s $Serial shell dumpsys package $Pkg | Select-String "versionCode|versionName"
& $adb -s $Serial shell dumpsys meminfo $Pkg | Select-String "TOTAL"
