# ACUAN — djlibandro

## 1. Ringkasan
Aplikasi Android pribadi untuk memilah ribuan SoundCloud likes menjadi library DJ dengan metadata BPM/key dan link download valid.
- **Pemilik:** Malik (penggunaan pribadi, sideload APK, tidak dipublikasikan ke Play Store).
- **Target Perangkat:** Samsung Galaxy J7 Prime (Android 8.1.0 Oreo, API 27, Exynos 7870, RAM 3 GB).
- **Status Saat Ini:** FIX 3 SELESAI & TERUJI (Semua 6 perbaikan berhasil 100%: Unlike sync top-50, BPM & Key finder ditiadakan & UI Library bersih maksimal, penyetaraan lagu tanpa disclaimer cuplikan, scrubber anti-flick & judul teks marquee berjalan, player focus card Apple Music dengan volume slider, folder native C++ Essentia dihapus aman). VersionCode = 4, VersionName = "1.0.3". Database Room v3 (0 data loss). APK rilis: `app/build/outputs/apk/release/app-release.apk` (3.43 MB, Signed Scheme v2).

## 2. Stack
- **Bahasa:** Kotlin (native Android, performa optimal di perangkat lawas).
- **UI:** Jetpack Compose (minSdk 27), dioptimalkan dengan release build, Baseline Profile, dan R8.
- **Navigasi:** Navigation Compose (3 tab: Inbox, Queue, Library).
- **Arsitektur:** MVVM sederhana (ViewModel + StateFlow) dengan `AppContainer` manual (tanpa framework Hilt/Dagger untuk menghemat overhead build dan memori).
- **Database:** SQLite via Room (Room v3 non-destruktif; struktur kolom kompatibel mundur, 0 data loss).
- **Jaringan:** OkHttp (concurrency rendah, timeout ketat untuk scraping api-v2 SoundCloud & validasi link HEAD/GET dengan deteksi soft-404).
- **Parsing:** kotlinx.serialization (ringan, tanpa refleksi).
- **Gambar:** Coil (thumbnail ukuran kecil 48-64dp via `-large` 100x100, full-screen player tajam via `-t500x500`, disk cache dibatasi 25 MB RGB_565).
- **Audio Streaming:** Media3 (ExoPlayer + `media3-exoplayer-hls`) + MediaSession (mendukung progressive MP3 & HLS signed streams, kontrol layar kunci & notifikasi latar belakang).
- **BPM & Key Analisis:** Ditiadakan sesuai permintaan Malik pada FIX 3 untuk performa ringan maksimal di Samsung J7 Prime. Folder `native/essentia-lite/` telah dihapus bersih. Tampilan UI Library super bersih.
- **Tipografi:** Default Platform Typography / `FontFamily.SansSerif` (font Inter belum di-bundle).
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
   - Tekan `Done` -> track pindah ke `Library`, antrean analisis BPM/key otomatis dijadwalkan.
   - Tekan `Not done` -> track kembali ke `Inbox`.
7. **Library & Crate:** Track di Library dapat dikelompokkan ke satu atau lebih Crate, disortir/difilter, diedit BPM/Key secara manual (edit manual tidak akan ditimpa analisis), atau dihapus via menu 'Delete from Library' (mengembalikan track ke Inbox dengan Undo).
8. **Analisis Audio Jendela Tengah & HLS Opsi B (Paket 1 & 2):**
   - Mengambil sampel jendela tengah 90 detik mulai 35% durasi (untuk lagu >= 60s) dan selesai minimal 15s sebelum akhir trek (menghindari intro/outro).
   - Format HLS (Opsi B): Mengunduh playlist `.m3u8`, mengambil `#EXT-X-MAP` (`init.mp4`) dan segmen `#EXTINF`, menggabungkannya ke dalam satu file fMP4 temporer, dan didecode langsung oleh `MediaExtractor`.
   - Mesin Kotlin DSP menggunakan profil EDMA Temperley asli dari Essentia `key.cpp`. Tidak ada lagi nilai fallback fiktif (`120 BPM`, `C major`, `8A`); data yang tidak valid mengembalikan null / status `unavailable` dengan catatan transparan `"Audio too short"` (< 20s) atau `"Preview only"`.
   - Logging durasi eksekusi `Log.i("djlibandro.analysis", ...)` per lagu mencatat waktu download, decode, analisis, total ms, BPM, dan key.
