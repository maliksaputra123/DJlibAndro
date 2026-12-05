# PROMPT ANTIGRAVITY — VirtualDJ "Rekordbox Profile" untuk DDJ-FLX4 (v2)

> Salin seluruh file ini ke Antigravity. Tidak ada bagian yang perlu diisi manual.

---

## 1. TUJUAN

Saya memakai **VirtualDJ** di Windows dengan controller **Pioneer DDJ-FLX4**. Saya TIDAK ingin membuat aplikasi baru. Saya ingin **mengubah VirtualDJ supaya terasa seperti Rekordbox** sehingga saya tidak perlu belajar ulang, lalu menyimpan hasilnya sebagai **profil portable di GitHub** yang bisa dipasang di laptop Windows lain dengan satu script.

Kamu bertugas sebagai engineer yang:
1. Mengaudit konfigurasi VirtualDJ saya yang sekarang.
2. Membuat/mengubah file konfigurasi (mapper, setting, skin) secara aman.
3. Membuat script **export / import / rollback** dan dokumentasi, lalu menyimpannya ke repo GitHub **private**.

## 2. FAKTA KONDISI SAYA (sudah pasti, jangan tanya ulang)

- Controller: **Pioneer DDJ-FLX4**, **sudah tersambung ke laptop ini** (siap untuk membaca MIDI activity).
- VirtualDJ: **v2026 build 9644**, lisensi **VDJ Pro (Infinity)**, login pakai akun VirtualDJ.
- OS: Windows semua (laptop ini dan laptop lain).
- Saya pernah memakai **Rekordbox 7** dengan FLX4 (di laptop ini aplikasinya belum saya buka). Targetkan tampilan dan perilaku **Rekordbox 7**, bukan versi 6. Jadi jangan bergantung pada perbandingan langsung dengan aplikasinya; pakai file referensi di 5.1 dan dokumentasi resmi. Pakai pengetahuan resmi tentang layout dan perilaku Rekordbox (manual/dokumentasi Pioneer DJ/AlphaTheta). Kalau butuh referensi visual, minta saya kirim screenshot.
- Audio **berganti-ganti**: kadang master keluar lewat soundcard FLX4, kadang langsung dari laptop.
- Bahasa: Indonesia.

## 3. PRIORITAS (urutan penting)

1. **Pad stems di FLX4 dengan DUA layout yang bisa saya pilih:** (S) layout ala **Serato Stems**, dan (R) layout stems **Rekordbox-saya** yang sudah terbiasa di tangan saya (file `stem_ultimate.csv`). Keduanya menggerakkan **stems bawaan VirtualDJ**. Saya juga ingin memanfaatkan kemampuan VirtualDJ menyimpan hasil stems supaya tidak dihitung ulang tiap kali.
2. **Tampilan skin yang bentuknya seperti Rekordbox** (layout deck, waveform, posisi library).
3. **Setting dan tata letak tombol seperti Rekordbox** (perilaku cue/loop/sync, shortcut keyboard, pad hot cue/loop/beat jump, shift layer, kolom library) supaya saya tidak banyak belajar ulang.
4. **Portabel lewat GitHub.**

## 4. FAKTA VIRTUALDJ (verifikasi ulang di mesin saya, jangan asumsi)

Sumber resmi (buka lewat browser jika perlu):
- Transfer ke komputer lain: https://virtualdj.com/wiki/How+to+Transfer+To+A+New+Computer.html
- Format file mapper: https://virtualdj.com/wiki/ControllerMappingFile_v8.html
- Manual Settings → Controllers: https://www.virtualdj.com/manuals/virtualdj/settings/controllers/index.html
- Dokumentasi VDJscript: https://virtualdj.com/wiki/VDJscript.html

