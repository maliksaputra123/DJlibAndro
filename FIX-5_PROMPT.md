# FIX 5 (v2) — Lega layar, tombol Queue, audit dan perbaikan player fokus

> **Untuk Malik (bukan bagian prompt):** timpa `D:\08_VIBECODE_PROJECT\djlibandro\FIX-5_PROMPT.md`, lalu suruh agent Antigravity: *"Baca FIX-5_PROMPT.md lalu kerjakan."*
>
> **Yang berubah dari v1** (semua hasil baca kode di zip + ukur screenshot Queue lu, 1 dp = 3 px, layar 1080×1920 = 360×640 dp, tanpa nav bar sistem):
>
> | # | Temuan | Bukti |
> |---|---|---|
> | 1 | Tombol **Done / Not done** tingginya **68dp** (203 px), bukan 48dp. Bug sama seperti pil Scan: `padding(vertical=10)` lalu `sizeIn(minHeight=48)` → 10+48+10. Satu baris Queue = ±163dp. | `QueueTrackRow.kt` bagian "Action Buttons Row"; screenshot y 571→773 |
> | 2 | Judul **Queue loncat** ±25 px (8dp) lebih tinggi dari Inbox/Library karena tinggi header beda (Inbox dan Library 72dp karena tombol 52dp, Queue 57dp teks saja). v1 hanya memperbaiki sebagian. | screenshot: pusat judul dari bawah status bar Inbox 180 px, Library 180, Queue ±155 |
> | 3 | Player fokus: **9 penyebab** patah/kedip/seret (Bagian 6). Yang paling mungkin kamu rasakan: komposisi berat terjadi **di tengah animasi**, gestur tarik **terputus di separuh jalan**, dan gradien **muncul tiba-tiba** (flat → pop). | `ExpandablePlayer.kt`, `GradientField.kt` |
> | 4 | BPM/key: UI Library sudah bersih. Tapi zip lu **masih berisi** `analysis/`, `native/`, `EditBpmKeyDialog.kt`, `AnalysisQueueHeader.kt` (belum ter-commit). Kolom DB `bpm`, `key_*`, `analysis_*` **tidak boleh dihapus** (butuh migrasi Room, risiko data 623 lagu). | `git status`, `TrackEntity.kt` |
>
> **Asumsi gue (edit satu baris kalau salah):**
> - **A1–A7:** sama seperti v1. A1 nama akun 22sp, judul tab tetap 28sp. A2 pil Scan dan Date sama persis 100×40dp, lurus kiri-kanan. A3 jarak kapsul ke baris tab 6dp. A4 tombol Top tinggi 40dp. A5 perbaikan jarak atas di semua tab. A6 chip Library ukuran tetap, rata kanan. A7 baris lagu, tab bar, segmented tidak diubah.
> - **A8 (diganti):** BPM/key dianggap **sudah dihapus dari fitur**. FIX 5 **tidak menghapus apa pun**, tidak menyentuh kolom DB, dan **tidak membuat ulang** file yang sudah tidak ada. Kalau berkas yang disebut di prompt tidak ada di folder, lewati dan catat.
> - **A9 (baru):** Tombol **Done / Not done: tinggi 40dp, lebar 108dp masing-masing, jarak 8dp**, mulai x=60dp seperti sekarang (rata kiri, tidak melebar penuh). Alasan 40dp bukan lebih kecil: batas jempol nyaman; tombol memindahkan lagu, ada Undo tapi salah-tekan tetap menyebalkan.
> - **A10 (baru):** Tombol **Date Added di Library ikut jadi 40dp** (sebelumnya 52dp, bug sama) supaya header tiga tab sama tinggi. Chip crate **tetap** (A6). Kalau mau Date Added tetap 52dp, hapus P5 bagian "Date Added" dan lapor ke Malik bahwa judul Library akan 2dp lebih rendah.
> - **A11 (baru):** Perbaikan player **tidak mengubah tampilan akhir layar penuh** (angka FIX 4 tetap), hanya cara transisi dan gestur. Animasi artwork "terbang" dari kapsul ke layar penuh (P8) opsional, hanya jika P7 lolos ukur.
> - **A12 (baru):** Angka Inbox, Library, Queue di Bagian 5 sudah dicocokkan ke screenshot asli lu. Baris bertanda `~` tetap estimasi; agent wajib ukur ulang dari screenshot J7 baru, bukan percaya tabel.

