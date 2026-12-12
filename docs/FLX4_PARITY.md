# Matriks Paritas DDJ-FLX4: Rekordbox 7 vs VirtualDJ 2026 (`FLX4_PARITY.md`)

Dokumen ini memetakan setiap kontrol fisik dan setiap mode pad **Pioneer DJ DDJ-FLX4** antara **Rekordbox 7** (`docs/FLX4_RB_CONTROLS.md`) dan **VirtualDJ 2026 b9644** (`docs/FLX4_VDJ_CONTROLS.md`), menentukan selisihnya, cara paling aman menutup selisih, serta daftar item yang wajib dicek fisik pada tes akhir (Fase S8).

## Legenda Cara Menutup Selisih (Urutan Prioritas Aman)

- **(a)** Sudah sama (tidak perlu perubahan).
- **(b)** Ganti halaman pad bawaan lewat pengaturan pad page (`padsPagesChanged` + `files/Pads/*.xml`).
- **(c)** Ubah option VirtualDJ di `settings.keep.json` (mis. `controllerTakeoverMode`, `cueMode`, `pitchRange`, `vinylMode`).
- **(d)** Ubah lewat aksi VDJScript per kontrol pada salinan mapping di UI (`Settings > Controllers > Mapping`). Hanya dipakai untuk selisih yang benar-benar mengganggu alur kerja, satu kontrol per iterasi.
- **(e)** Terima perbedaannya dan dokumentasikan.

---

## 1. Kontrol Deck, Mixer, Browse, dan Beat FX