Yang sudah diketahui:
- Home folder VirtualDJ di instalasi baru: `C:\Users\<USER>\AppData\Local\VirtualDJ` (instalasi lama: `Documents\VirtualDJ`). Cara pasti: **Settings → Options → ikon folder di pojok kanan bawah**. Deteksi path asli di mesin ini, jangan hardcode.
- Isi relevan: `Mappers\` (mapping custom controller & keyboard), `Devices\` (definisi controller non-native), `Skins\`, `Sampler\`, `Folders\`, `Playlists\`, `History\`, `Plugins\`, `Cache\`, `database.xml` (data track: BPM, hot cue, komentar), `settings.xml` (preferensi).
- Mapping default yang diubah lewat Settings → Controllers otomatis menjadi file custom di `Mappers\`; mapping bawaan tidak berubah dan selalu bisa dipulihkan.
- Format mapper: XML dengan root `<mapper device="..." author="..." version="..." date="...">` dan anak `<map value="NAMA_TOMBOL" action="VDJSCRIPT" />`. **Baca file mapper nyata yang dibuat VirtualDJ di mesin saya dan tiru formatnya persis.**
- VirtualDJ punya mapper keyboard bawaan **"Default (Rekordbox compatible)"**. Pakai sebagai titik awal untuk keyboard.
- FLX4 diperkirakan sudah didukung native. **Cek di Settings → Controllers** apakah mapping bawaannya ada, dan bagaimana mode pad (hot cue, loop, jump, sampler, dsb.) dan shift-layer-nya dipetakan sekarang. Jika ada cara mengedit via "Edit Mapping", itu yang dipakai; hasilnya jadi file custom di `Mappers\`.
- Dokumentasi resmi menyarankan **jangan menyalin `settings.xml` mentah ke komputer lain**. Rancang profil tanpa bergantung pada copy utuh file itu (lihat nomor 6).
- Lisensi terikat akun. Di laptop baru saya harus **login dan mengotorisasi komputer** sendiri (ada menu "Authorized computers" di Settings → Licenses). Itu langkah manual; **jangan otomatisasi login** dan **jangan simpan kredensial/token/email akun di profil atau di GitHub**.
- VirtualDJ punya fitur Backup/Restore bawaan. Cek di UI/manual versi 2026 dan jelaskan apakah bisa dijadikan lapisan tambahan.

## 5. DETAIL TIAP PRIORITAS

### 5.1 Pad Stems: dua layout (S = Serato, R = Rekordbox-saya) di FLX4

**Layout R (Rekordbox-saya): referensi utama = file `stem_ultimate.csv`** (saya lampirkan bersama prompt ini). Itu file MIDI mapping custom Rekordbox untuk DDJ-FLX4 yang biasa saya pakai; tata letak pad stems di dalamnya adalah yang sudah terbiasa di tangan saya. Perlakukan sebagai **sumber kebenaran posisi pad untuk Layout R**, dan salin ke repo di `reference/rekordbox/stem_ultimate.csv`.

**Layout S (Serato):** tiru perilaku pad Stems Serato DJ Pro pada FLX4 menurut dokumentasi resmi Serato (posisi pad, fungsi tiap pad, LED, cara masuk mode). Bagian mana yang tidak bisa diverifikasi dari dokumentasi, tandai `# UNVERIFIED` dan tanya saya.

**Referensi visual Layout S: screenshot Serato DJ Pro (lampirkan bersama prompt ini; simpan di repo sebagai `reference/serato/stems_pad_reference.png`).** Hasil baca awal saya atas gambar itu, **bukan sumber otoritatif**, verifikasi dengan dokumentasi Serato dan dengan saya:

| Baris pad | Isi (kiri ke kanan) | Catatan |
|---|---|---|
| Baris 1 (stem) | Vocal, Melody, Bass, Drums | toggle aktif/mati per stem; biru = aktif |
| Baris 2 (FX per stem) | Vocal Echo, Instrumental Echo, Instrumental "Braker" (kemungkinan Breaker), Instrumental Echo | label di gambar terpotong dan tidak pasti; cocokkan dengan dokumentasi |

Dua baris abu-abu kosong dan baris angka (2/4/8/16 dan 4/8/16/32) di bawahnya kemungkinan bagian UI Serato lain (bukan pad stems); tanyakan saya kalau perlu. Total 4 + 4 = 8 pad, sesuai jumlah pad FLX4.

