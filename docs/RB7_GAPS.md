# Daftar Lengkap Celah Paritas (`🟠` / `🔴` / `⚪`) Diurutkan Menurut Dampak ke Rasa (`RB7_GAPS.md`)

Seluruh **39 fitur** berstatus `🟠 SEBAGIAN` (`22`), `🔴 MUSTAHIL(+pengganti)` (`11`), dan `⚪ TIDAK TERVERIFIKASI` (`6`) dari [docs/RB7_FULL_PARITY_MATRIX.md](RB7_FULL_PARITY_MATRIX.md), diurutkan dari **dampak tertinggi ke terendah terhadap rasa (*feel*) saat nge-DJ live dengan Pioneer DDJ-FLX4**, lengkap dengan **pengganti terdekat** di VirtualDJ 2026 b9644.

---

## Prioritas 1 — Dampak TINGGI ke Rasa Live Mixing (11 Item)

| # | ID | Status | Fitur RB7 | Kenapa Berpengaruh ke Rasa | Pengganti Terdekat di VDJ 2026 + FLX4 |
|---:|---|---|---|---|---|
| 1 | `B17` | ⚪ | **`SHIFT + BEAT SYNC` (Siklus Tempo Range)** | Mengubah `±6/10/16/WIDE` cepat saat transisi BPM jauh | Cek fisik `PIFLX4`; jika beda dari `6/10/16/100`, override 1 baris UI VDJ: `pitch_range "6,10,16,100" +1` (`TODO_SAYA.md`) |
| 2 | `B36` | ⚪ | **`SHIFT + BEAT FX ON/OFF` (Release FX)** | Ekor berhenti dramatis 1 tombol di ujung build-up | Cek fisik `PIFLX4`; pengganti instan selalu aktif: Pad 7–8 `RB Pad FX 1` (`Backspin`/`Echo Out`) & Pad 4/8 `RB Pad FX 2` |
| 3 | `B21` | 🟠 | **`CUE/LOOP CALL ◀ / ▶` (Memory Cue)** | Lompat antar Memory Cue sebelum masuk mix (tanpa memicu Hot Cue) | Saat loop aktif sudah native `1/2X`/`2X`; di luar loop gunakan `goto_cue -1/+1` atau panel `Saved Loops` (**Gate G-D**) |
| 4 | `B22` | 🟠 | **`SHIFT + CUE/LOOP CALL ◀ / ▶` (Save/Del Memory Cue)** | Simpan/hapus Memory Cue langsung dari FLX4 | Gunakan Hot Cue 1–8 (`hotcues` di `page1`) atau `set_cue`/`delete_cue` di POI Editor |
| 5 | `A31` | 🟠 | **Sound Color FX (9 Tipe: `SWEEP` & `GATE/COMP`)** | Karakter tonal filter/sweep & gate/comp DJM khas Pioneer | 7/9 sangat dekat (`Filter`, `Noise`, `Echo`, `Flanger`, `Distortion`, `Reverb`, `Pitch`); untuk `SWEEP`/`GATE`, pakai `Filter` + `Cut` |
| 6 | `A04` | 🟠 | **Smart CFX (8 Preset RB7)** | 1 knob kombo multi-efek (`Phantom Echo`, `Vaporize`, dll.) | Smart CFX native `PIFLX4` / Custom ColorFX di VDJ (kombinasi multi-FX 1 knob, meski nama preset berbeda) |
| 7 | `B26` | 🟠 | **`SMART CFX` & `SHIFT + SMART CFX` (Tombol Fisik)** | Ganti 8 preset Smart CFX langsung dari FLX4 | `PIFLX4` native Smart CFX / siklus Color FX bawaan VDJ |
| 8 | `E06` | 🟠 | **Top Bar: Global Beat FX Strip Permanen** | Melihat FX aktif & divisi beat sekilas tanpa klik panel | Buka rack `Effects` di menu `SELECT` skin `RB7 Performance` (atau lihat status di LED & Pad FX) |
| 9 | `B03` | ⚪ | **`SHIFT + Rotary` (Putar = Waveform Zoom)** | Zoom beatgrid cepat tanpa menyentuh keyboard | Cek fisik `PIFLX4`; pengganti instan: `=` / `-` / `SHIFT+=` di `Keyboard - RB-Style.xml` |
| 10 | `B34` | ⚪ | **`SHIFT + BEAT ◀ / ▶` (BPM Auto / Tap)** | Tap BPM cepat saat beatgrid meleset di live set | Cek fisik `PIFLX4`; pengganti: tombol `TAP` / Beatgrid Editor di skin VDJ |
| 11 | `B27` | ⚪ | **`SHIFT + Channel CUE` (Tap BPM / Quantize)** | Toggle quantize / tap cepat di kanal | Cek fisik `PIFLX4`; pengganti: indikator `[Q]` di skin atau Beatgrid panel |