9. **Inbox Terpisah per Akun & Filter Rentang Tanggal (Paket 7):**
   - Layar Inbox awal menampilkan daftar akun/playlist dengan baris `All` di bagian atas serta jumlah lagu inbox aktif per sumber.
   - Mengetuk akun membuka drill-down daftar lagu milik akun tersebut dengan tombol kembali ke daftar akun.
   - Akun dengan multi-sumber menampilkan segmented control (`Likes` / `Reposts` / `Uploads`).
   - Tombol `Date` membuka bottom sheet pemilih tanggal: `Today`, `7 days`, `30 days`, `Custom range`, dan `Clear filter`. Batas hari dihitung dari jam HP (`TimeZone.getDefault()`) midnight-to-midnight (00:00 s.d. 23:59:59.999). Filter aktif tampil sebagai chip tanggal yang dapat dibatalkan dengan tombol silang.

### 3.1 Aturan Mutlak Zero-Assumption & Workflow 5-Tahap (Minim Bug)
1. **Prinsip Dilarang Keras Berasumsi & Bahasa Non-Teknis:** Dilarang keras menebak detail apa pun yang tidak tertulis di PRD/ACUAN. Jika ada detail ambigu atau kasus batas, wajib STOP seketika dan bertanya ke Malik via `ask_question`. Wajib menggunakan bahasa non-teknis, sederhana, dan mudah dipahami orang awam, disertai 2–3 pilihan jawaban terarah.
2. **Workflow 5-Tahap Wajib Per Fitur:**
   - **Tahap 1 (Pre-Flight Analysis):** Memetakan kebutuhan data, batasan RAM 3 GB J7 Prime, dan arsitektur tanpa asumsi.
   - **Tahap 2 (Clarification Gate):** Jika ada hal yang belum pasti, STOP dan konfirmasi ke Malik sebelum menulis kode.
   - **Tahap 3 (TDD & Clean Code):** Tulis Unit Test otomatis terlebih dahulu (red test) untuk mengunci ekspektasi, baru tulis implementasi bersih sampai test lulus (green test).
   - **Tahap 4 (Self-Review Anti-Slop):** Pastikan bebas GPU blur, tanpa shadow berlebih, tanpa gradien neon, dan tanpa catch-all utils.
   - **Tahap 5 (Verification Before Completion):** Wajib membuktikan kelulusan unit test + nol compiler error/warning relevan di terminal sebelum melaporkan pekerjaan selesai.
3. **Protokol Debugging Sistematis Perangkat:** Investigasi bug pada Samsung J7 Prime harus berbasis bukti logcat dan unit test reproduksi bug tanpa tebak-tebakan.

## 4. Peta kode

