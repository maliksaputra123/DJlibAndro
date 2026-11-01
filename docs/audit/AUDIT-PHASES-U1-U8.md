# DOKUMEN VERIFIKASI FASE AUDIT U1 – U8
Tanggal: 2026-11-01
Siklus: Siklus 3 (Milestone M3 & Roadmap Pengerasan)
Status: U1–U7 SELESAI & TERVERIFIKASI (G1–G7 PROVEN; G8 & Biner Rilis PENDING-PHY); U8 SIAP UNTUK AUDITOR INDEPENDEN

Dokumen ini merekam status verifikasi faktual dari seluruh Fase Audit Terpadu (Unified Roadmap U1–U8) sesuai dengan spesifikasi TOTAL_AUDIT_PROMPT.md Part 0.C dan Part IV.4, dilengkapi dengan tautan bukti ground-truth pada disk.

---

## Matriks Ringkasan Fase U1 – U8

| Fase | Nama & Ruang Lingkup | Pekerjaan & Butir Terkait | Status | Jalur Bukti Utama |
|---|---|---|---|---|
| **U0 / U0′ / U0″** | Baseline, Pre-Flight, & Priority Fixes | Verifikasi baseline 359 tes JVM, otorisasi Malik C36, Fix F1 (isolasi package debug & EmulatorGuard), Fix F2 (backup Room DB disahkan di `docs/KEPUTUSAN.md`). | **PROVEN** | `_uji_adb/total_audit/m1_proof/backup_test.ab`, `docs/KEPUTUSAN.md` |
| **U1** | Lab Emulator & Perkakas Pengembangan | Konfigurasi AVD-J7 (`emulator-5554`, API 27 generic_x86 ranchu) dan AVD-36. Isolasi ketat perangkat fisik: 0 perintah/koneksi ke HP J7 (`3300dae0968f937b`). | **PROVEN (AVD)** | `_uji_adb/total_audit/2026-11-01/m2_cert/adb_devices_check.txt` |
| **U2** | Audit Klaim Siklus 1 (V1–V14) | Verifikasi ulang klaim siklus terdahulu; penolakan klaim tanpa baseline (V4, V5, V8, V9, V10, V11) dan resolusi bukti riil. | **CONFIRMED** | `docs/koordinasi/CLAIMS-AUDIT.md` |
| **U3** | Baseline Sistem & Metrik | Metrik ground-truth: 381 tes unit JVM, 52 tes desktop Python (51 lulus, 1 dilewati), 15 tes connected Android. Pengerasan keystore fail-fast (F6) dan ABI filter bersih per build type (F10). | **PROVEN** | `_uji_adb/total_audit/2026-11-01/m2_cert/testDebugUnitTest_summary.txt`, `app/build.gradle.kts` |
| **U4** | Audit Lapisan L1–L9 & Perbaikan Langsung | Pangkas kode mati BPM/Key di DAO & Repository (F8/G7); pertahankan skema Room DB v5 identik (`ad571e1`); migrasi 150+ string UI ke `strings.xml` (F7/G1); binding versi `BuildConfig.VERSION_NAME` & copy privasi (F9). | **PROVEN** / **IMPLEMENTED-EXCEPT-WIZARD** | `_uji_adb/total_audit/2026-11-01/m2_cert/room_schema_diff.txt`, `app/src/main/res/values/strings.xml`, `SettingsScreen.kt` |
| **U5** | Pengaturan, Diagnostik, & Shuffle Spotify-Style | Penutupan celah tabel S1–S15 (tap-first, end-of-pass exhaustion, live list mutation); pengujian empiris 50 transisi sekuensial tanpa pengulangan (F5); layar diagnostik offline 7 hari (G3); toggle haptik (G4). | **PROVEN (AVD)** | `_uji_adb/total_audit/2026-11-01/shuffle/ids_played.txt`, `ShuffleOrderTest.kt` |
| **U6** | Jahitan Integrasi (Seams I1–I12) & Regresi | 15 tes integrasi antarmuka/media/database connected test lulus 100% di AVD-J7. Zero regresi pada seluruh alur kerja. Regresi hardware fisik dilabeli PENDING-PHY. | **PROVEN (AVD)** / **PENDING-PHY** | `_uji_adb/total_audit/2026-11-01/m2_cert/connectedDebugAndroidTest.log` |
| **U7** | Higienitas Dokumen, Rekonsiliasi, & Kesiapan Rilis | Pemindahan self-check ke `docs/audit/SELFCHECK-IMPLEMENTER.md` (F11); pelabelan G8/Biner Rilis PENDING-PHY (F12); sanitasi path dinamis ADB pada `scripts/uji_adb/*.ps1` (F13); recount `BUKU-CAKUPAN.md` vs `git ls-files` (F13); retensi info SoundCloud client ID (F14); verifikasi `.gitignore` keystore & PERLU MALIK (F15). | **PROVEN** | `docs/audit/SELFCHECK-IMPLEMENTER.md`, `docs/koordinasi/GATE-STATUS.md`, `docs/koordinasi/BUKU-CAKUPAN.md`, `docs/KEPUTUSAN-MENUNGGU.md` |
| **U8** | Audit Terpisah A7 & Laporan Final Malik | Penyiapan lingkungan untuk auditor terpisah A7 di sesi percakapan terpisah (Appendix B). Penyerahan ringkasan status dan checklist PERLU MALIK dalam Bahasa Indonesia lugas. | **READY FOR A7** | `TOTAL_AUDIT_PROMPT.md` (Appendix B & C) |

