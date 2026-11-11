# Status Gerbang Keputusan Arsitektur & Produk (GATE-STATUS.md)

Terakhir diperbarui: 2026-11-11 (Siklus 4)
Aturan: `X2` (status roll-up mengikuti anak terburuk), `X3` (hanya sitasi tes aktual), `C30` (`PENDING-PHY` bila perangkat keras `PHY-J7` belum diuji ulang).

---

## 1. Matriks Gerbang G1-G8 & Roll-Up Fase U1-U8

| Gerbang / Fase | Domain | Status Terkini | Jalur Bukti & Fakta Kode Terverifikasi |
|---|---|---|---|
| **G1** | Bahasa & Lokalisasi UI | **`IMPLEMENTED-EXCEPT-WIZARD`** | `app/src/main/res/values/strings.xml` memuat **`212` entri (`208` `<string>` + `4` `<plurals>`)** (`0` tak terpakai, `0` pelanggaran di luar wizard per `python scripts/audit_f7_strings.py`, `60` file / `644` sink termasuk seluruh `*ViewModel.kt`). Konten `MyTagRules.kt` & `MyTagValues.kt` (`42` literal Bahasa Indonesia: `33` pertanyaan + `1` catatan + `4` pasangan Energi) menunggu persetujuan `KM-01`. |
| **G2** | Penanganan Pesan Error Ramah | **PROVEN** | `SoundCloudUrlHelper.kt` (`toFriendlyErrorRes`), `SourcesViewModel.kt`, `LibraryViewModel.kt`, `CratesViewModel.kt`, `Navigation.kt:234-241`, dan `InboxScreen.kt:500-506` mengarahkan error ke `strings.xml` (`SoundCloudFriendlyErrorTest`, `409/409` JVM lulus). *(Klaim usang `ExpandablePlayer.kt:184` Siklus 3 telah dihapus.)* |
| **G3** | Diagnostik Lokal & Privasi | **PROVEN** | `CrashLogger.kt` (retensi 7 hari deterministik diuji via `nowMillis` di `VerticalSeamI1ToI8Test.seamI8_settingsPersistenceAndCrashLoggerInjectedClockPurge`), `DiagnosticsScreen.kt` (Lihat, Salin, Purge teruji via `VerticalSeamInstrumentedTest.seamI8_I11_settingsHapticsDiagnosticsPurge_andLargeFontScaleLayout`), zero SDK telemetri eksternal, `PlaybackService` `android:exported="false"` (`AndroidManifest.xml:33`). |
| **G4** | Umpan Balik Haptik & Toggle Settings | **`PENDING-PHY`** (feel `PHY-J7`; AVD/JVM **PROVEN**) | `SwipeSelectRow.kt:56-57` (`LocalHapticsEnabled`), `SettingsScreen.kt:63,144-150` (`haptics_enabled`), perbaikan aksesibilitas `fontScale = 1.5f` (`477cf7a`), teruji di `AVD-J7` & `AVD-36` (`VerticalSeamInstrumentedTest`). Rasa haptik fisik di `PHY-J7` berstatus `PENDING-PHY`. |
| **G5** | Tema Gelap Desktop | **PROVEN** | `desktop/web/style.css` & `DESIGN.md` (`#000000`, `#1D1D1F`, `#2C2C2E`, `#FA243C`, `#30D158` live links), responsive fix 800px (`40a6db4`) & wrapping `.crate-title` (`296db60`), 0 `.innerHTML` + CSP ketat (`21e3781`), terverifikasi `w11_{800,1080,2560}.png` & `w11_ui_metrics.json`. |
| **G6** | Kemasan Portabel Desktop | **PROVEN** | `desktop/build.ps1` (`DJCrate.exe` 40.23 MB), `desktop/package_portable.ps1` (`DJCrate-portable.zip` 18.96 MB / `19,885,241` B, SHA-256 `7f40e07e...`), `scripts/desktop/Create-Shortcut.ps1` (`-ShortcutDir` diuji ke clean folder `_uji_adb/total_audit/2026-11-11/desktop/portable_clean/`). |
| **G7** | Pembersihan Kode Audio / Native Mati | **PROVEN** | `native/` & `analysis/` absen (`Test-Path native` = False), method BPM/Key mati dihapus sambil menjaga kolom SQLite Room v5. |
| **G8** | Verifikasi Otomatis & Rilis Penuh | **`PENDING-PHY`** | Software suites 100% lulus (`409` JVM + `63` Desktop [`62` pass, `1` skip] + `26/26` connected `AVD-J7` & `AVD-36` + `0` Lint error/`54` warning). Kandidat rilis **`v1.6.0 (versionCode 24)`** (`djlibandro-v1.6.0-build24-release.apk`, `3,718,884` B, SHA-256 `b1f2085c...`, v2 `apksigner verify` PASS, ARM-only `arm64-v8a`/`armeabi-v7a`, `0` class seeder/debug di DEX, mapping `61.4 MB` diarsipkan) terpasang in-place di atas `v1.5.0 (21)` pada `AVD-36` (`CRASHES_FOUND=0`). Terkendala ketiadaan HP fisik `PHY-J7` (`3300dae0968f937b`) untuk pengujian jank `<= 5%`, shuffle `<= 8ms`, 30-min `batterystats`/`meminfo`, dan tap backup `X1` (`C30`). |