| Kontrol | Rekordbox 7 (Normal / Shift) | VirtualDJ Sekarang (Normal / Shift) | Selisih | Cara Menutup Selisih | Risiko | Perlu Cek Fisik di Tes Akhir? |
|---|---|---|---|---|---|---|
| `SHIFT` | Modifier lapisan kedua | Modifier lapisan kedua (`VDJFLX4-C`) | Tidak ada | `(a)` Sudah sama | rendah | Tidak |
| `PLAY/PAUSE` | Normal: Play/Pause; Shift: kosong di RB7 (`FLX4M` hlm. 18, 23) | Normal: Play/Pause; Shift: Play-stutter (`VDJFLX4-C`) | Shift di VDJ memicu stutter (seperti Serato), di RB7 kosong | `(e)` Terima perbedaan (tidak mengganggu pemakaian normal) | rendah | Tidak |
| `CUE` | Normal: CDJ Back Cue; Shift: awal track (`FLX4M` hlm. 18) | Normal: CDJ Cue (`cueMode=cue`); Shift: awal track (`VDJFLX4-C`) | Tidak ada | `(a)` Sudah sama (`(c)` `cueMode=cue` sudah aktif) | rendah | Ya (verifikasi cepat) |
| `JOG` (Platter) | Atas (Vinyl ON) = Scratch, sisi = Pitch Bend; Shift = Fast search. Vinyl Mode hanya via shortcut/UI (`FLX4M` hlm. 19) | Atas = Scratch (`vinylMode=yes`), sisi = Pitch Bend; Shift = Fast search. Toggle Vinyl via GUI/shortcut (`VDJFLX4-C`) | Sama secara fungsi; rasa sensitivitas jog perlu dipastikan cocok. Toggle Vinyl Mode bisa ditambah di keyboard mapper bila diperlukan | `(a)` + `(c)` `vinylMode=yes`, `jogSensitivity*` tetap default | tinggi | Ya (rasa scratch, bend, backspin) |
| `LOOP IN (IN / 4 BEAT)` | Normal: Loop In / tahan >=1d = 4-Beat Loop; Shift: Loop In Adjust (`FLX4M` hlm. 15) | Normal: Loop In / tahan >2d = 4-Beat Loop (saat loop = lompat awal loop); Shift: Loop In Adjust (`VDJFLX4-C`) | Durasi tahan sedikit lebih lama (>2d vs >=1d) | `(e)` Terima perbedaan minor | rendah | Tidak |
| `LOOP OUT (OUT)` | Normal: Loop Out; Shift: Loop Out Adjust (`FLX4M` hlm. 15) | Normal: Loop Out / keluar loop jika aktif; Shift: Loop Out Adjust (`VDJFLX4-C`) | Minor saat loop sudah aktif (keluar loop) | `(a)` / `(e)` Sudah sangat mirip | rendah | Tidak |
| `RELOOP / EXIT` | Normal: Reloop/Exit; Shift: Active Loop (`FLX4M` hlm. 15) | Normal: Reloop/Exit; Shift: sama dengan normal (`VDJFLX4-C`) | Tidak ada toggle Active Loop pada Shift di VDJ | `(e)` Terima perbedaan (gunakan Saved Loop VDJ) | rendah | Tidak |
| `CUE/LOOP CALL < / >` | Normal: loop `1/2X`/`2X` atau Memory Cue prev/next; Shift: hapus/simpan Memory Cue (`FLX4M` hlm. 16) | Normal: loop `1/2X`/`2X` atau Saved Loop prev/next; Shift: hapus/simpan Saved Loop (`VDJFLX4-C`) | VDJ tidak punya pool Memory Cue terpisah dari Hot Cue; tombol mengoperasikan Saved Loops | `(e)` Terima perbedaan (Keputusan 6f di `docs/FLX4_PAD_MAP.md`) | rendah | Tidak |
| `BEAT SYNC` | Normal: Beat Sync / tahan >=1d = Master; Shift: siklus Tempo Range `6/10/16/WIDE` (`FLX4M` hlm. 17, 21) | Normal: Beat Sync / tahan >2d = Master; Shift: siklus Pitch Range (`VDJFLX4-C`) | Urutan angka `%` pada Shift belum terverifikasi (apakah `6/10/16/100` atau `6/12/25/100`) | `(c)` `pitchRange=6.0`; jika urutan Shift beda dan mengganggu, kandidat `(d)` `pitch_range "6,10,16,100" +1` (tanya Malik) | rendah | **Ya** (cek urutan `%` saat `SHIFT + BEAT SYNC`) |
| `TEMPO` Slider | Ubah tempo deck; Shift: tidak ada (`FLX4M` hlm. 17) | Ubah tempo deck (`controllerTakeoverModePitch=Pickup`); Shift: belum terverifikasi (`VDJFLX4-C`) | Fungsi normal sama | `(a)` + `(c)` `controllerTakeoverModePitch=Pickup` | sedang | Ya (cek pickup setelah Sync) |
| `CROSSFADER` | Blend deck 1–2; Shift: Fader Start (`FLX4M` hlm. 26) | Blend deck 1–2 (`crossfaderCurve=Full`); Fader Start mengikuti opsi (`no`) (`VDJFLX4-C`) | Fader Start sengaja dimatikan (`no`) | `(a)` + `(c)` `crossfaderCurve` (`Full` atau `Smooth`) | rendah | Tidak |
| `CHANNEL FADER` (1 & 2) | Volume deck; Shift: Fader Start (`FLX4M` hlm. 26) | Volume deck (`faderCurve=0.50`); Fader Start `no` (`VDJFLX4-C`) | Fader Start sengaja dimatikan (`no`) | `(a)` + `(c)` `faderCurve=0.50` | rendah | Tidak |
| Channel `CUE` (1 & 2) | Normal: PFL headphone; Shift: BPM Tap deck (`FLX4M` hlm. 26) | Normal: PFL headphone; Shift: belum terverifikasi (`VDJFLX4-C`) | Perilaku `SHIFT + Channel CUE` belum tertulis di manual VDJ | `(a)` untuk normal; cek fisik Shift dulu | rendah | **Ya** (cek `SHIFT + Channel CUE`) |
| `CFX` Knob (1 & 2) | Tengah = OFF, kiri/kanan Sound Color FX / Filter (`FLX4M` hlm. 25) | Tengah = OFF, kiri/kanan Color FX / Filter (`VDJFLX4-C`) | Fungsi normal sama | `(a)` Sudah sama | rendah | Tidak |
| `SMART CFX` | Normal: On/Off Smart CFX; Shift: ganti 8 preset Smart CFX (`FLX4M` hlm. 25, 70) | Normal: mute ujung CFX saat aktif; Shift: ganti Color FX VDJ berikutnya (`VDJFLX4-C`) | Preset kombinasi efek bawaan berbeda antara Smart CFX RB7 dan Color FX VDJ | `(e)` Terima perbedaan bawaan DSP | rendah | Tidak |
| `EQ HI/MID/LOW` | 3-band EQ atau Isolator (`FLX4M` hlm. 25; RB730 hlm. 243) | 3-band EQ (`eqMode=Frequency`, `equalizerFrequencySpread=Default`) (`VDJFLX4-C`) | Sama jika RB7 memakai mode `EQ`; jika Isolator ubah `equalizerFrequencySpread=Full Kill` | `(c)` `eqMode` + `equalizerFrequencySpread` | sedang | Ya (jika diubah ke `Full Kill`) |
| `TRIM` (1 & 2) | Gain channel (`FLX4M` hlm. 25) | Gain channel, tengah = `zeroDB` (`VDJFLX4-C`) | Sama | `(a)` Sudah sama | rendah | Tidak |
| `LOAD` (1 & 2) | Normal: Load (2x = Instant Doubles); `SHIFT+LOAD1` = Related Tracks, `SHIFT+LOAD2` = Enlarged Browse (`FLX4M` hlm. 13) | Normal: Load; `SHIFT+Left LOAD` = fokus Sideview, `SHIFT+Right LOAD` = ganti tab Sideview (`VDJFLX4-C`) | Aksi `SHIFT + LOAD 1/2` berbeda (Sideview vs Related Tracks / Enlarged Browse). Enlarged Browse sudah ada di `SPACE` (`Keyboard - RB-Style`) | `(e)` Terima perbedaan (atau `(d)` jika Malik butuh `SHIFT+LOAD2 = browser_zoom`, tanya Malik) | sedang | **Ya** (cek 2x tekan `LOAD` untuk Instant Doubles) |
| `BROWSE` (Rotary) | Normal: scroll & pindah fokus; `SHIFT+Putar` = Zoom Waveform; `SHIFT+Tekan` = tutup folder (`FLX4M` hlm. 12) | Normal: scroll & toggle Folders/Tracks; `SHIFT+Tekan` = fokus/buka-tutup subfolder; `SHIFT+Putar` = belum terverifikasi (`VDJFLX4-C`) | `SHIFT + Putar Browse` tidak tertulis di manual VDJ (apakah sudah zoom waveform atau belum) | Cek fisik dulu; jika belum zoom, bisa `(e)` (pakai `=`/`-` di keyboard) atau `(d)` | rendah | **Ya** (cek `SHIFT + Putar Browse`) |
| `SMART FADER` | Auto BPM sync + EQ low swap + transisi FX (`FLX4M` hlm. 26, 72) | Normal: Smart Fader + Echo Out; Shift: Smart Fader + Reverb (`VDJFLX4-C`) | VDJ justru memberi bonus pilihan Reverb pada Shift | `(a)` Sudah sama | rendah | Tidak |
| `MASTER LEVEL` & `MIC` | Hardware FLX4; Mic tercampur ke Master (`FLX4M` hlm. 25, 27) | Hardware FLX4; Mic tidak lewat USB Audio. Jika pakai speaker laptop, butuh hapus `fake_master on` di `ONINIT` (`VDJFLX4-A`) | Catatan per laptop saat tanpa speaker RCA FLX4 | `(e)` Dokumentasikan dua skenario di `docs/AUDIO_SETUP.md` (jangan masuk profil portabel) | sedang | Ya (jika pakai speaker laptop) |
| `PHONES MIX/LEVEL` & `MASTER CUE` | Monitor CUE/Master headphone (`FLX4M` hlm. 26–27) | Monitor CUE/Master headphone (`VDJFLX4-C`) | Sama | `(a)` Sudah sama | rendah | Tidak |
| `BEAT FX CH SELECT` | Pilih target `1`, `2`, `1&2` (`FLX4M` hlm. 31) | Pilih target `1`, `2`, `1&2` (`VDJFLX4-C`) | Sama | `(a)` Sudah sama | rendah | Tidak |
| `BEAT FX SELECT` | Normal: FX berikutnya; Shift: FX sebelumnya (`FLX4M` hlm. 31) | Normal: FX berikutnya; Shift: FX sebelumnya (`VDJFLX4-C`) | Sama (daftar efek sudah disaring ke `RB7 Beat FX` di `settings.keep.json`) | `(a)` Sudah sama | rendah | Tidak |
| `BEAT < / >` | Normal: ubah beat FX; `SHIFT+<` = BPM Auto, `SHIFT+>` = BPM Tap (`FLX4M` hlm. 32) | Normal: ubah beat FX; `SHIFT+Left` = re-analyze track, `SHIFT+Right` = manual tap BPM (`VDJFLX4-C`) | `SHIFT + Left` di VDJ melakukan re-analyze track (bukan BPM Auto) | `(e)` Terima perbedaan (hati-hati jangan tekan tak sengaja saat main) | rendah | Tidak |
| `BEAT FX LEVEL/DEPTH` | Parameter utama Beat FX (`FLX4M` hlm. 32) | Parameter 1 Beat FX (`VDJFLX4-C`) | Sama | `(a)` Sudah sama | rendah | Tidak |
| `BEAT FX ON/OFF` | Normal: ON/OFF Beat FX; Shift: Release FX ON/OFF (`FLX4M` hlm. 32, 69) | Normal: ON/OFF Beat FX; Shift: belum terverifikasi (`VDJFLX4-C`) | Perilaku `SHIFT + BEAT FX ON/OFF` tidak tertulis di manual VDJ (Release FX tersedia di `RB Pad FX 1` Pad 7–8) | Cek fisik dulu; jika kosong, `(e)` (pakai Pad 7–8 `RB Pad FX 1`) atau `(d)` | rendah | **Ya** (cek `SHIFT + BEAT FX ON/OFF`) |

