# Metrik Pengujian & Baseline Terukur (METRICS.md)

Terakhir diperbarui: 2026-11-11 (Siklus 4)
Aturan: `C30` (emulator `gfxinfo` berlabel `INFORMATIONAL / EMULATOR-NOT-VALID-FOR-TARGET`, hardware fisik `PHY-J7` terpisah berstatus `PENDING-PHY`), `X2` (worst-child roll-up), `X3` (hanya nama tes aktual di codebase).

---

## 1. Suite Pengujian Otomatis (Terverifikasi Siklus 4)

| Suite | Status | Jumlah Berkas | Total Tes | Hasil Run Terakhir |
|---|---|---|---|---|
| **JVM Unit Tests (`testDebugUnitTest`)** | **PROVEN** | `56` XML suites | **`409`** | **409 lulus, 0 gagal, 0 dilewati** (termasuk `LinkValidatorSecurityTest`, `VerticalSeamI1ToI8Test`, `PlaybackControllerTest`, `TrackPlaybackLauncherTest`, `SoundCloudFriendlyErrorTest`) |
| **Desktop Python Tests (`desktop/tests`)** | **PROVEN** | `6` modul tes | **`63`** | **62 lulus, 1 dilewati (`desktop/tests/test_crate_file.py::TestCrateFile::test_t5_tagged_if_available`), 0 gagal** (`6.504s`, termasuk `test_crate_title_css_wraps_long_spaceless_names` & live Edge WebView2 `TestSecurityW7`) |
| **Connected Instrumented (`AVD-J7` API 27)** | **PROVEN** | `9` file `androidTest` | **`26`** | **26 lulus, 0 gagal, 0 dilewati** (meliputi `InboxRecompositionTest` 2, `PlaybackServiceControlsTest` 1, `VerticalSeamInstrumentedTest` 2, `PlaybackShuffleInstrumentedTest` 7, `MainScreenTest` 3, `MyTagSheetRestorationTest` 1, `MyTagWizardRapidTapTest` 3, `SwipeSelectRowTest` 2, `EmulatorGuardEmpiricalChallengeTest` 5) |
| **Connected Instrumented (`AVD-36` API 36)** | **PROVEN** | `9` file `androidTest` | **`26`** | **26 lulus, 0 gagal, 0 dilewati** (paritas penuh API 27 & API 36) |
| **Android Lint (`lintDebug`)** | **PROVEN** | `app/build/reports/lint-results-debug.xml` | - | **`0` error, `54` warning** (`0377846`..HEAD) |

---

## 2. Metrik String, Keamanan & Lokalisasi (`audit_f7_strings.py`)

| Metrik | Nilai Terukur Siklus 4 | Catatan / Jalur Bukti |
|---|---|---|
| **Total entri di `app/src/main/res/values/strings.xml`** | **`212`** | **`208` `<string>` + `4` `<plurals>`** (`track_count`, `link_count`, `inbox_moved_count`, `crate_exported_count`) |
| **String Tak Terpakai (`unused`)** | **`0`** | Diverifikasi `python scripts/audit_f7_strings.py` |
| **File & Sink Diperiksa (`audit_f7_strings.py`)** | `60` file (`14,040` baris), `644` sink UI | `*ViewModel.kt` **tidak lagi dikecualikan** (`5f317b8`); pelanggaran = **`0`** |
| **Wizard MyTag Bahasa Indonesia (`KM-01` / C13)** | `42` teks beku (`33` pertanyaan + `1` catatan + `4` pasangan Energi) | Di `MyTagRules.kt` & `MyTagValues.kt`, menunggu keputusan `KM-01` |
| **Detector Penulisan (`avoid-ai-writing/detector/patterns.js`)** | Score **`0` (`Clean`, `0 P0/P1/P2`)** | Diuji di `19` string `strings.xml` + teks HTML Desktop (`k4_writing_calibration.md`) |

---

## 3. Metrik Upgrade & Lifecycle Emulator (`AVD-J7` & `AVD-36` - `INFORMATIONAL` untuk GPU)

