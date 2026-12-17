# cek-panduan.ps1 - Pemeriksa Kesehatan Pusat Panduan Malik (HANYA-BACA, PRD §16)
# Gagal (exit 1) bila:
#   (a) header `generated` di KONTEKS-AI.md lebih lama dari commit terakhir repo mana pun, atau dokumen > 14 hari
#   (b) ditemukan pola rahasia (password/token/API key/private key) di file mana pun di 00_PUSAT_PANDUAN
#   (c) path aktif yang tercatat di KONTEKS-AI.md tidak ada di disk
#   (d) ukuran KONTEKS-AI.md > 25 KB (25.600 byte)
#   (e) versi di KONTEKS-AI.md berbeda dengan file sumber asli
# Kompatibel dengan Windows PowerShell 5.1. Tidak mengubah file apa pun.

$ErrorActionPreference = "Stop"
$PanduanDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$KonteksPath = Join-Path $PanduanDir "KONTEKS-AI.md"
$MulaiPath = Join-Path $PanduanDir "00-MULAI-DI-SINI.md"
$MaxAgeDays = 14
$MaxBytes = 25600
$Today = (Get-Date).Date

$Results = New-Object System.Collections.Generic.List[Object]

function Add-Check {
    param([string]$Item, [string]$DiPanduan, [string]$Kenyataan, [string]$Status)
    $Results.Add([PSCustomObject]@{
        Item       = $Item
        DiPanduan  = $DiPanduan
        Kenyataan  = $Kenyataan
        Status     = $Status
    })
}

if (-not (Test-Path $KonteksPath)) {
    Write-Output "GAGAL: KONTEKS-AI.md tidak ditemukan di $KonteksPath"
    exit 1
}

$KonteksText = Get-Content -Path $KonteksPath -Raw -Encoding UTF8
$KonteksBytes = (Get-Item $KonteksPath).Length

# 1. Ukuran KONTEKS-AI.md <= 25 KB (PRD §16)
if ($KonteksBytes -gt $MaxBytes) {
    Add-Check "Ukuran KONTEKS-AI.md" "<= $MaxBytes byte (25 KB)" "$KonteksBytes byte" "GAGAL"
} else {
    Add-Check "Ukuran KONTEKS-AI.md" "<= $MaxBytes byte (25 KB)" "$KonteksBytes byte" "OK"
}

# 2. Header mesin-baca: schema: 2 dan generated timestamp
$SchemaOk = ($KonteksText -match "(?m)^schema:\s*2\s*$")
Add-Check "Header schema KONTEKS-AI.md" "schema: 2" $(if ($SchemaOk) { "schema: 2" } else { "Tidak sesuai" }) $(if ($SchemaOk) { "OK" } else { "BASI" })

$GeneratedDt = $null
if ($KonteksText -match "(?m)^generated:\s*(\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}[+-]\d{2}:\d{2})") {
    $GenStr = $Matches[1]
    $GeneratedDt = [DateTimeOffset]::Parse($GenStr)
    $AgeDays = ($Today - $GeneratedDt.Date).Days
    if ($AgeDays -gt $MaxAgeDays) {
        Add-Check "Umur generated KONTEKS-AI.md" $GenStr "Umur $AgeDays hari (> $MaxAgeDays)" "BASI"
    } else {
        Add-Check "Umur generated KONTEKS-AI.md" $GenStr "Umur $AgeDays hari (<= $MaxAgeDays)" "OK"
    }
} else {
    Add-Check "Header generated KONTEKS-AI.md" "ISO-8601" "Tidak ditemukan" "BASI"
}

# 3. Cek generated >= commit terakhir tiap repo aktif & cek git status
$GitRepos = @(
    @{ Name = "djlibandro"; Path = "C:\08_VIBECODE_PROJECT\djlibandro" },
    @{ Name = "rekorbox-to-vdj"; Path = "C:\08_VIBECODE_PROJECT\rekorbox to virtual dj" },
    @{ Name = "dj-hub"; Path = "C:\08_VIBECODE_PROJECT\dj-hub" }
)

