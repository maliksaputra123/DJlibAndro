param(
    [Parameter(Mandatory=$true)]
    [string]$Serial,
    [int]$Count = 200,
    [switch]$Clear,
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
$clearVal = if ($Clear) { "true" } else { "false" }
Write-Host "Seeding $Count tracks on device $Serial (clear=$clearVal, Pkg=$Pkg)..."
& $adb -s $Serial shell am broadcast -a com.djlibandro.action.SEED_DATA -n $Pkg/com.djlibandro.debug.SeedBroadcastReceiver --ei count $Count --ez clear $clearVal
