# R1 - Riset Saran Improvement DJ Environment (Jangka Panjang + CDJ Club)

Terakhir dicek: 2026-12-18 (Claude Code `/semua`, thread riset saran)

Ringkasan 3 baris:
1. Mesin integrasi sudah lengkap (P0-P8, A1, U1). Celah jangka panjang terbesar ada di **keamanan data** (backup masih satu atap dengan PC), **kualitas lagu masuk** (unduhan Soulseek bisa "320 palsu"), dan **jalur ke CDJ club** yang belum ada sama sekali.
2. Kabar baik untuk CDJ: **VirtualDJ 2026 sekarang bisa mengekspor USB untuk CDJ** (format lama "Device Library" dan format baru **OneLibrary**), lengkap dengan playlist, hot cue, dan beatgrid. Jadi sistem ini bisa nyambung ke CDJ tanpa melanggar aturan "tidak menulis database DJ".
3. Saran dibagi 4 kelompok prioritas (Menang cepat, Proyek bernilai, Nanti, Sengaja tidak disarankan). Semua ini **hanya saran**: tidak ada kode atau file aplikasi yang diubah. Malik yang memilih.

Cara riset: baca PRD v2.0, `KONTEKS-AI.md`, `laporan\A1-audit-integrasi-publik.md`, `laporan\P8-uji-penuh-rutinitas.md` §7, `PANDUAN-HARIAN.md`, cek cepat kode (`AndroidManifest.xml`, `hub\libcore_py\backup.py`, `cli.py`, `MyTagRules.kt`, `spec.md` S8). Lalu banding dengan Rekordbox, Serato, Engine DJ, Lexicon, MIXO, Mixed In Key, Fakin' The Funk, Navidrome, Plexamp, Syncthing, slskd/slskdN, Tailscale, Kopia/restic, dan forum DJ (daftar sumber di §8).

Cara baca tabel: **Dampak** T/S/R = tinggi/sedang/rendah untuk kenyamanan Malik jangka panjang. **Usaha** K/S/B = kecil (≤ 1 sesi), sedang (1-3 sesi), besar (> 3 sesi). Kolom **Cocok PRD** = apakah saran ini aman terhadap aturan PRD §04/§18.

---

## 1. Kondisi sekarang singkat (titik awal)

| Bagian | Sudah bagus | Celah yang ditemukan |
|---|---|---|
| Library `E:` + sinkron HP | Event log per perangkat, karantina, Syncthing 2 arah, audit mingguan, `doctor`, tray | Satu HDD USB exFAT jadi sumber utama; HP bukan backup (hapus ikut tersebar) |
| Backup | `backup-audio` ke `C:\backup\audio` + SHA-256 | Backup di PC yang sama (bukan "di luar rumah"); `robocopy /E` **menimpa** file di backup bila file asli berubah (tag rusak ikut tersalin); tidak ada riwayat versi |
| Lagu masuk (Soulseek, browser, HP) | Watcher, nama seragam, `dupes` lewat sidik suara | Tidak ada cek "bitrate palsu"; tidak ada daftar "lagu dicari" otomatis untuk link SoundCloud mati |
| `djlibandro` HP | Inbox, MyTag (GENRE/ENERGY/VOCAL/STATUS), Local Library, Soulseek, Settings Library & PC | Tidak bisa menerima "Share" dari aplikasi SoundCloud/browser (manifest hanya `MAIN` + `MEDIA_BUTTON`); tidak tahu lagu mana yang sudah dimainkan |
| VirtualDJ | Crate & kolom MyTag via `export-vdj`, stem, profil FLX4 | Ekspor crate masih tombol manual; riwayat main (History) tidak kembali ke library; database VDJ (cue point berjam-jam kerja) tidak masuk cek mingguan |
| CDJ club | Belum ada | Tidak ada jalur, aturan USB, atau cek kecocokan format |

---

## 2. Prioritas utama: kompatibilitas CDJ (AlphaTheta / Pioneer)

### 2.1 Jawaban singkat

**Ya, bisa kompatibel**, dengan satu syarat penting: yang menulis USB untuk CDJ adalah **VirtualDJ sendiri** (atau rekordbox), bukan alat buatan kita. Alasannya: format database USB CDJ tertutup dan sering berubah; PRD §04 juga melarang menulis database internal aplikasi DJ. Sistem kita cukup menyiapkan **lagu, crate, dan tag** yang rapi, lalu VirtualDJ yang mengekspor.

### 2.2 Fakta yang ditemukan