---

## PROMPT

Kamu agent Antigravity untuk `D:\08_VIBECODE_PROJECT\djlibandro` (Kotlin, Jetpack Compose BOM 2026.03.01, Coil 2.7.0, Media3 1.5.1, `minSdk = 27`, versi sekarang `versionCode 5` / `1.0.4`). Tujuan FIX 5: **(a)** ubah ukuran dan posisi elemen supaya area daftar lagu lebih luas, **(b)** kecilkan tombol Done/Not done di Queue, **(c)** audit lalu perbaiki transisi mini player ↔ player fokus (patah, kedip, seret). **Fungsi, data, dan alur aplikasi tidak berubah.** Target perangkat: Samsung J7 Prime, Android 8.1 (API 27), 1080×1920 px, 3 px/dp.

### 0. Aturan wajib

1. Baca `ACUAN.md`, `docs/design/tokens.md`, `docs/LOG-SESI.md` (Sesi 17–18), dan skill di `.agent/skills/` (`ui-ux-pro-max`, `no-ai-slop`, disesuaikan untuk Compose). Zero-Assumption dan Workflow 5-Tahap tetap berlaku.
2. **Dilarang menebak.** Angka di dokumen ini final, kecuali yang ditandai "estimasi" atau "dugaan wajib dibuktikan". Kalau ada yang tidak jelas atau bertabrakan dengan kode, berhenti dan tanya Malik dengan bahasa non-teknis.
3. **Boleh disentuh:** `InboxScreen.kt`, `QueueScreen.kt`, `QueueTrackRow.kt`, `LibraryScreen.kt`, `CrateChipRow.kt`, `BackToTopButton.kt`, `AppBottomBar.kt`, `ExpandablePlayer.kt`, `MiniPlayer.kt`, `GradientField.kt`, `ArtworkView.kt`, `Navigation.kt`, berkas baru di `ui/theme/` dan `ui/components/`, tes terkait, `ACUAN.md`, `docs/LOG-SESI.md`, `docs/design/tokens.md`, dan `app/build.gradle.kts` (hanya nomor versi). `DominantColors.kt` dan `NowPlayingSheet.kt` hanya bila Bagian 6 menyebutnya; `NowPlayingSheet.kt` **tidak dihapus** (dibutuhkan `OptimizationAssetsTest`).
4. **Tidak ada perubahan fungsi:** semua ViewModel, DAO/Room, skema DB, scan, validasi link, `AudioPreviewPlayer`, `PlaybackService`, `PlayerState`, isi dan perilaku kontrol layar penuh (seek, volume, prev/next, catatan `30-sec preview`, galat). Parameter dan callback yang dipakai pemanggil tetap sama. **Sisa file BPM/key tidak disentuh, tidak dihapus, tidak dibuat ulang (A8).**
5. Tidak ada library baru, tidak ada fitur atau tombol baru. Teks UI tetap Inggris. Dilarang `Modifier.blur`, `RenderEffect`, `RuntimeShader`, dan API di atas 27 tanpa cek `Build.VERSION`.
6. **Dilarang menulis "sudah pas", "mulus", "tidak kedip", atau "terverifikasi di HP" tanpa bukti.** Bukti dari agent: hasil build, hasil tes, angka dp di kode, dan (bila HP tersambung) angka `gfxinfo`. Kalau HP tidak tersambung tulis **"tidak terukur"**, bukan "lolos". "Terverifikasi di HP" hanya setelah Malik mengonfirmasi dari screenshot atau rekaman J7.
7. Kerjakan P0 → P9 berurutan, **satu commit per paket**, pesan `F5-P1: ...`.
8. **Git:** folder berisi berkas belum ter-commit (`analysis/`, `native/`, `*.zip`, `caveman-3.0.0/`, `apple-music.design.md`, dll.). **Dilarang `git add -A` / `git add .`.** Stage berkas satu per satu. **Jangan push.**
9. Laporan akhir: checklist, tanpa pembuka. Temuan memakai pola `[area] → [repro] → [akar masalah] → [perbaikan] → [bukti]`.

