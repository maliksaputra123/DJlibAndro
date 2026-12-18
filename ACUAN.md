# ACUAN — djlibandro

## 1. Ringkasan
Aplikasi Android pribadi untuk memilah ribuan SoundCloud likes menjadi library DJ dengan MyTag dan link download valid.
- **Pemilik:** Malik (penggunaan pribadi, sideload APK, tidak dipublikasikan ke Play Store).
- **Target Perangkat:** Poco X8 Pro (`2511FPC34G` / `klee`, serial `9XOJCIHAQGNBT8VW`, Android 16 / API 36, layar `390x848 dp`, `120 Hz`, RAM 12 GB). Samsung Galaxy J7 Prime sudah pensiun.
- **Status Saat Ini:** Rilis **1.9.0 build 32** terpasang in-place di Poco (2026-12-18, tugas penutup): semua fitur A1/U1/R2 (Settings › Library & PC, Share > Save to djlibandro, Last synced with PC, Local Library baru) kini di app rilis; Inbox 1.770 = sebelum; app debug & `com.djlibandro.t0` dihapus (data diarsip di `_ARSIP\ARSIP-LENGKAP-20261218.zip`). Sebelumnya: Fase P8 **LULUS nonfisik** (2026-12-18): rilis 1.8.0 build 31 terpasang di atas 1.7.0 (Inbox 1.770 = sebelum), lihat `00_PUSAT_PANDUAN\laporan\P8-uji-penuh-rutinitas.md`. Sebelumnya: Fase P5 **LULUS** (v1.8.0 build 31, 2026-12-17): tambah layar **Soulseek** (`SoulseekScreen`, `SlskdClient`, `EncryptedSoulseekTokenStore` AES-GCM IP privat saja, event `download.requested` ke `_HUB/events/poco_x8_pro.jsonl`) terhubung ke `slskd 0.26.2` PC + autostart Hub Watcher (`_MASUK` & `download.requested`). Semua hasil P3 (modul `:libcore` 7/7 = Python, Room v6 non-destruktif, TagLib 1.0.5 + AMD-014 WAV merge, Local Library + Add Track) tetap utuh. Verifikasi: **431/431** unit test Android + **7/7** `:libcore` + **13/13** `hub` lulus, E2E unduh Soulseek -> `FILE LAGU/_BARU` -> Poco SHA-256 **2/2 MATCH**, `com.djlibandro.debug` b31 terpasang & `com.djlibandro` release (1.770 lagu) utuh.

## 2. Stack
- **Bahasa:** Kotlin (native Android, performa optimal di perangkat lawas).
- **UI:** Jetpack Compose (BOM 2026.03.01, minSdk 27), dioptimalkan dengan release build, Baseline Profile, dan R8.
- **Navigasi:** Navigation Compose (3 tab: Inbox, Queue, Library; layar sekunder: Sources, Crates, CrateDetail).
- **Arsitektur:** MVVM sederhana (ViewModel + StateFlow) dengan `AppContainer` manual (tanpa framework Hilt/Dagger untuk menghemat overhead build dan memori).
- **Database:** SQLite via Room (Room v6 non-destruktif; `MIGRATION_5_6`, tabel baru `local_tracks` untuk cache lokal `Music/DJLIB`, semua tabel v5 utuh, 0 data loss).
- **Jaringan:** OkHttp (concurrency rendah, timeout ketat untuk scraping api-v2 SoundCloud & validasi link HEAD/GET dengan deteksi soft-404).
- **Parsing:** kotlinx.serialization (ringan, tanpa refleksi).
- **Gambar:** Coil (thumbnail ukuran kecil 48-64dp via `-large` 100x100, full-screen player tajam via `-t500x500`, disk cache dibatasi 25 MB RGB_565).
- **Audio Streaming:** Media3 (ExoPlayer + `media3-exoplayer-hls`) + MediaSession (mendukung progressive MP3 & HLS signed streams, kontrol layar kunci & notifikasi latar belakang).
- **BPM & Key Analisis:** Ditiadakan sesuai keputusan Malik pada FIX 3 (keputusan permanen). Fitur MyTag (GENRE, ENERGY, VOCAL, STATUS) diatur manual/wizard pertanyaan di HP tanpa membaca/menulis BPM atau key. Folder `native/essentia-lite/` telah dihapus bersih. Tampilan UI Library super bersih.
- **Tipografi:** Default Platform Typography / `FontFamily.SansSerif`.
- **Keystore & Keamanan:** Kredensial penandatanganan APK dimuat privat dari `keystore.properties` (gitignored).
- **Backend:** Tanpa server (serverless, direct client-to-SoundCloud).

## 3. Cara kerja
1. **Scan Inkremental & Resumable (Paket 4):** User menambahkan sumber SoundCloud (likes/reposts/tracks/playlist) -> sistem resolve client_id & endpoint -> scan halaman demi halaman (terbaru ke terlama) -> kursor paginasi (`resume_cursor`) dan ID terbaru sementara (`pending_newest_sc_track_id`) disimpan per halaman ke tabel `sources`. Jika koneksi terputus, scan dapat dilanjutkan dari posisi terakhir tanpa duplikasi.
2. **Kebenaran & Validasi Link (Paket 3):** Ekstrak URL dari download button, buy link, dan deskripsi track.
   - Tautan `soundcloud.com` di deskripsi dikelompokkan ke kategori `download` (bukan sosial) dan divalidasi ke jaringan. Tautan ke lagu itu sendiri otomatis dikecualikan agar tidak ganda.
   - Validasi HTTP 200 OK memeriksa konten body HTML untuk mengenali soft-404 deletion markers (misal: "file deleted", "not found") -> ditandai `dead`, dan bot challenges (Cloudflare/captcha) -> ditandai `blocked`.
   - Filter `Has link` hanya menghitung trek yang memiliki minimal 1 tautan aktif (bukan `dead`).
   - Tautan media sosial murni (Instagram, TikTok, Spotify, Twitter/X, dll) tetap masuk kategori `social` di "Other Links", tidak divalidasi ke jaringan.
3. **Audio Preview Unblocked di Inbox, Queue, Library (Paket 2B):**
   - Pemutaran tidak lagi diblokir berdasarkan tebakan durasi < 45s.
   - Lagu pendek yang utuh diputar penuh tanpa batasan atau label.
   - Lagu yang dibatasi SoundCloud sebagai cuplikan (`snipped == true` / preset snippet) diputar sampai durasi cuplikan selesai (~30 detik) dengan keterangan subtitle non-intrusif *"30-sec preview from SoundCloud"*.
4. **Triage Link (Inbox -> Queue):** Menekan link download di dropdown membuka browser eksternal dan memindahkan track ke Queue (dengan snackbar Undo).
5. **Akses Mirror di Queue:** Di layar Queue, dropdown link tetap tersedia agar pengguna dapat mencoba mirror alternatif jika link pertama bermasalah, tanpa harus mengembalikan track ke Inbox.
6. **Kurasi Queue -> Library / Inbox:**
   - Tekan `Done` -> track pindah ke `Library`.
   - Tekan `Not done` -> track kembali ke `Inbox`.
7. **Library & Crate:** Track di Library dapat dikelompokkan ke satu atau lebih Crate, disortir/difilter (dengan batas 40 karakter untuk nama crate), atau dihapus via menu 'Delete from Library' (mengembalikan track ke Inbox dengan Undo).
   - *Catatan Penyimpangan Struktur (FIX 6 / FIX 7):* `CrateChipRow` Library diposisikan ke dalam `LazyColumn` (sebagai item yang ikut tergulung bersama judul besar `Library`, bukan sticky/menempel di atas). Perilaku ini dipertahankan karena judul besar merupakan item pertama dalam daftar.
8. **Inbox Terpisah per Akun & Filter Rentang Tanggal (Paket 7):**
   - Layar Inbox awal menampilkan daftar akun/playlist dengan baris `All` di bagian atas serta jumlah lagu inbox aktif per sumber.
   - Mengetuk akun membuka drill-down daftar lagu milik akun tersebut dengan tombol kembali ke daftar akun.
   - Akun dengan multi-sumber menampilkan segmented control (`Likes` / `Reposts` / `Uploads`).
   - Tombol `Date` membuka bottom sheet pemilih tanggal: `Today`, `7 days`, `30 days`, `Custom range`, dan `Clear filter`. Filter aktif tampil sebagai chip tanggal yang dapat dibatalkan dengan tombol silang.
