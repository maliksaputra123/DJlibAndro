# PROMPT TAHAP B: Samakan VirtualDJ "Options & Tweaks" dengan Rekordbox 7

> Lanjutan dari `PROMPT_Antigravity_VDJ_Rekordbox7_NewLaptop_v2.md`.
> Tahap A sudah lolos: aku sudah menjalankan tes manual dasar di FLX4.
> Fase S1 sampai S4 hanya MEMBACA dan MENULIS DOKUMEN (aman dijalankan kapan saja).
> Fase S5 mengubah settings, hanya setelah aku setuju di Fase S4.
> **Tes manual dikumpulkan SATU KALI di akhir (Fase S8).** Jangan meminta aku tes di tengah jalan.

---

## 1. Tujuan

Aku pindah dari **Rekordbox 7** ke **VirtualDJ 2026 (build 9644)** dan ingin transisinya mulus:
perilaku, tampilan, dan settingan di VirtualDJ semirip mungkin dengan yang sudah kupakai di
Rekordbox. Tugasmu: cocokkan **semua pengaturan di VirtualDJ > Settings > Options ("Options & Tweaks")**
dengan pengaturan **Rekordbox 7 > Preferences**, lewat riset dari sumber resmi, lalu terapkan
yang aman dan bisa diotomatisasi lewat repo profil kita.

Folder proyek: `C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile` (path berspasi, selalu beri kutip).
Controller: Pioneer DDJ-FLX4. Semua dokumen ditulis dalam Bahasa Indonesia.

## 2. Aturan (semua aturan dari prompt v2 tetap berlaku, ditambah ini)

1. **Jangan menebak nama setting atau nilainya.** Nama setting VirtualDJ harus ada di daftar
   resmi (sumber 1 di bawah). Nilai yang diterima harus dicek di UI VirtualDJ atau di
   `settings.xml` yang sudah ada (read-only). Kalau tidak terverifikasi, tulis "belum terverifikasi".
2. **Jangan mengubah `settings.xml` langsung dengan tangan.** Semua perubahan lewat repo:
   `settings/settings.keep.json` + daftar kunci yang diizinkan di `Export-VDJProfile.ps1` dan
   `Import-VDJProfile.ps1`. Kalau daftar kunci perlu diperluas, ubah script dengan hati-hati,
   jalankan `-WhatIf` dulu, dan dokumentasikan di `docs/CHANGES.md`.
3. **Format nilai bisa tidak sederhana.** Contoh: `quantizeSetCue` bisa tersimpan sebagai daftar
   per-deck (mis. `yes, yes, no, no`), bukan satu nilai. Lihat bentuk nilai yang sudah ada di
   `settings.xml` sebelum menulis nilai baru, dan tiru bentuknya.
4. **Jangan masukkan ke repo (portable profile) setting yang khusus mesin atau sensitif:**
   semua path folder (`rootFoldersLocation`, `rekordboxFolder`, `iTunesDatabaseFile`,
   `seratoFolder`, `samplerRootFolder`, `recordFile`, `databaseBackupLocation`, `watchFolders`,
   `stemsSavedFolder`, `vstFxFolder`), semua `internet*` (proxy, username, password),
   `vdjRemoteDevices`, `vdjRemoteIPs`, `oscPort*`, `broadcast*` (server, key), `cloudDrive*`,
   `spotify*`, ID audio/soundcard, lisensi, akun. `Check-Secrets.ps1` harus tetap BERSIH.
5. **Jangan sentuh** kategori yang tidak punya padanan di Rekordbox atau tidak relevan:
   Video, Karaoke, Timecode, Broadcast, Record, Internet. Cukup catat "tidak dibahas" di matriks.
6. **Perubahan audio hati-hati:** jangan mengubah perangkat atau routing audio (itu per laptop).
   Hanya perilaku (mis. `equalizerInHeadphones`, `splitHeadphones`), dan hanya jika jelas padanannya.
