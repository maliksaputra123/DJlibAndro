# Matriks Paritas Kontrol Pioneer DDJ-FLX4: Rekordbox 7 vs djay Pro 6.0.2 (`FLX4_PARITY_DJAY.md`)

Perbandingan 1-ke-1 seluruh kontrol fisik **DDJ-FLX4** (normal dan `SHIFT`) serta 8 mode Performance Pad (Pad 1–8).
- **Sumber Rekordbox 7:** `docs/FLX4_RB_CONTROLS.md` (FLX4M Rev. DRI1798A, RB730, PADED).
- **Sumber djay Pro 6.0.2:** Analisis statis `Pioneer DDJ-FLX4.djayMidiMapping` bawaan (`419` entri kontrol, `djay/tools/parse_mapping.py` & `djay/snapshots/builtin_flx4_parsed.json`). Catatan: PDF `ddj-flx4_hardwarediagram_djay_e1.pdf` mengembalikan HTTP 403 (Cloudflare), sehingga file mapping resmi bawaan djay Pro menjadi sumber kebenaran primer yang lebih akurat dari diagram PDF.

---

## 1. Kontrol Deck, Mixer, Browse, dan Beat FX (Normal & SHIFT)

| # | Kontrol Fisik | Rekordbox 7 (Normal / Shift) | djay Pro Mapping Bawaan (Normal / Shift) | Selisih | Cara Menutup | Risiko |
|---|---|---|---|---|---|---|
| S | `SHIFT` | Modifier sekunder | Hardware MIDI channel/note shift + `application` (`0x3F`) | Sama | (a) Sudah sama | Rendah |
| 1 | `PLAY/PAUSE` | Play/Pause / Tidak ada fungsi | `playPause` (`0x0B`) / `playPauseScheduled` (`0x0E`, hanya aktif jika `Shift+Play` ON; saat ini OFF) | Sama (saat `Shift+Play=Off`) | (a) Sudah sama | Rendah |
| 2 | `CUE` | CDJ Back Cue / Kembali ke awal track | `cuePositionOrJumpConsideringPlayState1` (`0x0C`) / `gotoZero` (`0x48`) | Sama | (a) Sudah sama | Rendah |
| 3 | `JOG` (Platter & Sisi) | Atas=Scratch, Sisi=Pitch Bend / Shift=Fast Search | `scratchingMode` (`0x36`), `scratchingMove` (`0x22/0x23`), `pitchBendMove` (`0x21`) / `jogSeekMove` (`0x29`) | Sama (rasa fisik jog perlu tes hardware) | (a) Sudah sama | Rendah |
| 4 | `IN / 4 BEAT` | Set Loop In; tahan=4-Beat Loop / Shift=Loop In Adjust | `loopIn` (`0x10`), tahan=`autoLoopOnOff` (`0x50`, 4 beat) / `loopInOrMoveInPoint` (`0x4C`) | Sama | (a) Sudah sama | Rendah |
| 5 | `OUT` | Set Loop Out / Shift=Loop Out Adjust | `loopOutOrDouble` (`0x11`) / `loopOutOrMoveOutPoint` (`0x4E`) | Sama | (a) Sudah sama | Rendah |
| 6 | `RELOOP / EXIT` | Keluar/masuk loop terakhir / Shift=Active Loop | `autoLoopOnOff` / `saveLoopIfLoopingOrReloop1` (`0x3D`) | Selisih minor pada Shift (djay memakai Saved Loop, bukan Active Loop CDJ) | (e) Terima perbedaan (arsitektur loop djay) | Rendah |
| 7 | `CUE/LOOP CALL <` | Loop aktif=`1/2X`; luar loop=Memory Cue prev / Shift=Hapus Memory Cue | `autoLoopDurationHalf` (`0x51`) / `clearSavedLoop1` (`0x3E`) | djay tidak punya Memory Cue terpisah dari Hot Cue; saat loop aktif `1/2X` sama | (e) Terima perbedaan (konsisten dengan Keputusan 6f VDJ) | Rendah |
| 8 | `CUE/LOOP CALL >` | Loop aktif=`2X`; luar loop=Memory Cue next / Shift=Simpan Memory Cue | `autoLoopDurationDouble` (`0x53`) / `saveLoopIfLoopingOrReloop1` (`0x3D`) | Sama untuk `2X` loop; Shift menyimpan Saved Loop | (e) Terima perbedaan | Rendah |
| 9 | `BEAT SYNC` | Sync On/Off; tahan=Master / Shift=Siklus Tempo Range | `bpmSync` (`0x58`) / `application.tempoSliderRangeNext` (`0x60`) & `resetSpeed` (`0x5C`) | Sama untuk Sync & Shift+Tempo Range | (a) Sudah sama | Rendah |
| 10 | `TEMPO` Slider | Tarik bawah = lebih cepat | `speed` (`CC 0x00`) + `Slider direction = Increase Down` | Sama | (a) Sudah sama (verifikasi OSC) | Rendah |
| 13 | `CROSSFADER` | Campur Deck 1 & 2 / Shift=Fader Start | `mixer.crossfade` (`CC 0x1F`) / `jumpToLastJumpedToCuePointAndPlay/Pause` (`0x66/0x52`) | Sama (kurva diatur ke `Cut` di Q5) | (b) Opsi Settings (`Crossfader curve=Cut`) | Rendah |
| 14 | `CHANNEL FADER` (1 & 2) | Volume channel / Shift=Fader Start | `mixer.lineVolume1/2` (`CC 0x13`) / Fader Start (`0x66/0x52`) | Sama | (a) Sudah sama | Rendah |
| 15 | Channel `CUE` (1 & 2) | Pre-fader headphone cue / Shift=BPM Tap | `mixer.monitorActive1/2` (`0x54`) / Shift=tidak dipetakan terpisah (BPM tap ada di Shift+Beat >) | Selisih minor di Shift+CH CUE | (e) Terima atau (d) opsional di salinan mapping | Rendah |
| 16 | `CFX` Knob (1 & 2) | Filter LPF/HPF atau Smart CFX | `turntable1/2.filter` (`CC 0x17/0x18`) | Sama | (a) Sudah sama | Rendah |
| 17 | `SMART CFX` | Toggle Smart CFX / Shift=ganti preset | `mixer.toggleFilterEnabled` (`0x00`) / `mixer.filterFXSelectNext` (`0x08`) | Sama | (a) Sudah sama | Rendah |
| 18 | `EQ HI / MID / LOW` | EQ 3-band (Classic/Isolator) | `highEQ` (`0x07`), `midEQ` (`0x0B`), `lowEQ` (`0x0F`) + `EQ type=Classic` | Sama | (a) Sudah sama | Rendah |
| 19 | `TRIM` (1 & 2) | Gain channel | `turntable1/2.gain` (`CC 0x04`) | Sama | (a) Sudah sama | Rendah |
| 20 | `LEVEL INDICATOR` (VU) | LED meter per deck | `outputs`: `turntable1/2.monoMeter` (`CC 0x02`) | Sama (verifikasi fisik) | (a) Sudah sama | Rendah |
| 21 | `LOAD` (1 & 2) | Load track (2x=Instant Doubles) / Shift=Related Tracks & Enlarged Browse | `musicLibrary.load1/2` (`0x46/0x47`) / `markUnmarkSelectedSongs` (`0x68`) & `toggleLibraryVisible` (`0x7A`) | Load & Enlarged Browse (`SHIFT+LOAD 2`) sama; `SHIFT+LOAD 1` menandai track (djay tidak punya panel Related Tracks identik RB7) | (a)/(e) Sudah semirip mungkin | Rendah |
| 22 | `BROWSE` Rotary | Putar=scroll, Tekan=pindah/buka / Shift+Putar=Zoom waveform, Shift+Tekan=kembali | `libraryRotary` (`0x40`), `toggleLibrarySource` (`0x41`), `libraryBack` (`0x42`), `sectionRotary` (`0x64`) | `SHIFT+Putar` memindahkan section, bukan zoom waveform (bisa dicek di Q6 apakah aksi waveform zoom tersedia di mapping) | (d) Evaluasi di Q6; fallback (e) | Rendah |
| 23–25, 27 | `MIC`, `HP MIX`, `HP LVL`, `MASTER LVL` | Kontrol audio hardware/mixer | Hardware FLX4 + `mixer` (`CC 0x08/0x0C/0x0D/0x05`) | Sama (verifikasi fisik) | (a) Sudah sama | Rendah |
| 26 | `SMART FADER` | Smart Fader (auto sync + transisi FX) | `mixer.crossfadeFXToggle` (`0x01`) / `mixer.crossfadeFXNext` (`0x09`) | Sama (Crossfader FX djay) | (a) Sudah sama | Rendah |
| 28 | `MASTER CUE` | Master ke headphone | `mixer` (`Note 0x63`) | Sama | (a) Sudah sama | Rendah |
| 29–33 | `BEAT FX` (CH, Select, Beat </>, Level/Depth, On/Off) | Pilih CH, ganti FX next/prev, beat divisi, wet/dry, on/off (Shift=Release FX) | `ddjFlx4BeatFXSelectNext/Prev` (`0x63/0x64`), `fx1ParameterValueMinus/Plus` (`0x4A/0x4B`), `fx1WetDryValue` (`CC 0x02`), `resetFxBpm`/`fxBpmTap` (`0x66/0x6B`) | Sama untuk Beat FX utama; Release FX tidak tersedia identik di djay | (a)/(e) Sudah sama untuk fungsi inti | Rendah |

