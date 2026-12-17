# Panduan Pengguna VirtualDJ 2026 (DJ Environment)

Terakhir dicek: 2026-12-17 (Fase P6, AMD-010, AMD-017, AMD-018)

Panduan singkat ini untuk membuka library `E:\MAIN\LIBRARY DJ` di VirtualDJ 2026 tanpa merusak database VirtualDJ maupun profil `vdj-profile` / DDJ-FLX4.

---

## 1. Cara Membuka Library di VirtualDJ

1. Colok HDD `E:` dan pastikan huruf drive terbaca sebagai `E:` di File Explorer.
2. Buka **VirtualDJ 2026**.
3. Di panel kiri (**Folder List**), buka **Local Music** atau **Drives** -> pilih **`E:`** -> buka **`MAIN`** -> **`LIBRARY DJ`**.
4. Klik kanan folder **`FILE LAGU`** -> pilih **Add to Favorites** agar sekali klik langsung terbuka tiap sesi.
5. Jangan memindah atau menyinkron folder `VirtualDJ` (database internal VirtualDJ tetap lokal di PC dan dikecualikan dari Syncthing).

---

## 2. Cara Mengatur `stemsSavedFolder` ke `_STEMS` (Langkah untuk Malik)

Per 2026-12-17 `stemsSavedFolder` di PC utama **sudah** mengarah ke `E:\MAIN\LIBRARY DJ\_STEMS`. Langkah di bawah hanya untuk PC/laptop lain:

1. Di VirtualDJ, klik ikon **Settings** (roda gigi di kanan atas).
2. Buka tab **Options** (di sisi kiri).
3. Di kotak pencarian Options, ketik: **`stemsSavedFolder`**.
4. Klik nilai di sebelah kanan `stemsSavedFolder`, lalu arahkan ke folder:
   `E:\MAIN\LIBRARY DJ\_STEMS`
5. Tutup jendela **Settings** (VirtualDJ menyimpan otomatis ke `settings.xml`).

> **Catatan penting (AMD-010):** Folder `_STEMS` sudah dikecualikan di `.stignore` sehingga tidak ikut tersinkron ke HP. **Tahan pembuatan stem massal** sampai susunan folder `FILE LAGU` sudah final agar rapi.

> **Hasil uji V1 (AMD-022):** VirtualDJ menyimpan stem sebagai `_STEMS\<kode folder>-<hash>\<namafile>.vdjstems`. Bila lagu dipindah ke folder lain (VirtualDJ sedang terbuka atau tertutup), VirtualDJ **memindahkan stemnya sendiri** ke subfolder baru tanpa menghitung ulang. Yang belum diuji: ganti nama file lagu, pindah ke drive lain, dan HDD di laptop lain.

---

## 3. Cara Memakai MyTag & Crate Hasil Ekspor Hub

### Melihat & Mencari MyTag di VirtualDJ
Hub menulis MyTag ke dua kolom standar yang langsung dibaca VirtualDJ (tanpa menyentuh BPM dan Key bawaan):

| Field MyTag | Kolom di VirtualDJ | Contoh Isi |
|---|---|---|
| `GENRE` | **Genre** | `Tech House`, `UK Garage` |
| `ENERGY`, `VOCAL`, `STATUS` | **Comment** | `[DJHUB: E=Peak \| V=Vocal \| S=Ready]` |

- Untuk menyaring cepat di kotak **Search** VirtualDJ, cukup ketik `E=Peak`, `V=Vocal`, atau `S=Ready`.
- Komentar lama yang sudah ada di file (misalnya tautan Spotify) tetap aman dan tidak dihapus.

### Membuka Crate & Daftar "Siapkan Stems"
1. Jalankan ekspor crate dari terminal (mode kering dulu untuk pratinjau, lalu `--apply` untuk menulis):
   - Pratinjau (aman, tidak menulis file):
     `python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" export-vdj`
   - Tulis nyata ke `E:\MAIN\LIBRARY DJ\_CRATES\`:
     `python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" export-vdj --apply`
2. Cek progres stem (dasbor `stems siap X/Y`):
   `python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" stems-status`
3. Di VirtualDJ, buka `E:\MAIN\LIBRARY DJ\_CRATES\`:
   - Setiap crate muncul satu kali sebagai file **`.vdjfolder`** utama di `_CRATES\`.
   - Salinan **`.m3u8`** tiap crate disimpan terpisah di subfolder `_CRATES\m3u8\` (Opsi A, AMD-020) agar tidak membingungkan di daftar folder VirtualDJ.
   - File **`Siapkan Stems.m3u8`** tetap berada di akar `_CRATES\` dan berisi daftar lagu yang belum punya file `.vdjstems` di `_STEMS`. Bila susunan `FILE LAGU` sudah final, Malik bisa membuka playlist ini, pilih lagu yang diinginkan, klik kanan -> **Audio Stems** -> **Prepare Stems**.

---

## 4. Aturan Eject Aman HDD `E:` (exFAT)

1. Tutup **VirtualDJ 2026** terlebih dahulu.
2. Klik shortcut Desktop **`Stop Syncthing`** agar sinkronisasi berhenti rapi.
3. Tutup jendela File Explorer yang membuka `E:`.
4. Klik ikon **Safely Remove Hardware** di tray Windows -> **Eject Seagate Expansion**.
5. Tunggu notifikasi aman sebelum mencabut kabel USB.