---

## Prioritas 2 — Dampak SEDANG ke Rasa & Alur Kerja (14 Item)

| # | ID | Status | Fitur RB7 | Kenapa Berpengaruh ke Rasa | Pengganti Terdekat di VDJ 2026 + FLX4 |
|---:|---|---|---|---|---|
| 12 | `B20` | 🟠 | **`SHIFT + RELOOP/EXIT` (Active Loop Otomatis)** | Loop otomatis aktif saat playhead menyentuh penanda | Simpan Saved Loop & aktifkan manual via `RELOOP/EXIT` atau halaman `RB Loops` (`page5`) |
| 13 | `B04` | ⚪ | **`SHIFT + Rotary` (Tekan = Pindah Tree/List)** | Navigasi folder cepat satu tangan dari FLX4 | Cek fisik `PIFLX4`; pengganti: `TAB` / panah keyboard atau klik tree browser |
| 14 | `B06` | 🟠 | **`SHIFT + LOAD 1` (Related Tracks)** | Munculkan lagu cocok secara instan saat bingung pilih lagu | Buka tab `GeniusDJ` / `LiveFeedback` di Sideview browser (atau override 1 baris UI VDJ) |
| 15 | `E11` | 🔴 | **Phrase Analysis Bar (Intro/Verse/Chorus/Outro)** | Membaca struktur lagu secara visual di bawah waveform | Tandai struktur manual memakai Hot Cue warna berbeda (`hotcues` A–H) |
| 16 | `C27` | 🟠 | **Analysis > Phrase Analysis** | Otomatis mendeteksi struktur frasa lagu | Analisis BPM/Key/Stems otomatis VDJ + penandaan Hot Cue warna |
| 17 | `C06` | 🟠 | **Beat Count Countdown ke Memory Cue** | Menghitung mundur bar tepat sebelum drop/vokal masuk | `beatCounterRange=16` di `settings.keep.json` + penanda visual Hot Cue di waveform |
| 18 | `E08` | 🟠 | **Deck Info: `SYNC RATE` & Cue Countdown** | Umpan balik angka sync & countdown bar di deck | BPM, `%` pitch, dan waktu tersisa (`displayTime=left`) di skin `RB7 Performance` |
| 19 | `C08` | 🟠 | **Switch JOG Display (`HOT CUE COUNTDOWN`)** | Tampilan countdown langsung di tengah cincin jog | `$spinner=2` (Needle + Text) di `RB7 Performance.zip` + warna harmonis kolom Key |
| 20 | `C09` | 🟠 | **View > Layout (Phrase/Vocal/PAD Mode Auto)** | Panel layout modular persis menu View RB7 | Menu Layout `RB7 Performance` (`Compact` + `Above` + Rack selector) |
| 21 | `A06` | 🟠 | **Merge FX (MFX 1–4, 4-Layer Sample)** | Transisi genre/BPM ekstrem dalam 1 tombol | Efek native VDJ 2026 **`MergeFX`** (tersedia di daftar FX VDJ, tanpa kustomisasi 4-layer sample) |
| 22 | `C30` | 🔴 | **Extensions > GROOVE CIRCUIT (Drum Swap/Roll/Trans)** | Manipulasi drum loop real-time terpisah dari lagu | Mute Drums via `Stems S.xml` / `Stems R.xml` + putar drum loop di Sampler / Deck 3 |
| 23 | `D07` | 🟠 | **Playlist Palette (4 Tab Playlist Paralel)** | Drag-and-drop cepat antar 4 playlist sekaligus | VDJ **Sideview** (1 panel Sidelist / Automix / Playlist) + `Favorites` di tree |
| 24 | `D12` | 🟠 | **My Tag (Checklist 1-Klik Multi-Kategori)** | Tagging cepat energi/vibe saat persiapan & live | VDJ Tag Editor (`CTRL+I`), kolom `Grouping` / `Comment` + Filter Folder |
| 25 | `F08` | 🟠 | **FLX4 Hardware Settings (Cut Lag mm, Talkover)** | Pengaturan firmware sensitivitas crossfader & mic | `crossfaderHamster` & `touchWheelBackspin` di VDJ; `Cut Lag mm` / `Talkover` diatur 1x via RB7/firmware |

