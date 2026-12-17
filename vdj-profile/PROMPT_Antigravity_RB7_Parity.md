# PROMPT ANTIGRAVITY — "RB7 Parity": buat VirtualDJ sesemirip mungkin dengan Rekordbox 7 (FLX4)

> Lanjutan dari proyek yang sudah jalan di `d:\rekord to vdj` (repo GitHub private `vdj-rekordbox7-flx4`). Baca `docs/STATUS.md`, `docs/CHANGES.md`, dan `README.md` dulu sebelum apa pun. Bahasa kerja: Indonesia.

---

## 0. MODE OTONOM (menimpa semua aturan "berhenti dan tunggu saya" di bawah, kecuali daftar pengecualian)

Saya tidak mau repot. **Kerjakan semuanya sendiri, dari Fase G sampai Fase L, tanpa berhenti di antara fase.** Aturan mode ini:

1. **Kumpulkan bahan sendiri.** Referensi visual Rekordbox 7 diambil dari gambar di manual resmi dan halaman rekordbox.com lewat browser (simpan di `reference/rekordbox_ui/`, catat URL sumbernya). Screenshot tampilan VirtualDJ saat ini kamu ambil sendiri lewat PowerShell: buka VirtualDJ, ambil gambar, lalu **tutup dengan benar (graceful, bukan kill proses)**. Jangan membuka VirtualDJ saat sedang mengedit file konfigurasinya.
2. **Putuskan sendiri hal yang ambigu** dengan pilihan paling dekat dengan default Rekordbox 7 menurut dokumentasi (termasuk `hotcueMode`, `pitchRange`, notasi key, kolom library, dan efek Slot 4 dan Slot 8 Pad FX 1 menurut manual FLX4 untuk Rekordbox). Catat tiap keputusan beserta alasan dan sumbernya di `docs/DECISIONS.md`, jangan bertanya.
3. **Anggap `RB7_PLAN.md` sudah saya setujui** untuk semua butir berisiko rendah (pad XML, `settings.xml`, mapper keyboard, skin, dokumentasi). Untuk butir yang butuh **salinan mapper FLX4**, jangan memblokir: catat di `docs/TODO_SAYA.md` beserta langkah UI yang persis, lalu lanjut ke butir lain.
4. **Skin:** lakukan sendiri putaran iterasinya (spesifikasi, terapkan, screenshot sendiri, bandingkan dengan referensi, perbaiki), maksimal 3 putaran per area. Jika screenshot otomatis tidak memungkinkan (mis. butuh lagu termuat), tulis batasannya di `RB7_SKIN_GAPS.md` dan lanjutkan dengan yang bisa diverifikasi lewat file.
5. **Pengaman wajib (karena saya tidak mengawasi):** backup baru sebelum mulai, **commit dan push per fase** dengan `Check-Secrets` bersih, pembaruan `docs/STATUS.md` di akhir tiap fase, dan skrip rollback tetap berfungsi. Jangan pernah membuat mapper FLX4 dari nol, jangan menyentuh `database.xml`, jangan simpan rahasia, repo tetap private.
6. **Hemat kuota:** tidak membuat subagen, tidak membaca file besar utuh, tidak mencetak ulang isi file. Jika kuota hampir habis atau sesi terputus, pastikan `STATUS.md` memuat posisi terakhir dan butir yang tersisa.
7. **Satu-satunya hal yang menunggu saya:** sebelum mulai, saya cukup menutup VirtualDJ sekali. Di **akhir semua fase**, buat **satu checklist tes fisik gabungan** di `docs/TEST_CHECKLIST.md` (maksimal 15 langkah, urut, dengan hasil yang diharapkan) untuk saya jalankan di FLX4, beserta cara memperbaiki dan rollback per butir. Hal yang hanya bisa saya lakukan (menekan tombol fisik FLX4, langkah UI) dikumpulkan di sana dan di `TODO_SAYA.md`, bukan ditanyakan satu per satu.

