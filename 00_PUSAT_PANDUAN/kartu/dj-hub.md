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
| Versi | `0.6.0` |
| Status | Aktif (R2 2026-12-18: `club-check` siap club CDJ (5 WAV 32-bit float ditemukan), `djay-cues` cue djay ke tag Serato untuk VirtualDJ, otomatis dari database djay di watcher (R2c, MP3/WAV teruji di VirtualDJ), `backup-appdata` DB VirtualDJ & djay, detak PC `_HUB/log/pc-*.json`, cek mingguan 5 langkah + salinan ketiga opsional, suite 62/62 OK, Watcher dinyalakan ulang; U1: ikon tray baru, 52/52 OK; Gelombang 2 2026-12-18: `dupes` (sidik audio fpcalc, hanya laporan, library asli 187 lagu 0 dobel), ikon tray `tray`, pemasang `scripts\pasang-dj-hub.ps1` (dipasang di PC Malik), `_TOOLS\dj-hub-lite` 0.5.0, suite `52/52` OK; sisa file tes diarsip ke `_ARSIP\sisa_tes_20261218` (event log Hub mulai dari nol); Audit A1 2026-12-18: `doctor`, `services`/`start`, `phone-info`, detak Watcher, dasbor `audio_files`, hapus folder kosong `_MASUK`, suite `39/39` OK, Watcher dinyalakan ulang; Fase P8 2026-12-18: `audit` hanya-baca + `scripts\cek-mingguan.ps1`, auto-root melewati salinan backup, suite `29/29` OK; Fase P7 lulus uji nonfisik, AMD-023: `link-sources` tautkan link SoundCloud ke katalog di watcher, `dashboard` hanya-baca untuk tab Library Hub, suite `26/26` OK; Fase P6: V0 crate+kolom **LULUS** per AMD-021, `exporters/vdj.py` Opsi A + S8 Comment idempoten `18/18` OK; V1 stem **LULUS** (AMD-022); FLX4 & laptop kedua **`BELUM TERBUKTI`**; P5 `slskd 0.26.2` + autostart utuh; Pengamanan langkah 1 (2026-12-17): `/_CRATES` di `.stignore`, watcher `_MASUK` menunggu salin selesai, `backup-audio` mengecualikan `_STEMS`/`_CRATES`/`_MASUK`, suite `21/21` OK) |
| Perintah build/test | `python -m unittest discover -s tests -v` (dari `hub\`) |
| Panduan detail | [laporan/P2-dj-hub.md](../laporan/P2-dj-hub.md), [laporan/P7-soundcloud-dasbor.md](../laporan/P7-soundcloud-dasbor.md) |
