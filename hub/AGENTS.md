# AGENTS.md - `hub\` (`libcore_py` + DJ Hub Lite, dulu `dj-hub`)

Ikuti aturan utama di `..\AGENTS.md` dan `..\00_PUSAT_PANDUAN\KONTEKS-AI.md`.
- Kontrak wajib: `..\00_PUSAT_PANDUAN\spec\spec.md` (S1-S9, AMD-006/007/008/011).
- Mode `dry-run` wajib default pada `adopt` & `ingest`; dilarang menimpa/menghapus permanen atau mengubah file Malik di `E:\MAIN\LIBRARY DJ`.
- Cache SQLite (`catalog.db`) wajib di `%LOCALAPPDATA%\djhub\`, dilarang di folder sinkron.
- `backup-audio` wajib `robocopy /E` (dilarang `/MIR` & `/PURGE`) + verifikasi SHA-256.
- Uji wajib hijau: `python -m unittest discover -s tests -v`.
