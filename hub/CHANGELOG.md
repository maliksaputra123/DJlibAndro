# CHANGELOG - `dj-hub`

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
