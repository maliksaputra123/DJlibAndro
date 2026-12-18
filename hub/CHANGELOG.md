# CHANGELOG - `dj-hub`

## [Belum rilis] - 2026-12-18 (R2c: cue djay otomatis)
### Ditambahkan
- `cue_bridge.read_djay_cues`: baca hot cue (`ADCCuePoint`: nomor, waktu, nama) dan lokasi file langsung dari database djay `Music\djay\djay Media Library\MediaLibrary.db` (format TSAF; database + WAL disalin dulu ke folder sementara, aslinya tidak dibuka). Tidak perlu ekspor USB lagi.
- `cue_bridge.sync_djay_cues` + CLI `djay-cues` tanpa `--usb` (default dry-run, `--apply` nyata): pasang cue djay ke file library MP3/WAV/AIFF sebagai GEOB `Serato Markers2` (audio dicek sama). Tag Serato milik pihak lain tidak pernah ditimpa; tag tulisan Hub (catatan `%LOCALAPPDATA%\djhub\djay-cues.json`) diperbarui bila cue di djay berubah. FLAC/M4A dilewati.
- `watch --apply`: jalankan `sync_djay_cues` saat database djay berubah (paling sering tiap 60 detik); keluaran siklus punya `djay_cues_written`.
- Tes `test_r2_cue_bridge.py` +1 (fixture database djay). Suite **62/62 OK**. Uji VirtualDJ nyata: WAV dengan cue djay, 8 pad tampil, Cue 2 di 00:14.545 = djay.

