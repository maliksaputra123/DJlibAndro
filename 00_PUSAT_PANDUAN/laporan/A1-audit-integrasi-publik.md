# A1 - Audit Integrasi DJ Environment "Siap Publik"

Terakhir dicek: 2026-12-18 (Claude Code, thread "Bikin integrasi DJ seamless siap publik")

Ringkasan 3 baris:
1. Semua mesin integrasi sudah jalan dan teruji (P0-P8), tapi pengalaman pemakainya masih "mesin terbuka": layanan PC tak terlihat, pengaturan tersebar di 4 tempat, istilah teknis bocor ke UI.
2. Masalah terbesar untuk pemakai baru: **tidak ada satu tempat** untuk melihat "apakah semuanya beres" dan memperbaikinya dengan sekali klik, baik di PC maupun di HP.
3. Rencana: jadikan tab **Library Hub** di DJ Crate sebagai **pusat kendali** (cek setup, layanan, aksi cepat), rapikan **Settings** HP jadi satu pintu "Library & PC", lalu bersihkan istilah dan perbaiki detail UI.

Cara audit: baca kode `app\`, `desktop\`, `hub\`, `vdj-profile\`, panduan & laporan P7/P8; jalankan `hub dashboard` di library asli; periksa layanan Startup di PC. Sudut pandang: "orang lain memasang ini dari nol".

---

## 1. Peta pengaturan saat ini (di mana pengguna harus mengatur apa)

| Yang diatur | Tempat sekarang | Masalah |
|---|---|---|
| Lokasi library PC | Tersirat (`E:\MAIN\LIBRARY DJ` di skrip VBS, default kode) | Tidak ada layar untuk memilih/melihatnya. |
| Layanan PC (Hub Watcher, Syncthing, slskd) | 3 shortcut di folder Startup + 3 skrip VBS dengan path tertulis mati | Tak terlihat jalan/mati; tak ada tombol nyalakan ulang; path pengguna & Python tertulis mati (tidak portabel). |
| Alamat PC + API key slskd di HP | Library → Local Library → ikon awan → Soulseek → Settings | Tersembunyi 4 tingkat; tidak ada tombol "Test connection"; pengguna harus tahu IP LAN PC sendiri. |
| Settings HP | Inbox → Sources → ikon gear | Hanya bisa dibuka dari layar Sources; isinya hanya Haptic, Diagnostics, Baterai. Tak ada apa pun tentang library/sinkron/PC. |
| Sinkron HP | Aplikasi Syncthing-Fork terpisah | Wajar (alat pihak ketiga), tapi djlibandro tidak memberi tahu status/folder yang benar. |
| Cek mingguan | Perintah PowerShell manual | Hasil hanya di file JSON; tak muncul di UI; tak terjadwal. |
| Ekspor crate VirtualDJ | Perintah `hub export-vdj --apply` | Tidak ada tombol. |
| Profil VirtualDJ | Skrip PowerShell `vdj-profile\scripts\*.ps1` | Wajar untuk alat sekali pasang; README perlu "mulai cepat" 3 langkah. |

## 2. Temuan per aplikasi

Prioritas: **T** = tinggi (mengganggu tiap hari / bikin bingung pengguna baru), **S** = sedang, **R** = rendah (kosmetik).

### 2.1 PC: `hub` (DJ Hub Lite)

| No | Temuan | Bukti | Prio |
|---|---|---|---|
| H1 | Tidak ada perintah "cek semua" yang menjelaskan masalah dengan bahasa manusia + cara memperbaikinya (library ada? Syncthing? slskd? Watcher? HP terdaftar? ffprobe?). | `cli.py` hanya `status` (JSON penanda). | T |
| H2 | Watcher tak meninggalkan jejak "masih hidup": UI tidak bisa tahu Watcher jalan/macet. | `watch` hanya print ke stdout tersembunyi. | T |
| H3 | Tidak ada cara memeriksa/menyalakan layanan dari program; hanya lewat VBS Startup. | `%LOCALAPPDATA%\djhub\*.vbs` | T |
| H4 | Folder kosong tertinggal di `_MASUK\soulseek` setelah lagu dipindah. | Saran P8 no 3 | S |
| H5 | Versi tidak konsisten: `__init__` 0.1.0, CHANGELOG 0.3.1, README "v0.1.0 - Fase P2". | `libcore_py\__init__.py` | S |
| H6 | Dasbor menulis "3 tracks" padahal library berisi ±190 file audio (FILE LAGU belum diadopsi, AMD-008). Pengguna akan mengira lagunya hilang. | `hub dashboard` 2026-12-18 | T |
| H7 | Pesan CLI campur Indonesia/Inggris, output mentah JSON. Untuk UI (DJ Crate) dipakai lewat jembatan, jadi cukup pastikan teks yang tampil di UI berbahasa Inggris dan jelas. | `cli.py` | R |
| H8 | Duplikat beda encode (lagu sama, pengunggah beda) tidak terdeteksi. | Saran P8 no 2 | S (nanti) |

### 2.2 PC: `DJ Crate` (desktop, tab Library Hub)

| No | Temuan | Bukti | Prio |
|---|---|---|---|
| D1 | Tab Library Hub hanya-baca: tidak ada aksi (buka folder library, buka folder "drop" `_MASUK\manual`, ekspor crate VDJ, jalankan cek). Pengguna harus pindah ke Explorer/PowerShell. | `web/app.js` `renderHub` | T |
| D2 | Tidak ada kartu "Setup" / kesehatan layanan. Bila Syncthing mati, hanya tertulis "not reachable" tanpa tombol perbaikan. | `renderHub` | T |
| D3 | Daftar event menampilkan kode mentah (`track.added`, `pc_utama`, path relatif). | `renderHub` "Last 20 events" | S |
| D4 | Tidak ada info "Hubungkan HP": alamat PC untuk diisi di layar Soulseek HP. | - | T |
| D5 | Aplikasi dibuka ke layar kosong "Select or import a .djcrate file" walau Hub tersedia; padahal alur utama sekarang adalah library, bukan file `.djcrate`. | `index.html` `#crate-empty` | S |
| D6 | Tidak ada muat ulang otomatis; status bisa basi. | tombol Refresh saja | S |
| D7 | Hasil cek mingguan tidak terlihat di UI. | Saran P8 no 1 | S |
| D8 | `DJCrate.exe` di `dist\` masih 0.1.0 (belum dikemas ulang). | ACUAN desktop | S (nanti, setelah fitur stabil) |

### 2.3 HP: `djlibandro` (Android)

| No | Temuan | Bukti | Prio |
|---|---|---|---|
| A1 | Settings hanya bisa dibuka dari Inbox → Sources. Dari tab Library (tempat fitur integrasi berada) tidak ada jalan ke Settings. | `Navigation.kt` (`SettingsNavKey` hanya dari `SourcesScreen`) | T |
| A2 | Settings tidak punya bagian Library/PC: koneksi PC (slskd) tersembunyi di layar Soulseek; tak ada "Test connection"; tak ada status folder `Music/DJLIB` & izin tulis. | `SettingsScreen.kt` | T |
| A3 | Istilah teknis di UI: "Save Link Event", "Copy to FILE LAGU/_BARU", "Search via your PC host. Downloads queue via event log…", "Tap Settings to enter PC API key". | `strings.xml` | S |
| A4 | Pencarian Soulseek 20-36 dtk tanpa tanda kemajuan selain spinner → terasa macet. | Saran P8 no 4 | S |
| A5 | Judul "Local Library" tertimpa ikon saat kolom cari terbuka (5 ikon di bar atas). | Saran P8 no 5, `LocalLibraryScreen.kt` | R |
| A6 | Pintu Soulseek hanya ikon awan di Local Library; tidak ada label. | `LocalLibraryScreen.kt` | R |

### 2.4 `vdj-profile`

| No | Temuan | Prio |
|---|---|---|
| V1 | README panjang; untuk pengguna baru perlu bagian "Mulai cepat" 3 langkah di atas (tutup VDJ → Import → 4 klik manual). | R |
| V2 | Uji fisik FLX4 masih terbuka (keputusan Malik, di luar sesi ini). | - |

### 2.5 Lintas sistem

| No | Temuan | Prio |
|---|---|---|
| X1 | Tidak ada panduan pemasangan "dari nol" untuk orang lain (urutan: HDD library → Hub → Syncthing → slskd → HP). Panduan yang ada ditulis untuk PC Malik. | S |
| X2 | Path pribadi tertulis mati di skrip Startup (`C:\Users\BAJAK-LAUT\...`, `E:\MAIN\LIBRARY DJ`). Untuk publik perlu pemasang yang membuat ulang skrip dari lokasi sebenarnya. | S (nanti: installer) |

## 3. Rencana prioritas

### Gelombang 1 (dikerjakan sesi ini, diuji di laptop)

| No | Pekerjaan | Menutup temuan |
|---|---|---|
| 1 | `hub doctor`: cek setup lengkap → daftar OK/PERHATIAN + saran perbaikan (bahasa Inggris untuk UI). | H1, D2 |
| 2 | Watcher menulis detak (`%LOCALAPPDATA%\djhub\watcher-status.json`, lokal, tidak disinkron) + modul layanan: cek & nyalakan Watcher/Syncthing/slskd memakai skrip Startup yang sudah ada. | H2, H3 |
| 3 | Dasbor membedakan "lagu di katalog" vs "file audio di library". | H6 |
| 4 | Hapus folder kosong di `_MASUK\*` setelah ingest (hanya folder kosong, tidak pernah file). | H4 |
| 5 | Samakan versi `hub`. | H5 |
| 6 | DJ Crate Library Hub jadi pusat kendali: kartu **Setup check**, kartu **Services** (tombol Start), **Quick actions** (Open library, Open drop folder, Export crates for VirtualDJ, Run health check), **Connect your phone** (alamat PC), event dengan label manusia, buka Hub saat start, muat ulang otomatis 30 dtk, hasil cek mingguan terakhir. | D1-D7 |
| 7 | HP: Settings punya bagian **Library & PC** (alamat PC + API key + **Test connection**, status folder & izin) dan bisa dibuka dari header Library; istilah dibersihkan; teks kemajuan pencarian Soulseek; judul Local Library tidak tertimpa. | A1-A6 |
| 8 | Panduan "Mulai dari nol" (Indonesia) + "Mulai cepat" vdj-profile. | X1, V1 |

### Gelombang 2 (saran, butuh keputusan Malik)

| No | Saran | Alasan ditunda |
|---|---|---|
| 1 | Pemasang (installer) satu klik yang membuat layanan Startup dari lokasi nyata (bukan path tertulis mati). | Butuh desain paket & uji di laptop kedua. |
| 2 | Ikon tray "DJ Hub" (jalan di latar, status warna). | Komponen baru. |
| 3 | Deteksi duplikat beda encode via `fpcalc`. | Butuh aturan ambang yang disetujui. |
| 4 | Kemas ulang `DJCrate.exe` 0.3.0 dan `_TOOLS\dj-hub-lite`. | Setelah gelombang 1 dipakai Malik. |
| 5 | Pasang build HP baru ke Poco. | "Kerjakan di laptop dulu": build diuji di emulator, pasang menunggu aba-aba Malik. |

## 4. Hasil gelombang 1 (2026-12-18)

| No | Pekerjaan | Status | Bukti |
|---|---|---|---|
| 1 | `hub doctor` | Selesai | Library asli: 10 OK, 2 info (HP sedang offline, 3 dari 190 lagu dilacak Hub), 0 masalah. |
| 2 | Detak Watcher + `services`/`start`/`phone-info` | Selesai | Watcher dinyalakan ulang, detak tertulis tiap 10 dtk; Syncthing & slskd terbaca "running". |
| 3 | Dasbor lagu katalog vs file | Selesai | Library Hub: "190 songs · 3 tracked by the Hub". |
| 4 | Hapus folder kosong `_MASUK` | Selesai | Hanya folder kosong berumur > 60 dtk; tes memastikan file & folder baru tetap ada. |
| 5 | Versi `hub` 0.4.0 | Selesai | `dj-hub version` = 0.4.0. |
| 6 | DJ Crate 0.3.0 pusat kendali | Selesai | Dicek di browser internal dengan data library asli: kondisi sehat ("All good") dan simulasi Watcher mati ("Needs fixing" + tombol Start). DJ Crate dev dibuka ulang dengan kode baru. |
| 7 | HP: Settings › Library & PC dkk. | Selesai, **belum dipasang ke Poco** | Emulator `PocoX8Pro_API36`: Settings dari ⚙ tab Library; Save & Test ke slskd asli → "API key is wrong" untuk kunci palsu (benar); judul Local Library tidak tertimpa; ikon pengaturan Soulseek membuka Settings. |
| 8 | Panduan mulai dari nol + Mulai Cepat vdj-profile + `PANDUAN-HARIAN.md` | Selesai | `PANDUAN-MULAI-DARI-NOL.md`, `vdj-profile\README.md`. |

Uji otomatis: `hub` 39/39 OK · DJ Crate 74 OK (1 skip) · Android + `libcore` 457 PASS (tes waktu `PlaybackControllerTest` sekali gagal di suite penuh, lulus 2x saat diulang; kode player tidak diubah).

Catatan jujur:
- Tombol **Start**, **Open …**, **Export crates**, **Run weekly check** diuji lewat tes unit (perintah yang dijalankan dicek), belum diklik di jendela DJ Crate asli (izin kendali layar tidak sempat disetujui).
- Hitungan "Library on this phone" di emulator menunjukkan "Folder not found" karena emulator tidak punya library; di Poco akan terbaca `Music/DJLIB`.

## 5. Bersih-bersih & gelombang 2 (2026-12-18)

Malik meminta sisa file tes dibersihkan karena library akan dibangun dari awal, lalu meminta pekerjaan yang tidak butuh HP (sedang remote).

| No | Pekerjaan | Status | Bukti |
|---|---|---|---|
| 1 | Arsip sisa file tes | Selesai | 26 butir dipindah (salin + cek SHA-256 + hapus asal) ke `C:\08_VIBECODE_PROJECT\_ARSIP\sisa_tes_20261218\` dengan `MANIFEST.csv`: 9 file `_KARANTINA\dihapus`, 3 lagu unduhan tes `FILE LAGU\_BARU` (Daft Punk x2, FISHER), event log `_HUB\events` (PC + Poco), 4 log probe `_HUB\log`, 2 versi lama `.stversions`, 6 folder kosong unduhan slskd. Folder milik Malik (`test bajakan terbaik`, 187 lagu lain) tidak disentuh. `doctor` sesudahnya: 10 OK, 2 info, 0 tercatat Hub, karantina 0. |
| 2 | Lagu dobel lewat suara (`dupes`) | Selesai | Library asli 187 lagu: 0 dobel (skor tertinggi dua lagu berbeda 0,673, ambang 0,85). Kontrol positif: salinan WAV yang digeser 0,4 dtk + mono 16 kHz = 0,965, FLAC = 1,0; lagu lain tidak ikut. Pindai pertama 79 dtk, berikutnya dari cache. |
| 3 | Ikon tray DJ Hub | Selesai | Proses jalan; contoh kedua langsung keluar (mutex). Tampilan ikon belum dilihat di layar (tanpa izin kendali layar); warna ikon dites unit. |
| 4 | Pemasang `pasang-dj-hub.ps1` | Selesai, dipasang | Dry-run lalu `-Apply` di PC Malik; jalankan ulang = semua `[sama]`. Watcher dinyalakan dari VBS baru, satu instans. |
| 5 | Kemas ulang exe | Selesai | `DJCrate.exe` 0.4.0 (85 MB, modul `libcore_py.dupes/doctor/services` ada di arsip exe) jalan & jendela "DJ Crate" responsif; `_TOOLS\dj-hub-lite` 0.5.0 (`version`, `services`, `phone-info` jalan). |

Uji otomatis: `hub` 52/52 OK · DJ Crate 76 OK (1 skip).

Catatan: Syncthing akan ikut menghapus file tes yang diarsip dari salinan library di HP saat HP tersambung lagi (memang diinginkan untuk library bersih). Data app rilis `com.djlibandro` di HP tidak disentuh.

Tambahan 2026-12-18 sore: atas jawaban Malik ("hapus saja"), folder `test bajakan terbaik` (4 file: 1 lagu Ella Mai + sampul, installer Node) dipindah ke `_ARSIP\sisa_tes_20261218\LIBRARY DJ\` (hash cocok, asal dihapus), bukan dihapus permanen.
