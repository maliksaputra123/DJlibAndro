# Panduan Harian & Mingguan DJ Environment

Terakhir dicek: 2026-12-18 (Claude, audit A1: Library Hub jadi pusat kendali)

Ringkasan 3 baris:
1. Panduan ini berisi kebiasaan harian Malik untuk menambah lagu dari mana pun dan memastikan semuanya muncul di PC dan HP.
2. Bagian mingguan cukup satu perintah (`cek-mingguan.ps1`): audit keutuhan library, backup tambah-saja, lalu ringkasan dasbor.
3. Aturan emas: lagu tidak pernah dihapus, hanya dipindah ke `_KARANTINA`; database VirtualDJ tidak pernah disentuh alat ini.

---

## 1. Yang jalan sendiri di PC

Saat Windows masuk, tiga program kecil jalan otomatis dari folder Startup (`DJHub-Watcher`, `DJHub-Syncthing`, `DJHub-Slskd`):

| Program | Tugas |
|---|---|
| Hub Watcher | Memindah lagu dari `_MASUK\browser`, `_MASUK\manual`, `_MASUK\soulseek` ke `FILE LAGU\_BARU`, mencatat event, memproses permintaan Soulseek dari HP, dan menautkan link SoundCloud. |
| Syncthing | Menyamakan `E:\MAIN\LIBRARY DJ` dengan `Music/DJLIB` di Poco (dua arah). |
| slskd | Mesin Soulseek untuk pencarian dan unduhan dari HP. |

Syarat: HDD library sudah tercolok dan terbaca sebagai `E:` **sebelum** bekerja.

## 2. Rutinitas harian

| Kapan | Langkah | Hasil yang benar |
|---|---|---|
| Mulai | Colok HDD, pastikan muncul `E:`. Buka DJ Crate (langsung tampil **Library Hub**). | Lencana **All good** dan kartu **Setup check** hijau; bila merah, ikuti saran di barisnya atau tekan **Start** di kartu Background services. |
| Tambah lagu di PC (browser) | Unduh lagu ke `E:\MAIN\LIBRARY DJ\_MASUK\browser`. | ≤ 30 detik pindah ke `FILE LAGU\_BARU`, muncul di Library Hub. |
| Tambah file manual di PC | Library Hub › **Open drop folder**, salin file ke sana. | Sama seperti di atas. |
| Tambah dari HP (Download) | Unduh lagu lewat browser HP → `djlibandro` → Library → Local Library → ketuk baris merah "new song in Downloads" (atau tekan ikon Scan). | Lagu masuk `FILE LAGU/_BARU` di HP, ±15 detik kemudian ada di PC. File asli di Download tetap ada. |
| Cari di Soulseek dari HP | Local Library → ikon awan → ketik judul → layar menghitung detik & jumlah jawaban (±15–30 detik) → **Download**. Koneksi PC diatur di Library → ⚙ → **Library & PC** (**Save & Test**). | ±30 detik: lagu di `FILE LAGU\_BARU` di PC, lalu di HP. |
| Simpan link SoundCloud | Local Library → **+** → tempel link → **Save Link**. | Library Hub: jumlah link "matched to a song" naik bila lagunya sudah ada. |
| Main di VirtualDJ | Library Hub › **Export crates for VirtualDJ**, lalu buka VirtualDJ; crate ada di `_CRATES`. | Lagu baru ada di folder `FILE LAGU\_BARU`. |
| Selesai | Tutup VirtualDJ → tunggu Library Hub "Up to date" → **Eject aman** HDD sebelum dicabut. | Tidak ada tanda "Full Repair Needed" baru di `E:`. |

Hapus lagu: jangan hapus file. Pindahkan ke `_KARANTINA\dihapus` (bisa dipulihkan kapan saja).

## 3. Rutinitas mingguan (± 5–15 menit, sebagian besar menunggu)

Tekan **Run weekly check** di Library Hub (jendela PowerShell terbuka dan berjalan sendiri), atau jalankan perintah ini (HDD tercolok, VirtualDJ boleh tertutup):

```powershell
powershell -ExecutionPolicy Bypass -File "C:\08_VIBECODE_PROJECT\djlibandro\hub\scripts\cek-mingguan.ps1"
```

Isinya, berurutan:

| No | Langkah | Lulus bila |
|---|---|---|
| 1 | `audit` (hanya baca): setiap lagu di katalog ada & isi audionya sama, setiap file audio terbaca, bandingkan dengan backup | `problems = 0` |
| 2 | `backup-audio` ke `C:\backup\audio` (tambah-saja, tanpa hapus) + cek SHA-256 semua file | `ok = true`, semua cocok |
| 3 | Ringkasan dasbor: sinkron, ruang disk, kesehatan volume, antrean `_MASUK`, karantina | Sync up to date, ruang kosong > 10 %, antrean 0 |

Hasil lengkap tersimpan di `C:\backup\laporan-mingguan\<tanggal>.json` (tombol **Open last report**); baris **Weekly check** di Setup check menjadi oranye bila sudah lewat 8 hari. Bila ada yang gagal, jangan perbaiki sendiri: kirim berkas laporan itu ke Claude.

Langkah tambahan mingguan di HP (1 menit): buka Syncthing-Fork → folder library **Up to Date**.

## 4. Tanda bahaya

| Tanda | Artinya | Tindakan |
|---|---|---|
| Audit `missing` > 0 | Lagu di katalog hilang dari tempatnya | Cek `_KARANTINA` dan folder lain dulu; jangan buat ulang. |
| Audit `hash_changed` > 0 | Isi audio berubah (rusak atau diganti) | Bandingkan dengan `C:\backup\audio`; pulihkan dari backup. |
| Audit `unreadable` > 0 | File tidak bisa dibaca | Coba putar; bila rusak, pindah ke `_KARANTINA\rusak`. |
| Disk "Full Repair Needed" | Volume exFAT pernah dicabut tanpa eject | Backup dulu, lalu `chkdsk E:` (checklist tes fisik akhir no 1). |
| Sync tidak "Up to date" > 1 jam | HP tidak terhubung | Buka Syncthing-Fork di HP, pastikan Wi-Fi sama. |