foreach ($gr in $GitRepos) {
    if (-not (Test-Path (Join-Path $gr.Path ".git"))) {
        Add-Check "Repo $($gr.Name)" "Repo git aktif" "Folder .git tidak ada" "HILANG"
        continue
    }
    $lastCommitIso = (git -C $gr.Path log -1 --format=%cI 2>$null).Trim()
    $headShort = (git -C $gr.Path rev-parse --short HEAD 2>$null).Trim()
    $statusLines = @(git -C $gr.Path status --porcelain=v1 -b 2>$null)
    $branchLine = if ($statusLines.Count -gt 0) { $statusLines[0] } else { "" }
    $dirtyCount = [Math]::Max(0, $statusLines.Count - 1)

    if ($GeneratedDt -ne $null -and $lastCommitIso) {
        $commitDt = [DateTimeOffset]::Parse($lastCommitIso)
        if ($GeneratedDt -lt $commitDt) {
            Add-Check "Freshness $($gr.Name)" $GeneratedDt.ToString("yyyy-MM-dd HH:mm") "Commit lebih baru: $lastCommitIso ($headShort)" "BASI"
        } else {
            Add-Check "Freshness $($gr.Name)" "generated >= commit" "Commit $headShort ($($commitDt.ToString('yyyy-MM-dd HH:mm'))), $branchLine (dirty: $dirtyCount)" "OK"
        }
    } else {
        Add-Check "Freshness $($gr.Name)" "Terverifikasi" "Tidak bisa bandingkan timestamp" "BASI"
    }
}

# 4. Cek keberadaan setiap path aktif yang tercatat di KONTEKS-AI.md
$ExpectedPaths = @(
    @{ Name = "Path 00_PUSAT_PANDUAN"; Path = "C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN" },
    @{ Name = "Path PRD v2.0"; Path = "C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\PRD\dj-environment-prd.md" },
    @{ Name = "Path spec/"; Path = "C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\spec" },
    @{ Name = "Path djlibandro"; Path = "C:\08_VIBECODE_PROJECT\djlibandro" },
    @{ Name = "Path DJ Crate"; Path = "C:\08_VIBECODE_PROJECT\djlibandro\desktop" },
    @{ Name = "Path rekorbox to virtual dj"; Path = "C:\08_VIBECODE_PROJECT\rekorbox to virtual dj" },
    @{ Name = "Path arm"; Path = "C:\08_VIBECODE_PROJECT\arm" },
    @{ Name = "Path Skill semua"; Path = "C:\Users\BAJAK-LAUT\.gemini\config\skills\semua" },
    @{ Name = "Path dj-hub"; Path = "C:\08_VIBECODE_PROJECT\dj-hub" },
    @{ Name = "Path Library HDD (E:)"; Path = "E:\MAIN\LIBRARY DJ" },
    @{ Name = "Path Library Marker (.djlib)"; Path = "E:\MAIN\LIBRARY DJ\.djlib\library.json" },
    @{ Name = "Path _TOOLS\KONTEKS-AI.md"; Path = "E:\MAIN\LIBRARY DJ\_TOOLS\KONTEKS-AI.md" },
    @{ Name = "Path Backup Audio (T3)"; Path = "C:\backup\audio" },
    @{ Name = "Path Backup Keystore"; Path = "C:\backup\keystore\release.jks" }
)

foreach ($ep in $ExpectedPaths) {
    $exists = Test-Path $ep.Path
    $inDoc = $KonteksText.Contains($ep.Path) -or $KonteksText.Contains((Split-Path -Parent $ep.Path))
    if ($exists -and $inDoc) {
        Add-Check $ep.Name $ep.Path "Ada di disk" "OK"
    } elseif (-not $exists) {
        Add-Check $ep.Name $ep.Path "Tidak ditemukan di disk" "HILANG"
    } else {
        Add-Check $ep.Name "Belum di KONTEKS-AI.md" "Ada di disk" "BASI"
    }
}

# 5. Cek kecocokan versi sumber asli vs KONTEKS-AI.md
$gradlePath = "C:\08_VIBECODE_PROJECT\djlibandro\app\build.gradle.kts"
if (Test-Path $gradlePath) {
    $gText = Get-Content -Path $gradlePath -Raw -Encoding UTF8
    $vName = if ($gText -match 'versionName\s*=\s*"([^"]+)"') { $Matches[1] } else { "?" }
    $vCode = if ($gText -match 'versionCode\s*=\s*(\d+)') { $Matches[1] } else { "?" }
    $realVer = "$vName (build $vCode)"
    $okVer = $KonteksText.Contains("``$vName`` (build $vCode)")
    Add-Check "Versi djlibandro" $(if ($okVer) { $realVer } else { "Beda di KONTEKS-AI.md" }) $realVer $(if ($okVer) { "OK" } else { "BASI" })
}

