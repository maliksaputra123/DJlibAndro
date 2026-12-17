# Kartu Aplikasi: `vdj-profile` (alias lama: `rekorbox to virtual dj`)

- `id`: `vdj-profile`
- `git_repo_path`: `C:\08_VIBECODE_PROJECT\djlibandro`
- `version_source`: `vdj_profile:vdj-profile/profile.json`

| Bidang | Nilai |
|---|---|
| Nama | `vdj-profile` (+ `djay/`; alias lama: `rekorbox to virtual dj`) |
| Jenis | Profil portabel & skrip otomasi VirtualDJ 2026 + djay Pro bergaya Rekordbox 7 untuk Pioneer DDJ-FLX4 |
| Path | `C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile` (jalur lama diarsipkan di `_ARSIP\konsolidasi_20261217\`) |
| Repo GitHub | Satu monorepo `djlibandro` (`maliksaputra123/DJlibAndro`, `main`, AMD-011; repo lama `vdj-rekordbox7-flx4` arsip) |
| Versi | Profil `2026-12-12` (VDJ b9644) |
| Status | Selesai fase P0-P10 & Q0-Q10; P6 V1 stem LULUS (AMD-022). Regresi 2026-12-17: 26 PASS / 4 FAIL (4 kunci settings diubah Malik, menunggu keputusan) / 18 UNVERIFIABLE; menunggu 1x tes fisik FLX4 |
| Perintah build/test | `powershell -ExecutionPolicy Bypass -File .\scripts\Check-Secrets.ps1` / `python tests\run_all.py` (dari `vdj-profile\`) |
| Panduan detail | [02-APP-rekorbox-to-vdj.md](../02-APP-rekorbox-to-vdj.md) |
