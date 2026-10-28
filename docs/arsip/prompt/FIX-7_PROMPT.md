# FIX 7 — Kedip pemutar, tarik-tutup, artwork tajam, posisi scroll, penanda lagu aktif, tombol download

> **Untuk Malik (bukan bagian prompt):** taruh di `D:\08_VIBECODE_PROJECT\djlibandro\FIX-7_PROMPT.md`, lalu suruh agent: *"Baca FIX-7_PROMPT.md lalu kerjakan."* Prompt ini sudah menggabungkan empat masalahmu, tambahan yang kamu minta, dan temuan dari hasil FIX 6.
>
> **Yang saya periksa:** rekaman `011518` (13,7 detik, kecerahan rata-rata layar dihitung per frame), screenshot `011847`, dan kode proyek **sebelum FIX 6** (build 9). Kode setelah FIX 6 belum saya lihat, jadi nomor baris di bawah dari build 9 dan agent harus mencarinya lewat nama fungsi/selektor yang disebut.
>
> ## Hasil FIX 6 Tahap B (dicocokkan dengan screenshot)
> Sesuai target: bar atas 204 px (72 status + 132), segmented ±96 px, jarak antar baris ±188 px (target 186), artwork baris 144 px, garis pemisah mulai x=228, kapsul 145 px dengan tab bar penuh di bawahnya. Tidak ada yang perlu dikoreksi dari angka itu.
>
> ## Temuan (urut keparahan): `[area] → [repro] → [akar] → [perbaikan] → [bukti]`
>
> | # | Area | Repro | Akar | Perbaikan | Status bukti |
> |---|---|---|---|---|---|
> | 1 | **Kedip setelah lepas tarikan** (masalah 2) | Tarik pemutar sedikit, lepas, kartu kembali ke atas | Di rekaman ada **5 kejadian** (5,34 s; 6,97 s; 10,14 s; 10,96 s; 11,89 s): setelah kartu kembali ke atas, kecerahan layar turun 87 → 67 dalam ±0,15–0,19 s, bertahan ±0,08 s, lalu **kembali 87 seketika**. Yang tembus **hanya latar gradien** (daftar Inbox terlihat di belakangnya); artwork, teks, tombol tetap padat. Tidak terjadi saat buka. Ini melanggar aturan FIX 6 "latar kartu selalu opak". **Penyebab pasti belum terbukti.** Tersangka utama: crossfade dua-buffer di `GradientField.kt` (lama digambar dengan alpha `1 − fade`, buffer cadangan tidak pernah diisi saat komposisi pertama) | P1: audit semua sumber alpha, crossfade tidak boleh membuat gambar tembus, alas gelap opak | Terbukti dari rekaman; penyebab = dugaan |
> | 2 | **Tutup terlalu susah** (masalah 2) | Tarik ±1/4 layar (480 px), lepas: balik ke atas | `shouldDismiss`: `jarak + kecepatan/5 > 0,3 × 1920 = 576 px` (192dp). Angka itu dari referensi iOS (layar lebih tinggi, jari lebih leluasa) | P2: ambang 0,15 → 288 px (96dp) | Terbukti dari kode |
> | 3 | **Artwork berpiksel** (masalah 3) | Buka pemutar | Di 4 frame berbeda artwork tampak **berkotak ±9 px** = gambar **100×100** (`-large`, hasil `toThumbnailUrl()`) atau 500 px yang di-decode sekecil ukuran kapsul (108 px), lalu diperbesar ×9. "Tiba-tiba bener" = request ulang di ukuran besar | P3: request artwork besar dengan ukuran eksplisit 500 px, prefetch memakai request yang sama | Terbukti dari rekaman; mekanisme = dugaan |
> | 4 | **Baris "Checking…" banyak sekaligus** (masalah 4) | Daftar Zaveino's Likes setelah ada lagu baru | `TrackRow.kt:296` (dan `QueueTrackRow.kt:361`): `hasChecking = links.any { it.status == "unchecked" }` → teks **"Checking…"**. Padahal `unchecked` = status bawaan semua link baru (`LinkExtractor.kt:74,93,114`) dan **tidak ada yang memvalidasi setelah scan**: parameter `linkValidator` di `SoundCloudScanner.kt:30` tidak dipakai; validasi hanya jalan saat dropdown dibuka (`InboxViewModel.kt:190–206`). Jadi tulisan "Checking…" menyesatkan; FIX 6 membuatnya biru sehingga jauh lebih mencolok. Selain itu **scan memang terjadi**: baris teratas beda dari screenshot 20:20. Pemicu scan hanya tiga: tombol Scan (`InboxScreen.kt:172`), **tarik-untuk-refresh** (`InboxScreen.kt:379`), tambah sumber (`SourcesViewModel.kt:112`) | P7: "Checking…" hanya saat benar-benar sedang diperiksa; ambang tarik-refresh dinaikkan | Terbukti dari kode; pemicu persis = tidak diketahui |
> | 5 | **Posisi scroll hilang** (masalah 1b) | Scroll Inbox ke tengah, pindah tab, balik | `rememberLazyListState()` dibuat **di dalam** layar (`InboxScreen.kt:369`, `QueueScreen.kt:96`, `LibraryScreen.kt:255`) yang berada di `when (selectedTab)`, jadi ikut hilang saat tab berganti. `StateFlow` daftar sudah `SharingStarted.Eagerly` dan ViewModel hidup di atas `NavDisplay`, jadi daftar tidak kosong saat kembali: cukup angkat state ke atas | P4 | Terbukti dari kode |
> | 6 | **Penanda lagu aktif** (masalah 1a) | Cari lagu yang sedang diputar di daftar | Baris aktif hanya diberi bar audio kecil di artwork + tombol pause merah (`TrackRow.kt:126–133, 203–208`); tidak mencolok | P5: judul merah + latar tipis | Permintaan |
> | 7 | **Tombol download di pemutar** (masalah 1c) | Di layar penuh | Belum ada; `DjRepository.getDownloadLinksForTrack(trackId): Flow<List<LinkEntity>>` sudah tersedia (`DjRepository.kt:164`) | P6 | Permintaan |
>
> **Asumsi (edit satu baris kalau salah):**
> - **A1:** Tombol download di pemutar **hanya membuka link** (sama seperti `Intent` di `InboxScreen.kt:408`). Di dropdown Inbox, klik link download juga memindahkan lagu ke Queue + Undo. Itu **tidak** ditiru di pemutar (pemutar tidak punya snackbar). Kalau mau ikut pindah ke Queue, bilang.
> - **A2:** Link `dead` tidak ditampilkan di tombol download; sisanya ya.
> - **A3:** Penanda lagu aktif berlaku di **Inbox, Queue, dan Library**.
> - **A4:** Semua angka bertanda "estimasi" (ambang 0,15, tint 10%, ambang tarik-refresh 120dp) disetel setelah kamu tes di J7.
> - **A5 (menyimpang dari FIX 6, diterima):** agent memindahkan `CrateChipRow` Library ke **dalam** `LazyColumn` (jadi ikut tergulung, bukan menempel). Spesifikasi FIX 6 bilang "tidak diubah". Dibiarkan karena judul besar sekarang item pertama; dicatat di `ACUAN.md`. Kalau kamu mau chip menempel lagi, itu paket terpisah.
> - **A6:** Versi naik ke 1.1.1 build 12.