| Fakta | Arti untuk Malik | Sumber |
|---|---|---|
| VirtualDJ punya **CDJ Export**: siapkan folder/playlist di VDJ, ekspor ke USB, main di CDJ. Perubahan cue bisa disinkron dua arah (VDJ ke CDJ, CDJ ke VDJ). | Cue yang Malik buat di rumah (FLX4) ikut ke club. | [S1] |
| Untuk **CDJ-3000**, pilih opsi "CDJ-2000" di CDJ Export (format Device Library lama). | Satu setelan aman untuk mayoritas club. | [S1], [S2] |
| Sejak 2026-09, **VirtualDJ 2026 resmi mendukung OneLibrary**: ekspor USB dengan playlist, hot cue, beatgrid; main di CDJ-3000X, CDJ-1500X, XDJ-AZ, XDJ-AN, Opus Quad, Omnis Duo. | Pemain baru di club bisa membaca USB dari VDJ secara resmi. Versi VDJ Malik (b9644) **BELUM DIKETAHUI** sudah memuat fitur ini; cek di menu Export. | [S3], [S4] |
| AlphaTheta: CDJ-3000X/Opus Quad/Omnis Duo/XDJ-AZ membaca OneLibrary; **CDJ-3000 dan XDJ-XZ tetap membaca Device Library lama**. | USB club sebaiknya berisi **dua format sekaligus** (VDJ dan rekordbox 7 bisa menulis keduanya ke satu USB). | [S5] |
| rekordbox **7.2.12** punya bug ekspor USB (lagu gagal dimuat di CDJ). | Bila pakai rekordbox, hindari versi itu. Malik punya 7.2.19 (cek catatan rilis sebelum dipakai). | [S5] |
| CDJ-3000 / 3000X: format **MP3, AAC, WAV, AIFF, FLAC, ALAC**; filesystem **FAT16/FAT32/exFAT/HFS+**, **NTFS tidak**. | USB NTFS tidak terbaca. | [S6], [S7] |
| CDJ lama: **CDJ-2000NXS / 900NXS / 2000 / 900 tidak bisa FLAC**; FLAC/ALAC baru ada sejak CDJ-2000NXS2. exFAT juga tidak dijamin di pemain lama. | Club dengan CDJ lama: FLAC tidak main, USB exFAT bisa tidak terbaca. Paling aman: **FAT32 + MP3/WAV/AIFF**. | [S8], [S9] |
| VirtualDJ hanya kenal **hot cue**, rekordbox punya hot cue + memory cue. | Di CDJ, yang muncul adalah hot cue. Cukup untuk sebagian besar DJ, tapi memory cue tidak ikut. | [S10] |
| Alat pihak ketiga (MIXO, Lexicon) bisa mengonversi library antar aplikasi dan kini MIXO bisa ekspor USB rekordbox langsung. | Cadangan bila ekspor VDJ bermasalah. Berbayar dan ada laporan cue hilang. | [S10], [S11], [S12] |

### 2.3 Saran alur CDJ yang cocok dengan sistem ini

| Langkah | Siapa | Keterangan |
|---|---|---|
| 1. Tandai lagu untuk club | Malik di HP (`djlibandro`) atau DJ Crate | Pakai crate khusus, misal `CLUB - <nama acara>`, atau `STATUS=Ready`. Sudah didukung event `crate.*` / `track.tagged`. |
| 2. Crate muncul di VDJ | Hub (`export-vdj`) | Sudah ada. Saran C3 (§3) membuat ini otomatis. |
| 3. Cek "siap club" | Hub (baru, hanya baca) | Lihat saran **C1**: cek format, sample rate, panjang nama file, total ukuran vs kapasitas USB. |
| 4. Ekspor ke USB | Malik di VirtualDJ | Klik kanan crate > Export > CDJ (Device Library, opsi CDJ-2000) dan, bila ada, OneLibrary. USB **FAT32** (atau exFAT bila yakin club pakai CDJ-3000/3000X). |
| 5. Uji USB sebelum berangkat | Malik | VDJ: buka USB sebagai sumber dan cek playlist + cue; atau rekordbox 7 > Devices. FLX4 tidak bisa membaca USB, jadi uji di laptop. |
| 6. Bawa 2 USB | Malik | Kebiasaan umum DJ club: satu utama, satu cadangan isi sama. |
| 7. Setelah gig | Malik di VDJ | Colok USB, sinkron balik cue yang diubah di CDJ (fitur CDJ Export). Riwayat main bisa masuk library lewat saran **B4**. |

### 2.4 Saran CDJ (masuk tabel prioritas)