---

## 1. TUJUAN

Saya ingin VirtualDJ di laptop ini **berperilaku sesemirip mungkin dengan Rekordbox 7** saat dipakai dengan Pioneer DDJ-FLX4: cara tombol bekerja, cara FX bekerja, perilaku cue/loop/sync/jog, **tampilan layar (skin) yang semirip mungkin dengan Rekordbox 7**, tata letak mixer, shortcut keyboard, dan pengaturan bawaan, supaya saya tidak perlu belajar ulang.

Kerjanya dua tahap: **(1) riset mendalam berbasis sumber resmi**, lalu **(2) menerapkan ke VirtualDJ** dengan bukti dan tes. Jangan menerapkan sebelum risetnya selesai dan rencananya saya setujui.

## 2. YANG SUDAH ADA (jangan dibongkar tanpa alasan)

- VirtualDJ v2026 build 9644 (Pro Infinity), controller DDJ-FLX4, Windows, FLX4 tersambung ke laptop ini.
- Sudah dibuat dan **sudah saya tes berhasil**: halaman pad **Stems S** (tombol `BEAT JUMP`, layout Serato) dan **Stems R** (`SHIFT + BEAT JUMP`, layout Rekordbox-saya dari `reference/rekordbox/stem_ultimate.csv`) lewat `padsPagesChanged` dan folder `Pads\`. **Keduanya harus dipertahankan.** Fungsi Beat Jump dan Beat Loop asli di dua posisi itu memang sudah saya relakan tergantikan.
- Sudah ada: mapper keyboard `Keyboard - RB-Style`, halaman `RB Pad FX 1`, `RB Loops`, `RB Key Shift`, `keycue`, skin custom `RB7 Performance`, script Export/Import/Rollback/Set-FLX4PageIndex/Check-Secrets.
- Keputusan lama yang sekarang boleh diputuskan lewat riset (turunkan dari perilaku default Rekordbox 7, jangan tanya saya kecuali ambigu): `hotcueMode`, `pitchRange`, notasi key, kolom library.

### Bahan visual dari saya (untuk tampilan)
- Referensi tampilan Rekordbox 7 dikumpulkan **oleh kamu sendiri** dari manual dan halaman resmi (lihat Mode Otonom) ke folder `reference/rekordbox_ui/`: mode Performance, library/browse, panel FX, panel pad, jendela setting. Jika folder itu sudah berisi screenshot dari saya, pakai juga. Jangan menebak tampilan dari ingatan.
- Screenshot tampilan VirtualDJ saat ini kamu ambil sendiri ke `reference/vdj_now/` untuk perbandingan sebelum dan sesudah.
- Gambar dari manual resmi Rekordbox boleh dipakai **sebagai bahan perbandingan saja**; jangan menyalin gambar, ikon, logo, atau font milik Rekordbox ke skin.

## 3. PELAJARAN YANG WAJIB DIPATUHI (dari kegagalan sebelumnya)

1. **Jangan membuat mapper controller dari nol.** Mapper `PIFLX4 - RB-Style` yang dibuat dari nol membuat FLX4 mati total (daftar kontrol kosong, MIDI masuk tapi tidak ada aksi). Mapping bawaan FLX4 terenkripsi di dalam VirtualDJ sehingga **tidak bisa disalin dari file**.
2. Kalau sebuah perilaku tombol hanya bisa diubah lewat mapper, pakai prosedur ini: **saya** membuat salinan lengkap mapping bawaan lewat UI VirtualDJ (Settings → Controllers → edit satu tombol sembarang sehingga VirtualDJ menyimpan salinan penuh di `Mappers\`), lalu kamu mengedit **hanya baris yang perlu** pada file salinan itu. Beri saya langkah UI yang persis. Sebelum itu, **cari cara yang tidak memerlukan mapper**: pad XML, `padsPagesChanged`, setting di `settings.xml`, skin, atau mapper keyboard. Jelaskan trade-off salinan mapper (kehilangan perbaikan mapping bawaan saat VirtualDJ update) dan minta persetujuan saya per kasus.
3. Setiap perubahan harus bisa di-rollback, dan **tiap fase diakhiri dengan tes fisik oleh saya** sebelum fase berikutnya, jangan menumpuk banyak perubahan tanpa tes.
4. Aturan keselamatan lama tetap berlaku: tutup VirtualDJ sebelum menyentuh file, backup baru dulu, jangan sentuh `database.xml`, jangan simpan kredensial/email/token, jalankan `Check-Secrets.ps1` sebelum commit, repo tetap private.

## 4. ATURAN RISET (kualitas dan batas)

- **Sumber utama (resmi):** manual Rekordbox 7 dan FAQ dari AlphaTheta/Pioneer DJ, manual pengguna **DDJ-FLX4 untuk mode rekordbox**, daftar **keyboard shortcut Rekordbox 7** resmi, dan halaman resmi lain di rekordbox.com. Untuk sisi VirtualDJ: wiki dan manual di virtualdj.com, daftar VDJscript, serta teks dokumentasi di dalam instalasi VirtualDJ (seperti yang sudah kamu lakukan dengan `English.xml`).
- **Setiap klaim perilaku harus punya sumber** (URL + judul bagian) yang dicatat. Bagian yang hanya berasal dari forum/video harus diberi label `NON-RESMI`. Jangan mengarang perilaku Rekordbox dari ingatan.
- **Jangan membongkar (decompile/reverse-engineer) aplikasi Rekordbox** dan jangan menyalin ikon, skin, kode, atau aset miliknya. Meniru perilaku yang terdokumentasi secara publik itu boleh. Kalau dokumentasi tidak jelas, **minta saya mencoba langsung** di Rekordbox (di laptop ini sudah terpasang, tinggal saya buka) dan menceritakan hasilnya.
- **Jangan mengarang verb VDJscript.** Verifikasi setiap verb di dokumentasi atau teks internal VirtualDJ, dan tandai yang belum teruji dengan `# UNVERIFIED`.
- Hemat kuota: riset **melebar dulu, mendalam pada yang berdampak besar** (cue/play, jog, sync, loop, FX, pad). Jangan membaca file besar utuh (`settings.xml`, `database.xml`, arsip backup); cari bagian yang perlu saja. Jangan membuat subagen. Jangan mencetak ulang isi file yang baru dibuat.

