# Riset & Roadmap Peningkatan Animasi UI — `djlibandro` & `DJ Crate`

> **Tujuan Dokumen:** Kumpulan referensi pola animasi UI & *micro-interaction* dari aplikasi mobile/desktop populer yang relevan langsung dengan fitur-fitur **djlibandro** (Android, Jetpack Compose) dan **DJ Crate** (Windows, WebView2), lengkap dengan pemetaan ke file kode saat ini, spesifikasi teknis untuk Poco X8 Pro 120Hz, dan prioritas implementasi.

---

## 1. Konteks Teknis & Batasan Perangkat Target

Sebelum mengadopsi animasi dari aplikasi populer, seluruh usulan di dokumen ini dikunci agar patuh pada aturan performa dan desain proyek (`ACUAN.md` & `PRD.md`):

- **Perangkat Target:** Poco X8 Pro (`2511FPC34G` / `klee`, serial `9XOJCIHAQGNBT8VW`), Android 16 (API 36), `390x848 dp`, 120Hz, RAM 12 GB. (Samsung Galaxy J7 Prime sudah pensiun.)
- **Stack UI:** Jetpack Compose (BOM `2026.03.01`), Navigation 3 (`1.0.1`), Paging 3 (`3.5.1`), Coil (`2.7.0`), Media3 (`1.5.1`).
- **Target Performa Poco 120Hz:** Janky **< 1%**, missed vsync **0**, frame time **p95 <= 11 ms** (baseline v1.6.3: 0,06% janky, p95 11 ms). Setiap animasi baru di daftar (`LazyColumn`) wajib diukur ulang di Poco X8 Pro dengan release build + R8 + Baseline Profile.
- **Aturan Wajib (Anti-Slop & 120Hz Guardrails):**
  1. **Dilarang** `animateContentSize()` di dalam `LazyColumn` (penyebab loncatan scroll). Pelonggaran efek visual lain (mis. blur/RenderEffect dengan fallback aman untuk `minSdk = 27`) hanya dilakukan atas persetujuan Malik dan wajib lolos target `gfxinfo`.
  2. **Hanya animasikan di fase Draw/Layer/Layout** (`Modifier.graphicsLayer { }`, `drawBehind { }`, `layout { }`) dan hindari membaca state animasi langsung di badan composable (gunakan `State.value` di dalam lambda draw/layer atau `derivedStateOf`) agar tidak memicu rekomposisi per-frame.
  3. **Patuhi Aksesibilitas & Preferensi:** Setiap durasi animasi wajib dibungkus `motionDurationMs(..., LocalReducedMotion.current)` (`MotionPrefs.kt`) atau `snap()`, dan umpan balik getar wajib memeriksa `LocalHapticsEnabled.current` (`ListInsets.kt`).

---

## 2. Kondisi Animasi Saat Ini vs Celah (*Gap*) di Kode

### Yang Sudah Baik (Pertahankan)
- **`ExpandablePlayer.kt` & `PlayerGeometry.kt`:** Transisi satu kontainer kapsul → layar penuh memakai `Animatable(0f)` dengan spring terukur (`PlayerSpringStiffness = 438.65f`, `PlayerSpringDampingRatio = 1f`), `layout { }`, `drawBehind { }`, `graphicsLayer { alpha }`, artwork mengecil saat jeda (`48.dp` inset, shadow `10.dp -> 3.dp`), dan `GradientField.kt` CPU 32×56 double-buffered.
- **`ElasticSliders.kt`:** Scrubber membesar (`7.dp -> 17.dp`) saat disentuh ala Apple Music/Sim-Radio.
- **`SwipeSelectRow.kt`:** Gestur geser kiri `56.dp` di Inbox memakai `graphicsLayer { translationX }`, ikon centang scale `0.8 -> 1.0`, spring *NoBouncy*, dan haptik `TextHandleMove` yang menghormati `LocalHapticsEnabled`.
- **`AudioActivityIndicator.kt`:** Equalizer 5-batang di atas artwork yang berhenti otomatis saat tidak `RESUMED` atau saat `reducedMotion` aktif.
- **`TrackRow.kt` & `SegmentedControl.kt`:** Transisi warna background baris (`120 ms`) dan segmented control (`140 ms`).

