# FIX 2 (gabungan) — Merapikan belakang layar djlibandro + 2 fitur Inbox

> **Untuk Malik (bukan bagian prompt):** taruh file ini di `D:\08_VIBECODE_PROJECT\djlibandro\FIX-2_PROMPT.md` (timpa FIX 2 lama), lalu suruh agent Antigravity: *"Baca FIX-2_PROMPT.md lalu kerjakan."*
>
> **Isi gabungan:** prompt FIX 2 lu yang lama (Paket 3–6 dipertahankan, klaimnya sudah dicocokkan ke kode) + temuan BPM/HLS dari audit kode + 2 fitur Inbox. Semua nomor baris di bawah sudah dicek di zip lu per 17 Okt 2026.
>
> **Asumsi gue (edit satu baris kalau salah):**
> - **A1:** HLS pakai **Opsi B** langsung. Yang diunduh hanya segmen untuk potongan 90 detik, ukurannya setara potongan MP3, jadi bebannya kecil.
> - **A2:** Angka gerbang di Bagian 3 adalah usulan gue, bukan dari sumber.
> - **A3:** Potongan analisis awal = 90 detik mulai 35% durasi. Angka final ditentukan benchmark di lagu asli lu (Paket 1), bukan angka ini.
> - **A4:** Semua hasil BPM/key otomatis lama (bukan edit manual lu) dianalisis ulang sekali.
> - **A5:** Essentia dicoba dengan batas waktu dan dibandingkan (versi lu). Kalau tidak ada yang lolos gerbang, agent berhenti dan tanya lu.
> - **A6:** Tanggal untuk sumber Reposts hanya dipakai kalau respons SoundCloud terbukti memberi tanggal repost; kalau tidak, filter tanggal disembunyikan di sana.
> - **A7:** Filter Inbox yang ada tetap `All` / `Has link` saja (`PRD.md:205` menyebut itu satu-satunya filter). Opsi `No link` tidak ditambah.
> - **A8:** Lagu yang memang dibatasi SoundCloud hanya 30 detik tetap hanya 30 detik: aplikasi tidak bisa melewati batas itu tanpa login/langganan SoundCloud. Yang diubah: lagu itu tetap **diputar** (tidak diblokir) dan ada keterangan kecil kenapa berhenti. Lagu pendek yang sebenarnya utuh diputar penuh (Paket 2B).

---

## PROMPT

Kamu agent Antigravity untuk `D:\08_VIBECODE_PROJECT\djlibandro`. Malik sudah memakai aplikasinya di Samsung J7 Prime. Kesannya: navigasi lancar, animasi memenuhi harapan, fitur di luar 7 keluhan FIX 1 berjalan baik, dan keluhan 1–6 FIX 1 sudah terbukti di HP. Jadi **tampilan dan alur pakai yang ada tidak boleh berubah**, kecuali di Paket 2B (lagu "Preview only" harus tetap bisa diputar) dan Paket 7 (dua fitur Inbox), keduanya permintaan Malik. FIX 2 membenahi bagian belakang layar supaya aplikasi benar-benar sesuai permintaan Malik, memperbaiki pemutaran lagu "Preview only", lalu menambah 2 fitur Inbox. Malik bukan orang teknis dan tidak bisa menilai bagian belakang layar sendiri, jadi kamulah yang bertanggung jawab memastikan dan membuktikannya.

### 0. Aturan wajib

1. Baca `ACUAN.md`, lalu `PRD.md` Bagian 10 dan 12–13, lalu skill relevan di `.agent/skills/`. Aturan Zero-Assumption dan Workflow 5-Tahap di ACUAN Bagian 3.1 tetap berlaku.
2. Pertanyaan ke Malik: bahasa non-teknis, dengan 2–3 pilihan jawaban.
3. **Dilarang menulis "selesai", "lolos", atau "terverifikasi di HP" tanpa bukti dari audio asli, jaringan nyata, atau perangkat nyata.** Sesi sebelumnya melaporkan 94,4% dari sinyal sintetis dan menandai M0 lolos padahal Essentia tidak ada. Tes di komputer saja tidak cukup. Label "terverifikasi di HP" hanya boleh ditulis di ACUAN setelah Malik mengonfirmasi.
4. Tidak ada fitur di luar Paket 2B dan Paket 7. Tidak ada library baru tanpa alasan tertulis di ACUAN. Tidak ada framework baru (Hilt dan sejenisnya) atau lapisan abstraksi "untuk nanti".
5. Perubahan skema database **hanya lewat `Migration` Room**, dan semua perubahan skema di FIX 2 digabung dalam **satu** `MIGRATION_2_3` (`AppDatabase.kt`, `version = 3`) dengan tes migrasi dari database v2 berisi data contoh. Data Malik (track, Queue, Library, crate, BPM/key manual) tidak boleh hilang. Dilarang `fallbackToDestructiveMigration`.
6. Kerjakan berurutan (Paket 0 → 7). Satu paket selesai dengan bukti sebelum paket berikutnya.
7. Kode bersih, struktur folder sesuai PRD Bagian 6, tidak ada folder `utils/` atau `common/`.
8. Laporan akhir: format checklist, tanpa pembuka. Temuan atau bug diurutkan severity dengan pola `[area] → [repro] → [akar masalah] → [perbaikan] → [bukti validasi]`.

