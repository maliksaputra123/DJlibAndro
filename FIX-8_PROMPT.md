# FIX 8 — Sentak tidak menutup, kapsul menempel di daftar, download → Queue, build diagnosa kedip

> **Untuk Malik (bukan bagian prompt):** taruh di `D:\08_VIBECODE_PROJECT\djlibandro\FIX-8_PROMPT.md`, lalu suruh agent: *"Baca FIX-8_PROMPT.md lalu kerjakan."*
>
> **Catatan jujur:** saya belum melihat kode setelah FIX 7. Yang saya baca: kode build 9 (sebelum FIX 6) dan screenshot/rekaman kamu. Nomor baris di bawah dari build 9; agent harus mencari lewat selektor yang disebut dan berhenti kalau kodenya berbeda.
>
> ## Temuan (urut keparahan): `[area] → [repro] → [akar] → [perbaikan] → [bukti]`
>
> | # | Area | Repro | Akar | Perbaikan | Status bukti |
> |---|---|---|---|---|---|
> | 1 | **Sentak tidak menutup + terasa berat** | Sentak/tarik pemutar penuh ke bawah | **Kesalahan di skeleton A3 yang saya tulis di FIX 6:** komentar `(A3: pointerInput untuk tarik ditaruh di sini)` ada **setelah** `.graphicsLayer { translationY = dragY }`. Modifier `pointerInput` di dalam node yang ikut bergeser menerima posisi jari **relatif terhadap node yang sedang bergerak**, jadi tiap event: `Δkartu = Δjari − Δkartu_sebelumnya`. Pada kecepatan jari tetap, kartu hanya bergerak **±setengah kecepatan jari**, dan kecepatan yang dibaca `VelocityTracker` juga ±setengah. Cocok dengan keluhan "harus tarik jauh" dan "sentak tidak jadi mini". Di build 9 handler ada di `BoxWithConstraints` yang diam, jadi tidak terjadi | P1: pindahkan `pointerInput` ke ancestor yang diam; tambah aturan sentak | **Dari kode + hitungan**; belum terlihat di perangkat |
> | 2 | **Kapsul "menempel" ke daftar** | Buka Inbox/Queue/Library saat ada lagu | `Navigation.kt` (`entry<HomeNavKey>`): `Box(Modifier.fillMaxSize().padding(bottom = bottomPadding).background(BgBlack))` dengan `bottomPadding = listBottomPadding(...) = 110dp`. Jadi **daftar dipotong lurus di 530dp = 1590 px**, tepat di atas kapsul; di bawah garis itu hanya hitam. Kapsul berdiri di tepi potongan, bukan melayang di atas isi daftar seperti Apple Music. Tanpa lagu: daftar dipotong di 86dp (1662 px), pas dengan bagian hitam di screenshot kamu | P2: daftar memanjang sampai dasar layar (di belakang kapsul dan tab bar), `contentPadding` bawah = nilai `listBottomPadding` | **Terbukti** dari kode dan dari angka screenshot (1590 px) |
> | 3 | **Download di pemutar tidak memindah ke Queue** | Ketuk download di pemutar | Perubahan P6 FIX 7 memang hanya membuka link (asumsi A1 saya). Kamu memilih sebaliknya | P3: buka link **dan**, bila lagunya masih di Inbox, pindahkan ke Queue + Toast | Keputusan kamu |
> | 4 | **Kedip masih ada** (juga ±beberapa detik setelah sentak) | Sentak/tarik lalu lepas, tunggu | Audit alpha FIX 7 tidak menjelaskannya: semua jalur opak, padahal rekaman lama menunjukkan latar tembus. Penyebab **tidak diketahui**; empat kali tebak lewat kode belum cukup | P4: **APK diagnosa** (log file + HUD + tiga saklar) supaya penyebabnya bisa ditunjuk dari rekamanmu | Penyebab = tidak diketahui |
>
> **Asumsi (edit satu baris kalau salah):**
> - **A1:** Lagu dipindah ke Queue **hanya bila statusnya `inbox`** (sama seperti dropdown Inbox; di Queue dan Library klik link hanya membuka). Tidak ada Undo di pemutar; pengganti: tombol `Not done` di Queue.
> - **A2:** Umpan balik pindah = `Toast` "Moved to Queue" (pemutar penuh tidak punya snackbar).
> - **A3:** Versi `1.1.2-diag`, `versionCode = 13`. Build normal menyusul **dengan versionCode 14**. **Jangan uninstall** aplikasi di J7 (database library ikut hilang): APK diag cukup dipasang menimpa build 12.
> - **A4:** Angka estimasi: kecepatan sentak 1200 px/s (400dp/s), ambang jarak 0,15 × tinggi, HUD 8sp.