7. Dilarang mengubah database Rekordbox-ku. Kalau nanti menyentuh library Rekordbox, hanya baca.
8. Satu kategori per iterasi, dengan backup sendiri dan commit lokal sendiri, supaya kalau tes
   akhir menemukan masalah, penyebabnya bisa dilacak dan dibatalkan per kategori.
   Antar iterasi jangan minta aku tes manual; cukup pemeriksaan otomatis (lihat Fase S5).

## 3. Sumber kebenaran (wajib dibaca, urut prioritas)

1. **Daftar resmi semua option VirtualDJ** (nama, deskripsi, per kategori):
   `https://www.virtualdj.com/manuals/virtualdj/appendix/optionslist/`
2. **Manual Settings > Options VirtualDJ** (cara kerja Options & Tweaks, kategori, pencarian,
   tombol "Show modified" dan "Reset all"):
   `https://virtualdj.com/manuals/virtualdj/settings/options.html`
3. **Manual resmi Rekordbox 7** (PDF, bagian `[Preferences] window` mulai halaman 217; setting
   analisis halaman 224; shortcut keyboard halaman 232; daftar menu halaman 237):
   `https://cdn.rekordbox.com/files/20240509141437/rekordbox7.0.0_manual_EN.pdf`
   Kalau ada versi manual yang lebih baru, pakai yang terbaru dan catat nomor versinya.
4. Panduan "Default keyboard shortcut" dan FAQ resmi di `https://rekordbox.com/en/download/#manual`
   dan `https://rekordbox.com/en/support/faq/` (operation hints).
5. **Khusus DDJ-FLX4, sisi Rekordbox:** Hardware Diagram resmi Pioneer (tabel nomor kontrol beserta
   fungsi normal dan fungsi Shift saat dipakai dengan Rekordbox):
   `https://www.pioneerdj.com/-/media/pioneerdj/software-info/controller/ddj-flx4/ddj-flx4_hardwarediagram_rekordbox_e1.pdf`
   dan manual resmi FLX4: `https://www.pioneerdj.com/en/support/documents/controller/ddj-flx4/`
6. **Khusus DDJ-FLX4, sisi VirtualDJ:** manual hardware resmi VirtualDJ untuk FLX4 (semua halamannya:
   setup, layout, pads, advanced): `https://virtualdj.com/manuals/hardware/pioneer/ddjflx4/setup.html`
   (cari halaman saudaranya lewat navigasi manual itu), cara mengganti halaman pad bawaan per mode:
   `https://www.virtualdj.com/manuals/virtualdj/interface/decks/decksadvanced/pads.html`,
   dan daftar aksi VDJScript: `https://www.virtualdj.com/manuals/virtualdj/appendix/vdjscriptverbs.html`
7. Forum atau wiki VirtualDJ hanya sebagai petunjuk tambahan (tandai sebagai non-resmi).
   Manual controller dari software lain (mis. Mixxx, Serato) boleh dipakai hanya sebagai pembanding
   urutan kontrol FLX4, bukan sebagai sumber perilaku Rekordbox atau VirtualDJ.

Setiap baris di dokumen yang kamu buat harus mencantumkan sumbernya (URL dan nomor halaman atau
nama bagian). Jangan menyalin teks manual panjang; ringkas dengan kata sendiri.

## 4. Temuan riset awal (sudah dicek ke sumber resmi; lanjutkan dan lengkapi, jangan dianggap final)

**Rekordbox 7, item Preferences yang sudah terkonfirmasi ada di manual:**
- View > Layout: tampil/sembunyi item Media Browser (Playlist Palette, Hot Cue Bank Lists, Explorer,
  rekordbox xml, dst.), Display Cue Markers on Preview.
- View > Display Type: Key display format, Beat Count Display (posisi sekarang dalam bar, atau hitungan
  ke Memory Cue berikutnya dalam bar atau beat), Click on the waveform for PLAY and CUE, sembunyikan
  judul/artis/artwork di deck.