### 1. Temuan audit (sudah dicocokkan ke kode; verifikasi ulang sebelum mengubah apa pun)

**BPM/key**
1. **[Critical] Native "Essentia" tidak ada di APK.** `app/build.gradle.kts` hanya punya `abiFilters` (baris 18–20), tidak ada `externalNativeBuild`. `native/essentia-lite/jni_bridge.cpp:41-45` hanya mengembalikan `126 BPM / A minor`. `CMakeLists.txt:15` menamai target `essentia-lite`, sedangkan `EssentiaNative.kt:10` memuat `essentia_lite`; kalau CMake disambungkan apa adanya, **semua lagu jadi 126 BPM / A minor**. Analisis nyata hari ini = Kotlin DSP (`BpmKeyAnalyzer.kt:64` `analyzeDsp`).
2. **[Critical] Benchmark M5 dan status M0 tidak valid.** `BenchmarkTest.kt:101,114-116` membangkitkan gelombang `sin`. `ACUAN.md:176-181` masih menampilkan 94,4% / 88,9% tanpa label sintetis. `ACUAN.md:214` menulis M0 "Lolos 100%" padahal `PRD.md:649` mensyaratkan Essentia dibuild dan jalan di J7 Prime. `BENCHMARK_REPORT.md` menulis ABI `armeabi-v7a` tanpa bukti.
3. **[High] Analisis memakai intro lagu.** `AnalysisQueueManager.kt:351` mengunduh `Range: bytes=0-3145728`, `:276` decode `maxDurationSec = 60` dari posisi nol, `AudioDecoder.kt` tidak punya seek. `PRD.md` §10.2 butir 5 mewajibkan menghindari intro/outro.
4. **[High] Profil key "EDMA" salah.** `BpmKeyAnalyzer.kt:25-26` berisi angka karangan. Sumber asli Essentia (`MTG/essentia`, `src/algorithms/tonal/key.cpp`, `profileTypesWithOther`, blok `// edma`) berbeda (diff di Paket 2).
5. **[High] HLS-only ditolak.** `AnalysisQueueManager.kt:251` → `Streaming format not supported yet`. `StreamResolver.kt:64-` sudah memilih progressive lebih dulu, jadi yang kena hanya HLS-only. Persentasenya belum pernah dihitung (diwajibkan FIX 1 keluhan 7 butir 4).
6. **[Medium] Nilai karangan bisa tersimpan sebagai hasil.** `BpmKeyAnalyzer.kt:91` dan `:135` mengembalikan `120 BPM`, `:197` mengembalikan `C major`, `:299` memberi fallback Camelot `"8A"`. Hasilnya lolos cek `analysis.bpm > 0f` dan tersimpan `done`.
7. **[Medium] Penyebab gagal ditelan.** `AudioDecoder.kt:133` `catch (_: Exception) { null }`.

**Link**
8. **[High] Link `soundcloud.com` diperlakukan sebagai sosial.** `LinkExtractor.kt:26` (dalam `SOCIAL_DOMAINS`, baris 13) → tidak divalidasi, masuk "Other Links". Malik meminta link SoundCloud ikut dan semua link divalidasi.
9. **[High] Status `alive` dari sembarang 2xx.** `LinkValidator.kt:64-65`, `:98-99`, `:113`. Halaman "file dihapus" yang tetap membalas 200 lolos sebagai hidup.
10. **[Medium] Filter `Has link` ikut menghitung link mati.** `TrackDao.kt:58-90` hanya memeriksa `l.category = 'download'`, tanpa status.
11. **[Medium] Validasi tanpa batas dan tanpa prioritas.** `SoundCloudScanner.kt:291-295` meluncurkan satu coroutine per link saat scan. Klaim ACUAN "prioritas track di layar" tidak ada di kode.
12. **[Belum terbukti]** tombol panah download SoundCloud (`download_url`) bisa dibuka di browser tanpa login.

**Scan dan performa**
13. **[High] Scan pertama yang terputus mengulang dari awal.** `newestSeenScTrackId` baru disimpan di akhir (`SoundCloudScanner.kt:~229-233`); jalur galat (`:~236-240`) hanya memperbarui `lastScanAt`.
14. **[Medium] Paging 3 tidak dipakai.** Hanya terdaftar di `gradle/libs.versions.toml:52`. `InboxViewModel.kt:45-57` memuat seluruh daftar `List<TrackWithLinks>` dan memuat ulang penuh setiap status link berubah.

**Kebersihan**
15. **[High] Password keystore polos** di `app/build.gradle.kts:25-28`. Tidak ada `.gitignore` di root. Root berisi folder dan zip mentah skill, `.kotlin/`, dll. `ACUAN.md` 854 baris, kebanyakan log sesi, memuat klaim salah. `Type.kt:11,15` memakai `FontFamily.SansSerif` (font sistem), sedangkan dokumen menyebut Inter.

