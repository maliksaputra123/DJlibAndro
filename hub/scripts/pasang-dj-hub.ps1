<#
.SYNOPSIS
  Pemasang satu klik layanan DJ Hub di PC (gelombang 2).

.DESCRIPTION
  Membuat ulang skrip start tersembunyi (VBS) dan shortcut Startup dari lokasi NYATA di PC ini,
  bukan path yang tertulis mati. Aman diulang (idempoten). Default: dry-run (hanya menampilkan rencana).

  Yang diatur:
    - Hub Watcher  : %LOCALAPPDATA%\djhub\start-hub-watcher-hidden.vbs + Startup\DJHub-Watcher.lnk
    - Ikon tray    : %LOCALAPPDATA%\djhub\start-hub-tray-hidden.vbs    + Startup\DJHub-Tray.lnk
    - Syncthing    : Startup\DJHub-Syncthing.lnk (bila skrip start-nya sudah ada)
    - slskd        : Startup\DJHub-Slskd.lnk     (bila skrip start-nya sudah ada)
    - Shortcut Desktop "DJ Crate" (bila DJCrate.exe ditemukan)

  Tidak pernah: menyentuh lagu, menulis ke library, menulis kunci API/password, mengunduh program.
  File VBS lama yang isinya berbeda disimpan sebagai .bak sebelum diganti.

.PARAMETER Apply
  Tulis perubahan. Tanpa ini hanya dry-run.

.PARAMETER Root
  Akar library (folder yang berisi .djlib\library.json). Default: cari otomatis.

.PARAMETER NoTray
  Jangan pasang ikon tray.

.EXAMPLE
  powershell -ExecutionPolicy Bypass -File hub\scripts\pasang-dj-hub.ps1
  powershell -ExecutionPolicy Bypass -File hub\scripts\pasang-dj-hub.ps1 -Apply
#>
param(
    [switch]$Apply,
    [string]$Root,
    [switch]$NoTray
)
$ErrorActionPreference = 'Stop'

$hubDir   = Split-Path -Parent $PSScriptRoot
$repoDir  = Split-Path -Parent $hubDir
$state    = Join-Path $env:LOCALAPPDATA 'djhub'
$startup  = [Environment]::GetFolderPath('Startup')
$desktop  = [Environment]::GetFolderPath('Desktop')
$mode     = if ($Apply) { 'APPLY' } else { 'DRY-RUN' }
$problems = @()

function Say($tag, $msg) { Write-Host ("[{0}] {1}" -f $tag, $msg) }

Write-Host "Pemasang DJ Hub ($mode)" -ForegroundColor Cyan
Say 'info' "Folder hub : $hubDir"

# ---------------------------------------------------------------- Python
$python = $null
foreach ($name in 'python', 'py') {
    $cmd = Get-Command $name -ErrorAction SilentlyContinue
    if ($cmd) { $python = $cmd.Source; break }
}
$pythonw = $null
$cmdw = Get-Command pythonw -ErrorAction SilentlyContinue
if ($cmdw) { $pythonw = $cmdw.Source }
if (-not $python) {
    $problems += 'Python tidak ditemukan. Pasang Python 3.12+ dari python.org lalu ulangi.'
} else {
    Say 'ok' "Python     : $python"
    $ver = & $python -c "import sys;print('%d.%d'%sys.version_info[:2])"
    if ([version]$ver -lt [version]'3.10') { $problems += "Python $ver terlalu lama (butuh 3.10+)." }
    $hubOk = & $python -c "import sys;sys.path.insert(0,r'$hubDir');import libcore_py;print(libcore_py.VERSION)" 2>$null
    if ($LASTEXITCODE -eq 0) { Say 'ok' "libcore_py : $hubOk" } else { $problems += 'libcore_py tidak bisa dimuat dari folder hub.' }
    if (-not $NoTray) {
        & $python -c "import pystray, PIL" 2>$null
        if ($LASTEXITCODE -ne 0) {
            $problems += "Ikon tray butuh paket pystray dan Pillow: jalankan  $python -m pip install --user pystray Pillow"
        } else { Say 'ok' 'pystray + Pillow terpasang' }
    }
}

# ---------------------------------------------------------------- Library
if (-not $Root) {
    foreach ($cand in @($env:DJLIB_ROOT, 'E:\MAIN\LIBRARY DJ') + (Get-PSDrive -PSProvider FileSystem | ForEach-Object { Join-Path $_.Root 'MAIN\LIBRARY DJ' })) {
        if ($cand -and (Test-Path -LiteralPath (Join-Path $cand '.djlib\library.json'))) { $Root = $cand; break }
    }
}
if ($Root -and (Test-Path -LiteralPath (Join-Path $Root '.djlib\library.json'))) {
    Say 'ok' "Library    : $Root"
} else {
    $problems += 'Library (folder dengan .djlib\library.json) tidak ditemukan. Colok drive library lalu ulangi, atau beri -Root.'
    $Root = $null
}

# ---------------------------------------------------------------- Rencana file
function VbsWatcher($py, $hub, $lib) {
@"
' Dibuat oleh pasang-dj-hub.ps1. Menyalakan Hub Watcher tersembunyi, tidak pernah dua kali.
Set WshShell = CreateObject("WScript.Shell")
Set objWMIService = GetObject("winmgmts:\\.\root\cimv2")
Set colProcs = objWMIService.ExecQuery("Select * from Win32_Process Where Name = 'python.exe' And CommandLine Like '%libcore_py.cli%watch%'")
If colProcs.Count = 0 Then
    WshShell.CurrentDirectory = "$hub"
    WshShell.Run Chr(34) & "$py" & Chr(34) & " -m libcore_py.cli --root " & Chr(34) & "$lib" & Chr(34) & " watch --apply --interval 10 --cycles 0", 0, False
End If
"@
}
function VbsTray($pyw, $hub) {
@"
' Dibuat oleh pasang-dj-hub.ps1. Ikon tray DJ Hub (satu saja; tray sendiri menolak jalan dua kali).
Set WshShell = CreateObject("WScript.Shell")
WshShell.CurrentDirectory = "$hub"
WshShell.Run Chr(34) & "$pyw" & Chr(34) & " -m libcore_py.tray", 0, False
"@
}