---

## PROMPT

Kamu agent Antigravity untuk `D:\08_VIBECODE_PROJECT\djlibandro` (Kotlin 2.3.20, Jetpack Compose, Coil 2.7.0, `minSdk = 27`, target Samsung J7 Prime 1080×1920 px, 1dp = 3px). Keadaan awal: `1.1.1 build 12`. Aturan 1–9 di `FIX-7_PROMPT.md` Bagian 0 berlaku penuh (tidak ada tebakan, tidak ada `git add -A`, tidak ada push, tes lama tidak diedit, laporan checklist tanpa pembuka, "tidak terukur" bila tanpa HP). Tambahan berlaku di bawah.

**Boleh disentuh (tambahan):** `Navigation.kt` (P2, P3), `ui/inbox/InboxScreen.kt`, `ui/inbox/InboxAccountsView.kt`, `ui/queue/QueueScreen.kt`, `ui/library/LibraryScreen.kt` (P2), `ExpandablePlayer.kt` (P1, P4), `GradientField.kt` (**hanya** baris `PlayerDiag.log(...)` dan satu saklar P4), `MorphingArtwork.kt` (hanya pendengar Coil untuk log), berkas baru `ui/diag/PlayerDiag.kt`, `ui/components/ListInsets.kt`, `app/build.gradle.kts`. **Dilarang:** ViewModel (boleh **memanggil** fungsi yang sudah ada), DAO/Room, `LinkValidator`, `SoundCloudScanner`, `AudioPreviewPlayer`, `NowPlayingSheet.kt`, `playerFrame`, `PlayerSpring`, `listBottomPadding` (dikunci tes).

### P0 — Utang bukti dari FIX 7 (tanpa commit kode)

Tempel di laporan:
- `git log --oneline -n 14` dan `git status`. Harus ada `F7-P1 … F7-P8`. Jika tidak ada atau berbentuk lain, tulis apa adanya.
- Jumlah tes **per kelas baru** (`GradientFieldTest`/`PlayerGeometryTest`/`ListStateStoreTest`/`LinkDisplayStateTest`/dll.) dan total. FIX 7 meminta ±23 tes baru; laporan lama hanya 9.
- Kode hasil P3 (`artworkLargeRequest` + pemakaiannya di prefetch), P4 (`ListStateStore` + pemakaian di tiga layar), P6 (blok UI `DownloadButton` + `playerDownloadLinks`), P7 (`linkDisplayState` + status ambang tarik-refresh: dikerjakan atau dilewati).
- Nilai `PlayerVeil` sekarang. Audit FIX 7 menulis alpha 0,15; di build 9 nilainya `#66666666` (0,4). Jika berubah di FIX 6, tulis commit yang mengubahnya.
- `ACUAN.md`/`LOG-SESI.md`/`baseline-prof.txt`: sudah diubah di FIX 7 atau belum.

### P1 — Gestur tarik: pindahkan ke node yang diam + aturan sentak

**Akar (verifikasi dulu):** cari `pointerInput` / `detectVerticalDragGestures` di `ExpandablePlayer.kt`. Jika berada **setelah** `.graphicsLayer { translationY = dragY... }` (atau `.offset`) pada rantai modifier kartu, itu penyebabnya (lihat tabel temuan 1). Tulis satu kalimat konfirmasi dengan nomor baris. Jika ternyata sudah di node yang diam, **berhenti dan laporkan**, jangan ubah apa pun.

