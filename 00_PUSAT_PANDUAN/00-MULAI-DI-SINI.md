# 00 - MULAI DI SINI (Dashboard Pusat Panduan Malik)

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Halaman ini adalah peta utama semua aplikasi dan proyek Malik di PC, lengkap dengan versi, status, dan kondisi git.
2. Induk proyek aktif ada di `C:\08_VIBECODE_PROJECT` (SSD drive `D:` sudah dijual; seluruh path `D:\` lama hanya dicatat sebagai bukti sejarah).
3. Untuk mengirim konteks ke AI lain di chat baru, cukup kirim satu file: [KONTEKS-AI.md](KONTEKS-AI.md).

---

## Daftar Semua Aplikasi & Proyek

| Nama | Jenis | Path Lengkap | Versi | Status | Terakhir Diubah | Kondisi Git | Panduan |
|---|---|---|---|---|---|---|---|
| `djlibandro` | Android (Kotlin/Compose + `:libcore`) | `C:\08_VIBECODE_PROJECT\djlibandro` | `1.8.0` (build 31) | Aktif (P5 selesai) | 2026-12-17 | `main` lokal (belum push), 13 item untracked (bukti uji Poco) | [02-APP-djlibandro.md](02-APP-djlibandro.md) |
| `DJ Crate` | Desktop Windows (Python/pywebview) | `C:\08_VIBECODE_PROJECT\djlibandro\desktop` | `0.1.0` | Aktif / stabil | 2026-12-16 | Satu repo dengan `djlibandro` | [02-APP-dj-crate.md](02-APP-dj-crate.md) |
| `rekorbox to virtual dj` | Profil & skrip VDJ 2026 + djay Pro (FLX4) | `C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile` | Profil `2026-12-12` | Selesai fase P0-P10 & Q0-Q10 (tunggu tes fisik) | 2026-12-12 | `main` sinkron `origin/main`, 1 file untracked (`tests/results/run_20261212_195944.json`) | [02-APP-rekorbox-to-vdj.md](02-APP-rekorbox-to-vdj.md) |
| `arm` | Firmware FreeRTOS ESP32-S3 + 3D print (kuliah) | `C:\08_VIBECODE_PROJECT\arm` | Paket A (Core 3.3.12) | Selesai simulasi Wokwi (belum hardware) | BELUM DIKETAHUI (bukan repo git) | Bukan repo git | [02-APP-arm.md](02-APP-arm.md) |
| `DJLib` | Web (React + Express + SQLite) | Kode asli di `D:` hilang (SSD dijual) | BELUM DIKETAHUI | **Diarsipkan (kode hilang)**; hanya dokumen PRD/prompt di Antigravity | 2026-10-12 (dokumen) | Tidak ada di GitHub | [02-APP-djlib.md](02-APP-djlib.md) |
| `SCDL Exporter` | Desktop (Python + pywebview) | Kode asli di `D:` hilang (sejarah: `D:\08_VIBECODE_PROJECT\scdl-app\main.py`) | BELUM DIKETAHUI | **Diarsipkan (kode hilang)**; tidak ada salinan | BELUM DIKETAHUI | Tidak ada di GitHub | [02-APP-scdl-exporter.md](02-APP-scdl-exporter.md) |
| `PadDeck` | Desktop (Tauri/React) Launchpad Mini MK1 | Kode lokal di `D:` hilang; **kode penuh ada di GitHub privat** | `2.0.0` (GitHub) | Siap dipulihkan dari GitHub `maliksaputra123/PadDeck` | 2026-10-16 (GitHub) | Repo privat `main` (4.490 KB) | [02-APP-paddeck.md](02-APP-paddeck.md) |
| Skill `semua` | Master skill Antigravity global (11 modul) | `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua` | Build `2026-11-10` | Aktif dipakai global | 2026-11-10 | Bukan repo git | [02-APP-skill-semua.md](02-APP-skill-semua.md) |

---

## Folder Bukan Aplikasi / Arsip / Sisa (Tercatat, Belum Dihapus)

| Path | Isi / Peran | Catatan |
|---|---|---|
| `C:\djlibandro` | Salinan lama repo `djlibandro` (commit terakhir 2026-11-12) | **Arsip, dilarang dipakai.** 143 file berubah/terhapus lokal, `ahead 171`. Kerja hanya di `C:\08_VIBECODE_PROJECT\djlibandro`. |
| `C:\08_VIBECODE_PROJECT\rekordbox to djaypro` | Hanya 1 file prompt (`PROMPT_ULTIMATE_Autonomous_djayPro_Rekordbox7_FLX4.md`) | Kode djay Pro sebenarnya sudah ada di `rekorbox to virtual dj\djay\`. |
| `C:\08_VIBECODE_PROJECT\Sensor_Aliran_Air_Efek_Hall_1Slide.pptx` | File presentasi kuliah | Bukan proyek aplikasi. |
| `C:\backup` | `djlibandro-hp.apk`, `djlibandro_full_20261210-1655.zip`, folder `keystore\` | Arsip backup penting (jangan dihapus sembarangan). |
| `C:\Users\BAJAK-LAUT\Desktop\djlib_kirim_20261031-2031` (dan `.zip`) | Paket arsip audit `djlibandro` v1.6.0 (2026-10-31) | Nama foldernya `djlib_kirim`, tapi isinya sebenarnya snapshot `djlibandro` (bukan web app DJLib). |
| `C:\Users\BAJAK-LAUT\Desktop\paddeck-profiles-backup-20260930-1634` | Backup 12 file JSON profil PadDeck | Cadangan profil Launchpad. |
| `C:\Users\BAJAK-LAUT\Documents\ChatGPT\launchpad` | Folder git kosong tanpa commit | Sisa percobaan lama. |
| `C:\Users\BAJAK-LAUT\AppData\Local\djhub\slskd\` | Instalasi resmi `slskd 0.26.2` + `config\slskd.yml` + `incomplete\` (lokal, tidak disinkron) | Autostart tanpa jendela via `Startup\DJHub-Slskd.lnk`; Hub Watcher via `Startup\DJHub-Watcher.lnk`. |
| `C:\dj-share` | Folder kosong khusus `shares.directories` `slskd` (OPSI 2) | `E:\MAIN\LIBRARY DJ` tidak dibagikan ke Soulseek. |
| `C:\backup\vdj\20261217_p6_pre_v0` | Cadangan tambah-saja (`robocopy /E`) DB & konfigurasi VirtualDJ pra-V0 (`51` file, SHA-256 cocok) | Tanpa `license.dat` & `Drivers`/`Cache`; DB asli `%LOCALAPPDATA%\VirtualDJ\database.xml` utuh. |

---

## 5 Hal yang Butuh Perhatian Malik

| No | Hal yang Perlu Diperhatikan | Dampaknya | Rujukan |
|---|---|---|---|
| 1 | **SSD drive `D:` sudah dijual; `PadDeck` v2.0.0 selamat di GitHub** | `PadDeck` siap di-clone ulang dari GitHub privat `maliksaputra123/PadDeck`; `DJLib` hanya tersisa PRD/prompt, dan `SCDL Exporter` tidak ada salinan. | [02-APP-paddeck.md](02-APP-paddeck.md), [02-APP-djlib.md](02-APP-djlib.md), [02-APP-scdl-exporter.md](02-APP-scdl-exporter.md) |
| 2 | **Ada salinan lama `C:\djlibandro` di luar `08_VIBECODE_PROJECT`** | Berisi 143 file terhapus/berubah dari 2026-11-12; rawan salah buka folder dibanding folder asli `C:\08_VIBECODE_PROJECT\djlibandro`. | [02-APP-djlibandro.md](02-APP-djlibandro.md) |
| 3 | **Dokumen `djlibandro` masih punya info usang & bertentangan** | `ACUAN.md` baris 4 masih menulis "BPM/key" padahal baris 19 meniadakannya; `RISIKO.md` dan `KEPUTUSAN-MENUNGGU.md` masih menyebut J7 Prime sebagai target aktif. | [05-DOKUMEN-USANG.md](05-DOKUMEN-USANG.md) |
| 4 | **GitHub Release `v1.6.4` `djlibandro` & tes fisik FLX4 belum final** | Build `v1.6.4` sudah lulus di Poco X8 Pro namun belum dirilis ke GitHub; profil VDJ & djay Pro menunggu 1x tes fisik tombol di DDJ-FLX4. | [02-APP-djlibandro.md](02-APP-djlibandro.md), [02-APP-rekorbox-to-vdj.md](02-APP-rekorbox-to-vdj.md) |
| 5 | **Persiapan sebelum proyek DJ Environment** | Perlu kepastian folder induk musik (`E:\LIBRARY DJ` vs lokasi baru), status `SCDL Exporter`, dan persetujuan menambah Aturan Penutup Sesi ke skill `semua`. | [06-RENCANA-DJ-ENVIRONMENT.md](06-RENCANA-DJ-ENVIRONMENT.md), [03-KEPUTUSAN-DAN-ATURAN.md](03-KEPUTUSAN-DAN-ATURAN.md) |

---

## Navigasi Semua Dokumen di Pusat Panduan

| File | Kegunaan |
|---|---|
| [KONTEKS-AI.md](KONTEKS-AI.md) | File tunggal siap kirim ke AI lain di chat baru |
| [01-PETA-HUBUNGAN.md](01-PETA-HUBUNGAN.md) | Hubungan antar aplikasi (yang sudah ada vs rencana DJ Environment) |
| [03-KEPUTUSAN-DAN-ATURAN.md](03-KEPUTUSAN-DAN-ATURAN.md) | Aturan lintas aplikasi + Aturan Penutup Sesi + usulan untuk skill `semua` |
| [04-CARA-MEMANTAU.md](04-CARA-MEMANTAU.md) | Checklist rutin mingguan / sebelum rilis |
| [05-DOKUMEN-USANG.md](05-DOKUMEN-USANG.md) | Daftar dokumen usang/bertentangan + saran perbaikan |
| [06-RENCANA-DJ-ENVIRONMENT.md](06-RENCANA-DJ-ENVIRONMENT.md) | Ringkasan tahap 0-8 proyek DJ Environment |
| [07-KAMUS-ISTILAH.md](07-KAMUS-ISTILAH.md) | Kamus istilah teknis dengan bahasa sederhana |
| [08-RIWAYAT-VERSI.md](08-RIWAYAT-VERSI.md) | Garis waktu rilis dan versi tiap aplikasi |
| [CATATAN-SESI.md](CATATAN-SESI.md) | Log 1 baris per sesi kerja |
| [cek-panduan.ps1](cek-panduan.ps1) | Skrip PowerShell hanya-baca (PRD §16: cek freshness commit, rahasia, path, ukuran <= 25 KB) |
| [build-konteks.py](build-konteks.py) | Skrip Python pembangun `KONTEKS-AI.md` v2 otomatis dari `kartu\*.md`, `CATATAN-SESI.md`, dan `git` |
| [PRD/dj-environment-prd.md](PRD/dj-environment-prd.md) | PRD v2.0 FINAL proyek DJ Environment (sumber kebenaran §18) |
| [kartu/](kartu/djlibandro.md) | Folder kartu fakta per aplikasi sumber `build-konteks.py` |
| [spec/README.md](spec/README.md) | Library Spec v1 (`spec.md`, 4 JSON Schema, 5 fixtures, `validate_spec.py` 34/34 PASS) |
| [laporan/P1-inventaris.md](laporan/P1-inventaris.md) | Laporan lengkap Fase P1 (inventaris `E:\MAIN\LIBRARY DJ`, H0 10 GB, backup SHA-256 425/425) |
| [laporan/P2-dj-hub.md](laporan/P2-dj-hub.md) | Laporan lengkap Fase P2 (`dj-hub` v0.1.0, 11/11 unit+spec, 200-file test `C:\dj-test`, `_TOOLS\dj-hub-lite`) |
| [laporan/P5-soulseek.md](laporan/P5-soulseek.md) | Laporan lengkap Fase P5 (`slskd 0.26.2`, S0, `djlibandro` v1.8.0 b31, Hub Watcher, E2E SHA-256 2/2 MATCH) |
| [laporan/P6-virtualdj.md](laporan/P6-virtualdj.md) | Laporan lengkap Fase P6 (backup DB VDJ, V0 22 lagu, V1 salinan, `exporters/vdj`, AMD-017/018, checklist tes fisik Malik) |
| [PANDUAN-MULAI-DARI-NOL.md](PANDUAN-MULAI-DARI-NOL.md) | Pasang dari nol di PC & HP (urutan, Setup check di Library Hub, Save & Test di HP, arti warna) |
| [laporan/A1-audit-integrasi-publik.md](laporan/A1-audit-integrasi-publik.md) | Audit "siap publik" seluruh integrasi + rencana prioritas + hasil gelombang 1 |
| [laporan/R1-riset-saran-improvement.md](laporan/R1-riset-saran-improvement.md) | Riset saran improvement jangka panjang + kompatibilitas CDJ club (prioritas dampak vs usaha, dengan sumber) |
| [PANDUAN-CDJ.md](PANDUAN-CDJ.md) | Bawa lagu ke CDJ club: format USB per model CDJ, cek "siap club", ekspor VirtualDJ/djay, hasil uji djay OneLibrary |
| [PANDUAN-BACKUP-KETIGA.md](PANDUAN-BACKUP-KETIGA.md) | Salinan ketiga di luar rumah (HDD kedua) + backup database VirtualDJ & djay mingguan |
| [PANDUAN-VIRTUALDJ.md](PANDUAN-VIRTUALDJ.md) | Panduan pengguna VirtualDJ 2026 (buka library, atur `stemsSavedFolder` ke `_STEMS`, pakai crate & MyTag, eject aman) |
