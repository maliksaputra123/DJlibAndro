# Inventaris Preferences Rekordbox 7 (`RB7_PREFERENCES_INVENTORY.md`)

Dokumen ini menginventarisasi seluruh kategori, tab, dan item pengaturan di jendela `[Preferences]` pada **rekordbox ver. 7.3.0** (manual resmi versi terbaru yang tersedia per Desember 2026, menggantikan 7.0.0 yang dirujuk di prompt awal).

## Sumber Resmi Utama

| Kode | Dokumen | URL Resmi | Cakupan |
|---|---|---|---|
| **RB730** | rekordbox ver. 7.3.0 Instruction Manual (EN, 267 hlm.) | `https://cdn.rekordbox.com/files/20261125175011/rekordbox7.3.0_manual_EN.pdf` | `[Preferences] window` hlm. 230–252; `Histories` hlm. 19, 105, 110 |
| **RBKBD** | rekordbox ver. 7.0.5 Default Keyboard Shortcut Reference (EN, 10 hlm.) | `https://cdn.rekordbox.com/files/20241203185020/rekordbox7.0.5_default_keyboard_shortcut_reference_EN.pdf` | Preset shortcut `Performance 1` & `Performance 2`, hlm. 1–9 |

> **Catatan nilai bawaan:** Manual resmi RB730 menjelaskan fungsi dan pilihan tiap item, tetapi tidak mencantumkan nilai bawaan (*default*) untuk sebagian besar item. Item yang nilai bawaannya tidak tertulis secara eksplisit di manual ditandai `belum terverifikasi` agar tidak ada asumsi.
> **Penandaan ruang lingkup:** `[Khusus Cloud]` menandai fitur cloud/akun; `[Khusus CDJ/XDJ]` menandai fitur khusus player standalone/USB/PRO DJ LINK; `[EXPORT]` / `[PERFORMANCE]` menandai mode spesifik sesuai manual.

---

## 1. Kategori `PLAN`

| Tab | Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|---|
| `PLAN` | `[Current Plan]` / `[Activate this computer]` | Aktifkan/nonaktifkan komputer pada paket langganan | belum terverifikasi | `[Khusus Cloud]` | Menampilkan paket aktif dan aktivasi komputer | RB730 hlm. 230 (`https://cdn.rekordbox.com/files/20261125175011/rekordbox7.3.0_manual_EN.pdf`) |
| `PLAN` | `[Expiration Date]` | Tanggal (read-only) | belum terverifikasi | `[Khusus Cloud]` | Menampilkan tanggal kedaluwarsa paket | RB730 hlm. 230 |
| `PLAN` | `[Next Fee Payment date]` | Tanggal (read-only) | belum terverifikasi | `[Khusus Cloud]` | Menampilkan tanggal tagihan berikutnya | RB730 hlm. 230 |
| `PLAN` | `[Plan History]` | Daftar riwayat (read-only) | belum terverifikasi | `[Khusus Cloud]` | Menampilkan riwayat langganan | RB730 hlm. 230 |

---

## 2. Kategori `CLOUD`

| Tab | Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|---|
| `LIBRARY SYNC` | `[Cloud Library Sync]` > `[Sync library to another device]` | On / Off | belum terverifikasi | `[Khusus Cloud]` | Sinkronisasi library ke perangkat lain | RB730 hlm. 230 |
| `LIBRARY SYNC` | `[Sync of music files]` > `[Cloud Storage service]` | Akun Dropbox atau Google Drive | belum terverifikasi | `[Khusus Cloud]` | Menampilkan akun penyimpanan cloud yang login | RB730 hlm. 230 |
| `LIBRARY SYNC` | `[Default Cloud Storage]` | `Dropbox`, `Google Drive` | belum terverifikasi | `[Khusus Cloud]` | Memilih layanan cloud tujuan unggah track | RB730 hlm. 231 |
| `LIBRARY SYNC` | `[Synchronization method]` | Metode sinkronisasi Dropbox | belum terverifikasi | `[Khusus Cloud]` | Memilih metode sinkronisasi file di Dropbox | RB730 hlm. 231 |
| `LIBRARY SYNC` | `[Collection Auto Upload]` | On / Off | belum terverifikasi | `[Khusus Cloud]` | Mengunggah otomatis semua track baru ke cloud | RB730 hlm. 231 |
| `LIBRARY SYNC` | `[Operation for uploading tracks]` | `Copy`, `Move` | belum terverifikasi | `[Khusus Cloud]` | Salin atau pindahkan file saat unggah ke cloud | RB730 hlm. 231 |
| `LIBRARY SYNC` | `[Cloud Library Sync]` (lokasi file) | Path folder lokal | belum terverifikasi | `[Khusus Cloud]` | Menampilkan lokasi file impor dari cloud | RB730 hlm. 231 |
| `LIBRARY SYNC` | `[Mobile Library Sync]` | Path folder lokal | belum terverifikasi | `[Khusus Cloud]` | Lokasi file impor dari perangkat mobile | RB730 hlm. 231 |
| `LIBRARY SYNC` | `[Device Library]` > `[Backup]` > `[Set backup destination to cloud storage]` | On / Off | belum terverifikasi | `[Khusus Cloud]` `[Khusus CDJ/XDJ]` | Mengarahkan backup Device Library ke cloud | RB730 hlm. 231 |
| `DJ equipment linkage` | `[Cloud Analysis / rekordbox CloudDirectPlay]` > `[Using device authentication]` | On / Off | belum terverifikasi | `[Khusus Cloud]` `[Khusus CDJ/XDJ]` | Autentikasi perangkat USB untuk Cloud Analysis | RB730 hlm. 232 |
| `DJ equipment linkage` | `[Use rekordbox CloudDirectPlay]` | On / Off | belum terverifikasi | `[Khusus Cloud]` `[Khusus CDJ/XDJ]` | Mengaktifkan CloudDirectPlay pada CDJ/XDJ | RB730 hlm. 232 |
| `DJ equipment linkage` | `[If you've lost an authenticated device]` | Tautan web | tidak berlaku | `[Khusus Cloud]` `[Khusus CDJ/XDJ]` | Tautan untuk mencabut autentikasi perangkat hilang | RB730 hlm. 232 |