---

## PROMPT

Kamu agent Antigravity untuk `D:\08_VIBECODE_PROJECT\djlibandro` (Kotlin 2.3.20, Jetpack Compose, Coil 2.7.0, `minSdk = 27`, target Samsung J7 Prime 1080×1920 px, 1dp = 3px). Keadaan awal: setelah FIX 6 Tahap B, `versionCode = 11`, `versionName = "1.1.0"`, 168 tes. Tujuan FIX 7: tujuh perbaikan di Bagian 3. **Fungsi lain, data, dan alur tidak berubah.**

### 0. Aturan wajib

1. Baca `ACUAN.md`, `docs/LOG-SESI.md` (Sesi terakhir), `FIX-6_PROMPT.md` (aturan 6–9 masih berlaku), dan **kode saat ini**. Nomor baris di dokumen ini dari build 9; cari lewat nama fungsi/selektor.
2. **Dilarang menebak.** Angka di sini final kecuali bertanda "estimasi". Kalau kode berbeda dari yang dijelaskan, berhenti dan laporkan (bahasa non-teknis).
3. **Boleh disentuh:** `ExpandablePlayer.kt`, `MorphingArtwork.kt`, `PlayerGeometry.kt`, `MiniPlayer.kt` (hanya bila perlu), **`GradientField.kt` (khusus P1: hanya blok gambar crossfade dan inisialisasi buffer; `ensureGradientColors` dan `computeGradientPixels` tidak diubah, dikunci `testGradientFieldMath`)**, `ui/components/{TrackRow,LinkStatusInline}.kt`, `ui/queue/{QueueScreen,QueueTrackRow}.kt`, `ui/library/{LibraryScreen,LibraryTrackRow}.kt`, `ui/inbox/InboxScreen.kt`, **`Navigation.kt` (khusus P4 dan P6)**, `ui/theme/*` (hanya menambah), tes baru, dokumen, `app/build.gradle.kts` (versi), `baseline-prof.txt` (hanya menambah).
4. **Dilarang disentuh:** ViewModel (kecuali tidak ada; semua perubahan data di UI), DAO/Room, skema DB, `LinkValidator`, `SoundCloudScanner`, `AudioPreviewPlayer`, `PlaybackService`, `NowPlayingSheet.kt` (dikunci `OptimizationAssetsTest`), rumus kapsul/tab bar, geometri kartu `playerFrame`, `PlayerSpring`.
5. **Dikunci tes, jangan diubah/dihapus:** `miniPlayerBottomMargin`, `dragToProgress`, `shouldDismiss`, `miniAlpha`, `fullAlpha`, `listBottomPadding`, `PlayerAnimMillis = 300`, `MiniPlayerHeight`, `MiniPlayerGap`, semua tes FIX 5/6. Fungsi baru memakai **nama baru**. Tes lama tidak diedit, hanya ditambah.
6. Tidak ada library baru, font baru, blur, `RenderEffect`, AGSL. Teks UI Inggris. API ≤ 27 atau dicek `Build.VERSION`.
7. Performa J7: nilai animasi dibaca hanya di fase layout/draw. Dilarang `graphicsLayer { alpha }` tanpa `ModulateAlpha` pada subtree besar. Latar kartu pemutar selalu opak.
8. **Dilarang menulis "kedip hilang", "tajam", "mulus", "terverifikasi di HP" tanpa bukti.** HP tidak tersambung → **"tidak terukur"**.
9. Satu commit per paket (`F7-P1: ...`). **Dilarang `git add -A` / `git add .`**, stage per berkas, **jangan push**. Laporan: checklist, tanpa pembuka, kode/keluaran nyata, temuan `[area] → [repro] → [akar] → [perbaikan] → [bukti]`.

