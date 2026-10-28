# FIX 14 — Rapi-rapi akhir (utang kecil, dokumentasi, repo, folder bukti)

> **Cara pakai:** taruh di `D:\08_VIBECODE_PROJECT\djlibandro\FIX-14_PROMPT.md`, lalu beri agent satu perintah: *"Baca ACUAN.md, lalu kerjakan FIX-14_PROMPT.md butir demi butir."*
>
> **Sifat paket:** merapikan, bukan menambah fitur. Tiga perubahan kode kecil (R1–R3), koreksi dokumen, kebersihan repo, kebersihan folder bukti. Rilis **1.2.2 (build 17)**.
>
> **Dasar:** `djlibandro.zip` (build 15) dan bukti FIX 13/13b. Nomor baris di R1/R2 dibaca dari zip build 15; **berkas itu tidak disentuh FIX 13**, tetapi **verifikasi dulu** (`git blame`/`view`) sebelum mengedit, dan bila baris bergeser, pakai kutipan kode "SEBELUM" sebagai jangkar. `PlaybackService.kt` **berubah** di FIX 13 (commit `e93425f`, `be32b05`, `00b797d`): untuk R3 baca berkasnya dulu, jangan percaya nomor baris dari prompt ini.
>
> **Tidak dijalankan saat prompt ini ditulis:** Gradle dan HP. Yang bertanda **HIPOTESIS** dibuktikan agent dulu.
>
> **Asumsi (koreksi dengan satu edit bila salah):** lihat tabel ISIAN di akhir. Nilai bawaan dipakai bila kolom jawaban tidak diubah.

## PROMPT

Rapikan djlibandro setelah FIX 13/13b dengan tujuh butir: tiga perubahan kode kecil, koreksi dokumen, kebersihan repo, kebersihan folder bukti, dan verifikasi akhir.

### 0. Keadaan yang sudah diketahui (jangan diulang)

| Hal | Status |
|---|---|
| Build 16 (1.2.1) terpasang; HEAD sebelum FIX 14 = `df1ad45` (docs); revert P3 `2d3d109` dan `abb6191` | terbukti (`t1_git.txt`, `t6_git.txt`) |
| Matriks tombol media 15/15 tidak crash di build 16 | terbukti (`p1_matrix_build16_final.txt`) |
| Notifikasi id=1001 "tertinggal" setelah tombol media saat idle | **TIDAK TERBUKTI**: PNG `t3_notif_s1_126.png`/`_127.png` menunjukkan bilah notifikasi tanpa djlibandro pada +15 dtk; `dumpsys activity services` = `(nothing)`; filter `findstr id=1001` mencampur riwayat dan notifikasi aktif. Jangan mengubah kode untuk ini. |
| Uji 2, 3 | LULUS; Uji 5, 6, 7, 10, 12, 13, 17L, 18, 19 belum teruji di build 16 → **bukan bagian FIX 14** |
| P3 (jank Inbox) | dibatalkan; baseline p95 16,2 ms sudah di bawah target; jangan diukur ulang |

### 1. Aturan non-negotiable