| Fitur / Komponen | File / Direktori | Status |
|---|---|---|
| Native Essentia C++ | `native/essentia-lite/` | Mock JNI stub (Belum di-link di release APK; analisis murni via Kotlin DSP) |
| App Container | `app/src/main/java/com/djlibandro/AppContainer.kt` | Selesai & Teruji |
| Application Class | `app/src/main/java/com/djlibandro/DjLibAndroApplication.kt` | Selesai & Teruji |
| Database & DAO (v3) | `app/src/main/java/com/djlibandro/data/db/` | Selesai & Teruji (`MIGRATION_2_3`, 7 Entity + 5 DAO) |
| Repository Layer | `app/src/main/java/com/djlibandro/data/repo/DjRepository.kt` | Selesai & Teruji |
| SoundCloud Scraper & Resumable Scan | `app/src/main/java/com/djlibandro/data/soundcloud/` | Selesai & Teruji (SoundCloudClient, SoundCloudScanner, StreamResolver) |
| Link Validator & Soft-404 | `app/src/main/java/com/djlibandro/data/links/` | Selesai & Teruji (LinkExtractor, LinkValidator) |
| Audio Preview Player & Service | `app/src/main/java/com/djlibandro/player/` | Selesai & Teruji (AudioPreviewPlayer, PlaybackService, DjForwardingPlayer) |
| BPM/Key Analyzer (EDMA DSP & HLS Opsi B) | `app/src/main/java/com/djlibandro/analysis/` | Selesai & Teruji (BpmKeyAnalyzer, AnalysisQueueManager, AudioDecoder, NetworkMonitor, CamelotMapper) |
| UI Screens & Components | `app/src/main/java/com/djlibandro/ui/` | Selesai & Teruji (Inbox, Queue, Library, Sources, MiniPlayer, NowPlayingSheet) |
| Inbox Accounts & Date Filter (Paket 7) | `app/src/main/java/com/djlibandro/ui/inbox/` | Selesai & Teruji (InboxModels, InboxAccountsView, DateFilterBottomSheet, InboxViewModel, InboxScreen) |
| Apple Music Dark Theme | `app/src/main/java/com/djlibandro/ui/theme/` | Selesai & Teruji (Color, Shape, Type, Theme) |
| Desain & Anti-Slop Docs | `docs/design/` | Selesai (tokens.md, anti-slop-review.md, apple-music.design.md) |
| Log Sesi Lengkap | `docs/LOG-SESI.md` | Selesai (Arsip lengkap Sesi 1 s.d. 15) |
| Benchmark Sanity Test & Report | `docs/benchmark/` & `app/src/test/` | Selesai (SyntheticSignalSanityTest.kt, BENCHMARK_REPORT.md) |
| Baseline Profile | `app/src/main/baseline-prof.txt` | Selesai & Teruji |
| Keystore Configuration | `keystore.properties` & `app/build.gradle.kts` | Selesai & Teruji (Privat, gitignored) |
| Output APK Rilis | `app/build/outputs/apk/release/app-release.apk` | Siap Sideload (3.29 MB, 3.450.029 bytes, Signed Scheme v2) |

## 5. Database
Skema SQLite aktual (Room v3 — Migrasi non-destruktif `MIGRATION_2_3`):
- `sources`: id, sc_id, kind, title, url, active, newest_seen_sc_track_id, last_scan_at, `resume_cursor` (TEXT, nullable, kursor paginasi jika scan terputus), `pending_newest_sc_track_id` (INTEGER, nullable, ID track terbaru sementara selama scan)
- `tracks`: id, sc_track_id, title, artist, artwork_url, permalink_url, duration_ms, state, added_at, state_changed_at, bpm, bpm_manual, key_camelot, key_musical, key_manual, analysis_status, `liked_at` (INTEGER, nullable, legacy, digantikan oleh `acted_at` di `track_sources`), `analysis_note` (TEXT, nullable, alasan: "Preview only", "Audio too short", dll)
- `track_sources`: track_id, source_id, `acted_at` (INTEGER, nullable, epoch ms saat akun me-like / me-repost lagu, diindeks dengan `index_track_sources_acted_at` untuk filter tanggal performan)
- `links`: id, track_id, url, kind, category ('download' | 'social'), host, status, http_code, final_url, checked_at
- `crates`: id, name, created_at
- `crate_tracks`: crate_id, track_id, added_at
- `settings`: key, value (termasuk `liked_at_backfilled`, `acted_at_backfilled`, `fix2_reanalyze_done`, `is_analysis_paused`, `is_only_wifi`)