**Keputusan desain yang harus kamu bawa ke saya, jangan diputuskan sendiri:** Layout S memakai **4 stem** (Vocal, Melody, Bass, Drums), Layout R (CSV Rekordbox) memakai **3 bagian** (Vocal, Inst, Drums), sedangkan jumlah dan nama stem di **VirtualDJ 2026** harus kamu cek sendiri dari dokumentasi/UI. Usulkan pemetaan stem Serato dan Rekordbox ke stem VirtualDJ (misalnya Melody dan Inst ke stem instrumen yang mana, Drums ke stem mana), sebutkan apa yang hilang atau tergabung, lalu tanya saya.

Isi file (24 baris, header `@file,1,DDJ-FLX4`). Ini hasil baca awal saya, **bukan fakta pasti**: kamu wajib mem-parse file aslinya dan memverifikasi. Angka seperti `9723` kemungkinan besar notasi hex MIDI (status `97` = Note On channel 8, note `23`); pasangan `97xx` / `99xx` kemungkinan besar Deck 1 / Deck 2.

| Fungsi di CSV | Tipe | Kode (Deck 1 / Deck 2) | Catatan |
|---|---|---|---|
| ActivePartVocal / ActivePartInst / ActivePartDrums | DdjSxPad | 9721 / 9722 / 9723 (D1), 9921 / 9922 / 9923 (D2) | toggle bagian stem (aktif/mute) |
| FXPartSelectVocalOn / InstOn / DrumsOn | DdjSxPad | 9725 / 9726 / 9727 (D1), 9925 / 9926 / 9927 (D2) | memilih stem yang terkena FX |
| PAD4_PadFx1 / PAD8_PadFx1 | DdjSxPad | 9720 / 9724 (D1), 9920 / 9924 (D2) | slot Pad FX 1 dipindah ke blok ini |
| NoFunction (komentar "PAD FX1 Slot4/Slot8 momentary") | DdjSxPad | 9713 / 9717 (D1), 9913 / 9917 (D2) | pad FX1 asli slot 4 dan 8 dinonaktifkan |
| PAD1_BeatJump ... PAD8_BeatJump | DdjSxPad | 9740 ... 9747 (D1), 9940 ... 9947 (D2) | beat jump dipindah ke blok note 0x40-0x47 |
| BeatJump, Keyboard | Button | 9069 / 9020 (D1), 9169 / 9120 (D2) | tombol mode pad, flag `Fast;` |

Hipotesis yang harus kamu uji, bukan kamu terima: blok note `0x20`-`0x27` adalah satu halaman pad 8 tombol dengan pad 2-4 = toggle stem Vocal/Inst/Drums, pad 6-8 = pilih stem untuk FX, dan pad 1 dan 5 = slot Pad FX 1 yang dipindah; file ini hanya **overlay (delta)** di atas mapping default FLX4 bawaan Rekordbox, jadi tidak memuat semua tombol.

Tugas dari file ini:
1. Parse CSV, buat tabel lengkap "pad fisik -> note -> fungsi Rekordbox" dan tandai bagian yang masih tebakan.
2. Cocokkan note-note itu dengan **aktivitas MIDI nyata dari FLX4 saya** (VirtualDJ menampilkan MIDI activity di Settings → Controllers saat tombol ditekan; minta saya menekan pad bila perlu) dan dengan mapping FLX4 native VirtualDJ.
3. Buat **Layout R** di VirtualDJ yang **menempati posisi pad yang sama** seperti di file ini, memakai stems VirtualDJ. Kalau ada pad yang perilakunya tidak ada padanannya di VirtualDJ, laporkan.

**Penempatan yang SUDAH saya putuskan (jangan tanya ulang):**
- Tombol mode pad **Beat Jump** di FLX4 (tanpa Shift) = **Layout S (Serato)**.
- **Shift + tombol mode yang sama** (fungsi bergeser yang saya sebut Beat Loop) = **Layout R (Rekordbox-saya, dari `stem_ultimate.csv`)**.
- Jadi berpindah layout = menekan tombol mode itu dengan atau tanpa Shift, tanpa menu atau restart.