9. **UI/UX Apple Music & Sim-Radio (FIX 4 & FIX 5):**
   - **Mini Player Kapsul (Sim-Radio):** Kapsul mengambang 48dp radius 24dp melayang 6dp di atas tab bar. Artwork 30x30 radius 5dp, teks judul 13sp semibold dan artis 12sp regular. Tombol play 16dp dan forward 26dp dengan umpan balik sentuhan skala 0.85 dan lingkaran pudar `PlayerTranslucent` alpha 0.3 tanpa ripple default.
   - **ExpandablePlayer (Satu Kontainer & Gestur Matched):** Pengganti ModalBottomSheet dengan transisi kontinu 0..1 (`progress: Animatable<Float>`). Gestur tarik turun (drag dismiss) yang halus, tombol back hardware menutup layar penuh, dan konten utama diberi padding bawah 110dp saat ada pemutar aktif (`86dp bottom bar + 24dp`).
   - **Latar Belakang Dinamis CPU Rendah Daya (Oreo Compatible):** Ekstraksi warna dominan CIE94 Lab di latar belakang (`DominantColors`), dirender ke medan gradien bitmap kecil (32x56) di CPU menggunakan bobot `1/(0.05 + dist^2.5)` dan dibesarkan via interpolasi bilinear kanvas. Berjalan pelan (20 detik) hanya saat lagu berputar dan player terbuka, di atas lapisan abu `PlayerVeil` (white 0.4 @ 0.4). Initial render sinkron (~1ms), double buffering tanpa flicker, dan crossfade 300ms saat ganti lagu.
   - **Artwork Animasi Jeda (Apple Music):** Saat lagu dijeda, artwork mengecil dengan inset 48dp dan bayangan meredup (alpha 0.33 -> 0.13, radius 8 -> 3). Saat diputar kembali, artwork membesar penuh. Prefetch artwork 500px saat track berubah.
   - **ElasticSliders (Sim-Radio):** Slider scrubber durasi membesar saat disentuh (7dp -> 17dp) dengan format sisa waktu minus. Slider volume responsif terhubung dengan receiver volume fisik perangkat.
   - **Baris Daftar Lagu & Indikator Putar (Sim-Radio):** Artwork 48x48 radius 5dp (`ArtworkView`), judul 16sp regular, artis 13sp `TextTertiary`, padding horizontal 20dp, pemisah hairline inset 60dp, dan efek tekan sekejap `RowPressed` (#3A3A3C). Indikator equalizer 5-batang putih beranimasi di atas artwork untuk lagu yang sedang diputar.
   - **Baris Navigasi Akun Inbox (Sim-Radio):** Ikon aksen 22dp dalam kotak 36dp, judul 20sp semibold, chevron `StrokeGray` 14dp, tinggi baris 52dp, pemisah inset 60dp.
   - **Empty State (Sim-Radio):** Ikon `StrokeGray` 48dp, judul 22sp semibold, deskripsi 17sp `TextTertiary`.

### 3.1 Aturan Mutlak Zero-Assumption & Workflow 5-Tahap (Minim Bug)
1. **Prinsip Dilarang Keras Berasumsi & Bahasa Non-Teknis:** Dilarang keras menebak detail apa pun yang tidak tertulis di PRD/ACUAN.
2. **Workflow 5-Tahap Wajib Per Fitur:** Pre-Flight Analysis, Clarification Gate, TDD & Clean Code, Self-Review Anti-Slop, Verification Before Completion.
3. **Protokol Debugging Sistematis Perangkat:** Investigasi bug pada Poco X8 Pro harus berbasis bukti logcat, `gfxinfo`, dan unit test reproduksi bug tanpa tebak-tebakan.
4. **Aturan Distribusi & Penamaan APK Pengujian (Alur Kerja):** Setiap APK yang diberikan ke Malik untuk dites WAJIB punya versionCode lebih tinggi dari APK sebelumnya (dan versionName ikut naik), karena Android menolak memasang APK dengan versionCode sama atau lebih rendah di atas yang sudah terpasang. Nama file APK harus memuat versionName dan versionCode.

## 4. Peta kode

| Fitur / Komponen | File / Direktori | Status |
|---|---|---|
| App Container | `app/src/main/java/com/djlibandro/AppContainer.kt` | Selesai & Teruji |
| Application Class | `app/src/main/java/com/djlibandro/DjLibAndroApplication.kt` | Selesai & Teruji |
| Database & DAO (v5) | `app/src/main/java/com/djlibandro/data/db/` | Selesai & Teruji (`MIGRATION_4_5`, 9 Entity + 6 DAO) |
| Repository Layer | `app/src/main/java/com/djlibandro/data/repo/DjRepository.kt` | Selesai & Teruji |
| SoundCloud Scraper & Resumable Scan | `app/src/main/java/com/djlibandro/data/soundcloud/` | Selesai & Teruji (SoundCloudClient [F13-P2 playlist stub hydration], SoundCloudScanner, StreamResolver) |
| Link Validator & Soft-404 | `app/src/main/java/com/djlibandro/data/links/` | Selesai & Teruji (LinkExtractor, LinkValidator) |
| Audio Preview Player & Service | `app/src/main/java/com/djlibandro/player/` | Selesai & Teruji (AudioPreviewPlayer, PlaybackService [F13-P1 ensureForegroundNotification], DjForwardingPlayer) |
| Shared Artwork Component | `app/src/main/java/com/djlibandro/ui/components/ArtworkView.kt` | Selesai & Teruji (FIX 4 U1) |
| Apple Music Button (Capsule) | `app/src/main/java/com/djlibandro/ui/components/AppleMusicButton.kt` | Selesai & Teruji (FIX 4 U1) |
| Empty State Apple Music | `app/src/main/java/com/djlibandro/ui/components/EmptyState.kt` | Selesai & Teruji (FIX 4 U1) |
| Sim-Radio Icon Button | `app/src/main/java/com/djlibandro/ui/components/PlayerIconButton.kt` | Selesai & Teruji (FIX 4 U2) |
| Mini Player Kapsul | `app/src/main/java/com/djlibandro/ui/components/MiniPlayer.kt` | Selesai & Teruji (FIX 4 U2) |
| Custom Tab Bar Fade | `app/src/main/java/com/djlibandro/ui/components/AppBottomBar.kt` | Selesai & Teruji (FIX 4 U2) |
| Expandable Player Container | `app/src/main/java/com/djlibandro/ui/components/ExpandablePlayer.kt` | Selesai & Teruji (FIX 4 U3-U5, FIX 5 P7) |
| Dominant Colors (CIE94 Lab) | `app/src/main/java/com/djlibandro/ui/player/DominantColors.kt` | Selesai & Teruji (FIX 4 U4) |
| Gradient Field (CPU Low-Res) | `app/src/main/java/com/djlibandro/ui/player/GradientField.kt` | Selesai & Teruji (FIX 4 U4, FIX 5 P7) |
| Elastic Sliders (Scrubber & Volume) | `app/src/main/java/com/djlibandro/ui/player/ElasticSliders.kt` | Selesai & Teruji (FIX 4 U5) |
| Audio Activity Equalizer Indicator | `app/src/main/java/com/djlibandro/ui/components/AudioActivityIndicator.kt` | Selesai & Teruji (FIX 4 U6) |
| List Track Rows (Inbox/Queue/Library) | `TrackRow.kt`, `QueueTrackRow.kt`, `LibraryTrackRow.kt` | Selesai & Teruji |
| Inbox Accounts Navigation View | `app/src/main/java/com/djlibandro/ui/inbox/InboxAccountsView.kt` | Selesai & Teruji (FIX 4 U6) |
| Date Filter Bottom Sheet | `app/src/main/java/com/djlibandro/ui/inbox/DateFilterBottomSheet.kt` | Selesai & Teruji |
| Header Pill Button | `app/src/main/java/com/djlibandro/ui/components/HeaderPill.kt` | Selesai & Teruji (FIX 5 P2) |
| Back To Top Button | `app/src/main/java/com/djlibandro/ui/components/BackToTopButton.kt` | Selesai & Teruji (FIX 5 P4) |
| Crate Chip Row Container | `app/src/main/java/com/djlibandro/ui/library/CrateChipRow.kt` | Selesai & Teruji (FIX 5 P5) |
| Layout Dimens Tokens | `app/src/main/java/com/djlibandro/ui/theme/Dimens.kt` | Selesai & Teruji (FIX 5 P1-P6, alias token motion ke `DjMotion`) |
| Motion Tokens | `app/src/main/java/com/djlibandro/ui/theme/Motion.kt` | Selesai & Teruji (`DjMotion` + dukungan `LocalReducedMotion`) |
| Loading Skeleton | `app/src/main/java/com/djlibandro/ui/components/TrackListSkeleton.kt` | Selesai & Teruji (5 baris alpha-pulse di layer phase, tanpa per-frame recomposition) |
| Apple Music Design Tokens | `app/src/main/java/com/djlibandro/ui/theme/` | Selesai & Teruji (Color, Shape, Type, Dimens, Motion, Theme) |
| Token & Component Tests | `app/src/test/java/com/djlibandro/ui/` | Selesai & Teruji (termasuk `DjMotionTest.kt`, total 425 unit tests lulus) |
| Floating Selection Bar | `app/src/main/java/com/djlibandro/ui/components/SelectionBar.kt` | Selesai & Teruji (FIX 15 P3) |
| Swipe-to-Select Row Wrapper | `app/src/main/java/com/djlibandro/ui/components/SwipeSelectRow.kt` | Selesai & Teruji (FIX 15 P3) |
| MyTag Rule Engine (Pure Kotlin) | `app/src/main/java/com/djlibandro/mytag/` | Selesai & Teruji (FIX 16 P2: GenreWizard, VocalWizard, TrackTags) |
| MyTag Modal Bottom Sheet | `app/src/main/java/com/djlibandro/ui/mytag/MyTagSheet.kt` | Selesai & Teruji (FIX 16 P3) |
| Tag Summary Row Component | `app/src/main/java/com/djlibandro/ui/components/TagSummaryRow.kt` | Selesai & Teruji (FIX 16 P3) |
| Pembentuk JSON .djcrate | `app/src/main/java/com/djlibandro/crate/DjCrateExporter.kt` | Selesai & Teruji (FIX 17 P2: murni Kotlin, golden test) |
| Crate Screens & ViewModel | `app/src/main/java/com/djlibandro/ui/crates/` | Selesai & Teruji (FIX 17 P3: CratesScreen, CrateDetailScreen, CratesViewModel) |
| Baseline Profile | `app/src/main/baseline-prof.txt` | Selesai & Teruji |
| Keystore Configuration | `keystore.properties` & `app/build.gradle.kts` | Selesai & Teruji (Privat, gitignored) |
| Track Playback Launcher & Order | `app/src/main/java/com/djlibandro/player/TrackPlaybackLauncher.kt`, `PlaybackOrder.kt` | Selesai & Teruji (FIX 10 P4) |
| ViewModel Factory (AppContainer) | `app/src/main/java/com/djlibandro/ui/DjViewModelFactory.kt` | Selesai & Teruji (FIX 10 P5) |
| Library Query Builder (Paging 3) | `app/src/main/java/com/djlibandro/data/db/LibraryQueryBuilder.kt` | Selesai & Teruji (FIX 10 P11a) |
| Crash Logger (Local File) | `app/src/main/java/com/djlibandro/crash/CrashLogger.kt` | Selesai & Teruji (FIX 10 P10b) |
| Crate Name Length Limit | `app/src/main/java/com/djlibandro/ui/library/CrateName.kt` | Selesai & Teruji (FIX 10 P12c) |
| ListStateStore (Hoisted State) | `app/src/main/java/com/djlibandro/ui/components/ListStateStore.kt` | Selesai & Teruji (FIX 7 P4) |
| List Insets (Extended Lists) | `app/src/main/java/com/djlibandro/ui/components/ListInsets.kt` | Selesai & Teruji (FIX 8 P2) |
| Output APK Rilis | `app/build/outputs/apk/release/djlibandro-v1.9.0-build32-release.apk` | Terpasang in-place di Poco X8 Pro 2026-12-18 (1.770 lagu utuh; salinan + APK lama di `C:\backup\djlibandro-release\`) |
| Modul `:libcore` (Kotlin JVM) | `libcore/src/main/kotlin/com/djlibandro/libcore/` | Selesai & Teruji (7/7 conformance = Python `expected.json`) |
| Local Library & TagLib Writer | `app/src/main/java/com/djlibandro/data/local/`, `ui/local/` | Selesai & Teruji (Room v6, TagLib 1.0.5 + AMD-014 WAV merge) |

## 5. Database
Skema SQLite aktual (Room v5 — Migrasi non-destruktif `MIGRATION_4_5`):
- `sources`: id, sc_id, kind, title, url, active, newest_seen_sc_track_id, last_scan_at, `resume_cursor` (TEXT, nullable), `pending_newest_sc_track_id` (INTEGER, nullable)
- `tracks`: id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status, `liked_at`, `analysis_note`, `tag_genre` (TEXT, nullable), `tag_energy` (TEXT, nullable), `tag_vocal` (TEXT, nullable), `tag_status` (TEXT, nullable)
- `track_sources`: track_id, source_id, `acted_at`
- `links`: id, track_id, url, kind, category ('download' | 'social'), host, status, http_code, final_url, checked_at
- `crates`: id, name, created_at *(Crate Library — tidak diubah)*
- `crate_tracks`: crate_id, track_id, added_at *(Crate Library — tidak diubah)*
- `download_crates`: id (INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL), uuid (TEXT NOT NULL UNIQUE), name (TEXT NOT NULL), created_at (INTEGER NOT NULL)
- `download_crate_tracks`: crate_id (INTEGER NOT NULL), track_id (INTEGER NOT NULL), added_at (INTEGER NOT NULL), PRIMARY KEY(crate_id, track_id), FOREIGN KEY(crate_id) REFERENCES download_crates(id) ON DELETE CASCADE, FOREIGN KEY(track_id) REFERENCES tracks(id) ON DELETE CASCADE, INDEX on track_id
- `settings`: key, value

## 6. Desain & Atribusi MIT
### Atribusi Hak Cipta
Adaptasi desain antarmuka dan interaksi mini player, expandable player, medan gradien, palet warna, dan baris daftar diadaptasi dari dua repositori sumber terbuka berikut di bawah lisensi MIT:
- **AppleMusicStylePlayer** (commit `ef83185`, September 2025) © 2025 Alexey Vorobyov.
- **Sim-Radio-SwiftUI** (commit `ad7e50a`, November 2025) © 2025 Alexey Vorobyov.

### Ketentuan Desain FIX 4
- **Aksen Tetap Music Red:** `#FA243C`.
- **Warna Sim-Radio:**
  - `TextSecondary`: `#8D8D93`
  - `TextTertiary`: `#808080`
  - `ArtworkBackground`: `#272729`
  - `ArtworkBorder`: `rgba(255, 255, 255, 0.20)` (0.5dp)
  - `ButtonBackground`: `#1C1C1F`
  - `StrokeGray`: `#464549`
  - `RowPressed`: `#3A3A3C`
  - `PlayerVeil`: `Color(0x66666666)` (white 0.4 @ 0.4)
  - `PlayerTranslucent`: `Color(0xD0C8C8C8)`
- **Radius Bentuk Sim-Radio:**
  - `RadiusMiniPlayer`: 24dp (kapsul tinggi 48dp)
  - `RadiusArtworkRow` & `RadiusArtworkMini`: 5dp
  - `RadiusArtworkFull`: 10dp
- **Performa Android 8.1 Oreo:** Tanpa `RenderEffect`, tanpa `Modifier.blur`, dan tanpa AGSL `RuntimeShader`. Medan gradien dijalankan pada CPU dengan alokasi bitmap kecil (32x56) dan diskalakan via bilinear filter kanvas secara hemat daya (~25fps hanya saat musik diputar dan player terbuka).

## 7. Sedang dikerjakan
**Audit A1 (2026-12-18, belum dirilis):** `ui/settings/PcConnectionViewModel.kt` + `LibraryPcSection.kt` (Settings › Library & PC, Save & Test lewat `SlskdClient.checkConnection` → `SlskdConnectionCheck`), ⚙ di header `LibraryScreen`, `SoulseekScreen` ikon pengaturan → Settings + teks kemajuan (`searchSeconds`, `answersSoFar`, `onProgress`), `NavBar` memakai `Layout` + `navTitleSlot` agar judul tidak tertimpa. Laporan: `00_PUSAT_PANDUAN\laporan\A1-audit-integrasi-publik.md`.

**Fase P7 (2026-12-17):** Local Library menawarkan lagu baru di folder Download (`LocalLibraryRepository.findNewDownloads/importDownloads`, `PrefsDownloadSeenStore`), link SoundCloud ditulis `link_status: unknown`, impor tanpa tag memakai nama file asli. Tes fisik HP (unduh lewat browser HP lalu ketuk baris Download) ada di checklist akhir `00_PUSAT_PANDUAN\laporan\P7-soundcloud-dasbor.md` §5.

Menunggu pengujian manual oleh Malik untuk Versi 1.2.2 (Build 17):
- [ ] Pasang APK 1.2.2 build 17 di atas versi lama; cek Inbox 1699, Queue 0, Library 10 (total 1709).
- [ ] **Library:** putar lagu dari tab Library, `Next` 5–10×, urutan harus sama dengan daftar (Uji 17L manual).
- [ ] **Notifikasi:** matikan aplikasi (recent apps), tekan tombol headset/media, tunggu 15 dtk, tarik bilah notifikasi: notifikasi "djlibandro" tidak boleh menempel. Bila menempel: kabari, buka FIX baru.
- [ ] **Uji 8:** cabut headset saat lagu berputar (harus jeda otomatis).
- [ ] Video FIX 12 yang belum ditonton (`uji0`, `uji16`, `uji16l`, `uji12`) dan screenshot font 1.3/1.5.
- [ ] Butir B1–B9 di `ACUAN.md` §8 (player fokus): konfirmasi mana yang sudah beres di HP.
- [ ] Tutup manual tab browser yang menumpuk.

## 8. Belum dikerjakan (Roadmap Pasca FIX 5)
Berikut hal-hal yang membutuhkan pengujian dan data dari perangkat fisik Malik:
- [ ] **P8 (Pengujian & Profiling Riil di Hardware Samsung J7 Prime):** Baseline FIX 13: Median p95 **16,2 ms** (9 run, `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\baseline\baseline_report.txt`), jank ~4% M1 (bukan 50,67% seperti FIX 12). Kandidat C1/C2 dibatalkan karena regresi (+2,1 ms dan +2,4 ms). Frame rate dan konsumsi baterai/CPU jangka panjang tetap berstatus PERLU MALIK.
- [ ] **Status Temuan Audit Player Fokus (B1–B9):** *(Tetap PERLU MALIK untuk konfirmasi di HP)*
  - **B1 (Tarik turun berat/mental):** *Diperbaiki di kode, belum terverifikasi di HP.* Gestur dipindahkan ke wadah luar tetap (`BoxWithConstraints.fillMaxSize()`), aktif hanya saat `isOpen == true`, dragProgress terpisah, snapTo saat lepas dengan `VelocityTracker`.
  - **B2 (Patah/kedip awal buka):** *Diperbaiki di kode, belum terverifikasi di HP.* Konten layar penuh pre-composed saat `isOpen == true` dan bertahan sampai animasi tutup selesai. Kapsul tetap dikomposisi saat `progress < 1f`.
  - **B3 (Seret tersendat/recompose):** *Diperbaiki di kode, belum terverifikasi di HP.* Eliminasi recomposition body composable via `Modifier.layout { }` dan `graphicsLayer { alpha = ... }`. Layar penuh ukuran tetap `parentWidth x parentHeight`.
  - **B4 (Lompat 24dp di ujung buka/tutup):** *Diperbaiki di kode, belum terverifikasi di HP.* Ukuran parent dinamis dari `parentWidth x parentHeight` (BoxWithConstraints), menghapus lompatan 24dp dan cabang 0.999f.
  - **B5 (Kilatan warna dasar):** *Diperbaiki di kode, belum terverifikasi di HP.* Warna dasar kartu diinterpolasi di fase draw: `drawBehind { drawRect(colorLerp(SurfaceRaised, SurfaceDark, p)) }`.
  - **B6 (Gradien muncul tiba-tiba / pop):** *Diperbaiki di kode, belum terverifikasi di HP.* Initial render gradien sinkron (~1ms), double buffering (2 bitmap swap), 300ms crossfade, warna lama bertahan hingga warna baru siap.
  - **B7 (Beban CPU animasi saat transisi):** *Diperbaiki di kode, belum terverifikasi di HP.* Animasi titik gradien berhenti seketika saat drag/close dimulai; `isExpanded` dibungkus dalam `derivedStateOf`.
  - **B8 (Artwork pop kotak abu):** *Diperbaiki di kode, belum terverifikasi di HP.* Prefetch artwork 500px (`toLargeArtworkUrl`) ke Coil memory/disk cache saat lagu berganti + thumbnail placeholder key.
  - **B9 (Kedip crossfade kapsul/penuh):** *Diperbaiki di kode, belum terverifikasi di HP.* Kurva alpha kapsul 1->0 tuntas di p=0.35, layar penuh 0->1 mulai di p=0.15; dieksekusi di fase draw via `graphicsLayer { alpha = ... }`.
- [x] **Evaluasi Paging 3:** Selesai dikerjakan di FIX 10 (F10-P11) atas keputusan Malik. Room PagingSource + Pager Paging 3 diterapkan pada Inbox, Queue, dan Library untuk mencegah pemuatan ribuan baris sekaligus ke memori.

## 9. Keputusan dan alasan
1–34. *Lihat [docs/LOG-SESI.md](docs/LOG-SESI.md) untuk catatan keputusan Sesi 1 s.d. 15.*
35. **2026-10-17 (FIX 4 U0–U7):** Adaptasi UI/UX Apple Music & Sim-Radio Alexey Vorobyov untuk Samsung Galaxy J7 Prime Android 8.1 Oreo.
36. **2026-10-17 (FIX 4 U1):** Pembaruan token warna dan bentuk di `Color.kt` dan `Shape.kt`.
37. **2026-10-17 (FIX 4 U2):** Mini Player Kapsul 48dp dan Tab Bar Fade.
38. **2026-10-17 (FIX 4 U3–U5):** ExpandablePlayer Kontainer Tunggal & Gradien CPU Rendah Resolusi.
39. **2026-10-17 (FIX 4 U6):** Standardisasi Baris Daftar Lagu & Indikator Equalizer 5-Batang.
40. **2026-10-17 (FIX 5 P0–P9):** Standardisasi Dimensi Header, Navigasi Konsisten, Alignment Crate Chip, Tombol Aksi Queue Satu Baris, dan Restrukturisasi Player Fokus B1–B9. *Alasan:* Mengeliminasi loncatan judul antar-layar (D1), merapikan header Inbox (A1, A2), memberikan margin melayang 6dp pada kapsul di atas tab bar + padding scroll daftar 110dp (D3, A4), menyejajarkan New Crate dengan Date Added pada margin 16dp dari kanan layar (A5, A6), merampingkan tombol Queue Done/Not done ke tinggi 40dp (HeaderPillHeight) agar muat satu baris dan hemat 28dp tinggi baris (A9), serta merestrukturisasi gestur dan visual rendering ExpandablePlayer (B1–B9).
41. **2026-10-17 (FIX 5 P9b):** Perbaikan Transisi Player, Lebar Kapsul Card Box, Tombol Aksi Queue, dan HeaderPillWidth 108dp. *Alasan:* Menghilangkan frame pembaca progressAnim.value lama dengan menjalankan snapTo(dragProgress) sebelum isDragging=false di dalam coroutine; mengganti animasi lepas drag dengan spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 400f) agar initialVelocity berpengaruh; memperbaiki batas lebar kapsul di dalam Card Box ke parentWidth - 24.dp agar tombol Next tidak terpotong (sementara layar penuh tetap parentWidth); memastikan seluruh jalur penutupan player (BackHandler, onCollapse, drag dismiss) mengatur isOpen=false setelah animasi selesai; mengoreksi testQueueRowHeightReduction ke selisih 28dp (80dp vs 52dp baris tombol, 68dp vs 40dp tombol); serta mengembalikan jarak ikon-teks pil Scan ke 6dp dan melebarkan HeaderPillWidth ke 108dp agar teks "Scanning…" muat tanpa terpotong.
42. **2026-10-17 (FIX 5 P9c):** Eliminasi Pembacaan Progress di Komposisi dan Pencegahan Lompat saat Menangkap Gestur. *Alasan:* Mengganti pembacaan `if (currentProgress() < 1f)` di badan composable dengan `val showCapsule by remember { derivedStateOf { currentProgress() < 1f } }` sehingga tidak ada recomposition per frame animasi; menambahkan penundaan satu frame `withFrameNanos { }` pada `onExpandClick` setelah `isOpen = true` agar konten layar penuh terkomposisi sebelum animasi bergerak (dan menghapus `snapTo(0f)`); serta menyimpan `startProgress = currentProgress()` pada `onDragStart` dan memperbarui `dragToProgress(startProgress, totalDragY, screenHeight)` agar tidak terjadi lonjakan saat gestur drag menangkap player di tengah animasi transisi. Status: *Diperbaiki di kode, belum terverifikasi di HP.*
43. **2026-10-18 (FIX 5 P10):** Format Nama File APK Memuat VersionName dan VersionCode Dinamis. *Alasan:* Malik perlu mengetahui build mana yang sedang dites. Format file ditetapkan menjadi `djlibandro-v<versionName>-build<versionCode>-<buildType>.apk` (contoh: `djlibandro-v1.0.6-build7-release.apk`). `versionName` dan `versionCode` dibaca langsung dari `android.defaultConfig` (satu sumber kebenaran). Di AGP 9.0.1, `applicationVariants` telah dihapus dan `outputFileName` tidak tersedia pada API publik `VariantOutput`. Oleh karena itu, diimplementasikan Gradle copy task `copy<BuildType>ApkWithVersion` di dalam `androidComponents.onVariants` yang menyalin APK ke `app/build/outputs/apk/<buildType>/` dengan nama bervariasi secara otomatis saat assemble dijalankan, tanpa mengubah signing, R8, atau integritas isi APK.
44. **2026-10-26 (FIX 15 P1–P5):** Bulk Selection di Inbox (K8, I5, I7, I13). *Alasan:* Malik membutuhkan cara cepat memilah ribuan lagu di Inbox tanpa harus memindahkan satu per satu via dropdown link.
    - **K8 (Gestur Swipe to Select & Floating Bar):** Menggunakan `SwipeToDismissBox` (EndToStart) yang langsung membal kembali (`confirmValueChange` return false). Begitu baris disapu, aplikasi masuk ke mode seleksi (`selectionActive == true`). Bar aksi mengambang (`SelectionBar.kt`) muncul di bawah dengan latar `SurfaceRaised`, border tipis, padding 52dp di atas tab bar (atau di atas mini player kapsul bila lagu sedang berputar), menampilkan `$N selected`, tombol `Clear`, dan tombol `Move to Queue`. Saat mode seleksi aktif, mengetuk baris mana pun berfungsi toggle/untoggle pilihan tanpa membuka dropdown link atau memicu aksi lain.
    - **I5 (Proteksi Lagu Tanpa Link):** Lagu tanpa tautan download aktif (`track.links.none { it.category == "download" && it.status != "dead" }`, link berstatus "dead" tidak dihitung) tidak bisa dipilih dan dilarang masuk ke Queue karena tujuan Queue adalah mengunduh file audio. Menyapu baris tanpa link ditolak seketika dan memicu Toast *"No download link"*. Baris tersebut tidak dapat dipilih.
    - **I7 (Persistensi Seleksi Lintas Filter & Scroll):** Kumpulan `selectedIds` disimpan di `InboxViewModel` dalam bentuk `Set<Long>`. Seleksi tetap utuh saat pengguna beralih antar filter chip (`All` / `Has link`) maupun saat menggulir daftar ratusan baris ke atas dan ke bawah. Seleksi dibersihkan secara otomatis hanya saat pengguna: (1) berganti akun sumber, (2) menekan tombol `Clear`, (3) menekan tombol `Back` sistem (ditangani oleh `BackHandler` prioritas pertama), atau (4) berhasil mengeksekusi `Move to Queue`.
    - **I13 (Undo Single-Step):** Menekan `Move to Queue` memindahkan seluruh trek yang dipilih ke tabel `queue` dan menampilkan Snackbar *"N moved to Queue"* dengan aksi *"Undo"*. Satu `Undo` mengembalikan tepat id yang dipindah kembali ke status `inbox` dalam satu transaksi Room. Jika pengguna berpindah atau waktu habis, pemindahan bersifat permanen.
    - **Batch Room Database Chunking:** Operasi `updateTracksState` di `TrackDao` dan `DjRepository` membagi daftar ID ke dalam potongan maksimal 500 ID per chunk di dalam `inTransaction` untuk mencegah batas ekspresi SQLite 999 variabel (`too many SQL variables`).
45. **2026-10-27 (FIX 17 P1–P5):** Crate Download Sementara dan Ekspor Berkas `.djcrate` (K2, K7, K9, I5–I9). *Alasan:* Malik memerlukan alur kurasi cepat dari Queue ke komputer DJ tanpa server dan tanpa menyentuh crate Library.
    - **K2 (File Export Berkas Tanpa Server):** Ekspor berkas `.djcrate` berformat JSON UTF-8 via Storage Access Framework (`ActivityResultContracts.CreateDocument("application/json")`), tanpa menambah izin penyimpanan baru (minSdk 27 mendukung SAF), tanpa sync server, tanpa FileProvider atau ACTION_SEND.
    - **K7 (Crate Sementara Terpisah dari Crate Library):** Crate download disimpan di tabel `download_crates` dan `download_crate_tracks`, sama sekali tidak menyentuh tabel `crates` dan `crate_tracks` milik Library.
    - **K9 (Tombol Add to Crate di Baris Queue):** Setiap lagu di tab Queue memiliki tombol "Add to crate" di samping tombol Done/Not done. Mengetuk tombol saat belum ada crate langsung memunculkan dialog pembuatan crate baru; jika sudah ada crate, memunculkan modal sheet untuk memilih crate yang ada atau membuat crate baru.
    - **I5 (Proteksi Lagu Tanpa Download Link):** Lagu tanpa tautan download aktif (`!hasActiveDownloadLink()`) tidak dapat ditambahkan ke crate dan memicu Toast *"No download link"*.
    - **I6 (Link Pertama Download Sebagai Target Ekspor):** Ekspor mengambil elemen pertama `links.filter { category == "download" }` menurut urutan relasi Room (sama dengan dropdown TrackRow), menyertakan `url`, `kind`, `host`, dan `status`.
    - **I7 (Persistensi Seleksi & Data):** Data crate dan trek tersimpan persisten di Room v5 dengan cascade delete.
    - **I8 (Crate dan Lagu Tetap Ada Setelah Ekspor):** Setelah ekspor sukses, crate dan lagu di Queue tetap utuh tanpa berubah status Done/Not done. Crate hanya dihapus manual oleh pengguna melalui tombol Delete crate.
    - **I9 (Nama Crate Bawaan & Sanitasi):** Nama crate bawaan berformat `Crate <yyyy-MM-dd HH:mm>`. Karakter terlarang pada nama berkas Windows (`\ / : * ? " < > |`) diganti dengan `_` dan panjang nama dibatasi maksimal 80 karakter.

## 10. Masalah diketahui & Solusi Ditemukan
*(Untuk daftar masalah Sesi 1–15, lihat [docs/LOG-SESI.md](docs/LOG-SESI.md))*
- **Ketidakcocokan Tipe CornerRadius di ArtworkView:** `RadiusArtworkRow` bertipe `RoundedCornerShape` sedangkan `ArtworkView` membutuhkan `Dp`. Solusi: Gunakan token `RadiusArtworkMini` (5.dp) untuk parameter Dp `ArtworkView`.
- **Glitch 1-Frame Saat Drag Selesai:** `isDragging = false` sebelum `snapTo` membaca nilai progressAnim lama. Solusi: `snapTo(dragProgress)` sebelum `isDragging = false` di dalam coroutine.
- **Tombol Next MiniPlayer Terpotong Saat Collapsed:** Card Box membatasi lebar ke `parentWidth - 24.dp`, tetapi MiniPlayer di dalamnya menggunakan `fillMaxWidth()` dari constraint penuh `parentWidth` sehingga terpotong 24dp di sisi kanan. Solusi: Bungkus MiniPlayer dengan `Modifier.width(parentWidth - 24.dp)`.
- **Teks Scanning… Terpotong di 100dp:** Spinner 14dp + jarak 6dp + teks 13sp SemiBold + padding 16dp membutuhkan ~102dp. Solusi: Naikkan `HeaderPillWidth` ke 108dp dan kembalikan jarak ikon-teks ke 6dp.
- **Recomposition Badan Composable pada MiniPlayer:** Evaluasi `if (currentProgress() < 1f)` langsung di badan composable menyebabkan recomposition tiap frame transisi. Solusi: Bungkus dalam `val showCapsule by remember { derivedStateOf { currentProgress() < 1f } }`.
- **Lompatan Progress saat Gestur Menangkap Player di Tengah Gerak:** Gestur mengasumsikan start progress selalu 1f sehingga saat disentuh di tengah animasi nilai progress melompat ke 1f. Solusi: Tangkap `startProgress = currentProgress()` saat `onDragStart`, batalkan animasi dengan `snapTo`, dan hitung `dragProgress = dragToProgress(startProgress, totalDragY, height)`.
- **Crash Tombol Media saat Idle/Jeda (RemoteServiceException) [FIX 13 P1]:**
  - `[area]`: `PlaybackService.kt` & Media3 MediaSession.
  - `[repro]`: Kirim keyevent media (126, 127, 85) saat aplikasi baru dibuat atau pemutar sedang idle/paused.
  - `[root cause]`: Terbukti. Pada Build 15, S1 crash 3/3 (kunci 126, 127, 85); javap `androidx.media3.session.MediaSessionService` membuktikan `onGetSession() == null` langsung `ireturn` tanpa memanggil `startForeground()`. Langkah A `ensureSession()` saja (`e93425f`) belum cukup (S1/126 crash: "Bringing down service while still waiting for start foreground", bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\p1_e93425f_only_s1_126.log`). H1b (sesi ada tapi jeda) tidak mereproduksi crash di build 15 (S2 dan S3 tidak crash).
  - `[fix]`: Langkah B dipertahankan (`be32b05`, `00b797d`): `ensureForegroundNotification()` saat `onCreate()` dan `onStartCommand()` menaikkan service ke foreground dengan notifikasi placeholder (id 1001) segera saat `ACTION_MEDIA_BUTTON` tiba.
  - `[validasi]`: Matriks 15/15 skenario (S1-S4 dengan keyevents 126, 127, 85, 87, 88) lolos 100% pada biner terpasang dengan 0 crash (bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\p1_matrix_build16_final.txt`). Efek samping notifikasi idle dicatat di T3: notifikasi id 1001 masih tertinggal pada +15 dtk meskipun service telah idle/mati (bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\t3_notif_s1_126.txt`, `t3_notif_s1_127.txt`, `t3_notif_s1_126.png`, `t3_notif_s1_127.png`), diteruskan untuk keputusan Malik di FIX 14.
- **Kegagalan Penambahan & Pemindaian Playlist SoundCloud [FIX 13 P2]:**
  - `[area]`: `SoundCloudClient.kt` & `SoundCloudScanner.kt`.
  - `[repro]`: Tambahkan tautan playlist/set SoundCloud (contoh: `https://soundcloud.com/officialmonomusic/sets/mono-usb-001`).
  - `[root cause]`: API v2 SoundCloud mengembalikan array 12 trek dengan 5 trek lengkap dan 7 trek unhydrated stub (`{"id":..., "kind":"track"}`) tanpa atribut `title`, `permalink_url`, dan `media`. Parser JSON melempar `SerializationException: Field 'title' is required … $.tracks[5]`.
  - `[fix]`: Mengimplementasikan `SafeResolveTrackListSerializer` dan `SoundCloudPlaylistTrackDto` untuk menoleransi stub unhydrated pada fase resolve, serta fungsi batch `getTracksByIds()` untuk menghidrasi stub trek (7/7 sukses) saat pemindaian (`SoundCloudScanner`).
  - `[validasi]`: URL playlist A berhasil di-resolve ("Resolved: MONO USB 001 (playlist)"), discan menghasilkan 12 trek lengkap ke Inbox, dan dihapus kembali secara bersih dengan Inbox kembali tepat 1709 lagu (bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\p2_resolve_logcat.txt`, `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\check_soundcloud_a.py`, `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\uji2_dialog_resolved_online.xml`, `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\t4_after_inbox.xml`).
- **Jank Gulir pada InboxScreen [FIX 13 P3] — DIBATALKAN:**
  - `[status]`: Dibatalkan dan di-revert (revert C2 `2d3d109`, C1 `abb6191`).
  - `[hasil pengukuran median dari 9 run per set]`:
    - Baseline: Median p95 **16,2 ms**, Median p99 22,5 ms (bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\baseline\baseline_report.txt`)
    - C1 (`derivedStateOf`): Median p95 **18,3 ms**, Median p99 20,6 ms (bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\candidate_c1\c1_report.txt`)
    - C2 (crossfade off): Median p95 **18,6 ms**, Median p99 20,2 ms (bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\candidate_c2\c2_report.txt`)
  - `[alasan revert]`: Kedua kandidat tidak memenuhi aturan penerimaan (median p95 turun ≥ 2 ms dari baseline; keduanya justru lebih buruk 2,1 ms dan 2,4 ms). Selisih p95 antar-ulangan baseline M1 7,6 ms, M1h 4,1 ms, M2 11,0 ms (> batas derau 4 ms di FIX-13_PROMPT.md P3). Angka FIX 12 (3.902 frame, jank 50,67%, p95 36 ms) tidak terulang: baseline FIX 13 = ±1.243 frame, jank ±4%, p95 ±16,6 ms dengan gerakan swipe yang sama. Dua cacat metode dicatat: kolom "Slow Draw" di `*_report.txt` selalu 0 (parser `analyze_framestats.py` mencocokkan "Number Slow Issue Draw Commands:", sedangkan gfxinfo menulis "Number Slow issue draw commands:"), dan `cmd package compile -m speed-profile -f` tidak dijalankan sebelum pengukuran. Seluruh klaim lama mengenai reduksi frame draw dan penurunan latency p95 pada kandidat gulir telah dibatalkan dan dihapus.
- **Belum Teruji di Build 16:**
  - Uji 5, 6, 7, 10, 12, 13, 17L, 18, 19 (kriteria ketat `FIX-13_PROMPT.md` §4b belum terpenuhi). Uji 17L: skrip gagal membaca metadata (`'null\nqueueTitle=null'`, 45/45 "tidak sesuai"), **bukan** bukti regresi maupun bukti lolos; diuji manual oleh Malik.
- **Keputusan Desain Sadar (Diketahui, Tidak Diubah):**
  - Tombol ikon header 44dp (`LibraryScreen.kt:134, 148`, `InboxScreen.kt:148`) berada di bawah anjuran Material 48dp; Malik memilih tetap 44dp.
  - Tinggi tombol pil Queue tetap 40dp (`QueueTrackRow.kt:224, 257`) sementara teks mengikuti ukuran huruf sistem.
  - Pencarian SQLite `LIKE` Library mengabaikan huruf besar/kecil hanya untuk karakter A–Z (huruf non-Latin/beraksen diabaikan sesuai keputusan Malik).
- **Notifikasi tombol media saat idle:** **tidak terbukti** tertinggal (PNG t3 + `services (nothing)`); bila Malik melihatnya di HP, buka FIX baru dengan `dumpsys notification | findstr "NotificationRecord"`.

## 11. Hasil uji dan benchmark
- **Rilis & Verifikasi FIX 17 (27 Okt 2026):**
  - **Versi Aplikasi:** VersionCode = 21, VersionName = "1.5.0" (Build 21).
  - **Ukuran APK Rilis:** **3.60 MB** (3.598.148 bytes), siap sideload in-place di Samsung Galaxy J7 Prime tanpa kehilangan data.
  - **Verifikasi Tanda Tangan:** **Lolos 100%** via `apksigner` dengan **APK Signature Scheme v2** (1 signer, validitas hingga 2054).
  - **Hasil Pengujian Unit:** **333/333 unit tests passing (100% Lolos)** tanpa kegagalan (0 failures, 0 ignored across 50 test suites).
  - **Verifikasi Fisik di Samsung Galaxy J7 Prime (device 3300dae0968f937b):**
    - Cadangan database pra-uji: `cadangan_fix17.ab` berukuran 504.978 bytes (504 KB > 1 KB, sukses).
    - Pemasangan: `adb install -r` sukses tanpa uninstal; data 1709 trek utuh; tag lama tetap terjaga; logcat crash buffer bersih (0 crash).
    - Uji Add to crate 3 lagu dari Queue: urutan lagu ditambahkan terjaga sempurna (`I CRY HARDER IN BRAZIL`, `LOVE FOUND LOVE`, `Pitbul Timber`).
    - Uji penolakan duplikasi: penambahan lagu yang sama ditolak (status tetap 3 lagu, tanpa ganda).
    - Uji hapus lagu dari crate: menghapus 1 lagu menyisakan 2 lagu; menghapus crate tidak menghapus lagu dari Queue (lagu tetap utuh di Queue).
    - Uji ekspor SAF: berkas `.djcrate` tersimpan di `/sdcard/Download/` ditarik via `adb pull` ke `_uji_adb/fix17/2026-10-27/t4_sample.djcrate`; tervalidasi JSON valid, `format == "djcrate"`, `schemaVersion == 1`, jumlah dan urutan 3 lagu benar, link download pertama cocok, tags Untested terbawa benar.
    - Uji pembatalan SAF: menekan tombol kembali saat pemilih dokumen terbuka tidak menimbulkan crash dan tidak menghasilkan berkas sampah.
    - Matriks kontrol media: 15/15 pengujian (5 kunci × 3 skenario: Playing, Paused, Idle) lolos dengan 0 crash.
- **Rilis & Verifikasi FIX 16 (27 Okt 2026):**
  - **Versi Aplikasi:** VersionCode = 20, VersionName = "1.4.0" (Build 20).
  - **Ukuran APK Rilis:** **3.58 MB** (3.578.472 bytes), siap sideload in-place di Samsung Galaxy J7 Prime tanpa kehilangan data.
  - **Verifikasi Tanda Tangan:** **Lolos 100%** via `apksigner` dengan **APK Signature Scheme v2** (1 signer, validitas hingga 2054).
  - **Hasil Pengujian Unit:** **295/295 unit tests passing (100% Lolos)** tanpa kegagalan (0 failures, 0 ignored across 47 test suites).
  - **Verifikasi Fisik di Samsung Galaxy J7 Prime (device 3300dae0968f937b):**
    - Cadangan database pra-uji: `cadangan_fix16.ab` berukuran 0 bytes (≤ 1 KB; cadangan gagal dicatat jujur sesuai instruksi).
    - Pemasangan: `adb install -r` sukses tanpa uninstal; data 1709 trek utuh (Queue 2, Library 10, Inbox 1697); logcat crash bersih.
    - Jalur 1 (seluruh genre dijawab Tidak → fallback Pop/Dance): teruji lolos via dump UI `jalur1_popdance.xml`.
    - Jalur 2 (Sample dua Ya → Sample langsung terpilih): teruji lolos via dump UI `jalur2_sample.xml`.
    - Jalur 3 (Sample Tidak, Jersey Club dua Ya → Jersey Club): teruji lolos via dump UI `jalur3_jersey.xml`.
    - Jalur 4 (Penyimpanan dan tampilan Queue): GENRE Jersey Club, ENERGY High, VOCAL Kosongkan, STATUS Untested disimpan; baris Queue menampilkan chip tag `Jersey Club · High · Untested`; tetap persisten setelah restart aplikasi (bukti: `jalur4_after_save_queue.xml`, `jalur4_reopen_app.xml`).
    - Jalur 5 (Buka ulang dan modifikasi tag): Trek bertag langsung membuka layar RINGKASAN; ubah ENERGY menjadi Peak dan simpan; chip tag langsung terbarukan menjadi `Jersey Club · Peak · Untested` (bukti: `jalur5_reopen_sheet.xml`, `jalur5_after_peak_saved.xml`).
    - Tombol Back hardware: Menutup bottom sheet tanpa menyimpan perubahan; verifikasi lolos (bukti: `after_back_pressed.xml`).
    - Pindah ke Library: Tekan "Done", lagu berpindah ke Library; baris Library menampilkan chip tag identik `Jersey Club · Peak · Untested` (bukti: `library_with_tagged_track.xml`).
- **Rilis & Verifikasi FIX 15 (26 Okt 2026):**
  - **Versi Aplikasi:** VersionCode = 18, VersionName = "1.3.0" (Build 18).
  - **Ukuran APK Rilis:** **3.56 MB**, siap sideload in-place di Samsung Galaxy J7 Prime tanpa kehilangan data.
  - **Verifikasi Tanda Tangan:** **Lolos 100%** via `apksigner` dengan **APK Signature Scheme v2**.
  - **Hasil Pengujian Unit:** **262/262 unit tests passing (100% Lolos)** tanpa kegagalan (0 failures, 0 ignored across 43 test suites).
  - **Verifikasi Fisik di Samsung Galaxy J7 Prime:** Gestur swipe to select, selection floating bar, Move to Queue batching inTransaction per 500 ID, Undo single-step snackbar, persistensi seleksi, dan proteksi trek tanpa link teruji lolos 100%.
- **Rilis & Verifikasi FIX 14 (25 Okt 2026):**
  - **Versi Aplikasi:** VersionCode = 17, VersionName = "1.2.2" (Build 17).
  - **Ukuran APK Rilis:** **3.53 MB** (3.532.609 bytes), siap sideload in-place di Samsung Galaxy J7 Prime tanpa kehilangan data.
  - **Verifikasi Tanda Tangan:** **Lolos 100%** via `apksigner` dengan **APK Signature Scheme v2** (1 signer, validitas hingga 2054).
  - **Hasil Pengujian Unit:** **256/256 unit tests passing (100% Lolos)** tanpa kegagalan (0 failures, 0 ignored across 42 test suites, bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix14\2026-10-25\t7_tests.txt`).
  - **Verifikasi Fisik di Samsung Galaxy J7 Prime:**
    - R1: Nilai bawaan versionName/versionCode di `CrashLogger.writeCrashLog` dihapus bersih (bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix14\2026-10-25\r1_compile_failure.txt`, `r1_tests.txt`).
    - R2: Pembacaan crash log di layar Sources dipindahkan ke `Dispatchers.IO` via `LaunchedEffect` dan `scope.launch`; teruji di HP Samsung J7 Prime dengan tombol "Copy last crash log" berhasil ditekan dan hilang (bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix14\2026-10-25\r2_sources_before_tap.xml`, `r2_sources_after_tap.xml`, `r2_validation.txt`).
    - R3: Pencatatan galat eksplisit `Log.w` ditambahkan pada `ensureForegroundNotification()` saat `startForeground` gagal (bukti: diff commit `8eb1ce1`, `D:\08_VIBECODE_PROJECT\_uji_adb\fix14\2026-10-25\r3_tests.txt`).
    - R4: Kebersihan repo terwujud (5 berkas prompt FIX-11..14 dilacak, `native/` terkonfirmasi bersih, tidak ada sampah berkas).
    - R6: Folder bukti `_uji_adb` dibersihkan (PNG t3 pribadi dihapus dan dicatat di `t3_NOTE.txt`, `aar_temp` diarsipkan ke `_arsip\aar_temp-2026-10-25.zip` [960 KB] dan dihapus, total berkas `fix13` turun dari 404 menjadi 139 berkas, `README.md` dibuat rapi).
    - R7: Matriks tombol media 15/15 skenario (S1-S4 dengan keyevents 126, 127, 85, 87, 88) lolos 100% tanpa crash pada biner 1.2.2 build 17 terpasang (bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix14\2026-10-25\t7_matrix.txt`). Smoke test pemutaran dan transisi Next 3x lolos dengan perubahan judul terekam di media_session (bukti: `t7_smoke.txt`). Total lagu database utuh 1709 lagu (Inbox 1699, Queue 0, Library 10; selisih Inbox -10 karena 10 track di Library). Pengaturan HP dipulihkan ke nilai awal (bukti: `t7_settings_restored.txt`).
- **Rilis & Verifikasi FIX 13 / 13b (25 Okt 2026):**
  - **Versi Aplikasi:** VersionCode = 16, VersionName = "1.2.1" (Build 16).
  - **Ukuran APK Rilis:** **3.53 MB** (3.532.614 bytes), siap sideload in-place di Samsung Galaxy J7 Prime tanpa kehilangan data.
  - **Verifikasi Tanda Tangan:** **Lolos 100%** via `apksigner` dengan **APK Signature Scheme v2** (1 signer, validitas hingga 2054).
  - **Hasil Pengujian Unit:** **256/256 unit tests passing (100% Lolos)** tanpa kegagalan (0 failures, 0 ignored across 42 test suites, bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\t6_tests.txt`).
  - **Verifikasi Fisik di Samsung Galaxy J7 Prime:**
    - P1: 15/15 skenario matriks tombol media (S1-S4) lolos 100% dengan 0 crash pada biner terpasang (bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\p1_matrix_build16_final.txt`). Efek samping notifikasi idle dicatat di T3 (`D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\t3_notif_s1_126.txt`, `t3_notif_s1_127.txt`).
    - P2: Playlist URL A resolve dan scan 12 trek lolos 100% (5 lengkap + 7 hidrasi stub), sumber A dihapus bersih dan Inbox kembali utuh tepat 1709 lagu (bukti: `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\p2_resolve_logcat.txt`, `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\check_soundcloud_a.py`, `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\t4_after_inbox.xml`).
    - P3: Dibatalkan (revert C1 `abb6191`, C2 `2d3d109`). Benchmark median 9 run: Baseline p95 **16,2 ms** (p99 22,5 ms); C1 p95 **18,3 ms** (p99 20,6 ms); C2 p95 **18,6 ms** (p99 20,2 ms).
    - P4: Uji 2 dan 3 LULUS. Uji 5, 6, 7, 10, 12, 13, 17L, 18, 19 berstatus belum teruji di build 16 (Uji 17L diuji manual oleh Malik).
- **Rilis & Verifikasi FIX 10 (21 Okt 2026):**
  - **Versi Aplikasi:** VersionCode = 15, VersionName = "1.2.0" (Build 15).
  - **Ukuran APK Rilis:** **3.52 MB** (3.516.226 bytes), siap sideload in-place di Samsung Galaxy J7 Prime tanpa kehilangan data.
  - **Verifikasi Tanda Tangan:** **Lolos 100%** via `apksigner` dengan **APK Signature Scheme v2** (1 signer, validitas hingga 2054).
  - **Hasil Pengujian Unit:** **249/249 unit tests passing (100% Lolos)** tanpa kegagalan (0 failures, 0 ignored across 32 test suites).
- **Rilis & Verifikasi FIX 5 (18 Okt 2026):**
  - **Versi Aplikasi:** VersionCode = 7, VersionName = "1.0.6" (Build 7, memuat perbaikan P9b & P9c).
  - **Ukuran APK Rilis:** **3.45 MB** (3.449.972 bytes).
  - **Hasil Pengujian Unit:** **146/146 unit tests passing (100% Lolos)**.
- **Rilis & Verifikasi FIX 4 (17 Okt 2026):**
  - **Versi Aplikasi:** VersionCode = 5, VersionName = "1.0.4".
  - **Ukuran APK Rilis:** **3.45 MB** (3.449.967 bytes).
  - **Hasil Pengujian Unit:** **136/136 unit tests passing (100% Lolos)**.

## 12. Skill
Semua 5 skill terpasang di folder `.agent/skills/` dan diduplikasi rapi di folder `skills/` sesuai PRD Bagian 6:
1. `caveman`: [ANDROID-ADAPTATION.md](.agent/skills/caveman/ANDROID-ADAPTATION.md)
2. `ponytail`: [ANDROID-ADAPTATION.md](.agent/skills/ponytail/ANDROID-ADAPTATION.md)
3. `ui-ux-pro-max`: [ANDROID-ADAPTATION.md](.agent/skills/ui-ux-pro-max/ANDROID-ADAPTATION.md)
4. `no-ai-slop`: [ANDROID-ADAPTATION.md](.agent/skills/no-ai-slop/ANDROID-ADAPTATION.md)
5. `superpowers`: [ANDROID-ADAPTATION.md](.agent/skills/superpowers/ANDROID-ADAPTATION.md)

## 13. Log sesi
Seluruh catatan log sesi historis dan kronologi pengembangan (Sesi 1 s.d. Sesi 27) telah diarsipkan secara rapi di:
**[docs/LOG-SESI.md](docs/LOG-SESI.md)**

## 13b. Batas dan Aturan Jangka Panjang
1. **Jangan pernah `fallbackToDestructiveMigration`:** Setiap perubahan skema Room wajib dibuatkan migrasi eksplisit dan diuji terhadap skema yang diekspor di `app/schemas/`.
2. **Ketergantungan API SoundCloud Tidak Resmi:** Aplikasi bergantung pada API v2 SoundCloud publik dan scraping `client_id` dari web. Jika struktur web SoundCloud berubah, scan mungkin gagal sementara; gejalanya adalah pesan error ramah, bukan crash aplikasi.
3. **Penyimpanan Kredensial Keystore:** File `app/release.jks` dan `keystore.properties` wajib memiliki salinan cadangan di luar mesin kerja (mis. flashdisk atau Google Drive pribadi).
4. **Batas Beban Pengujian:** Pengujian beban lokal Room/Robolectric terverifikasi hingga 5.000 lagu di mesin pengembangan; performa di hardware riil J7 Prime bergantung pada paging lazy load.
5. **Jejak Crash Lokal:** Aplikasi dilengkapi handler crash lokal yang mencatat stack trace terakhir ke `filesDir/crash/last_crash.txt`, dapat disalin via tombol *"Copy last crash log"* di layar Sources.
6. **Auto Backup Bawaan Android:** Pengaturan `allowBackup="true"` dibiarkan aktif sesuai keputusan Malik; data database Room dapat dicadangkan oleh sistem Android ke Google Drive pengguna jika fitur cadangan aktif di HP.
7. **Batas Visual & Aksesibilitas Terencana:** Batas nama crate 40 karakter, tombol ikon header 44dp, dan tinggi tombol pil Queue 40dp adalah keputusan sadar Malik untuk efisiensi ruang layar.

## 13c. Spesifikasi Berkas `.djcrate` v1 (Dibekukan)

Berkas JSON UTF-8, ekstensi `.djcrate`, nama `<nama-crate>_<yyyyMMdd-HHmm>.djcrate` (karakter terlarang di Windows `\ / : * ? " < > |` diganti `_`, panjang maksimal 80 karakter).

```json
{
  "format": "djcrate",
  "schemaVersion": 1,
  "crate": { "id": "uuid-v4", "name": "Friday batch", "createdAt": "2026-10-27T10:15:00Z", "exportedAt": "2026-10-27T10:40:00Z" },
  "app": { "name": "djlibandro", "versionName": "1.5.0" },
  "tracks": [
    {
      "scTrackId": 2391621642,
      "title": "…", "artist": "…",
      "artworkUrl": "https://… atau null",
      "permalinkUrl": "https://soundcloud.com/…",
      "link": { "url": "https://…", "kind": "download_button", "host": "…", "status": "alive" },
      "tags": { "genre": "UK Garage", "energy": "High", "vocal": "Rap", "status": "Untested" }
    }
  ]
}
```

- `link` = **link pertama** dengan `category == "download"` menurut urutan relasi Room (urutan yang sama dengan dropdown TrackRow); `null` bila tidak ada (I6).
- `tags.genre|energy|vocal` bisa `null` (belum diisi/dikosongkan). `tags.status` selalu salah satu dari `Untested|Proven|Flopped`.
- Nilai tag **persis** label acuan: genre `House, Afro, UK Garage, Jersey Club, Baile/Miami, Hip-Hop, R&B, Pop/Dance, Bass, Breaks, Sample`; energy `Low, Mid, High, Peak`; vocal `Pop, R&B, Rap, Indo, Instrumental`.
- Urutan `tracks` = urutan lagu ditambahkan ke crate. Waktu ISO-8601 UTC.
- Desktop **menolak** `format != "djcrate"` atau `schemaVersion` yang tidak dikenal dengan pesan jelas; field tak dikenal diabaikan.

---

## 14. Panduan Sideload Manual untuk Malik (Historis: Samsung Galaxy J7 Prime) — Versi 1.5.0 (Build 21)

File APK rilis **v1.5.0 (Build 21)** telah selesai dikompilasi, dioptimasi dengan R8, dipaketkan dengan Baseline Profile, dan ditandatangani mandiri menggunakan sertifikat rilis resmi yang sama. Versi 1.5.0 ini menghadirkan fitur Crate Download sementara dan ekspor berkas `.djcrate` (K2, K7, K9, I5-I9: tombol Add to crate di baris Queue, dialog pembuatan dan pemilihan crate, layar daftar dan detail Crate, ekspor SAF CreateDocument tanpa izin baru, persistensi Room v5 MIGRATION_4_5 tabel `download_crates` dan `download_crate_tracks`), serta memverifikasi kestabilan sistem di HP Samsung Galaxy J7 Prime dengan 0 data loss.

> [!IMPORTANT]
> **Pembaruan Langsung (In-Place Update):** Jangan hapus (uninstall) aplikasi lama! Cukup pasang file APK baru ini langsung di atas versi sebelumnya. Database Room v5 akan mempertahankan seluruh ~1709 trek yang sudah tersimpan, tag MyTag, maupun crate Library secara utuh 100% via migrasi otomatis MIGRATION_4_5.

### 14.1 Lokasi File APK
- **Path di Laptop:** `C:\08_VIBECODE_PROJECT\djlibandro\app\build\outputs\apk\release\djlibandro-v1.5.0-build21-release.apk`
- **Versi:** `1.5.0` (versionCode = `21`)
- **Tanda Tangan:** APK Signature Scheme v2 (Valid hingga tahun 2054 dengan keystore resmi `app/release.jks`)

### 14.2 Cara Mentransfer File ke HP Samsung J7 Prime
1. **Kabel Data USB (Metode Rekomendasi):**
   - Hubungkan HP Samsung Galaxy J7 Prime ke laptop dengan kabel USB.
   - Pada layar HP, pilih **Transferring files (MTP)**.
   - Buka File Explorer di laptop, masuk ke penyimpanan HP (*Samsung Galaxy J7 Prime* -> *Phone* -> folder *Download*).
   - Salin file `djlibandro-v1.5.0-build21-release.apk` ke folder *Download* tersebut.
2. **Alternatif Server Lokal (Wi-Fi Satu Jaringan):**
   - Di terminal laptop, jalankan:
     ```powershell
     python -m http.server 8000 --directory "C:\08_VIBECODE_PROJECT\djlibandro\app\build\outputs\apk\release"
     ```
   - Buka Chrome di HP J7 Prime dan akses `http://<IP_LAPTOP>:8000/djlibandro-v1.5.0-build21-release.apk` untuk mengunduh seketika.

### 14.3 Melakukan Pemasangan Update (In-Place Update)
1. Buka aplikasi **My Files** (File Saya) bawaan Samsung di HP J7 Prime.
2. Buka folder **Internal Storage** -> **Download**.
3. Ketuk file `djlibandro-v1.5.0-build21-release.apk`.
4. Tekan tombol **Install** (Pasang).
5. Tunggu beberapa detik hingga proses instalasi selesai, lalu tekan **Open** (Buka).

### 14.4 Panduan Verifikasi & Uji untuk Malik (Samsung J7 Prime)
0. **Regresi Pemutar (Penting, karena kode diagnosa dibuang):** Buka pemutar 3 kali; tarik ±100 px lalu lepas 6 kali (tidak boleh kedip); tarik ±200 px lalu lepas (menutup); sentak cepat (menutup); dropdown link di baris paling bawah (panel naik di atas kapsul). Semuanya harus sama seperti build 14.
1. **Data Utuh:** Jumlah lagu, crate, dan isi Queue sama seperti sebelum update.
2. **Tambah Akun Tanpa Internet:** Matikan Wi-Fi dan data, Inbox -> ikon akun -> tambah sumber SoundCloud. Aplikasi tidak boleh menutup sendiri. Nyalakan internet lagi, tekan Scan: scan berjalan normal.
3. **Pesan Scan Gagal:** Matikan internet, tekan Scan: muncul pesan singkat berbahasa biasa.
4. **Dua Kali Scan Cepat:** Tekan Scan dua kali berturut-turut: hanya satu scan berjalan (satu banner).
5. **Link Saat Offline:** Matikan internet, buka dropdown "Download links" di satu lagu: statusnya bukan "Dead" (boleh "Can't verify"). Nyalakan internet, tutup-buka dropdown: status benar muncul.
6. **Tap Cepat Dua Lagu:** Di Inbox ketuk lagu A lalu langsung lagu B. Yang berputar harus B.
7. **Next Setelah Lagu Pindah:** Putar lagu di Inbox, tekan link downloadnya (lagu pindah ke Queue), lalu tekan Next di kapsul: lanjut ke lagu setelahnya di daftar, bukan balik ke lagu pertama.
8. **Cabut Headset:** Putar lewat headset kabel, cabut: musik berhenti sendiri.
9. **Ubah Ukuran Huruf:** Pengaturan HP -> ukuran huruf, saat aplikasi terbuka di tab Library dengan satu crate terpilih: kembali ke aplikasi, tab dan crate masih sama.
10. **Layar Mati:** Putar lagu, matikan layar 2 menit. Catat apakah ada putus-putus.
11. **Lanjut Otomatis:** Putar lagu di Queue, geser ke ±10 detik terakhir, biarkan selesai: lagu berikutnya di daftar terputar sendiri. Di lagu terakhir daftar: berhenti, tombol play memutar ulang.
12. **Beban Scan:** Tambah minimal 3 akun SoundCloud, tekan Scan. Selama scan: gulir Inbox dan putar lagu. Catat kelancarannya.
13. **Matikan Paksa Saat Scan:** Saat banner Scanning tampil, swipe aplikasi dari recent apps, buka lagi, tekan Scan. Tidak boleh ada duplikasi lagu.
14. **Sinyal Jelek:** Matikan data di tengah scan lalu nyalakan lagi dalam 10 detik: scan selesai sendiri tanpa error. Matikan data lebih lama: pesan ramah muncul tanpa crash.
15. **Log Crash:** Jika aplikasi pernah menutup sendiri, buka Sources: baris "Copy last crash log" ada; salin dan kirim ke developer.
16. **Paging 3:** Gulir cepat Inbox, Queue, Library: daftar tidak boleh kosong sesaat atau melompat. Library: coba pencarian dan ganti sort.
17. **Next Melewati Batas Halaman:** Di Library putar lagu ke-39, tekan Next berturut-turut sampai lewat lagu ke-41 dan ke-81: lanjut tanpa kembali ke atas.
18. **Hapus Sumber:** Sources -> hapus satu akun yang punya lagu di Inbox. Dialog menyebut lagu Inbox akan dihapus. Setelah dikonfirmasi, lagu Inbox terhapus, Queue dan Library aman.
19. **Resolve Ganda:** Sources -> Add source, tempel link, ketuk Resolve dua kali cepat: hasil muncul sekali tanpa error ganda.
20. **Huruf Besar Sistem:** Pengaturan HP -> ukuran huruf terbesar. Buka Queue, header Inbox dan Library, catat bagian yang terpotong jika ada.
21. **TalkBack:** Aktifkan TalkBack, sentuh tombol header, chip crate, dan tab bawah: terdengar "tombol" atau "tab".
22. **Batas Nama Crate:** Library -> New Crate: ketik/tempel >40 huruf: hanya 40 huruf pertama yang masuk. Rename crate lama panjang: terpotong ke 40 huruf.
23. **Tombol Media saat Idle:** Saat aplikasi idle/jeda (atau baru dibuka/setelah force stop), tekan tombol media pada headset fisik/Bluetooth (headset idle): aplikasi tidak boleh crash (RemoteServiceException dicegah). Tunggu 15 detik dan periksa bilah notifikasi.
24. **Tambah Playlist:** Sources -> Add source, tempel link set/playlist SoundCloud (playlist A, mis. `https://soundcloud.com/officialmonomusic/sets/mono-usb-001`): resolve berhasil dan scan berhasil mengimpor seluruh trek playlist ke Inbox tanpa serialisation error.
25. **Bulk Selection di Inbox (FIX 15):**
    - Masuk ke salah satu akun atau baris "All" di Inbox.
    - Geser/swipe satu baris ke kiri: baris membal kembali dan bar mengambang "1 selected" muncul di atas tab bar.
    - Sentuh baris lain untuk menambah/mengurangi pilihan.
    - Tekan tombol "Move to Queue": lagu terpilih hilang dari Inbox, muncul notifikasi singkat *"N moved to Queue"* dengan tombol "Undo".
26. **MyTag & Wizard Pertanyaan (FIX 16):**
    - Buka tab Queue. Pada lagu yang belum memiliki tag, ketuk tombol "+ Add tags".
    - Jawab pertanyaan bertahap hingga selesai dan simpan. Chip tag tampil di baris Queue dan Library.
27. **Crate Download Sementara & Export `.djcrate` (FIX 17):**
    - Buka tab Queue. Di baris lagu yang memiliki link download, ketuk tombol **Add to crate** (di samping tombol Done/Not done).
    - Jika belum ada crate, dialog "New Crate" muncul dengan nama bawaan `Crate yyyy-MM-dd HH:mm`. Ketuk Add: crate terbentuk dan lagu masuk ke crate.
    - Coba ketuk Add to crate pada lagu lain: bottom sheet muncul menampilkan daftar crate yang ada serta opsi "New Crate". Pilih crate yang diinginkan.
    - Ketuk tombol **Crates** di header tab Queue: layar Crates terbuka menampilkan daftar crate dan jumlah lagunya.
    - Ketuk salah satu crate untuk masuk ke layar detail: periksa daftar lagu tersusun sesuai urutan ditambahkan.
    - Ketuk tombol **Export**: pemilih berkas SAF muncul dengan nama default `<nama-crate>_<timestamp>.djcrate`. Pilih lokasi (misal folder Download) dan simpan.
    - Setelah diekspor, crate dan lagu tetap ada di aplikasi.
    - Coba hapus 1 lagu dari crate via tombol tempat sampah; atau hapus seluruh crate melalui tombol Delete crate (lagu di Queue tidak terhapus).

## 15. Peningkatan Animasi UI & Micro-Interaction (v1.6.4 build 29, Target Poco X8 Pro 120Hz)
- **Target Performa Poco X8 Pro (`9XOJCIHAQGNBT8VW`, `390x848 dp`, 120Hz):** janky < 1%, missed vsync 0, p95 <= 11 ms.
- **Keputusan Desain Motion:**
  - Seluruh durasi, easing, dan spring dipusatkan di `app/src/main/java/com/djlibandro/ui/theme/Motion.kt` (`DjMotion`). Konstanta lama di `Dimens.kt` (`PlayerAnimMillis`, `PlayerSpringStiffness`, `PlayerSpringDampingRatio`) diarahkan ke `DjMotion` demi kompatibilitas mundur.
  - Seluruh animasi berjalan di fase draw/layer/layout (`graphicsLayer`, `drawBehind`, `layout`), bebas `animateContentSize()` di dalam `LazyColumn` (guardrail dipertahankan karena mencegah loncatan scroll), dan bebas rekomposisi per frame.
  - `LocalReducedMotion` (diperbarui live saat `ON_RESUME`) dan `LocalHapticsEnabled` disediakan dari root `NavDisplay` di `Navigation.kt` agar layar sekunder dan `ExpandablePlayer` otomatis mematuhi preferensi sistem dan pengguna.
  - Desktop `DJ Crate` (`desktop/web/style.css`, `desktop/web/app.js`) memakai kelas CSS dan keyframes murni tanpa inline script/style sehingga tetap mematuhi CSP ketat di `desktop/web/index.html`, serta mendukung `@media (prefers-reduced-motion: reduce)`.
- **Hasil Verifikasi Sesi (Poco X8 Pro `9XOJCIHAQGNBT8VW`, `com.djlibandro` v1.6.4 build 29):**
  - **Unit Test Android:** `425/425` lulus (`61` suite, `0` gagal, `0` skip), termasuk 6 tes baru di `DjMotionTest.kt`.
  - **Unit Test Desktop:** `63` tes lulus (`OK, skipped=1`), termasuk uji CSP & WebView2 hostile fixture.
  - **120Hz `gfxinfo` Scroll Inbox All (`1.770` lagu) sebelum vs sesudah `animateItem`:**
    - v1.6.3 (sebelum): `1.212` frame, `1` janky (`0,08%`), `0` missed vsync, p50 `7 ms`, p95 `11 ms`, p99 `12 ms`.
    - v1.6.4 (sesudah): `1.200` frame, `1` janky (`0,08%`), `0` missed vsync, p50 `7 ms`, p95 `11 ms`, p99 `12 ms` (0 regresi).
  - **Cold Start & Memori:** Cold start 3 run `[295, 263, 236]` ms -> median `263 ms` (vs baseline v1.6.3 `212 ms` / `180 ms`); `meminfo` Total PSS `167,4 MB` pasca scroll 1.770 lagu + cache artwork; logcat `0` FATAL / `0` ANR / `0` StrictMode.
  - **Aksesibilitas & Data:** Full Player A11y leak `0` (`[]`), Shuffle terlihat di `(117, 2059, 202, 2144)`, data utuh `1.770` lagu (`All`) sebelum & sesudah `adb install -r`.
  - **Build & Keamanan:** `assembleRelease` lulus (`3.736.229` byte), `apksigner verify` Scheme v2 valid (SHA-256 `d355d295...d25a`), audit rahasia APK `0` temuan, `desktop/build.ps1` lulus (`DJCrate.exe`, `40,24 MB`).
  - **Tertunda (Butuh Izin USB HyperOS):** Instalasi `com.djlibandro.debug` untuk `connectedDebugAndroidTest` dan Monkey 15k terblokir `INSTALL_FAILED_USER_RESTRICTED` oleh prompt keamanan HyperOS "Install via USB". Setting Poco sudah dikembalikan ke nilai awal (`font_scale=1.1`, `ui_night_mode=2`, `navigation_mode=0`, `force_fsg_nav_bar=0`, `animator_duration_scale=1.0`).


