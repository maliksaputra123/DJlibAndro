<#
.SYNOPSIS
Mengekspor file konfigurasi whitelist dan setting aman dari VirtualDJ ke repo profil ini.
#>
[CmdletBinding()]
param(
    [string]$SourceVDJHome = "",
    [switch]$AllowWhileRunning
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$detectScript = Join-Path $PSScriptRoot "Detect-VDJHome.ps1"

$info = & $detectScript -OverrideHome $SourceVDJHome
if ($info.IsRunning -and -not $AllowWhileRunning -and -not $SourceVDJHome) {
    throw "VirtualDJ sedang berjalan (PID: $($info.RunningPids)). Tutup VirtualDJ dulu atau gunakan -AllowWhileRunning."
}
if (-not $info.HomeExists) {
    throw "Home folder VirtualDJ tidak ditemukan di '$($info.VDJHome)'."
}

$vdjHome = $info.VDJHome
$manifestPath = Join-Path $repoRoot "profile.json"
$manifest = Get-Content -LiteralPath $manifestPath -Raw | ConvertFrom-Json

# 1. Copy only whitelisted artifacts listed in profile.json (never database/Backup/Cache/History/license)
foreach ($sub in @("Mappers", "Pads", "Skins", "Devices")) {
    $srcDir = Join-Path $vdjHome $sub
    $dstDir = Join-Path (Join-Path $repoRoot "files") $sub
    if (-not (Test-Path -LiteralPath $dstDir)) {
        New-Item -ItemType Directory -Path $dstDir -Force | Out-Null
    }
    $allowedList = @($manifest.files.$sub)
    foreach ($name in $allowedList) {
        $srcFile = Join-Path $srcDir $name
        if (Test-Path -LiteralPath $srcFile) {
            Copy-Item -LiteralPath $srcFile -Destination (Join-Path $dstDir $name) -Force
            Write-Output "Exported $sub\$name"
        } else {
            Write-Warning "File whitelist tidak ditemukan di VDJ Home: $srcFile"
        }
    }
}

# 2. Extract whitelisted settings + PIFLX4 padsPagesChanged from settings.xml
$settingsPath = Join-Path $vdjHome "settings.xml"
$keepPath = Join-Path $repoRoot "settings\settings.keep.json"
if (Test-Path -LiteralPath $settingsPath) {
    [xml]$xml = Get-Content -LiteralPath $settingsPath -Raw
    $keep = Get-Content -LiteralPath $keepPath -Raw | ConvertFrom-Json

    foreach ($s in $keep.settings) {
        $node = $xml.DocumentElement.SelectSingleNode("$($s.group)/$($s.name)")
        if ($node) {
            $s.value = $node.InnerText
            $mod = $node.GetAttribute("modified")
            $s.modified = if ($mod) { $mod } else { $null }
        }
    }

    # Update flx4PadIndices by matching page names in padsPagesChanged (preserving distinct indices for duplicate page names)
    $ppcNode = $xml.DocumentElement.SelectSingleNode("controls/padsPagesChanged")
    if ($ppcNode -and $ppcNode.InnerText) {
        $entries = $ppcNode.InnerText -split ',\s*'
        $byName = @{}
        foreach ($entry in $entries) {
            if ($entry.Trim() -match '^PIFLX4-page(\d+)=(.+)$') {
                $idx = [int]$Matches[1]
                $pName = $Matches[2].Trim()
                if (-not $byName.ContainsKey($pName)) {
                    $byName[$pName] = New-Object System.Collections.Generic.List[int]
                }
                if (-not $byName[$pName].Contains($idx)) {
                    $byName[$pName].Add($idx)
                }
            }
        }
        # First pass: keep keys whose current index still matches pName in live settings.xml
        $usedByName = @{}
        foreach ($k in $byName.Keys) { $usedByName[$k] = New-Object System.Collections.Generic.HashSet[int] }
        $unmatchedProps = New-Object System.Collections.Generic.List[object]
        foreach ($prop in $keep.flx4PadAssignments.PSObject.Properties) {
            $pName = $prop.Value
            $curIdx = [int]$keep.flx4PadIndices.($prop.Name)
            if ($byName.ContainsKey($pName) -and $byName[$pName].Contains($curIdx) -and -not $usedByName[$pName].Contains($curIdx)) {
                [void]$usedByName[$pName].Add($curIdx)
            } else {
                $unmatchedProps.Add($prop)
            }
        }
        # Second pass: assign remaining unused live indices for each page name
        foreach ($prop in $unmatchedProps) {
            $pName = $prop.Value
            if ($byName.ContainsKey($pName)) {
                $avail = $byName[$pName] | Where-Object { -not $usedByName[$pName].Contains($_) } | Select-Object -First 1
                if ($null -ne $avail) {
                    $keep.flx4PadIndices.($prop.Name) = [int]$avail
                    [void]$usedByName[$pName].Add([int]$avail)
                }
            }
        }
    }

    $keep.generatedAt = (Get-Date).ToString("yyyy-MM-ddTHH:mm:ssK")
    $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
    [System.IO.File]::WriteAllText($keepPath, ($keep | ConvertTo-Json -Depth 5), $utf8NoBom)
    Write-Output "Updated settings/settings.keep.json"
}

$manifest.updatedAt = (Get-Date).ToString("yyyy-MM-ddTHH:mm:ssK")
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllText($manifestPath, ($manifest | ConvertTo-Json -Depth 5), $utf8NoBom)
Write-Output "Updated profile.json"
