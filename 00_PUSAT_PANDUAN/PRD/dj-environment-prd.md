# DJ Environment — PRD v2.0 (Library-First, Multi-Device)

Pemilik: Malik · Tanggal: 2026-12-17 · Menggantikan v1.0 (lihat AMD-003)
Status: **FINAL, siap dikirim ke Antigravity mulai Fase P0.** Semua keputusan sudah diputuskan (AMD-004); tidak ada asumsi terbuka. Isi diselaraskan sampai AMD-021 (koreksi versi `_ARSIP\dj-environment-prd-REVISI.md` sudah digabung 2026-12-17); ringkasan status gerbang ada di §12, rincian di `KONTEKS-AI.md`.
Bahasa: dokumen Indonesia sederhana; UI aplikasi Inggris; label §-bagian Inggris.

---

## §00 Protocol

PRD ini dokumen hidup, bukan spek beku.
- Saat build, agen **bertanya** ke Malik bila ada hal ambigu (bahasa non-teknis, jangan menebak).
- Jawaban Malik dimasukkan ke §19 sebagai amandemen bertanggal (`AMD-001`, …), tanda `[BREAKING]` bila membatalkan keputusan lama.
- §18 sumber kebenaran: **18A = keputusan Malik**, **18B = keputusan integrasi yang didelegasikan Malik (final)**, **18C = aturan lama yang tetap berlaku**. Semuanya terkunci; hanya berubah lewat amandemen.
- **Dilarang berasumsi.** Fakta yang belum ada diukur/diuji di fase yang ditentukan atau ditanyakan ke Malik; tidak boleh ditebak.
- Amandemen yang bertentangan menang; keputusan lama ditandai `SUPERSEDED`, tidak dihapus.
- Agen wajib menjalankan **Aturan Penutup Sesi** (§14).
- PRD menumpang di atas `00_PUSAT_PANDUAN/` (Pusat Panduan, `KONTEKS-AI.md`, `06-RENCANA-DJ-ENVIRONMENT.md`). Pemetaan ke Tahap 0–8 lama ada di §12.

## §01 Overview

**Satu library, banyak pintu, tanpa otak pusat.**

Library Malik adalah **folder yang mengenal dirinya sendiri** (`E:\MAIN\LIBRARY DJ` di HDD yang bisa dicolok ke laptop/PC mana saja). Semua aplikasi (`djlibandro` di HP, DJ Crate/Hub di PC, VirtualDJ) membaca dan menulis ke library yang **sama** lewat satu aturan bersama bernama **Library Spec v1** (§07). Lagu yang ditambah dari mana pun, lewat sumber apa pun (Soulseek, SoundCloud, browser, file manual), langsung tercatat dan terlihat di semua perangkat; begitu pula sebaliknya.

Analogi: **perpustakaan dengan buku catatan per petugas.** Tiap petugas (perangkat) menaruh buku langsung di rak yang sama dan menulis catatannya di buku catatannya sendiri. Semua petugas bisa membaca semua catatan, jadi tidak ada yang rebutan menulis di satu buku.

Alur umum (semua jalur bermuara ke rak yang sama):
`SoundCloud · Soulseek · browser · file manual` → **Library (HDD)** ⇄ `HP (Syncthing, salinan penuh)` · `Laptop/PC mana pun (HDD dicolok)` → `VirtualDJ 2026 + DDJ-FLX4`

## §02 Problem / Pain Points

- Aplikasi tersebar dan tidak saling bicara: `djlibandro` (HP), `DJ Crate` (PC, `.djcrate` dipindah **manual**), profil VDJ/djay, Soulseek manual.
- Lagu ditambah di satu tempat tidak terlihat di tempat lain; library harus dipindah-pindah.
- Konteks hilang antar sesi AI; agen menebak (bukti: 9 dokumen usang di `05-DOKUMEN-USANG.md`).
- Folder berantakan: unduhan tersebar, nama/tag tidak seragam, duplikat tak terdeteksi.
- SSD `D:` dijual → kode `DJLib` & `SCDL Exporter` hilang; ada salinan lama `C:\djlibandro` yang rawan salah buka.
- Lagu SoundCloud dengan link mati tidak punya jalan keluar (belum ada Soulseek).
- Masalah lain bisa muncul saat dipakai; jalur masuknya §10.

## §03 Goals (MVP)

- G1 **Colok HDD di PC/laptop mana pun → library langsung dipakai VirtualDJ**, lengkap dengan data yang sama (tanpa impor/pindah).
- G2 Lagu ditambah dari HP → muncul di PC/laptop, dan sebaliknya, otomatis (≤ 10 menit saat perangkat online).
- G3 Setiap sumber (Soulseek, SoundCloud, browser HP/PC, manual) **tercatat** di satu sejarah dan bisa dilihat dari semua perangkat.
- G4 Soulseek bisa dicari dan diunduh dari `djlibandro`.
- G5 0 file lagu terhapus/rusak/tertimpa; semua aman dengan backup dan karantina.
- G6 Satu `KONTEKS-AI.md` ≤ 25 KB yang selalu mutakhir; ikut tersimpan di HDD.
- G7 **Mudah dikembangkan**: aplikasi/fitur baru cukup patuh pada Library Spec (§10), tanpa memindah library.
- G8 `djlibandro` tetap berfungsi penuh tanpa PC/Hub (offline-first).

## §04 Non-Goals

- Tidak ada BPM & Key di `djlibandro`/Hub (VirtualDJ yang menganalisis).
- Tidak ada tema terang; tidak ada UI backup/restore manual baru di `djlibandro`.
- Tidak membangun ulang `DJLib` dan `SCDL Exporter` (diarsipkan).
- Tidak ada server cloud/akun berbayar.
- Tidak menulis ke database internal VirtualDJ/Rekordbox/Serato.
- Tidak mengonversi (transcode) audio; tidak menghapus file otomatis.
- Tidak mengunduh dari SoundCloud dengan menembus proteksi/ketentuan layanan; SoundCloud = tautan, kurasi, dan unduhan resmi/gerbang gratis lewat browser.
- Tidak mengerjakan `PadDeck`, `arm`, skill `semua` (hanya dicatat di konteks).
- Tidak mendukung macOS/iOS.
- Colok HDD langsung ke HP (USB-OTG) bukan MVP (B1, §17).

## §05 Stack

