<#
.SYNOPSIS
Mengimpor profil portable VirtualDJ Rekordbox 7 ke laptop Windows target secara aman.
Mendukung -WhatIf dan -TargetVDJHome (untuk uji dry-run ke folder tiruan).
#>
[CmdletBinding(SupportsShouldProcess = $true)]
param(
    [string]$TargetVDJHome = "",
    [string]$BackupRoot = (Join-Path $env:USERPROFILE "Documents\VDJ-Backups"),
    [switch]$SkipBackup
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$detectScript = Join-Path $PSScriptRoot "Detect-VDJHome.ps1"

$info = & $detectScript -OverrideHome $TargetVDJHome
if ($info.IsRunning -and -not $TargetVDJHome) {
    throw "VirtualDJ sedang berjalan (PID: $($info.RunningPids)). Tutup VirtualDJ terlebih dahulu sebelum menjalankan Import."
}

$vdjHome = $info.VDJHome
if (-not (Test-Path -LiteralPath $vdjHome)) {
    if ($PSCmdlet.ShouldProcess($vdjHome, "Buat folder home VirtualDJ")) {
        New-Item -ItemType Directory -Path $vdjHome -Force | Out-Null
    }
}

# 1. Automatic backup before modifying anything (excluding Cache and *.vdjstems)
if (-not $SkipBackup -and (Test-Path -LiteralPath $vdjHome)) {
    $stamp = Get-Date -Format "yyyy-MM-dd_HHmmss"
    $backupDir = Join-Path $BackupRoot $stamp
    if ($PSCmdlet.ShouldProcess($backupDir, "Backup penuh '$vdjHome' (tanpa Cache dan *.vdjstems)")) {
        New-Item -ItemType Directory -Path $backupDir -Force | Out-Null
        Get-ChildItem -LiteralPath $vdjHome -Force | Where-Object { $_.Name -ne "Cache" } | ForEach-Object {
            if ($_.PSIsContainer) {
                $dstSub = Join-Path $backupDir $_.Name
                Copy-Item -LiteralPath $_.FullName -Destination $dstSub -Recurse -Force
                Get-ChildItem -LiteralPath $dstSub -Recurse -Force -Filter "*.vdjstems" -ErrorAction SilentlyContinue | Remove-Item -Force
            } elseif ($_.Extension -ne ".vdjstems") {
                Copy-Item -LiteralPath $_.FullName -Destination (Join-Path $backupDir $_.Name) -Force
            }
        }
        Write-Output "Backup dibuat: $backupDir"
    }
}

# 2. Copy whitelisted files (Mappers, Pads, Skins, Devices)
$folders = @("Mappers", "Pads", "Skins", "Devices")
foreach ($sub in $folders) {
    $srcDir = Join-Path (Join-Path $repoRoot "files") $sub
    $dstDir = Join-Path $vdjHome $sub
    if (-not (Test-Path -LiteralPath $srcDir)) { continue }
    $items = Get-ChildItem -LiteralPath $srcDir -Force -File
    if ($items.Count -eq 0) { continue }
    if (-not (Test-Path -LiteralPath $dstDir)) {
        if ($PSCmdlet.ShouldProcess($dstDir, "Buat folder '$sub'")) {
            New-Item -ItemType Directory -Path $dstDir -Force | Out-Null
        }
    }
    foreach ($item in $items) {
        $dstFile = Join-Path $dstDir $item.Name
        if ($PSCmdlet.ShouldProcess($dstFile, "Salin $($item.Name) ke $sub\")) {
            Copy-Item -LiteralPath $item.FullName -Destination $dstFile -Force
        }
    }
}

# 3. Merge safe settings into settings.xml
$keepPath = Join-Path $repoRoot "settings\settings.keep.json"
$settingsPath = Join-Path $vdjHome "settings.xml"
$keep = Get-Content -LiteralPath $keepPath -Raw | ConvertFrom-Json

if (-not (Test-Path -LiteralPath $settingsPath)) {
    Write-Warning "File '$settingsPath' tidak ditemukan. Buat kerangka settings.xml minimal untuk merge setting portable."
    if ($PSCmdlet.ShouldProcess($settingsPath, "Buat kerangka settings.xml baru")) {
        $initXml = '<?xml version="1.0" encoding="UTF-8"?><settings><automation></automation><controls></controls><skins></skins><controllers></controllers><performance></performance></settings>'
        $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
        [System.IO.File]::WriteAllText($settingsPath, $initXml, $utf8NoBom)
    }
}

if (Test-Path -LiteralPath $settingsPath) {
    if ($PSCmdlet.ShouldProcess($settingsPath, "Merge setting aman, padsPagesChanged FLX4, dan controllersCustomization")) {
        [xml]$xml = Get-Content -LiteralPath $settingsPath -Raw

        foreach ($s in $keep.settings) {
            $grp = $xml.DocumentElement.SelectSingleNode($s.group)
            if (-not $grp) {
                $grp = $xml.CreateElement($s.group)
                $xml.DocumentElement.AppendChild($grp) | Out-Null
            }
            $node = $grp.SelectSingleNode($s.name)
            if (-not $node) {
                $node = $xml.CreateElement($s.name)
                $grp.AppendChild($node) | Out-Null
            }
            $node.InnerText = [string]$s.value
            if ($s.modified) { $node.SetAttribute("modified", [string]$s.modified) }
            else { $node.RemoveAttribute("modified") }
        }

        # Merge padsPagesChanged: preserve non-PIFLX4-page*, replace PIFLX4-page*
        $ctrlGrp = $xml.DocumentElement.SelectSingleNode("controls")
        if (-not $ctrlGrp) {
            $ctrlGrp = $xml.CreateElement("controls")
            $xml.DocumentElement.AppendChild($ctrlGrp) | Out-Null
        }
        $ppcNode = $ctrlGrp.SelectSingleNode("padsPagesChanged")
        if (-not $ppcNode) {
            $ppcNode = $xml.CreateElement("padsPagesChanged")
            $ctrlGrp.AppendChild($ppcNode) | Out-Null
        }
        $preserved = @()
        if ($ppcNode.InnerText) {
            foreach ($entry in ($ppcNode.InnerText -split ',\s*')) {
                $t = $entry.Trim()
                if ($t -and ($t -notmatch '^PIFLX4-page\d+=')) {
                    $preserved += $t
                }
            }
        }
        $newFlx4 = @()
        foreach ($prop in $keep.flx4PadAssignments.PSObject.Properties) {
            $idx = $keep.flx4PadIndices.($prop.Name)
            $newFlx4 += "PIFLX4-page$idx=$($prop.Value)"
        }
        $ppcNode.InnerText = (@($newFlx4 + $preserved) -join ", ")
        $ppcNode.RemoveAttribute("modified")

        # Merge controllersCustomization
        $ctrlsGrp = $xml.DocumentElement.SelectSingleNode("controllers")
        if (-not $ctrlsGrp) {
            $ctrlsGrp = $xml.CreateElement("controllers")
            $xml.DocumentElement.AppendChild($ctrlsGrp) | Out-Null
        }
        $ccNode = $ctrlsGrp.SelectSingleNode("controllersCustomization")
        if (-not $ccNode) {
            $ccNode = $xml.CreateElement("controllersCustomization")
            $ctrlsGrp.AppendChild($ccNode) | Out-Null
        }
        foreach ($cItem in $keep.controllersCustomization) {
            $existing = $ccNode.SelectSingleNode("controller[@name='$($cItem.name)']")
            if (-not $existing) {
                $existing = $xml.CreateElement("controller")
                $existing.SetAttribute("name", [string]$cItem.name)
                $ccNode.AppendChild($existing) | Out-Null
            }
            $existing.SetAttribute("mapper", [string]$cItem.mapper)
        }
        # Ensure PIFLX4 does not stay bound to deleted/broken from-scratch mapper
        $piflx4Node = $ccNode.SelectSingleNode("controller[@name='PIFLX4']")
        if ($piflx4Node -and ($piflx4Node.GetAttribute("mapper") -eq "PIFLX4 - RB-Style")) {
            $piflx4Node.RemoveAttribute("mapper")
        }

        $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
        $sw = New-Object System.IO.StreamWriter($settingsPath, $false, $utf8NoBom)
        $xml.Save($sw)
        $sw.Close()
    }
}

Write-Output ""
Write-Output "=== RINGKASAN IMPORT ==="
Write-Output "Target VDJ Home : $vdjHome"
Write-Output "Langkah manual tersisa setelah membuka VirtualDJ:"
Write-Output "  1. Settings -> Licenses   : Login akun VirtualDJ dan otorisasi komputer ini."
Write-Output "  2. Settings -> Controllers: Pastikan Keyboard = 'Keyboard - RB-Style' dan DDJ-FLX4 memakai mapping bawaan (factory default)."
Write-Output "  3. Settings -> Interface  : Pastikan skin aktif = 'RB7 Performance'."
Write-Output "  4. Settings -> Audio      : Pilih skenario A (DDJ-FLX4) atau B (Speaker Laptop) sesuai docs/AUDIO_SETUP.md."
