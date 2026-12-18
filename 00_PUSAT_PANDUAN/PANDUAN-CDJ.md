# Panduan CDJ Club (AlphaTheta / Pioneer)

Terakhir dicek: 2026-12-18 (tugas penutup: J: diformat FAT32 dan kosong)

Panduan ini untuk membawa lagu dari library `E:\MAIN\LIBRARY DJ` ke CDJ di club. Prinsipnya: **yang menulis USB untuk CDJ adalah VirtualDJ, djay, atau rekordbox**, bukan alat buatan kita. Hub hanya mengecek lagu sebelum diekspor.

---

## 1. Pilih format USB sesuai CDJ di club

| CDJ di club | Format database di USB | Sistem berkas USB | Format lagu |
|---|---|---|---|
| CDJ-3000X, XDJ-AZ, Opus Quad, Omnis Duo | OneLibrary (atau Device Library lama) | FAT32 atau exFAT | MP3, AAC, WAV, AIFF, FLAC, ALAC |
| CDJ-3000, XDJ-XZ | **Device Library lama** | FAT32 atau exFAT | MP3, AAC, WAV, AIFF, FLAC, ALAC |
| CDJ-2000NXS2 | Device Library lama | **FAT32** paling aman | MP3, AAC, WAV, AIFF, FLAC, ALAC |
| CDJ-2000NXS, 900NXS, 2000, lebih lama | Device Library lama | **FAT32** | MP3, AAC, WAV, AIFF (**tanpa FLAC/ALAC**) |

Aturan umum:
- **NTFS tidak terbaca** di CDJ mana pun.
- WAV/AIFF harus **16 atau 24 bit**. WAV **32-bit float** tidak main di CDJ.
- Sample rate maksimal 96 kHz (CDJ baru) atau 48 kHz (CDJ lama).
- Tidak tahu CDJ-nya apa? Pakai **USB FAT32 + MP3 320 / WAV 16-24 bit + Device Library lama**. Ini terbaca di hampir semua club.
- Bawa **dua USB** berisi sama (cadangan bila satu rusak).

Flashdisk `J:` (label `DJ`) diformat ulang **FAT32** (124 GB, 2026-12-18, kosong untuk membangun ulang library): terbaca di CDJ-3000/3000X, CDJ-2000NXS2, dan CDJ lama. Catatan: CDJ-2000NXS2 **tidak** membaca exFAT (hanya FAT16/FAT32/HFS+).

---

## 2. Cek lagu sebelum ekspor ("siap club")

### Di DJ Crate (paling mudah)
1. Buka **DJ Crate** > **Library Hub**.
2. Di kartu **Club ready (CDJ)** pilih jenis CDJ (CDJ-3000 / 3000X, CDJ-2000NXS2, atau CDJ-2000NXS or older).
3. Klik **Check for club**.
4. Lagu bermasalah tampil dengan alasannya. Klik **Show** untuk membuka lokasinya di Explorer. Tidak ada file yang diubah.

### Lewat perintah (lebih lengkap, termasuk cek USB)
Dari folder `C:\08_VIBECODE_PROJECT\djlibandro\hub`:

```powershell
python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" club-check --all-songs --usb "J:\"
```

Pilihan:
- `--target cdj3000` (bawaan), `--target nxs2`, atau `--target old` untuk CDJ lama.
- `--crate "Nama Crate"` hanya satu crate (crate dari HP), `--folder "<folder>"` semua lagu di satu folder, `--all-songs` seluruh library.
- `--usb "J:\"` ikut mengecek sistem berkas USB dan apakah ruang kosongnya cukup.
- Hasil `"ready": true` = siap. Kode keluar 0 = siap, 1 = ada yang perlu diperbaiki.

Hasil cek pertama (2026-12-18, 187 lagu, target CDJ-3000): **5 WAV 32-bit float** tidak akan main di CDJ:
`BY YOUR SIDE X WHERE ARE YOU NOW (LUCENNE).wav`, `E85 to TIMELESS nvnd (mash).wav`, `Highest In The Room Masterchain.wav`, `SHOWER - BECKY G (OMAYJA EDIT) EXTENDED WAV.wav`, `ukg/often the weeknd ukg remix.wav`. Untuk CDJ lama ada tambahan 2 lagu FLAC di folder `HIPHOP SERATO`. Solusi: buat salinan 24-bit WAV/AIFF (misalnya lewat ekspor ulang di DAW), simpan sebagai lagu baru; file asli tidak diubah oleh sistem.

