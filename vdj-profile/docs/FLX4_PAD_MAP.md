# Peta Pad & Mode Pioneer DDJ-FLX4 (`FLX4_PAD_MAP.md`)

Dokumen ini memetakan seluruh 8 mode pad **Pioneer DJ DDJ-FLX4 (`PIFLX4`)** di **VirtualDJ 2026 (`build 9644`)** setelah penyelarasan Fase P4 (layout akhir Rekordbox 7 + penyimpangan disengaja **D1**: `Stems S` & `Stems R` di mode `BEAT JUMP`).

> **Penting:**
> - Profil ini menggunakan **mapping bawaan pabrik `PIFLX4`** (100% utuh, tanpa mengganti mapper pabrik).
> - Penugasan halaman dilakukan melalui `<padsPagesChanged>` di `settings.xml` + file XML di `Pads\`, dikelola lewat `scripts/Set-FLX4PageIndex.ps1` dan `settings/settings.keep.json`.
> - **Pemetaan slot lama (0-indexed) sebelumnya sudah dihapus karena salah.** Berdasarkan verifikasi visual 4 tab pad normal pada tangkapan layar `g0_restart2.png` (`page1..page4`) dan cek fisik pengguna (`page1..page7`), indeks `PIFLX4` bersifat **1-indexed (`page1..page8`)**: `page1..4` untuk 4 tombol normal dan `page5..8` untuk 4 tombol `SHIFT` (+4 offset).

---

## 1. Layout Akhir 8 Mode Pad FLX4 (`PIFLX4-page1` sampai `PIFLX4-page8`)

| Tombol Fisik FLX4 | Slot `padsPagesChanged` | Halaman Aktif Target | Fungsi Rekordbox 7 Asli | Status |
|---|---|---|---|---|
| `HOT CUE` | `PIFLX4-page1` | `hotcues` (bawaan VDJ) | `HOT CUE` (1–8 + `SHIFT` hapus) | Terverifikasi live via Network Control; cek fisik tombol di `CHECKLIST_TES_AKHIR.md` |
| `PAD FX 1` | `PIFLX4-page2` | `RB Pad FX 1` ([RB Pad FX 1.xml](file:///C:/08_VIBECODE_PROJECT/rekorbox%20to%20virtual%20dj/files/Pads/RB%20Pad%20FX%201.xml)) | `PAD FX 1` (Bank 1 A–H + `SHIFT` I–P) | Terverifikasi live via Network Control; cek fisik di `CHECKLIST_TES_AKHIR.md` |
| `BEAT JUMP` | `PIFLX4-page3` | **`Stems S`** ([Stems S.xml](file:///C:/08_VIBECODE_PROJECT/rekorbox%20to%20virtual%20dj/files/Pads/Stems%20S.xml)) | `BEAT JUMP` *(D1: digantikan `Stems S`; Beat Jump tersedia di `RB Beat Jump.xml` lewat layar & keyboard `CTRL+R/T`, `CTRL+O/P`)* | **D1 (`DEVIATION_OK`)**; terverifikasi live via Network Control |
| `SAMPLER` | `PIFLX4-page4` | `Sampler` (bawaan VDJ) | `SAMPLER` (Slot 1–8 + `SHIFT` stop) | Terverifikasi live via Network Control; cek fisik di `CHECKLIST_TES_AKHIR.md` |
| `SHIFT + HOT CUE` | `PIFLX4-page5` | `keycue` (bawaan VDJ) | `KEYBOARD` | Terverifikasi live via Network Control; cek fisik di `CHECKLIST_TES_AKHIR.md` |
| `SHIFT + PAD FX 1` | `PIFLX4-page6` | `RB Pad FX 2` ([RB Pad FX 2.xml](file:///C:/08_VIBECODE_PROJECT/rekorbox%20to%20virtual%20dj/files/Pads/RB%20Pad%20FX%202.xml)) | `PAD FX 2` (Bank 2 Q–X + `SHIFT` Y–AF) | Terverifikasi live via Network Control; cek fisik di `CHECKLIST_TES_AKHIR.md` |
| `SHIFT + BEAT JUMP` | `PIFLX4-page7` | **`Stems R`** ([Stems R.xml](file:///C:/08_VIBECODE_PROJECT/rekorbox%20to%20virtual%20dj/files/Pads/Stems%20R.xml)) | `BEAT LOOP` *(D1: digantikan `Stems R`; Loop tetap tersedia lewat tombol fisik `IN / 4 BEAT`, `CUE CALL < >`, dan `RB Loops.xml` lewat layar)* | **D1 (`DEVIATION_OK`)**; terverifikasi live via Network Control |
| `SHIFT + SAMPLER` | `PIFLX4-page8` | `RB Key Shift` ([RB Key Shift.xml](file:///C:/08_VIBECODE_PROJECT/rekorbox%20to%20virtual%20dj/files/Pads/RB%20Key%20Shift.xml)) | `KEY SHIFT` (`-4..-1`, `+1..+4`, `SHIFT` Reset & Key Sync) | Terverifikasi live via Network Control; cek fisik tombol `page8` di `CHECKLIST_TES_AKHIR.md` |

---

## 2. Rincian Pad Stems (Penyimpangan Disengaja D1)

### 2.1 Layout S (`Stems S`) di `BEAT JUMP` (`PIFLX4-page3`)
File: [Stems S.xml](file:///C:/08_VIBECODE_PROJECT/rekorbox%20to%20virtual%20dj/files/Pads/Stems%20S.xml)

| Pad | Normal (Tekan) | `SHIFT + Pad` |
|---|---|---|
| 1 | `Vocal`: `stem_pad 'vocal'` | `stem_pad isolate 'vocal'` |
| 2 | `Melody`: `stem_pad 'instru'` | `stem_pad isolate 'instru'` |
| 3 | `Bass`: `stem_pad 'bass'` | `stem_pad isolate 'bass'` |
| 4 | `Drums`: `stem_pad 'rhythm'` | `stem_pad isolate 'rhythm'` |
| 5 | `Vocal Echo`: `padfx 'echo out' 72% 1bt 50% 0% 'stemfx:vocal'` | tidak ada |
| 6 | `Inst. Echo`: `padfx 'echo out' 72% 1bt 50% 0% 'stemfx:MeloRhythm'` | tidak ada |
| 7 | `Inst. Braker`: `padfx 'vinylbrake' 60% 2bt 50% 50% 'BPF:off' 'stemfx:MeloRhythm'` | tidak ada |
| 8 | `Drums Echo`: `padfx 'echo out' 80% 1bt 50% 0% 'stemfx:rhythm'` | tidak ada |

### 2.2 Layout R (`Stems R`) di `SHIFT + BEAT JUMP` (`PIFLX4-page7`)
File: [Stems R.xml](file:///C:/08_VIBECODE_PROJECT/rekorbox%20to%20virtual%20dj/files/Pads/Stems%20R.xml)

| Pad | Normal (Tekan) | `SHIFT + Pad` |
|---|---|---|
| 1 | `FX Delay 1bt`: `padfx 'delay' 50% 1bt while_pressed` | `stem_pad 'acapella'` |
| 2 | `Vocal`: `stem_pad 'vocal'` | `stem_pad isolate 'vocal'` |
| 3 | `Melody`: `stem_pad 'melody'` | `stem_pad isolate 'melody'` |
| 4 | `Drums`: `stem_pad 'rhythm'` | `stem_pad isolate 'rhythm'` |
| 5 | `FX Echo Out 1/8`: `padfx_single 'echo out' 72% 0.125bt 50% 0% while_pressed` | `stem_pad 'instrumental'` |
| 6 | `FX Vocal`: `effect_stems 'vocal'` | `effect_stems off` |
| 7 | `FX Melody`: `effect_stems 'melody'` | tidak ada |
| 8 | `FX Drums`: `effect_stems 'rhythm'` | tidak ada |

---

## 3. Penyesuaian Indeks Cepat Jika Diperlukan

Jika pada tes fisik akhir ada satu slot tombol yang berbeda (mis. `SHIFT + SAMPLER` ternyata memakai `page0` bukan `page8`), tutup VirtualDJ lalu jalankan:
```powershell
& "C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile\scripts\Set-FLX4PageIndex.ps1" -HotCuesPage 1 -PadFx1Page 2 -StemsSPage 3 -SamplerPage 4 -KeyboardPage 5 -PadFx2Page 6 -StemsRPage 7 -KeyShiftPage 0 -WhatIf
```
Hapus `-WhatIf` setelah verifikasi untuk menerapkan dengan backup otomatis.
