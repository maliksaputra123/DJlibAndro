<#
.SYNOPSIS
Mengubah indeks PIFLX4-page<N> untuk Stems S, Stems R (dan opsional mode pad lain) di settings.keep.json
lalu langsung menerapkannya ke settings.xml VirtualDJ setelah membuat backup otomatis.
#>
[CmdletBinding(SupportsShouldProcess = $true)]
param(
    [Parameter(Mandatory = $true)]
    [ValidateRange(0, 15)]
    [int]$StemsSPage,

    [Parameter(Mandatory = $true)]
    [ValidateRange(0, 15)]
    [int]$StemsRPage,

    [ValidateRange(0, 15)]
    [int]$PadFx1Page = -1,

    [ValidateRange(0, 15)]
    [int]$KeyboardPage = -1,

    [ValidateRange(0, 15)]
    [int]$LoopsPage = -1,

    [ValidateRange(0, 15)]
    [int]$KeyShiftPage = -1,

    [string]$TargetVDJHome = "",
    [string]$BackupRoot = (Join-Path $env:USERPROFILE "Documents\VDJ-Backups")
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$detectScript = Join-Path $PSScriptRoot "Detect-VDJHome.ps1"
$keepPath = Join-Path $repoRoot "settings\settings.keep.json"

$info = & $detectScript -OverrideHome $TargetVDJHome
if ($info.IsRunning -and -not $TargetVDJHome) {
    throw "VirtualDJ sedang berjalan (PID: $($info.RunningPids)). Tutup VirtualDJ terlebih dahulu."
}

$keep = Get-Content -LiteralPath $keepPath -Raw | ConvertFrom-Json
$keep.flx4PadIndices.stemsS_page = $StemsSPage
$keep.flx4PadIndices.stemsR_page = $StemsRPage
if ($PadFx1Page -ge 0) { $keep.flx4PadIndices.padFx1_page = $PadFx1Page }
if ($KeyboardPage -ge 0) { $keep.flx4PadIndices.keyboard_page = $KeyboardPage }
if ($LoopsPage -ge 0) { $keep.flx4PadIndices.loops_page = $LoopsPage }
if ($KeyShiftPage -ge 0) { $keep.flx4PadIndices.keyShift_page = $KeyShiftPage }

# Prevent duplicate indices
$used = @{}
foreach ($prop in $keep.flx4PadAssignments.PSObject.Properties) {
    $idxVal = [int]$keep.flx4PadIndices.($prop.Name)
    if ($used.ContainsKey($idxVal)) {
        throw "Konflik indeks halaman: PIFLX4-page$idxVal dipakai oleh '$($used[$idxVal])' dan '$($prop.Value)'."
    }
    $used[$idxVal] = $prop.Value
}

$vdjHome = $info.VDJHome
$settingsPath = Join-Path $vdjHome "settings.xml"
if (-not (Test-Path -LiteralPath $settingsPath)) {
    throw "File settings.xml tidak ditemukan di '$settingsPath'."
}

if ($PSCmdlet.ShouldProcess($keepPath, "Perbarui flx4PadIndices (Stems S=$StemsSPage, Stems R=$StemsRPage)")) {
    $keep.generatedAt = (Get-Date).ToString("yyyy-MM-ddTHH:mm:ssK")
    $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
    [System.IO.File]::WriteAllText($keepPath, ($keep | ConvertTo-Json -Depth 5), $utf8NoBom)
}

# Backup settings before updating
$stamp = Get-Date -Format "yyyy-MM-dd_HHmmss"
$backupDir = Join-Path $BackupRoot "pageindex_$stamp"
if ($PSCmdlet.ShouldProcess($backupDir, "Backup otomatis sebelum ubah indeks FLX4")) {
    New-Item -ItemType Directory -Path $backupDir -Force | Out-Null
    Copy-Item -LiteralPath $settingsPath -Destination (Join-Path $backupDir "settings.xml") -Force
}

if ($PSCmdlet.ShouldProcess($settingsPath, "Terapkan padsPagesChanged baru ke settings.xml")) {
    [xml]$xml = Get-Content -LiteralPath $settingsPath -Raw
    $ctrlGrp = $xml.DocumentElement.SelectSingleNode("controls")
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

    $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
    $sw = New-Object System.IO.StreamWriter($settingsPath, $false, $utf8NoBom)
    $xml.Save($sw)
    $sw.Close()
}

Write-Output "Selesai: Stems S -> PIFLX4-page$StemsSPage, Stems R -> PIFLX4-page$StemsRPage."
