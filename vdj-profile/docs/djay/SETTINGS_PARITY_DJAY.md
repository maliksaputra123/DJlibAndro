# Matriks Paritas Settings: Rekordbox 7 -> djay Pro 6.0.2 (`SETTINGS_PARITY_DJAY.md`)

Memetakan pengaturan Rekordbox 7 (`docs/RB7_PREFERENCES_INVENTORY.md`) dan keputusan profil pengguna (Mandat Bagian 4 & `settings/settings.keep.json`) ke opsi Settings djay Pro for Windows `6.0.2` (`docs/djay/DJAY_SETTINGS_INVENTORY.md`).

**Legenda Status:**
- `SUDAH` — nilai saat ini di djay Pro sudah setara dengan target.
- `BISA DIATUR` — punya padanan jelas di Settings djay Pro dan akan diterapkan di Fase Q5.
- `SEBAGIAN` — ada padanan parsial / berbeda perilaku halus.
- `TIDAK ADA PADANAN` — fitur tidak tersedia di djay Pro for Windows 6.0.2.
- `DIKECUALIKAN` — dilarang diubah sesuai Mandat Bagian 3 (Audio Devices, Streaming, DVS, Automix, Account).

---

## 1. Pengaturan Wajib dari Keputusan Profil (Bagian 4)

| Setting Rekordbox 7 / Profil VDJ | Opsi djay Pro (Bagian > Opsi) | Nilai Sekarang (Q1) | Nilai Disarankan | Alasan & Sumber | Status | Cara Menerapkan | Risiko |
|---|---|---|---|---|---|---|---|
| `Controller > Mixer > CROSSFADER Curve` (VDJ `Scratch`) | `Mixer > Faders & EQ > Crossfader curve` | `Default` | **`Cut`** | Mandat Bagian 4 (`Scratch` -> `Cut`); RB730 hlm. 243 | `BISA DIATUR` | UIA ComboBox di `Settings > Mixer` | Rendah |
| `VIEW > Display Type > Key display format` (`Alphanumeric`) | `Library > Key > Format` | `Musical Key (C maj)` | **`Numerical Key (1A / 1B)`** | Mandat Bagian 4 (Harmonic -> 1A/1B); RB730 hlm. 233 | `BISA DIATUR` | UIA ComboBox di `Settings > Library` | Rendah |
| Tempo Range (VDJ `12.0`) | `Decks > Tempo > Tempo range` | `16%` | **Terdekat ke `12%`** (`12%` atau `10%`, diverifikasi dari daftar dropdown di Q5) | Mandat Bagian 4 (`terdekat dengan 12%`) | `BISA DIATUR` | UIA ComboBox di `Settings > Decks` | Rendah |
| `Histories` aturan 1 menit (RB730 hlm. 19; `Browse > Playback time setting` 60s) | `Library > History > Minimum playback time` | `0 seconds` | **`60 seconds`** | Mandat Bagian 4 (60 detik); RB730 hlm. 19, 248 | `BISA DIATUR` | UIA Edit/Slider di `Settings > Library` | Rendah |
| `Controller > Mixer > EQ` (`EQ` biasa, bukan Isolator) | `Mixer > Faders & EQ > EQ type` | `Classic` | **`Classic`** | Mandat Bagian 4 (`Classic`); RB730 hlm. 243 | `SUDAH` | Tidak perlu ubah | Rendah |
| `Controller > Mixer > Auto Gain` (VDJ `autoGain=auto`) | `Mixer > Gain > Auto Gain` | `On` (`1`) | **`On`** | Mandat Bagian 4 (`nyala`); RB730 hlm. 243 | `SUDAH` | Tidak perlu ubah | Rendah |
| `Controller > Others > Quantize` (Loop = 1 beat) | `Decks > Quantize > Auto loops` & `Manual loops` | `Beat` & `Beat` | **`Beat`** & **`Beat`** | Mandat Bagian 4; RB730 hlm. 246 | `SUDAH` | Tidak perlu ubah | Rendah |
| `Controller > Others > Quantize` (Hot Cue / Saved Loops = 1 beat) | `Decks > Quantize > Cue points & saved loops` | `Off` | **`1`** | Mandat Bagian 4 (`Cue points & saved loops = 1`); RB730 hlm. 246 | `BISA DIATUR` | UIA ComboBox di `Settings > Decks` | Rendah |
| `Controller > Others > Quantize` (Sections = 1 beat) | `Decks > Quantize > Sections` | `Off` | **`1`** | Mandat Bagian 4 (`Sections = 1`) | `BISA DIATUR` | UIA ComboBox di `Settings > Decks` | Rendah |
| `Controller > Deck > HOT CUE` (`Gate Cue = Off`, VDJ `hotcueMode=play`) | `Decks > Cue Points & Loops > Start playback when triggering cue` | `Off` (`0`) | **`On`** (`1`) | Mandat Bagian 4 (`nyalakan Start playback when triggering cue`); RB730 hlm. 242 | `BISA DIATUR` | UIA CheckBox di `Settings > Decks` | Rendah |
| `VIEW > Color > Waveform color` (`RGB`, VDJ `waveUseFrequency=yes`) | `Appearance > Waveforms > Overview Waveform > Color` & `Detail Waveform > Color` | `Sections` & `Sections` | **`RGB`** & **`RGB`** | Mandat Bagian 4 (`RGB untuk overview dan detail`); RB730 hlm. 235 | `BISA DIATUR` | UIA ComboBox di `Settings > Appearance > Waveforms` | Rendah |

---