| Komponen | Pilihan | Alasan | Status keputusan |
|---|---|---|---|
| Library Spec | Markdown + JSON Schema + fixtures bersama | Kontrak tunggal semua aplikasi | TERKUNCI |
| `libcore-py` (PC) | Python 3.13, `mutagen`, `watchdog`, SQLite (cache lokal) | Sama bahasa dengan DJ Crate; Python 3.13 terpasang | TERKUNCI |
| `libcore-kt` (HP) | Modul Kotlin `:libcore` di `djlibandro`, Room v6 (cache lokal), tag lib diuji di spike T0 | Stack `djlibandro` tetap | TERKUNCI |
| DJ Hub Lite | PyInstaller `--onedir`, **portabel di HDD** (`_TOOLS\`) | Jalan di laptop mana pun tanpa instal | TERKUNCI |
| Desktop UI | DJ Crate mendapat tab "Hub" (pywebview, tidak dirusak) | Tidak membuat aplikasi ke-3 | TERKUNCI |
| Cek audio | `ffprobe`; duplikat: Chromaprint (`fpcalc`) | Validasi + deteksi duplikat beda format | TERKUNCI |
| Mesin Soulseek | `slskd` (binari Windows, bukan Docker) | REST API; ringan | TERKUNCI |
| Sinkron | Syncthing (PC) + Syncthing-Fork (Android) | P2P, delta per blok, tanpa server | TERKUNCI |
| Remote luar rumah | Tailscale (opsional, fase akhir) | Enkripsi tanpa buka port | TERKUNCI |
| Dokumen | Markdown + `build-konteks.py` + `cek-panduan.ps1` | Satu file konteks | TERKUNCI |

## §06 Target Environment

| Hal | Nilai (sumber `KONTEKS-AI.md` 2026-12-17) |
|---|---|
| PC | Windows, RTX 3050 6 GB, 12 GB RAM |
| Drive | `E:` HDD Seagate 500 GB **exFAT** (sisa ±374 GB; **Library**) · `C:` SSD 512 GB (sisa ±164 GB; kode & backup kecil) · `J:` USB 124 GB (`PIONEER`, `VirtualDJ`) · `D:` dijual |
| HP | Poco X8 Pro (Android 16/API 36, 120 Hz, 12 GB RAM, HyperOS); J7 Prime pensiun |
| Controller | DDJ-FLX4; Launchpad Mini MK1 |
| DJ software | VirtualDJ 2026 (b9644), Rekordbox 7.2.19, djay Pro, Serato 4.0.8 |
| Alat dev | Antigravity, Git 2.55, Python 3.13.18, Node 24, JDK 17, Rust 1.98, PS 5.1, adb (belum di PATH) |

**Diukur di P1 dan dicatat sebagai fakta sebelum dipakai (bukan asumsi):** `E:` internal atau eksternal USB · sisa ruang HP · ukuran total library · OS dan izin instal di laptop kedua · lokasi database VirtualDJ (diuji di V0).

## §07 Library Spec v1 (Data / Interop) — INTI PRD

Semua aplikasi **wajib** mengikuti spec ini. Spec hidup di `00_PUSAT_PANDUAN\spec\` (aturan + JSON Schema + `fixtures\`) dan diuji identik di Python dan Kotlin (§10).

**S1 Akar & penanda.** Library dikenali dari file `.djlib/library.json` di akarnya: `{library_id (UUID), spec: 1, created}`. Aplikasi mencari akar dengan memindai semua drive (PC) atau folder yang dipilih (HP); **huruf drive tidak dipakai**. Semua path di data = **relatif ke akar**, pemisah `/`.

**S2 Susunan folder.** Folder buatan Malik **tidak diubah**. Tambahan berawalan `_`:

| Folder | Peran | Sinkron ke HP? |
|---|---|---|
| `FILE LAGU\` (dan folder lama lain) | Audio final | Ya |
| `_MASUK\{soulseek,browser,manual}` | Pintu untuk file dari luar aplikasi (browser, slskd, manual); diproses Hub lalu masuk `FILE LAGU\_BARU` (AMD-007) | Tidak |
| `_KARANTINA\{duplikat,rusak,dihapus}` | Tempat aman; tidak pernah dikosongkan otomatis | Ya |
| `_HUB\events\<device_id>.jsonl` | Catatan per perangkat (S5) | Ya |
| `_HUB\{devices.json,permintaan\,log\}` | Daftar perangkat, permintaan unduh, log | Ya |
| `_HUB\config\` | `scope.json` cakupan katalog (AMD-007) | Ya |
| `_STEMS\` | File `.vdjstems` (turunan lagu, bukan lagu; AMD-010); tidak di-backup | Tidak |
| `_CRATES\` (+ `m3u8\`) | Ekspor crate Hub satu arah (`.vdjfolder`, `.m3u8`, `Siapkan Stems.m3u8`; AMD-020/021); tidak di-backup | **Tidak** (dikecualikan) |
| `*.serato-stems` (di mana pun) | Turunan lagu milik Serato (AMD-012); tidak dikatalog/diubah | **Tidak** (dikecualikan) |
| `_TOOLS\` | Hub Lite portabel, Syncthing portabel, `KONTEKS-AI.md` salinan | Tidak |
| `VirtualDJ\` (jika ada di akar) | Database VDJ milik VirtualDJ | **Tidak** (dikecualikan) |

**S3 Identitas lagu.** Lagu baru: ID (UUID) ditulis ke tag file (`TXXX:DJHUB_ID` / Vorbis `DJHUB_ID`) oleh penulisnya. **Lagu lama tidak diubah**: identitasnya = payload-hash bertanda versi (SHA-256 atas byte payload audio, identik di Python dan Kotlin; AMD-009) yang dicatat di event; stempel tag pada file lama hanya bila Malik menyetujui (setelah backup).

**S4 Penamaan.** `Artis - Judul (Mix).ext`; karakter terlarang diganti; maks 150 karakter; bentrok nama → tambah ` [6-hash]`; **tidak pernah menimpa file.** Tanpa folder per-genre (pengelompokan lewat MyTag/crate).

**S5 Catatan peristiwa (event log).** Tiap perangkat memiliki **satu file** `_HUB/events/<device_id>.jsonl` dan hanya perangkat itu yang menambah baris (tidak pernah mengubah/menghapus baris). Dengan begitu tidak ada konflik file saat sinkron. Satu baris: `{v:1, id:<ULID>, ts:<hybrid-clock>, dev, type, ...}`.

| type | Isi | Aturan gabung |
|---|---|---|
| `track.added` | `id, path, audio_hash, source{type: soulseek\|soundcloud\|browser\|phone\|manual, url?}, tags` | Tambah |
| `track.tagged` | `id, field (GENRE/ENERGY/VOCAL/STATUS/…), value` | Terbaru menang per-field (`ts`, seri → `dev`) |
| `track.moved` | `id, from, to` | Terbaru menang |
| `track.removed` | `id` | Soft delete: file ke `_KARANTINA\dihapus` |
| `source.linked` | `id/url, soundcloud_url, link_status` | Tambah |
| `crate.set` / `crate.add` / `crate.remove` | `crate_id, name, track_id` | Himpunan: add menang atas remove bersamaan |
| `dup.suspected` | `ids[], reason` | Ditandai; keputusan di Malik |
| `download.requested` | `query/user/file, requested_by` | Dikerjakan host Soulseek saat online |
| `download.done` / `download.failed` | `request_id, path/err` | Tambah |

**S6 Cache katalog.** Tiap perangkat menyimpan `catalog` **lokal** (PC: `%LOCALAPPDATA%\djhub\<library_id>\catalog.db`; HP: Room) yang dibangun dari file + event. Cache **tidak disinkron** (SQLite di folder sinkron bisa rusak) dan **selalu bisa dibangun ulang**.

**S7 Aturan tulis aman.** Tidak ada overwrite; tidak ada hapus permanen; hapus = `track.removed` + pindah ke karantina; Syncthing diset versioning (Staggered) di semua perangkat; tulis file ke nama sementara lalu rename (atomik); jangan ubah file yang sedang dibuka.

**S8 MyTag & ekspor.** MyTag = field `GENRE · ENERGY · VOCAL · STATUS` (tanpa BPM/Key). Penulis (PC, dan HP bila T0 lulus) menulis MyTag ke tag file yang dibaca VirtualDJ; pemetaan kolom final di spike V0 (→ AMD). Crate diekspor ke M3U8/`.vdjfolder` berpath relatif.

**S9 Waktu.** `ts` memakai hybrid logical clock agar jam HP/laptop yang melenceng tidak merusak urutan.

## §08 Design System

- `djlibandro` & DJ Crate: **Apple Music dark** (`#000000`, `#1D1D1F`, `#F5F5F7`, aksen `#FA243C`), dark only.
- UI Inggris; pesan error ramah, tanpa stack trace.
- Layar baru wajib memakai komponen & token yang ada (`TrackRow`, token gerak 120 Hz v1.6.4); 0 gaya baru.
- Skill desain Antigravity (impeccable, anti-slop, dll.) dipakai untuk file UI.

## §09 Core Features (MVP)

**F1 Pusat Panduan + `KONTEKS-AI.md` tunggal** (P0). Lihat §16. Otomatis disusun; salinannya ikut ditaruh di `_TOOLS\` HDD agar AI di laptop mana pun ikut tahu.

**F2 Library Spec + libcore** (P1–P3). Kontrak §07 + dua pustaka (`libcore-py`, `libcore-kt`) + uji kesesuaian bersama. Output: aplikasi mana pun yang memakai libcore otomatis patuh.

**F3 DJ Hub Lite (portabel di HDD)** (P2). Dijalankan dari HDD di Windows mana pun, tanpa instal. Tugas: (a) **adopsi** library lama baca-saja (hash audio, katalog, tanpa mengubah file; library asli baru diadopsi setelah Malik bilang "FILE LAGU siap", AMD-008/009); (b) pantau `_MASUK` → cek `ffprobe` → tunggu file selesai disalin → baca tag → beri nama sesuai S4 → pindah ke `FILE LAGU\_BARU` (AMD-007/008) → `track.added`; (c) **Reconciler**: bangun cache dari semua event, deteksi duplikat (`dup.suspected`), tidak menghapus apa pun; (d) terapkan MyTag ke tag file bila perlu; (e) ekspor crate ke VDJ. Mode **dry-run** wajib ada dan jadi default sampai Malik menyalakan mode nyata.

**F4 djlibandro: Local Library + Add Track** (P3). Layar **Local Library** (baca file lewat MediaStore `READ_MEDIA_AUDIO`, putar dengan Media3, tampil tag, beri MyTag/crate). Cara menambah track dari HP, semuanya menulis `track.added` dan menaruh file langsung di `FILE LAGU\_BARU` (nama & ID sesuai spec):

| Sumber | Cara |
|---|---|
| File audio hasil unduhan browser HP | Pantau folder Downloads (izin dipilih Malik) → salin ke library |
| Soulseek | Cari (live) → "Download" = `download.requested`; host mengerjakan |
| SoundCloud | Simpan tautan + MyTag (`source.linked`), tanpa audio; unduh lewat gerbang gratis di browser → jalur di atas |
| Lagu sudah ada | Beri MyTag/crate (`track.tagged`, `crate.*`) |

**F5 Sinkron semua perangkat** (P4). Syncthing, **semua perangkat Kirim+Terima** untuk folder library; HP menyalin semua lagu (gerbang ruang, §11/§17). Aturan: pengecualian VirtualDJ DB, `_TOOLS`, `_MASUK`, `_STEMS`, `_CRATES`, `*.serato-stems` di HP; versioning aktif; DJ Hub menampilkan "terakhir sinkron". Tanpa laptop ber-Syncthing yang online, perubahan HP menunggu (tidak hilang).

**F6 Soulseek di djlibandro** (P5). Host = PC rumah menjalankan `slskd`; HP memakai API-nya saat terjangkau (LAN, atau Tailscale nanti) untuk **mencari**; **unduhan** lewat `download.requested` sehingga tetap jalan walau HP tidak terhubung saat file selesai. Hasil mendarat di `_MASUK\soulseek` lalu masuk library oleh Hub. Pintasan "Find on Soulseek" di lagu SoundCloud yang link-nya mati (kueri `artis judul`). Token API disimpan terenkripsi di HP, tidak di git. Tanpa host terjangkau → pesan ramah, sisa aplikasi normal.

**F7 VirtualDJ** (P6). VDJ membuka `FILE LAGU` apa adanya dari drive mana pun; MyTag terbaca dari tag file; crate dari ekspor; database VDJ dibiarkan hidup di HDD (ikut terbawa, tidak disinkron). Isi profil `vdj-profile` tidak diubah. Stem: Malik mengatur `stemsSavedFolder` ke `_STEMS`; Hub membuat M3U "Siapkan Stems"; penyiapan massal ditahan sampai susunan `FILE LAGU` final (AMD-010). Tes fisik FLX4 tugas Malik.

**F8 Jalur SoundCloud & Dasbor** (P7). Browser PC diatur mengunduh ke `_MASUK\browser`; DJ Crate "Open all links" tetap; tab Hub menampilkan: antrean masuk, karantina/duplikat, status sinkron, kesehatan HDD, 20 event terakhir, daftar perangkat, "stems siap X/Y".

## §10 Feature Request / Extensibility Hooks

- **Cara menambah aplikasi/fitur baru:** (1) pakai `libcore` (py/kt) atau patuhi spec §07; (2) lulus uji kesesuaian (`spec\fixtures`); (3) daftar di `devices.json`. Tidak perlu mengubah library atau aplikasi lain.
- Skema event berversi (`v`); tipe event baru boleh ditambah, pembaca lama **mengabaikan** tipe yang tidak dikenal.
- Hub berbentuk plugin: tahap `ingest/` (validate → tag → name → place), `exporters/` (vdj, m3u8, rekordbox-xml kelak), `sources/` (soulseek, soundcloud, browser, phone).
- `Ctrl+Shift+F` (DJ Crate) dan tombol di Settings HP menulis `_HUB/permintaan-fitur.jsonl`; agen membaca di awal sesi.
- Perubahan spec = amandemen + naikkan `spec`; uji kesesuaian harus lulus di kedua pustaka.

## §11 Out-of-the-box Risk / Spike (GERBANG KERAS)

| ID | Yang harus dibuktikan | Spike (harus lulus sebelum fase terkait) |
|---|---|---|
| **H0** | Library di `E:` (exFAT, mungkin USB) aman dipakai harian | P1: uji baca/tulis 10 GB, cek kesehatan disk, aturan eject aman; **backup penuh terverifikasi (hash)** ke lokasi kedua; tanpa ini P2 tidak jalan |
| **T0** | HP bisa **menulis tag** MP3/FLAC/M4A tanpa merusak file | Uji ≥ 30 file di salinan (putar di VDJ + `ffprobe` sebelum/sesudah). Gagal → HP hanya menulis event; PC yang menerapkan tag (AMD) |
| **Y0** | HyperOS tidak mematikan Syncthing-Fork | Sinkron 1 GB semalam; ikuti panduan baterai/autostart di Settings |
| **Y1** | Alur "HDD pindah ke laptop lain" mulus | Uji di laptop kedua: huruf drive berbeda, Syncthing/Hub Lite portabel, library terbaca, event sinkron ke HP. Aturan final: huruf drive HDD dipatok `E:` di setiap mesin Windows lewat Disk Management; spike hanya memverifikasi. Gagal → AMD |
| **S0** | HP bisa mencari lewat `slskd` di PC & 1 lagu mendarat di `_MASUK\soulseek` | Skrip PC memanggil API `slskd`, lalu uji dari HP lewat Wi-Fi rumah |
| **V0** | VDJ membaca tag/crate Hub tanpa merusak data VDJ; lokasi database VDJ di drive | Pada **salinan** (≥ 20 lagu): tulis tag + M3U8, buka di VDJ; cadangkan folder VDJ dulu |
| **V1** | Penamaan file stem VDJ dan ketahanannya setelah lagu dipindah | Pada salinan: buat stem, pindahkan lagu, cek VDJ masih memakainya |

Urutan gerbang: **H0 → P2**, **T0 → P3 (penulisan tag)**, **Y0 + Y1 → P4**, **S0 → P5**, **V0 + V1 → P6**.

## §12 Build Order

Serial per fase; satu fase = satu atau lebih sesi Antigravity; selesai dengan bukti + Aturan Penutup Sesi.

| Fase | Isi | Gerbang masuk | Kriteria lulus | Tahap lama |
|---|---|---|---|---|
| **P0 Dokumentasi & Struktur** | Pusat Panduan jadi repo git; `KONTEKS-AI.md` v2 + skrip; `AGENTS.md` per repo; usulan perbaikan 9 dokumen usang (izin per item); arsipkan `DJLib`/`SCDL` di dokumen | PRD ini | `cek-panduan.ps1` 0 basi/0 hilang, 0 rahasia, 0 file terhapus; AI baru menjawab ≥ 9/10 soal uji konteks | 0 |
| **P1 Inventaris, Backup, Kontrak** | Pindai `E:\MAIN\LIBRARY DJ` baca-saja; ukur; H0; backup; tulis **Library Spec v1** + schema + fixtures; buat penanda `.djlib/library.json` | P0 | Laporan inventaris; H0 lulus; backup ter-hash; spec disetujui Malik | 1 |
| **P2 libcore-py + DJ Hub Lite** | Adopsi (diuji hanya di `C:\dj-test`, AMD-008), payload-hash (AMD-009), event log, watcher `_MASUK`, Reconciler, dry-run→nyata, paket portabel di `_TOOLS` | P1 | 200 file uji di salinan: 0 hilang/0 tertimpa, duplikat benar ≥ 98 %, 100 % tercatat; tes unit & kesesuaian hijau | 4 |
| **P3 libcore-kt + djlibandro Local Library** | Modul `:libcore`, Room v6 (migrasi non-destruktif + tes), Local Library, alur Add Track, event writer | P2 + T0 | Uji kesesuaian Kotlin = Python; tes unit hijau; tes fisik Poco | — |
| **P4 Sinkron semua perangkat** | Syncthing 2 arah, versioning, pengecualian; Y0, Y1; laptop kedua | P3 + Y0 + Y1 + ruang HP cukup | Tambah di HP → muncul di PC (≤ 10 mnt) dan sebaliknya; HDD dicolok di laptop kedua: library & event utuh | 5 |
| **P5 Soulseek** | `slskd`; S0; layar Soulseek; `download.requested` | P4 + S0 | 1 lagu: cari di HP → unduh → masuk library → muncul di semua perangkat | 2 |
| **P6 VirtualDJ** | V0; ekspor tag/crate; panduan | P4 + V0 + V1 | VDJ di laptop kedua menampilkan lagu + MyTag + crate dari library, 0 kerusakan | 6 |
| **P7 Sumber SoundCloud & Dasbor** | Browser→`_MASUK\browser` (PC) & Downloads (HP); tautan SoundCloud↔katalog; tab Hub | P4 | Lagu uji dari tiap sumber tercatat & terlihat di semua perangkat | 3 |
| **P8 Uji Penuh & Rutinitas** | E2E 4 sumber × 3 perangkat; panduan harian; rilis `djlibandro` | P5–P7 | 0 file rusak/hilang; checklist mingguan jalan | 7–8 |

Pekerjaan paralel aman: dokumentasi P0 dengan pengumpulan data baca-saja P1.

**Status gerbang terkini (2026-12-17, jujur; `belum diuji` ≠ lulus):**

| Gerbang / uji | Status | Dasar |
|---|---|---|
| P0–P5 | Lulus (P4 hanya untuk PC utama ⇄ Poco X8 Pro, 409/409 SHA-256 cocok) | Laporan `laporan\P1..P5`, `T0-spike-tag.md`, AMD-015/016 |
| **Y0** (Syncthing 1 GB semalam di HyperOS) | **Tertunda, `belum diuji`** (dijadwalkan ulang oleh Malik nanti) | AMD-016 |
| **Y1** (HDD dicolok ke laptop kedua) | **Tertunda, `belum diuji`** (belum ada laptop kedua) | AMD-015 |
| P6 V0 (tag + crate di VirtualDJ, PC utama) | Lulus | AMD-019/020/021 |
| P6 V1 (stem + pindah lagu) | Lulus (PC utama, satu drive) | AMD-022 |
| **P6 DDJ-FLX4** (tes fisik kontroler) | **Ditunda oleh Malik, `belum diuji`** (digabung dengan semua tes fisik di akhir proyek) | AMD-018, AMD-021 |
| **P6 laptop kedua** | **`belum diuji`** | AMD-015, AMD-018 |
| P7 (SoundCloud + dasbor) | **Lulus uji nonfisik** (PC utama ⇄ Poco: browser PC, Download HP, link SoundCloud tercatat & terlihat di semua perangkat); langkah tangan Malik di checklist akhir | AMD-023, `laporan\P7-soundcloud-dasbor.md` |
| P8 | **LULUS nonfisik** (2026-12-18): E2E 5 sumber PC⇄Poco, audit 194 file 0 rusak/hilang, cek mingguan jalan (backup 513/513), rilis `djlibandro` 1.8.0 b31 terpasang (1.770 lagu utuh); tes fisik & laptop kedua dilewati atas keputusan Malik | `laporan\P8-uji-penuh-rutinitas.md` |

Fase P6 belum dinyatakan lulus sampai tes fisik FLX4 terbukti di PC utama (AMD-018); V0 dan V1 sudah lulus.

## §13 Estimate

±6–8 minggu, 1 orang + agen AI. P0 2–3 hr · P1 3 hr · P2 8–10 hr · P3 7–10 hr · P4 5–7 hr · P5 5–7 hr · P6 5–7 hr · P7 3–4 hr · P8 3 hr. Waktu tes fisik Malik (HP, laptop kedua, FLX4) tidak dihitung.

---

## §14 Aturan Kerja Agen

1. Baca dulu `KONTEKS-AI.md`, lalu PRD ini, lalu `ACUAN.md` repo yang disentuh.
2. Satu fase per sesi; patuhi gerbang §11/§12; jangan loncat fase.
3. **Dilarang**: hapus/timpa file lagu atau data pengguna, `fallbackToDestructiveMigration`, force-push, menulis rahasia (password/API key/keystore/token) ke dokumen atau git, mengubah folder buatan Malik di `E:\MAIN\LIBRARY DJ`, menaruh SQLite di folder yang disinkron.
4. Memindah/mengganti nama/mengarsip folder lama: **izin Malik per item**, selalu ke `_ARSIP`, tidak menghapus.
5. Ambigu atau fakta belum ada → ukur/uji sesuai fase, atau STOP dan tanya Malik (non-teknis). Jangan menebak. Semua keputusan §18 final.
6. Bukti sebelum klaim selesai: tampilkan hasil tes/perintah nyata; tulis `BELUM DIKETAHUI` bila tak ada sumber.
7. Migrasi Room eksplisit dan non-destruktif, dengan tes migrasi.
8. **Aturan Penutup Sesi:** (1) perbarui `KONTEKS-AI.md` + tanggal; (2) 1 baris baru di `CATATAN-SESI.md`; (3) perbarui `02-APP-*.md` + `ACUAN.md`/`CHANGELOG.md` repo; (4) jalankan `cek-panduan.ps1` & lampirkan hasil; (5) catat path baru di `00-MULAI-DI-SINI.md`; (6) jalankan `build-konteks.py` dan salin hasil ke `_TOOLS\` di HDD.
9. Salinan lama `C:\djlibandro` jangan dipakai; kerja hanya di `C:\08_VIBECODE_PROJECT\djlibandro`.

## §15 Struktur Folder Target (Diperbarui AMD-011 — Satu Repo Monorepo)

```
C:\08_VIBECODE_PROJECT\djlibandro\           (SATU folder, SATU repo git)
  AGENTS.md            <- aturan induk monorepo (<= 40 baris)
  app\                 <- aplikasi Android djlibandro
  desktop\             <- aplikasi desktop DJ Crate
  hub\                 <- libcore-py + DJ Hub Lite (dulu dj-hub)         [AGENTS.md]
  vdj-profile\         <- profil VirtualDJ & djay FLX4 (dulu rekorbox to virtual dj) [AGENTS.md]
  00_PUSAT_PANDUAN\    <- panduan, PRD, kartu, spec, laporan
      KONTEKS-AI.md    <- FILE TUNGGAL (hasil build, jangan edit tangan)
      kartu\           <- sumber: 1 kartu .md per komponen (dengan alias nama lama)
      spec\            <- Library Spec v1 + schema + fixtures
      PRD\dj-environment-prd.md
      laporan\         <- laporan P1, P2, dst.
      01..08, CATATAN-SESI.md, cek-panduan.ps1, build-konteks.py

C:\08_VIBECODE_PROJECT\_ARSIP\               (di luar repo; tujuan pemindahan aman, tanpa penghapusan)

E:\MAIN\LIBRARY DJ\                          (library, HDD portabel, AMD-006)
  .djlib\library.json
  FILE LAGU\ · HIPHOP SERATO\ · ARTWORK\ · FILE BACKUP LIBRARY\ · Recording\ · Sampler\   (milik Malik, tidak diubah)
  FILE LAGU\_BARU\ (lagu baru dari Hub/aplikasi, AMD-007/008)   _STEMS\ (AMD-010)   _CRATES\ (+ m3u8\, AMD-020/021; tidak disinkron/backup)
  _MASUK\{soulseek,browser,manual}   _KARANTINA\{duplikat,rusak,dihapus}
  _HUB\{events,permintaan,log,config\scope.json}, devices.json   _TOOLS\ (Hub Lite, fpcalc, KONTEKS-AI.md)

HP: Music/DJLIB   (salinan penuh via Syncthing, dua arah)
Lokal tiap PC: %LOCALAPPDATA%\djhub\<library_id>\catalog.db  (cache, tidak disinkron)
C:\backup\audio\ & C:\backup\konsolidasi\ : cadangan terverifikasi SHA-256
```

Catatan: `E:` exFAT tanpa jurnal; cabut paksa bisa merusak. Wajib eject aman.

## §16 Spesifikasi File Konteks Tunggal (`KONTEKS-AI.md` v2)

Tujuan: satu file ditempel/diunggah ke AI mana pun (Claude, Gemini, Antigravity) dan AI langsung paham semua aplikasi.
- Ukuran ≤ 25 KB (±6 ribu token).
- Urutan baku: 1 Cara memakai · 2 Siapa Malik & aturan komunikasi · 3 Aturan lintas proyek · 4 Peta arsitektur & ringkasan Library Spec · 5 Tabel aplikasi (nama, path, repo, versi, status, perintah build/test) · 6 Path penting (tanpa rahasia) · 7 Perangkat & jaringan · 8 Keputusan terkunci (bernomor) · 9 Pekerjaan berjalan & fase aktif · 10 Pertanyaan terbuka · 11 Riwayat 10 sesi terakhir.
- Header mesin-baca: `schema: 2`, `generated`, `repo_heads: {...}`.
- **Dibangun** oleh `build-konteks.py` dari `kartu/*.md` + `CATATAN-SESI.md`; versi/commit diambil dari `git`.
- `cek-panduan.ps1` diperluas: gagal bila (a) `generated` lebih lama dari commit terakhir repo mana pun, (b) ada kata kunci rahasia, (c) path di file tak ada di disk, (d) ukuran > batas.
- Tiap repo mendapat `AGENTS.md` pendek (≤ 40 baris) yang menunjuk ke file ini (+ `GEMINI.md`/`CLAUDE.md` bila alat memerlukan; diverifikasi di P0).
- Salinan otomatis di `E:\MAIN\LIBRARY DJ\_TOOLS\KONTEKS-AI.md`.
- Bahasa Indonesia santai; istilah teknis diberi arti; tabel pendek.

## §17 Risiko & Hal Terbuka

| No | Risiko / Terbuka | Penanganan |
|---|---|---|
| R1 | **Satu salinan audio** di HDD tunggal | H0 + aturan backup T3; event log & spec sudah ganda (HP + `C:\backup`) |
| R2 | exFAT tanpa jurnal | Eject aman; cek disk berkala |
| R3 | Banyak penulis → duplikat/bentrok | Log per perangkat, nama tak pernah menimpa, Reconciler hanya menandai |
| R4 | Penghapusan ikut tersebar lewat sinkron | Hapus = karantina + Syncthing versioning |
| R5 | Ruang HP untuk salinan penuh | Diukur di P1. Aturan final: bila sisa ruang HP < ukuran library + 20 % → HP menyalin hanya crate yang dipilih Malik (otomatis, tanpa amandemen baru) |
| R6 | HyperOS mematikan Syncthing-Fork | Y0 |
| R7 | Laptop tamu tak boleh instal Syncthing | Perubahan HP menunggu; Hub Lite portabel; B1 (OTG) |
| R8 | Tulis tag di HP merusak file | T0; fallback event + PC |
| R9 | Database VDJ ikut tersinkron lalu bentrok | Dikecualikan dari sinkron |
| R10 | Token API & HTTP LAN | Bearer token terenkripsi; hanya IP privat; Tailscale untuk luar rumah |
| R11 | Soulseek: hak cipta & etika berbagi | Pemakaian pribadi, tanggung jawab Malik; konfigurasi berbagi minimal |
| R12 | Cold start `djlibandro` sudah naik (263 ms vs 212 ms) | Layar baru dimuat lazy; ukur ulang tiap rilis |
| T1 | Diputuskan: `PadDeck` di luar PRD (hanya dicatat di konteks) | Selesai |
| T2 | Diputuskan: Rekordbox di luar MVP | Selesai |
| T3 | Diputuskan: backup audio wajib ada sebelum P2. Ukuran library diukur di P1. Bila ≤ sisa `C:` dikurangi 30 GB → salin tambah-saja (`robocopy /E`, tanpa `/MIR`/`/PURGE`) ke `C:\backup\audio`. Bila lebih besar → drive kedua wajib disiapkan Malik sebagai syarat gerbang H0 | Aturan final |
| B1 | Backlog: HDD langsung ke HP via USB-OTG (SAF) | Setelah MVP |
| B2 | Backlog: impor crate buatan Malik dari VirtualDJ ke Hub (VDJ -> Hub) | Setelah MVP (AMD-021) |

---

## §18 Decisions

### 18A — DIKUNCI MALIK (agen tidak boleh mengubah)
1. Library = **isi HDD** `E:\MAIN\LIBRARY DJ`; HDD bisa dicolok ke laptop/PC mana pun dan library tetap sama.
2. `E:\MAIN\LIBRARY DJ` adalah struktur buatan Malik; isi lama tidak diubah/dipindah agen.
3. **Semua perangkat setara** dan menaruh lagu **langsung** ke library.
4. Dari sumber apa pun (Soulseek, SoundCloud, browser, manual, dari HP atau laptop) semuanya **tercatat** dan **bisa diakses** di HP dan laptop, dua arah.
5. Mengembangkan isi library tidak boleh mengharuskan pindah-pindah file.
6. Semua data lagu dan zona kerja di HDD (`E:`).
7. Semua lagu disalin ke HP; bila ruang HP tidak cukup berlaku aturan §17-R5.
8. Soulseek dicari dan diunduh dari dalam `djlibandro`.
9. Terintegrasi ke VirtualDJ.
10. Dokumentasi menyeluruh dan perapian struktur adalah langkah pertama (P0); satu file konteks AI yang selalu diperbarui.
11. Malik mendelegasikan keputusan integrasi (18B) ke Claude dan menyatakan semuanya final tanpa asumsi (AMD-004).

### 18B — KEPUTUSAN INTEGRASI (didelegasikan Malik, FINAL)
| No | Keputusan | Alasan singkat | Status |
|---|---|---|---|
| U1 | Tanpa otak pusat: log event per perangkat + cache lokal (tanpa SQLite bersama) | Menghindari konflik & kerusakan saat sinkron | FINAL |
| U2 | Library Spec v1 + `libcore` Python & Kotlin + uji kesesuaian bersama | Kontrak tunggal agar mudah dikembangkan | FINAL |
| U3 | DJ Hub Lite portabel di `_TOOLS\` HDD (jalan di laptop mana pun tanpa instal) | Library terbawa lengkap dengan alatnya | FINAL |
| U4 | Lagu lama tidak diubah; identitas pakai hash audio; stempel ID opsional setelah izin & backup | Melindungi ±7 GiB file lama (terukur di P1) | FINAL |
| U5 | HP ikut menulis tag file (spike T0); gagal → event saja | Semua perangkat benar-benar setara | FINAL |
| U6 | Host Soulseek = PC rumah (`slskd`); HP mencari live, unduh lewat permintaan | Tetap jalan walau HP tak terhubung | FINAL |
| U7 | Syncthing semua perangkat dua arah, versioning aktif, huruf drive HDD dipatok `E:` di semua mesin Windows (Y1 memverifikasi) | Sederhana; teruji di laptop kedua | FINAL |
| U8 | Tanpa hapus otomatis; hapus = karantina; duplikat hanya ditandai | Aman dari kesalahan | FINAL |
| U9 | Penamaan `Artis - Judul (Mix).ext`, tanpa folder per-genre | Stabil saat tag berubah | FINAL |
| U10 | Tanpa transcode; format asli dipertahankan | Kualitas | FINAL |
| U11 | Database VDJ tidak disentuh dan tidak disinkron | Mencegah bentrok & kerusakan | FINAL |
| U12 | `DJLib` & `SCDL Exporter` diarsipkan | Kode hilang; peran digantikan | FINAL |
| U13 | Rekordbox/Serato/djay di luar MVP | Fokus VDJ | FINAL |
| U14 | HTTP LAN + bearer token (IP privat saja); Tailscale untuk luar rumah (fase akhir) | Sederhana & aman cukup di rumah | FINAL |
| U15 | `djlibandro` penuh fungsi tanpa Hub; unduhan SoundCloud = tautan/gerbang gratis via browser, bukan menembus proteksi | Offline-first & patuh ketentuan layanan | FINAL |

### 18C — ATURAN LAMA YANG TETAP BERLAKU
1. Dark mode only (palet Apple Music); UI Inggris, dokumen Indonesia; pesan error ramah.
2. Tanpa BPM & Key di `djlibandro`/Hub; tag bawaan file dibiarkan.
3. Tanpa UI backup/restore manual baru di `djlibandro`; backup OS tetap.
4. Room v5→v6 eksplisit, non-destruktif, ada tes migrasi; dilarang `fallbackToDestructiveMigration`.
5. `PlaybackService` `exported=false` (DR-001) tetap.
6. Target HP aktif Poco X8 Pro (janky < 1 %, p95 ≤ 11 ms); J7 Prime pensiun.
7. Profil `vdj-profile` (dulu `rekorbox to virtual dj`) dan mapper pabrik FLX4 tidak diubah; `.djcrate` v1 & DJ Crate 0.1.0 tidak dirusak.
8. Salinan lama `C:\djlibandro` = arsip, dilarang dipakai.
9. Dilarang force-push; dilarang rahasia di dokumen/git; bukti sebelum klaim selesai.
10. Backup penuh terverifikasi sebelum P2 dan sebelum tiap migrasi data.
11. GitHub Release `v1.6.4` `djlibandro` menunggu izin Malik.

## §19 Amendment Log

Catatan penomoran (2026-12-17): tiap nomor AMD dipakai **satu kali**. `AMD-012` = `*.serato-stems`; konsolidasi V0 yang sempat ingin dicatat sebagai `AMD-012` sudah dicatat sebagai **`AMD-021`**. Rujukan "AMD-012" untuk V0 di dokumen mana pun berarti `AMD-021`. Nomor baru selalu = nomor terakhir + 1.

| ID | Date | Summary | Breaking? |
|----|------|---------|-----------|
| AMD-001 | 2026-12-17 | Wawancara awal: semua di hardisk (`E:`); Soulseek = saran Claude; sinkron semua lagu | Tidak |
| AMD-002 | 2026-12-17 | Malik menegaskan `E:\LIBRARY DJ` adalah struktur buatannya; isi lama tidak diubah; folder baru hanya berawalan `_` | Tidak |
| AMD-003 | 2026-12-17 | Malik menolak desain "PC pemilik tunggal, HP hanya menerima". Diganti arsitektur **library portabel, semua perangkat setara dan menulis langsung, semua sumber tercatat dan terlihat di semua perangkat**. Library Spec v1 menjadi inti. Keputusan v1.0 yang `SUPERSEDED`: #11 (catalog.db tunggal), #12 (Hub satu-satunya penulis), #13 (HP Receive Only), #17 (HP hanya remote, sebagian), #23 (Syncthing kirim-saja/terima-saja), #26 (event hanya dari HP). Pembagian keputusan baru: 18A dikunci Malik, 18B usulan Claude menunggu persetujuan | **Ya** |
| AMD-004 | 2026-12-17 | Malik mendelegasikan semua keputusan integrasi ke Claude dan melarang asumsi. Usulan U1–U15 menjadi FINAL (18B). Item terbuka T1–T3, R5 dan pilihan huruf drive (Y1) diputuskan sebagai aturan tegas. Fakta yang belum ada diukur di P1/spike, bukan ditebak | Tidak |
| AMD-005 | 2026-12-17 | Malik menyerahkan pilihan ke Claude: folder tambahan (`_MASUK`, `_KARANTINA`, `_HUB`, `_TOOLS`) ditaruh **di dalam** `E:\LIBRARY DJ` agar library mandiri dan ikut terbawa saat HDD dicolok ke laptop lain. Folder buatan Malik tidak diubah | Tidak |
| AMD-006 | 2026-12-17 | Malik memindahkan library ke `E:\MAIN\LIBRARY DJ` (fakta teramati 2026-12-17). Akar library = folder itu. Aturan "folder buatan Malik tidak diubah" dan "folder tambahan berawalan `_` ditaruh di dalam akar library" tetap. | Tidak |
| AMD-007 | 2026-12-17 | Menetapkan `_HUB\config\scope.json` (folder `_HUB\config\` ikut sinkron) untuk cakupan katalog: include `["FILE LAGU", "HIPHOP SERATO"]`, exclude `["Sampler", "Recording", "ARTWORK", "FILE BACKUP LIBRARY", "test bajakan terbaik"]`, `place_dir: "FILE LAGU/_BARU"`. Ditambahkan ke `spec.md` S2. | Tidak |
| AMD-008 | 2026-12-17 | Malik membangun ulang isi `FILE LAGU` sendiri. Hub tidak pernah mengganti nama/memindah/merapikan file milik Malik. Hash sama di path baru = `track.moved`. File hilang dari scope = tandai `missing` di cache lokal saja tanpa event/aksi otomatis. Lagu baru dari aplikasi mendarat di `FILE LAGU\_BARU\` (`scope.json: place_dir`). Adopsi library asli ditunda sampai Malik menyatakan siap; di P2 adopsi hanya diuji di `C:\dj-test`. Ditambahkan perintah `hub backup-audio` (`robocopy /E`, dilarang `/MIR` & `/PURGE`, + verifikasi SHA-256). | Tidak |
| AMD-009 | 2026-12-17 | Identitas lagu memakai satu payload-hash bertanda versi (SHA-256 atas byte payload audio), identik di Python dan Kotlin, karena HP tanpa ffmpeg; perbarui spec S3 + fixtures. Urutan: spec, fixtures, dan sisi Python wajib lulus **sebelum adopsi library asli**; sisi Kotlin di awal P3. | Tidak |
| AMD-010 | 2026-12-17 | Stem: `.vdjstems` = turunan lagu; disimpan di `_STEMS` lewat `stemsSavedFolder` (diatur Malik); tidak disinkron/backup; dasbor "stems siap X/Y" + M3U "Siapkan Stems"; stem massal ditahan sampai susunan `FILE LAGU` final. Spike V1 jadi gerbang P6. Dicatat ulang dari ringkasan `KONTEKS-AI.md`. | Tidak |
| AMD-011 | 2026-12-17 | Malik minta semua pengerjaan dirapikan dalam satu folder `C:\08_VIBECODE_PROJECT\djlibandro`, satu repo git (riwayat dibawa via `git subtree`, tanpa squash). Pusat Panduan -> `djlibandro\00_PUSAT_PANDUAN`; `dj-hub` -> `djlibandro\hub`; `rekorbox to virtual dj` -> `djlibandro\vdj-profile` (isi tidak diubah). `_ARSIP` di luar repo. **SUPERSEDED:** keputusan v2 #4 (repo Pusat Panduan terpisah) dan semua jalur lama. | **Ya** |
| AMD-012 | 2026-12-17 | `*.serato-stems` = turunan lagu; tidak dikatalog, tidak diubah/dihapus, tidak disinkron ke HP. | Tidak |
| AMD-013 | 2026-12-17 | Hasil Spike T0 + T0b di Poco X8 Pro (Android 16, 32 file valid): pustaka tulis tag Android dipilih **`io.github.kyant0:taglib:1.0.5`** dengan **lulus 100% pada kelima format** (`.mp3` 15/15, `.wav` 10/10 termasuk `VA - 01 - Turn Down For What.wav`, `.flac` 2/2, `.aiff` 2/2, `.m4a` valid AAC/ALAC bertag+cover 3/3; `jaudiotagger:3.0.1` gagal pada 2/10 `.wav`). **Aturan wajib tulis tag:** penulisan tag di HP maupun PC **hanya boleh mengubah field MyTag** (pola baca-lalu-gabung + pengawetan chunk `LIST` byte-for-byte pada `.wav` *[diubah sebagian oleh AMD-014]*; terbukti `0` tag/frame/cover/`GEOB`/chunk lain hilang atau berubah, hash `p1` tetap 100%). File berheader/kontainer tidak valid ditolak aman tanpa mengubah byte -> fallback event-only. | Tidak |
| AMD-014 | 2026-12-17 | **Mengubah sebagian AMD-013** (bagian pengawetan `LIST` WAV): pada file `.wav`, penulisan `GENRE` ditulis ke **kedua** chunk: **`ID3 `** (via TagLib/mutagen baca-lalu-gabung) **DAN** **`LIST/INFO` (`IGNR`)** — di dalam `LIST/INFO` hanya subchunk `IGNR` yang ditambah/diganti, seluruh subchunk lain (`ISFT`, `INAM`, `IART`, dll.) dan chunk non-INFO tetap utuh per byte. Terverifikasi fisik oleh Malik di VirtualDJ 2026 pada 2/2 salinan `C:\dj-test\t0\cek-wav\` (genre `Tech House` tampil dan terputar normal). Sebelum spike V0, hanya `GENRE` ditulis ke file; `ENERGY`/`VOCAL`/`STATUS` event-only. Izin penyimpanan Android diputuskan Malik = **Opsi A** (`READ_MEDIA_AUDIO` + `MANAGE_EXTERNAL_STORAGE`, diaktifkan Malik di `com.djlibandro.debug`); uji HP P3 hanya memasang build debug (`com.djlibandro.debug`), release tidak dipasang tanpa izin Malik. | Sebagian (`AMD-013`) |
| AMD-015 | 2026-12-17 | Keputusan Malik: gerbang **Y1** (uji HDD pindah ke laptop kedua) **DITUNDA** karena belum ada laptop kedua. Status Y1 = **`belum diuji`** (bukan lulus). Fase P4 dikerjakan khusus untuk **PC utama + Poco X8 Pro** dengan gerbang **Y0** (uji sinkron 1 GB semalam + Staggered versioning + pengecualian) dan verifikasi ruang HP + backup SHA-256 sebelum menyinkronkan `E:\MAIN\LIBRARY DJ`. | Tidak |
| AMD-016 | 2026-12-17 | Keputusan Malik: uji **Y0 semalam** (1 GB semalam di HyperOS) **DILEWATI**; status Y0 = **`belum diuji`** (bukan lulus). Malik menyetujui sinkronisasi `E:\MAIN\LIBRARY DJ` ke folder baru kosong `/sdcard/Music/DJLIB` secara bertahap (Tahap 1 PC `sendonly` -> HP `receiveonly` dengan `.stignore` + Staggered versioning -> verifikasi SHA-256 100% & 0 file pengecualian -> Tahap 2 ubah ke `sendreceive` + uji 2 arah). | Tidak |
| AMD-017 | 2026-12-17 | Pemetaan kolom MyTag final ke VirtualDJ 2026 (Gerbang V0): `GENRE` ditulis ke tag Genre standar (MP3/AIFF `TCON`, FLAC `GENRE`, M4A `©gen`, WAV `ID3 TCON` + `LIST/INFO IGNR` sesuai AMD-014 -> kolom **Genre** VDJ); `ENERGY`, `VOCAL`, `STATUS` ditulis sebagai blok idempoten `[DJHUB: E=... \| V=... \| S=...]` di tag Comment standar (MP3/AIFF `COMM`, FLAC `COMMENT`, M4A `©cmt`, WAV `ID3 COMM` + `LIST/INFO ICMT`) sambil mempertahankan komentar lama user -> kolom **Comment** VDJ. BPM dan Key tidak pernah disentuh. Ekspor crate ke `_CRATES\*.m3u8` dan `.vdjfolder` berpath relatif, plus `Siapkan Stems.m3u8` (AMD-010). | Tidak |
| AMD-018 | 2026-12-17 | Keputusan Malik: karena laptop kedua belum ada (Y1 = `belum diuji`, AMD-015), kriteria lulus Fase P6 "VDJ di laptop kedua" diganti menjadi uji di **PC utama**. Status laptop kedua tetap dicatat **`belum diuji`** (tidak diklaim lulus). Tes fisik VirtualDJ (V0 visual, V1 stem+pindah) dan DDJ-FLX4 dikerjakan Malik di akhir lewat checklist `laporan\P6-virtualdj.md`. | Tidak |
| AMD-019 | 2026-12-17 | Hasil tes fisik Malik pada Gerbang V0 crate (`C:\dj-test\v0\_CRATES\uji\`): **varian 01-05 semuanya LULUS** di VirtualDJ 2026 (eject deck -> muat ulang -> Genre/BPM/Key/Comment terisi, 0 `File Not Found`), termasuk varian 05 (`.vdjfolder` relatif backslash `..\..\FILE LAGU\...` + `size`). Koreksi akar masalah: `.vdjfolder` mendukung path relatif di Windows selama memakai **backslash `\`** (bukan forward slash `/` seperti `../FILE LAGU/...` sebelumnya) dengan kedalaman `..` benar. `exporters/vdj.py` diperbaiki ke relatif backslash murni + `noDuplicates="yes"` + `size` (`17/17` OK, `validate_spec` `62/62` PASS). Status: **V0 crate LULUS uji fisik PC utama**; **V1 (stem + pindah lagu) = `belum diuji`**; **laptop kedua = `belum diuji`**. | Tidak |
| AMD-020 | 2026-12-17 | Keputusan Malik: pilih **Opsi A** tata letak ekspor crate di `_CRATES\` agar tidak ada nama ganda di VirtualDJ: `_CRATES\<NamaCrate>.vdjfolder` (utama, path relatif backslash `..\FILE LAGU\...`), `_CRATES\m3u8\<NamaCrate>.m3u8` (subfolder terpisah, path relatif backslash `..\..\FILE LAGU\...`), dan `_CRATES\Siapkan Stems.m3u8` tetap di akar `_CRATES\` (`..\FILE LAGU\...`). Diimplementasikan di `hub\libcore_py\exporters\vdj.py` (`17/17` OK, `validate_spec` `62/62` PASS). | Tidak |
| AMD-021 | 2026-12-17 | Hasil V0 (2026-12-17): VirtualDJ 2026 membaca `.vdjfolder` dan `.m3u8` (path relatif) dari salinan uji; lagu termuat; Genre/BPM/Key/Comment terisi; `settings.xml` identik, `database.xml` 0 entri hilang/bertambah (kriteria = isi entri, bukan hash). Keputusan: (1) MyTag ke tag file: `GENRE` -> tag Genre; `ENERGY`/`VOCAL`/`STATUS` -> segmen `[DJHUB: E=<ENERGY> \| V=<VOCAL> \| S=<STATUS>]` di Comment, komentar asli dipertahankan di depan, penulisan idempoten (ganti segmen lama, jangan duplikat). (2) Crate: `.vdjfolder` utama, M3U8 cadangan + `Siapkan Stems.m3u8`. (3) Lokasi `<akar>\_CRATES\` (+ `m3u8\`), dibuat ulang Hub satu arah, **TIDAK disinkron**, **TIDAK di-backup**; VDJ menulis ulang `.vdjfolder` saat dibuka (normal, Hub boleh menimpa). (4) Crate buatan Malik di VDJ tidak disentuh; impor VDJ->Hub = backlog **B2**. (5) **V0 LULUS** untuk crate dan kolom; V1 (stem), uji FLX4, dan laptop kedua tetap **BELUM TERBUKTI**. | Tidak |
| AMD-022 | 2026-12-17 | Hasil Gerbang V1 (stem + pindah lagu), diuji Claude langsung di VirtualDJ 2026 b9644 PC utama pada salinan `C:\dj-test\v1\` (`stemsSavedFolder` = `E:\MAIN\LIBRARY DJ\_STEMS`). (1) Pola nama: `<_STEMS>\<huruf drive><potongan path folder>-<hash 8 hex>\<namafile+ekstensi>.vdjstems`, satu subfolder per folder asal lagu (contoh `Cdj-..asal-bf89b010\V1_test_track.wav.vdjstems`). (2) Lagu dipindah saat VDJ **terbuka** (WAV) dan saat VDJ **tertutup** (MP3): VDJ **memindahkan sendiri** file `.vdjstems` ke subfolder folder baru (`Cdj-..ndah-4b5fa0d4`), isi identik (SHA-256 MP3 stem `ae38b5bb…` sama sebelum/sesudah, mtime tidak berubah), **tanpa hitung ulang**; pad Stems langsung aktif. (3) `database.xml`: 0 entri hilang, +2 entri lagu uji (path baru); `settings.xml` hanya berubah `lastSelectedFolder`/`usageStats`. (4) Batas uji jujur: hanya pindah folder dalam satu drive; ganti nama file, pindah lintas drive, dan HDD di laptop lain **belum diuji**. (5) Akibatnya larangan stem massal AMD-010 boleh dilonggarkan untuk pindah folder biasa, tetapi tetap disarankan menunggu susunan `FILE LAGU` final. 8 stem sisa V0 + 2 stem uji V1 dipindah (bukan dihapus) ke `C:\08_VIBECODE_PROJECT\_ARSIP\stems_sisa_v0_20261217\` dan `stems_uji_v1_20261217\` (SHA-256 cocok). **V1 LULUS**. | Sebagian (`AMD-010`) |
| AMD-023 | 2026-12-17 | Fase P7 (Claude): (1) Hub mencocokkan `source.linked` tanpa `id` ke lagu katalog lewat slug judul URL SoundCloud; ditautkan **hanya bila tepat satu** lagu aktif cocok (nama pengunggah boleh mempersempit), hasil = `source.linked` baru ber-`id`, jalan otomatis di `watch`. (2) `link_status` di luar enum S5 (mis. `unchecked` lama dari HP) dibaca sebagai `unknown`; HP kini menulis `unknown`. (3) HP: lagu di folder Download ditawarkan di Local Library dan disalin (bukan dipindah) ke `FILE LAGU/_BARU` dengan sumber `browser` setelah Malik mengetuk; tanpa impor diam-diam. (4) Dasbor Hub = tab "Library Hub" di DJ Crate 0.2.0, hanya baca. (5) Folder unduhan browser PC tidak diubah otomatis; Malik memilih sendiri (checklist akhir). (6) Ditemukan volume `E:` "Full Repair Needed" (exFAT); perbaikan menunggu backup + Malik. | Tidak |

---

## Lampiran A — Prompt Peluncur Antigravity untuk P0 (ARSIP; P0 sudah selesai, path sudah disesuaikan AMD-011)

```
Baca C:\08_VIBECODE_PROJECT\djlibandro\00_PUSAT_PANDUAN\KONTEKS-AI.md lalu PRD\dj-environment-prd.md (v2.0).
Kerjakan HANYA Fase P0 (§12). Jangan bangun fitur. Jangan hapus/pindah apa pun tanpa izin saya per item.
Langkah: (1) git init Pusat Panduan + .gitignore; (2) buat kartu\*.md per aplikasi dari 02-APP-*.md;
(3) tulis build-konteks.py -> KONTEKS-AI.md v2 sesuai §16; (4) perluas cek-panduan.ps1 sesuai §16;
(5) buat AGENTS.md di djlibandro dan rekorbox to virtual dj; (6) susun usulan perbaikan 9 dokumen usang
(05-DOKUMEN-USANG.md) sebagai daftar yang saya setujui satu per satu; (7) buat kerangka folder spec\ (kosong, diisi di P1);
(8) jalankan Aturan Penutup Sesi (§14) dan tampilkan hasil nyata cek-panduan.ps1.
Ambigu = berhenti dan tanya saya. Jangan menulis rahasia ke dokumen. Semua keputusan di PRD final; jangan berasumsi, tanya saya bila ada celah.
```
