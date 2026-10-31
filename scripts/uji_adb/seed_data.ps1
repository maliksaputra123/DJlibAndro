param(
    [Parameter(Mandatory=$true)]
    [string]$Serial,
    [int]$Count = 200,
    [switch]$Clear
)
$adb = "C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe"
$clearVal = if ($Clear) { "true" } else { "false" }
Write-Host "Seeding $Count tracks on device $Serial (clear=$clearVal)..."
& $adb -s $Serial shell am broadcast -a com.djlibandro.action.SEED_DATA -n com.djlibandro/.debug.SeedBroadcastReceiver --ei count $Count --ez clear $clearVal