### 1. Fitur yang dilindungi (sama sebelum dan sesudah)

| Area | Harus tetap berfungsi |
|---|---|
| Inbox | daftar akun + `All`, drill-down akun, segmented sumber, `All`/`Has link`, Date + bottom sheet + chip filter aktif, Scan (`Scanning…`, tidak bisa ditekan saat scan), Sources, dropdown link, Top, pull-to-refresh |
| Queue | daftar, **`Done` → Library**, **`Not done` → Inbox** (kedua tombol nonaktif setelah ditekan), dropdown link, Top, snackbar Undo |
| Library | search, sort, chip crate (pilih, buat, kelola), daftar, Top, Undo hapus |
| Pemutar | kapsul muncul saat ada lagu, ketuk → layar penuh, tarik turun → tutup, Back menutup, play/pause/next/prev/seek/volume, artwork mengecil saat jeda, marquee, catatan preview, galat, notifikasi + layar kunci |
| Snackbar | Undo di tiga tab terlihat dan **tidak tertutup kapsul** |

### 2. Dugaan penyebab layout (wajib dibuktikan sebelum mengubah)

| ID | Dugaan | Bukti ukuran (J7) | Cara membuktikan |
|---|---|---|---|
| D1 | Status bar dihitung **dua kali**: `Scaffold` bawaan di tiap layar memasukkan inset status bar, lalu `.statusBarsPadding()` menambah lagi. | Queue: judul turun ±24dp lebih dari seharusnya | Baca perilaku `Scaffold`/`contentWindowInsets` di BOM ini. **Kalau bukan penyebab, berhenti dan laporkan.** |
| D2 | Urutan modifier salah: `padding(...)` lalu `sizeIn(minHeight)` → tinggi minimum **ditambah** padding. | Scan/Date/Top 52dp, chip 54dp, **Done/Not done 68dp**, Date Added Library 52dp | Hitung dari kode, cocokkan ke px screenshot |
| D3 | Kapsul mini player jauh dari tab bar: strip fade 30dp ikut terhitung sebagai tinggi tab bar, +8dp. | kapsul ke baris tab ±115 px (38dp) | Baca `AppBottomBar` dan `Navigation.kt` |
| D4 | Tinggi header beda antar tab → judul Queue loncat. | pusat judul dari bawah status bar: Inbox 180, Library 180, Queue ±155 px | Hitung dari padding dan tinggi anak |

### 3. Angka final

Berkas baru `app/src/main/java/com/djlibandro/ui/theme/Dimens.kt` (token lama tidak diubah):

| Konstanta | Nilai | Dipakai di |
|---|---|---|
| `ScreenHeaderHeight` | 48.dp | baris judul Inbox, Queue, Library (tinggi **tetap**, padding horizontal 16dp) |
| `HeaderPillHeight` | 40.dp | Scan, Date (Inbox), Top, Date Added (Library), Done, Not done |
| `HeaderPillWidth` | 100.dp | Scan, Date (Inbox) |
| `ActionPillWidth` | 108.dp | Done, Not done (Queue) |
| `ActionPillGap` | 8.dp | jarak Done ↔ Not done |
| `TabBarFadeHeight` | 30.dp | `AppBottomBar`, rumus kapsul |
| `TabBarRowHeight` | 56.dp | `AppBottomBar` |
| `MiniPlayerHeight` | 48.dp | `ExpandablePlayer`, `Navigation` |
| `MiniPlayerGap` | 6.dp | jarak kapsul ke baris tab |
| `PlayerAnimMillis` | 300 | buka/tutup player (tween `FastOutSlowInEasing`) |

Tampilan tab bar tidak berubah. Angka 30/56/48 lama di kode diganti konstanta ini.

### 4. Paket kerja

