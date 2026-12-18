# Profil Portable VirtualDJ "Rekordbox 7" untuk Pioneer DDJ-FLX4

Profil konfigurasi portable untuk membuat **VirtualDJ v2026 (build 9644)** di Windows terasa seperti **Rekordbox 7** dengan controller **Pioneer DDJ-FLX4**, lengkap dengan **dua layout Stems** (Serato Stems & Rekordbox-saya), mapper keyboard ala Rekordbox, custom skin, dan skrip otomasi PowerShell 5.1.

---

## Mulai Cepat (3 langkah)

| No | Langkah |
|---|---|
| 1 | Tutup VirtualDJ. |
| 2 | Dari folder ini: `powershell -ExecutionPolicy Bypass -File ".\scripts\Import-VDJProfile.ps1"` (backup VirtualDJ dibuat otomatis; tambah `-WhatIf` untuk pratinjau). |
| 3 | Buka VirtualDJ, lalu 4 klik manual: **Licenses** (login), **Controllers** (Keyboard `RB-Style`, FLX4 bawaan pabrik), **Interface** (skin `RB7 Performance`), **Audio** (lihat `docs\AUDIO_SETUP.md`). |

Batal? `.\scripts\Rollback-VDJProfile.ps1` mengembalikan dari backup. Crate & stem dari library diatur DJ Hub (`_CRATES`, `_STEMS`), bukan dari sini.

## Struktur Folder

- `files/Mappers/` — [Keyboard - RB-Style.xml](files/Mappers/Keyboard%20-%20RB-Style.xml) (`93` shortcut RB7; `DDJ-FLX4` memakai mapping bawaan pabrik VirtualDJ)
- `files/Pads/` — [Stems S.xml](files/Pads/Stems%20S.xml), [Stems R.xml](files/Pads/Stems%20R.xml), [RB Pad FX 1.xml](files/Pads/RB%20Pad%20FX%201.xml), [RB Loops.xml](files/Pads/RB%20Loops.xml), [RB Key Shift.xml](files/Pads/RB%20Key%20Shift.xml)
- `files/Skins/` — [RB7 Performance.zip](files/Skins/RB7%20Performance.zip) (turunan `Default:Performance` dengan palet RB7 Dark & indikator ala Rekordbox 7)
- `settings/` — [settings.keep.json](settings/settings.keep.json) (setting portable & indeks `PIFLX4-page*`, tanpa `settings.xml` mentah)
- `reference/` — [stem_ultimate.csv](reference/rekordbox/stem_ultimate.csv), [stems_pad_reference.png](reference/serato/stems_pad_reference.png), [rekordbox_ui/](reference/rekordbox_ui/SOURCES.md), [vdj_now/](reference/vdj_now/)
- `scripts/` — `Detect-VDJHome.ps1`, `Export-VDJProfile.ps1`, `Import-VDJProfile.ps1`, `Rollback-VDJProfile.ps1`, `Set-FLX4PageIndex.ps1`, `Check-Secrets.ps1`
- `docs/` — [TEST_CHECKLIST.md](docs/TEST_CHECKLIST.md), [TODO_SAYA.md](docs/TODO_SAYA.md), [RB7_BEHAVIOR_MATRIX.md](docs/RB7_BEHAVIOR_MATRIX.md), [RB7_FX_MAP.md](docs/RB7_FX_MAP.md), [RB7_GAPS.md](docs/RB7_GAPS.md), [RB7_SKIN_SPEC.md](docs/RB7_SKIN_SPEC.md), [RB7_SKIN_GAPS.md](docs/RB7_SKIN_GAPS.md), [DECISIONS.md](docs/DECISIONS.md), [RB7_PLAN.md](docs/RB7_PLAN.md), [FLX4_PAD_MAP.md](docs/FLX4_PAD_MAP.md), [SHORTCUTS.md](docs/SHORTCUTS.md), [CHANGES.md](docs/CHANGES.md), [AUDIO_SETUP.md](docs/AUDIO_SETUP.md), [STATUS.md](docs/STATUS.md)

---

## Cara Pasang di Laptop Windows Baru

1. **Tutup VirtualDJ** jika sedang berjalan.
2. Clone repo private ini dan jalankan script import (gunakan `-WhatIf` dulu jika ingin dry-run):
   ```powershell
   git clone <URL_REPO_PRIVATE_ANDA> "C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile"
   cd "C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile"
   powershell -ExecutionPolicy Bypass -File ".\scripts\Import-VDJProfile.ps1" -WhatIf
   powershell -ExecutionPolicy Bypass -File ".\scripts\Import-VDJProfile.ps1"
   ```
   *(Script otomatis membuat backup lengkap folder VirtualDJ Anda sebelum mengubah apa pun, tanpa `Cache\` dan tanpa file stems.)*
3. Buka **VirtualDJ** dan selesaikan **4 langkah manual**:
   - **Settings → Licenses:** Login akun VirtualDJ Anda dan klik **Authorize computer** (lisensi tidak disimpan di repo).
   - **Settings → Controllers:** Pastikan **Keyboard** memakai `Keyboard - RB-Style` dan **DDJ-FLX4** memakai mapping **bawaan pabrik (factory default)**.
   - **Settings → Interface:** Pastikan skin aktif adalah **`RB7 Performance`**.
   - **Settings → Audio:** Atur output sesuai **Skenario A** (soundcard DDJ-FLX4) atau **Skenario B** (speaker laptop) pada [AUDIO_SETUP.md](docs/AUDIO_SETUP.md).

---

## Mengubah Indeks Halaman Pad FLX4 (`BEAT JUMP` / `SHIFT + BEAT JUMP`)

Jika saat tes fisik tombol **`BEAT JUMP`** atau **`SHIFT + BEAT JUMP`** belum mengarah ke `Stems S` / `Stems R`:
1. Tutup **VirtualDJ**.
2. Jalankan (misal indeks asli ternyata `3` dan `7`):
   ```powershell
   powershell -ExecutionPolicy Bypass -File ".\scripts\Set-FLX4PageIndex.ps1" -StemsSPage 3 -StemsRPage 7
   ```
3. Lihat opsi cadangan (`pad_page` di mapper) di [FLX4_PAD_MAP.md](docs/FLX4_PAD_MAP.md).

---

## Rollback & Pemindaian Rahasia

- **Undo perubahan terakhir:** Tutup VirtualDJ lalu jalankan `.\scripts\Rollback-VDJProfile.ps1`.
- **Simpan perubahan dari mesin ini ke repo:** Tutup VirtualDJ lalu jalankan `.\scripts\Export-VDJProfile.ps1`, diikuti `.\scripts\Check-Secrets.ps1` sebelum `git commit`.
