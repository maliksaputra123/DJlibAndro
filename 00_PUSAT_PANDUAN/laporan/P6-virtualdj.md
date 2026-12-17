# Laporan Fase P6: VirtualDJ (Gerbang V0/V1, Plugin `exporters/vdj`, Panduan & Checklist)

Tanggal: 2026-12-17
Status: **V0 (tag + crate) LULUS uji fisik PC utama (AMD-019)**; **V1 (stem + pindah lagu): LULUS (AMD-022)**; **laptop kedua: `belum diuji`** (AMD-015, AMD-018); tes fisik DDJ-FLX4 masih di checklist Malik.

---

## 1. Ringkasan Hasil Langkah P6

| Langkah | Status | Bukti Nyata |
|---|---|---|
| 1. Cadangan DB VirtualDJ (tambah-saja) | **LULUS** | Lokasi DB asli: `%LOCALAPPDATA%\VirtualDJ\database.xml` (`210.086 B`, SHA-256 `21DED8AD49BFE90A...`) & `settings.xml` (`27.208 B`, SHA-256 `5EB4E1CCDC092022...`). Cadangan `robocopy /E` (tanpa `/MIR`, mengecualikan `Drivers`, `Cache`, `WebView2`, `license.dat`) ke `C:\backup\vdj\20261217_p6_pre_v0`: `51` file, `FAILED=0`, SHA-256 `database.xml` & `settings.xml` **MATCH**. |
| 2. Gerbang V0 (salinan 22 lagu + pemetaan MyTag + crate) | **LULUS uji fisik Malik (PC utama, AMD-019)** | Tag file & `FILE LAGU` (`22/22`) normal di VDJ. Akar masalah crate lama: `.vdjfolder` memakai forward slash `/` (`../FILE LAGU/...`) sehingga VDJ gagal resolve; uji 5 varian di `C:\dj-test\v0\_CRATES\uji\` **5/5 LULUS** oleh Malik (termasuk varian 05 `.vdjfolder` relatif backslash `..\..\FILE LAGU\...` + `size`, yang langsung di-resolve VDJ dengan Genre/BPM/Key/Comment terisi, 0 `File Not Found`). `exporters/vdj.py` diperbaiki ke relatif backslash murni (`..\FILE LAGU\...`) + `size` + `noDuplicates="yes"`, tes `hub` **17/17 OK**, `validate_spec.py` **62/62 PASS**. |
| 3. Gerbang V1 (salinan stem + pindah lagu) | **LULUS (AMD-022, diuji Claude 2026-12-17)** | Lihat bagian 4. Stem dibuat di `_STEMS\Cdj-..asal-bf89b010\`; setelah lagu dipindah ke `pindah\` (VDJ terbuka untuk WAV, tertutup untuk MP3) VDJ memindahkan stem ke `_STEMS\Cdj-..ndah-4b5fa0d4\` tanpa hitung ulang (SHA-256 sama). |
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

---

## 4. Hasil Gerbang V1 dan Sisa Uji Otomatis (2026-12-17, Claude)

**Persiapan.** Cadangan folder VirtualDJ tambah-saja ke `C:\backup\vdj\20261217_p6_pre_v1` (tanpa `license.dat`, `Cache`, `Drivers`, `WebView2`; SHA-256 `database.xml` & `settings.xml` cocok). 8 stem sisa V0 (`_STEMS\Cdj-..LAGU-4eb19c0f\`) dipindah ke `C:\08_VIBECODE_PROJECT\_ARSIP\stems_sisa_v0_20261217\` (salin, 8/8 SHA-256 cocok, baru sumber dihapus).

| Langkah | Hasil |
|---|---|
| `stemsSavedFolder` | Sudah `E:\MAIN\LIBRARY DJ\_STEMS` (diatur Malik sebelumnya). |
| Buat stem WAV (`asal\V1_test_track.wav`, klik kanan -> Save prepared stems) | `_STEMS\Cdj-..asal-bf89b010\V1_test_track.wav.vdjstems` (26.758.628 B). |
| Pindah WAV ke `pindah\` saat VDJ **terbuka**, muat ke Deck A | Stem pindah sendiri ke `_STEMS\Cdj-..ndah-4b5fa0d4\`, ukuran & mtime sama, folder lama dikosongkan; pad Stems aktif. |
| Buat stem MP3, tutup VDJ, pindah MP3 ke `pindah\`, buka VDJ, muat | Stem pindah ke `Cdj-..ndah-4b5fa0d4\`, SHA-256 `ae38b5bb4efc66ff…` sama persis (tidak dihitung ulang). |
| `database.xml` vs cadangan | 0 entri hilang, +2 entri lagu uji di path baru. |
| `settings.xml` vs cadangan | Hanya `lastSelectedFolder` & `usageStats` berubah. |
| Pembersihan | 2 stem uji dipindah ke `_ARSIP\stems_uji_v1_20261217\` (2/2 SHA-256 cocok); `_STEMS` kosong lagi. |

Batas jujur: ganti nama file lagu, pindah lintas drive, dan HDD di laptop lain **belum diuji**.

**Sisa uji otomatis.** `hub` unit+spec **21/21 OK**; `validate_spec.py` **67/67 PASS**; `stems-status` pada library asli `stems siap 0/3`. Regresi `vdj-profile` `python -m tests.run_all` (`run_20261217_223348`): **26 PASS, 4 FAIL, 18 UNVERIFIABLE (butuh FLX4 fisik), 2 DEVIATION_OK**. Keempat FAIL bukan kerusakan profil: `settings.xml` live berbeda dari `settings.keep.json` pada 4 kunci (`loopBackMode` no≠smart, `eqMode` EZRemix≠Frequency, `coloredWaveformsDynamicStems` yes≠no, `stemsRealtimeSeparation` Always≠Prepared). Nilai itu sudah ada di cadangan pra-V0 (sebelum sesi ini), jadi diubah Malik sendiri di VirtualDJ. Tidak ada yang ditimpa; Keputusan Malik: nilai baru dipakai sebagai profil (commit `45c2d20`, baca-balik 54/54 cocok).

**Tes fisik DDJ-FLX4:** ditunda oleh Malik (2026-12-17) dan digabung dengan semua tes fisik lain di akhir proyek. Status tetap `belum diuji`; P6 belum dinyatakan lulus penuh.
