---
schema: 2
generated: 2026-12-17T12:41:22+07:00
repo_heads:
  djlibandro: 2e83877
  rekorbox-to-vdj: 2456d88
---

# KONTEKS-AI v2 (File Konteks Tunggal Proyek Malik)

Terakhir dicek: 2026-12-17 (dibangun otomatis oleh `build-konteks.py`; jangan edit manual)

## 1. Cara Memakai File Ini
- **AI di chat web (tanpa akses PC):** Cukup baca file ini sampai habis. Semua inti (aplikasi, path, arsitektur Library Spec v1, aturan, dan keputusan final) sudah ada langsung di sini. Jangan menebak isi kode; minta Malik menempel file bila perlu detail.
- **AI dengan akses PC (Antigravity / Codex / Claude Code):** Baca file ini dulu, lalu buka `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\PRD\dj-environment-prd.md` (v2.0 FINAL) dan `ACUAN.md` pada repo yang disentuh.
- **Cara memperbarui:** Ubah sumber di `kartu\*.md` atau `CATATAN-SESI.md`, lalu jalankan `python build-konteks.py` dan `cek-panduan.ps1`.

## 2. Siapa Malik & Aturan Komunikasi
| Hal | Aturan |
|---|---|
| Pemilik | Malik (DJ dan pembuat aplikasi pribadi, bukan tim korporat). |
| Bahasa | Indonesia santai dan sederhana untuk dokumen/chat; istilah teknis diberi penjelasan singkat; UI aplikasi `djlibandro` tetap bahasa Inggris. |
| Format | Pakai tabel ringkas, hindari paragraf panjang. |
| Anti-asumsi | Bila ambigu atau fakta belum ada, STOP dan tanya Malik dengan bahasa non-teknis. Tulis `BELUM DIKETAHUI` bila tidak ada sumber. |
| Kejujuran bukti | Dilarang klaim selesai/lulus tanpa output nyata perintah/tes. |

