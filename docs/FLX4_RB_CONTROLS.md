# Inventaris Kontrol Pioneer DDJ-FLX4 di Rekordbox 7 (`FLX4_RB_CONTROLS.md`)

Dokumen ini menginventarisasi seluruh kontrol fisik **Pioneer DJ DDJ-FLX4** (fungsi normal dan fungsi `SHIFT`), rincian 8 mode Performance Pad (Pad 1–8, normal dan `SHIFT`), serta pengaturan `Preferences > Controller` Rekordbox 7 yang memengaruhi perilaku FLX4.

## Sumber Resmi & Catatan Keterbatasan

| Kode | Dokumen | URL Resmi | Status Akses |
|---|---|---|---|
| **FLX4HD** | DDJ-FLX4 Hardware Diagram for rekordbox (`ddj-flx4_hardwarediagram_rekordbox_e1.pdf`) | `https://www.pioneerdj.com/-/media/pioneerdj/software-info/controller/ddj-flx4/ddj-flx4_hardwarediagram_rekordbox_e1.pdf` | HTTP 403 (blokir Cloudflare saat diunduh otomatis). Nomor diagram spesifik dari PDF ini ditandai `belum terverifikasi`. |
| **FLX4M** | Pioneer DJ DDJ-FLX4 Instruction Manual (EN, Rev. DRI1798A, 165 hlm.) | `https://www.pioneerdj.com/en/support/documents/controller/ddj-flx4/` (catatan pembacaan terverifikasi di `research/EVIDENCE_LOG.md` & `docs/RB7_FULL_PARITY_MATRIX.md`) | Terverifikasi per halaman (hlm. 11–36, 56–65, 68–76, 124). |
| **RB730** | rekordbox ver. 7.3.0 Instruction Manual (EN, 267 hlm.) | `https://cdn.rekordbox.com/files/20261125175011/rekordbox7.3.0_manual_EN.pdf` | Dibaca langsung (hlm. 134, 183–194, 214–216, 241–246). |
| **PADED** | rekordbox ver. 7.2.8 Pad Editor Operation Guide (EN, 14 hlm.) | `https://cdn.rekordbox.com/files/20251202174704/rekordbox7.2.8_pad_editor_operation_guide_EN.pdf` | Terverifikasi (`research/EVIDENCE_LOG.md` hlm. 10–13). |

*(Penomoran kontrol 1–38 di bawah menyelaraskan urutan kontrol fisik dengan manual resmi VirtualDJ FLX4 agar pemetaan 1-ke-1 ke `FLX4_VDJ_CONTROLS.md` dan `FLX4_PARITY.md` mudah dibandingkan.)*

---

## 1. Kontrol Deck, Mixer, Browse, dan Beat FX (Normal & SHIFT)

