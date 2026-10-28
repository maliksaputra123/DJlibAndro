# FIX 1 — Perbaikan djlibandro (7 keluhan Malik)

Kamu agent Antigravity untuk project `D:\08_VIBECODE_PROJECT\djlibandro`. Malik sudah mencoba APK M6 di Samsung J7 Prime dan menemukan 7 masalah di bawah ini. Kerjakan semuanya dalam satu sesi, **tapi sesuai urutan di Bagian 3**.

---

## 0. Aturan wajib (tidak boleh dilewati)

1. Baca `ACUAN.md` dulu, lalu baca 5 skill di `.agent/skills/` (caveman, ponytail, ui-ux-pro-max, no-ai-slop, superpowers) dan pakai yang relevan.
2. Aturan Zero-Assumption dan Workflow 5-Tahap di ACUAN Bagian 3.1 tetap berlaku. Kalau ada hal yang belum jelas, berhenti dan tanya Malik **dengan bahasa non-teknis**, disertai 2–3 pilihan jawaban.
3. **Dilarang menebak penyebab bug.** Untuk masalah 2 dan 7, buktikan penyebabnya dari log atau pesan error asli dulu, baru perbaiki. Kalau kamu tidak bisa mengakses HP Malik, minta Malik dengan kata-kata sederhana untuk menyambungkan HP ke laptop dan mengaktifkan mode debug (jelaskan langkahnya satu per satu), atau minta screenshot pesan error. Jangan lanjut dengan dugaan.
4. **Tes yang lulus di komputer tidak cukup.** Sesi-sesi sebelumnya hanya memakai tes di komputer (JVM/Robolectric) dan tidak pernah membuktikan hal-hal ini di HP. Setiap perbaikan di bawah harus punya langkah uji manual di HP yang bisa dilakukan Malik (Bagian 6).
5. Jangan menambah fitur di luar daftar ini. Jangan merapikan atau mengubah hal lain.
6. Kode tetap bersih, struktur folder sesuai PRD Bagian 6, tidak ada folder `utils/` atau `common/`.

---

## 1. Konteks yang perlu kamu tahu

- Aplikasi yang diuji Malik adalah **build release** (R8 aktif). Bug yang hanya muncul di release harus ikut direproduksi di release.
- Database Room saat ini `version = 1`, `exportSchema = false`, **tanpa migrasi**. Malik sudah punya data nyata (sekitar 623 track dari satu sumber, plus status Queue/Library/crate). **Data itu tidak boleh hilang.** Setiap perubahan skema wajib memakai `Migration` Room yang benar. Dilarang `fallbackToDestructiveMigration`.
- Hasil audit sebelumnya menemukan beberapa hal lain yang salah (Bagian 5). Itu **bukan** bagian FIX 1, kecuali koreksi dokumen.

---

## 2. Tujuh keluhan

### Keluhan 1 — Link profil pribadi `soundcloud.com/you/likes` error "SoundCloud API error: HTTP 404"

**Kata Malik:** link `https://soundcloud.com/nyom-117054837/likes` berhasil di-scan, tapi `https://soundcloud.com/you/likes` (profil Malik sendiri) memunculkan HTTP 404.

**Yang diketahui:** `/you/...` adalah alamat khusus SoundCloud yang hanya berarti "akun saya" untuk orang yang sedang login di browser. Aplikasi tidak login, jadi SoundCloud tidak bisa mengenali "you" dan membalas 404. Ini bukan kesalahan Malik mengirim link, tapi aplikasi tidak menjelaskannya.

**Yang harus dilakukan:**
- Di dialog Add Source, kalau link mengandung segmen `/you` (misal `soundcloud.com/you/likes`), jangan kirim ke SoundCloud. Tampilkan pesan jelas dalam bahasa Inggris, misalnya: `"/you" only works when you're logged in on soundcloud.com. Open your profile in a browser, copy the address (like soundcloud.com/yourname) and paste it here.`
- Tambahkan teks bantu kecil di bawah kolom link: contoh bentuk alamat yang benar.
- Terima juga link dari ponsel (`m.soundcloud.com`) dan buang parameter pelacak setelah `?` sebelum dikirim.
- Ganti semua pesan mentah seperti `SoundCloud API error: HTTP 404` dengan kalimat biasa yang menyebut langkah berikutnya (tidak ketemu → "Couldn't find that profile. Check the link."; diblokir/gangguan → "SoundCloud isn't responding. Try again in a moment."). Detail teknis cukup masuk log.
- Kalau setelah memakai alamat profil yang benar masih 404, kemungkinan likes profil itu diatur privat. Beri pesan khusus untuk kasus itu hanya jika bisa dibedakan dari respons SoundCloud. Kalau tidak bisa dibedakan, jangan menebak.