### Celah Utama yang Terlihat Patah / Putus (*Hard Cut* / *Zero Feedback*)
| Area | Lokasi File Saat Ini | Masalah Visual Saat Ini |
|---|---|---|
| **Tombol MiniPlayer & Full Player** | `ui/components/MiniPlayer.kt:153-189`, `ui/components/ExpandablePlayer.kt:884-990` | Memakai `clickable(indication = null)` polos tanpa feedback tekan sama sekali. Padahal `PlayerIconButton.kt` sudah dibuat (scale `0.85f` + lingkaran pudar `PlayerTranslucent`) tetapi **tidak dipakai**. |
| **Tab Bar Bawah** | `ui/components/AppBottomBar.kt:95-127` | Warna ikon/label `MusicRed <-> TextSecondary` berubah seketika tanpa transisi atau feedback tekan. |
| **Chevron Dropdown Link** | `ui/components/LinkStatusInline.kt:139-141` | `rotationZ` langsung melompat `0f <-> 180f` tanpa animasi; baris `ExpandableLinksCard` juga belum memakai transisi buka/tutup halus pada kartu. |
| **Perpindahan Item Daftar** | `InboxScreen.kt`, `QueueScreen.kt`, `LibraryScreen.kt` | Tidak ada `Modifier.animateItem()`. Saat `Move to Queue`, `Done`, `Not done`, `Delete from Library`, atau `Undo`, baris langsung menghilang/muncul (*pop*) seketika. |
| **Baris Queue (`QueueTrackRow`)** | `ui/queue/QueueTrackRow.kt:135` | Background baris (`RowPressed` / `ActiveRowTint`) berubah instan (tidak memakai `animateColorAsState` seperti `TrackRow.kt:128`). Tombol pil `Done`, `Not done`, `Add to crate` juga tanpa scale feedback. |
| **Drill-In Akun Inbox** | `ui/inbox/InboxScreen.kt:264,280` | Perpindahan daftar akun ↔ daftar track memakai `if/else` polos (*hard cut*). |
| **Wizard My Tag** | `ui/mytag/MyTagSheet.kt` | Perpindahan langkah `GENRE → ENERGY → VOCAL → STATUS → SUMMARY` memotong seketika tanpa `AnimatedContent` dan tanpa indikator progres langkah. |
| **SelectionBar** | `ui/components/SelectionBar.kt:79-132` | Angka `"N selected"` berubah instan; tombol `Clear` & `Move to Queue` mengubah `alpha` seketika (`0.6f` / `0.75f`) tanpa transisi. |
| **Navigasi Layar Sekunder** | `Navigation.kt:195` | `NavDisplay` (Nav3) untuk `Sources`, `Settings`, `Diagnostics`, `Crates`, `CrateDetail` tidak mendefinisikan `transitionSpec` (hanya default). |
| **State Loading Awal** | `InboxScreen`, `QueueScreen`, `LibraryScreen`, `SourcesScreen` | Belum ada skeleton placeholder ringan saat data Paging awal atau resolve sumber sedang dimuat. |
| **Haptik** | Seluruh aplikasi selain `SwipeSelectRow.kt` | Baru `SwipeSelectRow.kt` yang memicu haptik. Aksi penting seperti `Done`, `Not done`, `Move to Queue`, `Export .djcrate`, dan melewati ambang dismiss player belum memberi tick haptik. |

---

## 3. Referensi Aplikasi Terkenal & Pemetaan ke Fitur `djlibandro`

### Ringkasan Peta Referensi

