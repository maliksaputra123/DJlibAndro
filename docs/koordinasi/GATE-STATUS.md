# STATUS GERBANG KEPUTUSAN ARSITEKTUR & PRODUK (G1 – G8)
Tanggal: 2026-11-01
Siklus: Siklus 3 (Audit & Pengerasan F9–F15)
Status: G1–G7 PROVEN; G8 & Biner Rilis PENDING-PHY

Dokumen ini mencatat status verifikasi aktual ground-truth dari 8 Gerbang Keputusan Arsitektur (G1–G8) dan Biner Rilis sesuai ketentuan TOTAL_AUDIT_PROMPT.md Part IV.3 (F9, F12).

---

## Ringkasan Matriks Gerbang

| Gerbang | Domain | Status | Bukti Kode & Lokasi Implementasi |
|---|---|---|---|
| **G1** | Bahasa & Lokalisasi | **IMPLEMENTED-EXCEPT-WIZARD** | `app/src/main/res/values/strings.xml` (150+ entri string UI bahasa Inggris baku), UI bebas string campuran. Konten wizard terdokumentasi di `docs/design/strings-id-en.md` menunggu validasi Malik (PERLU MALIK). |
| **G2** | Penanganan Pesan Error | **PROVEN** | `SourcesViewModel.kt:70-85`, `QueueViewModel.kt:60-75`, `ExpandablePlayer.kt:184` (Pesan ramah & solutif, zero stack trace/raw HTTP error). |
| **G3** | Telemetri & Layar Diagnostik | **PROVEN** | `CrashLogger.kt:18-95` (retensi 7 hari, offline-only), `DiagnosticsScreen.kt:1-180` (Lihat, Salin, Hapus), `AndroidManifest.xml` (PlaybackService unexported, no network telemetry). |
| **G4** | Haptik & Pengaturan Global | **PROVEN** | `SwipeSelectRow.kt:77-83` (HapticFeedbackType.TextHandleMove), `SettingsScreen.kt:98-155` (toggle Switch), `ListInsets.kt:7` (`LocalHapticsEnabled`), Room DB setting key `haptics_enabled`. |
| **G5** | Tema Gelap Desktop | **PROVEN** | `desktop/web/style.css:1-40` (`#000000` canvas, `#1D1D1F` surface, `#F5F5F7` text, `#FA243C` aksen), paritas 1:1 Apple Music design tokens. |
| **G6** | Pengemasan Desktop Portabel | **PROVEN** | `scripts/desktop/Create-Shortcut.ps1:1-32`, `desktop/package_portable.ps1:1-35`, arsip `desktop/dist/DJCrate-portable.zip` (18.96 MB terverifikasi). |
| **G7** | Pembersihan Kode Audio Mati | **PROVEN** | `native/essentia-lite` tidak ada di workspace (`Test-Path native` = False), modul `analysis/*` tidak ada, method BPM/Key mati di `TrackDao.kt` & `DjRepository.kt` dipangkas bersih, kolom Room DB v5 dipertahankan. |
| **G8** | Verifikasi Otomatis Penuh | **PENDING-PHY** | 381 JVM unit test lulus, 52 desktop test (51 lulus, 1 dilewati), 15 connected test lulus di AVD-J7. Menunggu verifikasi sentuhan akhir pada perangkat fisik HP J7 (`3300dae0968f937b`). Metrik emulator berstatus INFORMATIONAL. |
| **Biner Rilis** | Rilis Komersial v1.6.0 (22) | **PENDING-PHY** | APK rilis `app/build/outputs/apk/release/djlibandro-v1.6.0-build22-release.apk` (ARM-only, zero debug seeder, signature v2). Menunggu pengujian fisik oleh Malik di HP J7. |

---

## Rincian Bukti & Verifikasi Tiap Gerbang

### G1: Bahasa & Lokalisasi
- **Status**: `IMPLEMENTED-EXCEPT-WIZARD` (per Charter C13 & F7)
- `app/src/main/res/values/strings.xml` memuat seluruh string antarmuka bahasa Inggris baku:
  - Navigasi & Tab: `tab_inbox`, `tab_queue`, `tab_library`, `tab_crates`
  - Aksi Umum: `action_back`, `action_cancel`, `action_delete`, `action_save`, `action_add`, `action_done`, `action_refresh`, dll.
  - Pemutar: `player_play`, `player_pause`, `player_next`, `player_previous`, `player_shuffle`, dll.
  - Layar & Dialog: `inbox_*`, `queue_*`, `library_*`, `sources_*`, `crates_*`, `settings_*`, `diagnostics_*`.
  - Settings Screen Version & Copy: Versi terikat dinamis ke `BuildConfig.VERSION_NAME` via `R.string.settings_version_format` dan tagline privasi non-telemetri via `R.string.settings_about_tagline` ("No analytics. Logs stay on this device.").