**Selesai kalau:** menempel `soundcloud.com/you/likes` memunculkan penjelasan di atas (bukan HTTP 404); menempel alamat profil Malik yang benar (`soundcloud.com/<namanya>`) berhasil menambahkan sumber dan men-scan.

---

### Keluhan 2 — Semua lagu gagal diputar: "Could not stream audio: jav…"

**Kata Malik:** coba beberapa lagu, semuanya sama.

**Yang diketahui:**
- Teks `Could not stream audio: ...` hanya dibuat di blok `catch` dalam `AudioPreviewPlayer.playPreview`. Artinya ada exception yang dilempar **langsung** saat menyiapkan atau memulai pemutaran. Pesannya terpotong di layar sehingga tidak terbaca penuh ("jav…" kemungkinan `java.…`).
- Kode `getStreamUrl()` di `SoundCloudClient` menelan semua error dan mengembalikan `null`; pemanggil lalu memakai URL transcoding mentah (yang isinya JSON, bukan audio). Ini menyembunyikan masalah.
- Logika mencari URL stream diduplikasi di `InboxViewModel`, `QueueViewModel`, `LibraryViewModel`, dan `AnalysisQueueManager`.

**Langkah wajib (urut):**
1. Reproduksi di **build release** di J7 Prime. Catat exception lengkap (jenis dan stack trace) dan kode HTTP tiap langkah pencarian URL stream. Bandingkan dengan build debug.
2. Tentukan penyebab dari bukti. Dugaan yang perlu dicek, **bukan** untuk ditebak: (a) exception dari `setMediaItem/prepare/play` atau `PlaybackService.start`, (b) minify R8 merusak bagian Media3 (ada `-dontwarn androidx.media3.**` tapi tidak ada aturan keep), (c) permintaan ke URL transcoding tidak menyertakan `track_authorization` dari data track, (d) track hanya punya format HLS sementara modul `media3-exoplayer-hls` tidak ada di dependency.
3. Perbaiki akar masalahnya, bukan gejalanya.
4. Satukan pencarian URL stream jadi **satu fungsi kecil** di `data/soundcloud/` yang dipakai semua pemanggil di atas. Hasilnya berupa tipe yang jelas: berhasil (URL + jenis), hanya preview, tidak bisa di-stream, atau gagal jaringan (dengan alasan). Dilarang meneruskan URL transcoding mentah ke pemutar atau pengunduh.
5. Pesan error di mini player: satu baris, bahasa biasa (contoh: `Can't play this track right now`). Detail lengkap masuk log. Pastikan teks error terbaca jelas di atas latar gelap (kontras cukup).

**Selesai kalau:** minimal 5 lagu berbeda dari Library dan 2 dari Inbox diputar di J7 Prime pada build release; tombol play, pause, next berfungsi; lagu terus berbunyi saat layar dimatikan. Cantumkan di laporan: penyebab sebenarnya + bukti.

---

### Keluhan 3 — Urutan track harus berdasarkan waktu di-like (terbaru di atas)

**Kata Malik:** like terbaru paling atas, paling lama paling bawah.

**Yang diketahui:** database tidak menyimpan waktu like. Inbox diurutkan dengan `state_changed_at` (waktu aplikasi menyimpan track). Scan membaca daftar dari terbaru ke terlama, jadi track terbaru malah tersimpan lebih dulu dan tampil di bawah. `SoundCloudCollectionItemDto` belum membaca field tanggal dari respons SoundCloud.