| No | Saran | Dampak | Usaha | Cocok PRD |
|---|---|---|---|---|
| C1 | **Cek "siap club"** di Hub + tombol di Library Hub: untuk satu crate, laporkan lagu FLAC (tidak main di CDJ lama), format lain di luar MP3/AAC/WAV/AIFF/FLAC/ALAC, sample rate > 96 kHz, nama file terlalu panjang/karakter aneh, total ukuran vs USB. Hanya laporan, tidak mengubah file. | T | K | Ya (hanya baca) |
| C2 | **Panduan `PANDUAN-CDJ.md`**: format USB, pilihan Device Library vs OneLibrary per model CDJ, langkah ekspor VDJ, uji USB, checklist gig 2 USB. | T | K | Ya (dokumen) |
| C3 | **Crate club = satu ketuk dari HP**: crate berawalan `CLUB` otomatis diekspor ke `_CRATES` saat event masuk, jadi tinggal buka VDJ lalu Export CDJ. | S | K | Ya |
| C4 | **Ekspor `rekordbox.xml`** dari Hub (sudah direncanakan PRD §10 `exporters/rekordbox-xml`): playlist + lokasi file, tanpa cue. Jalur cadangan bila CDJ Export VDJ gagal: rekordbox impor XML > analisis > ekspor USB. | S | S | Ya (file XML terpisah, tidak menulis DB rekordbox) |
| C5 | **Cek versi VDJ untuk OneLibrary** dan catat di `vdj-profile\docs\STATUS.md`; uji sekali ekspor ke `J:` (`PIONEER`) lalu baca balik. | T | K | Ya |
| C6 | Hub menulis USB CDJ sendiri (export.pdb / OneLibrary) | - | B | **Tidak disarankan**: format tertutup, risiko USB rusak di club, melanggar semangat PRD §04. |

---

## 3. Saran lain per bagian

### 3.1 A. Keamanan data (fondasi jangka panjang)

| No | Saran | Kenapa | Dampak | Usaha | Cocok PRD |
|---|---|---|---|---|---|
| A1 | **Salinan ketiga di luar rumah** (aturan 3-2-1: 3 salinan, 2 media, 1 di luar lokasi). Pilihan murah: HDD kedua yang dibawa ke tempat lain dan diperbarui bulanan dengan `backup-audio`. | Sekarang `E:` dan `C:\backup\audio` ada di meja yang sama; HP bukan backup karena hapus/rusak ikut tersinkron. Kebakaran, pencurian, atau lonjakan listrik = hilang semua. | T | K | Ya |
| A2 | **Backup berversi** (Kopia atau restic, gratis, snapshot, dedup): ganti atau tambah di samping `robocopy /E`. | `robocopy /E` menyalin ulang file yang berubah, jadi file yang tag-nya rusak akan **menimpa** salinan baik di backup. Snapshot menyimpan versi lama. restic di Windows bisa pakai VSS. | T | S | Ya, asal repositori backup tidak di folder sinkron |
| A3 | **Backup database VirtualDJ dalam cek mingguan** (salin baca-saja `database.xml` + folder `VirtualDJ` di root `E:` ke `C:\backup\vdj\mingguan\<tanggal>`). | Cue, beatgrid, riwayat = jam kerja yang tidak ada di file lagu. Sekarang backup VDJ hanya manual per fase. | T | K | Ya: hanya membaca, tidak menulis/menyinkron DB |
| A4 | **Kesehatan fisik HDD** (`Get-PhysicalDisk` / `Get-StorageReliabilityCounter`) masuk `doctor` dan cek mingguan: suhu, jam nyala, error baca. | `E:` adalah HDD USB tunggal yang pernah "Full Repair Needed". Peringatan dini lebih murah daripada pemulihan. Ketersediaan data SMART lewat USB enclosure **BELUM DIKETAHUI**. | T | K | Ya (hanya baca) |
| A5 | **Pastikan Syncthing "Staggered versioning"** di PC dan HP untuk folder library, dengan umur maksimum jelas (misal 30 hari) dan `.stversions` dikecualikan dari backup (sudah). | Lapisan kedua di samping karantina bila file terhapus/tertimpa dari satu perangkat. | S | K | Ya |
| A6 | **Cek mingguan otomatis** lewat Task Scheduler (saran P8 no 1 yang belum dikerjakan). | Saat ini masih tombol; Setup check hanya oranye setelah 8 hari. | S | K | Ya |

### 3.2 B. Kualitas dan kurasi lagu

