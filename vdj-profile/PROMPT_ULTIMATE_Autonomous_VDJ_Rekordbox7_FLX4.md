# PROMPT ULTIMATE (OTONOM): VirtualDJ Semirip Rekordbox 7 + Setiap Tombol DDJ-FLX4

> Tempel seluruh file ini sebagai prompt. Agent bekerja SENDIRI dari awal sampai akhir.
> Aku (Malik) hanya melakukan SATU tes fisik di FLX4 pada akhir. Selama pengerjaan aku tidak
> menjawab pertanyaan. Semua keputusan yang kamu butuhkan sudah ada di Bagian 4.

---

## 1. Mandat

Folder proyek: `C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile` (path berspasi, selalu beri kutip).
VirtualDJ 2026 b9644 sudah terpasang dan berlisensi. Repo profil (private) sudah ada dan sudah
berisi dokumen paritas dari fase sebelumnya (`docs/SETTINGS_PARITY.md`, `docs/FLX4_PARITY.md`,
`docs/FLX4_RB_CONTROLS.md`, `docs/FLX4_VDJ_CONTROLS.md`, `docs/RB7_PREFERENCES_INVENTORY.md`,
`docs/VDJ_OPTIONS_INVENTORY.md`, `research/EVIDENCE_LOG.md`, dan matriks paritas penuh). BACA SEMUANYA dulu.

Tugasmu: buat VirtualDJ berperilaku **semirip mungkin dengan Rekordbox 7**, dan buat **setiap tombol,
knob, fader, jog, dan pad DDJ-FLX4 (normal dan Shift)** berfungsi sama seperti saat FLX4 dicolok ke
Rekordbox 7. Kamu menguji sendiri memakai **FLX4 virtual (emulator MIDI)**, membaca status VirtualDJ
lewat API resmi, dan memakai screenshot yang kamu proses sendiri bila perlu.

Mode kerja: **otonom**. Kalau ada hal ambigu, pilih opsi yang paling aman dan paling mirip Rekordbox,
catat di `docs/DECISIONS_AUTO.md` (keputusan, alasan, sumber), lalu lanjut. Jangan bertanya padaku.
Berhenti hanya pada kondisi STOP (Bagian 3) atau saat selesai (Fase P10).

## 2. Definisi "semirip Rekordbox" dan kejujuran hasil

1. **Tombol FLX4:** fungsi tiap kontrol (normal dan Shift) = fungsi di Rekordbox 7, sumber kebenaran:
   Hardware Diagram dan manual FLX4 dari Pioneer/AlphaTheta, manual Rekordbox 7.3.0.
2. **Setting:** setiap pengaturan Rekordbox 7 (Preferences) yang punya padanan di VirtualDJ Options &
   Tweaks diset ke nilai yang setara.
3. **Cara kerja aplikasi:** library/browser, waveform, cue/loop/sync, history, shortcut keyboard, dan
   tampilan skin mendekati Rekordbox 7, memakai semua mekanisme VirtualDJ yang tersedia
   (Options, pad page, mapper keyboard, VDJScript, skin XML, extension resmi).
4. Hanya satu **penyimpangan yang disengaja (D1)**: Stems S dan Stems R menempati mode pad Beat Jump
   (normal dan Shift) seperti keputusanku sebelumnya. Catat fungsi Rekordbox yang digantikan dan
   di mana padanannya tetap tersedia. Jangan menambah penyimpangan lain.
5. Fungsi tanpa padanan langsung: coba minimal DUA pendekatan berbeda (VDJScript, pad page, skin,
   extension, option) dan dokumentasikan hasilnya sebelum menyatakan "TIDAK BISA DISAMAKAN".
6. **Dilarang mengklaim PASS tanpa bukti** (log, JSON hasil, ID screenshot). Setiap klaim persentase
   harus menyebut cakupannya (berapa kontrol diuji dari total). Yang tidak bisa diverifikasi tanpa
   hardware asli ditandai `UNVERIFIABLE` dan masuk checklist akhirku, bukan diklaim berhasil.