**Yang harus dilakukan:**
- Baca field waktu pada item likes dari respons SoundCloud (cek nama field aslinya dari respons nyata, jangan tebak; kalau tidak ada, tanya Malik). Simpan sebagai `liked_at` (epoch ms) di tabel `tracks`.
- Migrasi Room `1 → 2` (wajib tidak menghapus data) menambahkan kolom `liked_at` (boleh null). Tabel `tracks` ikut mendapat kolom `analysis_note` untuk keluhan 7 (lihat di sana), jadi cukup **satu** migrasi untuk keduanya.
- Inbox diurutkan: `liked_at` terbaru ke terlama; track tanpa `liked_at` di paling bawah, dengan urutan cadangan yang stabil.
- Track lama (sekitar 623) belum punya `liked_at`. Lakukan **pengisian ulang satu kali** otomatis setelah update: telusuri halaman sumber likes dan hanya `UPDATE liked_at` untuk track yang sudah ada (tidak menambah atau menghapus track). Tandai selesai di tabel `settings`. Kalau gagal karena jaringan, ulangi pada scan berikutnya. Tampilkan kemajuannya dengan baris progres tipis yang sudah ada.
- Kalau satu track muncul di lebih dari satu sumber, pakai waktu like paling baru.
- Untuk sumber playlist (tidak punya waktu like) pakai urutan di dalam playlist; jangan mengarang tanggal.
- Berlaku untuk **Inbox**. Queue dan Library tetap seperti sekarang (Malik tidak memintanya). Konsekuensi yang harus dilaporkan ke Malik dengan bahasa sederhana: track yang dikembalikan dari Queue ke Inbox lewat `Not done` sekarang kembali ke posisi aslinya sesuai waktu like, bukan ke paling atas.

**Selesai kalau:** di Inbox, like terbaru di SoundCloud Malik ada di paling atas dan yang terlama di paling bawah; menambah like baru lalu scan membuat track itu muncul paling atas; data lama (Queue, Library, crate, BPM/key) tetap utuh setelah update.

---

### Keluhan 4 — Tombol "kembali ke paling atas" (Back to top)

**Yang harus dilakukan:**
- Di Inbox, Queue, dan Library: tombol kecil berbentuk pil dengan ikon panah ke atas, muncul setelah daftar digulir cukup jauh (kira-kira lebih dari 1–2 layar), hilang saat sudah di atas.
- Posisi: di atas tab bar dan mini player, tidak menutupi tombol baris. Gaya mengikuti desain (tanpa bayangan, tanpa gradien, satu keluarga ikon yang sama).
- Daftar bisa ribuan baris. Kalau posisi jauh, lompat langsung ke atas (`scrollToItem(0)`), jangan animasi panjang yang patah-patah di J7 Prime. Animasi halus hanya kalau posisi dekat.

**Selesai kalau:** setelah menggulir jauh di ketiga daftar, satu ketukan membawa kembali ke baris pertama dengan cepat, dan tombol hilang sendiri.

---

### Keluhan 5 — Halaman pemutar penuh seperti Apple Music (Now Playing)

Ini menggantikan keputusan lama "mini player tidak membuka layar penuh" (PRD 7.4). Perbarui PRD dan ACUAN.

**Perilaku:**
- Mengetuk bagian mini player (selain tombol play/pause dan next) membuka halaman Now Playing yang naik dari bawah. Bisa ditutup dengan geser ke bawah, ikon panah turun di atas, atau tombol Back sistem.
- Isi halaman, dari atas ke bawah: ikon tutup, **artwork besar** (kotak, radius 18dp), judul, nama artis, bar progres yang bisa digeser (waktu berjalan di kiri, sisa waktu di kanan), tombol previous, play/pause (besar), next. Tampilkan juga status buffering dan pesan error yang sama dengan mini player.
- Berlaku untuk lagu dari Library maupun preview dari Inbox/Queue. Mini player tetap berfungsi seperti sekarang.
- Artwork di halaman ini harus tajam. Database menyimpan URL ukuran kecil (`-large`, 100×100). Buat fungsi kecil di `ArtworkUtils.kt` yang mengubahnya ke ukuran besar (`-t500x500`) saat ditampilkan; **jangan** ubah data di database.
- Gaya: dasar hitam polos atau permukaan gelap rata, tanpa gradien, tanpa blur, tanpa bayangan (aturan no-AI-slop dan PRD 12). Target sentuh minimal 48dp.

**Tidak termasuk (jangan dikerjakan, Malik tidak memintanya):** lirik, daftar antrean, shuffle, repeat, volume, AirPlay/cast, tampilan BPM/key.

**Selesai kalau:** mengetuk mini player membuka halaman penuh; bar progres bisa digeser dan lagu loncat ke posisi itu; previous/play/next jalan; geser ke bawah atau tombol Back menutupnya; tidak patah-patah di J7 Prime.