### 1. Fitur yang dilindungi

Semua di tabel FIX 6 Bagian 1, ditambah: tarik-untuk-refresh Inbox, klik link download di dropdown (buka browser + pindah ke Queue + Undo), `Back`/grip menutup pemutar, kapsul 48dp pada 1590 px, spring buka/tutup, artwork terbang, gestur tarik, marquee, `GradientField` beranimasi hanya saat terbuka penuh dan memutar.

### 2. Token/fungsi murni baru (semua bisa dites JVM)

| Nama | Berkas | Nilai |
|---|---|---|
| `PlayerDismissFraction` | `PlayerGeometry.kt` | `0.15f` (estimasi; FIX 6: 0,30) |
| `shouldDismissPlayer(dragY, vPxPerSec, hPx)` | `PlayerGeometry.kt` | `dragY > 0f && dragY + vPxPerSec / 5f > hPx * PlayerDismissFraction` |
| `gradientCrossfadeAlphas(fade)` | `GradientField.kt` | `Pair(1f, fade.coerceIn(0f, 1f))` (lama selalu penuh, baru naik) |
| `ArtworkLargeRequestPx` | `MorphingArtwork.kt` | `500` |
| `linkDisplayState(status, checkedAt, nowMs)` | `ui/components/LinkStatusInline.kt` | lihat P7 |
| `playerDownloadLinks(links)` | `PlayerGeometry.kt` atau berkas baru | lihat P6 |
| `ActiveRowTint` | `ui/theme/Color.kt` | `Color(0x1AFA243C)` (`MusicRed` 10%, estimasi) |
| `ListStateStore<K>` | berkas baru `ui/components/ListStateStore.kt` | lihat P4 |

