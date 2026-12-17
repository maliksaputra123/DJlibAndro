# Matriks Perilaku: Rekordbox 7 (DDJ-FLX4) vs VirtualDJ 2026 (`RB7_BEHAVIOR_MATRIX.md`)

Disusun pada Fase G sebagai referensi verifikasi dokumentasi resmi **AlphaTheta rekordbox 7.3.0** (`rekordbox7.3.0_manual_EN.pdf`), **rekordbox 7.0.5 Default Keyboard Shortcut Reference**, **rekordbox 7.2.8 Pad Editor Guide**, manual **DDJ-FLX4**, serta verifikasi internal **VirtualDJ 2026 build 9644** (`English.xml`, `skin.xml`, `settings.xml`).

> **Catatan status:**
> - `SAMA` / `HAMPIR` / `TIDAK BISA` pada tahap riset didasarkan pada dokumentasi resmi dan inspeksi internal VDJ (`terverifikasi lewat dokumentasi`), dan **belum terverifikasi lewat tes fisik** sampai dijalankan pada `docs/TEST_CHECKLIST.md`.
> - **Aturan wajib FLX4:** Mapping bawaan `PIFLX4` terenkripsi dan tidak boleh dibuat ulang dari nol; perubahan FLX4 hanya melalui `Pads\`, `padsPagesChanged`, `settings.xml`, `skin.xml`, mapper keyboard, atau (khusus butir yang wajib mapper controller) **salinan mapper FLX4 via UI VirtualDJ** (dicatat di `docs/TODO_SAYA.md`).

---

## Bagian A — Deck dan Transport

| Butir | Perilaku Rekordbox 7 (+Sumber) | Perilaku VirtualDJ Sekarang | Cara Menyamakan | Status |
|---|---|---|---|---|
| **Play / Pause** | Pause/Play toggle (`rb7_manual` hal. 156, DDJ-FLX4 manual). | `playMode=play-pause`, mapping bawaan `PIFLX4` `play_pause`. | Sudah selaras di `settings.xml` (`playMode=play-pause`). | `SAMA` *(doc)* |
| **Shift + Play (Stutter)** | Restart playback langsung dari temporary cue point tanpa berhenti (`DDJ-FLX4` manual). | Pada `PIFLX4` bawaan, `SHIFT+PLAY` umumnya stutter/play_stutter (tergantung definisi internal `PIFLX4`). | Jika berbeda saat tes fisik: butuh salinan mapper `PIFLX4` (`play_stutter` / `goto_cue & play`). | `BELUM TERUJI` *(cek fisik)* |
| **Cue (CDJ-style)** | Pause: set temporary cue; Playing: kembali ke cue & pause (Back Cue); Tahan saat pause: preview, lepas: kembali & pause (`rb7_manual` hal. 161). | `cueMode=cue` (`cue_stop` pada `PIFLX4` & keyboard). | Sudah selaras (`cueMode=cue`). | `SAMA` *(doc)* |
| **Shift + Cue** | Kembali ke awal lagu (`DDJ-FLX4` manual, `rb7_shortcuts` hal. 3 `Shift+A`/`H`). | Keyboard sudah `goto_start`; di `PIFLX4` bawaan umumnya `goto_start` (atau `stop`). | Keyboard sudah `goto_start`; verifikasi fisik di FLX4. | `SAMA` *(doc, FLX4 cek fisik)* |
| **Jog: Vinyl Mode on/off** | Top platter = scratch/stop; sisi luar = pitch bend. Vinyl OFF = top & sisi pitch bend (`DDJ-FLX4` manual). | `vinylMode=yes`, `jogSensitivityScratch=1.0`, `jogSensitivityCue=0.50`, `jogSensitivityBend=0.050`. | Pertahankan `vinylMode=yes`. Jika perlu tombol `SHIFT+...` di FLX4 untuk toggle, verifikasi apakah bawaan `PIFLX4` sudah ada atau perlu salinan mapper. | `SAMA` *(doc)* |
| **Jog: Shift+Jog (Needle Search) & Cue Scratch** | `Shift+Jog` = fast forward/rewind (search); saat pause di mode Vinyl memutar jog = cue scratch (`DDJ-FLX4` manual, `rb7_manual` hal. 242). | `PIFLX4` bawaan mendukung scratch/search; `quantizeScratch=yes` di `settings.xml` sekarang. | Di RB7 default, scratch bebas (tidak snap sesudah dilepas, `Needle Lock` saat main opsional). Set `quantizeScratch=no` agar scratch terasa natural ala vinyl/RB7, atau pertahankan jika suka snap. Keputusan: **`quantizeScratch=no`** agar feel scratch identik RB7. | `HAMPIR` *(doc)* |
| **Slip Mode** | Background play terus jalan saat Hot Cue / Scratch / Loop / Reverse; lepas kembali ke posisi live (`rb7_manual` hal. 168). | Verb VDJ `slip` / `slip_mode` tersedia (`English.xml`). Di FLX4, tidak ada tombol `SLIP` khusus tanpa Shift/skin. | Tambahkan tombol `SLIP` jelas di skin `RB7 Performance` (`slip_mode`) + mapping keyboard jika perlu. | `HAMPIR` *(doc, tak ada tombol fisik khusus FLX4)* |
| **Quantize** | `[Q]` per deck (atau `[All Decks]` di Preferences > Controller > Others). Default menyala; snap Cue, Hot Cue, Loop (`rb7_manual` hal. 160, 246). | `quantizeLoop=yes`, `quantizeSetCue=yes`, `globalQuantize=1 beat`. | Sudah selaras di `settings.xml`; tampilkan indikator `[Q]` jelas di skin `RB7 Performance`. | `SAMA` *(doc)* |
| **Tempo Range & Shift+Sync** | Default `±6%`, klik/tekan `SHIFT+BEAT SYNC` siklus `±6% → ±10% → ±16% → WIDE` (`rb7_manual` hal. 156, `DDJ-FLX4` manual). | Saat ini `pitchRange=12.0`, `autoPitchRange=yes`. | Ubah `pitchRange=6.0` (RB7 default) di `settings.xml` & `settings.keep.json`. `autoPitchRange=yes` dipertahankan agar Beat Sync beda tempo besar tetap lancar. `SHIFT+SYNC` siklus range dicek di tes fisik FLX4. | `HAMPIR` *(doc)* |
| **Master Tempo (Key Lock)** | Tombol `[MT]` merah di platter / `SHIFT+5` (D1) di keyboard; menjaga nada saat tempo berubah (`rb7_manual` hal. 156). | `masterTempo=yes` di `settings.xml`, verb `master_tempo` tersedia (`English.xml`). | Sudah aktif default (`masterTempo=yes`). Tampilkan indikator `MT` merah ala RB7 di skin. | `SAMA` *(doc)* |
| **Tempo Reset** | Double-click `%` di platter (`rb7_manual` hal. 156). | `pitchResetSpeed=1.0`, verb `pitch_reset` / `pitch_zero`. | Sediakan klik/double-click reset di area `%` skin `RB7 Performance`. | `SAMA` *(doc)* |
| **Arah Pitch Slider** | Ke bawah (`+`) = tempo lebih cepat, ke atas (`-`) = lebih lambat. | Bawaan `PIFLX4` mengikuti arah hardware standar DJ. | Sudah selaras (`controllerTakeoverModePitch=Pickup` untuk cegah lompatan saat pindah range/sync). | `SAMA` *(doc)* |
| **Sync & Master Deck** | `BEAT SYNC` menyamakan BPM & beatgrid phase ke deck `[MASTER]`. Klik `[MASTER]` memindahkan master deck (`rb7_manual` hal. 169). `SYNC` sekali = ON/OFF; `Shift+Sync` di FLX4 = Tempo Range (`DDJ-FLX4` manual). | VDJ verb `sync` + `masterdeck` (`autoBPMMatch=no`). | Sudah selaras (`autoBPMMatch=no`, `sync` menyamakan tempo+phase, `masterdeck` memindah master). Cek fisik `BEAT SYNC` & `SHIFT+SYNC` FLX4. | `SAMA` *(doc)* |

---

## Bagian B — Cue, Loop, dan Pad

| Butir | Perilaku Rekordbox 7 (+Sumber) | Perilaku VirtualDJ Sekarang | Cara Menyamakan | Status |
|---|---|---|---|---|
| **Hot Cue (jumlah, warna, set/hapus)** | Hingga 16 slot (A–P, 8 per halaman di FLX4); klik/tekan kosong = simpan, isi = lompat & play (`Gate Cue` default OFF); `SHIFT+Pad` / `[X]` = hapus; warna RGB / Colorful (`rb7_manual` hal. 133, 165–166, 242). | `hotcueMode=play`, `hotcueSavesLoop=yes`, `updateHotCueOnCueCombo=yes`, halaman `hotcues` di `PIFLX4-page1` (`settings.xml`). | Pertahankan `hotcueMode=play` (sama dengan default Gate Cue OFF di RB7), `hotcueSavesLoop=yes`, `PIFLX4-page1=hotcues`. | `SAMA` *(doc, 8 pad aktif per halaman)* |
| **Memory Cue vs Hot Cue & Cue/Loop Call** | Sistem terpisah: 10 slot Memory Cue/Loop (`CUE/LOOP CALL < >` lompat tanpa selalu play; `MEMORY` simpan; `DELETE` hapus) terpisah dari Hot Cue A–P (`rb7_manual` hal. 140, 162, 164). | VirtualDJ **tidak memiliki** sistem Memory Cue terpisah (`English.xml`: hanya 1 pool `cue 1..57` / Saved Loops). `CUE/LOOP CALL < >` di `PIFLX4` memanggil Saved Loops / Cue Points. | **Tidak bisa dibuat 100% terpisah.** Pertahankan Saved Loop bawaan FLX4 agar tidak menimpa Hot Cue 1–8. Dokumentasikan di `RB7_GAPS.md`. | `TIDAK BISA` *(arsitektur VDJ)* |
| **Loop In / Out & Reloop / Exit** | Tekan `IN`, tekan `OUT` → loop aktif + tombol `RELOOP/EXIT` menyala; tekan `RELOOP/EXIT` membatalkan/mengaktifkan ulang (`rb7_manual` hal. 164). | `loop_in`, `loop_out`, `reloop_exit`, `loopBackMode=smart`, `smartLoop=yes` di `settings.xml`. | Sudah selaras. | `SAMA` *(doc)* |
| **Auto Beat Loop & 1/2 / x2** | Default `4` beat (`rb7_manual` hal. 131, 163), tombol `1/2X` & `2X` membagi/menggandakan panjang loop; tombol `4-BEAT LOOP` FLX4 mengaktifkan loop 4 beat. | `loopDefault=4.0`, `loopBackMode=smart`, `loopAutoMove=yes`. | Sudah selaras (`loopDefault=4.0`). | `SAMA` *(doc)* |
| **Loop Roll & Slicer** | `Loop Roll` / `Slip Loop` mengulang irisan beat saat ditahan lalu kembali ke posisi live (`rb7_manual` hal. 134, 168); `Slicer` memotong 8 segmen berurutan (`rb7_manual` hal. 135, 204). | VDJ memiliki `loop_roll`, plugin `SlipRoll`, `Slicer`, serta halaman pad `RB Loops` (`loop_pad` mode 1=On/Off, 2=Hold, 3=Roll). | Halaman `RB Loops` di `PIFLX4-page5` sudah mendukung switch mode `On/Off / Hold / Roll`; Pad FX 1 juga menyertakan `SLIP LOOP 1/4` & `1/2` (`loop_roll`). | `HAMPIR` *(doc)* |
| **Beat Jump** | Lompat maju/mundur per ukuran beat (`1/8..128` beats, `rb7_manual` hal. 170). | **Pengecualian user:** tombol fisik `BEAT JUMP` & `SHIFT+BEAT JUMP` pada FLX4 dipertahankan untuk **Stems S** & **Stems R**! | Pertahankan `Stems S` (`PIFLX4-page7` di `settings.xml` sekarang) & `Stems R` (`PIFLX4-page6`/`page3`/`page0`). Beat jump tetap tersedia via keyboard (`CTRL+R/T`, `CTRL+O/P`) & kontrol skin. | `SAMA` *(disengaja sesuai aturan proyek)* |
| **8 Mode Pad FLX4** | RB7 FLX4: 1=`HOT CUE`, 2=`PAD FX 1`, 3=`BEAT JUMP`, 4=`SAMPLER`, 5=`KEYBOARD`, 6=`PAD FX 2`, 7=`BEAT LOOP`, 8=`KEY SHIFT` (`DDJ-FLX4` manual). | Saat ini di `settings.xml` user (hasil tes fisik 06:22): `page1=hotcues`, `page2=RB Pad FX 1`, `page4=keycue`, `page5=RB Loops`, `page7=Stems S`, `page6/3/0=Stems R`. | **Jangan merusak `Stems S` & `Stems R` yang sudah berhasil dites user!** Perbaiki isi `RB Pad FX 1.xml` (sesuai RB7 p. 134) dan `Stems R.xml` Pad 1 & 5 (Slot 4 & 8 Pad FX 1), dan jaga `padsPagesChanged` aktif saat ini. | `HAMPIR` *(doc + indeks hasil tes user)* |

---

## Bagian D — Mixer dan Audio

| Butir | Perilaku Rekordbox 7 (+Sumber) | Perilaku VirtualDJ Sekarang | Cara Menyamakan | Status |
|---|---|---|---|---|
| **EQ (Jenis, Rentang, Kill)** | Pilihan `[EQ]` (`DJM-900NXS2` default, non-full kill ~ -26 dB) atau `[ISOLATOR]` (full kill $-\infty$) (`rb7_manual` hal. 174, 243). | `eqMode=Frequency`, `equalizerFrequencySpread=Default`, frekuensi Low `200`, Mid `1700`, High `6500`. | Sudah selaras dengan mode `[EQ]` Rekordbox 7 (`Default`, bukan Full Kill). | `SAMA` *(doc)* |
| **Trim & Auto Gain** | Knob `TRIM` per kanal + `Auto Gain` aktif (`rb7_manual` hal. 147, 243). | `autoGain=auto`, `resetGainOnLoad=yes`, `gainSliderIncludesAutoGain=yes`. | Sudah selaras. | `SAMA` *(doc)* |
| **Channel Fader Curve** | Kurva halus/logaritmik standar DJM/FLX4 (`rb7_manual` hal. 147, 243). | `faderCurve=0.50` (`0=linear, 0.5=quadratic, 1=logarithmic`). | Set `faderCurve=0.50` (atau `0.7`–`1.0` untuk rasa kurva logaritmik DJM lebih mirip di ujung atas). Gunakan **`0.75`** atau **`0.50`** (`0.50` seimbang). | `SAMA` *(doc)* |
| **Crossfader Curve** | Default tengah / Equal-Power (`Smooth` dip halus, bukan `Scratch` tajam) (`rb7_manual` hal. 243). | Saat ini `crossfaderCurve=Scratch` (`0.99`)! | Ubah `crossfaderCurve=0.5` (Equal Power / Constant Power standar, antara `Smooth=0.333` dan `Scratch=0.99`). | `SAMA` *(doc)* |
| **Headphone Cue (PFL, Mix, Split)** | Tombol `CUE` per kanal + knob `MIX` (Cue↔Master) + knob `LEVEL` (`rb7_manual` hal. 147, 175). | `equalizerInHeadphones=yes`, `splitHeadphones=no`, `autoHeadphones=always`, `pflOnSelect=yes`. | Agar seperti Rekordbox (hanya kanal yang ditekan `CUE` yang masuk headphone, tidak otomatis pindah saat klik lagu), ubah `autoHeadphones=no` & `pflOnSelect=no`! | `SAMA` *(doc)* |
| **Master/Booth Level & Limiter/Output Headroom** | Internal mixer default memiliki headroom `-6 dB` (`rb7_manual` hal. 243) untuk mencegah limiter memotong dinamika saat FX/mixing. | `zeroDB=Default` (`1.0`). | Pertahankan `Default` (atau opsi `-6dB` didokumentasikan) karena pada Skenario B speaker laptop volume `-6dB` terasa terlalu pelan. | `HAMPIR` *(doc)* |
| **Level Meter** | Channel level meter pre-fader per kanal + Master level meter (`rb7_manual` hal. 147, 130). | `vuMeter=Power`. | Sudah sesuai; selaraskan visual segmen meter di skin `RB7 Performance`. | `SAMA` *(doc)* |

---

## Bagian E — Browse dan Library

| Butir | Perilaku Rekordbox 7 (+Sumber) | Perilaku VirtualDJ Sekarang | Cara Menyamakan | Status |
|---|---|---|---|---|
| **Rotary Selector (Browse)** | Putar: scroll daftar; Tekan: pindah fokus Tree View ↔ Track List; `Shift+Putar`: zoom waveform (`DDJ-FLX4` manual). | Bawaan `PIFLX4` di VDJ mendukung scroll & pindah fokus + `controllerWaveFormZoom`. | Pertahankan bawaan `PIFLX4` (tes fisik di FLX4). | `SAMA` *(doc, cek fisik)* |
| **Load & Proteksi Load** | `LOAD` muat ke deck; tekan 2x = Instant Doubles; `[Eject/Load Lock]=Lock` mencegah timpa lagu yang sedang main (`rb7_manual` hal. 170, 241, `DDJ-FLX4` manual). | `loadSecurity=on` (tanya konfirmasi), `keepPlayStatusOnLoadSong=no`. | Ubah `loadSecurity=silent` (atau pertahankan `on` — `silent` lebih mirip `[Lock]` RB7 tanpa popup modal yang mengganggu alur). | `SAMA` *(doc)* |
| **Kolom Library Default** | Urutan pada `rb7_manual` hal. 7 & 127: `Preview` (wave), `Artwork` (`alba`), `Track Title` (`titl`), `Artist` (`arti`), `Album` (`albu`), `Genre` (`genr`), `BPM` (`bpm`), `Rating` (`rate`), `Time` (`leng`), `Key` (`key`), `Date Added` (`1see`). | Saat ini: `titl(21.87),arti(21.87),mix(17.5),leng(8.75),bpm(8.75),key(8.75),wave(12.5)`. | Terapkan `browserColumns` ala Rekordbox 7 ke `settings.xml` & `settings.keep.json` (verifikasi kode `alba`, `rate`, `comm`, `genr`, `albu`, `wave`). | `HAMPIR` *(doc, `Color Tag` / `My Tag` padanan parsial)* |
| **Key Notation** | Default RB7: **`Classic`** (`Am`, `Em`, `C`); opsi kedua `Alphanumeric` (`8A`, `9B`) (`rb7_manual` hal. 233). | Saat ini: `keyDisplay=Harmonic` (status lama "belum diputuskan"). | Putuskan ubah ke **`Musical`** sesuai default Rekordbox 7 (`Classic`), dengan opsi cepat di skin/menu jika ingin `Harmonic`. | `SAMA` *(doc)* |
| **BPM & Comment & Rating & My Tag & History** | BPM 2 desimal (`118.99`), Rating bintang 1–5, Color Tag 8 warna, My Tag ke Comment (`rb7_manual` hal. 247), History otomatis. | `browserBPMDigits=1` (ubah ke `2`!), `writeHistory=yes`, `getCommentFromTags=yes`, `getRatingFromTags=no`. | Set `browserBPMDigits=2` (seperti `130.22` RB7) & `getRatingFromTags=yes`! `My Tag` tidak ada UI panel khusus, padanannya `User1`/`User2` & `Comment`. | `HAMPIR` *(doc)* |
| **Grid / Cue Point Edit** | Panel `[GRID EDIT]` untuk geser beatgrid 1/3ms, 1.1 Bars, double/half BPM (`rb7_manual` hal. 141, 158). | VDJ memiliki `POI Editor` (`poiEditorShowAll=yes`) & `Beatgrid` editor popup. | Sediakan tombol akses cepat Beatgrid/POI Editor di skin/keyboard. | `HAMPIR` *(doc)* |

---

## Bagian G — Shortcut Keyboard (`rb7_shortcuts.pdf` vs `Keyboard - RB-Style.xml`)

Lihat `rb7_shortcuts.pdf` hal. 3–5 (**Performance 1 Preset**):
- **Bug ditemukan di mapper lama (`Keyboard - RB-Style.xml`):**
  - `W` / `E` dan `U` / `I` **terbalik**! Di Rekordbox 7 (`rb7_shortcuts.pdf` hal. 3): `W`/`U` = **Pitch Bend `-`** (`pitch_bend -2%`), `E`/`I` = **Pitch Bend `+`** (`pitch_bend +2%`); `SHIFT+W`/`U` = **Decrease Tempo** (`pitch -0.5%`), `SHIFT+E`/`I` = **Increase Tempo** (`pitch +0.5%`).
  - `SHIFT+0` untuk Deck 2 Master Tempo pada `rb7_shortcuts.pdf` hal. 3 tertulis `shift + O` (bentrok dengan Delete Memory Cue; `SHIFT+0` di mapper lama adalah penyesuaian aman agar tidak bentrok dengan `SHIFT+O` — tetap didokumentasikan).
- **Shortcut resmi Rekordbox 7 yang belum ada di mapper lama (akan ditambahkan pada Fase K):**
  - Loop Halve/Double/Auto: `SHIFT+D` (`deck 1 loop_half`), `SHIFT+G` (`deck 1 loop_double`), `SHIFT+F` (`deck 1 loop`), `SHIFT+K` (`deck 2 loop_half`), `SHIFT+:` (`deck 2 loop_double` — fallback ke `;` shift jika valid), `SHIFT+L` (`deck 2 loop`).
  - Beat Loop 1/2..8 via `CTRL+1..5` (Deck 1) & `CTRL+6..0` (Deck 2): `loop 0.5`, `loop 1`, `loop 2`, `loop 4`, `loop 8`.
  - Waveform Zoom: `=` (`rhythm_zoom -20%`), `-` (`rhythm_zoom +20%`), `SHIFT+=` (`setting rhythmZoom 0.250` — reset zoom).
  - Sampler Playback Slots 1–4 & Stop (`X`, `C`, `V`, `B`, `M`, `,`, `.`, `/` dan `SHIFT+X..`).
  - Recordings (`CTRL+RETURN` -> `record`), Create Playlist (`CTRL+N`), Locate Loaded Track (`CTRL+L` -> `browser_gotofolder` / highlight), Show Split Screen (`` ` ``).
  - Catatan: Shortcut **Memory Cue** (`R`, `T`, `SHIFT+R`, `SHIFT+T`, `O`, `P`, `SHIFT+O`, `SHIFT+P`) dan **Grid Edit fine** (`ALT+2/3/4/7/8/9`) ditandai `TIDAK BISA` / `PARSIAL` di `RB7_GAPS.md` (atau dipetakan ke `goto_cue -1`/`+1` jika relevan).

