# Inventaris Kontrol Pioneer DDJ-FLX4 di VirtualDJ 2026 (`FLX4_VDJ_CONTROLS.md`)

Dokumen ini menginventarisasi perilaku kontrol **Pioneer DJ DDJ-FLX4** di **VirtualDJ 2026 (build 9644)** berdasarkan manual hardware resmi VirtualDJ dan kondisi profil aktif saat ini (`settings.xml`, `settings/settings.keep.json`, `docs/FLX4_PAD_MAP.md`, dan `files/Pads/*.xml`).

## Sumber Resmi & Catatan Profil Aktif

| Kode | Sumber | URL / Lokasi |
|---|---|---|
| **VDJFLX4-S** | VirtualDJ Hardware Manual: DDJ-FLX4 Setup | `https://virtualdj.com/manuals/hardware/pioneer/ddjflx4/setup.html` |
| **VDJFLX4-C** | VirtualDJ Hardware Manual: DDJ-FLX4 Controls | `https://virtualdj.com/manuals/hardware/pioneer/ddjflx4/controls.html` |
| **VDJFLX4-FR** | VirtualDJ Hardware Manual: DDJ-FLX4 Front & Rear | `https://virtualdj.com/manuals/hardware/pioneer/ddjflx4/frontrear.html` |
| **VDJFLX4-A** | VirtualDJ Hardware Manual: DDJ-FLX4 Advanced Setup | `https://virtualdj.com/manuals/hardware/pioneer/ddjflx4/advanced.html` |
| **VDJPADS** | VirtualDJ Pads Manual | `https://www.virtualdj.com/manuals/virtualdj/interface/decks/decksadvanced/pads.html` |
| **VDJXML** | Inspeksi *read-only* `settings.xml` lokal + `files/Pads/*.xml` | Lokal (VirtualDJ 2026 b9644) |

> **Catatan penting:**
> 1. **Lisensi:** Membutuhkan lisensi VirtualDJ Pro Infinity, Subscriber, atau PLUS agar FLX4 berjalan tanpa batas 10 menit per sesi (`VDJFLX4-S`).
> 2. **Mapper aktif:** Menggunakan **factory default** `PIFLX4` (terenkripsi). Untuk detail perilaku tombol yang tidak ditulis di manual resmi, dokumen ini tidak menebak dan menandainya `belum terverifikasi, cek fisik di tes akhir`.
> 3. **Mikrofon & Master Output:** Input Mic masuk langsung ke Master Out hardware (bukan USB Audio Interface, tidak dikontrol aksi VDJ). Jika suara Master keluar lewat speaker laptop (bukan RCA FLX4), knob `MASTER LEVEL` tidak mengubah volume kecuali aksi `fake_master on` dihapus dari kunci `ONINIT` di tab Mapping (`VDJFLX4-A`).

---

## 1. Kontrol Deck, Mixer, Browse, dan Beat FX (Factory Default `PIFLX4`)

