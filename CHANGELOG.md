# CHANGELOG - `dj-hub`

## [0.1.0] - 2026-12-17 (Fase P2: `libcore-py` + DJ Hub Lite)
### Ditambahkan
- Paket `libcore_py` lengkap (S1-S9, AMD-006/007/008): `marker`, `scope`, `audio_hash`, `naming`, `hlc`, `events`, `reconciler`, `ingest`, `backup`, `cli`.
- Uji unit dan uji kesesuaian otomatis terhadap `00_PUSAT_PANDUAN\spec\fixtures\*.json`.
- Uji integrasi 200 file pada salinan `C:\dj-test` (subfolder bersarang, pindah file, hapus -> `missing` lokal, duplikat, file rusak, idempoten, rebuild SQLite).
- Kemasan portabel DJ Hub Lite di `E:\MAIN\LIBRARY DJ\_TOOLS\dj-hub-lite\`.
