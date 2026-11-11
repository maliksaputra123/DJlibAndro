# Panduan Pengguna (PANDUAN-PENGGUNA.md)

Panduan operasional alur kerja kurasi musik harian bagi DJ Malik menggunakan aplikasi Android **djlibandro** dan aplikasi desktop **DJ Crate**.

---

## 1. Alur Kerja Kurasi Musik Tiga Tahap

```mermaid
flowchart LR
    A["1. Pantau & Seleksi\n(Inbox di HP)"] --> B["2. Dengar & Beri Tag\n(Queue & My Tag di HP)"]
    B --> C["3. Ekspor & Buka Tautan\n(.djcrate ke Laptop)"]
    C --> D["4. Impor ke Rekordbox\n(Koleksi USB DJ Siap)"]
```

---

## 2. Menggunakan Aplikasi Android (djlibandro)

### 2.1 Tab Inbox (Menyortir Lagu Baru)
- Lagu-lagu baru dari akun SoundCloud yang dipantau akan otomatis muncul di tab **Inbox**.
- **Memilih Lagu Cepat:** Geser jari ke arah kiri pada baris lagu untuk memilih lagu. Bar seleksi akan muncul di bagian bawah layar.
- **Pindahkan ke Antrean:** Ketuk tombol **Move to Queue** pada bar bawah. Lagu yang terpilih akan berpindah ke tab Queue untuk dikurasi lebih mendalam.

### 2.2 Tab Queue (Mendengar & Menandai Lagu)
- **Mendengarkan Lagu:** Ketuk judul lagu untuk memutar pratinjau instan. Mini player di bagian bawah layar dapat ditarik ke atas untuk tampilan penuh (*Expandable Player*).
- **Membuka Wizard My Tag:**
  1. Ketuk ikon tag atau ringkasan tag pada baris lagu untuk membuka lembar penandaan.
  2. Jawab pertanyaan Genre dengan mengetuk **Ya** atau **Tidak**.
  3. Pilih tingkat energi lagu: **Low**, **Mid**, **High**, atau **Peak**.
  4. Tentukan kehadiran vokal: **Pop**, **R&B**, **Rap**, **Indo**, **Instrumental**, atau **Clear** (kosong / `None`).
  5. Pilih status lagu: **Proven** (terbukti memicu reaksi lantai dansa), **Flopped** (kurang berhasil), atau **Untested**.
  6. Ketuk **Save** untuk menyimpan.
- **Memasukkan ke Krate Unduhan:** Ketuk tombol **Add to Crate** pada baris lagu di **Queue** untuk menambahkan lagu ke dalam download crate pilihan (misalnya *Weekend Set*, *Warm Up*, dsb). Download Crate di Queue terpisah dari Library Crate di tab Library.

### 2.3 Ekspor Download Crate (Tab Queue -> Crates)
- Buka tab **Queue**, lalu ketuk tombol **Crates** (ikon folder di kanan atas) untuk membuka daftar Download Crate.
- Pilih download crate yang ingin diekspor untuk membuka layar detail crate.
- Ketuk tombol **Export** untuk menyimpan berkas lewat Storage Access Framework (SAF) ke memori HP, Google Drive, atau USB OTG.
- Berkas akan tersimpan dalam format `.djcrate` (misal: `Weekend_Set_20261029.djcrate`).

---

## 3. Menggunakan Aplikasi Desktop (DJ Crate)

### 3.1 Mengimpor Berkas .djcrate
- Buka aplikasi **DJ Crate** di laptop Windows (`DJCrate.exe`).
- Klik tombol **Import** di sidebar kiri, lalu pilih berkas `.djcrate` yang telah ditransfer dari HP.
- Seluruh daftar lagu, tautan unduhan, dan penandaan tag akan tampil seketika di tabel utama.

### 3.2 Membuka Tautan Unduhan Sekaligus (*Batch Open*)
- Klik tombol **Open All** di bagian atas tabel.
- Aplikasi akan membuka tautan unduhan satu per satu di peramban web dengan jeda aman otomatis (`300 ms` per tab) agar pembukaan tab tetap rapi dan stabil.
- Lagu yang tautannya telah dibuka akan ditandai secara otomatis dengan simbol centang hijau (`✓`).
- Anda dapat menghentikan proses kapan saja dengan mengklik tombol **Stop**.

### 3.3 Menyalin Tag ke Rekordbox (Pioneer DJ)
- Klik tombol **Copy Tags** di samping baris lagu.
- Format teks khusus yang rapi akan tersalin ke papan klip Windows:
  ```text
  GENRE: House | ENERGY: Peak | VOCAL: Rap | STATUS: Proven
  ```
- Di Rekordbox, tempelkan informasi tag ini ke kolom komentar atau gunakan sebagai acuan penandaan cepat kategori *My Tag*.

### 3.4 Shortcut Desktop Windows & Keamanan Impor
- Jalankan `.\Create-Shortcut.ps1` langsung dari folder ekstrak portabel `DJCrate` (atau `scripts\desktop\Create-Shortcut.ps1` dari repositori) untuk membuat shortcut `DJ Crate.lnk` di Desktop.
- Aplikasi memblokir file `.djcrate` rusak, tautan `javascript:`, dan hanya mengizinkan satu jendela `DJCrate.exe` berjalan bersamaan agar riwayat `state.json` tetap aman.
- Bila membuka lebih dari 25 tautan sekaligus, aplikasi akan menampilkan dialog konfirmasi sebelum membuka tab peramban.

---

## 4. Fitur Putar Acak (Shuffle), Pengaturan & Diagnostik HP

### 4.1 Putar Acak ala Spotify (*Shuffle*)
- Tombol **Shuffle** tersedia di header layar **Queue**, **Crate Detail**, dan di dalam layar penuh **Expandable Player**.
- Urutan acak memutar semua lagu satu kali per putaran (*no repeats*) sambil menyebar lagu dari artis yang sama agar tidak berurutan jika memungkinkan.
- Menekan **Previous** memutar ulang lagu yang sebelumnya didengar; mengaktifkan/mematikan **Shuffle** saat lagu sedang berjalan tidak mengulang lagu yang sedang diputar.
- Status acak tersimpan otomatis di database lokal sehingga bertahan saat aplikasi ditutup lalu dibuka kembali.

### 4.2 Pengaturan & Umpan Balik Haptik (*Settings*)
- Buka halaman **Sources**, lalu ketuk ikon gerigi **Settings** di pojok kanan atas (atau ikon Settings di **Library**).
- Aktif/nonaktifkan **Haptic Feedback** untuk menyalakan atau mematikan getaran tipis saat geser-pilih (*swipe select*) dan penekanan tombol utama.

### 4.3 Diagnostik & Log Crash Offline
- Dari **Settings**, pilih **Diagnostics & Crash Logs** untuk melihat catatan error lokal atau laporan crash terakhir.
- Tidak ada data yang dikirim ke server mana pun; log tersimpan privat di HP selama maksimal **7 hari** lalu terhapus otomatis.
- Anda dapat menekan **Copy All** untuk menyalin log atau **Purge Logs** untuk menghapus seluruh log seketika.