## 5. CAKUPAN RISET (kerjakan semuanya, urut prioritas)

Untuk tiap butir, catat: **perilaku Rekordbox 7 (+sumber)**, **perilaku VirtualDJ sekarang**, **cara menyamakan**, **status** (`SAMA` / `HAMPIR` / `TIDAK BISA` / `BELUM TERUJI`).

**A. Deck dan transport (prioritas tinggi)**
- Play/Pause, Cue (perilaku CDJ: tahan = preview, lepas = kembali; cue point otomatis; set cue saat pause), Shift+Cue (ke awal lagu), Shift+Play (stutter).
- Jog: mode Vinyl on/off dan cara mengubahnya, sentuh bagian atas vs sisi, `Shift+Jog` (needle search), sensitivitas, perilaku saat pause (cue scratch).
- Slip mode, Quantize (default, dan cara mengubahnya), beat grid snap.
- Tempo: rentang tempo default, siklus rentang (`Shift+Sync`), Master Tempo (key lock), reset tempo, arah slider.
- Sync dan Master: apa yang dilakukan tombol Sync dan Shift+Sync, aturan master deck, perilaku beat sync vs tempo sync.

**B. Cue, loop, dan pad (prioritas tinggi)**
- Hot cue (jumlah, warna, cara set/hapus), Memory cue vs hot cue, Cue/Loop Call dan Delete. **VirtualDJ tidak punya Memory Cue terpisah:** riset alternatif terdekat dan nyatakan jujur batasnya.
- Loop in/out, reloop/exit, auto beat loop, loop 1/2 dan x2, loop roll, slicer (jika ada di FLX4), beat jump (ukuran, arah).
- Daftar **mode pad FLX4 di Rekordbox** (Hot Cue, Beat Loop, Beat Jump, Sampler, Keyboard, Pad FX 1/2, Key Shift, dst.) dan fungsi tiap pad (normal dan shift). Cocokkan dengan halaman pad VirtualDJ yang ada, perbaiki selisihnya. **Pengecualian: Beat Jump dan Shift+Beat Jump tetap Stems S/R.**

