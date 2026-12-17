# 02 - Panduan Aplikasi: `djlibandro`

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Aplikasi Android pribadi milik Malik untuk memilah ribuan SoundCloud likes/sumber menjadi library DJ dengan link download tervalidasi dan MyTag manual.
2. Target HP aktif adalah Poco X8 Pro (120 Hz, Android 16); Samsung Galaxy J7 Prime sudah resmi pensiun.
3. Versi sekarang `1.7.0` (build `30`), aktif dipakai harian (1.770 lagu tersimpan, Room v6 non-destruktif), `:libcore` + Local Library + Add Track (P3), tanpa server, dark mode only, dan tanpa BPM/Key.

---

## Ringkasan Fakta Utama

| Bidang | Fakta Terverifikasi | Sumber |
|---|---|---|
| Tujuan | Memilah SoundCloud likes/reposts/playlist di HP, memvalidasi link download, dan mengelompokkan lagu ke Library/Crate DJ secara offline-first. | `ACUAN.md:4,25-40` |
| Path lengkap | `C:\08_VIBECODE_PROJECT\djlibandro` | Scan disk 2026-12-17 |
| Bahasa / teknologi | Kotlin, Jetpack Compose (BOM `2026.03.01`), Navigation Compose, Room SQLite (v5), OkHttp, kotlinx.serialization, Coil, Media3 ExoPlayer. | `ACUAN.md:10-18` |
| Versi sekarang | `versionName = "1.6.4"`, `versionCode = 29` (`compileSdk = 36`, `minSdk = 27`, `targetSdk = 36`, `applicationId = "com.djlibandro"`). | `app/build.gradle.kts:23-29` |
| Repo GitHub + branch | `https://github.com/maliksaputra123/DJlibAndro` (branch utama `main`). | `git remote -v` |
| Kondisi git (awal sesi) | `## main...origin/main` + 13 item untracked di `docs/uji/` (file `docs/uji.zip` dan folder screenshot uji Poco X8 Pro). | `git status --porcelain=v1 -b` |
| Status | **Aktif** (commit terakhir 2026-12-16, terpasang dan teruji di Poco X8 Pro). | `git log -n 1`, `docs/LOG-SESI.md:1486-1502` |

---

## 5 Commit Terakhir

| Hash | Tanggal | Pesan Commit |
|---|---|---|
| `2e83877` | 2026-12-16 | `docs(release): log v1.6.4 build 29 Poco X8 Pro 120Hz verification` |
| `bb43803` | 2026-12-16 | `feat(anim): v1.6.4 Poco 120Hz motion tokens, micro-interactions, and recomposition fixes` |
| `32d53f6` | 2026-12-16 | `docs(release): log v1.6.3 build 28 UI audit, polish, and verification` |
| `1c73088` | 2026-12-16 | `chore(release): wrap Queue actions at 2.0x font and bump to v1.6.3 build 28` |
| `ae3dd04` | 2026-12-16 | `feat(ui): add 120Hz crossfade and color motion honoring reduced animations` |

---

## Cara Menjalankan, Build, dan Test (Dari Dokumen, Tidak Dijalankan di Sesi Ini)

| Kebutuhan | Perintah / Cara | Sumber |
|---|---|---|
| Jalankan unit test Android | `.\gradlew.bat testDebugUnitTest` (dari folder `C:\08_VIBECODE_PROJECT\djlibandro`) | `docs/LOG-SESI.md:1469,1495` |
| Build APK rilis bertanda tangan | `.\gradlew.bat assembleRelease` (membutuhkan `keystore.properties` dan `app/release.jks`) | `app/build.gradle.kts:14-38,242`, `docs/LOG-SESI.md:1501` |
| Pasang update APK tanpa hapus data | `adb install -r app\build\outputs\apk\release\djlibandro-v1.6.4-build29-release.apk` (`adb.exe` ada di `C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe`) | `docs/LOG-SESI.md:1500-1501`, `local.properties:7` |

---

## Hasil Tes Terakhir yang Tercatat