**Yang wajib kamu verifikasi sebelum menerapkan (jangan berasumsi):**
- Pakai MIDI activity di Settings → Controllers: catat **nomor MIDI (status + note) yang dikirim FLX4 untuk pad 1-8 pada mode Beat Jump dan pada Shift + mode itu**, juga untuk tombol modenya sendiri. Pada controller Pioneer, perangkat keras biasanya sudah mengirim rentang note berbeda per mode, jadi mungkin cukup memetakan note itu di mapper tanpa logika halaman tambahan. Pastikan, jangan menebak.
- Tunjukkan tabel hasilnya: mode -> pad 1-8 -> note -> aksi stems (Layout S atau R) -> padanan di CSV.
- Kalau ternyata penempatan ini tidak bisa dicapai di VirtualDJ (mis. Shift + tombol mode tidak terbaca terpisah), jelaskan alasannya dan ajukan alternatif terdekat; jangan diam-diam mengubah penempatan.
- **Konsekuensi yang sudah saya setujui:** fungsi **Beat Jump** dan **Beat Loop asli** di dua posisi itu **boleh tergantikan**. Tidak perlu mencarikan tempat baru; kalau kebetulan ada posisi kosong tanpa mengorbankan mode lain, cukup sebagai saran opsional. **Jangan merusak** Hot Cue, Pad FX, Sampler, dan Keyboard.
- Layout yang sedang aktif harus kelihatan (LED pad/tombol atau teks di skin).
- Semua dalam satu mapper custom (mis. `FLX4 RB-Style`) supaya mudah dibawa.

Langkah lanjutan:
4. Cari dokumentasi resmi sebagai pelengkap: (a) perilaku pad Stems di Serato DJ Pro pada FLX4 (apa yang dilakukan tiap pad, kombinasi tombol untuk masuk mode, LED), (b) verb VDJscript untuk stems di VirtualDJ 2026 (mute/toggle/kill per stem, isolate, dsb.) dan cara VirtualDJ menyimpan/men-cache hasil stems.
5. Periksa mapping FLX4 yang aktif dan catat apa yang saat ini dipetakan ke mode Beat Jump dan Shift + Beat Jump (kemungkinan berlabel Beat Loop). Penempatan Layout S dan R sudah saya putuskan (lihat di atas); fungsi Beat Jump dan Beat Loop asli yang tergantikan sudah saya setujui.
6. Terapkan lewat mapper custom: pad → aksi stems VDJscript, beserta umpan balik LED jika controller/mapper mendukung. Tandai bagian yang belum bisa diverifikasi sebagai `# UNVERIFIED`.
7. Jangan merusak mode pad lain (hot cue, loop, jump, sampler). Dokumentasikan tabel pad: mode → pad 1–8 → aksi (normal & shift).
8. **File hasil stems/cache bisa sangat besar: jangan masukkan ke GitHub.** Profil hanya berisi mapping dan setting, bukan data stems.

