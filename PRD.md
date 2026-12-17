# PRD — djlibandro

> **Arsip spesifikasi awal:** Dokumen ini adalah spesifikasi awal proyek (saat target masih Samsung J7 Prime & analisis BPM/Key). Kondisi aktif terkini (Poco X8 Pro, tanpa BPM/Key, path `C:\08_VIBECODE_PROJECT\djlibandro`) merujuk ke `ACUAN.md` dan `00_PUSAT_PANDUAN\KONTEKS-AI.md`.

> Aplikasi Android pribadi untuk memilah ribuan SoundCloud likes menjadi library DJ.
> Pemilik: Malik. Penggunaan pribadi, sideload APK, tidak dipublikasi.
> Folder project: `C:\08_VIBECODE_PROJECT\djlibandro`
> Status dokumen: v1.2 (16 Okt 2026, ditambahkan aturan Zero-Assumption & Workflow 5-Tahap). Bahasa dokumen: Indonesia. Bahasa UI aplikasi: Inggris.

---

## 0. Baca ini dulu (untuk agent Antigravity)

Urutan wajib sebelum menyentuh apa pun:

1. Baca `ACUAN.md` (kalau belum ada, buat dari template di Bagian 14).
2. Baca dan install 5 skill di Bagian 15.
3. Baca PRD ini sampai selesai, terutama Bagian 2 (scope), 4 (aturan kerja), dan 17 (risiko).
4. Kerjakan hanya satu milestone sekali jalan (Bagian 16). Setelah selesai, update `ACUAN.md`.

Kalau ada konflik antara PRD dan permintaan baru dari Malik di chat, permintaan Malik menang. Catat perubahannya di `ACUAN.md`.

---

## 1. Masalah dan tujuan

**Masalah.** Malik adalah DJ yang mencari track di SoundCloud. Likes-nya sudah ribuan dan terus bertambah. Untuk melihat likes, dia harus buka laptop, lalu SoundCloud sering lambat dan loading lagu setengah-setengah. Dia juga lupa mana yang sudah dia ambil dan mana yang belum.

**Tujuan.** Satu aplikasi di HP (Poco X8 Pro, Android 16, 120Hz) yang:

- mengumpulkan likes dari beberapa profil SoundCloud ke satu daftar,
- menunjukkan track mana yang punya link download yang benar-benar hidup,
- melacak proses: belum diambil → sedang diunduh → sudah masuk library,
- mengelompokkan library ke crate/playlist, dengan BPM dan key tiap track,
- memutar track library lewat streaming (tanpa menyimpan audio di HP).

**Ukuran sukses.**

- Malik bisa membuka Inbox di HP dan tahu dalam 1 menit track mana yang punya link download hidup.
- Scan ulang hanya menambah track baru, tidak menggandakan.
- Tidak ada link yang tampil kalau link itu tidak benar-benar ada di data SoundCloud.
- UI terasa halus di Poco X8 Pro 120Hz (janky < 1%, missed vsync 0, p95 <= 11 ms saat scroll daftar ribuan track).

---

## 2. Scope

### 2.1 Termasuk

| Area | Isi |
|---|---|
| Inbox | Scan likes dari beberapa profil/sumber, artwork, status link download, dropdown link, validasi link, tombol play/preview audio via Mini Player |
| Queue | Track yang link-nya sudah ditekan. Status diubah manual: Done → Library, Not done → Inbox. Dropdown link tetap bisa dibuka untuk mencoba mirror alternatif |
| Library | Crate/playlist (satu track boleh banyak crate, nama crate maks 40 karakter), search, sort, filter crate, hapus track (kembali ke Inbox dengan Undo). ~~BPM/Key~~ **[DIHAPUS di FIX 3/10]** |
| Mini player | Di bawah layar (di atas tab bar), streaming dari SoundCloud untuk track Library dan preview track Inbox. Mengetuk membuka ExpandablePlayer layar penuh **[DIGANTI di FIX 4/5]** |
| Add source | Tempel link profil, playlist, atau repost untuk ditambahkan sebagai sumber scan |
| ~~BPM/key~~ | **[DIHAPUS di FIX 3 & FIX 10]**: Fitur analisis BPM/Key dihapus secara permanen sesuai keputusan Malik. Kolom database tetap ada tanpa migrasi (A4) |

### 2.2 TIDAK termasuk (jangan dikerjakan, jangan ditawarkan)

- Sync atau impor dari `scdl-app` desktop. Aplikasi ini berdiri sendiri.
- Download file audio oleh aplikasi. Aplikasi hanya membuka link di browser.
- Mode offline, cache audio, penyimpanan file lagu.
- ~~Layar Now Playing penuh~~ **[DIGANTI di FIX 4/5]**: Menggunakan ExpandablePlayer (mini player -> layar penuh geser transisi kontinu) gaya Apple Music. Lirik, equalizer, antrean putar kompleks tetap TIDAK termasuk.
- Login SoundCloud, akun, notifikasi push.
- ~~Cloud backup~~ **[DIPERJELAS di FIX 10]**: Aplikasi tidak menyediakan fitur backup cloud internal, namun Android Auto Backup bawaan OS (`allowBackup="true"`) dibiarkan aktif sesuai keputusan Malik.
- Deteksi otomatis file yang sudah terunduh. Status Queue murni manual.
- Drag-urut track di crate.
- Bahasa selain Inggris. Tema terang.
- Play Store, update otomatis, analytics, ~~crash reporting pihak ketiga~~ **[DIPERJELAS di FIX 10]**: Digantikan oleh pencatat crash lokal ke `filesDir/crash/last_crash.txt` dengan tombol 'Copy last crash log' di SourcesScreen.
- Filter atau fitur Library selain search, sort, dan filter crate.

Kalau agent merasa sebuah fitur "sebaiknya ada" tapi tidak ada di tabel 2.1, jawabannya tidak. Tanyakan ke Malik dulu.

---

## 3. Keputusan yang sudah dikunci oleh Malik

1. Likes dari beberapa profil bisa di-scan. Sumber lain (profil, playlist, repost) ditambah lewat link yang Malik kirim belakangan.
2. Re-scan hanya menambah track baru. Track yang sudah ada tidak diproses ulang.
3. Link dicari dari: tombol panah download SoundCloud, tombol keranjang/buy, dan deskripsi track. Host apa pun (Google Drive, PumpYourSound, Hypeddit, SoundCloud, lainnya) ikut.
4. Link ditampilkan di dropdown. Menekan link membuka browser.
5. **Link harus benar-benar divalidasi dan tidak boleh ada link karangan.**
6. Audio streaming dari SoundCloud. Tidak ada audio lokal.
7. Mini player memutar track dari Library dan mendukung preview audio cepat langsung dari baris Inbox.
8. Pindah status Queue → Library/Inbox dilakukan manual oleh Malik. Dropdown link tetap dapat diakses di Queue untuk mencoba link mirror alternatif jika link pertama gagal di browser.
9. Satu track boleh masuk banyak crate.
10. ~~BPM dan key boleh diedit manual.~~ **[DIHAPUS di FIX 10]**: Fitur analisis dan pengeditan BPM/Key ditiadakan.
11. Library cukup search, sort, filter. Sediakan opsi 'Delete from Library' (kembali ke Inbox dengan Undo).
12. Target utama J7 Prime (Android 8.1.0, API 27). Kalau ganti HP, aplikasi di-update saat itu.
13. Instalasi lewat APK sideload manual oleh Malik (agent menyiapkan file APK di folder output rilis).
14. UI hanya Inggris, dark mode saja, gaya Apple Music.
15. Tidak ada over-engineering di setiap pekerjaan.
16. Link media sosial artis dari deskripsi tetap diekstrak, namun dikelompokkan terpisah di bagian bawah dropdown sebagai 'Other Links' dan tidak divalidasi ke jaringan.
17. ~~Antrean analisis BPM/Key otomatis masuk saat track berstatus Library...~~ **[DIHAPUS di FIX 3/10]**: Antrean analisis BPM/Key ditiadakan.
18. Track tanpa link di Inbox tidak perlu fitur dismiss/ignore khusus; cukup disaring menggunakan filter 'Has link'.

