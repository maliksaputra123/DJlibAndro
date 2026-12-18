# Laporan Fase P8: Uji Penuh & Rutinitas

Terakhir dicek: 2026-12-18 (Claude, sesi P8)

Status: **P8 LULUS untuk semua uji nonfisik** (PC utama ⇄ Poco X8 Pro). Atas keputusan Malik (2026-12-18) semua tes fisik dilewati di fase ini; daftarnya tetap di [P7-soundcloud-dasbor.md](P7-soundcloud-dasbor.md) §5 (chkdsk `E:`, folder unduhan browser, DDJ-FLX4, Y0 semalam, laptop kedua). Perangkat ketiga (laptop kedua) dari kriteria "4 sumber × 3 perangkat" karena itu **belum diuji**.

## 1. Regresi semua tes otomatis

| Komponen | Hasil |
|---|---|
| `hub` (`python -m unittest discover -s tests`) | **29/29 OK** (3 tes baru P8) |
| Library Spec (`validate_spec.py`) | **67/67 PASS** |
| DJ Crate (`desktop\tests`) | **66 OK**, 1 skipped |
| Android `:app:testDebugUnitTest` + `:libcore:test` | **437 + 7 PASS** (4 tes baru P8) |
| `vdj-profile` `tests/run_all.py` (`run_20261217_230042`) | **30 PASS, 0 FAIL**, 18 UNVERIFIABLE (butuh FLX4 fisik), 2 DEVIATION_OK. DB VirtualDJ 397 → 397 lagu; cadangan `C:\backup\vdj\20261217_p8_pre_regression`. |

## 2. Uji ujung-ke-ujung (library asli `E:\MAIN\LIBRARY DJ`)

| Sumber | Jalur | Hasil |
|---|---|---|
| Browser PC | file uji → `_MASUK\browser` | `FILE LAGU\_BARU` + `track.added` < 30 dtk; di Poco SHA-256 sama |
| Manual PC | file uji → `_MASUK\manual` | sama seperti di atas |
| Download HP | `/sdcard/Download` → Local Library → ketuk baris Download | `track.added` dari `poco_x8_pro`; di PC ±15 dtk, SHA-256 `78a41cd1…` sama; file asli tetap |
| SoundCloud | link disimpan dari Add Track HP | Hub menulis `source.linked` ber-`id` lagu yang benar ±20 dtk kemudian |
| Soulseek | cari dari HP (lagu bebas lisensi Kevin MacLeod) → Download | ±30 dtk di `FILE LAGU\_BARU` + `download.done`; di Poco SHA-256 `9f9ac040…` sama |

Semua file uji (6) dipindah ke `_KARANTINA\dihapus` dengan event `track.removed` (bisa dipulihkan).

## 3. Keutuhan library (kriteria "0 file rusak/hilang")

- `hub audit` (baru, hanya baca): **194 file audio** dalam cakupan, **0 tidak terbaca, 0 kosong**; semua lagu katalog aktif ada dan payload-hash-nya sama.
- Daftar file PC vs Poco (`FILE LAGU`, `HIPHOP SERATO`): sama persis (nama + ukuran); selisih hanya 20 `*.serato-stems` yang memang dikecualikan (AMD-012).
- Cek mingguan pertama (`hub\scripts\cek-mingguan.ps1`, 2026-12-17 23:21): backup **513/513 SHA-256 cocok**, sinkron idle, ruang kosong 74,8 %, antrean `_MASUK` 0. Satu PERHATIAN: volume `E:` "Warning / Full Repair Needed" (sudah diketahui sejak P7; checklist fisik no 1).

## 4. Rilis `djlibandro` 1.8.0 (build 31)