| # | Kontrol Fisik | Fungsi Normal (VirtualDJ Factory Default) | Fungsi `SHIFT` (VirtualDJ Factory Default) | Sumber |
|---|---|---|---|---|
| S | `SHIFT` | Tahan untuk mengakses aksi sekunder | tidak berlaku | VDJFLX4-C (`S SHIFT`) |
| 1 | `PLAY` | Play/Pause track pada deck (`playMode=play-pause`) | Play-stutter track pada deck | VDJFLX4-C (`1 PLAY`); VDJXML |
| 2 | `CUE` | Pasang temporary cue saat pause atau preview saat ditekan; kembali ke cue saat playing (`cueMode=cue`) | Lompat ke awal track | VDJFLX4-C (`2 CUE`); VDJXML |
| 3 | `JOG` | Platter sentuh untuk scratch (`vinylMode=yes`), pitch-bend (sisi luar / `vinylMode=no`), atau fine Loop In/Out adjust. Toggle Vinyl Mode lewat GUI/shortcut | Pencarian cepat (*fast-search*) di sepanjang track | VDJFLX4-C (`3 JOG`); VDJXML |
| 4 | `LOOP IN` | Di luar loop = set Loop In; di dalam loop = lompat ke awal loop; tahan > 2 detik = 4-beat auto-loop | Aktifkan/matikan mode Loop In Adjust (geser dengan jogwheel) | VDJFLX4-C (`4 LOOP IN`) |
| 5 | `LOOP OUT` | Di luar loop = set Loop Out dan aktifkan loop; di dalam loop = keluar dari loop | Aktifkan/matikan mode Loop Out Adjust (geser dengan jogwheel) | VDJFLX4-C (`5 LOOP OUT`) |
| 6 | `RELOOP/EXIT` | Di dalam loop = keluar loop; di luar loop = aktifkan loop terakhir & lompat ke awalnya | Sama dengan aksi normal (tidak ada Active Loop RB7) | VDJFLX4-C (`6 RELOOP/EXIT`) |
| 7 | `CUE CALL <` | Di dalam loop = bagi 2 panjang loop; di luar loop = muat Saved Loop slot sebelumnya (atau simpan jika kosong) | Hapus slot Saved Loop aktif | VDJFLX4-C (`7 CUE CALL <`) |
| 8 | `CUE CALL >` | Di dalam loop = gandakan panjang loop; di luar loop = muat Saved Loop slot berikutnya (atau simpan jika kosong) | Simpan loop dengan ukuran terpilih ke slot Saved Loop kosong | VDJFLX4-C (`8 CUE CALL >`) |
| 9 | `BEAT SYNC` | Sync BPM & fase dengan deck lawan (atau Master Deck); tahan > 2 detik = jadikan Master Deck | Pilih rentang `%` Pitch berikutnya *(daftar angka persis belum terverifikasi, cek fisik di tes akhir)* | VDJFLX4-C (`9 BEAT SYNC`) |
| 10 | `PITCH` | Mengatur tempo/pitch deck (`pitchRange=6.0`, `controllerTakeoverModePitch=Pickup`) | Tidak tertulis di manual (`belum terverifikasi, cek fisik di tes akhir`) | VDJFLX4-C (`10 PITCH`); VDJXML |
| 11 | `PADS` (1–8) | Mengikuti halaman pad aktif (lihat Bagian 2) | Mengikuti lapisan `shift_pad` halaman pad aktif (lihat Bagian 2) | VDJFLX4-C (`11 PADS`); VDJPADS |
| 12 | `PAD MODES` | Bawaan pabrik: Hotcues, Loops, Beat-Jump, Sampler. **Diubah lewat `padsPagesChanged` pada profil ini** (lihat Bagian 2) | Bawaan pabrik: Cue-Loop, Pad FX, Loop Roll, Key-Cue. **Diubah lewat `padsPagesChanged` pada profil ini** (lihat Bagian 2) | VDJFLX4-C (`12 PAD MODES`); VDJXML |
| 13 | `CROSSFADER` | Mencampur audio deck kiri dan kanan (`crossfaderCurve=Full`) | Fader Start hanya jika opsi `faderStart` aktif (saat ini `no`) | VDJFLX4-C (`13 CROSSFADER`); VDJXML |
| 14 | `DECK LEVEL` | Mengatur volume output deck kiri/kanan (`faderCurve=0.50`) | Fader Start hanya jika opsi `faderStart`/`PIFLX4-FaderStartStop` aktif (saat ini `no`) | VDJFLX4-C (`14 DECK LEVEL`); VDJXML |
| 15 | `CUE/PFL` | Mengirim sinyal pre-fader deck ke headphone (`autoHeadphones=no`, `pflOnSelect=no`) | Tidak tertulis di manual (`belum terverifikasi, cek fisik di tes akhir`) | VDJFLX4-C (`15 CUE/PFL`); VDJXML |
| 16 | `CFX` | Menerapkan Color FX terpilih (default Filter HPF/LPF); posisi tengah = OFF | Tidak tertulis di manual (`belum terverifikasi, cek fisik di tes akhir`) | VDJFLX4-C (`16 CFX`) |
| 17 | `SMART COLOR FX` | Saat aktif, Gain/Trim sementara turun ke minimum di ujung kiri/kanan knob CFX | Memilih Color FX VirtualDJ berikutnya | VDJFLX4-C (`17 SMART COLOR FX`) |
| 18 | `EQUALIZER` | Mengatur Low, Mid, High (`eqMode=Frequency`, `equalizerFrequencySpread=Default`; mendukung Stems jika `eqMode=Stems`) | Tidak tertulis di manual (`belum terverifikasi, cek fisik di tes akhir`) | VDJFLX4-C (`18 EQUALIZER`); VDJXML |
| 19 | `TRIM` | Mengatur Gain; posisi tengah mengikuti nilai `zeroDB` | Tidak tertulis di manual (`belum terverifikasi, cek fisik di tes akhir`) | VDJFLX4-C (`19 TRIM`); VDJXML |
| 20 | `VU METER` | LED indikator level audio deck kiri/kanan | tidak berlaku | VDJFLX4-C (`20 VU METER`) |
| 21 | `LOAD` | Memuat track terpilih dari Browser ke deck kiri/kanan | `SHIFT + Left LOAD` = fokus Sideview; `SHIFT + Right LOAD` = ganti tab Sideview (Automix, Sidelist, Sampler, Karaoke, Shortcuts) | VDJFLX4-C (`21 LOAD`) |
| 22 | `BROWSE` | Putar = scroll file/folder; tekan = ganti fokus Folders & Tracks List | Putar = tidak tertulis di manual (`belum terverifikasi, cek fisik di tes akhir`); tekan = fokus Folders List / buka-tutup subfolder | VDJFLX4-C (`22 BROWSE`) |
| 23 | `MIC LEVEL` | Mengatur level input mikrofon (langsung ke Master Out hardware) | tidak berlaku | VDJFLX4-C (`23 MIC LEVEL`); VDJFLX4-A |
| 24 | `PHONES MIX` | Mencampur audio headphone antara PFL deck dan Master (jika `MASTER CUE` aktif) | tidak berlaku | VDJFLX4-C (`24 PHONES MIX`) |
| 25 | `PHONES LEVEL` | Mengatur volume output headphone | tidak berlaku | VDJFLX4-C (`25 PHONES LEVEL`) |
| 26 | `SMART FADER` | Mengaktifkan Smart Fader (auto BPM match, transisi EQ Low otomatis, Echo Out Mix FX di akhir) | Sama dengan normal, tetapi memakai Reverb Mix FX (LED berkedip) | VDJFLX4-C (`26 SMART FADER`) |
| 27 | `MASTER LEVEL` | Mengatur volume output Master (lihat catatan `ONINIT` untuk speaker laptop) | tidak berlaku | VDJFLX4-C (`27 MASTER LEVEL`); VDJFLX4-A |
| 28 | `MASTER CUE` | Mengirim sinyal Master ke headphone | tidak berlaku | VDJFLX4-C (`28 MASTER CUE`) |
| 29 | `FX ASSIGN` | Memilih deck target FX (`1`, `2`, atau `1&2`) | Tidak tertulis di manual (`belum terverifikasi, cek fisik di tes akhir`) | VDJFLX4-C (`29 FX ASSIGN`) |
| 30 | `FX SELECT` | Memilih efek berikutnya pada deck terpilih | Memilih efek sebelumnya pada deck terpilih | VDJFLX4-C (`30 FX SELECT`) |
| 31 | `BEAT <>` | Memilih ukuran beat sebelumnya/berikutnya untuk Beat FX | `SHIFT + Left` = re-analyze track; `SHIFT + Right` = manual tap BPM | VDJFLX4-C (`31 BEAT <>`) |
| 32 | `FX LEVEL` | Mengatur parameter pertama efek terpilih | Tidak tertulis di manual (`belum terverifikasi, cek fisik di tes akhir`) | VDJFLX4-C (`32 FX LEVEL`) |
| 33 | `FX ON` | Menyalakan/mematikan efek terpilih pada deck target | Tidak tertulis di manual (`belum terverifikasi, cek fisik di tes akhir`) | VDJFLX4-C (`33 FX ON`) |
| 34–38 | Front & Rear (`USB`, `MASTER`, `MIC`, `MIC ATT`, `PHONES`) | Koneksi fisik sesuai spesifikasi hardware FLX4 | tidak berlaku | VDJFLX4-FR |