---

## 4. Aturan kerja agent (wajib, berlaku setiap sesi)

1. **ACUAN dulu.** Baca `ACUAN.md` sebelum kerja. Update setelah kerja (Bagian 14).
2. **Skill dulu.** Gunakan 5 skill di Bagian 15 setiap kali relevan.
3. **Tidak over-engineering.** Kerjakan persis yang diminta. Tidak ada abstraksi "untuk nanti", tidak ada library tambahan tanpa alasan tertulis di ACUAN, tidak ada fitur di luar Bagian 2.1.
4. **Kode bersih.** Satu file satu tanggung jawab, nama jelas, fungsi pendek, tanpa kode mati, tanpa komentar yang cuma mengulang kode, tanpa `TODO` yang tidak tercatat di ACUAN.
5. **Struktur rapi.** Ikuti struktur folder Bagian 6. File baru harus ditaruh di tempat yang sudah ditentukan. Kalau tidak ada tempat yang cocok, tanya Malik.
6. **Jangan mengarang.** Berlaku untuk link, hasil validasi, dan hasil BPM/key. Kalau data tidak ada, tampilkan "tidak ada", bukan tebakan.
7. **Verifikasi versi.** Sebelum mengunci versi library atau Gradle, cek dokumentasi resmi (developer.android.com). PRD ini sengaja tidak menulis nomor versi karena cepat basi.
8. **Uji di HP nyata.** Semua milestone diuji di J7 Prime, bukan hanya emulator. Catat hasilnya di ACUAN.
9. **Satu milestone per sesi.** Jangan loncat.
10. **Dilarang Keras Berasumsi (Zero-Assumption) & Bahasa Non-Teknis.** Agent dilarang keras menebak, mengasumsikan, atau memutuskan sendiri detail teknis, format fallback, alur data, atau layout UI yang belum didefinisikan secara eksplisit di PRD atau ACUAN. Jika menemukan hal ambigu atau kasus batas (edge case), agent **wajib STOP seketika** dan bertanya via modal interaktif (`ask_question`). **PENTING:** Setiap pertanyaan kepada Malik **WAJIB menggunakan bahasa sederhana, analogi sehari-hari, dan tanpa istilah teknis/jargon coding yang rumit** (jelaskan fungsinya dari sudut pandang pemakaian di layar HP Malik, bukan jeroan kodenya). Sediakan 2–3 pilihan jawaban terarah yang mudah dipahami.
11. **Workflow 5-Tahap Wajib (Siklus Pengerjaan Minim Bug):**
    - **Tahap 1 (Pre-Flight Analysis):** Telaah spesifikasi tanpa asumsi; petakan batasan sistem, storage, dan RAM 3 GB J7 Prime.
    - **Tahap 2 (Clarification Gate):** Jika ada 1 hal pun yang belum pasti, STOP dan tanyakan ke Malik via `ask_question`.
    - **Tahap 3 (TDD & Clean Implementation):** Buat Unit Test terlebih dahulu (red test) untuk mengunci ekspektasi logika/data (Room, scraping, parser link, Camelot), baru tulis implementasi bersih sampai test lulus (green test).
    - **Tahap 4 (Self-Review Anti-Slop & Clean Architecture):** Cocokkan dengan panduan anti-slop (tanpa GPU blur, tanpa shadow berlebih, tanpa gradien neon) dan pastikan tidak ada catch-all utils (`utils/`, `common/`).
    - **Tahap 5 (Verification Before Completion):** Wajib membuktikan kelulusan seluruh unit test otomatis + nol compiler error/warning relevan di terminal sebelum melaporkan pekerjaan selesai.
12. **Protokol Debugging Sistematis Perangkat:** Jika ditemukan bug/kendala saat pengujian APK di Samsung Galaxy J7 Prime, cari akar masalah dari logcat tanpa menebak -> buat unit test reproduksi bug -> perbaiki kode secara terisolasi -> dokumentasikan kronologi & solusinya di ACUAN.md.

---

## 5. Tech stack (hasil riset dan alasan)

Prinsip pemilihan: HP target lemah (J7 Prime: RAM 3 GB, Exynos 7870, Android 8.1), audio harus streaming, analisis BPM/key butuh kode native, dan hanya satu pengguna.

| Lapisan | Pilihan | Alasan singkat |
|---|---|---|
| Bahasa | **Kotlin** | Native, paling ringan dan paling stabil untuk player dan analisis audio di HP lama |
| UI | **Jetpack Compose** (minSdk 27) | Mendukung Android 8.1, mudah membuat tampilan custom ala Apple Music. Wajib release build + Baseline Profile supaya halus di J7 |
| Navigasi | Navigation Compose | Cukup untuk 3 tab |
| Arsitektur | MVVM sederhana: ViewModel + StateFlow | Tanpa Hilt/DI framework. Pakai satu `AppContainer` manual. Hilt menambah beban build tanpa manfaat di app sekecil ini |
| Database | **SQLite lewat Room** | Data berbentuk tabel dan relasi (track ↔ crate banyak-ke-banyak). Satu file, lokal, tanpa server. Paging 3 untuk daftar ribuan track |
| Jaringan | OkHttp | Satu klien untuk scan SoundCloud dan validasi link. Kontrol timeout, redirect, dan concurrency |
| Parsing | kotlinx.serialization | Ringan, tanpa refleksi |
| Gambar | Coil | Thumbnail ukuran kecil, disk cache dibatasi (Bagian 13) |
| Player | **Media3 (ExoPlayer) + MediaSession** | Mendukung HLS dan progressive, notifikasi dan kontrol layar kunci, jalan di API 27 |
| BPM/key | **Essentia (C++) lewat JNI**, fork ringan | Lihat Bagian 10 |
| Backend | **Tidak ada server** | Semua jalan di HP. Aplikasi memanggil SoundCloud langsung. Tidak ada biaya, tidak ada yang perlu dijaga |

Ditolak: Flutter dan React Native (lapisan tambahan di HP lemah, jembatan ke kode native audio menambah kerumitan), server terpisah (tidak ada kebutuhan, menambah biaya dan komponen).

---

## 6. Arsitektur dan struktur folder

### 6.1 Struktur folder project