## 3. Batas keras, keamanan, dan kondisi STOP

**Dilarang:**
- Mengubah database Rekordbox atau file musik/tag-ku (jaga `setTagsAuto` dan semua opsi tulis-tag mati).
- Menyentuh lisensi, akun, token, atau ID perangkat audio. Mencetak atau meng-commit data itu.
- Mematikan antivirus/firewall/UAC atau mencoba melewatinya.
- Membuka layanan jaringan selain `127.0.0.1`. Mengirim data keluar laptop.
- Mengubah file di luar: folder proyek, folder data VirtualDJ, `Documents\VDJ-Backups`, dan alat uji
  yang diizinkan di bawah.
- Mengganti mapper FLX4 pabrik secara menyeluruh (pernah membuat controller tidak responsif). Hanya
  penyesuaian per kontrol lewat mekanisme resmi VirtualDJ.
- Mengedit `settings.xml` dengan tangan. Semua perubahan via `settings.keep.json`, script
  `Import/Export/Set-FLX4PageIndex`, dan daftar kunci di script (`-WhatIf` dulu), VirtualDJ tertutup.

**Boleh dipasang (daftar putih):** loopMIDI (Tobias Erichsen, situs resminya); Python venv di
`<proyek>\.venv` dengan paket `mido`, `python-rtmidi`, `mss`, `pillow`, `opencv-python`, `numpy`,
`pywinauto`, `pygetwindow`, `requests`, `pypdf`, `soundfile`, `pytesseract` (dan Tesseract OCR via
winget atau `easyocr`); extension resmi VirtualDJ **Network Control**. Selain itu: STOP dan catat.