- View > Color: Waveform color (BLUE, RGB, 3Band).
- Analysis > Track Analysis: Auto Analysis, Track Analysis Mode (Normal atau Dynamic, Normal punya
  rentang BPM), Track Analysis Setting (BPM/Grid, KEY, Phrase, Vocal), Radar Analysis.
- Analysis > CUE Analysis: Set to 1.1Bars, Add a comment to CUE, Prohibit overwriting CUEs, batas
  jumlah Hot Cue dan Memory Cue.
- Controller > Others: nilai Quantize (pilihan dari 1/16 sampai 1 beat) dan pilihan menyalakan
  Quantize di semua deck ([All Decks]).
- Controller > Effect: Use FX1 and FX2 as FX SEND/RETURN.
- Advanced > Others > Hot Cue: "During Pause, GATE playback is applied" (hot cue jadi mode gate saat pause).
- Advanced > Browse: My Tag ditambahkan ke Comments. Advanced > Database: iTunes, rekordbox xml, Auto Relocate.
- DJ System: My Settings dan impor history otomatis.
- Perilaku bawaan yang tercatat: Histories mencatat track yang diputar minimal 1 menit.
- Item yang muncul di manual hardware Pioneer (Controller > Deck: Needle Lock, Auto Cue, Auto Cue Level
  -36 dB sampai -78 dB atau MEMORY, Load Lock, Hot Cue Auto Load, Hot Cue Color) harus dicek apakah
  juga ada di Preferences Rekordbox 7. Jangan diasumsikan.

**VirtualDJ, option yang kemungkinan besar relevan (nama persis dari daftar resmi):**
- Automation: `autoCue`, `autoGain`, `autoBPMMatch`, `autoKey`, `smartPlay`, `smartCue`, `smartLoop`,
  `quantizeLoop`, `quantizeSetCue`, `quantizeScratch`, `globalQuantize`, `cueLoopAutoSync`,
  `resetPitchOnLoad`, `resetEqOnLoad`, `resetFXOnLoad`, `resetKeyOnLoad`, `resetGainOnLoad`,
  `autoHeadphones`, `pflOnSelect`, `keyMatching`.
- Controls: `playMode`, `cueMode`, `hotcueMode`, `updateHotCueOnCueCombo`, `hotcueSavesLoop`, `loopBackMode`,
  `loopAutoMove`, `loopDefault`, `loopRollDefault`, `beatjump`, `keepPlayingPastEnd`,
  `keepPlayStatusOnLoadSong`, `eqMode`, `vinylMode`, `masterTempo`, `pitchRange`, `faderStart`,
  `faderStartStop`, `crossfaderCurve`, `autoSortCues`.
- Skins (di UI tampil sebagai Interface, cek di layar): `skinWaveformType`, `coloredWaveforms`,
  `coloredWaveformsDynamicStems`, `waveUseFrequency`, `skinOverviewType`, `showGridLines`,
  `beatCounterRange`, `rhythmZoom`, `keyDisplay` (Musical atau Harmonic), `cueDisplay`, `displayTime`,
  `savedLoopDisplay`, `hideSongInfo`, `dateFormat`, `skin`.
- Audio: `equalizerFrequencySpread`, `equalizerInHeadphones`, `splitHeadphones`, `faderCurve`,
  `rampStartTime`, `rampStopTime`, `rampScratchTime`, `zeroDB`, `fxProcessing`, `gainSliderIncludesAutoGain`.
- Controllers (di UI tampil sebagai Controller): `controllerTakeoverMode`, `controllerTakeoverModePitch`,
  `jogSensitivityScratch`, `jogSensitivityCue`, `jogSensitivityBend`, `touchWheelBackspin`.
- Browser: `browserColumns`, `browserSort`, `fontSize`, `browserPadding`, `browserBPMDigits`,
  `searchFields`, `historyDelay` (default 45 detik; kandidat disamakan dengan aturan 1 menit Rekordbox),
  `quickFilters`, `colorRules`, `favoriteTags1`, `favoriteTags2`, `gridView`.