| Aplikasi Referensi | Pola UI/Animasi Populer | Fitur `djlibandro` yang Cocok | Target File |
|---|---|---|---|
| **Apple Music (iOS)** | Tab bar spring bounce saat ditekan; artwork/teks crossfade saat ganti lagu; transport button scale + highlight lingkaran | `AppBottomBar`, `MiniPlayer`, `ExpandablePlayer` (transport & info track) | `AppBottomBar.kt`, `MiniPlayer.kt`, `ExpandablePlayer.kt`, `PlayerIconButton.kt` |
| **YouTube Music / SoundCloud** | Geser horizontal pada MiniPlayer untuk Next / Previous dengan *peek* & *spring snap-back* | Navigasi track cepat dari `MiniPlayer` tanpa harus expand layar penuh | `MiniPlayer.kt`, `ExpandablePlayer.kt` |
| **Spotify** | Morph ikon `+` → `✓` & bottom sheet daftar playlist dengan checklist beranimasi; toggle Shuffle bounce + dot | `Add to crate` di `QueueTrackRow` / `LibraryTrackRow`, modal pemilih crate, tombol Shuffle | `QueueTrackRow.kt`, `LibraryTrackRow.kt`, `ui/crates/`, `ExpandablePlayer.kt` |
| **Gmail (Android)** | Swipe item daftar untuk aksi status, gap menutup mulus (`animateItem`), lalu muncul Snackbar `Undo` dan item kembali masuk saat `Undo` | `Move to Queue` di Inbox, `Done`/`Not done` di Queue, `Delete from Library` di Library | `InboxScreen.kt`, `QueueScreen.kt`, `LibraryScreen.kt` |
| **Things 3 / Todoist** | Urutan mikro-konfirmasi selesai: tombol/badge terisi warna + haptik singkat sebelum baris menutup | Aksi `Done` (→ Library) dan `Not done` (→ Inbox) pada `QueueTrackRow` | `QueueTrackRow.kt`, `QueueScreen.kt` |
| **Google Photos** | Counter jumlah item terpilih bergerak vertikal sesuai arah naik/turun; indikator centang muncul dengan pop scale | `SelectionBar` counter (`N selected`) dan badge centang seleksi di Inbox | `SelectionBar.kt`, `TrackRow.kt`, `SwipeSelectRow.kt` |
| **Telegram (Android)** | Checkmark elastis membal (*overshoot bounce*) saat memilih folder; navigasi drill-down halus | Pemilihan crate di modal `Add to crate`, filter `CrateChipRow`, drill-in akun Inbox | `CrateChipRow.kt`, `ui/crates/`, `InboxScreen.kt` |
| **Duolingo / Typeform** | Wizard pertanyaan step-by-step dengan slide horizontal searah arah maju/mundur + progress bar yang mengisi mulus | Wizard `MyTagSheet` (`GENRE → ENERGY → VOCAL → STATUS → SUMMARY`) | `MyTagSheet.kt` |
| **Pocket Casts / Shazam** | Chevron putar halus saat expand detail/link; pulse indikator sangat ringan saat proses jaringan aktif (`Checking…`) | `LinkStatusInline` chevron & dot status `Checking…`, `ExpandableLinksCard` | `LinkStatusInline.kt`, `TrackRow.kt`, `QueueTrackRow.kt` |
| **Instagram / Discord (Low-end)** | Skeleton loading adaptif: memakai *alpha pulse* sederhana (bukan gradient shimmer berat) untuk perangkat RAM/GPU terbatas | Loading awal daftar Paging 3 & saat resolve URL di `SourcesScreen` | `InboxScreen.kt`, `QueueScreen.kt`, `LibraryScreen.kt`, `SourcesScreen.kt` |
| **Raycast / Linear (Desktop)** | Feedback instan tombol salin (`Copy Tags` → `✓ Copied`), progress bar halus + pulse baris aktif saat batch open | Aplikasi desktop pendamping **DJ Crate** (`Open All`, `Copy Tags`, daftar crate) | `desktop/web/style.css`, `desktop/web/app.js` |

---

## 4. Spesifikasi Detail Per Fitur & Cara Implementasi Aman

### A. Pemutar Musik (`MiniPlayer`, `ExpandablePlayer`, `PlayerIconButton`)

1. **Aktifkan `PlayerIconButton` untuk Transport Controls (Referensi: Apple Music / Sim-Radio)**
   - **Mengapa:** `PlayerIconButton.kt` sudah mengimplementasikan *button scale* `0.85f`, *label scale* `0.9f` (`Spring.StiffnessMedium`), dan fade lingkaran `PlayerTranslucent` alpha `0.3f` selama `200 ms`. Ini sudah tertulis di `ACUAN.md` §3.9, tetapi `MiniPlayer.kt` dan tombol Previous/Play/Next/Shuffle di `ExpandablePlayer.kt` belum memakainya.
   - **Perbaikan:** Bungkus tombol Play/Pause & Next di `MiniPlayer.kt` serta Shuffle, Previous, Play/Pause, Next, dan Download di `ExpandablePlayer.kt` dengan `PlayerIconButton` (tambahkan parameter `enabled` & dukungan `LocalReducedMotion`).
   - **Tambahan ala Apple Music pada Shuffle Toggle:** `animateColorAsState` untuk tint `MusicRed <-> PureWhite.copy(0.65f)` (`140 ms`) + `AnimatedVisibility` scale/fade untuk dot `4.dp` di bawah ikon Shuffle.

