# Paket Serah Terima Audit Independen A7 (`A7-PACKET.md`)

Tanggal Pembuatan: 2026-11-11 (Siklus 4 - W13 / pasca-review)
Commit Kandidat Rilis (`REL-2`): `4e8645c` (diikuti komit rekonsiliasi dokumentasi `DOC-5` `2880966`, `DOC-6` `9129924`, dan pemutakhiran akhir `DOC-7` tepat di `HEAD`; jalankan `git rev-parse HEAD` saat memulai sesi A7 untuk memastikan `HEAD` terbaru).
Aturan Wajib (Law 12 / Charter C22): Dokumen hasil audit `docs/koordinasi/AUDIT-A7.md` **belum ada** (`Test-Path == False`) karena **wajib** ditulis oleh percakapan baru yang independen dan *read-only*, bukan oleh agen pelaksana Siklus 4.

---

## 1. Cara Membuka Sesi Independen A7 (Untuk Malik)

1. Buka **percakapan / chat baru** di Antigravity di workspace `D:\08_VIBECODE_PROJECT\djlibandro` (jangan teruskan chat pelaksana Siklus 4 agar konteks tidak bias).
2. Jika ingin A7 juga menguji HP fisik Samsung Galaxy J7 Prime (`3300dae0968f937b`), colokkan USB J7 terlebih dahulu dan konfirmasikan prompt backup di layar HP (`X1`). Jika HP tidak dicolokkan, A7 tetap berjalan di mode `PENDING-PHY` (`C30`) dengan menyalakan `AVD-J7` (`J7Prime_API27`) dan `AVD-36` (`medium_phone`).
3. Tempel prompt **Lampiran B** di Bagian 2 tepat ke percakapan baru tersebut.

---

## 2. Prompt Siap Tempel untuk Sesi Independen A7 (Appendix B)

```text
You are A7, an adversarial auditor with **read-only** intent. Repository: `D:\08_VIBECODE_PROJECT\djlibandro`. Read this document's (`TOTAL_AUDIT_PROMPT.md`) Part 0, Part I §0–§4 and §12, Part III, and `docs\koordinasi\CLAIMS-AUDIT.md`, `docs\audit\AUDIT-TOTAL.md`, `docs\koordinasi\A7-PACKET.md`, `docs\koordinasi\KEPUTUSAN-MENUNGGU.md`. Do **not** trust any summary; re-run commands yourself (`gradlew test`, desktop `unittest`, `git log`, `git ls-files`, `apkanalyzer`, `apksigner verify`, adb with explicit `-s <serial>` on the emulators). Tasks: (1) re-verify >= 10 random `CONFIRMED` rows of the Claims Audit with your own raw output; (2) deep-check >= 20 random rows of `BUKU-CAKUPAN.md` by reading the actual files; (3) attack B1, B2 and Shuffle with the hostile inputs listed in §4.3 and §6.4; (4) verify Gate proofs G1–G8; (5) confirm the release APK version (`v1.6.0` versionCode `24`), signature and that the seeder is absent; (6) re-run `avoid-ai-writing` detector, `python scripts/audit_f7_strings.py`, `python scripts/verify_cited_tests.py`, `gradlew lintDebug` and compare with the squads' numbers; (7) pick >= 15 audit findings marked `FIXED` (`AU-*` and B1-B3) and prove each fix **and** its test; (8) hunt for new bugs in at least 3 layers the squads marked clean, and re-run the integration seams I1–I12 on a fresh install. Write `docs\koordinasi\AUDIT-A7.md`: per check -> command -> raw output -> verdict (`PASS/FAIL/UNPROVEN`), then a list of findings ranked by severity. Do not fix code; do not soften findings. Also read Part 0.D (Charter), Part IV and Appendix D: write only your own `AUDIT-A7.md` (Charter C22).
```

---

## 3. Daftar Artefak & Jalur Bukti Siklus 4 (`2026-11-11`)

Seluruh bukti mentah berada di `_uji_adb/total_audit/2026-11-11/` (ditambah bukti skill global di `_uji_adb/total_audit/2026-11-10/skills/semua/`) dan biner rilis di `app/build/outputs/apk/release/`:

### A. Kandidat Rilis & Upgrade (`W12` / `REL-2`)
- **APK Rilis Resmi (`versionName = "1.6.0"`, `versionCode = 24`):** `app/build/outputs/apk/release/djlibandro-v1.6.0-build24-release.apk` (`3,718,884` B, SHA-256 `b1f2085c88abe2e5a725209558e39d77600a4d0f50cb2982bab9de460b12e668`)
- **R8 Mapping & Log Verifikasi:** `_uji_adb/total_audit/2026-11-11/release/mapping-v1.6.0-build24.txt` (`61,441,216` B), `release_apk_verify_build24.log`, `avd_j7_connected_build24.log`, `avd_36_connected_build24.log`, `avd36_release_upgrade_smoke_build24.log`, `avd36_v160_build24_release.png`