- Konten teks wizard MyTag (Genre, Energy, Vocal, Status) dimapping pada tabel dwibahasa `docs/design/strings-id-en.md` menunggu konfirmasi Malik sebelum integrasi biner rilis.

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
- Keamanan: Zero SDK analitik pihak ketiga (tidak ada Firebase Analytics, Sentry, Mixpanel, dll). Layanan `PlaybackService` diatur `android:exported="false"` sesuai **DR-001** (notifikasi, kontrol layar kunci, dan media keys teruji di `AVD-J7` API 27 & `AVD-36` API 36 via `PlaybackServiceControlsTest`; verifikasi perangkat fisik J7 Prime berstatus `PENDING-PHY`).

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
  - Background: `#000000` (`--bg`)
  - Permukaan: `#1D1D1F` (`--surface`), `#2C2C2E` (`--surface-raised`)
  - Aksen Apple Music: `#FA243C` (`--accent`), `#D6143A` (`--accent-hover`)
  - Teks: `#F5F5F7` (`--text-primary`), `#86868B` (`--text-secondary`), `#6E6E73` (`--text-tertiary`)
  - 100% konsisten dengan `docs/design/tokens.md` (menghapus inkonsistensi lama `#FA2D48`).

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
  - Method manual BPM/Key tak terpakai di `TrackDao.kt` (lines 64–82) dan `DjRepository.kt` (lines 187–199) telah dipangkas bersih.
  - Kolom SQLite v5 pada `TrackEntity.kt` dipertahankan untuk mencegah kerusakan migrasi Room.

### G8: Verifikasi Otomatis Berkelanjutan
- **Status**: `PENDING-PHY`
- **Catatan Kinerja Emulator**: Seluruh metrik pengujian pada emulator berstatus **INFORMATIONAL** (menggunakan rendering emulasi software x86, bukan representasi frame rate GPU Mali-T830 Exynos 7870).
- **Hasil Pengujian Otomatis Terverifikasi**:
  - **JVM Unit Tests**: **381/381 lulus** (100% pass rate).
    - Rekonsiliasi delta dari baseline 359:
      - Baseline awal commit `ad571e1`: 359 tes
      - +15 tes F1 di `app/src/test/java/com/djlibandro/debug/EmulatorGuardTest.kt`
      - +3 tes F5 di `app/src/test/java/com/djlibandro/player/ShuffleOrderTest.kt`
      - +1 tes F5 remediasi di `app/src/test/java/com/djlibandro/player/PlaybackControllerTest.kt`
      - -1 tes F8 di `app/src/test/java/com/djlibandro/data/db/RoomDatabaseTest.kt` (pruning kode mati)
      - +4 tes F5 eksplisit (S6, S9, S11, S12) di `app/src/test/java/com/djlibandro/player/ShuffleOrderTest.kt`
      - Total: $359 + 15 + 3 + 1 - 1 + 4 = 381$ tes (100% lulus).
  - **Desktop Python Unit Tests**: **52 total: 51 lulus, 1 dilewati (`test_t5_tagged`), 0 gagal** (`desktop/tests`).
  - **Connected Android Tests**: **15/15 lulus** di AVD-J7 (`emulator-5554`, Android 8.1.0 API 27).
    - 5 tes `EmulatorGuardEmpiricalChallengeTest`
    - 3 tes `MainScreenTest`
    - 2 tes `MyTagWizardRapidTapTest`
    - 3 tes `PlaybackShuffleInstrumentedTest`
    - 2 tes `SwipeSelectRowTest`
  - **Skenario Shuffle 50-Transisi**: Lulus pada AVD-J7 via `scripts/uji_adb/test_shuffle.ps1` (51 transisi sekuensial, 51 ID unik, 0 pengulangan berturut-turut).
- **Kondisi Promosi ke PROVEN**: Menunggu eksekusi checklist sentuhan fisik oleh Malik di HP J7 (PERLU MALIK).

### Biner Rilis v1.6.0 (Build 22)
- **Status**: `PENDING-PHY`
- **Spesifikasi Biner**:
  - Jalur: `app/build/outputs/apk/release/djlibandro-v1.6.0-build22-release.apk`
  - Ukuran: ~5.92 MB
  - Arsitektur ABI: ARM-only (`armeabi-v7a`, `arm64-v8a`)
  - Keamanan: Tanda tangan APK Scheme v2 valid, R8 minify/shrinkResources aktif, modul debug seeder terisolasi total dari release dex.
- **Kondisi Promosi ke PROVEN**: Menunggu instalasi dan pengujian langsung pada Samsung Galaxy J7 Prime (`3300dae0968f937b`) oleh Malik.
