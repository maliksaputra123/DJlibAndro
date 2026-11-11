# Daftar Lisensi Dependensi & Skill (LISENSI.md)

Terakhir diperbarui: 2026-11-11 (Siklus 4)
Rujukan versi: [`gradle/libs.versions.toml`](../gradle/libs.versions.toml), [`desktop/requirements.txt`](../desktop/requirements.txt), dan [`C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\MODULES.lock.md`](C:/Users/BAJAK-LAUT/.gemini/config/skills/semua/MODULES.lock.md).

---

## 1. Dependensi Aplikasi Android (`app/build.gradle.kts`)

| Komponen / Artefak | Versi | Lisensi | Keterangan Pemakaian |
|---|---|---|---|
| Kotlin & Coroutines (`kotlinx-coroutines-test`) | `2.3.20` / `1.10.2` | Apache-2.0 | Bahasa inti, concurrency, dan pengujiaan coroutine |
| AndroidX Core / Activity / Lifecycle / Navigation3 | `1.18.0` / `1.13.0` / `2.10.0` / `1.0.1` | Apache-2.0 | Komponen dasar Android, edge-to-edge, backstack Nav3 |
| Jetpack Compose BOM & Material3 (`material-icons-extended`) | `2026.03.01` | Apache-2.0 | UI deklaratif & ikon outline standar |
| AndroidX Room (`runtime`, `ktx`, `compiler`, `paging`, `testing`) | `2.7.2` | Apache-2.0 | Persistensi SQLite v5 & PagingSource |
| AndroidX Paging (`paging-compose`, `paging-common`, `paging-testing`) | `3.5.1` | Apache-2.0 | List virtualisasi Inbox & Library |
| AndroidX ProfileInstaller | `1.4.1` | Apache-2.0 | Kompilasi `baseline-prof.txt` pada perangkat |
| AndroidX Media3 (`exoplayer`, `exoplayer-hls`, `session`) | `1.5.1` | Apache-2.0 | Pemutaran preview MP3/HLS & MediaSession service |
| OkHttp (`okhttp`, `mockwebserver` test-only) | `4.12.0` | Apache-2.0 | Klien HTTP SoundCloud, `LinkValidator` SafeDns, dan server simulasi uji |
| Kotlinx Serialization JSON | `1.8.0` | Apache-2.0 | Parsing DTO API SoundCloud & serialisasi `.djcrate` |
| Coil (`coil-compose`) | `2.7.0` | Apache-2.0 | Pemuatan thumbnail & cache disk 25 MB RGB_565 |
| JUnit (`junit`) & Robolectric (`robolectric`) *(test-only)* | `4.13.2` / `4.14.1` | EPL-1.0 / MIT | Pengujian JVM & SQLite lokal tanpa emulator |

---

## 2. Dependensi Aplikasi Desktop DJ Crate (`desktop/`)

| Komponen / Runtime | Versi | Lisensi | Keterangan Pemakaian |
|---|---|---|---|
| Python Runtime | `3.14` | PSF License | Bahasa & stdlib (`json`, `urllib`, `webbrowser`, `unittest`, `ctypes`) |
| `pywebview` | `6.2.1` | BSD-3-Clause | Bridge Python <-> WebView2 desktop GUI |
| PyInstaller *(build-time tool)* | `6.22.3` | GPLv2 with Bootloader Exception | Bundling executable mandiri `DJCrate.exe` (tidak mengubah lisensi skrip user) |
| Microsoft Edge WebView2 Evergreen *(OS component)* | System | Microsoft Proprietary (system redistributable) | Mesin peramban rendering `desktop/web/*` |

---

## 3. Modul Skill Global `semua` & Alat Proyek (`W9`)

Seluruh 11 modul skill dikonfirmasi dari berkas `LICENSE` masing-masing di `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\licenses\`:

| Modul / Repo | Sumber | Commit SHA / Digest | Lisensi (Terverifikasi File) | Catatan |
|---|---|---|---|---|
| `caveman` | `.agent/skills/caveman` | `0bf09a0a...571cc` | Apache-2.0 + MIT (`NOTICE`) | Mode ringkas & Boundaries prose |
| `ponytail` | `.agent/skills/ponytail` | `1316a2f3...957f2` | MIT | Diff minimal tanpa memangkas validasi |
| `ui-ux-pro-max` | `.agent/skills/ui-ux-pro-max` | `ea087c34...7b439f9` | MIT | Referensi `--stack jetpack-compose` & web |
| `superpowers` | `.agent/skills/superpowers` | `82c5c886...fe36ba` | MIT | Alur TDD, debugging, review, verifikasi |
| `no-ai-slop` | `https://github.com/petergyang/no-ai-slop` | `000650b156983f5159695b441477f4e63b25dc85` | MIT | Penyuntingan UI copy menjaga voice |
| `taste-skill` | `https://github.com/Leonxlnx/taste-skill` | `f6b76575f949707b4e3c37cd86cb44b0b98643e8` | MIT | Audit inspeksi desktop multi-lebar (no site build) |
| `anti-slop` | `https://github.com/miqdadbadjuber/anti-slop` | `3b75daa1fb6bb4c2b8a3807f82eed50914dee6b2` | MIT (`+LICENSE-web-quality-skills`) | Aturan UI, copywriting, a11y, mobile, comment |
| `impeccable` | `https://github.com/pbakaus/impeccable` | `ec229b48547f24685ffb22aa51c462c5ae27908c` | Apache-2.0 (`+NOTICE.md` MIT) | Audit & kritik desain web (hook = `N/A` Antigravity) |
| `humanizer` | `https://github.com/blader/humanizer` | `b48c832f0f809c1b5658edbb838c2521b72f2413` | MIT | Penyuntingan prosa Inggris panjang |
| `stop-slop` | `https://github.com/hardikpandya/stop-slop` | `8da1f030185bdfe8471220585162991eaeb970e9` | MIT | Gate skor 5 dimensi (`>= 35/50`) |
| `avoid-ai-writing` | `https://github.com/conorbronsdon/avoid-ai-writing` | `30971f1c50c6412a0c414e8c7b15032a32b21939` | MIT (`+NOTICE.md`) | Engine deteksi deterministik `patterns.js` |