- **Lingkup terkunci.** Hanya berkas yang disebut di R1–R7. Temuan lain dicatat (`[area] → [repro] → [akar masalah] → [usulan]`), tidak diperbaiki.
- **Data Malik tidak boleh hilang.** Dilarang `adb uninstall`, `pm uninstall`, `pm clear`, `run-as`, `fallbackToDestructiveMigration`, perubahan skema Room. APK baru hanya `adb install -r` (tanpa `-d`).
- **TDD** untuk R1: ubah tes dulu, harus **gagal** (kompilasi atau asersi), lalu ubah kode. Tes akhir 0 gagal; jumlah tes dilaporkan dari keluaran `.\gradlew.bat testDebugUnitTest` yang dijalankan di sesi ini.
- **Satu butir = satu commit** berawalan `F14-R1:` … `F14-R7:`.
- **Tanpa over-engineering:** tidak ada refaktor di luar diff yang tertulis.
- **Penghapusan berkas hanya setelah arsip** (R4 dan R6), tidak ada `git clean`, tidak ada `rm -rf` di luar jalur yang disebut.
- **Semua keluaran disimpan sebagai berkas** di `D:\08_VIBECODE_PROJECT\_uji_adb\fix14\<tanggal>\` (bukan hanya di folder `brain`/task-log agent).
- **Privasi bukti:** tangkapan layar yang memuat bilah notifikasi/isi pesan HP **dilarang** disimpan; crop ke area aplikasi atau pakai `uiautomator dump`.
- Dilarang klaim "mulus"/"terdengar" tanpa penilaian Malik; itu **PERLU MALIK**.

### 2. Butir kerja

---

#### R1 — `CrashLogger.writeCrashLog`: hapus nilai bawaan versi (utang kecil `ACUAN.md` §10)

**Fakta (zip build 15):**
- `crash/CrashLogger.kt:20`: `fun writeCrashLog(context: Context, throwable: Throwable, versionName: String = "1.2.0", versionCode: Long = 15L)`. Nilai bawaan itu kini salah (build 16) dan akan salah lagi di tiap rilis.
- Satu-satunya pemanggil produksi: `DjLibAndroApplication.kt:22-26`, sudah mengirim `BuildConfig.VERSION_NAME` dan `BuildConfig.VERSION_CODE.toLong()` → aman.
- Pemanggil tes tanpa versi: `CrashLoggerTest.kt:50`, `:60`, `:90` (dan `:38` sudah eksplisit).
- `CrashLoggerTest.kt:48` `writeCrashLog_defaultParameters_recordsCurrentVersion` meng-assert `"App Version: 1.2.0 (15)"` dari nilai bawaan.

**Langkah (TDD):**
1. Tes dulu: ganti tes `:48` menjadi `writeCrashLog_recordsGivenVersion`:
```kotlin
// SEBELUM (:48-56)
fun writeCrashLog_defaultParameters_recordsCurrentVersion() {
    ...
    CrashLogger.writeCrashLog(context, testException)
    ...
    assertTrue(log!!.contains("App Version: 1.2.0 (15)"))
}
// SESUDAH
fun writeCrashLog_recordsGivenVersion() {
    val testException = RuntimeException("Version test")
    CrashLogger.writeCrashLog(context, testException, versionName = "9.9.9", versionCode = 99L)
    val log = CrashLogger.readCrashLog(context)
    assertNotNull(log)
    assertTrue(log!!.contains("App Version: 9.9.9 (99)"))
}
```
   Tiga pemanggil lain (`:50`→dihapus bersama tes lama, `:60`, `:90`) diberi argumen eksplisit `versionName = "1.2.0", versionCode = 15L` (nilai bebas; yang diuji bukan versinya).
2. Kode:
```kotlin
// CrashLogger.kt:20
// SEBELUM
fun writeCrashLog(context: Context, throwable: Throwable, versionName: String = "1.2.0", versionCode: Long = 15L) {
// SESUDAH
fun writeCrashLog(context: Context, throwable: Throwable, versionName: String, versionCode: Long) {
```
3. `git grep -n "writeCrashLog(" -- app/src` → harus **tidak ada** pemanggilan dengan satu-dua argumen saja.

**Selesai bila:** `git grep -n -E '"1\.2\.0"|15L' -- app/src/main/java/com/djlibandro/crash` kosong; `.\gradlew.bat testDebugUnitTest --tests "*CrashLoggerTest*"` lulus (tempel); tes lama dengan nilai bawaan sempat **gagal kompilasi** sebelum langkah 2 (tempel keluaran).

---

#### R2 — Layar Sources: baca log crash di luar thread utama

**Fakta (zip build 15):**
- `ui/sources/SourcesScreen.kt:86`: `var hasCrashLog by remember { mutableStateOf(CrashLogger.readCrashLog(context) != null) }` — membaca berkas (≤ 64 KB) di thread utama saat komposisi pertama.
- `:193-201`: klik tombol "Copy last crash log" juga membaca dan menghapus berkas di thread utama.
- Impor `LaunchedEffect`, `rememberCoroutineScope`, `Dispatchers`, `withContext`, `launch` **belum ada** (hanya `Composable, collectAsState, getValue, mutableIntStateOf, mutableStateOf, remember, setValue`).

**Diff:**
```kotlin
// SEBELUM :86
var hasCrashLog by remember { mutableStateOf(CrashLogger.readCrashLog(context) != null) }
// SESUDAH
var hasCrashLog by remember { mutableStateOf(false) }
val scope = rememberCoroutineScope()
LaunchedEffect(Unit) {
    hasCrashLog = withContext(Dispatchers.IO) { CrashLogger.readCrashLog(context) != null }
}

// SEBELUM :193-201 (isi clickable)
val text = CrashLogger.readCrashLog(context)
if (text != null) {
    clipboardManager.setText(AnnotatedString(text))
    CrashLogger.clearCrashLog(context)
    hasCrashLog = false
}
// SESUDAH
scope.launch {
    val text = withContext(Dispatchers.IO) { CrashLogger.readCrashLog(context) }
    if (text != null) {
        clipboardManager.setText(AnnotatedString(text))
        withContext(Dispatchers.IO) { CrashLogger.clearCrashLog(context) }
        hasCrashLog = false
    }
}
```
Tambahkan impor yang kurang. Tidak ada perubahan tampilan selain tombol muncul sepersekian detik lebih lambat.

**Validasi di HP (ADB, tanpa koordinat):** picu log crash seperti Uji 15 FIX 12 (skrip di `_uji_adb\2026-10-24\`; bila tidak ada: `adb shell am crash com.djlibandro`), buka ulang aplikasi → Sources; dump harus memuat teks `Copy last crash log`; ketuk (pusat `bounds`); dump berikutnya tidak memuat teks itu; `settings`/clipboard tidak dicek (PERLU MALIK bila ingin menempel ke catatan). Simpan dump sebelum/sesudah.

**Selesai bila:** tes unit tetap lulus; dump sebelum memuat tombol, dump sesudah tidak.

---

#### R3 — `PlaybackService.ensureForegroundNotification`: jangan menelan galat diam-diam

**Fakta (laporan FIX 13b, diff `00b797d`):** fungsi `ensureForegroundNotification()` membungkus `startForeground(...)` dengan `catch (_: Exception) { }` kosong.

**HIPOTESIS:** galat yang tertelan membuat kegagalan foreground tak terlihat saat debugging. **Bukti dulu:** baca `PlaybackService.kt` saat ini dan tempel blok `try/catch` dan satu `Log.` yang sudah ada di berkas (bila ada), agar format log mengikuti.

**Perubahan:** hanya tambah log pada `catch` tersebut (`Log.w("PlaybackService", "startForeground gagal", e)` atau pola log yang sudah dipakai berkas lain di proyek). **Dilarang** mengubah logika, urutan panggilan, ID/channel, atau menambah `stopForeground`/`stopSelf`/`cancel(1001)` (butir notifikasi tidak terbukti, lihat §0).

**Selesai bila:** `git diff` untuk butir ini hanya menambah pencatatan di blok `catch` (tempel diff); tes unit `PlaybackServiceTest`/`AudioPreviewPlayerTest` lulus; matriks S1–S4 (R7) tetap 15/15.

---

#### R4 — Kebersihan repo

1. **FIX prompt belum dilacak:** `git status --short` menunjukkan `?? FIX-11_PROMPT.md`, `FIX-12_PROMPT.md`, `FIX-13_PROMPT.md`, `FIX-13b_PROMPT.md`. Konvensi repo: `FIX-1…10_PROMPT.md` dilacak di akar. Ikuti konvensi itu (ISIAN I2): `git add` keempatnya + `FIX-14_PROMPT.md`, satu commit `F14-R4: arsip prompt FIX 11-14`.
2. **`native/essentia-lite/`:** `ACUAN.md` §2 menulis folder ini "telah dihapus bersih" (BPM/key ditiadakan di FIX 3), tetapi folder ada di salinan kerja yang dikirim. **Buktikan:** `git ls-files native` dan `git status --ignored --short -- native` → tempel. Bila **tidak dilacak** dan I1 = HAPUS: arsipkan dulu (`Compress-Archive native D:\08_VIBECODE_PROJECT\_arsip\native-essentia-lite-<tanggal>.zip`), cek ukuran arsip > 0, baru hapus folder. Bila **dilacak git**: jangan hapus; catat dan tanya Malik (ia yang meminta BPM/key dihapus, tetapi riwayat commit-nya ikut terhapus bila di-`git rm`: butuh persetujuan).
3. **Berkas sementara:** `git status --ignored --short` → laporkan semua entri `!!` selain direktori build yang dikenal (`build/`, `.gradle/`, `.kotlin/`, `.agent/`, skills). Jangan menghapus apa pun yang tidak disebut di sini.
4. `.gitignore`: tidak ditambah apa pun kecuali butir 3 menemukan sampah berulang; bila ada, usulkan di laporan, jangan edit.

**Selesai bila:** `git status --short` kosong (kecuali `native/` bila I1 = TANYA); satu commit `F14-R4`; tempel `git ls-files native` dan alasan keputusan `native/`.

---

#### R5 — Dokumentasi: `ACUAN.md` dan `docs/LOG-SESI.md`

Edit **hanya** berikut (setelah R1–R3 selesai dan versi di-bump di R7 langkah 1; tulis `1.2.2 (build 17)`):

- **§1 Status Saat Ini:** FIX 14 selesai, 1.2.2 build 17; satu kalimat ringkasan FIX 13 (crash tombol media dan playlist diperbaiki; P3 dibatalkan).
- **§7 Sedang dikerjakan:** ganti "Menunggu pengujian manual … Versi 1.2.0 (Build 15)" dengan daftar **PERLU MALIK** (§5 prompt ini) untuk build 17.
- **§8:** baris P8 (profiling) diperbarui dengan angka FIX 13 apa adanya: median p95 baseline 16,2 ms (9 run, `baseline_report.txt`), jank 4% M1 (bukan 50,67% seperti FIX 12); **butir B1–B9: JANGAN diubah** (butuh konfirmasi Malik; catat "tetap PERLU MALIK").
- **§10:** hapus "Utang Kecil" (CrashLogger dan thread utama) karena R1/R2 selesai; tambah satu butir "Notifikasi tombol media saat idle: **tidak terbukti** tertinggal (PNG t3 + `services (nothing)`); bila Malik melihatnya di HP, buka FIX baru dengan `dumpsys notification | findstr "NotificationRecord"`".
- **§14:** judul dan §14.1 (nama dan lokasi APK) → `djlibandro-v1.2.2-build17-release.apk`; §14.4: pastikan butir #23 (tombol media saat idle) dan #24 (tambah playlist) ada dan memuat langkah uji manual Malik (headset idle; playlist A).
- **`docs/LOG-SESI.md`:** satu entri "FIX 14" (lanjutkan nomor sesi terakhir): hash commit tiap butir, hasil tes (angka dari `t*_tests.txt`), daftar PERLU MALIK, daftar yang **tidak** dikerjakan (Uji 5/6/7/10/12/13/17L/18/19, B1–B9).
- `git grep -n -E "1\.2\.0|build 15|Build 15" -- ACUAN.md` → tiap sisa harus riwayat sah (log sesi/ keputusan lama), bukan status terkini.

**Selesai bila:** `git grep` di atas hanya menyisakan riwayat; semua angka di dokumen punya jalur berkas bukti.

---

#### R6 — Kebersihan folder bukti (di luar repo)

Jalur: `D:\08_VIBECODE_PROJECT\_uji_adb\`.

1. **Hapus PNG yang memuat notifikasi pribadi:** `fix13\2026-10-25\t3_notif_s1_126.png`, `t3_notif_s1_127.png` (I3 = YA). Kesimpulan di `t3_*.txt` + laporan sudah cukup; tambahkan satu baris `t3_NOTE.txt`: "PNG dihapus karena memuat notifikasi pribadi; bilah tidak menampilkan djlibandro pada +15 dtk".
2. **`fix13\aar_temp\`** (ekstrak AAR Media3 untuk javap, >100 berkas): arsipkan ke `_arsip\aar_temp-<tanggal>.zip` lalu hapus folder. Simpan `MediaSessionService_javap_utf8.txt` dan `MediaNotificationManager_javap_utf8.txt` (bukti P1).
3. Buat `_uji_adb\README.md` (≤ 25 baris): daftar folder (`2026-10-24` = FIX 12, `fix13\2026-10-24/25` = FIX 13/13b, `fix14` = ini), satu baris tiap berkas kunci (matriks, log crash, baseline/c1/c2), dan "cadangan_fix13.ab = 0 byte (cadangan gagal); cadangan valid: `cadangan.ab` 523.434 byte".

**Selesai bila:** `Get-ChildItem -Recurse _uji_adb\fix13 | Measure-Object` tempel jumlah berkas sebelum/sesudah; PNG t3 tidak ada; `README.md` ada.

---

#### R7 — Rilis 1.2.2 dan verifikasi akhir (pada biner terpasang)

1. `app/build.gradle.kts:28-29` → `versionCode = 17`, `versionName = "1.2.2"` (aturan `ACUAN.md` §3.1.4). Commit `F14-R7: rilis 1.2.2 build 17` (setelah R1–R3 lulus tes).
2. `.\gradlew.bat testDebugUnitTest` → `t7_tests.txt` (jumlah; 0 gagal).
3. `.\gradlew.bat assembleRelease`; `apksigner verify --verbose` pada `djlibandro-v1.2.2-build17-release.apk` (tempel); `aapt2 dump badging` → `versionCode='17'`, `versionName='1.2.2'`.
4. Cadangan: `adb backup -f D:\08_VIBECODE_PROJECT\_uji_adb\fix14\cadangan_fix14.ab -noapk com.djlibandro` (Malik menyetujui di HP). Berkas ≤ 1 KB = "cadangan gagal", tulis di laporan, **tetap lanjut** (`install -r` tidak menyentuh data).
5. `adb install -r <apk>`; `dumpsys package com.djlibandro | findstr /i "versionCode versionName"` → `t7_installed.txt`.
6. **Smoke (pada biner terpasang):** buka Inbox → `All`; catat total Inbox/Queue/Library (harus sama dengan sebelum: Inbox 1709, Queue 0, Library 0, atau tulis selisih); putar satu lagu, `dumpsys media_session` memuat `description=<judul>` dan `state=3`; `Next` ×3 (judul berganti tiap langkah). Simpan dump.
7. **Matriks tombol media S1–S4:** pakai skrip yang sama dengan `run_p1_matrix_build16.ps1` (tanpa mengubah logika deteksi) → `t7_matrix.txt` (15 sel). Tunggu ≥ 12 dtk per kunci.
8. **R2 di HP:** validasi dump dari butir R2.
9. Pulihkan pengaturan HP (`wifi_on`, `mobile_data`, `animator_duration_scale`, `font_scale`, `stay_on_while_plugged_in`) dan tempel `settings get`.

**Selesai bila:** tes 0 gagal, APK 1.2.2 build 17 terpasang dan terverifikasi, smoke lolos, matriks 15/15 tidak crash, Inbox/Queue/Library sama dengan sebelum (atau selisih dilaporkan tanpa menebak sebab).

### 3. Yang DILARANG di FIX 14

- Mengubah logika `PlaybackService` (R3 hanya pencatatan), menambah `stopForeground/stopSelf/cancel`.
- Mengukur ulang gulir/jank, menambah kandidat performa, menyentuh `InboxScreen.kt`, `TrackRow.kt`, `ArtworkView.kt`.
- Menjalankan Uji 5/6/7/10/12/13/17L/18/19 (bukan lingkup).
- Mengubah status B1–B9 di `ACUAN.md` §8 tanpa konfirmasi Malik.
- Skema Room, `MIGRATION_*`, fitur baru.
- `adb uninstall`, `pm clear`, `run-as`, `git clean`, `git push --force`.

### 4. Laporan akhir (format wajib, checklist, tanpa pembuka)

Satu baris per butir: `[ ] Rn — status (LULUS / GAGAL / TIDAK TERBUKTI / PERLU MALIK / DILEWATI) — alasan satu kalimat — jalur berkas bukti`. Lalu tempel: diff R1–R3 (`git show --stat` tiap commit), `git ls-files native` + keputusan, matriks 15 sel, ringkasan tes, hash commit, riwayat perintah `adb` (bukti tanpa `uninstall`/`pm clear`/`run-as`), `git status --short` akhir, dan **berkas yang tidak sempat dibuat**. Temuan baru memakai pola `[area] → [repro] → [akar masalah] → [fix] → [bukti validasi]`, urut severity.

### 5. Daftar PERLU MALIK (diteruskan apa adanya)

- [ ] Pasang APK 1.2.2 build 17 di atas versi lama; cek Inbox 1709, Queue 0, Library 0.
- [ ] **Library:** putar lagu dari tab Library, `Next` 5–10×, urutan harus sama dengan daftar (Uji 17L manual).
- [ ] **Notifikasi:** matikan aplikasi (recent apps), tekan tombol headset/media, tunggu 15 dtk, tarik bilah notifikasi: notifikasi "djlibandro" tidak boleh menempel. Bila menempel: kabari, buka FIX baru.
- [ ] **Uji 8:** cabut headset saat lagu berputar (harus jeda otomatis).
- [ ] Video FIX 12 yang belum ditonton (`uji0`, `uji16`, `uji16l`, `uji12`) dan screenshot font 1.3/1.5.
- [ ] Butir B1–B9 di `ACUAN.md` §8 (player fokus): konfirmasi mana yang sudah beres di HP.
- [ ] Tutup manual tab browser yang menumpuk.

## ISIAN (edit bila berubah; kosong = pakai nilai di sini)

| # | Isian | Jawaban |
|---|---|---|
| I1 | `native/essentia-lite/` bila tidak dilacak git | **HAPUS** (setelah diarsipkan). Bila dilacak git: **TANYA** |
| I2 | Lokasi `FIX-*_PROMPT.md` | **Tetap di akar** repo (ikut konvensi FIX-1…10) |
| I3 | Hapus PNG t3 (notifikasi pribadi) | **YA** |
| I4 | Bump versi untuk perubahan kode R1–R3 | **YA** (1.2.2 build 17) |

## Definition of Done

- [ ] R1: nilai bawaan versi hilang; tes gagal-lalu-lulus ditempel; `git grep` bersih.
- [ ] R2: pembacaan log di `Dispatchers.IO`; dump HP sebelum/sesudah ketuk.
- [ ] R3: hanya pencatatan di `catch`; diff ditempel.
- [ ] R4: `git status --short` bersih; keputusan `native/` beralasan; 5 prompt dilacak.
- [ ] R5: dokumentasi konsisten (1.2.2 build 17), tanpa klaim lama; B1–B9 tak diubah.
- [ ] R6: PNG t3 dan `aar_temp` hilang (diarsipkan), `README.md` ada.
- [ ] R7: APK 1.2.2 build 17 terpasang; smoke + matriks 15/15 lolos; pengaturan HP pulih; cadangan dicoba.
- [ ] Tidak ada `uninstall`, `pm clear`, `run-as`, `git clean`; pemasangan hanya `install -r`.
- [ ] Semua keluaran tersimpan sebagai berkas di `_uji_adb\fix14\<tanggal>\`.