---

## Prioritas 3 — Dampak RENDAH (Efek/Fitur Spesifik & Niche) (9 Item)

| # | ID | Status | Fitur RB7 | Pengganti Terdekat di VDJ 2026 + FLX4 |
|---:|---|---|---|---|
| 26 | `A24` | 🟠 | **Beat FX: `MELODIC`** | Efek musikal VDJ 2026: `Rider`, `Scale Down`, atau `FDR Tone` |
| 27 | `A33` | 🔴 | **Scene FX (di Pad FX)** | Kombinasi `padfx` `Echo Out` / `LFO Filter` / `Riser` di `RB Pad FX 1/2.xml` |
| 28 | `C35` | 🟠 | **ACTIVE CENSOR (Auto-Censor pada rentang POI)** | Sensor manual tahan-lepas via `dump while_pressed` (`S` / `J` di `Keyboard - RB-Style.xml`) |
| 29 | `D05` | 🟠 | **Track Suggestion (Era / Mood / Association)** | VDJ `LiveFeedback` / `GeniusDJ` di Sideview browser |
| 30 | `D06` | 🔴 | **Hot Cue Bank Lists (Lintas Lagu)** | Simpan potongan/sample ke VDJ Sampler Bank (unlimited banks) |
| 31 | `B46` | 🔴 | **Pad Mode Extra: Sequencer (P1–P8)** | `slicer 1..8`, `dump`, `sampler_load_to_deck` tersedia; untuk pola rekaman pakai `sampler_rec` |
| 32 | `C32` | 🔴 | **Sequencer (P1–P8 Pattern Recorder)** | Rekam loop manual via `sampler_rec` / `sampler_start_rec` |
| 33 | `E07` | 🟠 | **Top Bar: Mode Switcher (`EXPORT` / `LIGHTING`)** | Menu Layout VDJ (`Compact`/`Full`) & Lighting/DMX di Settings |
| 34 | `C03` | 🔴 | **View > Hide Title / Artist / Artwork (Privacy)** | Sembunyikan kolom di header browser VDJ atau tutup via overlay OBS |

---

## Prioritas 4 — Ekosistem / Non-Gameplay (5 Item)

| # | ID | Status | Fitur RB7 | Pengganti Terdekat di VDJ 2026 + FLX4 |
|---:|---|---|---|---|
| 35 | `C41` | 🟠 | **Playlist Menu > Export to USB CDJ** | VDJ `Filter Folder` = Intelligent Playlist; untuk USB CDJ gunakan Rekordbox 7 Free (Export Mode) |
| 36 | `C42` | 🔴 | **Device / Export Mode (PRO DJ LINK / CDJ Sync)** | Gunakan Rekordbox 7 Free (Export Mode) khusus saat menyiapkan USB CDJ/XDJ |
| 37 | `D16` | 🔴 | **Streaming: Apple Music** | VDJ mendukung Beatport, Beatsource, TIDAL, SoundCloud, Deezer (tanpa Apple Music) |
| 38 | `C26` | 🔴 | **Advanced > Cloud Library Sync (Dropbox/GDrive RB)** | Profil portable Git (`vdj-rekordbox7-flx4`) + backup otomatis `C:\Users\Gram\Documents\VDJ-Backups\` |
| 39 | `C43` | 🔴 | **My Page / Plan / AlphaTheta Subscription** | Lisensi VirtualDJ Pro Infinity (terpisah, tidak memerlukan langganan RB7) |
