# FIX 11 — Perapian sisa FIX 10 (tanpa perubahan kode produksi)

> **Dasar:** `djlibandro_1.zip`, HEAD `084db54`, build 15 (1.2.0), 249 `@Test` di HEAD (cocok dengan laporan agent). Diperiksa dari kode dan isi APK; Gradle dan HP **tidak** dijalankan di sini. Laporan agent FIX 10 cocok dengan kode untuk P1–P7c, P10a–d, P11 (Paging 3.5.1, `PagingParityTest`, `orderedIds`, `key` + `contentType`, `debounce` Library), P12a (hanya `role` + impor), dan APK memuat string baru (log crash, dialog hapus sumber, batas crate). **FIX 11 tidak mengubah `app/src/main`, tidak menaikkan versi, tidak membangun ulang APK build 15.**

## Temuan

| # | Temuan | Bukti | Paket |
|---|---|---|---|
| 1 | Folder kerja masih berisi berkas mati yang **tidak ada di HEAD**: `app/src/main/java/com/djlibandro/analysis/`, `ui/diag/PlayerDiag.kt`, `ui/components/NowPlayingSheet.kt`, `ui/library/AnalysisQueueHeader.kt`, `ui/library/EditBpmKeyDialog.kt`, `app/src/test/java/com/djlibandro/analysis/`, `ui/diag/PlayerDiagTest.kt`, `native/`, `docs/benchmark/`. `PlayerDiag.kt:51` memakai `BuildConfig.PLAYER_DIAG` yang sudah dihapus, jadi bila berkas ini ada saat build, kompilasi **gagal** | `git status --short` di zip (`??`), `git ls-files` kosong, tanggal ubah 17–19 Okt | P1 |
| 2 | `apple-music.design.md` masih `??`, padahal P8 menugaskan commit dokumen | `git status --short` | P1 |
| 3 | Tes bisa macet selamanya (penyebab macet ±22 menit): `SoundCloudScannerRobustnessTest.kt:237` `allSourcesStarted.await()` tanpa batas waktu; `join()` di `:77, :120, :171, :241, :242, :390`; `SoundCloudScannerTest.kt:1056, 1085`; `SoundCloudClientRobustnessTest.kt:59`; `SourceDeletionTest.kt:149, 185` `latch.await()`. Kesalahan URL yang memicu macet sudah dibetulkan (`"201"`), tetapi kesalahan serupa akan macet lagi | `grep` di HEAD | P2 |
| 4 | `docs/LOG-SESI.md:1151` menulis "paging-compose 3.3.6"; yang dipakai `paging = "3.5.1"` (`gradle/libs.versions.toml:24`). Entri `F10-P9` tanpa hash (`b4313b7`) dan tanpa koreksi `084db54` | `grep` | P3 |
| 5 | Semua dampak performa build 15 "tidak terukur": belum ada angka gfxinfo, cold start, atau memori | `LOG-SESI.md` dan `ACUAN.md` §7 | P4 |

## Sengaja tidak dikerjakan

| Hal | Alasan |
|---|---|
| Fungsi repository tanpa pemanggil di `main` (`getInboxTracks`, `getTracksForSource`, `getQueueTracksWithLinks`, `getLibraryTracks`, `getTracksForCrate`) | Masih dipakai tes lama; sesuai aturan P11c (dibiarkan dan dilaporkan) |
| `CrashLogger.writeCrashLog` punya nilai bawaan versi ("1.2.0", 15) dan layar Sources membaca log di thread utama | Perubahan kode produksi; dampak sangat kecil. Catat di `ACUAN.md` sebagai utang kecil, kerjakan bila ada FIX berikutnya yang memang mengubah kode |
| Menambah kelas Paging ke `baseline-prof.txt` | Tebakan tanpa data. Tunggu angka dari P4 (gulir pertama setelah cold start) |
| Memasang build 14 sebagai pembanding di HP | **Dilarang**: menurunkan versi butuh uninstall dan **menghapus crate dan Library**. Pembanding tidak tersedia, tulis "tanpa pembanding" |

## Aturan

- Tanpa asumsi: bila bukti berbeda dari tabel ini, berhenti dan laporkan.
- Tidak mengubah `app/src/main`, tidak menaikkan `versionCode`/`versionName`. Boleh: `app/src/test`, `app/build.gradle.kts` (hanya blok `testOptions`), dokumen, `.gitignore`.
- Stage per berkas (tanpa `git add -A`), tanpa push. Satu commit per paket: `F11-P1` … `F11-P3`. P4 tanpa commit kode (laporan + `LOG-SESI.md`).
- Tempel keluaran nyata sebagai bukti. Tanpa klaim "mulus", "lebih cepat", "terverifikasi di HP" tanpa angka dari perangkat.

## PROMPT

### P1 — Folder kerja bersih (tanpa menghapus apa pun secara permanen)