```
djlibandro/
├── ACUAN.md                  # kitab hidup, baca pertama (Bagian 14)
├── PRD.md                    # dokumen ini
├── skills/                   # 5 file skill milik Malik (sudah ada, jangan diubah isinya)
├── .agent/skills/            # hasil install skill untuk Antigravity (Bagian 15)
├── docs/
│   ├── design/               # token desain, daftar ikon, catatan anti-slop
│   └── benchmark/            # hasil uji BPM/key dan performa di J7 Prime
├── native/
│   └── essentia-lite/        # fork Essentia yang dipangkas + skrip build NDK + wrapper JNI
└── app/                      # project Android
    └── src/main/java/<package>/
        ├── ui/
        │   ├── theme/        # warna, tipografi, bentuk, motion
        │   ├── components/   # komponen dipakai ulang (TrackRow, MiniPlayer, LinkDropdown, ...)
        │   ├── inbox/
        │   ├── queue/
        │   ├── library/
        │   └── sources/      # layar tambah/kelola sumber scan
        ├── data/
        │   ├── db/           # Room: entity, DAO, database
        │   ├── soundcloud/   # klien API, resolver link, pencari client_id
        │   ├── links/        # ekstraksi URL dan validasi link
        │   └── repo/         # repository tipis yang menggabungkan db + jaringan
        ├── analysis/         # pemanggil JNI, decode audio, pemetaan key → Camelot
        ├── player/           # service Media3 dan state player
        └── AppContainer.kt
```

Aturan: tidak ada folder `utils/`, `common/`, atau `misc/`. Fungsi kecil ditaruh dekat pemakainya.

### 6.2 Alur data singkat

```
Add Source ──► scan SoundCloud (halaman demi halaman) ──► simpan track baru (state = inbox)
                                                              │
                                   ekstrak URL (arrow, buy, deskripsi) ──► simpan link (unchecked)
                                                              │
                                   validasi link di latar belakang ──► status link diperbarui
Inbox ──(tekan link)──► browser terbuka + track pindah ke Queue
Queue ──(Done)──► Library (analisis BPM/key masuk antrean)
Queue ──(Not done)──► Inbox
Library ──(putar)──► ambil URL stream saat itu juga ──► Media3
```

---

## 7. Fitur per layar

Navigasi: bottom tab bar dengan 3 tab (Inbox, Queue, Library). Mini player duduk tepat di atas tab bar dan hanya muncul kalau ada lagu yang sedang/pernah diputar.

### 7.1 Inbox

- Daftar track yang belum diambil, terbaru di atas. Tiap baris: artwork, judul, artis, label sumber, indikator link, dan **tombol play/preview kecil** untuk mendengarkan cuplikan audio via Mini Player sebelum memutuskan download.
- Indikator link ada empat kondisi: `Checking…`, `N links`, `No link`, dan `Can't verify` (kalau semua link tidak bisa dipastikan).
- Menekan baris membuka **dropdown** berisi semua link track itu:
  - Bagian atas: link download/gate/store (nama host, jenis: `Download button`, `Buy link`, `Description`, status: `Alive`, `Dead`, `Can't verify`, `Checking…`).
  - Bagian bawah: sub-kelompok **Other Links** untuk link media sosial artis (Instagram, Spotify, TikTok, dll) yang tidak divalidasi ke jaringan.
- Menekan sebuah link download: browser terbuka dan track **langsung pindah ke Queue**. Muncul snackbar `Moved to Queue · Undo` selama beberapa detik supaya salah tekan bisa dibatalkan.
- Satu kontrol segmented: `All` / `Has link`. Ini satu-satunya filter Inbox. Track tanpa link tetap ada di database dan disaring dengan filter ini (tanpa perlu tombol dismiss/ignore terpisah).
- Tombol `Scan` menjalankan scan semua sumber aktif. Progres tampil sebagai baris tipis di atas daftar, bukan dialog yang memblokir layar.
- Tarik ke bawah (pull to refresh) = scan juga.
- Keadaan kosong: ajakan menambah sumber pertama.

### 7.2 Queue

- Daftar track yang link-nya sudah ditekan, urut berdasarkan waktu masuk Queue.
- **Akses link mirror:** Baris di Queue tetap menyediakan dropdown link lengkap (sama seperti di Inbox), sehingga jika link yang dibuka di browser rusak/gagal, Malik bisa langsung mencoba link mirror alternatif langsung dari Queue tanpa harus memindahkan track kembali ke Inbox.
- Dua aksi status per track: `Done` (→ Library) dan `Not done` (→ Inbox). Swipe atau dua tombol di baris. Tidak ada aksi otomatis.
- Track yang kembali ke Inbox tetap membawa link-nya dan tidak di-scan ulang.
- Keadaan kosong: satu kalimat penjelasan.

### 7.3 Library

- Daftar track yang sudah `Done`. Tiap baris: artwork, judul, artis, tombol putar. ~~BPM, key (Camelot, dengan musical di sebelahnya)~~ **[DIHAPUS di FIX 3/10]**.
- Search teks (judul, artis) via SQLite `LIKE` per token (huruf besar/kecil diabaikan hanya untuk A–Z; huruf non-Latin/beraksen diabaikan sesuai keputusan Malik).
- Sort: tanggal masuk (`DATE_ADDED`), judul (`TITLE`), artis (`ARTIST`). ~~BPM, key~~ **[DIHAPUS di FIX 3/10]**.
- Filter: crate. Satu pilihan crate aktif atau `All`.
- Crate: buat, ganti nama, hapus. Panjang nama crate dibatasi maksimal 40 karakter (F10-P12c). Satu track boleh di banyak crate. Menambah track ke crate lewat menu baris (`Add to crate`, daftar crate dengan centang).
- ~~Edit BPM dan key manual dari menu baris.~~ **[DIHAPUS di FIX 10]**.
- ~~Status analisis per track: Pending, Analyzing, Done, Unavailable. Tombol Re-analyze di menu baris.~~ **[DIHAPUS di FIX 3/10]**.
- **Hapus track:** Opsi `Delete from Library` di menu baris tiga titik. Jika dipilih, track kembali berstatus Inbox dengan snackbar Undo.
- ~~Kontrol antrean analisis: Sediakan indikator status antrean analisis dengan saklar Pause/Resume dan opsi Only on Wi-Fi...~~ **[DIHAPUS di FIX 3/10]**.

### 7.4 Mini player

- Isi: artwork kecil, judul, artis, tombol play/pause, tombol next, garis progres tipis di tepi atas.
- Mendukung pemutaran track dari Library dan preview track langsung dari baris Inbox.
- Next/previous bergerak di dalam daftar yang sedang aktif (mengikuti batas halaman Paging 3).
- Tetap memutar saat layar mati lewat MediaSession (kontrol di layar kunci dan notifikasi) serta jeda otomatis saat headset kabel dicabut (`BecomingNoisy`).
- ~~Menekan mini player: tidak membuka layar penuh (di luar scope)~~ **[DIGANTI di FIX 4/5]**: Mengetuk mini player membuka ExpandablePlayer layar penuh dengan transisi kontinu.
- Lagu selesai memutar otomatis memanggil callback Next (A7) untuk melanjutkan ke lagu berikutnya di daftar tab terpilih; lagu di akhir daftar berhenti.
- Kalau stream gagal (URL kedaluwarsa, track dihapus, hanya preview): tampilkan pesan singkat di mini player dan **tetap tidak lanjut otomatis** (lanjut hanya jika Malik menekan Next).

### 7.5 Sources (tambah dan kelola sumber)

- Akses dari ikon di header Inbox.
- Tombol `Add source`: tempel link SoundCloud. Aplikasi me-resolve link:
  - **Profil** → pilih satu: `Likes`, `Reposts`, atau `Tracks`.
  - **Playlist/set** → langsung jadi sumber.
  - **Link tidak dikenali** → pesan jelas, tidak ada yang disimpan.
- Daftar sumber: nama, jenis, jumlah track dari sumber itu, waktu scan terakhir, saklar aktif/nonaktif, hapus.
- Menghapus sumber **menghapus track dari sumber tersebut yang masih berstatus Inbox** (beserta link-nya), sedangkan track yang sudah di Queue atau Library tetap aman (A12). Jika ada scan berjalan (semua akun atau akun tersebut), scan langsung dibatalkan bersih tanpa pesan error (P10d).