**P0 — Baseline dan bukti.** (1) `./gradlew testDebugUnitTest`: catat **jumlah tes sebenarnya** (jangan salin dari dokumen). (2) `git status`, catat berkas belum ter-track. (3) Buktikan D1–D4 sesuai tabel Bagian 2. (4) Buktikan B1, B4, B6 (Bagian 6) dengan log sementara (`Log.d`) atau pembacaan kode; log sementara **dihapus** sebelum commit. (5) Bila HP tersambung: `adb shell wm size`, `wm density`, `dumpsys gfxinfo com.djlibandro reset`, skenario buka-tutup player 10×, lalu catat % frame patah, p90, p95, frame >100 ms **sebagai angka "sebelum"**. Tidak ada commit kode.

**P1 — Jarak atas dan tinggi header seragam (D1, D4, A5).**
- `Scaffold` milik `InboxScreen`, `QueueScreen`, `LibraryScreen`: `contentWindowInsets = WindowInsets(0, 0, 0, 0)`; `.statusBarsPadding()` tetap. Inset bawah sudah ditangani `Scaffold` luar.
- Baris judul ketiga layar: `Modifier.fillMaxWidth().height(ScreenHeaderHeight).padding(horizontal = 16.dp)`, `verticalAlignment = CenterVertically`. Ganti `padding(vertical = 10/12.dp)` lama. Hasil: pusat judul tiga tab sama (**72 px di bawah status bar**).
- Cek snackbar tidak bergeser ke arah salah.

**P2 — Header Inbox (A1, A2, D2).**
- Komposabel `HeaderPill` di `ui/components/`: `height(HeaderPillHeight)` langsung (bukan `padding` + `sizeIn`), `width(HeaderPillWidth)`, bentuk `RadiusPill`, isi di tengah, padding horizontal 8dp. Warna, ikon 16dp, jarak ikon-teks, teks 13sp SemiBold sama seperti sekarang.
- Scan dan Date memakai `HeaderPill`. Scan nonaktif saat `isScanning`; `Scanning…` + spinner 14dp **harus muat penuh di 100dp tanpa terpotong** (kalau terpotong, lebarkan konstanta ke 108dp untuk keduanya; jangan kecilkan teks). Date hanya bila sumber bukan playlist; warna aktif saat filter tanggal menyala.
- Baris filter (`All`/`Has link` + Date): `start 16, end 16, top 4, bottom 4`.
- Nama akun 22sp saat `selectedAccount != null` (judul "Inbox" tetap 28sp), jarak 8dp ke pil Scan, `maxLines = 1` elipsis.
- Segmented `All`/`Has link`: tinggi 36dp, lebar `weight(1f)` tetap; titik tengah vertikal sama dengan pil Date.
- Hasil: Scan di baris atas, Date di baris bawah, **tepi kiri dan kanan lurus, sama besar**.

**P3 — Mini player jarak (D3, A3).**
- Fungsi murni `miniPlayerBottomMargin(bottomBarHeight, progress)` = `lerp(bottomBarHeight - TabBarFadeHeight + MiniPlayerGap, 0.dp, progress)`.
- `Navigation.kt`: padding bawah daftar saat ada lagu = `MiniPlayerHeight + MiniPlayerGap - TabBarFadeHeight` (24dp), ganti `56.dp`.
- `Navigation.kt`: hapus `bottomBarPadding` yang ditulis ke `mutableStateOf` di dalam komposisi (menyebabkan recomposition ekstra). Hitung tinggi tab bar = `TabBarFadeHeight + TabBarRowHeight + inset nav bar` secara deklaratif.
- Margin horizontal kapsul 12dp, tinggi 48dp, gestur tidak berubah. Cek baris lagu terbawah terlihat penuh dan snackbar tidak tertutup.

**P4 — Tombol Top (A4, D2).** `BackToTopButton`: `height(HeaderPillHeight)`, padding horizontal 12dp, ikon 16dp (kode lama 18dp; ubah ke 16dp), teks 12sp SemiBold, jarak ikon-teks 4dp. Tiga tempat pemakaian (`.align(BottomCenter).padding(bottom = 12.dp)`) tidak diubah.

