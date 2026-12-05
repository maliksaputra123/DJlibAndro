# Spesifikasi Visual Skin: `RB7 Performance` (`RB7_SKIN_SPEC.md`)

Disusun dari pengukuran langsung screenshot resmi **rekordbox 7.3.0** pada [reference/rekordbox_ui/](file:///d:/rekord%20to%20vdj/reference/rekordbox_ui/SOURCES.md) dan inspeksi struktur `skin.xml` di [RB7 Performance.zip](file:///d:/rekord%20to%20vdj/files/Skins/RB7%20Performance.zip) (turunan sah `Default:Performance` Atomix Productions).

> **Prinsip legal & performa:** Tidak menyalin gambar, ikon, logo, atau font milik Rekordbox. Memakai `Arial` / font bawaan sistem Windows dan elemen vektor/bitmap milik skin VirtualDJ (`gfx-pro.png`), tanpa blur/bayangan berat agar FPS tetap aman di **Intel Iris Xe** (target ≥ 26–30 FPS, `skinFPS=30`).

---

## 1. Palet Warna Rekordbox 7 (Ekstraksi dari Screenshot Resmi)

Dari sampling piksel screenshot `01_performance_full_rb730_p127.png`, `03_track_info_panel_rb730_p130.png`, `04_jog_panel_rb730_p131.png`, `07_effect_panel_single_rb730_p142.png`, dan `10_waveform_enlarged_rb730_p148.png`:

| Peran Elemen | Hex RB7 Target | Variabel `skin.xml` yang Disamakan | Catatan |
|---|---|---|---|
| **Latar Utama / Canvas** | `#0E0F11` – `#141517` | `background`, `darker`, `dark` | Jauh lebih gelap & bersih dibanding abu-abu bawaan `#36373A` |
| **Latar Waveform & Browser** | `#08090B` – `#0D0E10` | `waveformbackground`, `browserback`, `display` | Kontras tinggi agar waveform 3-band & baris teks jelas |
| **Panel Deck / Mixer / Pads** | `#18191C` – `#1E2024` | `background2`, `mixerbackground`, `faderbackground`, `jogwheelbackground`, `decktabs` | Panel datar khas RB7 |
| **Tombol Mati / Border** | `#25272B` / `#2E3035` | `buttonoff`, `bordercolor`, `bordercolor2`, `bordercolor3`, `deckinfolines` | Garis tipis 1px tegas, tanpa efek 3D |
| **Top Bar Global** | `#121316` | `topmenu`, `vubackground` | Gelap menyatu dengan strip waveform |
| **Aksen Aktif Utama (RB7 Cyan/Blue)** | `#0099FF` / `#1988E0` | `deckcolor` (Deck 1 `#1A8FE3`), `buttonon`, `knobfillon`, `faderinon` | RB7 memakai biru/cyan untuk Sync, Beat FX aktif, active deck & pad FX |
| **Aksen Deck 2 / Cue / Alert (RB7 Orange-Red)** | `#E85A1B` / `#D83B2D` | `deckcolor` (Deck 2 `#D84A2A`), tombol `MASTER` / `CUE` / `MT` | RB7 memakai oranye/merah untuk Cue, Master Tempo aktif, Master tag |
| **Teks Utama & Subjudul** | `#EAECEF` / `#9AA0A6` / `#666B73` | `white`, `title`, `artist`, `textbright`, `textoff`, `textdark` | Judul putih terang, artis abu-abu netral |
| **Browser Baris Selang-Seling & Terpilih** | `#0F1012` / `#16181B` / `#1C3D5A` | `browserstripe` (`#15171A`), `browserover` (`#1D2025`), `browser_selected` (`#193B57`) | Highlight baris terpilih biru gelap khas RB7 |
| **Waveform 3-Band / RGB** | Low `#0050E8` / `#1878B8`, Mid `#D87800` / `#C08020`, High `#E8F0FF` | `waveUseFrequency=yes`, `coloredWaveforms=neutral`, `colorbass`/`colormed`/`colorhigh` | Mengandalkan mesin frekuensi `waveUseFrequency=yes` VDJ + warna overview selaras |

---

## 2. Tata Letak & Proporsi Area (`1920x1080`, mode default `Compact` / `$decklayout=0` + `$waveformpos=0`)

Susunan vertikal **2-Deck Horizontal** pada screenshot resmi `01_performance_full_rb730_p127.png` & `02_player_panel_rb730_p128.png`:

1. **Global Top Bar (`y=0..43`, tinggi ~4% layar):**
   - Kiri: Judul skin/layout (`PERFORMANCE`), menu Layout, menu Rack (`Effects / Mixer / Video / Record`), link status.
   - Kanan: Master level bar, CPU/Audio meter, jam digital, tombol Settings.
2. **Enlarged Waveform Panel (`y=44..217`, tinggi ~16% layar, full-width 1920px):**
   - Deck 1 dan Deck 2 **bertumpuk penuh selebar layar** (`$waveformpos=0`, Above), playhead putih/merah di tengah (`x=960`), gridline vertikal aktif (`showGridLines=yes`), marker Hot Cue berwarna + huruf/nomor, region loop hijau/oranye.
3. **Player & Center Mixer Zone (`y=218..559`, tinggi ~31.5% layar):**
   - **Deck Info & Overview Bar** (atas masing-masing deck kiri/kanan): Artwork, Title (tebal putih) + Artist (abu-abu), Original/Current BPM, Key (`Musical` / `Harmonic`), Remaining (`-mm:ss.d`) & Elapsed time, tombol `SYNC` & `MASTER` jelas, plus **Overview Waveform (full track)** membentang penuh di atas pad/jog!
   - **Performance Pads (8 pad, 2 baris x 4 kolom)** di sisi luar (kiri untuk Deck 1, kanan untuk Deck 2) dengan tab mode jelas (`HOTCUES`, `RB PAD FX 1`, `STEMS R` / `STEMS S`, `KEYCUE`), warna LED per mode (hijau/biru/oranye/ungu), nama pad terbaca jelas.
   - **Jog Panel & Tempo Slider** di sisi dalam dekat mixer: cincin jog gelap dengan indikator rotasi & posisi Cue merah, BPM besar di tengah cincin (mode `$spinner=1` / `$spinner=2`), `%` tempo & rentang (`±6%`), indikator `VINYL`, `SLIP`, `Q` (Quantize), `MT` (Master Tempo), tombol `CUE` & `PLAY/PAUSE` & `SYNC`.
   - **Center Mixer** (`x=799..1121`, lebar ~322px): per kanal memuat `GAIN/TRIM`, `HIGH`, `MID`, `LOW`, `FILTER (CFX)`, tombol `CUE` (PFL), Level Meter vertikal segmen hijau-oranye-merah, Channel Fader, Headphone `MIX`/`LEVEL`, dan Crossfader di bawah.
4. **Browser Panel (`y=560..1075`, tinggi ~48% layar):**
   - Pohon folder/playlist (`Folders`) di kiri (~18% lebar), daftar lagu (`Track List`) lebar di tengah-kanan dengan baris rapi (`browserPadding=Small`), pencarian di atas tabel, kolom ala RB7.

---

## 3. Opsi Layout yang Dipertahankan di Menu Skin

- **Color Scheme:** `RB7 Dark` (default baru `#0E0F11`/`#141517`), tetap menyediakan `Contrast`, `Dark Mode`, `Daylight` bawaan.
- **Deck Layout:** `Compact` (default, browser luas ala RB7), `Full` (jog lebih besar), `Small` (browser maksimal).
- **Waveform Position:** `Above` (default bertumpuk di atas ala RB7 2-Deck Horizontal), `Below`.
- **Racks (`SELECT`):** `Effects` (bisa dinyalakan di atas deck/browser saat ingin melihat panel Beat FX seperti RB7 bar atas), `Mixer`, `Record`, `Video`.

---

## 4. Target Verifikasi Visual & Performa (Fase K2)

1. Edit `skin.xml` pada salinan `RB7 Performance.zip` + perbarui default `oninit` / `VDJScriptGlobalVariables` (`$colorscheme=0` memakai palet RB7 Dark baru, `$waveformpos=0`, `$decklayout=0`, `$spinner=2` Needle+Text ala RB7 platter!).
2. Buka VirtualDJ via PowerShell, ambil screenshot ke `reference/vdj_now/`, tutup graceful, bandingkan berdampingan dengan `01_performance_full_rb730_p127.png` & `02_player_panel_rb730_p128.png` (maksimal 3 putaran).
3. Cek `systemreport_session.txt` / log FPS untuk memastikan tidak turun di bawah baseline (`26 fps`).