**Perbaikan:** `pointerInput` dipasang di `BoxWithConstraints` akar (`fillMaxSize`, tidak bergeser), hanya aktif saat `isOpen && progress.value >= 0.99f`, seperti pola build 9 (`...then(if (isOpen) Modifier.pointerInput(Unit) { ... } else Modifier)`). Isi handler (`onDragStart`, `onVerticalDrag`, `onDragEnd`, `onDragCancel`, spring lepas) **tidak berubah** kecuali dua hal:
- `VelocityTracker` memakai `addPosition(change.uptimeMillis, change.position)` (sekarang `change.position` stabil karena node diam). Jangan memakai posisi lokal dari node yang bergeser.
- Aturan sentak di `PlayerGeometry.kt` (ganti isi `shouldDismissPlayer`, nama dan tanda tangan sama):
  ```kotlin
  const val PlayerFlingVelocityPx = 1200f   // 400dp/s, estimasi
  fun shouldDismissPlayer(dragY: Float, vPxPerSec: Float, hPx: Float): Boolean =
      (vPxPerSec > PlayerFlingVelocityPx) ||
      (dragY > 0f && dragY + vPxPerSec / 5f > hPx * PlayerDismissFraction)
  ```
  Tes F7-P2 untuk fungsi ini **boleh diperbarui** (H = 1920): `(0, 1300) = true` (sentak murni), `(20, 1201) = true`, `(20, 1100) = false`, `(289, 0) = true`, `(287, 0) = false`, `(480, 0) = true`, `(200, -1000) = false`, `(0, 0) = false`.
- Jangan menambah `launch` per event. `dragY` tetap `mutableFloatStateOf`.

Bukti di laporan: potongan rantai modifier **sebelum dan sesudah** (tunjukkan `pointerInput` sekarang di akar, sebelum node yang bergeser). Tulis: **"rasio gerak kartu : gerak jari belum terukur; diukur lewat log P4 (`drag dy` vs `finger dy`)"**. Commit `F8-P1`.

### P2 — Daftar memanjang di belakang kapsul dan tab bar

**Sebelum** (`Navigation.kt`, `entry<HomeNavKey>`, di dalam `Scaffold { innerPadding -> ... }`):
```kotlin
val bottomPadding = listBottomPadding(bottomBarHeight = innerPadding.calculateBottomPadding(), hasTrack = playerState.currentTrack != null)
Box(
    modifier = Modifier
        .fillMaxSize()
        .padding(bottom = bottomPadding)     // <-- memotong daftar di 530dp (1590 px) saat ada lagu
        .background(BgBlack)
) { when (selectedTab) { ... } }
```
**Sesudah:**
```kotlin
val bottomPadding = listBottomPadding(bottomBarHeight = innerPadding.calculateBottomPadding(), hasTrack = playerState.currentTrack != null)
CompositionLocalProvider(LocalListBottomInset provides bottomPadding) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgBlack)             // tanpa padding bawah: daftar sampai dasar layar
    ) { when (selectedTab) { ... } }
}
```
Berkas baru `ui/components/ListInsets.kt`: `val LocalListBottomInset = compositionLocalOf { 0.dp }`.

Di tiap layar (Inbox dalam akun, **Inbox daftar akun**, Queue, Library), pada `LazyColumn`: `contentPadding = PaddingValues(bottom = LocalListBottomInset.current)` (gabungkan dengan `contentPadding` yang sudah ada bila ada). Semua elemen yang sekarang **menempel ke dasar area daftar** harus tetap di atas kapsul, jadi tambahkan `padding(bottom = LocalListBottomInset.current)` pada: tombol `Top` (`BackToTopButton`), `SnackbarHost`, `EmptyState` (agar tetap di tengah area terlihat), dan indikator `PullToRefreshBox` tidak boleh berubah posisi. Cari semuanya dengan `Select-String "BackToTopButton|SnackbarHost|EmptyState|Alignment.BottomCenter"` di empat berkas layar dan tempel hasilnya.

Tab bar (`AppBottomBar`) **tidak diubah**: gradien 30dp `Transparent → BgBlack` di atasnya kini menampilkan baris daftar yang memudar, sesuai desain asalnya. `listBottomPadding` dan tesnya tidak diubah.

Angka yang harus cocok di J7: kapsul tetap 1590–1734 px; daftar kini tampil di belakang kapsul (baris terlihat melewati y=1590); batas bawah daftar = dasar layar (1920); `contentPadding` bawah 330 px (110dp) dengan lagu dan 258 px (86dp) tanpa lagu, jadi baris terakhir bisa digulir sampai tepat di atas kapsul (1590) dan tidak tertutup. Commit `F8-P2`.

### P3 — Tombol download di pemutar: buka link + pindah ke Queue