| Langkah | Hasil |
|---|---|
| Build | `assembleRelease` → `djlibandro-v1.8.0-build31-release.apk`; sertifikat sama dengan app terpasang (SHA-256 `d355d295…`) |
| Cadangan sebelum pasang | Backup cloud Android `bmgr backupnow com.djlibandro` **Success** (±1,35 MB, aturan `backup_rules.xml` memuat database). `adb backup` lokal tidak memuat data di Android 16 untuk app target SDK 36 (hasil 47 byte, dihapus). APK lama 1.7.0 b30 disimpan di `C:\backup\djlibandro-release\`. |
| Data sebelum | Inbox All **1.770**, pukimakssss's Likes 1.164, Zaveino's Likes 697 |
| Pasang | `adb install -r` (tanpa uninstall/clear data), migrasi Room 5 → 6 jalan |
| Data sesudah | Layar Inbox identik (**1.770 / 1.164 / 697**), daftar lagu terbuka, 0 crash di log |

## 5. Bug yang ditemukan & diperbaiki selama P8

| No | Masalah | Perbaikan |
|---|---|---|
| 1 | Perintah Hub tanpa `--root` bisa memilih salinan backup `C:\backup\audio` sebagai library (salinan ikut membawa penanda `.djlib`) | `backup-audio` menulis `.djlib/backup-copy.json`; auto-deteksi melewatinya dan mengutamakan HDD di atas salinan uji `C:\dj-test` |
| 2 | HP: lagu yang pernah dikarantina tidak bisa ditambah lagi (dianggap duplikat selamanya, dan file Download ditandai "sudah ditangani") | Baris yang hilang (`missing`) tidak lagi memblokir; lagu dicatat sebagai lagu baru, sama seperti Hub |
| 3 | HP: baris "new songs in Downloads" hanya muncul saat layar dibuka | Tombol Scan juga memeriksa folder Download |
| 4 | HP: pencarian Soulseek berhenti setelah 6 dtk, lagu yang jarang tampil kosong ("No matching audio files found") | Menunggu sampai slskd menyatakan selesai (maks ±36 dtk) |
| 5 | HP: tombol "Requested" tidak pernah berubah, unduhan yang sudah selesai terlihat macet | Tombol membaca `download.done`/`download.failed` dari event log tersinkron: **Downloaded** atau **Retry** (cek ulang tiap 5 dtk selama ada yang menunggu) |

## 6. Rutinitas

- [PANDUAN-HARIAN.md](../PANDUAN-HARIAN.md): kebiasaan harian per sumber lagu + cek mingguan satu perintah + tanda bahaya.
- `hub\scripts\cek-mingguan.ps1`: audit → backup tambah-saja → ringkasan dasbor; laporan JSON di `C:\backup\laporan-mingguan\`.

## 7. Saran pengembangan (untuk diputuskan Malik)

1. **Jadwalkan cek mingguan otomatis** (Task Scheduler, mis. Minggu malam) dan tampilkan "cek terakhir: OK/PERHATIAN" di tab Library Hub.
2. **Deteksi lagu sama dari pengunggah berbeda.** Dua unduhan Soulseek lagu yang sama tapi encode berbeda masuk sebagai dua lagu. Usul: tandai `dup.suspected` bila artis+judul+durasi mirip, atau pakai sidik jari Chromaprint (`fpcalc`).
3. **Hapus folder kosong di `_MASUK\soulseek`** setelah lagu dipindah (sekarang tertinggal `House`, `Kevin MacLeod`, dll.).
4. **Pencarian Soulseek bertahap di HP**: tampilkan jumlah jawaban selagi menunggu, agar 20–30 dtk tidak terasa macet.
5. **Judul layar Local Library tertimpa ikon** saat kolom pencarian terbuka (terlihat di screenshot). Perbaikan tata letak kecil.
6. **Bangun ulang `_TOOLS\dj-hub-lite`** (masih build P2) sebelum tes laptop kedua; sekalian samakan nomor versi `hub` (`__init__` masih 0.1.0, CHANGELOG 0.3.1).
7. ✅ **Dikerjakan 2026-12-18 (Malik memilih saran ini):** backup 514/514 cocok → `Repair-Volume -DriveLetter E -OfflineScanAndFix` (dengan izin Administrator dari Malik) = `ErrorsFixed`; `E:` kini **Healthy / OK**, tidak dirty; audit sesudahnya 0 masalah, backup 0 selisih, sinkron ke Poco tersambung. `chkdsk.exe` sendiri ditolak Windows ("Access is denied"), jadi pakai `Repair-Volume`. Skrip & log: `C:\backup\perbaiki-E\`. Teks lama: **Perbaiki volume `E:`** setelah backup terverifikasi (backup terbaru 513/513 sudah cocok, jadi tinggal `chkdsk E: /f` saat semua program ditutup; butuh hak Administrator).
