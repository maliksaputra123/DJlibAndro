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
| **P2** | Studi kelayakan emulator FLX4 & oracle | **SELESAI (Jalur Cadangan P2e)** | `2747cd6`, `aae288c`, `67a407f`, `14f1880` | `Documents\VDJ-Backups\2026-12-12_175825` |
| **P3** | Harness uji (`tests\`) | **STOP (Kondisi STOP #5 saat relaunch VDJ)** | *(commit P3 checkpoint)* | `Documents\VDJ-Backups\2026-12-12_175825` |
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

## Catatan Fase P2 — SELESAI (Jalur Cadangan P2e)
- **Verifikasi Lisensi (P2c):**
  - Tangkapan layar jendela utama VirtualDJ (`artifacts\screens\p2c_license_verify_main.png`, setelah perbaikan filter PID ketat di `tests/vdj_window.py`) membuktikan **`NOT LOGGED IN` sudah hilang**.
  - `Settings > Licenses` menunjukkan centang hijau aktif pada **VDJ PRO** (`VDJ Infinity license`). Tangkapan layar tab Licenses langsung dihapus demi privasi; `license.dat` tidak disentuh.
- **Verifikasi Perangkat MIDI (P2b):**
  - Pengecekan WinMM (`IN[0]: DDJ-FLX4`, `OUT[1]: DDJ-FLX4`), PnP (`USB\VID_2B73&PID_0045`, `Present=True`, `Status=OK`), dan VirtualDJ `Settings > Controllers` (`Pioneer DDJ-FLX4` aktif) menunjukkan **DDJ-FLX4 fisik masih tercolok di USB**.
  - Sesuai aturan keras P0/P2b, emulator `loopMIDI` bernama `DDJ-FLX4` tidak dijalankan agar tidak terjadi konflik perangkat.
- **Verifikasi Network Control (P2c):**
  - Tab `Settings > Extensions` tetap `Loading...` karena ada aturan Windows Firewall keluar aktif `virtual dj internet block` pada `virtualdj.exe` (tidak disentuh sesuai larangan Bagian 3).
  - Beralih ke **Oracle Cadangan** (P2c/P2e): `PrintWindow` (PID-filtered) + OpenCV/analisis visual + `settings.xml` read-back + simulasi keyboard + inspeksi read-only UI `Controllers > Edit mapping`.
- **Sumber MIDI (P2a):** `reference\pioneer\` tidak ada; tetap memakai `tests/flx4_midi_map.json` (Mixxx) dengan seluruh entri ditandai `mixxx_secondary_only` (belum terverifikasi resmi).
- **Trek Uji (P2d):** `artifacts\testtracks\test_click_120bpm_2min.wav` & `test_click_128bpm_2min.wav` siap.
- **Langkah berikutnya:** Fase P3 (Harness uji `tests\cases.json` + `tests\run_all.py`).

---

## Catatan Fase P3 — BERHENTI PADA KONDISI STOP #5 (Lisensi Hilang Saat Relaunch VDJ)
- **Yang sudah selesai di P3:**
  - `tests/build_cases.py` + `tests/cases.json` (`50` kasus uji L0–L3 berbasis `docs/FLX4_RB_CONTROLS.md` dan `tests/flx4_midi_map.json`).
  - `tests/run_all.py` (runner otomatis: buka VDJ, tangkap jendela via `PrintWindow` PID-filtered, uji shortcut `SPACE`, tutup VDJ, read-back `settings.xml` vs `settings.keep.json`, audit XML Pads & Keyboard, tulis hasil ke `tests/results/<run-id>.json`).
  - Eksekusi perdana `run_20261212_181758`: `32 PASS`, `4 DEVIATION_OK` (D1), `12 UNVERIFIABLE` (hardware fisik), **`2 FAIL`**:
    1. **`L0-07` (`FAIL` — pemicu STOP #5):** `license_dat_present: False` dan `artifacts\screens\run_20261212_181758_main.png` kembali menampilkan **`NOT LOGGED IN`**.
    2. **`L0-03` (`FAIL` — minor fokus input):** simulasi tombol `SPACE` menghasilkan `diff_ratio_on: 0.0005` (karena jendela VDJ belum menerima fokus keyboard / cursor sedang di kotak pencarian; perlu diperbaiki setelah STOP #5 selesai).
  - `L0-04` & `L0-05` **PASS**: `settings.xml` valid XML dengan **`0` selisih** terhadap seluruh `54` kunci terkelola di `settings.keep.json`, dan `setTagsAuto=no` (`modified="yes"`).
- **Diagnosis Kritis Penyebab STOP #5 (berulang setiap VDJ direstart):**
  1. Pada awal sesi ini (`p2c_license_verify_main.png`, saat VDJ masih terbuka dari login user), `NOT LOGGED IN` hilang, `Settings > Licenses` menampilkan centang hijau **VDJ PRO** (`VDJ Infinity license`), dan `license.dat` ada.
  2. Segera setelah VirtualDJ ditutup (`close_vdj()`) dan dibuka ulang via `C:\Program Files\Atomix\Virtual DJ\virtualdj.exe`, VirtualDJ sendiri menghapus/membatalkan `license.dat` dan menampilkan **`NOT LOGGED IN`** (`run_20261212_181758_main.png`). Skrip kita sama sekali tidak menyentuh `license.dat`.
  3. Pemeriksaan *read-only* Windows Firewall menemukan aturan keluar aktif: **`virtual dj internet block`** (`Outbound`, `Block`, `Enabled=True` untuk `%ProgramFiles%\Atomix\Virtual DJ\virtualdj.exe`). Aturan ini juga membuat tab `Settings > Extensions` terus `Loading...` sehingga extension **Network Control** tidak bisa diunduh lewat UI VirtualDJ. (Aturan firewall tidak disentuh sesuai larangan keras Bagian 3.)
  4. Selain itu, **DDJ-FLX4 fisik masih terdeteksi aktif di USB** (`USB\VID_2B73&PID_0045`, `Present=True`, WinMM `IN[0]/OUT[1]: DDJ-FLX4`, `Settings > Controllers: Pioneer DDJ-FLX4`), sehingga `loopMIDI` bernama `DDJ-FLX4` belum bisa dijalankan tanpa konflik.
- **Prasyarat dari user sebelum lanjut dari P3 ke P10:**
  1. Cek aturan Windows Firewall **`virtual dj internet block`** (jika memang sengaja dibuat, putuskan apakah mau dibuka sementara agar login VDJ bertahan saat restart & extension **Network Control** bisa diunduh) lalu login ulang VDJ Pro dan pastikan lisensi **bertahan setelah VirtualDJ ditutup dan dibuka ulang 1x**.
  2. Cabut kabel USB **DDJ-FLX4** jika ingin jalur emulator `loopMIDI` (pastikan hilang dari Device Manager / MIDI devices), atau beri tahu bila memang ingin tetap di jalur cadangan P2e dengan FLX4 tercolok.

