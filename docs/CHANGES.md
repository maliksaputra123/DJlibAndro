# Catatan Perubahan Konfigurasi (`CHANGES.md`)

Seluruh perubahan di bawah ini aman, bersifat portable di [settings.keep.json](file:///d:/rekord%20to%20vdj/settings/settings.keep.json), dan dapat dikembalikan ke kondisi awal melalui `scripts\Rollback-VDJProfile.ps1` dari backup `C:\Users\Gram\Documents\VDJ-Backups\2026-12-06_0422\`.

---

## 1. Perubahan Setting (`settings.xml`)

| Grup / Tag | Sebelum | Sesudah | Alasan / Keputusan |
|---|---|---|---|
| `controllers/<PIFLX4-FaderStartStop>` | `yes` | **`no`** | **Keputusan 6a:** Default Rekordbox 7 tidak memutar/menghentikan dek saat fader digeser. |
| `automation/<autoGain>` | `no` | **`yes`** | **Keputusan 6e:** Menyamakan Auto Gain default Rekordbox 7 agar volume antar lagu rata. |
| `skins/<showGridLines>` | `no` | **`yes`** | **Keputusan 6d:** Menampilkan garis beatgrid pada waveform seperti Rekordbox 7. |
| `skins/<waveUseFrequency>` | `no` | **`yes`** | **Keputusan 6d:** Mengaktifkan pewarnaan 3-Band / RGB berdasarkan frekuensi. |
| `skins/<coloredWaveformsDynamicStems>` | `yes` | **`no`** | **Keputusan 6d:** Menonaktifkan timpaan warna stems dinamis agar warna 3-band tetap konsisten. |
| `skins/<skin>` | `Default:Performance` | **`RB7 Performance`** | **Keputusan 5A:** Memakai salinan custom di `Skins\RB7 Performance.zip`. |
| `controls/<padsPagesChanged>` | `PIFLX4-page0=Stems Pad FX, deck1-page1=Stems Pad FX` | **Hapus `PIFLX4-page0`**; tambahkan `PIFLX4-page2=Stems S`, `PIFLX4-page6=Stems R`, serta Tahap 2 (`page1=RB Pad FX 1`, `page4=keycue`, `page5=RB Loops`, `page7=RB Key Shift`), sambil menjaga `deck1-page1` | **Keputusan 4 & Catatan Tambahan:** Memulihkan `HOT CUE`, menaruh Layout S di `BEAT JUMP` dan Layout R di `SHIFT + BEAT JUMP`, serta menyelaraskan mode pad lain via `padsPagesChanged`. *(Indeks `page<N>` berstatus `# UNVERIFIED` sampai tes controller).* |
| `controllers/<controllersCustomization>` | `KEYBOARD=[(Rekordbox compat.)]` | `KEYBOARD=Keyboard - RB-Style`, `PIFLX4=PIFLX4 - RB-Style` | **Fase B & C:** Mengaktifkan mapper custom portable di `Mappers\`. |

---

## 2. Setting yang Dipertahankan ("Belum Diputuskan" & Tetap)

| Grup / Tag | Nilai Saat Ini | Status |
|---|---|---|
| `controls/<hotcueMode>` | `play` | **Belum diputuskan (Keputusan 6b):** Dipertahankan sesuai nilai aktif saat ini. |
| `controls/<pitchRange>` | `12.0` | **Belum diputuskan (Keputusan 6c):** Dipertahankan sesuai nilai aktif saat ini. |
| `skins/<keyDisplay>` | `Harmonic` | **Belum diputuskan (Keputusan 6e):** Dipertahankan sesuai nilai aktif saat ini. |
| `performance/<stemsRealtimeSeparation>` | `Prepared` | **Keputusan 6g:** Dipertahankan `Prepared` (ringan di CPU Intel Iris Xe) bersama `stemsSavedStems=Automatic`. |
| `browser/<browserColumns>` | *(tidak diubah)* | **Keputusan 6e:** Usulan kolom ala Rekordbox 7 ditulis terpisah di [LIBRARY_COLUMNS_PROPOSAL.md](file:///d:/rekord%20to%20vdj/docs/LIBRARY_COLUMNS_PROPOSAL.md). |
| `CUE/LOOP CALL < >` (FLX4) | Saved Loop bawaan VDJ | **Keputusan 6f:** VirtualDJ tidak memiliki sistem Memory Cue terpisah dari Cue Points (`1..8` berbagi dengan Hot Cue), sehingga perilaku Saved Loop bawaan dipertahankan. |

---

## 3. Batas Kemiripan Skin (`RB7 Performance.zip`)

Salinan custom dibuat dari resource resmi `Performance.xml` milik VirtualDJ 2026 (`SKIN.ZIP`) ke [RB7 Performance.zip](file:///d:/rekord%20to%20vdj/files/Skins/RB7%20Performance.zip) (hak cipta Atomix Productions tetap dipertahankan):
- **Yang mirip Rekordbox 7:** Waveform horizontal atas bertumpuk 2-deck (`$waveformpos=0`), garis beatgrid aktif (`showGridLines=yes`), warna frekuensi 3-band (`waveUseFrequency=yes`), jogwheel ringkas (`$decklayout=0`), panel 8 Performance Pads terlihat langsung (menampilkan nama halaman `Stems S` / `Stems R`), dan browser lebar di bawah.
- **Batas jujur (tidak identik 1:1):** Ikon, font, posisi tombol *Phase Meter* & *Beat Jump* UI, serta tata letak 4-tab browser tetap mengikuti arsitektur `Default:Performance` VirtualDJ (tidak meniru merek/grafis Rekordbox 7 secara 1:1) agar tetap legal dan ringan di GPU Intel Iris Xe.
