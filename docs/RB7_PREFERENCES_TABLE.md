# Tabel Lengkap Opsi Preferences Rekordbox 7 vs VirtualDJ 2026 (`RB7_PREFERENCES_TABLE.md`)

Pemetaan menyeluruh seluruh tab **Preferences** pada **rekordbox 7.2.8 (hlm. 223–244)** / **rekordbox 7.3.0 (hlm. 230–252)** ke opsi & verb **VirtualDJ 2026 build 9644** yang telah diverifikasi terhadap `research/raw/vdj_options.html` (`VDJOPT`), `research/raw/vdj_verbs.html` (`VDJVRB`), dan [settings/settings.keep.json](../settings/settings.keep.json).

> **Catatan Nomor Halaman:** `rekordbox7.2.8_manual_EN.pdf` (`RB728`, 259 hlm.) meletakkan Preferences di **hlm. 223–244**; `rekordbox7.3.0_manual_EN.pdf` (`RB730`, 267 hlm.) meletakkan bagian identik di **hlm. 230–252** (+7–8 hlm.).

---

## 1. Tab `View` & `Color` (`RB728` hlm. 223–229 / `RB730` hlm. 230–236)

| Tab & Opsi RB7 | Default RB7 | Padanan VDJ (`VDJOPT` / `VDJVRB` / Skin) | Nilai Terapan di Profil | Status |
|---|---|---|---|---|
| **View > Language** | OS Language / English | `language` (`VDJOPT`) | Default VDJ (English) | 🟢 NATIVE |
| **View > Tooltips** | ON | `tooltips` (`VDJOPT`) | Default VDJ (ON) | 🟢 NATIVE |
| **View > Browse > Font Size / Line Space** | Medium / Normal | `fontSize`, `browserPadding` (`VDJOPT`) | `browserPadding=Small` (`settings.keep.json`) | 🟢 NATIVE |
| **View > Browse > Center Selected Track / Played Color** | ON / Green-Dim | Bawaan browser VDJ (played track tint) | Bawaan VDJ | 🟢 NATIVE |
| **View > Browse > Hide Title / Artist / Artwork** | OFF | Tidak ada 1-klik toggle di skin | Tidak diterapkan (pakai kolom browser / OBS) | 🔴 MUSTAHIL |
| **View > Key Display Format** | `Classic` (`Cm`, `Fm`) | `keyDisplay` (`VDJOPT`: `Musical` / `Harmonic`) | `keyDisplay=Musical` (**Gate G-C**) | ✅ IDENTIK |
| **View > Waveform > Drawing Rate** | Medium/High (30–60 FPS) | `skinFPS` (`VDJOPT`) | `skinFPS=30` (anggaran GPU Intel Iris Xe) | ✅ IDENTIK |
| **View > Waveform > Color (`BLUE`/`RGB`/`3Band`)** | `3Band` / `RGB` | `waveUseFrequency`, `coloredWaveforms`, `skinWaveformType`, `coloredWaveformsDynamicStems` (`VDJOPT`) | `waveUseFrequency=yes`, `coloredWaveforms=neutral`, `skinWaveformType=colors`, `coloredWaveformsDynamicStems=no` | ✅ IDENTIK |
| **View > Waveform > Beatgrid Lines** | ON | `showGridLines` (`VDJOPT`) | `showGridLines=yes` | ✅ IDENTIK |
| **View > Waveform > Zoom Default** | Medium | `rhythmZoom` (`VDJOPT`) | `rhythmZoom=0.218750` | ✅ IDENTIK |
| **View > Beat Count Display** | Bars from start / Countdown to Memory Cue | `beatCounterRange` (`VDJOPT`) | `beatCounterRange=16` (tanpa countdown Memory Cue) | 🟠 SEBAGIAN |
| **View > Click on Waveform for PLAY & CUE** | Jump on click (Lock via Needle Lock) | `song_pos` (`VDJVRB`) + `loadSecurity` (`VDJOPT`) | Bawaan VDJ + `loadSecurity=silent` | 🟢 NATIVE |
| **View > Switch JOG Display** | `CURRENT CUE / SLIP` | Skin `$spinner` (`VDJScriptGlobalVariables`) | `$spinner=2` (Needle + Text di `RB7 Performance.zip`) | 🟠 SEBAGIAN |
| **View > Traffic Light (Key Match)** | ON | Pewarnaan harmonis kolom Key bawaan VDJ (`get_key_color`) | Aktif bawaan VDJ | ✅ IDENTIK |
| **View > Layout (2/4-Deck, Horizontal/Vertical, Panels)** | 2-Deck Horizontal, Waveform Above | `VDJScriptGlobalVariables` (`$4decks=0`, `$waveformpos=0`, `$decklayout=0`), `skinPanels` | `skin=RB7 Performance`, `Compact` + `Above` | 🟠 SEBAGIAN |
| **View > Color (Dark/Light Skin & Hot Cue Palette)** | Dark Skin, Colorful/CDJ Hot Cue | `$colorscheme=0` (`RB7 Dark`), warna pad XML | `RB7 Performance.zip` + warna pad di `files/Pads/*.xml` | ✅ IDENTIK |

