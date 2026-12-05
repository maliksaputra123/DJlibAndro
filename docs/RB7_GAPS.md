# Daftar Keterbatasan Jujur: Yang Tidak Bisa Disamakan 1:1 (`RB7_GAPS.md`)

Dokumen ini mencatat secara jujur fitur/perilaku **Rekordbox 7** yang **TIDAK BISA** atau hanya bisa **PARSIAL** ditiru di **VirtualDJ 2026 build 9644** dengan **DDJ-FLX4**, beserta alasannya dan alternatif terdekatnya.

---

## 1. Tidak Bisa Disamakan (Batas Arsitektur VirtualDJ)

| Fitur Rekordbox 7 | Mengapa Tidak Bisa di VirtualDJ | Alternatif Terdekat di VirtualDJ |
|---|---|---|
| **Memory Cue & Memory Loop Terpisah (`10` slot terpisah dari Hot Cue `A–P`)** | VirtualDJ hanya memiliki **satu pool** `cue 1..57` yang dipakai bersama antara Hot Cue dan Cue Points, ditambah slot `Saved Loops` (`loop_save` / `loop_load`). Tidak ada tabel "Memory Cue" terpisah yang dipanggil oleh `CUE/LOOP CALL < >` tanpa menyentuh Hot Cue. | Pertahankan fungsi bawaan FLX4 pada **`CUE/LOOP CALL < >`** yaitu **Saved Loops** (`loop_load`), atau pakai `goto_cue -1/+1` bila tidak masalah berbagi nomor dengan Hot Cue. |
| **8 Preset Macro `Smart CFX` Persis Rekordbox** (*Phantom Echo, Reflect Echo, Mobius Echo, Vaporize, Noise Chopper, Cyber Jet, Cyber Pitch, Twister*) | Preset macro tersebut adalah DSP komposit milik AlphaTheta/rekordbox. VirtualDJ memiliki mesin `Smart Color FX` (`smart` mode pada `colorfx`) sendiri, tetapi nama & kombinasi 8 presetnya berbeda. | Gunakan tombol `SMART CFX` bawaan `PIFLX4` (mengaktifkan `Smart Color FX` VDJ) serta `filter_selectcolorfx` (`Filter`, `Sweep`, `Noise`, `Echo`, `Flanger`, `Reverb`). |
| **`Phrase Analysis` (Intro / Verse / Chorus / Bridge) & `Mix Point Link`** | VirtualDJ 2026 tidak memiliki database/analisis frasa lagu berwarna ala Rekordbox (*Verse/Chorus/Bridge*) maupun panel auto-mixing `Mix Point Link`. | Gunakan garis bar beatgrid (`showGridLines=yes`), penanda Cue berwarna (`cue_color`), dan `beatCounterRange=16` di skin. |
| **`Groove Circuit` (Drum Swap / Drum Capture) & `Active Censor` Otomatis** | Fitur khusus Rekordbox 7 (`rb7_manual` hal. 139, 144) tanpa mesin padanan langsung yang sama di skin/pad VDJ. | Untuk live drum/stem mute & stem FX, gunakan halaman pad **`Stems S`** & **`Stems R`** yang sudah terpasang. |
| **`Intelligent Cue Creation` (Auto Cue berbasis riwayat pola user)** | Fitur machine-learning khusus Rekordbox 7. | VirtualDJ memiliki `autoCue=skip silence` (awal audio) dan deteksi beatgrid otomatis. |
| **`Release FX` (Echo/Vinyl Brake/Backspin yang otomatis mematikan seluruh Beat FX & CFX sekaligus dalam 1 tombol pad)** | Di VirtualDJ `Pad FX`, `padfx_single` mematikan `padfx` lain saat ditekan, namun tidak otomatis mematikan `Beat FX` di slot rack sekaligus mereset `Color FX` knob fisik FLX4. | Gunakan `padfx_single` pada slot `[R]` (`RB Pad FX 1` Pad 7 & 8) untuk mematikan sesama Pad FX, dan matikan Beat FX manual via tombol `BEAT FX ON/OFF`. |
| **16 Hot Cue (A–P) di layar sekaligus** | VDJ mendukung banyak cue (`1..57`), tetapi halaman `hotcues` standar dan hardware FLX4 hanya menampilkan 8 pad per halaman. | 8 Hot Cue (`1–8`) aktif di `HOT CUE`, sisanya tetap bisa diakses lewat daftar POI/Cue VDJ. |

---

## 2. Terkendala Salinan Mapper FLX4 (Butuh Langkah UI User)

Sesuai aturan proyek: **mapping bawaan `PIFLX4` terenkripsi di dalam VirtualDJ dan dilarang keras membuat mapper FLX4 dari nol (`PIFLX4 - RB-Style` dari nol menyebabkan FLX4 mati total).**

Perilaku tombol fisik FLX4 di bawah ini hanya bisa diverifikasi/diubah jika mapping bawaan berbeda saat tes fisik, dan perubahannya **wajib** dimulai dari langkah UI user menyalin mapping bawaan di `Settings → Controllers` (lihat `docs/TODO_SAYA.md`):
- Mengubah perilaku `SHIFT + PLAY` (bila di `PIFLX4` bawaan tidak sama persis dengan Stutter dari temporary cue).
- Mengubah daftar rentang `SHIFT + SYNC` agar tepat `6%, 10%, 16%, 100%` (`pitch_range "6,10,16,100" +1`).
- Menambahkan tombol `SLIP` atau `VINYL` toggle di tombol shift FLX4 jika belum ada di mapping bawaan `PIFLX4`.
- Mengganti urutan `FX SELECT` atau memaksa perilaku `smart_fader` / `fake_master` pada `MASTER LEVEL` (Skenario B speaker laptop).

---

## 3. Batas Shortcut Keyboard (`rb7_shortcuts.pdf` vs `Keyboard - RB-Style.xml`)

- Shortcut **Memory Cue** (`R`, `T`, `SHIFT+R`, `SHIFT+T`, `O`, `P`, `SHIFT+O`, `SHIFT+P`) di Rekordbox 7 tidak punya Memory Cue terpisah di VDJ; di `Keyboard - RB-Style.xml` dibiarkan kosong agar tidak bentrok dengan pengetikan pencarian atau salah menimpa Hot Cue.
- Shortcut **Fine Beatgrid Shift** (`ALT+2/3/4/7/8/9`, `ALT+W/E/U/I`) dan **`ALT+G` / `ALT+;` (Grid Panel)**: VDJ tidak memiliki verb geser grid 1ms langsung per shortcut seperti Rekordbox Grid Edit; penyuntingan beatgrid tetap lewat UI **POI/Beatgrid Editor**.
- Tombol literal `;` dan `:` pada Windows keyboard layout kadang berbeda penamaan key-nya di parser VDJ (`OEM_1` vs `;`) dan ditandai `# UNVERIFIED` hingga diuji di VDJ.