---

## 2. Delapan Mode Performance Pad (Per Mode & Pemindahan Fungsi Akibat Target Stems)

> **Catatan Target Stems & Koreksi Cek Fisik (Pemetaan Slot Lama SALAH):**
> - **Asumsi pemetaan tombol -> slot sebelumnya (seperti "`SHIFT + PAD FX 1` = `page5`") dinyatakan SALAH dan tidak dipakai.**
> - **Hasil cek fisik pad Malik sebelum kalibrasi:**
>   - `HOT CUE`: `hotcues`
>   - `SHIFT + HOT CUE`: `RB Loops`
>   - `PAD FX1`: `RB Pad FX 1`
>   - `SHIFT + PAD FX1`: `Stems R`
>   - `BEAT JUMP`: `Stems R` *(kebalikan dari target `Stems S`)*
>   - `SHIFT + BEAT JUMP`: `Stems S` *(kebalikan dari target `Stems R`)*
>   - `SAMPLER`: `keycue`
>   - `SHIFT + SAMPLER`: `keycue`
> - **Target akhir yang disepakati setelah kalibrasi 8 halaman berbeda:** `HOT CUE` = `hotcues`, `SHIFT + HOT CUE` = `keycue` (Keyboard), `PAD FX1` = `RB Pad FX 1`, `SHIFT + PAD FX1` = `RB Pad FX 2`, `BEAT JUMP` = `Stems S`, `SHIFT + BEAT JUMP` = `Stems R`, `SAMPLER` = `Sampler` bawaan, `SHIFT + SAMPLER` = `RB Key Shift`.
> - **Fungsi Rekordbox yang digantikan oleh Stems:** `BEAT JUMP` (`-1/+1..-8/+8` beats) digantikan oleh `Stems S` (tersedia di `files/Pads/RB Beat Jump.xml` lewat pemilih layar & keyboard `CTRL+R/T`, `CTRL+O/P`); `BEAT LOOP` (`1/4..32` beats) digantikan oleh `Stems R` (fungsi loop tetap tersedia via tombol fisik `IN / 4 BEAT` + `CUE CALL < / >` dan `files/Pads/RB Loops.xml` lewat pemilih layar).