**Screenshot:** hanya jendela VirtualDJ (bukan seluruh layar), disimpan di `artifacts\screens\`, folder
`artifacts\` WAJIB masuk `.gitignore` dan dicek `Check-Secrets.ps1` (perluas pemindaian: file gambar,
bearer token, nama pengguna Windows, path lokal). Jangan pernah commit screenshot.

**UAC:** kalau ada prompt administrator, tunggu maksimal 120 detik. Tanpa respons: jangan dilewati,
tandai langkahnya, pakai jalur cadangan, dan masukkan ke checklist akhir.

**Rollback otomatis:** sebelum setiap perubahan pada folder data VirtualDJ buat backup bernama jelas.
Setelah tiap perubahan jalankan health check (Fase P3: kasus L0). Jika gagal: rollback otomatis, catat
penyebab, tandai perubahan itu GAGAL, lanjut ke item berikutnya.

**STOP (berhenti dan lapor) jika:** (1) perubahan akan menyentuh database Rekordbox atau file musik-ku;
(2) butuh kredensial atau pembayaran; (3) `Check-Secrets` menemukan kebocoran yang tidak bisa dibersihkan;
(4) rollback gagal dan VirtualDJ/settings rusak; (5) lisensi VirtualDJ tidak terdeteksi.

**Checkpoint:** tulis `docs/PROGRESS.md` setelah tiap fase (fase terakhir selesai, yang berikutnya,
temuan, file backup). Commit LOKAL per fase. Kalau sesi terputus, lanjutkan dari `PROGRESS.md`.
Push hanya di Fase P10, setelah `Check-Secrets` BERSIH dan repo terverifikasi PRIVATE.

## 4. Keputusan yang sudah dibuat (jangan tanya)

**Nilai pilihanku (menang atas default Rekordbox dan atas keputusan agent sebelumnya):**
`crossfaderCurve = Scratch`, `keyDisplay = Harmonic`, `pitchRange = 12.0`, `rhythmZoom = 0.218750`,
`historyDelay = 60`, `equalizerFrequencySpread = Default` (aku memakai EQ biasa, bukan ISOLATOR),
`coloredWaveformsDynamicStems = no`, `useKeyFromTag = no`, `stemsRealtimeSeparation = Prepared` dengan
`modified="yes"`. `autoCue`, `globalQuantize`, `hotcueMode`, dan reset-on-load: tidak diubah dari nilai
sekarang. `autoBPMMatch`: ikuti nilai live. Kunci kondisi-sesi (`effects`, ukuran loop `loopDefault`)
tidak lagi dikelola di profil portabel; jelaskan alasannya di `docs/CHANGES.md`.
Batalkan perubahan Tahap A yang mengubah `crossfaderCurve`, `keyDisplay`, `pitchRange` menjadi nilai lain.
Periksa semua kunci lain di `settings.keep.json` yang atribut `modified`-nya kosong: kalau berisiko
ditimpa VirtualDJ saat ditutup, tandai `modified="yes"` (hanya jika nilainya memang yang kuinginkan).

**Setting lain:** untuk setiap baris `BISA DIATUR` di `docs/SETTINGS_PARITY.md`, terapkan nilai yang
disarankan, kecuali bentrok dengan daftar di atas atau masuk daftar kecualian (path folder, `internet*`,
`broadcast*`, `vdjRemote*`, `osc*`, `cloud*`, `spotify*`, audio device/soundcard, lisensi, akun, Video,
Karaoke, Timecode, Record). Kategori yang tak punya padanan dilewati dan dicatat.

**Layout pad akhir (nama tombol ikuti label fisik FLX4 di manual resmi):**
HOT CUE = `hotcues`; Shift + HOT CUE = Keyboard (`keycue`); PAD FX 1 = `RB Pad FX 1`;
Shift + PAD FX 1 = `RB Pad FX 2`; BEAT JUMP = `Stems S`; Shift + BEAT JUMP = `Stems R`;
SAMPLER = Sampler; Shift + SAMPLER = `RB Key Shift`. Jika label fisik di manual berbeda dari ini,
pakai susunan mode Rekordbox yang benar dan pertahankan hanya D1 (Stems S/R di slot Beat Jump).
Status slot sekarang (hasil kalibrasi agent): page0 Stems S, page1 Stems R, page2 RB Pad FX 1,
page3 RB Pad FX 2, page4 RB Beat Jump, page5 keycue, page6 RB Loops, page7 RB Key Shift.
Pemetaan tombol ke nomor slot BELUM diketahui; Fase P4 yang menentukan lewat emulator.
(Hasil cek fisik lama dengan isi slot yang berbeda tidak berlaku lagi.)

**Override tombol (VDJScript per kontrol):** DIIZINKAN sekarang, dengan syarat: selisih terbukti lewat
uji, satu kontrol per iterasi, backup + health check + rollback otomatis, tanpa mengganti mapper pabrik.

**Library Rekordbox:** hanya riset dan, kalau library Rekordbox ada di laptop ini, akses BACA SAJA
setelah menyalin foldernya sebagai backup. Jangan menulis apa pun ke sana.

## 5. Fase kerja

### P0. Persiapan
Baca semua dokumen proyek dan `research/EVIDENCE_LOG.md`. Pastikan `git status` bersih, `Check-Secrets`
BERSIH, `Rollback-VDJProfile.ps1 -WhatIf` valid, dan VirtualDJ tertutup (`Detect-VDJHome.ps1`). Buat
`docs/PROGRESS.md`, `docs/DECISIONS_AUTO.md`, `.gitignore` untuk `artifacts\` dan `.venv\`.
Periksa apakah ada controller FLX4 fisik terdeteksi di daftar perangkat MIDI. Jika ada, JANGAN
menjalankan emulator dengan nama yang sama bersamaan (konflik); catat dan ikuti jalur cadangan P2.

### P1. Koreksi nilai profil
Terapkan Bagian 4 ke `settings.keep.json` dan daftar kunci di script bila perlu: `-WhatIf`, backup,
import, baca balik `settings.xml` dan bandingkan dengan `keep.json` (tabel selisih harus kosong untuk
kunci terkelola), `Check-Secrets` BERSIH, commit lokal.

### P2. Studi kelayakan emulator FLX4 (batas waktu, hasil di `docs/EMULATOR_FEASIBILITY.md`)
a. **Sumber pesan MIDI.** Pioneer menerbitkan dokumen "List of MIDI messages" untuk banyak controller
   (pola alamat: `https://www.pioneerdj.com/-/media/pioneerdj/software-info/controller/<model>/<model>_list_of_midi_messages_e.pdf`
   atau `..._midi_message_list_e*.pdf`). Cari yang untuk DDJ-FLX4 (situs pioneerdj.com atau alphatheta.com;
   kalau terblokir 403 coba lewat browser tool atau cermin resmi). Pembanding: mapping komunitas untuk
   FLX4 (mis. Mixxx): boleh dibaca untuk FAKTA nomor pesan, jangan menyalin kode. Hasilkan
   `tests/flx4_midi_map.json`: kontrol -> status/channel/data1/data2 (normal dan Shift), jog/fader
   (14-bit atau relatif), dan pesan LED keluar. Tandai entri yang hanya bersumber dari pembanding.