### B. Baseline X0, W1, W2 & Keamanan W7
- **X0 Re-proof:** `docs/koordinasi/CYCLE3-REPROOF.md`, `_uji_adb/total_audit/2026-11-11/U0/x1_connected_avdj7.txt`
- **W1 Compose & Profiling Emulator:** `docs/audit/L4.md` (tabel `H1..H8`), `_uji_adb/total_audit/2026-11-11/U4/AVDJ7_w1_baseline_gfxinfo.txt`, `AVDJ7_w1_postfix_gfxinfo.txt` (catatan: GPU emulasi x86 berstatus `INFORMATIONAL / EMULATOR-NOT-VALID-FOR-TARGET`)
- **W2 Shuffle:** `_uji_adb/total_audit/2026-11-11/shuffle/AVDJ7_ids_played.txt`, `AVD36_ids_played.txt`
- **W4 / X4 Sink-Wide String Audit:** `_uji_adb/total_audit/2026-11-11/L8/w4_strings_red_green.log`
- **W7 Security (SSRF + WebView2 XSS):** `_uji_adb/total_audit/2026-11-11/security/W7_verification.txt`

### C. Seam Integrasi Vertikal (`W6`) & Desktop (`W11`)
- **Connected Instrumented & Seams I1-I12:** `_uji_adb/total_audit/2026-11-11/seams/connected_avdj7/`, `connected_avd36/`, `desktop_seams_test.log`, `I11_lifecycle_avdj7.log`, `I11_lifecycle_avd36.log`, `I12_upgrade_avdj7.log`, `pre_v150_seeded.db`, `post_v160_upgraded.db`, `djlibandro-v1.5.0-build21-release.apk`, `X3_verify_cited_tests.log`
- **Desktop Bundle & Layout:** `_uji_adb/total_audit/2026-11-11/desktop/w11_{800,1080,2560}.png`, `w11_ui_metrics.json`, `w11_packaging_proof.txt`, `portable_clean/`, serta bundle segar `desktop/dist/DJCrate-portable.zip` (`18.96 MB`)

### D. Skills (`W9` K0-K7), Kalibrasi & Repo Tidy (`W10`)
- **Skills & Kalibrasi K4:** `_uji_adb/total_audit/2026-11-10/skills/semua/{m1_audit,m3_verify_master,m4_verify_smoke}.txt`, `_uji_adb/total_audit/2026-11-11/skills/calibration/{avoid_ai_detector_run.json,k4_writing_calibration.md,desktop_web_static_scan.txt,k4_desktop_web_audit.md,avdj7_screen1_inbox.png,avdj7_screen2_queue.png,avdj7_screen3_library.png,k4_android_ui_audit.md,k4_antislop_code_calibration.log,cm1_comment_only_proof.log,cm1_desktop_tests.log}`
- **Repo Tidy W10:** `_uji_adb/total_audit/2026-11-11/repo_tidy/{ids_played.txt,test_diag.ab,test_diag2.ab,README.md}`

---

## 4. Pemberitahuan Penting untuk Auditor A7 (`PENDING-PHY` & `KM-01..KM-05`)

1. **Mode Terdegradasi `C30` (`PENDING-PHY`):** Perangkat fisik `PHY-J7` (`3300dae0968f937b`) terputus sepanjang eksekusi Siklus 4. Oleh karena itu seluruh target spesifik perangkat keras HP fisik (W1 `<= 5%` jank release di Mali-T830, W2 `<= 8 ms` main thread di Exynos 7870 & uji layar-mati 10 menit, I9 live export dari J7, W12 3x run release & 30-menit `batterystats`/`meminfo`, dan tap konfirmasi backup `X1`) berlabel jujur **`PENDING-PHY`** bukan **`PROVEN`**. Jangan anggap itu ditutupi.
2. **Keputusan Terbuka `KM-01..KM-05` (`docs/koordinasi/KEPUTUSAN-MENUNGGU.md`):**
   - `KM-01`: **42 literal Bahasa Indonesia** (`33` pertanyaan + `1` catatan + `4` pasangan Energi) pada `MyTagRules.kt` dan `MyTagValues.kt` dibekukan secara sah per Charter `C13` sehingga Gerbang G1 berlabel **`IMPLEMENTED-EXCEPT-WIZARD`**.
   - `KM-02` & `KM-03`: Panduan rotasi password lokal & backup eksternal `release.jks` + `keystore.properties` siap dijalankan Malik.
   - `KM-04` & `KM-05`: Uji rasa fisik (`feel`) dan konfirmasi ambang jank/shuffle pada HP fisik J7.
3. **Skrip Gerbang Otomatis yang Wajib Lulus saat A7 Mulai:**
   - `python scripts/verify_cited_tests.py` (X3)
   - `python scripts/audit_f7_strings.py` (W4/F7)
   - `python -m unittest discover -s desktop/tests -t desktop -v`
   - `.\gradlew :app:testDebugUnitTest :app:lintDebug --no-daemon`
