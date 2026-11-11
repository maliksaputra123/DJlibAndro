# Rekayasa, Verifikasi & Kalibrasi Skill (SKILLS.md - K0..K7)

Terakhir diverifikasi: 2026-11-11
Master global skill: `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\` (dibangun 2026-11-10 dari `MASTER_SKILL_PROMPT.md`, dibuktikan dengan `verify_master.py` PASS + `T1..T4` `verify_smoke.py` PASS di `_uji_adb/total_audit/2026-11-10/skills/semua/`).
Aturan duplikasi proyek: Enam skill baru (`taste-skill`, `anti-slop`, `impeccable`, `humanizer`, `stop-slop`, `avoid-ai-writing`) terpasang sebagai modul di bawah master global `semua`; tidak digandakan ke `.agent/skills/` agar salinan lokal tidak menimpa skill global.

---

## 1. Evaluasi Langkah K0-K7 (Part II §II.3)

| Langkah | Deskripsi | Status | Ringkasan Bukti & Observasi |
|---|---|---|---|
| **K0** | Preflight tools & deduplikasi `_arsip/alat` | **PROVEN** | Verified on Win11: `node v24.20.0` (>= 22), `npm 11.19.0`, `git 2.55.0.windows.5`. Local `.agent/skills/no-ai-slop/SKILL.md` (`2026-08-01`, SHA-256 `73F87F7F...`) differs from upstream `petergyang/no-ai-slop` (`000650b1...`, SHA-256 `992B365F...`); `semua/modules/no-ai-slop/` holds newer upstream copy while `.agent/skills/no-ai-slop/ANDROID-ADAPTATION.md` (SHA-256 `39815D6B...`) stays in project as djlibandro GPU/token overlay. |
| **K1** | Inventaris modul, pinned SHAs, audit supply-chain & lisensi | **PROVEN** | Semua 11 modul (`caveman`, `ponytail`, `ui-ux-pro-max`, `superpowers`, `no-ai-slop` + 6 modul remote) hash-identical terhadap sumber (`_uji_adb/total_audit/2026-11-10/skills/semua/m3_verify_master.txt`). Audit keamanan & lisensi dicatat di `m1_audit.txt`; tidak ada installer global yang dijalankan (`%APPDATA%\antislop` = False, `%USERPROFILE%\.impeccable` = False). |
| **K2** | Adaptasi proyek (`DESIGN.md`, `PRODUCT.md`, `.gitignore`) | **PROVEN** | Root `DESIGN.md` (pointer tipis ke `docs/design/tokens.md`, `apple-music.design.md`, `ANDROID-ADAPTATION.md`, `desktop/web/style.css`) dan `PRODUCT.md` dibuat; `.gitignore` menambahkan `.impeccable/hook.*`, `.impeccable/config.local.json`, `.taste-skill/`. |
| **K3** | Matriks aktivasi & batas peran | **PROVEN** | Didefinisikan di `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\ROUTER.md` dan `docs/koordinasi/CONFLICTS.md` (satu producer per artefak, detectors/scorers sebagai gate saja, max 2 pass). |
| **K4** | Kalibrasi nyata di material proyek (Copy, Desktop, Android UI, Comment-pass) | **PROVEN** | (1) `k4_writing_calibration.md` (`19` string `strings.xml` + HTML desktop lewat `avoid-ai-writing/detector/patterns.js` = `0 Clean`); (2) `k4_desktop_web_audit.md` + `desktop_web_static_scan.txt` (`800/1080/2560px` & zoom `1.5x/2.0x` overflow 0, fixed `40a6db4`); (3) `k4_android_ui_audit.md` + 3 screenshot `AVD-J7` (`avdj7_screen1_inbox.png`, `screen2_queue.png`, `screen3_library.png`, fixed `SettingsScreen` & `InboxScreen` di `477cf7a`); (4) `k4_antislop_code_calibration.log` (kalibrasi 2 file + `verify_comment_only_diff.py` RED->GREEN exit 0). |
| **K5** | Log konflik & overlap skill | **PROVEN** | `docs/koordinasi/CONFLICTS.md` mencatat override `R3` Malik (`semua`) beserta aturan konflik `K0-K12` dan penolakan `REJECTED - TOKEN CONFLICT`. |
| **K6** | Dokumentasi & panduan instalasi ulang | **PROVEN** | `docs/koordinasi/SKILLS.md`, `docs/koordinasi/CONFLICTS.md`, `docs/LISENSI.md`, `docs/uji/PANDUAN-UJI-ADB.md` (bagian Skills). |
| **K7** | Review keamanan & cakupan hook | **N/A - no hook for this harness** | `semua/modules/impeccable/reference/hooks.md` (L5, L17, L21) hanya menyediakan hook per-edit untuk Claude Code, Codex, Cursor, Grok Build, GitHub Copilot, dan Hermes Agent (serta session hook shell non-Windows `.gemini/settings.json`). Antigravity IDE tidak memiliki hook otomatis dari `impeccable`; engine binary tidak diunduh dan `DO_NOT_TRACK=1` dijaga. |

---

## 2. Daftar Modul, Commit SHA & Lisensi (`semua/MODULES.lock.md`)

| Modul | Sumber / Repo | Commit SHA / Digest | Lisensi | Catatan & File Terpasang |
|---|---|---|---|---|
| `caveman` | `.agent/skills/caveman` (`caveman-3.0.0`) | `SKILL.md` SHA-256 `0bf09a0a...571cc` | Apache-2.0 + MIT | 2 file (8,957 B); `ANDROID-ADAPTATION.md` tinggal di proyek |
| `ponytail` | `.agent/skills/ponytail` (`ponytail-4.10.0`) | `SKILL.md` SHA-256 `1316a2f3...957f2` | MIT | 1 file (6,637 B) |
| `ui-ux-pro-max` | `.agent/skills/ui-ux-pro-max` (`v2.15.0`) | `SKILL.md` SHA-256 `ea087c34...7b439f9` | MIT | 70 file; path `search.py` diperbaiki di `semua/PATHS.md` |
| `superpowers` | `.agent/skills/superpowers` (`v7.0.0`) | `using-superpowers` `82c5c886...fe36ba` | MIT | 74 file, 15 sub-skill; mapping tool Antigravity |
| `no-ai-slop` | `https://github.com/petergyang/no-ai-slop` | Commit `000650b156983f5159695b441477f4e63b25dc85` | MIT | Global pakai upstream `2026-09-01` (`992b365f...`); lokal `.agent/skills/no-ai-slop` simpan `ANDROID-ADAPTATION.md` (`39815d6b...`) |
| `taste-skill` | `https://github.com/Leonxlnx/taste-skill` | Commit `f6b76575f949707b4e3c37cd86cb44b0b98643e8` | MIT | 1,631 file; mode inspect multi-lebar saja (`R10`), dilarang full website build |
| `anti-slop` | `https://github.com/miqdadbadjuber/anti-slop` | Commit `3b75daa1fb6bb4c2b8a3807f82eed50914dee6b2` | MIT | 18 file (`antislop` + 5 sub-skill + rules `R-01..R-38`); folder `cli/` dibuang (`N4`), mode stated per task (`R8`) |
| `impeccable` | `https://github.com/pbakaus/impeccable` | Commit `ec229b48547f24685ffb22aa51c462c5ae27908c` | Apache-2.0 (`+NOTICE.md`) | 58 file; `live` & pengunduhan binary diblokir (`N4`), hook = `N/A - no hook for this harness` |
| `humanizer` | `https://github.com/blader/humanizer` | Commit `b48c832f0f809c1b5658edbb838c2521b72f2413` | MIT | 3 file; untuk prosa Inggris panjang saja |
| `stop-slop` | `https://github.com/hardikpandya/stop-slop` | Commit `8da1f030185bdfe8471220585162991eaeb970e9` | MIT | 4 file; scoring gate `>= 35/50` |
| `avoid-ai-writing` | `https://github.com/conorbronsdon/avoid-ai-writing` | Commit `30971f1c50c6412a0c414e8c7b15032a32b21939` | MIT | 662 file; engine `detector/patterns.js` dijalankan lokal via Node (`v24.20.0`) |

---

## 3. Reproducibility & Uninstall Notes

- **Verifikasi ulang integritas `semua`**:
  ```powershell
  py -3 "C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\tools\verify_master.py" "_uji_adb\total_audit\2026-11-10\skills\semua" "<SOURCES_JSON>"
  py -3 "C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\tools\verify_smoke.py" "_uji_adb\total_audit\2026-11-10\skills\semua"
  ```
- **Re-run kalibrasi proyek W9**:
  ```powershell
  node "<temp>\run_detector.js" # menjalankan modules/avoid-ai-writing/detector/patterns.js ke strings.xml
  python scripts/verify_comment_only_diff.py --staged --require-changes
  ```
- **Re-install dari nol**: Clone tiap repo pada commit SHA tabel di atas (`git -c core.autocrlf=false`), salin sub-folder skill tanpa `cli/`/`install.sh`/`.git`, lalu tempatkan di `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\modules\`.
- **Uninstall bersih**: Hapus folder `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\`; proyek tidak memiliki hook manifest eksternal atau `%APPDATA%\antislop`.