---

## 3. Ekspor ke USB

### Jalur A: VirtualDJ CDJ Export (cue VirtualDJ ikut)
1. Colok USB club (lihat bagian 1 untuk format).
2. Di VirtualDJ, siapkan playlist/crate club (crate dari HP ada di `_CRATES` setelah **Export crates for VirtualDJ** di DJ Crate).
3. Klik kanan playlist > **Export** > **CDJ**. Untuk CDJ-3000 pilih opsi **CDJ-2000** (format Device Library lama).
4. Setelah gig, colok USB lagi: perubahan hot cue di CDJ bisa disinkron balik ke VirtualDJ.
5. VirtualDJ hanya punya hot cue; memory cue rekordbox tidak ada.

### Jalur B: djay Pro OneLibrary (cue TrackSense ikut)
1. Di djay Pro, buka lagu, cek **Magic Cue Points**, lalu simpan: mode cue pad > menu **Bank A** > **+ Save** (atau klik kanan lagu > **Save Magic Cue Points**).
2. Masukkan lagu ke satu playlist club.
3. Klik kanan playlist > **Add to USB Library** > pilih USB.
4. Hanya untuk CDJ yang membaca OneLibrary (bagian 1). CDJ lama tidak bisa dari djay.

**Hasil uji nyata 2026-12-18** (3 lagu, USB `J:`):
- djay menulis 8 hot cue bernama (Intro, Verse, Chorus, Drop, Buildup, Breakdown, Outro) + beatgrid ke berkas analisis USB (`PIONEER\USBANLZ\...\ANLZ0000.EXT`). Diperiksa langsung dari berkas: 3 dari 3 lagu punya 8 cue bernama. Jadi **CDJ yang membaca OneLibrary akan menampilkan cue djay**.
- djay **tidak mengubah** file lagu di `E:` (SHA-256 sama sebelum/sesudah) dan **tidak memperbarui** database Device Library lama (`export.pdb`). Artinya CDJ-3000 biasa tidak melihat lagu yang diekspor djay; hanya pemain OneLibrary.
- djay menyalin lagu ke `J:\Contents\...` (tambah ±20 MB untuk 3 lagu).
- VirtualDJ 2026 **membaca** USB itu tanpa crash: playlist `TES DJAY ONELIBRARY` tampil di **OneLibrary > J: (DJ)**, lengkap dengan judul, BPM, dan key. **Hot cue djay tidak ikut** ke deck VirtualDJ (pad kosong, POI Editor kosong). Jadi cue djay saat ini hanya sampai ke CDJ, belum ke VirtualDJ.

#### Cue djay otomatis ke VirtualDJ (R2c, 2026-12-18)
Alurnya: analisis lagu di **djay Pro** (cue AI Intro/Verse/Drop, beatgrid). djay menyimpan cue di databasenya sendiri (`Music\djay\djay Media Library\MediaLibrary.db`). **Hub watcher** membaca salinan database itu setiap kali djay menyimpan sesuatu (paling sering tiap 60 detik), lalu memasang cue ke file lagu di library sebagai tag Serato. VirtualDJ membacanya saat lagu dimuat (`getCuesFromTags = always`). Tidak perlu ekspor USB dan tidak perlu satu per satu.

- Manual sekali jalan: tombol **Add djay cues now** di DJ Crate (Library Hub), atau `python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" djay-cues --apply`.
- Format: MP3, WAV, AIFF. FLAC/M4A dilewati.
- Aman: isi audio dicek sama sebelum/sesudah. Tag Serato lama milik pihak lain tidak ditimpa. Tag yang dulu dipasang Hub diperbarui bila cue di djay diubah.
- Lagu yang sudah punya cue VirtualDJ sendiri tetap memakai cue VirtualDJ (lihat catatan di bawah).
- Ke CDJ: ekspor dari VirtualDJ (cue ikut, `cdjExportAutoSyncCues = Full`) atau langsung dari djay ke USB.
- Uji nyata: WAV *RUNAWAY* dengan cue djay, 8 pad tampil di VirtualDJ, Cue 2 di 00:14.545 sama dengan djay. Database djay hanya disalin, tidak pernah ditulis.

