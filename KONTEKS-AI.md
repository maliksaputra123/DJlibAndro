---
schema: 2
generated: 2026-12-17T14:07:23+07:00
repo_heads:
  djlibandro: 4420e8e
  rekorbox-to-vdj: eff90ad
  dj-hub: daa5e5c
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
1. **Dilarang keras:** hapus/timpa file lagu atau data pengguna; `fallbackToDestructiveMigration`; force-push; menulis rahasia (password, API key, token, isi keystore) ke dokumen/git; mengubah folder buatan Malik di `E:\MAIN\LIBRARY DJ`; menaruh database SQLite di folder yang disinkron; memakai salinan lama `C:\djlibandro`.
2. **Pemindahan/pengarsipan folder lama:** wajib izin Malik per item, selalu pindah ke `C:\08_VIBECODE_PROJECT\_ARSIP\`, tidak menghapus.
3. **Satu fase per sesi:** patuhi gerbang §11/§12 PRD, jangan loncat fase.
4. **Aturan Penutup Sesi (WAJIB sebelum menyatakan selesai):** (1) perbarui `KONTEKS-AI.md` lewat `build-konteks.py`; (2) tambah 1 baris baru di `CATATAN-SESI.md`; (3) perbarui `02-APP-*.md` + `ACUAN.md`/`CHANGELOG.md` repo; (4) jalankan `cek-panduan.ps1` dan lampirkan hasilnya; (5) catat path baru di `00-MULAI-DI-SINI.md`; (6) salin `KONTEKS-AI.md` ke `E:\MAIN\LIBRARY DJ\_TOOLS\` setelah folder `_TOOLS` ada (mulai P2).

## 4. Peta Arsitektur & Ringkasan Library Spec v1 (PRD §01, §07)
**Prinsip:** Satu library, banyak pintu, tanpa otak pusat. Library Malik adalah folder mandiri `E:\MAIN\LIBRARY DJ` (AMD-006) di HDD portabel yang bisa dicolok ke laptop/PC mana saja.
- **Alur:** `SoundCloud (link gratis/browser) · Soulseek (slskd di PC) · browser · file manual` -> **`E:\MAIN\LIBRARY DJ` (HDD)** <-> **HP Poco X8 Pro** (`Music/DJLIB`, Syncthing dua arah, salinan penuh) & **Laptop/PC mana pun** -> **VirtualDJ 2026 + DDJ-FLX4**.
- **Library Spec v1** (kontrak tunggal di `00_PUSAT_PANDUAN\spec\`, selesai di P1): semua perangkat setara, menulis catatan perubahan ke log event per perangkat (`_HUB\events\`) agar tidak bentrok; cache SQLite hanya lokal per perangkat (`%LOCALAPPDATA%\djhub\` di PC, Room v6 di HP), tidak disinkron; file lama Malik di `E:\MAIN\LIBRARY DJ` tidak diubah; folder sistem baru berawalan `_` (`_MASUK`, `_KARANTINA`, `_HUB`, `_TOOLS`).

## 5. Tabel Aplikasi & Proyek
| Nama | Path | Repo | Versi | Status | Perintah build/test |
|---|---|---|---|---|---|
| `djlibandro` | `C:\08_VIBECODE_PROJECT\djlibandro` | `https://github.com/maliksaputra123/DJlibAndro` (`main`) (`4420e8e`) | `1.6.4` (build 29) | Aktif (v1.6.4 terverifikasi di Poco X8 Pro 120 Hz; 425/425 unit test lulus) | `.\gradlew.bat testDebugUnitTest` / `.\gradlew.bat assembleRelease` |
| `DJ Crate` (`desktop/`) | `C:\08_VIBECODE_PROJECT\djlibandro\desktop` | Satu repo dengan `djlibandro` (`maliksaputra123/DJlibAndro`, `main`) (`4420e8e`) | `0.1.0` | Aktif / stabil (`py -3.14` 63 tes lulus, `DJCrate.exe` 40.24 MB) | `py -3.14 -m unittest discover -s tests -v` / `powershell -ExecutionPolicy Bypass -File build.ps1` |
| `rekorbox to virtual dj` (+ `djay/`) | `C:\08_VIBECODE_PROJECT\rekorbox to virtual dj` (nama folder tidak diubah) | `https://github.com/maliksaputra123/vdj-rekordbox7-flx4` (`main`, PRIVATE) (`eff90ad`) | Profil `2026-12-12` (2026 b9644) | Selesai fase P0-P10 & Q0-Q10 (3x regresi 0 FAIL; menunggu 1x tes fisik FLX4) | `python tests\run_all.py` / `powershell -ExecutionPolicy Bypass -File .\scripts\Check-Secrets.ps1` |
| `dj-hub` (`libcore-py` + DJ Hub Lite) | `C:\08_VIBECODE_PROJECT\dj-hub` | Repo lokal `main` (belum di-push ke GitHub) (`daa5e5c`) | `0.1.0` | Aktif (Fase P2 LULUS: 11/11 unit+spec test, 200-file test `C:\dj-test` lulus, `dj-hub-lite.exe` & `fpcalc` 1.6.2 di `_TOOLS\`) | `python -m unittest discover -s tests -v` / `py -3.14 -m PyInstaller --onedir --console --name dj-hub-lite dj_hub_entry.py` |
| `Library Spec v1` | `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\spec` (`spec.md`, `schemas\`, `fixtures\`, `validate_spec.py`) | Bagian dari repo lokal `00_PUSAT_PANDUAN` (`dj-environment-docs`) | `v1.0` (P1) | Selesai ditulis & divalidasi di P1 (menunggu persetujuan Malik sebelum P2) | `python C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\spec\validate_spec.py` |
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
| Library Pusat DJ (HDD, AMD-006) | `E:\MAIN\LIBRARY DJ` | Folder buatan Malik (`FILE LAGU`, `ARTWORK`, dll.) tidak diubah; penanda `E:\MAIN\LIBRARY DJ\.djlib\library.json` dibuat di P1; `E:\LIBRARY DJ` lama kosong (tidak dipakai) |
| Backup Audio H0 (T3) | `C:\backup\audio` | Salinan penuh terverifikasi SHA-256 100% dari `E:\MAIN\LIBRARY DJ` (`robocopy /E`) |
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
- **18A (Dikunci Malik + AMD-006):** (1) Library = `E:\MAIN\LIBRARY DJ` portabel di HDD; (2) isi lama buatan Malik tidak diubah; (3) semua perangkat setara menulis langsung ke library; (4) semua sumber (Soulseek, SoundCloud, browser, manual) tercatat & terlihat 2 arah PC-HP; (5) pengembangan tanpa pindah-pindah file; (6) semua data lagu & zona kerja di HDD `E:`; (7) semua lagu disalin ke HP (bila ruang kurang < ukuran + 20%, hanya crate pilihan, §17-R5); (8) Soulseek dicari & diunduh dari `djlibandro`; (9) terintegrasi VirtualDJ; (10) P0 dokumentasi & perapian dulu.
- **18B (Integrasi FINAL):** `U1` tanpa otak pusat (event log per perangkat + cache SQLite lokal); `U2` Library Spec v1 + `libcore` Python & Kotlin; `U3` DJ Hub Lite portabel di `_TOOLS\`; `U4` file lama utuh, identitas pakai hash audio; `U5` HP ikut tulis tag (uji spike T0, fallback event); `U6` host Soulseek = `slskd` di PC; `U7` Syncthing 2 arah + versioning + huruf drive `E:`; `U8` tanpa hapus otomatis (hapus = `_KARANTINA`), duplikat hanya ditandai; `U9` nama `Artis - Judul (Mix).ext` tanpa folder per-genre; `U10` tanpa transcode; `U11` database VDJ tidak disentuh & tidak disinkron; `U12` `DJLib` & `SCDL Exporter` diarsipkan; `U13` Rekordbox/Serato/djay di luar MVP; `U14` HTTP LAN + bearer token (IP privat) + Tailscale opsional; `U15` `djlibandro` offline-first, SoundCloud = tautan resmi/gerbang gratis browser.
- **18C (Aturan Lama Tetap):** Dark mode only (Apple Music), UI Inggris / dokumen Indonesia, tanpa BPM/Key di `djlibandro`/Hub, tanpa UI backup/restore manual baru di `djlibandro`, Room migrasi non-destruktif + tes, `PlaybackService` `exported=false` (DR-001), Poco X8 Pro (janky < 1%, p95 <= 11 ms), `rekorbox to virtual dj` & `.djcrate` v1 tidak dirusak, `C:\djlibandro` arsip dilarang dipakai, dilarang force-push, backup terverifikasi sebelum P2, GitHub Release `v1.6.4` tunggu izin Malik.

## 9. Pekerjaan Berjalan & Fase Aktif
- **Fase aktif:** **P2 (`libcore-py` + DJ Hub Lite)** selesai pada 2026-12-17 (`C:\08_VIBECODE_PROJECT\dj-hub` v0.1.0, 11/11 unit+spec test, uji 200 file `C:\dj-test` lulus 100%, `dj-hub-lite.exe` & `fpcalc` 1.6.2 di `_TOOLS\`, `KONTEKS-AI.md` disalin ke `_TOOLS\`, 426/426 file asli `E:\MAIN\LIBRARY DJ` utuh; laporan `laporan\P2-dj-hub.md`).
- **Fase berikutnya:** **P3 (`libcore-kt` + `djlibandro` Local Library + Add Track)** - mulai hanya setelah Malik menyetujui akhir P2 dan menyambungkan Poco X8 Pro untuk spike storage & T0.

## 10. Pertanyaan Terbuka untuk Malik
1. Kapan Poco X8 Pro siap disambungkan via USB (`adb`) untuk masuk ke **Fase P3** (spike akses penyimpanan Android 16 & spike T0 tulis tag)?
2. Kapan isi `E:\MAIN\LIBRARY DJ\FILE LAGU` siap untuk adopsi nyata (AMD-008: saat ini adopsi library asli masih ditunda menunggu aba-aba Malik)?
3. Apakah repo lokal `00_PUSAT_PANDUAN` dan `dj-hub` nanti mau dibuatkan remote GitHub privat atau tetap lokal dulu?

## 11. Riwayat 10 Sesi Terakhir (dari `CATATAN-SESI.md`)
| Tanggal | AI / Alat | Aplikasi | Yang Diubah | Hasil Tes / Verifikasi | Sisa Kerja |
|---|---|---|---|---|---|
| 2026-12-17 | Antigravity (Gemini + `/semua`) | Pusat Panduan (lintas semua aplikasi) | Memindai PC (`C:`, `E:`, `J:`), membuat folder `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN` berisi `KONTEKS-AI.md`, dashboard, peta hubungan, 8 panduan aplikasi, aturan penutup sesi, daftar dokumen usang, rencana DJ Environment, kamus, riwayat versi, dan skrip `cek-panduan.ps1`. Tidak ada kode/repo aplikasi yang diubah. | Verifikasi LANGKAH 8 (cek fakta, uji 10 soal `KONTEKS-AI.md`, `cek-panduan.ps1`, cek rahasia 0 temuan, `git status` semua repo identik awal-akhir; lihat laporan sesi di chat). | Menunggu jawaban Malik soal drive `D:`, persetujuan usulan tambahan skill `semua`, pilihan perapian folder/dokumen usang, lalu mulai DJ Environment Tahap 0-1. |
| 2026-12-17 | Antigravity (Gemini + `/semua`) | Pencarian salinan `DJLib`, `SCDL Exporter`, `PadDeck` | Cek 8 repo GitHub `maliksaputra123` (temukan repo privat `PadDeck` v2.0.0), inspeksi isi 3 arsip `.zip` tanpa ekstrak, pindai manifest/git/cloud/brain Antigravity; perbarui `02-APP-djlib.md`, `02-APP-scdl-exporter.md`, `02-APP-paddeck.md`, `05-DOKUMEN-USANG.md`, `KONTEKS-AI.md`, `00-MULAI-DI-SINI.md`, `CATATAN-SESI.md`. | `cek-panduan.ps1` lulus `14/14 OK` (0 basi/hilang), 0 rahasia, 0 file/folder dipindah atau dihapus. | Menunggu keputusan Malik: pulihkan `PadDeck` dari GitHub, arsipkan/bangun ulang `DJLib` & `SCDL Exporter`, serta persetujuan perapian 1-6 dan skill `semua`. |
| 2026-12-17 | Antigravity (Gemini + `/semua`) | Fase P0 DJ Environment (`00_PUSAT_PANDUAN`, `djlibandro`, `rekorbox to virtual dj`) | Pindah aman `00_PUSAT_PANDUAN` & `PRD\dj-environment-prd.md` (izin Malik, 20/20 SHA-256 cocok); `git init` `00_PUSAT_PANDUAN` + `.gitignore`; buat `kartu\*.md`, `spec\README.md`, `build-konteks.py` -> `KONTEKS-AI.md` v2 (§16), perluas `cek-panduan.ps1` (§16), buat `AGENTS.md` (<= 40 baris) di `djlibandro` & `rekorbox to virtual dj`; tandai `DJLib`/`SCDL` diarsipkan & `C:\djlibandro` arsip; susun daftar usulan 9 perbaikan dokumen usang. | `build-konteks.py` sukses (<= 25 KB), `cek-panduan.ps1` 0 basi/0 hilang/0 rahasia, uji 10 soal `KONTEKS-AI.md` 10/10, 0 file terhapus di repo aplikasi. | Menunggu persetujuan Malik atas 9 usulan perbaikan dokumen usang, lalu mulai Fase P1 (Inventaris `E:\LIBRARY DJ`, Backup, Library Spec v1). |
| 2026-12-17 | Antigravity (Gemini + `/semua`) | Bagian A (perbaikan 1-8) + Fase P1 DJ Environment | Terapkan perbaikan dokumen 1-8 (item 9 dilewati), pindah arsip Desktop ke `_ARSIP\`, commit lokal `AGENTS.md` & docs di `djlibandro` & `rekorbox to virtual dj`; tambah `AMD-006` (`E:\MAIN\LIBRARY DJ`); inventaris baca-saja `E:\MAIN\LIBRARY DJ` (425 file, 7,13 GB); H0 uji 10 GiB & backup `C:\backup\audio` SHA-256 425/425; tulis Library Spec v1 (`spec/`) + `.djlib\library.json` + `laporan\P1-inventaris.md`. | `validate_spec.py` 34/34 PASS, backup SHA-256 425/425 MATCH, diff `E:\MAIN\LIBRARY DJ` hanya +`.djlib\library.json`, `cek-panduan.ps1` 22/22 OK (EXIT 0). | Menunggu konfirmasi Malik: peran `FILE LAGU`, sisa ruang Poco X8 Pro (§17-R5), dan persetujuan Library Spec v1 sebelum mulai Fase P2. |
| 2026-12-17 | Antigravity (Gemini + `/semua`) | Fase P2 DJ Environment (`dj-hub`, `00_PUSAT_PANDUAN`, `E:\MAIN\LIBRARY DJ\_TOOLS`) | Tambah `AMD-007` (`scope.json`) & `AMD-008` (`FILE LAGU\_BARU`, `missing` lokal, `backup-audio`) + tabel telusur S1-S9 di `spec.md`; buat repo `dj-hub` (`libcore_py` v0.1.0 + CLI + `AGENTS.md`); buat 13 folder resmi P2 + `scope.json`/`devices.json` di `E:\MAIN\LIBRARY DJ`; kemas `dj-hub-lite.exe` & unduh `fpcalc.exe` 1.6.2 ke `_TOOLS\`; salin `KONTEKS-AI.md` ke `_TOOLS\`; tulis `laporan\P2-dj-hub.md`. | `dj-hub` 11/11 unit+spec PASS; uji 200 file `C:\dj-test` PASS (0 hilang/tertimpa, duplikat 20/20 = 100%, idempoten, rebuild identik); 426/426 file asli `E:\MAIN\LIBRARY DJ` SHA-256 utuh; `cek-panduan.ps1` EXIT 0. | Menunggu persetujuan Malik & sambungan USB Poco X8 Pro untuk mulai Fase P3. |