| # | Kontrol Fisik | Fungsi Normal (Rekordbox 7) | Fungsi `SHIFT` (Rekordbox 7) | Sumber |
|---|---|---|---|---|
| S | `SHIFT` (Deck 1 & 2) | Modifier untuk mengakses fungsi sekunder pada tombol/pad/jog | tidak berlaku | FLX4M hlm. 18 |
| 1 | `PLAY/PAUSE` | Play / Pause track pada deck | **Tidak ada fungsi di rekordbox** (Stutter hanya di Serato DJ Lite/Pro) | FLX4M hlm. 18, 23 |
| 2 | `CUE` | CDJ Back Cue: saat pause pasang/preview temporary cue; saat playing kembali ke cue & pause | Kembali ke awal track (track start) | FLX4M hlm. 18 |
| 3 | `JOG` (Platter atas & sisi luar) | Atas (Vinyl ON) = Scratch; sisi luar (atau Vinyl OFF) = Pitch Bend. Catatan: tidak ada tombol fisik Vinyl Mode di FLX4 | Fast forward / fast rewind (pencarian cepat sepanjang track) | FLX4M hlm. 19; RB730 hlm. 242 |
| 4 | `IN / 4 BEAT` (Loop In) | Tekan = set Loop In; tahan >= 1 detik = aktifkan 4-Beat Auto Loop | Loop In Adjust (geser titik Loop In dengan Jog Wheel saat loop aktif) | FLX4M hlm. 15 |
| 5 | `OUT` (Loop Out) | Set Loop Out dan jalankan loop | Loop Out Adjust (geser titik Loop Out dengan Jog Wheel saat loop aktif) | FLX4M hlm. 15 |
| 6 | `RELOOP / EXIT` | Keluar dari loop aktif atau aktifkan kembali loop terakhir | Active Loop On/Off | FLX4M hlm. 15 |
| 7 | `CUE/LOOP CALL <` | Saat loop aktif = bagi 2 panjang loop (`1/2X`); di luar loop = panggil Memory Cue/Loop sebelumnya | Hapus Memory Cue/Loop pada posisi aktif | FLX4M hlm. 16 |
| 8 | `CUE/LOOP CALL >` | Saat loop aktif = gandakan panjang loop (`2X`); di luar loop = panggil Memory Cue/Loop berikutnya | Simpan Memory Cue/Loop | FLX4M hlm. 16 |
| 9 | `BEAT SYNC` | Tekan = Beat Sync On/Off; tahan >= 1 detik = jadikan deck sebagai Master Deck | Siklus Tempo Range (`±6%`, `±10%`, `±16%`, `WIDE`) | FLX4M hlm. 17, 21 |
| 10 | `TEMPO` Slider | Mengubah kecepatan/tempo track (tarik ke bawah = lebih cepat) | tidak ada / belum terverifikasi | FLX4M hlm. 17 |
| 11 | `PERFORMANCE PADS` (1–8) | Bergantung pada mode pad aktif (lihat Bagian 2) | Bergantung pada mode pad aktif (lihat Bagian 2) | FLX4M hlm. 56–65 |
| 12 | `PAD MODE` (4 tombol) | `HOT CUE`, `PAD FX1`, `BEAT JUMP`, `SAMPLER` | `KEYBOARD`, `PAD FX2`, `BEAT LOOP`, `KEY SHIFT` | FLX4M hlm. 17–18, 56–65 |
| 13 | `CROSSFADER` | Mencampur output audio antara Deck 1 dan Deck 2 | Fader Start (geser dari tepi sambil tahan `SHIFT`) | FLX4M hlm. 26 |
| 14 | `CHANNEL FADER` (1 & 2) | Mengatur volume output masing-masing deck | Fader Start (naikkan dari minimum sambil tahan `SHIFT`) | FLX4M hlm. 26 |
| 15 | Channel `CUE` (1 & 2) | Mengirim audio pre-fader channel ke headphone | BPM Tap pada deck (ketuk berulang sambil tahan `SHIFT`) | FLX4M hlm. 26 |
| 16 | `CFX` Knob (1 & 2) | Tengah = OFF; putar kiri/kanan menerapkan Sound Color FX (default Filter LPF/HPF) atau Smart CFX | tidak ada / belum terverifikasi | FLX4M hlm. 25, 70 |
| 17 | `SMART CFX` | Mengaktifkan/menonaktifkan mode Smart CFX | Mengganti 8 preset Smart CFX | FLX4M hlm. 25, 70 |
| 18 | `EQ HI / MID / LOW` (1 & 2) | Mengatur frekuensi High, Mid, Low (mode `EQ` atau `ISOLATOR` sesuai Preferences) | tidak ada / belum terverifikasi | FLX4M hlm. 25; RB730 hlm. 243 |
| 19 | `TRIM` (1 & 2) | Mengatur gain input channel | tidak ada / belum terverifikasi | FLX4M hlm. 25 |
| 20 | `CHANNEL LEVEL INDICATOR` (VU) | LED indikator level audio Deck 1 & 2 | tidak berlaku | FLX4M hlm. 25 |
| 21 | `LOAD` (1 & 2) | Tekan 1x = muat track terpilih ke deck; tekan 2x cepat = Instant Doubles | `SHIFT + LOAD 1` = tampil/sembunyi Related Tracks; `SHIFT + LOAD 2` = toggle Enlarged Browse View | FLX4M hlm. 13 |
| 22 | `BROWSE` (Rotary Selector) | Putar = scroll daftar track/tree; tekan = pindah fokus tree/track list atau buka folder | Putar = Zoom Enlarged Waveform; tekan = pindah tree/track list & tutup folder | FLX4M hlm. 12 |
| 23 | `MIC LEVEL` | Mengatur level input mikrofon (hardware audio FLX4) | tidak berlaku | FLX4M hlm. 27 |
| 24 | `HEADPHONES MIXING` | Mengatur imbangan CUE dan MASTER di headphone | tidak berlaku | FLX4M hlm. 27 |
| 25 | `HEADPHONES LEVEL` | Mengatur volume headphone (analog/hardware) | tidak berlaku | FLX4M hlm. 27 |
| 26 | `SMART FADER` | Mengaktifkan Smart Fader (auto sync BPM, EQ low swap, dan transisi FX saat fader digerakkan) | belum terverifikasi di RB7 | FLX4M hlm. 26, 72 |
| 27 | `MASTER LEVEL` | Mengatur volume output Master (hardware FLX4) | tidak berlaku | FLX4M hlm. 25 |
| 28 | `MASTER CUE` | Mengirim sinyal Master ke headphone | tidak berlaku | FLX4M hlm. 26 |
| 29 | `BEAT FX CH SELECT` | Memilih channel target Beat FX (`1`, `2`, `MASTER` / `1&2`) | tidak ada / belum terverifikasi | FLX4M hlm. 31 |
| 30 | `BEAT FX SELECT` | Memilih efek Beat FX berikutnya | Memilih efek Beat FX sebelumnya | FLX4M hlm. 31 |
| 31 | `BEAT < / >` | Mengurangi/menambah panjang divisi beat Beat FX | `SHIFT + <` = BPM Auto; `SHIFT + >` = BPM Tap | FLX4M hlm. 32 |
| 32 | `BEAT FX LEVEL/DEPTH` | Mengatur intensitas (wet/dry atau parameter utama) Beat FX | tidak ada / belum terverifikasi | FLX4M hlm. 32 |
| 33 | `BEAT FX ON/OFF` | Menyalakan/mematikan Beat FX | Mengaktifkan/mematikan Release FX | FLX4M hlm. 32, 69; RB730 hlm. 188 |
| 34–38 | Panel Belakang/Depan (`USB`, `MASTER RCA`, `MIC`, `MIC ATT`, `PHONES`) | Koneksi USB-C, Master RCA, Mic 1/4", attenuator Mic, Headphone 3.5 mm | tidak berlaku | FLX4M hlm. 35 |