**P5 — Library: Date Added dan chip (A6, A10).**
- Tombol **Date Added**: `height(HeaderPillHeight)` langsung, padding horizontal 12dp, isi dan warna sama (A10).
- `CrateChipRow`: **ukuran chip tidak berubah** (tinggi tampil 54dp). **Jangan memperbaiki urutan `padding` + `sizeIn` di chip ini.** Ubah hanya tata letak wadah: deretan chip rata kanan, tepi kanan chip terakhir (New Crate) lurus dengan tepi kanan Date Added (16dp dari tepi layar). Bila chip lebih banyak dari lebar layar, tetap scroll horizontal mulai dari `All`. Gear Manage Crates (hanya bila ada crate) tetap paling kanan; chip rata kanan terhadap sisi kiri gear. Tanpa lebar piksel terkunci.
- Uji 0, 1, 3, 10+ crate dan nama crate panjang.

**P6 — Tombol Done / Not done di Queue (A9, D2).** `QueueTrackRow`, baris "Action Buttons Row":
- Tiap tombol: `width(ActionPillWidth)`, `height(HeaderPillHeight)` langsung (hapus `weight(1f)`, `padding(vertical = 10.dp)`, `sizeIn(minHeight = 48.dp)`), `RadiusPill`, isi di tengah.
- `Arrangement.spacedBy(ActionPillGap)`, rata kiri. Padding baris tetap `start 60, end 20, top 4, bottom 8`.
- Ikon 16dp → **14dp**; teks 13sp SemiBold tetap; jarak ikon-teks 6dp. Warna, alpha `actionTriggered`, dan `enabled = !actionTriggered` **tidak berubah**. Callback `onDoneClick`/`onNotDoneClick` tidak berubah.
- Teks `Not done` muat satu baris di 108dp (cek di font scale 1.0 dan 1.15); kalau terpotong, naikkan `ActionPillWidth` ke 116dp dan lapor.
- Selesai kalau: satu baris Queue ±135dp (dari ±163dp); Done dan Not done sama besar.

**P7 — Perbaikan player fokus (Bagian 6, B1–B9).** Kerjakan sebagai **satu commit per kelompok**: (a) container dan gestur B1–B5, B9; (b) gradien B6–B7; (c) artwork B8. Arsitektur target di Bagian 6.2. Tidak mengubah tampilan akhir layar penuh (A11).

**P8 — OPSIONAL: artwork "terbang" dari kapsul.** Kerjakan hanya jika P7 lolos ukur dan tidak menurunkan frame. Satu `ArtworkView` yang ukuran dan posisinya di-lerp dari kotak 30dp kapsul ke kotak artwork layar penuh (rumus murni + tes), menggantikan crossfade dua artwork. Kalau butuh mengubah tata letak layar penuh atau menambah kompleksitas besar: **berhenti, laporkan, jangan dipaksakan.**

**P9 — Rilis dan dokumen.**
- `versionCode = 6`, `versionName = "1.0.5"`.
- Tes baru (jangan ubah yang lama): nilai konstanta `Dimens.kt` di `DesignTokensTest.kt`; `miniPlayerBottomMargin`; fungsi murni player (Bagian 6.2: `shouldDismiss`, `dragToProgress`, `miniAlpha`/`fullAlpha`); selisih tinggi baris Queue.
- `./gradlew testDebugUnitTest` dan `./gradlew assembleRelease` lolos; `apksigner verify --min-sdk-version 27` seperti rilis sebelumnya.
- Perbarui hanya bagian yang FIX 5 ubah di `ACUAN.md` (status, versi, peta kode `Dimens.kt` + `HeaderPill`, keputusan baru, hasil uji), tambah `Sesi 19` di `docs/LOG-SESI.md`, perbarui `docs/design/tokens.md`. **Jangan merapikan bagian lain.**

### 5. Angka target (1dp = 3px, lebar 1080px, toleransi ±6 px; baris bertanda ~ = estimasi, toleransi ±15 px). Angka Inbox dan Library sudah dicek ke screenshot asli Malik; Queue dari screenshot Queue

Semua tab:

| Elemen | Sebelum | Target |
|---|---|---|
| Pusat vertikal judul dari bawah status bar | Inbox 180, Queue ±155, Library 180 | **72** semuanya |

Inbox (dalam akun):

| Elemen | Sebelum | Target |
|---|---|---|
| Pil Scan (tinggi × lebar) | 155 × 235 | 120 × 300 |
| Pil Date (tinggi × lebar) | 155 × 210 | 120 × 300 |
| Tepi kiri pil Scan dan Date | x 795 dan 820 | keduanya x 732 |
| Tepi kanan pil Scan dan Date | x ≈1030 | keduanya x 1032 |
| Bawah status bar → atas pil Scan | ≈103 | 12 |
| Daftar mulai (y, di bawah baris filter) | 552 | 360 |
| Atas judul lagu pertama (y) | 572 | ≈380 (~) |
| Lebar segmented `All`/`Has link` (menyusut otomatis karena Date melebar) | 748 (x 48–796) | ≈660 (x 48–708) |
| Baris lagu yang muat (kapsul tampil) | ±3,8 | ±5,0 |
| Tombol Top (tinggi × lebar) | 154 × 207 | 120 × ≈189 |
| Bawah kapsul → atas baris tab | ≈115 | 18 |

Queue (dari screenshot lu):

| Elemen | Sebelum | Target |
|---|---|---|
| Tombol Done (tinggi × lebar) | 203 × 405 (x 180–585) | 120 × 324 (x 180–504) |
| Tombol Not done (tinggi × lebar) | 203 × 405 (x 615–1020) | 120 × 324 (x 528–852) |
| Jarak Done ↔ Not done | 30 | 24 |
| ~ Atas artwork baris pertama (y) | 365 | ~271 |
| ~ Tinggi satu baris lagu | ±489 | ±405 |
| ~ Baris lagu yang muat (kapsul tampil) | ±2,4 | ±3,4 |

Library:

| Elemen | Sebelum | Target |
|---|---|---|
| Date Added (tinggi) | 155 | 120 |
| Atas Date Added (y) | 175 | 84 |
| Atas chip All / New Crate (y) | 372 | 228 |
| Tepi kanan chip New Crate | x 512 | x 1032 |
| Tinggi dan lebar chip All / New Crate | 160, ±130 / ±310 | tidak berubah |

### 6. Audit player fokus FIX 4

**6.1 Temuan** (nomor baris dari zip saat ini; verifikasi ulang). Urutan = prioritas. Kolom "Bukti" wajib diisi agent di P0.

