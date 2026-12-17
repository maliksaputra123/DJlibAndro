# Cek mingguan library DJ (P8). Aman: audit hanya-baca, backup tambah-saja (tanpa hapus).
# Pakai: powershell -ExecutionPolicy Bypass -File "C:\08_VIBECODE_PROJECT\djlibandro\hub\scripts\cek-mingguan.ps1"
param(
    [string]$Root = "E:\MAIN\LIBRARY DJ",
    [string]$Backup = "C:\backup\audio",
    [string]$ReportDir = "C:\backup\laporan-mingguan"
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

function Invoke-Hub([string[]]$HubArgs) {
    Push-Location $HubDir
    try {
        $out = & python -m libcore_py.cli --root $Root @HubArgs | Out-String
        return @{ Code = $LASTEXITCODE; Json = ($out | ConvertFrom-Json) }
    } finally { Pop-Location }
}

Write-Output "1/3 Audit keutuhan library (hanya baca, beberapa menit)..."
$audit = Invoke-Hub @("audit", "--backup", $Backup)
Write-Output "2/3 Backup tambah-saja ke $Backup + cek SHA-256..."
$bak = Invoke-Hub @("backup-audio", "--dest", $Backup)
Write-Output "3/3 Ringkasan dasbor..."
$dash = Invoke-Hub @("dashboard")

$a = $audit.Json; $b = $bak.Json; $d = $dash.Json
$rows = @(
    @{ Cek = "Audit: lagu katalog hilang"; Nilai = $a.catalog.missing.Count; Ok = ($a.catalog.missing.Count -eq 0) },
    @{ Cek = "Audit: isi audio berubah"; Nilai = $a.catalog.hash_changed.Count; Ok = ($a.catalog.hash_changed.Count -eq 0) },
    @{ Cek = "Audit: file tidak terbaca/kosong"; Nilai = ($a.files.unreadable.Count + $a.files.empty.Count); Ok = (($a.files.unreadable.Count + $a.files.empty.Count) -eq 0) },
    @{ Cek = "Backup: SHA-256 cocok"; Nilai = "$($b.sha256_matched)/$($b.total_files)"; Ok = [bool]$b.ok },
    @{ Cek = "Sinkron Syncthing"; Nilai = $d.sync.state; Ok = [bool]$d.sync.in_sync },
    @{ Cek = "Ruang kosong HDD"; Nilai = "$($d.disk.free_pct) %"; Ok = ($d.disk.free_pct -gt 10) },
    @{ Cek = "Kesehatan volume"; Nilai = "$($d.disk.health)"; Ok = (-not $d.disk.warning) },
    @{ Cek = "Antrean _MASUK"; Nilai = $d.queue.masuk_files; Ok = ($d.queue.masuk_files -eq 0) }
)
$report = [ordered]@{ waktu = (Get-Date -Format s); audit = $a; backup = $b; dashboard = $d }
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