---

## 3. Kategori `VIEW`

### 3.1 Tab `Display Type`

| Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `[Language]` | Daftar bahasa antarmuka | belum terverifikasi | Umum | Memilih bahasa tampilan rekordbox | RB730 hlm. 232 |
| `[Tooltips]` | On / Off | belum terverifikasi | Umum | Menampilkan keterangan singkat saat hover | RB730 hlm. 232 |
| `[Browse]` > `[FontSize]` | Ukuran huruf + gaya (`normal` / `bold`) | belum terverifikasi | Umum | Mengatur ukuran dan ketebalan font daftar track | RB730 hlm. 232 |
| `[Browse]` > `[Line Space]` | Jarak baris daftar track | belum terverifikasi | Umum | Mengatur kepadatan baris di track list | RB730 hlm. 232 |
| `[Browse]` > `[Show the selected track to the center]` | On / Off | belum terverifikasi | Umum | Menjaga kursor track terpilih tetap di tengah saat scroll | RB730 hlm. 232 |
| `[Browse]` > `[Coloring of played tracks]` | On / Off + opsi reset saat keluar + tombol `[RESET]` | belum terverifikasi | Umum | Mengubah warna baris track yang sudah diputar | RB730 hlm. 233 |
| `[Deck track information display]` > `[Hide Title, Artist, and Artwork]` | On / Off | belum terverifikasi | Umum | Menyembunyikan judul, artis, dan artwork di deck | RB730 hlm. 233 |
| `[Key display format]` | `Classic`, `Alphanumeric` (mis. `1A`, `2A`), atau `Display key information on the database` | belum terverifikasi | Umum | Mengatur format tampilan tangga nada (musikal vs harmonik) | RB730 hlm. 233 |
| `[Waveform]` > `[Waveform Drawing Rate]` | Kecepatan gambar (rendah sampai tinggi) | belum terverifikasi | Umum | Mengatur refresh rate waveform (lebih tinggi = beban CPU naik) | RB730 hlm. 233 |
| `[Waveform]` > `[Full/Preview Waveform]` | `Full`, `Half` | belum terverifikasi | Umum | Memilih tampilan penuh atau setengah untuk overview dan preview waveform | RB730 hlm. 233 |
| `[Beat Count Display]` | Posisi saat ini (bar) atau hitungan mundur ke Memory Cue berikutnya | belum terverifikasi | Umum | Mengatur mode hitungan bar/beat pada deck | RB730 hlm. 233 |
| `[Click on the waveform for PLAY and CUE]` | On / Off (klik kiri = Play/Pause, klik kanan = Cue) | belum terverifikasi | `[PERFORMANCE]` | Mengontrol Play/Pause dan Cue lewat klik di enlarged waveform | RB730 hlm. 233 |
| `[Switch JOG Display]` | `CURRENT CUE / SLIP`, `HOT CUE COUNTDOWN` (dalam 5 putaran) | belum terverifikasi | `[PERFORMANCE]` | Mengatur info yang tampil di tengah platter jog | RB730 hlm. 233 |
| `[Traffic Light]` | Rentang key yang disorot | belum terverifikasi | Umum | Mengatur jangkauan penyorotan kecocokan key harmonis | RB730 hlm. 233 |

### 3.2 Tab `Layout`

| Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `[Media Browser]` | Tampil/sembunyi: `Related Tracks`, `Hot Cue Bank List` (EXPORT), `iTunes`, `Inflyte`, `SoundCloud` (PERFORMANCE), `Beatport`, `Tidal`, `Apple Music`, `Spotify`, `Track Suggestion`, `rekordbox xml`, `Explorer`, `SEARCH MOBILE button`, `CloudDirectPlay Filter` | belum terverifikasi | Umum / sebagian `[Khusus Cloud]` | Memilih item yang muncul di panel Media Browser | RB730 hlm. 234 |
| `[Browser panel]` > `[CUE Analysis Playlist]` | On / Off | belum terverifikasi | Umum | Menampilkan playlist khusus CUE Analysis | RB730 hlm. 234 |
| `[Browser panel]` > `[Playlist Palette]` | On / Off | belum terverifikasi | Umum | Menampilkan panel Playlist Palette | RB730 hlm. 234 |
| `[Browser panel]` > `[Display Cue Markers on Preview]` | On / Off | belum terverifikasi | Umum | Menampilkan penanda Memory Cue dan Hot Cue di kolom Preview | RB730 hlm. 234 |
| `[Browser panel]` > `[Playlist search filter]` | On / Off | belum terverifikasi | Umum | Menampilkan kotak filter pencarian playlist | RB730 hlm. 234 |
| `[Browser panel]` > `[Display All Tracks in the Playlists]` | On / Off | belum terverifikasi | Umum | Menampilkan `[All Tracks]` di atas kategori playlist | RB730 hlm. 234 |
| `[Browser panel]` > `[Display the number of tracks in a playlist on the Tree View]` | On / Off | belum terverifikasi | Umum | Menampilkan jumlah track di samping nama playlist | RB730 hlm. 234 |
| `[Deck]` > `[Display SYNC RATE]` | On / Off | belum terverifikasi | Umum | Menampilkan SYNC RATE saat Beat Sync aktif | RB730 hlm. 234 |
| `[Phrases]` > `[Phrase (Enlarged Waveform)]`, `[Phrase (Full Waveform)]`, `[Always Show types of phrases]` | On / Off; selalu tampil atau saat hover | belum terverifikasi | Umum | Menampilkan segmen frasa lagu pada waveform | RB730 hlm. 235 |
| `[Vocal]` > `[Vocal (Enlarged Waveform)]`, `[Vocal (Full Waveform)]` | On / Off | belum terverifikasi | Umum | Menampilkan penanda bagian vokal pada waveform | RB730 hlm. 235 |
| `[Effect Panel]` | Pilihan tampilan panel efek | belum terverifikasi | `[PERFORMANCE]` | Mengubah tata letak panel efek | RB730 hlm. 235 |
| `[Enlarged Waveform]` | Urutan waveform untuk mode 4-deck | belum terverifikasi | `[PERFORMANCE]` | Mengatur urutan waveform saat memakai 4 deck | RB730 hlm. 235 |
| `[PAD Mode]` | `Auto` (otomatis tampil saat controller tersambung) / lainnya | belum terverifikasi | `[PERFORMANCE]` | Mengatur cara tampilan panel pad di layar | RB730 hlm. 235 |