| ID | Sev | Gejala | Akar masalah | Perbaikan |
|---|---|---|---|---|
| B1 | Tinggi | Tarik turun terasa berat, tidak ikut jari, kadang **balik sendiri** | (a) `pointerInput` (`ExpandablePlayer.kt` ±205) dipasang di kartu yang **tinggi dan posisinya berubah tiap frame** → koordinat lokal ikut bergeser, `dragAmount` mengecil dan kecepatan salah. (b) modifier dipasang hanya bila `progress > 0.5f` → saat tarik melewati 0.5 gestur **dilepas**, `onDragCancel` memanggil `animateTo(1f)`. (c) satu coroutine `snapTo` per event. | Gestur dipasang di **wadah luar tetap (fillMaxSize)**, aktif berdasarkan boolean stabil `isOpen` (true dari ketuk/tarik mulai sampai animasi tutup selesai), bukan ambang `progress`. Selama drag pakai `dragProgress` (state float), baru `Animatable` saat lepas. Lepas: `animateTo` dengan `initialVelocity` dari `VelocityTracker`. Rumus tutup tetap `translation + velocity/5 > 0.3·tinggi`. |
| B2 | Tinggi | **Patah/kedip** di awal buka | Isi layar penuh dan `GradientField` baru **dikomposisi saat `progress > 0.05f`** (±246, ±281): marquee, slider, receiver volume, bitmap gradien semua dibuat di frame animasi. Kapsul dilepas di `< 0.95f` (±258). | Pre-compose isi penuh begitu ketuk/tarik dimulai (1 frame sebelum bergerak), pertahankan sampai animasi tutup **selesai**. Kapsul dikomposisi selama `progress < 1`. |
| B3 | Tinggi | Seret tersendat, isi layar penuh "terperas" di tengah transisi | `progressAnim.value` dibaca di **body composable** (±117) → recompose seluruh player tiap frame; tinggi/padding berubah → **relayout isi layar penuh** (dengan `Spacer(weight)`) tiap frame. | Baca progress hanya di fase layout/draw (`Modifier.layout { }`, `graphicsLayer { }`, lambda). Isi layar penuh **ukuran layar penuh tetap**, menempel atas; kartu hanya mengubah ukuran dan memotong (`clip`). |
| B4 | Sedang (dugaan wajib dibuktikan) | **Lompat** ±24dp di ujung buka/awal tutup | Tinggi kartu = `config.screenHeightDp` (±119, ±172) yang bisa beda dari tinggi parent sebenarnya (inset sistem), lalu cabang `progress >= 0.999f` pindah ke `fillMaxSize()` (±181). | Pakai ukuran parent (`BoxWithConstraints.maxHeight` atau `onSizeChanged`), hapus cabang 0.999. Log kedua nilai di P0. |
| B5 | Tinggi | **Kilatan warna** di awal buka/tutup | `background` kartu ganti `SurfaceRaised → SurfaceDark` mendadak di `progress > 0.05f` (±194). | Satu warna dasar tetap, atau `lerp(SurfaceRaised, SurfaceDark, progress)` dihitung di draw. |
| B6 | Tinggi | **Gradien muncul tiba-tiba** (kotak datar/hitam lalu pop), dan lagi tiap ganti lagu | `GradientField`: bitmap baru terisi di `LaunchedEffect` **setelah** frame pertama (frame pertama kosong); `colors` kosong → kotak datar `SurfaceRaised`; `remember(track.id)` di `ExpandablePlayer` (±124) **mengosongkan warna tiap ganti lagu**; bitmap yang sama ditulis di `Dispatchers.Default` sambil digambar di UI thread (tearing). | Hitung gradien pertama **sinkron** (32×56, ±1 ms). Tahan warna lama sampai warna baru siap; crossfade 300 ms antar dua bitmap (double buffer). Tulis ke bitmap yang **tidak sedang digambar**. |
| B7 | Sedang | Beban CPU saat transisi masih jalan | Loop animasi gradien mulai di `progress > 0.7f` (±250), 26 fps × 8 titik × 1792 piksel bersamaan dengan animasi buka. | Mulai hanya bila `progress == 1` **dan tidak sedang drag**; berhenti segera saat drag/tutup dimulai. |
| B8 | Sedang | Artwork **kotak abu lalu pop** di layar penuh | Kapsul memakai `toThumbnailUrl()` (100px), layar penuh `toLargeArtworkUrl()` (500px) yang belum tentu ada di cache Coil. | Prefetch 500px untuk lagu aktif saat lagu berganti (`imageLoader.enqueue`, tanpa unduhan di luar lagu aktif) + `placeholderMemoryCacheKey` dari thumbnail di `ArtworkView` layar penuh. |
| B9 | Sedang | Isi berkedip saat crossfade kapsul ↔ penuh | Dua lapis `Modifier.alpha` di komposisi (kapsul `1-2.5p`, penuh mulai 0.2) → layer offscreen besar dibuat ulang tiap frame. | `graphicsLayer { alpha = ... }` dengan lambda; kurva: kapsul 1→0 selesai di p=0.35, penuh 0→1 mulai di p=0.15. Fungsi murni + tes. |

Tidak diubah (di luar scope): tarik naik dari kapsul, efek layar mengecil (A2 FIX 4), isi kontrol.

**6.2 Arsitektur target** (agent boleh menyesuaikan nama, tidak boleh menyalahi prinsip)