2. **Swipe Horizontal Next/Previous di `MiniPlayer` (Referensi: YouTube Music & SoundCloud)**
   - **Pola UX:** Pada kapsul `MiniPlayer` (area teks judul/artis + artwork), geser ke kiri = Next track, geser ke kanan = Previous track.
   - **Mekanika & Performa:**
     - Gunakan `Animatable` horizontal (`translationX` di `Modifier.graphicsLayer`) hanya saat `progress == 0f` (mode kapsul, bukan saat player sedang di-expand ke atas).
     - Batas geser maksimal `72.dp`, ambang commit `44.dp` atau fling velocity.
     - Saat melewati `44.dp`, picu tick haptik (`TextHandleMove` jika `LocalHapticsEnabled.current`).
     - Saat lepas di bawah ambang: spring back `Spring.DampingRatioNoBouncy`, `Spring.StiffnessMedium`.
     - Saat commit: teks judul/artis bergeser keluar singkat (`120 ms`), track berganti, lalu masuk dari arah berlawanan (`140 ms` fade + slide `16.dp`).

3. **Crossfade Metadata saat Ganti Lagu (Referensi: Apple Music / Spotify)**
   - **Pola UX:** Di `ExpandablePlayer`, saat `currentTrack.id` berubah, judul dan artis melakukan crossfade singkat (`150 ms`) alih-alih melompat instan, selaras dengan crossfade `300 ms` yang sudah ada di `GradientField.kt` dan Coil `ArtworkView.kt`.

---

### B. Navigasi & Transisi Layar (`AppBottomBar`, `InboxScreen`, `Navigation.kt`)

1. **Tab Bar Press Bounce & Tint Fade (Referensi: Apple Music iOS & Spotify Android)**
   - **Pola UX:** Di `AppBottomBar.kt`, saat user menekan tab:
     - Ikon mengecil tipis saat ditekan (`scale 0.88f`) lalu kembali ke `1.0f` dengan spring sedikit membal (`DampingRatioMediumBouncy`, `StiffnessMedium`), atau `1.0f` instan jika `LocalReducedMotion.current`.
     - Warna ikon & label memakai `animateColorAsState(tween(motionDurationMs(140, reducedMotion)))` alih-alih pergantian warna instan.
     - Opsional haptik sangat ringan atau non-haptik (Apple Music biasanya *tidak* memakai haptik untuk tab switch agar tidak melelahkan; biarkan tanpa haptik untuk tab bar).

2. **Drill-In Akun Inbox (Referensi: Apple Music Library Navigation / iOS Push)**
   - **Masalah:** `InboxScreen.kt` L264/L280 memakai `if/else` polos antara daftar akun (`InboxAccountsView`) dan daftar lagu akun terpilih.
   - **Pola UX:** Bungkus dengan `AnimatedContent(targetState = selectedSourceFilter)` menggunakan transisi arah (*directional push/pop*):
     - Masuk ke akun (`null -> source`): konten baru masuk dari kanan (`slideInHorizontally { it / 4 } + fadeIn`), konten lama keluar ke kiri (`slideOutHorizontally { -it / 6 } + fadeOut`), durasi `200 ms` `FastOutSlowInEasing`.
     - Kembali ke daftar akun (`source -> null`): arah dibalik.
     - Catatan performa: hanya geser sebagian lebar (`it / 4`) + alpha sehingga tetap terasa ringan di Exynos 7870.

3. **Transisi Layar Sekunder di `NavDisplay` (Referensi: iOS Push / Material Shared Axis X)**
   - **Lokasi:** `Navigation.kt:195` (`Sources`, `Crates`, `CrateDetail`, `Settings`, `Diagnostics`).
   - **Pola UX:** Tambahkan `transitionSpec` dan `popTransitionSpec` (plus `predictivePopTransitionSpec` jika didukung Navigation 3 `1.0.1` pada `AnimatedContentTransitionScope`) dengan slide horizontal `220 ms` + fade, yang otomatis menjadi `0 ms` saat `LocalReducedMotion.current == true`.

---

### C. Daftar Lagu, Triage & Swipe (`Inbox`, `Queue`, `Library`)