### 3.3 Tab `Color`

| Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `[Skin]` | `Dark`, `Light` | belum terverifikasi | Umum | Memilih tema warna dasar layar (gelap atau terang untuk luar ruangan) | RB730 hlm. 235 |
| `[Waveform color]` | `BLUE`, `RGB`, `3Band` | belum terverifikasi | Umum | Memilih skema warna enlarged/full waveform | RB730 hlm. 235 |
| `[HOT CUE color]` | `CDJ` (Hot Cue hijau, Hot Loop amber), `COLD1`, `COLD2`, `COLORFUL` | belum terverifikasi | Umum | Mengatur palet warna Hot Cue | RB730 hlm. 235 |
| `[PAD FX color]` | Pilihan palet warna | belum terverifikasi | `[PERFORMANCE]` | Mengatur warna tombol PAD FX | RB730 hlm. 236 |
| `[SAMPLER color]` | Berdasarkan frekuensi suara atau warna tetap (`purple`) | belum terverifikasi | `[PERFORMANCE]` | Mengatur warna slot sampler (warna manual tetap diprioritaskan) | RB730 hlm. 236 |

---

## 4. Kategori `Audio`

| Tab | Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|---|
| `Configuration` | `[Audio]` | Daftar perangkat audio (ASIO/WASAPI/built-in) | belum terverifikasi | Lokal per mesin | Memilih perangkat output suara utama | RB730 hlm. 236 |
| `Configuration` | `[Sample Rate]` | Frekuensi sampling (tergantung perangkat, mis. 44.1/48 kHz) | belum terverifikasi | Lokal per mesin | Mengatur sample rate audio (lebih tinggi = beban CPU naik) | RB730 hlm. 236 |
| `Configuration` | `[Buffer size]` | Jumlah sample buffer | belum terverifikasi | Lokal per mesin | Mengatur ukuran buffer (kecil = latensi rendah, besar = anti putus-putus) | RB730 hlm. 236 |
| `Configuration` | `[Metronome]` | Nada (*tone*) dan volume | belum terverifikasi | Umum | Mengatur suara metronom saat memeriksa beatgrid | RB730 hlm. 236 |
| `Configuration` | `[Preview Volume]` | Level volume | belum terverifikasi | `[PERFORMANCE]` | Mengatur volume preview track di browser | RB730 hlm. 236 |
| `Configuration` | `[Control Device Information]` | Info perangkat HID/MIDI (read-only) | tidak berlaku | `[PERFORMANCE]` | Menampilkan informasi controller yang tersambung | RB730 hlm. 236 |
| `Input/Output` | `[Mixer Mode]` | `Internal`, `External` (6-way output: Deck 1–4, Sampler, Preview) | belum terverifikasi | `[PERFORMANCE]` | Memilih mixing di dalam software atau lewat mixer eksternal | RB730 hlm. 236 |
| `Input/Output` | `[Input channels]` | Channel input perangkat audio + `[Setting Utility]` | belum terverifikasi | Lokal per mesin | Menentukan sumber input audio untuk rekaman | RB730 hlm. 237 |
| `Input/Output` | `[Output channels]` | EXPORT: multi-output; PERFORMANCE Internal: `Master Output`, `Headphones Output`, `Booth Output`; External: 6 channel | belum terverifikasi | Lokal per mesin | Menentukan routing channel output audio | RB730 hlm. 237 |

---

## 5. Kategori `Analysis`