### 3. Paket kerja (berurutan)

**P0 — Audit awal (tanpa commit kode).**
- `git log --oneline -n 20`: harus ada `F6-A1…A7` dan `F6-B1…B7`, satu commit per paket. Untuk tiap commit `git show --stat`: laporkan berkas di luar daftar "boleh disentuh" FIX 6 dan pemakaian `git add -A` (kalau ada, tulis saja, jangan ubah riwayat). Tempel keluaran.
- `./gradlew testDebugUnitTest`: catat jumlah (diharapkan 168).
- `Select-String` di `ExpandablePlayer.kt`: `tween(PlayerAnimMillis`, `stiffness = 400f`, `showCapsule`, `requiredSize`, `graphicsLayer {` (tempel hasil; aturan DoD FIX 6 meminta nol temuan untuk empat yang pertama).
- **Audit alpha (untuk P1):** tabel `berkas:baris | ekspresi | bisa < 1 saat progress = 1, dragY = 0, tidak sedang drag? (ya/tidak + alasan)` untuk setiap `alpha`, `animate*AsState`, `Animatable`, `drawImage(... alpha`, `.background(`, `drawBehind` di `ExpandablePlayer.kt`, `MorphingArtwork.kt`, `GradientField.kt`, `MiniPlayer.kt`. Tempel tabelnya di laporan P1.

**P1 — Kedip: latar pemutar tidak boleh tembus.**
Bukti dari rekaman: setelah snap-back, hanya **latar gradien** tembus (±69% opak, kecerahan layar 87 → 67) selama ±0,25 s, lalu pulih seketika. Pada keadaan itu (`progress = 1`, `dragY = 0`) **tidak boleh ada apa pun** di bawah kartu yang terlihat. Kerjakan:
- **P1a. Alas opak.** Anak pertama di dalam kartu (sebelum `GradientField`): `Box(Modifier.fillMaxSize().background(SurfaceDark))`. Jika `drawBehind` kartu ternyata tidak opak atau tidak ada, perbaiki di situ juga dan tulis temuannya.
- **P1b. Crossfade `GradientField` (tersangka utama).** Dari kode build 9 (`GradientField.kt`, blok `Canvas` ±baris 234–262):
  ```kotlin
  // SEBELUM
  if (fade < 1f) {
      drawImage(image = oldBmp, dstOffset = IntOffset.Zero, dstSize = dstSize, alpha = 1f - fade, filterQuality = FilterQuality.Low)
      drawImage(image = newBmp, dstOffset = IntOffset.Zero, dstSize = dstSize, alpha = fade,      filterQuality = FilterQuality.Low)
  }
  // SESUDAH: gambar lama selalu penuh, gambar baru naik di atasnya; tidak pernah tembus
  if (fade < 1f) {
      val (oldAlpha, newAlpha) = gradientCrossfadeAlphas(fade)   // (1f, fade)
      drawImage(image = oldBmp, dstOffset = IntOffset.Zero, dstSize = dstSize, alpha = oldAlpha, filterQuality = FilterQuality.Low)
      drawImage(image = newBmp, dstOffset = IntOffset.Zero, dstSize = dstSize, alpha = newAlpha, filterQuality = FilterQuality.Low)
  }
  ```
  Dan inisialisasi: pada komposisi pertama `remember(activeColors)` hanya mengisi buffer cadangan, sehingga buffer lama kosong (transparan). Isi **kedua** buffer dengan piksel awal, dan lewati crossfade pada eksekusi pertama `LaunchedEffect(activeColors)` (tanda `var initialized`); crossfade hanya jalan ketika isi warna benar-benar berubah. `isExpanded` dan loop animasi tidak diubah.
