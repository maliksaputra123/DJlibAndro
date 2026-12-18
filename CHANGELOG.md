# Catatan Rilis (CHANGELOG.md)

Format rilis mengikuti [Keep a Changelog](https://keepachangelog.com/id-ID/1.0.0/) dan penomoran versi mengikuti [Semantic Versioning](https://semver.org/).

---

## [1.9.0] build 32 - 2026-12-18 (rilis: satu app di Poco)

Menggabungkan semua perubahan "Belum dirilis" di bawah (A1, U1, R2) ke app rilis `com.djlibandro`. Dipasang in-place (`adb install -r`) di atas 1.8.0 b31: Inbox 1.770/1.164/697 sama, 0 crash. App `com.djlibandro.debug` dan `com.djlibandro.t0` dihapus dari Poco. Tes: `:libcore:test` + `:app:testDebugUnitTest` 463/463 lulus.

## [Masuk 1.9.0] - 2026-12-18 (R2 saran riset)

### Ditambahkan
- **Share ke djlibandro** (`share/ShareIntent.kt`, intent-filter `SEND` `text/plain` + `audio/*`, label "Save to djlibandro"): link SoundCloud dari app SoundCloud/peramban dicatat sebagai `source.linked` (PC mencocokkan ke lagu); file audio dari pengelola file masuk `FILE LAGU/_BARU` lewat jalur impor yang sama. Hasil tampil sebagai toast. `MainActivity` jadi `singleTask` agar share tidak membuka app kedua.
- **Settings › Library & PC**: baris **Last synced with PC: N min ago** (hijau <= 30 menit, oranye <= 24 jam, merah lebih lama) dari detak PC `_HUB/log/pc-*.json` yang disinkron Syncthing.
- Tes: `ShareIntentParserTest` (3), `PcHeartbeatTest` (3). Unit test app 456/456 lulus.

## [Masuk 1.9.0] - 2026-12-18 (Poles UI U1)

### Diubah
- **Local Library**: bar atas tinggal Search + Add, jadi judul "Local Library" tidak terpotong lagi. Baris ringkasan baru "N songs · Music/DJLIB" (tanpa `/storage/emulated/0`) dengan tombol Scan di kanan. Soulseek dibuka dari baris berlabel **Find songs on Soulseek** (bukan ikon awan saja).
- Ringkasan tag di Local Library berwarna abu-abu seperti di tab Library; ikon tag terisi putih bila lagu sudah ditag (warna merah hanya untuk aksi).
- Layar Soulseek menulis alamat PC tanpa `http://`.
- Settings › Library & PC: label kolom "API key" / "API key (saved)" dengan petunjuk di bawah kolom, tidak lagi dua baris di dalam kolom; istilah "slskd" hilang dari UI.

## [Masuk 1.9.0] - 2026-12-18 (Audit A1: integrasi lebih jelas)

### Ditambahkan
- **Settings › Library & PC**: status folder `Music/DJLIB` (ada / tertaut library PC / jumlah lagu), peringatan izin tulis, alamat PC + API key slskd (terenkripsi, tidak ditampilkan ulang) dengan **Save & Test** yang menjelaskan apa yang harus diperbaiki (`SlskdClient.checkConnection`: alamat tidak valid, kunci kosong, PC tak terjangkau, kunci salah, error host).
- Ikon **⚙ Settings** di tab Library (sebelumnya Settings hanya dari Inbox › Sources).
- Pencarian Soulseek menampilkan detik berjalan + jumlah jawaban sementara.
### Diubah
- Ikon pengaturan di layar Soulseek membuka Settings (satu tempat pengaturan); sheet lama dihapus.
- Istilah: "Save Link Event" → "Save Link", "Copy to FILE LAGU/_BARU" → "Add to library (New songs)", teks kosong Soulseek tanpa istilah event log.
### Diperbaiki
- Judul kecil `NavBar` tidak lagi tertimpa ikon (Local Library): judul tetap di tengah bila muat, bergeser/terpotong bila tidak (`navTitleSlot`).
- Uji: `:app:testDebugUnitTest` + `:libcore:test` **457 PASS** (1 tes waktu `PlaybackControllerTest` sempat gagal sekali di suite penuh, lulus 2x saat diulang; kode player tidak disentuh).

## [1.8.0] build 31 - 2026-12-18 (Rilis P8: terpasang di Poco di atas 1.7.0, 1.770 lagu utuh)

### Diperbaiki
- Layar Soulseek: tombol berubah dari **Requested** ke **Downloaded** (atau **Retry** bila gagal) berdasarkan `download.done`/`download.failed` dari Hub; dicek ulang tiap 5 dtk selama ada permintaan menunggu.
- Pencarian Soulseek menunggu sampai slskd selesai (maks ±36 dtk); slskd baru mengembalikan jawaban setelah pencarian selesai.
- Uji: `:app:testDebugUnitTest` **437 PASS** + `:libcore:test` 7 PASS.

## [Belum dirilis -> masuk 1.8.0] - 2026-12-17 (Fase P8 sebagian, debug b31)

### Diperbaiki
- Lagu yang pernah dikarantina (baris `missing`) tidak lagi ditolak sebagai duplikat saat ditambah lagi dari Download / Add Track; dicatat sebagai lagu baru, sama seperti Hub.
- Tombol Scan di Local Library kini juga memeriksa folder Download (sebelumnya hanya saat layar dibuka).
- Pencarian Soulseek berhenti setelah 6 detik sehingga lagu yang jarang tampil kosong; kini menunggu sampai slskd selesai (maks ±21 detik, berhenti lebih awal bila selesai/30 hasil).
- Uji: `:app:testDebugUnitTest` **435 PASS** + `:libcore:test` 7 PASS; dipasang di Poco (`install -r`, data utuh).

## [Belum dirilis] - 2026-12-17 (Fase P7: Lagu dari folder Download, debug b31)

### Ditambahkan
- **Lagu baru di folder Download:** Local Library menampilkan "N new songs in Downloads · Tap to add to library". Sekali ketuk menyalin semua lagu baru (MP3/WAV/FLAC/AIFF/M4A, sampai 2 tingkat subfolder) ke `FILE LAGU/_BARU` dengan `track.added` sumber `browser`; file asli di Download tidak dihapus dan tidak ditawarkan lagi (`PrefsDownloadSeenStore`). File 0 byte (masih diunduh) dilewati.

### Diperbaiki
- Link SoundCloud dari Add Track ditulis `link_status: "unknown"` (sebelumnya `"unchecked"`, di luar enum spec S5).
- Impor file audio tanpa tag tidak lagi bernama `Unknown Artist - import_<angka>`: artis/judul diambil dari nama file asli bila tag kosong.
- Uji: `:app:testDebugUnitTest` + `:libcore:test` **433/433 PASS**; E2E di Poco lewat adb (Download -> `_BARU` -> PC, SHA-256 cocok).

## [Belum dirilis] - 2026-12-17 (Perbaikan Soulseek dari HP, debug b31)

### Diperbaiki
- **Pencarian Soulseek dari HP selalu gagal "PC Soulseek host is unreachable":** Android 9+ memblokir HTTP polos, sedangkan `slskd` di PC hanya HTTP di LAN. Tambah `res/xml/network_security_config.xml` (`cleartextTrafficPermitted=true`) + `android:networkSecurityConfig` di manifest; batas host privat tetap dijaga `EncryptedSoulseekTokenStore.isAllowedPrivateHostUrl`. Bukti lama E2E P5 ternyata memakai event tulisan tangan, bukan tombol app.
- **Baris hasil Soulseek hanya menampilkan tombol Download:** `AppleMusicButton` mengisi lebar penuh sehingga judul & info lagu terdesak jadi 0 lebar; tombol kini lebar tetap `128.dp`.
- Terbukti di Poco X8 Pro (dikendalikan lewat adb): cari "daft punk one more time" -> 10 hasil berjudul -> Download -> event `download.requested` ULID baru `01MA29HT...` -> `slskd` -> `FILE LAGU\_BARU\Daft Punk - One More Time.mp3` (+ `track.added` & `download.done`) -> tersinkron balik ke Poco, SHA-256 PC = HP. Tes unit `:app` 431/431 lulus.

## [1.8.0] (versionCode 31) - 2026-12-17 (Fase P5: Layar Soulseek & `download.requested`)

### Ditambahkan
- **Layar Soulseek (`SoulseekScreen`, `SoulseekViewModel`, `SlskdClient`):** Cari lagu langsung ke host `slskd` LAN/Tailscale, urutkan peer free-slot/bitrate tertinggi, dan kirim permintaan unduh sebagai event `download.requested` ke `/sdcard/Music/DJLIB/_HUB/events/poco_x8_pro.jsonl`.
- **Penyimpanan Token Terenkripsi (`EncryptedSoulseekTokenStore`):** Menyimpan URL host dan API key `slskd` dengan AndroidKeyStore AES-GCM di storage privat app; menolak host internet publik (hanya loopback, RFC1918 LAN, atau Tailscale `100.64.0.0/10`).
- **Hub Soulseek Worker (`hub/libcore_py/soulseek_worker.py` + `cli.py`):** Perintah `process-requests` dan integrasi otomatis di loop `watch` untuk memproses `download.requested` -> `slskd` -> `_MASUK\soulseek` -> `FILE LAGU\_BARU` (S4 naming).

---

## [1.7.0] (versionCode 30) - 2026-12-17 (Fase P3: `:libcore`, Local Library & Add Track)

### Ditambahkan
- **Modul `:libcore` (Kotlin JVM, Library Spec v1):** `AudioPayloadHash` (`p1:<hex>` MP3/WAV/FLAC/AIFF/M4A tanpa fallback), `Hlc`, `Ulid`, `FilenameFormatter` (S4), `EventStore` (append-only `_HUB/events/<device_id>.jsonl` + `reconcileMerge` forward-compat), dan `WavListInfoMerger` (AMD-014). Lulus 7/7 uji kesesuaian identik Python terhadap `00_PUSAT_PANDUAN/spec/fixtures/` termasuk `sample_valid_aac.m4a`.
- **Tulis Tag Lokal (`TagLib 1.0.5` + AMD-014):** `TagLibAudioTagWriter` menerapkan pola baca-lalu-gabung; sebelum V0 hanya `GENRE` ditulis ke file (`ENERGY`/`VOCAL`/`STATUS` event-only). Pada `.wav`, `GENRE` ditulis ke chunk `ID3 ` dan digabung ke `LIST/INFO` (`IGNR`) sambil mempertahankan seluruh subchunk lain (`ISFT`, dll.) utuh.
- **Database Room v5 -> v6 Non-Destruktif (`MIGRATION_5_6`):** Tabel baru `local_tracks` dengan indeks unik `audio_hash` dan flag `missing` lokal (AMD-008); seluruh tabel v5 dan 1.770 lagu pengguna tetap utuh (`Migration5To6Test` + `Migration1To2..4To5Test` lulus).
- **Layar Local Library & Add Track (`LocalLibraryScreen`, lazy-loaded):** Pindai `Music/DJLIB` (melewati `*.serato-stems` dan folder non-scope), putar langsung via Media3 `AudioPreviewPlayer`, ubah MyTag via `MyTagSheet`, impor file audio ke `FILE LAGU/_BARU` (penamaan S4 atomik, anti-timpa), dan simpan tautan SoundCloud (`source.linked`).

---

## [1.6.4] (versionCode 29) - 2026-12-16 (Peningkatan Animasi UI & Micro-Interaction)

### Ditambahkan
- **Sentralisasi Token Motion (`Motion.kt`):** Objek `DjMotion` sebagai pusat durasi, easing (`StandardEasing`, `AppleDecelEasing`), dan spring preset (`pressSpring`, `bounceCheckSpring`, `listPlacementSpring`) yang otomatis kolaps ke `snap()` saat `LocalReducedMotion` aktif.
- **Interaksi Player & Navigasi:**
  - Penerapan `PlayerIconButton` (dengan dukungan `LocalReducedMotion` dan `graphicsLayer`) pada Play/Pause dan Next di `MiniPlayer.kt` serta Shuffle, Previous, Play/Pause, Next, dan Download di `ExpandablePlayer.kt`.
  - Gestur geser horizontal pada kapsul `MiniPlayer` (kiri = Next, kanan = Previous, max `72.dp`, ambang commit `44.dp`, haptik `TextHandleMove`, spring balik `NoBouncy`).
  - Animasi tint `animateColorAsState` dan dot `4.dp` scale+fade pada tombol Shuffle, serta crossfade metadata judul/artis (`150 ms`) saat track berganti di `ExpandablePlayer.kt`.
  - Animasi tint warna (`140 ms`) dan press scale bounce (`0.88f -> 1.0f`) pada `AppBottomBar.kt`.
  - Transisi directional `AnimatedContent` (`200 ms`) saat drill-in/keluar akun di `InboxScreen.kt`, serta `transitionSpec` dan `popTransitionSpec` slide+fade (`220 ms`) pada `NavDisplay` di `Navigation.kt`.
- **Daftar, Triage, Seleksi, Link Dropdown, MyTag & Skeleton:**
  - `QueueTrackRow.kt`: animasi background baris (`120 ms`), press scale (`0.95f`) pada pil `Done`, `Not done`, dan `Add to crate`, plus haptik ringan pada `Done` dan `Not done`.
  - `LinkStatusInline.kt` & `TrackRowShared.kt`: rotasi chevron `0 <-> 180` (`180 ms`), pulse alpha ringan (`0.35 <-> 1.0`) pada dot `6.dp` status `Checking`, dan `ExpandableLinksCard` memakai token `DjMotion.ExpandCollapseMs`.
  - `SelectionBar.kt` & `TrackRowShared.kt`: counter `"N selected"` directional vertical slide, animasi alpha+scale (`0.96f`) pada `Clear`/`Move to Queue`, serta pop centang seleksi (`scale 0.7f -> 1f`).
  - `MyTagSheet.kt`: transisi langkah directional (`180 ms`), progress bar tipis `3.dp` di bagian atas sheet, serta animasi warna dan micro-scale pada `EnergyCard` dan `TagFilterChip`.
  - `CrateChipRow.kt`, `CrateDialogs.kt`, dan `CrateDetailScreen.kt`: animasi warna chip aktif, scale centang crate (`bounceCheckSpring`), dan haptik konsisten (`LocalHapticsEnabled`) pada aksi kurasi, `Export .djcrate`, dan ambang drag-dismiss `ExpandablePlayer`.
  - `TrackListSkeleton.kt` & `Modifier.animateItem`: skeleton awal 5 baris dengan alpha-pulse sederhana (`0.25 <-> 0.55`, draw/layer phase tanpa rekomposisi per frame) serta `Modifier.animateItem` ringan pada `InboxScreen`, `QueueScreen`, dan `LibraryScreen`.
- **Micro-Interaction Desktop `DJ Crate` (`desktop/web/style.css`, `desktop/web/app.js`):** Feedback `✓ Copied` (`#30D158`, pulse `180 ms`), transisi `#progress-fill` (`240 ms`), highlight baris aktif saat `Open All`, animasi `@keyframes checkPop` pada `✓`, efek `:active` (`scale(0.97)`), transisi masuk `.crate-content`, dan dukungan `@media (prefers-reduced-motion: reduce)` tanpa melanggar CSP.

---

## [1.6.0-rc] (versionCode 24) - 2026-11-11 (Pengerasan Siklus 4)

### Diperbaiki & Diperkeras
- **Keamanan Jaringan SSRF (`LinkValidator.kt`):** Validasi ketat skema `http/https`, blokir `localhost`/`.local`/`.internal`, parser IPv4 hex/desimal/oktal/shorthand dan IPv6, `SafeDns` (termasuk pembungkusan DNS pada custom `OkHttpClient` ketika `dnsLookup == null`, `AU-1`), pengecekan ulang setiap hop redirect (maks 5 hop), serta batas baca body 64 KB (`AU-SEC-1`).
- **Pemutaran, Kegagalan Beruntun S11 & Konkurensi Shuffle:** Pengkabelan ulang `TrackPlaybackLauncher.kt`, `Navigation.kt`, `AudioPreviewPlayer.kt`, dan `ShuffleOrder.kt` agar pemutaran track error mencoba ulang resolusi, 3 kegagalan beruntun memicu auto-skip lalu berhenti dengan pesan ramah, `PlaybackContext` menggunakan guard epoch untuk mencegah race `setContextAsync`/`updateIds`, serta optimasi `ShuffleOrder.spreadArtists` dengan array primitif (`AU-1`, `AU-3`).
- **Keamanan & Layout Desktop `DJ Crate`:** Penambahan CSP ketat pada `desktop/web/index.html`, guard URL `artworkUrl ^https?://`, batas kedalaman JSON `64`, mutex `SingleInstanceGuard`, deteksi runtime WebView2 ramah, thread lock atomic `state.json`, konfirmasi batch `> 25` link, wrapping `.crate-title` untuk judul panjang tanpa spasi, dan perbaikan CSS responsive viewport 800px (`AU-SEC-1`, `AU-DESK-1`, `AU-2`).
- **Performa Putar & UI Compose:** Pemindahan penyusunan shuffle 10.000 ID ke worker thread `Dispatchers.Default` (`AU-PLAY-1`), isolasi rekomposisi baris Inbox & ekspansi Baseline Profile (`AU-UI-2`), perbaikan Snackbar Undo yang terputus saat memindahkan track terakhir Inbox (`InboxScreen.kt`), perbaikan `SettingsScreen.kt` pada `fontScale = 1.5f` (`AU-SEAM-1`), pemulihan state `MyTagSheet` via `rememberSaveable` + `StepTapDebouncer` (`200ms` same-step / `140ms` anti-bounce) + target sentuh `>= 48dp` + sentralisasi token `Color.kt` (`AU-2`, `AU-3`).
- **Lokalisasi Error ViewModel & Layanan Playback:** Seluruh error ViewModel diarahkan ke `strings.xml` (`212` entri total: `208` `<string>` + `4` `<plurals>`, `0` pelanggaran pada `audit_f7_strings.py`, `AU-COPY-2`), `PlaybackService` dikunci `android:exported="false"` (`AU-BUILD-2`), dan pengetatan `verify_cited_tests.py` untuk `#method` & `pkg.ClassTest`.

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
  - **G1:** Ekstraksi string antarmuka chrome & error ke `app/src/main/res/values/strings.xml` dalam Bahasa Inggris (`IMPLEMENTED-EXCEPT-WIZARD`: 42 literal wizard Bahasa Indonesia pada `MyTagRules.kt` dan `MyTagValues.kt` dibekukan per Charter `C13` menunggu `KM-01`).
  - **G3:** Layar Diagnostik lokal privat (`DiagnosticsScreen.kt`) terhubung dari Settings/About dengan fitur Lihat, Salin ke clipboard, dan Hapus log crash (retensi 7 hari, zero telemetri eksternal).
  - **G4:** Pengaturan global Umpan Balik Haptik (`SettingsScreen.kt`) tersimpan persisten ke basis data, mengontrol tactile tick pada seleksi swipe (`SwipeSelectRow.kt`).
  - **G6:** Pengemasan portabel DJ Crate desktop (`desktop/dist/DJCrate-portable.zip`, 18.96 MB) dilengkapi generator shortcut PowerShell (`scripts/desktop/Create-Shortcut.ps1`).
  - **G7:** Pembersihan tuntas sisa kode warisan native/analisis audio lama.
- **Pengerasan Keamanan & Privasi Android:**
  - `PlaybackService` di-hardened dengan `android:exported="false"` di `AndroidManifest.xml`.
  - Konfigurasi `data_extraction_rules.xml` dan `backup_rules.xml` **menyertakan** basis data utama `djlibandro.db`, `-wal`, dan `sharedpref` dalam Android Auto Backup / device-transfer sambil mengecualikan hanya file sementara `djlibandro.db-shm` (keputusan tertutup `C36` / `docs/KEPUTUSAN.md`).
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