$writes = @()
if ($python -and $Root) {
    $writes += [pscustomobject]@{ Path = (Join-Path $state 'start-hub-watcher-hidden.vbs'); Text = (VbsWatcher $python $hubDir $Root) }
}
if (-not $NoTray -and $pythonw) {
    $writes += [pscustomobject]@{ Path = (Join-Path $state 'start-hub-tray-hidden.vbs'); Text = (VbsTray $pythonw $hubDir) }
}

$links = @()
$wscript = Join-Path $env:WINDIR 'System32\wscript.exe'
$svcScripts = [ordered]@{
    'DJHub-Watcher'   = (Join-Path $state 'start-hub-watcher-hidden.vbs')
    'DJHub-Tray'      = (Join-Path $state 'start-hub-tray-hidden.vbs')
    'DJHub-Syncthing' = (Join-Path $state 'syncthing\start-syncthing-hidden.vbs')
    'DJHub-Slskd'     = (Join-Path $state 'slskd\start-slskd-hidden.vbs')
}
foreach ($k in $svcScripts.Keys) {
    if ($k -eq 'DJHub-Tray' -and $NoTray) { continue }
    $vbs = $svcScripts[$k]
    $planned = $writes | Where-Object { $_.Path -eq $vbs }
    if (-not (Test-Path -LiteralPath $vbs) -and -not $planned) {
        if ($k -in 'DJHub-Syncthing', 'DJHub-Slskd') { $problems += "$k belum terpasang (skrip $vbs tidak ada). Lihat PANDUAN-MULAI-DARI-NOL.md." }
        continue
    }
    $links += [pscustomobject]@{ Lnk = (Join-Path $startup "$k.lnk"); Target = $wscript; Args = "//B `"$vbs`""; Dir = (Split-Path -Parent $vbs); Desc = $k }
}

$crateExe = $null
foreach ($c in @((Join-Path $state 'DJCrate\DJCrate.exe'), (Join-Path $repoDir 'desktop\dist\DJCrate\DJCrate.exe'))) {
    if (Test-Path -LiteralPath $c) { $crateExe = $c; break }
}
if ($crateExe) {
    $links += [pscustomobject]@{ Lnk = (Join-Path $desktop 'DJ Crate.lnk'); Target = $crateExe; Args = ''; Dir = (Split-Path -Parent $crateExe); Desc = 'DJ Crate' }
} else {
    Say 'info' 'DJCrate.exe belum dibangun: shortcut Desktop dilewati (jalankan desktop\build.ps1).'
}

# ---------------------------------------------------------------- Eksekusi
foreach ($w in $writes) {
    $old = if (Test-Path -LiteralPath $w.Path) { Get-Content -LiteralPath $w.Path -Raw } else { $null }
    if ($old -and ($old.Trim() -eq $w.Text.Trim())) { Say 'sama' $w.Path; continue }
    Say ($(if ($old) { 'ganti' } else { 'buat' })) $w.Path
    if ($Apply) {
        New-Item -ItemType Directory -Force (Split-Path -Parent $w.Path) | Out-Null
        if ($old) { Copy-Item -LiteralPath $w.Path -Destination ($w.Path + '.bak') -Force }
        [IO.File]::WriteAllText($w.Path, $w.Text, (New-Object Text.UTF8Encoding($false)))
    }
}

$shell = New-Object -ComObject WScript.Shell
foreach ($l in $links) {
    $same = $false
    if (Test-Path -LiteralPath $l.Lnk) {
        $cur = $shell.CreateShortcut($l.Lnk)
        $same = ($cur.TargetPath -eq $l.Target -and $cur.Arguments -eq $l.Args)
    }
    if ($same) { Say 'sama' $l.Lnk; continue }
    Say 'shortcut' "$($l.Lnk) -> $($l.Target) $($l.Args)"
    if ($Apply) {
        $s = $shell.CreateShortcut($l.Lnk)
        $s.TargetPath = $l.Target
        $s.Arguments = $l.Args
        $s.WorkingDirectory = $l.Dir
        $s.Description = $l.Desc
        $s.Save()
    }
}

if ($Apply) {
    foreach ($k in 'DJHub-Watcher', 'DJHub-Tray') {
        $vbs = $svcScripts[$k]
        if ((Test-Path -LiteralPath $vbs) -and -not ($k -eq 'DJHub-Tray' -and $NoTray)) {
            Start-Process $wscript -ArgumentList '//B', "`"$vbs`"" -WorkingDirectory (Split-Path -Parent $vbs)
            Say 'jalan' "$k dinyalakan (dilewati otomatis bila sudah jalan)"
        }
    }
}

Write-Host ''
if ($problems.Count) {
    Write-Host 'Perlu perhatian:' -ForegroundColor Yellow
    $problems | ForEach-Object { Write-Host "  - $_" -ForegroundColor Yellow }
}
if (-not $Apply) { Write-Host 'Dry-run selesai. Ulangi dengan -Apply untuk memasang.' -ForegroundColor Cyan }
else { Write-Host 'Selesai. Cek di DJ Crate > Library Hub atau: python -m libcore_py.cli doctor' -ForegroundColor Green }
exit ($(if ($problems | Where-Object { $_ -match 'Python|libcore_py|Library' }) { 1 } else { 0 }))
