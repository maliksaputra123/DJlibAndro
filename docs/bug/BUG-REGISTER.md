# Register Cacat & Temuan Sistem (BUG-REGISTER.md)

Terakhir diperbarui: 2026-11-11 (Siklus 4)
Penanggung Jawab: Siklus 1-4 Engineering & QA (Independen `AUDIT-A7.md` diserahkan lewat `W13`)

---

## 1. Cacat Historis B1, B2, B3 (Siklus 1-4 Terverifikasi)

| ID | Keparahan | Komponen | Akar Masalah & Remediasi | Bukti Tes Terkini | Status |
|---|---|---|---|---|---|
| **B1** | HIGH | `SwipeSelectRow.kt`, `InboxScreen.kt` | Padding list dinamis +64dp & konflik `SwipeToDismissBox` menyebabkan scroll jump saat seleksi baris. Diperbaiki via buffer `listBottomPadding` konstan + `pointerInput` custom + `CustomAccessibilityAction` (`Select`/`Deselect`), diperkuat di Siklus 4 `3104ad9` (`AU-UI-2`) dengan isolasi `playbackStatus`/`selectedIdsState` | `SwipeSelectRowTest`, `InboxRecompositionTest` (`AVD-J7` & `AVD-36` `26/26` pass); target jank `<=5%` di HP fisik **`PENDING-PHY`** | **`PENDING-PHY`** (`<=5%` target J7; **FIXED** di AVD/JVM) |
| **B2** | HIGH | `MyTagSheet.kt`, `MyTagRules.kt` | `GenreWizard`/`VocalWizard` memakai field biasa tanpa Snapshot State (`mutableStateOf`) sehingga tap 1 tidak memicu rekomposisi. Diperbaiki via `rememberGenreWizard` + `rememberSaveable` + `StepTapDebouncer` (200ms same-step / 140ms anti-bounce) + target 48dp (`MyTagSheet.kt`, `296db60`, `0cfa595`) | `MyTagWizardStateTest`, `MyTagWizardRapidTapTest`, `MyTagSheetRestorationTest` (`AVD-J7` & `AVD-36` `26/26` pass) | **FIXED (PROVEN)** |
| **B3** | LOW | `Navigation.kt:234-241`, `InboxScreen.kt:500-506` | Intent browser eksternal menelan error diam-diam; diperbaiki dengan `try/catch` + `Toast` ramah (`R.string.player_unable_open_link`), string diekstrak bersih di `W4` | `audit_f7_strings.py` (`0` violations) | **FIXED (PROVEN)** |

---

## 2. Register Temuan & Perbaikan Siklus 4 (`AU-<layer>-<n>`)