b. **Perangkat MIDI virtual.** Buat port loopMIDI yang diberi nama sesuai yang dicari definisi device
   FLX4 di VirtualDJ (cari nama persisnya di manual VirtualDJ dan folder definisi device; jangan menebak).
   Tangani umpan balik: pesan MIDI-out VirtualDJ (LED) kembali sebagai MIDI-in di loopback. Solusi
   yang boleh dicoba: dua port + relay Python (`mido`) yang memisahkan arah dan membuang pesan LED,
   atau pendekatan lain yang terbukti. Buktikan VirtualDJ mengenali perangkat sebagai DDJ-FLX4 (nama
   controller tampil di Settings > Controllers dan pad page bawaan aktif).
c. **Oracle status.** Pasang extension resmi **Network Control** (VirtualDJ 2023+, butuh lisensi Pro;
   Config > Extensions > Effects > Other; mendukung `GET /query?script=` dan `/execute?script=` pada
   `127.0.0.1`, dengan bearer token opsional; dokumentasi: `https://virtualdj.com/wiki/NetworkControlPlugin.html`).
   Pakai port selain 80, bearer token acak yang disimpan hanya di variabel lingkungan atau
   `artifacts\`. Riset di manual VDJScript (`https://www.virtualdj.com/manuals/virtualdj/appendix/vdjscriptverbs.html`)
   verb untuk membaca: pad page aktif, play/pause, cue, loop aktif, sync, keylock, tempo/pitch range,
   vinyl/slip/quantize, FX on dan slot, volume/EQ/filter/gain, track terpilih dan ter-load, posisi.
   Oracle cadangan: screenshot jendela VirtualDJ lalu OCR/OpenCV (nama pad page, warna pad, tombol aktif).
   Catat extension ini dan port-nya sebagai pengaturan SEMENTARA yang tidak boleh masuk profil portabel.