---

## 8. Akses SoundCloud dan logika scan

Malik sudah menyetujui pendekatan scraping publik (profil yang di-scan semuanya publik). API resmi sulit didapat.

### 8.1 Cara akses

- Aplikasi memanggil endpoint web SoundCloud (`api-v2`) dengan `client_id` yang diambil dari file JavaScript halaman web SoundCloud. `client_id` disimpan di database (`settings`) dan **diambil ulang otomatis** kalau panggilan gagal karena id kedaluwarsa.
- Link profil/playlist/repost di-resolve lewat endpoint resolve untuk mendapatkan id numerik dan jenisnya.
- Header dan perilaku request dibuat sewajarnya (User-Agent normal, kecepatan wajar). Jangan membuat trik penghindaran proteksi bot. Kalau diblokir, aplikasi menampilkan pesan jelas, bukan mencoba melewati.

**Risiko terbuka:** riset menemukan indikasi proteksi anti-bot (DataDome) pada sebagian endpoint. Belum terbukti memblokir panggilan dari HP biasa. Ini **harus diuji di Milestone 0** sebelum ada UI. Lihat Bagian 17.

### 8.2 Scan bertahap dan tidak mengulang

Setiap sumber menyimpan penanda `newest_seen_track_id` dan `last_scan_at`.

1. Ambil halaman dari yang terbaru (ukuran halaman tetap, misal 50).
2. Untuk tiap track di halaman: kalau `soundcloud_track_id` sudah ada di tabel `tracks`, hentikan scan untuk sumber itu (sisanya sudah pernah dilihat). Kalau belum, simpan.
3. Scan pertama sebuah sumber berjalan sampai habis (bisa ribuan track) dan **bisa dilanjutkan** kalau terputus, karena data disimpan per halaman.
4. Track yang sama dari dua sumber hanya disimpan satu kali. Hubungan track↔sumber dicatat di `track_sources`.
5. Track yang sudah di Queue atau Library tidak muncul lagi di Inbox walau ditemukan dari sumber baru.

### 8.3 Data yang disimpan per track

Id SoundCloud, judul, artis, URL artwork, URL halaman track, durasi, waktu like/posting, flag `downloadable`, URL beli (`purchase_url`) beserta judulnya, dan **teks deskripsi hanya diproses untuk mengekstrak URL lalu tidak disimpan utuh** (hemat storage).

---

## 9. Link download: ekstraksi dan validasi

Ini fitur paling sensitif. Aturan utamanya: **setiap link yang tampil harus berasal persis dari data SoundCloud, dan statusnya harus hasil pengecekan nyata.**

### 9.1 Sumber link

| Jenis | Asal | Catatan |
|---|---|---|
| `download_button` | Track berflag `downloadable` (tombol panah) | Dicek lewat endpoint download SoundCloud, bukan ditebak dari flag saja |
| `buy_link` | Field URL beli track (tombol keranjang) | Dipakai apa adanya |
| `description` | URL yang tertulis di deskripsi | Diekstrak dengan pola URL |

### 9.2 Aturan ekstraksi

- Hanya URL `http(s)` yang benar-benar tertulis di teks. Tidak boleh merakit, melengkapi, atau menebak URL dari teks seperti "link di bio" atau "cek Hypeddit".
- Buang tanda baca di ujung (`) . , ; !`) yang bukan bagian URL.
- Hapus duplikat per track (URL sama persis setelah normalisasi).
- Semua host ikut (sesuai permintaan Malik). Urutan tampil: `download_button`, `buy_link`, host download yang dikenal (Google Drive, PumpYourSound, Hypeddit, SoundCloud, Dropbox, MEGA, dan sejenisnya), lalu sisanya.
- Daftar host dikenal hanya dipakai untuk **label dan urutan**, bukan untuk membuang link.
- **Pemisahan Kategori Link:** URL yang mengarah ke platform media sosial artis (Instagram, Twitter/X, Facebook, TikTok, Spotify artist/track, YouTube channel) ditandai dengan `category = 'social'`. Link kategori sosial ini **tidak divalidasi ke jaringan** (hemat baterai & bandwidth J7 Prime, tidak melakukan HEAD/GET request) dan dikelompokkan di bawah dropdown sebagai 'Other Links'. Semua link unduhan/penyimpanan/gate/store ditandai `category = 'download'` dan divalidasi normal.

### 9.3 Aturan validasi

- Request `HEAD`; kalau server menolak `HEAD` (405 atau sejenisnya), ulangi dengan `GET` yang dibatasi ukurannya dan dibatalkan setelah header diterima.
- Ikuti redirect maksimal 5 lompatan. Simpan `final_url` dan kode HTTP akhir.
- Timeout jelas (koneksi dan baca). Tidak ada retry tak terbatas.
- Hasil diklasifikasikan jujur:

| Status | Arti | Tampil |
|---|---|---|
| `alive` | Respons akhir 2xx | `Alive` |
| `dead` | 404/410, domain tidak ada, atau halaman jelas "tidak ditemukan" | `Dead` (redup, tercoret) |
| `blocked` | 401/403/429, halaman tantangan bot, atau butuh login | `Can't verify` |
| `error` | Timeout atau gangguan jaringan | `Can't verify` |
| `unchecked` | Belum dicek | `Checking…` |

- `Can't verify` **tidak disembunyikan** dan tidak dianggap hidup. Link tetap bisa dibuka Malik, hanya dilabeli apa adanya.
- Untuk host yang punya halaman "tidak ditemukan" dengan kode 200 (misalnya penyimpanan file), boleh ada aturan kecil per host yang membaca judul halaman. Tambahkan hanya setelah terbukti perlu di uji nyata, dan catat di ACUAN.
- Hasil disimpan dengan `checked_at`. Link dicek ulang saat dropdown dibuka kalau hasilnya lebih tua dari batas yang ditentukan (misal 7 hari) atau berstatus `error`.

### 9.4 Throttling (ribuan track, HP lemah)

- Antrean validasi berjalan di latar belakang dengan concurrency kecil (mulai dari 3, ukur di J7 Prime).
- Jeda kecil per host supaya tidak membanjiri satu server.
- Prioritas: track yang sedang terlihat di layar dulu, sisanya menyusul.
- Validasi berhenti saat aplikasi tidak aktif lama. Tidak ada service latar belakang permanen untuk ini.

---

## 10. BPM dan key

> [!NOTE]
> **[DIHAPUS di FIX 3 & FIX 10]**: Seluruh modul Essentia C++, JNI, dan antrean analisis dihapus dari aplikasi untuk memastikan stabilitas dan performa ringan pada Samsung Galaxy J7 Prime. Kolom database tetap dipertahankan untuk kompatibilitas skema tanpa migrasi (A4). Catatan di bawah ini dipertahankan sebagai arsip sejarah desain.

### 10.1 Pilihan teknologi

**Essentia** (MTG, Universitat Pompeu Fabra), pustaka C++ untuk analisis audio. Dipilih karena:

- Punya `RhythmExtractor2013` (metode `multifeature`) untuk BPM.
- Punya `KeyExtractor` dengan profil key yang dilatih untuk musik elektronik (profil `edma`), cocok untuk musik DJ.
- Punya jalur cross-compile Android.

Catatan lisensi: Essentia berlisensi AGPL. Untuk pemakaian pribadi tanpa distribusi, ini aman. **Kalau aplikasi ini kelak dibagikan ke orang lain, kode sumber wajib dibuka.** Catat di ACUAN.