#### Membawa cue djay ke VirtualDJ (R2b, 2026-12-18)
VirtualDJ tidak mengambil cue dari OneLibrary, tetapi **membaca cue dari tag Serato** di berkas MP3 (opsi VirtualDJ `getCuesFromTags`, bawaan "for new files"). Hub punya perintah yang memindahkan cue djay dari USB ke tag itu:

```powershell
python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" djay-cues --usb "J:\"
```

- Bawaan **dry-run** (hanya laporan). `--apply` baru menulis. `--folder` untuk folder lain.
- Lagu USB dicocokkan ke lagu library lewat sidik isi audio (bukan nama), jadi salinan djay `-259sv.mp3` tetap ketemu.
- Hanya tag ID3 `Serato Markers2` yang ditambah; isi audio dicek sama sebelum/sesudah. Lagu yang **sudah punya** tag Serato Markers2 dilewati (cue Serato lama aman), kecuali `--overwrite`.
- Saat ini hanya MP3.

Hasil uji pada **salinan** di `C:\dj-test\r2` (file asli tidak disentuh):
- *Ale - Heroes*: 8 hot cue bernama muncul di pad VirtualDJ (Intro, Verse, Chorus, Verse, Chorus, Drop, Chorus, Outro). Posisi **sama persis** dengan djay (Drop 02:19.183 = 139.183 ms, tepat di beat 320).
- *Party Funk*: VirtualDJ sudah mengenal lagu ini sejak 2026-12-12, jadi ia memakai data lamanya (1 cue) dan tidak membaca tag baru. Lagu yang sudah ada di database VirtualDJ butuh `getCuesFromTags = always` (setelan VirtualDJ) agar tag dibaca ulang.
- Dry-run di library asli: 1 lagu siap ditulis (Heroes), 2 lagu dilewati karena sudah punya tag Serato (Party Funk, Rock That Body).
- **Diterapkan ke library asli (izin Malik, 2026-12-18):** cue djay ditulis ke `FILE LAGU\Ale - Heroes (We Could Be) @JJTBEATZ (HOUSE REMIX).mp3` (isi audio sama, dicek). Setelan VirtualDJ `getCuesFromTags` diubah dari "for new files" ke "always". Backup file + `settings.xml` lama: `C:\backup\pre_r2b_cues_20261218`. Dicek di VirtualDJ: 8 pad cue djay tampil untuk file asli di E:.
- Catatan: lagu yang **sudah punya cue VirtualDJ sendiri** (contoh Party Funk, 1 cue) tetap memakai cue VirtualDJ walau setelan "always". Untuk lagu seperti itu cue VirtualDJ lama harus dihapus dulu di VirtualDJ (keputusan Malik per lagu).

### Jalur C: rekordbox (cadangan)
Malik punya rekordbox 7.2.19. Hindari 7.2.12 (bug ekspor USB). rekordbox bisa menulis Device Library dan OneLibrary sekaligus ke satu USB.

---

## 4. Uji USB sebelum gig

1. Jalankan cek siap club dengan `--usb` (bagian 2).
2. Colok USB ke laptop, buka di VirtualDJ (**OneLibrary** atau folder USB): pastikan playlist dan lagu tampil.
3. Kalau sempat, coba di CDJ (studio/teman/club saat soundcheck): muat 2-3 lagu, cek hot cue dan beatgrid.
4. Bawa USB kedua berisi sama.

---

## 5. Yang sengaja tidak dilakukan sistem

- Hub **tidak menulis** database USB CDJ (`export.pdb` / OneLibrary): formatnya tertutup dan risiko USB rusak di club.
- Hub **tidak mengonversi** lagu otomatis (misalnya 32-bit ke 24-bit). Cek siap club hanya melaporkan; Malik memutuskan.
- Uji VirtualDJ **CDJ Export** ke flashdisk `J:` belum dijalankan, karena `J:` berisi ekspor rekordbox milik Malik (`export.pdb`) yang bisa tertimpa. Uji ini sebaiknya memakai **flashdisk kosong kedua**.