**Pemutaran**
17. **[High] Aplikasi sendiri yang memblokir lagu "Preview only".** `StreamResolver.kt:29-32` menolak semua lagu berdurasi < 45 detik; `:79-86` menolak transcoding dengan `snipped == true`, preset berisi `snippet`, atau `duration < 45000`. Tiga layar mengubahnya jadi galat tanpa mencoba memutar: `InboxViewModel.kt:91-92`, `QueueViewModel.kt:51-52`, `LibraryViewModel.kt:184-185`. Tebakan durasi tidak membedakan lagu pendek yang utuh dari snippet asli SoundCloud.

**Data untuk Paket 7**
16. **[High] Tanggal like disimpan per lagu, bukan per akun.** `TrackEntity.kt:65` (`liked_at`); `SoundCloudScanner.kt:~208-209` dan `:~255-257` menyimpan yang **terbesar** dari semua sumber. Lagu yang di-like dua akun hanya punya satu tanggal, jadi filter tanggal per akun akan salah. `track_sources` (`TrackSourceCrossRef.kt`) hanya berisi `track_id` + `source_id`. Tanggal juga hanya diisi untuk `kind == "likes"` (`SoundCloudScanner.kt:~191`).

### 2. Paket kerja

#### Paket 0 — Persiapan (angka dasar)
- Minta Malik (langkah demi langkah, bahasa sederhana) menyambungkan J7 Prime dengan USB debugging, lalu jalankan `adb shell getprop ro.product.cpu.abi` dan `ro.product.cpu.abilist`. Catat di ACUAN. Kalau Malik tidak bisa, tandai "ABI belum terverifikasi".
- Dari scan nyata (boleh mengembangkan `scripts/test_soundcloud_m0.py`) ambil `media.transcodings` semua track Library Malik. Laporkan angka: progressive, HLS-only, preview/snipped.
- Dump **3 playlist `.m3u8` HLS-only nyata** dan catat jenis kontainernya (segmen MP3, MPEG-TS, fMP4 dengan `#EXT-X-MAP`, atau Ogg/Opus). Jangan menebak.

#### Paket 1 — Ukur BPM/key dengan lagu asli
1. **Ground truth dari Malik.** Tanyakan apakah dia punya aplikasi DJ yang menampilkan BPM dan key (Rekordbox, Serato, Traktor, Mixed In Key). Minta 30–50 lagu mp3 miliknya dengan variasi genre beserta BPM/key yang menurutnya benar. Format: `docs/benchmark/ground_truth.csv` (nama file, BPM, key). Kalau Malik tidak punya, tanyakan alternatif dan jelaskan konsekuensinya; jangan mengarang ground truth.
2. **Harness nyata di J7 Prime**, lewat jalur yang sama dengan aplikasi (decode `MediaCodec`, potongan yang sama, analyzer yang sama). Taruh sebagai tes `androidTest` yang membaca file dari `/sdcard/djlibandro-bench/` (dipush via `adb`); **tidak boleh ikut di APK rilis**. Karena lagu Malik utuh, bandingkan juga **potongan intro vs potongan tengah** untuk menentukan posisi dan panjang final (kandidat 60/90/120 detik).
3. **Tambahan:** 40–50 klip dari dataset **GiantSteps** (`giantsteps-tempo-dataset` untuk BPM, `giantsteps-key-dataset` untuk key; skrip unduh ada di repo masing-masing), decode dengan ffmpeg (minta izin Malik dulu kalau harus dipasang), jalankan `DefaultBpmKeyAnalyzer` di JVM. Klip GiantSteps sudah potongan tengah 2 menit, jadi **tidak bisa menguji posisi jendela**. Kalau unduhan gagal, laporkan; jangan mengarang dataset pengganti.
4. Ukur: BPM ±1 (ketat), BPM ±1 setelah lipat oktaf 70–175 (kesalahan setengah/dua kali tempo dihitung terpisah), key tepat, key tepat atau bertetangga di roda Camelot, waktu analisis per lagu di J7 Prime, dan memori puncak.
5. **Tulis ulang `docs/benchmark/BENCHMARK_REPORT.md`** hanya dengan hasil nyata (tanggal, perangkat, daftar lagu). Ubah `BenchmarkTest.kt` menjadi `SyntheticSignalSanityTest` dan jangan dipakai sebagai klaim akurasi.

#### Paket 2 — Perbaiki mesin BPM/key
**Perbaikan yang berlaku apa pun hasilnya** (kerjakan, lalu ukur ulang dengan harness Paket 1):
1. **Potongan dari tengah lagu.**
   - MP3 progressive: unduh dari awal sampai melewati potongan yang dibutuhkan, buang sampel awal saat decode; batasi unduhan (beberapa MB) dan memori. Jangan memulai dari byte acak di tengah file kecuali terbukti decoder-nya bisa.
   - Ubah `decodeToPcm(..., maxDurationSec = 60)` (`AnalysisQueueManager.kt:276`) sesuai hasil Paket 1 (awal 90 detik, mulai 35% durasi, selesai ≥15 detik sebelum akhir lagu). Array PCM 90 detik ≈ 16 MB, di bawah batas 50 MB PRD.
