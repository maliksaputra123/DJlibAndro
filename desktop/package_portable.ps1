# package_portable.ps1
# Bundles dist/DJCrate into a clean portable zip with Create-Shortcut.ps1 per Gate G6.
$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$distDir = Join-Path $scriptDir "dist\DJCrate"
$zipPath = Join-Path $scriptDir "dist\DJCrate-portable.zip"
$shortcutScript = Join-Path $scriptDir "..\scripts\desktop\Create-Shortcut.ps1"

if (-not (Test-Path $distDir)) {
    Write-Error "dist\DJCrate does not exist. Run desktop\build.ps1 first."
    exit 1
}

Write-Host "Packaging DJ Crate portable distribution..." -ForegroundColor Cyan

# Copy Create-Shortcut.ps1 into the portable folder
if (Test-Path $shortcutScript) {
    Copy-Item -Force $shortcutScript (Join-Path $distDir "Create-Shortcut.ps1")
    Write-Host "Copied Create-Shortcut.ps1 into bundle" -ForegroundColor Green
}

# Remove existing zip if present
if (Test-Path $zipPath) {
    Remove-Item -Force $zipPath
}

# Compress
Compress-Archive -Path "$distDir\*" -DestinationPath $zipPath -Force
$zipSize = (Get-Item $zipPath).Length
$zipSizeMB = [math]::Round($zipSize / 1MB, 2)

Write-Host "Portable package created at: $zipPath ($zipSizeMB MB)" -ForegroundColor Green