- Tags: `getRatingFromTags`, `getCommentFromTags`, `getCuesFromTags`, `useKeyFromTag`, `setTagsAuto`
  (hati-hati: `setTagsAuto` menulis ke file musik).
- Options: `loadSecurity` (padanan konsep Load Lock), `endOfSongWarning`, `nonColoredPoi`, `fluidAnalysis`.
- Performance: `stemsRealtimeSeparation`, `stemsSavedStems`, `analyzeSongsOnView`, `skinFPS`.
- Khusus migrasi: ada option `rekordboxFolder` (path library Rekordbox) dan kelompok `cdjExport*`
  (ekspor ke flashdisk CDJ, termasuk `cdjExportCuesAsMemoryPoints`). Riset dulu apa yang dibaca dan
  ditulisnya (lihat Fase S7).

**DDJ-FLX4 (temuan awal dari sumber resmi; lengkapi dan verifikasi):**
- Manual hardware VirtualDJ untuk FLX4: butuh lisensi Pro Infinity, Subscriber, atau PLUS agar
  controller berfungsi penuh (tanpa itu, controller hanya aktif 10 menit setiap VirtualDJ dibuka).
  Catat ini sebagai syarat di `docs/AUDIO_SETUP.md` atau `README.md`; lisensi tidak ikut profil.
- Mapping bawaan pabrik FLX4 menyediakan fungsi yang dijelaskan di manual itu, dan bisa disesuaikan
  lewat aksi VDJScript. Mode pad memilih halaman pad VirtualDJ, dan halaman bawaan tiap mode bisa
  diganti (itulah yang sudah dipakai profil ini untuk Stems S dan Stems R).
- Mikrofon di panel belakang FLX4 masuk langsung ke Master Out hardware, bukan bagian audio USB.
  Kalau suara master tidak keluar lewat FLX4 (mis. pakai speaker laptop atau soundcard lain), tombol
  Master Level di FLX4 tidak akan mengubah volume kecuali kunci `ONINIT` di tab Mapping diubah.
  Aku memang kadang memakai audio lewat FLX4 dan kadang langsung dari laptop, jadi dokumentasikan
  dua skenario ini di `docs/AUDIO_SETUP.md` (tanpa menyimpan ID perangkat audio).
- Hardware Diagram Rekordbox untuk FLX4 mencatat bahwa Vinyl mode tidak bisa dinyalakan/dimatikan dari
  FLX4 di Rekordbox, hanya lewat shortcut keyboard Rekordbox. Cek apa padanannya di VirtualDJ
  (`vinylMode` dan shortcut keyboard) dan samakan di mapper keyboard bila perlu.
- Keadaan profil sekarang: FLX4 memakai mapping bawaan pabrik (mapper kustom FLX4 pernah membuat
  controller tidak responsif dan sudah dilepas), mapper keyboard kustom `Keyboard - RB-Style`, dan
  pad page kustom (Stems S, Stems R, RB Pad FX 1/2, RB Loops, RB Beat Jump, RB Key Shift).

Kategori di layar Options & Tweaks-ku: Automation, Controls, Interface, Audio, Video, Karaoke,
Controller, Timecode, Sampler, Browser, Tags, Automix, Internet, Record, Broadcast, Options,
Performance, All. Nama kategori di daftar resmi bisa sedikit beda (Interface = Skins, Controller =
Controllers). Verifikasi di layar lewat tombol **All** dan kotak **Search**.

---

## 5. Fase kerja

### Fase S1: Inventaris Preferences Rekordbox 7 (read-only)
Baca manual Rekordbox 7 bagian `[Preferences] window` sampai tuntas. Buat
`docs/RB7_PREFERENCES_INVENTORY.md`: setiap kategori dan tab (View, Audio, Analysis, Controller,
Extensions, Advanced, DJ System, Keyboard shortcut, dan lainnya yang ada), setiap item, nilai yang
mungkin, nilai bawaan, dan nomor halaman. Tandai item yang hanya relevan untuk hardware CDJ/XDJ atau
fitur cloud.