2. **HLS segmen (Opsi B).** Ambil playlist `.m3u8` dari URL bertanda tangan, jumlahkan `#EXTINF` untuk memilih segmen yang menutupi jendela yang sama, unduh berurutan ke **satu** file sementara (hapus di `finally`), decode dengan `MediaExtractor`. Aturan menurut kontainer hasil Paket 0: MP3 atau MPEG-TS cukup digabung; fMP4 wajib menaruh segmen `#EXT-X-MAP` di depan; kalau Ogg/Opus atau tak bisa di-decode, berhenti dan laporkan. Jangan memakai ExoPlayer untuk decode analisis. Tanpa retry tanpa batas (PRD §10.3).
3. **Tabel EDMA** (`BpmKeyAnalyzer.kt:25-26`). Sebelum mengganti, **ambil ulang `key.cpp` dari GitHub dan bandingkan sendiri**; kalau nilainya beda dari di bawah, pakai nilai dari file. Cantumkan file dan commit di komentar. Jalankan benchmark dengan tabel lama dan baru, laporkan keduanya.
```diff
-private val EDMA_MAJOR = doubleArrayOf(1.0, 0.05, 0.25, 0.05, 0.60, 0.40, 0.05, 0.80, 0.05, 0.45, 0.05, 0.25)
-private val EDMA_MINOR = doubleArrayOf(1.0, 0.05, 0.35, 0.70, 0.05, 0.40, 0.05, 0.75, 0.30, 0.05, 0.30, 0.10)
+private val EDMA_MAJOR = doubleArrayOf(1.00, 0.29, 0.50, 0.40, 0.60, 0.56, 0.32, 0.80, 0.31, 0.45, 0.42, 0.39)
+private val EDMA_MINOR = doubleArrayOf(1.00, 0.31, 0.44, 0.58, 0.33, 0.49, 0.29, 0.78, 0.43, 0.29, 0.53, 0.32)
```
4. **Hapus semua nilai karangan** (`BpmKeyAnalyzer.kt:91,135,197,299`). Data kurang → status `unavailable` dengan `analysis_note = "Audio too short"` (mekanisme `analysis_note` dari FIX 1), bukan 120 BPM / C major / `8A`.
5. Isi penyebab di `AudioDecoder.kt:133` (`Log.w` dengan exception) dan teruskan ringkasnya ke `analysis_note`. Tambah `Log.i("djlibandro.analysis", ...)` per lagu: ms unduh, decode, analisis, BPM, key (satu-satunya cara mengukur waktu di J7 tanpa fitur baru).
6. **Analisis ulang sekali.** Setelah butir 1–5, jalankan sekali (flag di `SettingsDao`, kunci `fix2_reanalyze_done`, **tanpa skema**) yang mengembalikan ke `pending` semua track Library dengan `bpm_manual = 0` dan `key_manual = 0`. Hitung jumlahnya dan beri tahu Malik perkiraan data Wi-Fi (≈1,5 MB per lagu) **sebelum** APK dirilis. Edit manual tidak boleh tertimpa (klausa `CASE WHEN bpm_manual = 1` yang ada dipertahankan).

**Mencoba Essentia asli (dengan batas waktu).** Sesuai PRD: `RhythmExtractor2013` (BPM) dan `KeyExtractor` profil `edma`. Essentia punya jalur build lightweight untuk Android (`--cross-compile-android --lightweight= --fft=KISS`; dokumentasinya memakai istilah toolchain lama, sesuaikan dengan NDK modern dan cek dokumentasi terbaru). Build hanya untuk ABI hasil Paket 0. Perbaiki dulu bug nama pustaka (temuan 1). Batas waktu: kalau belum jalan setelah 2 percobaan konfigurasi NDK/ABI yang berbeda, berhenti, catat penyebab di ACUAN, lanjut dengan Kotlin. Lisensi AGPL cukup dicatat (pemakaian pribadi).

**Keputusan:** lihat gerbang di Bagian 3. Edit manual BPM/key tidak boleh tertimpa analisis apa pun hasilnya.

**Selesai kalau:** ada angka akurasi nyata dari lagu asli, waktu per lagu di J7 tercatat dari log, tidak ada lagi nilai karangan, HLS-only teranalisis (atau gagal dengan alasan jelas), keputusan Essentia vs Kotlin tercatat beserta alasannya.

#### Paket 2B — Lagu "Preview only" tetap bisa diputar (permintaan baru Malik)
Keluhan Malik: beberapa lagu tidak bisa diputar dan menampilkan "Preview only"; dia mau lagu itu tetap bisa diputar seperti lagu lain.

**Yang diketahui dari kode (temuan 17):** pesan itu dibuat aplikasi, bukan SoundCloud. Ada dua penyebab berbeda yang belum dibedakan: (a) lagu pendek asli (< 45 detik) yang sebenarnya utuh tapi ditebak sebagai preview; (b) lagu yang memang dibatasi SoundCloud sehingga hanya memberi potongan sekitar 30 detik (`snipped`). Tebakan `duration < 45000` pada transcoding (`StreamResolver.kt:82`) tidak bisa membedakannya karena lagu pendek asli juga berdurasi pendek.

