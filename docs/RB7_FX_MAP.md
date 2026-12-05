# Peta Efek: Rekordbox 7 (DDJ-FLX4) -> VirtualDJ 2026 (`RB7_FX_MAP.md`)

Sumber resmi:
- **rekordbox ver. 7.3.0 Instruction Manual** (`rekordbox7.3.0_manual_EN.pdf`): *Using effect features* (hal. 183–194), *Effect panel* (hal. 142–143), *PAD FX mode* (hal. 134, 189–191).
- **DDJ-FLX4 Instruction Manual** (bagian Beat FX, Pad FX 1/2, Smart CFX, Smart Fader).
- **VirtualDJ 2026 build 9644** (`English.xml` daftar resmi 85 plugin + `settings.xml` + `virtualdj.exe` daftar plugin audio internal).

---

## 1. Cara Kerja Kontrol Hardware Beat FX DDJ-FLX4

| Kontrol Fisik DDJ-FLX4 | Perilaku Rekordbox 7 (`rb7_manual` hal. 142–143, 184–186) | Perilaku di VirtualDJ (`PIFLX4` bawaan + setting) |
|---|---|---|
| **FX SELECT** (`SHIFT+FX SELECT`) | Memilih efek maju (atau mundur dengan Shift) pada daftar Beat FX aktif. | Memilih efek pada slot aktif (`effect_select` dari daftar `fxLists`). Daftar `Default` dapat diatur via `<fxLists>` agar urutan awalnya sama dengan Beat FX Rekordbox! |
| **FX CH SELECT** (`1 / 2 / 1&2`) | Mengarahkan Beat FX ke Deck 1, Deck 2, atau Master/Kedua kanal (`[M]` menimpa assignment lain). | `effect_arm_deck` pada `PIFLX4` bawaan mengarahkan ke Deck 1, Deck 2, atau Master. |
| **BEAT `◄` / `►`** | Mengubah pembagian ketukan (`1/16, 1/8, 1/4, 1/2, 1, 2, 4, 8` beats). `SHIFT + ◄/►` = `AUTO` BPM vs `TAP` BPM. | `effect_arm_beats` / `effect_beats` mengubah beat division; `effect_bpm_deck` / `effect_bpm_deck_tap` untuk Tap BPM. |
| **LEVEL / DEPTH Knob** | Kiri penuh (0%) = 100% Dry (asli); putar kanan (→100%) = menaikkan rasio Wet/Dry atau intensitas efek. | Slider 1 (`effect_arm_slider 1` / `effect_slider 1 1`) pada sebagian besar efek VDJ (`Echo`, `Delay`, `Reverb`, `Flanger`, `Phaser`, `Choppa`, `Spiral`) juga mengontrol Wet/Dry atau Strength 0%→100%! |
| **BEAT FX ON / OFF** | Menyalakan/mematikan Beat FX (LED biru berkedip/menyala saat aktif). | `effect_arm_active` menyalakan/mematikan efek pada kanal terpilih. **Penting:** set `audio/fxProcessing = Post-fader` agar ekor `Echo` dan `Reverb` tetap terdengar saat channel fader diturunkan! |

---

## 2. Tabel Beat FX: Rekordbox 7 -> VirtualDJ 2026

Seluruh nama efek VirtualDJ di bawah ini terverifikasi langsung ada di `English.xml` & runtime binary VDJ 2026 b9644.