1. **Animasi Item Masuk/Keluar/Geser Celah (Referensi: Gmail Android & Todoist)**
   - **Masalah:** Memindahkan lagu (`Move to Queue`, `Done`, `Not done`, `Delete from Library`) dan menekan `Undo` langsung mematahkan tata letak daftar.
   - **Pola UX:** Terapkan `Modifier.animateItem(...)` pada item `LazyColumn` di `InboxScreen`, `QueueScreen`, dan `LibraryScreen` (semuanya sudah punya `key = { ... }` yang stabil!).
   - **Tuning Khusus J7 Prime (Wajib!):** Jangan pakai spring default yang terlalu membal atau durasi panjang. Gunakan:
     - `fadeInSpec = tween(motionDurationMs(140, reducedMotion))`
     - `fadeOutSpec = tween(motionDurationMs(110, reducedMotion))`
     - `placementSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)` (atau `snap()` bila `reducedMotion`).
   - **Syarat Mutlak:** Wajib diuji lewat `dumpsys gfxinfo com.djlibandro framestats` pada scroll cepat 1.700+ track di J7 Prime untuk memastikan median p95 tetap ≤ `16,2 ms`.

2. **Konsistensi Feedback Baris & Tombol Pil Queue (Referensi: Things 3 & Todoist)**
   - **Lokasi:** `QueueTrackRow.kt:135` dan `TrackRow.kt:128`.
   - Samakan `QueueTrackRow` dengan `TrackRow`: gunakan `animateColorAsState(tween(motionDurationMs(120, reducedMotion)))` untuk `rowBg`.
   - Untuk tombol pil `Done`, `Not done`, dan `Add to crate` di `QueueTrackRow`: buat komponen modifier kecil `Modifier.pressScale(enabled)` (scale `0.95f` saat ditekan dengan `animateFloatAsState` `100 ms`), sehingga terasa responsif tanpa ripple Material default.
   - Tambahkan haptik konfirmasi ringan saat `Done`, `Not done`, atau `Move to Queue` ditekan (jika `LocalHapticsEnabled.current`).

3. **Multi-Select & Counter `SelectionBar` (Referensi: Google Photos)**
   - **Lokasi:** `SelectionBar.kt` & `TrackRow.kt`.
   - **Counter Vertikal:** Ganti `Text` jumlah pilihan di `SelectionBar.kt:79` menjadi `AnimatedContent` dengan `SizeTransform(clip = false)`: jika `targetState > initialState` angka baru meluncur naik dari bawah; jika turun meluncur turun dari atas (`150 ms`).
   - **Tombol `Clear` & `Move to Queue`:** Ganti `.alpha(if (isPressed) ...)` instan menjadi `animateFloatAsState` untuk alpha + `scale 0.96f` di `graphicsLayer` (`100 ms`).
   - **Indikator Terpilih di Baris Inbox:** Saat sebuah track masuk ke `selectedIds`, tampilkan badge/highlight centang di sudut artwork atau ujung baris dengan `AnimatedVisibility(scaleIn(initialScale = 0.7f) + fadeIn())` ala Google Photos thumbnail check.

---

### D. Dropdown Link & Wizard My Tag (`LinkStatusInline`, `ExpandableLinksCard`, `MyTagSheet`, `Crates`)

1. **Chevron & Kartu Link Halus (Referensi: Pocket Casts / Apple Podcasts)**
   - **Lokasi:** `LinkStatusInline.kt:139`.
   - Ubah `rotationZ = if (isExpanded) 180f else 0f` menjadi `val chevronRotation by animateFloatAsState(targetValue = if (isExpanded) 180f else 0f, animationSpec = tween(motionDurationMs(180, reducedMotion)))` lalu pakai di `graphicsLayer { rotationZ = chevronRotation }`.
   - Untuk `ExpandableLinksCard` (dropdown daftar link): pastikan dibungkus `AnimatedVisibility(enter = expandVertically(tween(180)) + fadeIn(tween(150)), exit = shrinkVertically(tween(150)) + fadeOut(tween(120)))` yang sinkron dengan `animateScrollBy` di `InboxScreen` & `QueueScreen`.

2. **Indikator `Checking…` Hidup Ringan (Referensi: Shazam / SoundCloud)**
   - **Lokasi:** `LinkStatusInline.kt:111-116`.
   - Ketika `state == "checking"`, dot `6.dp` (`LinkChecking`) dapat berdenyut alpha `0.35f <-> 1.0f` (`tween(700)` infinite repeatable) **hanya** jika `!reducedMotion` dan menggunakan `graphicsLayer { alpha = ... }` (tanpa rekomposisi).

