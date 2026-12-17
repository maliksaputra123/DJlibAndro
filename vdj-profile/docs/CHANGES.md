# Catatan Perubahan Konfigurasi (`CHANGES.md`)

Seluruh perubahan bersifat portable di [settings.keep.json](file:///d:/rekord%20to%20vdj/settings/settings.keep.json) dan dapat dikembalikan ke kondisi sebelum Fase G lewat `scripts\Rollback-VDJProfile.ps1` dari backup `C:\Users\Gram\Documents\VDJ-Backups\2026-12-06_0625_pre_phaseG` (atau backup awal `2026-12-06_0422`).

---

## 1. Perubahan Setting (`settings.xml` — Fase B–L)

| Grup / Tag | Sebelum | Sesudah | Keputusan / Fase |
|---|---|---|---|
| `controllers/<controllersCustomization>` | `PIFLX4=PIFLX4 - RB-Style` *(sempat mematikan FLX4)* | **`KEYBOARD=Keyboard - RB-Style`**, **`PIFLX4` factory default** | **D11 (Fase I):** Dihapus `PIFLX4 - RB-Style` dari nol agar mapping bawaan terenkripsi FLX4 aktif penuh. |
| `controls/<padsPagesChanged>` | `PIFLX4-page2=Stems S...` *(asumsi awal)* | **Pertahankan hasil tes FLX4 user:** `page7=Stems S`, `page6/3/0=Stems R`, `page1=hotcues`, `page2=RB Pad FX 1`, `page4=keycue`, `page5=RB Loops` | **D12 (Fase I):** Mempertahankan indeks yang sudah berhasil dites fisik oleh user. |
| `controls/<pitchRange>` | `12.0` | **`6.0`** (`±6%`) | **D2 (Fase I):** Default Tempo Range Rekordbox 7 & FLX4. |
| `controls/<hotcueMode>` | `play` *(belum diputuskan)* | **`play`** *(resmi diputuskan)* | **D1 (Fase I):** Sama dengan `Gate Cue` OFF default RB7. |
| `automation/<quantizeScratch>` | `yes` | **`no`** | **D8 (Fase I):** Scratch jog bebas tanpa snap paksa ala RB7. |
| `options/<loadSecurity>` | `on` | **`silent`** | **D9 (Fase I):** Menyamakan `[Eject/Load Lock] = Lock` RB7 tanpa popup modal. |
| `audio/<fxProcessing>` | `Post-fader` | **`Post-fader`** | **D13 (Fase J):** Menjaga ekor Echo/Reverb saat fader turun. |
| `controls/<effects>`, `<pluginBanks>`, `<fxLists>`, `<fxListsCurrent>` | `Reverb,Loop Out,Wahwah` / `Default` | **`Echo,Flanger,Reverb\|Echo,Delay,Reverb`**, **`RB7 Beat FX`** list utama | **D13 (Fase J):** Menyamakan slot & urutan seleksi Beat FX dengan Rekordbox 7. |
| `controls/<crossfaderCurve>` | `Scratch` (`0.99`) | **`0.5`** (Equal Power) | **D7 (Fase K):** Kurva tengah halus default RB7. |
| `automation/<autoHeadphones>` & `pflOnSelect` | `always` / `yes` | **`no`** / **`no`** | **D10 (Fase K):** Headphone hanya pindah lewat tombol `CUE` mixer. |
| `skins/<keyDisplay>` | `Harmonic` *(belum diputuskan)* | **`Musical`** (`Am`, `Em`) | **D3 (Fase K):** Menyamakan format `Classic` default Rekordbox 7. |
| `browser/<browserBPMDigits>` & `tags/<getRatingFromTags>` | `1` / `no` | **`2`** / **`yes`** | **D4 (Fase K):** Tampilan BPM 2 desimal (`118.99`) & baca rating tag. |
| `browser/<browserColumns>` | `titl,arti,mix,leng,bpm,key,wave` | **`wave,alba,titl,arti,albu,genr,bpm,rati,leng,key,comm`** | **D4 (Fase K):** Menyamakan urutan kolom browser Rekordbox 7 (`file`, `file(play)`, `file(virt)`). |
| `skins/<skin>`, `skinPanels`, `options/VDJScriptGlobalVariables` | Salinan polos `Default:Performance` | **`RB7 Performance`** (RB7 Dark, `$spinner=2`, `@padfavorite_deck1/2`, `@loopdefault_deck1/2`, `showTipOfTheDay=no`) | **D15 (Fase K2):** Restyle penuh tanpa menyalin aset proprietary. |

---

## 2. Perubahan File Pad, Mapper & Skin

- **[Keyboard - RB-Style.xml](file:///d:/rekord%20to%20vdj/files/Mappers/Keyboard%20-%20RB-Style.xml):** Memperbaiki arah terbalik `W/E` & `U/I` (`W/U` = `pitch_bend -2%`, `E/I` = `pitch_bend +2%`), menambah loop halve/double/auto (`SHIFT+D/G/F/K/;/L`), beat loop (`CTRL+1..0`), sampler (`X/C/V/B` + `SHIFT`), zoom (`=`/`-`/`SHIFT+=`), `CTRL+L` (`browser_gotofolder`), `CTRL+SHIFT+L` (`sidelist`), `CTRL+RETURN` (`record`) → total `93` mapping.
- **[RB Pad FX 1.xml](file:///d:/rekord%20to%20vdj/files/Pads/RB%20Pad%20FX%201.xml):** Disamakan dengan 8 slot Bank 1 `rb7_manual` hal. 134 (`Sweep 75%`, `Echo 1/1`, `Slip Loop 1/4`, `Delay 1/1`, `Slip Loop 1/2`, `Filter LFO 4/1`, `[R] Backspin 1/1`, `[R] Echo Out 1/8`) dengan mode momentary `while_pressed` & `padfx_single` untuk Release FX.
- **[Stems R.xml](file:///d:/rekord%20to%20vdj/files/Pads/Stems%20R.xml):** Mengganti placeholder Pad 1 & Pad 5 sesuai keputusan D5 (`Slot 4` = `FX Delay 1bt`, `Slot 8` = `FX Echo Out 1/8`, `while_pressed`); Pad 2–4, Pad 6–8, & Shift Pad tetap dipertahankan.
- **[Stems S.xml](file:///d:/rekord%20to%20vdj/files/Pads/Stems%20S.xml):** Dipertahankan utuh sesuai permintaan user.
- **[RB7 Performance.zip](file:///d:/rekord%20to%20vdj/files/Skins/RB7%20Performance.zip):** Diiterasi 3 putaran visual ([01_vdj_before.png](file:///d:/rekord%20to%20vdj/reference/vdj_now/01_vdj_before.png) → [04_vdj_round3_final.png](file:///d:/rekord%20to%20vdj/reference/vdj_now/04_vdj_round3_final.png)).

---

## 3. Koreksi Profil Otonom (Fase P1 — Bagian 4 Mandat User)

Backup otomatis sebelum import P1: `Documents\VDJ-Backups\2026-12-12_175825`.

| Grup / Tag | Sebelum (Tahap A) | Sesudah (P1) | Alasan (Bagian 4) |
|---|---|---|---|
| `controls/crossfaderCurve` | `Full` | **`Scratch`** (`modified="yes"`) | Membatalkan perubahan Tahap A; sesuai preferensi pilihan user. |
| `skins/keyDisplay` | `Musical` | **`Harmonic`** (`modified="yes"`) | Membatalkan perubahan Tahap A; sesuai preferensi pilihan user (`1A`/`2A`). |
| `controls/pitchRange` | `6.0` | **`12.0`** (`modified="yes"`) | Membatalkan perubahan Tahap A; sesuai preferensi pilihan user (`±12%`). |
| `skins/rhythmZoom` | `0.218750` (live sempat `0.250`) | **`0.218750`** (`modified="yes"`) | Disinkronkan kembali ke nilai pilihan user. |
| `browser/historyDelay` | *(belum dikelola, live `45`)* | **`60`** (`modified="yes"`) | Menyamakan ambang masuk History dengan aturan 1 menit Rekordbox 7. |
| `audio/equalizerFrequencySpread` | `Default` | **`Default`** | User memakai EQ biasa, bukan ISOLATOR. |
| `skins/coloredWaveformsDynamicStems` | `no` (`modified="yes"`) | **`no`** (`modified="yes"`) | Tetap menampilkan waveform asli saat stem di-mute. |
| `tags/useKeyFromTag` | *(belum dikelola)* | **`no`** (`modified="yes"`) | Dikelola eksplisit sesuai pilihan user. |
| `tags/setTagsAuto` | *(belum dikelola)* | **`no`** (`modified="yes"`) | Penjaga keamanan: memastikan VirtualDJ tidak pernah menulis tag ke file musik user. |
| `performance/stemsRealtimeSeparation` | `Prepared` (`modified=null`, sempat ditimpa VDJ jadi `Always`) | **`Prepared`** (`modified="yes"`) | Ditandai `modified="yes"` agar tidak ditimpa balik ke `Always` saat VirtualDJ ditutup. |
| `automation/autoBPMMatch` | `no` (`modified=null`) | **`smart`** (`modified="yes"`) | Mengikuti nilai live sesuai mandat Bagian 4. |
| `skins/skin` | `RB7 Performance` | **`RB7 Performance:skin`** (`modified="yes"`) | Menyamakan format exact yang ditulis VirtualDJ saat tutup agar 0 selisih saat read-back. |
| `controls/effects` & `controls/loopDefault` | Dikelola di `settings.keep.json` | **Dihapus dari profil portabel** | **Alasan:** Kedua kunci ini merupakan kondisi sesi aktif (*session state*) yang selalu berubah setiap kali DJ memilih efek atau mengubah ukuran loop di sesi berjalan, sehingga selalu menimbulkan selisih palsu (*drift*) terhadap profil portabel. |
| `controllers/PIFLX4-FaderStartStop`, `options/showTipOfTheDay` | `modified=null` | **`modified="yes"`** | Melindungi nilai yang diinginkan dari penimpaan otomatis VirtualDJ saat ditutup. |