| Skenario | Nilai Terukur | Lingkungan & Klasifikasi | Bukti |
|---|---|---|---|
| **I12 In-Place Upgrade `v1.5.0 (21) -> v1.6.0 (22)`** | 8 tabel data + user settings **100% SHA-256 match**, `PRAGMA integrity_check=ok`, `PRAGMA foreign_key_check=[]`, 0 crash/ANR | `AVD-J7` (`emulator-5554`, Room v5 `djlibandro.db`) | `_uji_adb/total_audit/2026-11-11/seams/I12_upgrade_avdj7.log` |
| **REL-2 RC Release `v1.6.0 (24)` & Upgrade `v1.5.0 (21) -> v1.6.0 (24)`** | APK `3,718,884` B (`b1f2085c...`), `apksigner` v2 valid, ARM-only (`arm64-v8a`, `armeabi-v7a`), `0` seeder/debug di DEX, upgrade `install -r` di `AVD-36` + smoke tab Inbox/Queue/Library `CRASHES_FOUND=0` | Build Release R8 (`versionCode 24`) + `AVD-36` (`emulator-5554`) | `_uji_adb/total_audit/2026-11-11/release/release_apk_verify_build24.log`, `avd36_release_upgrade_smoke_build24.log`, `mapping-v1.6.0-build24.txt`, `avd36_v160_build24_release.png` |
| **I11 Lifecycle Stress (`HOME` + `trim COMPLETE` + `SIGKILL` + Rotasi)** | Cold relaunch `PID 4533->5775` (`AVD-J7`) & `11993->12060` (`AVD-36`), `CRASHES_FOUND=0` | `AVD-J7` & `AVD-36` | `_uji_adb/total_audit/2026-11-11/seams/I11_lifecycle_*.log` |
| **W1 Diagnostik `AVD-J7` (3.000 trek seeded)** | Inbox Run 1 `97.34%` (p50 `65ms`), Run 2 `96.53%` (p50 `61ms`), 20x swipe `96.01%` (p50 `65ms`), Queue `92.26%`, Library `95.78%` | `AVD-J7` (**`INFORMATIONAL / EMULATOR-NOT-VALID-FOR-TARGET`** - software x86 SwiftShader) | `_uji_adb/total_audit/2026-11-11/U4/AVDJ7_w1_postfix_gfxinfo.txt` |
| **Desktop WebView2 Layout (`DJCrate.exe`)** | Bundle `40.23 MB`, Zip `18.96 MB` (`19,885,241` B, SHA-256 `7f40e07e...`), `tracksScrollWidth == tracksClientWidth` di `800/1080/2560px` & zoom `1.5x/2.0x` | Windows 11 x64 | `_uji_adb/total_audit/2026-11-11/desktop/w11_ui_metrics.json` |

---

## 4. Metrik Perangkat Fisik `PHY-J7` (`3300dae0968f937b`)

Seluruh item target perangkat keras di HP fisik Samsung Galaxy J7 Prime berstatus **`PENDING-PHY`** selama Siklus 4 karena perangkat fisik terputus (Charter C30):
- Target jank W1 rilis `v1.6.0 (24)` (`<= 5,0%` pada 3x run 20x swipe, scroll Inbox/Queue/Library/Crate/MyTag, Player, Tab switch di Mali-T830 MP1) -> **`PENDING-PHY`** (nilai historis Siklus 3 pra-perbaikan W1 tercatat di `_uji_adb/total_audit/2026-11-01/phy_j7/` dan **tidak** digeneralisasikan ke kode W1 baru).
- Benchmark main-thread & waktu shuffle 10.000 ID pada rilis `v1.6.0 (24)` di Exynos 7870 (target `<= 8 ms` main thread pasca `a89d4f6`; nilai JVM bersih pasca-`REL-2`: `1717` caller `0.89ms` / build `0.54ms` / roundTrip `2.69ms`, `10000` caller `0.12ms` / build `8.94ms` / roundTrip `10.23ms` di `DefaultDispatcher-worker-1`) -> **`PENDING-PHY`**.
- Uji baterai 30 menit `batterystats`, `meminfo` start/30-min pada biner rilis `v1.6.0 (24)`, pemutaran layar-mati 10 menit vs Smart Manager, backup `X1` manual tap sebelum `install -r`, serta ekspor live `.djcrate` -> **`PENDING-PHY`**.
- Evaluasi rasa sentuhan (*feel*, `KM-04`) -> **`PENDING-PHY` (`PERLU MALIK`)**.