---

## 2. Tab `Audio` (`RB728` hlm. 230–233 / `RB730` hlm. 237–240)

*(Seluruh setting perangkat audio bersifat lokal per mesin — **tidak** di-commit ke `settings.keep.json`; panduan lengkap di [docs/AUDIO_SETUP.md](AUDIO_SETUP.md).)*

| Tab & Opsi RB7 | Default RB7 | Padanan VDJ (`VDJOPT` / Audio Config) | Nilai Terapan di Profil | Status |
|---|---|---|---|---|
| **Audio > Audio Device** | `DDJ-FLX4` (WASAPI / ASIO) | `Settings → Audio` (`DDJ-FLX4` WASAPI Exclusive / ASIO) | Lokal per mesin (`AUDIO_SETUP.md`) | ✅ IDENTIK |
| **Audio > PC Master Out** | OFF (opsional ON) | VDJ Audio Config: `Master = Speaker PC + FLX4`, `Headphones = FLX4 Ch 3-4` | Lokal per mesin (`AUDIO_SETUP.md` Skenario B) | 🟡 WORKAROUND |
| **Audio > Sample Rate** | `44100 Hz` / `48000 Hz` | VDJ Audio Config sample rate | Lokal (`44100 Hz` / `48000 Hz` sesuai Windows) | ✅ IDENTIK |
| **Audio > Buffer Size (Latency)** | `256–512 samples` (~5.8–11.6 ms) | `latency`, `ultraLatency` (`VDJOPT`) | `Auto` / `256–512 samples` (lokal) | ✅ IDENTIK |
| **Audio > Output / Input Channels (Master, Booth, Headphones, Mic)** | FLX4 Master Ch 1-2, Phones Ch 3-4 | VDJ Audio Routing (`Master`, `Headphones`, `Mic`) | Lokal per mesin (`AUDIO_SETUP.md`) | ✅ IDENTIK |

---

## 3. Tab `Controller` (`RB728` hlm. 234–239 / `RB730` hlm. 241–246)

