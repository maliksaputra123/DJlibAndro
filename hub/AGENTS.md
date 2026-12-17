# AGENTS.md - Aturan Agen untuk `dj-hub` (`libcore-py` + DJ Hub Lite)

## Baca Dulu (Berurutan)
1. `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\KONTEKS-AI.md`
2. `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\PRD\dj-environment-prd.md` (v2.0 FINAL + AMD-006..008)
3. `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\spec\spec.md` (Library Spec v1)
4. `ACUAN.md` di repo ini

## Larangan Keras (PRD §14 & AMD-008)
- Dilarang mengubah, mengganti nama, memindah, atau menghapus file milik Malik di `E:\MAIN\LIBRARY DJ`.
- Dilarang menimpa file (overwrite) dan dilarang menghapus permanen (hapus = `_KARANTINA\dihapus`).
- Dilarang menaruh database SQLite (`catalog.db`) di dalam folder library yang disinkron; cache wajib di `%LOCALAPPDATA%\djhub\`.
- Mode `dry_run` wajib default pada `adopt` dan `ingest`; mode nyata hanya lewat flag eksplisit `--apply`.
- `backup-audio` wajib memakai `robocopy /E` (DILARANG `/MIR` dan `/PURGE`) + verifikasi SHA-256.
- Dilarang rahasia di kode/log/dokumen/git; dilarang force-push; dilarang memakai `C:\djlibandro`.

## Disiplin Kerja & Penutup Sesi (PRD §14 Butir 8)
- Uji wajib hijau (`python -m unittest discover -s tests -v`) termasuk uji kesesuaian `00_PUSAT_PANDUAN\spec\fixtures\`.
- Sebelum menyatakan selesai: perbarui `kartu\dj-hub.md`, `ACUAN.md`, `CHANGELOG.md`, tambah 1 baris di `CATATAN-SESI.md`, jalankan `build-konteks.py` (salin ke `_TOOLS\KONTEKS-AI.md`), dan jalankan `cek-panduan.ps1`.