Rencana B kalau Essentia terlalu berat atau gagal dibuild untuk HP: `libkeyfinder` untuk key (lisensi GPL, jadi catatan lisensi serupa) dan algoritma BPM sederhana berbasis onset dibuat sendiri. Rencana B hanya dijalankan kalau Milestone 0 gagal untuk Essentia, dan keputusan dicatat di ACUAN.

### 10.2 "Modifikasi agar lebih baik di HP" artinya apa (dan batasnya)

Dikerjakan di `native/essentia-lite/`:

1. Fork Essentia, buang semua algoritma yang tidak dipakai. Hanya yang dibutuhkan BPM dan key yang ikut dibuild. Tujuan: ukuran APK dan memori kecil.
2. Build untuk ABI yang **benar-benar dipakai HP** (cek dulu ABI J7 Prime di perangkat: `armeabi-v7a` dan/atau `arm64-v8a`). Jangan berasumsi 64-bit.
3. Pembungkus JNI tipis: input sampel PCM mono, output `{bpm, bpmConfidence, key, scale, keyStrength}`.
4. Koreksi kesalahan oktaf BPM (setengah/dua kali tempo): lipat hasil ke rentang yang bisa diatur (awal: 70–175 BPM), karena kesalahan ini penyebab utama BPM salah di musik dance.
5. Parameter yang diukur lalu ditetapkan lewat benchmark, bukan ditebak: panjang potongan audio yang dianalisis (kandidat 60/90/120 detik), posisi potongan (hindari intro dan outro), dan profil key.

**Jangan menjanjikan angka akurasi sebelum diukur.** Kata "lebih akurat" dibuktikan lewat benchmark di 10.4.

### 10.3 Alur analisis dari audio streaming

Audio tidak disimpan permanen. Alur:

1. Ambil URL stream track saat itu (URL kedaluwarsa cepat, jangan disimpan).
2. Unduh potongan yang dibutuhkan ke file sementara di cache aplikasi.
3. Decode dengan `MediaExtractor` + `MediaCodec` ke PCM mono.
4. Resample ke laju sampel yang dibutuhkan Essentia, lalu kirim ke JNI.
5. Simpan hasil ke database. Hapus file sementara **segera**, termasuk saat gagal.
6. Analisis berjalan **satu track sekali** (RAM 3 GB). Antrean otomatis masuk saat track `Done` ke Library, namun dilengkapi kontrol UI `Pause/Resume` serta opsi pengaturan `Only on Wi-Fi` (tidak mengunduh audio analisis jika memakai jaringan seluler). Berjalan selagi aplikasi terbuka, dengan notifikasi foreground service selama berjalan supaya tidak dibunuh sistem Samsung.

Kasus khusus yang harus ditangani jujur:

- Track yang hanya bisa di-stream sebagai **potongan preview** (track terbatas): status `Unavailable`, bukan hasil dari 30 detik yang menyesatkan.
- Track yang hanya punya stream HLS: potongan diambil dari segmen yang relevan, atau `Unavailable` kalau tidak praktis. Putuskan di Milestone 0.
- Kegagalan jaringan: status `Pending` lagi, bisa dicoba ulang. Tidak ada retry tanpa batas.

### 10.4 Benchmark dan penerimaan

- Siapkan data uji: sebagian dari dataset publik **GiantSteps** (key musik elektronik) dan 30–50 track milik Malik yang BPM/key-nya sudah dia ketahui dari software DJ-nya.
- Ukur: akurasi BPM (±1 BPM, dan termasuk kesalahan oktaf), akurasi key (tepat, dan "bertetangga di roda Camelot" dihitung terpisah), serta **waktu analisis per track di J7 Prime**.
- Target awal (dicek dan disesuaikan setelah benchmark pertama, bukan janji): BPM ±1 benar pada sebagian besar track uji; key tepat pada mayoritas. Hasil asli dicatat di `docs/benchmark/` dan ringkasannya di ACUAN.
- Jangan ubah parameter lalu mengklaim "lebih akurat" tanpa menjalankan benchmark ulang.

### 10.5 Format tampil key

Tampil Camelot dan musical, misalnya `8A · A min`. Tabel pemetaan ada di Lampiran A.

---

## 11. Skema database (Room / SQLite)

```sql
-- Sumber scan
CREATE TABLE sources (
  id              INTEGER PRIMARY KEY AUTOINCREMENT,
  sc_id           INTEGER NOT NULL,           -- id numerik SoundCloud (user atau playlist)
  kind            TEXT NOT NULL,              -- likes | reposts | tracks | playlist
  title           TEXT NOT NULL,              -- nama tampil
  url             TEXT NOT NULL,
  active          INTEGER NOT NULL DEFAULT 1,
  newest_seen_sc_track_id INTEGER,            -- penanda scan inkremental
  last_scan_at    INTEGER,
  UNIQUE (sc_id, kind)
);

-- Track (satu baris per track SoundCloud)
CREATE TABLE tracks (
  id              INTEGER PRIMARY KEY AUTOINCREMENT,
  sc_track_id     INTEGER NOT NULL UNIQUE,
  title           TEXT NOT NULL,
  artist          TEXT NOT NULL,
  artwork_url     TEXT,
  permalink_url   TEXT NOT NULL,
  duration_ms     INTEGER NOT NULL,
  state           TEXT NOT NULL DEFAULT 'inbox',   -- inbox | queue | library
  added_at        INTEGER NOT NULL,                -- waktu masuk Inbox
  state_changed_at INTEGER NOT NULL,
  bpm             REAL,
  bpm_manual      INTEGER NOT NULL DEFAULT 0,
  key_camelot     TEXT,                            -- contoh: 8A
  key_musical     TEXT,                            -- contoh: A min
  key_manual      INTEGER NOT NULL DEFAULT 0,
  analysis_status TEXT NOT NULL DEFAULT 'pending'  -- pending | analyzing | done | unavailable
);
CREATE INDEX idx_tracks_state ON tracks (state, state_changed_at DESC);

-- Track berasal dari sumber mana saja
CREATE TABLE track_sources (
  track_id  INTEGER NOT NULL REFERENCES tracks(id) ON DELETE CASCADE,
  source_id INTEGER NOT NULL REFERENCES sources(id) ON DELETE CASCADE,
  PRIMARY KEY (track_id, source_id)
);

-- Link download hasil ekstraksi
CREATE TABLE links (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  track_id    INTEGER NOT NULL REFERENCES tracks(id) ON DELETE CASCADE,
  url         TEXT NOT NULL,
  kind        TEXT NOT NULL,           -- download_button | buy_link | description
  category    TEXT NOT NULL DEFAULT 'download', -- download | social
  host        TEXT NOT NULL,
  status      TEXT NOT NULL DEFAULT 'unchecked', -- unchecked | alive | dead | blocked | error
  http_code   INTEGER,
  final_url   TEXT,
  checked_at  INTEGER,
  UNIQUE (track_id, url)
);

-- Crate / playlist buatan Malik
CREATE TABLE crates (
  id         INTEGER PRIMARY KEY AUTOINCREMENT,
  name       TEXT NOT NULL UNIQUE,
  created_at INTEGER NOT NULL
);

CREATE TABLE crate_tracks (
  crate_id INTEGER NOT NULL REFERENCES crates(id) ON DELETE CASCADE,
  track_id INTEGER NOT NULL REFERENCES tracks(id) ON DELETE CASCADE,
  added_at INTEGER NOT NULL,
  PRIMARY KEY (crate_id, track_id)
);

-- Nilai kecil (client_id SoundCloud, dll.)
CREATE TABLE settings (
  key   TEXT PRIMARY KEY,
  value TEXT NOT NULL
);
```