**C. FX (prioritas tinggi: saya ingin ini sangat mirip)**
- **Beat FX Rekordbox 7:** daftar lengkap efek, parameter tiap efek (time/beat, level/depth), rentang nilai, dan **cara tiap kontrol FLX4 bekerja**: pilih efek, pilih kanal (CH1/CH2/MASTER), knob Level/Depth, knob/pilihan Beat, tombol On/Off, tap BPM, perilaku saat FX dinyalakan/dimatikan, FX hold/release.
- **Pad FX:** daftar efek per pad, perilaku tekan-tahan vs toggle, parameter bawaan.
- **Smart CFX / Color FX:** jenis efek, perilaku knob (titik tengah netral), pilihan CFX di FLX4, dan **Smart Fader** jika berlaku untuk FLX4.
- Untuk tiap efek: padanan terdekat di VirtualDJ (nama efek, parameter, mapping knob 0-100% ke parameter), selisih bunyi yang jujur, dan cara menyamakan ketukan dan level default. Tampilkan sebagai **tabel efek: Rekordbox -> VirtualDJ**.

**D. Mixer dan audio**
- EQ (jenis, rentang, kill), Trim, kurva channel fader, **kurva crossfader**, headphone cue (PFL, Split Cue, mix), Master/Booth level, limiter/clipping, level meter.
- Auto Gain/level lagu dan perilaku volume saat load.

**E. Browse dan library**
- Rotary selector (putar, tekan, Shift+putar, Shift+tekan), Load ke deck, perilaku saat lagu sedang main (proteksi load), pratinjau.
- Kolom library default Rekordbox 7 dan urutannya, color tag, rating, My Tag (padanan di VirtualDJ), history, playlist, tampilan artwork, tampilan **Key** (notasi default), **BPM**, **Comment**.
- Tampilan grid/cue point edit.

