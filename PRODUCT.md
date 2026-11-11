# Product Brief - djlibandro & DJ Crate

Repository sources: [`ACUAN.md`](ACUAN.md), [`desktop/ACUAN.md`](desktop/ACUAN.md), [`PRD.md`](PRD.md).

## Overview

Personal, single-user DJ track-triage suite built for Malik:
1. **Android (`djlibandro`)**: Target hardware Samsung Galaxy J7 Prime (Android 8.1 Oreo / API 27, Exynos 7870, 3 GB RAM; `compileSdk`/`targetSdk` 36). Serverless SoundCloud `api-v2` scanning -> offline Room v5 SQLite library curation -> `.djcrate` JSON v1 export via Storage Access Framework.
2. **Desktop Companion (`DJ Crate`)**: Windows 10/11 Python 3.14 + `pywebview` (Microsoft Edge WebView2) standalone app (`DJCrate.exe`) that imports `.djcrate` files, persists opened state in `%APPDATA%\djcrate\state.json`, copies formatted rekordbox My Tag strings, and paces browser downloads safely.

## Locked Product Scope & Decisions

- **3-State Triage Pipeline**: `inbox` -> `queue` -> `library`. Bulk or link-tap triage includes immediate Undo Snackbar.
- **Frozen MyTag Wizard (`GenreWizard`, `VocalWizard`)**: Manual rule-based classification (`GENRE`, `ENERGY`, `VOCAL`, `STATUS`: `Untested`, `Tested`, `Proven`, `Flopped`) on device.
- **No Audio Feature Extraction / BPM / Key**: Permanently removed in FIX 3 (`native/` absent, no BPM/Key analyzer UI or background worker).
- **Crate Isolation**: Library Crates (`crates`, `crate_tracks`) are strictly separate from Queue Download Crates (`download_crates`, `download_crate_tracks`).
- **Language Policy**: App UI strings (`strings.xml`, `desktop/web/`) are English; technical audit and user documentation (`docs/`) are Indonesian.
- **Offline-First & Private**: Zero remote backend, zero analytics/telemetry, release keystore (`release.jks`, `keystore.properties`) kept untracked locally.