| Mode Pad FLX4 | Rekordbox 7 (Pad 1–8 Normal / Shift) | VirtualDJ Sekarang (Slot `padsPagesChanged` & Isi) | Selisih | Cara Menutup Selisih | Risiko | Perlu Cek Fisik di Tes Akhir? |
|---|---|---|---|---|---|---|
| **1. `HOT CUE`** | Pad 1–8 = Hot Cue A–H; Shift = hapus cue (`FLX4M` hlm. 56) | `PIFLX4-page1=hotcues`: Pad 1–8 = `hot_cue 1..8`; Shift = `delete_cue 1..8` | Sama persis | `(a)` Sudah sama | rendah | Ya (pastikan tombol `HOT CUE` membuka `page1`) |
| **2. `KEYBOARD`** (`SHIFT + HOT CUE`) | Pad 1–8 = mainkan Hot Cue pitch `+4..+7`, `±0..+3`; `SHIFT+7/8` = geser oktaf (`FLX4M` hlm. 62–63) | `PIFLX4-page4=keycue`: mode Keyboard bawaan VDJ | Sangat mirip | `(a)` Sudah sama | rendah | Ya (pastikan `SHIFT + HOT CUE` membuka `page4`) |
| **3. `PAD FX 1`** | Pad 1–8 = Bank 1 (`SWEEP 50`, `ECHO 1/1`, `SLIP LOOP 1/4`, `DELAY 1/1`, `SLIP LOOP 1/2`, `FILTER LFO 4/1`, `[R] BACKSPIN 1/1`, `[R] ECHO 1/8`); Shift = Slot `I–P` (`RB730` hlm. 134) | `PIFLX4-page2=RB Pad FX 1`: Pad 1–8 & Shift 1–8 sudah disamakan ke preset RB7 (`Filter HP 75%` sebagai padanan `SWEEP 50`) | Pad 1 memakai `Filter HP 75%` karena `SWEEP` tidak 100% identik di VDJ | `(a)` Sudah diterapkan lewat `(b)` pad page | rendah | Ya (cek semua 8 pad + Shift di `RB Pad FX 1`) |
| **4. `PAD FX 2`** (`SHIFT + PAD FX 1`) | Bank 2 (`Q–X` & `Y–AF`, `FLX4M` hlm. 58, 124) | `PIFLX4-page5=RB Loops` (`loop_pad 1..8`, menampung fungsi Auto Loop yang tergeser oleh `Stems R`) | Sengaja dipakai untuk `RB Loops` agar Auto Loop tetap 1-tekan; `RB Pad FX 2.xml` tersedia di repo jika suatu saat ingin ditukar | `(b)` Pertahankan `RB Loops` (atau tukar ke `RB Pad FX 2` jika Malik lebih butuh Pad FX 2, tanya Malik) | rendah | Ya (pastikan `SHIFT + PAD FX 1` membuka `RB Loops`) |
| **5. `BEAT JUMP`** | Pad 1–8 = `-1/+1, -2/+2, -4/+4, -8/+8` beats; `SHIFT+7/8` = ubah skala (`FLX4M` hlm. 59–60) | `PIFLX4-page7=Stems S`: 1–4 Vocal/Melody/Bass/Drums (Shift = Isolate), 5–8 Vocal/Inst/Drums Echo & Inst Braker | **Disengaja:** digantikan oleh `Stems S`. Beat Jump pindah ke `RB Beat Jump.xml` (via layar) & shortcut keyboard `CTRL+R/T`, `CTRL+O/P` | `(b)` Pertahankan `Stems S` sesuai kesepakatan | rendah | Ya (pastikan `BEAT JUMP` membuka `Stems S`) |
| **6. `BEAT LOOP`** (`SHIFT + BEAT JUMP`) | Pad 1–8 = Loop `1/4, 1/2, 1, 2, 4, 8, 16, 32` beats (`FLX4M` hlm. 64) | `PIFLX4-page6=Stems R`: 1=`FX Delay 1bt`, 2–4=Vocal/Melody/Drums, 5=`FX Echo Out 1/8`, 6–8=`FX Stems` | **Disengaja:** digantikan oleh `Stems R`. Beat Loop pindah ke `SHIFT + PAD FX 1` (`RB Loops`) dan tombol `IN / 4 BEAT` | `(b)` Pertahankan `Stems R` sesuai kesepakatan; cek fisik Pad 1, 3, 5, 6–8 `Stems R` | rendah | **Ya** (pastikan `SHIFT + BEAT JUMP` membuka `Stems R` dan cek Pad 1, 3, 5, 6–8) |
| **7. `SAMPLER`** | Pad 1–8 = Sampler Slot 1–8 (D1) / 9–16 (D2); Shift = Stop (`FLX4M` hlm. 61–62) | **Perlu perhatian:** di `settings.xml`, `page0` dan `page3` saat ini terisi `Stems R` (bukan `Sampler`) | Slot `SAMPLER` kemungkinan ikut terbuka sebagai `Stems R` karena duplikasi indeks `page0`/`page3` | `(b)` Kembalikan slot `SAMPLER` yang benar ke `Sampler` bawaan setelah konfirmasi indeks fisik `page0..7` | rendah | **Ya** (tekan `SAMPLER` dan catat halaman apa yang tampil di layar) |
| **8. `KEY SHIFT`** (`SHIFT + SAMPLER`) | Pad 1–8 = geser semitone `+4..+7`, `±0..+3`; `SHIFT+7/8` = geser range (`FLX4M` hlm. 65) | Belum terpasang di `padsPagesChanged` (file `files/Pads/RB Key Shift.xml` sudah siap di repo) | Belum aktif di tombol `SHIFT + SAMPLER` (tergantung indeks mana yang memetakan `SHIFT + SAMPLER`) | `(b)` Pasang `RB Key Shift` ke indeks slot `SHIFT + SAMPLER` setelah konfirmasi indeks fisik | rendah | **Ya** (tekan `SHIFT + SAMPLER` dan catat halaman apa yang tampil di layar) |