## [0.6.0] - 2026-12-18 (R2: saran riset R1)
### Ditambahkan
- `libcore_py/club_check.py` + CLI `club-check [--target cdj3000|nxs2|old] [--crate] [--all-songs] [--folder] [--usb]` (hanya baca): format berkas per jenis CDJ, FLAC/ALAC di CDJ lama, sample rate, bit depth WAV/AIFF/FLAC (16/24 bit; float ditolak; float hasil dekode MP3/AAC diabaikan), nama berkas > 200 karakter, berkas hilang, ruang kosong + sistem berkas USB (NTFS ditolak). Teks masalah berbahasa Inggris untuk UI. Library asli 187 lagu: 5 WAV 32-bit float.
- `libcore_py/appdata_backup.py` + CLI `backup-appdata [--dest]`: salin database VirtualDJ (`%LOCALAPPDATA%\VirtualDJ`, tanpa Cache/WebView2/Plugins64/Drivers/Skins/Languages, tanpa `license.dat`, tanpa .dll/.exe) dan library djay (`Music\djay`) ke `<dest>\<yyyymmdd_HHMM>\` baru (tidak pernah menimpa) + SHA-256 + `MANIFEST.json`. Nyata: 29 + 21 berkas cocok.
- Detak PC di folder sinkron `_HUB/log/pc-<device_id>.json` (`write_library_heartbeat`, paling sering tiap 5 menit, hanya `watch --apply`): HP menampilkan "Last synced with PC".
- `scripts/cek-mingguan.ps1` 5 langkah: tambah salin DB VirtualDJ & djay dan salinan ketiga opsional (`-Offsite` / env `DJHUB_OFFSITE`; drive tidak tercolok = dilewati, bukan gagal).
### Diubah
- `backup-audio`: detak `_HUB/log/pc-*.json` tetap disalin tetapi tidak dinilai SHA-256 (berubah tiap 5 menit).
- `libcore_py/cue_bridge.py` + CLI `djay-cues --usb [--folder] [--apply] [--overwrite]` (default dry-run): baca hot cue bernama dari `PIONEER/USBANLZ/**/ANLZ0000.EXT` (PCO2) hasil ekspor djay, cocokkan ke MP3 library lewat payload-hash, tulis GEOB `Serato Markers2` (tulis ke salinan sementara, payload-hash dicek, ganti atomik; tag yang sudah ada dilewati). Diuji di salinan: VirtualDJ menampilkan 8 cue djay tepat ke milidetik.
- Tes baru `test_r2_cue_bridge.py` (2), `test_r2_club_check.py` (5), `test_r2_appdata_backup.py` (1), `test_r2_library_heartbeat.py` (1). Suite **61/61 OK**.

## [Belum dirilis] - 2026-12-18 (Poles UI U1)
### Diubah
- Ikon tray digambar ulang: ubin merah Apple Music + piringan vinyl putih + lencana status di pojok kanan bawah berbingkai gelap (hijau semua jalan, oranye perlu dilihat, merah ada layanan mati; ubin jadi abu-abu saat merah supaya lencana tetap menonjol). Digambar 4x lalu diperkecil, terbaca di taskbar gelap maupun terang pada 16-32 px. Tes `test_w2_tray` disesuaikan; suite 52/52 OK.

## [0.5.0] - 2026-12-18 (Gelombang 2 A1: lagu dobel, ikon tray, pemasang)
### Ditambahkan
- `libcore_py/dupes.py` + CLI `dupes [--threshold] [--fpcalc]` (hanya laporan): sidik audio `fpcalc -raw` (120 dtk pertama), kemiripan bit dengan geser +-8 frame, hanya membandingkan lagu yang durasinya beda <= 3 dtk, ambang 0,85; saran simpan = lossless lalu bitrate tertinggi. Cache sidik `%LOCALAPPDATA%\djhub\fingerprints.json` (lokal, bukan folder sinkron). Tidak pernah memindah/menghapus file.
- `libcore_py/tray.py` + CLI `tray` (`pythonw -m libcore_py.tray`): ikon tray "DJ Hub" (titik hijau/merah), menu status 3 layanan, Start stopped services, Open DJ Crate, Open library, Open drop folder, Syncthing/Soulseek (web), Refresh, Hide. Satu ikon saja (mutex `Local\DJHubTray`). Butuh `pystray` + `Pillow`.
- `scripts/pasang-dj-hub.ps1` (default dry-run, `-Apply`): membuat ulang VBS start Watcher & tray dari lokasi Python/hub/library yang nyata, shortcut Startup `DJHub-Watcher`/`DJHub-Tray`/`DJHub-Syncthing`/`DJHub-Slskd` dan shortcut Desktop **DJ Crate**; idempoten (`[sama]` bila tidak berubah), VBS lama disimpan `.bak`, tidak mengunduh apa pun dan tidak menulis kunci.
### Diubah
- `dj-hub-lite.spec` memakai path relatif + semua modul `libcore_py`; `_TOOLS\dj-hub-lite` dibangun ulang 0.5.0 (salinan 0.1.0 lama di `_ARSIP\dj-hub-lite_lama_20261218`). `pyproject.toml` 0.5.0.
- Tes: `tests/test_w2_dupes.py` (7), `tests/test_w2_tray.py` (6). Suite **52/52 OK**.

## [0.4.0] - 2026-12-18 (Audit A1: pusat kendali & cek setup)
### Ditambahkan
- `libcore_py/doctor.py` + CLI `doctor` (hanya baca): cek library, kesehatan & ruang drive, `ffprobe`, tiga layanan (jalan + autostart), sinkron HP, HP terdaftar, API key slskd ada (nilai tidak pernah dikembalikan), cakupan katalog, umur & hasil cek mingguan. Tiap baris punya `level` (ok/warn/bad/info) dan saran perbaikan berbahasa Inggris untuk UI.
- `libcore_py/services.py` + CLI `services`, `start <watcher|syncthing|slskd|all>`, `phone-info`: status layanan (detak Watcher, `/rest/noauth/health` Syncthing, `/health` slskd), menyalakan lewat skrip VBS Startup yang sudah ada (tidak pernah dua kali), alamat LAN privat PC untuk HP.
- `watch` menulis detak `%LOCALAPPDATA%\djhub\watcher-status.json` tiap siklus (lokal, tidak disinkron).
- Dasbor: `library.audio_files` (semua file audio dalam cakupan) agar UI tidak menulis "3 tracks" untuk library ±190 lagu; ringkasan event `track.removed`.
### Diperbaiki
- `ingest`: folder KOSONG berumur > 60 dtk di `_MASUK\<sumber>\` dihapus setelah ingest (saran P8 no 3); file tidak pernah disentuh.
- Versi disamakan: `VERSION = "0.4.0"`.
- `tests/test_a1_doctor_services.py` (10 tes). Suite **39/39 OK**.

## [0.3.1] - 2026-12-17 (Fase P8: audit & cek mingguan)
### Ditambahkan
- `libcore_py/audit.py` + CLI `audit [--backup DIR]` (hanya baca): lagu katalog aktif ada & payload-hash sama, semua file audio dalam cakupan terbaca, file hilang/beda ukuran di backup.
- `scripts/cek-mingguan.ps1`: audit -> `backup-audio` -> ringkasan dasbor, laporan JSON ke `C:\backup\laporan-mingguan\`.
- `tests/test_p8_audit.py` (2 tes) + tes penanda backup. Suite **29/29 OK**.
### Diperbaiki
- Tanpa `--root`, Hub bisa memilih `C:\backup\audio` (salinan backup ikut membawa `.djlib/library.json`) sebagai library. Kini `backup-audio` menulis `.djlib/backup-copy.json` dan auto-deteksi melewati salinan backup serta mengutamakan drive non-sistem (HDD) di atas salinan uji `C:\dj-test`.

## [0.3.0] - 2026-12-17 (Fase P7: Tautan SoundCloud & Dasbor, AMD-023)
### Ditambahkan
- `libcore_py/sources.py` + CLI `link-sources` (default dry-run): tautkan `source.linked` tanpa `id` ke lagu katalog lewat slug judul URL SoundCloud; hanya bila tepat satu lagu aktif cocok. Ikut berjalan di `watch` (mode nyata bila `--apply`).
- `libcore_py/dashboard.py` + CLI `dashboard` (hanya baca): antrean `_MASUK` & Soulseek tertunda, karantina/duplikat, status Syncthing (API key tidak pernah dikembalikan), kesehatan HDD (ruang, penanda, status volume Windows), 20 event terakhir, perangkat, stems siap X/Y, jumlah link SoundCloud tertaut.
- `tests/test_p7_sources_dashboard.py`: 5 tes baru (suite **26/26 OK**).
### Diperbaiki
- `link_status` di luar enum spec (mis. `unchecked` lama dari HP) dinormalkan ke `unknown` saat Hub menulis tautan.

## [0.2.3] - 2026-12-17 (Pengamanan Langkah 1: Watcher Tunggu Salin Selesai, Backup Sesuai S2)
### Diperbaiki
- `libcore_py/ingest.py`: `process_masuk` kini hanya memindah file `_MASUK` yang sudah selesai disalin (ukuran > 0, ukuran & mtime stabil selama `settle_seconds` = 2 dtk, dan di Windows tidak sedang dibuka program lain). File yang belum siap dicatat `skip_incomplete` dan dicoba lagi di siklus watcher berikutnya; hasil punya kolom baru `skipped_incomplete`.
- `libcore_py/backup.py`: `backup-audio` mengecualikan `_STEMS`, `_CRATES`, `_MASUK`, `VirtualDJ`, `.stfolder`, `.stversions` di akar library (spec S2: stem & crate tidak di-backup). Tetap `robocopy /E` tambah-saja + SHA-256.
- `tests/test_libcore_unit.py`: 3 tes baru (file masih bertambah dilewati lalu dipindah setelah stabil, file dikunci proses lain dilewati, backup mengecualikan folder S2 & tidak menghapus file lama di tujuan). Suite `hub` **21/21 OK**.

## [0.2.2] - 2026-12-17 (AMD-020: Tata Letak Crate Opsi A)
### Diubah
- `libcore_py/exporters/vdj.py`: pisahkan ekspor crate ke `<out_dir>\<NamaCrate>.vdjfolder` (utama, `..\FILE LAGU\...`) dan `<out_dir>\m3u8\<NamaCrate>.m3u8` (subfolder `m3u8`, `..\..\FILE LAGU\...`); `Siapkan Stems.m3u8` tetap di `<out_dir>\`.
- `tests/test_vdj_exporter.py`: verifikasi struktur Opsi A, kedalaman path `..\..` dan `..\..\..` tanpa slash campur, serta tidak ada `.m3u8` crate dobel di akar `_CRATES\` (`17/17` OK).

## [0.2.1] - 2026-12-17 (FIX P6 / AMD-019: Path Relatif Backslash `.vdjfolder` & `.m3u8`)
### Diperbaiki
- `libcore_py/exporters/vdj.py`: ubah `_relative_entry_path` ke pemisah backslash Windows murni (`..\FILE LAGU\...`, tanpa slash campur) dan `_render_vdjfolder` menambahkan `noDuplicates="yes"` serta atribut `size="<bytes>"` per `<song>`, terverifikasi uji fisik Malik di VirtualDJ 2026 (5/5 varian lulus).
- `tests/test_vdj_exporter.py`: tambah uji kedalaman bersarang (`_CRATES\sub` -> `..\..\FILE LAGU\...`), larangan slash campur `/`, dan validasi atribut `size` (`17/17` OK).

## [0.2.0] - 2026-12-17 (Fase P6: Plugin `exporters/vdj`, MyTag AMD-017, Stems AMD-010)
### Ditambahkan
- `libcore_py/exporters/vdj.py`: penulisan MyTag atomik (`GENRE` -> Genre, `ENERGY`/`VOCAL`/`STATUS` -> Comment `[DJHUB: E=... | V=... | S=...]`, WAV `ID3` + `LIST/INFO` `IGNR`/`ICMT`, verifikasi `p1:<hex>` tetap, BPM/Key tidak disentuh), ekspor crate `.m3u8` + `.vdjfolder` berpath relatif ke `_CRATES/`, ekspor `Siapkan Stems.m3u8`, dan pemindai dasbor `"stems siap X/Y"` di `_STEMS/`.
- `libcore_py/cli.py`: subperintah `export-vdj`, `stems-status`, dan `apply-tags` (default `dry-run=True`).
- `tests/test_vdj_exporter.py`: 4 tes unit baru (`17/17 OK` total suite `hub`).

## [0.1.1] - 2026-12-17 (AMD-009: Payload-Hash Bertanda Versi `p1:<hex>`)
### Diubah
- `libcore_py/audio_hash.py`: format payload-hash bertanda versi `p1:<64-hex>` untuk MP3, WAV, FLAC, AIFF, M4A tanpa ffmpeg; format tanpa definisi kini memicu `UnsupportedAudioFormatError` (tanpa fallback ke hash seluruh file).
- `libcore_py/naming.py` & `ingest.py`: kompatibel dengan prefiks `p1:` pada sufiks `[6-hash]` dan karantina file rusak.
- `tests/test_spec_conformance.py`: uji otomatis 15 fixture biner sintetis + 1 unsupported di `00_PUSAT_PANDUAN\spec\fixtures\payload-hash\`.

## [0.1.0] - 2026-12-17 (Fase P2: `libcore-py` + DJ Hub Lite)
### Ditambahkan
- Paket `libcore_py` lengkap (S1-S9, AMD-006/007/008): `marker`, `scope`, `audio_hash`, `naming`, `hlc`, `events`, `reconciler`, `ingest`, `backup`, `cli`.
- Uji unit dan uji kesesuaian otomatis terhadap `00_PUSAT_PANDUAN\spec\fixtures\*.json`.
- Uji integrasi 200 file pada salinan `C:\dj-test` (subfolder bersarang, pindah file, hapus -> `missing` lokal, duplikat, file rusak, idempoten, rebuild SQLite).
- Kemasan portabel DJ Hub Lite di `E:\MAIN\LIBRARY DJ\_TOOLS\dj-hub-lite\`.
