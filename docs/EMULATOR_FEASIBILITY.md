# Studi Kelayakan Emulator DDJ-FLX4 & Oracle (`EMULATOR_FEASIBILITY.md`)

**Tanggal:** 2026-12-12  
**Target VirtualDJ:** VirtualDJ 2026 (b9644)  
**Controller Target:** Pioneer DJ / AlphaTheta DDJ-FLX4 (`PIFLX4`)  
**Status Fase P2:** **BERHENTI DI P2c (Kondisi STOP #5 & #2 — lisensi VirtualDJ tidak terdeteksi / `NOT LOGGED IN`)**

---

## Ringkasan Keputusan P2

| Sub-fase | Status | Hasil / Temuan Utama |
|---|---|---|
| **P2a — Sumber pesan MIDI** | **SELESAI (sekunder)** | `tests/flx4_midi_map.json` dihasilkan (`281` input MIDI, `112` LED output) dari Mixxx `Pioneer-DDJ-FLX4.midi.xml`. PDF resmi Pioneer/AlphaTheta terblokir Cloudflare HTTP 403; seluruh entri ditandai jujur `"source": "mixxx_secondary_only"`. |
| **P2b — Perangkat MIDI virtual** | **DILEWATI (jalur cadangan)** | Controller **DDJ-FLX4 fisik terdeteksi aktif** (`MidiEndpoint: DDJ-FLX4`, `AudioEndpoint: Line (2- DDJ-FLX4)`). Sesuai aturan P0, `loopMIDI` bernama `DDJ-FLX4` **tidak boleh** dijalankan bersamaan (konflik nama perangkat). |
| **P2c — Oracle status (Network Control)** | **TERBLOKIR (STOP #5 & #2)** | Saat VirtualDJ dibuka untuk verifikasi (`artifacts\screens\p2_vdj_launch_check.png`), bilah atas menampilkan **`NOT LOGGED IN`** dan `license.dat` tidak ada di `%LOCALAPPDATA%\VirtualDJ` setelah start. Extension resmi **Network Control** mensyaratkan lisensi Pro aktif. |
| **P2d — Trek uji sintetik** | **SELESAI** | `tests/generate_test_tracks.py` menghasilkan `test_click_120bpm_2min.wav` dan `test_click_128bpm_2min.wav` (2 menit, 44.1 kHz stereo PCM_16, aksen downbeat + low sine bed) di `artifacts\testtracks\` (gitignored). |
| **P2e — Keputusan jalur uji** | **JALUR CADANGAN** | Karena DDJ-FLX4 fisik aktif, setelah user login ulang lisensi Pro & memasang Network Control, eksekusi otonom berlanjut melalui **jalur cadangan P2e** (Network Control `/query` & `/execute` VDJScript + tangkapan jendela VDJ via Win32 `PrintWindow` / OCR), sedangkan tombol fisik yang tidak bisa distimulasi tanpa tekanan tangan ditandai `UNVERIFIABLE` untuk `docs/CHECKLIST_TES_AKHIR.md`. |

---

## Detail Temuan per Sub-fase

### P2a. Sumber Pesan MIDI (`tests/flx4_midi_map.json`)
- **Sumber primer (Pioneer/AlphaTheta PDF):** Unduhan otomatis `DDJ-FLX4_MIDI_message_list` terblokir Cloudflare HTTP 403.
- **Sumber pembanding (Mixxx):** `research/raw/mixxx_flx4.midi.xml` diproses oleh `tests/build_midi_map.py` (hanya fakta nomor pesan MIDI, tanpa menyalin kode) menghasilkan `tests/flx4_midi_map.json`:
  - `281` entri input MIDI (tombol normal/Shift, fader, knob, jog, pad).
  - `112` entri output LED MIDI.
  - Setiap entri secara eksplisit memiliki `"source": "mixxx_secondary_only"`.

### P2b. Perangkat MIDI Virtual & Deteksi Hardware Fisik
- Pada P0 dan P2, perangkat fisik DDJ-FLX4 terdeteksi aktif di Windows PnP (`MidiEndpoint: DDJ-FLX4`, `MEDIA: DDJ-FLX4`, `AudioEndpoint: Line (2- DDJ-FLX4)`).
- Menjalankan emulator `loopMIDI` dengan nama `DDJ-FLX4` bersamaan dengan hardware fisik melanggar aturan keras P0 (risiko konflik perangkat/driver).
- Jika pada sesi lanjutan user mencabut kabel USB DDJ-FLX4 sementara, `loopMIDI` (dengan relay Python `mido` pemisah arah untuk mencegah loopback LED) dapat diaktifkan kembali.

### P2c. Oracle Status & Penyebab STOP (#5 & #2)
- Helper tangkapan layar `tests/vdj_window.py` terverifikasi menangkap **hanya jendela VirtualDJ** menggunakan Win32 `PrintWindow` (`PW_RENDERFULLCONTENT`) dan menyimpan hasilnya di `artifacts\screens\` (gitignored).
- Hasil inspeksi `artifacts\screens\p2_vdj_launch_check.png`:
  - Skin `RB7 Performance` aktif, kolom Key sudah `Harmonic` (`12B`, `07A`, `01A`, `08A`).
  - Bilah atas VirtualDJ menampilkan **`NOT LOGGED IN`**.
  - File `license.dat` (256 byte) yang ada sebelum P1 (tersalin utuh di backup `%USERPROFILE%\Documents\VDJ-Backups\2026-12-12_175825\license.dat`) tidak lagi berada di `%LOCALAPPDATA%\VirtualDJ` setelah VirtualDJ dijalankan dan ditutup (tidak disentuh oleh skrip profil).
- Karena extension resmi **Network Control** (`Settings > Extensions > Effects > Other`) mensyaratkan lisensi Pro aktif dan Bagian 3 melarang menyentuh `license.dat`/kredensial serta mewajibkan **STOP** saat lisensi tidak terdeteksi (#5) atau butuh kredensial (#2), eksekusi dihentikan di P2c.

### P2d. Trek Uji Sintetik
- Skrip: `tests/generate_test_tracks.py` (dijalankan di `<proyek>\.venv` Python 3.14.7).
- Output (gitignored):
  - `artifacts\testtracks\test_click_120bpm_2min.wav` (`21,168,044` byte)
  - `artifacts\testtracks\test_click_128bpm_2min.wav` (`21,168,044` byte)

### P2e. Keputusan & Prasyarat Lanjut
1. User login ulang akun berlisensi Pro di VirtualDJ (`Settings > Licenses`) dan (disarankan) memasang extension **Network Control** (`Settings > Extensions > Effects > Other > Network Control`), lalu menutup VirtualDJ.
2. Setelah itu, sesi otonom dilanjutkan tepat dari **P2c** (verifikasi endpoint lokal `127.0.0.1` Network Control dengan port non-80 dan token acak sementara di env/`artifacts\`, lalu lanjut P3–P10).