| Tab | Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|---|
| `Track Analysis` | `[Use high precision BeatGrid analysis]` | On / Off | belum terverifikasi | Umum | Menggunakan algoritma analisis BeatGrid presisi tinggi | RB730 hlm. 238 |
| `Track Analysis` | `[Track Analysis Mode]` | `Normal` (tempo stabil), `Dynamic` (tempo berubah), `Auto` (hanya jika high precision aktif) | belum terverifikasi | Umum | Memilih mode analisis tempo dan waveform | RB730 hlm. 238 |
| `Track Analysis` | `[BPM Range]` | Rentang BPM untuk mode `Normal` | belum terverifikasi | Umum | Membatasi rentang deteksi BPM pada analisis normal | RB730 hlm. 238 |
| `Track Analysis` | `[Track Analysis Setting]` | Checklist item: BPM/Grid, Key, Phrase, Vocal, dll. | belum terverifikasi | Umum | Memilih elemen apa saja yang dianalisis saat impor | RB730 hlm. 238 |
| `Track Analysis` | `[Auto Analysis]` | On / Off | belum terverifikasi | Umum | Mengaktifkan analisis otomatis saat track diimpor | RB730 hlm. 238 |
| `Track Analysis` | `[Cloud Analysis]` | On / Off | belum terverifikasi | `[Khusus Cloud]` | Memakai data analisis dari server cloud untuk mempercepat proses | RB730 hlm. 238 |
| `Track Analysis` | `[Radar Analysis]` | On / Off | belum terverifikasi | `[Khusus Cloud]` | Mengunggah data analisis untuk Collection/Streaming Radar | RB730 hlm. 238 |
| `Track Analysis` | `[Key Analysis]` > `[Write the value to the ID3 tag]` | On / Off | belum terverifikasi | Umum | Menulis hasil deteksi key ke tag ID3 file audio | RB730 hlm. 238 |
| `Track Analysis` | `[Analysis Process]` | `Performance`, `Power saving` (dan mode di antaranya) | belum terverifikasi | Umum | Mengatur kecepatan analisis vs beban CPU | RB730 hlm. 239 |
| `CUE Analysis` | `[Intelligent Cue Creation]` > `[Set CUE during analysis]` | `Auto`, `Manual` (On / Off) | belum terverifikasi | Umum | Membuat titik cue otomatis saat track dianalisis | RB730 hlm. 239 |
| `CUE Analysis` | `[CUE Type]` | Hot Cue / Memory Cue + batas jumlah masing-masing | belum terverifikasi | Umum | Memilih jenis dan jumlah maksimal cue yang dibuat otomatis | RB730 hlm. 239 |
| `CUE Analysis` | `[CUE Setting]` > `[Set to 1.1 Bars]` | On / Off | belum terverifikasi | Umum | Menaruh cue otomatis di posisi 1.1 bar | RB730 hlm. 239 |
| `CUE Analysis` | `[Repeat CUE settings per setting value of bars from 1.1 Bars]` | Jumlah bar (hanya mode `Manual`) | belum terverifikasi | Umum | Mengulang pemasangan cue tiap interval bar tertentu | RB730 hlm. 239 |
| `CUE Analysis` | `[Prohibit overwriting CUEs]` | On / Off | belum terverifikasi | Umum | Mencegah penimpaan cue yang sudah ada | RB730 hlm. 239 |
| `CUE Analysis` | `[Add a comment to CUE]` | On / Off | belum terverifikasi | Umum | Menambahkan komentar otomatis pada cue | RB730 hlm. 239 |

---

## 6. Kategori `DJ System` (`[EXPORT]` mode, mayoritas `[Khusus CDJ/XDJ]`)

| Tab | Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|---|
| `General` | Warna waveform, gaya overview, format key | Pilihan tampilan player | belum terverifikasi | `[Khusus CDJ/XDJ]` | Mengatur tampilan pada layar CDJ/XDJ | RB730 hlm. 240 |
| `Category` | Daftar & urutan kategori browse | Urutan kategori | belum terverifikasi | `[Khusus CDJ/XDJ]` | Mengatur kategori browse di CDJ/XDJ dan default USB | RB730 hlm. 240 |
| `Sort` | Daftar & urutan opsi pengurutan | Urutan sort | belum terverifikasi | `[Khusus CDJ/XDJ]` | Mengatur opsi pengurutan track di CDJ/XDJ | RB730 hlm. 240 |
| `Column` | Kolom di kanan judul track | Pilihan kolom metadata | belum terverifikasi | `[Khusus CDJ/XDJ]` | Menentukan informasi tambahan di sisi kanan judul pada layar CDJ/XDJ | RB730 hlm. 240 |
| `My Settings` | Preset pengaturan player | Parameter CDJ/XDJ | belum terverifikasi | `[Khusus CDJ/XDJ]` | Menyimpan dan menyinkronkan My Settings ke/dari CDJ/XDJ via USB/PRO DJ LINK | RB730 hlm. 240 |
| `Device` | `[Delete Tracks]` | On / Off | belum terverifikasi | `[Khusus CDJ/XDJ]` | Menghapus track dari USB/SD saat playlist dihapus jika tidak ada di playlist lain | RB730 hlm. 241 |
| `Device` | `[History]` > `[Import the play history automatically]` | On / Off | belum terverifikasi | `[Khusus CDJ/XDJ]` | Mengimpor riwayat putar dari USB CDJ/XDJ otomatis ke `[Histories]` | RB730 hlm. 241 |
| `Device` | `[History]` > `[Delete from the device after importing the play history]` | On / Off | belum terverifikasi | `[Khusus CDJ/XDJ]` | Menghapus riwayat di USB setelah diimpor | RB730 hlm. 241 |
| `Device` | `[Hot Cue Auto Load]` > `[Prepare Hot Cue Auto Load setting for CDJ/XDJ use (on import)]` | On / Off | belum terverifikasi | `[Khusus CDJ/XDJ]` | Menandai otomatis track baru agar Hot Cue dimuat otomatis di CDJ/XDJ | RB730 hlm. 241 |
| `Others` | `[LINK MONITOR]` | On / Off | belum terverifikasi | `[Khusus CDJ/XDJ]` | Memantau track rekordbox lewat headphone mixer via PRO DJ LINK | RB730 hlm. 241 |

