# Dokumen Arsitektur Teknis (ARSITEKTUR.md)

Arsitektur sistem perangkat lunak untuk aplikasi kurasi DJ mobile (**djlibandro**) dan aplikasi desktop (**DJ Crate**).

---

## 1. Arsitektur Berlapis Android (djlibandro)

Aplikasi Android mengikuti arsitektur berlapis modern (*Clean Layered Architecture*) yang direkomendasikan Google untuk Android:

```mermaid
graph TD
    UI["Lapisan UI (Jetpack Compose)\nScreens, Components, State Holders, Navigation"]
    VM["Lapisan Presentasi (ViewModel)\nStateFlow, UI State, Event Handling"]
    DOMAIN["Lapisan Aturan Bisnis (Domain/Rules)\nMyTagRules, CrateExporter, LinkValidator"]
    DATA["Lapisan Data (Repository & Sources)\nDjRepository, Room Database, SoundCloud Scanner"]
    MEDIA["Subsistem Media & Audio\nMedia3 ExoPlayer, PlaybackService, AudioFocus"]

    UI --> VM
    VM --> DOMAIN
    VM --> DATA
    VM --> MEDIA
    DATA --> DOMAIN
```

### 1.1 Model State Jetpack Compose
- **Prinsip Imutabilitas:** Seluruh state UI diekspos sebagai immutable data class melalui `StateFlow` dari ViewModel.
- **Snapshot State Observation:** State interaktif lokal yang berada di dalam komponen composable (seperti lembar modal bottom sheet) dikelola menggunakan `rememberSaveable` dengan saver terdefinisi khusus (`rememberGenreWizard`, `rememberVocalWizard`). Hal ini mencegah pembekuan render (*snapshot skip*) dan menjamin pemulihan state saat konfigurasi layar berputar atau memori di-trim oleh sistem.
- **Isolasi Rebound & Layout Shift:** Animasi interaktif (seperti gestur swipe pada `SwipeSelectRow`) dioperasikan melalui modifikator offset dinamis tanpa mengubah bounding box struktural `LazyColumn`, menjaga kestabilan posisi viewport dan konsumsi CPU pada perangkat Exynos 7870.

---

## 2. Riwayat Migrasi Basis Data Room (v1 hingga v5)

Aplikasi menggunakan Room Persistence Library dengan SQLite engine. Struktur basis data mengalami evolusi 5 versi:

1. **Skema Versi 1 (Baseline):**
   - Tabel `tracks`: Penyimpanan metadata awal (judul, artis, durasi, URL, status).
   - Tabel `sources`: Daftar akun SoundCloud yang dipantau.
2. **Skema Versi 2 (Download Crates):**
   - Penambahan tabel `crates` dan tabel perantara `track_crates` (many-to-many relationship) untuk mengelompokkan lagu ke dalam krate unduhan lokal.
3. **Skema Versi 3 (Link Extraction & Resolution):**
   - Penambahan tabel `track_links` untuk menampung multi-link hasil ekstraksi (Download, Buy, Stream, Social) lengkap dengan field status keaktifan link (`alive`, `dead`, `unchecked`).
4. **Skema Versi 4 (My Tag Extended Metadata):**
   - Penambahan kolom penandaan Rekordbox: `genre`, `energy`, `vocal`, dan `tag_status` pada entitas `tracks`.
   - Migrasi field nullable dan pemberian nilai bawaan `Untested`.
5. **Skema Versi 5 (BPM & Analisis Penataan Crate):**
   - Penambahan kolom `bpm_manual` untuk membedakan nilai tempo yang diinputkan pengguna dari metadata hasil scan.
   - Penambahan indeks gabungan `index_track_crates_track_id` dan `index_track_crates_crate_id` untuk mempercepat query filtering perpustakaan lagu secara instan pada RAM 3 GB.

---

## 3. Subsistem Pemutaran Audio (AndroidX Media3)

- **Layanan Latar Belakang (*Foreground Service*):** `PlaybackService` mengimplementasikan Media3 `MediaSessionService` dengan `MediaSession` terintegrasi.
- **Notifikasi Sistem:** Notifikasi persisten mengikat pemutaran lagu dengan aksi Play, Pause, dan Skip yang kompatibel dengan lockscreen Android 8.1.
- **Manajemen Fokus Audio (*Audio Focus*):** Menangani interupsi panggilan telepon (`AudioManager.AUDIOFOCUS_LOSS_TRANSIENT`) secara mulus dengan mem-pause pemutaran dan me-resume saat panggilan selesai.
- **Dukungan Pratinjau Cepat:** ExoPlayer dikonfigurasi dengan `LoadControl` ber-buffer minimal (1,5 detik) agar pemutaran pratinjau cuplikan lagu merespons dalam waktu di bawah 300 milidetik saat scrolling daftar antrean.

---

## 4. Arsitektur Desktop (DJ Crate)

Aplikasi desktop mengadopsi arsitektur dua lapis (*Two-Tier Hybrid Desktop*):

```mermaid
graph LR
    subgraph Frontend ["Frontend Web Assets (Edge WebView2)"]
        HTML["index.html"]
        CSS["style.css (Apple Music Dark Theme)"]
        JS["app.js (DOM, Batch Opener, Clipboard)"]
    end

    subgraph Backend ["Python Core Service"]
        API["main.py (Api Bridge)"]
        STORE["store.py (CrateStore & File Storage)"]
        PARSER["crate_file.py (Validator & Sanitizer)"]
        OPENER["opener.py (Sequential Browser Spawner)"]
    end

    JS <== "pywebview RPC Bridge" ==> API
    API --> STORE
    API --> PARSER
    API --> OPENER
```

### 4.1 Mekanisme Bridge dan Threading
- **Komunikasi Dua Arah:** JavaScript memanggil fungsi Python via RPC bridge yang disediakan oleh `pywebview`. Python mengeksekusi JavaScript di konteks UI via `window.evaluate_js()`.
- **Eksekusi Latar Belakang Batch Opener:** Pembukaan batch tautan unduhan dijalankan di dalam thread terpisah (`threading.Thread`) yang mengontrol loop sekuensial dan mekanisme interupsi pembatalan pengguna (`stop_open()`), sehingga antarmuka desktop tetap responsif tanpa freeze.
- **Keamanan Penyimpanan Crate:** Modul `store.py` memvalidasi setiap identifier crate menggunakan whitelist regex ketat `^[A-Za-z0-9][A-Za-z0-9_-]{0,63}$` dan menolak nama perangkat khusus sistem operasi Windows (`CON, NUL, AUX, COM1-COM9, LPT1-LPT9`), menjamin kekebalan mutlak dari eksploitasi traversal direktori.
