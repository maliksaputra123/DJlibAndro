# Checklist Tes Akhir Fisik DDJ-FLX4 (`CHECKLIST_TES_AKHIR.md`)

Dokumen ini adalah **SATU checklist tes manual gabungan** (Fase P10) yang hanya berisi item `UNVERIFIABLE` (memerlukan penekanan fisik/pendengaran di hardware DDJ-FLX4) dan item berisiko tinggi (rasa jog, LED, audio FLX4).

---

## LANGKAH DARURAT (Baca Paling Atas)
> **Jika DDJ-FLX4 tidak responsif atau perilaku VirtualDJ terasa rusak:**
> 1. Tutup VirtualDJ sepenuhnya.
> 2. Jalankan perintah rollback ke backup penuh pra-P1 (`Documents\VDJ-Backups\2026-12-12_175825`) atau backup pad terakhir (`Documents\VDJ-Backups\pageindex_2026-12-12_200124`):
> ```powershell
> & "C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile\scripts\Rollback-VDJProfile.ps1" -BackupPath "$env:USERPROFILE\Documents\VDJ-Backups\2026-12-12_175825"
> ```

---

## 1. Langkah Persiapan & Verifikasi Cepat UI
1. Pastikan **DDJ-FLX4** tersambung ke port USB laptop.
2. Buka **VirtualDJ 2026 (b9644)** dan pastikan:
   - Bilah atas **tidak** menampilkan `NOT LOGGED IN`.
   - Skin aktif = `RB7 Performance` (tema gelap, kolom Key format **Harmonic** seperti `12B`, `07A`, BPM 2 desimal).
   - `Settings > CONTROLLERS`: `Pioneer DDJ-FLX4` memakai **factory default** (bukan custom mapper) dan `Keyboard` memakai **`Keyboard - RB-Style`**.
   - `Settings > OPTIONS` -> klik **Show modified**: pastikan `crossfaderCurve=Scratch`, `keyDisplay=Harmonic`, `pitchRange=12.0`, `historyDelay=60`, `equalizerFrequencySpread=Default`, `coloredWaveformsDynamicStems=yes`, `useKeyFromTag=no`, `setTagsAuto=no`, `stemsRealtimeSeparation=Prepared`, `autoBPMMatch=smart`.
   - Muat 2 lagu ke Deck 1 dan Deck 2 sebelum mengisi tabel di bawah.

---

## 2. Tabel Uji Fisik DDJ-FLX4 (Silakan Isi Kolom Hasil)

*(Urutan: Pad Page `PIFLX4-page1..8` dulu, lalu kontrol fisik `UNVERIFIABLE`, lalu rasa jog/LED/audio berisiko tinggi. Tidak ada override mapper tipe (d) pada profil ini.)*

### 2.1 Delapan Mode Pad (`PIFLX4-page1` sampai `PIFLX4-page8`)

| Tombol / Pad (Normal & Shift) | Seharusnya (Sama seperti Rekordbox + D1) | Hasil di VirtualDJ (Isi OK / Beda) |
|---|---|---|
| `HOT CUE` (`page1`) | Membuka halaman **`hotcues`** (Pad 1–8 Hot Cue, `SHIFT+Pad` hapus cue) | |
| `SHIFT + HOT CUE` (`page5`) | Membuka halaman **`keycue`** (Keyboard mode) | |
| `PAD FX 1` (`page2`) | Membuka halaman **`RB Pad FX 1`** (Pad 1–8 momentary FX + `SHIFT` 1–8) | |
| `SHIFT + PAD FX 1` (`page6`) | Membuka halaman **`RB Pad FX 2`** (Bank 2 + `SHIFT` 1–8) | |
| `BEAT JUMP` (`page3`, **D1**) | Membuka halaman **`Stems S`** (Pad 1–4 Vocal/Melody/Bass/Drums + `SHIFT` Isolate; Pad 5–8 Stem Echo/Braker) | |
| `SHIFT + BEAT JUMP` (`page7`, **D1**) | Membuka halaman **`Stems R`** (Pad 1 Delay 1bt, Pad 2–4 Vocal/Melody/Drums, Pad 5 Echo Out 1/8, Pad 6–8 FX Stems) | |
| `SAMPLER` (`page4`) | Membuka halaman **`Sampler`** bawaan VDJ | |
| `SHIFT + SAMPLER` (`page8`) | Membuka halaman **`RB Key Shift`** (`-4..-1`, `+1..+4` st, `SHIFT+1/8` Reset, `SHIFT+2/7` Key Sync) | |

