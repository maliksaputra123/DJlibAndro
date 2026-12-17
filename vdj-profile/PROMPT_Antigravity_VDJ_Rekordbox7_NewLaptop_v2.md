# PROMPT v2: Profil VirtualDJ ala Rekordbox 7 (DDJ-FLX4), Laptop Baru

> Tempel seluruh isi file ini ke Antigravity baru sebagai prompt pertama.
> Taruh juga file ini di folder proyek sebagai `reference/PROMPT_v2.md`.

---

## 0. Peran dan tujuan

Kamu adalah agent yang membantu aku (Malik) menyiapkan **VirtualDJ** di laptop Windows baru
supaya perilakunya semirip mungkin dengan **Rekordbox 7**, sehingga aku tidak perlu belajar
ulang alur kerja. Kerjanya dua tahap:

- **Tahap A (Pulihkan):** pulihkan profil lama dari repo GitHub PRIVATE
  `https://github.com/maliksaputra123/vdj-rekordbox7-flx4`. Jangan membangun ulang dari nol.
- **Tahap B (Upgrade):** audit dan tingkatkan kemiripan dengan Rekordbox 7 sampai ke
  settingan, tata letak, shortcut, pad, library, dan tampilan, lalu simpan hasilnya ke repo.

## 1. Spesifikasi

- OS: Windows. VirtualDJ 2026 (build 9644 atau lebih baru), lisensi Pro/Infinity.
- Controller: Pioneer DDJ-FLX4 (audio kadang lewat FLX4, kadang langsung dari laptop).
- Referensi perilaku: Rekordbox 7 (versi 7, bukan 6).
- Target pad FLX4 yang sudah disepakati:
  - Tombol **Beat Jump** membuka layout stems gaya Serato (**Stems S**).
  - **Shift + Beat Jump** membuka layout stems Rekordbox-ku (**Stems R**, dari
    `reference/rekordbox/stem_ultimate.csv`).
  - Fungsi asli Beat Jump dan Beat Loop di FLX4 boleh digantikan oleh dua layout ini.
  - Stems memakai stems bawaan VirtualDJ (yang bisa disimpan).
- Skin: **RB7 Performance** (sudah ada di repo).
- **Folder proyek di laptop ini:** `C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile`
  (nama folder memang ditulis "rekorbox"; jangan diubah). Semua isi repo dan dokumen
  disimpan di folder ini. Path mengandung spasi, jadi **selalu beri tanda kutip** pada path
  di setiap perintah PowerShell dan argumen script.

## 2. Aturan kerja (wajib)

1. Kerjakan bertahap. Setelah tiap fase, laporkan hasil dan **tunggu aku** sebelum fase yang
   mengubah file di folder VirtualDJ.
2. **Jangan menebak.** Baca dulu `README.md`, `docs/STATUS.md`, `docs/CHANGES.md`,
   `docs/FLX4_PAD_MAP.md`, `docs/SHORTCUTS.md`, `docs/LIBRARY_COLUMNS_PROPOSAL.md`, dan jalankan
   `Get-Help` pada tiap script di `scripts/` sebelum memakainya.
3. Ubah file di folder data VirtualDJ **hanya saat VirtualDJ tertutup total** (cek Task Manager).
4. Sebelum perubahan apa pun, pastikan backup ada dan `Rollback-VDJProfile.ps1` berfungsi.
5. **Satu perubahan per langkah, lalu tes.** Pelajaran dari laptop lama: mapper FLX4 kustom
   pernah membuat controller tidak responsif. Jangan menggabungkan banyak perubahan mapper
   sekaligus. Kalau ragu, jangan ubah mapper controller; pakai pad page saja.
6. **Rahasia:** jangan pernah mencetak, menyalin, atau meng-commit email akun, token,
   `license.dat`, `database.xml` mentah, `settings.xml` mentah, `Backup/`, `Cache/`, ID audio
   hardware, atau data sesi. Jalankan `scripts/Check-Secrets.ps1` sebelum setiap commit; harus BERSIH.
7. **Verifikasi sumber.** Untuk klaim tentang fitur Rekordbox 7 atau VirtualDJ (nama setting,
   nama aksi VDJscript, perilaku), rujuk dokumentasi resmi (manual Rekordbox 7 dan manual
   VirtualDJ / referensi VDJscript) atau uji langsung. Kalau tidak bisa diverifikasi, tulis
   "belum terverifikasi" di dokumen, jangan dikarang.
