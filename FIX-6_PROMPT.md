# FIX 6 (v2) — Tampilan Apple Music gelap + perbaikan pemutar dari rekaman J7 build 9

> **Untuk Malik (bukan bagian prompt):** taruh di `D:\08_VIBECODE_PROJECT\djlibandro\FIX-6_PROMPT.md` (timpa yang lama), lalu suruh agent: *"Baca FIX-6_PROMPT.md lalu kerjakan."*
>
> **Cara kerjanya:** dua tahap, dua APK. **Tahap A** hanya pemutar (kedip, tarik ke bawah, artwork terbang) → APK 1.0.9. Agent **berhenti** dan menunggu kamu tes di J7. **Tahap B** baru restyle daftar dan header (isi FIX 6 lama) → APK 1.1.0. Dipisah supaya kalau ada yang rusak, jelas penyebabnya.
>
> ## Hasil bedah rekaman (build 9, 60 fps, 11 detik)
>
> Sudah benar di build 9: kapsul 48dp dengan tab bar terlihat (perbaikan P13 berhasil), pil Date 40dp.
>
> | # | Area | Repro | Akar masalah | Perbaikan | Status bukti |
> |---|---|---|---|---|---|
> | 1 | **Kedip** | Ketuk kapsul. Di ujung animasi buka (±3,66 s di rekaman) **satu frame** seluruh pemutar tembus ±50% dan daftar Inbox muncul di belakangnya | **Belum terbukti.** Tersangka di kode: (a) `graphicsLayer { alpha }` pada seluruh isi layar penuh (`ExpandablePlayer.kt` baris 316–322) = buffer offscreen layar penuh di J7 ([dokumentasi `CompositingStrategy.Auto`](https://developer.android.com/reference/kotlin/androidx/compose/ui/graphics/CompositingStrategy)); (b) kapsul dilepas dari komposisi (`showCapsule`) dan `isFullyExpanded` menyala di frame yang sama, jadi loop `GradientField` mulai tepat di frame terakhir; (c) latar kartu bergantung pada urutan modifier `.layout` vs `.drawBehind` (sumber regresi P12) | A2: kartu selalu opak, alpha hanya di elemen daun dengan `ModulateAlpha`, kapsul tidak pernah dilepas, `GradientField` start tertunda | Frame kedip **terlihat jelas** di rekaman. Penyebab pasti: tidak terukur (tidak ada HP di sisi agent) |
> | 2 | **Tarik ke bawah aneh** | Tarik pemutar ke bawah. Kartu **mengecil dari atas** dengan isi terpotong dan memudar, lalu kotak abu penuh meluncur di belakang kapsul dan "meletus" jadi kapsul di akhir | **Terbukti dari kode + frame.** `dragToProgress()` mengubah jarak tarik menjadi `progress`, jadi kartu menyusut sambil ditarik. Di Apple Music kartu penuh **bergeser 1:1 mengikuti jari**, baru setelah dilepas mengecil jadi kapsul | A3: `translationY` = jarak jari, `progress` tetap 1 selama ditarik; lepas → satu spring | Terbukti dari kode dan 12 frame |
> | 3 | **Artwork tidak terbang** | Buka/tutup | Artwork mini memudar, artwork besar muncul terpisah (crossfade dua gambar). Referensi pakai satu artwork yang berpindah (`matchedGeometryEffect`) | A4: satu artwork, posisi/ukuran/radius di-interpolasi | Terbukti dari kode |
> | 4 | **Dua gaya animasi** | Buka/tutup lewat ketukan memakai `tween(300) + FastOutSlowIn`; gestur memakai `spring(stiffness = 400)` | Apple pakai satu spring `.smooth(duration 0.3, extraBounce 0)` untuk semuanya | A2: satu `PlayerSpring` (stiffness 438,65, damping ratio 1) untuk buka, tutup, lepas, dan snap-back | Terbukti dari referensi |
> | 5 | **Latar pucat** | Lagu dengan cover putih: latar abu-biru terang, judul putih sulit dibaca | Gradien terang + kerudung abu 40% tanpa blur | A5: batasi kecerahan warna gradien | Terbukti dari frame, angka batas = estimasi |
> | 6 | **Kontrol naik saat jeda** | (dugaan dari kode, belum terlihat di rekaman) | Wadah artwork menyusut saat paused sehingga judul dan slider ikut naik. Referensi memakai frame tetap | A4: slot artwork berukuran tetap | Dari kode |
>
> ## Referensi yang dipakai (semua dibaca langsung)
> - Repo [`f728743/AppleMusicStylePlayer`](https://github.com/f728743/AppleMusicStylePlayer) (SwiftUI, MIT; commit `ef83185`, 15 Sep 2025): `ExpandableNowPlaying.swift` (gestur, ambang buka/tutup, spring), `CompactNowPlaying.swift`, `RegularNowPlaying.swift`, `NowPlayingBackground.swift`, `PlayerControls.swift`, `ViewConst.swift`, `Palette.swift`, `AppFont.swift`. **Itu kode Swift, bukan Compose**: yang dipindahkan adalah aturan geometri dan gerak, bukan sintaksnya.
> - Spring SwiftUI → angka: `stiffness = (2π ÷ duration)²`, bounce 0 → damping ratio 1 ([WWDC23 "Explore SwiftUI animation"](https://developer.apple.com/videos/play/wwdc2023/10158/)). Untuk 0,3 s: (2π ÷ 0,3)² = **438,65**.
> - `CompositingStrategy.ModulateAlpha` menghindari buffer offscreen saat alpha < 1, hasil bisa beda jika ada konten bertumpuk ([docs Android](https://developer.android.com/reference/kotlin/androidx/compose/ui/graphics/CompositingStrategy)).
>
> **Asumsi (edit satu baris kalau salah):**
> - **A1:** Dua tahap + dua APK (1.0.9 build 10 lalu 1.1.0 build 11). Hapus checkpoint kalau mau satu APK.
> - **A2:** Kapsul tetap 48dp/radius 24dp (token dan tes mengunci). Referensi memakai 56dp/radius 14 dan hanya judul. Kalau mau persis, itu paket terpisah.
> - **A3:** Efek "jendela belakang mengecil" (referensi: skala 0,9 + radius 22 saat pemutar dibuka) **tidak dikerjakan**: berat di J7 dan perlu mengubah `Navigation.kt`. Ada di A8 sebagai opsi, default lewati.
> - **A4:** Semua angka gerak (alpha 0,35, kecerahan maks 0,50, radius saat ditarik, tunda 150 ms) bertanda **estimasi**; disetel setelah kamu tes di J7.
> - **A5:** Tahap B = isi FIX 6 lama, tidak berubah kecuali yang disebut. Asumsi FIX 6 lama (A1–A10) tetap berlaku, kecuali **A8 lama** (layar penuh hanya audit) yang kini diganti Tahap A.
> - **A6:** Tidak ada blur, tidak ada font baru, Roboto tetap.

---

## PROMPT

Kamu agent Antigravity untuk `D:\08_VIBECODE_PROJECT\djlibandro` (Kotlin 2.3.20, Jetpack Compose, Coil 2.7.0, `minSdk = 27`, target Samsung J7 Prime 1080×1920 px, 1dp = 3px). Keadaan awal: commit `78c2cd5` (F5-P13), `versionCode = 9`, `versionName = "1.0.8"`, 146 tes.

Tujuan: (1) **Tahap A**: menghilangkan kedip saat buka pemutar, membuat gestur tarik-turun dan animasi buka/tutup bergerak seperti Apple Music (aturan dari repo referensi di bawah), artwork satu buah yang berpindah. (2) **Tahap B**: tampilan daftar/header lebih mirip Apple Music gelap dan baris lagu lebih rapat. **Fungsi, data, dan alur tidak berubah.**

### 0. Aturan wajib

1. Baca `ACUAN.md`, `docs/design/tokens.md`, `docs/LOG-SESI.md` (Sesi 17–20), skill di `.agent/skills/` (`ui-ux-pro-max`, `no-ai-slop`, disesuaikan Compose), dan **kode saat ini**. Referensi gerak (sudah dibaca, ringkasannya di Bagian 3): `https://github.com/f728743/AppleMusicStylePlayer` → `AppleMusicStylePlayer/NowPlaying/*.swift`. Boleh dibuka ulang untuk memeriksa angka.
2. **Dilarang menebak.** Angka di dokumen ini final, kecuali bertanda "estimasi". Kalau bertabrakan dengan kode, berhenti dan tanya Malik dengan bahasa non-teknis.
3. **Boleh disentuh:**
   - Tahap A: `ui/components/ExpandablePlayer.kt`, `MiniPlayer.kt`, berkas baru `PlayerGeometry.kt` dan `MorphingArtwork.kt` (di `ui/components/`), `ui/theme/*` (hanya menambah), tes baru, `baseline-prof.txt` (hanya menambah entri berkas baru), dokumen, `app/build.gradle.kts` (versi).
   - Tahap B: `ui/components/{TrackRow,SegmentedControl,EmptyState,AppleMusicButton,PlayerIconButton}.kt`, `ui/inbox/{InboxScreen,InboxAccountsView}.kt`, `ui/queue/{QueueScreen,QueueTrackRow}.kt`, `ui/library/{LibraryScreen,LibraryTrackRow}.kt`, komponen baru di `ui/components/`.
4. **Dilarang disentuh:** ViewModel, DAO/Room, skema DB, scan, validasi link, `AudioPreviewPlayer`, `PlaybackService`, `Navigation.kt` (termasuk **pemanggilan** `ExpandablePlayer(...)` dengan parameter yang sama), `GradientField.kt`, `NowPlayingSheet.kt` (kode lama, tapi `OptimizationAssetsTest` mengunci entri baseline-nya: **jangan dihapus**), chip crate dan sisa BPM/key, tab bar.
5. **Fungsi dan konstanta yang dikunci tes, jangan diubah dan jangan dihapus:** `miniPlayerBottomMargin`, `dragToProgress` (dua overload), `shouldDismiss`, `miniAlpha`, `fullAlpha`, `listBottomPadding`, `PlayerAnimMillis = 300`, `MiniPlayerHeight = 48.dp`, `MiniPlayerGap = 6.dp`. Fungsi baru memakai **nama baru**. Tes lama tidak diedit, hanya ditambah.
6. Tidak ada library baru, font baru, fitur/tombol baru. Teks UI tetap Inggris. **Dilarang** `Modifier.blur`, `RenderEffect`, `RuntimeShader`, API di atas 27 tanpa cek `Build.VERSION`.
7. **Performa J7:** pembacaan `progress`/`dragY`/scroll hanya di fase layout atau draw (lambda `layout`, `offset`, `graphicsLayer`, `drawBehind`) atau lewat `derivedStateOf`. **Dilarang** membacanya langsung di badan composable (memicu recomposition tiap frame).
8. **Aturan kartu pemutar (belajar dari P12 dan kedip):**
   - Latar kartu **selalu opak**. Tidak ada `alpha < 1` pada kartu atau pada subtree besar.
   - Alpha hanya di elemen/kelompok daun dengan `compositingStrategy = CompositingStrategy.ModulateAlpha`.
   - Ukuran kartu **hanya** dari `playerFrame(...)`. Ukuran isi tidak boleh ikut menentukan ukuran gambar kartu. `.layout{}` harus modifier **paling dalam** pada kartu (di bawah `graphicsLayer`/`drawBehind`). Pelajaran P13: urutan salah membuat isi layar penuh menggambar latar sebesar layar.
   - Komposisi kapsul dan isi layar penuh **tidak pernah dilepas/dipasang** di tengah animasi. Visibilitas hanya lewat alpha dan `enabled`.
9. **Dilarang menulis "sudah mirip Apple Music", "mulus", "kedip hilang", atau "terverifikasi di HP" tanpa bukti.** Bukti agent: build, tes, kode, angka. HP tidak tersambung → **"tidak terukur"**. "Terverifikasi di HP" hanya setelah Malik mengirim rekaman/screenshot J7.
10. Satu commit per paket (`F6-A2: ...`, `F6-B3: ...`). **Dilarang `git add -A` / `git add .`**. Stage per berkas. **Jangan push.** Kalau satu paket Tahap A membuat tes merah dan tidak bisa diperbaiki dalam paket itu, `git revert` commit paket itu dan laporkan.
11. Laporan: checklist, tanpa pembuka, potongan kode/keluaran nyata per klaim. Temuan: `[area] → [repro] → [akar] → [perbaikan] → [bukti]`.

### 1. Fitur yang dilindungi (sama sebelum dan sesudah)

| Area | Harus tetap berfungsi |
|---|---|
| Inbox | daftar akun + `All`, masuk akun, tombol Sources, Scan (status `Scanning…`, tidak bisa ditekan saat scan), `All`/`Has link`, Date + bottom sheet + penanda filter aktif, dropdown link, back-to-top, pull-to-refresh, Back kembali ke daftar akun |
| Queue | daftar, `Done` → Library, `Not done` → Inbox, dropdown link, Top, Undo |
| Library | search, sort, chip crate, daftar, Top, Undo hapus |
| Pemutar | kapsul (margin 12dp, 62dp di atas dasar), buka/tutup, tarik tutup, tombol Back menutup, grip menutup, play/pause/next/previous, seek, volume sistem, marquee judul/artis, preview 30 detik, pesan galat di kapsul dan layar penuh, `GradientField` hanya beranimasi saat terbuka penuh dan memutar |
| Umum | indikator audio di artwork baris, status link, snackbar tidak tertutup kapsul |

### 2. Token baru

Tambahkan ke `ui/theme/Dimens.kt` (jangan ubah token lama):

| Konstanta | Nilai | Dipakai di |
|---|---|---|
| `NavBarHeight` | 44.dp | bar atas (Tahap B) |
| `LargeTitleRowHeight` | 52.dp | judul besar (B) |
| `RowArtworkSize` | 48.dp | artwork baris (B) |
| `RowArtworkRadius` | 6.dp | artwork baris (B) |
| `RowVerticalPadding` | 7.dp | baris lagu, tinggi 48 + 14 = **62dp** (B) |
| `RowHorizontalPadding` | 16.dp | baris lagu (B) |
| `RowArtworkGap` | 12.dp | artwork ke teks (B) |
| `HairlineThickness` | 0.5.dp | garis pemisah (B) |
| `SegmentedHeight` / `SegmentedRadius` | 32.dp / 9.dp | segmented (B) |
| `TextButtonMinHeight` | 44.dp | tombol teks (B) |
| `MiniArtworkSize` | 36.dp | artwork kapsul + artwork terbang (A4) |
| `MiniArtworkRadius` | **7.dp** | referensi `CompactNowPlaying.swift` memakai 7 (FIX 6 lama: 6) |
| `PlayerSpringStiffness` | 438.65f | `(2π ÷ 0,3)²` |
| `PlayerSpringDampingRatio` | 1f | bounce 0 |
| `PlayerDragCornerDp` | 24.dp | radius kartu saat ditarik (estimasi) |

Tipografi (`ui/theme/Type.kt`, tambah gaya, jangan ubah yang lama): `LargeTitle` 34sp Bold −0,4sp lineHeight 41sp; `NavTitle` 17sp SemiBold −0,2sp; `SectionTitle` 20sp Bold −0,2sp; `RowTitle` 16sp Normal; `RowSubtitle` 14sp Normal; `NavButton` 17sp Normal `MusicRed`. Family tetap `FontFamily.SansSerif`. Tidak ada warna baru kecuali di Bagian 3 A5.

### 3. Tahap A — pemutar (kerjakan berurutan)

**Aturan gerak dari referensi `ExpandableNowPlaying.swift` (jadi sumber kebenaran Tahap A):**

| Aturan referensi | Arti untuk app ini |
|---|---|
| Satu keadaan `expanded`; buka/tutup/snap-back semuanya `withAnimation(.smooth(duration: 0.3, extraBounce: 0))` | Satu `PlayerSpring = spring(dampingRatio = 1f, stiffness = 438.65f)` untuk **semua** transisi. Tidak ada `tween`, tidak ada `stiffness = 400` |
| Saat ditarik: `offsetY = max(translation, 0)`, kartu **tidak mengecil** | `translationY = dragY` (px, ≥ 0), `progress` tetap 1 |
| Lepas: `(translation + velocity/5) > tinggi × 0,3` → tutup, selain itu snap-back | `shouldDismiss(dragY, vY, hPx)` (sudah ada, sama) |
| Tutup: `expanded = false` dan `offsetY = 0` **dalam satu animasi** | `progress → 0` dan `dragY → 0` bersamaan, spring yang sama |
| Latar `thickMaterial` + gradien + kerudung `(white 0,4 / alpha 0,5)`, radius 14 saat kompak | Tanpa blur (aturan 6): latar opak + gradien + kerudung yang sudah ada |
| Artwork `matchedGeometryEffect` kompak (40pt, radius 7) → penuh (lebar−50, radius 10) | A4 |
| Isi layar penuh `.opacity(expanded ? 1 : 0)`, kontrol `.transition(.move(edge: .bottom))` | Isi layar penuh diam di koordinat layar, hanya alpha + kontrol naik 40dp |
| Kompak: `.opacity(expanded ? 0 : 1)` | Isi kapsul memudar cepat |

**A1 — Baseline dan geometri murni (belum ada perubahan tampilan).**
- `./gradlew testDebugUnitTest`: catat jumlah tes (harus 146). `git status`, `versionCode/versionName`. Tambah token Bagian 2 + tes nilainya di `DesignTokensTest.kt` (hanya ditambah).
- Berkas baru `ui/components/PlayerGeometry.kt`, **murni (Float/px, tanpa Compose)** supaya bisa dites JVM:
  ```kotlin
  data class PlayerFrame(val left: Float, val top: Float, val width: Float, val height: Float, val cornerRadius: Float)

  fun playerFrame(
      progress: Float, parentW: Float, parentH: Float,
      miniHeight: Float, miniSideMargin: Float, miniCorner: Float,
      bottomMargin: Float            // = miniPlayerBottomMargin(bottomBarHeight, p).toPx() untuk p yang sama
  ): PlayerFrame {
      val p = progress.coerceIn(0f, 1f)
      val h = lerpF(miniHeight, parentH, p)
      val w = lerpF(parentW - 2 * miniSideMargin, parentW, p)
      return PlayerFrame((parentW - w) / 2f, parentH - bottomMargin - h, w, h, lerpF(miniCorner, 0f, p))
  }
  fun lerpF(a: Float, b: Float, t: Float) = a + (b - a) * t
  fun playerFullContentAlpha(p: Float): Float = smooth((p - 0.35f) / 0.65f)   // estimasi
  fun playerMiniContentAlpha(p: Float): Float = 1f - smooth(p / 0.25f)        // estimasi
  fun playerCardCorner(frameCorner: Float, dragY: Float, dragCornerPx: Float, rampPx: Float): Float =
      maxOf(frameCorner, dragCornerPx * (dragY / rampPx).coerceIn(0f, 1f))   // rampPx = 48.dp (estimasi)
  private fun smooth(x: Float): Float { val t = x.coerceIn(0f, 1f); return t * t * (3f - 2f * t) }
  ```
  Plus `playerArtworkRect(progress, miniRect, fullRect)` (interpolasi x, y, lebar, tinggi) dan `fullArtworkRect(screenW, statusTopPx, density, isSmallScreen)`: `x = 25dp`, `y = statusTop + (10 + 5 + 6)dp + (if (isSmallScreen) 10dp else 24dp)`, sisi = `screenW − 50dp`. Angka 10/5/6/24 **diambil dari konstanta yang dipakai `RegularNowPlayingContent` (baris ±433–470)**: jadikan konstanta bersama dan pakai di kedua tempat, jangan menyalin angka.
- Tes baru `PlayerGeometryTest` (J7: W = 1080, H = 1920, density 3, `bottomBarHeight = 86.dp`):

  | p | left | top | width | height | corner |
  |---|---|---|---|---|---|
  | 0 | 36 | **1590** | 1008 | 144 | 72 |
  | 0,5 | 18 | 795 | 1044 | 1032 | 36 |
  | 1 | 0 | 0 | 1080 | 1920 | 0 |

  (`bottomMargin` = 186 px di p=0, 93 px di 0,5, 0 di 1.) Angka `top = 1590` sama dengan posisi kapsul di screenshot build 9. Tes juga: `playerFullContentAlpha(0.35) = 0`, `(1) = 1`; `playerMiniContentAlpha(0.25) = 0`, `(0) = 1`; `PlayerSpringStiffness` sama dengan `(2π/0.3)²` (±0,01).
- Commit `F6-A1`.

**A2 — Kartu baru: satu spring, kartu opak, tanpa kedip.** Ganti isi `BoxWithConstraints` di `ExpandablePlayer.kt` (kerangka di bawah). **Urutan modifier dan aturan di bawahnya yang wajib; sisanya disesuaikan agar terkompilasi.**
```kotlin
val progress = remember { Animatable(0f) }          // 0 = kapsul, 1 = penuh. SATU-SATUNYA sumber visual.
val dragY = remember { mutableFloatStateOf(0f) }    // px >= 0; hanya terpakai saat terbuka penuh
var isOpen by remember { mutableStateOf(false) }    // target; berubah di AWAL buka/tutup, bukan di akhir

BoxWithConstraints(modifier.fillMaxSize()) {        // contentAlignment = TopStart (bukan BottomCenter)
    val wPx = constraints.maxWidth.toFloat(); val hPx = constraints.maxHeight.toFloat()
    fun frame(): PlayerFrame {                      // dipanggil HANYA dari lambda layout/draw
        val p = progress.value
        return playerFrame(p, wPx, hPx, MiniPlayerHeight.toPx(), 12.dp.toPx(), 24.dp.toPx(),
                           miniPlayerBottomMargin(bottomBarHeight, p).toPx())
    }
    Box(
        Modifier
            .offset { frame().let { IntOffset(it.left.roundToInt(), it.top.roundToInt()) } }
            .graphicsLayer {                                      // translasi gestur + radius + klip
                translationY = dragY.floatValue
                shape = RoundedCornerShape(playerCardCorner(frame().cornerRadius, dragY.floatValue, dragCornerPx, rampPx))
                clip = true
            }
            .drawBehind { drawRect(lerp(SurfaceRaised, SurfaceDark, progress.value)) }   // OPAK
            // (A3: pointerInput untuk tarik ditaruh di sini)
            .layout { m, _ ->                                     // PALING DALAM: ukuran kartu = frame, bukan isi
                val f = frame(); val w = f.width.roundToInt(); val h = f.height.roundToInt()
                val pl = m.measure(Constraints.fixed(w, h)); layout(w, h) { pl.place(0, 0) }
            }
    ) {
        // (1) GradientField: fillMaxSize, graphicsLayer { alpha = fullAlpha-like; ModulateAlpha }
        // (2) Lapisan layar penuh: tetap di KOORDINAT LAYAR
        Box(
            Modifier
                .layout { m, c ->
                    val f = frame()
                    val pl = m.measure(Constraints.fixed(wPx.roundToInt(), hPx.roundToInt()))
                    layout(c.maxWidth, c.maxHeight) { pl.place(-f.left.roundToInt(), -f.top.roundToInt()) }
                }
                .graphicsLayer { alpha = playerFullContentAlpha(progress.value); compositingStrategy = CompositingStrategy.ModulateAlpha }
        ) { RegularNowPlayingContent(/* parameter sekarang, sama */) }
        // (3) Lapisan kapsul: lebar (parentWidth − 24.dp) × 48dp, di (0,0) kartu
        Box(
            Modifier.width(parentWidth - 24.dp).height(MiniPlayerHeight)
                .graphicsLayer { alpha = playerMiniContentAlpha(progress.value); compositingStrategy = CompositingStrategy.ModulateAlpha }
        ) { MiniPlayer(/* onExpandClick aktif hanya saat !isOpen */) }
    }
}
```
Wajib:
- **Jangan pakai `requiredSize`/`size` untuk lapisan layar penuh**: anak yang lebih besar dari induk akan **ditengahkan**, bukan diletakkan di (0,0). Pakai pola `layout { ... place(-left, -top) }` di atas.
- Hapus `showCapsule` dan `if (showCapsule)`. Kapsul dan isi layar penuh selalu terkomposisi. Hit-test: kapsul `enabled = !isOpen`; isi layar penuh `enabled = isOpen` (parameter `isOpen` yang sudah ada di `RegularNowPlayingContent`).
- `isOpen` diubah di **awal** buka (`isOpen = true` lalu `progress.animateTo(1f, playerSpring())`) dan di **awal** tutup (`isOpen = false` lalu `animateTo(0f, ...)`). Tidak ada lagi `isOpen = false` setelah animasi selesai.
- Ganti **semua** `tween(PlayerAnimMillis, FastOutSlowInEasing)` dan `spring(stiffness = 400f)` di berkas ini dengan `PlayerSpring` (`spring<Float>(Spring.DampingRatioNoBouncy/ratio 1f, PlayerSpringStiffness)`). `BackHandler(enabled = isOpen)` dan `onCollapse` memakai spring yang sama.
- `GradientField(isExpanded = …)`: `settled` = `progress ≥ 0,999` dan `dragY == 0` **dan 150 ms sudah lewat** (`LaunchedEffect` + `snapshotFlow` + `delay(150)`, estimasi), dibungkus `derivedStateOf`. Tujuannya loop gradien tidak pernah mulai di frame terakhir animasi.
- `frozenPlayerState` dan `enabled = isOpen` dari P12 dipertahankan. Interupsi: ketuk saat animasi berjalan harus melanjutkan dari posisi dan kecepatan sekarang (`Animatable.animateTo` sudah begitu; jangan `snapTo`).
- Posisi kapsul, margin 12dp, 62dp di atas dasar: **identik** dengan build 9 (tes `top = 1590` di A1).
- Laporkan (kutipan kode) bukti tiga hal: tidak ada `graphicsLayer { alpha }` tanpa `ModulateAlpha`; `.layout` paling dalam; tidak ada `showCapsule`.
- Commit `F6-A2`.

**A3 — Gestur tarik ala Apple Music.** Ganti blok `pointerInput` lama (yang memetakan jarak ke `progress`). Aktif hanya bila `isOpen && progress.value >= 0.99f`:
- `onDragStart`: hentikan animasi yang berjalan, reset `VelocityTracker`.
- `onVerticalDrag`: `dragY.floatValue = (dragY.floatValue + dragAmount).coerceAtLeast(0f)`; tambah posisi ke tracker. **`progress` tidak berubah.** Tidak ada `launch` per event.
- `onDragEnd`: `val dismiss = shouldDismiss(dragY.floatValue, vY, hPx)`. Jalankan di `coroutineScope.launch`:
  - tutup: `isOpen = false`; **bersamaan** (`launch`) `animate(dragY.floatValue, 0f, initialVelocity = vY, playerSpring()) { v, _ -> dragY.floatValue = v }` dan `progress.animateTo(0f, playerSpring(), initialVelocity = -vY / hPx)`.
  - snap-back: hanya animasi `dragY → 0` dengan spring yang sama.
- `onDragCancel`: snap-back. `dragToProgress` tidak dipakai lagi tapi **tetap ada** (dikunci tes).
- Kartu yang ditarik: radius naik sampai `PlayerDragCornerDp` dalam 48dp tarikan pertama (`playerCardCorner`, estimasi). Isi layar penuh ikut bergeser karena berada di dalam kartu.
- Commit `F6-A3`.

**A4 — Satu artwork yang terbang.** Berkas baru `MorphingArtwork.kt`:
- `MorphingArtwork(url, placeholderKey, rect: () -> Rect, radius: () -> Float, shadow: () -> Float)`: satu `AsyncImage` (Coil 2.7, `ContentScale.Crop`) dengan latar `ArtworkBackground` dan border 0,5dp 20% putih. `rect`/`radius`/`shadow` dibaca **hanya** di lambda `layout`/`graphicsLayer`/`drawWithContent` (tanpa parameter `size`/`cornerRadius` yang berubah per frame, itu memicu recomposition per frame). Border digambar dengan `drawRoundRect(style = Stroke)` memakai radius dari lambda. `model` di-`remember(url, placeholderKey)` supaya tidak membuat request baru per frame. Pakai URL besar dengan `placeholderMemoryCacheKey` = URL thumbnail (seperti layar penuh sekarang).
- Rect mini (koordinat layar): `x = 12.dp + 16.dp`, `ukuran = MiniArtworkSize`, `y = topKapsul + (48.dp − MiniArtworkSize)/2`. Rect penuh: `fullArtworkRect(...)` dikurangi `artworkInset` di semua sisi saat dijeda. `rect(p) = playerArtworkRect(p, mini, full)`. Radius `lerp(MiniArtworkRadius, RadiusArtworkFull (10.dp), p)`. Bayangan: tinggi `lerp(0, shadowElevation, p)` (nilai bayangan jeda/memutar dari baris 422–431 sekarang).
- Letakkan di dalam kartu (terklip), antara lapisan (2) dan (3), dalam koordinat layar dengan pola `place(-left, -top)` yang sama dengan lapisan (2). Pindahkan `artworkInset` dan `shadowElevation` (baris 422–431) ke `ExpandablePlayer`, target `if (!isPlaying) …` saja (**tanpa** `|| !isOpen`; bug animasi-saat-buka dari P12), dibaca di lambda.
- Di `RegularNowPlayingContent`: ganti Box artwork (baris ±456–482) dengan `Spacer(Modifier.size(width = W − 50.dp, height = (W − 50.dp) + 2 × vertPad))` berukuran **tetap** (tidak menyusut saat dijeda; sama dengan referensi `RegularNowPlaying.swift`: frame tetap, artwork menyusut di dalamnya). Sisa kolom tidak berubah.
- Di `MiniPlayer.kt`: ganti `ArtworkView(30.dp)` dengan `Spacer(MiniArtworkSize)`; tinggi kapsul tetap 48dp, padding tetap.
- `ArtworkView.kt` tidak diubah (dipakai baris daftar dan tempat lain).
- Commit `F6-A4`.

**A5 — Latar tidak pucat.** Fungsi murni `playerBackgroundTone(c: Color): Color` di `PlayerGeometry.kt`: konversi ke HSL, `l = min(l, PlayerBackgroundMaxLightness)` dengan `0.50f` (estimasi), hue dan saturasi tetap. Terapkan di titik `dominantColors = extracted` (`ExpandablePlayer.kt` baris ±140–147): `extracted.map(::playerBackgroundTone)`. `GradientField` dan kerudung `PlayerVeil` tidak diubah. Tes: putih → lightness ≤ 0,50; warna gelap tidak berubah; hue tetap (±1°). Alasan (dari frame): cover putih membuat latar abu-biru terang sehingga judul putih kontras rendah; di Apple Music latar cover putih tampil abu sedang. Commit `F6-A5`.

**A6 — Pre-komposisi tertunda.** Isi layar penuh tetap dikomposisi sebelum dibuka (tujuan P12), tapi **tidak di frame yang sama dengan ketukan play pertama**: `var fullReady by remember { mutableStateOf(false) }`, `LaunchedEffect(track.id) { delay(600); withFrameNanos { }; fullReady = true }`, dan isi layar penuh dikomposisi `if (fullReady || isOpen)`. Jika kapsul diketuk sebelum `fullReady`: set `fullReady = true`, `withFrameNanos { }`, baru `animateTo(1f)`. Tambah entri baseline-prof untuk `PlayerGeometryKt` dan `MorphingArtworkKt`; `OptimizationAssetsTest` harus lulus. Commit `F6-A6`.

**A7 — Rilis sementara 1.0.9.** `versionCode = 10`, `versionName = "1.0.9"`. Jalankan `testDebugUnitTest` (≥ 146 + tes baru, 0 gagal), `assembleRelease`, tempel keluaran nyata `Get-ChildItem app\build\outputs\apk\release`, `apksigner verify --verbose --min-sdk-version 27`, `aapt2 dump badging | findstr "versionName versionCode"` (harus `10` dan `1.0.9`). Perbarui hanya bagian yang berubah di `ACUAN.md`, tambah Sesi baru di `docs/LOG-SESI.md`. Tulis: "belum terverifikasi di HP". Jika `adb devices` menemukan HP: `adb shell dumpsys gfxinfo com.djlibandro reset`, buka-tutup 10× (ketuk) dan 10× (tarik), lalu `dumpsys gfxinfo com.djlibandro`; catat Janky frames, 90th/95th percentile, frame > 100 ms. Tidak ada HP → **"tidak terukur"**. Commit `F6-A7`.

**⛔ CHECKPOINT A — BERHENTI di sini.** Tulis laporan Tahap A (format Bagian 6), lalu **tunggu Malik** mengirim rekaman layar J7 dan kata "lanjut". Jangan mengerjakan Tahap B sebelum itu. Jika Malik melaporkan Tahap A lebih buruk dari build 9, perbaiki atau `git revert` commit A2–A6 sesuai arahannya.

**A8 — (OPSIONAL, jangan dikerjakan tanpa persetujuan Malik)** efek jendela belakang mengecil saat pemutar terbuka (referensi: skala `1 − progress × 0,1`, geser 10pt, radius 22). Perlu mengubah `Navigation.kt` dan berisiko di J7. Cukup tulis usulan beserta risikonya di laporan.

### 4. Tahap B — restyle Apple Music gelap (isi FIX 6 lama, versi akhir 1.1.0 build 11)

Mulai hanya setelah Malik berkata "lanjut". Tabel "Sekarang" di bawah = FIX 5; pil Date 40dp (P12) dan kapsul (P13) tidak berubah oleh Tahap B kecuali yang disebut.

**B1 — Komponen bersama** (`ui/components/`):
- `NavBar`: tinggi `NavBarHeight`, padding horizontal 16dp, slot kiri (back), tengah (judul kecil, `maxLines = 1`, elipsis, alpha 0..1), kanan (aksi). Garis hairline bawah beralpha 0..1 mengikuti judul kecil. Alpha dan garis lewat **lambda** (`graphicsLayer`/`drawBehind`).
- `LargeTitle(title)`: tinggi `LargeTitleRowHeight`, gaya `LargeTitle`, padding start 16dp, bawah 6dp.
- `largeTitleCollapse(offsetPx, titleHeightPx)`: **fungsi murni** 0f..1f (0 di atas, 1 saat judul besar keluar layar; mulai naik setelah scroll 20dp). Dites.
- `AppTextButton(text/ikon, enabled, onClick)`: tanpa latar, teks `NavButton` merah; nonaktif `TextTertiary`; area sentuh min `TextButtonMinHeight` × 48dp; slot spinner 14dp (untuk `Scanning…`).
- `LinkStatusInline(state, count, onClick)`: titik 6dp + teks 12sp warna status + chevron 12dp bila bisa dibuka. **Warna status tidak berubah** (alive `#30D158`, dead `#636366`, unverified `#8E8E93`, checking `#0A84FF`, tanpa link abu). Area sentuh min 32dp tanpa menambah tinggi baris. Perilaku dropdown sama persis dengan pil lama.
- Commit `F6-B1`.

**B2 — Baris lagu** (`TrackRow`, `QueueTrackRow`, `LibraryTrackRow`):
- Padding `RowHorizontalPadding`/`RowVerticalPadding`; artwork `RowArtworkSize` radius `RowArtworkRadius` (border tipis dipertahankan).
- Judul `RowTitle` putih satu baris; baris kedua satu `Row`: `Text(artis, weight(1f, fill = false), maxLines = 1, ellipsis)` + `" · "` + `LinkStatusInline`. Pil lama dihapus. Tinggi baris **62dp** (tanpa dropdown).
- Tombol play: tanpa lingkaran abu, ikon polos 22dp (`TextSecondary`); saat diputar ikon pause 22dp `MusicRed`. Area sentuh tetap 48dp.
- Hairline `HairlineThickness` mulai di kolom teks: `16 + 48 + 12` = **76dp**.
- Indikator audio di artwork, panel dropdown link, `Undo` tidak berubah.
- `QueueTrackRow`: tombol `Done`/`Not done` tetap 40dp × 108dp; keduanya latar `SurfaceRaised`; `Done` teks+ikon `MusicRed`, `Not done` `TextSecondary`. Setelah ditekan alpha seperti sekarang.
- Commit `F6-B2`.

**B3 — Header layar.**
- **Inbox daftar akun:** `NavBar` kosong (kanan: ikon Sources 24dp merah + `AppTextButton "Scan"`), lalu `LargeTitle("Inbox")` sebagai **item pertama** daftar. Judul seksi `Accounts & Playlists` (huruf biasa, `SectionTitle`, padding start 16, atas 20, bawah 8).
- **Inbox dalam akun:** `NavBar`: kiri chevron 24dp + `Inbox` (`NavButton`, menjalankan Back seperti sekarang); tengah nama akun (`NavTitle`, alpha 1); kanan `AppTextButton` Scan (`Scanning…` + spinner merah 14dp saat scan, nonaktif). **Tanpa judul besar.** Baris filter: `SegmentedControl` (weight 1f) + `AppTextButton` Date (ikon kalender 16dp + `Date`; saat filter aktif teks SemiBold + titik merah 6dp). Date hanya muncul bila sumber bukan playlist.
- **Queue:** `NavBar` kosong + `LargeTitle("Queue")` item pertama (juga di keadaan kosong).
- **Library:** `NavBar` kanan: ikon search 24dp + ikon sort 24dp (merah, menu sort yang sama); `LargeTitle("Library")` item pertama. `CrateChipRow` **tidak diubah**.
- Judul kecil `NavBar` muncul sesuai `largeTitleCollapse`. Pull-to-refresh Inbox tetap membungkus daftar. `Scaffold`/inset FIX 5 tidak berubah.
- Commit `F6-B3`.

**B4 — Segmented.** `SegmentedControl`: tinggi `SegmentedHeight`, track `#1C1C1E` radius `SegmentedRadius`, thumb `#636366` radius 7dp jarak 2dp, teks 13sp: terpilih putih SemiBold, tidak terpilih `TextSecondary` Medium. Animasi geser 200ms hanya jika sekarang sudah ada. Commit `F6-B4`.

**B5 — Empty state dan hairline.** `EmptyState`: ikon 56dp `TextTertiary`, judul 20sp Bold, isi 15sp `TextSecondary`, rata tengah, naik ±40dp (ubah hanya bila sudah berbeda). `HairlineThickness` di semua `HorizontalDivider` baris (bukan di panel dropdown). Commit `F6-B5`.

**B6 — Kapsul dan layar penuh (gaya saja).** Struktur dan gerak sudah dikerjakan di Tahap A; di sini hanya ukuran teks/ikon:
- `MiniPlayer`: ikon play/pause dan next 24dp **polos** (tanpa lingkaran), judul 15sp, artis 13sp. Tinggi 48dp, margin, gestur tidak berubah.
- Layar penuh (cocokkan dengan `PlayerControls.swift`/`RegularNowPlaying.swift`): grip 40×5dp; artwork radius 10dp; judul 20sp SemiBold (sudah); artis **17sp** Normal putih 60% (sekarang 16sp); tombol transport tanpa lingkaran (prev/next 36dp, play/pause 56dp, putih); waktu 12sp `TextSecondary`. Tata letak vertikal (spasi `tinggi × 0,04`, blok info `tinggi ÷ 2,5`, jarak tombol `lebar × 0,14`, padding `32dp`) hanya dicek: ubah bila selisih > 2dp dari angka itu dan catat di laporan.
- Commit `F6-B6`.

**B7 — Rilis 1.1.0.** `versionCode = 11`, `versionName = "1.1.0"`. Tes tambahan (tidak mengubah yang lama): token baru, `largeTitleCollapse` (0 di atas, 1 saat keluar, tepi), posisi mulai hairline = 76dp, tinggi baris = 62dp. `testDebugUnitTest`, `assembleRelease`, `apksigner verify --min-sdk-version 27`, `aapt2 dump badging | findstr "versionName versionCode"` (harus `11` dan `1.1.0`), tempel keluaran nyata. Perbarui hanya bagian yang berubah di `ACUAN.md`, tambah Sesi di `docs/LOG-SESI.md`, perbarui `docs/design/tokens.md`. Catat "belum terverifikasi di HP". Commit `F6-B7`.

### 5. Angka target untuk dicocokkan dengan screenshot/rekaman J7 (1dp = 3px, toleransi ±6px)

Pemutar (Tahap A):

| Elemen | Seharusnya |
|---|---|
| Kapsul tertutup | kiri 36 px, atas **1590 px**, lebar 1008, tinggi 144, radius 72, tab bar terlihat penuh di bawahnya |
| Terbuka penuh | 0,0 sampai 1080×1920 |
| Lama buka/tutup | ±0,3 s (±18–20 frame di 60 fps); mendekati akhir tidak ada lompatan |
| Saat ditarik | kartu penuh bergeser **sama dengan jarak jari**, tidak mengecil, tidak memudar, tidak ada kotak abu di belakang |
| Lepas | ambang `jarak + kecepatan/5 > 0,3 × 1920 = 576 px` |
| Artwork | satu gambar yang terus terlihat dari kapsul ke posisi besar (±75, ±165, 930×930 px di J7; estimasi, bergantung tinggi status bar) |
| Kedip | **tidak ada** frame di mana pemutar tembus dan daftar terlihat |

Inbox dalam akun (Tahap B):

| Elemen | Sekarang | Target |
|---|---|---|
| Tinggi bar atas | 144 | 132 (44dp) |
| Tinggi segmented | 108 | 96 |
| Awal daftar (y) | 360 | ~348 |
| Tinggi satu baris lagu | 245 | **186** |
| Baris muat (kapsul tampil) | ±5,0 | **~6,7** |
| Garis pemisah mulai (x) | 180 | 228 |
| Artwork baris (radius) | 30 | 18 |

Queue: baris judul besar di y 204–360 px; baris lagu tanpa tombol ~186 px; `Done` abu `#2C2C2E` + teks merah. Library: tombol Date Added (pil 120 px) **dihapus**, diganti ikon sort 24dp di bar; chip All / New Crate tidak berubah.

### 6. Format laporan dan uji manual

Laporan: checklist, tanpa pembuka, urut keparahan: `[area] → [repro] → [akar] → [perbaikan] → [bukti]`. Untuk Tahap A sertakan kutipan kode: urutan modifier kartu, `PlayerSpring`, blok gestur, `MorphingArtwork`. Tulis jujur penyebab kedip: **"dihilangkan secara struktural, penyebab pasti tidak terukur"** sampai ada rekaman baru.

Uji manual Malik di J7 (Tahap A, **rekam layar seperti sebelumnya**, kirim videonya):
1. Ketuk kapsul 3×: tidak ada kedip; artwork kecil terbang jadi besar.
2. Tarik pelan 100 px lalu lepas: kembali ke atas (snap-back), tanpa mengecil.
3. Tarik jauh lalu lepas: menutup, kartu mengecil jadi kapsul tanpa kotak abu.
4. Sentak cepat ke bawah (flick): menutup.
5. Tombol Back dan ketuk grip menutup dengan gerak yang sama.
6. Jeda/putar di layar penuh: artwork mengecil/membesar, **judul dan slider tidak naik-turun**.
7. Buka saat lagu dijeda dari kapsul: tidak ada artwork yang membesar sendiri setelah halaman terbuka.
8. Lagu dengan cover putih: latar abu sedang, judul terbaca.

### 7. Definition of Done

- [ ] A1: tes baseline (146) dan versi tercatat; `PlayerGeometryTest` lulus dengan tabel p = 0 / 0,5 / 1.
- [ ] A2–A6 selesai, satu commit per paket; tidak ada perubahan di `Navigation.kt`, `GradientField.kt`, ViewModel, DB; fungsi/konstanta terkunci (Bagian 0 no. 5) utuh dan tesnya tidak diedit.
- [ ] Tidak ada `tween(PlayerAnimMillis…)`, `stiffness = 400f`, `showCapsule`, `graphicsLayer { alpha }` tanpa `ModulateAlpha`, `requiredSize` pada lapisan layar penuh (kutip hasil `Select-String`).
- [ ] APK 1.0.9 build 10: `aapt2` cocok, `apksigner` Verifies, tes ≥ 146 + baru; laporan berhenti di Checkpoint A.
- [ ] Setelah "lanjut": B1–B7 selesai, angka dp cocok Bagian 2/5, chip crate dan tab bar tidak berubah, APK 1.1.0 build 11 cocok.
- [ ] Tidak ada `blur`, `RenderEffect`, AGSL, font baru; jalan di API 27.
- [ ] Tidak ada `git add -A`, tidak ada push.
- [ ] Setiap klaim visual disertai kode atau **"tidak terukur"**. "Terverifikasi di HP" hanya setelah rekaman Malik.
