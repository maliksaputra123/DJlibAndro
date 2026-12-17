# Laporan Fase P6: VirtualDJ (Gerbang V0/V1, Plugin `exporters/vdj`, Panduan & Checklist)

Tanggal: 2026-12-17
Status: **Dalam Perbaikan (V0 crate belum lulus)** — tes fisik Malik menemukan `File Not Found` & kolom Genre/BPM/Key/Comment kosong saat membuka lagu dari crate `V0 UKG Test` (sedangkan lagu di `FILE LAGU` normal). 5 varian uji disiapkan di `C:\dj-test\v0\_CRATES\uji\`; menunggu hasil tes Malik. **Laptop kedua: `belum diuji`** (AMD-015, AMD-018).

---

## 1. Ringkasan Hasil Langkah P6

| Langkah | Status | Bukti Nyata |
|---|---|---|
| 1. Cadangan DB VirtualDJ (tambah-saja) | **LULUS** | Lokasi DB asli: `%LOCALAPPDATA%\VirtualDJ\database.xml` (`210.086 B`, SHA-256 `21DED8AD49BFE90A...`) & `settings.xml` (`27.208 B`, SHA-256 `5EB4E1CCDC092022...`). Cadangan `robocopy /E` (tanpa `/MIR`, mengecualikan `Drivers`, `Cache`, `WebView2`, `license.dat`) ke `C:\backup\vdj\20261217_p6_pre_v0`: `51` file, `FAILED=0`, SHA-256 `database.xml` & `settings.xml` **MATCH**. |
| 2. Gerbang V0 (salinan 22 lagu + pemetaan MyTag) | **crate belum lulus** (tag file OK, crate gagal buka di VDJ) | Salinan `C:\dj-test\v0` (`22` lagu: 10 MP3, 6 WAV, 2 FLAC, 2 AIFF, 2 M4A). Tag file & `FILE LAGU` normal di VDJ (`HASH_UNCHANGED=22/22`, `FFPROBE_MYTAG_OK=22/22`). Namun saat Malik klik `Break Free` di crate `V0 UKG Test`, VDJ menampilkan `File Not Found` dan kolom kosong. Investigasi: VDJ menulis ulang `.m3u8` ke path absolut (`#EXTVDJ:` + `C:\dj-test\v0\FILE LAGU\...` pukul 19:06), sementara `.vdjfolder` bernama sama tetap berpath relatif `../FILE LAGU/...` (VDJ tidak mendukung path relatif di `.vdjfolder`). 5 varian uji dibuat di `C:\dj-test\v0\_CRATES\uji\`. Pemetaan MyTag: **AMD-017**. |
| 3. Gerbang V1 (salinan stem + pindah lagu) | **SIAP / Belum diuji fisik di VDJ** | Folder salinan disiapkan di `C:\dj-test\v1\asal\` (`V1_test_track.mp3`, `V1_test_track.wav`) dan tujuan kosong `C:\dj-test\v1\pindah\`. Pola `.vdjstems` tercatat dari dokumentasi resmi VDJ: `<NamaFileAudio>.vdjstems` di dalam subfolder hash `stemsSavedFolder` (misal `_STEMS\<Folder..XXXX>\`). Verifikasi fisik pembuatan stem & pemindahan lagu dimasukkan ke Checklist Tes Fisik Malik. |
| 4. Plugin `exporters/vdj` + `Siapkan Stems` + dasbor | **LULUS** | `hub\libcore_py\exporters\vdj.py` + subperintah CLI `export-vdj`, `stems-status`, `apply-tags` (semua default `dry-run=True`). Tes unit+spec `hub`: **17/17 OK**. `validate_spec.py`: **62/62 PASS**. Uji baca-saja pada `E:\MAIN\LIBRARY DJ`: `stems siap 0/2`, `Siapkan Stems.m3u8` dry-run `2` lagu (`FILE LAGU/_BARU/`). Folder kosong `E:\MAIN\LIBRARY DJ\_STEMS` dibuat (sudah dikecualikan di `.stignore`). |
| 5. Panduan Pengguna VirtualDJ | **LULUS** | Ditulis di `00_PUSAT_PANDUAN\PANDUAN-VIRTUALDJ.md` (bahasa Indonesia sederhana: buka library, atur `stemsSavedFolder` ke `_STEMS`, pakai crate & MyTag, eject aman). |
| 6. Checklist Tes Fisik Malik | **LULUS** | Disiapkan di bagian 3 laporan ini (VDJ V0, V1, crate, stem, dan DDJ-FLX4). |

---

## 2. Keputusan & Amandemen Baru (Dicatat di PRD §19)

- **AMD-017 (Pemetaan Kolom MyTag Final ke VirtualDJ):**
  - `GENRE` ditulis ke tag Genre standar (MP3/AIFF `TCON`, FLAC `GENRE`, M4A `©gen`, WAV `ID3 TCON` + `LIST/INFO IGNR` sesuai AMD-014) -> muncul di kolom **Genre** VirtualDJ.
  - `ENERGY`, `VOCAL`, `STATUS` ditulis sebagai blok idempoten `[DJHUB: E=<ENERGY> | V=<VOCAL> | S=<STATUS>]` di tag Comment standar (MP3/AIFF `COMM`, FLAC `COMMENT`, M4A `©cmt`, WAV `ID3 COMM` + `LIST/INFO ICMT`) sambil mempertahankan komentar lama user -> muncul di kolom **Comment** VirtualDJ dan bisa dicari langsung di kotak Search.
  - BPM dan Key tidak pernah ditulis atau diubah. Penulisan memakai file sementara berekstensi asli + verifikasi `p1:<hex>` identik sebelum `os.replace`.
- **AMD-018 (Kriteria Lulus P6 PC Utama, Laptop Kedua Belum Diuji):**
  - Karena laptop kedua belum tersedia (Y1 = `belum diuji`, AMD-015), kriteria P6 "VDJ di laptop kedua" diganti menjadi uji di **PC utama**. Status dukungan laptop kedua tetap dicatat **`belum diuji`** (bukan lulus).

---

## 3. Checklist Tes Fisik untuk Malik (PC Utama + VirtualDJ 2026 + DDJ-FLX4)

| No | Langkah Tes | Hasil yang Benar |
|---|---|---|
| 1 | Buka VirtualDJ 2026 -> navigasi ke `C:\dj-test\v0\FILE LAGU` | 22 lagu (MP3/WAV/FLAC/AIFF/M4A) tampil, kolom **Genre** terisi dan kolom **Comment** menampilkan `[DJHUB: E=... \| V=... \| S=...]`; BPM/Key tidak rusak; lagu bisa diputar. |
| 2 | Buka `C:\dj-test\v0\_CRATES\` di VirtualDJ -> klik `V0 Club Test.m3u8` dan `V0 UKG Test.m3u8` | Masing-masing terbuka sebagai daftar berisi 11 lagu valid (path relatif terbaca tanpa error file hilang). |
| 3 | Buka VirtualDJ **Settings -> Options** -> cari `stemsSavedFolder` -> ubah ke `E:\MAIN\LIBRARY DJ\_STEMS` | Nilai tersimpan; folder `_STEMS` siap menampung file `.vdjstems`. |
| 4 | **Uji V1 (Stem + Pindah):** Di VirtualDJ, buka `C:\dj-test\v1\asal\` -> klik kanan `V1_test_track.mp3` -> **Audio Stems -> Prepare Stems** -> tunggu selesai | File `.vdjstems` muncul di dalam `E:\MAIN\LIBRARY DJ\_STEMS` (catat nama persis file/subfoldernya bila berbeda dari `<nama>.vdjstems`). |
| 5 | **Lanjutan V1:** Tutup/unload deck -> pindahkan `V1_test_track.mp3` dari `C:\dj-test\v1\asal\` ke `C:\dj-test\v1\pindah\` -> muat ulang di VirtualDJ & nyalakan tombol Stem | Cek apakah VirtualDJ langsung memakai stem lama atau menghitung ulang (laporkan hasilnya ke sesi berikutnya). |
| 6 | **Uji Library Asli:** Di VirtualDJ, buka `E:\MAIN\LIBRARY DJ\FILE LAGU` -> putar 1 lagu | Lagu terputar mulus; `database.xml` tetap normal tanpa error. |
| 7 | **Uji DDJ-FLX4 (`vdj-profile`):** Colok DDJ-FLX4 -> tes Play/Cue, Jog, EQ/Stems Pad, Hot Cue, Loop, dan Beat Jump | Semua tombol merespons sesuai profil `vdj-profile` (tanpa regresi mapper pabrik). |