| No | Beat FX Rekordbox 7 | Padanan VirtualDJ 2026 | Mapping Knob `LEVEL/DEPTH` (0–100%) | Default Beat / Param | Selisih Bunyi & Catatan Jujur |
|---|---|---|---|---|---|
| 1 | **DELAY** | `Delay` *(atau `LowCutEcho`)* | Slider 1 (`Mix/Level` 0%→100%) | `1/2` atau `1` beat | Sangat mirip; `Delay` VDJ mengulang sinyal dengan feedback rendah sesuai beat. |
| 2 | **ECHO** | `Echo` *(untuk fader drop gunakan `EchoOut`)* | Slider 1 (`Mix/Level` 0%→100%) | `1` beat (`1/2` atau `1`) | **Catatan penting:** Di RB7, `Echo` memiliki ekor feedback panjang saat dimatikan (`Post-fader`); `Echo` VDJ dengan `fxProcessing=Post-fader` mirip, sedangkan `EchoOut` otomatis mem-mute dry audio saat dinyalakan (lebih cocok di Pad FX / transisi). |
| 3 | **PING PONG** | `PingPong` | Slider 1 (`Mix/Depth` 0%→100%) | `1/2` atau `1` beat | Memantul kiri-kanan stereo sinkron BPM; sangat dekat. |
| 4 | **SPIRAL** | `Spiral` *(atau `UpEcho`)* | Slider 1 (`Mix/Depth` 0%→100%) | `1/2` atau `1` beat | Keduanya menghasilkan echo naik pitch secara bertahap; karakter resonansi feedback sedikit berbeda dari DSP Pioneer. |
| 5 | **REVERB** | `Reverb` | Slider 1 (`Strength/Wet` 0%→100%) | Param `%` (`50%`–`75%` decay) | Sama-sama berbasis parameter ruangan/decay (bukan beat). RB7 memiliki high-pass internal agak lebih bersih di low-end. |
| 6 | **TRANS** | `Choppa` | Slider 1 (`Depth/Mix` 0%→100%) | `1/4` atau `1/2` beat | `Choppa` memotong audio berirama sinkron BPM seperti gate `Trans`. |
| 7 | **FILTER** | `LfoFilter` *(untuk sweep auto sinkron beat)* atau `Filter` | Slider 1 (`Depth/Resonance` / Sweep) | `4` beat (`LFO`) | `LfoFilter` VDJ menyapu filter sinkron beat seperti Beat FX Filter LFO; `Filter` statis lebih cocok di knob CFX. |
| 8 | **FLANGER** | `Flanger` | Slider 1 (`Strength/Mix` 0%→100%) | `4` atau `8` beat LFO | Sangat mirip; VDJ bahkan memiliki varian internal `FlangerRB`. |
| 9 | **PHASER** | `Phaser` | Slider 1 (`Strength/Mix` 0%→100%) | `4` atau `8` beat LFO | Sangat mirip; VDJ juga memiliki varian internal `PhaserRB`. |
| 10 | **PITCH** | `Pitch` | Slider 1 (`0%`=-12st, `50%`=0st, `100%`=+12st) | `0%` (tengah = netral) | Berbeda kurva knob: di RB7 `LEVEL/DEPTH` ke kanan menaikkan pitch/wet tergantung mode, di VDJ `Pitch` slider tengah = netral (bawah turun, atas naik). |
| 11 | **ROLL** | `LoopRoll` *(tanpa slip? Gunakan `LoopOut` atau pad `loop`)* | — | `1/2` / `1/4` beat | Di VDJ, `LoopRoll` bekerja dalam mode Slip; untuk mengunci posisi tanpa slip gunakan Beat Loop / `LoopOut`. |
| 12 | **SLIP ROLL** | `SlipRoll` / `LoopRoll` | Slider 1 (`Beat` / `Mix`) | `1/2` atau `1/4` beat | Sangat mirip: audio berulang sesuai beat dan kembali ke posisi live saat dilepas. |
| 13 | **VINYL BRAKE** | `Vinylbrake` | Slider 1 (`Brake Time / Speed`) | `1`–`2` beat (`60%`) | Sangat mirip: simulasi piringan hitam berhenti halus. |
| 14 | **HELIX** | `Helix` *(atau `EnigmaJet`)* | Slider 1 (`Depth/Mix`) | `1` beat | Mirip secara konsep (loop + modulasi pitch + feedback), karakter modulasi DSP Pioneer sedikit berbeda. |
| 15 | **MOBIUS (SAW/TRI)** | `Mobius` / `MobiusSaw` / `MobiusTri` | Slider 1 (`Depth/Pitch dir`) | `4` beats | Tersedia langsung di VDJ 2026 (`English.xml`). |
| 16 | **LOW CUT ECHO** *(DJM)* | `LowCutEcho` | Slider 1 (`Mix/Depth`) | `1` beat | Tersedia langsung di VDJ 2026. |
| 17 | **MT. DELAY / ENIGMA JET** | `MtDelay` / `EnigmaJet` | Slider 1 (`Depth/Mix`) | `1` beat | Tersedia langsung di VDJ 2026. |