---

## 2. Keadaan Halaman Pad Aktif di Profil Saat Ini (`padsPagesChanged`)

Nilai `controls/padsPagesChanged` pada `settings.xml` lokal saat ini:
`PIFLX4-page0=Stems R, PIFLX4-page1=hotcues, PIFLX4-page2=RB Pad FX 1, PIFLX4-page3=Stems R, PIFLX4-page4=keycue, PIFLX4-page5=RB Loops, PIFLX4-page6=Stems R, PIFLX4-page7=Stems S`

*(Catatan temuan penting: pemetaan tombol ke slot pada `docs/FLX4_PAD_MAP.md` dan asumsi awal sebelumnya **SALAH / tidak dipakai**. Hasil cek fisik pada FLX4 dengan isi `padsPagesChanged` di atas menunjukkan: `HOT CUE` = `hotcues`, `SHIFT + HOT CUE` = `RB Loops`, `PAD FX1` = `RB Pad FX 1`, `SHIFT + PAD FX1` = `Stems R`, `BEAT JUMP` = `Stems R`, `SHIFT + BEAT JUMP` = `Stems S`, `SAMPLER` = `keycue`, `SHIFT + SAMPLER` = `keycue`. Kalibrasi 8 halaman berbeda dijalankan untuk memastikan pemetaan tombol -> slot yang pasti sebelum menentukan layout akhir.)*

