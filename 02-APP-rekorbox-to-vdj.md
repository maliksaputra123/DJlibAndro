# 02 - Panduan Aplikasi: `rekorbox to virtual dj` (+ modul `djay Pro`)

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Proyek profil portabel dan skrip otomasi agar VirtualDJ 2026 (dan djay Pro di subfolder `djay/`) terasa semirip mungkin dengan Rekordbox 7 untuk controller Pioneer DDJ-FLX4.
2. Kedua jalur (VirtualDJ fase P0-P10 dan djay Pro fase Q0-Q10) sudah lulus 3x regresi otomatis dengan `0 FAIL` dan `0 FLAKY` pada 2026-12-12.
3. Yang tersisa hanyalah 1x tes fisik tombol langsung di unit DDJ-FLX4 oleh Malik.

---

## Ringkasan Fakta Utama

| Bidang | Fakta Terverifikasi | Sumber |
|---|---|---|
| Tujuan | Menyamakan shortcut keyboard (93 tombol), 8 halaman pad FLX4 (termasuk Stems S & Stems R), skin `RB7 Performance`, dan 54 pengaturan VirtualDJ 2026 (serta 19 pengaturan + mapping djay Pro) agar sesuai kebiasaan Rekordbox 7. | `profile.json:2-5`, `README.md:9-15`, `docs/STATUS.md:13-15` |
| Path lengkap | `C:\08_VIBECODE_PROJECT\rekorbox to virtual dj` (subfolder djay Pro: `...\djay\`; folder terpisah `C:\08_VIBECODE_PROJECT\rekordbox to djaypro` hanya berisi 1 file prompt). | Scan disk 2026-12-17 |
| Bahasa / teknologi | PowerShell 5.1, Python (`.venv`), XML (mapper, pad, skin VirtualDJ), JSON (`profile.json`, `settings.keep.json`), plist/MIDI mapping (`djay/`). | `README.md:3-15`, `docs/djay/TEST_REPORT_DJAY.md:27` |
| Versi sekarang | Profil diperbarui `2026-12-12` untuk target VirtualDJ `2026 b9644` (referensi Rekordbox `7.3.0`). | `profile.json:4,6`, `docs/STATUS.md:4-5` |
| Repo GitHub + branch | `https://github.com/maliksaputra123/vdj-rekordbox7-flx4.git` (repo PRIVATE, branch utama `main`). | `git remote -v`, `docs/STATUS.md:21` |
| Kondisi git (awal sesi) | `## main...origin/main` + 1 file untracked (`tests/results/run_20261212_195944.json`). | `git status --porcelain=v1 -b` |
| Status | **Selesai fase otomasi (P0-P10 & Q0-Q10)**, menunggu 1x tes fisik FLX4. | `docs/STATUS.md:21-28`, `docs/djay/TEST_REPORT_DJAY.md:29` |

---

## 5 Commit Terakhir

| Hash | Tanggal | Pesan Commit |
|---|---|---|
| `2456d88` | 2026-12-12 | `feat(p4-p10): apply 1-indexed FLX4 pad layout, pass 3x regression with Network Control, add P7/P8/P10 docs and cleanup` |
| `4623a0f` | 2026-12-12 | `feat(djay): remap D1 Beat Jump Stems pads to match stem_ultimate.csv (Instant FX + per-stem Pad FX routing)` |
| `87c4928` | 2026-12-12 | `fix(djay): preserve FLX4 userInfo dimensions, fix cold-start L0-01/non-tautological L3-01/L3-03 tests, and make scripts portable` |
| `a85e37b` | 2026-12-12 | `docs(djay-q10): add final physical FLX4 test checklist and complete Q0-Q10 handover` |
| `218e1ad` | 2026-12-12 | `test(djay-q9): 3x full regression (0 FAIL, 0 FLAKY), test report, OSC off and clean shutdown` |

---

## Cara Menjalankan, Memasang, dan Menguji (Dari Dokumen, Tidak Dijalankan di Sesi Ini)

| Kebutuhan | Perintah | Sumber |
|---|---|---|
| Dry-run pasang profil ke VirtualDJ | `powershell -ExecutionPolicy Bypass -File ".\scripts\Import-VDJProfile.ps1" -WhatIf` (tutup VirtualDJ dulu) | `README.md:21,26` |
| Pasang profil ke VirtualDJ (otomatis backup dulu) | `powershell -ExecutionPolicy Bypass -File ".\scripts\Import-VDJProfile.ps1"` | `README.md:27-29` |
| Ubah indeks halaman pad FLX4 bila perlu | `powershell -ExecutionPolicy Bypass -File ".\scripts\Set-FLX4PageIndex.ps1" -StemsSPage 3 -StemsRPage 7` | `README.md:44` |
| Jalankan harness uji VirtualDJ | `python tests\run_all.py` (memakai `.venv` proyek) | `docs/STATUS.md:15`, `docs/TEST_REPORT.md:4` |
| Cek kebocoran rahasia | `powershell -ExecutionPolicy Bypass -File ".\scripts\Check-Secrets.ps1"` | `README.md:14`, `docs/STATUS.md:21` |

---

## Hasil Tes Terakhir yang Tercatat

| Jalur | Tanggal | Ringkasan Hasil | Sumber |
|---|---|---|---|
| VirtualDJ 2026 (`tests/run_all.py`) | 2026-12-12 | 3x regresi berturut-turut (`50` kasus): tiap run `30 PASS`, `2 DEVIATION_OK` (Stems S & R), `18 UNVERIFIABLE` (butuh tekan fisik FLX4), **`0 FAIL`, `0 FLAKY`**. Settings `54/54` (`100%`) cocok. | `docs/TEST_REPORT.md:10-16,23` |
| djay Pro (`djay/tests/run_all.py`) | 2026-12-12 | 3x regresi berturut-turut (`37` kasus): tiap run `31 PASS`, `2 DEVIATION_OK`, `4 UNVERIFIABLE` (fisik), **`0 FAIL`, `0 FLAKY`**. Settings `19/19` (`100%`) cocok. | `docs/djay/TEST_REPORT_DJAY.md:7-29` |

---

## Dokumen, Data Penting, Ketergantungan, dan Masalah

| Aspek | Detail | Sumber |
|---|---|---|
| Dokumen yang ada | `README.md`, `profile.json`, `docs/STATUS.md`, `docs/TEST_REPORT.md`, `docs/CHECKLIST_TES_AKHIR.md`, `docs/LIBRARY_MIGRATION.md`, `docs/FLX4_PAD_MAP.md`, `docs/AUDIO_SETUP.md`, `docs/DECISIONS.md`, `docs/CHANGES.md`, `docs/SHORTCUTS.md`, serta 11 dokumen djay Pro di `docs/djay/`. | Scan folder 2026-12-17 |
| Data penting & lokasi | Pengaturan VirtualDJ live di `C:\Users\BAJAK-LAUT\AppData\Local\VirtualDJ` (backup di `Documents\VDJ-Backups`). Lisensi VDJ (`license.dat`) TIDAK disimpan di repo. | `README.md:31`, `docs/TEST_REPORT.md:23` |
| Ketergantungan | VirtualDJ 2026 (`build 9644`), djay Pro, Pioneer DDJ-FLX4 (`PIFLX4`). Menjadi fondasi tahap 6 proyek **DJ Environment** (VirtualDJ membaca Library Pusat). | `docs/STATUS.md:4-5,27` |
| Masalah / keterbatasan | (1) 18 kasus VDJ dan 4 kasus djay Pro butuh penekanan fisik FLX4 (`CHECKLIST_TES_AKHIR.md` & `CHECKLIST_TES_AKHIR_DJAY.md`). (2) Beberapa fitur Rekordbox tidak punya padanan native di VDJ (Phrase Analysis, Memory Cue pool terpisah, Groove Circuit, RB Cloud Sync, Needle Lock). | `docs/STATUS.md:14-15`, `docs/djay/TEST_REPORT_DJAY.md:29` |