| ID | Keparahan | Kelas | Lokasi | Deskripsi & Dampak | Bukti / Verifikasi | Komit |
|---|---|---|---|---|---|---|
| `AU-BUILD-1` | P1 | Build / Quality Gate | `app/build.gradle.kts` | Mengaktifkan kembali Android Lint secara nyata; menormalkan status lint `0 error` sebelum build | `.\gradlew :app:lintDebug` (`0` error, `54` warning) | `0377846` |
| `AU-COPY-1` | P2 | Localization | `strings.xml`, UI components | Ekstraksi & normalisasi awal string Inggris UI | `audit_f7_strings.py` | `2fa89c0` |
| `AU-UI-1` | P1 | Flaky Test / Timing | `MyTagWizardRapidTapTest` | Perbaikan stabilitas test rapid-tap wizard agar tidak flake di emulator lambat | `connectedDebugAndroidTest` `26/26` pass | `9e4149f` |
| `AU-BUILD-2` | **P0/P1** | Manifest Security (`DR-001`) | `AndroidManifest.xml:33` | `PlaybackService` `android:exported="true"` diubah ke `false` menutup bind komponen eksternal | `PlaybackServiceControlsTest` di `AVD-J7` & `AVD-36` | `ab93d10` |
| `AU-PLAY-1` | **P1** | Main-Thread Blocking | `PlaybackContext.kt`, `ShuffleOrder.kt` | Shuffle bag & toggle 10.000 ID berjalan di Main thread (`67.30 ms` di Exynos J7); dipindah ke `Dispatchers.Default` lewat `prepareStart`/`prepareToggle` | `PlaybackControllerTest`, `ShuffleOrderTest` | `a89d4f6` |
| `AU-UI-2` | **P1** | Perf / Recomposition | `InboxScreen.kt`, `QueueScreen.kt`, `LibraryScreen.kt`, `TrackWithLinks.kt`, `AudioActivityIndicator.kt`, `baseline-prof.txt` | Isolasi `playbackStatus` & `selectedIdsState`, `@Immutable` agar 10 tick progres = `0` rekomposisi baris Inbox; perluas Baseline Profile | `InboxRecompositionTest` (`AVD-J7` & `AVD-36`), `AVDJ7_w1_postfix_gfxinfo.txt` | `3104ad9` |
| `AU-COPY-2` | **P1** | Copy & String Audit Integrity | `audit_f7_strings.py`, `SoundCloudUrlHelper.kt`, `SourcesViewModel.kt`, `LibraryViewModel.kt`, `CratesViewModel.kt`, `AppContainer.kt` | `*ViewModel.kt` ternyata dikecualikan dari `audit_f7_strings.py` sehingga "0 hardcoded" Siklus 3 palsu. Pengecualian dicabut + 12 error string dipindah ke `strings.xml` (`212` total pasca `84455f6`) | `audit_f7_strings.py` (`60` file, `644` sinks, `0` pelanggaran) | `5f317b8`, `84455f6` |
| `AU-SEC-1` | **P0** | Security (SSRF + Desktop XSS + Path Safety) | `LinkValidator.kt`, `desktop/web/{index.html,app.js}`, `desktop/app/{main.py,core/crate_file.py,core/store.py}` | Penutupan total SSRF (`SafeDns`, literal IP hex/dec/oct/v6, redirect loop check, cap 64KB), CSP ketat WebView2, 0 `.innerHTML`, kedalaman JSON `<=64`, thread-safe atomic `state.json`, path traversal check `import/rename/list`, `SingleInstanceGuard` mutex | `LinkValidatorSecurityTest`, `desktop/tests/test_security_w7.py` (`test_live_webview2_hostile_fixture_renders_inert_text_and_zero_api_calls`) | `21e3781` |
| `AU-DESK-1` | **P1** | Desktop Responsive Layout | `desktop/web/style.css`, `Create-Shortcut.ps1`, `test_crate_file.py` | Tangkapan `w11_800.png` mengungkap `.track-info` kolaps ke `0px` + scroll horizontal di lebar `800px`; diperbaiki via `min-width: 0` + media queries `1020px`/`680px` | `w11_{800,1080,2560}.png`, `w11_ui_metrics.json`, `63` desktop tests (`62` pass, `1` skip) | `40a6db4` |
| `AU-SEAM-1` | **P1** | Real UI Bugs Caught by Seam Tests (`InboxScreen`, `SettingsScreen`) | `InboxScreen.kt:591`, `SettingsScreen.kt:120,180`, `CrashLogger.kt`, `SEAMS-I1-I12.md`, `verify_cited_tests.py` | (1) `InboxBottomOverlays` memakai `rememberCoroutineScope()` lokal di `!isTracksEmpty` sehingga memindahkan track terakhir menghilangkan Snackbar Undo; (2) `SettingsScreen` missing `weight(1f)` mendorong `Switch` ke luar layar pada `fontScale = 1.5f`; (3) Menghapus 5 nama tes fiktif Siklus 3 via `verify_cited_tests.py` | `VerticalSeamI1ToI8Test` (`6/6`), `VerticalSeamInstrumentedTest` (`AVD-J7` & `AVD-36` `26/26`), `I12_upgrade_avdj7.log` SHA-256 100% match | `477cf7a` |
| `AU-W9-1` | P2 | Skill Adaptation & Calibration | `DESIGN.md`, `PRODUCT.md`, `CONFLICTS.md`, `SKILLS.md`, `verify_comment_only_diff.py` | Adaptasi `semua` (`K0-K7`), kalibrasi `patterns.js` (`0 Clean` di 19 strings), `avdj7_screen*.png`, konfirmasi hook `N/A - no hook for this harness` | `k4_*` artifacts, `DOC-1` | `0967b52` |
| `AU-CM-1` | P3 | Code Comment Hygiene | `StreamResolver.kt`, `DjRepository.kt`, `SettingsScreen.kt`, `desktop/web/app.js` | Pembersihan komentar `Step 1..4:`, `Section 1..3:`, dan label echo tanpa menyentuh baris kode eksekusi | `verify_comment_only_diff.py` (`25` comment lines, `0` violations), `409` JVM + `63` Desktop pass | `cfabc69` |
| `AU-1` | **P0/P1** | SSRF Custom Client, S11 Auto-Skip/Stop & Epoch Concurrency | `LinkValidator.kt`, `PlaybackContext.kt`, `ShuffleOrder.kt`, `TrackPlaybackLauncher.kt`, `Navigation.kt`, `AudioPreviewPlayer.kt` | Membungkus DNS custom `OkHttpClient` ke `SafeDns`, menjaga counter error `ShuffleOrder.next()`, retry track error, auto-skip & stop 3 kegagalan beruntun S11, guard epoch `PlaybackContext` | `LinkValidatorSecurityTest` (`10/10`), `PlaybackControllerTest` (`12/12`), `TrackPlaybackLauncherTest` (`5/5`), `AudioPreviewPlayerTest` (`11/11`) | `84455f6` |
| `AU-2` / `AU-3` | **P1** | MyTag Restoration/Bounce, Color Tokens, Desktop Wrap & X3 Audit | `MyTagSheet.kt`, `Color.kt`, `QueueScreen.kt`, `desktop/web/style.css`, `verify_cited_tests.py`, `ShuffleOrder.kt` | `rememberSaveable` pada `MyTagSheet` + `StepTapDebouncer` (200ms same-step / 140ms anti-bounce) + >= 48dp touch bounds, sentralisasi token `Color.kt`, `QueueScreen` pill `sizeIn`, `.crate-title` wrap, penguatan X3 notasi `#method` & paket lengkap, optimasi `LongArray` `spreadArtists` (`8.94 ms` 10k) | `MyTagSheetRestorationTest`, `MyTagWizardRapidTapTest` (`26/26` AVD-J7/36), `DesignTokensTest`, `409` JVM, `63` Desktop, `verify_cited_tests.py` GREEN | `296db60`, `0cfa595` |

---

## 3. Batasan Perangkat Keras Terbuka (`C30`)

- **GPU Mali-T830 MP1 & Exynos 7870 (`PHY-J7`):** Seluruh target metrik jank rilis (`<= 5,0%`), benchmark shuffle `<= 8 ms` main thread pada hardware nyata, pemutaran layar mati 10 menit terhadap Smart Manager Samsung, serta ekspor langsung `.djcrate` dari HP ke PC tetap berstatus **`PENDING-PHY`** hingga perangkat fisik `3300dae0968f937b` terhubung kembali.
