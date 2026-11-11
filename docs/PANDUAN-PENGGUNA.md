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
  4. Tentukan kehadiran vokal: **None**, **Female**, **Male**, atau **Rap**.
  5. Pilih status lagu: **Proven** (terbukti memicu reaksi lantai dansa), **Flopped** (kurang berhasil), atau **Untested**.
  6. Ketuk **Save Tags** untuk menyimpan.
- **Memasukkan ke Krate Unduhan:** Ketuk tombol **Add to Crate** untuk menambahkan lagu ke dalam krate unduhan pilihan (misalnya *Weekend Set*, *Warm Up*, dsb).

### 2.3 Tab Library & Ekspor Crate
- Buka tab **Library**, pilih krate unduhan yang ingin diekspor.
- Ketuk ikon **Export Crate** di pojok kanan atas.
- Pilih lokasi penyimpanan di memori HP atau Google Drive / USB OTG melalui jendela Storage Access Framework (SAF).
- Berkas akan tersimpan dalam format `.djcrate` (misal: `Weekend_Set_20261029.djcrate`).

---

## 3. Menggunakan Aplikasi Desktop (DJ Crate)

### 3.1 Mengimpor Berkas .djcrate
- Buka aplikasi **DJ Crate** di laptop Windows (`DJCrate.exe`).
- Klik tombol **Import Crate** di sidebar kiri, lalu pilih berkas `.djcrate` yang telah ditransfer dari HP.
- Seluruh daftar lagu, tautan unduhan, dan penandaan tag akan tampil seketika di tabel utama.

### 3.2 Membuka Tautan Unduhan Sekaligus (*Batch Open*)
- Klik tombol **Open All Links** di bagian atas tabel.
- Aplikasi akan membuka tautan unduhan satu per satu di peramban web dengan jeda otomatis (1,5 hingga 3 detik) agar tidak terblokir oleh penyedia unduhan seperti Hypeddit atau Toneden.
- Lagu yang tautannya telah dibuka akan ditandai secara otomatis dengan simbol centang hijau (`✓`).
- Anda dapat menghentikan proses kapan saja dengan mengklik tombol **Stop**.

### 3.3 Menyalin Tag ke Rekordbox (Pioneer DJ)
- Klik tombol **Copy Tags** di samping baris lagu.
- Format teks khusus yang rapi akan tersalin ke papan klip Windows:
  ```text
  GENRE: Tech House | ENERGY: Peak | VOCAL: Rap | STATUS: Proven
  ```
- Di Rekordbox, tempelkan informasi tag ini ke kolom komentar atau gunakan sebagai acuan penandaan cepat kategori *My Tag*.

### 3.4 Shortcut Desktop Windows & Keamanan Impor
- Jalankan `scripts\desktop\Create-Shortcut.ps1` dari folder ekstrak portabel `DJCrate` untuk membuat shortcut `DJ Crate.lnk` di Desktop.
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

