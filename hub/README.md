# dj-hub (`libcore-py` + DJ Hub Lite)

Program PC portabel untuk mengelola library DJ Malik sesuai **Library Spec v1** (`00_PUSAT_PANDUAN\spec\spec.md`).

## Fitur Utama (v0.1.0 - Fase P2)
- Deteksi akar library via `.djlib/library.json` (S1) dan cakupan `_HUB/config/scope.json` (AMD-007).
- Adopsi library baca-saja yang idempoten (AMD-008: tidak mengubah file Malik; hash sama di path baru -> `track.moved`).
- Pemroses `_MASUK/{soulseek,browser,manual}` -> `FILE LAGU/_BARU` dengan `ffprobe`, penamaan S4, anti-timpa `[6-hash]`, karantina file rusak, dan default `dry-run`.
- Reconciler event log per perangkat (`_HUB/events/<device_id>.jsonl`) ke cache SQLite lokal yang selalu bisa dibangun ulang.
- Perintah `backup-audio` (`robocopy /E` + verifikasi SHA-256).

## Pusat Kendali (v0.4.0, audit A1)
- `doctor`: cek setup lengkap dengan saran perbaikan (dipakai kartu **Setup check** di DJ Crate).
- `services` / `start <layanan|all>`: status & nyalakan Hub Watcher, Syncthing, slskd.
- `phone-info`: alamat PC untuk diisi di HP (Settings › Library & PC).

## Gelombang 2 (v0.5.0)
- `dupes`: cari lagu yang sama beda encode/nama lewat sidik audio (`_TOOLS\bin\fpcalc.exe`). Hanya laporan.
- `tray`: ikon tray DJ Hub (`pythonw -m libcore_py.tray`), butuh `pip install pystray Pillow`.
- `scripts\pasang-dj-hub.ps1 [-Apply]`: pasang/perbaiki layanan Startup + shortcut DJ Crate dari lokasi nyata (default dry-run).

## Menjalankan Tes
```powershell
python -m unittest discover -s tests -v
```