| Tanggal | Ringkasan Hasil | Sumber |
|---|---|---|
| 2026-12-16 | Unit test Android `425/425` lulus (`61` suite, `0` gagal). Scroll 120 Hz Inbox `1.770` lagu di Poco X8 Pro: `1/1.200` janky (`0.08%`, target `< 1%`), `0` missed vsync, p95 `11 ms`, 0 regresi. Cold start median `263 ms`. `assembleRelease` lulus (`3.736.229` byte), `apksigner` valid, audit rahasia APK `0` temuan, data `1.770` lagu utuh setelah `adb install -r`. | `docs/LOG-SESI.md:1486-1502` |

---

## Layar, Fitur, Data Penting, dan Ketergantungan

| Aspek | Detail | Sumber |
|---|---|---|
| Layar / fitur utama | 3 tab utama: **Inbox** (sumber SoundCloud & triage link), **Queue** (antrean download & mirror), **Library** (koleksi final + MyTag + Crate). Layar sekunder: **Sources**, **Crates**, **CrateDetail**, **Settings**, **Diagnostics** (log crash lokal 7 hari), plus **MiniPlayer / ExpandablePlayer**. | `ACUAN.md:12,25-40`, `docs/KEPUTUSAN.md:13` |
| Data penting & lokasi | Database Room SQLite v5 (`djlibandro.db`) di HP Poco X8 Pro (backup OS aktif). **Lokasi rahasia (TANPA nilai):** `C:\08_VIBECODE_PROJECT\djlibandro\keystore.properties` (baris 1-3), `C:\08_VIBECODE_PROJECT\djlibandro\app\release.jks`, dan backup di `C:\backup\keystore\`. | `ACUAN.md:14,21`, `docs/KEPUTUSAN.md:40`, scan disk 2026-12-17 |
| Dokumen yang ada | Root: `ACUAN.md`, `CHANGELOG.md`, `DESIGN.md`, `PRD.md`, `PRODUCT.md`, `README.md`, `RENCANA_FITUR_BARU.md`, `TOTAL_AUDIT_PROMPT.md`. Subfolder `docs/`: `ARSITEKTUR.md`, `KEPUTUSAN.md`, `KEPUTUSAN-MENUNGGU.md`, `LISENSI.md`, `LOG-SESI.md`, `PANDUAN-PENGGUNA.md`, `PERJALANAN-PROYEK.md`, `RISET-ANIMASI-UI.md`, `RISIKO.md`. | Scan folder 2026-12-17 |
| Ketergantungan | Mengambil data langsung dari SoundCloud `api-v2` (tanpa server). Mengekspor file `.djcrate` v1 untuk dibuka oleh desktop **DJ Crate** (`desktop/`). | `ACUAN.md:22`, `desktop/ACUAN.md:15` |

---

## Keputusan Penting & Masalah yang Diketahui

| Kategori | Isi | Sumber |
|---|---|---|
| Keputusan permanen | (1) Tanpa BPM & Key (`native/essentia-lite/` dihapus). (2) Dark mode only (Apple Music dark). (3) Tanpa UI backup/restore manual baru di dalam aplikasi (backup OS aktif). (4) Migrasi Room non-destruktif. (5) UI Inggris, dokumen Indonesia. (6) `PlaybackService` `android:exported="false"` (DR-001). (7) Target HP = Poco X8 Pro, J7 Prime pensiun. | `ACUAN.md:6,19`, `docs/KEPUTUSAN.md:11-30,58` |
| Masalah / tertunda | (1) Instalasi APK debug untuk `connectedDebugAndroidTest` dan Monkey 15k di Poco X8 Pro sempat diblokir `INSTALL_FAILED_USER_RESTRICTED` oleh prompt keamanan HyperOS "Install via USB". (2) Cold start v1.6.4 median `263 ms` (lebih lambat dari baseline v1.6.3 `212 ms`). (3) GitHub Release `v1.6.4` menunggu persetujuan Malik. (4) Beberapa dokumen masih menyimpan teks lama soal J7 Prime / BPM / drive `D:` (lihat [05-DOKUMEN-USANG.md](05-DOKUMEN-USANG.md)). | `docs/LOG-SESI.md:1499,1502`, `05-DOKUMEN-USANG.md` |
