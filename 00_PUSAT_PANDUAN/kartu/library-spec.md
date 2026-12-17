# Kartu Kontrak: `Library Spec v1`

- `id`: `library-spec`
- `git_repo_path`: `NONE`
- `version_source`: `static:v1.2 (AMD-009)`

| Bidang | Nilai |
|---|---|
| Nama | `Library Spec v1` |
| Jenis | Kontrak data & interop tunggal (Markdown + 4 JSON Schema + fixtures bersama Python & Kotlin termasuk `payload-hash/`) untuk semua perangkat |
| Path | `C:\08_VIBECODE_PROJECT\djlibandro\00_PUSAT_PANDUAN\spec` (`spec.md`, `schemas\`, `fixtures\`, `validate_spec.py`) |
| Repo GitHub | Satu monorepo `djlibandro` (`main`, AMD-011) |
| Versi | `v1.2` (AMD-009 `p1:<hex>` + AMD-014 WAV) |
| Status | Aktif & tervalidasi (`67/67 PASS` Python termasuk S8 `comment-mytag-cases.json` + `7/7 PASS` Kotlin `:libcore`, tabel telusur S1-S9 9/9 sesuai) |
| Perintah build/test | `python 00_PUSAT_PANDUAN\spec\validate_spec.py` |
| Panduan detail | [spec/spec.md](../spec/spec.md) |