$crateInit = "C:\08_VIBECODE_PROJECT\djlibandro\desktop\app\__init__.py"
if (Test-Path $crateInit) {
    $cText = Get-Content -Path $crateInit -Raw -Encoding UTF8
    $realVer = if ($cText -match 'VERSION\s*=\s*"([^"]+)"') { $Matches[1] } else { "?" }
    $okVer = $KonteksText.Contains("``$realVer``")
    Add-Check "Versi DJ Crate" $(if ($okVer) { $realVer } else { "Beda di KONTEKS-AI.md" }) $realVer $(if ($okVer) { "OK" } else { "BASI" })
}

$vdjProf = "C:\08_VIBECODE_PROJECT\rekorbox to virtual dj\profile.json"
if (Test-Path $vdjProf) {
    $pObj = Get-Content -Path $vdjProf -Raw -Encoding UTF8 | ConvertFrom-Json
    $realDate = if ($pObj.updatedAt -match "^(\d{4}-\d{2}-\d{2})") { $Matches[1] } else { $pObj.updatedAt }
    $okVer = $KonteksText.Contains("Profil ``$realDate``")
    Add-Check "Versi rekorbox to virtual dj" $(if ($okVer) { "Profil $realDate" } else { "Beda di KONTEKS-AI.md" }) "Profil $realDate" $(if ($okVer) { "OK" } else { "BASI" })
}

# 6. Pemindaian rahasia di seluruh file teks 00_PUSAT_PANDUAN (PRD §16)
$SecretPatterns = @(
    "BEGIN [A-Z ]*PRIVATE KEY",
    "ghp_[A-Za-z0-9]{20,}",
    "github_pat_[A-Za-z0-9_]{20,}",
    "AIza[0-9A-Za-z\-_]{30,}",
    "sk-[A-Za-z0-9]{20,}",
    "(?i)(storePassword|keyPassword|api_key|bearer_token|client_secret)\s*[:=]\s*['""]?[A-Za-z0-9_\-!@#\$%\^&\*]{6,}"
)
$SecretHits = New-Object System.Collections.Generic.List[string]
Get-ChildItem -Path $PanduanDir -Recurse -File | Where-Object {
    $_.FullName -notmatch "\\\.git\\" -and $_.Extension -in @(".md", ".txt", ".json", ".yaml", ".yml", ".py")
} | ForEach-Object {
    $txt = Get-Content -Path $_.FullName -Raw -Encoding UTF8 -ErrorAction SilentlyContinue
    if ($txt) {
        foreach ($pat in $SecretPatterns) {
            if ($txt -match $pat) {
                $SecretHits.Add("$($_.Name) ($pat)")
            }
        }
    }
}
Add-Check "Audit rahasia (00_PUSAT_PANDUAN)" "0 temuan" "$($SecretHits.Count) temuan" $(if ($SecretHits.Count -eq 0) { "OK" } else { "GAGAL" })

# 7. Cek tanggal dokumen .md di root 00_PUSAT_PANDUAN (<= 14 hari)
$StaleDocs = 0
$RootMds = Get-ChildItem -Path $PanduanDir -Filter "*.md"
foreach ($f in $RootMds) {
    $txt = Get-Content -Path $f.FullName -Raw -Encoding UTF8
    if ($txt -match "Terakhir dicek:\s*(\d{4}-\d{2}-\d{2})") {
        $dt = [datetime]::ParseExact($Matches[1], "yyyy-MM-dd", $null).Date
        if (($Today - $dt).Days -gt $MaxAgeDays) { $StaleDocs++ }
    } else {
        $StaleDocs++
    }
}
Add-Check "Dokumen root .md ($($RootMds.Count) file)" "<= $MaxAgeDays hari" "$StaleDocs file basi/tanpa tanggal" $(if ($StaleDocs -eq 0) { "OK" } else { "BASI" })

# Cetak tabel hasil
Write-Output ""
Write-Output "=== HASIL CEK PUSAT PANDUAN v2 (HANYA-BACA, PRD §16) ==="
Write-Output "Tanggal cek: $($Today.ToString('yyyy-MM-dd'))"
$Results | Format-Table -Property Item, DiPanduan, Kenyataan, Status -AutoSize

$failCount = @($Results | Where-Object { $_.Status -ne "OK" }).Count
Write-Output "Ringkasan: $($Results.Count - $failCount)/$($Results.Count) OK, $failCount perlu perhatian."
if ($failCount -gt 0) { exit 1 } else { exit 0 }