### Fase S2: Inventaris VirtualDJ Options (read-only)
1. Dari daftar resmi, buat inventaris per kategori ke `docs/VDJ_OPTIONS_INVENTORY.md`.
2. Baca (jangan ubah) `settings.xml` VirtualDJ di laptop ini dan catat, per kunci: nilai sekarang,
   bentuk nilainya, dan apakah ditandai `modified`. Jangan mencetak data pribadi, path, atau lisensi.
3. Catat kunci yang ada di UI tapi tidak ada di daftar resmi, dan sebaliknya.

### Fase S3: Matriks kemiripan
Buat `docs/SETTINGS_PARITY.md`. Satu tabel per kategori Options & Tweaks (urutan sesuai layar).
Kolom: **Setting Rekordbox 7 (nilai yang kupakai/bawaan) | Option VirtualDJ | Nilai yang disarankan |
Alasan dan sumber | Status | Cara menerapkan | Risiko**.
- Status: `SUDAH`, `BISA DIATUR`, `SEBAGIAN`, `TIDAK ADA PADANAN`, `BELUM TERVERIFIKASI`.
- Cara menerapkan: `settings.keep.json`, `skin`, `pad page`, `mapper`, atau `MANUAL via UI`.
- Risiko: rendah, sedang, tinggi (mis. mengubah perilaku jog, audio, atau menulis ke tag file).
- Sertakan juga kolom/bagian terpisah untuk perbedaan **konsep** (mis. Quantize di Rekordbox adalah
  satu tombol per deck, di VirtualDJ ada beberapa opsi terpisah: loop, set cue, scratch).
- Isi kolom "Setting Rekordbox 7" dari Fase S1. Untuk nilai yang sebenarnya kupakai di Rekordbox
  (bukan bawaan), tandai "tanya Malik" dan kumpulkan di satu daftar pertanyaan singkat.

### Fase S3b: Paritas tombol dan setting DDJ-FLX4 (read-only)
Tujuan: saat aku memakai FLX4 di VirtualDJ, tombol, mode pad, dan perilaku controller terasa sama
seperti saat memakai FLX4 dengan Rekordbox 7.

1. **Inventaris sisi Rekordbox.** Dari Hardware Diagram resmi Pioneer (sumber 5), buat
   `docs/FLX4_RB_CONTROLS.md`: setiap kontrol bernomor (jog, browse, load, sync, cue, play, tempo
   slider dan tempo range, loop, Beat FX, pad mode, performance pad, EQ, filter, trim, channel fader,
   crossfader, headphone cue, dst.) dengan **fungsi normal** dan **fungsi Shift**. Untuk pad,
   rinci per mode (Hot Cue, Pad FX 1, Beat Loop, Beat Jump, Sampler, Keyboard, Pad FX 2, Key Shift)
   beserta fungsi tiap pad 1 sampai 8, normal dan Shift. Catat juga setting Rekordbox yang memengaruhi
   FLX4 (kategori Controller di Preferences, mis. perilaku jog, quantize, efek) dari Fase S1.
2. **Inventaris sisi VirtualDJ.** Dari manual hardware FLX4 VirtualDJ (sumber 6) dan keadaan profil
   sekarang (`docs/FLX4_PAD_MAP.md`, `settings.keep.json`), buat `docs/FLX4_VDJ_CONTROLS.md` dengan
   struktur yang sama: fungsi bawaan tiap kontrol (normal dan Shift) di VirtualDJ. Mapper pabrik
   FLX4 terenkripsi, jadi untuk hal yang tidak tertulis di manual jangan menebak: tandai
   "belum terverifikasi, cek fisik di tes akhir".
