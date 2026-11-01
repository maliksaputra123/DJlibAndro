# scripts/uji_adb/assert_m1_handoff_authenticity.ps1
# Programmatic Validation Gate for Worker Handoff Report Authenticity
param(
    [string]$HandoffPath = ".agents\teamwork\worker_m1_remediation\handoff.md",
    [string]$ProofDir = "_uji_adb\total_audit\m1_proof"
)

$ErrorActionPreference = "Stop"
Write-Host "=== [PRE-HANDOFF AUTHENTICITY GATE] Inspecting: $HandoffPath ===" -ForegroundColor Cyan

# 1. Verify existence of handoff report
if (-not (Test-Path $HandoffPath)) {
    Write-Error "GATE FAILURE: Handoff report not found at $HandoffPath!"
    exit 1
}
$handoffContent = Get-Content -Path $HandoffPath -Raw

# 2. Verify physical proof files exist
$backupFile = "$ProofDir\backup_test.ab"
$logFile = "$ProofDir\m1_verification_log.txt"
$manifestFile = "$ProofDir\m1_evidence_manifest.json"

foreach ($f in @($backupFile, $logFile, $manifestFile)) {
    if (-not (Test-Path $f)) {
        Write-Error "GATE FAILURE: Required evidence file missing on disk: $f"
        exit 1
    }
}

# 3. Read physical metrics from disk
$diskLength = (Get-Item $backupFile).Length
if ($diskLength -le 1024) {
    Write-Error "GATE FAILURE: Physical backup file on disk is only $diskLength bytes (<= 1024)!"
    exit 1
}

$manifest = Get-Content -Path $manifestFile -Raw | ConvertFrom-Json
$manifestLength = $manifest.backup_file_bytes
$manifestRestored = $manifest.restored_track_count
$manifestSha256 = $manifest.backup_sha256

if ($diskLength -ne $manifestLength) {
    Write-Error "GATE FAILURE: Disk file length ($diskLength) does not match manifest length ($manifestLength)!"
    exit 1
}

# 4. Assert Handoff Report Contains EXACT Disk Length (Zero-Tolerance)
# Match patterns like "90,534 bytes" or "90534 bytes"
$normalizedDiskLength = [string]::Format("{0:N0}", $diskLength)
$regexPattern = "($diskLength|$normalizedDiskLength)\s*bytes"

if ($handoffContent -notmatch $regexPattern) {
    Write-Error "GATE FAILURE: Handoff report ($HandoffPath) DOES NOT CONTAIN the exact disk file size ($diskLength / $normalizedDiskLength bytes)! Manual fabrication detected."
    exit 1
}
Write-Host "[PASS] Handoff report byte count matches disk artifact ($diskLength bytes)." -ForegroundColor Green

# 5. Assert Handoff Report Contains Exact Restored Track Count
$trackPattern = "(\b$manifestRestored\b\s*tracks|restored track count.*?\b$manifestRestored\b)"
if ($handoffContent -notmatch $trackPattern) {
    Write-Error "GATE FAILURE: Handoff report does not state exact restored track count ($manifestRestored tracks)!"
    exit 1
}
Write-Host "[PASS] Handoff report track count matches manifest ($manifestRestored tracks)." -ForegroundColor Green

# 6. Verify Log Transcript Cleanliness
$logContent = Get-Content -Path $logFile -Raw
if ($logContent -match "TerminatingError|WriteErrorException|F2 FAILED") {
    Write-Error "GATE FAILURE: m1_verification_log.txt contains terminating errors or test failures!"
    exit 1
}
if ($logContent -notmatch "SUCCESS: M1 PRIORITY FIXES F1 & F2 FULLY VERIFIED!") {
    Write-Error "GATE FAILURE: m1_verification_log.txt does not conclude with success marker!"
    exit 1
}
Write-Host "[PASS] Verification transcript is completely clean with 0 errors." -ForegroundColor Green

Write-Host "==================================================" -ForegroundColor Green
Write-Host "PRE-HANDOFF AUTHENTICITY GATE PASSED: 100% VERIFIED!" -ForegroundColor Green
Write-Host "==================================================" -ForegroundColor Green
exit 0