---

## 7. Kategori `Controller` (`[PERFORMANCE]` mode)

### 7.1 Tab `Deck`

| Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `[Eject/Load Lock]` | `Lock` / `Unlock` | belum terverifikasi | `[PERFORMANCE]` | Mencegah pemuatan track baru ke deck yang sedang diputar | RB730 hlm. 241 |
| `[Needle Lock]` | `Lock` / `Unlock` | belum terverifikasi | `[PERFORMANCE]` | Menonaktifkan needle search saat track sedang diputar | RB730 hlm. 241 |
| `[Memory Cue Call Lock]` *(tercetak `Look` di manual)* | `Lock` / `Unlock` | belum terverifikasi | `[PERFORMANCE]` | Mencegah pemanggilan Memory Cue saat track sedang diputar | RB730 hlm. 241 |
| `[Load]` > `[Load Setting]` | On / Off | belum terverifikasi | `[PERFORMANCE]` | Mulai pemutaran/cue di Memory/Hot Cue terdekat dari awal track | RB730 hlm. 241 |
| `[Load]` > `[Load Method]` | Tombol `[LOAD]` atau tekan `[Rotary Selector]` | belum terverifikasi | `[PERFORMANCE]` *(khusus DDJ-RZ)* | Memilih cara memuat track dari controller | RB730 hlm. 241 |
| `[Auto Cue]` & `[Auto Cue Level]` | `Enable` / `Disable` per deck; level dB bersama untuk semua deck *(rentang dB spesifik belum terverifikasi di RB730 hlm. 242)* | belum terverifikasi | `[PERFORMANCE]` | Menaruh cue otomatis di awal bunyi track; kalah prioritas dari `[Load Setting]` jika aktif | RB730 hlm. 242 |
| `[Vinyl Speed Adjust]` > `[Touch/Brake]` & `[Release/Start]` | Slider kecepatan berhenti dan mulai | belum terverifikasi | `[PERFORMANCE]` | Mengatur kurva rem/mulai saat menyentuh/melepas platter atau tombol Play | RB730 hlm. 242 |
| `[JOG]` > `[JOG Rotation Speed]` | Pilihan kecepatan putar platter | belum terverifikasi | `[PERFORMANCE]` | Mengatur kecepatan rotasi visual/respons platter | RB730 hlm. 242 |
| `[JOG]` > `[After turning on the cue button and spinning the jog, the track returns to the cue point and pause.]` | On / Off | belum terverifikasi | `[PERFORMANCE]` | Mengembalikan posisi ke cue dan pause setelah memutar jog sambil menahan cue | RB730 hlm. 242 |
| `[Continuous Playing]` | On / Off | belum terverifikasi | `[PERFORMANCE]` | Memuat dan memutar track berikutnya di daftar secara otomatis | RB730 hlm. 242 |
| `[BEAT/BPM SYNC]` > `[Sync Type]` | `BEAT SYNC`, `BPM SYNC` | belum terverifikasi | `[PERFORMANCE]` | Memilih sinkronisasi tempo+fase (Beat) atau tempo saja (BPM) | RB730 hlm. 242 |
| `[BEAT/BPM SYNC]` > `[Allow BEAT/BPM SYNC with double/half BPM]` | On / Off | belum terverifikasi | `[PERFORMANCE]` | Mengizinkan sync saat BPM track berjarak 2x atau 1/2x dari master | RB730 hlm. 242 |
| `[HOT CUE]` > `[Overwrite the current Cue with a Hot Cue (Smart Cue)]` | On / Off | belum terverifikasi | `[PERFORMANCE]` | Menjadikan Hot Cue yang ditekan sebagai temporary Cue baru | RB730 hlm. 242 |
| `[HOT CUE]` > `[Gate playback during Pause (Gate Cue)]` | On / Off | belum terverifikasi | `[PERFORMANCE]` | Saat deck pause, menekan & menahan Hot Cue memutar sementara dan kembali pause saat dilepas | RB730 hlm. 242 |
| `[AUTO BEAT LOOP]` | Panjang loop bawaan (jumlah beat) | belum terverifikasi | `[PERFORMANCE]` | Menentukan panjang loop saat tombol Auto Beat Loop di controller ditekan | RB730 hlm. 242 |

### 7.2 Tab `Mixer` dan `Effect`

| Tab | Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|---|
| `Mixer` | `[Auto Gain]` | `Enable` / `Disable` | belum terverifikasi | `[PERFORMANCE]` | Menyesuaikan volume track otomatis saat dimuat | RB730 hlm. 243 |
| `Mixer` | `[EQ]` & `[EQ Type]` | `EQ` (dengan pilihan `EQ Type`) atau `ISOLATOR` | belum terverifikasi | `[PERFORMANCE]` | Memilih kurva EQ standar atau Isolator (full kill) | RB730 hlm. 243 |
| `Mixer` | `[Channel Fader Curve]` | Pilihan kurva fader channel | belum terverifikasi | `[PERFORMANCE]` | Mengatur kurva respon channel fader | RB730 hlm. 243 |
| `Mixer` | `[CROSSFADER Curve]` | Pilihan kurva crossfader | belum terverifikasi | `[PERFORMANCE]` | Mengatur kurva transisi crossfader | RB730 hlm. 243 |
| `Mixer` | `[Output Level]` | Internal: `-21/-18/-15/-12/-9/-6/-3 dB / NONE`; External: `-12..-3 dB / NONE / +3..+9 dB` | belum terverifikasi | `[PERFORMANCE]` | Mengatur headroom output deck untuk mencegah clipping/limiter | RB730 hlm. 243 |
| `Effect` | `[RELEASE FX]` (`Unit Number` & `[Apply RELEASE FX on CFX]`) | Jumlah unit (1 = Master di Internal) + On/Off mematikan Sound Color FX saat Release FX aktif | belum terverifikasi | `[PERFORMANCE]` | Mengatur target unit Release FX dan integrasinya dengan CFX | RB730 hlm. 243 |
| `Effect` | `[MERGE FX]` (`[Enable MERGE FX]` & `[Stop playing the operating deck after MERGE FX finishes]`) | On / Off | belum terverifikasi | `[PERFORMANCE]` | Mengaktifkan Merge FX dan opsi hentikan deck setelah selesai | RB730 hlm. 243 |

