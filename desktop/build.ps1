# Build script for DJ Crate desktop application (PyInstaller)
$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $scriptDir

Write-Host "Building DJ Crate with PyInstaller..." -ForegroundColor Cyan

# Clean previous build artifacts
if (Test-Path "dist\DJCrate") {
    Remove-Item -Recurse -Force "dist\DJCrate"
}
if (Test-Path "build\DJCrate") {
    Remove-Item -Recurse -Force "build\DJCrate"
}

# Run PyInstaller from the spec (bundles web/ and every libcore_py module from ..\hub)
python -m PyInstaller --noconfirm --clean DJCrate.spec
if ($LASTEXITCODE -ne 0) { throw "PyInstaller failed" }

# Ensure web assets exist in output folder
if (-not (Test-Path "dist\DJCrate\web")) {
    Write-Host "Copying web folder to dist\DJCrate\web..."
    Copy-Item -Recurse -Force "web" "dist\DJCrate\web"
}

# Calculate output folder size
$distSize = (Get-ChildItem "dist\DJCrate" -Recurse | Measure-Object -Property Length -Sum).Sum
$distSizeMB = [math]::Round($distSize / 1MB, 2)

Write-Host "Build complete!" -ForegroundColor Green
Write-Host "Executable location: $scriptDir\dist\DJCrate\DJCrate.exe"
Write-Host "Bundle folder size: $distSizeMB MB"