### Susunan `<pluginBanks>` & `<effects>` Awal yang Disarankan (Fase J)
- **Slot FX bawaan Deck 1 & 2 (`effects`):** `Echo,Flanger,Reverb|Echo,Delay,Reverb` (3 efek Beat FX paling sering dipakai langsung siap di slot 1–3, bukan `Wahwah` / `Loop Out`!).
- **Daftar Efek Ringkas (`fxLists` khusus `RB7 Beat FX`):** urutan utama diisi efek Beat FX Rekordbox (`Echo,Delay,EchoOut,PingPong,Spiral,Reverb,Choppa,LfoFilter,Flanger,Phaser,Pitch,SlipRoll,Vinylbrake,Helix,Backspin,EnigmaJet,LowCutEcho`) supaya menekan `FX SELECT` di FLX4 langsung menelusuri efek-efek ala Rekordbox! *(Tetap pertahankan daftar `Default={default}|Full={all}` agar efek lain tetap dapat diakses).*

---

## 3. Pad FX (`PAD FX 1` dan Slot 4 & 8 pada `Stems R`)

Berdasarkan screenshot resmi **rekordbox 7.3.0 Manual hal. 134 (`06_pads_padfx_rb730_p134.png`)** dan cara kerja Pad FX (`rb7_manual` hal. 189–191):
- **Perilaku default Rekordbox 7:** **Momentary (`while_pressed`)** — efek menyala selama pad ditekan/ditahan, lalu mati saat pad dilepas.
- **Release FX (`[R]`):** saat ditekan, mematikan Pad FX lain yang aktif, lalu lepas kembali ke suara asli.

### Daftar 8 Slot `RB Pad FX 1.xml` (disamakan dengan `rb7_manual` hal. 134)

| Pad | Rekordbox 7 Pad FX 1 (hal. 134) | Aksi VDJscript Target (`while_pressed`) | Keterangan |
|---|---|---|---|
| **1** | `SWEEP 50` (CFX) | `padfx 'sweep' 50% while_pressed` | Color FX Sweep saat ditahan |
| **2** | `ECHO 1/1` (Beat FX) | `padfx 'echo' 50% 1bt while_pressed` | Echo 1 beat saat ditahan |
| **3** | `SLIP LOOP 1/4` (Beat FX) | `loop_roll 0.25 while_pressed` | Slip loop 1/4 beat (kembali ke posisi live saat dilepas) |
| **4** | `DELAY 1/1` (Beat FX) | `padfx 'delay' 50% 1bt while_pressed` | Delay 1 beat saat ditahan |
| **5** | `SLIP LOOP 1/2` (Beat FX) | `loop_roll 0.5 while_pressed` | Slip loop 1/2 beat saat ditahan |
| **6** | `FILTER LFO 4/1` (Beat FX) | `padfx 'lfofilter' 50% 4bt while_pressed` | Filter LFO 4 beat saat ditahan |
| **7** | `[R] BACKSPIN 1/1` (Release FX) | `padfx_single 'backspin' 50% 1bt while_pressed` | `padfx_single` mematikan Pad FX lain saat aktif |
| **8** | `[R] ECHO 1/8` (Release FX) | `padfx_single 'echo out' 72% 0.125bt 50% 0% while_pressed` | Echo Out cepat 1/8 beat + matikan Pad FX lain |

