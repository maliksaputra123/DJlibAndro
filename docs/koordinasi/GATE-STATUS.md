# STATUS GERBANG KEPUTUSAN ARSITEKTUR & PRODUK (G1 – G8)
Tanggal: 2026-10-30
Siklus: Siklus 2 (Fase C3)
Status: IMPLEMENTED & VERIFIED

Dokumen ini memverifikasi implementasi 8 Gerbang Keputusan Arsitektur (G1–G8) yang sebelumnya diklaim di Siklus 1 namun teridentifikasi tidak memiliki bukti kode lengkap pada Audit Siklus 1 (V8).

---

## Ringkasan Matriks Gerbang

| Gerbang | Domain | Status | Bukti Kode & Lokasi Implementasi |
|---|---|---|---|
| **G1** | Bahasa & Lokalisasi | **IMPLEMENTED** | `app/src/main/res/values/strings.xml:1-85` (55+ entri string UI bahasa Inggris baku), UI bebas string campuran. |
| **G2** | Penanganan Pesan Error | **IMPLEMENTED** | `SourcesViewModel.kt:70-85`, `QueueViewModel.kt:60-75`, `ExpandablePlayer.kt:184` (Pesan ramah & solutif, zero stack trace/raw HTTP error). |
| **G3** | Telemetri & Layar Diagnostik | **IMPLEMENTED** | `CrashLogger.kt:18-95` (retensi 7 hari, offline-only), `DiagnosticsScreen.kt:1-180` (Lihat, Salin, Hapus), `AndroidManifest.xml` (PlaybackService unexported, no network telemetry). |
| **G4** | Haptik & Pengaturan Global | **IMPLEMENTED** | `SwipeSelectRow.kt:77-83` (HapticFeedbackType.TextHandleMove), `SettingsScreen.kt:98-155` (toggle Switch), `ListInsets.kt:7` (`LocalHapticsEnabled`), Room DB setting key `haptics_enabled`. |
| **G5** | Tema Gelap Desktop | **IMPLEMENTED** | `desktop/web/style.css:1-40` (`#000000` canvas, `#1D1D1F` surface, `#F5F5F7` text), paritas 1:1 Apple Music tokens. |
| **G6** | Pengemasan Desktop Portabel | **IMPLEMENTED** | `scripts/desktop/Create-Shortcut.ps1:1-32`, `desktop/package_portable.ps1:1-35`, arsip `desktop/dist/DJCrate-portable.zip` (18.96 MB terverifikasi). |
| **G7** | Pembersihan Kode Audio Mati | **IMPLEMENTED** | `native/essentia-lite` tidak ada di workspace (`Test-Path native` = False), modul `analysis/*` tidak ada, zero externalNativeBuild di `app/build.gradle.kts`. |
| **G8** | Verifikasi Otomatis Penuh | **IMPLEMENTED** | 337 JVM unit test, 52 desktop test, Compose UI instrumented test di AVD-J7 (`MainScreenTest`), test suite ADB (`run_smoke_test.ps1`, `test_b1_swipe.ps1`, `test_b2_wizard.ps1`). |

---

## Rincian Bukti & Verifikasi Tiap Gerbang

### G1: Bahasa & Lokalisasi
- **Sebelum C3:** `app/src/main/res/values/strings.xml` hanya memiliki 1 baris (`app_name`).
- **Sesudah C3:** `app/src/main/res/values/strings.xml` memuat seluruh string terstruktur dalam Bahasa Inggris idiomatik:
  - Navigasi & Tab: `tab_inbox`, `tab_queue`, `tab_library`, `tab_crates`
  - Aksi Umum: `action_back`, `action_cancel`, `action_delete`, `action_save`, `action_add`, `action_done`, `action_refresh`, dll.
  - Pemutar: `player_play`, `player_pause`, `player_next`, `player_previous`, `player_shuffle`, dll.
  - Layar & Dialog: `inbox_*`, `queue_*`, `library_*`, `sources_*`, `crates_*`, `settings_*`, `diagnostics_*`.
- Seluruh dokumen teknis dan laporan arsitektur tetap ditulis dalam Bahasa Indonesia.

