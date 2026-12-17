# 02 - Panduan Aplikasi: `DJ Crate` (Desktop Windows)

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Aplikasi desktop Windows pendamping `djlibandro` untuk mengimpor file `.djcrate` dari HP, melihat tag lagu, menyalin tag ke Rekordbox, dan membuka banyak link download sekaligus di browser.
2. Hidup di subfolder `desktop/` di dalam repo `djlibandro` (satu repositori GitHub).
3. Versi sekarang `0.1.0`, stabil, dark mode only (Apple Music dark), sudah dikemas menjadi `DJCrate.exe` portabel (`40.24 MB`).

---

## Ringkasan Fakta Utama

| Bidang | Fakta Terverifikasi | Sumber |
|---|---|---|
| Tujuan | Mempercepat proses unduh lagu dan salin MyTag di PC dari file `.djcrate` v1 yang diekspor dari `djlibandro` di HP. | `desktop/ACUAN.md:15-23`, `desktop/README.md:3` |
| Path lengkap | `C:\08_VIBECODE_PROJECT\djlibandro\desktop` | Scan disk 2026-12-17 |
| Bahasa / teknologi | Python (teruji di 3.14.7; di PC sekarang terpasang Python 3.13.18), `pywebview==6.2.1` (Microsoft Edge WebView2), HTML5 + CSS3 + Vanilla JS, kemasan PyInstaller. | `desktop/ACUAN.md:7-11`, `desktop/README.md:6-9` |
| Versi sekarang | `0.1.0` (`VERSION = "0.1.0"`). | `desktop/app/__init__.py:2`, `desktop/README.md:1` |
| Repo GitHub + branch | Satu repo dengan `djlibandro`: `https://github.com/maliksaputra123/DJlibAndro` (`main`). | `desktop/ACUAN.md:12` |
| Kondisi git (awal sesi) | Mengikuti repo `djlibandro` (`## main...origin/main`, tidak ada file `desktop/` yang kotor). | `git status --porcelain=v1 -b` |
| Status | **Aktif / stabil** (63 tes lulus dan `DJCrate.exe` dibangun ulang pada 2026-12-16). | `djlibandro/docs/LOG-SESI.md:1495,1501` |

---

## 5 Commit Terakhir yang Menyentuh `DJ Crate` / Repo Induk

| Hash | Tanggal | Pesan Commit |
|---|---|---|
| `bb43803` | 2026-12-16 | `feat(anim): v1.6.4 Poco 120Hz motion tokens, micro-interactions, and recomposition fixes` (termasuk micro-interaction Desktop `DJ Crate`, lihat `ACUAN.md:7`) |
| `21e3781` | 2026-11-11 | `AU-SEC-1` (penambahan CSP ketat anti-XSS WebView2 dan validasi URL/JSON di `desktop/`, lihat `docs/RISIKO.md:11`) |
| `1764128` | 2026-10-27 | `D2-R1: Dukungan crate id 0, sinkronisasi state RLock, chip ellipsis inline-block, dan debounce copy tags` |
| `e5a50bf` | 2026-10-27 | `D2-P6: Kemasan ulang DJ Crate v0.1.0 dan pembaruan dokumentasi` |
| `5de016f` | 2026-10-27 | `D2-P5: Pengujian thread pekerja Api asli, skipTest t5_tagged, dan skrip validasi e2e batch open` |

---

## Cara Menjalankan, Build, dan Test (Dari Dokumen, Tidak Dijalankan di Sesi Ini)

| Kebutuhan | Perintah (dari `C:\08_VIBECODE_PROJECT\djlibandro\desktop`) | Sumber |
|---|---|---|
| Pasang dependensi | `pip install -r requirements.txt` | `desktop/README.md:14` |
| Jalankan dari kode sumber | `python app/main.py` | `desktop/README.md:18` |
| Jalankan versi jadi (`.exe`) | `.\dist\DJCrate\DJCrate.exe` | `desktop/README.md:24` |
| Kemas ulang dengan PyInstaller | `powershell -ExecutionPolicy Bypass -File build.ps1` | `desktop/README.md:29` |
| Jalankan semua unit test | `python -m unittest discover -s tests -v` | `desktop/README.md:35` |

---

## Hasil Tes Terakhir yang Tercatat

| Tanggal | Ringkasan Hasil | Sumber |
|---|---|---|
| 2026-12-16 | `63` tes lulus (`OK, skipped=1`), termasuk uji keamanan CSP & WebView2 dengan `hostile.djcrate` (`0` eksekusi XSS/API call). Build `desktop/build.ps1` lulus menghasilkan `DJCrate.exe` (`40.24 MB`). | `djlibandro/docs/LOG-SESI.md:1495,1501`, `djlibandro/docs/RISIKO.md:11` |

---

## Layar, Fitur, Data Penting, dan Ketergantungan

| Aspek | Detail | Sumber |
|---|---|---|
| Fitur utama | Impor `.djcrate` v1 (tombol Import / drag-and-drop / `Ctrl+O`), validasi ketat (maks 10 MB, maks 5.000 lagu, hanya `http/https`), daftar lagu + chip MyTag + status link, tombol **Open all links** (jeda 300 ms, konfirmasi jika > 25 link), dan tombol **Copy tags** per baris untuk Rekordbox My Tag. | `desktop/ACUAN.md:15-23` |
| Data penting & lokasi | Crate tersimpan di `%APPDATA%\djcrate\crates\<crate.id>.djcrate` (`C:\Users\BAJAK-LAUT\AppData\Roaming\djcrate`), riwayat link terbuka di `%APPDATA%\djcrate\state.json`. | `desktop/ACUAN.md:19-20`, scan AppData 2026-12-17 |
| Dokumen yang ada | `desktop/ACUAN.md`, `desktop/README.md`, bukti uji di `desktop/evidence/2026-10-29/`. | Scan folder 2026-12-17 |
| Ketergantungan | Menerima file `.djcrate` v1 dari `djlibandro` (HP). Membutuhkan Microsoft Edge WebView2 Runtime di Windows 10/11. | `desktop/ACUAN.md:9,15`, `djlibandro/docs/RISIKO.md:22` |

---

## Keputusan Penting & Masalah yang Diketahui

| Kategori | Isi | Sumber |
|---|---|---|
| Keputusan penting | (1) Dark mode eksklusif Apple Music (paritas 1:1 dengan HP, tanpa tema terang). (2) Kemasan portabel + generator shortcut PowerShell. (3) CSP ketat anti-XSS di WebView2. | `djlibandro/docs/KEPUTUSAN.md:15-16`, `RISIKO.md:11` |
| Masalah yang diketahui | (1) Bergantung pada Edge WebView2 Runtime (sudah dimitigasi dengan pesan ramah bila runtime hilang). (2) Versi Python di dokumen tertulis `3.14.7`, sementara Python aktif di PC saat dicek 2026-12-17 adalah `3.13.18` (tidak berdampak pada `.exe`, perlu diingat bila menjalankan dari source). | `djlibandro/docs/RISIKO.md:22`, `desktop/ACUAN.md:8`, cek `python --version` 2026-12-17 |