---

## Rincian Verifikasi Ground-Truth Tiap Fase

### Fase U0: Baseline & Validasi Otorisasi
- **Otorisasi Malik**: TOTAL_AUDIT_PROMPT.md diverifikasi memuat klausul `"APPROVED by Malik 2026-10-31"` pada Charter C36.
- **Priority Fix F1**:
  - `applicationIdSuffix = ".debug"` dan `versionNameSuffix = "-debug"` diterapkan pada build type debug.
  - `EmulatorGuard.isEmulator()` mendeteksi lingkungan virtual secara natural (AVD ranchu/goldfish) dan mencegah eksekusi seeder atau pembersihan database pada perangkat fisik.
  - Terverifikasi dengan 15 tes unit di `EmulatorGuardTest.kt` dan 5 tes empiris di `EmulatorGuardEmpiricalChallengeTest.kt`.
- **Priority Fix F2**:
  - `res/xml/backup_rules.xml` dan `res/xml/data_extraction_rules.xml` diperbarui untuk mengikutsertakan database `djlibandro.db` dan `djlibandro.db-wal` (hanya `djlibandro.db-shm` yang dikecualikan).
  - Keputusan disahkan langsung oleh Malik dan dicatat secara permanen di `docs/KEPUTUSAN.md`.
  - Berkas cadangan fisik `_uji_adb/total_audit/m1_proof/backup_test.ab` terbukti berukuran 92,674 bytes (> 1 KB).

### Fase U1: Lab Emulator & Keamanan Perangkat Keras
- AVD `emulator-5554` (API 27, generic_x86 ranchu, profil Samsung Galaxy J7 Prime) aktif dan sehat.
- **Safety Invariant**: Perintah `adb devices -l` diverifikasi menghasilkan tepat 1 perangkat online (`emulator-5554`). Perangkat fisik `PHY-J7` (`3300dae0968f937b`) terbukti tidak terhubung (0 operasi ADB).

### Fase U2: Rekonsiliasi Audit Klaim
- `docs/koordinasi/CLAIMS-AUDIT.md` meninjau klaim V1–V14.
- Klaim yang tidak memiliki bukti dasar di Siklus 1 ditolak dan diselesaikan dengan bukti kode nyata pada siklus berjalan. Seluruh klaim performa fisik dilabeli `PENDING-PHY` untuk pengujian Malik.

### Fase U3: Baseline Pengujian & Keamanan Build
- **Unit Test**: 381 tes unit JVM lulus 100% (0 gagal).
  - Delta dari baseline 359: $+15\text{ (F1)} + 3\text{ (F5)} + 1\text{ (F5 remed)} - 1\text{ (F8)} + 4\text{ (S6, S9, S11, S12)} = 381$.
- **Desktop Unit Test**: 52 tes unit Python di `desktop/tests` (51 lulus, 1 dilewati, 0 gagal).
- **Keystore Hardening (F6)**: Fallback literal `?: "djlibandro"` dihapus dari `app/build.gradle.kts`. Task `:app:validateReleaseSigning` menggagalkan build release secara cepat (1 actionable task) apabila `keystore.properties` tidak ada.
- **ABI Filter Declared per Build Type (F10)**: Heuristik task-name dan flag `-PemulatorAbi` dihapus. `ndk.abiFilters` dideklarasikan eksplisit:
  - Debug: `listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")`
  - Release: `listOf("armeabi-v7a", "arm64-v8a")`

### Fase U4: Audit Lapisan L1–L9, Kode Mati, dan Lokalisasi
- **Kode Mati Audio (F8/G7)**:
  - Method manual BPM/Key tak terpakai di `TrackDao.kt` (lines 64–82) dan `DjRepository.kt` (lines 187–199) dihapus.
  - Kolom SQLite v5 di `TrackEntity.kt` dipertahankan. Skema database `app/schemas/com.djlibandro.data.db.AppDatabase/5.json` diverifikasi bit-for-bit identik dengan commit awal `ad571e1` (`git diff` menghasilkan 0 bytes, hash `4832b1c7d1ee837151c336f7dbf2c5fb`).
