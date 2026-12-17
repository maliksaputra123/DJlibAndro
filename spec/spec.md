# Library Spec v1 (Kontrak Data & Interop DJ Environment)

Terakhir dicek: 2026-12-17
Status: v1.0 (Mengikuti PRD v2.0 §07 S1-S9 dan AMD-006; tanpa penyimpangan)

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
| `FILE LAGU/` (dan folder lama Malik) | Audio final | Ya |
| `_MASUK/{soulseek,browser,manual}` | Pintu masuk file baru dari luar aplikasi (dibuat di P2) | Tidak |
| `_KARANTINA/{duplikat,rusak,dihapus}` | Tempat aman; tidak pernah dikosongkan otomatis | Ya |
| `_HUB/events/<device_id>.jsonl` | Log event per perangkat (append-only, S5) | Ya |
| `_HUB/{devices.json,permintaan/,log/}` | Daftar perangkat, permintaan unduh, log | Ya |
| `_TOOLS/` | Hub Lite portabel, Syncthing portabel, salinan `KONTEKS-AI.md` | Tidak |
| `VirtualDJ/` (bila ada) | Database milik VirtualDJ | **Tidak** (dikecualikan) |

## S3. Identitas Lagu
- **Lagu baru:** penulis menulis UUID v4 ke tag file (`TXXX:DJHUB_ID` untuk MP3/ID3, field Vorbis `DJHUB_ID` untuk FLAC/OGG).
- **Lagu lama (sudah ada sebelum adopsi):** file tidak diubah; identitasnya adalah `audio_hash` (SHA-256 aliran data audio, bukan header tag) yang dicatat pada event `track.added`. Stempel tag pada file lama hanya dilakukan bila Malik menyetujui setelah backup terverifikasi.

## S4. Aturan Penamaan File
- Pola baku: `Artis - Judul (Mix).ext` (bila tidak ada mix/remix: `Artis - Judul.ext`).
- Karakter terlarang Windows (`< > : " / \ | ? *` dan karakter kontrol `0x00-0x1F`) diganti spasi lalu spasi ganda dirapikan; titik/spasi di ujung nama dibuang.
- Huruf non-Latin / beraksen (misal `LÉO DPL`) dipertahankan utuh (UTF-8 NFC).
- Panjang maksimal nama berkas: **150 karakter** (termasuk ekstensi; pemotongan selalu mempertahankan ekstensi dan sufiks bentrok bila ada).
- **Bentrok nama:** tambahkan ` [<6-char-audio-hash>]` sebelum ekstensi (contoh: `Artis - Judul [a1b2c3].mp3`). **Tidak pernah menimpa file yang sudah ada.**
- Tanpa folder per-genre (pengelompokan memakai MyTag & Crate).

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
- Ekspor crate ke `.m3u8` / `.vdjfolder` berpath relatif (pemetaan tag VirtualDJ final dikunci di spike V0).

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