*(Catatan: Item `Use FX1 and FX2 as FX SEND/RETURN` dari prompt riset awal tidak muncul sebagai entri terpisah pada teks RB730 hlm. 243; statusnya di RB 7.3.0: `belum terverifikasi`.)*

### 7.3 Tab `Sampler`, `Recordings`, `MIX POINT LINK`, dan `Others`

| Tab | Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|---|
| `Sampler` | `[SLOT]` | Jumlah slot + opsi larang timpa (*do not overwrite*) | belum terverifikasi | `[PERFORMANCE]` | Mengatur jumlah slot sampler dan proteksi timpa | RB730 hlm. 244 |
| `Sampler` | `[Capture]` (`[Location of Files]`, `[Location of a Bank for Slicer Capture]`, `[Capture the loop in an empty slot]`) | Path folder, nomor bank, On / Off | belum terverifikasi | `[PERFORMANCE]` | Mengatur penyimpanan audio tangkapan loop/slicer ke sampler | RB730 hlm. 244 |
| `Sampler` | `[Auto Panel Mode]` | On / Off | belum terverifikasi | `[PERFORMANCE]` | Membuka panel sampler otomatis saat tombol SAMPLER controller ditekan | RB730 hlm. 244 |
| `Sampler` | `[Sequence Load]` | On / Off | belum terverifikasi | `[PERFORMANCE]` | Memuat seluruh panjang track sebagai loop dan memutar otomatis | RB730 hlm. 244 |
| `Recordings` | `[Location of Files]`, `[Silence Level Threshold]`, `[Recording starts when:]` (`Pressing the REC button` / `Detecting audio input`), `[Recording ends when:]` (`Pressing the REC button` / `Detecting 20 sec. of silence`), `[Automatically separate files...]`, `[Automatically optimize audio level...]`, `[Automatically import...]`, `[Automatically display tag information...]` | Path, level dB, pilihan pemicu, On / Off | belum terverifikasi | `[PERFORMANCE]` (tidak dibahas di matriks VDJ sesuai aturan 5) | Mengatur lokasi dan otomatisasi perekaman audio | RB730 hlm. 244 |
| `MIX POINT LINK` | `[Enable MIX POINT LINK Function]`, `[Default MIX POINT Setting]` (`MIX IN`/`MIX OUT`), `[Automatically switches...]`, `[Display time]`, `[Display grids]`, `[Display only when waveform is enlarged]`, `[Automatically changes the BEAT/BPM SYNC setting]`, `[Automatically limits the zoom out range]` | On / Off, `MIX IN` / `MIX OUT` | belum terverifikasi | `[PERFORMANCE]` | Mengatur tampilan dan perilaku transisi otomatis Mix Point Link | RB730 hlm. 245 |
| `Others` | `[Quantize]` > `[Mode]` | Checked (panggil langsung dengan koreksi posisi beat) / Unchecked (tunggu beat berikutnya) | belum terverifikasi | `[PERFORMANCE]` | Mengatur cara penyesuaian beat saat memanggil Hot Cue/Loop/Sampler Loop ketika `[Q]` aktif | RB730 hlm. 246 |
| `Others` | `[Quantize]` > `[Type]` > `[SNAP]` | On / Off + nilai panjang beat *(pilihan spesifik 1/16..1 beat tidak dicetak di hlm. 246, lihat catatan)* | belum terverifikasi | `[PERFORMANCE]` | Menyelaraskan posisi saat memasang Hot Cue atau memulai Auto Beat Loop ke grid terdekat | RB730 hlm. 246 |
| `Others` | `[Quantize]` > `[Type]` > `[QUANTIZE]` | Checklist: `[HOT CUE]`, `[LOOP/SAMPLER(LOOP)]`, `[REVERSE]`, `[SEQUENCER]` | belum terverifikasi | `[PERFORMANCE]` | Memilih fungsi mana yang ikut dikuantisasi saat `[Q]` aktif | RB730 hlm. 246 |
| `Others` | `[Quantize]` > `[Setting]` | `[All Decks]` (On/Off serentak) atau per deck | belum terverifikasi | `[PERFORMANCE]` | Menentukan apakah klik `[Q]` menyalakan/mematikan quantize di semua deck sekaligus | RB730 hlm. 246 |
| `Others` | `[Ableton Link]` | Start/stop serentak, tampil/sembunyi jendela `[Ableton Link]` | belum terverifikasi | `[PERFORMANCE]` | Mengatur sinkronisasi Ableton Link | RB730 hlm. 246 |

---

## 8. Kategori `Keyboard`