---

## 2. Roll-Up Status Siklus 4 (`U2`, `U4a-U4c`, `U5`, `U6`, `U7-U8`, `W1-W14`)

- **`U2` (Baseline & Peta Sistem: Independen dari Skills):** **PROVEN** (`U2` **tidak** bergantung pada instalasi skill; baseline awal Siklus 4 dan peta sistem `docs/audit/SYSTEM-MAP.md` berdiri sendiri).
- **`U4a-U4c` (Audit Lapisan L1-L9 & Remediasi Kode):** **`PENDING-PHY`** pada hardware `PHY-J7` (roll-up X2 mengambil status terendah anak untuk L1-upgrade, L3-Smart Manager, L4/L5/L7 fisik; **PROVEN** penuh di JVM/AVD/Desktop untuk L2/L6/L9 dan **`IMPLEMENTED-EXCEPT-WIZARD`** untuk L8).
- **`U5` (Pengaturan/Diagnostik G3/G4 & Shuffle S1-S15):** **`PENDING-PHY`** pada `PHY-J7` (feel fisik G4, benchmark Exynos `<= 8 ms` main thread, dan uji layar-mati 10 menit; **PROVEN** pada JVM, `AVD-J7`, dan `AVD-36` termasuk `PlaybackServiceControlsTest` dan `PlaybackControllerTest`).
- **`U6` (Verifikasi Seam Integrasi I1-I12 & Desktop):** **`PENDING-PHY`** pada seam fisik `I3`, `I7`, `I8`, `I9`, `I11`, `I12` di `PHY-J7`; **PASS** penuh pada JVM, `AVD-J7`, `AVD-36`, dan Desktop Win11 (lihat `docs/audit/SEAMS-I1-I12.md`).
- **`U7-U8` (Dokumentasi, Kebersihan Repo, RC `v1.6.0 (24)` & Serah Terima A7):** **`PENDING-PHY`** pada verifikasi RC di HP fisik & **`PENDING-A7`** untuk penulisan `docs/koordinasi/AUDIT-A7.md` pada sesi konteks baru (`docs/koordinasi/A7-PACKET.md`); seluruh dokumen, skrip X3/X4, dan artefak build RC sudah **PROVEN**.
- **Rekonsiliasi Delta Angka dari Siklus 3:**
  - `connectedDebugAndroidTest`: Siklus 3 mengutip "15" dan "19" secara kontradiktif -> Siklus 4 memiliki **`26`** tes aktual (`9` file `androidTest`, incl. `MyTagSheetRestorationTest` & `testFastSequentialTap_acrossDifferentSteps_notSwallowed`) dan seluruh `26/26` lulus di `AVD-J7` maupun `AVD-36`.
  - `strings.xml`: Siklus 3 mengutip "91" dan "150+" secara bertentangan -> Siklus 4 memiliki tepat **`212`** entri (`208` `<string>` + `4` `<plurals>`), `0` unused, `0` pelanggaran ViewModel/UI.
  - `testDebugUnitTest`: Naik dari `381` (Siklus 3) -> `409` (Siklus 4: +`SoundCloudFriendlyErrorTest`, +`LinkValidatorSecurityTest`, +`VerticalSeamI1ToI8Test`, +`PlaybackControllerTest` off-main-thread & epoch checks, +`TrackPlaybackLauncherTest`, +`MyTagWizardStateTest` debouncer).
  - `desktop/tests`: Naik dari `52` (Siklus 3) -> **`63`** (`62` pass, `1` skip `test_t5_tagged_if_available`, mencakup `test_security_w7.py` + `test_seams_i9_i10.py` + CSS `.crate-title` wrap).
