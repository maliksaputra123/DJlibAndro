# Library Spec v1 (Kontrak Data & Interop DJ Environment)

Terakhir dicek: 2026-12-17
Status: v1.2 (Mengikuti PRD v2.0 §07 S1-S9, AMD-006..011; payload-hash `p1:<hex>`)

Ringkasan 3 baris:
1. Dokumen ini adalah kontrak tunggal yang wajib dipatuhi oleh semua aplikasi (`libcore-py` / DJ Hub Lite di PC dan `libcore-kt` / `djlibandro` di HP).
2. Semua perangkat setara dan menulis perubahan ke log event masing-masing (`_HUB/events/<device_id>.jsonl`) sehingga tidak ada konflik saat sinkron.
3. Validasi kontrak dilakukan melalui JSON Schema di `spec/schemas/` dan uji bersama di `spec/fixtures/` (identik di Python dan Kotlin).

---

## S1. Akar & Penanda Library
- Library dikenali dari berkas penanda `.djlib/library.json` di akar library (saat ini: `E:\MAIN\LIBRARY DJ\.djlib\library.json` sesuai AMD-006).
- Format wajib (schema: `schemas/library.schema.json`):
  - `library_id`: string UUID v4.
  - `spec`: integer `1`.
  - `created`: string timestamp ISO-8601 UTC/WIB.