---

### Keluhan 6 — Masalah tampilan (dua screenshot dialog)

**Masalah yang terlihat:** dialog "New Crate" dan dialog "Add SoundCloud Source" berbentuk **oval/lingkaran raksasa**, sehingga judul terpotong ("Vew Crate", "a SoundCloud Source").

**Penyebab yang diketahui:** `Shape.kt` mengisi `extraLarge = RadiusPill` (980dp), dan `AlertDialog` Material 3 memakai `extraLarge` sebagai bentuk bawaan.

**Yang harus dilakukan:**
- Semua `AlertDialog` (Create/Rename/Delete/Manage Crate, Add to Crate, Edit BPM & Key, Add Source) memakai sudut 18dp (`RadiusMd`) dan lebar wajar. Pilih cara yang paling kecil dampaknya. Jangan ubah bentuk pil yang memang dipakai di tombol dan chip.
- Di layar Sources, sekalian karena terlihat di screenshot yang sama: teks "· Scan: 17 Okt, 02:32" patah ke dua baris dengan titik di awal baris, dan bulan tampil bahasa Indonesia padahal UI harus Inggris saja. Tampilkan tanggal dengan locale Inggris (contoh `17 Oct, 02:32`) dan susun baris info agar tidak patah aneh.
- Periksa kontras teks di atas chip bertint merah (`Likes`, `Wi-Fi`, `All`) saat **tidak** tertutup dialog; di screenshot terlihat pudar. Kalau kontras di bawah standar terbaca, perbaiki.
- Cek semua dialog lain di HP; pastikan tidak ada yang terpotong.

**Selesai kalau:** semua dialog persegi dengan sudut halus, judul terbaca penuh, tidak ada teks terpotong; tanggal berbahasa Inggris.

---

### Keluhan 7 — BPM/key di Library hasilnya "Unavailable"

**Yang diketahui dari kode:** hampir semua kegagalan analisis berakhir diam-diam sebagai `unavailable` (`catch (_: Exception)`), jadi bug apa pun terlihat sama. Beberapa jalur menuju `unavailable`: URL stream tidak didapat (sama dengan keluhan 2, dan fallback ke URL transcoding mentah menghasilkan file JSON yang gagal di-decode), track berformat HLS saja (file yang diunduh adalah daftar teks, bukan audio), dan error saat decode.

**Yang harus dilakukan:**
1. Kerjakan **setelah keluhan 2 selesai**, karena memakai fungsi pencari URL stream yang sama. Jangan mulai dari menebak.
2. Hentikan penelanan error. Setiap hasil `unavailable` harus punya **alasan** yang disimpan di kolom baru `analysis_note` (ditambahkan pada migrasi 1 → 2) dan di log. Alasan ditampilkan singkat di baris Library dalam bahasa biasa, misalnya: `Preview only`, `Streaming format not supported yet`, `Couldn't download audio`, `Couldn't read audio`.
3. Pisahkan kegagalan sementara (jaringan, bisa dicoba lagi → kembali `pending`) dari kegagalan permanen (preview saja, format tidak didukung).
4. Untuk track yang hanya punya HLS: **jangan** mengunduh daftar teks lalu men-decode-nya. Pilih salah satu dan jelaskan ke Malik dengan bahasa sederhana, lalu minta persetujuan: (a) tandai jelas "format belum didukung" untuk sekarang, atau (b) implementasikan pengambilan potongan HLS yang benar. Hitung dulu berapa persen lagu Malik yang terkena (dari log), supaya Malik bisa memutuskan.
5. Migrasi 1 → 2 juga mengembalikan semua track `unavailable` (tanpa BPM/key manual) menjadi `pending`, supaya dicoba ulang dengan perbaikan ini. Edit manual BPM/key tidak boleh tertimpa (aturan lama tetap).
6. Jangan mengubah algoritma analisis atau panjang potongan audio di FIX 1 (lihat Bagian 5).

**Selesai kalau:** minimal 5 lagu Library nyata di J7 Prime mendapat BPM dan key (bukan `Unavailable`), atau yang gagal menampilkan alasan jelas; laporkan berapa yang sukses dan berapa yang gagal beserta alasannya.

---

## 3. Urutan pengerjaan