**Yang harus dilakukan:**
1. Minta Malik 2–3 judul lagu yang menampilkan "Preview only". Ambil respons nyata `/tracks/{id}` tiap lagu dan catat: `duration` lagu, `duration`/`snipped`/`preset` tiap transcoding, serta kolom lain yang menunjukkan pembatasan (mis. `policy`, `full_duration` kalau ada; DTO sekarang tidak membacanya, `SoundCloudDto.kt:26-33`). Tentukan dari data, bukan tebakan, lagu Malik termasuk (a) atau (b).
2. **Pemutaran tidak boleh diblokir oleh tebakan.** Tambah `isSnippet: Boolean` pada `StreamResolutionResult.Success`, hapus tebakan durasi untuk pemutaran, dan buat resolver selalu mengembalikan stream terbaik yang diberikan SoundCloud. `PreviewOnly` tidak lagi menjadi galat pemutaran di `InboxViewModel.kt:91-92`, `QueueViewModel.kt:51-52`, `LibraryViewModel.kt:184-185`: lagu diputar. Penanda snippet hanya dari data yang terbukti di langkah 1 (mis. `snipped == true`), bukan dari durasi.
3. **Kasus (a), lagu pendek utuh:** putar penuh tanpa label apa pun. Analisis tidak lagi menandainya `Preview only` (`AnalysisQueueManager.kt:222-224`); jendela analisis (Paket 2) dibatasi panjang lagu; kalau audio < ~20 detik hasilnya `unavailable` dengan `Audio too short`.
4. **Kasus (b), snippet asli:** putar potongan yang diberikan SoundCloud sampai habis. **Jangan** mencoba mengakali pembatasan SoundCloud. Tampilkan satu keterangan kecil non-galat di slot teks yang sudah ada di mini player/Now Playing (mis. `30-sec preview from SoundCloud`) supaya jelas kenapa berhenti; tidak ada komponen atau layar baru. Analisis tetap `unavailable` dengan `Preview only` (30 detik menyesatkan, PRD §10.3).
5. Perbarui `StreamResolverTest.kt`: lagu pendek utuh, snippet asli, dan lagu normal.
6. Laporkan ke Malik (bahasa sederhana) berapa lagu masuk (a) dan (b), dan mana yang kini bisa diputar penuh.

**Selesai kalau:** lagu contoh Malik yang tadinya "Preview only" kini diputar dari Inbox, Queue, dan Library (penuh untuk (a); sampai habis potongan dengan keterangan untuk (b)); tidak ada galat "Preview only" lagi di pemutar; tes resolver lulus; lagu normal tetap berputar seperti sebelumnya.

#### Paket 3 — Kebenaran link
1. Keluarkan `soundcloud.com` dari `SOCIAL_DOMAINS` (`LinkExtractor.kt:26`). Link SoundCloud di deskripsi menjadi link unduhan biasa (divalidasi, tampil di dropdown utama). Pastikan link ke halaman lagu itu sendiri tidak muncul ganda. Tanyakan ke Malik apakah Spotify dan YouTube tetap di "Other Links" (keputusan lama; jangan ubah tanpa persetujuan).
2. **Status jujur** (`LinkValidator.kt:64-65, 98-99, 113`). 2xx saja belum berarti hidup. Untuk host penyimpanan yang muncul di data Malik (Google Drive, Dropbox, MEGA, MediaFire, Bandcamp, Hypeddit, PumpYourSound, dst.), periksa isi halaman secukupnya untuk mengenali halaman "tidak ditemukan/dihapus" yang tetap 200. Tambah aturan per host **hanya** setelah terbukti perlu dari link nyata (catat contohnya di ACUAN). Kalau tidak bisa dipastikan → `Can't verify`, bukan `Alive`.
3. **Tombol panah download SoundCloud (temuan 12).** Uji nyata dengan beberapa track Malik yang punya tombol download: apakah `download_url` membuka file di browser HP tanpa login? Laporkan hasilnya. Kalau tidak bisa, jangan tampilkan seolah berfungsi; tanyakan ke Malik cara menampilkannya.
4. `Has link` (`TrackDao.kt:58-90`) hanya menghitung track yang punya minimal satu link tidak berstatus `dead` (`Checking…` dan `Can't verify` tetap dihitung).
5. **Antrean validasi** (ganti `SoundCloudScanner.kt:291-295`): concurrency kecil (awal 3, ukur di J7), prioritas track yang terlihat di layar, jeda per host, berhenti saat aplikasi tidak aktif, dan **melanjutkan sendiri** link `unchecked` saat aplikasi dibuka.

**Selesai kalau:** link beberapa track nyata dicek manual terhadap kenyataan di browser dan statusnya cocok; hasil uji tombol download dilaporkan; validasi tidak membebani HP setelah scan ribuan track.

#### Paket 4 — Scan yang tahan gangguan
1. Scan pertama harus **bisa dilanjutkan**: simpan kemajuan per halaman (kursor `next_href` dan track terbaru yang dilihat) segera setelah tiap halaman diproses, bukan di akhir (`SoundCloudScanner.kt:~229-240`). Penanda "track terbaru" baru final setelah scan selesai. Kolom baru untuk ini masuk ke `MIGRATION_2_3`.
2. Scan lanjutan tetap hanya menambah track baru. Sumber yang gagal tidak mengganggu sumber lain (pertahankan).
3. Uji nyata di HP: matikan Wi-Fi di tengah scan lalu nyalakan lagi; tutup paksa aplikasi di tengah scan lalu buka lagi. Tidak boleh ada duplikasi, scan lanjut dari tempat berhenti.