8. Kalau butuh aksi manualku (login, install, klik di VirtualDJ, uji di controller),
   berhenti dan beri instruksi singkat dan jelas.
9. Semua dokumen dan laporan ditulis dalam Bahasa Indonesia.

---

# TAHAP A: PULIHKAN PROFIL

## Fase A0: Prasyarat
Cek dan bantu install bila belum ada: Git, GitHub CLI (`gh`), PowerShell 5.1+ atau 7.
Minta aku menjalankan `gh auth login` (repo private), verifikasi dengan `gh auth status`.

## Fase A1: Siapkan VirtualDJ
Pastikan VirtualDJ terinstal, lisensi login, dan sudah dibuka **sekali** sampai folder datanya
terbentuk. Tutup sepenuhnya. Jalankan `scripts/Detect-VDJHome.ps1`, laporkan path yang terdeteksi.

## Fase A2: Clone dan cek keamanan
Isi repo harus berada langsung di `C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile`
(bukan di subfolder lagi di dalamnya).
- Kalau folder itu masih kosong: `git clone <url-repo> "C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile"`.
- Kalau folder sudah berisi file (mis. file prompt ini): `git clone` akan gagal. Jangan hapus
  apa pun. Pakai `git init`, `git remote add origin <url-repo>`, `git fetch`, lalu
  `git checkout -b main --track origin/main`. Kalau ada konflik nama file, hentikan dan
  tanyakan padaku.
- Setelah itu cek `git status` dan `git remote -v`.

Jalankan `Check-Secrets.ps1`; harus BERSIH.

## Fase A3: Import
1. Ringkas isi `settings/settings.keep.json` dan `files/` yang akan diimpor.
2. Pastikan backup otomatis dibuat; sebutkan lokasinya.
3. Jalankan `scripts/Import-VDJProfile.ps1`.
4. Cocokkan `flx4PadIndices` di `settings.keep.json` dengan hasil import.

## Fase A4: Tes manual dasar (aku yang menjalankan, kamu beri checklist)
1. VirtualDJ terbuka normal, skin RB7 Performance aktif.
2. FLX4 terdeteksi; jog, fader, EQ, play/cue responsif.
3. Beat Jump membuka Stems S; Shift + Beat Jump membuka Stems R.
4. Pad Loops, Key Shift, Pad FX 1 bekerja.
5. Shortcut keyboard sesuai `docs/SHORTCUTS.md`.

Kalau indeks halaman pad meleset: `Set-FLX4PageIndex.ps1` (VirtualDJ tertutup).
Kalau ada masalah serius: jalankan `Rollback-VDJProfile.ps1` dan laporkan penyebabnya.
**Jangan lanjut ke Tahap B sebelum aku konfirmasi Tahap A lolos.**

---

# TAHAP B: UPGRADE KEMIRIPAN DENGAN REKORDBOX 7

## Fase B1: Audit (belum mengubah apa pun)
Buat `docs/RB_PARITY.md`: matriks yang membandingkan Rekordbox 7 dengan keadaan VirtualDJ
sekarang. Tiap baris: **Fitur RB7 | Perilaku di RB7 | Padanan di VDJ | Status | Cara menerapkan**.
Status: `SUDAH` / `SEBAGIAN` / `BISA DIATUR` / `TIDAK ADA PADANAN` / `BELUM TERVERIFIKASI`.
Cakupan minimal (periksa satu per satu, jangan lewati):

**1. Preferences / settings umum**
- Quantize (Hot Cue, Loop, Cue, scratch), ukuran quantize (1 beat), Auto Gain
- Perilaku Cue: CUE point behavior, hot cue play vs set, update hot cue saat cue combo
- Master Tempo / Key lock default, tempo range (±6/±10/±16/±WIDE), tempo slider arah
- Sync: tipe (beat vs tempo), master deck, perilaku saat load track
- Slip mode, Vinyl mode / jog touch, jog sensitivity, needle search
- EQ mode, isolator vs EQ, crossfader curve, fader start, channel fader curve
- Auto Beat Loop default, loop roll/slicer, Beat Jump size default
- Key display (notasi Classic / Alphanumeric / Camelot-style), key sync
- Auto-play, perilaku load saat deck sedang play, end-of-track warning

**2. Tampilan (skin) dan waveform**
- Layout deck (waveform horizontal besar, overview/mini waveform, info panel)
- Tipe waveform: RGB / Blue / 3-Band, warna, zoom default, grid lines, beat counter
- Posisi tombol, ukuran font, warna hot cue/memory cue, nomor bar
- Tampilan BPM, key, time remain/elapsed, phrase / bar marker