1. Migrasi Room 1 → 2 (kolom `liked_at`, `analysis_note`, reset `unavailable` → `pending`) beserta tes migrasi dengan data contoh.
2. Keluhan 2 (diagnosa + perbaikan stream) → lalu Keluhan 7.
3. Keluhan 3 (waktu like + pengisian ulang).
4. Keluhan 1.
5. Keluhan 6, lalu 4, lalu 5.
6. Build release, uji di HP, update dokumen.

---

## 4. Versi dan penginstalan

- Naikkan `versionCode` menjadi 2 dan `versionName` menjadi `1.0.1` supaya APK baru terpasang di atas yang lama **tanpa menghapus data**.
- Pakai keystore yang sama (`app/release.jks`). Jangan membuat keystore baru, karena itu memaksa Malik menghapus aplikasi dan kehilangan data.
- Hasilnya `app/build/outputs/apk/release/app-release.apk`.

---

## 5. Dicatat di ACUAN, jangan dikerjakan sekarang (akan jadi FIX 2)

Audit menemukan hal-hal berikut. **Jangan diperbaiki di FIX 1**, cukup dimasukkan ke ACUAN Bagian 8 "Belum dikerjakan" dan Bagian 10 "Masalah diketahui":

1. Essentia **tidak ada** di aplikasi: tidak ada pustaka native di APK, dan `jni_bridge.cpp` hanya kerangka yang mengembalikan nilai palsu (126 BPM, A minor). Yang berjalan adalah algoritma buatan sendiri di Kotlin.
2. Benchmark M5 tidak valid: tes memakai suara sintetis yang dibuat dari jawabannya sendiri, bukan lagu asli, dan laporan menulis "diuji di J7 Prime" padahal di komputer.
3. Analisis memakai 60 detik **pertama** lagu, bukan potongan tengah seperti PRD; ada nilai cadangan karangan (120 BPM, key `8A`).
4. Paging 3 tidak dipakai (Inbox memuat semua track dan link sekaligus); font Inter tidak ada; klaim "prioritas validasi link yang terlihat di layar" tidak ada di kode.
5. Link `soundcloud.com` dikelompokkan sebagai "social" dan tidak divalidasi; status "Alive" tidak memeriksa isi halaman; tombol panah download belum terbukti bisa dibuka di browser; scan pertama tidak bisa dilanjutkan jika terputus; filter "Has link" ikut menghitung link mati.
6. Tidak ada pengujian nyata di HP sebelum FIX 1; `release.jks` dan passwordnya ada di `app/build.gradle.kts`; root folder berantakan; `ACUAN.md` terlalu panjang.

**Koreksi dokumen (wajib di FIX 1):** perbaiki pernyataan yang salah di `ACUAN.md` dan `docs/benchmark/BENCHMARK_REPORT.md` (poin 1, 2, dan klaim Paging/Inter di atas). Dokumen harus mencerminkan keadaan sebenarnya, bukan "100% selesai".

---

## 6. Laporan akhir

Berikan laporan singkat ke Malik dalam bahasa non-teknis, lalu perbarui `ACUAN.md` (log sesi, peta kode, keputusan, masalah diketahui, hasil uji). Laporan berisi:

1. Untuk tiap keluhan: apa penyebabnya (dengan bukti untuk keluhan 2 dan 7), apa yang diubah, dan hasil uji di HP.
2. Jumlah lagu yang berhasil/gagal diputar dan dianalisis, beserta alasannya.
3. **Panduan uji untuk Malik, langkah demi langkah, tanpa istilah teknis:**
   - Pasang APK baru di atas yang lama dan cek data masih ada (jumlah track, crate).
   - Tempel `soundcloud.com/you/likes` lalu alamat profil yang benar.
   - Putar 5 lagu, kunci layar, dan cek tetap berbunyi.
   - Cek urutan Inbox terhadap likes di SoundCloud.
   - Gulir jauh lalu tekan tombol ke atas di tiga tab.
   - Ketuk mini player, geser progres, tutup halaman.
   - Buka semua dialog dan cek tampilannya.
   - Lihat BPM/key di Library (atau alasan "Unavailable").
4. Keputusan yang butuh jawaban Malik (misalnya soal format HLS), dengan 2–3 pilihan dalam bahasa sederhana.
5. Hal yang tidak berhasil dikerjakan atau belum bisa dipastikan. Jujur, jangan menulis "100% selesai" kalau belum diuji di HP.