### 2.2 Kontrol Fisik `UNVERIFIABLE` (Normal & Shift)

| Tombol / Kontrol | Seharusnya (Sama seperti Rekordbox) | Hasil di VirtualDJ (Isi OK / Beda) |
|---|---|---|
| `SHIFT + BEAT SYNC` | Memutar rentang Pitch/Tempo Range (catat urutan `%` yang tampil, mis. `6/10/16/100` atau `6/12/25/100`) | |
| `LOAD 1` / `LOAD 2` (tekan 2x cepat) | Instant Doubles (duplikasi track yang sedang jalan ke deck lawan) | |
| `SHIFT + Putar BROWSE` | Zoom Enlarged Waveform (atau catat jika tidak merespons; alternatif keyboard `=` / `-`) | |
| `SHIFT + Channel CUE` (1 & 2) | Catat apakah melakukan BPM Tap atau kosong | |
| `SHIFT + BEAT FX ON/OFF` | Catat apakah memicu Release FX atau kosong (alternatif Release FX ada di `RB Pad FX 1` Pad 7–8) | |
| Keyboard `SPACE`, `;`, `SHIFT+;`, `=`, `-` | `SPACE` = toggle layar browse penuh; `;` = Deck 2 Reloop/Exit; `=`/`-` = Waveform Zoom | |

### 2.3 Risiko Tinggi: Rasa Jog, Pickup, LED, dan Audio FLX4

| Aspek | Seharusnya | Hasil di VirtualDJ (Isi OK / Beda) |
|---|---|---|
| **Jog Wheel (Atas, Vinyl ON)** | Scratch responsif & backspin terasa natural (`vinylMode=yes`, `touchWheelBackspin=yes`) | |
| **Jog Wheel (Sisi luar)** | Pitch bend halus tanpa memicu scratch | |
| **Tempo Slider pickup setelah Sync** | Slider tidak melompat mendadak sebelum melewati posisi pitch aktif (`controllerTakeoverModePitch=Pickup`) | |
| **Crossfader (`Scratch`) & EQ (`Default`)** | Cut tajam di tepi (`Scratch`); 3 knob EQ di minimum tidak full-kill 100% (`Default`) | |
| **LED Hardware FLX4** | LED menyala sesuai status aktif (Play, Cue, Sync, Loop, Pad aktif, VU Meter) | |
| **Audio Output & Headphone FLX4** | Suara Master dan Headphone CUE keluar bersih tanpa crackling/putus-putus (sesuai `docs/AUDIO_SETUP.md`) | |

---

## 3. Daftar Penyimpangan, Keterbatasan, dan Langkah Manual Tersisa

1. **Penyimpangan Disengaja (D1):** `BEAT JUMP` diisi **`Stems S`** dan `SHIFT + BEAT JUMP` diisi **`Stems R`**. Fungsi Beat Jump asli tetap tersedia di `RB Beat Jump.xml` (lewat pemilih pad layar & keyboard `CTRL+R/T`, `CTRL+O/P`); fungsi Beat Loop asli tersedia di tombol fisik `IN / 4 BEAT` + `CUE CALL < >` dan `RB Loops.xml`.
2. **Tidak Bisa Disamakan (Batas Platform VDJ):**
   - Tidak ada pool Memory Cue terpisah dari Hot Cue (`CUE/LOOP CALL < >` tetap mengoperasikan Saved Loops).
   - Tidak ada Phrase Analysis di waveform, Groove Circuit, atau Needle Lock terpisah.
   - `SHIFT + BEAT <` di mapper pabrik FLX4 VDJ melakukan re-analyze track (bukan BPM Auto).
3. **Langkah Manual Tersisa:** Lihat [MANUAL_STEPS.md](file:///C:/08_VIBECODE_PROJECT/rekorbox%20to%20virtual%20dj/docs/MANUAL_STEPS.md) (setup audio per laptop & opsi kolom tambahan) dan [LIBRARY_MIGRATION.md](file:///C:/08_VIBECODE_PROJECT/rekorbox%20to%20virtual%20dj/docs/LIBRARY_MIGRATION.md) (wajib backup library Rekordbox dulu sebelum membuka `Local Music > RekordBox`).
