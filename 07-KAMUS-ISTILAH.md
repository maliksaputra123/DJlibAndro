# 07 - Kamus Istilah Teknis (Bahasa Sederhana)

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Kamus ini menerjemahkan istilah teknis yang sering muncul di dokumen proyek Malik ke bahasa Indonesia sehari-hari.
2. Tujuannya agar Malik bisa membaca laporan AI atau hasil skrip cek tanpa bingung.
3. Bila ada istilah baru di sesi berikutnya, tambahkan satu baris di tabel ini.

---

## Kamus Istilah

| Istilah | Arti Sederhana |
|---|---|
| **ADB (Android Debug Bridge)** | Alat resmi Android di PC untuk menghubungkan, memasang APK, dan mengecek HP lewat kabel USB. |
| **APK** | File pemasang (installer) aplikasi Android, mirip `.exe` di Windows. |
| **AppData (`%APPDATA%`)** | Folder tersembunyi di Windows tempat aplikasi menyimpan pengaturan dan data pribadi (misalnya data `DJ Crate` dan `PadDeck`). |
| **Branch (`main`)** | Cabang jalur penyimpanan kode di Git; `main` adalah cabang utama yang dianggap paling resmi. |
| **Build / `versionCode`** | Nomor urut bangunan aplikasi yang selalu naik tiap kali dibuat versi baru (misal versi `1.6.4` punya build `29`). |
| **Commit** | Satu titik simpan perubahan kode di Git lengkap dengan catatan apa yang diubah. |
| **Crate / `.djcrate`** | Daftar kumpulan lagu (mirip playlist). File `.djcrate` adalah file ekspor dari `djlibandro` di HP untuk dibuka di `DJ Crate` PC. |
| **Dark Mode Only** | Tampilan aplikasi hanya memakai warna gelap (hitam/abu tua) tanpa pilihan tema terang. |
| **Force-push** | Memaksa menimpa riwayat kode di GitHub dengan kode lokal; berbahaya karena bisa menghapus riwayat kerja lama. |
| **Git / Repo (Repositori)** | Sistem pencatat riwayat perubahan file/kode; "repo" adalah folder proyek yang dicatat riwayatnya (baik di PC maupun di GitHub). |
| **`git status` (bersih / kotor / untracked)** | Perintah untuk melihat apakah ada file yang berubah. "Bersih" = semua sudah tercatat; "untracked" = ada file baru yang belum dicatat Git. |
| **Keystore (`release.jks` & `keystore.properties`)** | "Kunci tanda tangan digital" resmi untuk membangun APK rilis `djlibandro`. Wajib disimpan aman dan tidak boleh dibagikan ke siapa pun atau diunggah ke GitHub. |
| **Metadata / Tag (ID3 / MyTag)** | Informasi yang menempel di file lagu (judul, artis, genre, energi, vokal, status). |
| **Migrasi Database (Non-Destruktif)** | Proses memperbarui bentuk database aplikasi ke versi baru **tanpa menghapus** data lagu yang sudah ada. |
| **Path** | Alamat lengkap lokasi folder atau file di komputer, contoh `C:\08_VIBECODE_PROJECT\djlibandro`. |
| **PyInstaller** | Alat yang membungkus kode Python menjadi file program mandiri `.exe` (seperti `DJCrate.exe`) supaya bisa jalan tanpa buka terminal. |
| **Read-only (Hanya-baca)** | Mode aman yang hanya melihat/membaca isi file tanpa mengubah, memindah, atau menghapus apa pun. |
| **Regresi (Uji Regresi)** | Menjalankan ulang tes otomatis beberapa kali untuk memastikan perubahan baru tidak merusak fitur lama. |
| **Room (SQLite)** | Mesin database lokal di dalam HP Android tempat `djlibandro` menyimpan daftar lagu, link, dan crate. |
| **Serverless** | Aplikasi tidak butuh server pribadi; langsung terhubung dari HP ke internet (SoundCloud). |
| **`slskd`** | Aplikasi Soulseek versi modern yang bisa berjalan di latar belakang dan dikontrol otomatis lewat web/API. |
| **Syncthing** | Aplikasi gratis untuk menyinkronkan folder antara PC dan HP secara otomatis lewat Wi-Fi tanpa lewat server cloud pihak ketiga. |
| **Unit Test** | Tes otomatis kecil-kecilan pada bagian kode untuk memastikan logika aplikasi berjalan benar tanpa error. |
| **WebView2 / pywebview** | Komponen peramban Edge bawaan Windows yang dipakai aplikasi desktop (`DJ Crate`) untuk menampilkan antarmuka web di dalam jendela aplikasi Windows. |
