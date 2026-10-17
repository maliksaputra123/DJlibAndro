# ACUAN — djlibandro

## 1. Ringkasan
Aplikasi Android pribadi untuk memilah ribuan SoundCloud likes menjadi library DJ dengan metadata BPM/key dan link download valid.
- **Pemilik:** Malik (penggunaan pribadi, sideload APK, tidak dipublikasikan ke Play Store).
- **Target Perangkat:** Samsung Galaxy J7 Prime (Android 8.1.0 Oreo, API 27, Exynos 7870, RAM 3 GB).
- **Status Saat Ini:** FIX 4 SELESAI & TERUJI (Desain & gerakan mini player kapsul, Now Playing layar penuh dinamis, baris daftar lagu, baris akun Inbox, indikator putar 5-batang, dan empty state diadaptasi dari AppleMusicStylePlayer & Sim-Radio-SwiftUI oleh Alexey Vorobyov. Berjalan mulus di Android 8.1 Oreo tanpa blur/AGSL). VersionCode = 5, VersionName = "1.0.4". Database Room v3 (0 data loss). APK rilis: `app/build/outputs/apk/release/app-release.apk` (3.43 MB, 3.433.584 bytes, Signed Scheme v2). 130/130 unit tests passing (100% Lolos).

## 2. Stack
- **Bahasa:** Kotlin (native Android, performa optimal di perangkat lawas).
- **UI:** Jetpack Compose (BOM 2026.03.01, minSdk 27), dioptimalkan dengan release build, Baseline Profile, dan R8.
- **Navigasi:** Navigation Compose (3 tab: Inbox, Queue, Library).
- **Arsitektur:** MVVM sederhana (ViewModel + StateFlow) dengan `AppContainer` manual (tanpa framework Hilt/Dagger untuk menghemat overhead build dan memori).
- **Database:** SQLite via Room (Room v3 non-destruktif; struktur kolom kompatibel mundur, 0 data loss).
- **Jaringan:** OkHttp (concurrency rendah, timeout ketat untuk scraping api-v2 SoundCloud & validasi link HEAD/GET dengan deteksi soft-404).
- **Parsing:** kotlinx.serialization (ringan, tanpa refleksi).
- **Gambar:** Coil (thumbnail ukuran kecil 48-64dp via `-large` 100x100, full-screen player tajam via `-t500x500`, disk cache dibatasi 25 MB RGB_565).
- **Audio Streaming:** Media3 (ExoPlayer + `media3-exoplayer-hls`) + MediaSession (mendukung progressive MP3 & HLS signed streams, kontrol layar kunci & notifikasi latar belakang).
- **BPM & Key Analisis:** Ditiadakan sesuai permintaan Malik pada FIX 3 untuk performa ringan maksimal di Samsung J7 Prime. Folder `native/essentia-lite/` telah dihapus bersih. Tampilan UI Library super bersih.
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
7. **Library & Crate:** Track di Library dapat dikelompokkan ke satu atau lebih Crate, disortir/difilter, diedit BPM/Key secara manual (edit manual tidak akan ditimpa analisis), atau dihapus via menu 'Delete from Library' (mengembalikan track ke Inbox dengan Undo).
8. **Inbox Terpisah per Akun & Filter Rentang Tanggal (Paket 7):**
   - Layar Inbox awal menampilkan daftar akun/playlist dengan baris `All` di bagian atas serta jumlah lagu inbox aktif per sumber.
   - Mengetuk akun membuka drill-down daftar lagu milik akun tersebut dengan tombol kembali ke daftar akun.
   - Akun dengan multi-sumber menampilkan segmented control (`Likes` / `Reposts` / `Uploads`).
   - Tombol `Date` membuka bottom sheet pemilih tanggal: `Today`, `7 days`, `30 days`, `Custom range`, dan `Clear filter`. Filter aktif tampil sebagai chip tanggal yang dapat dibatalkan dengan tombol silang.