---

## 2. Perbandingan 8 Mode Performance Pad (Pad 1–8, Normal & SHIFT)

| Mode Pad (Tombol) | Rekordbox 7 (Pad 1–8 Normal / Shift) | djay Pro Bawaan (Pad 1–8 Normal / Shift) | Selisih | Cara Menutup | Risiko |
|---|---|---|---|---|---|
| **1. `HOT CUE`** (`0x1B`) | Cue 1–8 / Shift=Hapus Cue 1–8 | `cueOrJumpIfAlreadySet1..8` / `clearCuePoint1..8` | **Sama persis** | (a) Sudah sama | Rendah |
| **2. `KEYBOARD`** (`SHIFT+HOT CUE`, `0x69`) | Pitch Play Hot Cue / Shift=pilih cue & geser rentang | `pitchPlayAction1..8` / `pitchPlayCuePoint1..8` | **Sama** (Pitch Play bawaan djay) | (a) Sudah sama | Rendah |
| **3. `PAD FX 1`** (`0x1E`) | 8 slot Pad FX momentary Bank 1 / Shift=Bank 1 hal. 2 | `instantFx1..8` (8 Instant FX momentary) / Shift=`turntable1` | Preset FX default djay berbeda nama dari RB7 (bisa disesuaikan sebagian di UI Instant FX) | (a)/(e) Fungsi momentary Pad FX sama | Rendah |
| **4. `PAD FX 2`** (`SHIFT+PAD FX 1`, `0x6B`) | 8 slot Pad FX Bank 2 (banyak Slip Loop) | `bounceLoop` (`1`, `1/2`, `1/4`, `1/8`, `3/4`, `2/3`, `1/3`, `1/12` beat) | djay memetakan ke Bounce Loop (Slip Loop), bukan Bank 2 FX umum | (e) Terima perbedaan (mendekati preset Slip Loop RB7) | Rendah |
| **5. `BEAT JUMP`** (`0x20`) | `-1/+1/-2/+2/-4/+4/-8/+8` beats (**atau Penyimpangan D1: Stems**) | **Saat `Pad Mode for Stems = Beat Jump` (AKTIF):** Pad 1–4 = Mute/Unmute 4 Stem (`unmixerGenericChannel1..4Active`), Pad 5–8 = Solo 4 Stem (`SoloExclusive`), Shift = Scheduled Mute/Solo. *(Saat `Pad Mode for Stems = Off`: `-1/+1/-2/+2/-4/+4/-8/+8` beats persis RB7!)* | **Penyimpangan disengaja D1 terpenuhi secara native!** Urutan stem bawaan `Drums·Bass·Harmonic·Vocals`; bisa diatur di `Settings > MIDI Devices > Controller Stem Order` | (b) Opsi Settings (pertahankan `Pad Mode for Stems = Beat Jump` untuk D1) | Rendah |
| **6. `BEAT LOOP`** (`SHIFT+BEAT JUMP`, `0x6D`) | `1/4, 1/2, 1, 2, 4, 8, 16, 32` beats | `autoLoop025/05/1/2/4/8/16/32BeatInterval` / Shift=`Scheduled` | **Sama persis 1:1** | (a) Sudah sama | Rendah |
| **7. `SAMPLER`** (`0x22`) | 8 slot Sampler / Shift=Stop slot | `sampler.turntable1.player1..8.playingConsideringHoldSetting` / Shift=`playingHold` | Fungsi play 8 slot sama; Shift adalah Hold mode (bukan Stop) | (e) Terima perbedaan minor | Rendah |
| **8. `KEY SHIFT`** (`SHIFT+SAMPLER`, `0x6F`) | Geser nada semitone | `padModePitchShift` (`0x70..0x77`) | **Sama** | (a) Sudah sama | Rendah |

---

## 3. Keterbatasan Bawaan djay Pro yang Diterima (Bukan Kegagalan)

1. **Waveform:** Hanya mendukung skema warna `RGB` dan `Sections` (tidak ada `Blue` maupun `3-Band` seperti Rekordbox 7).
2. **Skin / Tampilan:** djay Pro tidak mendukung custom skin; hanya opsi `Appearance` bawaan yang tersedia.
3. **Tata letak kolom & panel Library:** Tidak bisa dikustomisasi mendalam seperti Rekordbox 7.
4. **Memory Cue terpisah:** djay Pro menyatukan Cue Points dalam 1 sistem Cue/Saved Loop (tidak memisahkan Memory Cue vs Hot Cue seperti CDJ/Rekordbox).
5. **Keyboard Shortcuts:** djay Pro for Windows `6.0.2` hanya menyediakan tabel HTML read-only tanpa editor kustomisasi shortcut keyboard.
