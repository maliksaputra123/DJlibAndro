# Inventaris Settings djay Pro for Windows 6.0.2 (`DJAY_SETTINGS_INVENTORY.md`)

Seluruh nilai **Sekarang** dibaca secara **read-only** langsung dari antarmuka djay Pro `6.0.2438.0` (`Version 6.0.2`) menggunakan UI Automation (`djay/tools/dump_settings_uia.py` & `djay/tools/dump_appearance_remaining.py`) dengan bukti screenshot di `artifacts/screens/q1_*.png` (di-`.gitignore`).

**Sumber resmi:** Manual djay Pro for Windows (`https://help.algoriddim.com/user-manual/djay-pro-windows/settings`) & pembacaan langsung UIA djay Pro 6.0.2.
**Verifikasi Akun PRO (Q0/Q1):** `Active Subscription — All PRO features are unlocked` (diverifikasi via UIA pada kartu Account tanpa mencetak email).
**Bagian yang dikecualikan sesuai Mandat Bagian 3:** `Audio Devices` (per laptop), `Automix`, `Streaming`, `DVS`, dan `Account` tidak diubah.

---

## 1. Decks (`.../settings/decks`)

| Sub-bagian | Opsi | Tipe UI | Nilai Sekarang (UIA) | Nilai yang Mungkin (Manual/UI) | Sumber |
|---|---|---|---|---|---|
| Song Loading | `Playback` | ComboBox | `Start` | `Start`, `Continue`, `Pause` | UIA Q1 + Manual `settings/decks` |
| Song Loading | `Reset EQ, effects, tempo` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 + Manual `settings/decks` |
| Song Loading | `Reset Neural Mix controls` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 + Manual `settings/decks` |
| Song Loading | `Protect active deck` | CheckBox | `Off` (`0`) | `On` / `Off` (mencegah load saat deck bermain) | UIA Q1 + Manual `settings/decks` |
| Song Loading | `Jump to cue point` | ComboBox | `Off` | `Off`, `Start CUE`, `Cue 1`, dll. | UIA Q1 + Manual `settings/decks` |
| Song Loading | `Activate loop` | ComboBox | `Off` | `Off`, `First Saved Loop`, dll. | UIA Q1 + Manual `settings/decks` |
| Sync | `Sync Mode` | ComboBox | `Bar` | `Bar`, `Beat`, `BPM Only` | UIA Q1 + Manual `settings/decks` |
| Sync | `Keep sync after pause, scratch, or cue jump` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 + Manual `settings/decks` |
| Sync | `Keep sync on song load` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 + Manual `settings/decks` |
| Sync | `Reset tempo when turning sync off` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 + Manual `settings/decks` |
| Tempo | `Tempo range` | ComboBox | `16%` | `6%`, `8%`, `10%`, `12%`, `16%`, `25%`, `50%`, `75%` *(opsi persis diverifikasi saat Q5)* | UIA Q1 + Manual `settings/decks` |
| Tempo | `Slider direction` | ComboBox | `Increase Down` | `Increase Down`, `Increase Up` | UIA Q1 + Manual `settings/decks` |
| Play/Pause | `Start time` | Edit/Slider | `0.0 seconds` | `0.0` – beberapa detik | UIA Q1 + Manual `settings/decks` |
| Play/Pause | `Stop time` | Edit/Slider | `0.0 seconds` | `0.0` – beberapa detik | UIA Q1 + Manual `settings/decks` |
| Cue Points & Loops | `Start CUE button` | ComboBox | `Set/Jump` | `Set/Jump`, `Jump Only` | UIA Q1 + Manual `settings/decks` |
| Cue Points & Loops | `Start CUE follows new loops` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 + Manual `settings/decks` |
| Cue Points & Loops | `Exit loop when jumping outside` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 + Manual `settings/decks` |
| Cue Points & Loops | `Start playback when triggering cue` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 + Manual `settings/decks` |
| Quantize | `Auto loops` | ComboBox | `Beat` | `Off`, `1/4`, `1/2`, `Beat`, `Bar`, dll. | UIA Q1 + Manual `settings/decks` |
| Quantize | `Manual loops` | ComboBox | `Beat` | `Off`, `1/4`, `1/2`, `Beat`, `Bar`, dll. | UIA Q1 + Manual `settings/decks` |
| Quantize | `Cue points & saved loops` | ComboBox | `Off` | `Off`, `1/16`, `1/8`, `1/4`, `1/2`, `1`, `2`, `4` | UIA Q1 + Manual `settings/decks` |
| Quantize | `Sections` | ComboBox | `Off` | `Off`, `1/4`, `1/2`, `1`, `2`, `4`, `Bar` | UIA Q1 + Manual `settings/decks` |

---

## 2. Mixer (`.../settings/mixer`)