---

## Bagian H — Pengaturan Bawaan (`Preferences` Rekordbox 7 vs `settings.xml`)

| Kategori | Setting RB7 (`rb7_manual` hal. 232–252) | Setting VDJ Target (`settings.xml`) | Portable? |
|---|---|---|---|
| **View > Key Display** | `Classic` (`Am`, `Em`) | `skins/keyDisplay = Musical` | Portable (`settings.keep.json`) |
| **View > Waveform** | `3Band` / `RGB`, tampilkan gridlines | `skins/waveUseFrequency = yes`, `skins/showGridLines = yes`, `skins/coloredWaveforms = neutral`, `skins/coloredWaveformsDynamicStems = no`, `skins/skinWaveformType = colors` | Portable |
| **View > Time / Beat** | Remaining `[-]` & Elapsed | `skins/displayTime = left`, `skins/beatCounterRange = 16` | Portable |
| **Controller > Deck > Hot Cue** | `Gate Cue` OFF, `Smart Cue` OFF | `controls/hotcueMode = play`, `automation/smartCue = no` | Portable |
| **Controller > Deck > Tempo** | `±6%`, Master Tempo ON, Fader Start OFF | `controls/pitchRange = 6.0`, `controls/masterTempo = yes`, `controllers/PIFLX4-FaderStartStop = no`, `controls/faderStart = no`, `controls/faderStartStop = no` | Portable |
| **Controller > Deck > Jog/Vinyl** | Vinyl ON, Auto Cue ON | `controls/vinylMode = yes`, `automation/autoCue = skip silence`, `automation/quantizeScratch = no` | Portable |
| **Controller > Deck > Lock** | `Eject/Load Lock` = Lock | `options/loadSecurity = silent` | Portable |
| **Controller > Others > Quantize** | Quantize ON (`1 beat`) | `automation/quantizeLoop = yes`, `automation/quantizeSetCue = yes`, `automation/globalQuantize = 1 beat` | Portable |
| **Controller > Mixer** | `EQ` (non-full-kill), Auto Gain ON, Crossfader normal/smooth | `controls/eqMode = Frequency`, `audio/equalizerFrequencySpread = Default`, `automation/autoGain = auto`, `controls/crossfaderCurve = 0.5`, `audio/faderCurve = 0.50` | Portable |
| **Controller > Headphones** | Manual Cue PFL | `automation/autoHeadphones = no`, `automation/pflOnSelect = no` | Portable |
| **Controller > Effect** | Beat FX Post-Fader (send/return feel) | `audio/fxProcessing = Post-fader` | Portable |
| **Browser** | BPM 2 desimal, kolom RB7, rating dari tag | `browser/browserBPMDigits = 2`, `tags/getRatingFromTags = yes`, `browser/browserColumns = ...` | Portable |
| **Audio / Stems GPU / Cache** | Hardware spesifik mesin | `audioConfig`, `performance/stemsGPU`, `license.dat`, `database.xml` | **Khusus Mesin (tidak diexport!)** |
