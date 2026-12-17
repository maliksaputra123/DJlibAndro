# Kartu Aplikasi: `dj-hub` (`libcore-py` + DJ Hub Lite)

- `id`: `dj-hub`
- `git_repo_path`: `C:\08_VIBECODE_PROJECT\dj-hub`
- `version_source`: `python:libcore_py/__init__.py`

| Bidang | Nilai |
|---|---|
| Nama | `dj-hub` (`libcore-py` + DJ Hub Lite) |
| Jenis | Program PC portabel (Python + PyInstaller di `E:\MAIN\LIBRARY DJ\_TOOLS\dj-hub-lite\`) untuk adopsi library, watcher `_MASUK`, event log, Reconciler, `backup-audio` |
| Path | `C:\08_VIBECODE_PROJECT\dj-hub` |
| Repo GitHub | Repo lokal `main` (belum di-push ke GitHub) |
| Versi | `0.1.0` |
| Status | Aktif (Fase P2 LULUS: 11/11 unit+spec test, 200-file test `C:\dj-test` lulus, `dj-hub-lite.exe` & `fpcalc` 1.6.2 di `_TOOLS\`) |
| Perintah build/test | `python -m unittest discover -s tests -v` / `py -3.14 -m PyInstaller --onedir --console --name dj-hub-lite dj_hub_entry.py` |
| Panduan detail | [laporan/P2-dj-hub.md](../laporan/P2-dj-hub.md) |
