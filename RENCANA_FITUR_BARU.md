# RENCANA FITUR BARU — Bulk select, Crate download, MyTag, Aplikasi desktop

> **Arsip spesifikasi awal:** Dokumen ini adalah arsip rancangan awal fitur bulk select, crate download, MyTag, dan DJ Crate (sebagian path lama masih menyebut `D:\`). Kondisi aktif merujuk ke `ACUAN.md` dan `00_PUSAT_PANDUAN\KONTEKS-AI.md`.

> Dokumen induk untuk empat prompt: `FIX-15_PROMPT.md` (HP: bulk select), `FIX-16_PROMPT.md` (HP: MyTag), `FIX-17_PROMPT.md` (HP: crate download + export), `DESKTOP-1_PROMPT.md` (aplikasi desktop baru). Setiap prompt menyuruh agent membaca dokumen ini lebih dulu.
>
> **Dasar:** permintaan Malik, jawaban tanya-jawab, `Cheat_Sheet_My_Tag_rekordbox.md`, dan kode `djlibandro.zip` (build 17 (1.2.2, Room v3); nomor baris dari sana, agent wajib verifikasi). Gradle dan HP **tidak dijalankan** saat dokumen ini ditulis.

## 1. Keputusan Malik (dari tanya-jawab)

| # | Keputusan | Jawaban |
|---|---|---|
| K1 | Aplikasi desktop | **Aplikasi baru**, bukan tambahan SCDL Exporter |
| K2 | Sambungan HP ↔ desktop | **File export**, dikirim manual (tanpa server, tanpa sync akun) |
| K3 | Aksi desktop pada link | **Buka semua link di tab browser**; hanya **link pertama** per lagu |
| K4 | Tag di desktop | **Tampilkan daftar jawaban tag per lagu**; Malik menyalin sendiri ke My Tag rekordbox. **Tidak ada impor/XML/tulis database rekordbox.** |
| K5 | Kapan tag diisi | **Di HP sebelum export**; ikut di dalam file crate |
| K6 | ENERGY | **Dipilih langsung** (Low/Mid/High/Peak); **BPM tidak diaktifkan lagi** |
| K7 | Crate download | **Sementara, terpisah dari crate Library** |
| K8 | Bulk select | **Geser baris ke kiri → centang**; aksi massal lewat tombol; **hanya Inbox** |
| K9 | Lagu Queue → crate | **Tombol "Add to crate" per lagu di Queue** |
| K10 | UI desktop | Disamakan dengan HP (gelap, gaya Apple Music), disesuaikan untuk desktop |

**Keputusan yang berubah dari sebelumnya:**
- Catatan lama: aplikasi HP berdiri sendiri, **tanpa sync/impor dengan scdl-app**. Sekarang tersambung lewat **file** ke aplikasi desktop **baru** (bukan scdl-app), jadi prinsip "tanpa server" tetap berlaku.
- Jawaban awal "tag diekspor untuk diimpor ke rekordbox" digantikan jawaban akhir K4 (daftar tampil, salin manual). Alasan teknis yang saya temukan: format XML rekordbox yang terdokumentasi tidak punya field My Tag (hanya `Grouping`, `Genre`, `Comments`, dst.), dan impor XML dilaporkan tidak memperbarui metadata track yang sudah ada di koleksi. Dengan K4 semua risiko itu hilang.

## 2. Alur ujung ke ujung

```
HP — Inbox            geser kiri baris → centang (banyak) → "Move to Queue"          [FIX 15]
HP — Queue            per lagu: "Tag" (wizard MyTag) dan "Add to crate"               [FIX 16, 17]
HP — Crate download  daftar lagu crate + tag + "Export" → berkas .djcrate            [FIX 17]
     (transfer manual: USB / Drive / dll.)
Desktop               impor .djcrate → daftar (sampul, judul, tag, link pertama)
                      "Open all links" → semua link jadi tab browser                  [DESKTOP 1]
                      Malik mengunduh di browser, lalu menyalin tag ke My Tag rekordbox
HP — Queue            Done / Not done tetap manual (tidak berubah)
```

## 3. Pembagian pekerjaan

| Paket | Isi | Skema Room | Versi (isi `versionCode` = saat ini + 1) | Dependensi |
|---|---|---|---|---|
| **FIX 15** | Bulk select Inbox + pindah massal ke Queue | tetap v3 (tanpa migrasi) | 1.3.0 | — |
| **FIX 16** | MyTag: aturan dari PDF, wizard, kolom tag di `tracks` | **v3 → v4** | 1.4.0 | FIX 14/15 selesai dan terpasang |
| **FIX 17** | Crate download, "Add to crate", export `.djcrate` (SAF) | **v4 → v5** | 1.5.0 | FIX 16 (export memuat tag) |
| **DESKTOP 1** | Aplikasi desktop baru (Windows) | — | 0.1.0 | hanya spesifikasi berkas §4; bisa paralel dengan FIX 15–17 |

Urutan yang disarankan: FIX 15 → FIX 16 → FIX 17; DESKTOP 1 dikerjakan setelah §4 dibekukan (sudah, di dokumen ini) dengan berkas contoh buatan tangan, lalu diuji ulang dengan berkas asli dari FIX 17.

**Prasyarat sebelum FIX 15:** cek manual build terakhir selesai (Library Next, headset, notifikasi), `git status --short` bersih, tes lulus.

## 4. Spesifikasi berkas `.djcrate` v1 (dibekukan)

Berkas JSON UTF-8, ekstensi `.djcrate`, nama `<nama-crate>_<yyyyMMdd-HHmm>.djcrate` (karakter terlarang di Windows diganti `_`).

```json
{
  "format": "djcrate",
  "schemaVersion": 1,
  "crate": { "id": "uuid-v4", "name": "Friday batch", "createdAt": "2026-10-27T10:15:00Z", "exportedAt": "2026-10-27T10:40:00Z" },
  "app": { "name": "djlibandro", "versionName": "1.5.0" },
  "tracks": [
    {
      "scTrackId": 2391621642,
      "title": "…", "artist": "…",
      "artworkUrl": "https://… atau null",
      "permalinkUrl": "https://soundcloud.com/…",
      "link": { "url": "https://…", "kind": "download_button", "host": "…", "status": "alive" },
      "tags": { "genre": "UK Garage", "energy": "High", "vocal": "Rap", "status": "Untested" }
    }
  ]
}
```

- `link` = **link pertama** dengan `category == "download"` menurut urutan relasi Room (urutan yang sama dengan dropdown TrackRow); `null` bila tidak ada (lihat I5).
- `tags.genre|energy|vocal` bisa `null` (belum diisi/dikosongkan). `tags.status` selalu salah satu dari `Untested|Proven|Flopped`.
- Nilai tag **persis** label PDF: genre `House, Afro, UK Garage, Jersey Club, Baile/Miami, Hip-Hop, R&B, Pop/Dance, Bass, Breaks, Sample`; energy `Low, Mid, High, Peak`; vocal `Pop, R&B, Rap, Indo, Instrumental`.
- Urutan `tracks` = urutan lagu ditambahkan ke crate. Waktu ISO-8601 UTC.
- Desktop **menolak** `format != "djcrate"` atau `schemaVersion` yang tidak dikenal dengan pesan jelas; field tak dikenal diabaikan.

## 5. Aturan MyTag dari PDF (ringkas; teks pertanyaan lengkap ada di `FIX-16_PROMPT.md`)

- 4 grup: **GENRE** (pilih 1), **ENERGY** (1), **VOCAL** (0–1), **STATUS** (1).
- GENRE: baca urutan Sample → Jersey Club → Baile/Miami → UK Garage → Afro → Bass → Breaks → House → Hip-Hop → R&B; **tag pertama yang mendapat ≥ 2 jawaban Ya langsung dipakai**; bila tidak ada, **Pop/Dance**. "Jangan menilai dari siapa penyanyinya, nilai dari pola drum."
- ENERGY dipilih langsung (K6). VOCAL: Ya pertama dipakai; ragu = kosongkan. STATUS bawaan **Untested**.
- **Konflik yang tidak bisa diterapkan harfiah:** PDF memakai BPM di ENERGY dan di sub-pertanyaan Jersey Club (c), Afro (b), House (b), R&B (b). Dengan K6, sub-pertanyaan BPM dibuang (lihat I2). Akibatnya Afro dan House tinggal **2** pertanyaan, jadi keduanya harus Ya semua untuk terpilih. **Ini perlu keputusan Malik**; kode memakai satu tabel data supaya mudah diubah.

## 6. Risiko dan hal yang belum diketahui

| Risiko | Penanganan |
|---|---|
| Banyak tab terbuka sekaligus membuat browser/PC lag | Konfirmasi bila > 25 link; jeda antar-tab (I11). |
| Lagu tanpa link download | Tidak bisa dipilih/ditambahkan (I5); desktop tetap menangani `link: null`. |
| Sub-pertanyaan BPM dibuang → Afro dan House lebih ketat | I2; keputusan Malik. |
| Migrasi Room memengaruhi ~1.700 lagu di HP | Migrasi eksplisit, tes dengan pola `Migration2To3Test.kt`, cadangan `adb backup` sebelum `install -r`. |
| Browser desktop bawaan | Aplikasi membuka lewat peramban bawaan Windows; bila Vivaldi bukan bawaan, link terbuka di peramban lain (I11). |
| Teks wizard: PDF berbahasa Indonesia, UI aplikasi diputuskan English-only | I1. |
| Berkas ekspor dipindah manual | SAF `CreateDocument`; tanpa izin penyimpanan baru (minSdk 27). |

## 7. Yang TIDAK dikerjakan (batas lingkup)

BPM/key (tetap nonaktif), sync akun/server, Wi-Fi lokal, tulis ke rekordbox (XML/DB/My Tag), unduh otomatis dari desktop, kembali ke HP (tidak ada berkas balik), swipe-select di Queue/Library, "pilih semua", tema terang, fitur lain di luar daftar.

## 8. ISIAN (nilai bawaan dipakai bila tidak diubah)

| # | Isian | Nilai bawaan |
|---|---|---|
| I1 | Bahasa teks wizard MyTag | **Indonesia, persis kalimat PDF** (panduan pribadi Malik); label tombol/UI lain tetap English |
| I2 | Sub-pertanyaan BPM | **Dibuang** (Jersey c, Afro b, House b); R&B b menjadi "Tempo pelan atau berupa blend?" (angka dibuang); ambang "≥ 2 Ya" **tidak diubah** |
| I3 | STATUS di wizard | Tiga pilihan (chip), bawaan **Untested**; tanpa pertanyaan Proven/Flopped (lagu belum diputar) |
| I4 | Tempat wizard | **Queue**, **Library**, dan baris crate (komponen yang sama) |
| I5 | Lagu tanpa link download | **Tidak bisa dipilih (geser) dan tidak bisa ditambahkan ke crate**; Toast "No download link" |
| I6 | Definisi "link pertama" | Elemen pertama `links.filter { category == "download" }` dari relasi Room (sama dengan dropdown TrackRow) |
| I7 | Pilihan (centang) di Inbox | Bertahan saat scroll dan ganti filter di layar akun yang sama; hilang saat keluar layar akun atau setelah aksi |
| I8 | Setelah export | Crate dan lagu **tetap ada** (crate dihapus manual dengan tombol); Done/Not done tidak berubah |
| I9 | Nama crate | Bawaan `Crate <yyyy-MM-dd HH:mm>`; bisa diganti saat membuat; nama kembar diperbolehkan |
| I10 | Stack dan lokasi desktop | **Python + pywebview + HTML/CSS/JS**, Windows saja, subfolder `desktop\` di dalam `D:\08_VIBECODE_PROJECT\djlibandro` (jalur penuh `D:\08_VIBECODE_PROJECT\djlibandro\desktop`), nama aplikasi **DJ Crate** (alasan: sama dengan SCDL Exporter yang sudah ia kuasai; ringan; tanpa Rust/Node). Alternatif: Tauri (seperti PadDeck) |
| I11 | Buka link di desktop | Berurutan, jeda **300 ms**, konfirmasi bila **> 25** link, peramban bawaan Windows (`webbrowser.open_new_tab`); tanda "sudah dibuka" per lagu disimpan di `%APPDATA%\djcrate\state.json` |
| I12 | Impor ulang crate yang sama (`crate.id` sama) | **Ganti** isi crate; tanda "sudah dibuka" dipertahankan untuk `scTrackId` yang sama |
| I13 | Pembatalan (undo) setelah pindah massal | Pola yang sama dengan pindah satu lagu yang sudah ada (`undoMoveToQueue`): satu aksi **Undo** mengembalikan **tepat** id yang baru dipindah |
| I16 | Repo git desktop | **Satu repo dengan `djlibandro`** (desktop = subfolder `desktop\`; prefiks commit `D1-Pn`; `.gitignore` induk ditambah di FIX 15 P0) |
| I17 | Lokasi bukti uji ADB dan cadangan `.ab` | **`D:\08_VIBECODE_PROJECT\djlibandro\_uji_adb\fixN\`** (di dalam folder inti, tetapi di-`.gitignore`); jalur lama `D:\\08_VIBECODE_PROJECT\\_uji_adb\\` tidak dipakai lagi untuk paket ini |\n\n**Aturan lokasi (permintaan Malik):** semua berkas dan folder yang berhubungan dengan aplikasi ini, yang sudah ada maupun yang belum dibuat, berada di `D:\08_VIBECODE_PROJECT\djlibandro\`. Peta: `app\\` (Android) · `desktop\\` (DJ Crate) · `docs\\` · `_uji_adb\\` (bukti, di-ignore) · prompt `FIX-*.md`, `DESKTOP-1_PROMPT.md`, `RENCANA_FITUR_BARU.md` di akar · `Cheat_Sheet_My_Tag_rekordbox.md` di `docs\\referensi\\`.\n\n## 9. Cara menjalankan (urutan)

**Sekali di awal:** salin `RENCANA_FITUR_BARU.md`, `FIX-15/16/17_PROMPT.md`, `DESKTOP-1_PROMPT.md` ke `D:\08_VIBECODE_PROJECT\djlibandro\` dan PDF ke `docs\referensi\`. Ubah ISIAN (§8) bila perlu. Prasyarat: `git status --short` bersih, tes lulus.

| Urutan | Prompt | Perintah ke agent | Setelah selesai |
|---|---|---|---|
| 1 | `FIX-15_PROMPT.md` | "Baca ACUAN.md dan RENCANA_FITUR_BARU.md, lalu kerjakan FIX-15_PROMPT.md." | Pasang APK, uji bulk select di HP |
| 2 | `FIX-16_PROMPT.md` | (sama, FIX-16) | Pasang, uji wizard MyTag; Room v3 → v4 |
| 3 | `FIX-17_PROMPT.md` | (sama, FIX-17) | Pasang, uji crate + export `.djcrate`; Room v4 → v5; simpan berkas export asli |
| 4 | `DESKTOP-1_PROMPT.md` | "Baca RENCANA_FITUR_BARU.md, lalu kerjakan DESKTOP-1_PROMPT.md dari awal." | Uji dengan berkas asli dari langkah 3 |

Satu prompt = satu sesi agent baru. Jangan lanjut ke prompt berikutnya sebelum yang sebelumnya dipasang dan diuji. DESKTOP-1 secara teknis bisa paralel (hanya butuh §4), tapi disarankan terakhir agar langsung diuji dengan berkas asli.
Tiap paket berakhir dengan laporan checklist dan daftar PERLU MALIK seperti FIX 13/14.
