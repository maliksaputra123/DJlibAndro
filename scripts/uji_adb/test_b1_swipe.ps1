param(
    [Parameter(Mandatory=$true)]
    [string]$Serial,
    [string]$OutputDir = "_uji_adb\penyempurnaan\2026-10-30\C1"
)
$adb = "C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe"
New-Item -ItemType Directory -Path $OutputDir -Force | Out-Null
& $adb -s $Serial shell am start -n com.djlibandro/.MainActivity
Start-Sleep -Seconds 2
& $adb -s $Serial shell dumpsys gfxinfo com.djlibandro reset | Out-Null
for ($i = 1; $i -le 20; $i++) {
    & $adb -s $Serial shell input swipe 900 800 200 800 150
    Start-Sleep -Milliseconds 150
}
$gfx = & $adb -s $Serial shell dumpsys gfxinfo com.djlibandro
$prefix = if ($Serial -like "*5554*") { "AVDJ7_" } elseif ($Serial -like "*5556*") { "AVD36_" } else { "PHY_" }
$gfx | Set-Content "$OutputDir\${prefix}gfxinfo_b1.txt"
Write-Host "B1 swipe test completed for $Serial. Gfxinfo saved to $OutputDir\${prefix}gfxinfo_b1.txt"