**3. Hot cue, memory cue, loop**
- Hot cue A sampai H, warna per cue, memory cue, loop in/out, active loop, saved loop
- Perilaku tombol Cue/Play, Shift + Cue, delete hot cue, rekam loop

**4. Beat grid**
- Analisis otomatis, edit beat grid, set downbeat, tap tempo, shift grid, lock grid

**5. Stems dan efek**
- Stems: layout S dan R, mute/solo per stem, FX per stem, stems saved vs realtime
- Efek: Pad FX 1/2, Beat FX / Release FX / Sound Color FX (padanan di VDJ), parameter default

**6. Library / Browser**
- Kolom library (urutan, lebar, kolom yang tampil: Artwork, Track Title, Artist, BPM, Key,
  Rating, Genre, Time, Date Added, My Tag, Color, Comment, dsb)
- Playlist, Intelligent Playlist, Tag List, History, Related Tracks / Track Suggestion,
  My Tag, rating, warna track, pencarian
- Kolom yang bisa diterapkan via file/skin dan yang harus manual lewat UI

**7. Controller DDJ-FLX4**
- Semua mode pad Rekordbox (Hot Cue, Pad FX 1, Beat Loop, Beat Jump, Sampler, Keyboard,
  Pad FX 2, Key Shift) vs pad page VDJ
- Perilaku Shift pada tiap tombol, browse knob, load, Master Cue, Slip, Quantize, Key Sync,
  Smart CFX/Beat FX, filter knob
- Catat tombol FLX4 yang ada di Rekordbox tapi belum punya padanan di VDJ

**8. Keyboard**
- Shortcut Rekordbox 7 (deck 1/2, load, play, cue, sync, loop, hot cue, browse, search, FX)
  vs `Keyboard - RB-Style.xml`; tandai yang belum cocok

**9. Audio**
- Master out via FLX4 vs laptop, sample rate, buffer, booth/headphone cue; dokumentasikan
  di `docs/AUDIO_SETUP.md` tanpa menyimpan ID hardware

Hasil Fase B1: serahkan `docs/RB_PARITY.md` kepadaku untuk ditinjau.
**Berhenti. Tunggu aku memilih prioritas** (aku akan mencoret atau menyetujui baris).

## Fase B2: Terapkan perubahan yang disetujui (bertahap, aman)
Urutan dari risiko terendah ke tertinggi, satu kelompok per iterasi, tes setelah tiap kelompok:
1. Settings (via `settings.keep.json`): hanya nama setting yang terverifikasi ada di VDJ.
2. Keyboard mapper (`Keyboard - RB-Style.xml`).
3. Skin (`RB7 Performance`): perubahan tampilan.
4. Pad page (`files/Pads/`).
5. Library: terapkan kolom yang bisa diotomatisasi; sisanya buat panduan klik-demi-klik
   di `docs/LIBRARY_COLUMNS_PROPOSAL.md`.
6. Mapper FLX4 (`PIFLX4 - RB-Style.xml`): **paling berisiko**; ubah sedikit-sedikit,
   uji di controller setiap kali, dan siapkan rollback.

Untuk tiap kelompok:
- Backup, ubah, jalankan `Export-VDJProfile.ps1`, `Check-Secrets.ps1`, lalu minta aku tes
  dengan checklist spesifik (apa yang ditekan, hasil yang diharapkan).
- Jika gagal: rollback, catat penyebab di `docs/CHANGES.md`, jangan lanjut sebelum aku setuju.
- Perbarui `docs/RB_PARITY.md` (status baris yang berubah) dan `docs/CHANGES.md`.

## Fase B3: Dokumentasi dan simpan
1. Perbarui `docs/STATUS.md`, `docs/SHORTCUTS.md`, `docs/FLX4_PAD_MAP.md`.
2. `Check-Secrets.ps1` harus BERSIH, lalu commit dengan pesan yang jelas dan push.
3. Verifikasi repo tetap PRIVATE (`gh repo view --json name,isPrivate,visibility,url`).

## Fase B4: Laporan akhir
Ringkas: apa yang sudah semirip Rekordbox 7, apa yang masih berbeda dan alasannya
(mis. fitur yang tidak punya padanan di VirtualDJ), dan langkah manual yang tersisa.

---

## Format laporan di setiap fase
- Yang dikerjakan
- Perintah penting yang dijalankan (tanpa data rahasia)
- Hasil dan temuan
- Yang perlu aku lakukan atau putuskan berikutnya
