# Matriks Paritas Penuh: Rekordbox 7 (PERFORMANCE + DDJ-FLX4) vs VirtualDJ 2026 b9644

Dokumen ini adalah sumber kebenaran tunggal (*single source of truth*) hasil riset penuh terhadap **rekordbox 7.3.0** (`RB730`), **Pioneer DDJ-FLX4** (`FLX4M`, `MIXXXFLX4`), **Pad Editor 7.2.8** (`PADED`), **Keyboard Shortcuts 7.0.5** (`RBKBD`), dan **VirtualDJ 2026 b9644** (`VDJVRB`, `VDJOPT`, `VDJFXDB`, `VDJLIVE`). Seluruh sitasi URL & halaman terdokumentasi di [research/EVIDENCE_LOG.md](../research/EVIDENCE_LOG.md).

## Legenda Status

| Ikon | Arti | Bobot Paritas |
|---|---|---|
| `✅ IDENTIK` | Perilaku & kontrol sama persis dengan RB7 | Penuh (1.0) |
| `🟢 NATIVE` | Sudah didukung bawaan VDJ / `PIFLX4` tanpa workaround | Penuh (1.0) |
| `🟡 WORKAROUND` | Fungsi tercapai dengan VDJScript / Pad Page / kombinasi berbeda | Sebagian-Tinggi (0.75) |
| `🟠 SEBAGIAN` | Sebagian fitur atau parameter tersedia, sebagian berbeda/terbatas | Sebagian (0.5) |
| `🔴 MUSTAHIL(+pengganti)` | Tidak didukung arsitektur VDJ/FLX4; tersedia pengganti atau batas keras | 0.0 |
| `⚪ TIDAK TERVERIFIKASI` | Belum bisa dibuktikan dari dokumentasi resmi atau perlu tes fisik FLX4 | 0.0 (belum dihitung lulus) |

## Ringkasan Persentase Paritas per Kategori (A–F)

*(Dihitung langsung dari seluruh baris tabel di bawah: `Paritas Penuh` = `(✅+🟢)/Total`; `Paritas Efektif` = `(✅+🟢 + 0.75*🟡 + 0.5*🟠)/Total`.)*

| Kategori | Total Fitur | ✅/🟢 | 🟡 | 🟠 | 🔴 | ⚪ | Paritas Penuh | Paritas Efektif |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| **A. Efek (Beat FX, CFX, Release, Merge, Pad FX)** | 34 | 23 | 6 | 4 | 1 | 0 | **67.6%** | **86.8%** |
| **B. Kontrol Fisik DDJ-FLX4 (Normal + SHIFT + 8 Pad Mode)** | 52 | 34 | 6 | 5 | 1 | 6 | **65.4%** | **78.8%** |
| **C. Perilaku Inti, Preferences (hlm. 230–252) & Menu (hlm. 253–258)** | 44 | 28 | 4 | 6 | 6 | 0 | **63.6%** | **77.3%** |
| **D. Library & Browser** | 16 | 8 | 3 | 3 | 2 | 0 | **50.0%** | **73.4%** |
| **E. Skin / UI (`RB7 Performance` vs RB7.3.0)** | 14 | 8 | 2 | 3 | 1 | 0 | **57.1%** | **78.6%** |
| **F. Audio, Latensi & Sistem** | 8 | 6 | 1 | 1 | 0 | 0 | **75.0%** | **90.6%** |
| **TOTAL KESELURUHAN** | **168** | **107** | **22** | **22** | **11** | **6** | **63.7%** | **80.1%** |

---

## Bagian A — Efek (Beat FX, Sound Color FX, Release FX, Merge FX, Pad FX 1 & 2)

**Rantai Sinyal (`Signal Chain`):** RB7 memproses Beat FX secara **Post-Fader** (ekor Echo/Reverb tetap terdengar saat fader diturunkan; `RB730` hlm. 183–188). VDJ menyamakannya via `fxProcessing=Post-Fader` (`VDJOPT`, sudah aktif di `settings.keep.json`). Perbedaan DSP utama (`DJKBFX`): algoritma filter/resonance dan pitch-spiral Pioneer DJM memiliki karakter saturasi analog-emulasi khas yang sedikit berbeda secara tonal dari DSP VDJ, meski parameter beat & wet/dry ekuivalen.

### A1. Empat Mode Efek Utama & Rantai Sinyal

| ID | Fitur RB7 | Perilaku persis RB7 (URL+hlm) | Padanan VDJ (verb/setting/FX) | Status | Implementasi | Risiko | Tes fisik? |
|---|---|---|---|---|---|---|---|
| A01 | **Beat FX Single Mode** | 1 FX utama + 3 tombol parameter (SNAPSHOT / FEEDBACK / FILTER / REV / FREEZE) + LEVEL/DEPTH + BEAT `1/32..64` (`RB730` hlm. 183–185) | `effect_active`, `effect_slider`, `effect_button` (VDJ Single-FX view, `VDJVRB`) | 🟢 NATIVE | Bawaan VDJ + `PIFLX4` Beat FX panel | Rendah | Ya |
| A02 | **Beat FX Multi Mode** | Hingga 3 slot FX seri simultan per unit + tombol ON/OFF per slot (`RB730` hlm. 183–184) | VDJ Multi-FX (3 slot efek aktif bersamaan via `effect_active 1..3`, `VDJVRB`) | 🟢 NATIVE | Bawaan VDJ (pilih Multi-FX di rack Effects) | Rendah | Tidak |
| A03 | **Sound Color FX (Single DEFAULT / USER / Multi)** | Knob CFX tengah=OFF; 9 tipe CFX (SPACE, DUB ECHO, SWEEP, NOISE, CRUSH, FILTER, JET, PITCH, GATE/COMP) + knob PARAMETER (`RB730` hlm. 186–187) | `filter_selectcolorfx`, `effect_colorfx`, `colorfx_slider` (`VDJVRB`) | 🟢 NATIVE | Knob CFX FLX4 bawaan `PIFLX4` | Rendah | Ya |
| A04 | **Smart CFX (FLX4, 8 Preset)** | Tombol SMART CFX menggabungkan beberapa efek ke 1 knob CFX; `SHIFT+SMART CFX` ganti 8 preset: PHANTOM ECHO, REFLECT ECHO, MOBIUS ECHO, VAPORIZE, NOISE CHOPPER, CYBER JET, CYBER PITCH, TWISTER (`FLX4M` hlm. 70–71) | VDJ Color FX combo / Custom ColorFX (`effect_colorfx`, `VDJVRB`) — tidak ada 8 nama preset identik | 🟠 SEBAGIAN | Bawaan `PIFLX4` (Smart CFX dipetakan VDJ ke multi-colorFX) | Sedang | Ya |
| A05 | **Release FX + `Apply RELEASE FX on CFX`** | Menghentikan Beat FX aktif & memicu ekor Vinyl Brake / Backspin / Echo; opsi `Apply RELEASE FX on CFX` (`RB730` hlm. 188, 243) | `is_releasefx`, `padfx 'echo out'`, `padfx 'vinylbrake'`, `padfx 'backspin'` (`VDJVRB`, `VDJFXDB`) | 🟡 WORKAROUND | Di `RB Pad FX 1.xml` (Pad 7–8) & `RB Pad FX 2.xml` (Pad 4, 8); CFX tidak otomatis ikut rilis | Rendah | Ya |
| A06 | **Merge FX (MFX 1–4)** | 1 knob/tombol build-up + drop: BUILD FX, BUILD SAMPLE, RELEASE FX, DROP SAMPLE; opsi stop deck setelah selesai (`RB730` hlm. 191–194, 243) | VDJ 2026 memiliki FX **`MergeFX`** (`#1 Strength`, `#2 Slot`, `Cancel`, `LED`, `VDJFXDB`) | 🟠 SEBAGIAN | Tersedia di daftar FX VDJ 2026 (`MergeFX`); kustomisasi 4-layer sample tidak sedetail RB7 | Rendah | Tidak |
| A07 | **Signal Chain Post-Fader** | Ekor Echo/Reverb tetap jalan setelah fader turun (`RB730` hlm. 183) | `fxProcessing=Post-Fader` (`VDJOPT`) | ✅ IDENTIK | Aktif di `settings/settings.keep.json` | Rendah | Ya |
| A08 | **PAD FX 1 (Slot 1–8 & SHIFT 9–16)** | Bank 1 default (`RB730` hlm. 134): 1=`SWEEP 50`, 2=`ECHO 1/1`, 3=`SLIP LOOP 1/4`, 4=`DELAY 1/1`, 5=`SLIP LOOP 1/2`, 6=`FILTER LFO 4/1`, 7=`[R] BACKSPIN 1/1`, 8=`[R] ECHO 1/8`; hold momentary + SHIFT slot I–P (`FLX4M` hlm. 58) | `padfx` dengan nama FX terverifikasi `VDJFXDB` (`Filter`, `Echo`, `loop_roll`, `Delay`, `LFO Filter`, `Backspin`, `Echo Out`) + `shift_pad1..8` | 🟡 WORKAROUND | Diimplementasi di [files/Pads/RB Pad FX 1.xml](../files/Pads/RB%20Pad%20FX%201.xml) (termasuk SHIFT 9–16!) | Rendah | Ya |
| A09 | **PAD FX 2 (Slot 1–8 & SHIFT 9–16)** | Bank 2 FLX4 (`FLX4M` hlm. 58, 124): `SLIP LOOP 1/4, 1/2, 1/1`, `R.ECHO 3/4`, `TRANS 1/8, 1/4, 1/2`, `R.ECHO 1/2` + SHIFT slot Y–AF | `padfx` (`Slip Roll`, `Echo Out`, `Cut`/`Choppa`, `VinylBrake`, `Flanger`, `Phaser`, `Reverb`, `Spiral`, `VDJFXDB`) | 🟡 WORKAROUND | Diimplementasi baru di [files/Pads/RB Pad FX 2.xml](../files/Pads/RB%20Pad%20FX%202.xml) | Rendah | Ya |

