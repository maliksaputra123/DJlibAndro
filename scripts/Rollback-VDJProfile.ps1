<#
.SYNOPSIS
Mengembalikan konfigurasi VirtualDJ dari backup penuh sebelum import/modifikasi.
Mendukung -WhatIf, -BackupPath, dan -TargetVDJHome (untuk uji rollback).
#>
[CmdletBinding(SupportsShouldProcess = $true)]
param(
    [string]$BackupPath = "",
    [string]$TargetVDJHome = "",
    [string]$BackupRoot = (Join-Path $env:USERPROFILE "Documents\VDJ-Backups")
)

$ErrorActionPreference = "Stop"
$detectScript = Join-Path $PSScriptRoot "Detect-VDJHome.ps1"

$info = & $detectScript -OverrideHome $TargetVDJHome
if ($info.IsRunning -and -not $TargetVDJHome) {
    throw "VirtualDJ sedang berjalan (PID: $($info.RunningPids)). Tutup VirtualDJ terlebih dahulu sebelum Rollback."
}

$vdjHome = $info.VDJHome
if (-not $BackupPath) {
    if (-not (Test-Path -LiteralPath $BackupRoot)) {
        throw "Folder backup '$BackupRoot' tidak ditemukan."
    }
    $latest = Get-ChildItem -LiteralPath $BackupRoot -Directory | Sort-Object LastWriteTime, Name -Descending | Select-Object -First 1
    if (-not $latest) {
        throw "Tidak ada subfolder backup di '$BackupRoot'."
    }
    $BackupPath = $latest.FullName
}

if (-not (Test-Path -LiteralPath $BackupPath)) {
    throw "BackupPath tidak ditemukan: '$BackupPath'"
}

Write-Output "Sumber Rollback : $BackupPath"
Write-Output "Target VDJ Home : $vdjHome"

# Restore settings.xml
$bakSettings = Join-Path $BackupPath "settings.xml"
$dstSettings = Join-Path $vdjHome "settings.xml"
if (Test-Path -LiteralPath $bakSettings) {
    if ($PSCmdlet.ShouldProcess($dstSettings, "Pulihkan settings.xml dari backup")) {
        Copy-Item -LiteralPath $bakSettings -Destination $dstSettings -Force
    }
}

# Restore Mappers, Pads, Skins, Devices (exact mirror of backup for these config folders; never touches database/Cache/Backup)
foreach ($sub in @("Mappers", "Pads", "Skins", "Devices")) {
    $bakSub = Join-Path $BackupPath $sub
    $dstSub = Join-Path $vdjHome $sub
    if (-not (Test-Path -LiteralPath $bakSub)) { continue }

    if ($PSCmdlet.ShouldProcess($dstSub, "Pulihkan isi folder '$sub' dari backup")) {
        if (Test-Path -LiteralPath $dstSub) {
            Get-ChildItem -LiteralPath $dstSub -Force | ForEach-Object {
                Remove-Item -LiteralPath $_.FullName -Recurse -Force
            }
        } else {
            New-Item -ItemType Directory -Path $dstSub -Force | Out-Null
        }
        Get-ChildItem -LiteralPath $bakSub -Force | ForEach-Object {
            Copy-Item -LiteralPath $_.FullName -Destination (Join-Path $dstSub $_.Name) -Recurse -Force
        }
    }
}

Write-Output "Rollback selesai."
