# Peta Pad & Mode Pioneer DDJ-FLX4 (`PIFLX4`)

Dokumen ini memetakan seluruh mode pad DDJ-FLX4 di VirtualDJ 2026 (`build 9644`) setelah menerapkan profil **Rekordbox 7** + dua layout Stems (**Layout S** & **Layout R**).

> **Penting:** Penugasan halaman dilakukan melalui `<padsPagesChanged>` di `settings.xml` + file XML di `Pads\`, menggunakan **mapping bawaan pabrik `PIFLX4`** (file `PIFLX4 - RB-Style.xml` dari nol **dihapus** pada Fase I karena menyebabkan FLX4 tidak merespons). Indeks slot di bawah mencerminkan hasil tes fisik FLX4 yang aktif di `settings.xml`.

---

## 1. Ringkasan 8 Mode Pad FLX4 (Aktif Setelah Fase J)

| Slot `padsPagesChanged` | Halaman Aktif Target | Keterangan | Status Verifikasi |
|---|---|---|---|
| `PIFLX4-page1` | **`hotcues`** (bawaan VDJ) | `HOT CUE` (1–8 + `SHIFT` hapus) | Aktif di `settings.xml` hasil tes user |
| `PIFLX4-page2` | **`RB Pad FX 1`** ([RB Pad FX 1.xml](file:///d:/rekord%20to%20vdj/files/Pads/RB%20Pad%20FX%201.xml)) | 8 Pad FX momentary (`while_pressed`) sesuai RB7 hal. 134 | Terverifikasi `English.xml` & `rb7_manual` |
| `PIFLX4-page7` *(+ `page3`/`page0`)* | **`Stems S`** & **`Stems R`** | Layout S (`Stems S`) & Layout R (`Stems R`) dipertahankan utuh | Sudah dites fisik oleh user (`Stems S` & `Stems R`) |
| `PIFLX4-page4` | **`keycue`** (bawaan VDJ) | Keyboard mode | Aktif di `settings.xml` |
| `PIFLX4-page5` | **`RB Loops`** ([RB Loops.xml](file:///d:/rekord%20to%20vdj/files/Pads/RB%20Loops.xml)) | Auto Loops / Loop Roll | Aktif di `settings.xml` |
| `PIFLX4-page6` | **`Stems R`** ([Stems R.xml](file:///d:/rekord%20to%20vdj/files/Pads/Stems%20R.xml)) | Pad 1 & 5 diperbarui ke Slot 4 (`Delay 1bt`) & Slot 8 (`Echo Out 1/8`) | Pad 1 & 5 `# UNVERIFIED` tes fisik |

---

## 2. Layout S (`Stems S`) — Mode `BEAT JUMP` (Tanpa Shift)