**F. Tampilan dan skin (prioritas tinggi: saya ingin tampilannya benar-benar mirip)**
Targetnya skin VirtualDJ yang **secara visual terasa seperti layar mode Performance Rekordbox 7**, bukan hanya mirip sebagian. Kerjakan elemen demi elemen:
- **Tata letak:** pembagian area (waveform di atas, deck di kiri-kanan, mixer di tengah, library di bawah), proporsi tiap area, posisi dan ukuran elemen, jarak antar elemen.
- **Waveform:** zoom (waveform gulir) dan overview (seluruh lagu), posisi playhead, warna **3-band** (nilai warna rendah/menengah/tinggi disamakan sedekat mungkin dari screenshot), beat grid dan penanda beat/bar, cue marker, loop region, posisi dan gaya waveform dua deck (bertumpuk vs berdampingan sesuai Rekordbox).
- **Panel deck:** posisi dan gaya judul, artis, artwork, **BPM, key, waktu (elapsed/remaining), tempo (%), rentang tempo**, indikator Sync, Master, Quantize, Key Lock, Slip, Vinyl; tampilan jog (cincin posisi, indikator rotasi).
- **Panel pad dan FX:** tampilan 8 pad (warna per mode, label), tampilan Beat FX (nama efek, parameter, kanal, level/depth), indikator mode pad aktif. Stems S dan Stems R tetap, hanya gayanya yang diselaraskan.
- **Mixer:** posisi dan gaya EQ, trim, channel fader, crossfader, level meter (warna dan segmen), tampilan Smart CFX.
- **Library/browse:** gaya tabel (tinggi baris, warna baris selang-seling dan baris terpilih), kolom dan urutan, artwork, pohon folder/playlist di kiri, pencarian, tampilan rating dan color tag.
- **Palet dan tipografi:** ekstrak warna dominan (latar, panel, aksen, teks, status) sebagai nilai hex dari screenshot, pilih font yang **tersedia di Windows atau sudah ikut VirtualDJ** dan paling mendekati gaya Rekordbox; jangan menyalin font milik Rekordbox.
- **Batasan jujur:** kenali apa yang **tidak bisa** ditiru karena keterbatasan mesin skin VirtualDJ (mis. elemen yang tidak ada padanannya) dan catat di `docs/RB7_SKIN_GAPS.md`. Hormati batas performa laptop saya (Intel Iris Xe; log menunjukkan FPS pernah turun di bawah 24); hindari efek berat (blur, bayangan besar, animasi berlebihan) dan ukur apakah FPS bertambah buruk dibanding skin sekarang.
- **Cara kerja skin:** bangun di atas salinan `RB7 Performance` yang ada (jangan edit skin bawaan). Verifikasi struktur dan variabel skin dari isi `SKIN.ZIP`/dokumentasi skin resmi VirtualDJ, bukan dari tebakan. Sediakan **opsi layout** (mis. ukuran waveform atau tampilan library ringkas vs penuh) jika didukung.
- **Alur iterasi (wajib):** (1) tulis `docs/RB7_SKIN_SPEC.md` (spesifikasi elemen demi elemen + nilai warna/ukuran dari screenshot referensi), (2) terapkan, (3) minta saya mengirim **screenshot hasilnya**, (4) bandingkan berdampingan dengan referensi Rekordbox dan buat daftar selisih, (5) perbaiki. Ulangi sampai saya puas. Maksimal 3 putaran per area sebelum meminta arahan, supaya kuota tidak habis.

**G. Shortcut keyboard**
- Ambil **daftar shortcut resmi Rekordbox 7** dan bandingkan dengan mapper `Keyboard - RB-Style` yang sekarang (66 mapping). Tambah yang kurang, perbaiki yang beda, tandai yang tidak punya padanan.

**H. Pengaturan bawaan (Preferences Rekordbox 7)**
- Pengaturan yang memengaruhi perilaku: rentang BPM analisis, kualitas sinkron, jog/vinyl, quantize, notasi key, FX default, beat grid, dan semua yang punya padanan di `settings.xml`. Pisahkan **portable** dan **khusus mesin**.

## 6. HASIL RISET (wajib dibuat sebelum menerapkan)

1. `docs/RB7_BEHAVIOR_MATRIX.md`: tabel semua butir di bagian 5 dengan sumber.
2. `docs/RB7_FX_MAP.md`: tabel efek Rekordbox -> VirtualDJ (nama, parameter, mapping knob, selisih).
3. `docs/RB7_GAPS.md`: daftar yang **TIDAK BISA** disamakan (mis. Memory Cue) beserta alternatif terdekat dan alasannya.
4. `docs/RB7_SKIN_SPEC.md` dan `docs/RB7_SKIN_GAPS.md`: spesifikasi visual elemen demi elemen dan daftar yang tidak bisa ditiru.
5. `docs/RB7_PLAN.md`: rencana penerapan berurutan berdasarkan dampak dan risiko, tiap butir ditandai cara penerapannya (`pad XML` / `settings.xml` / `mapper keyboard` / `skin` / `salinan mapper FLX4 (butuh langkah UI saya)`) dan estimasi risikonya.

