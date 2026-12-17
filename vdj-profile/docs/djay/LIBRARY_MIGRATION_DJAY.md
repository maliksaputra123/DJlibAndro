# Migrasi & Pemeriksaan Read-Only Library Rekordbox -> djay Pro (`LIBRARY_MIGRATION_DJAY.md`)

Dilaksanakan pada Fase Q8 sesuai Mandat Bagian 3 & Bagian 4 (**hanya baca**, tanpa menyentuh database Rekordbox asli, tanpa mengubah file musik/tag, dan tanpa ekspor ke USB).

## 1. Status Deteksi & Backup di Laptop Ini

- **Lokasi Rekordbox lokal:** `%APPDATA%\Pioneer\rekordbox\` terdeteksi ada (`master.db` 17,8 MB, `masterPlaylists6.xml`, `datafile.edb`, `smartlist.xml`, total 17 file inti).
- **Backup read-only sebelum pemeriksaan:** Seluruh 17 file inti disalin utuh ke `%USERPROFILE%\Documents\djay-backups\2026-12-12_182856\rekordbox-db-backup\`. File sumber di `%APPDATA%\Pioneer\rekordbox\` **tidak diubah sama sekali**.
- **Library djay Pro saat ini:** Sudah berisi koleksi lokal (`All Music`, `BAILE/MIAMIBASS` 24 lagu) dengan analisis BPM, Numerical Key (`1A`–`12B`), RGB waveform, dan segmentasi frasa aktif.

## 2. Mekanisme Resmi Impor Rekordbox ke djay Pro 6.0.2 (Windows)

Sumber resmi: **Algoriddim Support — What is OneLibrary?** (`https://help.algoriddim.com/topic/using-djay/what-is-onelibrary`).

| Elemen Data | Terbaca via OneLibrary / USB | Catatan & Risiko |
|---|---|---|
| **Playlists & Struktur Folder** | **Ya** | Standar lintas djay Pro, rekordbox, dan CDJ/XDJ via drive OneLibrary. |
| **Hot Cues & Saved Loops** | **Ya** | Laporan komunitas (non-resmi) mengonfirmasi posisi cue/loop terimpor akurat. |
| **Beatgrid & BPM** | **Ya (perlu verifikasi sampel)** | Laporan komunitas (non-resmi) menyebut downbeat/beatgrid kadang bergeser sepersekian beat saat berpindah engine analisis antara rekordbox dan djay Pro; wajib cek grid pada beberapa lagu sampel dan kunci/geser downbeat bila perlu. |
| **Memory Cue terpisah vs Hot Cue** | **Parsial** | djay Pro menyatukan cue dalam satu sistem Cue Points / Saved Loops (tidak memisahkan Memory Cue ala CDJ). |
| **Rekordbox `master.db` lokal langsung** | **Tidak langsung** | `master.db` Rekordbox 6/7 terenkripsi SQLCipher; djay Pro tidak membuka `master.db` lokal secara langsung. Pertukaran resmi memakai **OneLibrary** (USB/drive eksternal) atau impor folder lokal + analisis djay. |

## 3. Hasil Pemeriksaan Beatgrid Sampel di djay Pro Saat Ini

Pemeriksaan visual pada screenshot `artifacts/screens/test_q5_health_check.png` (mode 2-Deck Pro dengan RGB Detail Waveform):
- **Deck 1** (`134 BPM`, `8A`): penanda beatgrid & bar counter (`-16 Intro`, `Buildup`, `Drop`, `Outro`) sejajar dengan puncak transien kick pada waveform RGB.
- **Deck 2** (`130 BPM`, `7A`): penanda beatgrid & bar counter (`-1 Outro`) sejajar dengan puncak transien, dan `L3-01` (Beat Sync via OSC) menyelaraskan BPM kedua deck hingga presisi `< 0.25 BPM`.
- **Catatan OneLibrary:** Karena Mandat Bagian 3 melarang ekspor ke USB/OneLibrary secara otonom, pengujian impor OneLibrary dari Rekordbox ke USB **tidak dieksekusi**; langkah aman untuk eksekusi manual Anda dicantumkan di bawah.

## 4. Langkah Aman Jika Ingin Migrasi Playlist/Cue Rekordbox Nanti

1. **Backup dulu** `%APPDATA%\Pioneer\rekordbox\` (sudah tersedia salinan di `%USERPROFILE%\Documents\djay-backups\2026-12-12_182856\rekordbox-db-backup\`).
2. Di **Rekordbox 7** (mode EXPORT), ekspor playlist pilihan ke drive USB dengan format **Device Library Plus / OneLibrary** (jangan ubah file musik asli di harddisk).
3. Colok USB tersebut, buka **djay Pro**, klik ikon **USB / OneLibrary** di bilah kiri, dan baca playlist secara **read-only**.
4. Muat 3–5 lagu sampel (termasuk lagu dengan tempo dinamis / edit) ke Deck 1 & 2, nyalakan metronom/sync, dan periksa apakah downbeat (`1.1`) sejajar dengan kick pertama sebelum dipakai manggung.