## 2. Penafsiran Tambahan dari `RB7_PREFERENCES_INVENTORY.md`

| Setting Rekordbox 7 | Opsi djay Pro | Nilai Sekarang (Q1) | Nilai Disarankan | Alasan & Sumber | Status | Cara Menerapkan | Risiko |
|---|---|---|---|---|---|---|---|
| `Controller > Deck > Eject/Load Lock` (`Lock`, VDJ `loadSecurity=silent`) | `Decks > Song Loading > Protect active deck` | `Off` (`0`) | **`On`** (`1`) | Mencegah load tak sengaja saat deck bermain (RB730 hlm. 241; VDJ `settings.keep.json`) | `BISA DIATUR` | UIA CheckBox di `Settings > Decks` | Rendah |
| `Controller > Deck > Tempo slider direction` (tarik bawah = lebih cepat) | `Decks > Tempo > Slider direction` | `Increase Down` | **`Increase Down`** | FLX4M hlm. 17; Mandat Bagian 4 (diverifikasi ulang lewat OSC) | `SUDAH` | Tidak perlu ubah | Rendah |
| `Controller > Deck > BEAT/BPM SYNC` (`BEAT SYNC`) | `Decks > Sync > Sync Mode` | `Bar` | **`Beat`** *(atau pertahankan `Bar`; `Beat` lebih setara RB7 Beat Sync)* | RB730 hlm. 242 (`BEAT SYNC` menyelaraskan beat, bukan harus bar 1) | `BISA DIATUR` | UIA ComboBox di `Settings > Decks` | Rendah |
| `Controller > Deck > Vinyl Speed Adjust` (0s default) | `Decks > Play/Pause > Start time` & `Stop time` | `0.0 seconds` | **`0.0 seconds`** | RB730 hlm. 242 | `SUDAH` | Tidak perlu ubah | Rendah |
| `Controller > Mixer > FX routing` (VDJ `Post-fader`) | `Mixer > Faders & EQ > FX routing` | `Post-Fader` | **`Post-Fader`** | `settings.keep.json` (`fxProcessing=Post-fader`) | `SUDAH` | Tidak perlu ubah | Rendah |
| `Controller > Mixer > Pre-Cueing Auto` (VDJ `autoHeadphones=no`) | `Mixer > Pre-Cueing > Auto Select` | `On` (`1`) | **`Off`** (`0`) | Di Rekordbox/CDJ, CUE headphone dipilih manual per channel (`settings.keep.json`: `autoHeadphones=no`) | `BISA DIATUR` | UIA CheckBox di `Settings > Mixer` | Rendah |
| `Extensions > STEMS > Reset MUTE/SOLO while loading` | `Decks > Song Loading > Reset Neural Mix controls` | `On` (`1`) | **`On`** (`1`) | RB730 hlm. 251 | `SUDAH` | Tidak perlu ubah | Rendah |
| `MIDI Devices > Stems > Pad Mode for Stems` (Penyimpangan D1) | `MIDI Devices > Stems > Pad Mode for Stems` | `Beat Jump` | **`Beat Jump`** (dipertahankan — D1 aktif bawaan) | Mandat Bagian 2 poin 4 (D1: Stems di mode pad Beat Jump) | `SUDAH` | Bawaan sudah `Beat Jump` | Rendah |
| `VIEW > Display Type > Show selected track to center` | `Library > Browse > Keep selected row centered` | `Off` (`0`) | Biarkan `Off` (tidak pasti di RB7 default) | Mandat Bagian 4 ("Tidak tahu persis -> jangan diubah") | `SUDAH` | Jangan diubah | Rendah |
| `Analysis > Track Analysis Mode` (`Auto`) | `Library > BPM Analysis > Tempo change detection` | `Automatic` | **`Automatic`** | RB730 hlm. 238 | `SUDAH` | Tidak perlu ubah | Rendah |
| `VIEW > Color > Waveform color` (`Blue` / `3Band`) | `Appearance > Waveforms > Color` | `Sections` | Hanya tersedia `RGB` dan `Sections` | Keterbatasan djay Pro (Bagian 6 Q2) | `TIDAK ADA PADANAN` | Terima keterbatasan (pakai `RGB`) | Nihil |
| `VIEW > Color > Skin` (`Dark`/`Light`) & Tata letak kolom/skin kustom | Tidak ada editor skin di djay Pro | — | Tidak tersedia | Keterbatasan djay Pro (Bagian 2 poin 3 & Q2) | `TIDAK ADA PADANAN` | Terima keterbatasan | Nihil |
| `Controller > Deck > Auto Cue` & `Auto Cue Level` (dB threshold) | `Decks > Song Loading > Jump to cue point` | `Off` | Hanya jump ke cue yang ada, tanpa deteksi threshold dB otomatis | RB730 hlm. 242 | `SEBAGIAN` | Biarkan `Off` (tidak ada threshold dB) | Nihil |
| `Keyboard > Custom Shortcuts` | `Settings > Keyboard Shortcuts` | Tabel HTML read-only | Tidak ada editor shortcut kustom di djay Pro Windows 6.0.2 | UIA Q1 (`q1_keyboard_shortcuts_default.html`) | `TIDAK ADA PADANAN` | Dicatat di Q7 (`SHORTCUTS_DJAY.md`) | Nihil |
| `Audio`, `DVS`, `Streaming`, `Automix`, `Account` | Bagian terkait di djay Pro | — | **Jangan diubah** | Mandat Bagian 3 | `DIKECUALIKAN` | Tidak disentuh | Nihil |