| Tab | Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|---|
| `Keyboard` | Preset & pemetaan shortcut kustom | `Performance 1 (Preset)`, `Performance 2 (Preset)`, kustom per tombol | `Performance 1 (Preset)` *(diindikasikan di RBKBD hlm. 3)* | `[PERFORMANCE]` | Menetapkan shortcut keyboard untuk Browse, Deck, Hot Cue, Loop, Sampler, Recordings, General. Catatan: tidak ada shortcut bawaan untuk toggle Vinyl Mode di RBKBD hlm. 1–9 | RB730 hlm. 246; RBKBD hlm. 1–9 (`https://cdn.rekordbox.com/files/20241203185020/rekordbox7.0.5_default_keyboard_shortcut_reference_EN.pdf`) |

---

## 9. Kategori `Advanced`

| Tab | Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|---|
| `Database` | `[iTunes]` > `[iTunes Library File]` & `[Convert iTunes "Grouping" to rekordbox "Label"]` | Path XML, On / Off | belum terverifikasi | Lokal per mesin | Menentukan file XML iTunes dan konversi tag Grouping ke Label | RB730 hlm. 247 |
| `Database` | `[rekordbox xml]` > `[Export BeatGrid information]` & `[Imported Library]` | On / Off, path XML | belum terverifikasi | Lokal per mesin | Ekspor BeatGrid ke XML dan lokasi XML impor | RB730 hlm. 247 |
| `Database` | `[Auto Relocate Search Folders]` | Daftar folder pencarian | belum terverifikasi | Lokal per mesin | Folder pencarian otomatis untuk file track yang hilang/pindah | RB730 hlm. 247 |
| `Database` | `[Auto Export]` | On / Off | belum terverifikasi | `[EXPORT]` `[Khusus CDJ/XDJ]` | Ekspor otomatis track yang diimpor dari perangkat eksternal | RB730 hlm. 247 |
| `Database` | `[Database management]` | Lokasi master database (lokal / drive eksternal) | belum terverifikasi | Lokal per mesin | Memilih atau memindahkan master database beserta file analisis | RB730 hlm. 247 |
| `Browse` | `[My Tag]` | On / Off (tambahkan My Tag ke kolom Comments) | belum terverifikasi | Umum | Menulis tag My Tag ke kolom komentar di track list | RB730 hlm. 247 |
| `Browse` | `[Color]` | Edit label komentar 8 kode warna | belum terverifikasi | Umum / `[Khusus CDJ/XDJ]` | Menamai 8 kategori warna track untuk klasifikasi | RB730 hlm. 247 |
| `Browse` | `[Display speed]` | On / Off | belum terverifikasi | Umum | Mempercepat tampilan library iTunes (memakai memori lebih besar) | RB730 hlm. 248 |
| `Browse` | `[Drop-down menu]` | On / Off | belum terverifikasi | Umum | Menampilkan menu dropdown saat klik-tahan track 1 detik | RB730 hlm. 248 |
| `Browse` | `[Tag List]` | Hapus track dari Tag List saat dimuat; hapus semua saat keluar | belum terverifikasi | Umum | Mengatur pembersihan otomatis Tag List | RB730 hlm. 248 |
| `Browse` | `[Library Protection]` | On / Off | belum terverifikasi | Umum | Mencegah pengeditan atau penghapusan metadata/list secara tidak sengaja | RB730 hlm. 248 |
| `Browse` | `[Edit Library]` | On / Off | belum terverifikasi | Umum | Mengizinkan edit nama playlist/folder/metadata lewat klik ganda | RB730 hlm. 248 |
| `Browse` | `[Playback time setting]` | `1` detik sampai `60` detik | belum terverifikasi | `[PERFORMANCE]` | Lama putar sebelum track berubah warna sebagai sudah diputar | RB730 hlm. 248 |
| `Recordings` | Pengaturan rekaman (sama dengan `Controller > Recordings`) | Path, threshold, pemicu start/stop, split, optimasi level, auto import/tag | belum terverifikasi | `[EXPORT]` (tidak dibahas di matriks VDJ sesuai aturan 5) | Pengaturan rekaman untuk mode EXPORT | RB730 hlm. 248 |
| `Others` | `[Computer Name]` | String | belum terverifikasi | `[EXPORT]` `[Khusus CDJ/XDJ]` | Nama komputer yang tampil di layar CDJ/XDJ | RB730 hlm. 249 |
| `Others` | `[Quantize Beat Value]` | Nilai beat quantize | belum terverifikasi | `[EXPORT]` | Nilai quantize pada player mode EXPORT | RB730 hlm. 249 |
| `Others` | `[BEAT/BPM SYNC]` & `[HOT CUE]` (Smart Cue, Gate Cue) | Sama dengan `Controller > Deck` | belum terverifikasi | `[EXPORT]` | Pengaturan sync dan Hot Cue untuk mode EXPORT | RB730 hlm. 249 |
| `Others` | `[Export Loop As Wav]` | Pilihan sample rate | belum terverifikasi | `[EXPORT]` | Sample rate saat mengekspor loop ke WAV | RB730 hlm. 249 |
| `Others` | `[Tribe XR]`, `[Apple Music]`, `[Spotify]`, `[SoundCloud]` (PERFORMANCE), `[Beatport]`, `[Tidal]`, `[Automatic removal of auditioned tracks]`, `[Inflyte]` | Format audio unduhan, filter Explicit, folder Inflyte, On/Off hapus track audisi | belum terverifikasi | `[Khusus Cloud]` / Streaming | Pengaturan layanan streaming dan pihak ketiga | RB730 hlm. 249–250 |
| `Others` | `[Track Information]` | On / Off | belum terverifikasi | `[Khusus CDJ/XDJ]` | Menyembunyikan info track yang diputar di CDJ/XDJ pada aplikasi PRO DJ LINK | RB730 hlm. 249–250 |