3. **Transisi Langkah Wizard My Tag (Referensi: Duolingo / Typeform)**
   - **Lokasi:** `MyTagSheet.kt` (langkah `MyTagStep`: `GENRE`, `ENERGY`, `VOCAL`, `STATUS`, `SUMMARY`).
   - **Pola UX:**
     - Gunakan `AnimatedContent(targetState = currentStep)` dengan transisi horizontal searah indeks enum (`targetState.ordinal > initialState.ordinal` → geser kiri; sebaliknya → geser kanan) berdurasi `180 ms` `FastOutSlowInEasing`. Ini selaras dengan `StepTapDebouncer` (`200ms`/`140ms`) yang sudah ada!
     - Tambahkan **progress bar tipis (`3.dp`)** di bagian atas `MyTagSheet` dengan lebar/fraksi yang dianimasikan lewat `animateFloatAsState` (`(currentStep.ordinal + 1) / 5f`) berwarna `MusicRed`.
     - Pada kartu `Energy` / chip `Vocal` / `Status`, saat dipilih tambahkan sedikit scale pop (`1.0 -> 0.97 -> 1.0`) + `animateColorAsState` untuk border/fill.

4. **Checkmark & Chip Crate (Referensi: Telegram Android & Spotify Playlist Picker)**
   - **Lokasi:** `CrateChipRow.kt` & dialog/sheet `ui/crates/`.
   - Saat mencentang/menghapus track dari crate di sheet `Add to crate`, animasikan ikon centang dari `scale 0.6f -> 1f` dengan `Spring.DampingRatioMediumBouncy` ala Telegram/Spotify.
   - Saat mengekspor `.djcrate` berhasil di `CrateDetailScreen`, berikan feedback haptik konfirmasi (`LongPress` / `TextHandleMove`) + Snackbar bersih.

---

### E. Loading State & Utilitas (`BackToTopButton`, `ScanBanner`, Skeleton)

1. **Hormati `LocalReducedMotion` di Semua `AnimatedVisibility`**
   - **`BackToTopButton.kt:41` & `InboxScreen.kt:236` (scan banner):** Saat ini memakai spec default dan mengabaikan `LocalReducedMotion`. Ganti menjadi `tween(motionDurationMs(180, reducedMotion))`.
2. **Skeleton Loading Adaptif Ramah J7 Prime (Referensi: Instagram / Discord Low-End)**
   - Saat halaman awal Paging 3 sedang `LoadState.Loading` dan daftar masih kosong: tampilkan 5 baris skeleton sederhana (`48.dp` kotak radius `6.dp` + 2 bar teks radius `4.dp`) memakai **`alpha` pulse lembut (`0.25f <-> 0.55f`, durasi `900 ms`)** di `graphicsLayer { alpha }`.
   - **Penting:** Jangan gunakan *sliding linear gradient shimmer* karena `Brush.linearGradient` berulang di beberapa node dapat meningkatkan GPU fill-rate di Exynos 7870.

---

### F. Bonus: Peningkatan Animasi untuk `DJ Crate` Desktop (`desktop/web/`)

Aplikasi desktop **DJ Crate** memakai Edge WebView2 (`style.css` & `app.js`), jadi animasi CSS modern berjalan sangat mulus di PC Windows tanpa kendala GPU J7 Prime.

| Fitur `DJ Crate` | Referensi Populer | Peningkatan Animasi CSS/JS |
|---|---|---|
| **Tombol `Copy Tags`** | **Raycast / Linear** | Saat diklik, teks/ikon berubah menjadi `✓ Copied` dengan transisi warna ke hijau `--link-alive` (`#30D158`) dan sedikit pulse (`scale(1.03)` → `1.0`, `180 ms`) sebelum kembali normal setelah `1.2s`. |
| **Batch `Open All`** | **Linear / Arc Browser** | Progress fill `#progress-fill` memakai `transition: width 240ms cubic-bezier(0.22, 1, 0.36, 1)`. Baris track yang sedang dibuka mendapat highlight border aksen sementara, lalu ikon `✓` muncul dengan `@keyframes checkPop` (`scale(0.6) -> scale(1.08) -> scale(1)`). |
| **Daftar Crate & Track** | **Spotify Desktop** | Tambah `transition: transform 0.12s ease, background-color 0.15s ease` pada `.crate-item` & `.btn` (`:active { transform: scale(0.97); }`). Saat ganti crate aktif, `.crate-content` masuk dengan fade+geser `6px` (`150 ms`). |
| **Aksesibilitas** | Standar Web | Tambahkan `@media (prefers-reduced-motion: reduce)` di `style.css` untuk mematikan seluruh transisi/keyframe. |

