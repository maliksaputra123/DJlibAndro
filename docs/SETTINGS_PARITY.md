# Matriks Kemiripan Settings: Rekordbox 7 vs VirtualDJ 2026 (`SETTINGS_PARITY.md`)

Dokumen ini membandingkan pengaturan **Rekordbox 7.3.0** (`docs/RB7_PREFERENCES_INVENTORY.md`) dengan seluruh kategori di layar **VirtualDJ 2026 (b9644) > Settings > Options ("Options & Tweaks")** (`docs/VDJ_OPTIONS_INVENTORY.md`), mengikuti urutan tab di layar VirtualDJ.

## Sumber Referensi

- **RB730:** `https://cdn.rekordbox.com/files/20261125175011/rekordbox7.3.0_manual_EN.pdf` (`[Preferences]` hlm. 230–252; `Histories` hlm. 19)
- **VDJOPT:** `https://www.virtualdj.com/manuals/virtualdj/appendix/optionslist.html`
- **VDJOPTUI:** `https://virtualdj.com/manuals/virtualdj/settings/options.html`
- **VDJXML:** Inspeksi *read-only* `settings.xml` lokal VirtualDJ 2026 b9644 (tanpa data pribadi/path/lisensi)

## Legenda

- **Status:** `SUDAH` (sudah cocok di `settings.xml`), `BISA DIATUR` (belum cocok tetapi bisa disamakan), `SEBAGIAN` (ada perbedaan konsep/cakupan), `TIDAK ADA PADANAN`, `BELUM TERVERIFIKASI`.
- **Cara menerapkan:** `settings.keep.json`, `skin`, `pad page`, `mapper`, `MANUAL via UI`.
- **Risiko:** `rendah`, `sedang`, `tinggi`.

---

## Bagian 0: Perbedaan Konsep Utama (Rekordbox 7 vs VirtualDJ 2026)

