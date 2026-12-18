# U1 - Poles UI/UX HP dan Laptop

Terakhir dicek: 2026-12-18 (Claude Code, thread "Perbagus UI/UX HP dan laptop", skill `/semua`)

Ringkasan 3 baris:
1. Laptop: Library Hub di DJ Crate disusun ulang dari 11 kartu sama besar menjadi 4 ringkasan di atas + kolom kerja + kolom samping; ikon tray DJ Hub digambar ulang supaya terbaca di taskbar.
2. HP: Local Library tidak lagi memotong judul, Soulseek punya pintu berlabel, tag tidak lagi merah, istilah teknis (`/storage/emulated/0`, `http://`, `slskd`) hilang dari layar.
3. Semua lanjutan dari audit A1 ([A1-audit-integrasi-publik.md](A1-audit-integrasi-publik.md)); app rilis 1.770 lagu tidak disentuh, perubahan HP hanya di app debug.

## 1. Temuan (dari tangkapan layar "sebelum")

| No | Tempat | Masalah | Perbaikan |
|---|---|---|---|
| L1 | Library Hub | 11 kartu sama besar, info harian (lagu, sinkron, antrean, drive) setara dengan info jarang (Stems 0/0, SoundCloud 0 of 0, Devices). Titik hijau di setiap judul jadi bising. | Strip 4 ringkasan di atas; kolom utama (Setup check, Quick actions, Recent activity); kolom samping (Services, Connect your phone, **Library details** gabungan, Settings). Titik status hanya di samping nilai. |
| L2 | Library Hub | Teks terpotong "…" (Services, Quarantine, SoundCloud). | Baris keterangan boleh membungkus. |
| L3 | Quick actions | 6 pil sama rupa, susunan acak, tanpa penjelasan. | Petak berjudul + keterangan satu baris (mis. "Run weekly check · Opens a new window, 5–15 min"). |
| L4 | Header | Tombol Refresh tampak nonaktif (teks abu). | Gaya tombol biasa. |
| L5 | Crate | **Delete crate** sejajar dan seberat tombol utama; tombol Open/Copy tags 11 px, tinggi 22 px. | Delete crate jadi tombol samar (merah saat disorot); tombol kecil min 28 px, teks 12 px. Placeholder sampul ♪ lebih besar. |
| L6 | Sidebar | Library Hub dan daftar crate tanpa pemisah. | Label **Crates** + teks bila daftar kosong. |
| L7 | Ikon tray | Piringan gelap hilang di taskbar gelap; cincin merah membuat status "ok" terlihat seperti error; titik status kecil di 16 px. | Ubin merah + piringan vinyl putih + lencana status di pojok; ubin abu-abu saat ada layanan mati. |
| H1 | Local Library | Judul "Local Libr…" terpotong oleh 4 ikon; path mentah `/storage/emulated/0/Music/DJLIB`. | Bar atas tinggal Search + Add; baris ringkasan "193 songs · Music/DJLIB" + tombol Scan. |
| H2 | Local Library | Soulseek hanya ikon awan tanpa label (A6). | Baris berlabel **Find songs on Soulseek** · "Your PC downloads them into the library". |
| H3 | Local Library | Tag berwarna merah (warna aksi) dan beda dengan tab Library. | Tag abu-abu; ikon tag terisi putih bila sudah ditag (bukan warna saja). |
| H4 | Soulseek | "Searching through your PC · http://192.168.0.103:5030". | Alamat tanpa `http://`. |
| H5 | Settings | Label kolom "slskd API key (saved, leave empty to keep)" dua baris di dalam kolom. | "API key (saved)" + petunjuk di bawah kolom. |

## 2. Bukti

- Laptop Library Hub: [U1-laptop_library_hub_sebelum_sesudah.jpg](U1-laptop_library_hub_sebelum_sesudah.jpg)
- Laptop crate: [U1-laptop_crate_sebelum_sesudah.jpg](U1-laptop_crate_sebelum_sesudah.jpg)
- Ikon tray (16/24/32 px, taskbar gelap & terang): [U1-laptop_ikon_tray_sebelum_sesudah.jpg](U1-laptop_ikon_tray_sebelum_sesudah.jpg)
- HP (Poco X8 Pro, app debug): [U1-hp_sebelum_sesudah.jpg](U1-hp_sebelum_sesudah.jpg)

Cara uji: halaman `desktop\web` dibuka dengan data Hub asli (`get_hub_overview` dari library `E:\MAIN\LIBRARY DJ`) dan jembatan tiruan, ditangkap Chrome headless di 1280x1000 dan 1024x768, termasuk kondisi layanan mati ("Needs fixing" + tombol Start). HP: `com.djlibandro.debug` dipasang sebagai update (`adb install -r`) setelah datanya dibackup ke `C:\08_VIBECODE_PROJECT\_ARSIP\backup_debug_app_20261218\` (tar `run-as`, 15 entri, termasuk `databases/djlibandro.db`).

Uji otomatis: `hub` 52/52 OK · DJ Crate 76 OK (1 skip) · Android lihat CATATAN-SESI.

## 3. Catatan jujur

- `DJCrate.exe` belum dibangun ulang: exe sedang terbuka di PC Malik (folder `dist` terkunci). Tampilan baru terlihat lewat mode dev (`py -3.14 -m app.main` dari `desktop\`) atau setelah `build.ps1` dijalankan saat exe ditutup.
- Ikon tray baru muncul setelah tray dijalankan ulang (keluar dari menu tray lalu login ulang, atau jalankan `%LOCALAPPDATA%\djhub\start-hub-tray-hidden.vbs`). Saya tidak mematikan proses tray milik Malik.
- Tombol Scan yang baru diuji di Poco: hitungan Local Library berubah dari 193 ke 187 lagu (sama dengan Settings dan library PC). Angka 193 adalah indeks lama dari sebelum library dibersihkan.
- Muncul pop-up operator di Poco ("Tagihan Paket Darurat", tombol Cancel/Send) saat uji; saya tekan **Cancel**, tidak ada yang dikirim.

## 4. Saran berikutnya (belum dikerjakan)

1. Pindai Local Library otomatis saat Syncthing selesai sinkron, supaya angka tidak basi seperti 193 tadi.
2. Bangun ulang `DJCrate.exe` 0.4.1 saat DJ Crate ditutup.
3. Rilis perubahan HP ke app rilis `com.djlibandro` hanya atas izin Malik (pemasangan di atas 1.770 lagu).
