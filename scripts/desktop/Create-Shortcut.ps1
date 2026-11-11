# Create-Shortcut.ps1
# Creates a Windows Desktop shortcut for DJ Crate portable distribution.
param(
    [string]$TargetPath = "$PSScriptRoot\..\..\desktop\dist\DJCrate\DJCrate.exe",
    [string]$ShortcutName = "DJ Crate.lnk",
    [string]$ShortcutDir = [Environment]::GetFolderPath("Desktop")
)

$ErrorActionPreference = "Stop"

$resolvedTarget = Resolve-Path $TargetPath -ErrorAction SilentlyContinue
if (-not $resolvedTarget) {
    # Fallback to local DJCrate.exe if run from inside the dist folder
    if (Test-Path "$PSScriptRoot\DJCrate.exe") {
        $resolvedTarget = (Resolve-Path "$PSScriptRoot\DJCrate.exe").Path
    } else {
        Write-Error "DJCrate.exe target not found at: $TargetPath"
        exit 1
    }
} else {
    $resolvedTarget = $resolvedTarget.Path
}

if (-not (Test-Path $ShortcutDir)) {
    New-Item -ItemType Directory -Path $ShortcutDir -Force | Out-Null
}
$shortcutFilePath = Join-Path $ShortcutDir $ShortcutName

$wscriptShell = New-Object -ComObject WScript.Shell
$shortcut = $wscriptShell.CreateShortcut($shortcutFilePath)
$shortcut.TargetPath = $resolvedTarget
$shortcut.WorkingDirectory = Split-Path $resolvedTarget
$shortcut.Description = "DJ Crate - Portable Audio Curation for DJs"
$shortcut.Save()

Write-Host "Shortcut created successfully at: $shortcutFilePath" -ForegroundColor Green
Write-Host "Target: $resolvedTarget" -ForegroundColor Cyan