### 5.2 Skin ala Rekordbox
1. Telusuri katalog add-on resmi VirtualDJ (skin) dan skin yang sudah terpasang untuk mencari yang paling dekat dengan Rekordbox. Pakai **hanya sumber resmi virtualdj.com**; periksa lisensi dan reputasi, dan jangan mengunduh dari situs acak.
2. Jelaskan jujur batas yang bisa dicapai: apa yang bisa dibuat mirip (posisi waveform, warna, deck, library) dan apa yang tidak.
3. Jika perlu modifikasi, kerjakan di **salinan custom di `Skins\`** (beri nama jelas), bukan skin bawaan atau skin pihak lain secara langsung. Hormati lisensi skin asal.
4. Sajikan 2–3 kandidat dengan alasan, lalu saya yang memilih.

### 5.3 Setting dan layout ala Rekordbox
Untuk setiap area, gunakan **perilaku default Rekordbox** sebagai target, kumpulkan jadi satu daftar keputusan di Fase A, dan minta persetujuan saya untuk yang ambigu:
- Cue ala CDJ (tahan = preview, lepas = kembali) dan perilaku cue point otomatis
- Hot cue 1–8 dan warna, memory cue vs hot cue, cara hapus
- Loop (auto loop beat, loop in/out, loop roll, beat jump) dan quantize
- Sync/master, key lock (master tempo), rentang pitch default
- Notasi key, kolom dan urutan library, tampilan waveform (RGB/3-band, zoom, overview)
- Shortcut keyboard (mulai dari "Default (Rekordbox compatible)")
- Shift-layer FLX4 yang menyerupai kebiasaan Rekordbox

### 5.4 Audio dua skenario
- **A:** master lewat soundcard FLX4 (headphone juga dari FLX4).
- **B:** master langsung dari laptop (headphone sesuai kondisi).
Audio bersifat spesifik mesin dan venue, jadi **jangan masuk ke import otomatis secara default**. Cek apakah VirtualDJ punya preset/ konfigurasi audio yang bisa disimpan; jika ada, simpan dua preset dan cara memilihnya. Jika tidak ada, tulis panduan langkah demi langkah untuk A dan B di README. Jangan menyalin ID device audio ke profil.

## 6. ATURAN KESELAMATAN (WAJIB)

1. **Tutup VirtualDJ** sebelum membaca-tulis file konfigurasinya; cek proses `VirtualDJ.exe`.
2. **Backup penuh dulu** ke folder di luar repo (mis. `Documents\VDJ-Backups\YYYY-MM-DD_HHMM\`), kecuali `Cache\` dan data stems. Tampilkan lokasinya.
3. **Jangan mengubah `database.xml`** (cue, BPM, rating library saya) dan jangan memasukkannya ke repo.
4. **Jangan mengedit file di folder instalasi** (`C:\Program Files\VirtualDJ`) atau skin/mapper pihak lain secara langsung. Buat salinan custom.
5. Mapping lewat file baru/custom di `Mappers\` dengan nama jelas (mis. `FLX4 RB-Style`), bukan menimpa file asli diam-diam.
6. Semua perubahan harus bisa di-undo via script rollback.
7. Jangan menghapus file di luar folder kerja proyek tanpa konfirmasi saya.
8. Jangan mengarang nama action VDJscript. Cek dokumentasi; yang belum terverifikasi diberi `# UNVERIFIED`.
9. **Keamanan GitHub:** repo **private**. `.gitignore` wajib mengecualikan: `database.xml`, `Cache/`, data stems, `History/`, `backups/`, `settings.xml` mentah, file login/lisensi/token. **Sebelum setiap commit jalankan pemindaian rahasia** (cari email akun, token, kata kunci `password`/`token`/`license`) dan batalkan jika ada temuan. Saya login GitHub sendiri (`gh auth login` interaktif); jangan simpan token apa pun.

## 7. RANCANGAN PROFIL (repo GitHub private)

```
vdj-profile/
  README.md                  # cara pakai (Bahasa Indonesia)
  profile.json               # manifest: nama profil, versi VDJ target (2026 b9644), tanggal, isi
  .gitignore
  files/
    Mappers/                 # mapper keyboard + FLX4 (termasuk halaman Stems)
    Devices/                 # bila ada
    Skins/                   # skin custom
  reference/
    rekordbox/stem_ultimate.csv   # referensi pad stems, hanya baca
  settings/
    settings.keep.json       # hanya SETTING yang dibawa (nama + nilai), bukan seluruh file
  scripts/
    Detect-VDJHome.ps1
    Export-VDJProfile.ps1
    Import-VDJProfile.ps1
    Rollback-VDJProfile.ps1
    Check-Secrets.ps1
  docs/
    CHANGES.md               # sebelum -> sesudah + alasan
    FLX4_PAD_MAP.md          # tabel pad: mode/layout (S dan R) -> pad -> aksi (normal/shift)
    SHORTCUTS.md             # Rekordbox vs hasil mapping saya
    AUDIO_SETUP.md           # skenario A dan B
```

### Strategi `settings.xml`
1. Dapatkan **diff** antara setting default dan setting yang saya ubah.
2. Simpan hanya setting aman dibawa di `settings.keep.json`; pisahkan dari setting spesifik mesin (audio device, path folder, resolusi layar, login/lisensi).
3. `Import-VDJProfile.ps1` menerapkannya dengan cara yang **kamu verifikasi aman** (merge atribut tertentu saat VDJ tertutup, atau instruksi manual terpandu di README untuk yang tidak aman). Jelaskan pilihanmu dan risikonya.
4. Salinan mentah `settings.xml` boleh disimpan **hanya lokal** (di-ignore Git), untuk referensi.

