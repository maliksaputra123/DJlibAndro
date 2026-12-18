# Kartu Aplikasi: `DJ Crate` (Desktop)

- `id`: `dj-crate`
- `git_repo_path`: `C:\08_VIBECODE_PROJECT\djlibandro`
- `version_source`: `python:desktop/app/__init__.py`

| Bidang | Nilai |
|---|---|
| Nama | `DJ Crate` (`desktop/`) |
| Jenis | Aplikasi desktop Windows (Python + pywebview) untuk buka `.djcrate` v1 + tab "Library Hub" (pusat kendali Hub, A1) |
| Path | `C:\08_VIBECODE_PROJECT\djlibandro\desktop` |
| Repo GitHub | Satu repo dengan `djlibandro` (`maliksaputra123/DJlibAndro`, `main`) |
| Versi | `0.5.0` |
| Status | Aktif (Penutup 2026-12-18: `DJCrate.exe` dibangun ulang ke **0.5.0**, Library Hub "All good", 79 tes OK (1 skip); 0.5.0 R2: kartu **Club ready (CDJ)** di Library Hub; 0.4.1 poles UI U1: Library Hub 4 ringkasan + 2 kolom, 76 tes lulus, exe belum dibangun ulang; 0.4.0 gelombang 2: tombol **Find duplicates by sound** + Show di Explorer, `DJCrate.exe` dibangun ulang dari `DJCrate.spec` (semua modul `libcore_py`), shortcut Desktop **DJ Crate**, 76 tes lulus; 0.3.0 dev, audit A1: Library Hub jadi pusat kendali (Setup check, Start layanan, aksi cepat, sambung HP, pilih folder library), 74 tes lulus, tampilan dicek; 0.2.0: tab Library Hub; `DJCrate.exe` di `dist\` masih build 0.1.0, belum dikemas ulang) |
| Perintah build/test | `py -3.14 -m unittest discover -s tests -v` / `powershell -ExecutionPolicy Bypass -File build.ps1` |
| Panduan detail | [02-APP-dj-crate.md](../02-APP-dj-crate.md) |