**Selesai kalau:** skenario putus tengah scan terbukti melanjutkan, jumlah track benar, tanpa duplikat.

#### Paket 5 — Performa untuk ribuan track (ukur dulu, baru ubah)
1. Buat data uji besar (≈5.000 track, beberapa link per track) lewat alat uji yang hanya ada di build debug atau tes di perangkat. **Tidak ikut di APK rilis.**
2. Ukur di J7 Prime pada build release: waktu buka Inbox, kelancaran scroll, dan perilaku saat banyak status link berubah bersamaan. Catat angkanya.
3. Kalau ada patah-patah, terapkan Paging 3 (Room) di Inbox (dan Library bila perlu) dan pastikan update status link tidak memuat ulang seluruh daftar (`InboxViewModel.kt:45-57`). Kalau sudah lancar, jangan ubah; koreksi klaim "Paging 3" di ACUAN. Query Inbox baru di Paket 7 harus ramah Paging bila Paging dipakai.
4. Tampilan dan perilaku Inbox tidak berubah dari sudut pandang Malik.

**Selesai kalau:** ada angka sebelum dan sesudah dari J7 Prime; Inbox 5.000 track terasa lancar.

#### Paket 6 — Kebersihan dan keamanan
1. Pindahkan password keystore keluar dari `app/build.gradle.kts:25-28` (baca dari `keystore.properties` lokal). Pakai keystore yang **sama** supaya APK terpasang di atas yang lama. Buat `.gitignore` (`release.jks`, file password, `local.properties`, `build/`, `.gradle/`, `.kotlin/`).
2. Rapikan root **tanpa menghapus** milik Malik: pindahkan folder dan zip mentah skill ke satu folder `skills/` (PRD Bagian 6) dan `apple-music.design.md` ke `docs/design/`. `.agent/skills/` tetap berfungsi.
3. Pecah `ACUAN.md`: bagian kitab (ringkasan, stack, cara kerja, peta kode, database, desain, sedang/belum dikerjakan, keputusan, masalah diketahui, hasil uji) tetap ringkas di `ACUAN.md`; arsip log sesi lama pindah ke `docs/LOG-SESI.md` (tidak dihapus). Aturan "baca ACUAN dulu" dan "update setelah kerja" tetap.
4. Koreksi klaim ACUAN yang salah (Essentia, benchmark, Paging 3, font Inter vs `FontFamily.SansSerif`, "prioritas validasi", "100% selesai"). Kalau Essentia tidak dipakai: tanyakan ke Malik apakah `native/essentia-lite/` dan `EssentiaNative` boleh dihapus; **jangan hapus sendiri**.

**Selesai kalau:** build tetap berhasil, APK terpasang di atas versi lama tanpa kehilangan data, tidak ada password polos di kode, ACUAN ringkas dan benar.

#### Paket 7 — Fitur Inbox (baru; dikerjakan **setelah** Paket 1–6 lolos dengan bukti)
Keputusan Malik (sudah final): Inbox dipisah per akun SoundCloud; ada tombol `All`; filter tanggal berdasarkan tanggal akun itu me-like.

**7.1 Data: tanggal per akun (temuan 16).**
- Tambah kolom `acted_at INTEGER` (boleh null) di `track_sources` (`TrackSourceCrossRef.kt`), lewat `MIGRATION_2_3`. Arti: kapan akun itu me-like (Likes) atau me-repost (Reposts) lagu itu.
- Backfill di migrasi: untuk baris sumber `kind = 'likes'`, salin `tracks.liked_at` sebagai nilai awal (benar untuk lagu satu sumber; untuk lagu multi-sumber nilainya bisa salah, lalu dikoreksi di bawah).
- Koreksi bertahap: perluas mekanisme backfill yang ada (`SoundCloudScanner.kt:~84-120`, flag `liked_at_backfilled`) dengan flag baru `acted_at_backfilled` yang menelusuri tiap sumber Likes/Reposts dan mengisi `acted_at` per sumber, tanpa menambah atau menghapus track.
- Scanner (`SoundCloudScanner.kt:~191, ~208, ~250-275`): tulis `acted_at` ke baris `track_sources` setiap kali lagu dikaitkan ke sumber, termasuk lagu yang sudah ada dari sumber lain dan lagu yang sudah terkait tapi `acted_at` masih null.
- Reposts: **verifikasi dulu dengan respons nyata** `/stream/users/{id}/reposts` (A6) bahwa `created_at` adalah waktu repost. Kalau tidak terbukti, jangan isi dan sembunyikan filter tanggal untuk Reposts. Playlist tidak punya `acted_at`.
- `tracks.liked_at` jangan dihapus (SQLite Android 8.1 tidak mendukung `DROP COLUMN`); Inbox tidak lagi memakainya untuk urutan. Catat di ACUAN sebagai usang.

