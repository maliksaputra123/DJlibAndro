# Laporan Spike T0: Tulis Tag di HP (Android 16)

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Uji tulis tag `GENRE` (`T0 Tech House`) + `COMMENT` (`DJHUB_T0_TEST`) dijalankan langsung di Poco X8 Pro (`9XOJCIHAQGNBT8VW`, Android 16, `arm64-v8a`) memakai app terpisah `com.djlibandro.t0` (tidak menyentuh `com.djlibandro`).
2. `io.github.kyant0:taglib:1.0.5` lulus 100% pada `.mp3` (15/15), `.wav` (10/10 termasuk `VA - 01 - Turn Down For What.wav`), `.flac` (2/2), dan `.aiff` (2/2), mengungguli `net.jthink:jaudiotagger:3.0.1` yang gagal 2/10 pada `.wav`.
3. Format `.m4a` gagal 0/2 pada kedua pustaka (fixture sintetis ditolak tanpa mengubah 1 byte pun); dicatat sebagai `AMD-013` (HP hanya menulis event untuk `.m4a`).

---

## 1. Lingkungan & Pengaman Uji

| Item | Nilai Terukur |
|---|---|
| Perangkat | Poco X8 Pro (`9XOJCIHAQGNBT8VW`), Android 16 (API 36), `arm64-v8a`, sisa ruang `386 GB` / `478 GB` |
| App Uji | `com.djlibandro.t0` (terpisah dari `com.djlibandro`; 0 uninstall/clear data pada app produksi) |
| Pustaka Dibandingkan | `io.github.kyant0:taglib:1.0.5` vs `net.jthink:jaudiotagger:3.0.1` |
| Folder Uji PC | `C:\dj-test\t0` (31 file salinan: 15 `.mp3`, 10 `.wav`, 2 `.flac`, 2 `.aiff` dari `E:\MAIN\LIBRARY DJ`; 2 `.m4a` dari `spec\fixtures\payload-hash\`) |
| `E:\MAIN\LIBRARY DJ` | Baca-saja (0 file audio diubah) |

## 2. Hasil Per Format

| Format | Jumlah | TagLib 1.0.5 | jaudiotagger 3.0.1 | Catatan Teknis | Keputusan (`AMD-013`) |
|---|---:|---:|---:|---|---|
| `.mp3` | 15 | **15/15 (100%)** | 15/15 (100%) | `ffprobe` OK, durasi sama, hash `p1` tetap, tag terbaca `mutagen` | Tulis tag di HP (TagLib) |
| `.wav` | 10 | **10/10 (100%)** | 8/10 (80%) | `jaudiotagger` gagal tulis tag terbaca `mutagen` pada `0044142E_HORN.wav` & `00B8165B_MergeFX Sample Sound 201.wav`. `VA - 01 - Turn Down For What.wav` (asal `ID3v2.84`) berhasil ditulis ulang rapi oleh TagLib dengan hash `p1` tetap & terbaca `mutagen`. | Tulis tag di HP (TagLib) |
| `.flac` | 2 | **2/2 (100%)** | 2/2 (100%) | `ffprobe` OK, durasi sama, hash `p1` tetap, tag terbaca `mutagen` | Tulis tag di HP (TagLib) |
| `.aiff` | 2 | **2/2 (100%)** | 2/2 (100%) | `ffprobe` OK, durasi sama, hash `p1` tetap, tag terbaca `mutagen` | Tulis tag di HP (TagLib) |
| `.m4a` | 2 | 0/2 (0%) | 0/2 (0%) | Fixture sintetis (`sample_a.m4a`, `sample_b_diff_audio.m4a`, tanpa atom `moov/trak`) ditolak aman tanpa mengubah 1 byte pun (`557 B` identik) | **HP hanya menulis event** (`AMD-013`) |

## 3. Paket Uji VirtualDJ (`C:\dj-test\t0\cek-vdj\`)

5 file hasil tulis **TagLib 1.0.5** (campuran format) siap diputar Malik di VirtualDJ:
1. `taglib_00444795_so asu (hamid edit).mp3`
2. `taglib_013B20E1_The Weeknd - The Morning (21RoR Edi.mp3`
3. `taglib_00D48080_HOLLABACK GIRL (ALVI DJOHARI EDIT).wav`
4. `taglib_01 - Headlines (Explicit Version).flac`
5. `taglib_0BE73728_BRLLNT - REMIXES & EDITS VOL. 7 -.aiff`