| Topik | Konsep di Rekordbox 7 | Konsep di VirtualDJ 2026 | Dampak ke Profil | Sumber |
|---|---|---|---|---|
| **Quantize** | Satu tombol `[Q]` per deck (dengan opsi `[All Decks]` di `Controller > Others > Quantize > Setting`), lalu filter sub-fungsi (`SNAP`, `HOT CUE`, `LOOP`, `REVERSE`, `SEQUENCER`) dan `Mode` (panggil langsung vs tunggu beat berikutnya). | Terpecah menjadi opsi terpisah: `quantizeLoop`, `quantizeSetCue`, `quantizeScratch`, `globalQuantize` (`1 beat`, `4`, `0.25`), dan `cueLoopAutoSync`. | Perlu menyetel kombinasi 4–5 opsi VDJ sekaligus agar perilaku mirip `[Q]` aktif di RB7. | RB730 hlm. 246; VDJOPT (`Automation`) |
| **Memory Cue vs Hot Cue** | Dua sistem terpisah: Memory Cue (untuk penanda/countdown/Auto Cue) dan Hot Cue (pad 1–8). | Satu sistem POI/Cue terpadu (`1..8`) yang dipakai bersama; tidak ada daftar Memory Cue terpisah dari Hot Cue. | `Beat Count Display` countdown ke Memory Cue tidak punya padanan penuh; `CUE/LOOP CALL < >` di FLX4 tetap memakai Saved Loops bawaan VDJ. | RB730 hlm. 233, 241; VDJOPT (`Controls`, `Skins`) |
| **Auto Cue & Load Setting** | `Load Setting` (loncat ke Memory/Hot Cue terdekat) lebih diprioritaskan daripada `Auto Cue` + `Auto Cue Level` (dB silence). | Satu opsi `autoCue` (`skip silence` / first cue / first beat / disabled). | `autoCue=skip silence` sudah mendekati Auto Cue RB7; jika ingin selalu mulai di Cue #1, perlu konfirmasi pilihan nilai `autoCue`. | RB730 hlm. 241–242; VDJOPT (`Automation`) |
| **Gate Cue vs Play Hot Cue** | `Controller > Deck > HOT CUE > Gate playback during Pause (Gate Cue)`: saat pause, tahan Hot Cue = play sementara lalu kembali pause; saat playing = langsung lompat & play. | `hotcueMode` memilih antara `play` atau `stutter` (perilaku gate-only-while-paused berbeda dengan stutter murni). | `hotcueMode=play` saat ini paling dekat dengan RB7 saat Gate Cue OFF; cek preferensi Malik (tanya Malik #3). | RB730 hlm. 242; VDJOPT (`Controls`) |
| **Smart Cue** | `Overwrite the current Cue with a Hot Cue (Smart Cue)` menjadikan Hot Cue yang ditekan sebagai temporary Cue baru. | `smartCue` di VDJ berarti menyesuaikan posisi jump agar tetap beatmatch (berbeda fungsi!); padanan Smart Cue RB7 justru `updateHotCueOnCueCombo` (sebagian). | Jangan menyamakan nama `smartCue` secara harfiah: di VDJ `smartCue=no`, sementara perilaku cue mengikuti `cueMode` + `updateHotCueOnCueCombo`. | RB730 hlm. 242; VDJOPT (`Automation`, `Controls`) |
| **EQ vs Isolator** | `Controller > Mixer > EQ`: pilih `EQ` (dengan `EQ Type`) atau `ISOLATOR` (full kill). | Terpecah ke `eqMode` (`Frequency` vs `Stems`) dan `equalizerFrequencySpread` (`Default` vs `Full Kill`). | `eqMode=Frequency` + `equalizerFrequencySpread=Default` = mode `EQ` RB7; `Full Kill` = mode `ISOLATOR` RB7. | RB730 hlm. 243; VDJOPT (`Controls`, `Audio`) |
| **History & Played Track** | `Histories` mencatat track yang diputar >= 1 menit (hlm. 19); warna played track diatur `Advanced > Browse > Playback time setting` (1–60 detik, hlm. 248). | Satu opsi `historyDelay` (detik, default `45`) untuk menandai track "played" sekaligus masuk History. | Menaikkan `historyDelay` dari `45` ke `60` menyamakan aturan 1 menit `Histories` RB7. | RB730 hlm. 19, 248; VDJOPT (`Browser`) |

---

## 1. Automation

| Setting Rekordbox 7 (nilai dipakai/bawaan) | Option VirtualDJ | Nilai yang Disarankan | Alasan dan Sumber | Status | Cara Menerapkan | Risiko |
|---|---|---|---|---|---|---|
| `Controller > Deck > Auto Cue` (`Enable`, level: tanya Malik #1) | `autoCue` | `skip silence` (saat ini: `skip silence`) | Menempatkan cue otomatis di awal audio; cek apakah Malik memakai Auto Cue atau First Cue. RB730 hlm. 242; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Mixer > Auto Gain` (`Enable`) | `autoGain` | `auto` (saat ini: `auto`, `modified=yes`) | Menyesuaikan volume track otomatis saat dimuat. RB730 hlm. 243; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Deck > BEAT/BPM SYNC` (manual sync, tidak auto-sync saat load) | `autoBPMMatch` | `no` (saat ini: `no`) | Mencegah BPM berubah otomatis saat memuat lagu tanpa menekan Beat Sync. RB730 hlm. 242; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Deck > BEAT/BPM SYNC` (key tidak auto-match saat load) | `autoKey` | `no` (saat ini: `no`, `modified=yes`) | Mencegah perubahan key otomatis saat memuat lagu. RB730 hlm. 242; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Deck > BEAT/BPM SYNC` (play tidak auto-sync fase saat Play) | `smartPlay` | `no` (saat ini: `no`) | Membiarkan tombol Play memulai persis saat ditekan tanpa geser fase otomatis. RB730 hlm. 242; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Deck > HOT CUE` (lihat Bagian 0: beda konsep `smartCue`) | `smartCue` | `no` (saat ini: `no`) | Di VDJ `smartCue` menggeser titik jump untuk beatmatch; biarkan `no` agar Hot Cue presisi. RB730 hlm. 242; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Others > Quantize > Type > LOOP` | `smartLoop` | `yes` (saat ini: `yes`) | Menjaga loop tetap rapat ke beatgrid seperti Auto Beat Loop RB7. RB730 hlm. 246; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Others > Quantize > Type > LOOP` | `quantizeLoop` | `yes` (saat ini: `yes`, `modified=yes`) | Menguantisasi posisi loop ke grid terdekat. RB730 hlm. 246; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Others > Quantize > Type > SNAP` & `HOT CUE` | `quantizeSetCue` | `yes` (saat ini: `yes`, `modified=yes`) | Menyelaraskan pemasangan cue ke grid terdekat saat Quantize aktif. RB730 hlm. 246; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Others > Quantize` (Scratch bebas) | `quantizeScratch` | `no` (saat ini: `no`, `modified=yes`) | Membiarkan scratch terasa natural tanpa tarikan grid paksa. RB730 hlm. 246; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Others > Quantize > Type > SNAP` (nilai beat: tanya Malik #2) | `globalQuantize` | `1 beat` (saat ini: `1 beat`) | Nilai grid default 1 beat; bisa diubah (mis. `1/4`, `1/2`, `1 beat`) sesuai kebiasaan Malik di RB7. RB730 hlm. 246; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Others > Quantize > Type > LOOP/SAMPLER(LOOP)` | `cueLoopAutoSync` | `yes` (saat ini: `yes`) | Menyelaraskan cue loop ke beat seperti Quantize Loop di RB7. RB730 hlm. 246; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Perilaku reset deck saat load lagu baru (tanya Malik #4: apakah EQ/FX/Pitch di-reset?) | `resetPitchOnLoad`, `resetEqOnLoad`, `resetFXOnLoad`, `resetKeyOnLoad`, `resetGainOnLoad` | Saat ini: Pitch=`no`, Eq=`no`, FX=`no`, Key=`yes`, Gain=`yes` (pertahankan) | Pada FLX4/RB7, posisi knob fisik EQ/Pitch tidak berubah saat load, sementara Key Shift dan Auto Gain di-reset per track. RB730 hlm. 243; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Headphone CUE manual per channel (tidak auto-PFL saat load/select) | `autoHeadphones`, `pflOnSelect` | `no`, `no` (saat ini: keduanya `no`, `modified=yes`) | Pada RB7 + FLX4, tombol CUE headphone dikendalikan manual oleh DJ. RB730 hlm. 237; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `View > Display Type > Traffic Light` (sorot key harmonis) | `keyMatching` | `standard` (saat ini: `standard`) | Mengatur aturan kecocokan key harmonis untuk pewarnaan kolom Key. RB730 hlm. 233; VDJOPT (`Automation`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |

---

## 2. Controls

| Setting Rekordbox 7 (nilai dipakai/bawaan) | Option VirtualDJ | Nilai yang Disarankan | Alasan dan Sumber | Status | Cara Menerapkan | Risiko |
|---|---|---|---|---|---|---|
| Perilaku Play/Pause CDJ/RB7 | `playMode` | `play-pause` (saat ini: `play-pause`) | Tombol Play melakukan Play/Pause standar CDJ/Rekordbox. RB730 hlm. 241–242; VDJOPT (`Controls`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Perilaku tombol CUE CDJ/RB7 | `cueMode` | `cue` (saat ini: `cue`) | Saat pause pasang/preview temporary cue; saat playing kembali ke cue dan pause. RB730 hlm. 242; VDJOPT (`Controls`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Deck > HOT CUE > Gate Cue` (tanya Malik #3: Gate Cue ON atau OFF?) | `hotcueMode` | `play` (saat ini: `play`, `modified=yes`) | Jika Gate Cue OFF di RB7, `play` sudah cocok. Jika Gate Cue ON, VDJ tidak punya mode "gate hanya saat pause" yang identik penuh (`stutter` berbeda saat playing). RB730 hlm. 242; VDJOPT (`Controls`); VDJXML | `SEBAGIAN` | `settings.keep.json` | sedang |
| `Controller > Deck > HOT CUE > Smart Cue` (tanya Malik #3) | `updateHotCueOnCueCombo` | `yes` (saat ini: `yes`, `modified=yes`) | Mendekati perilaku pembaruan cue saat kombinasi tombol Cue/Hot Cue. RB730 hlm. 242; VDJOPT (`Controls`); VDJXML | `SEBAGIAN` | `settings.keep.json` | rendah |
| Hot Loop tersimpan pada slot Hot Cue | `hotcueSavesLoop` | `yes` (saat ini: `yes`) | Menyimpan loop aktif ke slot Hot Cue seperti Hot Loop RB7. RB730 hlm. 235; VDJOPT (`Controls`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Deck > AUTO BEAT LOOP` (default 4 beat) | `loopDefault`, `loopBackMode`, `loopAutoMove` | `loopDefault=4.0`, `loopBackMode=smart`, `loopAutoMove=yes` (semua sudah sesuai) | Panjang auto loop default 4 beat seperti tombol 4-Beat Loop FLX4/RB7. RB730 hlm. 242; VDJOPT (`Controls`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Loop Roll & Beat Jump default | `loopRollDefault`, `beatjump` | `loopRollDefault=0.250`, `beatjump=1.0` (saat ini sesuai) | Nilai bawaan aman untuk Loop Roll (1/4 beat) dan Beat Jump (1 beat). RB730 hlm. 242; VDJOPT (`Controls`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Deck > Continuous Playing` (OFF) | `keepPlayingPastEnd`, `keepPlayStatusOnLoadSong` | `no`, `no` (saat ini: keduanya `no`) | Deck berhenti di akhir lagu dan tidak langsung berputar saat lagu baru dimuat. RB730 hlm. 242; VDJOPT (`Controls`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Mixer > EQ` (`EQ` vs `ISOLATOR`, tanya Malik #5) | `eqMode` | `Frequency` (saat ini: `Frequency`, `modified=yes`) | Knob EQ FLX4 mengontrol frekuensi High/Mid/Low (Stems tetap lewat pad `Stems S`/`Stems R`). RB730 hlm. 243; VDJOPT (`Controls`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Vinyl Mode (ON default di RB7/FLX4; tidak ada tombol fisik di FLX4) | `vinylMode` | `yes` (saat ini: `yes`, `modified=yes`) | Platter atas untuk scratch, sisi luar untuk pitch bend seperti RB7. RB730 hlm. 242; VDJOPT (`Controls`); VDJXML | `SUDAH` | `settings.keep.json` | sedang |
| Master Tempo (Key Lock) | `masterTempo` | `yes` (saat ini: `yes`, `modified=yes`) | Menjaga pitch/nada tetap saat tempo diubah. RB730 hlm. 242; VDJOPT (`Controls`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Tempo Range (`±6%`, `±10%`, `±16%`, `WIDE`, tanya Malik #6) | `pitchRange` | `6.0` (saat ini: `6.0`, `modified=yes`) | Rentang default standar ±6% pada RB7/CDJ. RB730 hlm. 242; VDJOPT (`Controls`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Fader Start (OFF) | `faderStart`, `faderStartStop` | `no`, `no` (saat ini: keduanya `no`) | Mencegah deck otomatis play/stop saat fader digerakkan. VDJOPT (`Controls`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Mixer > CROSSFADER Curve` (tanya Malik #7: Smooth/Full/Cut?) | `crossfaderCurve` | `Full` (saat ini: `Full`, `modified=yes`; alternatif `Smooth`) | Kurva crossfader; konfirmasi preferensi Malik antara `Full` (dip mixing) atau `Smooth` (equal-power). RB730 hlm. 243; VDJOPT (`Controls`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Urutan Hot Cue tetap sesuai slot (A–H / 1–8), tidak diurutkan ulang | `autoSortCues` | `no` (saat ini: `no`) | Menjaga posisi Hot Cue tetap pada pad yang ditetapkan seperti RB7. VDJOPT (`Controls`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |

---

## 3. Interface (Resmi: `Skins`)

| Setting Rekordbox 7 (nilai dipakai/bawaan) | Option VirtualDJ | Nilai yang Disarankan | Alasan dan Sumber | Status | Cara Menerapkan | Risiko |
|---|---|---|---|---|---|---|
| `View > Color > Skin` (`Dark`) | `skin` | `RB7 Performance` (saat ini: `RB7 Performance`, `modified=yes`) | Skin gelap khusus bergaya Rekordbox 7. RB730 hlm. 235; VDJOPT (`Skins`); VDJXML | `SUDAH` | `settings.keep.json` + `skin` | rendah |
| `View > Color > Waveform color` (`BLUE`, `RGB`, `3Band`, tanya Malik #8) | `skinWaveformType`, `coloredWaveforms`, `waveUseFrequency` | `colors`, `neutral`, `yes` (saat ini sudah sesuai) | Menampilkan pewarnaan waveform berbasis frekuensi (3-band/RGB). RB730 hlm. 235; VDJOPT (`Skins`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Extensions > STEMS > STEM Waveform Display` (tanya Malik #9: dinamis saat mute stem atau tetap?) | `coloredWaveformsDynamicStems` | `no` (saat ini: `no`, `modified=yes`; ubah ke `yes` jika ingin waveform berubah saat stem di-mute) | Di RB7 hlm. 251 ada toggle `STEM Waveform Display` (On = hanya tampilkan stem aktif, Off = waveform asli). RB730 hlm. 251; VDJOPT (`Skins`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `View > Display Type > Full/Preview Waveform` (`Full` / `Half`) | `skinOverviewType` | `auto` (saat ini: `auto`; alternatif cek opsi UI untuk `full`/`half`) | Mengatur tampilan overview waveform di skin. RB730 hlm. 233; VDJOPT (`Skins`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Garis Beatgrid pada waveform | `showGridLines` | `yes` (saat ini: `yes`, `modified=yes`) | Menampilkan garis beatgrid seperti enlarged waveform RB7. RB730 hlm. 233; VDJOPT (`Skins`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `View > Display Type > Beat Count Display` (posisi bar saat ini vs countdown Memory Cue) | `beatCounterRange` | `16` (saat ini: `16`) | Menampilkan hitungan beat/bar; countdown ke Memory Cue tidak ada karena VDJ tidak punya Memory Cue terpisah. RB730 hlm. 233; VDJOPT (`Skins`); VDJXML | `SEBAGIAN` | `settings.keep.json` | rendah |
| Zoom enlarged waveform | `rhythmZoom` | `0.218750` (saat ini: `0.218750`, `modified=yes`) | Tingkat zoom waveform sudah dikalibrasi di Tahap A. VDJOPT (`Skins`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `View > Display Type > Key display format` (`Classic` vs `Alphanumeric`, tanya Malik #10) | `keyDisplay` | `Musical` (saat ini: `Musical`, `modified=yes`; alternatif `Harmonic` untuk `1A/2A`) | `Musical` = `Classic` RB7 (`Cm`, `Fm`); `Harmonic` = `Alphanumeric` RB7 (`1A`, `2A`). RB730 hlm. 233; VDJOPT (`Skins`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `View > Display Type > Hide Title, Artist, and Artwork` | `hideSongInfo` | `no` (saat ini: `no`) | VDJ memiliki padanan langsung `hideSongInfo` jika sewaktu-waktu ingin menyembunyikan judul/artis di deck. RB730 hlm. 233; VDJOPT (`Skins`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Tampilan waktu deck (`REMAIN` / `ELAPSED`) | `displayTime` | `left` (saat ini: `left`, artinya *remaining time*) | Umum dipakai DJ di RB7/CDJ (`REMAIN`). VDJOPT (`Skins`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Tampilan label tombol Hot Cue & Saved Loop | `cueDisplay`, `savedLoopDisplay` | `name`, `name` (saat ini sudah sesuai) | Menampilkan nama/komentar pada tombol cue dan saved loop. RB730 hlm. 239; VDJOPT (`Skins`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `View > Layout > Phrases` & `Vocal` di waveform | *(tidak ada opsi setara)* | tidak berlaku | VirtualDJ tidak memiliki analisis Phrase (Intro/Chorus/Outro) seperti RB7. RB730 hlm. 235, 238; VDJOPT (`Skins`) | `TIDAK ADA PADANAN` | tidak berlaku | rendah |

---

## 4. Audio (Hanya Perilaku, Bukan Perangkat / Routing)

*(Aturan 4 & 6: perangkat audio, sample rate, buffer size, dan routing channel bersifat lokal per laptop dan didokumentasikan di `docs/AUDIO_SETUP.md`, tidak dimasukkan ke `settings.keep.json`.)*

| Setting Rekordbox 7 (nilai dipakai/bawaan) | Option VirtualDJ | Nilai yang Disarankan | Alasan dan Sumber | Status | Cara Menerapkan | Risiko |
|---|---|---|---|---|---|---|
| `Controller > Mixer > EQ` (`EQ` vs `ISOLATOR`, tanya Malik #5) | `equalizerFrequencySpread` | `Default` untuk `EQ` (saat ini: `Default`); `Full Kill` jika Malik memakai `ISOLATOR` di RB7 | `Default` tidak memutus 100% saat semua knob di 0; `Full Kill` menghasilkan keheningan total seperti `ISOLATOR` RB7. RB730 hlm. 243; VDJOPT (`Audio`); VDJXML | `SUDAH` *(atau `BISA DIATUR` jika Isolator)* | `settings.keep.json` | sedang |
| Headphone pre-listen ikut EQ (perilaku mixer internal RB7/FLX4) | `equalizerInHeadphones` | `yes` (saat ini: `yes`) | Di mixer internal RB7/FLX4, CUE headphone bersifat post-EQ pre-fader. VDJOPT (`Audio`); VDJXML | `SUDAH` | `settings.keep.json` | sedang |
| Mono Split Cue di headphone | `splitHeadphones` | `no` (saat ini: `no`) | FLX4 memakai stereo cue/master blend lewat knob `MIXING`. VDJOPT (`Audio`); VDJXML | `SUDAH` | `settings.keep.json` | sedang |
| `Controller > Mixer > Channel Fader Curve` | `faderCurve` | `0.50` (saat ini: `0.50`) | Kurva tengah linear/seimbang seperti kurva tengah RB7. RB730 hlm. 243; VDJOPT (`Audio`); VDJXML | `SUDAH` | `settings.keep.json` | sedang |
| `Controller > Deck > Vinyl Speed Adjust` (`Touch/Brake` & `Release/Start`) | `rampStartTime`, `rampStopTime`, `rampScratchTime` | `0.0`, `0.0`, `0.10` (saat ini sudah sesuai) | Start/stop instan seperti default RB7 (`0.0` detik). RB730 hlm. 242; VDJOPT (`Audio`); VDJXML | `SUDAH` | `settings.keep.json` | sedang |
| `Controller > Mixer > Output Level` (Headroom: `-6 dB` dsb.) | `zeroDB` | `Default` (saat ini: `Default`) | Menambah headroom mencegah clipping; biarkan `Default` agar output speaker laptop tidak terlalu pelan, kecuali jika Malik merasa perlu headroom ekstra. RB730 hlm. 243; VDJOPT (`Audio`); VDJXML | `SUDAH` | `settings.keep.json` | sedang |
| `Controller > Effect` (Post-fader Beat FX) | `fxProcessing` | `Post-fader` (saat ini: `Post-fader`, `modified=yes`) | Ekor Echo/Reverb tetap terdengar saat channel fader diturunkan seperti mixer Pioneer/RB7. RB730 hlm. 243; VDJOPT (`Audio`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Perilaku knob Trim + Auto Gain | `gainSliderIncludesAutoGain` | `yes` (saat ini: `yes`) | Knob Trim FLX4 menggeser relatif terhadap level Auto Gain. RB730 hlm. 243; VDJOPT (`Audio`); VDJXML | `SUDAH` | `settings.keep.json` | sedang |

---

## 5. Video

**Tidak dibahas** sesuai Aturan 5 (tidak relevan untuk transisi audio/FLX4). Lihat daftar 31 opsi resminya di `docs/VDJ_OPTIONS_INVENTORY.md` bagian 5.

## 6. Karaoke

**Tidak dibahas** sesuai Aturan 5. Lihat daftar 8 opsi resminya di `docs/VDJ_OPTIONS_INVENTORY.md` bagian 6.

---

## 7. Controller (Resmi: `Controllers`)

| Setting Rekordbox 7 (nilai dipakai/bawaan) | Option VirtualDJ | Nilai yang Disarankan | Alasan dan Sumber | Status | Cara Menerapkan | Risiko |
|---|---|---|---|---|---|---|
| Perilaku pickup knob/fader saat posisi fisik beda dari software | `controllerTakeoverMode` | `Pickup` (saat ini: `Pickup`) | Mencegah lompatan volume/EQ mendadak saat posisi knob tidak sinkron. VDJOPT (`Controllers`); VDJXML | `SUDAH` | `settings.keep.json` | tinggi |
| Perilaku pickup tempo slider setelah Sync | `controllerTakeoverModePitch` | `Pickup` (saat ini: `Pickup`) | Sama seperti pickup tempo slider di RB7 setelah Beat Sync. VDJOPT (`Controllers`); VDJXML | `SUDAH` | `settings.keep.json` | tinggi |
| `Controller > Deck > JOG` (sensitivitas scratch, cue, pitch bend) | `jogSensitivityScratch`, `jogSensitivityCue`, `jogSensitivityBend` | `1.0`, `0.50`, `0.050` (pertahankan nilai bawaan pabrik FLX4) | Jangan diubah tanpa uji fisik karena langsung memengaruhi rasa platter FLX4. RB730 hlm. 242; VDJOPT (`Controllers`); VDJXML | `SUDAH` | `settings.keep.json` | tinggi |
| Backspin pada jog wheel | `touchWheelBackspin` | `yes` (saat ini: `yes`) | Mendukung gerakan spinback natural di jog FLX4. VDJOPT (`Controllers`); VDJXML | `SUDAH` | `settings.keep.json` | tinggi |
| Fader Start khusus FLX4 | `PIFLX4-FaderStartStop` *(non-VDJOPT, ada di `settings.xml`)* | `no` (saat ini: `no`) | Menjaga fader FLX4 tidak memicu start/stop tak sengaja. VDJXML | `SUDAH` | `settings.keep.json` | sedang |

---

## 8. Timecode

**Tidak dibahas** sesuai Aturan 5 (`DVS` tidak dipakai pada DDJ-FLX4). Lihat daftar 9 opsi resminya di `docs/VDJ_OPTIONS_INVENTORY.md` bagian 8.

---

## 9. Sampler

| Setting Rekordbox 7 (nilai dipakai/bawaan) | Option VirtualDJ | Nilai yang Disarankan | Alasan dan Sumber | Status | Cara Menerapkan | Risiko |
|---|---|---|---|---|---|---|
| `Controller > Sampler > Auto Panel Mode` & `SLOT` | Opsi `sampler*` (`samplerPlayMode`, `samplerAutoSync`, `samplerDefaultBank`, dll.) | Pertahankan bawaan VDJ (cek hanya jika Malik aktif memakai Sampler) | Mode Sampler di FLX4 terhubung ke halaman pad Sampler bawaan VDJ. RB730 hlm. 244; VDJOPT (`Sampler`); VDJXML | `SEBAGIAN` | `MANUAL via UI` | rendah |

---

## 10. Browser

| Setting Rekordbox 7 (nilai dipakai/bawaan) | Option VirtualDJ | Nilai yang Disarankan | Alasan dan Sumber | Status | Cara Menerapkan | Risiko |
|---|---|---|---|---|---|---|
| Kolom track list browser RB7 | `browserColumns` | Sudah diatur gaya RB7 (`wave, alba, titl, arti, albu, genr, bpm, rati, leng, key, comm`, `modified=yes`) | Menampilkan urutan kolom utama seperti Collection RB7. RB730 hlm. 232; VDJOPT (`Browser`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `View > Display Type > Browse > FontSize` & `Line Space` | `fontSize`, `browserPadding` | `1.0`, `Small` (saat ini sudah sesuai) | Kepadatan baris rapat seperti track list RB7. RB730 hlm. 232; VDJOPT (`Browser`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Tampilan 2 angka desimal BPM di browser | `browserBPMDigits` | `2` (saat ini: `2`, `modified=yes`) | RB7 menampilkan BPM dengan 2 desimal (mis. `128.00`). VDJOPT (`Browser`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Histories` minimal 1 menit (hlm. 19) & `Advanced > Browse > Playback time setting` (1–60 dtk, hlm. 248) | `historyDelay` | `60` (saat ini: `45`, belum diubah) | Menyamakan ambang masuk History dan penandaan "played track" ke 60 detik (1 menit) sesuai RB7 hlm. 19. RB730 hlm. 19, 248; VDJOPT (`Browser`); VDJXML | `BISA DIATUR` | `settings.keep.json` | rendah |
| `View > Display Type > Browse > Coloring of played tracks` | Perilaku bawaan warna played track VDJ (`historyDelay`) | Ikut `historyDelay=60` | Track yang sudah diputar >= 60 detik berubah warna di browser. RB730 hlm. 233; VDJOPT (`Browser`) | `SUDAH` | `settings.keep.json` | rendah |
| `View > Display Type > Browse > Show the selected track to the center` | *(tidak ada opsi persis di `VDJOPT`)* | tidak berlaku | Tidak ditemukan opsi kursor selalu di tengah di `VDJOPT`. RB730 hlm. 232; VDJOPT (`Browser`) | `TIDAK ADA PADANAN` | tidak berlaku | rendah |
| `Advanced > Browse > Library Protection` & `Edit Library` | `browserAllowEditTag` / proteksi klik ganda *(cek di `VDJ_OPTIONS_INVENTORY.md`)* | Pertahankan bawaan VDJ | Mencegah pengeditan metadata tak sengaja jika diperlukan. RB730 hlm. 248; VDJOPT (`Browser`) | `SEBAGIAN` | `MANUAL via UI` | rendah |
| `View > Layout > Media Browser` (`Playlist Palette`, `rekordbox xml`, `Explorer`) | `browserSort`, `searchFields`, `quickFilters`, `colorRules`, `gridView` | Pertahankan bawaan (`gridView=no`) | Tata letak daftar tabel standar (`gridView=no`) cocok dengan RB7. RB730 hlm. 234; VDJOPT (`Browser`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Advanced > Database > rekordbox xml` / baca library Rekordbox | `rekordboxFolder` *(dikecualikan dari profil portabel, Aturan 4)* | Jangan dimasukkan ke repo; diriset terpisah di Fase S7 | Path lokal per mesin; hanya boleh dibaca setelah riset Fase S7. RB730 hlm. 247; VDJOPT (`Browser`) | `SEBAGIAN` | `MANUAL via UI` (Fase S7) | sedang |

---

## 11. Tags

| Setting Rekordbox 7 (nilai dipakai/bawaan) | Option VirtualDJ | Nilai yang Disarankan | Alasan dan Sumber | Status | Cara Menerapkan | Risiko |
|---|---|---|---|---|---|---|
| Membaca rating bintang dari tag file musik | `getRatingFromTags` | `yes` (saat ini: `yes`, `modified=yes`) | Rating bintang dari tag ID3 terbaca di browser VDJ. VDJOPT (`Tags`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Membaca komentar (`My Tag` -> `Comments` di RB7) | `getCommentFromTags` | `yes` (saat ini: `yes`) | Komentar/My Tag yang tersimpan di tag file terbaca di kolom Comment VDJ. RB730 hlm. 247; VDJOPT (`Tags`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Membaca cue points dari tag file baru | `getCuesFromTags` | `for new files` (saat ini: `for new files`) | Aman: hanya membaca cue dari tag saat file pertama kali masuk DB VDJ. VDJOPT (`Tags`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Analysis > Track Analysis > Key Analysis > Write the value to the ID3 tag` | `useKeyFromTag` | `no` (saat ini: `no`; ubah ke `yes` hanya jika Malik ingin memakai key hasil analisis RB7 yang sudah ditulis ke tag ID3, tanya Malik #11) | Jika RB7 menulis Key ke ID3 tag, `useKeyFromTag=yes` membuat VDJ menampilkan Key yang persis sama dengan RB7. RB730 hlm. 238; VDJOPT (`Tags`); VDJXML | `BISA DIATUR` | `settings.keep.json` | sedang |
| Menulis perubahan metadata otomatis ke file audio | `setTagsAuto` | `no` (saat ini: `no`, WAJIB tetap `no`) | Risiko tinggi: nilai `yes` menulis langsung ke file MP3/FLAC asli dan bisa mengubah tag yang dipakai Rekordbox. VDJOPT (`Tags`); VDJXML | `SUDAH` | `settings.keep.json` | tinggi |

---

## 12. Automix

| Setting Rekordbox 7 (nilai dipakai/bawaan) | Option VirtualDJ | Nilai yang Disarankan | Alasan dan Sumber | Status | Cara Menerapkan | Risiko |
|---|---|---|---|---|---|---|
| `Controller > Deck > Continuous Playing` & `MIX POINT LINK` | Opsi `automix*` (`automixType`, `automixLength`, dll.) | Pertahankan bawaan VDJ | Automix VDJ adalah padanan fungsional terdekat untuk transisi otomatis, tetapi bukan sistem Mix Point Link RB7. RB730 hlm. 242, 245; VDJOPT (`Automix`) | `SEBAGIAN` | `MANUAL via UI` | rendah |

---

## 13. Internet

**Tidak dibahas** sesuai Aturan 5 (dan semua kunci `internet*` dilarang masuk profil portabel sesuai Aturan 4). Lihat daftar 32 opsi resminya di `docs/VDJ_OPTIONS_INVENTORY.md` bagian 13.

## 14. Record

**Tidak dibahas** sesuai Aturan 5 (`recordFile` juga dilarang masuk profil portabel sesuai Aturan 4). Lihat daftar 15 opsi resminya di `docs/VDJ_OPTIONS_INVENTORY.md` bagian 14.

## 15. Broadcast

**Tidak dibahas** sesuai Aturan 5 (kunci `broadcast*` dilarang masuk profil portabel sesuai Aturan 4). Lihat daftar 15 opsi resminya di `docs/VDJ_OPTIONS_INVENTORY.md` bagian 15.

---

## 16. Options

| Setting Rekordbox 7 (nilai dipakai/bawaan) | Option VirtualDJ | Nilai yang Disarankan | Alasan dan Sumber | Status | Cara Menerapkan | Risiko |
|---|---|---|---|---|---|---|
| `Controller > Deck > Eject/Load Lock` (`Lock`) | `loadSecurity` | `silent` (saat ini: `silent`, `modified=yes`) | Mencegah pemuatan track baru ke deck yang sedang diputar tanpa dialog mengganggu. RB730 hlm. 241; VDJOPT (`Options`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| Peringatan sisa waktu akhir lagu di deck | `endOfSongWarning` | `30` detik (saat ini: `30`) | Mengedipkan indikator deck 30 detik sebelum lagu habis seperti CDJ/RB7. VDJOPT (`Options`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `View > Color > HOT CUE color` (`CDJ` / `COLORFUL` / `COLD1` / `COLD2`) | `nonColoredPoi` | `Default` (saat ini: `Default`) | Menentukan warna default cue yang belum diberi warna khusus. RB730 hlm. 235; VDJOPT (`Options`); VDJXML | `SEBAGIAN` | `settings.keep.json` | rendah |
| `Analysis > Track Analysis > Track Analysis Mode` (`Normal` / `Dynamic` / `Auto`) | `fluidAnalysis` | `auto` (saat ini: `auto`) | Analisis grid dinamis otomatis untuk lagu bertempo berubah, setara mode `Auto`/`Dynamic` RB7. RB730 hlm. 238; VDJOPT (`Options`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Controller > Deck > Needle Lock` | *(tidak ada opsi khusus di `VDJOPT`)* | tidak berlaku | `loadSecurity` hanya mengunci load lagu, tidak mengunci klik waveform/overview saat playing. RB730 hlm. 241; VDJOPT (`Options`) | `TIDAK ADA PADANAN` | tidak berlaku | rendah |

---

## 17. Performance

| Setting Rekordbox 7 (nilai dipakai/bawaan) | Option VirtualDJ | Nilai yang Disarankan | Alasan dan Sumber | Status | Cara Menerapkan | Risiko |
|---|---|---|---|---|---|---|
| `Extensions > STEMS > STEMS Analysis Process` (`Quality` vs `Speed`) | `stemsRealtimeSeparation` | `Prepared` atau `Always` (catatan: di `settings.xml` lokal saat ini `Always`, sedangkan di `settings.keep.json` tercatat `Prepared`; tanya Malik #12) | `Always` memisahkan stems secara realtime di semua lagu (beban CPU lebih tinggi); `Prepared` hanya untuk lagu yang sudah disiapkan. RB730 hlm. 251; VDJOPT (`Performance`); VDJXML | `BISA DIATUR` | `settings.keep.json` | sedang |
| Penyimpanan cache Stems (`Extensions > STEMS`) | `stemsSavedStems` | `Automatic` (saat ini: `Automatic`, `modified=yes`) | Mempercepat pemakaian Stems berulang tanpa hitung ulang. RB730 hlm. 251; VDJOPT (`Performance`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `Analysis > Track Analysis > Auto Analysis` | `analyzeSongsOnView` | `yes` (saat ini: `yes`) | Menganalisis BPM/Key otomatis saat folder/track dibuka di browser. RB730 hlm. 238; VDJOPT (`Performance`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |
| `View > Display Type > Waveform Drawing Rate` | `skinFPS` | `30` (saat ini: `30`) | Seimbang antara kelancaran waveform dan suhu/beban GPU laptop. RB730 hlm. 233; VDJOPT (`Performance`); VDJXML | `SUDAH` | `settings.keep.json` | rendah |

---

## Daftar Pertanyaan Singkat untuk Malik (Fase S4)

Mohon konfirmasi preferensi yang biasa kamu pakai di Rekordbox 7 agar di Fase S5 hanya perubahan yang kamu setujui yang diterapkan:

1. **Auto Cue (`autoCue`):** Di RB7 kamu pakai Auto Cue ke awal bunyi (`skip silence`, sekarang aktif) atau langsung lompat ke Cue/Memory Cue pertama?
2. **Quantize Grid (`globalQuantize`):** Di RB7 nilai Quantize kamu `1 beat` (sekarang aktif), `1/2`, atau `1/4`?
3. **Hot Cue saat Pause (`hotcueMode`) & Smart Cue:** Di RB7 apakah `Gate playback during Pause (Gate Cue)` dan `Smart Cue` kamu nyalakan atau matikan? (Sekarang VDJ: `hotcueMode=play`, `updateHotCueOnCueCombo=yes`).
4. **Reset saat Load Lagu:** Apakah kamu ingin EQ/FX/Pitch tetap tidak di-reset saat load lagu baru (sekarang: `resetEqOnLoad=no`, `resetFXOnLoad=no`, `resetPitchOnLoad=no`, `resetKeyOnLoad=yes`, `resetGainOnLoad=yes`)?
5. **EQ vs Isolator (`equalizerFrequencySpread`):** Di RB7 kamu pakai mode `EQ` (`Default`, sekarang aktif) atau `ISOLATOR` (`Full Kill`, 3 knob di nol = hening total)?
6. **Tempo Range (`pitchRange`):** Apakah default `±6%` (`6.0`, sekarang aktif) sudah cocok, atau kamu biasa memakai `±10%` / `±16%`?
7. **Crossfader Curve (`crossfaderCurve`):** Tetap `Full` (sekarang aktif), atau mau `Smooth` (equal-power)?
8. **Waveform Color:** Tetap 3-band/RGB (`waveUseFrequency=yes`, `coloredWaveforms=neutral`, sekarang aktif)?
9. **STEM Waveform Display (`coloredWaveformsDynamicStems`):** Saat kamu mute Vocal/Drums lewat Stems pad, mau waveform ikut berubah dinamis (`yes`) atau tetap menampilkan waveform asli (`no`, sekarang aktif)?
10. **Format Key (`keyDisplay`):** Tetap `Musical` (`Cm`, `Fm`, sekarang aktif) atau mau `Harmonic` (`1A`, `2A` / Alphanumeric RB7)?
11. **History Delay & Key dari Tag (`historyDelay`, `useKeyFromTag`):**
    - Setuju ubah `historyDelay` dari `45` ke `60` detik agar sama dengan aturan 1 menit `Histories` RB7?
    - Di RB7 apakah kamu menyalakan `Write the value to the ID3 tag` untuk Key? Jika ya, mau `useKeyFromTag=yes` agar Key di VDJ sama persis dengan RB7?
12. **Stems Realtime (`stemsRealtimeSeparation`):** Di `settings.xml` sekarang nilainya `Always`, sedangkan di `settings.keep.json` tertulis `Prepared`. Kamu mau profil kita menyimpan `Always` (lebih praktis di semua lagu) atau `Prepared` (lebih hemat CPU)?