### A2. Pemetaan Lengkap Daftar Beat FX & Sound Color FX RB7 → VDJ 2026 (`VDJFXDB`)

| ID | Fitur RB7 | Perilaku persis RB7 (URL+hlm) | Padanan VDJ (verb/setting/FX) | Status | Implementasi | Risiko | Tes fisik? |
|---|---|---|---|---|---|---|---|
| A10 | **DELAY** | 1x pengulangan delay sinkron beat `1/32..64` (`RB730` hlm. 184) | `MT Delay` (`#1 Strength %`, `#2 Length bt`, `Trailing Stop`, `VDJFXDB`) | ✅ IDENTIK | Tersedia di FX & `RB Pad FX 1` Pad 4 | Rendah | Tidak |
| A11 | **ECHO** | Pengulangan meluruh sinkron beat + filter/feedback (`RB730` hlm. 184) | `Echo` (`#1 Strength %`, `#2 Length bt`, `#3 Feedback %`, `#4 Filter Hz`, `Reverse`, `Freeze`, `VDJFXDB`) | ✅ IDENTIK | Tersedia di FX & `RB Pad FX 1` Pad 2 | Rendah | Ya |
| A12 | **PING PONG** | Delay stereo bergantian L/R (`RB730` hlm. 184) | `Ping Pong` (`#1 Strength %`, `#2 Length bt`, `#3 Feedback %`, `#4 Filter`, `Reverse`, `Freeze`, `VDJFXDB`) | ✅ IDENTIK | Tersedia native di VDJ 2026 | Rendah | Tidak |
| A13 | **SPIRAL** | Delay dengan perubahan pitch naik/turun (`RB730` hlm. 184) | `Spiral` (`#1 Strength %`, `#2 Length bt`, `#3 Feedback %`, `#4 Pitch %`, `VDJFXDB`) | ✅ IDENTIK | Tersedia native di VDJ 2026 & `RB Pad FX 1` SHIFT (`shift_pad4`) | Rendah | Tidak |
| A14 | **REVERB** | Gema ruang dengan decay & tone (`RB730` hlm. 184) | `Reverb` (`#1 Strength %`, `#2 Decay %`, `#3 Room Size %`, `#4 Brightness %`, `VDJFXDB`) | ✅ IDENTIK | Tersedia native di VDJ 2026 & `RB Pad FX 1` SHIFT | Rendah | Tidak |
| A15 | **TRANS** | Memotong audio ritmis sesuai beat (`RB730` hlm. 184) | `Cut` (`#1 Strength %`, `#2 Length bt`, `#3 Duty %`, `#4 Swing %`) / `Choppa` (`VDJFXDB`) | 🟢 NATIVE | Dipakai di `RB Pad FX 2` Pad 5–7 (`Cut` 1/8, 1/4, 1/2) | Rendah | Ya |
| A16 | **FILTER (Beat FX)** | Filter LPF/HPF otomatis LFO per beat (`RB730` hlm. 184) | `LFO Filter` (`#1 Strength %`, `#2 Length bt`, `#3 Resonance %`, `#4 LFO Amp %`, `VDJFXDB`) | ✅ IDENTIK | Dipakai di `RB Pad FX 1` Pad 6 (`LFO Filter` 4bt) | Rendah | Ya |
| A17 | **FLANGER** | Flanger sinkron beat (`RB730` hlm. 184) | `Flanger` (`#1 Strength %`, `#2 Speed bt`, `#3 Feedback %`, `#4 LFO Amp %`, `VDJFXDB`) | ✅ IDENTIK | Tersedia native & `RB Pad FX 1` SHIFT | Rendah | Tidak |
| A18 | **PHASER** | Phaser sinkron beat (`RB730` hlm. 184) | `Phaser` (`#1 Strength %`, `#2 Speed bt`, `#3 Feedback %`, `#4 Stage %`, `VDJFXDB`) | ✅ IDENTIK | Tersedia native & `RB Pad FX 1` SHIFT | Rendah | Tidak |
| A19 | **PITCH** | Geser pitch audio ±1 oktaf (`RB730` hlm. 184) | `Pitch` (`#1 Strength %`, `#2 Pitch %`, `Low Cut`, `Hi Cut`, `VDJFXDB`) | ✅ IDENTIK | Tersedia native di VDJ 2026 | Rendah | Tidak |
| A20 | **SLIP ROLL** | Loop roll sementara sementara playhead terus berjalan (`RB730` hlm. 184) | `Slip Roll` (`#1 Strength %`, `#2 Length bt`, `#3 Duty %`, `#4 Swing %`, `VDJFXDB`) atau `loop_roll` | ✅ IDENTIK | Dipakai di `RB Pad FX 1` Pad 3 & 5, `RB Pad FX 2` Pad 1–3 | Rendah | Ya |
| A21 | **ROLL** | Loop roll standar tanpa slip (`RB730` hlm. 184) | `Loop Roll` (`#1 Strength %`, `#2 Length bt`, `#3 Duty %`, `#4 Swing %`, `VDJFXDB`) | ✅ IDENTIK | Tersedia native di VDJ 2026 | Rendah | Tidak |
| A22 | **REV ROLL** | Loop roll diputar mundur (`RB730` hlm. 184) | `Rev Delay` / `Dump` + `Loop Roll` (`VDJFXDB`) | 🟡 WORKAROUND | Tidak ada 1-FX `Rev Roll` identik; gunakan `Rev Delay` atau `dump` | Rendah | Tidak |
| A23 | **ROBOT** | Efek suara robotik/ring-mod (`RB730` hlm. 184) | `FDR Ring` (`#1 Strength %`, `#2 Freq Hz`, `#3 Mode`, `VDJFXDB`) | 🟡 WORKAROUND | Karakter mirip ring-mod; tidak 100% identik vocoder RB7 | Rendah | Tidak |
| A24 | **MELODIC** | Memotong/mengulang fragmen dengan tangga nada (`RB730` hlm. 184) | `Rider` / `Scale Down` / `FDR Tone` (`VDJFXDB`) | 🟠 SEBAGIAN | Efek musikal VDJ 2026 mirip tetapi preset pola berbeda | Rendah | Tidak |
| A25 | **VINYL BRAKE** | Melambatkan putaran seperti mematikan turntable (`RB730` hlm. 184, 188) | `VinylBrake` (`#1 Strength x`, `#2 Length bt`, `#3 Echo`, `#4 Repeat`, `BPF`, `VDJFXDB`) | ✅ IDENTIK | Dipakai di `Stems S/R` & `RB Pad FX 2` SHIFT | Rendah | Ya |
| A26 | **HELIX** | Mempercepat/memperpendek loop audio naik secara bertahap (`RB730` hlm. 184) | `Helix` (`#1 Strength %`, `#2 Length bt`, `#3 Time %`, `#4 Speed %`, `VDJFXDB`) | ✅ IDENTIK | Tersedia native di VDJ 2026 & `RB Pad FX 2` SHIFT | Rendah | Tidak |
| A27 | **LOW CUT ECHO** | Echo dengan potongan bass (`RB730` hlm. 184) | `Low Cut Echo` (`#1 Strength %`, `#2 Length bt`, `#3 Feedback %`, `#4 Swing %`, `VDJFXDB`) | ✅ IDENTIK | Tersedia native di VDJ 2026 | Rendah | Tidak |
| A28 | **MOBIUS SAW / MOBIUS TRI** | Osilator tak berujung (Shepard tone) naik/turun (`RB730` hlm. 184) | `Mobius Saw` & `Mobius Tri` (`#1 Strength %`, `#2 Length bt`, `#3 Echo %`, `Reverse`, `VDJFXDB`) | ✅ IDENTIK | Tersedia native di VDJ 2026 | Rendah | Tidak |
| A29 | **ENIGMA JET** | Jet flanger naik/turun tak berujung (`RB730` hlm. 184) | `Enigma Jet` (`#1 Strength %`, `#2 Speed bt`, `VDJFXDB`) | ✅ IDENTIK | Tersedia native di VDJ 2026 | Rendah | Tidak |
| A30 | **MT DELAY (Multi-Tap)** | Multi-tap delay ritmis (`RB730` hlm. 184) | `MT Delay` (`#1 Strength %`, `#2 Length bt`, `Trailing Stop`, `VDJFXDB`) | ✅ IDENTIK | Tersedia native di VDJ 2026 | Rendah | Tidak |
| A31 | **CFX: SPACE / DUB ECHO / SWEEP / NOISE / CRUSH / FILTER / JET / PITCH / GATE-COMP** | 9 tipe Sound Color FX pada knob CFX (`RB730` hlm. 186–187) | VDJ Color FX bawaan: `Filter`, `Noise`, `Echo`, `Flanger`/`Jet`, `Distortion`/`Bitcrusher`, `Reverb`, `Pitch`, `Cut` (`VDJFXDB`) | 🟠 SEBAGIAN | 7/9 sangat dekat; `SWEEP` (notch+bandpass) & `GATE/COMP` berbeda karakter | Rendah | Ya |
| A32 | **CFX PARAMETER Knob** | Knob sekunder mengatur resonansi/feedback CFX (`RB730` hlm. 186) | `colorfx_slider` (`VDJVRB`) — FLX4 tidak punya knob fisik Parameter CFX terpisah | 🟡 WORKAROUND | Diatur via UI VDJ (FLX4 sendiri di RB7 juga tidak punya knob fisik ini) | Rendah | Tidak |
| A33 | **Scene FX (di Pad FX)** | Parameter tipe `SCENE FX` khusus Pad FX (`RB730` hlm. 189) | Tidak ada tipe `Scene FX` terpisah; ditiru via `padfx` multi-parameter | 🔴 MUSTAHIL(+pengganti) | Pengganti: kombinasi `padfx` `Echo Out` / `LFO Filter` / `Riser` (`VDJFXDB`) | Rendah | Tidak |
| A34 | **Beat FX Quantize / Auto BPM / Tap** | Sinkronisasi FX ke beatgrid deck atau tap BPM (`RB730` hlm. 183; `FLX4M` hlm. 32) | VDJ otomatis sinkron ke BPM deck aktif; `SHIFT+BEAT ◀/▶` | 🟢 NATIVE | Bawaan `PIFLX4` + VDJ | Rendah | Ya |

