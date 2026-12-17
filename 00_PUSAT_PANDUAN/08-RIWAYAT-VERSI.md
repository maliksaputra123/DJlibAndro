# 08 - Riwayat Versi & Rilis Semua Aplikasi

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Dokumen ini merangkum garis waktu versi/rilis setiap aplikasi Malik berdasarkan `CHANGELOG.md`, `LOG-SESI.md`, git tag, dan `profile.json`.
2. Sumber utama yang lengkap saat ini ada di `djlibandro`, `DJ Crate`, dan `rekorbox to virtual dj`.
3. Aplikasi yang berada di drive `D:` (tidak terpasang) hanya mencantumkan versi yang punya bukti file di PC ini.

---

## 1. `djlibandro` (Android)

Sumber: `C:\08_VIBECODE_PROJECT\djlibandro\CHANGELOG.md`, `docs/LOG-SESI.md`, dan `git tag`.

| Versi | Build (`versionCode`) | Tanggal | Git Tag | Ringkasan Perubahan |
|---|---|---|---|---|
| `1.6.4` | `29` | 2026-12-16 | Belum di-tag (tunggu izin Malik) | Animasi UI & micro-interaction 120 Hz Poco X8 Pro (`Motion.kt`, swipe MiniPlayer, 425/425 unit test lulus, 0 regresi scroll 1.770 lagu). |
| `1.6.3` | `28` | 2026-12-16 | `v1.6.3` | UI audit & polish Poco X8 Pro, wrap tombol Queue pada font 2.0x, 419/419 unit test lulus, Monkey 15k event 0 crash. |
| `1.6.2` | BELUM DICEK | 2026-12-xx | `v1.6.2` | Tercatat di `git tag` (`v1.6.2`); tidak ada entri terpisah di `CHANGELOG.md`. |
| `1.6.0-rc` | `24` | 2026-11-11 | - | Pengerasan Siklus 4 (keamanan `LinkValidator` anti-SSRF, `PlaybackService` `exported="false"`, lint Compose). |
| `1.6.0` | `22` | 2026-10-30 | - | Shuffle gaya Spotify, Emulator Lab, Gate Gaps G1-G7. |
| `1.0.0` | - | 2026-10-29 | - | Rilis lengkap awal + audit A7 & polish komersial. |
| `0.1.0` | - | 2026-10-27 | - | Rilis awal fitur inti SoundCloud likes + Room DB + MyTag. |

---

## 2. `DJ Crate` (Desktop Windows, di dalam repo `djlibandro\desktop`)

Sumber: `desktop/app/__init__.py`, `desktop/README.md`, `docs/LOG-SESI.md`.

| Versi | Tanggal | Ringkasan Perubahan |
|---|---|---|
| `0.1.0` (polish 2026-12-16) | 2026-12-16 | Tambahan micro-interaction desktop, 63 tes lulus (`OK, skipped=1`), build ulang `DJCrate.exe` (`40.24 MB`). |
| `0.1.0` (hardening W7) | 2026-11-11 | Tambahan CSP ketat anti-XSS di WebView2, validasi URL & kedalaman JSON, uji `hostile.djcrate` lulus. |
| `0.1.0` (awal) | 2026-10-27 | Rilis pertama pendamping desktop `.djcrate` v1, tema Apple Music dark, PyInstaller `DJCrate.exe` (`40.21 MB`). |

---

## 3. `rekorbox to virtual dj` (Profil VirtualDJ 2026 + djay Pro untuk DDJ-FLX4)

Sumber: `profile.json`, `docs/STATUS.md`, `docs/TEST_REPORT.md`, `docs/djay/TEST_REPORT_DJAY.md`, `git log`.

| Rilis / Milestone | Tanggal | Commit | Ringkasan |
|---|---|---|---|
| Fase P0-P10 (VirtualDJ 2026 b9644) | 2026-12-12 | `2456d88` | 54/54 settings cocok (100%), 8 halaman pad FLX4 1-indexed terkalibrasi, 3x regresi 50 kasus (`0 FAIL`, `0 FLAKY`). |
| Fase Q0-Q10 (djay Pro) | 2026-12-12 | `4623a0f` | 19/19 settings cocok, remap D1 Beat Jump Stems sesuai `stem_ultimate.csv`, 3x regresi 37 kasus (`0 FAIL`, `0 FLAKY`). |

---

## 4. Proyek & Alat Lain

| Aplikasi | Versi Tercatat | Tanggal | Sumber Bukti |
|---|---|---|---|
| `arm` (Tubes Robot Arm ESP32-S3) | Paket A (Arduino-ESP32 Core `3.3.12`) | BELUM DIKETAHUI (bukan git) | `arm/firmware/docs/README_FIRMWARE.md:8`, `TEST_REPORT.md:1-20` (13/13 kriteria Wokwi lulus). |
| `PadDeck` | `0.1.0` | BELUM DIKETAHUI | Nama installer `E:\paddeck_0.1.0_x64-setup.exe` (kode sumber di drive `D:` tidak terpasang). |
| `DJLib` | BELUM DIKETAHUI | BELUM DIKETAHUI | Kode sumber tidak ditemukan di PC ini (drive `D:` tidak terpasang). |
| `SCDL Exporter` | BELUM DIKETAHUI | BELUM DIKETAHUI | Kode sumber tidak ditemukan di PC ini (drive `D:` tidak terpasang). |
| Skill `semua` | Build `2026-11-10` (11 modul) | 2026-11-10 | `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\MODULES.lock.md:3`. |