| Slot Indeks (`settings.xml`) | Halaman Pad Aktif | Isi Pad 1–8 (Normal) | Isi `SHIFT + Pad 1–8` | Sumber |
|---|---|---|---|---|
| `PIFLX4-page1` | `hotcues` (bawaan VDJ) | `hot_cue 1..8` | `delete_cue 1..8` | VDJXML; `docs/FLX4_PAD_MAP.md` |
| `PIFLX4-page2` | `RB Pad FX 1` (`files/Pads/RB Pad FX 1.xml`) | 1=`Filter HP 75%`, 2=`Echo 1/1`, 3=`Slip Loop 1/4`, 4=`Delay 1/1`, 5=`Slip Loop 1/2`, 6=`Filter LFO 4/1`, 7=`R: Backspin 1/1`, 8=`R: Echo Out 1/8` (semua `while_pressed`) | 1=`Reverb 60%`, 2=`Flanger 4bt`, 3=`Phaser 4bt`, 4=`Spiral 1/2`, 5=`LowCut Echo 1/2`, 6=`Pitch Up`, 7=`R: V.Brake 1/1`, 8=`R: Echo Out 1/4` | `files/Pads/RB Pad FX 1.xml`; VDJXML |
| `PIFLX4-page4` | `keycue` (bawaan VDJ) | Keyboard mode (`keycue_pad 1..8`) | Shift halaman/oktaf `keycue` bawaan VDJ | VDJXML; VDJPADS |
| `PIFLX4-page5` | `RB Loops` (`files/Pads/RB Loops.xml`) | `loop_pad 1..8` (Auto Loops VDJ) | Tidak ada definisi `shift_pad` di XML (`loop_pad_page` di param1) | `files/Pads/RB Loops.xml`; VDJXML |
| `PIFLX4-page6` *(+ `page0`, `page3`)* | `Stems R` (`files/Pads/Stems R.xml`) | 1=`FX Delay 1bt`, 2=`Vocal`, 3=`Melody`, 4=`Drums`, 5=`FX Echo Out 1/8`, 6=`FX Vocal`, 7=`FX Melody`, 8=`FX Drums` | 1=`Acapella`, 2–4=`Isolate Vocal/Melody/Drums`, 5=`Instrumental`, 6=`FX Stems Off`, 7–8=kosong | `files/Pads/Stems R.xml`; `docs/FLX4_PAD_MAP.md` |
| `PIFLX4-page7` | `Stems S` (`files/Pads/Stems S.xml`) | 1=`Vocal`, 2=`Melody`, 3=`Bass`, 4=`Drums`, 5=`Vocal Echo`, 6=`Inst. Echo`, 7=`Inst. Braker`, 8=`Drums Echo` | 1–4=`Isolate Vocal/Melody/Bass/Drums`, 5–8=kosong | `files/Pads/Stems S.xml`; `docs/FLX4_PAD_MAP.md` |
| *(tersedia di repo, belum terpasang di `padsPagesChanged`)* | `RB Pad FX 2`, `RB Beat Jump`, `RB Key Shift`, `Sampler` (bawaan) | Siap dipasang lewat `padsPagesChanged` bila slot dipilih pada Fase S4 | Lihat XML masing-masing di `files/Pads/` | `files/Pads/*.xml` |