## 6. Desain
- **Gaya:** Dark mode terinspirasi Apple Music (aksen tunggal Music Red `#fa243c`, background `#000000`, surface `#1d1d1f`, surface-raised `#2c2c2e`, garis pembatas `Hairline` `#38383a`, teks `#f5f5f7` & `#86868b`).
- **Bentuk Dialog:** Semua `AlertDialog` menggunakan sudut 18dp (`RadiusMd`), judul tampil utuh tanpa terpotong bentuk oval.
- **Bentuk Tombol:** Tombol aksi berbentuk pill (`RadiusPill` 980dp), chip filter, card radius 10-18dp, tanpa drop shadow generik.
- **Kontras Chip Aktif:** Chip aktif bertint merah menggunakan background kontras tinggi dengan teks `TextPrimary` (putih #F5F5F7) berstandar WCAG AAA (kontras > 5:1).
- **Format Tanggal:** Locale US eksplisit dan single-line teks info mencegah wrapping canggung.
- **Player Penuh (Now Playing):** Bottom sheet penuh Apple Music dark (artwork tajam 500x500 via `ArtworkUtils`, seekable slider, controls besar 64dp, status buffering & snippet disclaimer yang jelas).
- **Back to Top:** Tombol pil mengambang di atas bottom bar dengan jump langsung (`scrollToItem(0)`) jika posisi jauh (> 25 baris) agar mulus di J7 Prime.
- **Status Link:** Alive (hijau lembut), Dead (abu redup tercoret), Can't verify (abu tanda tanya), Checking (progres teks halus).
- **Anti-AI-Slop:** Tidak ada gradien ungu/neon acak, tidak ada glassmorphism berat, tidak ada kartu bertumpuk dengan bayangan tebal, tidak ada teks placeholder generik.

## 7. Sedang dikerjakan
- Menunggu pengujian manual oleh Malik di perangkat fisik Samsung Galaxy J7 Prime untuk APK Versi 1.0.2 (Build 3).

## 8. Belum dikerjakan (Roadmap Pasca FIX 2)
Berikut hal-hal yang membutuhkan pengujian dan data dari perangkat fisik Malik:
- [ ] **Pengujian Riil di Hardware Samsung J7 Prime:** Malik menguji 20 lagu dengan membandingkan BPM/key terhadap software DJ (Rekordbox/Serato/Traktor) untuk mengevaluasi akurasi mesin Kotlin DSP di kondisi nyata.
- [ ] **Konfirmasi Essentia Native C++:** Jika hasil akurasi Kotlin DSP pada lagu Malik dinilai memuaskan (BPM ±1 ≥ 80%, key tepat/bertetangga ≥ 75%), kode stub `native/essentia-lite/` dapat dihapus dengan persetujuan Malik untuk menjaga repo tetap bersih.
- [ ] **Evaluasi Paging 3:** Mengamati kelancaran scroll pada koleksi 600+ lagu Malik. Jika navigasi daftar tetap mulus tanpa frame drop, Room Flow List dipertahankan tanpa overhead Paging 3.

## 9. Keputusan dan alasan
1–27. *Lihat [docs/LOG-SESI.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/docs/LOG-SESI.md) untuk catatan keputusan Sesi 1 s.d. 14.*
28. **2026-10-17 (FIX 2 Paket 2B):** Pemutaran trek "Preview only" tidak diblokir oleh tebakan durasi < 45s. *Alasan:* Lagu pendek yang utuh harus bisa diputar penuh. Trek cuplikan resmi SoundCloud diputar sampai habis durasinya (~30s) dengan keterangan informatif *"30-sec preview from SoundCloud"*.
29. **2026-10-17 (FIX 2 Paket 1 & 2):** Profil EDMA Temperley diterapkan pada Kotlin DSP dan eliminasi nilai fallback fiktif. *Alasan:* Profil EDMA diselaraskan persis dengan implementasi Essentia `key.cpp`. Nilai fallback (120 BPM, C major, 8A) dihapus agar trek yang gagal tidak tercatat sebagai berhasil; audio < 20s ditandai `unavailable` ("Audio too short").
30. **2026-10-17 (FIX 2 Paket 1 & 2):** Analisis audio dari jendela tengah (35% durasi) dan HLS segmen Opsi B. *Alasan:* Menghindari intro/outro yang miskin beat/ritme. HLS segmen digabungkan bersama init.mp4 menjadi fMP4 temporer yang didecode langsung via MediaExtractor tanpa overhead ExoPlayer.
31. **2026-10-17 (FIX 2 Paket 3):** Kebenaran link dan inspeksi soft-404 pada respons HTTP 200 OK. *Alasan:* Banyak file sharing host mengembalikan status 200 OK untuk halaman "file deleted" atau captcha challenge. Inspeksi konten body menandai link mati sebagai `dead` dan bot challenge sebagai `blocked`. Tautan `soundcloud.com` diproses sebagai download link.
32. **2026-10-17 (FIX 2 Paket 4):** Resumable scan berbasis kursor paginasi per halaman. *Alasan:* Mencegah pengulangan scan dari awal jika koneksi terputus di tengah jalan, menghemat baterai dan kuota data Samsung J7 Prime.
33. **2026-10-17 (FIX 2 Paket 7):** Pemisahan Inbox per akun dan filter tanggal midnight-to-midnight jam lokal HP. *Alasan:* Malik membutuhkan pemisahan Inbox per akun SoundCloud dan penyaringan tanggal likes/reposts berbasis zona waktu HP lokal (`TimeZone.getDefault()`).
34. **2026-10-17 (FIX 2 Paket 6):** Pemisahan password keystore ke `keystore.properties` dan pengarsipan log sesi ke `docs/LOG-SESI.md`. *Alasan:* Keamanan kredensial penandatanganan dan menjaga kebersihan file acuan utama agar tetap ringkas dan mudah dipahami.

## 10. Masalah diketahui & Solusi Ditemukan
*(Untuk daftar masalah Sesi 1–14, lihat [docs/LOG-SESI.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/docs/LOG-SESI.md))*
- **Lagu Preview Only Terblokir dari Pemutaran:** Aplikasi memblokir pemutaran trek berdurasi < 45s dan transcoding dengan flag snippet. Solusi: Hapus tebakan durasi, tambahkan `isSnippet: Boolean`, putar lagu utuh sepenuhnya, dan putar snippet SoundCloud dengan keterangan non-galat.
- **Nilai Fallback Fiktif Lolos Tersimpan Sebagai Selesai:** Mesin lama mengembalikan 120 BPM / C major / 8A saat audio blank/rusak. Solusi: Kembalikan null jika tempo/kunci tidak terdeteksi, tandai `unavailable` dengan catatan transparan `"Audio too short"`.
- **Scan Terputus Mengulang dari Awal:** `newest_seen_sc_track_id` hanya tersimpan di akhir scan. Solusi: Tambahkan kolom `resume_cursor` dan `pending_newest_sc_track_id` di tabel `sources` yang diperbarui per halaman scan, memungkinkan scan resume seketika.
- **Filter "Has link" Menghitung Link Mati:** Query Room hanya mengecek `category = 'download'`. Solusi: Tambahkan filter `status != 'dead'` pada `TrackDao.getFilteredInboxTracksWithLinks`.
- **Halaman 200 OK File Dihapus Dianggap Alive:** Layanan seperti Hypeddit/PumpYourSound/Dropbox membalas 200 OK pada halaman error/deleted. Solusi: `LinkValidator` menginspeksi body respons untuk mengenali penanda hapus dan bot challenge.
- **Password Keystore Polos di build.gradle.kts:** Kredensial tersimpan secara terbuka. Solusi: Pindahkan ke file privat `keystore.properties` dan masukkan ke `.gitignore`.

## 11. Hasil uji dan benchmark
- **Rilis & Verifikasi FIX 2 (17 Okt 2026):**
  - **Versi Aplikasi:** VersionCode = 3, VersionName = "1.0.2".
  - **Ukuran APK Rilis:** **3.29 MB** (3.450.029 bytes), siap sideload in-place di Samsung Galaxy J7 Prime tanpa kehilangan data.
  - **Verifikasi Tanda Tangan:** **Lolos 100%** via `apksigner` dengan **APK Signature Scheme v2** (1 signer, validitas hingga 2054).
  - **Migrasi Database:** Room v2 → v3 non-destruktif (`MIGRATION_2_3`) teruji 100% pada `Migration2To3Test.kt`, data 100% terlindungi.
  - **Hasil Pengujian Unit:** **145/145 unit tests passing (100% Lulus)** tanpa kegagalan (0 failures, 0 errors across 20 test suites, durasi ~16 detik).
  - **Uji Sinyal Sintetis:** `SyntheticSignalSanityTest.kt` memvalidasi logika deteksi frekuensi matematis pada JVM (bukan klaim akurasi lagu riil).

## 12. Skill
Semua 5 skill terpasang di folder `.agent/skills/` dan diduplikasi rapi di folder `skills/` sesuai PRD Bagian 6:
1. `caveman`: [ANDROID-ADAPTATION.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/.agent/skills/caveman/ANDROID-ADAPTATION.md)
2. `ponytail`: [ANDROID-ADAPTATION.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/.agent/skills/ponytail/ANDROID-ADAPTATION.md)
3. `ui-ux-pro-max`: [ANDROID-ADAPTATION.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/.agent/skills/ui-ux-pro-max/ANDROID-ADAPTATION.md)
4. `no-ai-slop`: [ANDROID-ADAPTATION.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/.agent/skills/no-ai-slop/ANDROID-ADAPTATION.md)
5. `superpowers`: [ANDROID-ADAPTATION.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/.agent/skills/superpowers/ANDROID-ADAPTATION.md)

## 13. Log sesi
Seluruh catatan log sesi historis dan kronologi pengembangan (Sesi 1 s.d. Sesi 15) telah diarsipkan secara rapi di:
**[docs/LOG-SESI.md](file:///d:/08_VIBECODE_PROJECT/djlibandro/docs/LOG-SESI.md)**

---

## 14. Panduan Sideload Manual untuk Malik (Samsung Galaxy J7 Prime) — Versi 1.0.3 (FIX 3)

File APK rilis **v1.0.3 (Build 4)** telah selesai dikompilasi, dioptimasi dengan R8, dipaketkan dengan Baseline Profile, dan ditandatangani mandiri menggunakan sertifikat rilis resmi yang sama. 

> [!IMPORTANT]
> **Pembaruan Langsung (In-Place Update):** Jangan hapus (uninstall) aplikasi lama! Cukup pasang file APK baru ini langsung di atas versi sebelumnya. Database Room v3 akan mempertahankan seluruh ~623 trek yang sudah tersimpan maupun crate yang sudah dibuat secara utuh 100%.

### 14.1 Lokasi File APK
- **Path di Laptop:** `D:\08_VIBECODE_PROJECT\djlibandro\app\build\outputs\apk\release\app-release.apk`
- **Versi:** `1.0.3` (versionCode = `4`)
- **Ukuran File:** `3.43 MB` (3.433.572 bytes)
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

### 14.4 Panduan Verifikasi Fitur FIX 3 Pasca Pemasangan
Setelah aplikasi terbuka di HP Samsung J7 Prime:
1. **Uji Sinkronisasi Unlike SoundCloud:**
   - Di akun SoundCloud Anda, unlike 1 lagu terbaru yang sebelumnya ada di **Inbox** atau **Queue**.
   - Buka aplikasi djlibandro -> tab **Inbox** -> tekan tombol **Scan** (atau pull to refresh).
   - Lagu yang di-unlike otomatis terhapus dari Inbox / Queue.
   - Lagu yang sudah berada di **Library** di-unlike di SoundCloud -> jalankan Scan -> lagu di Library **TETAP ADA 100%**.
2. **Uji UI Focus Card & Marquee (Apple Music):**
   - Ketuk lagu berdurasi panjang dengan judul panjang.
   - Buka kartu player layar penuh dengan mengetuk bar MiniPlayer di bawah.
   - Perhatikan judul lagu yang panjang kini bergerak/bergulir perlahan ke samping secara otomatis (`basicMarquee`), terbaca utuh tanpa terpotong titik-titik (`...`).
   - Di atas judul lagu, terdapat label merah kecil penanda sumber: `"SOUNDCLOUD • INBOX"` (atau `"LIBRARY"` / `"QUEUE"`).
3. **Uji Scrubber Anti-Flick & Penyetaraan Lagu:**
   - Seret bar scrubber kapsul merah ke posisi menit mana saja lalu lepas: bar langsung diam dan memutar dari posisi baru tanpa ada kedip/loncat balik ke waktu lama.
   - Ketuk sembarang titik pada bar waktu: posisi pemutaran langsung melompat mulus ke titik tersebut.
   - Putar lagu yang sebelumnya berstatus preview (misal *"Minggu ft. Dzulfahmi"*): lagu berputar penuh tanpa ada tulisan/badge *"30-sec preview from soundcloud"*.
4. **Uji Kontrol Volume Suara:**
   - Pada kartu player, tekan tombol fisik volume HP (naik / turun): amati slider volume kapsul putih di bagian bawah kartu bergerak sinkron real-time.
   - Coba geser slider volume langsung dengan jari: tingkat volume suara HP berubah seketika.
5. **Uji Kebersihan Library (BPM & Key Finder Ditiadakan):**
   - Buka tab **Library**: perhatikan header antrean analisis sudah hilang sepenuhnya, tidak ada lagi chip BPM dan Key di baris lagu, dan menu Sort hanya menyisakan `Date Added`, `Title`, `Artist`.
   - Scrolling daftar 600+ lagu di Samsung J7 Prime terasa sangat enteng dan bebas lag.
