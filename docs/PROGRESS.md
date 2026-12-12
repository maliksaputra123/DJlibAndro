# Progress Eksekusi Otonom (`PROGRESS.md`)

**Proyek:** VirtualDJ 2026 (b9644) Semirip Rekordbox 7 + DDJ-FLX4  
**Mode:** Otonom (P0 sampai P10)  
**Terakhir diperbarui:** 2026-12-12

---

## Ringkasan Fase

| Fase | Nama | Status | Commit Lokal | Backup VDJ Terkait |
|---|---|---|---|---|
| **P0** | Persiapan | **SELESAI** | `c1feac3` | `Documents\VDJ-Backups\pageindex_2026-12-12_174454` (pra-sesi) |
| **P1** | Koreksi nilai profil | **SELESAI** | `a5fe1d4` | `Documents\VDJ-Backups\2026-12-12_175825` |
| **P2** | Studi kelayakan emulator FLX4 & oracle | **STOP (Kondisi STOP #5 & #2)** | `2747cd6`, `aae288c` *(+ perbaikan rollback & feasibility doc)* | `Documents\VDJ-Backups\2026-12-12_175825` |
| **P3** | Harness uji (`tests\`) | BELUM | — | — |
| **P4** | Kalibrasi dan layout pad | BELUM | — | — |
| **P5** | Paritas fungsi tombol | BELUM | — | — |
| **P6** | Paritas setting, shortcut, skin & library | BELUM | — | — |
| **P7** | Riset migrasi library Rekordbox | BELUM | — | — |
| **P8** | Regresi penuh (3x berturut-turut) | BELUM | — | — |
| **P9** | Pembersihan dan keamanan + Push | BELUM | — | — |
| **P10** | Serah terima (`CHECKLIST_TES_AKHIR.md`) | BELUM | — | — |

---

## Catatan Fase P0 (Persiapan)
- **VirtualDJ Home:** `%LOCALAPPDATA%\VirtualDJ` (`build 9644`, `license.dat` terdeteksi).
- **Proses VirtualDJ:** Sempat berjalan (PID 21496), telah ditutup dengan aman sebelum pemeriksaan rollback.
- **Rollback `-WhatIf`:** Valid, menunjuk ke backup terakhir `Documents\VDJ-Backups\pageindex_2026-12-12_174454`.
- **Deteksi Hardware Fisik FLX4:** **DDJ-FLX4 FISIK TERDETEKSI AKTIF** (`MidiEndpoint: DDJ-FLX4`, `MEDIA: DDJ-FLX4`, `AudioEndpoint: Line (2- DDJ-FLX4)`). Sesuai aturan P0, **emulator MIDI dengan nama `DDJ-FLX4` TIDAK BOLEH dijalankan bersamaan** untuk menghindari konflik perangkat. Di Fase P2 kita akan mengikuti **jalur cadangan P2** (Network Control VDJScript oracle + screenshot/OCR + riset MIDI map dari sumber yang tersedia, dan menandai kontrol yang memerlukan penekanan fisik FLX4 sebagai `UNVERIFIABLE` untuk `CHECKLIST_TES_AKHIR.md`).
- **Keamanan:** `.gitignore` diperbarui untuk `artifacts/` dan `.venv/`; `Check-Secrets.ps1` diperluas (file gambar di luar `reference/`, bearer token, nama pengguna Windows, path lokal, dan verifikasi `artifacts/`/`.venv/` tidak ter-track Git).
- **Repo GitHub:** Terverifikasi `PRIVATE` (`maliksaputra123/vdj-rekordbox7-flx4`).

---

## Catatan Fase P1 (Koreksi Nilai Profil)
- **Backup otomatis:** `Documents\VDJ-Backups\2026-12-12_175825` (termasuk `settings.xml`, `Mappers`, `Pads`, `Skins`, `license.dat`).
- **Perubahan diterapkan ke `settings.keep.json` & `settings.xml`:** `crossfaderCurve=Scratch`, `keyDisplay=Harmonic`, `pitchRange=12.0`, `rhythmZoom=0.218750`, `historyDelay=60`, `equalizerFrequencySpread=Default`, `coloredWaveformsDynamicStems=no`, `useKeyFromTag=no`, `setTagsAuto=no`, `stemsRealtimeSeparation=Prepared` (`modified="yes"`), `autoBPMMatch=smart` (`modified="yes"`), `skin=RB7 Performance:skin`; kunci kondisi-sesi `effects` & `loopDefault` dihapus dari profil portabel (didokumentasikan di `docs/CHANGES.md`).
- **Verifikasi read-back:** `0` selisih dari `54` kunci terkelola; `settings.xml` valid XML; `Check-Secrets.ps1` BERSIH.

---

## Catatan Fase P2 — BERHENTI PADA KONDISI STOP (#5 & #2)
- **Yang sudah selesai di P2 sebelum STOP:**
  - `.venv` Python 3.14.7 dibuat di `<proyek>\.venv` dengan paket whitelist (`requests`, `pillow`, `numpy`, `soundfile`, `pygetwindow`, `mss`, `pywinauto`, `opencv-python`, `mido`).
  - `tests/flx4_midi_map.json` dibuat dari Mixxx `Pioneer-DDJ-FLX4.midi.xml` (`281` input, `112` LED output; seluruh entri ditandai `mixxx_secondary_only` karena PDF resmi Pioneer/AlphaTheta terblokir HTTP 403).
  - Trek uji sintetik dibuat di `artifacts\testtracks\test_click_120bpm_2min.wav` & `test_click_128bpm_2min.wav` (gitignored).
  - `tests/vdj_window.py` dibuat untuk membuka, menangkap **hanya jendela VirtualDJ** via Win32 `PrintWindow` (bukan seluruh layar), dan menutup VirtualDJ dengan aman.
  - DDJ-FLX4 fisik tetap terdeteksi aktif, sehingga emulator `loopMIDI` tidak dijalankan (jalur cadangan P2e).
- **Penyebab STOP (Bagian 3 — Kondisi STOP #5 & #2):**
  1. Saat VirtualDJ diluncurkan pada uji P2 (`artifacts\screens\p2_vdj_launch_check.png`), bilah atas VirtualDJ menampilkan **`NOT LOGGED IN`** (tidak ada sesi login/otorisasi aktif).
  2. File `license.dat` yang terdeteksi ada di `%LOCALAPPDATA%\VirtualDJ` pada Fase P0 (dan ter-backup utuh di `Documents\VDJ-Backups\2026-12-12_175825\license.dat` sebelum VirtualDJ dibuka) **tidak lagi ada** di `%LOCALAPPDATA%\VirtualDJ` setelah VirtualDJ diluncurkan dan ditutup (VirtualDJ menghapus/membatalkannya sendiri saat start; tidak disentuh oleh skrip profil).
  3. Extension resmi **Network Control** (yang wajib dipasang di P2c lewat `Config > Extensions > Effects > Other`) mensyaratkan **lisensi Pro aktif** dan login akun VirtualDJ.
  4. Sesuai aturan keras Bagian 3: dilarang menyentuh/memodifikasi `license.dat` atau kredensial, dan **WAJIB STOP** bila **(5) lisensi VirtualDJ tidak terdeteksi** atau **(2) butuh kredensial**.
- **Langkah lanjut setelah user login ulang:**
  1. Buka VirtualDJ, login akun berlisensi Pro di `Settings > Licenses`, dan pasang extension resmi **Network Control** (`Settings > Extensions > Effects > Other > Network Control`) — atau cukup login ulang lalu lanjutkan sesi otonom dari Fase P2c.
  2. Pastikan `settings.xml` tetap utuh (`0` selisih terhadap `settings.keep.json`, sudah terverifikasi sebelum STOP).

