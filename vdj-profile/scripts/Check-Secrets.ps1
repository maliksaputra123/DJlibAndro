<#
.SYNOPSIS
Memindai seluruh file profil di repo untuk mendeteksi kebocoran kredensial, email, token, atau file terlarang.
Mengembalikan exit code 1 jika ditemukan rahasia atau file terlarang.
#>
[CmdletBinding()]
param(
    [string]$RepoRoot = ""
)

$ErrorActionPreference = "Stop"
if (-not $RepoRoot) {
    $RepoRoot = Split-Path -Parent $PSScriptRoot
}

$forbiddenNames = @(
    "database.xml",
    "extra.db",
    "license.dat",
    "settings_backup.xml",
    "Log Report.txt",
    "systemreport_session.txt",
    "TracklistingToUpload.vdjsend"
)

$forbiddenDirs = @("Cache", "Backup", "History", "MyLists")
$findings = New-Object System.Collections.Generic.List[string]

# Verify artifacts/ and .venv/ are in .gitignore and have 0 git-tracked files
$gitignorePath = Join-Path $RepoRoot ".gitignore"
if (Test-Path -LiteralPath $gitignorePath) {
    $gi = Get-Content -LiteralPath $gitignorePath -Raw
    if ($gi -notmatch '(?m)^artifacts/?\s*$') {
        $findings.Add("ATURAN KEAMANAN: folder 'artifacts/' belum masuk .gitignore")
    }
    if ($gi -notmatch '(?m)^\.venv/?\s*$') {
        $findings.Add("ATURAN KEAMANAN: folder '.venv/' belum masuk .gitignore")
    }
    if ($gi -notmatch '(?m)^djay/\.venv/?\s*$') {
        $findings.Add("ATURAN KEAMANAN: folder 'djay/.venv/' belum masuk .gitignore")
    }
    if ($gi -notmatch '(?m)^djay/snapshots/?\s*$') {
        $findings.Add("ATURAN KEAMANAN: folder 'djay/snapshots/' belum masuk .gitignore")
    }
}
if (Get-Command git -ErrorAction SilentlyContinue) {
    $trackedArtifacts = @(git -C $RepoRoot ls-files -- artifacts .venv djay/.venv djay/snapshots 2>$null)
    if ($trackedArtifacts.Count -gt 0) {
        foreach ($ta in $trackedArtifacts) {
            $findings.Add("FILE TERLARANG TER-TRACK GIT (artifacts/.venv): $ta")
        }
    }
}

$currentUser = $env:USERNAME
$currentProfile = $env:USERPROFILE

$allFiles = Get-ChildItem -LiteralPath $RepoRoot -Recurse -Force -File | Where-Object {
    $_.FullName -notmatch '\\\.git\\' -and
    $_.FullName -notmatch '\\research\\raw\\' -and
    $_.FullName -notmatch '\\artifacts\\' -and
    $_.FullName -notmatch '\\\.venv\\' -and
    $_.FullName -notmatch '\\djay\\\.venv\\' -and
    $_.FullName -notmatch '\\djay\\snapshots\\'
}

foreach ($f in $allFiles) {
    $rel = $f.FullName.Substring($RepoRoot.Length).TrimStart('\')

    if ($f.Name -eq "settings.xml") {
        $findings.Add("FILE TERLARANG (settings.xml mentah): $rel")
        continue
    }
    if ($forbiddenNames -contains $f.Name) {
        $findings.Add("FILE TERLARANG ($($f.Name)): $rel")
        continue
    }
    if ($f.Extension -eq ".vdjstems") {
        $findings.Add("FILE STEMS TERLARANG: $rel")
        continue
    }
    $parts = $rel -split '\\'
    if ($parts.Count -gt 1 -and ($forbiddenDirs -contains $parts[0])) {
        $findings.Add("FOLDER TERLARANG ($($parts[0])): $rel")
        continue
    }

    # Forbid image files outside reference/ (e.g., stray screenshots)
    if ($f.Extension -in @(".png", ".jpg", ".jpeg", ".bmp", ".webp")) {
        if ($parts[0] -ne "reference") {
            $findings.Add("FILE GAMBAR/SCREENSHOT DI LUAR reference/ & artifacts/: $rel")
        }
        continue
    }

    # Skip scanning binary archives/executables content, only text-like files
    if ($f.Extension -in @(".zip", ".exe", ".dll", ".dat", ".wav", ".mp3", ".flac")) {
        continue
    }

    $lines = Get-Content -LiteralPath $f.FullName -ErrorAction SilentlyContinue
    $lineNo = 0
    foreach ($line in $lines) {
        $lineNo++
        # Ignore self-reference regex/documentation lines inside Check-Secrets.ps1
        if ($f.Name -eq "Check-Secrets.ps1") { continue }

        # Email detection
        if ($line -match '[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}') {
            # Allow example placeholder domains only if explicitly example.com
            if ($Matches[0] -notmatch '@example\.com$') {
                $findings.Add("KEMUNGKINAN EMAIL di ${rel}:${lineNo} -> $($Matches[0])")
            }
        }

        # GitHub / API tokens / Bearer tokens / Private keys
        if ($line -match '(ghp_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}|AKIA[0-9A-Z]{16}|-----BEGIN [A-Z ]*PRIVATE KEY-----|(?i)Bearer\s+[A-Za-z0-9._\-]{12,})') {
            $findings.Add("TOKEN/KEY/BEARER TERDETEKSI di ${rel}:${lineNo}")
        }

        # VDJ sensitive XML tags
        if ($line -match '<(internetLogin|internetPassword|internetSession|licenseKey|serial|networkControlToken)\b') {
            $findings.Add("TAG KREDENSIAL VDJ di ${rel}:${lineNo} -> $($Matches[1])")
        }

        # Generic secret assignment (skip prose docs mentioning keywords without secret values)
        if ($line -match '(?i)\b(password|passwd|api_key|apikey|client_secret|auth_token|bearer_token)\s*[:=]\s*["'']?[A-Za-z0-9_\-]{8,}') {
            $findings.Add("NILAI RAHASIA TERDETEKSI di ${rel}:${lineNo}")
        }

        # Current Windows username or user profile path leak
        if ($currentUser -and $currentUser.Length -ge 3) {
            if ($line -match [regex]::Escape($currentUser)) {
                $findings.Add("NAMA PENGGUNA WINDOWS TERDETEKSI di ${rel}:${lineNo}")
            }
        }
        if ($currentProfile -and $line -match [regex]::Escape($currentProfile)) {
            $findings.Add("PATH LOKAL USERPROFILE TERDETEKSI di ${rel}:${lineNo}")
        }
    }
}

if ($findings.Count -gt 0) {
    Write-Error ("PEMINDAIAN RAHASIA GAGAL ($($findings.Count) temuan):`n" + ($findings -join "`n"))
    exit 1
}

Write-Output "Check-Secrets: BERSIH (0 temuan pada $($allFiles.Count) file di '$RepoRoot')."
exit 0
