# Panduan Salinan Ketiga (Backup di Luar Rumah)

Terakhir dicek: 2026-12-18 (R2, saran A1 dari laporan R1)

Saat ini lagu ada di dua tempat yang **sama-sama di rumah**: HDD `E:` (asli) dan `C:\backup\audio` (backup di PC). Kalau rumah kebanjiran, kemalingan, atau tersambar petir, keduanya bisa hilang bersama. Aturan 3-2-1: **3 salinan, 2 media, 1 di luar rumah**.

---

## 1. Yang dibutuhkan

- Satu HDD eksternal kedua (ukuran minimal sama dengan isi library, sekarang sekitar 4 GB lagu, sisakan ruang untuk tumbuh; 500 GB-1 TB sudah lega).
- Tempat aman di luar rumah: rumah keluarga, kantor, atau loker. Tukar/bawa pulang sebulan sekali.

## 2. Pasang sekali

1. Colok HDD kedua ke PC. Catat huruf drive-nya, misalnya `F:`.
2. Beri nama volume yang mudah dikenali, misalnya `DJ-BACKUP-2`.
3. Atur lokasi salinan ketiga untuk cek mingguan. Buka PowerShell, jalankan (ganti `F:` sesuai huruf drive):

```powershell
[Environment]::SetEnvironmentVariable("DJHUB_OFFSITE", "F:\dj-backup-ketiga", "User")
```

4. Tutup dan buka lagi PowerShell/DJ Crate agar setelan terbaca.

## 3. Setiap kali HDD kedua dibawa pulang

1. Colok HDD kedua.
2. Jalankan cek mingguan seperti biasa (DJ Crate > Library Hub > **Run weekly check**, atau):

```powershell
powershell -ExecutionPolicy Bypass -File "C:\08_VIBECODE_PROJECT\djlibandro\hub\scripts\cek-mingguan.ps1"
```

3. Baris **Salinan ketiga (luar rumah)** harus berisi dua angka yang sama, misalnya `552/552`.
4. Eject aman HDD kedua (klik kanan drive > Eject), bawa lagi ke luar rumah.

Kalau HDD kedua tidak tercolok, cek mingguan menulis `drive tidak tercolok` dan **tidak** dihitung gagal.

## 4. Aturan keamanan (sama dengan backup utama)

- Salinan memakai `robocopy /E`: **tambah saja**, tidak pernah menghapus file di HDD kedua (tanpa `/MIR`, tanpa `/PURGE`).
- Setiap file dicek SHA-256 setelah disalin.
- Folder `_STEMS`, `_CRATES`, `_MASUK`, `VirtualDJ`, dan metadata Syncthing tidak disalin (bisa dibuat ulang).
- HDD kedua ditandai sebagai salinan backup (`.djlib\backup-copy.json`), jadi Hub tidak akan salah mengira HDD itu library aktif.

## 5. Database VirtualDJ dan djay

Sejak R2, cek mingguan juga menyalin database **VirtualDJ** (`database.xml`, `settings.xml`, MyLists, History, Mappers, dll.) dan library **djay Pro** ke `C:\backup\app-data\<tanggal_jam>\`. Setiap minggu folder baru (tidak menimpa yang lama). `license.dat` VirtualDJ **tidak** disalin. Untuk dibawa ke luar rumah, salin folder `C:\backup\app-data` ke HDD kedua secara manual bila perlu (ukurannya kecil, sekitar 9 MB per minggu).

Perintah manual:

```powershell
python -m libcore_py.cli backup-appdata --dest "C:\backup\app-data"
```

(jalankan dari folder `C:\08_VIBECODE_PROJECT\djlibandro\hub`).

## 6. Cara memulihkan

1. Colok HDD kedua.
2. Salin folder lagu yang hilang dari `F:\dj-backup-ketiga\...` kembali ke `E:\MAIN\LIBRARY DJ\...` lewat Explorer (copy, bukan move).
3. Jalankan `audit` untuk memastikan isi cocok:

```powershell
python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" audit --backup "F:\dj-backup-ketiga"
```