- **P1c.** Kalau tabel audit menemukan sumber alpha lain yang bisa < 1 pada keadaan di atas (misal alpha yang bergantung `settled`/`isDragging`), hapus atau ganti dengan nilai yang tidak bergantung keduanya. Tulis temuannya persis.
- **P1d.** `settled`/`delay(150)` dari FIX 6 A2 tidak boleh mengubah alpha, ukuran, atau klip apa pun; hanya boleh mengatur `isExpanded` loop gradien.
- Tes: `gradientCrossfadeAlphas(0f) = (1f, 0f)`, `(0.31f) = (1f, 0.31f)`, `(1f) = (1f, 1f)`, `(-1f)`/`(2f)` terjepit; invarian "alpha gambar lama selalu 1".
- Laporan: tempel tabel audit + dua blok kode sebelum/sesudah. Tulis jujur: **"penyebab pasti tidak terukur; kedip dihilangkan secara struktural"** sampai rekaman baru.
- Commit `F7-P1`.

**P2 — Tutup lebih mudah.**
`shouldDismiss` (0,3 × tinggi = 576 px di J7) terlalu jauh. Tambah `shouldDismissPlayer` (Bagian 2) dan **ganti pemanggilan** di blok `onDragEnd` `ExpandablePlayer.kt` (cari `shouldDismiss(`). `shouldDismiss` lama tetap ada. Tes (H = 1920): `(287,0) = false`, `(289,0) = true`, `(480,0) = true` (1/4 layar), `(100, 2000) = true`, `(200, -1000) = false`, `(0, 5000) = false`. Konstanta lain di gestur tidak diubah. Commit `F7-P2`.

**P3 — Artwork tajam.**
- `MorphingArtwork.kt`: bangun request lewat satu fungsi dan pakai juga di prefetch:
  ```kotlin
  fun artworkLargeRequest(context: Context, largeUrl: String, thumbKey: String?): ImageRequest =
      ImageRequest.Builder(context).data(largeUrl).size(ArtworkLargeRequestPx)   // ukuran eksplisit, bukan dari layout
          .apply { if (!thumbKey.isNullOrBlank()) placeholderMemoryCacheKey(thumbKey) }
          .crossfade(120).build()
  ```
- Pastikan `largeUrl = track.artworkUrl.toLargeArtworkUrl()` (**bukan** `toThumbnailUrl()`), `thumbKey = track.artworkUrl.toThumbnailUrl()`, dan `AsyncImage` tidak memakai `Modifier.size(...)` yang berubah per frame sebagai sumber ukuran request. `model` tetap di-`remember(largeUrl, thumbKey)`.
- Blok prefetch di `ExpandablePlayer.kt` (`LaunchedEffect(track.id, track.artworkUrl)`, "Prefetch 500px large artwork") memakai `artworkLargeRequest(...)` yang sama supaya kena cache memori.
- Kapsul dan baris daftar tetap memakai thumbnail. `ArtworkView.kt` tidak diubah.
- Tes: `ArtworkLargeRequestPx == 500`. Bukti lain: tempel potongan kode `MorphingArtwork` dan hasil `Select-String "toThumbnailUrl"` di berkas itu (harus hanya untuk `thumbKey`).
- Commit `F7-P3`.

**P4 — Posisi scroll tetap saat pindah tab.**
Akar: `rememberLazyListState()` ada di dalam layar (selektor `val listState = rememberLazyListState()` di `InboxScreen`, `QueueScreen`, `LibraryScreen`), dan layar dibuang saat `when (selectedTab)` berganti. Kerjakan:
- Berkas baru `ListStateStore<K>(factory: () -> T)` murni (tanpa Compose, supaya bisa dites): `fun get(key: K): T = map.getOrPut(key, factory)`. Tes: kunci sama → **objek sama**; kunci beda → objek beda; `factory` dipanggil sekali per kunci.
- `Navigation.kt`, di fungsi yang sama dengan `inboxViewModel/queueViewModel/libraryViewModel` (**di atas** `NavDisplay`, bukan di dalam `entry<HomeNavKey>`): `val inboxListStates = remember { ListStateStore<Long?> { LazyListState() } }`, `val queueListState = rememberLazyListState()`, `val libraryListState = rememberLazyListState()`.
- Tiap layar menerima parameter baru **dengan nilai bawaan** supaya pemanggil/tes lain tetap kompilasi: `QueueScreen(..., listState: LazyListState = rememberLazyListState())`, `LibraryScreen(...)` sama; `InboxScreen(..., listStates: ListStateStore<Long?>? = null)`: di dalam akun, `listState = remember(sourceKey) { listStates?.get(sourceKey) ?: LazyListState() }` dengan `sourceKey` = id akun/sumber yang sedang dibuka (cari di kode: nilai yang menentukan daftar mana yang tampil). Tiap akun menyimpan posisinya sendiri; membuka akun lain mulai dari atas. Kalau `InboxAccountsView` punya `LazyColumn`, perlakukan sama dengan kunci `null`.
- Hapus `rememberLazyListState()` lokal di tiga layar itu (diganti parameter). Tombol Top/`scrollToItem(0)`, `largeTitleCollapse`, dan `NavBar` tetap membaca `listState` yang sama.
- Jangan simpan posisi ke ViewModel/DB. Kunci item `LazyColumn` (`key = { it.track.id }`) tidak diubah.
- Commit `F7-P4`.