Di `Navigation.kt`, pada `onDownloadLinkClick` yang sekarang hanya membuka link, tambahkan setelah `startActivity(...)`:
```kotlin
val trackId = playerState.currentTrack?.id
if (trackId != null) {
    coroutineScope.launch {                                   // gunakan scope yang sudah ada di berkas itu
        val fresh = container.repository.getTrackById(trackId)   // status terbaru, bukan salinan lama di PlayerState
        if (shouldMoveToQueueOnDownload(fresh?.state)) {
            inboxViewModel.moveToQueue(trackId)               // fungsi yang sudah ada
            Toast.makeText(context, "Moved to Queue", Toast.LENGTH_SHORT).show()
        }
    }
}
```
`fun shouldMoveToQueueOnDownload(state: String?): Boolean = state == "inbox"` (letakkan di `PlayerGeometry.kt` atau berkas murni baru). Tes: `"inbox" → true`, `"queue" → false`, `"library" → false`, `null → false`. Dropdown Inbox/Queue tidak diubah. Commit `F8-P3`.

### P4 — Build diagnosa kedip

Tujuan: dari **satu rekaman + satu berkas log** kita bisa menunjuk kejadian yang bertepatan dengan frame kedip. Semua kode diagnosa dikunci `BuildConfig.PLAYER_DIAG` (konstanta `false` di build normal supaya dihapus R8).

- **D0 — Flag build.** `app/build.gradle.kts`: `buildFeatures { buildConfig = true }`; `buildConfigField("boolean", "PLAYER_DIAG", (project.findProperty("playerDiag") ?: "false").toString())`. APK diag dibangun dengan `.\gradlew.bat assembleRelease -PplayerDiag=true`. Tanpa `-P` hasilnya identik dengan sekarang (tidak ada HUD, tidak ada log).
- **D1 — `ui/diag/PlayerDiag.kt`.** `object PlayerDiag { inline fun log(tag: String, msg: String = "") }`: bila flag mati, tidak melakukan apa pun. Bila hidup: satu baris `"%08d %-5s %s".format(SystemClock.elapsedRealtime() % 100_000_000, tag, msg)` ke (a) ring buffer 40 baris di memori untuk HUD, (b) `File(context.getExternalFilesDir(null), "player-diag.txt")` lewat satu `Executor` thread tunggal (bukan thread utama; flush tiap 20 baris dan saat app `onStop`). Berkas dibuat ulang saat app mulai.
- **D2 — Kejadian yang dicatat** (satu baris tiap kejadian):

  | Tag | Kapan | Isi |
  |---|---|---|
  | `OPEN` / `CLOSE` | awal buka/tutup | `p=…` |
  | `DRAG` | `onDragStart` | `p=…` |
  | `DRAG` | tiap ±100 ms saat tarik | `dy=… finger=…` (`dy` = `dragY`; `finger` = total gerak jari di koordinat **akar**) |
  | `REL` | `onDragEnd` | `dy v dismiss` |
  | `SNAP` | spring `dragY` selesai | `p dy` |
  | `SETL` | `settled` berubah | `true/false` |
  | `GF` | `isExpanded` berubah; loop mulai/berhenti; iterasi pertama selesai (ms hitung) | |
  | `GF` | crossfade mulai/selesai | `fade` akhir |
  | `PAL` | ekstraksi warna mulai/selesai | `track=… src=thumb/large colors=hash` |
  | `ART` | pendengar Coil `onStart/onSuccess/onError` | `kind=thumb/large px=WxH` |
  | `PLR` | `isPlaying`/lagu berubah | `track id` |
  | `REC` | tiap 50 rekomposisi `ExpandablePlayer` dan `RegularNowPlayingContent` | `count` |
  | `JANK` | `Choreographer.FrameCallback`: selisih frame > 40 ms | `ms=…` |

- **D3 — HUD (hanya bila flag hidup).** Lapisan terakhir di `ExpandablePlayer`, `Modifier.align(TopStart).statusBarsPadding()`, tidak menerima sentuhan: teks 8sp monospace putih 70%, 8 baris terakhir dari ring buffer + satu baris status `t=<elapsed ms> p=… dy=… open=… settled=…`. Diperbarui ≤ 10 Hz lewat `State` yang dibaca hanya oleh HUD (jangan membaca di komposisi pemutar). Jam `t=` wajib terlihat di setiap frame rekaman supaya rekaman dan log bisa dicocokkan.
- **D4 — Tiga saklar uji** (hanya flag hidup), tiga kotak 24dp di kanan atas HUD berlabel `G`, `M`, `C`; ketuk = bergantian aktif/mati, status tampil di HUD:
  - `G` mematikan loop gradien: `GradientField(isExpanded = settled && !PlayerDiag.noGradientLoop)`.
  - `M` mematikan marquee: `if (isOpen && !PlayerDiag.noMarquee) Modifier.basicMarquee() else Modifier`.
  - `C` mematikan klip bentuk kartu: pada `graphicsLayer` kartu, `clip = !PlayerDiag.noClip`.
  Saklar disimpan di memori (reset saat app mulai).
