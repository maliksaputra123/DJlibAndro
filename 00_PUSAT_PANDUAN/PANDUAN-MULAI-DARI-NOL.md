# Panduan Mulai dari Nol (PC + HP)

Terakhir dicek: 2026-12-18 (Claude, audit A1)

Ringkasan 3 baris:
1. Panduan ini untuk memasang DJ Environment di PC dan HP baru, urut dari HDD library sampai HP bisa cari Soulseek.
2. Setelah terpasang, semua status dan perbaikan cukup dari **DJ Crate › Library Hub** (PC) dan **djlibandro › Library › ⚙ Settings › Library & PC** (HP).
3. Aturan emas tetap: lagu tidak pernah dihapus (hanya ke `_KARANTINA`), database VirtualDJ tidak disentuh.

---

## 1. Yang dibutuhkan

| Bagian | Isi |
|---|---|
| HDD library | Folder library dengan penanda `.djlib\library.json` (contoh: `E:\MAIN\LIBRARY DJ`). |
| PC Windows | Python 3.13+, FFmpeg (`ffprobe`), Syncthing, slskd, DJ Crate, VirtualDJ. |
| HP Android | `djlibandro`, Syncthing-Fork, Wi-Fi yang sama dengan PC. |

## 2. Urutan pasang di PC

| No | Langkah | Cek berhasil |
|---|---|---|
| 1 | Colok HDD library. | Folder library terbuka di Explorer. |
| 2 | Pasang FFmpeg: `winget install Gyan.FFmpeg`. | `ffprobe -version` jalan. |
| 3 | Pasang Syncthing & slskd di `%LOCALAPPDATA%\djhub\` dan buat 3 shortcut Startup (`DJHub-Watcher`, `DJHub-Syncthing`, `DJHub-Slskd`). Di PC Malik ini sudah ada; untuk PC lain lihat `kartu\dj-hub.md`. | Setelah masuk Windows, tiga layanan jalan. |
| 3b | Jalankan pemasang: `powershell -ExecutionPolicy Bypass -File hub\scripts\pasang-dj-hub.ps1` (lihat rencana), lalu ulangi dengan `-Apply`. Ikon tray butuh `python -m pip install --user pystray Pillow`. | Semua baris `[ok]`/`[sama]`; ikon **DJ Hub** muncul di tray (titik hijau) dan shortcut **DJ Crate** ada di Desktop. |
| 4 | Buka **DJ Crate**. Aplikasi langsung membuka **Library Hub**. | Kartu **Setup check** berwarna hijau ("Everything is set up"), atau daftar yang perlu diperbaiki beserta caranya. |
| 5 | Bila library tidak ketemu: **Settings › Change library folder…** lalu pilih folder teratas library. | Library Hub menampilkan jumlah lagu. |
| 6 | Bila ada layanan mati: kartu **Background services › Start**. | Titik berubah hijau dalam ±10 detik. |

## 3. Urutan pasang di HP

| No | Langkah | Cek berhasil |
|---|---|---|
| 1 | Pasang Syncthing-Fork, pasangkan dengan PC, terima folder library ke `Music/DJLIB`. Atur baterai **Tanpa batasan** + **Autostart**. | Folder terisi lagu. |
| 2 | Buka `djlibandro` › **Library** › ikon **⚙** › **Library & PC**. | "Library on this phone" hijau: *Synced with your PC library*. |
| 3 | Di PC: Library Hub › **Connect your phone** › salin alamat (mis. `http://192.168.0.103:5030`) dan tekan **Show API key**. | Alamat & kunci terlihat di PC. |
| 4 | Di HP: isi **PC address** dan **slskd API key** › **Save & Test**. | Muncul *Connected. Soulseek search is ready.* |
| 5 | Bila muncul pesan lain, ikuti isinya: alamat salah, PC tak terjangkau (Wi-Fi beda / slskd mati / firewall), atau kunci salah. | Ulangi **Save & Test**. |

## 4. Pemakaian sehari-hari

Lihat `PANDUAN-HARIAN.md`. Ringkasnya: tambah lagu lewat folder drop (`_MASUK\manual`, tombol **Open drop folder**), browser, Soulseek dari HP, atau Download di HP; semua otomatis masuk `FILE LAGU\_BARU` lalu tersinkron ke HP. Seminggu sekali tekan **Run weekly check** di Library Hub.

## 5. Arti warna di Library Hub

| Warna | Arti |
|---|---|
| Hijau | Beres. |
| Biru | Informasi, normal (mis. HP sedang di luar rumah). |
| Oranye | Perlu dilihat, tidak darurat (mis. cek mingguan sudah lewat 8 hari). |
| Merah | Perlu diperbaiki sekarang; tombol/saran perbaikan ada di baris itu. |