### Keputusan Slot 4 & Slot 8 untuk `Stems R.xml` (Pad 1 & Pad 5)
Pada `reference/rekordbox/stem_ultimate.csv`, baris 13–14 & 19 & 24 memetakan:
- `Stems R` **Pad 1** = `PAD4_PadFx1` (`PAD FX1 Slot4 (momentary)`) -> Dari tabel resmi di atas, Slot 4 = **`DELAY 1/1`** -> `padfx 'delay' 50% 1bt while_pressed` (atau jika user menginginkan karakter Echo Out tetap tersedia, Delay 1bt momentary paling sesuai dengan posisi literal Slot 4 RB7!).
- `Stems R` **Pad 5** = `PAD8_PadFx1` (`PAD FX1 Slot8 (momentary)`) -> Dari tabel resmi di atas, Slot 8 = **`[R] ECHO 1/8`** -> `padfx_single 'echo out' 72% 0.125bt 50% 0% while_pressed`!
*(Catatan: `Stems S.xml` Pad 5–8 dibiarkan tidak diubah karena sudah dites berhasil oleh user dengan logika stem-echo toggle).*

---

## 4. Smart CFX / Sound Color FX & Smart Fader

### A. Sound Color FX (CFX Knob)
- **Perilaku Rekordbox 7 (`rb7_manual` hal. 187–188):** Titik tengah (jam 12 / 50%) = netral (tidak ada efek). Putar kiri = LPF / efek arah negatif; putar kanan = HPF / efek arah positif. 9 jenis CFX di RB7: `SPACE`, `DUB ECHO`, `SWEEP`, `NOISE`, `CRUSH`, `FILTER`, `JET` (`Flanger`), `PITCH`, plus `FILTER` default pada controller.
- **Di VirtualDJ:** Knob `CFX` bawaan `PIFLX4` menggunakan `filter` (titik tengah 50% mati), dan `filter_selectcolorfx` memungkinkan mengganti jenis Color FX per deck (`Filter`, `Noise`, `Sweep`, `Echo`, `Flanger`, `Distortion`/`Bitcrusher`, `Pitch`, `Reverb`, dll.) dengan `effect_colorslider` yang juga netral di tengah (50%).

### B. Smart CFX (Tombol `SMART CFX` pada DDJ-FLX4)
- **Di Rekordbox 7:** Mengaktifkan kombinasi macro multi-efek (8 preset: *Phantom Echo, Reflect Echo, Mobius Echo, Vaporize, Noise Chopper, Cyber Jet, Cyber Pitch, Twister*; `SHIFT+SMART CFX` mengganti preset) sehingga memutar satu knob CFX menggabungkan filter + echo/reverb/noise dan mengecilkan volume di ujung knob.
- **Di VirtualDJ (`PIFLX4` bawaan):** Tombol `SMART CFX` sudah dipetakan secara native di `PIFLX4` ke `Smart Color FX` VDJ (memadukan filter/color FX dengan pengurangan gain/volume saat knob diputar ke ekstrem). **Selisih jujur:** Preset ke-8 nama khusus Rekordbox (*Phantom Echo*, *Cyber Pitch*, *Twister*, dll.) tidak tersedia 1:1 sebagai daftar nama yang sama di VDJ; VDJ memakai mesin Smart Color FX bawaannya sendiri (lihat `RB7_GAPS.md`).

### C. Smart Fader (Tombol `SMART FADER` pada DDJ-FLX4)
- **Di Rekordbox 7:** Menggeser crossfader / channel fader otomatis mencocokkan BPM, menyeimbangkan volume, dan memotong/menukar Bass EQ antar dua lagu.
- **Di VirtualDJ (`PIFLX4` bawaan):** Tombol `SMART FADER` dipetakan ke verb `smart_fader` (`English.xml`: *"songs are synchronized while using the crossfader, and the tempo moves toward the tempo of the song that is being faded into"* + penyesuaian crossfade EQ/filter bawaan controller FLX4). Status: `HAMPIR` (fungsi inti sama, kurva transisi internal mengikuti algoritma VDJ).