| No | Saran | Kenapa | Dampak | Usaha | Cocok PRD |
|---|---|---|---|---|---|
| B1 | **Deteksi "bitrate palsu"** saat lagu masuk: Hub menganalisis potongan frekuensi (spektrum) dan menulis `quality.suspected` bila MP3 "320" sebenarnya dari 128. Tampil sebagai lencana di HP dan Library Hub. Alternatif tanpa kode: Fakin' The Funk (gratis s/d 100 file palsu, €15,99 penuh). | Unduhan Soulseek sering mengaku 320 kbps padahal tidak; di sound system club kualitas rendah terdengar jelas. | T | S | Ya: hanya menandai, tidak menghapus/transcode |
| B2 | **Filter kualitas di layar Soulseek HP**: tampilkan format, bitrate, slot kosong, kecepatan; urutkan WAV/FLAC/320 di atas; sembunyikan < 256 kbps (bisa dibuka). | Mengurangi lagu jelek sejak awal. Bila sebagian sudah ada, cukup urutan & filter. | T | K | Ya |
| B3 | **Wishlist Soulseek**: lagu SoundCloud yang link-nya mati otomatis masuk daftar "Dicari"; Hub mencari ulang tiap beberapa jam dan memberi tahu bila ketemu (unduh tetap Malik yang setujui). Fitur serupa ada di slskdN (fork slskd). | Lagu langka sering baru muncul saat pemiliknya online. | T | S | Ya: unduhan tetap lewat `download.requested` |
| B4 | **Riwayat main kembali ke library**: Hub membaca file History `.m3u` VirtualDJ (baca-saja, terpisah dari `database.xml`) lalu menulis `track.played`. HP menampilkan "Last played", "Never played", "Played at <tanggal>". | Dasar semua kurasi jangka panjang: lagu tak pernah dimainkan, lagu andalan, apa yang sudah dibawakan di acara tertentu (seperti smart crate play count di Serato). | T | S | Ya: tidak menyentuh DB VDJ; butuh tipe event baru (amandemen spec) |
| B5 | **Siklus STATUS lagu**: New > Tested > Ready > Archive, dengan antrean "Review" di HP (lagu `_BARU` yang belum diberi STATUS). Lagu Archive tetap ada, hanya keluar dari crate harian. | Forum DJ: pisahkan lagu aktif, baru, teruji, arsip; bintang 5 = sudah terbukti. STATUS sudah ada di spec S8, tinggal alurnya. | S | S | Ya |
| B6 | **Pasangan "cocok dimix"** (mirip Match di Rekordbox): dari HP tandai "lagu A enak ke lagu B", atau usulan otomatis dari urutan di History VDJ. | Mempercepat menyusun set dari lagu yang sudah terbukti. | S | S | Ya (event baru) |
| B7 | **Bantu isi tag yang kosong** lewat AcoustID/MusicBrainz memakai `fpcalc` yang sudah terpasang: tampil sebagai usulan, Malik yang setujui, hanya untuk file di `_BARU`. | Banyak unduhan tanpa tag. Catatan: edit/bootleg SoundCloud sering tidak ada di MusicBrainz, jadi dampak terbatas. | S | S | Ya, file milik Malik di luar `_BARU` tidak disentuh |

### 3.3 C. Alur harian dan HP

| No | Saran | Kenapa | Dampak | Usaha | Cocok PRD |
|---|---|---|---|---|---|
| H1 | **"Share to djlibandro"**: dari aplikasi SoundCloud/browser tekan Share > djlibandro untuk menyimpan link (`source.linked`), dan dari file manager/WhatsApp untuk mengirim file audio ke `_BARU`. | Sekarang harus salin link lalu buka Local Library > + > tempel. Share sheet memotong 4 langkah jadi 1. | T | K | Ya |
| H2 | **"Last synced" di HP**: `djlibandro` membaca detak Hub/penanda Syncthing di `Music/DJLIB` dan menampilkan "Synced 3 min ago" atau peringatan merah bila > 1 hari. | HyperOS terkenal mematikan Syncthing-Fork di latar (risiko R6/Y0 masih terbuka). Malik perlu tahu sebelum gig apakah HP sudah lengkap. | T | K | Ya |
| H3 | **Checklist HyperOS** di Settings HP / panduan: Autostart ON, Battery "No restrictions", kunci di Recent apps, opsi Syncthing-Fork "Force start / ignore run conditions". | Solusi yang paling sering dilaporkan pengguna Xiaomi di forum Syncthing. | S | K | Ya (dokumen + tautan ke pengaturan) |
| H4 | **Notifikasi "lagu sampai"**: HP memberi tahu "2 new songs from PC" dan tray PC memberi tahu "Soulseek download finished". | Menutup lingkaran "aku sudah minta, sudah sampai belum?". | S | S | Ya |
| H5 | **Soulseek dari luar rumah lewat Tailscale** (sudah opsi U14): panduan pasang + Settings HP menerima alamat Tailscale. | Cari lagu saat di jalan/di venue tanpa membuka port. | S | K | Ya |
| H6 | **Satu bahasa filter di HP, DJ Crate, dan VDJ**: kolom ENERGY/VOCAL/STATUS yang sama dipakai di ketiganya. Sertakan contoh **Filter Folder VDJ** siap salin, misal `days since first seen < 14 and nbplay = 0` (lagu baru belum dimainkan), `top 50 nbplay and days since lastplay < 31` (andalan bulan ini), plus filter berdasarkan segmen `E=` di Comment. | Filter Folder VDJ mengisi diri sendiri; Malik membuatnya sekali di VDJ (alat kita tidak menulis ke VDJ). | S | K | Ya (dokumen) |
| H7 | Widget layar depan / Quick Settings tile "Scan Downloads" | Nyaman tapi bukan masalah nyata saat ini. | R | S | Ya |

### 3.4 D. Pemeliharaan sistem

