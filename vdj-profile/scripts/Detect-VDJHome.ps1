<#
.SYNOPSIS
Mendeteksi home folder VirtualDJ, lokasi executable, versi build, dan status proses.
Kompatibel PowerShell 5.1.
#>
[CmdletBinding()]
param(
    [string]$OverrideHome = ""
)

$ErrorActionPreference = "Stop"

function Resolve-VDJHome {
    param([string]$CustomHome)
    if ($CustomHome) {
        return $CustomHome
    }
    $localVdj = Join-Path $env:LOCALAPPDATA "VirtualDJ"
    $docsVdj = Join-Path ([Environment]::GetFolderPath("MyDocuments")) "VirtualDJ"
    $userDocsVdj = Join-Path $env:USERPROFILE "Documents\VirtualDJ"

    foreach ($cand in @($localVdj, $docsVdj, $userDocsVdj)) {
        if ($cand -and (Test-Path -LiteralPath $cand)) {
            return $cand
        }
    }
    return $localVdj
}

$vdjHome = Resolve-VDJHome -CustomHome $OverrideHome
$settingsPath = Join-Path $vdjHome "settings.xml"

$exeCandidates = @(
    "C:\Program Files\Atomix\Virtual DJ\virtualdj.exe",
    "C:\Program Files\VirtualDJ\VirtualDJ.exe",
    "C:\Program Files (x86)\Atomix\Virtual DJ\virtualdj.exe",
    "C:\Program Files (x86)\VirtualDJ\VirtualDJ.exe"
)
$exePath = $exeCandidates | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1

$build = $null
if (Test-Path -LiteralPath $settingsPath) {
    try {
        [xml]$sx = Get-Content -LiteralPath $settingsPath -Raw
        $buildNode = $sx.SelectSingleNode("//lastUsedBuild")
        if ($buildNode) { $build = $buildNode.InnerText }
    } catch {
        $build = $null
    }
}

$procs = @(Get-Process -Name "*virtualdj*" -ErrorAction SilentlyContinue)
$isRunning = ($procs.Count -gt 0)

[PSCustomObject]@{
    VDJHome        = $vdjHome
    HomeExists     = (Test-Path -LiteralPath $vdjHome)
    SettingsPath   = $settingsPath
    SettingsExists = (Test-Path -LiteralPath $settingsPath)
    ExePath        = $exePath
    LastUsedBuild  = $build
    IsRunning      = $isRunning
    RunningPids    = ($procs | ForEach-Object { $_.Id }) -join ","
}