## 3. Aturan Lintas Proyek & Penutup Sesi (PRD §14)
1. **Dilarang keras:** hapus/timpa file lagu atau data pengguna; `fallbackToDestructiveMigration`; force-push; menulis rahasia (password, API key, token, isi keystore) ke dokumen/git; mengubah folder buatan Malik di `E:\LIBRARY DJ`; menaruh database SQLite di folder yang disinkron; memakai salinan lama `C:\djlibandro`.
2. **Pemindahan/pengarsipan folder lama:** wajib izin Malik per item, selalu pindah ke `C:\08_VIBECODE_PROJECT\_ARSIP\`, tidak menghapus.
3. **Satu fase per sesi:** patuhi gerbang §11/§12 PRD, jangan loncat fase.
4. **Aturan Penutup Sesi (WAJIB sebelum menyatakan selesai):** (1) perbarui `KONTEKS-AI.md` lewat `build-konteks.py`; (2) tambah 1 baris baru di `CATATAN-SESI.md`; (3) perbarui `02-APP-*.md` + `ACUAN.md`/`CHANGELOG.md` repo; (4) jalankan `cek-panduan.ps1` dan lampirkan hasilnya; (5) catat path baru di `00-MULAI-DI-SINI.md`; (6) salin `KONTEKS-AI.md` ke `E:\LIBRARY DJ\_TOOLS\` setelah folder `_TOOLS` ada (mulai P2).

## 4. Peta Arsitektur & Ringkasan Library Spec v1 (PRD §01, §07)
**Prinsip:** Satu library, banyak pintu, tanpa otak pusat. Library Malik adalah folder mandiri `E:\LIBRARY DJ` di HDD portabel yang bisa dicolok ke laptop/PC mana saja.
- **Alur:** `SoundCloud (link gratis/browser) · Soulseek (slskd di PC) · browser · file manual` -> **`E:\LIBRARY DJ` (HDD)** <-> **HP Poco X8 Pro** (`Music/DJLIB`, Syncthing dua arah, salinan penuh) & **Laptop/PC mana pun** -> **VirtualDJ 2026 + DDJ-FLX4**.
- **Library Spec v1** (kontrak tunggal di `00_PUSAT_PANDUAN\spec\`, diisi di P1): semua perangkat setara, menulis catatan perubahan ke log event per perangkat (`_HUB\events\`) agar tidak bentrok; cache SQLite hanya lokal per perangkat (`%LOCALAPPDATA%\djhub\` di PC, Room v6 di HP), tidak disinkron; file lama Malik di `E:\LIBRARY DJ` tidak diubah; folder sistem baru berawalan `_` (`_MASUK`, `_KARANTINA`, `_HUB`, `_TOOLS`).

## 5. Tabel Aplikasi & Proyek
| Nama | Path | Repo | Versi | Status | Perintah build/test |
|---|---|---|---|---|---|
| `djlibandro` | `C:\08_VIBECODE_PROJECT\djlibandro` | `https://github.com/maliksaputra123/DJlibAndro` (`main`) (`2e83877`) | `1.6.4` (build 29) | Aktif (v1.6.4 terverifikasi di Poco X8 Pro 120 Hz; 425/425 unit test lulus) | `.\gradlew.bat testDebugUnitTest` / `.\gradlew.bat assembleRelease` |
| `DJ Crate` (`desktop/`) | `C:\08_VIBECODE_PROJECT\djlibandro\desktop` | Satu repo dengan `djlibandro` (`maliksaputra123/DJlibAndro`, `main`) (`2e83877`) | `0.1.0` | Aktif / stabil (`py -3.14` 63 tes lulus, `DJCrate.exe` 40.24 MB) | `py -3.14 -m unittest discover -s tests -v` / `powershell -ExecutionPolicy Bypass -File build.ps1` |
| `rekorbox to virtual dj` (+ `djay/`) | `C:\08_VIBECODE_PROJECT\rekorbox to virtual dj` (nama folder tidak diubah) | `https://github.com/maliksaputra123/vdj-rekordbox7-flx4` (`main`, PRIVATE) (`2456d88`) | Profil `2026-12-12` (2026 b9644) | Selesai fase P0-P10 & Q0-Q10 (3x regresi 0 FAIL; menunggu 1x tes fisik FLX4) | `python tests\run_all.py` / `powershell -ExecutionPolicy Bypass -File .\scripts\Check-Secrets.ps1` |
| `dj-hub` (`libcore-py` + DJ Hub Lite) | `C:\08_VIBECODE_PROJECT\dj-hub` (belum dibuat; mulai Fase P2) | BELUM DIKETAHUI (dibuat di Fase P2) | Rencana (P2) | Rencana (menunggu P0 & P1 + gerbang H0 lulus) | BELUM ADA (ditetapkan di P2: `pytest` + uji kesesuaian Library Spec v1) |
| `Library Spec v1` | `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\spec` (kerangka kosong di P0; diisi di P1) | Bagian dari repo lokal `00_PUSAT_PANDUAN` (`dj-environment-docs`) | Rencana (P1) | Rencana (kerangka `spec\` dibuat di P0; spesifikasi & fixtures ditulis di P1) | BELUM ADA (uji kesesuaian bersama Python & Kotlin mulai P2-P3) |
| `DJLib` | Kode asli di `D:` hilang (SSD dijual) | Tidak ada di GitHub | BELUM DIKETAHUI | **Diarsipkan (kode hilang)**; hanya dokumen PRD/prompt di riwayat Antigravity | Tidak tersedia |
| `SCDL Exporter` | Kode asli di `D:` hilang (sejarah: `D:\08_VIBECODE_PROJECT\scdl-app\main.py`) | Tidak ada di GitHub | BELUM DIKETAHUI | **Diarsipkan (kode hilang)**; hanya shortcut mati & folder kosong | Tidak tersedia |
| `PadDeck` | Kode lokal di `D:` hilang; salinan penuh ada di GitHub privat | `maliksaputra123/PadDeck` (`main`, PRIVATE) | `2.0.0` (GitHub; installer lama `E:\` `0.1.0`) | Di luar PRD (hanya dicatat; profil AppData masih utuh) | Di luar cakupan PRD |
| `arm` (kuliah) | `C:\08_VIBECODE_PROJECT\arm` | Bukan repo git | Paket A (ESP32-S3 Core 3.3.12) | Di luar PRD (selesai simulasi Wokwi 13/13 lulus) | Unggah `firmware/` ke Wokwi |
| Skill `semua` | `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua` | Bukan repo git | Build `2026-11-10` (11 modul) | Aktif dipakai global (`/boost /semua`) | Tidak ada build |
| `C:\djlibandro` | `C:\djlibandro` | Salinan lama `DJlibAndro` (2026-11-12) | Lama (143 file kotor) | **Arsip, dilarang dipakai** (kerja hanya di `C:\08_VIBECODE_PROJECT\djlibandro`) | Dilarang dipakai |

## 6. Path Penting (Tanpa Rahasia)
| Peran | Path | Catatan |
|---|---|---|
| Pusat Panduan (repo git lokal) | `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN` | Repo privat lokal `dj-environment-docs` (berisi `PRD\`, `kartu\`, `spec\`, `build-konteks.py`, `cek-panduan.ps1`) |
| PRD Final v2.0 | `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\PRD\dj-environment-prd.md` | Sumber kebenaran arsitektur & keputusan final §18 |
| Library Pusat DJ (HDD) | `E:\LIBRARY DJ` | Folder buatan Malik (`FILE LAGU`, `ARTWORK`, dll.) tidak diubah; zona baru `_MASUK`, `_KARANTINA`, `_HUB`, `_TOOLS` (mulai P1/P2) |
| Lokasi rahasia keystore `djlibandro` (TANPA nilai) | `C:\08_VIBECODE_PROJECT\djlibandro\keystore.properties` (baris 1-3), `app\release.jks`, backup `C:\backup\keystore\` | Jangan pernah salin nilainya atau commit ke git |
| Arsip pemindahan (rencana) | `C:\08_VIBECODE_PROJECT\_ARSIP` | Tujuan pengarsipan aman setelah izin Malik per item |
| ADB Android SDK | `C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe` | Belum di PATH global |

## 7. Perangkat & Jaringan
| Kategori | Detail Terverifikasi |
|---|---|
| PC Utama | Windows 11 IoT Enterprise LTSC (build 26100), RTX 3050 6 GB, RAM 12 GB. |
| Drive PC | `C:` SSD 512 GB (NTFS, sisa ~164 GB, kode & backup) · `E:` HDD Seagate 500 GB (exFAT, sisa ~374 GB, Library DJ, wajib eject aman) · `J:` USB 124 GB (`PIONEER`, `VirtualDJ`) · `D:` SSD lama sudah dijual. |
| HP Utama | Poco X8 Pro (`2511FPC34G` / `klee`, serial ADB `9XOJCIHAQGNBT8VW`, Android 16 / API 36, `390x848 dp`, 120 Hz, RAM 12 GB, HyperOS). Samsung Galaxy J7 Prime resmi pensiun. |
| Perangkat & Software DJ | Pioneer DDJ-FLX4 (`PIFLX4`), Novation Launchpad Mini MK1, VirtualDJ 2026 (b9644), Rekordbox 7.2.19, djay Pro, Serato 4.0.8. |
| Alat Dev | Antigravity, Git 2.55, Python 3.13.18 & `py -3.14`, Node 24, OpenJDK 17, Rust 1.98, PowerShell 5.1. `slskd` & `Syncthing` belum terpasang (dipasang di P4/P5). |
| Jaringan (rencana P4/P5) | HTTP LAN + bearer token terenkripsi (IP privat saja) untuk `slskd`; Syncthing P2P 2 arah; Tailscale opsional untuk luar rumah. |

## 8. Keputusan Terkunci (PRD §18 - FINAL, Jangan Diubah Tanpa Amandemen)
- **18A (Dikunci Malik):** (1) Library = `E:\LIBRARY DJ` portabel di HDD; (2) isi lama buatan Malik tidak diubah; (3) semua perangkat setara menulis langsung ke library; (4) semua sumber (Soulseek, SoundCloud, browser, manual) tercatat & terlihat 2 arah PC-HP; (5) pengembangan tanpa pindah-pindah file; (6) semua data lagu & zona kerja di HDD `E:`; (7) semua lagu disalin ke HP (bila ruang kurang < ukuran + 20%, hanya crate pilihan, §17-R5); (8) Soulseek dicari & diunduh dari `djlibandro`; (9) terintegrasi VirtualDJ; (10) P0 dokumentasi & perapian dulu.
- **18B (Integrasi FINAL):** `U1` tanpa otak pusat (event log per perangkat + cache SQLite lokal); `U2` Library Spec v1 + `libcore` Python & Kotlin; `U3` DJ Hub Lite portabel di `_TOOLS\`; `U4` file lama utuh, identitas pakai hash audio; `U5` HP ikut tulis tag (uji spike T0, fallback event); `U6` host Soulseek = `slskd` di PC; `U7` Syncthing 2 arah + versioning + huruf drive `E:`; `U8` tanpa hapus otomatis (hapus = `_KARANTINA`), duplikat hanya ditandai; `U9` nama `Artis - Judul (Mix).ext` tanpa folder per-genre; `U10` tanpa transcode; `U11` database VDJ tidak disentuh & tidak disinkron; `U12` `DJLib` & `SCDL Exporter` diarsipkan; `U13` Rekordbox/Serato/djay di luar MVP; `U14` HTTP LAN + bearer token (IP privat) + Tailscale opsional; `U15` `djlibandro` offline-first, SoundCloud = tautan resmi/gerbang gratis browser.
- **18C (Aturan Lama Tetap):** Dark mode only (Apple Music), UI Inggris / dokumen Indonesia, tanpa BPM/Key di `djlibandro`/Hub, tanpa UI backup/restore manual baru di `djlibandro`, Room migrasi non-destruktif + tes, `PlaybackService` `exported=false` (DR-001), Poco X8 Pro (janky < 1%, p95 <= 11 ms), `rekorbox to virtual dj` & `.djcrate` v1 tidak dirusak, `C:\djlibandro` arsip dilarang dipakai, dilarang force-push, backup terverifikasi sebelum P2, GitHub Release `v1.6.4` tunggu izin Malik.

## 9. Pekerjaan Berjalan & Fase Aktif
- **Fase aktif:** **P0 (Dokumentasi & Struktur)** selesai pada 2026-12-17 (repo git lokal `00_PUSAT_PANDUAN`, `kartu\*.md`, `build-konteks.py`, `cek-panduan.ps1` v2, `AGENTS.md` di repo, kerangka `spec\`, daftar usulan perbaikan 9 dokumen usang).
- **Fase berikutnya:** **P1 (Inventaris, Backup, Kontrak)** - pindai `E:\LIBRARY DJ` baca-saja, ukur ruang HP & HDD, spike H0, backup ter-hash, tulis Library Spec v1 di `spec\` (mulai hanya setelah Malik menyetujui akhir P0).

## 10. Pertanyaan Terbuka untuk Malik
1. Persetujuan per nomor atas 9 usulan perbaikan dokumen usang di `05-DOKUMEN-USANG.md` (belum diterapkan).
2. Persetujuan usulan perapian folder lama (termasuk memindah `C:\djlibandro` & arsip Desktop ke `_ARSIP\`) dan penambahan Aturan Penutup Sesi ke skill `semua`.
3. Kapan siap lanjut ke **Fase P1** (perlu colok Poco X8 Pro untuk ukur sisa ruang HP & HDD `E:` untuk uji H0).

## 11. Riwayat 10 Sesi Terakhir (dari `CATATAN-SESI.md`)
| Tanggal | AI / Alat | Aplikasi | Yang Diubah | Hasil Tes / Verifikasi | Sisa Kerja |
|---|---|---|---|---|---|
| 2026-12-17 | Antigravity (Gemini + `/semua`) | Pusat Panduan (lintas semua aplikasi) | Memindai PC (`C:`, `E:`, `J:`), membuat folder `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN` berisi `KONTEKS-AI.md`, dashboard, peta hubungan, 8 panduan aplikasi, aturan penutup sesi, daftar dokumen usang, rencana DJ Environment, kamus, riwayat versi, dan skrip `cek-panduan.ps1`. Tidak ada kode/repo aplikasi yang diubah. | Verifikasi LANGKAH 8 (cek fakta, uji 10 soal `KONTEKS-AI.md`, `cek-panduan.ps1`, cek rahasia 0 temuan, `git status` semua repo identik awal-akhir; lihat laporan sesi di chat). | Menunggu jawaban Malik soal drive `D:`, persetujuan usulan tambahan skill `semua`, pilihan perapian folder/dokumen usang, lalu mulai DJ Environment Tahap 0-1. |
| 2026-12-17 | Antigravity (Gemini + `/semua`) | Pencarian salinan `DJLib`, `SCDL Exporter`, `PadDeck` | Cek 8 repo GitHub `maliksaputra123` (temukan repo privat `PadDeck` v2.0.0), inspeksi isi 3 arsip `.zip` tanpa ekstrak, pindai manifest/git/cloud/brain Antigravity; perbarui `02-APP-djlib.md`, `02-APP-scdl-exporter.md`, `02-APP-paddeck.md`, `05-DOKUMEN-USANG.md`, `KONTEKS-AI.md`, `00-MULAI-DI-SINI.md`, `CATATAN-SESI.md`. | `cek-panduan.ps1` lulus `14/14 OK` (0 basi/hilang), 0 rahasia, 0 file/folder dipindah atau dihapus. | Menunggu keputusan Malik: pulihkan `PadDeck` dari GitHub, arsipkan/bangun ulang `DJLib` & `SCDL Exporter`, serta persetujuan perapian 1-6 dan skill `semua`. |
| 2026-12-17 | Antigravity (Gemini + `/semua`) | Fase P0 DJ Environment (`00_PUSAT_PANDUAN`, `djlibandro`, `rekorbox to virtual dj`) | Pindah aman `00_PUSAT_PANDUAN` & `PRD\dj-environment-prd.md` (izin Malik, 20/20 SHA-256 cocok); `git init` `00_PUSAT_PANDUAN` + `.gitignore`; buat `kartu\*.md`, `spec\README.md`, `build-konteks.py` -> `KONTEKS-AI.md` v2 (§16), perluas `cek-panduan.ps1` (§16), buat `AGENTS.md` (<= 40 baris) di `djlibandro` & `rekorbox to virtual dj`; tandai `DJLib`/`SCDL` diarsipkan & `C:\djlibandro` arsip; susun daftar usulan 9 perbaikan dokumen usang. | `build-konteks.py` sukses (<= 25 KB), `cek-panduan.ps1` 0 basi/0 hilang/0 rahasia, uji 10 soal `KONTEKS-AI.md` 10/10, 0 file terhapus di repo aplikasi. | Menunggu persetujuan Malik atas 9 usulan perbaikan dokumen usang, lalu mulai Fase P1 (Inventaris `E:\LIBRARY DJ`, Backup, Library Spec v1). |