d. **Trek uji.** Buat WAV uji dengan skrip (klik 120 BPM dan 128 BPM, aksen downbeat, 2 menit) di
   `artifacts\testtracks\`. Untuk uji Stems pakai satu lagu dari library-ku (hanya dimuat/dibaca;
   jangan ubah file atau tag), batasi pada uji pemetaan, bukan kualitas audio.
e. **Keputusan.** Kalau emulator + oracle bekerja: lanjut. Kalau tidak, JANGAN berhenti: jalur cadangan =
   eksekusi aksi VDJScript langsung lewat Network Control untuk memverifikasi fungsi, verifikasi pad
   page lewat OCR, dan sisanya masuk checklist akhir sebagai `UNVERIFIABLE`.

### P3. Harness uji (`tests\`, kode saja, tanpa screenshot)
Bangun `tests\cases.json` dari `docs\FLX4_RB_CONTROLS.md` (fungsi Rekordbox tiap kontrol, normal dan
Shift): id, kontrol, stimulus MIDI, ekspektasi status VirtualDJ, oracle, tingkat. Tingkat:
- **L0 sanity/health check:** play, cue, jog bergerak, EQ/trim/channel fader/crossfader, load track.
- **L1 mode pad:** 8 kombinasi tombol mode pad (normal dan Shift) -> nama pad page aktif.
- **L2 pad:** pad 1 sampai 8 di setiap mode, normal dan Shift (termasuk bank/parameter bila ada).
- **L3 deck dan mixer:** sync, tempo range, master tempo, slip, vinyl/jog mode, quantize, loop in/out,
  4-beat loop, reloop, loop 1/2x dan 2x, cue + Shift (kembali ke awal), play + Shift, jog (touch,
  scratch, bend, search), needle search, load, browse (putar/tekan/Shift), Beat FX (select, channel,
  on/off, level), filter, headphone cue, master cue, dan kontrol lain di daftar hardware.
Setiap kasus berhasil menghasilkan salah satu: `PASS`, `FAIL`, `UNVERIFIABLE`, `DEVIATION_OK` (hanya D1).
Hasil ditulis ke `tests\results\<run-id>.json` beserta bukti (nilai oracle, ID screenshot). Screenshot
diproses sendiri (OCR/OpenCV atau pemeriksaan visual) dan disimpan di `artifacts\screens\`.
Sediakan `tests\run_all.py` yang bisa dijalankan ulang kapan saja (VirtualDJ dibuka dan ditutup oleh
skrip, lisensi tidak disentuh).

### P4. Kalibrasi dan layout pad
Jalankan L1 dengan 8 slot sekarang terpasang, turunkan tabel tombol -> nomor slot yang PASTI, simpan
di `docs/FLX4_PAD_MAP.md` (hapus pemetaan lama yang salah). Susun layout akhir sesuai Bagian 4,
terapkan lewat `Set-FLX4PageIndex.ps1` (`-WhatIf`, backup), ulang L1 dan L2, sampai tiap tombol membuka
halaman yang benar.

### P5. Paritas fungsi tombol (loop perbaikan otomatis)
Jalankan L2 dan L3, hasilkan tabel selisih, lalu perbaiki dengan urutan paling aman:
(a) sudah sama; (b) pad page; (c) option VirtualDJ; (d) VDJScript per kontrol lewat mekanisme resmi
(riset di manual VirtualDJ cara menyesuaikan mapping tanpa mengganti mapper pabrik). Satu kontrol per
iterasi, health check L0 setelahnya, rollback otomatis bila gagal. Maksimal 3 percobaan per kontrol,
lalu tandai `TIDAK BISA DISAMAKAN` dengan alasan dan dua pendekatan yang dicoba. Ukur juga LED/feedback
yang bisa dibaca dari MIDI-out dan bandingkan dengan perilaku Rekordbox. Dokumentasikan di
`docs/FLX4_PARITY.md` dan `docs/CHANGES.md`.

### P6. Paritas setting dan cara kerja aplikasi
a. Terapkan semua baris `BISA DIATUR` per kategori Options & Tweaks (urutan risiko rendah ke tinggi:
   Browser dan Tags, Interface/Skins, Automation dan Controls, Audio perilaku dan Controller, Performance,
   Options, Sampler, Automix). Verifikasi: baca balik `settings.xml` setelah VirtualDJ ditutup,
   bandingkan dengan `keep.json`; untuk pengaturan yang hanya terlihat di UI, otomatiskan dengan
   `pywinauto` + screenshot dan bandingkan dengan tombol **Show modified**.
b. Shortcut keyboard: audit `Keyboard - RB-Style.xml` terhadap "Default Keyboard Shortcut Reference"
   Rekordbox 7 (`https://cdn.rekordbox.com/files/20241203185020/rekordbox7.0.5_default_keyboard_shortcut_reference_EN.pdf`),
   lengkapi sampai setiap shortcut yang punya padanan terpasang, uji lewat Network Control/simulasi tombol.