| No | Saran | Kenapa | Dampak | Usaha | Cocok PRD |
|---|---|---|---|---|---|
| M1 | **"Tes fisik gabungan" dijadwalkan sekali** (FLX4, Y0, laptop kedua, folder unduhan browser) dan ditambah **uji USB CDJ** (C5). | Semua tes fisik masih terbuka; makin lama ditunda makin besar risiko kejutan saat gig. | T | S (waktu Malik) | Ya |
| M2 | **Catatan rilis singkat untuk Malik** tiap rilis HP/PC ("apa yang berubah untuk kamu", 3 baris). | CHANGELOG teknis sulit dibaca cepat. | R | K | Ya |
| M3 | **Rencana pensiun HDD**: catat umur `E:`, ganti tiap 3-5 tahun atau saat A4 memberi peringatan; pindah dengan `robocopy` + audit SHA-256. | HDD USB punya umur; lebih baik terjadwal daripada darurat. | S | K | Ya |

---

## 4. Tabel prioritas gabungan (dampak vs usaha)

### 4.1 Menang cepat (dampak tinggi, usaha kecil): kerjakan duluan

| Urut | No | Saran |
|---|---|---|
| 1 | C2 + C5 | Panduan CDJ + cek fitur OneLibrary di VDJ + uji ekspor ke USB `J:` |
| 2 | C1 | Cek "siap club" (format, FAT32, ukuran) |
| 3 | A1 | Salinan ketiga di luar rumah (HDD kedua) |
| 4 | A3 | Backup DB VirtualDJ di cek mingguan |
| 5 | H1 | Share to djlibandro |
| 6 | H2 | "Last synced" di HP |
| 7 | B2 | Filter kualitas Soulseek |
| 8 | A4 | Kesehatan fisik HDD di `doctor` |

### 4.2 Proyek bernilai (dampak tinggi, usaha sedang): jadwalkan

| Urut | No | Saran |
|---|---|---|
| 1 | B1 | Deteksi bitrate palsu |
| 2 | A2 | Backup berversi (Kopia/restic) |
| 3 | B4 | Riwayat main VDJ ke library |
| 4 | B3 | Wishlist Soulseek |
| 5 | M1 | Tes fisik gabungan + uji USB di CDJ nyata |

### 4.3 Nanti (dampak sedang)

C3, C4, A5, A6, B5, B6, B7, H3, H4, H5, H6, M3, M2.

### 4.4 Rendah / opsional

H7 (widget).

---

## 5. Sengaja tidak disarankan (bertentangan dengan PRD atau risiko tinggi)

| Ide yang umum di aplikasi lain | Alasan tidak disarankan |
|---|---|
| Analisis BPM/Key otomatis (Mixed In Key, Lexicon) | PRD §04: VirtualDJ yang menganalisis. ENERGY tetap manual lewat MyTag (Mixed In Key memakai skala 1-10; MyTag ENERGY sudah ada). |
| Hapus duplikat otomatis (Lexicon "remove duplicates") | U8: duplikat hanya ditandai, hapus = karantina. |
| Menulis USB CDJ (export.pdb/OneLibrary) dari Hub | Lihat C6. |
| Menulis/menyinkron `database.xml` VDJ, atau sinkron awan seperti rekordbox Cloud Library Sync | U11 dan PRD §04 (tanpa server/akun berbayar). Rekordbox sendiri mengakui sinkron multi-perangkat bisa memicu duplikat. |
| Konversi format otomatis (misal FLAC ke AIFF untuk CDJ lama) | U10 tanpa transcode. C1 cukup melaporkan; Malik memutuskan sendiri. |
| Unduh audio SoundCloud dengan menembus proteksi | U15 dan PRD §04. Catatan: SoundCloud menghentikan akses API Hypeddit, jadi gerbang unduhan gratis kini sering langsung terbuka; tetap lewat browser. |

---

## 6. Pertanyaan untuk Malik (supaya saran bisa dipilih)

1. CDJ apa yang paling sering ada di club tempat Malik main (CDJ-3000, 3000X, 2000NXS2, lebih lama)? Ini menentukan FAT32 vs exFAT dan Device Library vs OneLibrary.
2. Malik lebih suka USB khusus club (disarankan, FAT32, isi crate pilihan) atau seluruh library di HDD `E:` (exFAT, hanya aman untuk CDJ baru)?
3. Untuk A1: ada HDD kedua, atau lebih pilih awan gratis (misal Google Drive pribadi, terenkripsi)? Awan berbayar di luar PRD.
4. Mana dari §4.1 yang mau dikerjakan duluan?

## 7. Catatan jujur

- Kemampuan OneLibrary di build VDJ Malik (b9644) **BELUM DIKETAHUI**; perlu dicek langsung di menu Export.
- Saran H1 berdasarkan `AndroidManifest.xml` (hanya intent `MAIN` dan `MEDIA_BUTTON`); B2 belum dicek apakah layar Soulseek sudah menampilkan bitrate.
- Klaim `robocopy /E` menimpa file yang berubah berasal dari perilaku bawaan robocopy (menyalin file yang berbeda ukuran/waktu); belum diuji di PC ini.
- Data SMART lewat enclosure USB Seagate **BELUM DIKETAHUI** (sebagian enclosure tidak meneruskannya).