1. Jalankan `git status --short` dan tempel hasilnya.
2. `native/`, `analysis/` dan sebagian berkas di temuan #1 **tidak pernah ada di git**, jadi ini satu-satunya salinannya. **Jangan hapus.** Pindahkan (`Move-Item`) ke `D:\08_VIBECODE_PROJECT\_arsip_fix10\` dengan struktur folder yang sama, lalu tempel isi folder arsip itu.
3. `git status --short` sesudahnya hanya boleh menyisakan `?? apple-music.design.md`.
4. `git add apple-music.design.md`, commit `F11-P1: dokumen desain`.
5. Bukti: `Select-String -Path app\src -Recurse -Pattern "PlayerDiag|PLAYER_DIAG|djlibandro\.analysis|NowPlayingSheet|EssentiaNative"` kosong.
6. `./gradlew.bat testDebugUnitTest` dari folder yang sudah bersih: harus **249 lulus**, 0 gagal, 0 dilewati. Tempel jumlahnya dari laporan HTML, bukan dari ingatan.

### P2 — Tes tidak boleh macet lagi

1. Ganti setiap `await()`/`join()` di berkas pada temuan #3 dengan batas waktu: coroutine `withTimeout(30_000) { ... }`; `CountDownLatch` → `assertTrue(latch.await(30, TimeUnit.SECONDS))`. Tidak mengubah isi asersi.
2. `app/build.gradle.kts`, blok `testOptions { unitTests { ... } }` (`:66`): tambah `all { it.timeout.set(java.time.Duration.ofMinutes(15)) }`. Bila API ini tidak tersedia di AGP/Gradle 9.1 proyek ini, **berhenti dan laporkan**, jangan mencari cara lain.
3. **Bukti bahwa batas waktunya bekerja:** ubah sementara `url.contains("201")` di `SoundCloudScannerRobustnessTest.kt` menjadi `"zzz"`, jalankan hanya tes itu (`--tests "*SoundCloudScannerRobustnessTest*"`), tempel keluaran yang menunjukkan **gagal dalam < 60 detik** (bukan macet), lalu `git checkout -- <berkas itu>`. Pastikan `git diff` berkas itu kosong sebelum commit.
4. Jalankan seluruh tes lagi: 249 lulus. Commit `F11-P2`.

### P3 — Koreksi dokumen

1. `docs/LOG-SESI.md:1151`: "3.3.6" → "3.5.1". Entri `F10-P9`: tambah hash `b4313b7` dan baris koreksi `084db54`.
2. `ACUAN.md`: tambah satu baris di bagian utang kecil: nilai bawaan versi `CrashLogger` dan pembacaan log di thread utama (lihat tabel "Sengaja tidak dikerjakan"). Perbarui **hanya** bagian yang berubah.
3. Commit `F11-P3`.

### P4 — Ukur build 15 di HP (bukan kode)

1. Baca `applicationId` dan nama Activity dari `app/build.gradle.kts` dan `AndroidManifest.xml` (jangan menebak). Jalankan `adb devices` (jalur penuh: `C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe devices`).
2. **Tidak ada HP → tulis "tidak terukur" dan berhenti di P4.**
3. Ada HP: pastikan yang terpasang build 15 (`adb shell dumpsys package <id> | findstr versionName`). **Jangan uninstall.** Tidak perlu memasang ulang bila sudah 1.2.0.
4. Ukur dan tabelkan (J7 Prime, layar 1080×1920; gulir dengan `adb shell input swipe 540 1500 540 500 200`):

| Skenario | Cara | Catat |
|---|---|---|
| Gulir Inbox | `gfxinfo <id> reset`, 20× swipe, `gfxinfo <id>` | % frame patah, p90, p95, frame > 100 ms |
| Gulir Library | sama | sama |
| Cold start | `am force-stop <id>`, `am start -W -n <id>/<Activity>` | TotalTime (3 kali) |
| Memori | setelah dua gulir di atas, `dumpsys meminfo <id>` | TOTAL PSS |

5. Pembanding build 14: **tidak ada** (lihat tabel di atas). Tulis "tanpa pembanding". Tempel data mentah, jangan menyimpulkan "lebih cepat/lambat".
6. Catat di `docs/LOG-SESI.md` (hanya angka dan perangkat; tanpa klaim). Bila ada hasil patah-patah, **laporkan dulu**, jangan memperbaiki.

## Definition of Done

- [ ] P1: `git status --short` bersih kecuali yang disebut; berkas arsip ada di luar repo; `Select-String` kosong; 249 tes lulus dari angka laporan HTML.
- [ ] P2: tidak ada `await()`/`join()` tanpa batas waktu di daftar temuan #3; bukti gagal-cepat tertempel dan berkas dikembalikan; 249 lulus.
- [ ] P3: `LOG-SESI.md` memuat 3.5.1, hash `b4313b7` dan `084db54`; `ACUAN.md` memuat utang kecil.
- [ ] P4: tabel angka mentah atau "tidak terukur".
- [ ] `git diff --stat 084db54..HEAD` tertempel: **tidak ada** berkas di `app/src/main` yang berubah.
- [ ] Tanpa push, tanpa `git add -A`, versi tetap 1.2.0 (15).

## Uji untuk Malik (J7)

Pasang `djlibandro-v1.2.0-build15-release.apk` **menimpa** build 14 (jangan uninstall), lalu jalankan daftar **Uji 0 s.d. 22** di `ACUAN.md` §14.4 dan kirim rekaman layar. Yang paling penting: gulir cepat Inbox/Library (Paging), lagu selesai lanjut otomatis (termasuk layar mati), hapus sumber (termasuk saat scan), dan Sources → "Copy last crash log" bila aplikasi pernah menutup sendiri.