Perkiraan ukuran: sekitar 1–2 KB per track termasuk link. 10.000 track kira-kira puluhan MB paling besar. Artwork **tidak** disimpan di database (hanya URL), dicache terpisah dan dibatasi.

---

## 12. UI/UX

### 12.1 Dasar dari referensi

`apple-music_design.md` yang diunggah Malik hanya menangkap **halaman marketing** apple.com/apple-music. Dokumen itu sendiri menyebut bahwa player, library, dan search di aplikasi tidak tercakup, dan palet dasarnya terang. Jadi:

- **Diambil langsung dari file desain:** Music Red `#fa243c` sebagai aksen, hitam dan abu gelap (`#000000`, `#1d1d1f`) sebagai permukaan, teks terang `#f5f5f7`, skala radius 10 / 18 / 30 / pil 980px, tidak ada drop shadow, kedalaman dari tingkat permukaan, tombol aksi berbentuk pil, aturan tipografi bobot 600 untuk judul.
- **Diturunkan sendiri untuk app dark mode:** pola tab bar bawah, mini player, daftar track, keadaan kosong, dan nilai permukaan antara hitam dan abu. Pola ini mengikuti kebiasaan aplikasi musik mobile ala Apple Music, bukan salinan piksel-per-piksel.
- **Satu warna aksi.** File desain memakai biru untuk klik di halaman terang. Di app dark ini aksen tunggal adalah Music Red, sesuai kebiasaan aplikasi musiknya. Jangan menambah warna aksi kedua.

### 12.2 Token desain (titik awal, boleh disetel di Milestone 1 lalu dikunci di ACUAN)

| Token | Nilai |
|---|---|
| `bg` | `#000000` |
| `surface` | `#1d1d1f` |
| `surface-raised` | sedikit lebih terang dari `surface` (tentukan lewat uji di layar HP) |
| `hairline` | putih dengan opasitas rendah |
| `text-primary` | `#f5f5f7` |
| `text-secondary` | `#86868b` (cek kontras terhadap `bg`, minimal terbaca jelas di layar HP) |
| `accent` | `#fa243c` |
| `radius-sm / md / lg / pill` | 10 / 18 / 30 / 980 |
| Spasi | skala kelipatan 4dp |
| Shadow | **tidak ada** |

Warna status link: **jangan pakai merah** (bentrok dengan aksen). `Alive` = titik hijau lembut + teks, `Dead` = abu redup + tercoret + ikon, `Can't verify` = abu + ikon tanda tanya. Status tidak boleh dibedakan hanya dengan warna: selalu ada teks atau ikon.

Tipografi: SF Pro adalah font berlisensi Apple dan tidak boleh dibundel di Android. Pakai **Inter** (lisensi OFL), hanya bobot yang dipakai (reguler dan semibold), dengan sedikit rapatkan spasi huruf di ukuran besar seperti saran file desain. Skala ukuran dibatasi (kira-kira 5 tingkat) dan dikunci di token.

Bentuk: artwork kecil di baris daftar memakai radius `sm`, artwork besar memakai `md`. Tombol aksi utama berbentuk pil. Tekan tombol: skala mengecil sedikit (file desain menyebut perilaku skala saat ditekan), tanpa efek ripple Material bawaan yang menonjol.

### 12.3 Anti AI-slop (wajib, hasil riset)

Riset dilakukan terhadap panduan desain anti-AI-slop (pola UI yang terlalu sering muncul dari generator AI). Hasilnya diterjemahkan jadi aturan konkret untuk app ini. Skill `no-ai-slop-plugin` milik Malik tetap menjadi acuan utama, aturan di bawah adalah penegasan khusus mobile.

**Dilarang:**

- Gradien ungu/biru generik, aksen neon, glow di mana-mana.
- Glassmorphism atau blur sebagai hiasan (juga mahal untuk GPU J7 Prime).
- Emoji sebagai ikon. Ikon harus dari **satu keluarga ikon** yang konsisten (garis outline, ketebalan sama), dikunci di `docs/design/`.
- Kartu bergaya "dashboard template": kotak bertumpuk dengan bayangan dan ikon bulat berwarna di tiap kartu.
- Tampilan Material 3 bawaan yang tidak diubah (FAB bulat ungu, chip default, app bar default).
- Teks pemasaran kosong: "Unlock the power of…", "Seamlessly…", "Your ultimate…". Teks UI singkat, spesifik, dan fungsional (`No download link`, bukan `Oops, nothing here yet!`).
- Spinner untuk semua hal. Pakai skeleton untuk daftar, progres tipis untuk scan.
- Animasi dekoratif yang tidak membantu. Animasi hanya untuk transisi status (pindah ke Queue, buka dropdown, mini player naik) dengan durasi pendek dan hanya mengubah `transform` dan `alpha`.
- Keadaan kosong berisi ilustrasi generik. Cukup satu kalimat dan satu aksi.
- Margin dan padding acak. Semua spasi dari skala 4dp.
- Terlalu banyak bobot dan ukuran huruf berbeda di satu layar.

**Diwajibkan:**

- Warna datang dari artwork track yang nyata (artwork adalah satu-satunya "dekorasi" di layar), aksen merah dipakai hemat: tab aktif, tombol play, penanda manual-edit.
- Hirarki jelas: satu hal paling penting per layar.
- Target sentuh minimal 48dp.
- Baris daftar ringkas dan terbaca cepat: ribuan track harus nyaman dipindai.
- Review anti-slop sebelum setiap milestone UI dinyatakan selesai: agent mencocokkan layar dengan daftar di atas dan mencatat hasilnya di ACUAN.

### 12.4 UX (halus dan intuitif untuk orang awam)

- Tiga tab, satu tujuan masing-masing. Tidak ada menu tersembunyi untuk fungsi utama.
- Aksi utama selalu terlihat. Aksi sekunder lewat menu baris (tiga titik) atau swipe, dengan label teks.
- Setiap pemindahan status punya **Undo**.
- Tidak ada dialog konfirmasi untuk aksi yang bisa di-undo. Dialog hanya untuk penghapusan crate atau sumber.
- Pesan galat dalam bahasa biasa dengan langkah berikutnya (`Couldn't reach SoundCloud. Check your connection and try again.`).
- Scroll harus tetap lancar saat scan dan validasi jalan di latar belakang (lihat Bagian 13).

---

## 13. Performa dan penghematan storage (J7 Prime)

- **Build release** untuk uji performa (debug build di J7 Prime akan terasa lambat dan menyesatkan). Aktifkan R8 dan Baseline Profile.
- Daftar besar memakai `LazyColumn` dengan `key` stabil dan Paging 3 dari Room (**diterapkan di FIX 10 / F10-P11** pada Inbox, Queue, dan Library). Jangan memuat ribuan baris sekaligus.
- Thumbnail artwork diminta dalam ukuran kecil (sesuai ukuran tampilan), bukan resolusi penuh.
- Disk cache gambar dibatasi ukurannya (misal puluhan MB, diputuskan saat uji) supaya storage HP tidak terkuras.
- Tidak ada blur, bayangan, atau efek real-time di daftar.
- Satu pekerjaan berat sekali jalan: validasi link concurrency kecil (dan analisis audio ~~[DIHAPUS di FIX 3/10]~~ tidak lagi membebani CPU), tidak membuat scroll patah-patah.
- Audio streaming dibuffer sewajarnya oleh Media3. Tidak ada cache audio.
- File sementara analisis dihapus segera (Bagian 10.3).
- Ukuran APK dijaga: hanya ABI yang dipakai, algoritma Essentia dipangkas, font hanya bobot yang dipakai.
- Ukur dan catat di ACUAN: waktu buka aplikasi, kelancaran scroll di Inbox ribuan track, memori saat analisis, waktu analisis per track.

