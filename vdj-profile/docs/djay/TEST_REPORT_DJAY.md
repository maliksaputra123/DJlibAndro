# Laporan Pengujian & Regresi Penuh djay Pro (`TEST_REPORT_DJAY.md`)

Ringkasan hasil regresi penuh **3 kali berturut-turut** pada Fase Q9 (`djay/tests/results/q9_reg_1.json`, `q9_reg_2.json`, `q9_reg_3.json`) menggunakan mapping `FLX4 RB7-Style.djayMidiMapping` dan profil Settings `djay/settings.desired.json`.

## 1. Hasil Regresi 3x (`run_all.py`)

| Run ID | Total Kasus | `PASS` | `DEVIATION_OK` (D1) | `UNVERIFIABLE` (Hardware) | `FAIL` | `FLAKY` | Pesan OSC Tertangkap |
|---|---:|---:|---:|---:|---:|---:|---:|
| `baseline_q4` *(sebelum Q5/Q6)* | 37 | 31 | 2 | 4 | 0 | — | 11.838 |
| `q9_reg_1` *(sesudah Q5/Q6)* | 37 | 31 | 2 | 4 | 0 | 0 | 13.819 |
| `q9_reg_2` *(sesudah Q5/Q6)* | 37 | 31 | 2 | 4 | 0 | 0 | 12.580 |
| `q9_reg_3` *(sesudah Q5/Q6)* | 37 | 31 | 2 | 4 | 0 | 0 | 12.559 |

**Konsistensi 3x run:** **37/37 kasus konsisten (0 `FLAKY`, 0 `FAIL`)**.

---

## 2. Skor Kemiripan Sebelum vs Sesudah (Cakupan Jujur)

### A. Settings Paritas Profil (`djay/settings.desired.json` — 19 item terkelola)
- **Sebelum Q5:** `7/19` (`36,8%`) sudah sesuai target (`ALREADY_OK`), `12/19` belum sesuai.
- **Sesudah Q5:** **`19/19` (`100%` dari item yang punya padanan di djay Pro)** terverifikasi persisten via baca-balik UIA (`--dry-run` + uji acak-pulihkan `Protect active deck` `1 -> 0 -> 1`).

### B. Kontrol & Pad FLX4 (`djay/tests/cases.json` — 37 kasus L0–L3)
- **Terverifikasi Otonom (`PASS` + `DEVIATION_OK`):** **`33/37` (`89,2%` dari total kasus; `33/33` = `100%` dari kasus yang dapat diuji tanpa sentuhan hardware fisik)**.
  - **8 kasus live OSC** (`L0-01..L0-06`, `L3-01`, `L3-02`): terverifikasi langsung pada engine audio/transport djay Pro lewat UDP OSC `127.0.0.1:10000`.
  - **23 kasus analisis statis & plist** (`L0-07`, `L1-01..04/06..08`, `L2-01..04/06..08`, `L3-03..10`): terverifikasi pada 419 entri `FLX4 RB7-Style.djayMidiMapping` dan `com.algoriddim.djay-windows.plist`.
  - **2 kasus `DEVIATION_OK` (D1):** `L1-05` & `L2-05` — Neural Mix Stems di mode pad Beat Jump aktif native (`GlobalPadModeToReplaceWithNeuralMix == 10`, Pad 1–4 Mute / Pad 5–8 Solo).
- **Belum Dapat Diverifikasi Tanpa Sentuhan Fisik (`UNVERIFIABLE`):** **`4/37` (`10,8%`)** — masuk ke `docs/djay/CHECKLIST_TES_AKHIR_DJAY.md`.

---

## 3. Daftar Rinci per Kategori Non-PASS

### `FAIL`
- **Tidak ada (0).**

### `DEVIATION_OK` (Hanya Penyimpangan Disengaja D1)
- **`L1-05`** — Mode pad `BEAT JUMP` (`0x20`) dialihkan ke Neural Mix Stems (`turntable1.padModeUnmixer`) via `Settings > MIDI Devices > Pad Mode for Stems = Beat Jump`.
- **`L2-05`** — Pad 1–4 = Mute/Unmute 4 Stem (`unmixerGenericChannel1..4Active`), Pad 5–8 = Solo 4 Stem (`unmixerGenericChannel1..4SoloExclusive`), Shift = Scheduled Mute/Solo.

### `UNVERIFIABLE` (Wajib Cek Fisik di Checklist Akhir)
- **`L3-11`** — Rasa fisik Jog Wheel (capacitive touch scratch, side pitch bend, Shift fast search).
- **`L3-12`** — Umpan balik LED hardware FLX4 (Pad LED, Play/Cue, Sync, VU Meter).
- **`L3-13`** — Output audio hardware FLX4 (Master RCA, Headphone Cue/Mix, Mic).
- **`L3-14`** — Sapuan fisik Tempo Slider & Shift+Fader Start pada hardware FLX4.

### `TIDAK BISA DISAMAKAN` (Keterbatasan Bawaan djay Pro Windows 6.0.2)
1. **Custom Keyboard Shortcuts** (`docs/djay/SHORTCUTS_DJAY.md`): dua pendekatan diuji (UI Settings & Resources/plist); djay Pro Windows 6.0.2 hanya menampilkan tabel HTML read-only tanpa editor kustomisasi.
2. **Waveform Blue / 3-Band & Custom Skin** (`docs/djay/SETTINGS_PARITY_DJAY.md`): djay Pro hanya punya warna waveform `RGB` dan `Sections`, tanpa skin kustom.
3. **Memory Cue terpisah & Release FX identik RB7** (`docs/djay/FLX4_PARITY_DJAY.md`): arsitektur cue & FX djay Pro berbeda dari CDJ/RB7.
4. **`SHIFT + BROWSE Rotary` Waveform Zoom** (`docs/djay/DECISIONS_AUTO.md` DJAY-06): djay hanya punya aksi tombol diskret `waveformZoomFactorPlus/Minus`, bukan aksi rotary tunggal.

---

## 4. Status Pembersihan Q9
- **OSC (`Settings > Advanced > Enable OSC`):** Dimatikan kembali (`1 -> 0`).
- **Port `loopMIDI`:** Tidak pernah dibuka (FLX4 fisik terdeteksi sejak Q0).
- **Trek uji WAV (`artifacts/testtracks/`):** Tidak pernah ditambahkan ke library djay Pro sehingga library Anda tetap bersih; file WAV tetap berada di `artifacts/testtracks/` (di-`.gitignore`).
- **djay Pro:** Ditutup bersih via `CloseMainWindow()` agar seluruh preferensi tersimpan utuh ke disk.