- **Lokalisasi String & Copy (F7, F9)**:
  - 150+ entri string UI di `app/src/main/res/values/strings.xml`.
  - Teks antarmuka wizard (chrome) berbahasa Inggris baku; konten kriteria wizard dicatat pada tabel dwibahasa `docs/design/strings-id-en.md` (`IMPLEMENTED-EXCEPT-WIZARD`).
  - `SettingsScreen.kt` mengikat versi secara dinamis ke `BuildConfig.VERSION_NAME` via `R.string.settings_version_format` dan copy privasi bebas klaim cloud marketing via `R.string.settings_about_tagline` ("No analytics. Logs stay on this device.").

### Fase U5: Fitur Shuffle Spotify-Style, Pengaturan, & Diagnostik
- **Cakupan S-Table (S1–S15)**:
  - S3 (Tap-first): Ditutup oleh tes `shuffle_tappedTrackPlaysFirst_thenRandomOrder`.
  - S7 (End-of-pass bag exhaustion): Ditutup oleh tes `shuffle_endOfPass_exhaustsBagAndStopsPlayback`.
  - S10 (Live queue mutation): Ditutup oleh `liveList_filterChange_shrinksAndRestoresBag` dan `setContext_queueChanges_preservesShuffleBagAndHistory_S10`.
- **Skenario ADB Shuffle 50-Transisi**:
  - `scripts/uji_adb/test_shuffle.ps1` dijalankan pada AVD-J7: 51 transisi tertangani, 51 ID unik tercatat, 0 duplikasi berturut-turut. Hasil tersimpan di `_uji_adb/total_audit/2026-11-01/shuffle/ids_played.txt`.
- **Layar Diagnostik (G3)**: `CrashLogger.kt` dan `DiagnosticsScreen.kt` beroperasi offline dengan retensi 7 hari tanpa SDK telemetri pihak ketiga.

### Fase U6: Jahitan Integrasi & Regresi
- **Connected Tests**: 15 tes instrumen Compose & alur kerja pemutar lulus 100% pada `emulator-5554` (AVD API 27):
  - 5 tes `EmulatorGuardEmpiricalChallengeTest`
  - 3 tes `MainScreenTest`
  - 2 tes `MyTagWizardRapidTapTest`
  - 3 tes `PlaybackShuffleInstrumentedTest`
  - 2 tes `SwipeSelectRowTest`
- Bukti log eksekusi: `_uji_adb/total_audit/2026-11-01/m2_cert/connectedDebugAndroidTest.log`.

### Fase U7: Higienitas Repositori & Rekonsiliasi Dokumen
- **Pemisahan Audit A7 (F11)**: Berkas self-check pelaksana dipindahkan via `git mv` ke `docs/audit/SELFCHECK-IMPLEMENTER.md`. Berkas `docs/koordinasi/AUDIT-A7.md` tidak ada di cabang ini dan dicadangkan murni untuk sesi auditor terpisah.
- **Pelabelan Rilis (F12)**: Gerbang G8 dan Biner Rilis dilabeli `PENDING-PHY` pada `docs/koordinasi/GATE-STATUS.md`. Seluruh angka kinerja emulator diberi catatan `INFORMATIONAL`.
- **Sanitasi Path ADB (F13)**: Seluruh skrip di `scripts/uji_adb/*.ps1` disanitasi untuk menyelesaikan path executable `adb` secara dinamis dari `$env:ANDROID_HOME`, `$env:LOCALAPPDATA`, atau `PATH`. Tidak ada lagi hardcoded `C:\Users\BAJAK-LAUT\...` tanpa fallback.
- **Rekonsiliasi Buku Cakupan (F13)**: `docs/koordinasi/BUKU-CAKUPAN.md` direkonsiliasi terhadap indeks `git ls-files` (195 berkas kode/skrip/markup: 157 `.kt`, 17 `.py`, 10 `.xml`, 8 `.ps1`, 3 web assets).
- **Penahanan Client ID SoundCloud (F14)**: Nilai publik fallback client ID di `SoundCloudClient.kt:34` dicatat sebagai referensi internal semata dan tidak diduplikasi ke dokumen publik baru.
- **Pencadangan Kunci Rilis (F15)**: Berkas `release.jks` terkonfirmasi berada di `.gitignore` dan kebutuhan pencadangan eksternal dicatat di daftar PERLU MALIK dan `docs/KEPUTUSAN-MENUNGGU.md`.

### Fase U8: Kesiapan Audit Terpisah A7
- Lingkungan kerja, kode sumber, dan dokumentasi telah disiapkan agar siap diaudit oleh Red Team terpisah A7 dalam sesi percakapan bersih sesuai Lampiran B dari TOTAL_AUDIT_PROMPT.md.