c. Skin RB7 Performance dan layout library: dekatkan ke Rekordbox 7 (urutan dan kolom browser: artwork,
   judul, artis, BPM, key, rating, waktu, genre, warna, komentar/My Tag, tanggal ditambahkan; tampilan
   waveform, beat counter, cue marker, info deck). Terapkan lewat opsi, XML skin, dan otomatisasi UI.
   Sisanya yang benar-benar hanya bisa manual: tulis di `docs/MANUAL_STEPS.md` (nama menu persis).
d. Hitung ulang persentase kemiripan di `docs/STATUS.md` dengan cakupan yang jujur.

### P7. Riset migrasi library Rekordbox
Ikuti Bagian 4. Hasil di `docs/LIBRARY_MIGRATION.md`: apa yang dibaca VirtualDJ (playlist, cue, grid,
rating, warna), apa yang tidak, risikonya, langkah aman. Eksekusi hanya jika library Rekordbox ada di
laptop ini, dengan backup salinan dan akses baca saja.

### P8. Regresi penuh
Jalankan `tests\run_all.py` penuh 3 kali berturut-turut (L0 sampai L3). Hasil harus konsisten; kasus
yang berubah-ubah ditandai `FLAKY` dan diselidiki. Hasilkan `docs\TEST_REPORT.md`: total kasus, jumlah per
status, daftar `FAIL`, `TIDAK BISA DISAMAKAN`, `UNVERIFIABLE`, dan `DEVIATION_OK`.

### P9. Pembersihan dan keamanan
Matikan dan hapus konfigurasi Network Control (port, token), tutup port loopMIDI, kembalikan pengaturan
sementara, tutup VirtualDJ. Pastikan tidak ada screenshot, token, atau path pribadi di repo. Jalankan
`Export-VDJProfile.ps1`, `Check-Secrets.ps1` (BERSIH), commit, push, verifikasi repo PRIVATE.

### P10. Serah terima untuk tes akhirku
Satu dokumen `docs/CHECKLIST_TES_AKHIR.md` (dan ringkasannya di laporan), hanya berisi yang tidak bisa
diuji tanpa hardware asli:
1. Langkah persiapan: colok FLX4, buka VirtualDJ. Langkah darurat teratas: kalau FLX4 tidak responsif,
   tutup VirtualDJ lalu jalankan `Rollback-VDJProfile.ps1` ke backup terakhir (sebut path-nya).
2. Tabel yang bisa kuisi: **tombol/pad (normal dan Shift) | seharusnya (sama seperti Rekordbox) | hasil di VirtualDJ**.
   Urutan: item mapper/override dulu, lalu pad page, lalu sisanya. Hanya kasus `UNVERIFIABLE` dan
   yang berisiko tinggi (rasa jog, LED, kecepatan respons, audio keluar lewat FLX4).
3. Daftar penyimpangan dan keterbatasan: D1, `TIDAK BISA DISAMAKAN`, dan langkah manual tersisa.

## 6. Format laporan akhir (satu pesan)
- Ringkasan: apa yang dikerjakan, per fase, dengan angka (kontrol diuji dari total, PASS/FAIL/UNVERIFIABLE).
- Skor kemiripan sebelum dan sesudah, dengan cakupan.
- Apa yang berubah di settings (tabel singkat), di tombol FLX4, dan di skin/shortcut.
- Hal yang gagal atau tidak bisa disamakan beserta alasannya.
- Lokasi backup, cara rollback, dan tautan ke `docs/CHECKLIST_TES_AKHIR.md`.
- Pernyataan jujur tentang apa yang BELUM terbukti tanpa hardware asli.