---

## 2. Rincian 8 Mode Performance Pad (Pad 1–8, Normal & SHIFT)

| Mode Pad (Tombol) | Pad 1–4 (Baris Atas) Normal | Pad 5–8 (Baris Bawah) Normal | `SHIFT + Pad 1–8` | Sumber |
|---|---|---|---|---|
| **1. `HOT CUE`** | Hot Cue A, B, C, D (pasang/panggil) | Hot Cue E, F, G, H (pasang/panggil) | Hapus Hot Cue A–H | FLX4M hlm. 56 |
| **2. `KEYBOARD`** (`SHIFT + HOT CUE`) | Mainkan Hot Cue terpilih dengan pitch `+4, +5, +6, +7` semitone | Mainkan Hot Cue terpilih dengan pitch `±0, +1, +2, +3` semitone | `SHIFT + Pad 7/8` = geser rentang oktaf/semitone; Pad 1–6 = pilih/reset cue (detail lengkap di FLX4M hlm. 62–63) | FLX4M hlm. 62–63 |
| **3. `PAD FX 1`** | Default RB7 Bank 1: `1=SWEEP 50`, `2=ECHO 1/1`, `3=SLIP LOOP 1/4`, `4=DELAY 1/1` | `5=SLIP LOOP 1/2`, `6=FILTER LFO 4/1`, `7=[R] BACKSPIN 1/1`, `8=[R] ECHO 1/8` | Slot Bank 1 halaman kedua (`I–P`) | FLX4M hlm. 58; RB730 hlm. 134 |
| **4. `PAD FX 2`** (`SHIFT + PAD FX 1`) | Bank 2 (`Q–T`), contoh preset FLX4M: `SLIP LOOP 1/4`, `1/2`, `1/1`, `R.ECHO 3/4` | Bank 2 (`U–X`), contoh preset FLX4M: `TRANS 1/8`, `1/4`, `1/2`, `R.ECHO 1/2` | Slot Bank 2 halaman kedua (`Y–AF`) | FLX4M hlm. 58, 124 |
| **5. `BEAT JUMP`** | `1=-1 Beat`, `2=+1 Beat`, `3=-2 Beats`, `4=+2 Beats` | `5=-4 Beats`, `6=+4 Beats`, `7=-8 Beats`, `8=+8 Beats` | `SHIFT + Pad 7/8` = ubah skala ukuran lompatan (geser halaman beat) | FLX4M hlm. 59–60 |
| **6. `BEAT LOOP`** (`SHIFT + BEAT JUMP`) | `1=1/4 Beat`, `2=1/2 Beat`, `3=1 Beat`, `4=2 Beats` | `5=4 Beats`, `6=8 Beats`, `7=16 Beats`, `8=32 Beats` | belum terverifikasi (atau loop page shift sesuai FLX4M hlm. 64) | FLX4M hlm. 64 |
| **7. `SAMPLER`** | Deck 1: Sampler Slot 1–4; Deck 2: Slot 9–12 | Deck 1: Sampler Slot 5–8; Deck 2: Slot 13–16 | Hentikan pemutaran slot sampler yang sedang berbunyi | FLX4M hlm. 61–62 |
| **8. `KEY SHIFT`** (`SHIFT + SAMPLER`) | Geser nada `+4, +5, +6, +7` semitone | Geser nada `±0, +1, +2, +3` semitone | `SHIFT + Pad 7/8` = geser rentang semitone; `KEY SYNC` / `KEY RESET` tersedia via Pad Editor | FLX4M hlm. 65; PADED hlm. 12 |

