# Cek mingguan library DJ (P8 + R2). Aman: audit hanya-baca, backup tambah-saja (tanpa hapus),
# salinan DB VirtualDJ/djay ke folder bertanggal, salinan ketiga opsional (-Offsite / env DJHUB_OFFSITE).
# Pakai: powershell -ExecutionPolicy Bypass -File "C:\08_VIBECODE_PROJECT\djlibandro\hub\scripts\cek-mingguan.ps1"
param(
    [string]$Root = "E:\MAIN\LIBRARY DJ",
    [string]$Backup = "C:\backup\audio",
    [string]$ReportDir = "C:\backup\laporan-mingguan",
    [string]$AppData = "C:\backup\app-data",
    # Salinan ketiga (HDD kedua yang disimpan di luar rumah). Kosong = lewati.
    [string]$Offsite = $env:DJHUB_OFFSITE
)
$ErrorActionPreference = "Stop"
$HubDir = Split-Path -Parent $PSScriptRoot
if (-not (Test-Path (Join-Path $Root ".djlib\library.json"))) {
    Write-Output "GAGAL: library tidak ditemukan di $Root. Colok HDD dulu."
    exit 2
}
New-Item -ItemType Directory -Force $ReportDir | Out-Null
$stamp = Get-Date -Format "yyyyMMdd_HHmm"
$env:PYTHONIOENCODING = "utf-8"

function Invoke-Hub([string[]]$HubArgs, [switch]$NoRoot) {
    Push-Location $HubDir
    try {
        $rootArgs = if ($NoRoot) { @() } else { @("--root", $Root) }
        $out = & python -m libcore_py.cli @rootArgs @HubArgs | Out-String
        return @{ Code = $LASTEXITCODE; Json = ($out | ConvertFrom-Json) }
    } finally { Pop-Location }
}

Write-Output "1/5 Audit keutuhan library (hanya baca, beberapa menit)..."
$audit = Invoke-Hub @("audit", "--backup", $Backup)
Write-Output "2/5 Backup tambah-saja ke $Backup + cek SHA-256..."
$bak = Invoke-Hub @("backup-audio", "--dest", $Backup)
Write-Output "3/5 Salin database VirtualDJ & djay ke $AppData (tanpa license.dat)..."
$app = Invoke-Hub @("backup-appdata", "--dest", $AppData) -NoRoot
$off = $null
$offState = "tidak diatur"
if ($Offsite) {
    if (Test-Path (Split-Path -Qualifier $Offsite)) {
        Write-Output "4/5 Salinan ketiga ke $Offsite..."
        $off = Invoke-Hub @("backup-audio", "--dest", $Offsite)
        $offState = "$($off.Json.sha256_matched)/$($off.Json.total_files)"
    } else {
        Write-Output "4/5 Salinan ketiga: drive $Offsite tidak tercolok, dilewati."
        $offState = "drive tidak tercolok"
    }
} else { Write-Output "4/5 Salinan ketiga belum diatur (lihat PANDUAN-BACKUP-KETIGA.md)." }
Write-Output "5/5 Ringkasan dasbor..."
$dash = Invoke-Hub @("dashboard")

$a = $audit.Json; $b = $bak.Json; $d = $dash.Json; $p = $app.Json
$rows = @(
    @{ Cek = "Audit: lagu katalog hilang"; Nilai = $a.catalog.missing.Count; Ok = ($a.catalog.missing.Count -eq 0) },
    @{ Cek = "Audit: isi audio berubah"; Nilai = $a.catalog.hash_changed.Count; Ok = ($a.catalog.hash_changed.Count -eq 0) },
    @{ Cek = "Audit: file tidak terbaca/kosong"; Nilai = ($a.files.unreadable.Count + $a.files.empty.Count); Ok = (($a.files.unreadable.Count + $a.files.empty.Count) -eq 0) },
    @{ Cek = "Backup: SHA-256 cocok"; Nilai = "$($b.sha256_matched)/$($b.total_files)"; Ok = [bool]$b.ok },
    @{ Cek = "Backup DB VirtualDJ & djay"; Nilai = "$($p.apps.virtualdj.verified)+$($p.apps.djay.verified) file"; Ok = [bool]$p.ok },
    @{ Cek = "Salinan ketiga (luar rumah)"; Nilai = $offState; Ok = ($null -eq $off -or [bool]$off.Json.ok) },
    @{ Cek = "Sinkron Syncthing"; Nilai = $d.sync.state; Ok = [bool]$d.sync.in_sync },
    @{ Cek = "Ruang kosong HDD"; Nilai = "$($d.disk.free_pct) %"; Ok = ($d.disk.free_pct -gt 10) },
    @{ Cek = "Kesehatan volume"; Nilai = "$($d.disk.health)"; Ok = (-not $d.disk.warning) },
    @{ Cek = "Antrean _MASUK"; Nilai = $d.queue.masuk_files; Ok = ($d.queue.masuk_files -eq 0) }
)
$report = [ordered]@{ waktu = (Get-Date -Format s); audit = $a; backup = $b; appdata = $p; offsite = $(if ($off) { $off.Json } else { $offState }); dashboard = $d }
$path = Join-Path $ReportDir "$stamp.json"
$report | ConvertTo-Json -Depth 8 | Out-File -Encoding utf8 $path

Write-Output ""
Write-Output "=== HASIL CEK MINGGUAN ($stamp) ==="
$fail = 0
foreach ($r in $rows) {
    $st = if ($r.Ok) { "OK" } else { $fail++; "PERHATIAN" }
    Write-Output ("{0,-34} {1,-22} {2}" -f $r.Cek, $r.Nilai, $st)
}
Write-Output "Laporan lengkap: $path"
if ($fail -eq 0) { Write-Output "SEMUA OK"; exit 0 } else { Write-Output "$fail cek perlu perhatian (lihat PANDUAN-HARIAN.md bagian 4)"; exit 1 }