Tampilkan **ringkasan 1 halaman** (maksimal 30 baris) berisi temuan terpenting, 10 selisih terbesar antara Rekordbox dan VirtualDJ saya sekarang, dan rekomendasi urutan. **Berhenti dan tunggu persetujuan saya.**

## 7. FASE KERJA

**Fase G, Riset.** Bagian 5 dan 6. Berhenti dengan ringkasan.

**Fase H, Persetujuan.** Saya memilih butir yang diterapkan dan menjawab pertanyaan ambigu.

**Fase I, Deck, cue, loop, jog, sync** (bagian A, B). Terapkan perubahan yang tidak butuh mapper dulu. Setelah itu berhenti dan beri checklist tes maksimal 8 langkah di FLX4.

**Fase J, FX** (bagian C). Terapkan Pad FX dan Beat FX sedekat mungkin. Berhenti dengan checklist tes.

**Fase K, Mixer, browse, library, shortcut** (bagian D, E, G). Berhenti dengan checklist tes.

**Fase K2, Tampilan/skin** (bagian F). Ikuti alur iterasi di bagian F: spesifikasi, penerapan, screenshot dari saya, perbandingan, perbaikan. Berhenti di akhir tiap putaran.

**Fase L, Setting portable dan penutup** (bagian H). Perbarui `settings.keep.json`, script Export/Import (tetap tanpa `PIFLX4 - RB-Style` dari nol), dokumentasi, `STATUS.md`, `CHANGES.md`. Jalankan `-WhatIf`, `Check-Secrets`, commit, push.

Di akhir **tiap fase**: ringkasan perubahan, file yang disentuh, cara tes, cara rollback, commit dan push ke repo, dan pembaruan `docs/STATUS.md` (supaya bisa dilanjutkan jika sesi terputus karena kuota).

## 8. KRITERIA SELESAI

- [ ] Riset punya sumber untuk setiap klaim, dengan tabel perilaku, tabel FX, dan daftar yang tidak bisa disamakan.
- [ ] Perilaku inti (play/cue/jog/sync/loop/hot cue/pad/FX) sudah disamakan semampu VirtualDJ dan **teruji di FLX4 oleh saya**.
- [ ] Beat FX, Pad FX, dan Smart CFX punya padanan terdekat dengan pemetaan knob yang terdokumentasi.
- [ ] Stems S dan Stems R tetap berfungsi, FLX4 tetap responsif dengan mapping bawaan.
- [ ] Tampilan skin sudah semirip mungkin dengan Rekordbox 7 menurut perbandingan screenshot berdampingan dan **saya setujui**, dengan FPS tidak lebih buruk dari skin sebelumnya.
- [ ] Shortcut keyboard mengikuti daftar resmi Rekordbox 7 sejauh bisa.
- [ ] Profil bisa diekspor, diimpor (`-WhatIf` lolos), dan di-rollback; repo private bersih dari rahasia.
- [ ] `RB7_GAPS.md` jujur soal apa yang tidak bisa disamakan.

## 9. CARA KOMUNIKASI

- Singkat, jelas, Bahasa Indonesia. Nama file, verb, dan istilah teknis tetap dalam bahasa aslinya.
- Jangan klaim "sudah sama dengan Rekordbox" sebelum saya tes. Bedakan **terverifikasi lewat dokumentasi** vs **terverifikasi lewat tes fisik saya**.
- Untuk pilihan yang memengaruhi hasil, beri 2-3 opsi + rekomendasi dan tunggu jawaban saya.

## 10. MULAI SEKARANG

Jalankan **Mode Otonom (bagian 0)**: kerjakan **Fase G sampai L berurutan tanpa berhenti**, commit dan push per fase, dan akhiri dengan `docs/TEST_CHECKLIST.md` serta `docs/TODO_SAYA.md`. Sebelum menyentuh file konfigurasi VirtualDJ, pastikan VirtualDJ sudah tertutup (saya akan menutupnya sebelum kamu mulai) dan buat backup baru.