**P5 — Penanda lagu yang sedang aktif.**
Parameter `isActive` (lagu aktif, termasuk saat jeda) dan `isPlaying` sudah ada di `TrackRow`, `QueueTrackRow`, `LibraryTrackRow` dan sudah diisi pemanggil (`isActive = isCurrent`). Jangan ubah pemanggil. Di ketiga baris:
- Judul: `color = if (isActive) MusicRed else TextPrimary`.
- Latar baris penuh lebar: `if (isActive) ActiveRowTint else Color.Transparent` (gambar dengan `drawBehind`/`background` **sebelum** padding; hairline tetap mulai di 76dp seperti FIX 6; tinggi baris tetap 62dp).
- Bar audio di artwork dan ikon pause merah tidak diubah (bar bergerak hanya saat `isPlaying`, diam saat jeda).
- Tanpa teks tambahan. Commit `F7-P5`.

**P6 — Tombol download di pemutar penuh.**
- Data (`Navigation.kt`, di atas `NavDisplay`):
  ```kotlin
  val downloadLinks by remember(container) {
      container.audioPreviewPlayer.playerState
          .map { it.currentTrack?.id }.distinctUntilChanged()
          .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else container.repository.getDownloadLinksForTrack(id) }
  }.collectAsState(initial = emptyList())
  ```
  (impor `flatMapLatest`, `distinctUntilChanged`, `map`, `flowOf`; `@OptIn(ExperimentalCoroutinesApi::class)` bila diminta.)
- Fungsi murni `playerDownloadLinks(links: List<LinkEntity>): List<LinkEntity>`: buang `status == "dead"`, buang `url` duplikat, urut: `alive`, lalu `unchecked`, lalu `blocked`/`error`. Tes: dead dibuang; urutan; duplikat; daftar kosong.
- `ExpandablePlayer(...)` mendapat dua parameter **opsional baru** (pemanggil lama tetap kompilasi): `downloadLinks: List<LinkEntity> = emptyList()`, `onDownloadLinkClick: (LinkEntity) -> Unit = {}`. Pemanggil di `Navigation.kt` mengisinya; `onDownloadLinkClick` membuka link dengan **kode yang sama persis** seperti `InboxScreen.kt:408` (`Intent(Intent.ACTION_VIEW, Uri.parse(link.url)).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }` dalam `try/catch`). **Tanpa** pindah ke Queue (asumsi A1).
- UI di `RegularNowPlayingContent`, blok judul/artis: bungkus jadi `Row(verticalAlignment = CenterVertically) { Column(Modifier.weight(1f)) { /* judul + artis seperti sekarang */ }; DownloadButton }`. Tombol hanya dikomposisi bila `playerDownloadLinks(downloadLinks).isNotEmpty()`. Tinggi baris = tinggi dua baris teks seperti sekarang, jadi **tidak ada elemen lain yang bergeser** (artwork slot tetap, kontrol tetap).
  - Tombol: lingkaran 40dp, latar `Color.White.copy(alpha = 0.18f)`, ikon `Icons.Rounded.Download` 22dp putih (cek ketersediaan di set ikon yang dipakai proyek; kalau tidak ada, pakai ikon panah-bawah yang sudah ada), `contentDescription = "Download"`, `enabled = isOpen`. Pakai `PlayerIconButton` bila cocok.
  - 1 link: ketuk langsung membuka. ≥ 2 link: ketuk membuka `DropdownMenu` (Material3, `containerColor = SurfaceRaised`); tiap item = titik status 6dp (alive `#30D158`, lainnya `#8E8E93`) + `link.host` 15sp putih; pilih item → buka link + tutup menu.
  - Menu adalah popup terpisah, jadi tidak ikut terpotong klip kartu.
