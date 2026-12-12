# Laporan Regresi Penuh P8 (`TEST_REPORT.md`)

**Tanggal:** 2026-12-12  
**Suite:** `tests/run_all.py` (`50` kasus uji `L0` sampai `L3` dari `tests/cases.json`)  
**Oracle Aktif Selama P8:** `P2e_network_control_oracle` (Network Control sementara di `127.0.0.1:8080` + Win32 `PrintWindow` + read-back `settings.xml`; seluruh konfigurasi Network Control dihapus pada Fase P9)  
**Konsistensi 3x Regresi:** **100% KONSISTEN (`0 FLAKY`, `0 FAIL`)**

---

## 1. Ringkasan 3 Kali Regresi Berturut-turut

| Run | Run ID | Exit Code | `PASS` | `DEVIATION_OK` | `UNVERIFIABLE` | `FAIL` | `FLAKY` |
|---|---|---|---|---|---|---|---|
| 1 | `run_20261212_200341` | `0` | `30` | `2` | `18` | `0` | `0` |
| 2 | `run_20261212_200359` | `0` | `30` | `2` | `18` | `0` | `0` |
| 3 | `run_20261212_200416` | `0` | `30` | `2` | `18` | `0` | `0` |

## 2. Verifikasi Live Network Control (Terekam di Setiap Run)
- **Browser Zoom (`browser_zoom`):** `on = yes` -> `off = no` dengan perubahan visual screenshot terukur (`L0-03 PASS`).
- **Trek Uji Sintetik (`test_click_120bpm_2min.wav`):** `deck 1 load = true`, `loaded = yes`, `play = yes` -> `pause = no`, `loop 4 = 4`, `loop_half = 2`, `loop_double = 4`, `loop exit = no`.
- **8 Halaman Pad Target (Live Switching):** Seluruh 8 halaman (`hotcues`, `keycue`, `RB Pad FX 1`, `RB Pad FX 2`, `Stems S`, `Stems R`, `Sampler`, `RB Key Shift`) berhasil dimuat dan dikonfirmasi balik oleh `deck 1 pad_page`.
- **State Deck Live:** `pitch_range = 0.12` (`12.0%`), `key_lock = yes`, `vinyl_mode = yes`.
- **Integritas & Keamanan `settings.xml`:** XML valid (`L0-04 PASS`), `0` selisih dari `54` kunci terkelola terhadap `settings.keep.json` (`L0-05 PASS`), `setTagsAuto = no` dengan `modified="yes"` (`L0-06 PASS`), `license.dat` terdeteksi persisten (`L0-07 PASS`).

## 3. Daftar Kasus per Status Khusus

- **`FAIL` (`0` kasus):** Tidak ada.
- **`DEVIATION_OK` (`2` kasus, hanya D1):**
  - `L2-07`: `Stems S.xml` pada slot `BEAT JUMP` (`PIFLX4-page3`, 8 pad normal + 4 shift pad tervalidasi).
  - `L2-08`: `Stems R.xml` pada slot `SHIFT + BEAT JUMP` (`PIFLX4-page7`, 8 pad normal + 6 shift pad tervalidasi).
- **`UNVERIFIABLE` (`18` kasus, seluruhnya dipindah ke `docs/CHECKLIST_TES_AKHIR.md`):**
  - `L1-01` sampai `L1-08` (8 kombinasi tombol mode pad fisik DDJ-FLX4 -> verifikasi slot `PIFLX4-page1..8`).
  - 10 kontrol fisik DDJ-FLX4 yang memerlukan penekanan/putaran tangan atau telinga (rasa platter jog/scratch/bend/backspin, LED hardware, `SHIFT + BEAT SYNC` urutan `%`, `SHIFT + Channel CUE`, `SHIFT + Putar Browse`, `SHIFT + BEAT FX ON/OFF`, 2x `LOAD` Instant Doubles, output audio lewat FLX4).
- **`TIDAK BISA DISAMAKAN` (keterbatasan arsitektur platform, terdokumentasi di `SETTINGS_PARITY.md` & `FLX4_PARITY.md`):**
  - Pool Memory Cue terpisah dari Hot Cue (termasuk Beat Count countdown ke Memory Cue dan `CUE/LOOP CALL < >` Memory Cue; di VDJ tetap Saved Loops).
  - Phrase Analysis (Intro/Chorus/Outro di waveform) & Groove Circuit (tidak ada modul native di VDJ).
  - Needle Lock (tidak ada opsi khusus di `VDJOPT`; `loadSecurity=silent` hanya mengunci load lagu saat playing).
  - `SHIFT + RELOOP/EXIT` Active Loop otomatis & `SHIFT + BEAT <` BPM Auto (di VDJ `SHIFT + BEAT <` melakukan re-analyze track).