**7.2 Definisi akun.** Akun = `sources.sc_id` untuk `kind` `likes`/`reposts`/`tracks` (id pengguna). Playlist = entri sendiri. Nama tampil dari `SourceEntity.title`; periksa isi `title` di `SourcesScreen.kt:~187` (kalau berisi akhiran seperti "— Likes", turunkan nama akun yang bersih). Jumlah yang ditampilkan = jumlah **lagu berstatus `inbox`** (distinct) untuk akun itu.

**7.3 Tampilan (ikuti token dan komponen yang sudah ada: `SegmentedControl`, `EmptyState`, `TrackRow`; tidak ada bahasa visual baru, lolos skill no-ai-slop; teks UI Inggris).**
- Layar awal tab Inbox: **daftar akun**. Baris pertama `All` (tampilan gabungan = perilaku Inbox sekarang). Lalu satu baris per akun/playlist: nama + jumlah lagu inbox. Ketuk → daftar lagu akun itu (tombol kembali ke daftar akun). Perubahan di `Navigation.kt:~133-136`, `InboxScreen.kt`, `InboxViewModel.kt:38-60`, satu file baru untuk daftar akun di `ui/inbox/`.
- Di dalam akun yang punya lebih dari satu jenis sumber, tampilkan segmented kecil sesuai yang ada saja (`Likes` / `Reposts` / `Uploads`). Akun yang hanya punya satu jenis: tanpa segmented.
- Filter `All` / `Has link` yang ada (`InboxScreen.kt:~188`) tetap, berlaku di semua tampilan dan **bisa dipakai bersamaan** dengan filter tanggal.
- **Filter tanggal:** tombol `Date` di samping filter yang ada → bottom sheet berisi pilihan cepat `Today` / `7 days` / `30 days` / `Custom range` (rentang dari–sampai, boleh hari yang sama) dan `Clear`. Filter aktif tampil sebagai chip yang bisa dihapus (teks tanggal). Disembunyikan untuk Playlist (dan Reposts bila A6 gagal). Pakai date range picker bawaan Compose dengan token warna aplikasi; kalau tampilannya tidak cocok dengan gaya aplikasi di J7, buat versi minimal, bukan fitur tambahan.
- Aturan tanggal: zona waktu = jam HP (`TimeZone.getDefault()`). Batas hari 00:00–23:59:59 lokal. `Today` = hari ini. `7 days` = 7 hari terakhir **termasuk hari ini** (mulai 00:00 enam hari lalu). `30 days` = 30 hari terakhir termasuk hari ini. Di tampilan `All`, sebuah lagu cocok jika **salah satu** sumbernya punya `acted_at` dalam rentang; urutan di `All` memakai `acted_at` terbaru lintas sumber, urutan di dalam akun memakai `acted_at` sumber itu (terbaru di atas, lagu tanpa tanggal di bawah).
- Lagu yang sama di dua akun tampil di kedua akun. Begitu dipindah ke Queue (klik download), hilang dari semua tampilan Inbox (status per lagu; Undo yang ada tetap berfungsi).
- Empty state yang dirancang (pakai `EmptyState` yang ada), contoh: `No tracks liked in this period` dengan tombol `Clear filter`. Bukan layar kosong.
- Queue dan Library **tidak berubah**.

**7.4 Query.** Ganti query Inbox (`TrackDao.kt:39-90`) dengan query yang menerima parameter sumber/akun, jenis, rentang `acted_at`, dan filter `Has link`, tanpa menggandakan baris (distinct per lagu). Pastikan indeks yang dibutuhkan ada di `MIGRATION_2_3`.

**Selesai kalau:**
- [ ] Tes migrasi v2 → v3 lulus dengan data contoh yang berisi satu lagu di dua sumber dengan tanggal like berbeda; tiap akun menampilkan tanggalnya sendiri setelah backfill.
- [ ] Dengan ≥2 akun nyata di HP Malik: daftar akun benar (nama, jumlah), `All` = gabungan, lagu bersama tampil di keduanya, pindah ke Queue menghilangkannya dari semuanya.
- [ ] Filter tanggal benar untuk `Today`, `7 days`, `30 days`, `Custom range` (termasuk satu hari dan batas tengah malam WIB), bisa digabung `Has link`, `Clear` berfungsi.
- [ ] Kelancaran scroll Inbox diukur ulang di J7 (angka sebelum/sesudah) dan tidak memburuk dari angka Paket 5.
- [ ] Review no-ai-slop untuk layar baru dicatat di ACUAN.

### 3. Gerbang keputusan setelah Paket 1–2 (usulan, lihat A2)

| Hasil (lagu Malik di J7 + GiantSteps) | Tindakan |
|---|---|
| BPM ±1 ≥ 80% **dan** key tepat ≥ 55% **dan** (tepat + bertetangga) ≥ 75% — oleh Kotlin atau Essentia | Pakai yang lolos; kalau keduanya lolos, pakai yang jelas lebih akurat dengan waktu per lagu wajar di J7 (tidak membuat HP panas/macet). Catat keputusan dan alasan di ACUAN. |
| Tidak ada yang lolos | **Berhenti dan tanya Malik**: laporkan angka apa adanya, beri 3 opsi sederhana (mis. pakai tapi lebih sering edit manual, Rencana B libKeyFinder + BPM onset, turunkan target). Jangan lanjut ke Paket 3 sebelum ada jawaban. |