- Tombol di dalam kartu yang bisa ditarik: pastikan ketuk tidak memicu gestur tarik dan tarik yang mulai dari tombol tetap bekerja.
- Commit `F7-P6`.

**P7 — "Checking…" hanya saat benar-benar memeriksa + ambang tarik-refresh.**
- **P7a. Status link.** Dalam kode, "sedang diperiksa" dikodekan `status == "unchecked"` **dengan `checkedAt` terisi** (`InboxViewModel.kt:200`: `updateLinkStatus(link.id, "unchecked", null, null, now)`; `QueueViewModel.kt:122` sama). Link baru dari scan: `unchecked` dengan `checkedAt == null`. Tambah di `LinkStatusInline.kt`:
  ```kotlin
  enum class LinkDisplayState { ALIVE, DEAD, CHECKING, UNVERIFIED }
  const val LinkInFlightWindowMs = 30_000L
  fun linkDisplayState(status: String, checkedAt: Long?, nowMs: Long): LinkDisplayState = when (status) {
      "alive" -> LinkDisplayState.ALIVE
      "dead" -> LinkDisplayState.DEAD
      "unchecked" -> if (checkedAt != null && nowMs - checkedAt in 0..LinkInFlightWindowMs) LinkDisplayState.CHECKING else LinkDisplayState.UNVERIFIED
      else -> LinkDisplayState.UNVERIFIED     // blocked/error: pertahankan teks/warna yang ada sekarang untuk dua status ini
  }
  ```
  Ganti penentuan `hasChecking` di `TrackRow.kt` (±baris 296, 415) dan `QueueTrackRow.kt` (±361, 428), serta `LibraryTrackRow` bila ada, dengan `linkDisplayState(...) == CHECKING`. Hasil: link `unchecked` yang **tidak** sedang diperiksa tampil sebagai **`N link(s)` dengan titik abu `#8E8E93`** (bukan "Checking…"); "Checking…" biru hanya selama ≤ 30 detik setelah dropdown memicu validasi. Perilaku dropdown, validasi, dan warna alive/dead tidak berubah. Tes: `unchecked`+`null` → UNVERIFIED; `unchecked`+`now-5s` → CHECKING; `unchecked`+`now-31s` → UNVERIFIED; `alive`/`dead`; `checkedAt` di masa depan → UNVERIFIED. `LinkStatusInlineTest.kt` yang ada tidak diedit.
- **P7b. Tarik-refresh tidak gampang kepicu.** `InboxScreen` memakai `PullToRefreshBox` (`InboxScreen.kt:377`, `onRefresh = { viewModel.triggerScan() }`), ambang bawaan 80dp. Naikkan ambang ke **120dp** (estimasi) **hanya jika** versi Material3 yang dipakai mengizinkannya dengan perubahan kecil (misal `Modifier.pullToRefresh(..., threshold = 120.dp)` + `PullToRefreshDefaults.Indicator(threshold = 120.dp)`). Kalau butuh perombakan lebih dari ±15 baris, **lewati** dan tulis di laporan. Tarik-untuk-refresh tetap ada (fitur dilindungi).
- Jangan menambah validasi otomatis dan jangan mengubah `SoundCloudScanner`/`LinkValidator`. Di laporan tulis: "pemicu scan yang terjadi di perangkat Malik tidak diketahui; tiga pemicu kode: ..." (tiga pemicu di tabel temuan 4).
- Commit `F7-P7`.

