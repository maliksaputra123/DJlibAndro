# Laporan Spike T0 + T0b: Tulis Tag di HP (Android 16)

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Uji tulis tag `GENRE` (`T0 Tech House`) + `COMMENT` (`DJHUB_T0_TEST`) di Poco X8 Pro (`9XOJCIHAQGNBT8VW`, Android 16) memakai app terpisah `com.djlibandro.t0` (`com.djlibandro` utuh, 0 uninstall/clear data).
2. Audit T0b menemukan TagLib awalnya menimpa sub-chunk `LIST/INFO` (`ISFT`) pada 3 WAV; setelah ditambah pengawetan chunk `LIST` byte-for-byte + uji 3 M4A valid (`ffmpeg 9.0.2`, AAC/ALAC bertag + cover PNG), **TagLib 1.0.5 lulus 32/32 (100%)** pada semua 5 format dengan **0 tag/frame/cover/GEOB/chunk lain hilang atau berubah** dan hash `p1` tetap 100%.
3. Dicatat di `AMD-013` (PRD §19): penulisan tag hanya boleh mengubah field MyTag (baca-lalu-gabung + awetkan chunk `LIST` WAV); file tak valid ditolak aman tanpa ubah byte.

---

## 1. Temuan Audit Tag & Chunk T0b (`src` vs `out_taglib` awal -> perbaikan `out_taglib_v2`)

| Item Audit | Sebelum Perbaikan (`out_taglib`) | Sesudah Perbaikan (`out_taglib_v2`) |
|---|---|---|
| Frame `APIC` (5), `GEOB` Serato (74), `TXXX` (30), `TIT2`/`TPE1`/`TALB`, `FLAC_PIC` (2), `covr` M4A (3), custom atom M4A (3) | 0 hilang, 0 berubah | **0 hilang, 0 berubah** |
| WAV `LIST/INFO` sub-chunk (`ISFT` di `00F798ED`, `01BB1481`, `03552777` + tambah `LIST` di 4 WAV lain) | 3 WAV kehilangan `ISFT` (`FL Studio 2024`/`20`), 10 WAV `LIST` berubah | **0 berubah** (chunk `LIST` diawetkan byte-for-byte) |
| WAV ID3 tambahan cerminan `LIST/INFO` (`0044142E_HORN.wav` `TSSE`, `00B8165B` `TIT2`) | Cerminan metadata yang sudah ada di `LIST/INFO`, 0 hilang | 0 hilang, `LIST/INFO` asli utuh |
| Chunk non-ID3 AIFF (`COMM`, `SSND`, dll.) | 0 berubah | **0 berubah** |

## 2. Hasil Akhir Per Format (`out_taglib_v2`, 32 File Valid di Poco X8 Pro)

| Format | Jumlah | TagLib 1.0.5 | Tag Lain Hilang/Berubah | Chunk Non-ID3 Berubah | Hash `p1` Tetap | Keputusan (`AMD-013`) |
|---|---:|---:|---:|---:|---:|---|
| `.mp3` | 15 | **15/15 (100%)** | 0 | N/A | 15/15 | Tulis tag di HP (TagLib) |
| `.wav` | 10 | **10/10 (100%)** | 0 | 0 | 10/10 | Tulis tag di HP (TagLib + awetkan `LIST`) |
| `.flac` | 2 | **2/2 (100%)** | 0 | N/A | 2/2 | Tulis tag di HP (TagLib) |
| `.aiff` | 2 | **2/2 (100%)** | 0 | 0 | 2/2 | Tulis tag di HP (TagLib) |
| `.m4a` | 3 | **3/3 (100%)** | 0 | N/A | 3/3 | Tulis tag di HP (TagLib) |
| **Total** | **32** | **32/32 (100%)** | **0** | **0** | **32/32** | **Lulus 5/5 format** |

*Catatan pembanding:* `net.jthink:jaudiotagger:3.0.1` lulus 3/3 pada `.m4a` valid tetapi gagal 2/10 pada `.wav` (`80%`), sehingga `TagLib 1.0.5` tetap pemenang. Dua fixture M4A sintetis tanpa `moov/trak` (uji T0) ditolak aman tanpa mengubah 1 byte pun.

## 3. Paket Uji VirtualDJ (`C:\dj-test\t0\cek-vdj\`, 5 Format Campuran)

1. `taglib_00444795_so asu (hamid edit).mp3`
2. `taglib_00D48080_HOLLABACK GIRL (ALVI DJOHARI EDIT).wav`
3. `taglib_01 - Headlines (Explicit Version).flac`
4. `taglib_0BE73728_BRLLNT - REMIXES & EDITS VOL. 7 -.aiff`
5. `taglib_t0b_valid_1_aac.m4a`