---

## 14. ACUAN.md (kitab hidup)

`ACUAN.md` ada di root project. Ini sumber kebenaran tunggal tentang aplikasi. **Dibaca pertama sebelum kerja apa pun, diperbarui setiap selesai kerja.** Bahasa: Indonesia.

### 14.1 Aturan

- Sebelum mengubah kode: baca seluruh ACUAN.
- Setelah mengubah kode: update ACUAN pada sesi yang sama. Pekerjaan tanpa update ACUAN dianggap belum selesai.
- Isi harus lengkap, rinci, dan benar sesuai kondisi kode saat ini. Bagian yang sudah tidak berlaku diganti, bukan ditumpuk.
- Log sesi bersifat tambah-saja (append-only), tidak dihapus.

### 14.2 Template

```markdown
# ACUAN — djlibandro

## 1. Ringkasan
Apa aplikasinya, untuk siapa, target perangkat. Status saat ini (milestone aktif).

## 2. Stack
Bahasa, framework, library, dan versi yang DIPAKAI sekarang. Alasan tiap pilihan non-obvious.

## 3. Cara kerja
Alur data dari scan sampai Library, alur status track, alur link, alur analisis, alur player.

## 4. Peta kode
Tabel: fitur / fungsi penting → file dan lokasinya. Selalu sinkron dengan struktur folder asli.

## 5. Database
Skema aktual, riwayat migrasi.

## 6. Desain
Token aktual yang sudah dikunci, keluarga ikon, hasil review anti-slop terakhir.

## 7. Sedang dikerjakan
Daftar pekerjaan berjalan dan statusnya.

## 8. Belum dikerjakan
Daftar rinci sisa pekerjaan (dari PRD milestone dan temuan baru).

## 9. Keputusan dan alasan
Keputusan penting, tanggal, alasan. Termasuk lisensi (Essentia AGPL) dan rencana B.

## 10. Masalah diketahui
Bug, batasan, risiko yang muncul (SoundCloud berubah, anti-bot, dll.).

## 11. Hasil uji dan benchmark
Hasil di J7 Prime: performa, BPM/key, validasi link. Tanggal dan kondisi uji.

## 12. Skill
Lokasi 5 skill, status instalasi, catatan adaptasi untuk Android.

## 13. Log sesi (append-only)
### Sesi <nomor> — <tanggal>
- Dikerjakan: …
- File yang berubah: …
- Perubahan perilaku aplikasi: …
- Keputusan: …
- Belum selesai / lanjut ke sesi berikutnya: …
```

---

## 15. Aturan skill untuk agent Antigravity

Malik sudah menaruh 5 file skill di folder project:

| # | Skill |
|---|---|
| 1 | `caveman` |
| 2 | `ponytail` |
| 3 | `ui-ux-pro-max` |
| 4 | `no-ai-slop-plugin-1.0.6` |
| 5 | `superpowers-7.0.0` |

**Aturan:**

1. Pada sesi pertama, cari kelima skill di folder project. Lokasi pastinya belum tercatat di PRD: agent mencari berdasarkan nama, lalu **mencatat path asli di ACUAN (Bagian 12)**. Kalau ada yang tidak ditemukan, berhenti dan tanya Malik.
2. **Baca isi** tiap skill sebelum memakainya. Jangan menebak isinya dari nama.
3. **Install** ke lokasi skill workspace Antigravity (`.agent/skills/<nama-skill>/`). Cek dokumentasi Antigravity terbaru untuk konvensi folder dan format yang berlaku sebelum memindahkan file, karena ini bisa berubah.
4. **Jangan mengubah file asli** di `skills/`. Buat lapisan adaptasi di samping hasil instalasi, misalnya `ANDROID-ADAPTATION.md` per skill, yang menjelaskan bagaimana skill itu diterapkan pada aplikasi mobile Android (Kotlin + Compose, layar 360dp, J7 Prime, dark only). Bagian dari skill yang khusus web (CSS, React, browser) diterjemahkan ke padanan Compose atau dicatat sebagai tidak berlaku.
5. **Pakai skill setiap kali relevan**, tanpa menunggu diminta. Contoh umum: `ui-ux-pro-max` dan `no-ai-slop` untuk semua pekerjaan UI; `superpowers` untuk perencanaan, debugging, dan verifikasi; `caveman` dan `ponytail` sesuai isinya setelah dibaca.
6. Ringkasan adaptasi tiap skill dicatat di ACUAN Bagian 12.
7. Skill tidak boleh melanggar PRD ini. Kalau skill menyarankan sesuatu di luar scope (Bagian 2), aturan "tidak over-engineering" menang.

---

## 16. Milestone dan kriteria selesai

Kerjakan berurutan. Setiap milestone selesai hanya jika kriteria terpenuhi **di J7 Prime** dan ACUAN diperbarui.

### M0 — Uji kelayakan (tanpa UI)

Tujuan: membuktikan hal-hal berisiko sebelum membangun apa pun.

- Dari HP (bukan hanya laptop): `client_id` bisa didapat, endpoint resolve dan likes mengembalikan data, dan halaman bisa diambil berurutan tanpa diblokir.
- URL stream satu track bisa didapat dan diputar (progressive dan HLS), dan track terbatas (preview) bisa dideteksi.
- Cek ABI J7 Prime dan versi Android sebenarnya.
- Essentia berhasil dibuild untuk ABI HP dan jalan di J7 Prime: satu track dianalisis, waktu dan memori tercatat.
- Gerbang keputusan: kalau akses SoundCloud diblokir, atau Essentia tidak layak, berhenti dan laporkan ke Malik dengan opsi. Jangan lanjut M1.

### M1 — Kerangka dan sistem desain

- Project Android terbuat sesuai struktur Bagian 6, build release berjalan di J7 Prime.
- Tema dark, token, font, ikon, tab bar tiga tab (layar kosong), `AppContainer`, Room dengan skema Bagian 11.
- Review anti-slop pertama lolos.

### M2 — Sumber dan Inbox

- Add source (profil/playlist), scan bertahap dan dapat dilanjutkan, tanpa duplikat, re-scan hanya menambah.
- Daftar Inbox dengan ribuan track tetap lancar. Ekstraksi link dan validasi berjalan sesuai Bagian 9 (link sosial masuk 'Other Links' tanpa validasi jaringan).
- Dropdown link, buka browser, pindah ke Queue dengan Undo.
- Tombol play/preview audio di baris Inbox langsung memutar cuplikan ke Mini Player.

### M3 — Queue dan Library

- Done/Not done manual. Dropdown link mirror tetap bisa dibuka langsung dari Queue untuk mencoba link alternatif jika link pertama bermasalah.
- Library dengan crate (banyak-ke-banyak), search, sort, filter crate, edit BPM/key manual.
- Opsi `Delete from Library` di menu baris (mengembalikan status ke Inbox dengan Undo).

### M4 — Player

- Mini player streaming Library dan preview track dari Inbox, next/previous, jalan saat layar mati, penanganan galat stream.