| Sub-bagian | Opsi | Tipe UI | Nilai Sekarang (UIA) | Nilai yang Mungkin (Manual/UI) | Sumber |
|---|---|---|---|---|---|
| Faders & EQ | `Crossfader curve` | ComboBox | `Default` | `Default`, `Constant Power`, `Linear`, `Cut` | UIA Q1 + Manual `settings/mixer` |
| Faders & EQ | `Linefader curve` | ComboBox | `Default` | `Default`, `Linear`, `Exponential`, dll. | UIA Q1 + Manual `settings/mixer` |
| Faders & EQ | `EQ type` | ComboBox | `Classic` | `Classic`, `Isolator` | UIA Q1 + Manual `settings/mixer` |
| Faders & EQ | `Filter resonance` | ComboBox | `High` | `Low`, `Medium`, `High` | UIA Q1 + Manual `settings/mixer` |
| Faders & EQ | `FX routing` | ComboBox | `Post-Fader` | `Pre-Fader`, `Post-Fader` | UIA Q1 + Manual `settings/mixer` |
| Crossfader FX | `Enable Crossfader FX` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 + Manual `settings/mixer` |
| Crossfader FX | `Auto-play when moving crossfader` | CheckBox | `On` (`1`) | `On` / `Off` (berlaku saat Crossfader FX aktif) | UIA Q1 + Manual `settings/mixer` |
| Crossfader FX | `Sync mode` | ComboBox | `Sync + Tempo Blend` | `Sync + Tempo Blend`, `Sync`, `Off` | UIA Q1 + Manual `settings/mixer` |
| Gain | `Auto Gain` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 + Manual `settings/mixer` |
| Gain | `Save and restore manually set gain values` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 + Manual `settings/mixer` |
| Gain | `Unlink controller gain from on-screen gain` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 + Manual `settings/mixer` |
| Audio Output | `Mono output` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 + Manual `settings/mixer` |
| Audio Output | `Audio limiter` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 + Manual `settings/mixer` |
| Audio Output | `Headroom / Boost` | ComboBox | `None` | `-12 dB`..`-3 dB`, `None`, `+3 dB`.. | UIA Q1 + Manual `settings/mixer` |
| Pre-Cueing | `Auto Select` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 + Manual `settings/mixer` |
| Neural Mix | `Horizontal Stems Order` | ComboBox | `Drums · Bass · Harmonic · Vocals` | Variasi urutan 4 stem | UIA Q1 + Manual `settings/mixer` |

---

## 3. Magic Cue Points (`.../settings/magic-cue-points`)

| Opsi | Tipe UI | Nilai Sekarang (UIA) | Nilai yang Mungkin | Sumber |
|---|---|---|---|---|
| `Enable Magic Cue Points` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 |
| `Cue Point Rules` | Toggle Buttons | `Automatic` / `Custom` | `Automatic`, `Custom` | UIA Q1 |
| `Number of Cue Points` | ComboBox | `8 Cue Points` | Pilihan jumlah cue | UIA Q1 |
| `Cue Point Bank` | ComboBox | `Bank A` | `Bank A`, `Bank B`, dll. | UIA Q1 |
| `Hide existing user Cue Points` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 |

---

## 4. Library (`.../settings/library`)

| Sub-bagian | Opsi | Tipe UI | Nilai Sekarang (UIA) | Nilai yang Mungkin (Manual/UI) | Sumber |
|---|---|---|---|---|---|
| Queue | `Remove songs from queue when played` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 + Manual `settings/library` |
| History | `Minimum playback time` | Edit/Slider | `0 seconds` | `0` – `120+ seconds` | UIA Q1 + Manual `settings/library` |
| Browse | `Keep selected row centered` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 + Manual `settings/library` |
| Browse | `Keep sort order across playlists` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 + Manual `settings/library` |
| BPM Analysis | `BPM Range` | ComboBox | `None` | `None`, `68-135`, `78-155`, `88-175`, dll. | UIA Q1 + Manual `settings/library` |
| BPM Analysis | `Tempo change detection` | ComboBox | `Automatic` | `Automatic`, `Straight`, `Dynamic` | UIA Q1 + Manual `settings/library` |
| Key | `Match` | ComboBox | `Closest` | `Closest`, `Exact` | UIA Q1 + Manual `settings/library` |
| Key | `Format` | ComboBox | `Musical Key (C maj)` | `Musical Key (C maj)`, `Numerical Key (1A / 1B)`, `Open Key` | UIA Q1 + Manual `settings/library` |
| Key | `Sort order` | ComboBox | `Similarity (Circle of Fifths)` | `Similarity (Circle of Fifths)`, `Alphabetical` | UIA Q1 + Manual `settings/library` |
| Key | `Color Highlight Keys` | ComboBox | `All Keys` | `All Keys`, `Compatible Keys`, `Off` | UIA Q1 + Manual `settings/library` |
| iTunes | `iTunes library path` | Text/Button | `iTunes library not configured` | Path XML iTunes | UIA Q1 |

