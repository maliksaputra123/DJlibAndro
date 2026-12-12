# Studi Kelayakan Emulator DDJ-FLX4 & Oracle (`EMULATOR_FEASIBILITY.md`)

**Tanggal:** 2026-12-12  
**Target VirtualDJ:** VirtualDJ 2026 (b9644)  
**Controller Target:** Pioneer DJ / AlphaTheta DDJ-FLX4 (`PIFLX4`)  
**Status Fase P2:** **SELESAI — JALUR CADANGAN P2e AKTIF** (Lisensi Pro terverifikasi aktif; hardware fisik FLX4 masih terdeteksi aktif di USB/WinMM; unduhan extension Network Control terblokir aturan firewall keluar yang sudah ada di sistem).

---

## Ringkasan Keputusan P2

| Sub-fase | Status | Hasil / Temuan Utama |
|---|---|---|
| **P2a — Sumber pesan MIDI** | **SELESAI (sekunder)** | `reference\pioneer\` tidak ada dan PDF resmi Pioneer/AlphaTheta terblokir Cloudflare HTTP 403. `tests/flx4_midi_map.json` memakai Mixxx `Pioneer-DDJ-FLX4.midi.xml` (`281` input MIDI, `112` LED output); seluruh entri ditandai jujur `"source": "mixxx_secondary_only"` (belum terverifikasi resmi). |
| **P2b — Perangkat MIDI virtual (`loopMIDI`)** | **DILEWATI (hardware fisik masih terdeteksi)** | Verifikasi ulang daftar perangkat MIDI WinMM (`IN[0]: DDJ-FLX4`, `OUT[1]: DDJ-FLX4`), USB PnP (`USB\VID_2B73&PID_0045`, `Present=True`, `Status=OK`), dan VirtualDJ `Settings > Controllers` (`Pioneer DDJ-FLX4` aktif) membuktikan **DDJ-FLX4 fisik masih tercolok**. Sesuai aturan keras P0/P2b, emulator `loopMIDI` bernama `DDJ-FLX4` **tidak dijalankan** untuk mencegah konflik perangkat. |
| **P2c — Lisensi & Oracle status** | **SELESAI (Oracle Cadangan)** | **Lisensi terverifikasi:** screenshot jendela VirtualDJ (`artifacts\screens\p2c_license_verify_main.png`, PID-filtered) membuktikan `NOT LOGGED IN` sudah hilang, dan `Settings > Licenses` menampilkan centang hijau **VDJ PRO** (`VDJ Infinity license`; tangkapan layar tab Licenses langsung dihapus demi privasi, `license.dat` tidak disentuh). **Network Control:** tab `Settings > Extensions` terus `Loading...` karena ada aturan Windows Firewall keluar yang sudah aktif di sistem (`virtual dj internet block` pada `virtualdj.exe`, `Action=Block`, `Enabled=True`). Sesuai aturan keras Bagian 3 (dilarang mematikan/melewati firewall dan dilarang login web/kredensial), Network Control tidak dipasang dan **Oracle Cadangan** diaktifkan: Win32 `PrintWindow` (PID-filtered) + OpenCV/analisis piksel + read-back `settings.xml` + simulasi keyboard + inspeksi read-only UI `Controllers > Edit mapping`. |
| **P2d — Trek uji sintetik** | **SELESAI** | `tests/generate_test_tracks.py` menghasilkan `test_click_120bpm_2min.wav` dan `test_click_128bpm_2min.wav` (2 menit, 44.1 kHz stereo PCM_16, aksen downbeat + low sine bed) di `artifacts\testtracks\` (gitignored). |
| **P2e — Keputusan jalur uji** | **JALUR CADANGAN AKTIF** | Karena hardware fisik FLX4 masih terhubung (emulator `loopMIDI` dilarang konflik) dan unduhan extension Network Control terblokir aturan firewall sistem, eksekusi otonom berlanjut penuh (P3–P10) melalui **jalur cadangan P2e**: verifikasi live jendela VirtualDJ via Win32 `PrintWindow` (PID-filtered), simulasi shortcut keyboard, inspeksi factory mapping FLX4 di UI `Settings > Controllers`, verifikasi read-back `settings.xml` setelah VirtualDJ ditutup, serta audit XML/verb VDJ 2026 b9644. Seluruh kontrol fisik yang tidak dapat distimulasi tanpa tekanan tangan ditandai jujur `UNVERIFIABLE` dan masuk ke `docs/CHECKLIST_TES_AKHIR.md`. |

---

## Detail Bukti & Perbaikan Teknis P2

### 1. Perbaikan Bug Privasi `tests/vdj_window.py`
- Pada pengecekan awal, `find_vdj_hwnd()` hanya mencocokkan substring `"VirtualDJ"` pada judul jendela, sehingga sempat menangkap jendela browser yang judul tab-nya mengandung `"VirtualDJ"`.
- Tangkapan layar tersebut langsung dihapus dan `tests/vdj_window.py` diperbaiki agar **memfilter ketat berdasarkan Process ID (`virtualdj.exe`)** via `win32process.GetWindowThreadProcessId`. Semua tangkapan layar setelahnya terverifikasi 100% hanya jendela VirtualDJ.

### 2. Verifikasi Hardware MIDI (P2b)
- **WinMM API (`winmm.dll`):** `IN[0]: DDJ-FLX4`, `OUT[0]: Microsoft GS Wavetable Synth`, `OUT[1]: DDJ-FLX4`.
- **Windows PnP (`USB\VID_2B73*`):** `USB\VID_2B73&PID_0045` (`Present=True`, `Status=OK`, `MEDIA: DDJ-FLX4`, `HIDClass: USB Input Device`).
- **VirtualDJ `Settings > Controllers`:** `Pioneer DDJ-FLX4` tampil aktif (`artifacts\screens\p2c_settings_controllers.png`).
- **Keputusan:** Tidak memasang/menjalankan `loopMIDI` bernama `DDJ-FLX4` agar tidak memicu konflik driver/port dengan hardware fisik.

### 3. Verifikasi Lisensi & Kendala Network Control (P2c)
- **Main window (`p2c_license_verify_main.png`):** `NOT LOGGED IN` hilang; skin `RB7 Performance` aktif; kolom Key menampilkan format `Harmonic` (`12B`, `07A`, `01A`, `08A`).
- **Tab `Settings > Licenses`:** Centang hijau aktif pada **VDJ PRO** ("You have a VDJ Infinity license"). Screenshot tab Licenses langsung dihapus setelah verifikasi agar tidak menyimpan alamat email di disk.
- **Tab `Settings > Extensions`:** Tetap `Loading...` meski dicoba ulang. Pemeriksaan *read-only* `Get-NetFirewallRule` menemukan aturan keluar aktif: `DisplayName: virtual dj internet block`, `Direction: Outbound`, `Action: Block`, `Enabled: True` untuk `%ProgramFiles%\Atomix\Virtual DJ\virtualdj.exe`.
- **Keputusan:** Mematuhi Bagian 3 (tidak menyentuh firewall, tidak menyentuh `license.dat`, tidak login web), tidak memasang Network Control, dan beralih ke **Oracle Cadangan** (P2c/P2e). Karena Network Control tidak terpasang, tidak ada port HTTP atau bearer token sementara yang dibuka.