### M5 — Analisis BPM/key

- Antrean analisis satu-per-satu, saklar `Pause/Resume` antrean dan opsi pengaturan `Only on Wi-Fi`.
- Status per track, penanganan track preview-only, tidak menimpa edit manual.
- Benchmark Bagian 10.4 dijalankan dan dicatat.

### M6 — Pemolesan dan APK

- Uji performa menyeluruh di J7 Prime, perbaikan bug.
- Kompilasi APK rilis yang ditempatkan di folder output khusus (`app/build/outputs/apk/release/`) siap dicopy/transfer untuk sideload manual oleh Malik.
- Dokumentasi cara sideload di ACUAN.

---

## 17. Risiko

| Risiko | Dampak | Penanganan |
|---|---|---|
| SoundCloud mengubah web/`api-v2` atau `client_id` | Scan berhenti | Pengambilan `client_id` otomatis, pesan galat jelas, perbaikan dicatat di ACUAN. Ini risiko permanen dari pendekatan scraping |
| Proteksi anti-bot memblokir panggilan | Scan tidak bisa jalan sama sekali | Diuji di M0. Tidak ada trik penghindaran proteksi |
| Ketentuan layanan SoundCloud | Scraping dan analisis dari stream berada di area abu-abu | Pemakaian pribadi saja, tidak didistribusikan. Risiko diketahui dan diterima Malik |
| Track hanya preview atau stream HLS rumit | BPM/key tidak bisa dihitung untuk sebagian track | Status `Unavailable` yang jujur, edit manual tetap tersedia |
| Link host tertentu selalu memblokir pengecekan | Banyak link berlabel `Can't verify` | Tetap ditampilkan jujur. Aturan per host ditambah hanya jika terbukti perlu |
| J7 Prime lemah | UI patah, analisis lama | Build release, Paging, concurrency kecil, ukur dan catat |
| ABI HP ternyata 32-bit | Build native perlu disesuaikan | Dicek di M0 |
| Essentia AGPL | Kewajiban buka kode jika dibagikan | Dicatat. Pemakaian pribadi aman |
| Samsung mematikan proses latar belakang | Analisis atau player terhenti | Foreground service saat analisis berjalan, MediaSession untuk player |
| Pendekatan "tidak mengarang link" terlanggar oleh bug | Merusak kepercayaan Malik | Tes otomatis kecil untuk ekstraksi URL: input teks → output URL persis, tanpa tambahan |

---

## 18. Keputusan Terkunci dan Hal yang Perlu Dipastikan (Prinsip Zero-Assumption)

Semua asumsi awal telah divalidasi dan dikunci bersama Malik melalui wawancara terarah:
1. Menekan link download di dropdown memindahkan track ke Queue, dengan snackbar Undo.
2. Segmented `All` / `Has link` di Inbox menjadi filter utama; track tanpa link tetap tersimpan dan disaring melalui filter ini.
3. ~~Mini player tidak membuka layar penuh (di luar scope)~~ **[DIGANTI di FIX 4/5]**: Menggunakan ExpandablePlayer (mini player -> layar penuh geser transisi kontinu) gaya Apple Music.
4. Di Queue, dropdown link tetap disediakan untuk mencoba mirror alternatif jika link utama bermasalah di browser.
5. Link media sosial artis dari deskripsi dikelompokkan ke 'Other Links' tanpa validasi jaringan.
6. ~~Analisis BPM/key berjalan otomatis untuk track Library...~~ **[DIHAPUS di FIX 3/10]**: Fitur analisis BPM/Key ditiadakan demi performa ringan di Samsung J7 Prime.
7. Opsi 'Delete from Library' disediakan untuk mengembalikan track ke status Inbox dengan Undo.
8. Pengujian APK dilakukan via sideload manual oleh Malik.

### Tabel Amandemen Keputusan Malik

| Tanggal | Sesi / Versi | Keputusan | Dampak Perubahan |
|---|---|---|---|
| 17 Okt 2026 | FIX 4 & FIX 5 (1.0.4 - 1.0.6) | UI/UX Apple Music & Sim-Radio, ExpandablePlayer kontainer tunggal | Mini player membuka layar penuh dengan gestur tarik turun, latar gradien dinamis CPU |
| 18 Okt 2026 | FIX 3 & FIX 5 | Penghapusan modul Essentia C++ audio analysis | Beban CPU/baterai J7 berkurang drastis, kolom DB tetap kompatibel tanpa migrasi |
| 21 Okt 2026 | FIX 10 (1.2.0 build 15) | Paging 3 untuk daftar besar | Room PagingSource + LazyPagingItems pada Inbox, Queue, Library |
| 21 Okt 2026 | FIX 10 (1.2.0 build 15) | Scan atomik & retry gangguan sementara | Scan dibungkus transaksi Room, retry 2x untuk error jaringan sementara, 429/503 menghentikan scan bersih |
| 21 Okt 2026 | FIX 10 (1.2.0 build 15) | Pemutar rapi: auto-lanjut & BecomingNoisy | Lagu selesai lanjut otomatis ke lagu berikutnya di tab terpilih; cabut headset kabel menjeda audio; kode diagnosa pemutar dibuang |
| 21 Okt 2026 | FIX 10 (1.2.0 build 15) | Hapus sumber bersihkan Inbox | Lagu Inbox yang hanya berasal dari sumber terhapus ikut dibersihkan (Queue/Library aman); scan aktif dibatalkan |
| 21 Okt 2026 | FIX 10 (1.2.0 build 15) | Batas panjang nama crate 40 karakter | Input nama crate di Create dan Rename dipotong maksimal 40 karakter tanpa membelah surrogate emoji |
| 21 Okt 2026 | FIX 10 (1.2.0 build 15) | Pencatat crash lokal | Handler crash mencatat stack trace ke `filesDir/crash/last_crash.txt`, disalin via tombol di Sources |
| 21 Okt 2026 | FIX 10 (1.2.0 build 15) | Ekspor skema Room | `exportSchema = true` menghasilkan berkas skema `app/schemas/.../3.json` |
| 21 Okt 2026 | FIX 10 (1.2.0 build 15) | Android Auto Backup tetap aktif | `android:allowBackup="true"` dibiarkan aktif tanpa aturan khusus |
| 21 Okt 2026 | FIX 10 (1.2.0 build 15) | Aksesibilitas TalkBack | Menambahkan `Role.Button` dan `Role.Tab` pada seluruh elemen interaktif yang bisa diketuk |

Hal yang harus diverifikasi berkala ke dokumentasi resmi / perangkat (tanpa asumsi):
- Versi stabil terbaru library AndroidX / Media3 / Compose yang mendukung API 27.
- Logcat dan performa aktual di Samsung J7 Prime saat menjalankan build rilis.

---

## Lampiran A — Pemetaan key ke Camelot

| Mayor | Camelot | Minor | Camelot |
|---|---|---|---|
| B | 1B | G♯/A♭ m | 1A |
| F♯/G♭ | 2B | D♯/E♭ m | 2A |
| D♭/C♯ | 3B | A♯/B♭ m | 3A |
| A♭/G♯ | 4B | F m | 4A |
| E♭/D♯ | 5B | C m | 5A |
| B♭/A♯ | 6B | G m | 6A |
| F | 7B | D m | 7A |
| C | 8B | A m | 8A |
| G | 9B | E m | 9A |
| D | 10B | B m | 10A |
| A | 11B | F♯/G♭ m | 11A |
| E | 12B | D♭/C♯ m | 12A |