---

## 5. Appearance (`.../settings/appearance`)

| Sub-halaman | Sub-bagian | Opsi | Tipe UI | Nilai Sekarang (UIA) | Nilai yang Mungkin | Sumber |
|---|---|---|---|---|---|---|
| Waveforms | Overview Waveform | `Color` | ComboBox | `Sections` | `RGB`, `Sections` | UIA Q1 + Manual `settings/appearance` |
| Waveforms | Overview Waveform | `Shape` | ComboBox | `Half` | `Half`, `Full` | UIA Q1 + Manual `settings/appearance` |
| Waveforms | Overview Waveform | `Show Section Overlay` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 |
| Waveforms | Overview Waveform | `Song Section Labels` | ComboBox | `Type` | `Type`, `Off`, dll. | UIA Q1 |
| Waveforms | Overview Waveform | `Show Vocal Activity` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 |
| Waveforms | Overview Waveform | `Show minute markers` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 |
| Waveforms | Detail Waveform | `Color` | ComboBox | `Sections` | `RGB`, `Sections` | UIA Q1 + Manual `settings/appearance` |
| Waveforms | Detail Waveform | `Show Section Overlay` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 |
| Waveforms | Detail Waveform | `Bar Numbering` | ComboBox | `By Section` | `By Section`, `Continuous`, `Off` | UIA Q1 |
| Waveforms | Contrast | `Highlight Active Song Sections` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 |
| Waveforms | Contrast | `Dim inactive deck` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 |
| Sections | Colors | 14 warna tipe section (`Intro`..`Trim`) + `Reset All` | Color/Button | Bawaan | Palet warna per section | UIA Q1 |
| Decks | Decks | `Jog wheel` | ComboBox | `Wide Dark` | `Wide Dark`, dll. | UIA Q1 |
| Decks | Decks | `Cue Point Pads` | ComboBox | `Low Contrast` | `Low Contrast`, `High Contrast` | UIA Q1 |
| Library | Library | `Font size`, `Row height` | Slider | Bawaan | Skala font/tinggi baris | UIA Q1 |
| Library | Library | `Album artwork` | ComboBox | `Wide` | `Wide`, `Square`, `Off` | UIA Q1 |
| Library | Library | `Show track color on entire row` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 |

---

## 6. MIDI Devices (`.../settings/midi-devices`)

| Sub-bagian | Opsi | Tipe UI | Nilai Sekarang (UIA) | Nilai yang Mungkin | Sumber |
|---|---|---|---|---|---|
| MIDI Devices | Perangkat terdeteksi | Text + Button | `DDJ-FLX4` (`Configure`) | Daftar controller tersambung | UIA Q1 |
| Decks | `Snap Needle Search to Sections` | CheckBox | `Off` (`0`) *(Not supported by FLX4)* | `On` / `Off` | UIA Q1 |
| Decks | `Keep Playing After Track Ends` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 |
| Stems | `Pad Mode for Stems` | ComboBox | `Beat Jump` | Mode pad FLX4 yang diganti Neural Mix Stems | UIA Q1 |
| Stems | `Controller Stem Order` | ComboBox | `Drums · Bass · Harmonic · Vocals` | Variasi urutan 4 stem | UIA Q1 |
| Phrase Triggers | `Shift + Play` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 |
| Phrase Triggers | `Shift + Hot Cue` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 |
| Mixer | `Invert Crossfader` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 |
| Mixer | `Crossfader Cutting Mode` | CheckBox | `Off` (`0`) | `On` / `Off` | UIA Q1 |
| Motorized Controllers | `Instant Start` | CheckBox | `On` (`1`) | `On` / `Off` | UIA Q1 |

---

## 7. Keyboard Shortcuts (`Settings > Keyboard Shortcuts`)

- Pada **djay Pro for Windows 6.0.2**, halaman `Keyboard Shortcuts` menampilkan **tabel HTML read-only** (6.107 byte) berisi daftar shortcut bawaan (Decks, Mixer, Pre-Cueing, Library, Sampler, General) — **tidak ada editor kustomisasi shortcut keyboard** di UI Windows 6.0.2. Salinan HTML bawaan disimpan di `djay/snapshots/q1_keyboard_shortcuts_default.html` untuk audit Q7.

---

## 8. Advanced (`.../settings/advanced` & `.../settings/osc`)

| Sub-bagian | Opsi | Tipe UI | Nilai Sekarang (UIA) | Nilai yang Mungkin | Sumber |
|---|---|---|---|---|---|
| OSC | `Enable OSC` | CheckBox | `Off` (`0`) *(IP `127.0.0.1`, port `10000` tersimpan di plist)* | `On` / `Off` | UIA Q1 + Manual `settings/osc` |
| Performance | `Waveform Quality` | ComboBox | `High` | `Low`, `Medium`, `High` | UIA Q1 |