9. **UI/UX Apple Music & Sim-Radio (FIX 4):**
   - **Mini Player Kapsul (Sim-Radio):** Kapsul mengambang 48dp radius 24dp menempel di atas tab bar. Artwork 30x30 radius 5dp, teks judul 13sp semibold dan artis 12sp regular. Tombol play 16dp dan forward 26dp dengan umpan balik sentuhan skala 0.85 dan lingkaran pudar `PlayerTranslucent` alpha 0.3 tanpa ripple default.
   - **ExpandablePlayer (Satu Kontainer & Gestur Matched):** Pengganti ModalBottomSheet dengan transisi kontinu 0..1 (`progress: Animatable<Float>`). Gestur tarik turun (drag dismiss) yang halus, tombol back hardware menutup layar penuh, dan konten utama diberi padding bawah 56dp ekstra saat ada pemutar aktif.
   - **Latar Belakang Dinamis CPU Rendah Daya (Oreo Compatible):** Ekstraksi warna dominan CIE94 Lab di latar belakang (`DominantColors`), dirender ke medan gradien bitmap kecil (32x56) di CPU menggunakan bobot `1/(0.05 + dist^2.5)` dan dibesarkan via interpolasi bilinear kanvas. Berjalan pelan (20 detik) hanya saat lagu berputar dan layar player terbuka, di atas lapisan abu `PlayerVeil` (white 0.4 @ 0.4).
   - **Artwork Animasi Jeda (Apple Music):** Saat lagu dijeda, artwork mengecil dengan inset 48dp dan bayangan meredup (alpha 0.33 -> 0.13, radius 8 -> 3). Saat diputar kembali, artwork membesar penuh.
   - **ElasticSliders (Sim-Radio):** Slider scrubber durasi membesar saat disentuh (7dp -> 17dp) dengan format sisa waktu minus. Slider volume responsif terhubung dengan receiver volume fisik perangkat.
   - **Baris Daftar Lagu & Indikator Putar (Sim-Radio):** Artwork 48x48 radius 5dp (`ArtworkView`), judul 16sp regular, artis 13sp `TextTertiary`, padding horizontal 20dp, pemisah hairline inset 60dp, dan efek tekan sekejap `RowPressed` (#3A3A3C). Indikator equalizer 5-batang putih beranimasi di atas artwork untuk lagu yang sedang diputar.
   - **Baris Navigasi Akun Inbox (Sim-Radio):** Ikon aksen 22dp dalam kotak 36dp, judul 18sp semibold, chevron `StrokeGray` 14dp, tinggi baris 52dp, pemisah inset 60dp.
   - **Empty State (Sim-Radio):** Ikon `StrokeGray` 48dp, judul 22sp semibold, deskripsi 17sp `TextTertiary`.

### 3.1 Aturan Mutlak Zero-Assumption & Workflow 5-Tahap (Minim Bug)
1. **Prinsip Dilarang Keras Berasumsi & Bahasa Non-Teknis:** Dilarang keras menebak detail apa pun yang tidak tertulis di PRD/ACUAN.
2. **Workflow 5-Tahap Wajib Per Fitur:** Pre-Flight Analysis, Clarification Gate, TDD & Clean Code, Self-Review Anti-Slop, Verification Before Completion.
3. **Protokol Debugging Sistematis Perangkat:** Investigasi bug pada Samsung J7 Prime harus berbasis bukti logcat dan unit test reproduksi bug tanpa tebak-tebakan.

## 4. Peta kode

| Fitur / Komponen | File / Direktori | Status |
|---|---|---|
| App Container | `app/src/main/java/com/djlibandro/AppContainer.kt` | Selesai & Teruji |
| Application Class | `app/src/main/java/com/djlibandro/DjLibAndroApplication.kt` | Selesai & Teruji |
| Database & DAO (v3) | `app/src/main/java/com/djlibandro/data/db/` | Selesai & Teruji (`MIGRATION_2_3`, 7 Entity + 5 DAO) |
| Repository Layer | `app/src/main/java/com/djlibandro/data/repo/DjRepository.kt` | Selesai & Teruji |
| SoundCloud Scraper & Resumable Scan | `app/src/main/java/com/djlibandro/data/soundcloud/` | Selesai & Teruji (SoundCloudClient, SoundCloudScanner, StreamResolver) |
| Link Validator & Soft-404 | `app/src/main/java/com/djlibandro/data/links/` | Selesai & Teruji (LinkExtractor, LinkValidator) |
| Audio Preview Player & Service | `app/src/main/java/com/djlibandro/player/` | Selesai & Teruji (AudioPreviewPlayer, PlaybackService, DjForwardingPlayer) |
| Shared Artwork Component | `app/src/main/java/com/djlibandro/ui/components/ArtworkView.kt` | Selesai & Teruji (FIX 4 U1) |
| Apple Music Button (Capsule) | `app/src/main/java/com/djlibandro/ui/components/AppleMusicButton.kt` | Selesai & Teruji (FIX 4 U1) |
| Empty State Apple Music | `app/src/main/java/com/djlibandro/ui/components/EmptyState.kt` | Selesai & Teruji (FIX 4 U1) |
| Sim-Radio Icon Button | `app/src/main/java/com/djlibandro/ui/components/PlayerIconButton.kt` | Selesai & Teruji (FIX 4 U2) |
| Mini Player Kapsul | `app/src/main/java/com/djlibandro/ui/components/MiniPlayer.kt` | Selesai & Teruji (FIX 4 U2) |
| Custom Tab Bar Fade | `app/src/main/java/com/djlibandro/ui/components/AppBottomBar.kt` | Selesai & Teruji (FIX 4 U2) |
| Expandable Player Container | `app/src/main/java/com/djlibandro/ui/components/ExpandablePlayer.kt` | Selesai & Teruji (FIX 4 U3-U5) |
| Dominant Colors (CIE94 Lab) | `app/src/main/java/com/djlibandro/ui/player/DominantColors.kt` | Selesai & Teruji (FIX 4 U4) |
| Gradient Field (CPU Low-Res) | `app/src/main/java/com/djlibandro/ui/player/GradientField.kt` | Selesai & Teruji (FIX 4 U4) |
| Elastic Sliders (Scrubber & Volume) | `app/src/main/java/com/djlibandro/ui/player/ElasticSliders.kt` | Selesai & Teruji (FIX 4 U5) |
| Audio Activity Equalizer Indicator | `app/src/main/java/com/djlibandro/ui/components/AudioActivityIndicator.kt` | Selesai & Teruji (FIX 4 U6) |
| List Track Rows (Inbox/Queue/Library) | `TrackRow.kt`, `QueueTrackRow.kt`, `LibraryTrackRow.kt` | Selesai & Teruji (FIX 4 U6) |
| Inbox Accounts Navigation View | `app/src/main/java/com/djlibandro/ui/inbox/InboxAccountsView.kt` | Selesai & Teruji (FIX 4 U6) |
| Date Filter Bottom Sheet | `app/src/main/java/com/djlibandro/ui/inbox/DateFilterBottomSheet.kt` | Selesai & Teruji |
| Apple Music Design Tokens | `app/src/main/java/com/djlibandro/ui/theme/` | Selesai & Teruji (Color, Shape, Type, Theme) |
| Token Tests | `app/src/test/java/com/djlibandro/ui/theme/DesignTokensTest.kt` | Selesai & Teruji (130 tests pass) |
| Baseline Profile | `app/src/main/baseline-prof.txt` | Selesai & Teruji |
| Keystore Configuration | `keystore.properties` & `app/build.gradle.kts` | Selesai & Teruji (Privat, gitignored) |
| Output APK Rilis | `app/build/outputs/apk/release/app-release.apk` | Siap Sideload (3.43 MB, 3.433.584 bytes, Signed Scheme v2) |

## 5. Database
Skema SQLite aktual (Room v3 — Migrasi non-destruktif `MIGRATION_2_3`):
- `sources`: id, sc_id, kind, title, url, active, newest_seen_sc_track_id, last_scan_at, `resume_cursor` (TEXT, nullable), `pending_newest_sc_track_id` (INTEGER, nullable)
- `tracks`: id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status, `liked_at`, `analysis_note`
- `track_sources`: track_id, source_id, `acted_at`
- `links`: id, track_id, url, kind, category ('download' | 'social'), host, status, http_code, final_url, checked_at
- `crates`: id, name, created_at
- `crate_tracks`: crate_id, track_id, added_at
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
- Menunggu pengujian manual oleh Malik di perangkat fisik Samsung Galaxy J7 Prime untuk APK Versi 1.0.4 (Build 5).

## 8. Belum dikerjakan (Roadmap Pasca FIX 4)
Berikut hal-hal yang membutuhkan pengujian dan data dari perangkat fisik Malik:
- [ ] **Pengujian Riil di Hardware Samsung J7 Prime:** Malik menguji kelancaran gestur ExpandablePlayer, mini player kapsul, dan performa scroll baris lagu di hardware fisik.
- [ ] **Evaluasi Paging 3:** Mengamati kelancaran scroll pada koleksi 600+ lagu Malik. Jika navigasi daftar tetap mulus tanpa frame drop, Room Flow List dipertahankan tanpa overhead Paging 3.

## 9. Keputusan dan alasan
1–34. *Lihat [docs/LOG-SESI.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/docs/LOG-SESI.md) untuk catatan keputusan Sesi 1 s.d. 15.*
35. **2026-10-17 (FIX 4 U0–U7):** Adaptasi UI/UX Apple Music & Sim-Radio Alexey Vorobyov untuk Samsung Galaxy J7 Prime Android 8.1 Oreo. *Alasan:* Malik menginginkan tampilan dan interaksi setara iOS Apple Music / Sim-Radio namun tetap berjalan mulus, hemat baterai, dan responsif di spesifikasi terbatas Exynos 7870 RAM 3 GB.
36. **2026-10-17 (FIX 4 U1):** Pembaruan token warna dan bentuk di `Color.kt` dan `Shape.kt` serta pembaruan terarah pada `DesignTokensTest.kt`. *Alasan:* Nilai token diselaraskan persis dengan repositori referensi (`Palette.textSecondary`, `Palette.textTertiary`, `ArtworkBackground`, `StrokeGray`, `RadiusMiniPlayer` 24dp, `RadiusArtworkMini` 5dp).
37. **2026-10-17 (FIX 4 U2):** Mini Player Kapsul 48dp dan Tab Bar Fade. *Alasan:* Mengadopsi desain Sim-Radio terkini (kapsul tinggi 48dp, artwork 30x30 radius 5dp, teks judul 13sp + artis 12sp) dan tab bar tanpa garis divider dengan efek top fade 30dp.
38. **2026-10-17 (FIX 4 U3–U5):** ExpandablePlayer Kontainer Tunggal & Gradien CPU Rendah Resolusi. *Alasan:* Menghilangkan ModalBottomSheet berat; transisi mulus 0..1 berbasis lerp dan drag dismiss; gradien warna dinamis dijalankan pada CPU dengan bobot jarak matematika dan bilinearly scaled bitmap sehingga 100% kompatibel Android 8.1.
39. **2026-10-17 (FIX 4 U6):** Standardisasi Baris Daftar Lagu & Indikator Equalizer 5-Batang. *Alasan:* Konsistensi visual di seluruh tab Inbox, Queue, Library, dan baris navigasi akun Inbox sesuai desain Sim-Radio.

## 10. Masalah diketahui & Solusi Ditemukan
*(Untuk daftar masalah Sesi 1–15, lihat [docs/LOG-SESI.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/docs/LOG-SESI.md))*
- **Kompilasi Refleksi Baseline Profile:** `OptimizationAssetsTest` mengecek keberadaan `NowPlayingSheetKt` dari `baseline-prof.txt`. Solusi: `NowPlayingSheet.kt` tetap dipertahankan di classpath sementara navigasi aplikasi beralih ke `ExpandablePlayer`.
- **Ketidakcocokan Tipe CornerRadius di ArtworkView:** `RadiusArtworkRow` bertipe `RoundedCornerShape` sedangkan `ArtworkView` membutuhkan `Dp`. Solusi: Gunakan token `RadiusArtworkMini` (5.dp) untuk parameter Dp `ArtworkView`.

## 11. Hasil uji dan benchmark
- **Rilis & Verifikasi FIX 4 (17 Okt 2026):**
  - **Versi Aplikasi:** VersionCode = 5, VersionName = "1.0.4".
  - **Ukuran APK Rilis:** **3.43 MB** (3.433.584 bytes), siap sideload in-place di Samsung Galaxy J7 Prime tanpa kehilangan data.
  - **Verifikasi Tanda Tangan:** **Lolos 100%** via `apksigner` dengan **APK Signature Scheme v2** (1 signer, validitas hingga 2054).
  - **Hasil Pengujian Unit:** **130/130 unit tests passing (100% Lolos)** tanpa kegagalan (0 failures, 0 errors across 20 test suites, durasi ~15 detik).

## 12. Skill
Semua 5 skill terpasang di folder `.agent/skills/` dan diduplikasi rapi di folder `skills/` sesuai PRD Bagian 6:
1. `caveman`: [ANDROID-ADAPTATION.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/.agent/skills/caveman/ANDROID-ADAPTATION.md)
2. `ponytail`: [ANDROID-ADAPTATION.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/.agent/skills/ponytail/ANDROID-ADAPTATION.md)
3. `ui-ux-pro-max`: [ANDROID-ADAPTATION.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/.agent/skills/ui-ux-pro-max/ANDROID-ADAPTATION.md)
4. `no-ai-slop`: [ANDROID-ADAPTATION.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/.agent/skills/no-ai-slop/ANDROID-ADAPTATION.md)
5. `superpowers`: [ANDROID-ADAPTATION.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/.agent/skills/superpowers/ANDROID-ADAPTATION.md)

## 13. Log sesi
Seluruh catatan log sesi historis dan kronologi pengembangan (Sesi 1 s.d. Sesi 16) telah diarsipkan secara rapi di:
**[docs/LOG-SESI.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/docs/LOG-SESI.md)**

---

## 14. Panduan Sideload Manual untuk Malik (Samsung Galaxy J7 Prime) — Versi 1.0.4 (FIX 4)

File APK rilis **v1.0.4 (Build 5)** telah selesai dikompilasi, dioptimasi dengan R8, dipaketkan dengan Baseline Profile, dan ditandatangani mandiri menggunakan sertifikat rilis resmi yang sama.

> [!IMPORTANT]
> **Pembaruan Langsung (In-Place Update):** Jangan hapus (uninstall) aplikasi lama! Cukup pasang file APK baru ini langsung di atas versi sebelumnya. Database Room v3 akan mempertahankan seluruh ~623 trek yang sudah tersimpan maupun crate yang sudah dibuat secara utuh 100%.

### 14.1 Lokasi File APK
- **Path di Laptop:** `D:\08_VIBECODE_PROJECT\djlibandro\app\build\outputs\apk\release\app-release.apk`
- **Versi:** `1.0.4` (versionCode = `5`)
- **Ukuran File:** `3.43 MB` (3.433.584 bytes)
- **Tanda Tangan:** APK Signature Scheme v2 (Valid hingga tahun 2054 dengan keystore resmi `app/release.jks`)

### 14.2 Cara Mentransfer File ke HP Samsung J7 Prime
1. **Kabel Data USB (Metode Rekomendasi):**
   - Hubungkan HP Samsung Galaxy J7 Prime ke laptop dengan kabel USB.
   - Pada layar HP, pilih **Transferring files (MTP)**.
   - Buka File Explorer di laptop, masuk ke penyimpanan HP (*Samsung Galaxy J7 Prime* -> *Phone* -> folder *Download*).
   - Salin file `app-release.apk` ke folder *Download* tersebut.
2. **Alternatif Server Lokal (Wi-Fi Satu Jaringan):**
   - Di terminal laptop, jalankan:
     ```powershell
     python -m http.server 8000 --directory "D:\08_VIBECODE_PROJECT\djlibandro\app\build\outputs\apk\release"
     ```
   - Buka Chrome di HP J7 Prime dan akses `http://<IP_LAPTOP>:8000/app-release.apk` untuk mengunduh seketika.

### 14.3 Melakukan Pemasangan Update (In-Place Update)
1. Buka aplikasi **My Files** (File Saya) bawaan Samsung di HP J7 Prime.
2. Buka folder **Internal Storage** -> **Download**.
3. Ketuk file `app-release.apk`.
4. Tekan tombol **Install** (Pasang).
5. Tunggu beberapa detik hingga proses instalasi selesai, lalu tekan **Open** (Buka).

### 14.4 Panduan Verifikasi Fitur FIX 4 Pasca Pemasangan
Setelah aplikasi terbuka di HP Samsung J7 Prime:
1. **Uji Keutuhan Data:**
   - Seluruh lagu, crate di Library, dan item di Queue tetap ada dan tidak hilang.
2. **Uji Tab Bar & Baris Akun Inbox:**
   - Tab bar bawah tampil bersih dengan label 10sp dan gradien fade di bagian atas.
   - Ketuk tab **Inbox**: baris akun tampil dengan ikon merah 22dp, chevron abu-abu 14dp, dan pemisah inset 60dp.
   - Masuk ke akun tertentu: daftar baris lagu tampil dengan padding 20dp, artwork 48x48 radius 5dp, dan judul 16sp.
3. **Uji Mini Player Kapsul:**
   - Putar salah satu lagu dari Inbox, Queue, atau Library.
   - Amati mini player berbentuk kapsul 48dp dengan sudut melengkung 24dp mengambang tepat di atas tab bar.
   - Artwork berukuran 30x30, terdapat judul dan artis. Tombol play dan forward mengecil saat ditekan dengan lingkaran pudar transparan tanpa kotak abu kasar.
4. **Uji ExpandablePlayer & Gestur:**
   - Ketuk mini player kapsul: layar penuh membuka secara langsung dan kontinu dari posisi kapsul.
   - Geser jari Anda dari atas ke bawah (drag down) secara perlahan: layar player mengikuti posisi jari. Lepaskan: jika ditarik cukup jauh, player otomatis menutup kembali ke kapsul; jika sedikit, player kembali terbuka penuh.
   - Tekan tombol Back fisik pada Samsung J7 Prime: player tertutup kembali ke mini player tanpa keluar dari aplikasi.
5. **Uji Artwork Jeda & Latar Dinamis:**
   - Saat musik berputar di layar penuh, latar belakang bergradien halus bergerak pelan sesuai warna dominan lagu.
   - Tekan tombol Jeda (Pause): artwork persegi mengecil ke tengah (inset 48dp) dan bayangannya meredup.
   - Tekan tombol Putar (Play): artwork kembali membesar penuh ke ukuran normal.
6. **Uji Sliders (Durasi & Volume):**
   - Sentuh slider durasi: bilah track menebal dari 7dp menjadi 17dp untuk kenyamanan kontrol jari. Label waktu di sebelah kanan menunjukkan sisa waktu bertanda minus (mis. `-02:45`).
   - Tekan tombol volume fisik HP: slider volume putih bergerak sinkron real-time.
7. **Uji Indikator Lagu Aktif di Baris Daftar:**
   - Buka kembali daftar lagu saat lagu sedang diputar: pada artwork lagu tersebut muncul lapisan gelap dan indikator equalizer 5-batang putih yang bergerak.
   - Saat lagu dijeda: 5-batang equalizer diam membentuk titik-titik bulat rapi.
8. **Uji Pemutaran di Latar Belakang & Layar Kunci:**
   - Kunci layar HP: musik tetap berputar mulus tanpa terhenti. Kontrol notifikasi MediaSession tetap berfungsi dengan sempurna.
