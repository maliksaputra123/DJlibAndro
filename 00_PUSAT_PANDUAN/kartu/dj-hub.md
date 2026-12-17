# Kartu Aplikasi: `hub` (alias lama: `dj-hub`)

- `id`: `hub`
- `git_repo_path`: `C:\08_VIBECODE_PROJECT\djlibandro`
- `version_source`: `python:hub/libcore_py/__init__.py`

| Bidang | Nilai |
|---|---|
| Nama | `hub` (`libcore_py` + DJ Hub Lite; alias lama: `dj-hub`) |
| Jenis | Program PC portabel (Python + PyInstaller di `E:\MAIN\LIBRARY DJ\_TOOLS\dj-hub-lite\`) untuk adopsi library, watcher `_MASUK`, event log, Reconciler, `backup-audio` |
| Path | `C:\08_VIBECODE_PROJECT\djlibandro\hub` (jalur lama `dj-hub` diarsipkan di `_ARSIP\konsolidasi_20261217\`) |
| Repo GitHub | Satu monorepo `djlibandro` (`maliksaputra123/DJlibAndro`, `main`, AMD-011) |
| Versi | `0.1.0` |
| Status | Aktif (Fase P5 **LULUS**: `soulseek_worker.py` + `process-requests` di loop `watch`, 13/13 unit+spec test lulus, autostart Windows `Startup\DJHub-Watcher.lnk` & `Startup\DJHub-Slskd.lnk`, `slskd 0.26.2` share `C:\dj-share` saja) |
| Perintah build/test | `python -m unittest discover -s tests -v` (dari `hub\`) |
| Panduan detail | [laporan/P2-dj-hub.md](../laporan/P2-dj-hub.md) |