File: [Stems S.xml](file:///d:/rekord%20to%20vdj/files/Pads/Stems%20S.xml) — meniru layout Serato Stems pada [stems_pad_reference.png](file:///d:/rekord%20to%20vdj/reference/serato/stems_pad_reference.png) dan mempertahankan logika [Stems Pad FX.xml](file:///C:/Users/Gram/Documents/VDJ-Backups/2026-12-06_0422/Pads/Stems%20Pad%20FX.xml) dengan perbaikan bug LED/parameter pada `<pad7>`.

| Pad | MIDI Ref D1 / D2 | Normal (Tekan) | Shift + Pad | LED Layar / FLX4 |
|---|---|---|---|---|
| **1** | `9720` / `9920` | `Vocal`: `stem_pad 'vocal'` *(+ reset Vocal Echo bila aktif)* | `stem_pad isolate 'vocal'` | `#006aff` / ON saat aktif |
| **2** | `9721` / `9921` | `Melody`: `stem_pad 'instru'` *(+ isolasi bila FX MeloRhythm aktif)* | `stem_pad isolate 'instru'` | `#006aff` / ON saat aktif |
| **3** | `9722` / `9922` | `Bass`: `stem_pad 'bass'` *(+ isolasi bila FX MeloRhythm aktif)* | `stem_pad isolate 'bass'` | `#006aff` / ON saat aktif |
| **4** | `9723` / `9923` | `Drums`: `stem_pad 'rhythm'` (`kick+hihat`) | `stem_pad isolate 'rhythm'` | `#006aff` / ON saat aktif |
| **5** | `9724` / `9924` | `Vocal Echo`: `padfx 'echo out' 72% 1bt 50% 0% 'stemfx:vocal'` | — | `orange` / ON saat aktif |
| **6** | `9725` / `9925` | `Inst. Echo`: `padfx 'echo out' 72% 1bt 50% 0% 'stemfx:MeloRhythm'` | — | `orange` / ON saat aktif |
| **7** | `9726` / `9926` | `Inst. Braker`: `padfx 'vinylbrake' 60% 2bt 50% 50% 'BPF:off' 'stemfx:MeloRhythm'` *(bug `'BFP:off'` & argumen ke-4 diperbaiki)* | — | `orange` / ON saat aktif |
| **8** | `9727` / `9927` | `Drums Echo`: `padfx 'echo out' 80% 1bt 50% 0% 'stemfx:rhythm'` | — | `orange` / ON saat aktif |

---

## 3. Layout R (`Stems R`) — Mode `SHIFT + BEAT JUMP` (`BEAT LOOP`)

File: [Stems R.xml](file:///d:/rekord%20to%20vdj/files/Pads/Stems%20R.xml) — posisi pad 1–8 mengikuti tepat tata letak pada [stem_ultimate.csv](file:///d:/rekord%20to%20vdj/reference/rekordbox/stem_ultimate.csv).

| Pad | Padanan CSV (`stem_ultimate.csv`) | Normal (Tekan) | Shift + Pad | Status Verifikasi |
|---|---|---|---|---|
| **1** | `PAD4_PadFx1` (`9720`/`9920` di CSV) | `FX Delay 1bt`: `padfx 'delay' 50% 1bt while_pressed` *(Slot 4 RB7 hal. 134)* | `stem_pad 'acapella'` | Verb terverifikasi (`Keputusan D5`) |
| **2** | `ActivePartVocal` (`9721`/`9921`) | `stem_pad 'vocal'` | `stem_pad isolate 'vocal'` | Terverifikasi `English.xml` |
| **3** | `ActivePartInst` (`9722`/`9922`) | `stem_pad 'melody'` (`Instru+Bass`) | `stem_pad isolate 'melody'` | `# UNVERIFIED` query LED `'melody'` (fallback `mute_stem 'melody'`) |
| **4** | `ActivePartDrums` (`9723`/`9923`) | `stem_pad 'rhythm'` (`Kick+HiHat`) | `stem_pad isolate 'rhythm'` | Terverifikasi `English.xml` |
| **5** | `PAD8_PadFx1` (`9724`/`9924` di CSV) | `FX Echo Out 1/8`: `padfx_single 'echo out' 72% 0.125bt 50% 0% while_pressed` *(Slot 8 RB7 hal. 134)* | `stem_pad 'instrumental'` | Verb terverifikasi (`Keputusan D5`) |
| **6** | `FXPartSelectVocalOn` (`9725`/`9925`) | `effect_stems 'vocal'` | `effect_stems off` | `# UNVERIFIED` (tes Beat FX FLX4 vs `effect_arm_stem 'Vocal'`) |
| **7** | `FXPartSelectInstOn` (`9726`/`9926`) | `effect_stems 'melody'` | — | `# UNVERIFIED` (alternatif `effect_arm_stem 'Instru+Bass'`) |
| **8** | `FXPartSelectDrumsOn` (`9727`/`9927`) | `effect_stems 'rhythm'` | — | `# UNVERIFIED` (alternatif `effect_arm_stem 'HiHat+Kick'`) |

---

## 4. Mode Pad Lainnya (Sesuai Keputusan #4 Opsi A)

- **`HOT CUE` (`page0`):** `hot_cue 1..8` | Shift + Pad = `delete_cue 1..8` (bawaan `hotcues`).
- **`PAD FX 1` (`page1`):** `Echo Out`, `Echo`, `Reverb`, `Cut`, `Flanger`, `Wahwah`, `Backspin`, `Vinyl Brake` ([RB Pad FX 1.xml](file:///d:/rekord%20to%20vdj/files/Pads/RB%20Pad%20FX%201.xml)).
- **`SAMPLER` (`page3`):** `sampler_pad 1..8` | Shift + Pad = `sampler_pad_shift 1..8` (bawaan `Sampler`).
- **`KEYBOARD` (`SHIFT + HOT CUE`, `page4`):** `keycue_pad 1..8` (bawaan `keycue`).
- **`PAD FX 2` (`SHIFT + PAD FX 1`, `page5`):** `loop_pad 1..8` ([RB Loops.xml](file:///d:/rekord%20to%20vdj/files/Pads/RB%20Loops.xml)) agar fungsi Auto Loop tetap mudah diakses.
- **`KEY SHIFT` (`SHIFT + SAMPLER`, `page7`):** `key_move -4..-1` (Pad 1–4) dan `key_move +1..+4` (Pad 5–8), Shift + Pad 1/8 = `key_move 0` ([RB Key Shift.xml](file:///d:/rekord%20to%20vdj/files/Pads/RB%20Key%20Shift.xml)).

---

## 5. Kontrol Non-Pad & Catatan `CUE/LOOP CALL < >` (Keputusan 6f)

- **Keputusan 6f (`CUE/LOOP CALL < >`):** Setelah memverifikasi seluruh daftar action `English.xml` VDJ 2026 b9644, VirtualDJ **tidak memiliki sistem Memory Cue terpisah** dari Cue Points (`1..8` dipakai bersama Hot Cue). Oleh karena itu, perilaku **`CUE/LOOP CALL < >` bawaan FLX4 (Saved Loops)** dipertahankan agar tidak menimpa slot Hot Cue.
- **Indikator Layout Aktif:** Di layar skin tampil nama halaman (`Stems S` vs `Stems R`) dan warna pad; di hardware FLX4 (LED amber tunggal), baris atas Layout S menyala 4 pad (`1–4`), sedangkan baris atas Layout R menyala 3 pad (`2–4`).

---

## 6. Cadangan (Fallback) Jika Indeks `padsPagesChanged` Meleset

1. **Cara Tercepat (Parameter `padsPagesChanged`):** Jalankan `scripts\Set-FLX4PageIndex.ps1 -StemsSPage <N> -StemsRPage <M>` saat VirtualDJ tertutup (otomatis memperbarui `settings/settings.keep.json`, membuat backup, dan menulis ke `settings.xml`).
2. **Fallback Salinan Mapper UI (Hanya Jika Indeks `padsPagesChanged` Tetap Tidak Cocok):** Jangan membuat mapper FLX4 dari nol. Ikuti panduan membuat salinan mapping bawaan `PIFLX4` lewat `Settings → Controllers` di [TODO_SAYA.md](file:///d:/rekord%20to%20vdj/docs/TODO_SAYA.md), lalu ubah hanya baris kontrol terkait.
