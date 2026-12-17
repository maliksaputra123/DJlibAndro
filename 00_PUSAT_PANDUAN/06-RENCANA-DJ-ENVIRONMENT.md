# 06 - Rencana Proyek "DJ Environment" (Tahap 0 - 8)

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Proyek "DJ Environment" adalah alur terpadu dari mencari/mengunduh lagu (SoundCloud + Soulseek), merapikan file & tag, menyinkronkan PC-HP, hingga siap main di VirtualDJ.
2. Status saat ini: **BELUM DIMULAI** (menunggu inventaris & Pusat Panduan ini selesai, plus jawaban Malik atas beberapa pertanyaan terbuka).
3. Dokumen ini menjadi acuan awal agar begitu proyek dimulai, tidak ada folder tumpang tindih atau data musik yang terhapus.

---

## Ringkasan Alur Target

`SoundCloud + Soulseek (slskd)` -> `Folder "Masuk" (PC)` -> `Perapi (nama file, tag, cek duplikat)` -> `Library Pusat (PC)` <-> `HP Poco X8 Pro (Syncthing)` -> `VirtualDJ 2026 (+ DDJ-FLX4)`

---

## Ringkasan Tahap 0 - 8

| Tahap | Nama Tahap | Tujuan Singkat | Status | Prasyarat |
|---|---|---|---|---|
| **Tahap 0** | Inventaris & Persiapan | Semua aplikasi & folder tercatat rapi (`00_PUSAT_PANDUAN`), lokasi library pusat disepakati, backup aman. | **SELESAI SEBAGIAN** (Pusat Panduan selesai 2026-12-17; menunggu keputusan lokasi folder & perapian) | Persetujuan Malik atas pertanyaan terbuka di bawah |
| **Tahap 1** | Desain Struktur Folder | Menentukan lokasi pasti folder `Masuk`, `Library Pusat`, `Backup`, dan aturan penamaan file. | Belum mulai | Tahap 0 selesai |
| **Tahap 2** | Setup Soulseek (`slskd`) | Memasang dan mengatur `slskd` (mesin unduh Soulseek berbasis web/API) agar hasil unduhan masuk otomatis ke folder `Masuk`. | Belum mulai | Tahap 1 selesai + akun Soulseek |
| **Tahap 3** | Integrasi SoundCloud | Menghubungkan alur kurasi `djlibandro` / `DJ Crate` (atau `SCDL Exporter` bila dipulihkan) agar lagu SoundCloud juga bermuara ke folder `Masuk`. | Belum mulai | Tahap 1 selesai + kejelasan status `SCDL Exporter` |
| **Tahap 4** | Perapi Otomatis (Ingest & Tagging) | Membuat/memakai alat perapi untuk bersihkan nama file, cek format audio, rapikan tag (judul/artis/genre/MyTag), dan cegah duplikat sebelum pindah ke Library Pusat. | Belum mulai | Tahap 1-3 selesai |
| **Tahap 5** | Sinkronisasi PC <-> HP (Syncthing) | Memasang Syncthing di PC dan Poco X8 Pro agar Library Pusat di PC otomatis tersinkron ke HP tanpa kabel. | Belum mulai | Tahap 1 selesai + HP Poco X8 Pro terhubung Wi-Fi |
| **Tahap 6** | Integrasi ke VirtualDJ 2026 | Menghubungkan Library Pusat ke VirtualDJ 2026 (menggunakan profil `rekorbox to virtual dj` yang sudah jadi) tanpa merusak cue/tag yang sudah ada. | Belum mulai | Tahap 4 selesai + tes fisik FLX4 |
| **Tahap 7** | Uji Coba Alur Penuh (End-to-End) | Mengetes 1 lagu dari awal (unduh -> Masuk -> perapi -> Library Pusat -> muncul di HP & VirtualDJ) dan memastikan 0 file rusak/hilang. | Belum mulai | Tahap 2-6 selesai |
| **Tahap 8** | Dokumentasi & Rutinitas Harian | Memperbarui `KONTEKS-AI.md`, panduan operasional harian, dan menjalankan `cek-panduan.ps1`. | Belum mulai | Tahap 7 lulus |

---

## Aset & Prasyarat yang Sudah Ada di PC (Dicek 2026-12-17)

| Aset | Lokasi di PC | Catatan |
|---|---|---|
| Library DJ lama | `E:\LIBRARY DJ` (berisi `FILE LAGU`, `ARTWORK`, `FILE BACKUP LIBRARY`, `HIPHOP SERATO`, `Recording`, `Sampler`) | Sudah ada di HDD Seagate `E:` (sisa ruang ~374 GB). |
| Soulseek lama | `E:\SoulseekQt` dan `C:\Users\BAJAK-LAUT\Documents\Soulseek Downloads` | Saat ini masih memakai SoulseekQt manual, belum `slskd`. |
| Profil VirtualDJ 2026 + FLX4 | `C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile` | Sudah lulus 3x regresi otomatis (`0 FAIL`), menunggu tes fisik FLX4. |
| Kurasi SoundCloud di HP + PC | `djlibandro` (v1.6.4 di Poco X8 Pro) + `DJ Crate` (v0.1.0 di Windows) | Sudah aktif dipakai harian (1.770 lagu di Poco X8 Pro per 2026-12-16). |

---

## Pertanyaan Terbuka untuk Malik (Sebelum Mulai Tahap 1)

| No | Pertanyaan | Pilihan / Konteks |
|---|---|---|
| 1 | Library Pusat DJ nanti mau ditaruh di mana? | Pakai `E:\LIBRARY DJ` (HDD 500 GB, sisa 374 GB) atau folder baru di `C:\` (SSD 512 GB, sisa 164 GB)? |
| 2 | Bagaimana nasib `SCDL Exporter`? | Apakah masih mau dipakai (ambil dari drive `D:` lama) atau cukup pakai `djlibandro` + `DJ Crate`? |
| 3 | Sinkron Syncthing ke HP Poco X8 Pro: semua lagu atau folder tertentu saja? | Kalau library besar, pilih apakah semua lagu disinkron ke HP atau hanya folder/crate pilihan agar memori HP tidak penuh. |
| 4 | Format audio yang diinginkan di Library Pusat? | Misal: terima FLAC/WAV/MP3 320kbps apa adanya, atau dikonversi ke satu format seragam? |
