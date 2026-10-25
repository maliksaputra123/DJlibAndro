# FIX 13b — Penutupan FIX 13 (bukti P1, pembersihan, koreksi dokumentasi)

> **Cara pakai:** taruh di `D:\08_VIBECODE_PROJECT\djlibandro\FIX-13b_PROMPT.md`, lalu beri agent satu perintah: *"Baca ACUAN.md dan FIX-13_PROMPT.md, lalu kerjakan FIX-13b_PROMPT.md butir demi butir."*
>
> **Dasar:** `fix13.zip` (folder bukti `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\`) dan laporan agent putaran terakhir. Semua angka di bawah dihitung ulang langsung dari berkas di zip itu, bukan dari ringkasan agent.
>
> **Sifat paket ini:** menutup bukti dan dokumentasi. **Tidak ada fitur atau perbaikan kode baru.** Satu-satunya perubahan repo yang diizinkan adalah `ACUAN.md` dan `docs/LOG-SESI.md` (T5).

## PROMPT

Tutup FIX 13 (build 16, `1.2.1`) dengan enam butir: verifikasi biner terpasang, matriks tombol media pada biner itu, pengecekan efek samping notifikasi, pembersihan sumber uji, koreksi dokumentasi, commit. Setiap keluaran **disimpan sebagai berkas** di `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\` (bukan hanya di folder `brain`/task-log agent), supaya bisa di-zip dan diperiksa.

### 0. Keadaan yang sudah diketahui (jangan diulang)

| Hal | Status | Bukti |
|---|---|---|
| Akar masalah crash tombol media | **Terbukti.** Build 15: S1 crash 3/3 (kunci 126, 127, 85), S2–S4 tidak crash. `MediaSessionService.onStartCommand` (Media3 1.5.1): `onGetSession()` null → `ireturn` tanpa `startForeground`. | `p1_matrix_build15.txt`, `MediaSessionService_javap_utf8.txt` |
| `ensureSession()` saja (`e93425f`) | **Belum cukup** menurut agent: S1/126 masih crash ("Bringing down service while still waiting for start foreground"). Log-nya (`task-355.log`) **tidak ada di zip** → ditutup di T2. | laporan agent |
| Langkah B (`be32b05`, `00b797d`) | Dipertahankan. Efek sampingnya belum diukur → T3. | — |
| P2 playlist | **Terbukti:** galat `Field 'title' is required … $.tracks[5]`; API nyata: 12 trek = 5 lengkap + 7 stub; `/tracks?ids=` 7/7 | `p2_resolve_logcat.txt`, `check_soundcloud_a.py` |
| Uji 2 | **LULUS** (offline: "SoundCloud isn't responding…"; online: "Resolved: MONO USB 001 (playlist)"; Sources memuat "MONO USB 001 \| Playlist \| 12 tracks") | `uji2_dialog_offline_error.xml`, `uji2_dialog_resolved_online.xml`, `uji2_sources_with_a.xml` |
| Uji 3 | **LULUS** (teks snackbar di dump; Inbox 1709 sebelum dan sesudah) | `uji3_before_scan.xml`, `uji3_offline_snackbar.xml` |
| P3 | **Dibatalkan.** Revert C2 `2d3d109`, C1 `abb6191`. | `baseline/ candidate_c1/ candidate_c2/` |

### 1. Aturan non-negotiable

- **Tanpa perubahan kode aplikasi.** Bila hasil T2 atau T3 menunjukkan masalah, **catat sebagai temuan** (`[area] → [repro] → [akar masalah] → [usulan]`), jangan memperbaikinya di sini.
- **Dilarang** `adb uninstall`, `pm uninstall`, `pm clear`, `run-as` (termasuk read-only). *Alasan:* putaran sebelumnya menjalankan `run-as … sqlite3` padahal dilarang; ditolak sistem, tetapi aturan tetap berlaku. Pemasangan hanya `adb install -r` (tanpa `-d`) dan **hanya** bila T1 menunjukkan biner terpasang bukan build HEAD.
- **Tidak mengulang:** Uji 2 dan 3 (sudah terbukti), pengukuran P3, kandidat C1/C2.
- Ketuk lewat pusat `bounds` node hasil `uiautomator dump`; koordinat tetap dilarang. Tunggu ≥ 12 detik setelah tiap `keyevent` (batas sistem 5 dtk).
- Bukti yang tidak memuat nilai yang diminta = **TIDAK TERBUKTI**, bukan LULUS.
- Pulihkan pengaturan HP yang diubah (Wi-Fi, data seluler) ke keadaan awal dan tempel `settings get` hasilnya, termasuk `wifi_on`.

### 2. Butir kerja

---

#### T1 — Pastikan biner terpasang = HEAD

1. `git log -1 --oneline`, `git status --short`, `git log --oneline -15` → simpan ke `t1_git.txt`. Harus memuat revert `2d3d109` dan `abb6191` serta `e93425f`, `be32b05`, `00b797d`.
2. `adb shell dumpsys package com.djlibandro | findstr /i "versionCode versionName lastUpdateTime"` → `t1_installed.txt`. Harapan: `versionCode=16`, `versionName=1.2.1`.
3. Tulis di laporan: waktu build APK (`dir app\build\outputs\apk\release\djlibandro-v1.2.1-build16-release.apk`) vs `lastUpdateTime` HP, dan apakah `PlaybackService.kt` di HEAD memuat `ensureForegroundNotification` (`git show HEAD:app/src/main/java/com/djlibandro/player/PlaybackService.kt | findstr ensureForegroundNotification`).
4. **Bila** APK terpasang lebih tua dari build HEAD, atau tidak memuat revert C1/C2: `.\gradlew.bat assembleRelease`, `adb install -r`, ulangi langkah 2. Selain itu **jangan memasang ulang**.

**Selesai bila:** `t1_git.txt` dan `t1_installed.txt` ada, dan laporan menyebut satu kalimat "biner terpasang = HEAD" atau menjelaskan pemasangan ulang.

---

#### T2 — Matriks tombol media S1–S4 pada biner terpasang

Gunakan skrip yang sama dengan `run_p1_matrix_build16.ps1` (jangan ubah logika deteksi). Simpan keluaran ke `p1_matrix_build16_final.txt`, sertakan keluaran mentah deteksi (`logcat -d -b crash` dan `logcat -d | findstr /i "Bringing down service ForegroundService"`) per sel yang crash.

| Skenario | Cara memicu | Kunci |
|---|---|---|
| S1 proses baru | Putar lagu sekali, Home, `am kill com.djlibandro`, `pidof com.djlibandro` kosong, catat `dumpsys media_session \| findstr "Last MediaButtonReceiver"` | 126, 127, 85 |
| S2 jeda, layanan hidup | Putar lagu, jeda lewat kapsul | 126, 127, 85, 87, 88 |
| S3 layanan mati, sesi hidup | Putar lagu sekali, matikan Wi-Fi dan data, ketuk lagu lain (gagal putar), nyalakan jaringan | 126, 127, 85 |
| S4 sedang main | Putar lagu | 127, 85, 87, 88 |

**Selesai bila:** tabel 15 sel (5 kolom S2 + 3 S1 + 3 S3 + 4 S4) × status dari biner **terpasang**; bukti S1/126 pada `e93425f` yang crash dirangkum satu baris dengan jalur berkas (salin `task-355.log` ke folder bukti sebagai `p1_e93425f_only_s1_126.log`). Sel yang crash: tempel keluaran mentah dan **berhenti** (jangan mengubah kode).

---

#### T3 — Efek samping Langkah B: notifikasi tertinggal?

`ensureForegroundNotification()` memasang notifikasi foreground (id `1001`, channel `default_channel_id`, `FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK`) untuk intent `ACTION_MEDIA_BUTTON`. Yang belum diketahui: apakah notifikasi itu hilang bila tidak ada lagu yang akan diputar.

Pada **S1 dengan kunci 126**, lalu ulangi dengan **127**, ambil (tiap kali):
1. `adb shell dumpsys notification --noredact | findstr /i "com.djlibandro id=1001"` tepat setelah kunci dikirim,
2. sama, **15 detik** kemudian,
3. `adb shell dumpsys activity services com.djlibandro` (apakah `PlaybackService` masih berjalan dan `isForeground=true`),
4. tangkapan layar bilah notifikasi (`screencap`) pada langkah 2.

Simpan ke `t3_notif_s1_126.txt`, `t3_notif_s1_127.txt`, `t3_notif_s1_*.png`.

**Selesai bila:** tabel `kunci × (muncul di +0 dtk? ada di +15 dtk? isForeground di +15 dtk?)`. Bila notifikasi masih ada di +15 dtk **dan** tidak ada lagu yang diputar: tulis temuan baru `[Notifikasi media idle] → [repro] → [akar masalah dari kode: apakah ada stopForeground/stopSelf setelah super.onStartCommand?] → [usulan]`, **tanpa mengubah kode**. Hasil ini keputusan Malik untuk FIX 14.

---

#### T4 — Hapus sumber uji A dan catat keadaan akhir

Setelah T2 dan T3 selesai:
1. Dump **sebelum**: Inbox `All` (angka total), tab Queue, tab Library, layar Sources → `t4_before_*.xml`.
2. Sources → pada baris `MONO USB 001` ketuk `Delete Source` (cari lewat `uiautomator dump`, bukan koordinat) → konfirmasi dialog → dump dialog `t4_delete_dialog.xml`.
3. Dump **sesudah**: Sources (harus 2 baris: `pukimakssss's Likes`, `Zaveino's Likes`), Inbox `All`, Queue, Library → `t4_after_*.xml`.
4. Pulihkan Wi-Fi dan data seluler ke keadaan awal; tempel `settings get global wifi_on`, `mobile_data`, `animator_duration_scale`, `settings get system font_scale`, `settings get global stay_on_while_plugged_in`.

**Selesai bila:** tabel `sebelum → sesudah` untuk Inbox/Queue/Library; Sources = 2 baris; Queue 0; Library 0. Total Inbox akhir dicatat apa adanya (sebelum A ditambahkan: **1709**; bila berbeda, tulis selisih dan jangan menebak sebabnya).

---

#### T5 — Koreksi `ACUAN.md` dan `docs/LOG-SESI.md`

Sebelum mengedit: `git grep -n -E "25%|21[.,]0|17[.,]9|17[.,]8|dipertahankan|C1|C2" -- ACUAN.md docs/LOG-SESI.md` dan perbaiki **semua** kemunculan klaim lama. Isi yang wajib:

**P3 dibatalkan** (revert C2 `2d3d109`, C1 `abb6191`), dengan angka yang bisa dilacak ke berkas (median p95 dari 9 run per set, dari `baseline_report.txt`, `c1_report.txt`, `c2_report.txt`):

| | Median p95 (9 run) | Median p99 |
|---|---|---|
| Baseline | **16,2 ms** | 22,5 ms |
| C1 (`derivedStateOf`) | **18,3 ms** | 20,6 ms |
| C2 (crossfade off) | **18,6 ms** | 20,2 ms |

Alasan revert: kedua kandidat tidak memenuhi aturan terima (median p95 turun ≥ 2 ms **dari baseline**; keduanya lebih buruk 2,1 dan 2,4 ms). Selisih p95 antar-ulangan baseline M1 7,6 ms, M1h 4,1 ms, M2 11,0 ms (> batas derau 4 ms di `FIX-13_PROMPT.md` P3). Angka FIX 12 (3.902 frame, jank 50,67%, p95 36 ms) **tidak terulang**: baseline FIX 13 = ±1.243 frame, jank ±4%, p95 ±16,6 ms dengan gerakan swipe yang sama. Dua cacat metode yang dicatat: kolom "Slow Draw" di `*_report.txt` selalu 0 (parser `analyze_framestats.py` mencocokkan "Number Slow Issue Draw Commands:", gfxinfo menulis "Number Slow issue draw commands:"), dan `cmd package compile -m speed-profile -f` tidak dijalankan sebelum pengukuran. **Hapus** klaim "~25%", "p95 21,0 → 17,9", "Baseline 17,9 / C1 18,3 / C2 17,8".

**P1:** akar masalah terbukti (S1 build 15 crash 3/3, javap: sesi null → `ireturn` tanpa `startForeground`); `ensureSession()` saja (`e93425f`) belum cukup (S1/126 crash); Langkah B dipertahankan (`be32b05`, `00b797d`); H1b (sesi ada tapi jeda) **tidak** direproduksi di build 15 (S2 dan S3 tidak crash). Hasil T2 dan T3 dicantumkan.

**P2:** `SerializationException … tracks[5]` (stub tanpa `title`); API nyata 12 trek = 5 lengkap + 7 stub; hidrasi `/tracks?ids=` 7/7; Uji 2 dan 3 LULUS (jalur berkas di tabel §0).

**§10 "Belum teruji di build 16":** Uji 5, 6, 7, 10, 12, 13, 17L, 18, 19 (kriteria ketat `FIX-13_PROMPT.md` §4b belum terpenuhi). Uji 17L: skrip gagal membaca metadata (`'null\nqueueTitle=null'`, 45/45 "tidak sesuai"), **bukan** bukti regresi maupun bukti lolos; diuji manual oleh Malik.

**§11 hasil tes:** jumlah tes yang dilaporkan harus dari keluaran `.\gradlew.bat testDebugUnitTest` yang dijalankan ulang di T6 (jangan menyalin angka lama).

**§14.4:** pastikan ada #23 "Tombol media saat idle" dan #24 "Tambah playlist" (tambahkan bila belum).

**LOG-SESI.md:** satu entri "FIX 13b" berisi hash commit, tabel angka di atas, dan daftar "belum diverifikasi di HP / PERLU MALIK".

**Selesai bila:** `git grep` di atas tidak lagi menemukan klaim lama; tiap angka di dokumen punya jalur berkas.

---

#### T6 — Verifikasi dan commit

1. `.\gradlew.bat testDebugUnitTest` → tempel baris ringkasan (jumlah lulus/gagal), simpan ke `t6_tests.txt`.
2. `git add ACUAN.md docs/LOG-SESI.md`; commit `F13-P4: koreksi dokumentasi dan penutupan FIX 13`.
3. `git status --short` dan `git log --oneline -5` → `t6_git.txt`.

**Selesai bila:** tes 0 gagal; commit hanya menyentuh dua berkas dokumentasi (`git show --stat HEAD`); `git status --short` hanya berisi berkas `FIX-*_PROMPT.md` yang belum dilacak.

### 3. Yang DILARANG di FIX 13b

- Mengubah berkas `.kt`, `.kts`, `.xml` aplikasi, skema Room, atau `versionCode`.
- Mengukur ulang gulir (P3) atau menambah kandidat performa.
- Mengulang Uji 2/3, atau menjalankan Uji 5/6/7/10/12/13/17L/18/19 (dilanjutkan di FIX berikutnya bila Malik memintanya).
- Menyimpulkan penyebab di luar bukti. Bila bukti tidak ada, tulis "TIDAK TERBUKTI".

### 4. Laporan akhir (format wajib, checklist, tanpa pembuka)

Satu baris per butir: `[ ] Tn — status (LULUS / GAGAL / TIDAK TERBUKTI / PERLU MALIK) — alasan satu kalimat — jalur berkas bukti`. Lalu tempel tabel T2, tabel T3, tabel T4, hash commit T6, ringkasan tes, dan temuan baru dengan pola `[area] → [repro] → [akar masalah] → [fix] → [bukti validasi]`, urut severity. Sebutkan berkas apa saja yang **tidak** sempat dibuat.

### 5. Daftar PERLU MALIK (diteruskan apa adanya)

- [ ] **Uji 17L manual:** putar lagu dari Library, tekan `Next` 5–10×, urutan harus sama dengan daftar.
- [ ] **Uji 8 dan tombol headset saat aplikasi idle:** cabut headset saat putar; tekan tombol headset saat aplikasi idle; cek apakah notifikasi "djlibandro" tertinggal (hasil T3 menentukan seberapa penting).
- [ ] Video FIX 12 yang belum ditonton (`uji0`, `uji16`, `uji16l`, `uji12`) dan screenshot font 1.3/1.5.
- [ ] Tutup manual tab browser yang menumpuk akibat uji FIX 12 dan FIX 13.

## Definition of Done

- [ ] T1: `t1_git.txt`, `t1_installed.txt`; biner terpasang = HEAD (versionCode 16).
- [ ] T2: tabel 15 sel pada biner terpasang + log `e93425f` S1/126 tersimpan di folder bukti.
- [ ] T3: tabel notifikasi (kunci × +0/+15 dtk × isForeground) + screenshot; temuan baru bila notifikasi tertinggal.
- [ ] T4: sumber A terhapus; Sources 2 baris; Queue 0; Library 0; total Inbox dicatat; pengaturan HP (termasuk `wifi_on`) dipulihkan.
- [ ] T5: dokumentasi dikoreksi; tidak ada klaim lama tersisa; angka P3 = 16,2 / 18,3 / 18,6.
- [ ] T6: tes 0 gagal, satu commit dokumentasi, `git status --short` rapi.
- [ ] Tidak ada `uninstall`, `pm clear`, `run-as` (riwayat perintah ditempel).
- [ ] Semua keluaran tersimpan sebagai berkas di `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\2026-10-25\`.