### 4. Yang tidak boleh dilakukan
- Mengubah tampilan, animasi, atau alur yang sudah disukai Malik di luar Paket 2B dan Paket 7.
- Menambah fitur di luar Paket 2B dan Paket 7 (sinkronisasi, backup cloud, layar tambahan, filter Library baru, `No link`, dst.).
- Mengarang data: BPM, key, status link, tanggal, atau ground truth.
- Mencoba melewati pembatasan SoundCloud (lagu 30 detik tetap 30 detik).
- Menulis "Essentia" di dokumen sebagai fitur berjalan selama binary-nya tidak ada di APK.

### 5. Versi dan penginstalan
`versionCode = 3`, `versionName = "1.0.2"` (sekarang 2 / 1.0.1, `app/build.gradle.kts:~15-16`). Keystore yang sama. Bangun APK rilis, verifikasi `apksigner verify --min-sdk-version 27` seperti FIX 1. APK di `app/build/outputs/apk/release/app-release.apk`.

### 6. Laporan akhir ke Malik (bahasa sederhana, jujur; format checklist, tanpa pembuka)
1. Per paket: masalah sebelumnya, yang diubah, bukti uji nyata (angka dan perangkat).
2. **Akurasi BPM/key sebenarnya** pada lagu Malik dan keputusan akhir (Essentia atau Kotlin) beserta alasannya, tanpa istilah teknis. Persentase lagu progressive / HLS-only / preview.
3. Hasil uji tombol download SoundCloud dan akurasi status link. Jumlah lagu "Preview only" yang kini diputar penuh vs hanya potongan 30 detik.
4. Hal yang belum sempurna atau tidak bisa dipastikan, apa adanya.
5. Keputusan yang butuh jawaban Malik, tiap satu dengan 2–3 pilihan sederhana.
6. Perbarui `ACUAN.md` (log sesi, peta kode, keputusan, masalah diketahui, hasil uji).

### 7. Panduan uji manual Malik di J7 Prime (tuliskan langkahnya dalam bahasa sederhana)
1. Pasang APK 1.0.2 di atas yang lama (jangan uninstall); cek lagu, Queue, crate lama masih ada.
2. Biarkan analisis jalan di Wi-Fi; pilih **20 lagu** yang BPM/key-nya lu tahu dari software DJ, bandingkan dan beri tahu agent: berapa BPM selisih ≤1, berapa key sama persis, berapa bertetangga Camelot. Lagu yang gagal harus punya alasan jelas.
3. Buka link di dropdown beberapa lagu dan cocokkan statusnya dengan kenyataan di browser.
4. Scan: matikan Wi-Fi di tengah scan lalu nyalakan; scan lanjut tanpa duplikat.
5. Inbox: cek daftar akun, `All`, lagu yang sama di dua akun, filter tanggal (`Today`, `7 days`, `30 days`, `Custom range`), digabung `Has link`.
6. Putar lagu yang dulu menampilkan "Preview only": harus berbunyi dari Inbox, Queue, dan Library. Kalau berhenti di sekitar 30 detik dan ada keterangan, itu batas dari SoundCloud.
7. Putar lagu sambil analisis berjalan: musik tidak boleh patah-patah.

### 8. Definition of Done
- [ ] Paket 0: ABI dan hitungan progressive / HLS-only / preview tercatat dengan angka.
- [ ] Paket 1–2: benchmark nyata (lagu Malik + GiantSteps) tercatat di `BENCHMARK_REPORT.md` dan ACUAN; keputusan gerbang (Bagian 3) tercatat; tidak ada nilai karangan; potongan dari tengah untuk progressive dan HLS; waktu per lagu di J7 tercatat dari log.
- [ ] Paket 2B: lagu "Preview only" milik Malik kini diputar dari Inbox, Queue, dan Library; tidak ada galat "Preview only" di pemutar; kasus (a) dan (b) tercatat dengan data nyata.
- [ ] Paket 3–4: link divalidasi jujur, `soundcloud.com` diperlakukan benar, hasil uji tombol download dilaporkan, scan terbukti bisa dilanjutkan.
- [ ] Paket 5: angka performa sebelum/sesudah dari J7.
- [ ] Paket 6: tidak ada password polos, root rapi, ACUAN ringkas dan benar.
- [ ] Paket 7: semua butir "Selesai kalau" Paket 7 terpenuhi.
- [ ] Edit manual Malik tidak tertimpa (tes otomatis + cek manual satu lagu).
- [ ] Semua unit test lulus; `assembleRelease` sukses; APK terpasang di atas versi lama tanpa kehilangan data.
- [ ] Regresi: Inbox, Queue, Library, crate, mini player, Now Playing, Sources masih jalan (cek satu per satu).
- [ ] Tidak ada klaim "terverifikasi di HP" di dokumen sebelum Malik mengonfirmasi.