3. **Matriks `docs/FLX4_PARITY.md`.** Satu baris per kontrol (dan per pad per mode):
   **Kontrol | Rekordbox 7 (normal / Shift) | VirtualDJ sekarang (normal / Shift) | Selisih |
   Cara menutup selisih | Risiko**. Cara menutup selisih, dari paling aman ke paling berisiko:
   (a) sudah sama, (b) ganti halaman pad bawaan lewat pengaturan pad page, (c) ubah option
   VirtualDJ (mis. `controllerTakeoverMode`, `jogSensitivity*`, `cueMode`, `pitchRange`,
   `vinylMode`), (d) ubah lewat aksi VDJScript pada kontrol itu (mekanisme penyesuaian mapping
   yang didukung VirtualDJ; riset caranya dari manual resmi), (e) terima perbedaannya dan tulis di
   dokumen. Prioritaskan (a) sampai (c). Pakai (d) hanya untuk selisih yang benar-benar mengganggu
   alur kerjaku, satu kontrol per perubahan.
4. Selisih yang mengubah target Stems yang sudah disepakati (Beat Jump = Stems S, Shift + Beat Jump =
   Stems R) harus ditulis jelas: fungsi Rekordbox apa yang digantikan dan di mana fungsi itu pindah
   (mis. Beat Jump dan Beat Loop asli tersedia di halaman pad lain atau lewat Shift mana).
5. Tambahkan kolom "Perlu cek fisik di tes akhir" untuk setiap baris yang berstatus belum
   terverifikasi. Daftar itu menjadi bahan checklist tes akhir (Fase S8).

### Fase S4: Tinjauan bersama (BERHENTI di sini)
Serahkan `docs/SETTINGS_PARITY.md`, `docs/FLX4_PARITY.md`, dan daftar pertanyaan. Tunggu aku
mencoret, menyetujui, dan menjawab. Jangan mengubah apa pun sebelum itu.

### Fase S5: Terapkan yang disetujui (bertahap)
Urutan dari risiko rendah ke tinggi, satu kategori per iterasi:
1. Browser dan Tags (tampilan library, kolom, font, history, `getRatingFromTags`, dll.).
2. Interface/Skins (waveform, key display, time display, beat counter, cue display).
3. Automation dan Controls (quantize, cue mode, hot cue, loop, master tempo, pitch range, reset on load).
4. Audio (hanya perilaku, bukan perangkat) dan Controller (jog, takeover). Ini paling berisiko
   untuk perasaan jog dan respons controller, jadi kerjakan paling akhir dan beri catatan jelas
   di checklist tes akhir.
5. Performance, Options, Sampler, Automix: hanya yang disetujui.
6. **Tombol dan setting DDJ-FLX4** (dari `docs/FLX4_PARITY.md`), kategori PALING AKHIR karena paling
   berisiko membuat controller tidak responsif:
   - Urutan: (b) pad page, (c) option, baru (d) VDJScript per kontrol. Satu kontrol atau satu mode pad
     per iterasi, masing-masing dengan backup dan commit lokal sendiri.
   - Setelah setiap perubahan tipe (d), pastikan Rollback tetap bisa dijalankan tanpa FLX4
     (rollback hanya menyalin file), dan tulis di `docs/CHANGES.md` kontrol mana yang berubah dan
     apa fungsi barunya.
   - Perbarui `docs/FLX4_PAD_MAP.md` dan `docs/SHORTCUTS.md` agar cocok dengan hasil akhir, termasuk
     memperbaiki indeks `PIFLX4-page*` yang tidak cocok antara dokumen dan `settings.keep.json`.
   - Perubahan audio per laptop (FLX4 sebagai soundcard atau speaker laptop, kunci `ONINIT`) hanya
     didokumentasikan di `docs/AUDIO_SETUP.md`, bukan dimasukkan ke profil portabel.

Untuk tiap iterasi (tanpa tes manual dariku):
- Pastikan VirtualDJ tertutup (`Detect-VDJHome.ps1`, `IsRunning=False`). Backup baru dengan nama
  yang jelas (catat folder backup per kategori).
- Perbarui `settings.keep.json` dan daftar kunci di script (jika perlu), jalankan
  `Import-VDJProfile.ps1 -WhatIf`, lalu import sungguhan.