```
Box(fillMaxSize, gestur drag HANYA bila isOpen)         // wadah tetap, tempat gestur
 └ Box(layout{ ukuran/posisi dari progress() }, clip, warna dasar)   // kartu
     ├ [bila fullComposed] Isi layar penuh — ukuran layar penuh tetap, graphicsLayer{alpha=fullAlpha(p)}
     │    └ GradientField (bitmap sinkron, crossfade, animasi hanya saat settled)
     └ [bila p < 1] Kapsul 48dp — graphicsLayer{alpha=miniAlpha(p)}
```
Fungsi murni yang **wajib ada dan dites**: `miniPlayerBottomMargin`, `dragToProgress(totalDragPx, screenHeightPx)`, `shouldDismiss(totalDragPx, velocityPxPerSec, screenHeightPx)`, `miniAlpha(p)`, `fullAlpha(p)`.

**6.3 Gerbang performa** (J7, build release, bila HP tersambung): buka/tutup 10×: frame patah ≤ 10%, **tanpa frame > 100 ms**, tidak lebih buruk dari angka "sebelum" P0. Scroll daftar dengan indikator putar aktif: selisih patah vs baseline ≤ 2 poin. Kalau gerbang gagal: matikan animasi gradien saat transisi, lapor. Kalau HP tidak tersambung: tulis **"tidak terukur"** dan jangan klaim.

### 7. Di luar scope
Fitur baru, perubahan pemutaran/data/DB, penghapusan sisa BPM/key, tema terang, font, tab bar yang mengecil saat scroll, ukuran baris lagu, ukuran chip crate, tarik naik dari kapsul.

### 8. Uji manual untuk Malik (APK 1.0.5 dipasang di atas yang lama)

1. Pindah Inbox → Queue → Library: **judul tidak loncat** (sama tinggi).
2. Inbox → masuk akun: Scan di atas Date, sama besar dan lurus; baris lagu pertama naik; tekan Scan: `Scanning…` muat penuh.
3. Queue: **Done dan Not done lebih kecil** (±40dp tinggi), muat satu baris, tetap berfungsi + Undo; kira-kira 3 baris lagu terlihat.
4. Putar lagu: kapsul dekat di atas tab bar; scroll mentok, baris terbawah terbaca penuh.
5. **Player fokus:** (a) ketuk kapsul: buka mulus, tanpa kilatan; (b) tarik turun **pelan sampai lewat setengah layar lalu lepas**: harus ikut jari dan menutup, tidak balik sendiri; (c) sentak cepat ke bawah: menutup; (d) tarik sedikit lalu lepas: kembali terbuka; (e) ganti lagu saat terbuka: warna latar berganti halus, tidak berkedip datar; (f) jeda/putar: artwork mengecil/membesar; (g) tombol Back menutup.
6. Scroll jauh: tombol Top lebih kecil dan berfungsi.
7. Library: All dan New Crate di kanan, tepat di bawah Date Added; buat beberapa crate: tetap bisa digeser, gear ada.
8. Hapus lagu dari Library / pindah dari Queue: snackbar Undo terlihat, tidak tertutup kapsul.
9. Data lama (track, crate, queue) utuh; notifikasi dan layar kunci tetap jalan.
10. Kalau masih terasa patah atau kedip: rekam layar (`adb shell screenrecord` atau bawaan Samsung) dan kirim ke gue.

### 9. Definition of Done
- [ ] P0: baseline tes, `git status`, bukti D1–D4 dan B1/B4/B6 tercatat; angka gfxinfo "sebelum" tercatat atau "tidak terukur".
- [ ] P1–P7 selesai; angka dp di kode cocok Bagian 3 dan 5; jumlah tes lulus tidak turun; `DesignTokensTest` hanya **ditambah**.
- [ ] B1–B9 tiap-tiapnya berstatus: diperbaiki + bukti, atau tidak terbukti + alasan.
- [ ] Tidak ada `ModalBottomSheet` aktif, `blur`, `RenderEffect`, AGSL; jalan di API 27.
- [ ] Tidak ada log sementara tersisa; tidak ada file BPM/key yang dihapus atau dibuat ulang; skema DB tidak berubah.
- [ ] `assembleRelease` lolos, `apksigner` lolos, APK terpasang di atas versi lama tanpa kehilangan data.
- [ ] Tidak ada klaim "terverifikasi di HP", "mulus", atau "tidak kedip" sebelum Malik konfirmasi.
