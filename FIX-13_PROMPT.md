# FIX 13 — Crash tombol media, resolve playlist, jank gulir Inbox, uji ulang yang lemah

> **Cara pakai:** taruh file ini di `D:\08_VIBECODE_PROJECT\djlibandro\FIX-13_PROMPT.md` (sejajar `FIX-12_PROMPT.md`), lalu beri agent Antigravity satu perintah: *"Baca ACUAN.md, lalu kerjakan FIX-13_PROMPT.md paket demi paket."* Agent wajib membaca `ACUAN.md` lebih dulu dan mengikuti workflow 5-tahap di `ACUAN.md` §3.1.
>
> **Dasar:** `djlibandro.zip` terbaru (build 15, `1.2.0`, HEAD setelah FIX 11/12) + laporan dan bukti FIX 12 (`_uji_adb.zip`, folder `D:\08_VIBECODE_PROJECT\_uji_adb\2026-10-24\`). Nomor baris di bawah dibaca dari zip itu.
>
> **Yang TIDAK dijalankan saat prompt ini ditulis:** Gradle, HP, dan isi internal Media3 1.5.1 (tidak ada jar di zip). Semua yang bertanda **HIPOTESIS** harus dibuktikan agent sebelum kode disentuh. Yang bertanda **FAKTA** sudah dibaca langsung dari kode atau bukti.
>
> **Asumsi (koreksi dengan satu edit bila salah):**
> 1. URL akun uji A/B/C dan isian lain **sama dengan FIX 12** (lihat "ISIAN" di akhir). 2. HP J7 Prime masih berisi data Malik (Inbox ±1709, Queue 0, Library 0). 3. Pemasangan APK baru hanya lewat `adb install -r` (data tetap).

## PROMPT

Perbaiki empat hal hasil temuan FIX 12 pada djlibandro, urut severity: **(P1)** crash fatal saat tombol media ditekan, **(P2)** playlist tidak bisa ditambahkan, **(P3)** gulir Inbox berat di J7, **(P4)** bukti uji FIX 12 yang terlalu lemah diulang dengan kriteria ketat. Rilis jadi **1.2.1 (build 16)**.

### 0. Sumber kebenaran

| Apa | Di mana |
|---|---|
| Aturan proyek, workflow 5-tahap, batas Room | `ACUAN.md` (§3.1, §13b) |
| Laporan dan bukti FIX 12 | `D:\08_VIBECODE_PROJECT\_uji_adb\2026-10-24\` (`laporan.md`, `last_crash.txt`, `uji19_resolve_double.xml`, `uji16_gfxinfo.txt`, `uji16l_gfxinfo.txt`) |
| Kode yang disentuh | tabel nomor baris tiap paket di bawah. **Jangan menyentuh berkas lain.** |
| adb | `C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe` |
| Folder bukti FIX 13 (di luar repo) | `D:\08_VIBECODE_PROJECT\_uji_adb\fix13\<tanggal>\` |

### 1. Aturan non-negotiable

- **Verifikasi hipotesis dulu, kode belakangan.** Tiap paket punya langkah "Buktikan"; bila hasilnya menyangkal hipotesis, **berhenti di paket itu**, tempel keluaran nyata, lanjut paket berikutnya. *Alasan:* FIX 12 lolos "LULUS" di beberapa uji padahal buktinya tidak menunjukkannya.
- **Tanpa asumsi.** Bila perintah gagal atau hasil beda dari harapan: tempel keluaran nyata, berhenti di langkah itu.
- **Data Malik tidak boleh hilang.** Dilarang `adb uninstall`, `pm clear`, `pm uninstall`, `run-as`, `fallbackToDestructiveMigration`, perubahan skema Room. APK baru hanya `adb install -r` (tanpa `-d`). *Alasan:* `ACUAN.md` §13b.1 dan seluruh Inbox 1.7k lagu ada di HP.
- **Cadangan sebelum memasang APK baru:** `adb backup -f D:\08_VIBECODE_PROJECT\_uji_adb\fix13\cadangan_fix13.ab -noapk com.djlibandro`; Malik menyetujui di layar HP; berkas harus > 1 KB. Gagal: tetap boleh `install -r` (data tidak tersentuh) tetapi tulis "cadangan gagal" di laporan.
- **Satu paket = satu commit** berawalan `F13-P1:`, `F13-P2:`, dst. Di P3 **satu kandidat = satu commit** supaya bisa di-`git revert` bersih.
- **Tanpa over-engineering** (`ACUAN.md`/PRD): tidak ada refaktor, tidak ada fitur baru, tidak ada "sekalian merapikan".
- **TDD:** tes yang mereproduksi bug ditulis dulu dan **harus gagal** sebelum fix; tempel keluaran gagal lalu lulusnya. Jumlah tes akhir ≥ 249 + tes baru, 0 gagal.
- Dilarang klaim "mulus", "tidak berkedip", "terdengar" tanpa penilaian Malik. Yang tidak bisa dinilai mesin = **PERLU MALIK**.
- Koordinat tap tetap dilarang kecuali swipe gulir. Ketuk lewat pusat `bounds` node `uiautomator dump`.
- Semua pengaturan HP yang diubah wajib dikembalikan (`font_scale 1.0`, `stay_on_while_plugged_in 0`, Wi-Fi dan data seluler ke keadaan awal).

### 2. Temuan dan paket (urut severity)

---

## P1 — Crash `startForegroundService() did not then call startForeground()` (FATAL)

**Amati (FAKTA, `last_crash.txt`, 24 Okt 12:49:30):** `android.app.RemoteServiceException: Context.startForegroundService() did not then call Service.startForeground()`. Pemicu: `adb shell input keyevent 127` (PAUSE) saat pembersihan Uji FIX 12. Stack hanya frame sistem (`ActivityThread$H.handleMessage`), **tanpa frame aplikasi**. `dumpsys media_session` (`uji6_media_session.txt`): `mediaButtonReceiver=PendingIntent{… com.djlibandro startForegroundService}`. Artinya sistem memanggil `startForegroundService` ke `PlaybackService` setiap tombol media datang. Penjelasan akar masalah di `laporan.md` §5.2 **tidak terbukti** (tidak ada `logcat -b crash`).

**Dampak nyata:** tombol headset kabel/Bluetooth saat aplikasi idle atau jeda = proses mati di latar. Ini jalur yang sama dengan Uji 8 (cabut/tekan headset).

**Fakta kode (dibaca dari zip):**

| Berkas:baris | Fakta |
|---|---|
| `player/AudioPreviewPlayer.kt:135-196` | `getOrCreatePlayer()` adalah **satu-satunya** tempat `ExoPlayer` dan `MediaSession` dibuat. Dipanggil hanya dari `playPreview()` (`:222`). Sebelum lagu pertama diputar di proses itu, `mediaSession == null` (`:62-63`). |
| `player/PlaybackService.kt:36-43` | `onCreate()` hanya `addSession(...)` bila `mediaSession != null`. |
| `player/PlaybackService.kt:45-52` | `onStartCommand()` sama; lalu langsung `super.onStartCommand`. Tidak ada `startForeground` sendiri. |
| `player/PlaybackService.kt:54-57` | `onGetSession()` mengembalikan `mediaSession` apa adanya (bisa `null`). |
| `player/AudioPreviewPlayer.kt:198-211, 303-312, 314-326` | `playError()`, `stop()`, `release()` memanggil `PlaybackService.stop(context)` (`:203, :309, :323`) — `stopService`. `playError()` **tidak** melepas sesi. Satu-satunya jalur UI ke sini: `TrackPlaybackLauncher.kt` memanggil `player.playError` saat gagal putar (mis. offline). Tidak ada pemanggil `stop()`/`release()` di UI. Jadi setelah satu kali gagal putar: **layanan mati, sesi masih hidup**. |
| `AndroidManifest.xml` service | `exported="true"`, `foregroundServiceType="mediaPlayback"`, filter `androidx.media3.session.MediaSessionService`. Tidak ada receiver tombol media terpisah. |
| `gradle/libs.versions.toml:22` | `media3 = "1.5.1"` |
| `player/PlaybackService.kt:19-25` | `start()` memakai `startService` biasa (aplikasi di foreground), bukan `startForegroundService`. Jalur crash ini murni dari sistem. |

**HIPOTESIS (harus dibuktikan):**
- **H1a:** proses baru (di-bunuh sistem, atau dibuat oleh tombol media) → `mediaSession == null` → `onGetSession` mengembalikan `null` → Media3 mengabaikan intent tombol media **tanpa** `startForeground` → crash 5 detik kemudian.
- **H1b:** sesi ada tetapi pemain jeda/idle (atau layanan sudah dimatikan `playError`) → Media3 tidak menaikkan layanan ke foreground → crash.
- Kemungkinan keduanya; fix harus menutup keduanya.

**Buktikan (tanpa mengubah kode, di build 15 yang terpasang):**
1. Cari kelas Media3 di cache Gradle: `%USERPROFILE%\.gradle\caches\modules-2\files-2.1\androidx.media3\media3-session\1.5.1\`. Bila ada `*-sources.jar`: baca `MediaSessionService.onStartCommand`. Bila tidak: `javap -p -c` pada `classes.jar` (`androidx.media3.session.MediaSessionService`). Tempel potongan yang menentukan cabang "tidak ada sesi" dan "pemain tidak main". Tulis: pada cabang mana `startForeground` tidak dipanggil.
2. Matriks repro di HP. Setelah **tiap** `keyevent`, tunggu **≥ 12 detik** (batas sistem 5 dtk), lalu `logcat -d -b crash` dan `logcat -d | findstr /i "ForegroundService PlaybackService MediaSessionService"`; `logcat -c` antar skenario. Sebelum mulai catat `dumpsys media_session | findstr "Last MediaButtonReceiver"` (harus berisi PendingIntent `com.djlibandro`, bila `null` skenario tidak bisa dipicu: catat).

| Skenario | Cara memicu | Kunci yang dikirim |
|---|---|---|
| **S1 proses baru** | Putar lagu sekali (supaya receiver terdaftar), tekan Home, `am kill com.djlibandro`, cek `pidof com.djlibandro` kosong | 126, 127, 85 |
| **S2 jeda, layanan hidup** | Putar lagu, jeda lewat kapsul | 126, 127, 85, 87, 88 |
| **S3 layanan mati, sesi hidup** | Putar lagu sekali, matikan Wi-Fi dan data, ketuk lagu lain (gagal putar → `playError`), nyalakan jaringan | 126, 127, 85 |
| **S4 sedang main** | Putar lagu | 127, 85, 87, 88 |

Tulis tabel: skenario × kunci → crash/tidak. Tanpa tabel ini, **jangan lanjut ke fix**.

**Fix (setelah tabel):**

*Langkah A — wajib bila S1 atau H1a terbukti (diff pasti):*

```kotlin
// player/AudioPreviewPlayer.kt — tambah setelah :63 (mediaSession ... private set)
// Sesi dibuat lebih awal supaya PlaybackService selalu punya sesi saat tombol media datang.
fun ensureSession(): MediaSession? {
    getOrCreatePlayer()
    return mediaSession
}
```

```kotlin
// player/PlaybackService.kt
// SEBELUM (:39, :47, :56)
val session = app?.container?.audioPreviewPlayer?.mediaSession
// SESUDAH — ketiganya
val session = app?.container?.audioPreviewPlayer?.ensureSession()
// :61 (onDestroy) TETAP .mediaSession — jangan membuat pemain saat layanan dihancurkan.
```

*Langkah B — hanya bila setelah Langkah A matriks (build 16) masih crash di S2/S3 (H1b):* jaminkan kontrak foreground sendiri **hanya untuk intent tombol media**: di `onStartCommand`, bila `intent?.action == Intent.ACTION_MEDIA_BUTTON`, panggil `startForeground(...)` dengan notifikasi minimal **sebelum** `super.onStartCommand`, memakai ID dan channel yang sama dengan notifikasi Media3 (`DefaultMediaNotificationProvider.DEFAULT_NOTIFICATION_ID` dan `DEFAULT_CHANNEL_ID`, supaya Media3 menggantikannya di tempat), pola `Build.VERSION.SDK_INT >= Q` seperti `AnalysisService.kt:62-72` (3-arg `startForeground` dengan `FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK`). Setelah `super`, bila `player.mediaItemCount == 0` panggil `stopForeground(STOP_FOREGROUND_REMOVE)` lalu `stopSelf()`. **Tulis diff final di laporan sebelum commit.** Bila dua percobaan Langkah B masih crash: **berhenti**, tempel logcat, jangan menumpuk akal-akalan.

**Tes (TDD, Robolectric — ikuti pola `AudioPreviewPlayerTest.kt:28-30` dan `AppContainerTest.kt`):**
- `ensureSession_createsSessionBeforeFirstPlay`: `mediaSession` null → `ensureSession()` non-null → pemanggilan kedua mengembalikan instance yang **sama** → setelah `release()` kembali null.
- `playbackService_onGetSession_nonNullBeforeFirstPlay`: `Robolectric.buildService(PlaybackService::class.java).create()` dengan aplikasi `DjLibAndroApplication`; `onGetSession(...)` tidak null.

**DoD P1 (per butir, tempel bukti):**
- [ ] Tabel S1–S4 build 15 (sebelum) dan build 16 (sesudah), kunci 126/127/85/87/88 → **0 crash** di build 16; `logcat -b crash` kosong.
- [ ] Potongan Media3 yang menunjukkan cabang penyebab ditempel.
- [ ] Dua tes baru gagal sebelum fix, lulus sesudah.
- [ ] Regresi: putar lagu, notifikasi media muncul, tombol Next/Prev notifikasi bekerja, layar kunci menampilkan kontrol (Uji 10 / `ACUAN.md` §14.4 #10 tidak boleh memburuk). Bagian audio nyata = **PERLU MALIK**.

---

## P2 — Playlist tidak bisa ditambahkan (Resolve gagal online)

**Amati (FAKTA, bukti FIX 12):** `uji19_resolve_double.xml` dan `uji19_resolve_online.xml`: kolom berisi `https://soundcloud.com/officialmonomusic/sets/mono-usb-001`, setelah Resolve muncul **"Couldn't connect to SoundCloud. Try again in a moment."** — tidak ada "Resolved: …". Pembanding: offline (Uji 2) memunculkan "SoundCloud isn't responding…"; akun biasa (B, C) memunculkan "Resolved: KEVIN HARIS (user)" dan "Resolved: EGNEVER (user)". Playlist A **tidak pernah** muncul di daftar Sources pada dump mana pun. `laporan.md` menulis Uji 19 dan Uji 12 "LULUS": **keliru** untuk bagian A.

**Kenapa ini bukan masalah jaringan (FAKTA kode):** `data/soundcloud/SoundCloudUrlHelper.kt:48-72` — galat `IOException` atau pesan "network"/HTTP 4xx-5xx → "isn't responding"; hanya galat **lain** jatuh ke cabang `else` → "Couldn't connect…". Jadi yang terjadi pada A adalah galat **bukan** IOException (mis. gagal parsing).

**HIPOTESIS H2:** respons `/resolve` untuk playlist memuat daftar `tracks` yang sebagian hanya stub (`{"id":…, "kind":"track", …}` tanpa `title`), sedangkan `SoundCloudTrackDto.title` adalah `String` **wajib** (`data/soundcloud/SoundCloudDto.kt:41-43`) dan `SoundCloudResolveDto.tracks: List<SoundCloudTrackDto>?` (`:121-136`, baris `tracks`) → `SerializationException` → cabang `else`. Tes yang ada memakai fixture playlist yang terhidrasi penuh (`SoundCloudClientTest.kt:50-71`), jadi tidak menangkapnya.

**Buktikan (nol perubahan kode):**
1. Pastikan online: dari laptop `adb shell ping -c 3 8.8.8.8` (atau `dumpsys connectivity | findstr -i "state"`), tempel hasilnya.
2. `logcat -c`. Di aplikasi: Sources → Add → ketik URL A **dan verifikasi kolom `text` di dump sama persis dengan URL** (bukti FIX 12 menunjukkan skrip mengetik `…/likei`, `…/likeii` — ketikan rusak; ulangi hingga 3× bila beda) → Resolve.
3. `logcat -d | findstr /i "SourcesViewModel"` — `SourcesViewModel.kt:87` sudah mencatat `Log.e("SourcesViewModel", "Failed to resolve link: …", e)`. Tempel **kelas dan pesan** galatnya. Bila `SerializationException … Field 'title' is required` → H2 benar. Bila lain: H2 salah, ikuti galat nyata, tulis akar masalah sebenarnya sebelum fix.
4. Sebagai pembanding, tambahkan A lewat B/C yang berhasil (akun biasa) untuk memastikan jaringan sehat pada sesi yang sama.

**Fix (hanya setelah langkah 3):**
- **P2a — Resolve (diff kecil, TDD):** tes dulu di `SoundCloudClientTest.kt`: `parseResolve_playlist_withUnhydratedTrackStubs_doesNotThrow` dengan fixture `{"kind":"playlist","id":1,"title":"x","tracks":[{"id":10,"title":"a"},{"id":11,"kind":"track"}]}` (harus **gagal** dulu). Perbaikan minimal pada `SoundCloudDto.kt` untuk `SoundCloudResolveDto.tracks` agar stub tidak melempar. **Dilarang** mengubah `SoundCloudTrackDto.title` menjadi nullable (dipakai luas, risiko regresi). Cek pemakai `resolved.tracks` di `data/soundcloud/StreamResolver.kt:39` agar tidak berubah perilaku.
- **P2b — Scan playlist (hanya bila P2a lulus dan scan A masih gagal atau jumlahnya janggal):** `SoundCloudScanner.kt:291-300` memakai `playlist.tracks` (`SoundCloudPlaylistDto`, `SoundCloudDto.kt:113-119`) apa adanya. Bila stub ada, **membuang stub diam-diam = lagu hilang tanpa kabar** (melanggar prinsip "tidak ada data palsu/hilang"). Maka stub harus **dihidrasi** lewat satu panggilan baru `getTracksByIds(ids)` (`GET /tracks?ids=…`, maks 50 id per panggilan) di `SoundCloudClient.kt`, dan lagu yang gagal dihidrasi dicatat (jumlah ditampilkan di pesan scan), bukan dibuang. **Sebelum menulis:** buktikan dengan satu panggilan nyata bahwa `ids=` bekerja untuk A; bila respons tak sesuai harapan, **berhenti dan lapor** (jangan mengarang format).
- Pesan galat: bila galat parsing, pesan ramah tidak boleh lagi mengatakan "Couldn't connect"; **jangan ubah** teks lain di `SoundCloudUrlHelper.kt` (di luar lingkup).

**DoD P2:**
- [ ] Keluaran logcat langkah 3 ditempel (kelas + pesan galat).
- [ ] Tes P2a gagal dulu, lulus sesudah; semua tes `SoundCloudClient*` lama tetap lulus.
- [ ] Di HP (build 16): A → "Resolved: … (playlist)" **sekali** → pilih tipe → Save → A muncul di Sources dengan nama.
- [ ] Scan A selesai; jumlah lagu A di Sources dibandingkan dengan jumlah di halaman playlist (Malik membaca angka di SoundCloud: **PERLU MALIK** untuk pembanding); selisih dilaporkan, tidak dikarang.
- [ ] Hapus A lewat `Delete Source` bersih (Inbox kembali ke jumlah awal ± lagu yang juga milik sumber lain).

---

## P3 — Gulir Inbox berat di J7 (ukur dulu, ubah belakangan)

**Amati (FAKTA, gfxinfo FIX 12, gerakan identik `input swipe 540 1500 540 500 200` × 20):**

| | Inbox (1.704 lagu) | Library (96 lagu) |
|---|---|---|
| Frame | 3.902 | 1.064 |
| Jank | **50,67%** | 20,96% |
| p50 / p90 / p95 / p99 | 16 / 29 / 36 / 44 ms | 10 / 21 / 24 / 34 ms |
| Slow issue draw | **1.754 (45%)** | 163 (15%) |
| Slow UI thread | 463 (12%) | 72 (7%) |
| Missed Vsync | 96 | 1 |
| Slow bitmap uploads | 23 | 1 |

`laporan.md` menandai ini LULUS dan tidak menyebut angka jank 50%. Catatan membaca: p50 = 16 ms berarti jank% di Android 8.1 hampir pasti ±50% (ambang 16,67 ms). Ukuran yang bermakna: **p90/p95/p99, Slow issue draw, Missed Vsync**.

**Pembaur yang HARUS dikendalikan (FAKTA):** Library diuji di 96 lagu yang sama berulang → gambar sudah di cache memori Coil. Inbox melewati ±1.700 gambar berbeda → hampir tiap frame ada decode dan unggah bitmap baru. Selisih Inbox vs Library **belum tentu** dari struktur baris. Tidak diketahui juga apakah ada lagu yang sedang berputar saat Uji 16 FIX 12 (kandidat C1 bergantung ini).

**Fakta kode pembanding (dibaca langsung):**

| Berkas:baris | Fakta |
|---|---|
| `ui/inbox/InboxScreen.kt:111` | `val playerState by viewModel.playerState.collectAsState()` — objek penuh, termasuk `currentPositionMs` yang berubah tiap 250 ms saat main (`AudioPreviewPlayer.kt:341-368`). |
| `ui/inbox/InboxScreen.kt:411-412` | `playerState` dibaca **di dalam** lambda `items { }` → tiap tik posisi, semua baris terlihat ikut diinvalidasi. Satu-satunya pemakaian `playerState` di berkas ini (`:111, :411, :412`). |
| `ui/components/ArtworkView.kt:68` | `.crossfade(true)` per permintaan gambar baris. |
| `ui/components/TrackRow.kt:131-135` | tiap baris memanggil `ArtworkView` (clip + background + border + `AsyncImage`) dan `AnimatedVisibility` (`:213`) + `HorizontalDivider` (`:275`). |
| `DjLibAndroApplication.kt` `newImageLoader()` | `.bitmapConfig(Bitmap.Config.RGB_565)` dan `.crossfade(true)` (keputusan terdokumentasi `ACUAN.md` §2 "Gambar"). |
| `LibraryTrackRow.kt` | juga memakai `ArtworkView` + `HorizontalDivider`, tetapi **tidak** punya `AnimatedVisibility` atau `LinkStatusInline`. |
| Kotlin `2.3.20` (`libs.versions.toml:13`) | *strong skipping* aktif secara bawaan: lambda yang ditangkap diingat, jadi biaya per-baris dari lambda baru kecil; biaya utama C1 adalah invalidasi lingkup `items { }` itu sendiri. |

**Langkah A — Ukur baseline (NOL perubahan kode, build 15 terpasang):**
1. Sebelum mengukur: `cmd package compile -m speed-profile -f com.djlibandro` (catat keluaran) dan catat `dumpsys package com.djlibandro | findstr -i dexopt`. *Alasan:* beda status JIT/AOT mengacaukan angka.
2. Kondisi tetap: layar nyala, kunci mati, tidak sedang Scan, `settings get global animator_duration_scale` = 1.0 dicatat, baterai hemat mati, Wi-Fi sama. Lagu **tidak** berputar kecuali di kondisi M2.
3. Kondisi (masing-masing **3 ulangan**, `dumpsys gfxinfo com.djlibandro reset` sebelum tiap ulangan, 20× swipe di Inbox "All"):
   - **M1 dingin + idle:** `am force-stop`, buka, tidak ada lagu berputar. Ulangan pertama = cache gambar kosong.
   - **M1h hangat + idle:** swipe yang sama langsung lagi tanpa menutup aplikasi (gambar sudah di cache) → ini pembanding adil ke Library.
   - **M2 hangat + lagu berputar:** putar satu lagu, ulangi swipe.
4. Per ulangan simpan: `gfxinfo` ringkas **dan** `dumpsys gfxinfo com.djlibandro framestats`. Tulis skrip PowerShell (di folder bukti, bukan repo) yang menghitung rata-rata dan p90 fase per frame dari `framestats` (kolom `INTENDED_VSYNC`, `PERFORM_TRAVERSALS_START`, `DRAW_START`, `SYNC_QUEUED`, `ISSUE_DRAWS_START`, `SWAP_BUFFERS`, `FRAME_COMPLETED` — urutan kolom diambil dari **header keluaran asli**, jangan diasumsikan). Keluaran: tabel durasi per fase.
5. Tulis **tabel baseline** (M1/M1h/M2 × p90/p95/p99/Slow draw/Missed Vsync/fase dominan). Bila selisih p95 antar-3-ulangan pada satu kondisi > 4 ms: tulis "derau terlalu tinggi" dan **berhenti di P3** (jangan mengoptimasi data yang tidak stabil).

**Langkah B — Keputusan dari tabel (bukan dari tebakan):**
- M1h ≈ Library (p95 ≤ ~26 ms) tetapi M1 jauh lebih buruk → penyebab utama **pemuatan gambar** → kandidat **C2** (lalu **C4** bila data mendukung).
- M2 jauh lebih buruk dari M1h → **C1**.
- Keduanya tidak jelas → jalankan C1 dan C2, ukur, jangan lanjut.

**Langkah C — Kandidat (satu per satu, satu commit masing-masing):**

*C1 — jangan ikut recompose tiap tik posisi (`InboxScreen.kt`):*
```kotlin
// SEBELUM :111
val playerState by viewModel.playerState.collectAsState()
// SESUDAH
val playerState by viewModel.playerState.collectAsState()
val currentTrackId by remember { derivedStateOf { playerState.currentTrack?.id } }
val isPlayerPlaying by remember { derivedStateOf { playerState.isPlaying } }

// SEBELUM :411-412
val isCurrent = playerState.currentTrack?.id == trackWithLinks.track.id
val isPlaying = playerState.isPlaying && isCurrent
// SESUDAH
val isCurrent = currentTrackId == trackWithLinks.track.id
val isPlaying = isPlayerPlaying && isCurrent
```
`derivedStateOf` hanya menginvalidasi pembacanya saat hasilnya berubah (ID lagu atau status main), bukan tiap tik posisi. `QueueScreen.kt:75,142-143` dan `LibraryScreen.kt:94,283-284` punya pola yang sama: **catat di laporan, jangan ubah** (di luar lingkup, belum terukur).

*C2 — matikan crossfade di baris daftar saja (`ArtworkView.kt`, `TrackRow.kt`):*
```kotlin
// ArtworkView.kt :45 tambah parameter (nilai bawaan TIDAK berubah → pemutar penuh/mini tetap sama)
crossfade: Boolean = true,
// :60 remember(artworkUrl, placeholderMemoryCacheKey, crossfade)
// :68
.crossfade(crossfade)

// TrackRow.kt :131-135 — tambahkan satu argumen
ArtworkView(
    artworkUrl = track.artworkUrl?.toThumbnailUrl(),
    size = RowArtworkSize,
    cornerRadius = RowArtworkRadius,
    contentDescription = track.title,
    crossfade = false
) { ... }
```
Dampak visual: thumbnail baris muncul tanpa fade 100 ms. Itu perubahan visual → **PERLU MALIK** menilai di video.

*C4 — HANYA bila tabel baseline menunjukkan Slow bitmap uploads/Missed Vsync tinggi di M1 DAN C2 belum cukup; mengubah keputusan terdokumentasi (`ACUAN.md` §2 "Gambar" RGB_565), jadi syarat tambahan:* hipotesis bahwa `RGB_565` membuat Coil 2.7.0 tidak memakai hardware bitmap (verifikasi di sumber/`javap` Coil 2.7.0 `isConfigValidForHardware`, tempel potongannya). Uji: ganti `.bitmapConfig(RGB_565)` ke bawaan (ARGB_8888 + hardware) hanya untuk thumbnail baris atau global — pilih yang paling kecil. Ukur PSS (`dumpsys meminfo com.djlibandro`) sebelum/sesudah; **batalkan (`git revert`) bila PSS naik > 15 MB** atau p95 tidak membaik ≥ 2 ms. Tulis di `ACUAN.md` §9 sebagai keputusan baru **hanya jika dipertahankan**.

**Aturan terima/batal tiap kandidat:** pasang build percobaan (`install -r`, versionCode naik per build percobaan **atau** satu build 16 per kandidat bila lebih praktis — catat), ulangi M1/M1h/M2 × 3, bandingkan **median p95**. **Pertahankan** jika median p95 turun ≥ 2 ms **dan** p99 tidak naik > 2 ms. Selain itu `git revert` commit kandidat itu. **Maksimal 3 kandidat (C1, C2, C4).** Dilarang menambah kandidat lain walau agent "melihat" yang lain; tulis sebagai saran FIX 14.

**Target (diturunkan dari bukti, bukan dikarang):** Inbox M1h p95 ≤ 26 ms dan Slow issue draw ≤ 25% — kira-kira level Library pada alat dan gerakan yang sama. Bila tidak tercapai setelah semua kandidat: laporkan angka akhir dan stop (saran: profil Perfetto, regenerasi Baseline Profile = FIX 14).

**DoD P3:**
- [ ] Tabel baseline 3 kondisi × 3 ulangan + tabel fase ditempel.
- [ ] Untuk tiap kandidat: tabel sebelum/sesudah + keputusan pertahankan/batal + hash commit.
- [ ] Tabel akhir M1/M1h/M2 pada build 16.
- [ ] Tidak ada perubahan perilaku fungsional: Inbox masih menandai baris aktif (teks merah + indikator equalizer), tap putar/jeda, dropdown link terbuka dan menggulir ke terlihat. Tes unit semua lulus.
- [ ] Video gulir M1h sebelum/sesudah disimpan; keputusan visual (C2) = **PERLU MALIK**.

---

## P4 — Uji ulang yang bukti FIX 12-nya lemah + rilis 1.2.1

**4a. Rilis:** `app/build.gradle.kts:28-29` → `versionCode = 16`, `versionName = "1.2.1"` (aturan `ACUAN.md` §3.1.4: versionCode harus naik). Nama APK otomatis `djlibandro-v1.2.1-build16-release.apk`. Jangan sentuh nilai bawaan `CrashLogger.kt:20` (utang kecil yang sudah tercatat di `ACUAN.md` §10).

**4b. Uji ulang di build 16 dengan kriteria ketat.** Aturan umum: bukti yang tidak memuat nilai yang diminta = **TIDAK TERBUKTI** (bukan LULUS). Skrip ketik teks wajib memeriksa atribut `text` sama dengan yang diketik sebelum menekan tombol (bug skrip FIX 12). Tempel angka frame untuk gfxinfo; **< 600 frame = INVALID**.

| Uji | Kriteria ketat (LULUS hanya jika) | Bukti wajib |
|---|---|---|
| **2** Tambah akun offline | Offline: pesan "SoundCloud isn't responding. Try again in a moment." (ada di FIX 12). Setelah jaringan dinyalakan: **Resolve berhasil** ("Resolved: …"), Save, Scan berjalan | dump tiap langkah |
| **3** Pesan scan gagal | Dump setelah Scan offline memuat **teks pesan** (snackbar `scanProgress.error`, `InboxScreen.kt:117-122`); `logcat -b crash` kosong. Dump FIX 12 (`uji3_scan_offline.xml`) tidak memuat pesan → ulangi dan ambil dump **saat snackbar tampil** | dump dengan teks pesan |
| **5** Link offline | Pilih lagu yang link-nya **belum pernah dicek** atau `unchecked` (bukan baris yang sama dengan langkah online — FIX 12 memakai baris yang sama dan "Alive" identik di 3 langkah, kemungkinan cache). Offline: status **bukan "Dead"** (boleh "Can't verify"/"Unverified"); online: status benar | dump 3 langkah, **judul lagu tercatat** |
| **6** Tap cepat A lalu B | Catat judul A dan B dari dump **sebelum** ketuk; dua `input tap` < 1 dtk; metadata `media_session` = **judul B** | judul A, B, metadata |
| **7** Next setelah pindah | Judul lagu yang dipindah (X) dan **judul baris berikutnya** (Y) tercatat dari dump daftar sebelum; setelah pindah + `Next`: judul diputar = Y | X, Y, hasil |
| **10** Layar mati | Parse log: semua tik `state=3`; posisi naik monoton **dalam judul yang sama**; pergantian judul dicatat terpisah (FIX 12: judul berganti antara tik 20–30 dtk); 1 baris `BUFFERING/underrun` yang ada di `uji10_screen_off_log.txt` dijelaskan | tabel tik |
| **12** Beban banyak akun | Dump Sources **sebelum** scan memuat **A, B, C** + 2 akun asli (5 baris); `gfxinfo` ≥ 600 frame selama scan; B ditambahkan dengan memilih tipe "Likes" lalu `Save Source` (FIX 12: B/Resolved tetapi tidak pernah tersimpan) | dump Sources, gfxinfo |
| **13** Force-stop saat scan | Dump tepat sebelum `am force-stop` **memuat banner "Scanning"**; setelah buka dan Scan, lalu Scan **kedua kali**: total Inbox dan hitungan per akun **sama** antara scan 1 dan 2 (idempoten); judul tidak ganda di daftar akun yang discan | dump sebelum/sesudah × 2 |
| **18** Hapus sumber | Hitungan di Sources **dicatat sebelum**; hapus **A**: total Inbox turun sebesar lagu khusus A; lalu hapus **C selagi scan C berjalan** (banner tampil di dump saat ketuk): scan berhenti tanpa crash; sumber asli tidak berubah; Queue/Library tidak berubah | hitungan sebelum/sesudah, dump dialog |
| **19** Resolve ganda | Dengan A di P2 sudah bisa: Resolve dua kali cepat → "Resolved: …" tampil **sekali**, tanpa galat ganda (bukti FIX 12 menunjukkan galat, bukan hasil) | dump |
| **23 (baru)** Tombol media | Matriks P1 S1–S4 pada build 16, kunci 126/127/85/87/88 | tabel P1 |
| **17L** Next di Library | Ikuti **P4e** di bawah (I9 = YA). LULUS hanya jika **urutan judul yang diputar = urutan judul di daftar Library** (FIX 12 hanya memeriksa duplikat dan loncat ke awal, bukan urutan), tanpa judul ganda, tanpa kembali ke atas, melewati urutan ke-41 | daftar urutan Library dari dump, daftar judul yang diputar, perbandingan baris per baris |
| **0, 8, 9/20, 11, 16 visual** | tetap **PERLU MALIK**: video gulir dan pemutar, headset (S1-S4 punya kunci, tetapi cabut fisik hanya Malik), potongan teks di huruf 1.3/1.5, lanjut otomatis (penggeser Compose tanpa node) | bukti dari FIX 12 sudah ada |

**4e. Uji 17L — isi Library dan uji urutan Next (I9 = YA)** — jalankan **setelah** semua uji di 4b dan **sebelum** 4d. Batas total 45 menit; batas Next 20 menit.
1. **Isi (≥ 45 lagu):** Inbox → filter `Has link` → ketuk baris → ketuk link pertama di dropdown `DOWNLOAD LINKS` (lagu pindah ke Queue, browser terbuka) → `am start -n com.djlibandro/.MainActivity` → ulangi sampai Queue = **45**. Agent **tidak berinteraksi** dengan halaman web (tanpa ketuk, tanpa isi form, tanpa unduh). Tiga kegagalan berturut-turut pada satu lagu: lewati lagu itu. Lalu di tab Queue ketuk `Done` pada tiap baris sampai Queue 0 dan Library 45 (cek jumlah dari dump).
2. **Catat urutan daftar:** gulir seluruh Library, simpan urutan judul dari dump (45 judul, tanpa duplikat; bila ada judul kembar di daftar, catat posisinya).
3. **Uji:** putar lagu pertama, ketuk `Next` 44× (jeda 2 dtk), catat judul tiap kali dari `media_session`. **LULUS** jika urutan judul yang diputar = urutan daftar (baris per baris), tanpa judul ganda, tanpa kembali ke atas, melewati urutan ke-41. Satu ketidakcocokan = GAGAL dengan baris yang berbeda ditempel. Batas halaman ke-81 **tidak** tercakup (Library 45); itu ditutup oleh Uji 17 Inbox (85×).
4. **Kembalikan (I10 = KEMBALIKAN):** pada tiap baris Library, menu `⋮` → `Delete from Library` sampai Library 0 (lagu kembali ke Inbox). Lalu `am force-stop` paket browser (jangan menonaktifkan). Tulis di laporan: "tab browser menumpuk: Malik menutupnya manual".

**4c. Dokumen (wajib, dalam commit `F13-P4`):**
- `ACUAN.md`: §1 status (FIX 13, 1.2.1 build 16), §4 (baris yang berubah), §7, §10 (akar masalah crash media-button dan playlist stub — pola `[area] → [repro] → [root cause] → [fix] → [validasi]`), §11 (hasil tes + angka P3), §14 judul + jalur APK, §14.4 tambah **#23 Tombol media saat idle** dan **#24 Tambah playlist**.
- `docs/LOG-SESI.md`: Sesi 22 (FIX 13) berisi hash tiap commit paket dan kandidat, hasil tes dengan angka, status "belum diverifikasi di HP" untuk bagian PERLU MALIK.

**4d. Pembersihan (seperti FIX 12 P3):** Queue 0, Library 0 (setelah 4e), sumber A/B/C uji dihapus, crate `UJI_*` dihapus, `/sdcard/uji_*` dihapus, pengaturan HP dikembalikan (tempel keluaran `settings get`), total Inbox akhir dicatat (**bandingkan dengan jumlah awal sesi ini, bukan 1704**; FIX 12 berakhir di 1709).

### 3. Yang DILARANG di FIX 13 (batas lingkup)

- Menyentuh layar/berkas selain yang disebut di tiap paket (tidak ada "sekalian" di `QueueScreen`, `LibraryScreen`, `ExpandablePlayer`, `SoundCloudUrlHelper` selain yang dinyatakan).
- Mengubah skema Room, `MIGRATION_*`, atau tes Room yang ada.
- Menambah fitur (mis. unduhan, BPM/key, notifikasi baru di luar kontrak foreground P1 Langkah B).
- Memperbaiki sesuatu di luar P1–P3 walau terlihat: **catat sebagai temuan** (`[area] → [repro] → [akar masalah] → [usulan]`) di laporan.

### 4. Laporan akhir (format wajib, checklist, tanpa pembuka)

Satu baris per butir: `[ ] Pn — status (LULUS / GAGAL / TIDAK TERBUKTI / PERLU MALIK / DILEWATI) — alasan satu kalimat — jalur bukti`. Lalu: tabel P1, tabel baseline dan akhir P3, daftar commit (hash), keluaran `git status --short`, jumlah tes (`testDebugUnitTest`), ukuran APK + verifikasi `apksigner`, dan **Daftar PERLU MALIK** dengan jalur video/screenshot. Temuan baru memakai pola `[area] → [repro] → [akar masalah] → [fix] → [bukti validasi]`, urut severity.

## ISIAN (edit bila berubah; kosong = pakai nilai di sini)

| # | Isian | Jawaban |
|---|---|---|
| I1 | URL akun uji A (playlist) | `https://soundcloud.com/officialmonomusic/sets/mono-usb-001` |
| I2 | URL akun uji B dan C | B: `https://soundcloud.com/user-782639107/likes`  C: `https://soundcloud.com/egnevermusic/likes` |
| I3 | Cadangan | Agent menjalankan `adb backup` (Malik menyetujui di HP) |
| I4 | Internet HP | Wi-Fi; offline = `svc wifi disable` **dan** `svc data disable`, keadaan awal dicatat dan dipulihkan |
| I5 | Kunci layar | Malik mematikannya sebelum mulai; agent hanya memverifikasi (jangan menebak PIN) |
| I8 | Batas waktu per uji | 5 menit per uji (kecuali uji gulir/Next/scan: 15 menit per akun); lewat batas = "GAGAL: waktu habis" |
| I9 | Isi Library ≥ 45 lagu untuk Uji 17L (membuka browser ±45×; tab Chrome/Samsung Internet menumpuk, agent tidak berinteraksi dengan halamannya) | **YA** (Malik setuju browser terbuka ±45×) |
| I10 | Setelah Uji 17L, lagu Library | **KEMBALIKAN** ke Inbox (`Delete from Library`) |

## Definition of Done keseluruhan

- [ ] P1: tabel S1–S4 sebelum/sesudah, 0 crash di build 16, dua tes baru gagal→lulus, potongan Media3 ditempel.
- [ ] P2: galat nyata dari logcat ditempel; A bisa ditambahkan dan discan di HP, atau akar masalah sebenarnya + alasan berhenti.
- [ ] P3: baseline, tiap kandidat dengan keputusan, tabel akhir; tidak ada regresi fungsi Inbox.
- [ ] P4: tiap uji di tabel 4b punya status dan bukti sesuai kriteria; yang tidak memenuhi = TIDAK TERBUKTI.
- [ ] 4e: Library terisi 45, urutan judul diputar vs daftar dibandingkan baris per baris, Library kembali 0, tidak ada interaksi dengan halaman browser.
- [ ] `testDebugUnitTest` 0 gagal (≥ 249 + tes baru); `assembleRelease` sukses; APK `djlibandro-v1.2.1-build16-release.apk` terverifikasi `apksigner`.
- [ ] Tidak ada `uninstall`, `pm clear`, `run-as` (riwayat perintah ditempel); pemasangan hanya `install -r`.
- [ ] `ACUAN.md` dan `docs/LOG-SESI.md` diperbarui; pengaturan HP dikembalikan; repo `git status --short` bersih setelah commit.
