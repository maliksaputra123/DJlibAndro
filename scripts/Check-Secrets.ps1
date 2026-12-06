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

$allFiles = Get-ChildItem -LiteralPath $RepoRoot -Recurse -Force -File | Where-Object {
    $_.FullName -notmatch '\\\.git\\' -and $_.FullName -notmatch '\\research\\raw\\'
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

    # Skip scanning binary images/archives content, only text-like files
    if ($f.Extension -in @(".png", ".jpg", ".jpeg", ".zip", ".exe", ".dll", ".dat")) {
        continue
    }

    $lines = Get-Content -LiteralPath $f.FullName -ErrorAction SilentlyContinue
    $lineNo = 0
    foreach ($line in $lines) {
        $lineNo++
        # Ignore self-reference regex/documentation lines inside Check-Secrets.ps1 or docs mentioning rules
        if ($f.Name -eq "Check-Secrets.ps1") { continue }

        # Email detection
        if ($line -match '[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}') {
            # Allow example placeholder domains only if explicitly example.com
            if ($Matches[0] -notmatch '@example\.com$') {
                $findings.Add("KEMUNGKINAN EMAIL di ${rel}:${lineNo} -> $($Matches[0])")
            }
        }

        # GitHub / API tokens / Private keys
        if ($line -match '(ghp_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}|AKIA[0-9A-Z]{16}|-----BEGIN [A-Z ]*PRIVATE KEY-----)') {
            $findings.Add("TOKEN/KEY TERDETEKSI di ${rel}:${lineNo}")
        }

        # VDJ sensitive XML tags
        if ($line -match '<(internetLogin|internetPassword|internetSession|licenseKey|serial)\b') {
            $findings.Add("TAG KREDENSIAL VDJ di ${rel}:${lineNo} -> $($Matches[1])")
        }

        # Generic secret assignment (skip prose docs mentioning keywords without secret values)
        if ($line -match '(?i)\b(password|passwd|api_key|apikey|client_secret|auth_token)\s*[:=]\s*["'']?[A-Za-z0-9_\-]{8,}') {
            $findings.Add("NILAI RAHASIA TERDETEKSI di ${rel}:${lineNo}")
        }
    }
}

if ($findings.Count -gt 0) {
    Write-Error ("PEMINDAIAN RAHASIA GAGAL ($($findings.Count) temuan):`n" + ($findings -join "`n"))
    exit 1
}

Write-Output "Check-Secrets: BERSIH (0 temuan pada $($allFiles.Count) file di '$RepoRoot')."
exit 0