**P8 — Rilis 1.1.1.**
`versionCode = 12`, `versionName = "1.1.1"`. `testDebugUnitTest` (≥ 168 + tes baru, 0 gagal), `assembleRelease`, tempel keluaran nyata `Get-ChildItem app\build\outputs\apk\release`, `apksigner verify --verbose --min-sdk-version 27`, `aapt2 dump badging | findstr "versionName versionCode"` (harus `12` dan `1.1.1`). Tambah entri baseline-prof untuk berkas Kotlin baru; `OptimizationAssetsTest` lulus. Perbarui hanya bagian yang berubah di `ACUAN.md` (termasuk catatan penyimpangan `CrateChipRow`) dan tambah Sesi baru di `docs/LOG-SESI.md`. Tulis "belum terverifikasi di HP". Jika `adb devices` menemukan HP: `adb shell dumpsys gfxinfo com.djlibandro reset`, tarik-lepas 10×, buka-tutup 10×, lalu `dumpsys gfxinfo com.djlibandro` (Janky frames, p90, p95, frame > 100 ms); selain itu **"tidak terukur"**. Commit `F7-P8`.

### 4. Angka yang harus cocok

| Elemen | Seharusnya |
|---|---|
| Ambang tutup | `jarak + kecepatan/5 > 0,15 × 1920 = 288 px`; tarik 480 px pelan → menutup |
| Kedip | tidak ada penurunan kecerahan rata-rata layar > 3 poin dari ±87 setelah snap-back (rekaman lama: 87 → 67) |
| Artwork penuh | 500 px, tanpa kotak ±9 px |
| Scroll | indeks item pertama yang terlihat sama sebelum pindah tab dan sesudah kembali |
| Baris aktif | judul `#FA243C`, latar `MusicRed` 10%, tinggi tetap 62dp (186 px) |
| Tombol download | 40dp (120 px) di kanan blok judul; tidak ada elemen lain bergeser |
| "Checking…" | hanya ≤ 30 detik setelah dropdown dibuka |

### 5. Uji manual Malik (J7, **rekam layar seperti sebelumnya dan kirim videonya**)

1. Tarik pemutar ±150 px, lepas, 5 kali: kartu kembali ke atas **tanpa kedip**.
2. Tarik ±1/4 layar pelan, lepas: **menutup**. Sentak cepat: menutup. Tarik sangat pendek (±50 px): kembali.
3. Buka pemutar beberapa lagu berbeda: artwork tajam sejak terbuka.
4. Inbox: scroll ke tengah → Queue → Library → Inbox: posisi sama. Lalu Sources/back dan buka akun lain: akun lain mulai dari atas, akun semula tetap di posisinya.
5. Putar lagu, scroll jauh, pindah tab, kembali: baris lagu aktif langsung terlihat (judul merah + latar tipis); jeda: tanda tetap ada, bar diam.
6. Pemutar penuh pada lagu yang punya link: tombol download muncul; 1 link langsung terbuka di browser; 2+ link muncul menu. Lagu tanpa link: tidak ada tombol.
7. Setelah scan, baris link baru: `N link` abu, bukan "Checking…" biru; buka dropdown: "Checking…" sebentar lalu hijau/abu sesuai hasil.
8. Tarik daftar Inbox ke bawah di paling atas: refresh baru terpicu setelah tarikan lebih jauh dari sebelumnya.

### 6. Definition of Done

- [ ] P0: riwayat commit F6 dan hasil `Select-String` tertempel; tabel audit alpha tertempel di laporan P1.
- [ ] P1–P8 selesai, satu commit per paket, tidak ada `git add -A`, tidak ada push.
- [ ] Tidak ada perubahan di ViewModel, DAO/Room, `LinkValidator`, `SoundCloudScanner`, `AudioPreviewPlayer`, `NowPlayingSheet.kt`; fungsi/konstanta terkunci utuh; tes lama tidak diedit; total tes ≥ 168 + baru, 0 gagal.
- [ ] `GradientField.kt`: hanya blok crossfade dan inisialisasi buffer berubah (tempel `git diff` berkas itu).
- [ ] APK 1.1.1 build 12: `aapt2` cocok, `apksigner` Verifies.
- [ ] Setiap klaim visual disertai kode atau **"tidak terukur"**; "kedip hilang" hanya setelah rekaman Malik.
