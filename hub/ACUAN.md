# ACUAN - `dj-hub` (`libcore-py` + DJ Hub Lite)

Terakhir dicek: 2026-12-18

## 1. Ringkasan
- Implementasi Python Library Spec v1 (`libcore_py`) dan CLI portabel **DJ Hub Lite** untuk ekosistem DJ Environment milik Malik.
- Dikemas portabel di `E:\MAIN\LIBRARY DJ\_TOOLS\dj-hub-lite\` agar dapat dijalankan di PC/laptop Windows mana saja tanpa instalasi.

## 2. Stack & Aturan Inti
- **Bahasa:** Python 3.13/3.14 (tanpa dependensi eksternal wajib; memakai `ffprobe` & opsional `fpcalc`).
- **Kontrak:** `C:\08_VIBECODE_PROJECT\djlibandro\00_PUSAT_PANDUAN\spec\spec.md` (S1-S9 + AMD-006/007/008).
- **Cache SQLite:** Hanya lokal di `%LOCALAPPDATA%\djhub\<library_id>\catalog.db` (dilarang di folder sinkron; selalu bisa dibangun ulang).
- **Keamanan File:** Default `dry-run=True`, tulis atomik `.tmp` -> rename, tanpa overwrite, tanpa hapus permanen, file milik Malik di `FILE LAGU` tidak pernah diubah/diganti nama.
- **Backup:** `dj-hub backup-audio` memakai `robocopy /E` (dilarang `/MIR` & `/PURGE`) + verifikasi SHA-256 100%; mengecualikan `_STEMS`, `_CRATES`, `_MASUK`, `VirtualDJ`, `.stfolder`, `.stversions` (spec S2).
- **Watcher `_MASUK`:** file hanya dipindah bila sudah selesai disalin (ukuran stabil 2 dtk + tidak dikunci program lain); yang belum siap = `skip_incomplete`, dicoba siklus berikutnya.

## 3. Cara Menjalankan & Tes
- Tes unit & kesesuaian spec: `python -m unittest discover -s tests -v` (saat ini: **29/29 OK**, termasuk P8 `audit` & penanda salinan backup, termasuk `exporters/vdj.py`, fixture S8 Comment idempoten, dan P7 `sources`/`dashboard`).
- Jalankan CLI:
  - Status library: `python -m libcore_py.cli status --root "E:\MAIN\LIBRARY DJ"`
  - Status stems (AMD-010): `python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" stems-status`
  - Ekspor crate & `Siapkan Stems.m3u8` (default dry-run; tambah `--apply` untuk tulis nyata): `python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" export-vdj`
  - Dasbor Hub (hanya baca, P7): `python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" dashboard` (`--no-sync` untuk lewati Syncthing)
  - Cek siap club CDJ (hanya baca, R2): `python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" club-check --all-songs --usb "J:\"` (`--target nxs2|old`, `--crate`, `--folder`)
  - Cue djay ke VirtualDJ (R2c, dari database djay di PC; default dry-run, `--apply` nyata; otomatis di `watch --apply`): `python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" djay-cues` (dari USB ekspor djay: tambah `--usb "J:\"`)
  - Backup database VirtualDJ & djay (R2): `python -m libcore_py.cli backup-appdata --dest "C:\backup\app-data"`
  - Tautkan link SoundCloud ke lagu (default dry-run; `--apply` nyata; otomatis di `watch --apply`): `python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" link-sources`
  - Terapkan MyTag dari event ke file audio (default dry-run; AMD-017): `python -m libcore_py.cli --root "E:\MAIN\LIBRARY DJ" apply-tags`
- Build portabel: `py -3.14 -m PyInstaller --onedir --console --name dj-hub-lite libcore_py\cli.py`