---

## 10. Kategori `DVS` (`[PERFORMANCE]` mode)

| Tab | Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|---|
| `DVS` | `[Enable DVS Function]` | On / Off *(detail di rekordbox DVS setup guide)* | belum terverifikasi | `[PERFORMANCE]` (tidak dibahas di matriks VDJ sesuai aturan 5) | Mengaktifkan kontrol timecode vinyl/CD (DVS) | RB730 hlm. 250 |

---

## 11. Kategori `Extensions` (`[PERFORMANCE]` mode)

| Tab | Item | Nilai yang Mungkin | Nilai Bawaan | Penanda | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|---|
| `STEMS` | `[Enable the STEMS Function]` | On / Off | belum terverifikasi | `[PERFORMANCE]` | Mengaktifkan fitur pemisahan Track Separation (Stems) | RB730 hlm. 251 |
| `STEMS` | `[STEMS Mode]` | `3 Stems (VOCAL, INST, DRUMS)`, `4 Stems (VOCAL, INST, BASS, DRUMS)` | belum terverifikasi | `[PERFORMANCE]` | Memilih pemisahan 3 stem atau 4 stem | RB730 hlm. 251 |
| `STEMS` | `[STEMS Analysis Process]` | `Prioritize sound quality`, `Prioritize speed` | belum terverifikasi | `[PERFORMANCE]` | Memilih prioritas kualitas suara atau kecepatan analisis Stems | RB730 hlm. 251 |
| `STEMS` | `[Layout]` | `Auto Layout`, `Custom Layout` (6 pilihan), `Do not display` | belum terverifikasi | `[PERFORMANCE]` | Tata letak tampilan ACTIVE STEM / STEM ISO / STEM FX | RB730 hlm. 251 |
| `STEMS` | `[STEM Waveform Display]` | On (tampilkan hanya stem yang berbunyi) / Off (selalu waveform asli) | belum terverifikasi | `[PERFORMANCE]` | Mengubah tampilan waveform mengikuti status mute/solo stem | RB730 hlm. 251 |
| `STEMS` | `[ACTIVE STEM Setting]` | `MUTE` / `SOLO` + `[Reset the MUTE/SOLO state while loading]` | belum terverifikasi | `[PERFORMANCE]` | Mode tombol Active Stem dan reset status stem saat memuat lagu baru | RB730 hlm. 251 |
| `STEMS` | `[STEM Instant Doubles]` | Pilihan deck target | belum terverifikasi | `[PERFORMANCE]` | Menentukan deck tujuan fitur STEM Instant Doubles | RB730 hlm. 251 |
| `STEMS` | `[Memory]` > `[Increase the memory size of the analysis process]` | On / Off | belum terverifikasi | `[PERFORMANCE]` | Memperluas batas durasi track streaming untuk analisis Stems | RB730 hlm. 251 |
| `STEMS` | `[Multi-thread]` > `[Apply multi-thread to the analysis process]` | On / Off | belum terverifikasi | `[PERFORMANCE]` | Mematikan multi-thread mengurangi beban CPU tetapi memperlama analisis | RB730 hlm. 251 |
| `GROOVE CIRCUIT` | `[Enable the GROOVE CIRCUIT Function]`, `[DRUM SWAP]` (`[Eject/Load Lock]`, `[Display track titles on DRUM SWAP SLOT]`), `[DRUM CAPTURE]` (`DRUMS Stem`/`Original track`, `[Location of Files]`) | On / Off, sumber audio, path folder | belum terverifikasi | `[PERFORMANCE]` | Mengaktifkan fitur Groove Circuit, kunci slot Drum Swap, dan tangkapan drum | RB730 hlm. 252 |
| `Video` | `[Enable Video Function]` | On / Off | belum terverifikasi | `[PERFORMANCE]` (tidak dibahas sesuai aturan 5) | Mengaktifkan modul video | RB730 hlm. 252 |
| `Lighting` | `[Enable Lighting Function]` | On / Off | belum terverifikasi | `[PERFORMANCE]` (tidak dibahas sesuai aturan 5) | Mengaktifkan modul pencahayaan DMX | RB730 hlm. 252 |

---

## 12. Verifikasi Catatan Khusus & Perilaku Bawaan

1. **Aturan 1 menit pada `Histories`:** Terverifikasi di RB730 hlm. 19 (`Using [Histories]`): `[Histories]` mencatat track yang diputar selama **1 menit atau lebih** pada mode PERFORMANCE atau LINK EXPORT (`HISTORY yyyy-mm-dd`).
2. **Pengecekan item dari manual hardware Pioneer (Bagian 4 prompt):**
   - `Eject/Load Lock`, `Needle Lock`, `Memory Cue Call Lock`: **terverifikasi ada** di `Controller > Deck` (RB730 hlm. 241).
   - `Auto Cue` & `Auto Cue Level`: **terverifikasi ada** di `Controller > Deck` (RB730 hlm. 242), namun daftar angka `-36 dB` sampai `-78 dB` / `MEMORY` tidak dicetak di RB730 hlm. 242 (berasal dari spesifikasi player/hardware Pioneer; status nilai spesifik di UI RB7: `belum terverifikasi`).
   - `Hot Cue Auto Load`: **terverifikasi ada** di `DJ System > Device` (RB730 hlm. 241, `[Khusus CDJ/XDJ]`).
   - `HOT CUE color`: **terverifikasi ada** di `VIEW > Color` (RB730 hlm. 235: `CDJ`, `COLD1`, `COLD2`, `COLORFUL`).