- Aplikasi mencari akar dengan memindai drive (PC) atau folder pilihan (HP); **huruf drive tidak pernah disimpan di data**.
- Semua path di dalam event dan katalog adalah **relatif terhadap akar library** dengan pemisah garis miring `/` (contoh: `FILE LAGU/Artis - Judul.mp3`), tidak boleh diawali `/` atau `E:\`.

## S2. Susunan Folder
Folder buatan Malik di akar library (`FILE LAGU`, `ARTWORK`, `FILE BACKUP LIBRARY`, `HIPHOP SERATO`, `Recording`, `Sampler`, dll.) **tidak diubah atau dipindah**. Folder sistem baru selalu berawalan `_`:

| Folder | Peran | Sinkron ke HP? |
|---|---|---|
| `.djlib/library.json` | Penanda identitas library (S1) | Ya |
| `FILE LAGU/` & `HIPHOP SERATO/` | Audio final dalam cakupan katalog (`scope.json` include); lagu baru aplikasi mendarat di `FILE LAGU/_BARU/` (AMD-008) | Ya |
| `Sampler/`, `Recording/`, `ARTWORK/`, `FILE BACKUP LIBRARY/`, `test bajakan terbaik/` | Folder lama Malik dikecualikan dari katalog (`scope.json` exclude, tidak diubah) | Opsional |
| `_MASUK/{soulseek,browser,manual}` | Pintu masuk file baru dari luar aplikasi (dibuat di P2) | Tidak |
| `_KARANTINA/{duplikat,rusak,dihapus}` | Tempat aman; tidak pernah dikosongkan otomatis | Ya |
| `_HUB/events/<device_id>.jsonl` | Log event per perangkat (append-only, S5) | Ya |
| `_HUB/config/scope.json` | Konfigurasi cakupan katalog (`include`, `exclude`, `place_dir`, AMD-007/008) | Ya |
| `_HUB/{devices.json,permintaan/,log/}` | Daftar perangkat, permintaan unduh, log | Ya |
| `_TOOLS/` | Hub Lite portabel, Syncthing portabel, salinan `KONTEKS-AI.md` | Tidak |
| `_STEMS/` | File `.vdjstems` (turunan lagu, AMD-010); tidak di-backup | **Tidak** (dikecualikan) |
| `_CRATES/` (+ `_CRATES/m3u8/`) | Ekspor crate Hub satu arah (`*.vdjfolder`, `m3u8/*.m3u8`, `Siapkan Stems.m3u8`, AMD-020/021); tidak di-backup; Hub boleh menimpa saat regenerasi meski VDJ menulis ulang `.vdjfolder` | **Tidak** (dikecualikan) |
| `*.serato-stems` (di folder mana pun) | Turunan lagu milik Serato (`AMD-012`); tidak dikatalog, tidak diubah/dihapus | **Tidak** (dikecualikan) |
| `VirtualDJ/` (bila ada) | Database milik VirtualDJ | **Tidak** (dikecualikan) |

## S3. Identitas Lagu (Diperbarui AMD-009: Payload-Hash `p1:<hex>`)
- **Lagu baru:** penulis menulis UUID v4 ke tag file (`TXXX:DJHUB_ID` untuk MP3/ID3, field Vorbis `DJHUB_ID` untuk FLAC).
- **Lagu lama (sudah ada sebelum adopsi):** file tidak diubah; identitasnya adalah `audio_hash` berformat **`p1:<64-lowercase-hex>`** (`SHA-256` atas byte payload audio murni tanpa tag/cover, identik di Python dan Kotlin tanpa `ffmpeg`).
- **Definisi rentang byte payload per format (v1 / `p1:`):**
  - **MP3 (`.mp3`):** mulai tepat setelah header `ID3v2` (10 byte + ukuran synchsafe 28-bit + 10 byte footer bila bit flag `0x10` aktif; diulang bila ada multiple header ID3v2), berakhir tepat sebelum tag `ID3v1` (128 byte terakhir diawali `TAG`) dan/atau `APEv2` footer (`APETAGEX` pada 32 byte terakhir termasuk ukuran + optional 32-byte header).
  - **WAV (`.wav`):** header `RIFF....WAVE`; telusuri chunk dari offset 12 (`id` 4B + `len` uint32 LE + padding genap); hash isi tepat milik chunk **`data`** (mengabaikan `LIST`/`INFO`/`ID3 `/`id3 ` dan chunk metadata lain).
  - **FLAC (`.flac`):** diawali magic `fLaC`; lewati seluruh blok metadata (`1B` flag/type + `3B` panjang big-endian) sampai blok dengan bit `0x80` (`is_last = 1`) selesai (termasuk `VORBIS_COMMENT` dan `PICTURE`/cover); hash seluruh byte dari posisi tepat setelah blok metadata terakhir hingga EOF.
  - **AIFF (`.aiff`, `.aif`):** header `FORM....AIFF` (atau `AIFC`); telusuri chunk dari offset 12 (`id` 4B + `len` uint32 BE + padding genap); pada chunk **`SSND`**, lewati 8 byte pertama (`offset` 4B + `blockSize` 4B) lalu hash sisa byte suara di dalam `SSND` (mengabaikan `NAME`, `AUTH`, `ID3 `, dll.).
  - **M4A (`.m4a`):** telusuri top-level ISO BMFF atom (`size` uint32 BE + `type` 4B; dukung `size == 1` 64-bit extended size dan `size == 0` sampai EOF); hash seluruh isi byte di dalam atom **`mdat`** (mengabaikan `ftyp`, `moov`, `meta`, `covr`, `free`).
- **Format tanpa definisi (misal `.ogg`, `.opus`, `.wma`, `.aac`):** **wajib mengembalikan error (`UnsupportedAudioFormatError`) dan melaporkannya; DILARANG fallback ke hash seluruh file.**
- **Fixtures lintas bahasa:** `spec/fixtures/payload-hash/` berisi berkas biner sintetis + `expected.json` untuk diuji identik di Python (`hub`) dan Kotlin (`:libcore`).

## S4. Aturan Penamaan File
- Pola baku: `Artis - Judul (Mix).ext` (bila tidak ada mix/remix: `Artis - Judul.ext`).
- Karakter terlarang Windows (`< > : " / \ | ? *` dan karakter kontrol `0x00-0x1F`) diganti spasi lalu spasi ganda dirapikan; titik/spasi di ujung nama dibuang.
- Huruf non-Latin / beraksen (misal `LÉO DPL`) dipertahankan utuh (UTF-8 NFC).
- Panjang maksimal nama berkas: **150 karakter** (termasuk ekstensi; pemotongan selalu mempertahankan ekstensi dan sufiks bentrok bila ada).
- **Bentrok nama:** tambahkan ` [<6-char-audio-hash>]` sebelum ekstensi (contoh: `Artis - Judul [a1b2c3].mp3`). **Tidak pernah menimpa file yang sudah ada.**
- Tanpa folder per-genre (pengelompokan memakai MyTag & Crate).
- **Aturan AMD-008:** Hub tidak pernah mengganti nama, memindah, atau merapikan file yang ditaruh sendiri oleh Malik. Lagu baru hasil proses aplikasi/ingest mendarat di `FILE LAGU/_BARU/` (`scope.json: place_dir`). Bila file dengan hash sama berpindah path oleh Malik, Reconciler mencatat `track.moved`. Bila file hilang dari scope, Reconciler hanya menandai `missing` di cache SQLite lokal tanpa menulis event atau aksi hapus otomatis.

## S5. Catatan Peristiwa (Event Log)
- Setiap perangkat memiliki **satu berkas** `_HUB/events/<device_id>.jsonl` (UTF-8, satu JSON per baris, append-only). Hanya perangkat pemilik `<device_id>` yang boleh menambah baris; baris lama tidak pernah diubah/dihapus.
- Amplop wajib (`schemas/event-envelope.schema.json`): `{v: 1, id: <ULID>, ts: <HLC>, dev: <device_id>, type: <string>, payload: <object>}`.
- Pembaca lama **wajib mengabaikan** tipe event yang tidak dikenal (forward compatibility, PRD §10).

| `type` | Isi `payload` | Aturan Gabung (Reconciler) |
|---|---|---|
| `track.added` | `id, path, audio_hash, source{type, url?}, tags` | Tambah ke katalog |
| `track.tagged` | `id, field, value` | Terbaru menang per `(id, field)` berdasar `ts`, seri -> `dev` (leksikografis) |
| `track.moved` | `id, from, to` | Terbaru menang berdasar `(ts, dev)` |
| `track.removed` | `id, quarantine_path?` | Soft delete: file dipindah ke `_KARANTINA/dihapus` |
| `source.linked` | `track_id?, soundcloud_url, link_status` | Tambah tautan sumber |
| `crate.set` | `crate_id, name` | Terbaru menang per `crate_id` berdasar `(ts, dev)` |
| `crate.add` | `crate_id, track_id` | Himpunan (OR-Set/LWW): pada `ts` sama persis, **`crate.add` menang atas `crate.remove`** |
| `crate.remove` | `crate_id, track_id` | Hapus dari himpunan kecuali ada `crate.add` dengan `ts >= ts_remove` |
| `dup.suspected` | `ids[], reason` | Tandai saja; keputusan akhir selalu di Malik |
| `download.requested` | `request_id, query, user?, file?, requested_by` | Dikerjakan host Soulseek (`slskd`) saat online |
| `download.done` | `request_id, path` | Tandai selesai |
| `download.failed` | `request_id, err` | Tandai gagal + pesan ramah |

## S6. Cache Katalog Lokal
- PC: `%LOCALAPPDATA%\djhub\<library_id>\catalog.db` (SQLite lokal).
- HP: Room v6 di `djlibandro` (migrasi eksplisit non-destruktif).
- Cache **tidak pernah disinkron** dan **selalu bisa dibangun ulang** dari file + `_HUB/events/*.jsonl`.

## S7. Aturan Tulis Aman
- Tidak ada overwrite dan tidak ada hapus permanen.
- Hapus = tulis event `track.removed` + pindah ke `_KARANTINA/dihapus`.
- Penulisan file baru/rename bersifat atomik (tulis ke file sementara `.tmp` lalu rename).
- Dilarang memodifikasi file yang sedang dibuka aplikasi lain.
- Syncthing memakai Staggered File Versioning di semua perangkat.

## S8. MyTag & Ekspor
- Field MyTag: `GENRE`, `ENERGY`, `VOCAL`, `STATUS` (tanpa BPM/Key; tag BPM/Key bawaan file dibiarkan).
- Penulisan tag hanya mengubah field MyTag (AMD-013) dengan tulis atomik + verifikasi payload-hash `p1:<hex>` tetap. Pemetaan kolom VirtualDJ final (AMD-017, AMD-021):
  - `GENRE` -> tag Genre standar (pada `.wav`: `ID3 TCON` + `LIST/INFO IGNR`, AMD-014).
  - `ENERGY`, `VOCAL`, `STATUS` -> segmen `[DJHUB: E=<ENERGY> | V=<VOCAL> | S=<STATUS>]` di tag Comment standar (pada `.wav`: `ID3 COMM` + `LIST/INFO ICMT`); **komentar asli dipertahankan di depan**, penulisan **idempoten** (ganti segmen lama, jangan duplikat; diuji lewat `fixtures/comment-mytag-cases.json`).
- Ekspor crate satu arah (Opsi A, AMD-019/020/021): lokasi `<akar>\_CRATES\` (`*.vdjfolder` utama berpath relatif backslash `..\FILE LAGU\...` + `size`, `m3u8\*.m3u8` cadangan berpath relatif backslash `..\..\FILE LAGU\...`, plus `Siapkan Stems.m3u8` & metrik `"stems siap X/Y"` dari `_STEMS/`). Folder `_CRATES\` **tidak disinkron** dan **tidak di-backup**; VDJ menulis ulang `.vdjfolder` saat dibuka (normal, Hub boleh menimpa). Crate buatan Malik di VirtualDJ tidak disentuh; impor VDJ -> Hub masuk backlog **B2**.

## S9. Waktu (Hybrid Logical Clock / HLC)
- Format string kanonik: `<13-digit-epoch-ms>-<4-digit-hex-counter>-<device_id>` (contoh: `1797486000000-0001-pc_utama`).
- Perbandingan urutan: `(physical_ms, logical_counter, device_id)` menaik.
- Saat menerima event dengan `remote_ms > local_ms`, clock lokal maju ke `remote_ms` dan `counter = remote_counter + 1` sehingga jam HP/laptop yang melenceng tidak pernah membalik urutan kausal.
- Batas drift wajar yang dicatat di log peringatan: `> 60.000 ms` (1 menit), tanpa menolak event.

---

## Aturan Eject Aman HDD Eksternal (`E:` exFAT)
1. Tutup VirtualDJ, DJ Hub Lite, dan hentikan pause/keluar Syncthing sebelum mencabut HDD.
2. Pastikan tidak ada jendela File Explorer atau terminal yang masih membuka folder di `E:`.
3. Klik ikon **Safely Remove Hardware and Eject Media** di tray Windows -> pilih **Eject Seagate Expansion**.
4. Tunggu sampai muncul notifikasi *"Safe to Remove Hardware"* dan lampu aktivitas HDD berhenti berkedip.
5. Jangan pernah mencabut kabel USB saat transfer atau sinkron berjalan karena exFAT tidak memiliki jurnal pemulihan otomatis.

---

## Tabel Penelusuran PRD §07 (S1-S9) -> `spec.md`

| Butir PRD §07 | Bagian di `spec.md` & Schema/Fixture | Status Kesesuaian | Catatan / Amandemen |
|---|---|---|---|
| **S1** Akar & penanda (`.djlib/library.json`, UUID, `spec: 1`, path relatif `/`) | S1 + `schemas/library.schema.json` + `fixtures/valid-events.json` & `invalid-events.json` | **SESUAI 100%** | Akar di PC: `E:\MAIN\LIBRARY DJ` (AMD-006) |
| **S2** Susunan folder (folder Malik utuh, tambahan `_`, pengecualian VDJ) | S2 (`_MASUK`, `_KARANTINA`, `_HUB`, `_HUB/config/scope.json`, `_TOOLS`, `FILE LAGU/_BARU`) | **SESUAI 100%** | Diperluas `AMD-007` (`_HUB/config/scope.json`) & `AMD-008` (`FILE LAGU/_BARU`) |
| **S3** Identitas lagu (UUID baru di tag, lagu lama pakai payload-hash `p1:<hex>` tanpa diubah) | S3 + `schemas/events.schema.json` (`^p1:[0-9a-f]{64}$`) + `fixtures/payload-hash/expected.json` | **SESUAI 100%** | Diperbarui `AMD-009` (MP3/WAV/FLAC/AIFF/M4A; tanpa fallback) |
| **S4** Penamaan (`Artis - Judul (Mix).ext`, maks 150, karakter terlarang, `[6-hash]`, tanpa overwrite) | S4 + `fixtures/naming-cases.json` (5 kasus uji) | **SESUAI 100%** | Hanya untuk file baru dari aplikasi (AMD-008) |
| **S5** Event log per perangkat (`_HUB/events/<device_id>.jsonl`, 12 tipe, aturan gabung) | S5 + `schemas/event-envelope.schema.json` + `schemas/events.schema.json` + `fixtures/merge-cases.json` | **SESUAI 100%** | Pembaca lama abaikan tipe tidak dikenal (§10) |
| **S6** Cache katalog lokal (SQLite PC / Room HP, tidak disinkron, bisa dibangun ulang) | S6 | **SESUAI 100%** | Ditambah status `missing` lokal-saja (AMD-008) |
| **S7** Aturan tulis aman (tanpa overwrite/hapus permanen, atomik `.tmp`->rename, Staggered versioning) | S7 | **SESUAI 100%** | Diterapkan di `libcore_py` |
| **S8** MyTag & ekspor (`GENRE/ENERGY/VOCAL/STATUS`, tanpa BPM/Key, M3U8/`.vdjfolder` relatif) | S8 + `schemas/events.schema.json` (`track.tagged`) + `fixtures/comment-mytag-cases.json` | **SESUAI 100%** | Final di V0 (`AMD-017`, `AMD-019`, `AMD-020`, `AMD-021`) |
| **S9** Waktu (Hybrid Logical Clock anti-drift) | S9 + `fixtures/hlc-cases.json` (3 kasus uji) | **SESUAI 100%** | Format `<13-ms>-<4-hex>-<dev>` |