- Tes (JVM): format baris log (`%08d`), ring buffer maksimum 40 baris (baris ke-41 menggeser yang pertama), dan bahwa `log` tidak menulis apa pun saat flag mati. Commit `F8-P4`.

### P5 — Rilis diagnosa 1.1.2-diag

`versionCode = 13`, `versionName = "1.1.2-diag"`. Jalankan `testDebugUnitTest` (≥ total sekarang + tes baru, 0 gagal), lalu `.\gradlew.bat assembleRelease -PplayerDiag=true`. Tempel keluaran nyata `Get-ChildItem app\build\outputs\apk\release`, `apksigner verify --verbose --min-sdk-version 27`, `aapt2 dump badging | findstr "versionName versionCode"` (harus `13` dan `1.1.2-diag`). Tambah entri baseline-prof untuk berkas Kotlin baru; `OptimizationAssetsTest` lulus. Perbarui hanya bagian yang berubah di `ACUAN.md` dan tambah Sesi baru di `docs/LOG-SESI.md`, termasuk: "build normal berikutnya wajib versionCode ≥ 14". Tulis "belum terverifikasi di HP". Commit `F8-P5`.

### Definition of Done

- [ ] P0 lengkap di laporan (riwayat commit F7, tes per kelas, kode P3/P4/P6/P7, `PlayerVeil`).
- [ ] P1: konfirmasi akar dengan nomor baris + rantai modifier sebelum/sesudah; `shouldDismissPlayer` memakai aturan sentak; tes diperbarui.
- [ ] P2: tidak ada `padding(bottom = bottomPadding)` pada Box daftar; tiap `LazyColumn` memakai `LocalListBottomInset`; tombol `Top`, snackbar, empty state diperiksa dan dilaporkan satu per satu.
- [ ] P3: hanya lagu berstatus `inbox` yang dipindah; `getTrackById` dipakai (bukan `playerState.currentTrack.state`).
- [ ] P4: build normal **tidak** punya HUD/log (tempel hasil `Select-String "PLAYER_DIAG"` dan bukti `-PplayerDiag` tidak diteruskan); build diag punya HUD dan berkas `player-diag.txt`.
- [ ] APK `1.1.2-diag` build 13 cocok di `aapt2`; `apksigner` Verifies; tidak ada `git add -A`; tidak ada push.
- [ ] Tidak ada klaim "kedip hilang"/"mulus"/"terverifikasi di HP".

---

## Uji untuk Malik (J7, rekam layar dengan HUD terlihat)

Pasang `djlibandro-v1.1.2-diag-build13` **menimpa** build 12 (jangan uninstall). Rekam semua skenario di satu video, lalu kirim **videonya dan berkas** `Android/data/com.djlibandro/files/player-diag.txt` (Android 8.1 di J7 mengizinkan membukanya lewat aplikasi File).

1. **Daftar:** Inbox/Queue/Library saat ada lagu: daftar terlihat di belakang kapsul dan memudar di atas tab bar; kapsul tidak lagi tampak menempel; gulir ke paling bawah: baris terakhir tidak tertutup kapsul; tombol Top dan snackbar di atas kapsul.
2. **Sentak** cepat ke bawah 5×: menutup jadi kapsul.
3. **Tarik pelan** ±1/4 layar lalu lepas: menutup. Tarik ±50 px lalu lepas: kembali.
4. **Kedip tanpa saklar:** tarik ±150 px, lepas, **tunggu 15 detik**, ulangi 3×.
5. **Dengan saklar:** ulangi skenario 4 sekali untuk tiap kondisi: `G` mati, lalu `M` mati, lalu `C` mati (satu saklar per putaran, sebut keras-keras di video atau ketik di HUD yang mana).
6. **Download:** lagu dari Inbox yang punya link: tombol download membuka link **dan** muncul "Moved to Queue"; lagu itu muncul di Queue. Lagu dari Queue/Library: hanya membuka link.