---

## 3. Pengaturan Preferences Rekordbox 7 yang Memengaruhi FLX4

Dirangkum dari `docs/RB7_PREFERENCES_INVENTORY.md` (RB730 hlm. 241–246 & 251):

1. **`Controller > Deck` (hlm. 241–242):** `Eject/Load Lock`, `Needle Lock`, `Memory Cue Call Lock`, `Load Setting`, `Auto Cue` & `Auto Cue Level`, `Vinyl Speed Adjust` (`Touch/Brake` & `Release/Start`), `JOG Rotation Speed`, perilaku Jog + Cue, `Continuous Playing`, `BEAT/BPM SYNC` (`Sync Type` & double/half BPM), `HOT CUE` (`Smart Cue` & `Gate Cue`), `AUTO BEAT LOOP`.
2. **`Controller > Mixer` (hlm. 243):** `Auto Gain`, `EQ` (`EQ` vs `ISOLATOR` + `EQ Type`), `Channel Fader Curve`, `CROSSFADER Curve`, `Output Level` (headroom).
3. **`Controller > Effect` (hlm. 243):** `RELEASE FX` (`Unit Number`, `Apply RELEASE FX on CFX`), `MERGE FX`.
4. **`Controller > Sampler` (hlm. 244):** `SLOT`, `Capture`, `Auto Panel Mode`, `Sequence Load`.
5. **`Controller > Others` (hlm. 246):** `Quantize` (`Mode`, `Type` `SNAP` & `QUANTIZE`, `Setting` `[All Decks]`), `Ableton Link`.
6. **`Extensions > STEMS` (hlm. 251):** `STEMS Mode` (3/4 Stems), `STEMS Analysis Process`, `STEM Waveform Display`, `ACTIVE STEM Setting` (`MUTE`/`SOLO` + reset saat load).