| Tab & Opsi RB7 | Default RB7 | Padanan VDJ (`VDJOPT` / `VDJVRB`) | Nilai Terapan di Profil | Status |
|---|---|---|---|---|
| **Controller > Deck > Eject / Load Lock & Needle Lock** | `Lock` (prevent load/needle while playing) | `loadSecurity` (`VDJOPT`) | `loadSecurity=silent` | ✅ IDENTIK |
| **Controller > Deck > Auto Cue & Level** | ON (`First Beat` / `-60dB`) | `autoCue` (`VDJOPT`) | `autoCue=skip silence` | ✅ IDENTIK |
| **Controller > Deck > Vinyl Mode** | ON | `vinylMode` (`VDJOPT`) | `vinylMode=yes` | ✅ IDENTIK |
| **Controller > Deck > Vinyl Speed Adjust (Brake/Start)** | Instant (`0 ms`) | `rampStopTime`, `rampStartTime` (`VDJOPT`) | Default VDJ (`0 ms` instan) | 🟢 NATIVE |
| **Controller > Deck > Continuous Playing** | OFF | `automix` (`VDJVRB`) | OFF (default) | 🟢 NATIVE |
| **Controller > Deck > Tempo Range** | `±6%` (`6 / 10 / 16 / WIDE`) | `pitchRange` (`VDJOPT`), `pitch_range` (`VDJVRB`) | `pitchRange=6.0` | ✅ IDENTIK |
| **Controller > Deck > Master Tempo (Key Lock)** | ON | `masterTempo` (`VDJOPT`) | `masterTempo=yes` | ✅ IDENTIK |
| **Controller > Deck > BEAT/BPM SYNC** | Beat Sync (tempo + phase), Auto Sync OFF on load | `autoBPMMatch`, `autoPitchLock`, `smartPlay` (`VDJOPT`), `sync` (`VDJVRB`) | `autoBPMMatch=no` | ✅ IDENTIK |
| **Controller > Deck > HOT CUE (Gate Cue / Smart Cue / Auto Load)** | Gate Cue OFF (play on press), Smart Cue OFF | `hotcueMode`, `smartCue`, `updateHotCueOnCueCombo`, `hotcueSavesLoop` (`VDJOPT`) | `hotcueMode=play`, `smartCue=no`, `updateHotCueOnCueCombo=yes`, `hotcueSavesLoop=yes` | ✅ IDENTIK |
| **Controller > Deck > Play / Cue Mode** | CDJ Play/Pause + Back Cue | `playMode`, `cueMode` (`VDJOPT`) | `playMode=play-pause`, `cueMode=cue` | ✅ IDENTIK |
| **Controller > Deck > Fader Start** | OFF | `faderStart`, `faderStartStop`, `PIFLX4-FaderStartStop` (`VDJOPT`) | Semua `no` | ✅ IDENTIK |
| **Controller > Deck > Auto Beat Loop** | `4` beats, Smart Loop ON | `loopDefault`, `smartLoop`, `loopBackMode` (`VDJOPT`) | `loopDefault=4.0`, `smartLoop=yes`, `loopBackMode=smart` | ✅ IDENTIK |
| **Controller > Mixer > Auto Gain** | ON | `autoGain` (`VDJOPT`) | `autoGain=auto` | ✅ IDENTIK |
| **Controller > Mixer > Output Level / Headroom** | `-6 dB` (opsi `-21..-3 dB / NONE`) | `zeroDB` (`VDJOPT`) | Default (`1.0` — agar Skenario B tidak terlalu pelan) | ✅ IDENTIK |
| **Controller > Mixer > EQ (`EQ` vs `ISOLATOR`)** | `EQ` (`DJM-900NXS2`, non-full kill) | `eqMode`, `equalizerFrequencySpread` (`VDJOPT`), `eq_kill_high/mid/low` (`VDJVRB`) | `eqMode=Frequency`, `equalizerFrequencySpread=Default` | ✅ IDENTIK |
| **Controller > Mixer > Channel Fader Curve** | Middle curve | `faderCurve` (`VDJOPT`) | `faderCurve=0.50` | ✅ IDENTIK |
| **Controller > Mixer > Crossfader Curve** | Equal-power / Smooth | `crossfaderCurve` (`VDJOPT`: `Full` / `Smooth` / `Scratch` / `Cut`) | `crossfaderCurve=Full` (**Gate G-C**: opsi `Smooth`) | ✅ IDENTIK |
| **Controller > Mixer > Headphones Auto PFL** | OFF (manual CUE per channel) | `autoHeadphones`, `pflOnSelect` (`VDJOPT`) | `autoHeadphones=no`, `pflOnSelect=no` | ✅ IDENTIK |
| **Controller > Effect > Post-Fader / Send-Return** | Post-Fader | `fxProcessing` (`VDJOPT`) | `fxProcessing=Post-fader` | ✅ IDENTIK |
| **Controller > Effect > Apply RELEASE FX on CFX** | ON (opsional) | `padfx_single` (hanya merilis Pad FX/Beat FX, bukan CFX) | Workaround di `RB Pad FX 1/2.xml` | 🟡 WORKAROUND |
| **Controller > Sampler > Gain / Sync / Mode** | 16 slot × 4 bank, One-Shot/Loop/Gate | `sampler_mode`, `sampler_volume` (`VDJVRB`) | Bawaan VDJ | 🟢 NATIVE |
| **Controller > Recordings > Format & Auto-Split** | WAV, split size, folder | `record` (`VDJVRB`, `CTRL+RETURN` di `Keyboard - RB-Style.xml`) | Bawaan VDJ (WAV/MP3/FLAC) | 🟢 NATIVE |
| **Controller > Mix Point Link** | Mix-In / Mix-Out auto transition | `automix`, `automix_editor` (`VDJVRB`) | Bawaan VDJ (Automix POI) | 🟡 WORKAROUND |
| **Controller > Others > Quantize (Loop / Cue / Beat Jump / Scratch)** | ON (`1 beat`), Scratch bebas | `quantizeLoop`, `quantizeSetCue`, `quantizeScratch`, `globalQuantize` (`VDJOPT`) | `quantizeLoop=yes`, `quantizeSetCue=yes`, `quantizeScratch=no`, `globalQuantize=1 beat` | ✅ IDENTIK |
| **Controller > Others > Ableton Link** | OFF (opsional ON) | Ableton Link native VDJ | Bawaan VDJ | 🟢 NATIVE |

