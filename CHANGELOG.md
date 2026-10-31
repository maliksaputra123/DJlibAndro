# Catatan Rilis (CHANGELOG.md)

Format rilis mengikuti [Keep a Changelog](https://keepachangelog.com/id-ID/1.0.0/) dan penomoran versi mengikuti [Semantic Versioning](https://semver.org/).

---

## [1.6.0] - 2026-10-30

### Ditambahkan
- **Mesin Pemutaran Acak Spotify-Style (ShuffleOrder S1–S15):**
  - Implementasi pure-Kotlin `player/ShuffleOrder.kt` dengan algoritma Fisher-Yates shuffle bag, menjamin 0 lagu berulang dalam satu putaran penuh.
  - Heuristik *artist spread* (best effort) untuk menghindari pemutaran artis yang sama secara berurutan.
  - Riwayat navigasi mundur (*history stack*): tombol Previous memutar kembali lagu yang baru saja didengar, dan me-restart lagu jika riwayat kosong.
  - Penanganan mutasi daftar langsung (*live list changes*): lagu yang dihapus dibersihkan dari kantong acak tanpa merombak urutan lainnya, dan lagu baru disisipkan secara acak.
  - Plafon kegagalan pemutaran (*failure ceiling*): menghentikan pemutaran otomatis setelah 3 kegagalan streaming beruntun untuk mencegah infinite loop.
  - Tombol toggle Shuffle pada pemutar layar penuh (`ExpandablePlayer.kt`) dengan target sentuh ≥ 48dp, aksen `MusicRed`, indikator dot visual, dan semantik `Role.Switch`.
  - Tombol Shuffle pada header daftar Antrean (`QueueScreen.kt`) dan detail Crate (`CrateDetailScreen.kt`) untuk memulai pemutaran acak langsung dari konteks daftar.
  - Persistensi status acak across restart aplikasi via preferensi Room DB `shuffle_enabled`.
- **Implementasi Lengkap Gerbang Keputusan Arsitektur G1–G8:**
  - **G1:** Ekstraksi seluruh string antarmuka ke `app/src/main/res/values/strings.xml` dalam Bahasa Inggris baku tanpa teks campuran.
  - **G3:** Layar Diagnostik lokal privat (`DiagnosticsScreen.kt`) terhubung dari Settings/About dengan fitur Lihat, Salin ke clipboard, dan Hapus log crash (retensi 7 hari, zero telemetri eksternal).
  - **G4:** Pengaturan global Umpan Balik Haptik (`SettingsScreen.kt`) tersimpan persisten ke basis data, mengontrol tactile tick pada seleksi swipe (`SwipeSelectRow.kt`).
  - **G6:** Pengemasan portabel DJ Crate desktop (`desktop/dist/DJCrate-portable.zip`, 18.96 MB) dilengkapi generator shortcut PowerShell (`scripts/desktop/Create-Shortcut.ps1`).
  - **G7:** Pembersihan tuntas sisa kode warisan native/analisis audio lama.
- **Pengerasan Keamanan & Privasi Android:**
  - `PlaybackService` di-hardened dengan `android:exported="false"` di `AndroidManifest.xml`.
  - Konfigurasi `data_extraction_rules.xml` dan `backup_rules.xml` mengecualikan berkas basis data `djlibandro.db` dari backup cloud publik.
- **Lab Emulator Multi-Perangkat:**
  - Pembuatan profil AVD Samsung Galaxy J7 Prime (`J7Prime_API27`, Android 8.1.0, API 27) dan verifikasi API 36 (`AVD-36`).
  - Penambahan `DatabaseSeeder.kt` debug untuk pengujian deterministik 200 lagu.

---

## [1.0.0] - 2026-10-29

### Ditambahkan
- **Wizard Penandaan My Tag Snapshot State:** Arsitektur state terisolasi dengan `rememberSaveable` (`rememberGenreWizard`, `rememberVocalWizard`) di `app/src/main/java/com/djlibandro/mytag/MyTagRules.kt` dan `MyTagSheet.kt` untuk memastikan pembaruan tampilan sinkron (<50ms) pada pertanyaan 1, 2, dan 3 tanpa lompatan status.
- **Debounce Proteksi Ketukan:** Batas waktu interaksi 200ms pada tombol wizard lembar My Tag untuk mencegah pemicuan ganda yang tidak disengaja.
- **Gesture Seleksi Baris Inbox Presisi:** Komponen `SwipeSelectRow` kustom berbasis `pointerInput` horizontal drag dengan interpolasi pegas (*spring animation*) yang kembali mulus ke titik 0f tanpa pergeseran layout atau pemotongan teks.
- **Indikator Sentuh Komersial:** Target sentuh interaktif minimum 48dp x 48dp pada `TagFilterChip` (`MyTagSheet.kt`) dan `CrateChipRow.kt` sesuai spesifikasi Material 3 dan Apple Human Interface Guidelines.
- **Penanganan Kesalahan Intent Tautan Luar:** Notifikasi Toast yang ramah pengguna saat sistem gagal memicu peramban web eksternal pada tautan unduhan dan sosial (`Navigation.kt`, `InboxScreen.kt`, `QueueScreen.kt`).
- **Laporan Bukti Appendix A Desktop 2R:** Laporan verifikasi visual WebView2 (`app_window_v3.png`), metrik DOM bebas scrollbar horizontal, proteksi path traversal 11 vektor serangan, dan tabel akuntansi 52 tes unit di `desktop/evidence/2026-10-29/VERIFIKASI_2R.md`.
- **Verifikasi Kontrak Data Android ↔ Desktop:** Pengujian kompatibilitas deserialisasi format `.djcrate` pada karakter multibyte Unicode (Jepang, Sirilik, karakter beraksen, simbol, dan emoji) dengan fidelitas 100%.

### Diubah
- **Dekomposisi Padding InboxScreen:** Padding bawah `LazyColumn` diubah menjadi konstanta aman inset (`LocalListBottomInset.current + 64.dp`), mengeliminasi pergeseran layout saat memilih baris pertama.
- **Transisi Bar Seleksi:** Pemasangan animasi `AnimatedVisibility` (fade 150ms + slide 200ms `FastOutSlowInEasing`) untuk kemunculan bar seleksi bawah secara halus.
- **Sanitasi Tangkapan Eksepsi Kosong:** Mengganti seluruh blok `catch (_: Exception) {}` dengan penanganan logging kontekstual atau pemberitahuan kepada pengguna.
- **Biner DJ Crate Desktop:** Kompilasi ulang biner mandiri Windows via PyInstaller 6.22 (`DJCrate.exe`, 40.22 MB) dengan penanda teks status dan pemotongan teks elipsis CSS yang terverifikasi.

### Diperbaiki
- **Bug B1 (Inbox Swipe Selection Layout Shift):** Mengeliminasi pergeseran layout, pemotongan teks tipografi, dan kedipan frame saat melakukan seleksi berturut-turut pada baris lagu Inbox.
- **Bug B2 (MyTag Wizard First-Tap Freeze):** Memperbaiki ketidakresponsifan tombol "Ya" dan "Tidak" pada pertanyaan pertama lembar penandaan akibat modifikasi objek Kotlin yang tidak terpantau oleh Jetpack Compose snapshot state.

---

## [0.1.0] - 2026-10-27

### Ditambahkan
- Modul aplikasi desktop DJ Crate berbasis Python dan Microsoft Edge WebView2.
- Pengimporan dan penguraian berkas spesifikasi `.djcrate` skema v1.
- Pembukaan batch tautan unduhan dengan jeda aman 1,5–3,0 detik.
- Format salin tag ke papan klip untuk integrasi Rekordbox My Tag.
- Suite pengujian otomatis desktop (52 unit tests).
