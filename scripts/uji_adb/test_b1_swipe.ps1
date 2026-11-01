param(
    [Parameter(Mandatory=$true)]
    [string]$Serial,
    [string]$OutputDir = "_uji_adb\penyempurnaan\2026-10-30\C1",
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
New-Item -ItemType Directory -Path $OutputDir -Force | Out-Null
& $adb -s $Serial shell am start -n $Pkg/com.djlibandro.MainActivity
Start-Sleep -Seconds 2
& $adb -s $Serial shell dumpsys gfxinfo $Pkg reset | Out-Null
for ($i = 1; $i -le 20; $i++) {
    & $adb -s $Serial shell input swipe 900 800 200 800 150
    Start-Sleep -Milliseconds 150
}
$gfx = & $adb -s $Serial shell dumpsys gfxinfo $Pkg
$prefix = if ($Serial -like "*5554*") { "AVDJ7_" } elseif ($Serial -like "*5556*") { "AVD36_" } else { "PHY_" }
$gfx | Set-Content "$OutputDir\${prefix}gfxinfo_b1.txt"
Write-Host "B1 swipe test completed for $Serial (Pkg: $Pkg). Gfxinfo saved to $OutputDir\${prefix}gfxinfo_b1.txt"