---

## 4. Tab `Keyboard`, `Advanced`, `Analysis`, `DVS`, `Extensions` (`RB728` hlm. 240–244 / `RB730` hlm. 247–252)

| Tab & Opsi RB7 | Default RB7 | Padanan VDJ (`VDJOPT` / `VDJVRB` / File) | Nilai Terapan di Profil | Status |
|---|---|---|---|---|
| **Keyboard > Preset & Alphabet Search** | `Performance 1 (Preset)`, `ALT+F` search | `files/Mappers/Keyboard - RB-Style.xml`, `browserSearchByFirstLetter` (`VDJOPT`) | `Keyboard - RB-Style` (`93` mapping, `ALT+F` search) | ✅ IDENTIK |
| **Advanced > Database / Backup / Cloud Library Sync** | Local DB + RB Cloud Sync | `database.xml` lokal + skrip `VDJ-Backups`; tidak ada RB Cloud Sync | Backup via `scripts/Import-VDJProfile.ps1` / `Rollback` | 🔴 MUSTAHIL |
| **Advanced > Browse > BPM Digits & Columns & Tag Rating** | BPM 2 desimal, kolom RB7, rating tag | `browserBPMDigits`, `browserColumns`, `getRatingFromTags` (`VDJOPT`) | `browserBPMDigits=2`, `getRatingFromTags=yes`, `browserColumns` ala RB7 | ✅ IDENTIK |
| **Analysis > Track Analysis (BPM Range, Normal/Dynamic, Key, Phrase, Vocal)** | BPM + Key + Phrase + Vocal | VDJ auto-analyze BPM/Key/Stems; **tidak ada Phrase Analysis** | Bawaan VDJ (tanpa Phrase bar) | 🟠 SEBAGIAN |
| **DVS > Enable DVS & Calibration** | OFF (tidak dipakai di FLX4) | `timecode_active` (`VDJVRB`) | Bawaan VDJ Pro Infinity (OFF) | 🟢 NATIVE |
| **Extensions > STEMS (3/4 Stems, Quality/Speed)** | 3/4 Stems, Quality/Speed | `stemsRealtimeSeparation`, `stemsSavedStems` (`VDJOPT`) + `Stems S.xml`/`Stems R.xml` | `stemsRealtimeSeparation=Prepared`, `stemsSavedStems=Automatic` | ✅ IDENTIK |
| **Extensions > GROOVE CIRCUIT** | Drum Swap / Roll / Trans / Release | Tidak ada modul native | Pengganti: mute Drums di `Stems S/R` + Sampler/Deck 3 | 🔴 MUSTAHIL |
| **Extensions > Video & Lighting (DMX)** | OFF (opsional ON) | VDJ Video Engine + DMX/OS2L native (`video_fx`) | Bawaan VDJ Pro Infinity | 🟢 NATIVE |