## 8. Sumber

| Kode | Sumber |
|---|---|
| S1 | [VirtualDJ Manual: CDJ Export](https://virtualdj.com/manuals/virtualdj/interface/database/cdjexport.html) |
| S2 | [VirtualDJ forum: Export settings for CDJ-3000](https://virtualdj.com/forums/261340/General_Discussion/Export_Settings_for_CDJ_3000%3F.html) |
| S3 | [AlphaTheta: VirtualDJ officially supports OneLibrary](https://alphatheta.com/en/information/virtualdj-officially-supports-onelibrary/) |
| S4 | [Digital DJ Tips: VirtualDJ now officially supports OneLibrary](https://www.digitaldjtips.com/virtualdj-now-officially-supports-alphathetas-onelibrary/) |
| S5 | [AlphaTheta: Important notice for customers using USB devices](https://alphatheta.com/en/information/important-notice-for-customers-using-usb-devices-with-our-dj-equipment/) · [rekordbox: notice v7.2.12](https://rekordbox.com/en/2026/03/important-notice-regarding-rekordbox-v7212/) |
| S6 | [Pioneer DJ: CDJ-3000 specifications](https://www.pioneerdj.com/en-us/product/player/cdj-3000/white/specifications/) |
| S7 | [AlphaTheta: CDJ-3000X](https://alphatheta.com/en/product/player/cdj-3000x/) · [OneLibrary compatible USB export (PDF)](https://cdn.rekordbox.com/files/20260317132052/OneLibrary-Compatible-USB-Device-Export-.pdf) |
| S8 | [Tabel format Pioneer DJ dari manual (GitHub joeselway)](https://github.com/joeselway/Pioneer-DJ-File-Formats) |
| S9 | [Digital DJ Tips: format USB untuk CDJ](https://www.digitaldjtips.com/dj-tips-tricks-how-to-format-a-usb-thumb-drive-for-cdj-use/) |
| S10 | [Digital DJ Tips: Rekordcloud & MIXO conversion tools](https://www.digitaldjtips.com/rekordcloud-mixo-apps-offer-new-dj-library-conversion-tools/) |
| S11 | [Digital DJ Tips: Mixo now plays with Pioneer DJ & AlphaTheta gear](https://www.digitaldjtips.com/mixo-now-plays-perfectly-with-pioneer-dj-alphatheta-gear/) |
| S12 | [We Are Crossfader: Lexicon walkthrough](https://wearecrossfader.co.uk/blog/lexicon-music-management-for-djs/) · [Lexicon mobile](https://www.digitaldjtips.com/lexicon-music-library-tool-for-djs-now-on-mobile/) |
| S13 | [Digital DJ Tips: Fakin' The Funk](https://www.digitaldjtips.com/exclusive-fakin-the-funk-app-weeds-out-crap-music-files/) · [DJ TechTools review](https://djtechtools.com/2018/01/30/review-fakin-funk-low-bitrate-detection-utility) |
| S14 | [VirtualDJ Manual: Filter syntax](https://www.virtualdj.com/manuals/virtualdj/appendix/filtersyntax.html) · [History](https://www.virtualdj.com/manuals/virtualdj/interface/database/history/) |
| S15 | [Serato: Smart Crates](https://support.serato.com/hc/en-us/articles/203021384-How-to-use-Smart-Crates) · [Digital DJ Tips: 3 smart crates with play count](https://digitaldjtips.com/?p=2754662) |
| S16 | [We Are Crossfader: Rekordbox library tips (My Tag)](https://wearecrossfader.co.uk/blog/five-library-management-tips-in-rekordbox/) · [Algoriddim forum: Match feature](https://community.algoriddim.com/t/match-button-to-save-tracks-that-work-well-together/42162) |
| S17 | [Mixed In Key: Energy Level](https://mixedinkey.com/workflows/use-energy-level-detection/) |
| S18 | [Backblaze: 3-2-1 backup](https://www.backblaze.com/blog/the-3-2-1-backup-strategy/) · [Digital DJ Tips: 7 ways to back up your DJ library](https://www.digitaldjtips.com/7-ways-to-back-up-your-dj-library/) |
| S19 | [Kopia features](https://kopia.io/docs/features/) · [restic: backing up (VSS)](https://restic.readthedocs.io/en/stable/040_backup.html) |
| S20 | [Syncthing: File Versioning](https://docs.syncthing.net/users/versioning) · [Forum: Xiaomi kills Syncthing](https://forum.syncthing.net/t/xiaomi-seems-to-kill-syncthing/17109) |
| S21 | [slskdN features (wishlist)](https://raw.githubusercontent.com/snapetech/slskdN/main/docs/FEATURES.md) · [slskd](https://github.com/slskd/slskd) |
| S22 | [Tailscale: access media servers remotely](https://tailscale.com/docs/use-cases/personal-or-at-home-use/access-nas-media-file-servers?tab=android) |
| S23 | [MusicBrainz Picard (AcoustID)](https://picard-docs.musicbrainz.org/en/about_picard/introduction.html) |
| S24 | [We Are Crossfader: organise DJ music collection](https://wearecrossfader.co.uk/blog/organise-dj-music-collection/) · [VirtualDJ: organize DJ playlists](https://virtualdj.com/articles/how-to-organize-dj-playlists) |
| S25 | [rekordbox: Cloud Library Sync FAQ](https://rekordbox.com/en/support/faq/library-sync-7/) |
| S26 | [EDM.com: SoundCloud cuts Hypeddit API access](https://edm.com/news/soundcloud-cuts-hypeddit-api-access-free-download-campaigns/) |
| S27 | [Navidrome: Smart playlists](https://navidrome.org/docs/usage/features/smart-playlists/) |

---

## 9. Tambahan: analisis djay Pro (TrackSense) masuk ke alur sistem

Pertanyaan Malik (2026-12-18): bisakah lagu baru dianalisis di djay Pro (struktur drop/verse, beatgrid, cue), lalu hasilnya tersimpan di library dan dipakai di VirtualDJ dan CDJ?

### 9.1 Jawaban singkat

**Bisa sebagian.** Cue dan beatgrid buatan djay bisa sampai ke **CDJ** lewat jalur resmi (OneLibrary). Ke **VirtualDJ** belum pasti (perlu satu uji). **Peta struktur** (warna drop/verse di waveform) tidak bisa keluar dari djay; yang bisa dibawa hanya hot cue yang diberi nama (Intro, Verse, Drop, dst.).

### 9.2 Fakta

| Fakta | Sumber |
|---|---|
| djay Pro 6 (rilis 2026-12-01, Mac + Windows) punya **TrackSense**: membaca struktur lagu (intro, verse, chorus, buildup, drop, outro, total 14 jenis), beatgrid "Flawless Beat Grids" yang mengikuti perubahan tempo. Fitur penuh butuh langganan ($6,99/bulan atau $49,99/tahun). | [S28], [S29], [S30] |
| **Magic Cue Points**: djay memasang sampai 8 hot cue bernama di awal tiap bagian penting. Cue ini baru jadi milik lagu setelah **disimpan sebagai cue sendiri**; cue buatan Malik tidak dihapus. | [S29], [S31] |
| Bagian (sections) adalah peta terpisah, **bukan hot cue**; tidak ada sumber yang menyebut bagian ikut diekspor ke aplikasi lain. | [S29] |
| djay Pro Windows bisa **ekspor OneLibrary ke USB** (FAT32/exFAT): playlist, cue, loop, beatgrid. Pemain: CDJ-3000X, CDJ-3000, XDJ-AZ, Opus Quad, Omnis Duo. CDJ lama tidak membaca OneLibrary. | [S32], [S33] |
| VirtualDJ 2026 mendukung OneLibrary (resmi untuk ekspor). Membaca USB OneLibrary buatan djay: satu pengguna Windows melaporkan VDJ **crash saat memuat playlist** (2026-10-25); staf VDJ bilang "works fine here", tanpa nomor build. Belum terbukti. | [S3], [S34] |
| **Lexicon** (tier gratis) bisa membaca library djay (playlist, cue, beatgrid) lalu menyinkron ke VirtualDJ/rekordbox; beatgrid "fluid" djay tidak didukung Lexicon. Lexicon menulis ke database VDJ. | [S34], [S35] |
| PC Malik: djay Pro **6.0.2438** terpasang (Microsoft Store). Data analisis di `C:\Users\BAJAK-LAUT\Music\djay\djay Media Library\MediaLibrary.db` (SQLite, format tertutup tanpa dokumentasi) + backup otomatis djay di `Music\djay\Backups\`. Dicek hanya dengan daftar file, DB tidak dibuka. | Cek lokal 2026-12-18 |

### 9.3 Rancangan alur

| Langkah | Siapa | Catatan |
|---|---|---|
| 1. Lagu masuk `FILE LAGU\_BARU` | Hub (sudah ada) | - |
| 2. Tambah `E:\MAIN\LIBRARY DJ\FILE LAGU` sebagai sumber folder di djay | Malik, sekali | djay membaca file di tempat. Apakah djay menulis tag ke file **BELUM DIKETAHUI**; Hub `audit` (SHA-256) akan menunjukkan bila file berubah. |
| 3. Analisis + cek cue | Malik di djay | Muat/analisis lagu, periksa Magic Cue Points, lalu **simpan sebagai cue sendiri**. Lagu dengan tempo tetap (house, club) paling aman untuk dibawa ke aplikasi lain. |
| 4a. Ke CDJ | Malik di djay | Playlist club > ekspor OneLibrary ke USB khusus. Cocok untuk CDJ-3000/3000X. CDJ lama: tidak bisa dari djay; perlu jalur VDJ CDJ Export (§2.3). |
| 4b. Ke VirtualDJ | Malik | Opsi 1: colok USB OneLibrary itu ke VDJ dan uji (risiko crash). Opsi 2: Lexicon gratis djay > VirtualDJ (butuh keputusan Malik karena Lexicon menulis DB VDJ, sedangkan alat kita dilarang U11). |
| 5. Simpan di library | Hub (saran) | **D1:** cek mingguan menyalin folder `djay Media Library` (baca-saja, saat djay tertutup) ke `C:\backup\djay\<tanggal>`. **D2 (nanti):** Hub membaca cue dari USB OneLibrary dan mencatatnya sebagai event, supaya cue terlihat di HP. Kelayakan membaca format OneLibrary **BELUM DIKETAHUI**. |

### 9.4 Batasan dan keputusan untuk Malik

1. Peta drop/verse berwarna hanya ada di djay. Yang ikut keluar: hot cue bernama + beatgrid.
2. Beatgrid tempo berubah dari djay bisa bergeser di aplikasi lain; cek beberapa lagu.
3. Hub menyimpan cue/beatgrid menyentuh aturan PRD (djay di luar MVP U13, tanpa BPM/Key di Hub, U11 untuk Lexicon). Bila mau, perlu amandemen PRD.
4. Uji pertama yang disarankan (± 30 menit): 3 lagu > analisis djay > simpan cue > ekspor OneLibrary ke USB `J:` > buka di VDJ > catat cue/grid yang terbaca.

### 9.5 Hasil uji nyata (R2, 2026-12-18)

Diuji di PC Malik dengan djay Pro 6.0.2438, VirtualDJ 2026, flashdisk `J:` (exFAT, backup isi dulu ke `C:\backup\pre_r2_20261218`).

| Langkah | Hasil |
|---|---|
| 3 lagu dianalisis, Magic Cue disimpan | Berhasil. Tiap lagu dapat 8 hot cue bernama (Intro, Verse, Chorus, Buildup, Drop, Breakdown, Outro). |
| Lagu asli di `E:` setelah djay | Tidak berubah (SHA-256 7 lagu sama sebelum/sesudah). |
| Ekspor playlist ke USB (Add to USB Library) | djay menulis OneLibrary (`exportLibrary.db`), berkas analisis `USBANLZ` (8 cue bernama + beatgrid, dicek langsung dari berkas), dan menyalin lagu ke `J:\Contents`. `export.pdb` (Device Library lama) **tidak** diubah. |
| Buka USB di VirtualDJ | Tidak crash. Playlist `TES DJAY ONELIBRARY` tampil di OneLibrary > J:, judul/BPM/key terbaca, lagu bisa dimuat. **Hot cue djay tidak muncul** di VirtualDJ (pad dan POI Editor kosong). |

Kesimpulan: cue djay sampai ke **CDJ pembaca OneLibrary** (CDJ-3000X dkk.), **belum** ke VirtualDJ dan tidak ke CDJ-3000 biasa. Untuk VirtualDJ tetap pakai cue VirtualDJ sendiri, atau Lexicon (perlu izin Malik karena menulis database VirtualDJ). Rincian di [PANDUAN-CDJ.md](../PANDUAN-CDJ.md).

| Kode | Sumber tambahan |
|---|---|
| S28 | [DJ Mag: Algoriddim introduces TrackSense (djay Pro 6)](https://djmag.com/tech/algoriddim-introduces-tracksensetm-music-intelligence-djay-pro6) |
| S29 | [We Are Crossfader: djay Pro 6 review](https://wearecrossfader.co.uk/blog/djay-pro-6-review/) |
| S30 | [iClarified: djay Pro 6 on Mac and Windows](https://www.iclarified.com/103986/djay-pro-6-adds-ai-song-analysis-and-smarter-mixing-on-mac-and-windows) |
| S31 | [djing.com: djay Pro 6 review, Magic Cue Points](https://djing.com/blog/algoriddim-djay-pro-6-review-2026) |
| S32 | [Algoriddim: djay Pro Windows release notes](https://www.algoriddim.com/djay-pro-windows/releasenotes) · [djay help: OneLibrary](https://help.algoriddim.com/user-manual/djay-pro-mac/music-library/advanced/onelibrary) |
| S33 | [Algoriddim: OneLibrary](https://www.algoriddim.com/onelibrary) |
| S34 | [VirtualDJ forum: Migrating from DJAY](https://virtualdj.com/forums/270571/VirtualDJ_Technical_Support/Migrating_from_DJAY.html) |
| S35 | [Algoriddim forum: Lexicon with djay Pro support](https://community.algoriddim.com/t/interest-check-for-lexicon-dj-with-djay-pro-support/32129?page=5) |