---

## Bagian B — Kontrol Fisik DDJ-FLX4 (Normal + SHIFT + 8 Pad Mode)

**Verifikasi Cakupan Kontrol MIDI (Audit G7):**
- **Sumber MIDI List Silang (`MIXXXFLX4` — `Pioneer-DDJ-FLX4.midi.xml`):** **281** input MIDI (`Channel1`: 100, `Channel2`: 99, `PadMode`: 16, `EffectRack`: 11, `EQ`: 12, `QuickEffect/CFX`: 4, `Master`: 4, `Library`: 3, `Sampler 1–16`: 32) = **62 tipe kontrol unik ternormalisasi** (setelah menggabungkan simetri Deck 1/2 & array Pad 1–8) + **112 output LED**.
- **Manual Fisik (`FLX4M` hlm. 11–36):** mencakup seluruh kontrol MIDI di atas + 3 kontrol audio analog non-MIDI (`MASTER LEVEL`, `HEADPHONES LEVEL`, `MIC LEVEL`/`MIC ATT`).
- **Cakupan Matriks Bagian B:** **52 baris (`B01`–`B52`)** — **dicocokkan ke Mixxx `Pioneer-DDJ-FLX4.midi.xml` saja** (`62/62` tipe kontrol MIDI ternormalisasi / `281` input MIDI) + kontrol audio fisik di `FLX4M` (naik dari 46 baris setelah menambahkan `B47`–`B52` dan memecah `IN`/`OUT`/`RELOOP/EXIT` + `SHIFT`). **Catatan keterbatasan:** PDF *List of MIDI Messages* resmi Pioneer/AlphaTheta **gagal diunduh** (HTTP 403 Cloudflare), sehingga cakupan MIDI **tidak diklaim 100% terhadap daftar MIDI resmi Pioneer** — hanya dicocokkan ke preset Mixxx + manual pengguna `FLX4M`.
- **Aturan Keras:** `PIFLX4` bawaan VDJ terenkripsi & bersifat native. **JANGAN** membuat mapper FLX4 dari nol. Penyesuaian tombol non-pad yang berbeda hanya dicatat di `TODO_SAYA.md` sebagai opsi override 1 baris melalui UI VDJ (`Settings → Controllers → Mapping`) bila user menginginkannya.

### B1. Browse & Load

| ID | Fitur RB7 | Perilaku persis RB7 (URL+hlm) | Padanan VDJ (verb/setting/FX) | Status | Implementasi | Risiko | Tes fisik? |
|---|---|---|---|---|---|---|---|
| B01 | **Rotary Selector (Putar)** | Scroll daftar track / tree (`FLX4M` hlm. 12) | `browser_scroll` (`PIFLX4` native) | 🟢 NATIVE | Bawaan `PIFLX4` | Rendah | Ya |
| B02 | **Rotary Selector (Tekan)** | Pindah fokus tree ↔ track list / buka folder (`FLX4M` hlm. 12) | `browser_enter` / `browser_folder` (`PIFLX4` native) | 🟢 NATIVE | Bawaan `PIFLX4` | Rendah | Ya |
| B03 | **`SHIFT + Rotary` (Putar)** *(T7)* | Zoom Enlarged Waveform (`FLX4M` hlm. 12; `MIXXXFLX4` `0xB6 0x64`) | `zoom` (`PIFLX4` native — perlu verifikasi arah zoom) | ⚪ TIDAK TERVERIFIKASI | Cek fisik saat tes FLX4 (`TEST_CHECKLIST.md`) | Rendah | Ya |
| B04 | **`SHIFT + Rotary` (Tekan)** *(T7)* | Pindah tree ↔ track list / tutup folder (`FLX4M` hlm. 12; `MIXXXFLX4` `0x96 0x42`) | `browser_window` / `browser_open_folder off` (`VDJVRB`) | ⚪ TIDAK TERVERIFIKASI | Cek fisik pada `PIFLX4` | Rendah | Ya |
| B05 | **`LOAD 1` / `LOAD 2` (1x & 2x Tekan)** | 1x = Load track; 2x cepat = Instant Doubles (`FLX4M` hlm. 13) | `load` & `clone_from_deck` (`PIFLX4` native) | 🟢 NATIVE | Bawaan `PIFLX4` | Rendah | Ya |
| B06 | **`SHIFT + LOAD 1`** *(T7)* | Tampilkan/sembunyikan **Related Tracks** (`FLX4M` hlm. 13) | VDJ `browser_window 'genius'` / `related` (tidak identik di `PIFLX4`) | 🟠 SEBAGIAN | `PIFLX4` native biasanya melakukan `eject`/`sort`; opsi override di `TODO_SAYA.md` | Sedang | Ya |
| B07 | **`SHIFT + LOAD 2`** *(T7)* | Toggle **Enlarged Browse View** (layar browse penuh) (`FLX4M` hlm. 13) | `browser_zoom` (`VDJVRB`; juga dipetakan ke `SPACE` di `Keyboard - RB-Style.xml`) | 🟡 WORKAROUND | Tersedia via `SPACE` (keyboard) atau override 1-baris UI VDJ | Rendah | Ya |

### B2. Deck Controls (Transport, Jog, Tempo, Loop, Sync — Deck 1 & 2)