### Script
- `Detect-VDJHome.ps1`: temukan home folder, versi terpasang, dan apakah VDJ sedang jalan.
- `Export-VDJProfile.ps1`: salin item whitelist, hasilkan `settings.keep.json`, perbarui `profile.json`.
- `Import-VDJProfile.ps1`: cek VDJ tertutup, backup otomatis, pasang file, terapkan setting, cetak ringkasan + langkah manual yang tersisa (pilih mapper di Settings → Controllers, pilih skin, login dan otorisasi komputer). Dukung `-WhatIf`.
- `Rollback-VDJProfile.ps1`: kembalikan dari backup terakhir.
- `Check-Secrets.ps1`: pemindai rahasia sebelum commit.
- Kompatibel PowerShell 5.1, tanpa dependensi eksternal, aman untuk path dengan spasi, pesan error jelas.

## 8. LANGKAH KERJA

**Fase A — Audit (belum mengubah apa pun)**
1. Deteksi home folder, versi VDJ, isi `Mappers\`, `Devices\`, `Skins\`.
2. Baca (baca saja) `settings.xml` dan mapping FLX4 yang aktif; ringkas mode pad dan shift-layer saat ini.
3. Buat backup penuh.
4. Laporkan temuan dan **daftar keputusan** (pemetaan stem Serato/Rekordbox ke stem VirtualDJ, skin kandidat, default Rekordbox yang ambigu). **Berhenti dan tunggu persetujuan saya.**

**Fase B — Keyboard mapper ala Rekordbox.** Mulai dari "Default (Rekordbox compatible)", salin sebagai custom, sesuaikan, tulis `SHORTCUTS.md`, minta saya tes.

**Fase C — Mapping FLX4.** Pad ala Rekordbox untuk hot cue/loop/jump/sampler, ditambah dua layout Stems: Layout S di mode Beat Jump, Layout R di Shift + Beat Jump (lihat 5.1); tulis `FLX4_PAD_MAP.md`; minta saya tes di controller.

**Fase D — Setting dan skin.** Terapkan setting aman, pilih/modifikasi skin di salinan custom, catat di `CHANGES.md`.

**Fase E — Audio.** Sediakan skenario A dan B sesuai nomor 5.4.

**Fase F — Portabilitas dan GitHub.** Buat script, uji dry-run ke folder VDJ tiruan, jalankan `Check-Secrets`, buat repo **private** dan push (setelah saya login GitHub dan menyetujui), tulis README untuk laptop baru: `git clone` → `Import-VDJProfile.ps1` → langkah manual (login, otorisasi komputer, pilih mapper/skin, audio).

## 9. CARA KOMUNIKASI

- Bahasa Indonesia, singkat dan jelas. Nama action/verb dan file tetap dalam bahasa aslinya.
- Setiap akhir fase: ringkasan perubahan, file yang disentuh, cara tes, cara undo.
- Untuk pilihan yang memengaruhi hasil, beri 2–3 opsi + rekomendasi dan tunggu jawaban saya.
- Jangan klaim "sudah berfungsi" sebelum saya tes langsung di VirtualDJ dan FLX4. Pisahkan jelas: yang diverifikasi lewat file vs yang butuh tes manual.

## 10. DEFINITION OF DONE

- [ ] Backup penuh sebelum perubahan; rollback terbukti jalan.
- [ ] Mapper keyboard ala Rekordbox aktif dan teruji.
- [ ] FLX4: pad hot cue/loop/jump/sampler berperilaku ala Rekordbox; **Layout S (Serato) aktif di mode Beat Jump dan Layout R (Rekordbox-saya) aktif di Shift + Beat Jump, keduanya berfungsi dengan stems VirtualDJ, dan layout aktif terlihat** (teruji di controller).
- [ ] Skin mirip Rekordbox terpasang (salinan custom) dan batasnya terdokumentasi.
- [ ] Setting target diterapkan dan tercatat di `CHANGES.md`.
- [ ] Skenario audio A dan B terdokumentasi/tersimpan.
- [ ] Repo GitHub private berisi profil; pemindaian rahasia bersih; tidak ada `database.xml`, stems, cache, kredensial, atau email akun di repo.
- [ ] Di laptop lain: `git clone` + satu script + langkah manual di README sudah cukup.

## 11. MULAI SEKARANG

Mulai **Fase A (Audit)** saja. Jangan ubah file apa pun sebelum saya setujui rencananya.