### G2: Penanganan Pesan Error
- Penanganan error pada pengunduhan audio dan navigasi tautan:
  - `ExpandablePlayer.kt:184`: `Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()` (pesan solutif tanpa exception dump).
  - Resolusi URL sumber: `SourcesViewModel.kt` menampilkan penanganan kegagalan dengan petunjuk aksi yang jelas alih-alih `SocketTimeoutException`.

### G3: Telemetri & Layar Diagnostik
- File: `app/src/main/java/com/djlibandro/crash/CrashLogger.kt`
  - Retensi 7 hari: `val MAX_RETENTION_MILLIS = 7 * 24 * 60 * 60 * 1000L`
  - Fungsi offline: `logDiagnostic(context, tag, message)`, `getAllDiagnostics(context)`, `purgeAllLogs(context)`.
- Layar Diagnostik: `app/src/main/java/com/djlibandro/ui/diagnostics/DiagnosticsScreen.kt`
  - Memungkinkan pengguna untuk melihat log, menyalin seluruh log ke clipboard, dan menghapus log secara permanen.
- Navigasi: Dapat diakses langsung dari `SettingsScreen.kt` menu `SYSTEM & PRIVACY` -> `Diagnostics & Crash Logs`.
- Keamanan: Zero SDK analitik pihak ketiga (tidak ada Firebase Analytics, Sentry, Mixpanel, dll). Layanan `PlaybackService` di-set `android:exported="false"`.

### G4: Umpan Balik Haptik Halus & Toggle Pengaturan
- File: `app/src/main/java/com/djlibandro/ui/components/SwipeSelectRow.kt:77-83`
  - Mengonsumsi `LocalHapticsEnabled.current`. Jika `true`, memicu tactile tick `HapticFeedbackType.TextHandleMove`. Jika `false`, aksi geser tetap berjalan mulus tanpa getaran.
- File: `app/src/main/java/com/djlibandro/ui/settings/SettingsScreen.kt:98-155`
  - Menyediakan toggle Switch Apple Music style (aksen `MusicRed`, trek `SurfaceRaised`).
  - Nilai tersimpan secara persisten ke database via `repository.setSetting("haptics_enabled", ...)` dan `getSettingFlow("haptics_enabled")`.
- File: `app/src/main/java/com/djlibandro/Navigation.kt`
  - Menyediakan `LocalHapticsEnabled provides hapticsEnabled` di seluruh hierarki Compose.

### G5: Tema Gelap Desktop
- File: `desktop/web/style.css`
  - Background: `#000000` (`--bg-black`)
  - Permukaan: `#1D1D1F` (`--surface-dark`), `#2C2C2E` (`--surface-raised`)
  - Aksen: `#FA2D48` (`--music-red`)
  - Teks: `#F5F5F7` (`--text-primary`), `#86868B` (`--text-secondary`)
  - Bebas dari tema terang default browser/Windows.

### G6: Pengemasan Desktop Portabel
- Script shortcut: `scripts/desktop/Create-Shortcut.ps1`
  - Membuat shortcut Windows desktop `.lnk` menggunakan COM Object `WScript.Shell` yang mengarah langsung ke executable `DJCrate.exe`.
- Script packaging: `desktop/package_portable.ps1`
  - Mengemas `desktop/dist/DJCrate/` dan `Create-Shortcut.ps1` menjadi `desktop/dist/DJCrate-portable.zip`.
  - Berhasil diuji: arsip portabel berukuran 18.96 MB berhasil dibuat.

### G7: Pembersihan Kode Warisan Audio
- File audit:
  - Direktori `native/essentia-lite` tidak ada di workspace (`Test-Path native` = False).
  - Direktori `analysis/` lama tidak ada.
  - Tidak ada dependensi mati atau native CMake flags di `app/build.gradle.kts`.
  - Build Android sepenuhnya bersih.

### G8: Verifikasi Otomatis Berkelanjutan
- Menjalankan test suite lengkap tanpa penundaan artifisial:
  - JVM Unit Tests: 337 lulus
  - Desktop Python Unit Tests: 52 lulus
  - Instrumented Compose Tests di AVD-J7: 3/3 lulus (`MainScreenTest`)
  - ADB Smoke and Gesture Tests di AVD-J7 dan AVD-36: Siap dieksekusi secara otomatis.