| ID | Fitur RB7 | Perilaku persis RB7 (URL+hlm) | Padanan VDJ (verb/setting/FX) | Status | Implementasi | Risiko | Tes fisik? |
|---|---|---|---|---|---|---|---|
| B08 | **`PLAY/PAUSE`** | Play / Pause track (`FLX4M` hlm. 18) | `play_pause` (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B09 | **`SHIFT + PLAY/PAUSE`** *(T4)* | **Tidak ada fungsi di RB7** (Stutter hanya Serato, `FLX4M` hlm. 23) | Di `PIFLX4` VDJ dapat memicu stutter/retrigger; di RB7 kosong | 🟢 NATIVE | Catat perbedaan kecil vs Serato; tidak perlu diubah | Rendah | Tidak |
| B10 | **`CUE`** | CDJ Back Cue + Cue Point Sampler saat pause (`FLX4M` hlm. 18) | `cue_stop` + `cueMode=cue` (`VDJOPT`, `settings.keep.json`) | ✅ IDENTIK | Bawaan `PIFLX4` + `cueMode=cue` | Rendah | Ya |
| B11 | **`SHIFT + CUE`** *(T5)* | Kembali ke awal track (`FLX4M` hlm. 18; `MIXXXFLX4` `0x90 0x48`) | `goto_start` (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B12 | **Jog Wheel (Atas, Vinyl ON)** | Sentuh & putar = Scratch (`FLX4M` hlm. 19) | `jogwheel` + `vinylMode=yes` (`settings.keep.json`) | ✅ IDENTIK | Bawaan `PIFLX4` + `vinylMode=yes` | Rendah | Ya |
| B13 | **Jog Wheel (Sisi luar / Vinyl OFF)** | Pitch bend sementara (`FLX4M` hlm. 19) | `jogwheel` outer ring (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B14 | **`SHIFT + Jog Wheel`** | Fast forward / fast rewind (pencarian cepat) (`FLX4M` hlm. 19; `MIXXXFLX4` `0xB0 0x29`) | Fast search (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B15 | **Tempo Slider** | Ubah kecepatan playback; arah tarik turun = lebih cepat (`FLX4M` hlm. 17) | `pitch` (`PIFLX4` native, 14-bit MSB/LSB) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B16 | **`BEAT SYNC` (Tekan & Tahan ≥1d)** | Tekan = Beat Sync on/off; tahan ≥1d = Set Master Deck (`FLX4M` hlm. 17, 21) | `sync` & `masterdeck` (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B17 | **`SHIFT + BEAT SYNC`** *(T3)* | **Siklus TEMPO RANGE** (`±6%` → `±10%` → `±16%` → `WIDE`, `FLX4M` hlm. 17, 21; `MIXXXFLX4` `0x90 0x60`) | `pitch_range "6,10,16,100" +1` (`VDJVRB`) | ⚪ TIDAK TERVERIFIKASI | Verifikasi di fisik apakah `PIFLX4` sudah memutar range `6/10/16/100` atau `6/12/25/100` (jika beda → override 1 baris di `TODO_SAYA.md`) | Rendah | Ya |
| B18 | **`IN / 4 BEAT` (Loop In & Hold ≥1d = 4-Beat Loop)** | Tekan = Set Loop In; tahan ≥1d = 4-Beat Auto Loop (`FLX4M` hlm. 15; `MIXXXFLX4` `0x90 0x10`) | `loop_in` / `loop 4` (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B19 | **`OUT` (Loop Out)** | Tekan = Set Loop Out (`FLX4M` hlm. 15; `MIXXXFLX4` `0x90 0x11`) | `loop_out` (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B20 | **`RELOOP / EXIT` & `SHIFT + RELOOP / EXIT`** | Tekan = Reloop / Exit loop (`0x90 0x4D`); `SHIFT` = Active Loop toggle (`0x90 0x50`, `FLX4M` hlm. 15) | `reloop_exit` (`PIFLX4` native); Active Loop via `loop_load` / Saved Loop di VDJ (tidak otomatis trigger saat playhead lewat tanpa Saved Loop aktif) | 🟠 SEBAGIAN | Reloop/Exit native; Active Loop otomatis saat playhead lewat terbatas | Rendah | Ya |
| B21 | **`CUE/LOOP CALL ◀ / ▶`** *(Gate G-D)* | Panggil Memory Cue/Loop prev/next; saat loop aktif = `1/2X` / `2X` (`FLX4M` hlm. 16) | Saat loop = `loop_half`/`loop_double` (native); di luar loop VDJ tidak punya pool Memory Cue terpisah → `goto_cue -1/+1` (`VDJVRB`) | 🟠 SEBAGIAN | Tercatat di **Decision Gate G-D** (`TODO_SAYA.md`) | Sedang | Ya |
| B22 | **`SHIFT + CUE/LOOP CALL ◀ / ▶`** *(Gate G-D)* | `SHIFT+◀` = Delete Memory Cue/Loop; `SHIFT+▶` = Save Memory Cue/Loop (`FLX4M` hlm. 16) | `delete_cue` / `set_cue` (`VDJVRB`) — tanpa pool Memory Cue terpisah dari Hot Cue | 🟠 SEBAGIAN | Tercatat di **Decision Gate G-D** (`TODO_SAYA.md`) | Sedang | Ya |

### B3. Mixer & Effects Section

| ID | Fitur RB7 | Perilaku persis RB7 (URL+hlm) | Padanan VDJ (verb/setting/FX) | Status | Implementasi | Risiko | Tes fisik? |
|---|---|---|---|---|---|---|---|
| B23 | **`TRIM` 1/2** | Gain per channel (`FLX4M` hlm. 25) | `gain` (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B24 | **`EQ HI / MID / LOW` 1/2** | 3-band EQ / Isolator (`FLX4M` hlm. 25) | `eq_high/mid/low` + `eqMode=Frequency` (`settings.keep.json`) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B25 | **`CFX` Knob 1/2** | Tengah=OFF; kiri=LPF/FX-, kanan=HPF/FX+ (`FLX4M` hlm. 25) | `filter` / Color FX (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B26 | **`SMART CFX` & `SHIFT + SMART CFX`** | On/Off Smart CFX; `SHIFT` = ganti 8 preset (`FLX4M` hlm. 25, 70) | `PIFLX4` native Smart CFX / Color FX cycle | 🟠 SEBAGIAN | Bawaan `PIFLX4` (preset berbeda dari 8 nama RB7) | Rendah | Ya |
| B27 | **Channel `CUE` 1/2 & `SHIFT + CUE`** | Tekan = PFL headphone; `SHIFT + tap` = BPM Tap deck (`FLX4M` hlm. 26) | `pfl` (`PIFLX4` native); `SHIFT+CUE` = `tap_bpm` / `quantize` tergantung firmware/mapper | ⚪ TIDAK TERVERIFIKASI | Cek fisik pada `PIFLX4` | Rendah | Ya |
| B28 | **Channel Faders 1/2 & `SHIFT + Fader`** | Volume channel; `SHIFT + slide` = Fader Start (`FLX4M` hlm. 26) | `volume` (`PIFLX4` native); `faderStart` di `VDJOPT` | 🟢 NATIVE | Bawaan `PIFLX4` | Rendah | Ya |
| B29 | **Crossfader & `SHIFT + Crossfader`** | Blend Deck 1 ↔ 2; `SHIFT + slide` = Fader Start (`FLX4M` hlm. 26) | `crossfader` + `crossfaderCurve` (`Full` vs `Smooth` → **Gate G-C**) | 🟢 NATIVE | Bawaan `PIFLX4`; lihat **Gate G-C** | Rendah | Ya |
| B30 | **`SMART FADER`** | Auto BPM sync + EQ LOW swap + Echo saat crossfader/channel fader digerakkan (`FLX4M` hlm. 26, 72) | `smart_fader` / `effect_mixfx` (`VDJVRB`, `PIFLX4` native) | 🟢 NATIVE | Bawaan `PIFLX4` + VDJ 2026 | Rendah | Ya |
| B31 | **`MASTER LEVEL` & `HEADPHONES LEVEL` Knobs** | Knob volume analog/internal Master RCA & Headphone FLX4 (`FLX4M` hlm. 25–27) | Hardware audio FLX4 langsung (tidak butuh MIDI; lihat `docs/AUDIO_SETUP.md` untuk Skenario B `fake_master`) | ✅ IDENTIK | Hardware FLX4 | Rendah | Ya |
| B32 | **`BEAT FX CH SELECT` (1 / 2 / 1&2)** | Pilih target channel Beat FX (`FLX4M` hlm. 31) | `effect_arm_deck` (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B33 | **`BEAT FX SELECT` & `SHIFT + SELECT`** | Pilih FX berikutnya; `SHIFT` = sebelumnya (`FLX4M` hlm. 31) | `effect_select +1/-1` (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B34 | **`BEAT ◀ / ▶` & `SHIFT + BEAT ◀ / ▶`** | Ubah divisi beat FX; `SHIFT+◀` = BPM Auto, `SHIFT+▶` = BPM Tap (`FLX4M` hlm. 32) | `effect_beats` (`PIFLX4` native) | ⚪ TIDAK TERVERIFIKASI | Cek fisik `SHIFT+BEAT ◀/▶` pada `PIFLX4` | Rendah | Ya |
| B35 | **`BEAT FX LEVEL/DEPTH`** | Wet/Dry depth Beat FX (`FLX4M` hlm. 32) | `effect_slider 1` (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B36 | **`BEAT FX ON/OFF` & `SHIFT + ON/OFF`** *(T6)* | Tekan = ON/OFF Beat FX; `SHIFT` = **Release FX ON/OFF** (`FLX4M` hlm. 32, 69) | `effect_active` (native); `SHIFT` perlu cek fisik apakah memicu Release FX di `PIFLX4` | ⚪ TIDAK TERVERIFIKASI | Cek fisik pada `PIFLX4` (alternatif: Pad 7–8 di `RB Pad FX 1` & Pad 4/8 di `RB Pad FX 2`) | Rendah | Ya |

### B4. Delapan (8) Performance Pad Modes DDJ-FLX4 *(T1 / T8 / T9)*

| ID | Fitur RB7 | Perilaku persis RB7 (URL+hlm) | Padanan VDJ (verb/setting/FX) | Status | Implementasi | Risiko | Tes fisik? |
|---|---|---|---|---|---|---|---|
| B37 | **Mode 1: `HOT CUE`** | Pad 1–8 = Hot Cue A–H; `SHIFT+Pad` = hapus cue (`FLX4M` hlm. 56) | `PIFLX4-page1=hotcues` (`hot_cue 1..8`, `delete_cue 1..8`) | ✅ IDENTIK | Aktif di `settings.keep.json` (`page1=hotcues`) | Rendah | Ya |
| B38 | **Mode 2: `SHIFT + HOT CUE` = `KEYBOARD`** | Pad 1–8 mainkan Hot Cue aktif dengan pitch `+4..+7` & `±0..+3`; `SHIFT+7/8` geser oktaf (`FLX4M` hlm. 62–63) | `PIFLX4-page4=keycue` (`keycue_pad`, `keycue_pad_page`, `VDJVRB`) | ✅ IDENTIK | Aktif di `settings.keep.json` (`page4=keycue`) | Rendah | Ya |
| B39 | **Mode 3: `PAD FX1`** | Pad 1–8 = Bank 1 (A–H), `SHIFT+Pad` = Bank 1 (I–P) (`FLX4M` hlm. 58; `RB730` hlm. 134) | `PIFLX4-page2=RB Pad FX 1` (`padfx`, `VDJVRB`) | 🟡 WORKAROUND | Diperkaya SHIFT 9–16 di [files/Pads/RB Pad FX 1.xml](../files/Pads/RB%20Pad%20FX%201.xml) | Rendah | Ya |
| B40 | **Mode 4: `SHIFT + PAD FX1` = `PAD FX2`** | Pad 1–8 = Bank 2 (Q–X), `SHIFT+Pad` = Bank 2 (Y–AF) (`FLX4M` hlm. 58, 124) | [files/Pads/RB Pad FX 2.xml](../files/Pads/RB%20Pad%20FX%202.xml) (dibuat baru!) | 🟡 WORKAROUND | Siap pakai di `files/Pads/RB Pad FX 2.xml`; lihat slot di **Gate G-A** | Rendah | Ya |
| B41 | **Mode 5: `BEAT JUMP`** *(Gate G-A)* | Pad 1–8 = `-1/+1/-2/+2/-4/+4/-8/+8` beats; `SHIFT+7/8` ubah ukuran (`FLX4M` hlm. 59–60) | `goto -1/+1/-2/+2/-4/+4/-8/+8` (`VDJVRB`) di [files/Pads/RB Beat Jump.xml](../files/Pads/RB%20Beat%20Jump.xml) | 🟡 WORKAROUND | **Saat ini slot `page7` dipakai `Stems S` atas pilihan user.** File `RB Beat Jump.xml` disiapkan untuk **Gate G-A** | Sedang | Ya |
| B42 | **Mode 6: `SHIFT + BEAT JUMP` = `BEAT LOOP`** *(Gate G-A)* | Pad 1–8 = Loop `1/4, 1/2, 1, 2, 4, 8, 16, 32` beats (`FLX4M` hlm. 64) | [files/Pads/RB Loops.xml](../files/Pads/RB%20Loops.xml) (`loop 0.25..32`) | ✅ IDENTIK | **Saat ini slot `page6` dipakai `Stems R`, `RB Loops` di `page5`.** Opsi swap di **Gate G-A** | Rendah | Ya |
| B43 | **Mode 7: `SAMPLER`** | Deck 1 = Slot 1–8, Deck 2 = Slot 9–16; `SHIFT+Pad` = stop/load (`FLX4M` hlm. 61–62) | `sampler_pad 1..8`, `sampler_pad_shift` (`PIFLX4` native) | 🟢 NATIVE | Bawaan `PIFLX4` (jika `page3`/`page0` dikembalikan dari `Stems R`) | Rendah | Ya |
| B44 | **Mode 8: `SHIFT + SAMPLER` = `KEY SHIFT`** *(Gate G-B)* | Pad 1–8 = geser key semitone (`+4..+7`, `±0..+3`) + `KEY SYNC` / `KEY RESET` (`FLX4M` hlm. 65; `PADED` hlm. 12) | [files/Pads/RB Key Shift.xml](../files/Pads/RB%20Key%20Shift.xml) (`key_move`, `key_match_button`, `VDJVRB`) | 🟡 WORKAROUND | Diperkaya `key_match_button` (Key Sync) di SHIFT; penempatan slot di **Gate G-B** | Rendah | Ya |
| B45 | **Stems Performance Pads (RB7 Stems Mode)** | 3 atau 4 Stems: VOCAL/INST/BASS/DRUMS + Stem FX + Stem ISO (`RB730` hlm. 214–216; `PADED` hlm. 13) | `Stems S.xml` (`page7`) & `Stems R.xml` (`page6`) — sudah teruji fisik! | ✅ IDENTIK | Dipertahankan utuh (jangan ubah isi `Stems S.xml` / `Stems R.xml`) | Rendah | Ya |
| B46 | **Pad Mode Extra (Slicer / Seq. Call / Active Censor / Sample Scratch)** | Dapat diakses via Pad Editor RB7 (`PADED` hlm. 10–13; `RB730` hlm. 200–213) | VDJ punya `slicer 1..8`, `dump`, `sampler_load_to_deck` (`VDJVRB`); tidak ada Sequencer pola bawaan | 🔴 MUSTAHIL(+pengganti) | Slicer & Sample Scratch tersedia di VDJ; Sequencer 8-pattern tidak ada pengganti native | Rendah | Tidak |
| B47 | **`SHIFT` Button (Deck 1 & Deck 2)** | Modifier lapisan kedua untuk seluruh tombol/pad/jog (`FLX4M` hlm. 18; `MIXXXFLX4` `0x90 0x3F` / `0x91 0x3F`) | `shift` (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B48 | **`SHIFT + IN` & `SHIFT + OUT` (Loop In/Out Adjust)** | Geser titik Loop In / Loop Out memakai Jog Wheel saat loop aktif (`FLX4M` hlm. 15; `MIXXXFLX4` `0x90 0x4C` / `0x90 0x4E`) | `loop_adjust` / `loop_in` + `loop_out` (`PIFLX4` native) | 🟢 NATIVE | Bawaan `PIFLX4` | Rendah | Ya |
| B49 | **`HEADPHONES MASTER CUE` Button** | Kirim sinyal Master ke headphone untuk preview campuran (`FLX4M` hlm. 26) | `headphone_mix` / Master Cue (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B50 | **`HEADPHONES MIXING` Knob (CUE ↔ MASTER)** | Balance headphone antara channel PFL dan Master (`FLX4M` hlm. 27; `MIXXXFLX4` `0xB6 0x2C`) | `headphone_mix` (`PIFLX4` native) | ✅ IDENTIK | Bawaan `PIFLX4` | Rendah | Ya |
| B51 | **`MIC LEVEL` Knob & `MIC ATT` (Attenuator)** | Level input mikrofon & attenuator belakang hardware FLX4 (`FLX4M` hlm. 27, 35) | Hardware audio internal FLX4 (tercampur langsung di DSP FLX4, juga muncul di USB Master) | ✅ IDENTIK | Hardware FLX4 | Rendah | Tidak |
| B52 | **`SHIFT + Pad 7/8` pada Beat Jump / Key Shift / Keyboard (Range/Octave Shift)** | Geser ukuran Beat Jump (`0x98 0x26/27`) atau rentang oktaf/semitone (`0x98 0x76/77`, `FLX4M` hlm. 60, 63, 65) | `RB Beat Jump.xml` (`shift_pad1..8`), `RB Key Shift.xml` (`shift_pad1/2/7/8`), `keycue` (`PIFLX4-page4`) | 🟡 WORKAROUND | Terimplementasi di XML pad (`RB Beat Jump`, `RB Key Shift`, `keycue`) | Rendah | Ya |

---

## Bagian C — Perilaku Inti, Preferences (`RB730` hlm. 230–252 / `RB728` hlm. 223–244) & Menu List (`RB730` hlm. 253–258)

*(Lihat tabel rinci seluruh opsi Preferences beserta default RB7, padanan VDJ terverifikasi, dan nilai terapan di [docs/RB7_PREFERENCES_TABLE.md](RB7_PREFERENCES_TABLE.md).)*

### C1. Preferences — View & Color (`RB730` hlm. 230–236)

| ID | Fitur RB7 | Perilaku persis RB7 (URL+hlm) | Padanan VDJ (verb/setting/FX) | Status | Implementasi | Risiko | Tes fisik? |
|---|---|---|---|---|---|---|---|
| C01 | **View > Language & Tooltips** | Pilihan bahasa UI & tooltip hover (`RB730` hlm. 230) | `language`, `tooltips` (`VDJOPT`) | 🟢 NATIVE | Bawaan VDJ | Rendah | Tidak |
| C02 | **View > Browse (Font, Line Space, Center Selected, Played Color)** | Ukuran font, spasi baris, warna track sudah diputar (`RB730` hlm. 230–231) | `browserPadding=Small`, `fontSize` (`VDJOPT`), warna played track bawaan VDJ (`settings.keep.json`) | 🟢 NATIVE | Aktif di `settings.keep.json` | Rendah | Tidak |
| C03 | **View > Hide Title / Artist / Artwork** | Mode privasi menyembunyikan judul/artis saat streaming (`RB730` hlm. 231) | Tidak ada 1-klik toggle di skin `RB7 Performance` | 🔴 MUSTAHIL(+pengganti) | Pengganti: ubah kolom browser atau overlay OBS | Rendah | Tidak |
| C04 | **View > Key Display Format (`Classic` / `Alphanumeric`)** | `Classic` (Cm, Fm) vs `Alphanumeric` (5A, 4A) (`RB730` hlm. 231) | `keyDisplay=Musical` (`Classic`) atau `Harmonic` (`Alphanumeric`) (`VDJOPT`) | ✅ IDENTIK | Aktif `Musical` di `settings.keep.json` (lihat **Gate G-C**) | Rendah | Tidak |
| C05 | **View > Waveform Drawing Rate & Color (`BLUE`/`RGB`/`3Band`)** | FPS waveform & skema warna frekuensi 3-band (`RB730` hlm. 231, 236) | `skinFPS=30`, `waveUseFrequency=yes`, `coloredWaveforms=neutral` (`settings.keep.json`) | ✅ IDENTIK | Aktif di `settings.keep.json` | Rendah | Tidak |
| C06 | **View > Beat Count Display (3 Mode)** | Bars dari awal, atau hitung mundur Bars/Beats ke Memory Cue berikutnya (`RB730` hlm. 231) | `beatCounterRange=16` (`VDJOPT`); hitung mundur ke Memory Cue tidak ada | 🟠 SEBAGIAN | Aktif `beatCounterRange=16` | Rendah | Tidak |
| C07 | **View > Click on Waveform for PLAY & CUE** | Klik waveform melompat langsung atau hanya saat pause (`RB730` hlm. 232) | `song_pos` (`VDJVRB`) / klik overview waveform VDJ (`loadSecurity` mencegah timpa saat main) | 🟢 NATIVE | Bawaan VDJ | Rendah | Tidak |
| C08 | **View > Switch JOG Display & Traffic Light** | Tampilan JOG (`CURRENT CUE/SLIP` vs `HOT CUE COUNTDOWN`) + ikon hijau key cocok (`RB730` hlm. 232) | `$spinner=2` (Needle+Text) di skin; VDJ mewarnai key harmonis di browser (`get_key_color`) | 🟠 SEBAGIAN | Aktif di `RB7 Performance.zip` + browser VDJ | Rendah | Tidak |
| C09 | **View > Layout (Media Browser, Playlist Palette, Deck Sync Rate, Phrases, Vocal, Effect Panel, 4-Deck Order, PAD Mode Auto)** | Mengatur panel yang tampil di PERFORMANCE mode (`RB730` hlm. 233–235) | Menu Layout/Racks pada skin `RB7 Performance` (`Compact`, `Waveform Above`, `Effects Rack`); tidak ada Phrase Analysis bar otomatis | 🟠 SEBAGIAN | Default skin `Compact` + `Above` | Rendah | Tidak |
| C10 | **View > Color (Dark/Light Skin, Hot Cue Color Palette, Pad FX / Sampler Color)** | Tema gelap/terang & palet warna cue (`CDJ`/`COLD`/`COLORFUL`) (`RB730` hlm. 236) | Skema `RB7 Dark` di `RB7 Performance.zip` + warna pad per XML | ✅ IDENTIK | Aktif di `RB7 Performance.zip` & Pad XML | Rendah | Tidak |

### C2. Preferences — Controller (Deck, Mixer, Effect, Sampler, Recordings, Mix Point Link, Others) (`RB730` hlm. 241–246)

| ID | Fitur RB7 | Perilaku persis RB7 (URL+hlm) | Padanan VDJ (verb/setting/FX) | Status | Implementasi | Risiko | Tes fisik? |
|---|---|---|---|---|---|---|---|
| C11 | **Deck > Eject / Load Lock & Needle Lock** | Cegah load/eject/needle drop saat deck sedang play (`RB730` hlm. 241) | `loadSecurity=silent` (`VDJOPT`, `settings.keep.json`) | ✅ IDENTIK | Aktif di `settings.keep.json` (`loadSecurity=silent`) | Rendah | Tidak |
| C12 | **Deck > Auto Cue & Level** | Otomatis lompat ke First Beat / Cue pertama saat load (`RB730` hlm. 241) | `autoCue=skip silence` (`VDJOPT`, `settings.keep.json`) | ✅ IDENTIK | Aktif di `settings.keep.json` (`autoCue=skip silence`) | Rendah | Ya |
| C13 | **Deck > Vinyl Speed Adjust (Touch/Brake & Release/Start)** | Kecepatan perlambatan/akselerasi saat pause/play (`RB730` hlm. 241) | `rampStopTime` / `rampStartTime` (`VDJOPT`) | 🟢 NATIVE | Bawaan VDJ (default instan = 0ms) | Rendah | Tidak |
| C14 | **Deck > Continuous Playing** | Otomatis putar track berikutnya di playlist (`RB730` hlm. 241) | `automix` / Continuous play VDJ (`VDJVRB`) | 🟢 NATIVE | Bawaan VDJ | Rendah | Tidak |
| C15 | **Deck > BEAT/BPM SYNC (Sync Type + Double/Half BPM)** | Beat Sync (tempo+phase) vs BPM Sync (tempo saja), dukung 2x/0.5x BPM (`RB730` hlm. 242) | `sync` (`VDJVRB`) + `autoBPMMatch=no`, `autoPitchLock`, `smartPlay` (`VDJOPT`) | ✅ IDENTIK | Bawaan VDJ + `autoBPMMatch=no` di `settings.keep.json` | Rendah | Ya |
| C16 | **Deck > HOT CUE (Smart Cue & Gate Cue)** | Hot Cue langsung play (`RB730` hlm. 242; Gate Cue opsional saat pause) | `hotcueMode=play`, `smartCue=no`, `updateHotCueOnCueCombo=yes` (`VDJOPT`, `settings.keep.json`) | ✅ IDENTIK | Aktif di `settings.keep.json` (`hotcueMode=play`, `smartCue=no`) | Rendah | Ya |
| C17 | **Deck > AUTO BEAT LOOP & Quantize (SNAP + QUANTIZE + All Decks)** | Quantize loop, cue, beat jump ke grid 1/4..1 beat (`RB730` hlm. 242, 246) | `quantizeLoop=yes`, `quantizeSetCue=yes`, `globalQuantize=1 beat` (`VDJOPT`, `settings.keep.json`) | ✅ IDENTIK | Aktif di `settings.keep.json` | Rendah | Ya |
| C18 | **Mixer > Auto Gain & Headroom / Output Level (`-21..-3dB/NONE`)** | Auto gain per track + headroom internal (`RB730` hlm. 243) | `autoGain=auto`, `zeroDB` (`VDJOPT`, `settings.keep.json`) | ✅ IDENTIK | Aktif di `settings.keep.json` | Rendah | Tidak |
| C19 | **Mixer > EQ (`DJM-900NXS/NXS2` vs `ISOLATOR`)** | EQ -26dB cut vs Isolator -∞ kill (`RB730` hlm. 243) | `eqMode=Frequency`, `equalizerFrequencySpread=Default` (EQ) / `Full Kill` (`VDJOPT`) + `eq_kill_high/mid/low` (`VDJVRB`) | ✅ IDENTIK | Aktif `eqMode=Frequency` & `equalizerFrequencySpread=Default` di `settings.keep.json` | Rendah | Ya |
| C20 | **Mixer > Channel Fader Curve & Crossfader Curve** | 3 kurva fader & kurva crossfader (`RB730` hlm. 243) | `crossfaderCurve` (`Full` / `Smooth` / `Scratch` / `Cut`, `VDJVRB`) | ✅ IDENTIK | Lihat **Gate G-C** (`Full` vs `Smooth`) | Rendah | Ya |
| C21 | **Sampler > 16 Slot × 4 Bank + Volume + Gain + Sync** | 16 slot sampler, 4 bank, mode One-Shot/Loop/Gate (`RB730` hlm. 195–199, 244) | VDJ Sampler (unlimited banks, `sampler_mode`, `sampler_volume`, `VDJVRB`) | 🟢 NATIVE | Bawaan VDJ | Rendah | Tidak |
| C22 | **Recordings (WAV, auto-split, path)** | Rekam Master / Mic ke WAV (`RB730` hlm. 244) | `record` (`CTRL+RETURN` di `Keyboard - RB-Style.xml`, WAV/MP3/FLAC) | 🟢 NATIVE | Bawaan VDJ + shortcut `CTRL+RETURN` | Rendah | Tidak |
| C23 | **MIX POINT LINK** | Transisi otomatis antar 2 track memakai Mix-In / Mix-Out point (`RB730` hlm. 223–228, 245) | `automix` + `automix_editor` (Mix-In/Out POI di VDJ, `VDJVRB`) | 🟡 WORKAROUND | Konsep sama via Automix POI Editor VDJ (bukan nama Mix Point Link) | Rendah | Tidak |
| C24 | **Ableton Link** | Sinkronisasi jam tempo jaringan dengan Ableton / DAW (`RB730` hlm. 246) | Ableton Link native di VDJ (`VDJOPT`) | 🟢 NATIVE | Bawaan VDJ 2026 | Rendah | Tidak |

### C3. Preferences — Keyboard, Advanced, DVS, Extensions & Fitur Khusus (`RB730` hlm. 200–222, 247–252)

| ID | Fitur RB7 | Perilaku persis RB7 (URL+hlm) | Padanan VDJ (verb/setting/FX) | Status | Implementasi | Risiko | Tes fisik? |
|---|---|---|---|---|---|---|---|
| C25 | **Keyboard Shortcuts (Performance 1 Preset)** | Pemetaan penuh Deck 1/2, Hot Cue, Loop, Sampler, Zoom, Browser (`RBKBD` hlm. 3–5; `RB730` hlm. 247) | [files/Mappers/Keyboard - RB-Style.xml](../files/Mappers/Keyboard%20-%20RB-Style.xml) | ✅ IDENTIK | Aktif & terverifikasi di `docs/SHORTCUTS.md` | Rendah | Ya |
| C26 | **Advanced > Database / Backup / Cloud Library Sync** | Backup DB lokal + sinkronisasi Dropbox/Google Drive (`RB730` hlm. 248) | VDJ memakai `database.xml` lokal + Cloud Drive streaming; tidak ada RB Cloud Library Sync | 🔴 MUSTAHIL(+pengganti) | Pengganti: backup manual/script `VDJ-Backups` | Rendah | Tidak |
| C27 | **Advanced > Analysis (BPM Range, Normal/Dynamic, Phrase, Vocal)** | Analisis BPM, Key, Phrase, Vocal position (`RB730` hlm. 249) | VDJ analisis BPM/Key/Stems otomatis; tidak ada Phrase bar (Intro/Chorus/Outro) | 🟠 SEBAGIAN | Bawaan VDJ; Phrase analysis tidak tersedia | Rendah | Tidak |
| C28 | **DVS (Timecode Vinyl/CD)** | Kontrol deck via timecode (`RB730` hlm. 250) | `timecode_active` (`VDJVRB`) — tidak dipakai di FLX4 | 🟢 NATIVE | Bawaan VDJ Pro Infinity | Rendah | Tidak |
| C29 | **Extensions > STEMS (Real-time 3/4 Stems, Quality/Speed)** | Pemisahan Vocal/Inst/Drums/(Bass) + Stem FX + Stem ISO (`RB730` hlm. 214–216, 251) | VDJ Stems 2.0 (5 komponen: Vocal/Instru/Bass/Kick/HiHat) + `Stems S.xml` & `Stems R.xml` | ✅ IDENTIK | **Keunggulan VDJ**: kualitas Stems 2.0 setara/lebih bersih dari RB7 | Rendah | Ya |
| C30 | **Extensions > GROOVE CIRCUIT** | Manipulasi drum loop real-time (Drum Swap, Drum Roll, Drum Trans, Drum Release, `RB730` hlm. 217–222, 251) | Tidak ada modul Groove Circuit native | 🔴 MUSTAHIL(+pengganti) | Pengganti: mute Drums via `Stems S/R` + mainkan drum loop di Sampler / Deck 3 | Rendah | Tidak |
| C31 | **Extensions > Video & Lighting (DMX)** | Video mixing & RB-DMX1 lighting (`RB730` hlm. 251–252) | VDJ Video Engine + DMX/OS2L native (`video_fx`, `VDJVRB`) | 🟢 NATIVE | Bawaan VDJ Pro Infinity | Rendah | Tidak |
| C32 | **Sequencer (P1–P8 Pattern Recorder)** | Rekam & panggil 8 pola sampler berulang (`RB730` hlm. 200–203) | Tidak ada step-sequencer bawaan di VDJ | 🔴 MUSTAHIL(+pengganti) | Pengganti: `sampler_rec` rekam loop sampler manual | Rendah | Tidak |
| C33 | **Slicer (8 Slice Loop/Continuous)** | Memotong 8 beat menjadi 8 pad untuk remix instan (`RB730` hlm. 204–206) | `slicer 1..8` (`VDJVRB`) | 🟢 NATIVE | Tersedia di halaman pad `Slicer` bawaan VDJ | Rendah | Tidak |
| C34 | **CAPTURE (Rekam 4/8 Beat ke Sampler)** | Tangkap potongan audio dari deck ke slot sampler (`RB730` hlm. 207–209) | `sampler_rec` / `sampler_start_rec` (`VDJVRB`) | 🟡 WORKAROUND | Tersedia via Sampler Record VDJ | Rendah | Tidak |
| C35 | **ACTIVE CENSOR (Rev Roll / Trans / Echo / V.Brake)** | Sensor kata otomatis pada rentang cue (`RB730` hlm. 210–212) | `dump while_pressed` (manual reverse censor, `VDJVRB`); tidak ada auto-censor POI | 🟠 SEBAGIAN | Manual via tombol `S`/`J` (keyboard) atau Censor pad | Rendah | Tidak |
| C36 | **SAMPLE SCRATCH** | Muat slot sampler ke deck untuk di-scratch dengan jog (`RB730` hlm. 213) | `sampler_load_to_deck` (`VDJVRB`) | 🟢 NATIVE | Bawaan VDJ | Rendah | Tidak |

### C4. Verifikasi Menu List Lengkap (`RB730` hlm. 253–258)

| ID | Fitur RB7 | Perilaku persis RB7 (URL+hlm) | Padanan VDJ (verb/setting/FX) | Status | Implementasi | Risiko | Tes fisik? |
|---|---|---|---|---|---|---|---|
| C37 | **File Menu (Import Track/Folder/Playlist, Export XML, Library Backup/Restore)** | Manajemen impor/ekspor koleksi & XML (`RB730` hlm. 253) | VDJ baca langsung folder Windows, XML Rekordbox (read-only), iTunes/Serato | 🟡 WORKAROUND | VDJ bisa membaca koleksi XML Rekordbox langsung di Browser → Rekordbox | Rendah | Tidak |
| C38 | **Edit Menu (Undo/Redo, Cut/Copy/Paste, Select All)** | Edit metadata/playlist (`RB730` hlm. 254) | Tag Editor VDJ (`browsed_file_info`, `CTRL+I`) | 🟢 NATIVE | Bawaan VDJ | Rendah | Tidak |
| C39 | **Track Menu (Analyze Track, Reload Tag, Auto Relocate, Add to Tag List, Delete)** | Analisis ulang, relokasi file hilang, Tag List (`RB730` hlm. 254–255) | Klik kanan track → `Analyze`, `Reload Tag`, `Check missing files`, `Add to Sidelist` | 🟢 NATIVE | Bawaan VDJ (`Sidelist` = Tag List) | Rendah | Tidak |
| C40 | **View Menu (2-Deck/4-Deck Horizontal/Vertical, Browse, Enlarged, Panel toggles)** | Ganti jumlah deck & tampilan panel (`RB730` hlm. 255–256) | Menu Layout pada skin `RB7 Performance` + `SPACE` (`browser_zoom`) | 🟡 WORKAROUND | Tersedia di top bar skin | Rendah | Tidak |
| C41 | **Playlist Menu (New Playlist, Intelligent Playlist, Folder, Export to USB)** | Buat playlist, Smart Playlist, ekspor CDJ USB (`RB730` hlm. 256) | Virtual Folder, Filter Folder (Smart Playlist); **Export USB CDJ tidak didukung VDJ** | 🟠 SEBAGIAN | Filter Folder = Intelligent Playlist; Export USB CDJ = 🔴 pakai RB7 Export mode | Rendah | Tidak |
| C42 | **Device / Export Mode (PRO DJ LINK, CDJ USB Sync Manager)** | Ekspor playlist/cue/grid ke USB untuk CDJ/XDJ (`RB730` hlm. 257) | Tidak ada di VDJ | 🔴 MUSTAHIL(+pengganti) | Pengganti: gunakan Rekordbox 7 Free (Export Mode) jika butuh USB CDJ | Rendah | Tidak |
| C43 | **My Page / Plan / Cloud / Subscription Menu** | Akun AlphaTheta & paket langganan (`RB730` hlm. 257) | Akun VirtualDJ Pro Infinity | 🔴 MUSTAHIL(+pengganti) | N/A (lisensi terpisah) | Rendah | Tidak |
| C44 | **Help Menu (Manual, Shortcuts, Update, System Info)** | Bantuan & pembaruan (`RB730` hlm. 258) | VDJ Settings → Licenses / Updates | 🟢 NATIVE | Bawaan VDJ | Rendah | Tidak |

---

## Bagian D — Library & Browser (`RB730` hlm. 36–80, 150–160)

| ID | Fitur RB7 | Perilaku persis RB7 (URL+hlm) | Padanan VDJ (verb/setting/FX) | Status | Implementasi | Risiko | Tes fisik? |
|---|---|---|---|---|---|---|---|
| D01 | **Browser Columns (Title, Artist, BPM, Key, Time, Rating, Color, Genre, Comment, Play Count)** | Kolom tabel dapat dikustomisasi & diurutkan (`RB730` hlm. 45) | Klik kanan header kolom browser VDJ (seluruh kolom tersedia) | ✅ IDENTIK | Bawaan VDJ | Rendah | Tidak |
| D02 | **Track Filter (BPM, Key, Rating, Color, My Tag)** | Filter cepat multi-kriteria pada daftar track (`RB730` hlm. 51) | Search bar VDJ + Filter Folder (`bpm > 120`, `key`, `rating`, `color`) | 🟡 WORKAROUND | Bawaan VDJ (sintaks search / Filter Folder) | Rendah | Tidak |
| D03 | **Traffic Light (Indikator Key Harmonis Hijau)** | Menyorot track dengan key kompatibel terhadap Master Deck (`RB730` hlm. 232) | VDJ mewarnai kolom Key otomatis (hijau/kuning) sesuai kecocokan harmonis Master Deck | ✅ IDENTIK | Bawaan VDJ | Rendah | Tidak |
| D04 | **Related Tracks (Kriteria BPM/Key/Genre/Artist)** | Panel track rekomendasi otomatis berdasarkan Master Deck (`RB730` hlm. 53) | VDJ **LiveFeedback / GeniusDJ / Related** di sideview browser | 🟡 WORKAROUND | Bawaan VDJ (buka tab GeniusDJ/Sideview) | Rendah | Tidak |
| D05 | **Track Suggestion (Era / Mood / Association)** | Rekomendasi berdasarkan meta/mood (`RB730` hlm. 55) | VDJ LiveFeedback / Streaming recommendations | 🟠 SEBAGIAN | Berbasis histori komunitas VDJ, bukan tag lokal RB7 | Rendah | Tidak |
| D06 | **Hot Cue Bank Lists** | Daftar 4/8 Hot Cue dari berbagai lagu untuk dipicu instan (`RB730` hlm. 158) | Tidak ada fitur Hot Cue Bank List lintas-lagu | 🔴 MUSTAHIL(+pengganti) | Pengganti: simpan potongan di Sampler Bank VDJ | Rendah | Tidak |
| D07 | **Playlist Palette (4 Bank Playlist di bawah Tree)** | 4 tab playlist cepat berdampingan untuk drag-and-drop (`RB730` hlm. 48) | VDJ **Sideview** (Sidelist, Automix, Sampler, Karaoke, Playlist) | 🟠 SEBAGIAN | Hanya 1 panel Sideview aktif sekaligus (bukan 4 tab paralel) | Rendah | Tidak |
| D08 | **8 Shortcut Playlist (Bar Atas Browser)** | 8 tombol pintasan playlist cepat di atas daftar lagu (`RB730` hlm. 47) | VDJ **Favorites** di tree folder kiri | 🟡 WORKAROUND | Klik kanan folder/playlist → Add to Favorites | Rendah | Tidak |
| D09 | **Histories (Riwayat Set per Tanggal)** | Otomatis mencatat semua lagu yang dimainkan per sesi (`RB730` hlm. 60) | VDJ **History** folder otomatis per tanggal | ✅ IDENTIK | Bawaan VDJ | Rendah | Tidak |
| D10 | **Preview Waveform & Audition di Browser** | Klik kolom Preview untuk mendengar lagu lewat Headphone tanpa load ke deck (`RB730` hlm. 46) | VDJ **Prelisten** (klik ikon play/waveform di kolom browser → ke PFL headphone) | ✅ IDENTIK | Bawaan VDJ | Rendah | Tidak |
| D11 | **Alphabet Search vs Keyboard Shortcuts** | Mengetik langsung di browser mencari lagu vs shortcut deck (`RB730` hlm. 247) | `ALT+F` fokus ke `search` (`Keyboard - RB-Style.xml`) agar tidak bentrok dengan shortcut deck | ✅ IDENTIK | Aktif di `Keyboard - RB-Style.xml` | Rendah | Ya |
| D12 | **My Tag (Tag Multi-Kategori Klik Cepat)** | Panel tag kustom (Genre/Components/Situation) 1-klik (`RB730` hlm. 62) | VDJ **Tag Editor / Grouping / User1–User2 / Color** (tanpa panel checklist 1-klik RB7) | 🟠 SEBAGIAN | Bisa memakai kolom `Grouping` / `Comment` + Filter Folder | Rendah | Tidak |
| D13 | **Intelligent Playlist (Smart Playlist)** | Playlist otomatis berbasis aturan (BPM, Genre, Rating, Tag) (`RB730` hlm. 66) | VDJ **Filter Folder** (aturan dinamis lengkap) | ✅ IDENTIK | Bawaan VDJ | Rendah | Tidak |
| D14 | **Tag List (Antrean Sementara)** | Daftar sementara lagu yang akan diputar (`RB730` hlm. 58) | VDJ **Sidelist** (`CTRL+SHIFT+L` di `Keyboard - RB-Style.xml`) | ✅ IDENTIK | Aktif di `Keyboard - RB-Style.xml` | Rendah | Tidak |
| D15 | **Rekordbox XML / Collection Import** | Baca langsung playlist, cue & beatgrid RB (`RB730` hlm. 253) | VDJ mendukung pembacaan `rekordbox.xml` langsung di node Browser → Rekordbox | 🟢 NATIVE | Bawaan VDJ | Rendah | Tidak |
| D16 | **Streaming Services (Beatport, Beatsource, TIDAL, SoundCloud, Apple Music)** | Integrasi streaming di tree browser (`RB730` hlm. 70) | VDJ mendukung Beatport, Beatsource, TIDAL, SoundCloud, Deezer (tanpa Apple Music) | 🔴 MUSTAHIL(+pengganti) | Apple Music tidak didukung VDJ; layanan lain native | Rendah | Tidak |

---

## Bagian E — Skin / UI (`RB7 Performance.zip` vs Rekordbox 7.3.0)

Detail lengkap tiap celah bernomor ada di [docs/RB7_SKIN_GAPS.md](RB7_SKIN_GAPS.md).
**Target Anggaran Performa (Intel Iris Xe, `1920×1080`, `skinFPS=30`):**
- Target FPS minimum: **≥ 26–30 FPS** saat 2 deck aktif + waveform frekuensi 3-band + Stems 2.0 aktif.
- Aturan desain hemat GPU: tanpa blur dinamis, tanpa drop-shadow berlapis, tetap memakai atlas bitmap `gfx-pro.png` milik VDJ + warna flat RB7 (`#0E0F11`–`#18191C`).
- Metode ukur: buka VirtualDJ dengan 2 deck bermain + Stems aktif selama 60 detik → tutup → cek nilai FPS & frame time di `%LOCALAPPDATA%\VirtualDJ\systemreport_session.txt` atau `Log Report.txt`.

| ID | Fitur RB7 | Perilaku persis RB7 (URL+hlm) | Padanan VDJ (verb/setting/FX) | Status | Implementasi | Risiko | Tes fisik? |
|---|---|---|---|---|---|---|---|
| E01 | **Palet Gelap RB7 (`#0E0F11` / `#141517` / Cyan `#1A8FE3` / Orange `#D84A2A`)** | Tema datar kontras tinggi (`RB730` hlm. 127) | Skema warna `RB7 Dark` di `RB7 Performance.zip` | ✅ IDENTIK | Aktif (`$colorscheme=0`) | Rendah | Tidak |
| E02 | **Enlarged Waveform Bertumpuk Full-Width (2-Deck Horizontal)** | 2 waveform sejajar di atas deck selebar layar (`RB730` hlm. 127, 148) | `$waveformpos=0` (Above) + `showGridLines=yes` | ✅ IDENTIK | Aktif di `RB7 Performance.zip` | Rendah | Tidak |
| E03 | **Waveform Warna 3-Band / RGB** | Low=Biru, Mid=Oranye/Kuning, High=Putih (`RB730` hlm. 148, 236) | `waveUseFrequency=yes`, `coloredWaveforms=neutral` | ✅ IDENTIK | Aktif di `settings.keep.json` | Rendah | Tidak |
| E04 | **Overview Waveform Full Track + Cue Markers** | Strip penuh lagu dengan marker Hot Cue di tiap deck (`RB730` hlm. 128) | Overview bar bawaan `RB7 Performance.zip` | ✅ IDENTIK | Aktif di `RB7 Performance.zip` | Rendah | Tidak |
| E05 | **Jog Wheel Ring + Center BPM + Cue Needle** | Cincin jog datar + BPM besar + jarum posisi Cue (`RB730` hlm. 131) | `$spinner=2` (Needle + Text) | ✅ IDENTIK | Aktif di `RB7 Performance.zip` | Rendah | Tidak |
| E06 | **Top Bar: Global Beat FX Strip (Single/Multi)** | Panel Beat FX 1-baris permanen di bawah top bar (`RB730` hlm. 142) | Rack `Effects` di menu `SELECT` skin (harus dibuka manual / memakan ruang deck) | 🟠 SEBAGIAN | Lihat `RB7_SKIN_GAPS.md` #1 | Rendah | Tidak |
| E07 | **Top Bar: Mode Switcher (`PERFORMANCE` / `EXPORT` / `LIGHTING`)** | Dropdown mode di kiri atas (`RB730` hlm. 127) | Menu Layout VDJ (`Compact`/`Full`/`Small`) — tidak ada Export mode | 🟠 SEBAGIAN | Lihat `RB7_SKIN_GAPS.md` #2 | Rendah | Tidak |
| E08 | **Deck Info: `SYNC RATE` & Beat Count Countdown ke Memory Cue** | Tampilkan persentase sync & hitung mundur bar ke cue (`RB730` hlm. 130, 231) | Tampilkan BPM, `%` pitch, elapsed/remaining; tanpa countdown Memory Cue | 🟠 SEBAGIAN | Lihat `RB7_SKIN_GAPS.md` #3 | Rendah | Tidak |
| E09 | **Performance Pads Panel (8 Pad + Label Mode + Warna LED)** | 2×4 pad dengan nama fungsi & tab mode (`RB730` hlm. 133) | 2×4 pad di kiri/kanan deck + nama pad & warna dari XML | 🟢 NATIVE | Aktif + diperkaya `RB Pad FX 1/2`, `RB Beat Jump`, `RB Key Shift` | Rendah | Ya |
| E10 | **Center Mixer Strip (TRIM, 3-Band EQ, CFX, PFL, VU, Fader, Crossfader)** | Mixer 2-channel lengkap di tengah (`RB730` hlm. 127) | Center Mixer `RB7 Performance.zip` (`Compact`) | 🟢 NATIVE | Aktif di `RB7 Performance.zip` | Rendah | Tidak |
| E11 | **Phrase Analysis Bar di Bawah Enlarged Waveform** | Strip warna Intro/Verse/Chorus/Outro (`RB730` hlm. 148, 234) | Tidak tersedia di engine analisis VDJ | 🔴 MUSTAHIL(+pengganti) | Lihat `RB7_SKIN_GAPS.md` #4 (pengganti: Hot Cue warna manual) | Rendah | Tidak |
| E12 | **Browser Panel (Tree Kiri + Track List + Search + Sideview)** | Area browser ~48% bawah layar (`RB730` hlm. 127) | Browser `Compact` (`y=560..1075`) | 🟢 NATIVE | Aktif di `RB7 Performance.zip` | Rendah | Tidak |
| E13 | **Panel CFX Selector (9 Tombol CFX di Samping Mixer)** | Pemilihan cepat 9 tipe CFX pada UI (`RB730` hlm. 186) | Dropdown Color FX pada mixer VDJ (`filter_selectcolorfx`) | 🟡 WORKAROUND | Klik dropdown di atas knob Filter pada skin | Rendah | Tidak |
| E14 | **Panel Stems Visual (Mute/ISO Indicator di Deck)** | Indikator 3/4 stem aktif di deck (`RB730` hlm. 214) | LED pad `Stems S/R` (`coloredWaveformsDynamicStems=no` sengaja dimatikan agar warna waveform 3-band RB7 konsisten) | 🟡 WORKAROUND | Aktif via LED pad `Stems S/R` | Rendah | Ya |

---

## Bagian F — Audio, Latensi & Sistem (`RB730` hlm. 237–240; `FLX4M` hlm. 77–80)

*(Catatan: Konfigurasi perangkat audio fisik bersifat lokal per komputer dan **tidak** di-commit ke repo; lihat panduan lengkap di [docs/AUDIO_SETUP.md](AUDIO_SETUP.md).)*

| ID | Fitur RB7 | Perilaku persis RB7 (URL+hlm) | Padanan VDJ (verb/setting/FX) | Status | Implementasi | Risiko | Tes fisik? |
|---|---|---|---|---|---|---|---|
| F01 | **Driver Audio DDJ-FLX4 (ASIO / WASAPI Exclusive)** | Driver kelas USB Audio / ASIO FLX4 (`FLX4M` hlm. 40; `RB730` hlm. 237) | VDJ WASAPI Exclusive / ASIO langsung ke `DDJ-FLX4` (`docs/AUDIO_SETUP.md`) | ✅ IDENTIK | Panduan di `docs/AUDIO_SETUP.md` (tidak di-commit ke XML) | Rendah | Ya |
| F02 | **Sample Rate (`44.1kHz` / `48kHz`)** | Default FLX4 USB Audio `44.1kHz` / `48kHz` (`FLX4M` hlm. 158) | VDJ `44100 Hz` / `48000 Hz` (samakan dengan Windows Sound Control Panel) | ✅ IDENTIK | Panduan di `docs/AUDIO_SETUP.md` | Rendah | Ya |
| F03 | **Buffer Size / Latensi (Target ≤ 10–12 ms)** | Default `256–512 samples` (~5.8–11.6 ms pada 44.1kHz, `RB730` hlm. 238) | VDJ Audio Latency `Auto` / `256–512 samples` (naikkan ke `512` jika Stems 2.0 aktif di CPU/Iris Xe) | ✅ IDENTIK | Panduan di `docs/AUDIO_SETUP.md` | Sedang | Ya |
| F04 | **Master Tempo (Pitch / Time-Stretch Algorithm)** | Mempertahankan nada saat tempo diubah (`RB730` hlm. 131, 241) | `masterTempo=yes` (`VDJOPT`, `settings.keep.json`) + engine elastique/VDJ | ✅ IDENTIK | Aktif di `settings.keep.json` | Rendah | Ya |
| F05 | **EQ Curve & Kill (`EQ` vs `ISOLATOR`)** | DJM-900NXS2 curve (-26dB) vs Isolator (-∞) (`RB730` hlm. 243) | `eqMode=Frequency`, `equalizerFrequencySpread=Default` (`settings.keep.json`) | ✅ IDENTIK | Aktif di `settings.keep.json` | Rendah | Ya |
| F06 | **Peak Limiter & Gain Staging (`-6dB` / `-9dB` Headroom)** | Peak Limiter FLX4 + Internal Output Level (`FLX4M` hlm. 80; `RB730` hlm. 243) | `zeroDB` (`VDJOPT`) + `autoGain=auto` (`settings.keep.json`) | ✅ IDENTIK | Aktif di `settings.keep.json` | Rendah | Tidak |
| F07 | **PC Master Out (Output ke Speaker Laptop + Headphone FLX4)** | Kirim Master ke speaker PC sambil cue di FLX4 (`RB730` hlm. 237; `FLX4M` hlm. 41) | VDJ Audio Config: `Master = Speaker PC + FLX4`, `Headphones = FLX4 Ch 3-4` | 🟡 WORKAROUND | Panduan di `docs/AUDIO_SETUP.md` (sedikit menambah latensi vs output langsung FLX4) | Sedang | Ya |
| F08 | **FLX4 Hardware Settings (Backspin Length, Cut Lag 1.0mm, Talkover, Mono/Stereo)** | Pengaturan firmware via tab Controller > Mixer/Others (`FLX4M` hlm. 77–80) | Sebagian (Mono/Stereo, Crossfader Reverse/Hamster, Backspin) ada di VDJ; `Cut Lag mm` & `Mic Talkover Advanced` firmware-only | 🟠 SEBAGIAN | `crossfader_hamster`, `touchWheelBackspin` di VDJ; sisanya diatur via firmware/RB7 | Rendah | Tidak |