---

## 5. Sentralisasi Token: Usulan `ui/theme/Motion.kt`

Saat ini konstanta animasi tersebar di `Dimens.kt` (`PlayerAnimMillis`, `PlayerSpringStiffness`, `PlayerSpringDampingRatio`), `MotionPrefs.kt`, `PlayerGeometry.kt`, dan angka hardcoded di berbagai file (`120`, `140`, `150`, `200`, `1200`).

Disarankan membuat `app/src/main/java/com/djlibandro/ui/theme/Motion.kt` sebagai pusat tunggal:

```kotlin
package com.djlibandro.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import com.djlibandro.ui.components.motionDurationMs

object DjMotion {
    // Durasi standar (ms)
    const val InstantPressMs = 100
    const val RowStateMs = 120
    const val ControlColorMs = 140
    const val TabSwitchMs = 150
    const val ExpandCollapseMs = 180
    const val WizardStepMs = 180
    const val ScreenPushMs = 220
    const val GradientCrossfadeMs = 300

    // Easing
    val StandardEasing = FastOutSlowInEasing
    val AppleDecelEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    // Spring presets
    fun <T> pressSpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> bounceCheckSpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> listPlacementSpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> quickTween(ms: Int, reducedMotion: Boolean): TweenSpec<T> = tween(
        durationMillis = motionDurationMs(ms, reducedMotion),
        easing = StandardEasing
    )
}
```

---

## 6. Roadmap Implementasi Prioritas

### Fase 1 — Quick Wins (Risiko Performa ~0 ms, Dampak Instan)
1. Buat `ui/theme/Motion.kt` dan migrasikan angka durasi tersebar.
2. Pasang `PlayerIconButton.kt` (dilengkapi cek `LocalReducedMotion`) ke `MiniPlayer.kt` dan tombol transport/download/shuffle di `ExpandablePlayer.kt`.
3. Animasi rotasi chevron `LinkStatusInline.kt` (`180 ms`).
4. Samakan `QueueTrackRow.kt` background dengan `TrackRow.kt` (`animateColorAsState` `120 ms`) + tambah `pressScale` (`0.95f`) pada pil aksi `QueueTrackRow` & tombol `SelectionBar`.
5. Animasi tint + press bounce ringan di `AppBottomBar.kt`.
6. Patuhkan `LocalReducedMotion` pada `BackToTopButton.kt` dan scan banner di `InboxScreen.kt`.

### Fase 2 — Flow & Micro-Interactions Utama
1. `AnimatedContent` directional slide + progress bar tipis di `MyTagSheet.kt`.
2. `AnimatedContent` drill-in untuk `InboxAccountsView` ↔ daftar lagu di `InboxScreen.kt`.
3. `transitionSpec` & `popTransitionSpec` pada `NavDisplay` di `Navigation.kt`.
4. `AnimatedContent` counter angka naik/turun pada `SelectionBar.kt` + animasi pop centang seleksi.
5. Swipe horizontal Next/Previous di kapsul `MiniPlayer.kt` (ala YouTube Music / SoundCloud).
6. Perluasan haptik terukur (`Done`, `Not done`, `Move to Queue`, threshold drag-dismiss `ExpandablePlayer`) mengikuti `LocalHapticsEnabled`.
7. Sentuhan CSS/JS `DJ Crate` desktop (`Copy Tags` feedback, batch open highlight & check pop, `:active` scale, `prefers-reduced-motion`).

### Fase 3 — Animasi Daftar & Skeleton (Wajib Profiling J7 Prime)
1. Terapkan `Modifier.animateItem` (`NoBouncy`, `StiffnessMediumLow`, fade `110–140 ms`) di `Inbox`, `Queue`, `Library`.
2. Tambahkan skeleton pulse alpha sederhana (`0.25f <-> 0.55f`) saat Paging awal kosong/loading.
3. **Gerbang Rilis:** Build APK release (`--no-daemon assembleRelease`), jalankan scroll stress test di Samsung Galaxy J7 Prime via `adb shell dumpsys gfxinfo com.djlibandro framestats`, pastikan **median p95 ≤ 16,2 ms** dan **jank ≤ 4%** sebelum dikunci ke `ACUAN.md`.