- Pemeriksaan otomatis: `settings.xml` masih XML valid, kunci yang diubah memang sesuai rencana,
  tidak ada kunci terlarang yang ikut berubah, dan `Check-Secrets.ps1` BERSIH.
- Commit LOKAL dengan pesan per kategori (jangan push dulu). Catat di `docs/CHANGES.md`.
- Kalau pemeriksaan otomatis gagal: `Rollback-VDJProfile.ps1` ke backup kategori itu, catat
  penyebabnya, dan lanjut hanya jika aman. Laporkan ke aku di ringkasan akhir.

### Fase S6: Yang hanya bisa lewat UI
Untuk setting yang tidak bisa diotomatisasi (mis. kolom browser tertentu, panel skin, tata letak),
buat panduan klik-demi-klik di `docs/MANUAL_STEPS.md`, lengkap dengan nama menu persis di VirtualDJ
2026 b9644. Pakai tombol **Show modified** di Options & Tweaks sebagai cara verifikasi: setelah semua
selesai, daftar "modified" harus sama dengan yang tercatat di `settings.keep.json`.

### Fase S7: Migrasi library Rekordbox (RISET DULU, jangan eksekusi)
Riset di manual resmi VirtualDJ: bagaimana VirtualDJ membaca library Rekordbox (option
`rekordboxFolder`), apa saja yang terbaca (playlist, hot cue, memory cue, beat grid, rating, warna),
apa yang tidak, dan apakah ada risiko menimpa data. Tulis temuannya ke `docs/LIBRARY_MIGRATION.md`
beserta rencana langkah dan peringatan. **Jangan menjalankan apa pun** dan jangan menyentuh database
Rekordbox. Tunggu persetujuanku, dan minta aku membuat backup library Rekordbox lebih dulu
(Rekordbox: File > Library > Backup Library).

### Fase S8: Tes manual akhir (satu kali) dan penutup
1. Beri aku SATU checklist tes manual gabungan, diurutkan per kategori yang diubah di S5
   (apa yang dibuka atau ditekan, hasil yang diharapkan, dan tombol FLX4 yang perlu dicoba untuk
   perubahan Audio/Controller). Sertakan juga langkah verifikasi **Show modified** dari S6.
   Aku yang menjalankan, lalu melapor.
   Checklist itu WAJIB memuat tabel FLX4 yang bisa kuisi: **tombol/pad (normal dan Shift) | yang
   seharusnya terjadi (sama seperti Rekordbox) | yang terjadi di VirtualDJ**. Isinya semua baris
   `FLX4_PARITY.md` yang diubah atau berstatus "perlu cek fisik", diurutkan: perubahan mapper
   FLX4 (tipe d) DITES PALING DULU, lalu pad page, lalu option, lalu kategori lain. Sertakan
   langkah darurat di bagian atas checklist: kalau FLX4 tidak responsif, tutup VirtualDJ dan
   jalankan `Rollback-VDJProfile.ps1` ke backup kategori FLX4 terakhir.
2. Kalau ada yang tidak sesuai: tentukan kategori penyebab dari urutan commit lokal, batalkan
   kategori itu dengan `Rollback-VDJProfile.ps1` (backup kategori terkait), dan perbaiki.
3. Setelah aku konfirmasi tes lolos: perbarui `docs/STATUS.md` (tambahkan persentase kemiripan
   settings baru) dan `docs/CHANGES.md`.
4. `Export-VDJProfile.ps1`, `Check-Secrets.ps1` BERSIH, push semua commit, verifikasi repo tetap PRIVATE.
5. Laporan akhir: apa yang sudah semirip Rekordbox 7, apa yang beda dan kenapa, langkah manual tersisa.

## 6. Format laporan tiap fase
- Yang dikerjakan
- Sumber yang dibaca (URL dan halaman)
- Hasil dan temuan (tabel ringkas bila perlu)
- Pertanyaan atau keputusan untukku