---

## Pertanyaan Singkat Khusus FLX4 untuk Malik (Fase S4)

1. **Slot `SAMPLER` & `KEY SHIFT` (`page0` / `page3`):** Apakah kamu mau kita kembalikan tombol `SAMPLER` ke halaman `Sampler` bawaan VDJ dan `SHIFT + SAMPLER` ke `RB Key Shift` (menghapus duplikat `Stems R` di `page0`/`page3`, sambil tetap menjaga `Stems S` di `BEAT JUMP` dan `Stems R` di `SHIFT + BEAT JUMP`)?
2. **Slot `SHIFT + PAD FX 1` (`page5`):** Tetap diisi `RB Loops` (agar Auto Loop cepat tetap ada di pad), atau kamu lebih suka diisi `RB Pad FX 2`?
3. **Override tombol non-pad tipe (d) (opsional, risiko lebih tinggi):** Apakah ada tombol non-pad yang menurutmu wajib disamakan persis dengan RB7 (mis. `SHIFT + LOAD 2` = layar browse penuh, atau `SHIFT + BEAT SYNC` = paksa rentang `6/10/16/100`), atau cukup pertahankan mapper bawaan pabrik `PIFLX4` 100% utuh dan hanya atur lewat `(b)` pad page + `(c)` options?
