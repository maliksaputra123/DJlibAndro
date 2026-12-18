"""Naskah video panduan DJ Environment: workflow dari awal sampai akhir (pemula).
Tiap SEGMEN: kartu teks, kartu alur (kotak + panah), atau rekaman layar + teks di samping.
Kunci: bagian, judul, isi, suara (narasi AI), sumber, mulai, akhir, kecepatan, crop, geser (pan vertikal),
alur (daftar kotak), durasi (minimal). Durasi akhir = panjang narasi + jeda."""

JUDUL_FILE = "Panduan-DJ-Environment.mp4"
SUARA = "id-ID-GadisNeural"
M = "mentah/"

SEGMEN = [
    dict(judul="DJ Environment",
         isi="Satu library lagu. Banyak pintu masuk.\nPanduan workflow dari awal sampai akhir.",
         suara="Halo! Ini panduan DJ Environment. Satu library lagu yang sama bisa kamu isi dari PC, dari HP, "
               "dari Soulseek dan SoundCloud, lalu langsung dipakai di VirtualDJ, djay Pro, dan USB untuk CDJ di club. "
               "Kita bahas dari awal sampai akhir, pelan-pelan."),
    dict(bagian="Peta sistem", judul="Semua lagu tinggal di satu tempat",
         alur=["Sumber lagu\nPC · HP · Soulseek\nSoundCloud", "HDD E:\nLIBRARY DJ", "HP Poco\ndjlibandro", "Main\nVirtualDJ · djay\nUSB CDJ"],
         isi="HDD E:\\MAIN\\LIBRARY DJ adalah rumah semua lagu. Syncthing menyalin isinya ke HP, dua arah.",
         suara="Pertama, kenali petanya. Semua lagu tinggal di satu tempat: hardisk E, folder LIBRARY DJ. "
               "Lagu baru dari mana pun masuk ke sana. Syncthing menyalin library itu ke HP Poco, dua arah, otomatis. "
               "Dari library yang sama, kamu main di VirtualDJ, djay Pro, atau bawa ke club lewat USB."),
    dict(bagian="Peta sistem", judul="Yang jalan sendiri di PC",
         isi="• Hub Watcher: memindah lagu baru dari _MASUK ke FILE LAGU\\_BARU.\n"
             "• Syncthing: menyamakan library PC dan HP.\n"
             "• slskd: mesin Soulseek untuk cari dan unduh dari HP.\n"
             "• Ikon DJ Hub di tray: lampu status.\n\nSemua nyala otomatis saat Windows masuk.",
         suara="Di PC ada tiga program kecil yang jalan sendiri saat Windows menyala. Hub Watcher memindah lagu baru ke folder yang benar. "
               "Syncthing menyamakan library dengan HP. Dan slskd adalah mesin Soulseek. Kamu tidak perlu membukanya satu per satu."),
    dict(bagian="Persiapan sekali saja", judul="Sambungkan HP ke PC",
         isi="Di HP: Library › ⚙ Settings › Library & PC.\n"
             "Isi PC address dan API key, lalu tekan Save & Test.\n\n"
             "Alamat dan API key ada di PC: DJ Crate › Library Hub › Connect your phone.\n"
             "\"Last synced with PC\" hijau = HP dan PC tersambung.",
         sumber=M + "hp_soulseek.mp4", mulai=14, akhir=20,
         suara="Persiapan ini cukup sekali saja. Di HP, buka aplikasi djlibandro, masuk ke Library, lalu ikon gerigi Settings. "
               "Di bagian Library and PC, isi alamat PC dan API key. Keduanya bisa dilihat di PC, di DJ Crate, menu Connect your phone. "
               "Tekan Save and Test. Kalau tulisan Last synced with PC berwarna hijau, berarti HP dan PC sudah tersambung."),
    dict(bagian="Mulai hari", judul="Colok HDD, buka DJ Crate",
         isi="Pastikan HDD muncul sebagai drive E:.\nBuka DJ Crate dari Desktop: langsung tampil Library Hub.\n\n"
             "Cek: Phone sync \"Up to date\", Incoming \"Nothing waiting\", Library drive sehat.",
         sumber=M + "pc_hub_tinggi.mp4", crop="1080:1960:0:0", geser=True,
         suara="Setiap mulai kerja, colok dulu hardisk library sampai muncul sebagai drive E. "
               "Lalu buka DJ Crate dari Desktop. Halaman pertamanya adalah Library Hub, semacam ruang kontrol. "
               "Lihat kartu Phone sync harus Up to date, Incoming kosong, dan Library drive sehat. "
               "Kalau ada yang merah, ikuti saran di barisnya, atau tekan Start di kartu layanan."),
    dict(bagian="Tambah lagu dari PC", judul="Taruh file di _MASUK",
         isi="Unduhan browser → _MASUK\\browser.\nFile dari mana saja → _MASUK\\manual\n(Library Hub › Open drop folder).\n\n"
             "±30 detik kemudian file pindah sendiri ke FILE LAGU\\_BARU.",
         sumber=M + "pc_masuk_explorer.mp4", crop="1400:640:0:0", mulai=0, akhir=30,
         suara="Mau menambah lagu dari PC? Gampang. Unduhan dari browser simpan ke folder underscore MASUK, browser. "
               "File dari mana saja, salin ke underscore MASUK, manual. Tombol Open drop folder di Library Hub langsung membukanya. "
               "Sekitar tiga puluh detik kemudian, file pindah sendiri ke FILE LAGU, underscore BARU."),
    dict(bagian="Tambah lagu dari PC", judul="Otomatis tercatat dan masuk HP",
         isi="Library Hub: jumlah lagu bertambah.\nBeberapa detik kemudian lagu ikut tersalin ke HP.",
         sumber=M + "pc_hub_tinggi.mp4", crop="1080:720:0:0",
         suara="Lagu itu langsung tercatat di Library Hub, dan beberapa detik kemudian ikut tersalin ke HP lewat Syncthing. "
               "Kamu tidak perlu memindah apa pun dengan tangan."),
    dict(bagian="Tambah lagu dari HP", judul="Local Library dan Scan",
         isi="Library › ikon folder = Local Library.\nTekan Scan: semua lagu di Music/DJLIB terbaca.\n\n"
             "Lagu yang kamu unduh di browser HP muncul sebagai baris merah \"new song in Downloads\": ketuk untuk menambahkannya.",
         sumber=M + "hp_scan.mp4",
         suara="Sekarang dari HP. Di tab Library, ketuk ikon folder untuk membuka Local Library. Tekan Scan, dan semua lagu dari PC terbaca. "
               "Kalau kamu mengunduh lagu lewat browser HP, akan muncul baris merah new song in Downloads. "
               "Ketuk saja, lagunya masuk library dan sekitar lima belas detik kemudian sudah ada di PC."),
    dict(bagian="Tambah lagu dari HP", judul="Share ke djlibandro",
         isi="Dari app SoundCloud, browser, atau pengelola file:\nShare › Save to djlibandro.\n\n"
             "Link SoundCloud dicatat dan dicocokkan ke lagu di PC.\nFile audio langsung masuk FILE LAGU/_BARU.",
         suara="Cara lain dari HP adalah tombol Share. Dari aplikasi SoundCloud atau pengelola file, tekan Share, lalu pilih Save to djlibandro. "
               "Link SoundCloud akan dicatat dan dicocokkan dengan lagu di PC, sedangkan file audio langsung masuk ke library."),
    dict(bagian="Soulseek dari HP", judul="Cari, PC yang mengunduh",
         isi="Local Library › Find songs on Soulseek.\nKetik judul → tunggu ±15–30 detik → Download.\n\n"
             "PC mengunduh, lagu masuk FILE LAGU\\_BARU, lalu tersalin ke HP.",
         sumber=M + "hp_soulseek.mp4", mulai=0, akhir=9,
         suara="Mau cari lagu di Soulseek? Dari Local Library, ketuk Find songs on Soulseek. Ketik judulnya, tunggu lima belas sampai tiga puluh detik, lalu tekan Download. "
               "Yang mengunduh sebenarnya PC kamu, jadi HP tetap ringan. Hasilnya masuk ke library, lalu ikut tersalin ke HP."),
    dict(bagian="Main", judul="VirtualDJ + DDJ-FLX4",
         isi="1. Library Hub › Export crates for VirtualDJ (crate dari HP masuk _CRATES).\n"
             "2. Buka VirtualDJ seperti biasa.\n3. Lagu baru ada di FILE LAGU\\_BARU.\n\n"
             "Database VirtualDJ tidak pernah diubah oleh alat ini.",
         suara="Waktunya main. Kalau kamu membuat crate di HP, tekan Export crates for VirtualDJ di Library Hub. "
               "Lalu buka VirtualDJ dengan DDJ FLX4 seperti biasa. Lagu baru ada di folder FILE LAGU, underscore BARU, dan crate ada di underscore CRATES."),
    dict(bagian="Main", judul="djay Pro: cue otomatis",
         alur=["djay Pro\nMagic Cue Points\n+ Save", "Playlist club\nAdd to USB Library", "USB J:\nOneLibrary", "Hub djay-cues\ncue ke VirtualDJ"],
         isi="Cue djay ikut ke CDJ yang membaca OneLibrary.\nBawa ke VirtualDJ: python -m libcore_py.cli --root \"E:\\MAIN\\LIBRARY DJ\" djay-cues --usb \"J:\\\" (cek dulu), lalu tambah --apply.",
         suara="Pakai djay Pro? Buka lagunya, cek Magic Cue Points, lalu simpan. Masukkan lagu ke satu playlist club, klik kanan, Add to USB Library, pilih USB. "
               "Cue dari djay ikut ke CDJ yang membaca OneLibrary. Mau cue itu juga ada di VirtualDJ? Jalankan perintah djay cues dari Hub. "
               "Tanpa apply, ia hanya mengecek. Tambah apply untuk menulisnya ke tag lagu."),
    dict(bagian="Ke club", judul="USB untuk CDJ",
         isi="Flashdisk J: (label DJ) sudah FAT32: terbaca CDJ-3000, NXS2, dan yang lebih lama.\n\n"
             "1. Library Hub › Club ready (CDJ) › pilih jenis CDJ › Check for club.\n"
             "2. Ekspor lewat VirtualDJ (Export › CDJ), djay (Add to USB Library), atau rekordbox.\n"
             "3. Bawa dua USB berisi sama.",
         suara="Untuk club, flashdisk J sudah diformat FAT32, jadi terbaca di CDJ tiga ribu, NXS2, maupun yang lebih lama. "
               "Sebelum ekspor, buka kartu Club ready di Library Hub, pilih jenis CDJ, lalu Check for club. Lagu yang tidak akan main di CDJ akan ditandai. "
               "Setelah itu ekspor lewat VirtualDJ, djay, atau rekordbox. Dan selalu bawa dua USB yang isinya sama."),
    dict(bagian="Selesai main", judul="Tutup dengan aman",
         isi="Tutup VirtualDJ / djay → tunggu Library Hub \"Up to date\" → Eject aman HDD sebelum dicabut.\n\n"
             "Mau hapus lagu? Jangan hapus file: pindahkan ke _KARANTINA\\dihapus.",
         suara="Selesai main, tutup VirtualDJ atau djay, tunggu sampai Library Hub bilang Up to date, lalu eject hardisk dengan aman sebelum dicabut. "
               "Kalau mau membuang lagu, jangan dihapus. Pindahkan ke folder underscore KARANTINA, dihapus, supaya masih bisa dipulihkan."),
    dict(bagian="Seminggu sekali", judul="Run weekly check",
         isi="Library Hub › Run weekly check: audit lagu, backup + cek SHA-256, backup database VirtualDJ & djay, ringkasan.\n"
             "Hasil 18-12-2026: SEMUA OK (backup 552/552 cocok).\n"
             "Ada yang gagal? Kirim laporannya ke Claude.",
         suara="Seminggu sekali, tekan Run weekly check di Library Hub. Ia memeriksa semua lagu, membuat backup ke drive C, dan meringkas kondisi sistem. "
               "Cukup tunggu lima sampai lima belas menit. Kalau semua baris OK, berarti aman. Kalau ada yang gagal, jangan perbaiki sendiri, kirim laporannya ke Claude."),
    dict(bagian="Aturan emas", judul="Tiga hal yang selalu diingat",
         isi="1. Lagu tidak pernah dihapus, hanya dipindah ke _KARANTINA.\n2. Selalu Eject aman HDD.\n3. Library Hub merah? Ikuti sarannya atau tanya Claude.\n\n"
             "Panduan tertulis: 00_PUSAT_PANDUAN\\PANDUAN-HARIAN.md",
         suara="Terakhir, tiga aturan emas. Lagu tidak pernah dihapus, hanya dipindah ke karantina. Selalu eject hardisk dengan aman. "
               "Dan kalau Library Hub menunjukkan warna merah, ikuti sarannya atau tanya Claude. Selamat nge-DJ!"),
]
