# Audit Tampilan Seluruh Aplikasi djlibandro

- **Tanggal:** 16 Desember 2026
- **Repo / HEAD:** `C:\08_VIBECODE_PROJECT\djlibandro` (`e8ea04b`, `main`)
- **Perangkat Uji:** Poco X8 Pro (`2511FPC34G`, serial `9XOJCIHAQGNBT8VW`), Android 16 (SDK 36), `1268x2756 px` pada `520 dpi` (`390.2 x 848.0 dp`), refresh rate hingga `120 Hz`
- **Build Terpasang:** `com.djlibandro` `versionName=1.6.2` (`versionCode=27`), data asli terpasang (Inbox All `1.769` trek: `pukimakssss's Likes` `1.163` trek, `Zaveino's Likes` `696` trek; Queue `1` trek; Library `0` trek; Download Crates `0`)
- **Cakupan:** Audit non-destruktif saja (tidak ada perubahan kode, instal ulang, hapus data, atau pemicuan aksi destruktif). Semua pengaturan HP dikembalikan ke nilai awal (`font_scale=1.1`, `ui_night_mode=2`, `navigation_mode=0`, `force_fsg_nav_bar=0`).

---

## 1. Inventaris Layar, Sheet, Dialog, dan Komponen Bersama

### 1.1 Layar Utama & Sekunder (Navigation 3 `NavDisplay` di `Navigation.kt`)

| Nama Layar | File Compose | Baris | Cara Membuka | Kompleksitas |
|---|---|---|---|---|
| App Shell & NavHost | `Navigation.kt` | 371 | Entry `MainActivity.kt` (66 baris) | Sedang (6 route, 3 tab, host `ExpandablePlayer`) |
| Inbox (Daftar Akun) | `ui/inbox/InboxScreen.kt` + `InboxAccountsView.kt` | 692 + 204 | Tab `Inbox` (default saat buka app) | Tinggi (accounts + drill-down + filter + Paging 3 + bulk selection) |
| Inbox (Daftar Lagu) | `ui/inbox/InboxScreen.kt` + `TrackRow.kt` | 692 + 462 | Ketuk akun / `All` di Inbox | Tinggi (1.163+ trek, segmented filter, date sheet, dropdown link, swipe select) |
| Queue | `ui/queue/QueueScreen.kt` + `QueueTrackRow.kt` | 404 + 566 | Tab `Queue` | Tinggi (shuffle, dropdown link, MyTag, Done/Not done, Add to Crate) |
| Library | `ui/library/LibraryScreen.kt` + `LibraryTrackRow.kt` + `CrateChipRow.kt` | 417 + 263 + 167 | Tab `Library` | Tinggi (search, sort dropdown, crate chip row, 5 dialog crate, MyTag) |
| Download Crates | `ui/crates/CratesScreen.kt` | 256 | Tombol `Crates` di kanan atas Queue | Sedang (NavBar, daftar crate / EmptyState, dialog buat crate) |
| Crate Detail | `ui/crates/CrateDetailScreen.kt` | 399 | Ketuk item crate di `CratesScreen` | Sedang (ekspor `.djcrate` via SAF, hapus crate, hapus trek, MyTag) |
| Sources | `ui/sources/SourcesScreen.kt` | 576 | Ikon `Sources` di kanan atas Inbox | Tinggi (toggle aktif sumber, hapus sumber, dialog tambah + resolve URL) |
| Settings | `ui/settings/SettingsScreen.kt` | 326 | Ikon gir `Settings` di kanan atas Sources | Rendah (toggle haptics, link Diagnostics, link HyperOS App Info, About) |
| Diagnostics | `ui/diagnostics/DiagnosticsScreen.kt` | 186 | Baris `Diagnostics & Crash Logs` di Settings | Rendah (viewer log monospace, `Copy All`, `Purge Logs`) |

### 1.2 Sheet, Dialog, dan Menu Kontekstual

| Komponen Overlay | File Compose | Baris | Cara Membuka |
|---|---|---|---|
| Date Filter Bottom Sheet + `DatePickerDialog` | `ui/inbox/DateFilterBottomSheet.kt` | 224 | Tombol `Date` di bar filter Inbox daftar lagu |
| MyTag Wizard Bottom Sheet | `ui/mytag/MyTagSheet.kt` + `TagSummaryRow.kt` | 1.016 + 74 | Ketuk `Add tags` / chip tag di `QueueTrackRow`, `LibraryTrackRow`, atau `CrateDetailScreen` |
| Add to Crate Selection Dialog | `ui/crates/AddToCrateDialog.kt` (`AddToCrateSelectionDialog`) | 218 | Ketuk ikon folder di `QueueTrackRow` saat sudah ada crate |
| Create Crate & Add Dialog | `ui/crates/AddToCrateDialog.kt` (`CreateCrateAndAddDialog`) | 218 | Ketuk ikon folder di `QueueTrackRow` saat belum ada crate (atau dari pilihan `+ New`) |
| Create Crate Dialog (Crates) | `ui/crates/CratesScreen.kt` (L201) | (di file) | Tombol `+` di kanan atas `CratesScreen` |
| Delete Crate Confirm Dialog | `ui/crates/CrateDetailScreen.kt` (L350) | (di file) | Ikon tempat sampah di kanan atas `CrateDetailScreen` |
| Library Crate Dialogs (5 dialog: Create, Rename, Delete, Manage, AddToCrate) | `ui/library/CrateDialogs.kt` | 500 | Chip `+ New Crate`, ikon Manage Crates, atau menu `MoreVert` di `LibraryTrackRow` |
| Library Sort Dropdown | `ui/library/LibraryScreen.kt` (L170) | (di file) | Ikon `Sort` di kanan atas `LibraryScreen` |
| Library Row Overflow Menu | `ui/library/LibraryTrackRow.kt` (L204) | (di file) | Ikon `MoreVert` di baris lagu Library |
| Add Source Dialog + Delete Source Dialog | `ui/sources/SourcesScreen.kt` (L267, L412) | (di file) | Tombol `+ Add` atau ikon tempat sampah di `SourcesScreen` |
| Full Player Download Links Menu | `ui/components/ExpandablePlayer.kt` (L762) | (di file) | Tombol unduh di Full Player saat trek punya lebih dari 1 link download |

### 1.3 Komponen Bersama (`ui/components/`)

| Komponen | File | Baris | Peran |
|---|---|---|---|
| `AppBottomBar` | `AppBottomBar.kt` | 139 | Tab bar 3 tab (`Inbox`, `Queue`, `Library`) + fade 30dp + inset nav bar |
| `ExpandablePlayer` + `MiniPlayer` + `MorphingArtwork` + `PlayerGeometry` + `DominantColors` + `GradientField` + `ElasticSliders` + `PlayerIconButton` | 8 file player | 2.426 total | Kapsul mini player mengambang 48dp yang meluas mulus ke Full Player layar penuh |
| `NavBar` + `LargeTitle` | `NavBar.kt` + `LargeTitle.kt` | 114 + 56 | Header ala Apple Music dengan judul besar yang kolaps saat scroll |
| `AppTextButton` / `HeaderPill` / `AppleMusicButton` | 3 file tombol | 128 + 55 + 94 | 3 gaya tombol berbeda (teks merah, pil tetap, kapsul penuh) |
| `SegmentedControl` | `SegmentedControl.kt` | 87 | Kontrol segmen 2 opsi (`All` / `Has link` dan jenis sumber) |
| `SelectionBar` + `SwipeSelectRow` | `SelectionBar.kt` + `SwipeSelectRow.kt` | 135 + 153 | Bar aksi bulk mengambang + gestur geser kanan-ke-kiri untuk memilih lagu |
| `ArtworkView` + `AudioActivityIndicator` | `ArtworkView.kt` + `AudioActivityIndicator.kt` | 97 + 95 | Thumbnail Coil dengan border tipis + equalizer 5 batang animasi |
| `LinkStatusInline` | `LinkStatusInline.kt` | 203 | Indikator dot warna status link (`1 link`, `Checking...`, `Can't verify`, `No link`) |
| `EmptyState` + `BackToTopButton` | `EmptyState.kt` + `BackToTopButton.kt` | 88 + 75 | Tampilan kosong standar + tombol mengambang `^ Top` |

---

## 2. Katalog Screenshot & Kombinasi yang Dilewati

Total **43 screenshot** tersimpan di `docs/uji/poco-x8-pro/ui_audit/`:

| Folder | Berkas Screenshot |
|---|---|
| `01_inbox/` | [01_accounts_normal.png](01_inbox/01_accounts_normal.png), [01_inbox_accounts_dark_f11_3btn.png](01_inbox/01_inbox_accounts_dark_f11_3btn.png), [02_tracks_normal.png](01_inbox/02_tracks_normal.png), [03_tracks_scrolled.png](01_inbox/03_tracks_scrolled.png), [04_tracks_has_link.png](01_inbox/04_tracks_has_link.png), [05_date_filter_sheet.png](01_inbox/05_date_filter_sheet.png), [06_track_links_expanded.png](01_inbox/06_track_links_expanded.png), [07_selection_mode.png](01_inbox/07_selection_mode.png) |
| `02_queue/` | [01_queue_normal.png](02_queue/01_queue_normal.png), [02_queue_links_expanded.png](02_queue/02_queue_links_expanded.png), [03_mytag_sheet.png](02_queue/03_mytag_sheet.png), [04_add_to_crate_dialog.png](02_queue/04_add_to_crate_dialog.png) |
| `03_library/` | [01_library_normal.png](03_library/01_library_normal.png), [02_library_search_open.png](03_library/02_library_search_open.png), [03_library_search_empty.png](03_library/03_library_search_empty.png), [04_library_sort_menu.png](03_library/04_library_sort_menu.png), [05_library_new_crate_dialog.png](03_library/05_library_new_crate_dialog.png) |
| `04_crates/` | [01_crates_normal.png](04_crates/01_crates_normal.png) |
| `06_sources/` | [01_sources_normal.png](06_sources/01_sources_normal.png), [02_add_source_dialog.png](06_sources/02_add_source_dialog.png) |
| `07_settings/` | [01_settings_normal.png](07_settings/01_settings_normal.png) |
| `08_diagnostics/` | [01_diagnostics_normal.png](08_diagnostics/01_diagnostics_normal.png) |
| `09_player/` | [01_mini_player_inbox.png](09_player/01_mini_player_inbox.png), [02_full_player_shuffle_off.png](09_player/02_full_player_shuffle_off.png), [03_full_player_shuffle_on.png](09_player/03_full_player_shuffle_on.png), [04_full_player_paused.png](09_player/04_full_player_paused.png), [05_mini_player_queue.png](09_player/05_mini_player_queue.png), [06_mini_player_library.png](09_player/06_mini_player_library.png) |
| `10_variants/light/` | [01_inbox_light.png](10_variants/light/01_inbox_light.png), [02_queue_light.png](10_variants/light/02_queue_light.png), [03_library_light.png](10_variants/light/03_library_light.png), [04_full_player_light.png](10_variants/light/04_full_player_light.png) |
| `10_variants/font13/` | [01_inbox_f13.png](10_variants/font13/01_inbox_f13.png), [03_queue_f13.png](10_variants/font13/03_queue_f13.png), [04_mytag_sheet_f13.png](10_variants/font13/04_mytag_sheet_f13.png), [05_library_f13.png](10_variants/font13/05_library_f13.png), [06_sources_f13.png](10_variants/font13/06_sources_f13.png), [07_settings_f13.png](10_variants/font13/07_settings_f13.png), [08_diagnostics_f13.png](10_variants/font13/08_diagnostics_f13.png), [09_full_player_f13.png](10_variants/font13/09_full_player_f13.png) |
| `10_variants/gesture/` | [01_inbox_gesture.png](10_variants/gesture/01_inbox_gesture.png), [02_queue_gesture.png](10_variants/gesture/02_queue_gesture.png), [03_full_player_gesture.png](10_variants/gesture/03_full_player_gesture.png) |

### Kombinasi yang Dilewati (dan Alasan)

| Kombinasi | Alasan Dilewati |
|---|---|
| `CrateDetailScreen` (semua varian) | Daftar Download Crates di perangkat saat ini kosong (`0` crate); membuat crate baru akan mengubah data database. Diaudit dari kode (`CrateDetailScreen.kt`). |
| `Library` terisi banyak lagu, `ManageCratesDialog`, `RenameCrateDialog`, `DeleteCrateDialog`, `LibraryTrackRow` menu | Tab Library kosong (`0` trek) dan belum ada crate; memindahkan lagu dari Queue akan mengubah data. Diaudit dari kode. |
| `Queue` keadaan kosong & daftar panjang | Queue berisi tepat `1` trek; menandai Done / Not done akan mengubah data. |
| `Inbox` scanning aktif / error scan / kosong | Memicu `Scan` atau menghapus sumber akan mengubah data database. |
| `Sources`, `Settings`, `Diagnostics`, `Crates` dalam mode terang & nav gesture | Aplikasi mengunci tema gelap mutlak (`Theme.kt` L35) sehingga mode terang identik di seluruh layar (sudah terverifikasi di 4 layar utama). Nav gesture sudah terverifikasi di Inbox, Queue, dan Full Player. |

---

## 3. Hierarki & Ukuran (`uiautomator dump`)

Konversi Poco X8 Pro: `520 dpi` = `3.25 px/dp` (`1268 px = 390.2 dp`, `2756 px = 848.0 dp`).

### 3.1 Area Sentuh `< 48dp` yang Terukur dari XML Dump

| Layar | Elemen | Ukuran Terukur (dp) | Penyebab di Kode |
|---|---|---|---|
| Inbox (Akun) | Tombol ikon `Sources` | `45.5 x 45.5 dp` | `Modifier.size(44.dp)` di `InboxScreen.kt` (keputusan sadar `ACUAN.md` §10) |
| Inbox (Akun & Lagu) | Tombol teks `Scan` | `48.0 x 45.8 dp` | `AppTextButton` memakai `TextButtonMinHeight = 44.dp` |
| Inbox (Daftar Lagu) | Segmented Control (`All` / `Has link`) | tinggi `32.0 dp` | `SegmentedHeight = 32.dp` tetap (`SegmentedControl.kt` L50) |
| Inbox (Daftar Lagu) | Indikator `1 link` / `Expand links` | `52.0 x 43.7 dp` | Area klik inline link memakai minHeight ~44dp |
| Inbox (Mode Pilih) | `SelectionBar` tombol `Clear` & `Move to Queue` | tinggi `36.0 dp` | `minHeight = 36.dp` & `height(36.dp)` (`SelectionBar.kt` L96, L112) |
| Queue | Tombol teks `Crates` | `51.7 x 45.8 dp` | `AppTextButton` memakai `TextButtonMinHeight = 44.dp` |
| Queue | Tombol `Add tags` | `50.5 x 43.7 dp` | Area klik `TagSummaryRow` ~44dp |
| Queue | Tombol pil `Done`, `Not done`, ikon `Add to Crate` | tinggi `40.0 dp` (`40 x 40 dp` untuk ikon folder) | `HeaderPillHeight = 40.dp` tetap (`QueueTrackRow.kt`) |
| Library | Tombol `Search` & `Sort` | `44.0 x 48.0 dp` | `Modifier.size(44.dp)` di `LibraryScreen.kt` L146, L160 |
| Crates | Tombol `+` (New crate) | `44.0 x 44.0 dp` | `Modifier.size(44.dp)` di `CratesScreen.kt` L101 |

### 3.2 Teks Terpotong, Tumpang Tindih, Kontras Rendah, & Kebocoran Hierarki

1. **Tumpang tindih & patah vertikal di `DiagnosticsScreen`:** Pada `font_scale 1.0`, judul `Diagnostics` menempel langsung ke ikon `Copy All` dan label `Purge Logs` turun 2 baris (`[1022,212][1216,360]`). Pada `font_scale 1.3`, `Purge Logs` pecah menjadi **5 baris vertikal** (`Pu / rg / e / Lo / gs`).
2. **Teks terpotong vertikal di `MiniPlayer` pada `font_scale 1.3`:** Tinggi kapsul dikunci `height(48.dp)` (`MiniPlayer.kt` L73), sehingga baris artis (`LÉO DPL`, 13sp x 1.3) menabrak tepi bawah kapsul.
3. **Baris akun terhimpit di `InboxAccountsView` pada `font_scale 1.3`:** Tinggi baris dikunci `height(52.dp)` (`InboxAccountsView.kt` L140) padahal memuat judul `20sp` + subjudul `12sp`, sehingga teks subjudul menempel langsung ke garis hairline bawah.
4. **Fade marquee memudarkan huruf pertama teks pendek di `Full Player`:** Masker gradien 32dp di kiri/kanan (`ExpandablePlayer.kt`) tetap aktif meskipun nama artis (`LÉO DPL`) pendek dan tidak bergulir, membuat huruf `L` tampak pudar.
5. **Kontras rendah di `Full Player` & label sekunder:** Stempel waktu `00:10` / `-04:16` dan ikon volume (`TextSecondary`/`PlayerTranslucent`) di atas gradien emas/zaitun redup memiliki kontras rendah. Di `InboxAccountsView`, ikon chevron `StrokeGray` (`#464549`) di atas `BgBlack` (`#000000`) memiliki kontras sangat rendah (~2.1:1).
6. **Kebocoran pohon aksesibilitas pada `ExpandablePlayer`:** Saat Full Player terbuka 100%, seluruh node layar belakang (`Sources`, `Scan`, `All`, `pukimakssss's Likes`, 3 tab bawah) tetap muncul di `uiautomator dump` (`09_player__02_full_player_shuffle_off.xml`), sehingga pengguna TalkBack masih bisa memfokuskan elemen tersembunyi di balik player.

---

## 4. Sistem Desain (Audit Kode)

### 4.1 Token Resmi vs Hardcode / Penyimpangan

| Kategori | Token Tersedia | Konsisten | Hardcode / Menyimpang Antar Layar |
|---|---|---|---|
| **Warna** (`Color.kt`, 44 baris) | 22 token (`BgBlack`, `SurfaceDark`, `SurfaceRaised`, `MusicRed`, `TextPrimary/Secondary/Tertiary`, `LinkAlive/Dead/Unverified/Checking`, dll) | Tema dasar gelap (`BgBlack` + `MusicRed`) konsisten di semua layar | 29 pemakaian `Color.White` / `Color.Black` langsung (terbanyak di `ExpandablePlayer.kt`, `MorphingArtwork.kt`, `TrackRow.kt`, `MyTagSheet.kt`). `SegmentedControl.kt` L31 menyalahgunakan `LinkDead` (`#636366`) sebagai warna thumb aktif. `Theme.kt` L4 mengimpor `isSystemInDarkTheme` yang tidak dipakai dan mengunci dark mode. |
| **Dimensi** (`Dimens.kt`, 35 baris) | 25 token (`NavBarHeight=44dp`, `LargeTitleRowHeight=52dp`, `RowArtworkSize=48dp`, `RowArtworkRadius=6dp`, `RowHorizontalPadding=16dp`, dll) | `TrackRow`, `QueueTrackRow`, `LibraryTrackRow` memakai token baris yang sama | `InboxAccountsView.kt` L142 memakai `padding(horizontal = 20.dp)` sedangkan `LargeTitle` & daftar lagu memakai `16.dp`. `CrateDetailScreen.kt` L73 memakai `RadiusArtworkMini` (`5.dp`) padahal baris lagu lain memakai `RowArtworkRadius` (`6.dp`). `CrateChipRow.kt` L75-76 menaruh `.padding(vertical = 7.dp)` sebelum `.sizeIn(minHeight = 48.dp)`, membuat tinggi chip membengkak jadi `62.dp`. |
| **Tipografi** (`Type.kt`, 117 baris) | `DjlibandroTypography` (7 style M3) + 6 token FIX-6 (`LargeTitle`, `NavTitle`, `SectionTitle`, `RowTitle`, `RowSubtitle`, `NavButton`) | `LargeTitle`, `RowTitle`, `RowSubtitle` dipakai di 3 tab utama | Mayoritas layar sekunder (`SettingsScreen`, `DiagnosticsScreen`, `SourcesScreen`, `MyTagSheet`, `EmptyState`, `MiniPlayer`) menuliskan `fontSize = XX.sp` & `fontWeight` manual alih-alih memakai token `Type.kt`. |
| **Bentuk / Radius** (`Shape.kt`, 27 baris) | `RadiusSm (10dp)`, `RadiusMd (18dp)`, `RadiusLg (30dp)`, `RadiusPill`, `RadiusMiniPlayer (24dp)`, `RadiusArtworkRow (5dp)` | Kapsul mini player dan pil header konsisten | 25 pemakaian `RoundedCornerShape(...)` manual (`12.dp`, `8.dp`, `7.dp`, `10.dp`) di `MyTagSheet`, `TrackRow`, `QueueTrackRow`, `SegmentedControl`, `CrateDialogs`. **Kartu di `SettingsScreen` dan kotak log di `DiagnosticsScreen` bersudut tajam `0.dp`** tanpa clip radius sama sekali. |
| **Elevation / Shadow** | Tidak ada token elevation | Hampir seluruh UI flat (0dp) | Hanya `SelectionBar` (`shadow(8.dp)`) dan `ExpandablePlayer` / `MorphingArtwork` (dynamic shadow) yang memakai bayangan. |
| **Ikon** | Material Icons | Mayoritas `Icons.Outlined` (46) + `AutoMirrored.Outlined` (13) | Tercampur 5 keluarga ikon sekaligus: `Outlined` (46), `AutoMirrored.Outlined` (13), `Rounded` (13, khusus player & chevron Inbox), `Default`/Filled (12, termasuk `PlayArrow`/`Pause`/`Search`/`Close`/`KeyboardArrowUp`), `AutoMirrored.Filled` (2). |

### 4.2 Komponen yang Diduplikasi

1. **Baris Lagu (3 implementasi paralel):** `TrackRow.kt` (462 baris), `QueueTrackRow.kt` (566 baris), dan `LibraryTrackRow.kt` (263 baris) menduplikasi struktur dasar (Artwork 48dp + `AudioActivityIndicator` + state `RowPressed`/`ActiveRowTint` + judul/artis + divider hairline inset). `TrackRow` dan `QueueTrackRow` juga menduplikasi penuh blok `AnimatedVisibility` dropdown link download/sosial beserta konstanta `StatusAliveColor`..`StatusCheckingColor`.
2. **Header Layar (4 gaya berbeda):**
   - `Inbox`, `Queue`, `Library`: `NavBar` + `LargeTitle` (kolaps saat scroll)
   - `Crates`, `CrateDetail`: `NavBar` judul di tengah + `ArrowBack` putih + aksi kanan merah
   - `Sources`: `Row` kustom (`padding 8dp`), `ArrowBack` putih + judul kiri + gir putih + tombol pil merah penuh `+ Add`
   - `Settings`, `Diagnostics`: `Row` kustom (`padding 16dp`), `ArrowBack` putih + judul `22.sp` kiri (tanpa `NavBar` dan tanpa hairline)
3. **Tombol Aksi Utama (4 komponen/gaya):** `AppTextButton` (teks merah polos), `HeaderPill` (pil gelap fixed width), `AppleMusicButton` (kapsul lebar penuh 48dp), serta tombol pil merah penuh manual di `SourcesScreen`, `SelectionBar`, dan `MyTagSheet`.
4. **Dialog Crate (2 set terpisah):** `ui/crates/AddToCrateDialog.kt` + dialog inline di `CratesScreen.kt` (untuk Download Crates) terpisah dari `ui/library/CrateDialogs.kt` (5 dialog untuk Library Crates), dengan tata letak tombol dan padding yang berbeda.

---

## 5. Gerak (Animasi & Transisi)

### 5.1 Animasi yang Sudah Ada

| Area | Implementasi | Catatan |
|---|---|---|
| Mini Player ke Full Player | `ExpandablePlayer.kt` (`Animatable<Float>` 0..1, spring stiffness `438.65f` damping `1f`) + `MorphingArtwork.kt` + `GradientField.kt` (crossfade `300ms` + gerak titik lambat 20 detik) | Transisi utama paling matang; pembacaan progress di fase layout/draw (`graphicsLayer`) menghindari recomposition per frame. |
| Jeda Artwork Full Player | `animateDpAsState` (inset 0dp ke 48dp, `Spring.StiffnessLow`) + shadow elevation | Terverifikasi mulus di screenshot `09_player/04_full_player_paused.png`. |
| Slider Scrubber & Volume | `ElasticSliders.kt` (`animateDpAsState` tinggi track 7dp ke 17dp saat disentuh) | Responsif saat drag. |
| Tombol Player | `PlayerIconButton.kt` (`animateFloatAsState` skala 0.85 + `tween(200)` lingkaran pudar) | Tanpa ripple default. |
| Equalizer Lagu Aktif | `AudioActivityIndicator.kt` (`rememberInfiniteTransition`, `tween(1200)`) | 5 batang putih di atas artwork. |
| Swipe-to-Select Inbox | `SwipeSelectRow.kt` (`Animatable` offsetX + spring bounce-back) | Terverifikasi pada `01_inbox/07_selection_mode.png`. |
| SelectionBar & BackToTop & Search & Scan Banner & Link Dropdown | `AnimatedVisibility` (fade + slide/expand) di `InboxScreen`, `LibraryScreen`, `TrackRow`, `QueueTrackRow`, `BackToTopButton` | Berfungsi baik tanpa loncatan besar. |

### 5.2 Animasi yang Belum Ada / Terasa Patah

| Area | Kondisi Saat Ini | Dampak UX |
|---|---|---|
| Perpindahan antar tab (`Inbox` / `Queue` / `Library`) | `when (selectedTab)` langsung ganti tanpa `Crossfade` (`Navigation.kt` L222) | Terasa memotong keras (hard cut). |
| Transisi layar `NavDisplay` (push/pop ke `Sources`, `Settings`, `Diagnostics`, `Crates`, `CrateDetail`) | `NavDisplay` tidak menetapkan `transitionSpec` / `popTransitionSpec` (`Navigation.kt` L187) | Tidak ada transisi slide/fade konsisten saat masuk atau kembali dari layar sekunder. |
| Drill-down Inbox (`InboxAccountsView` ke daftar lagu) | Pergantian cabang `if (selectedAccount == null)` instan | Tidak ada kontinuitas spasial saat masuk ke akun atau kembali ke daftar akun. |
| `SegmentedControl` (`All` / `Has link`) | Latar thumb berpindah instan tanpa animasi geser (`SegmentedControl.kt` L58) | Terasa kaku dibanding kontrol iOS/Apple Music yang ditiru. |
| Perpindahan langkah di `MyTagSheet` | Pergantian konten langkah (`GENRE` / `ENERGY` / `VOCAL` / `STATUS` / `SUMMARY`) tanpa `AnimatedContent` | Perubahan kartu pertanyaan terasa melompat tiba-tiba. |
| MiniPlayer hilang saat masuk layar sekunder | `ExpandablePlayer` hanya dipasang di `HomeNavKey` (`Navigation.kt` L246) | Saat buka `Sources`/`Settings`/`Crates`, MiniPlayer menghilang mendadak meski audio tetap berputar. |

---

## 6. Perilaku yang Harus Tetap (Kontrak Fungsional)

| Layar / Komponen | Interaksi & Perilaku Wajib Dipertahankan |
|---|---|
| **Inbox (Akun)** | Ketuk `All` atau baris akun untuk drill-down; ketuk ikon `Sources` buka Sources; ketuk `Scan` mulai/batal scan inkremental resumable; judul besar kolaps ke `NavBar` saat scroll. |
| **Inbox (Daftar Lagu)** | Ketuk `< Inbox` atau Back hardware kembali ke daftar akun; segmen `All` / `Has link` (dan `Likes`/`Reposts`/`Uploads` jika multi-sumber); tombol `Date` buka `DateFilterBottomSheet` (`Today`, `7 days`, `30 days`, `Custom range`, `Clear`); ketuk baris atau tombol Play putar preview audio; ketuk area link ekspansi dropdown `DOWNLOAD LINKS` / `OTHER LINKS` dan validasi on-demand; ketuk link download buka browser & pindah ke Queue + snackbar Undo; geser End-to-Start pada lagu ber-link masuk mode seleksi (`SelectionBar` dengan `Clear` & `Move to Queue` + Undo single-step), geser lagu tanpa link tolak dengan Toast `"No download link"`; saat mode seleksi aktif, ketuk baris toggle pilihan dan Back hardware membersihkan seleksi terlebih dahulu; tombol `^ Top` muncul setelah scroll > 10 item. |
| **Queue** | Ketuk `Crates` buka `CratesScreen`; tombol `Shuffle` putar acak; ketuk `Add tags` / chip tag buka `MyTagSheet` (Back hardware tutup tanpa simpan); ketuk link ekspansi mirror download; tombol `Done` pindah ke Library (+ Undo); tombol `Not done` kembalikan ke Inbox (+ Undo); tombol folder `Add to Crate` buka dialog pilih/buat crate (tolak lagu tanpa link download). |
| **Library** | Ikon `Search` toggle kotak pencarian judul/artis; ikon `Sort` buka dropdown (`Date Added`, `Title`, `Artist`); `CrateChipRow` filter per crate + `+ New Crate` + Manage Crates (rename/delete, batas 40 karakter); ketuk baris putar lagu; ketuk chip tag buka `MyTagSheet`; menu `MoreVert` untuk tambah/atur crate & `Delete from Library` (kembali ke Inbox + Undo). |
| **Crates & Crate Detail** | Buat crate download baru (nama default + sanitasi karakter terlarang Windows, maks 80 karakter); ketuk crate buka detail; di detail: putar trek, edit MyTag, hapus trek dari crate (tanpa menghapus dari Queue), ekspor `.djcrate` JSON v1 via SAF `CreateDocument` (crate & lagu tetap utuh), hapus crate dengan dialog konfirmasi. |
| **Sources** | Toggle switch aktif/nonaktif sumber; tombol `+ Add` buka `AddSourceDialog` (resolve URL profil/playlist + pilih jenis sumber); ikon tempat sampah hapus sumber dengan konfirmasi; ikon gir buka `Settings`; tombol copy crash log jika ada. |
| **Settings & Diagnostics** | Toggle `Haptic Feedback` tersimpan ke DB; baris `Diagnostics & Crash Logs` buka `DiagnosticsScreen`; baris `Background Playback (HyperOS)` buka Android App Info; di Diagnostics: `Copy All` salin log ke clipboard + snackbar, `Purge Logs` hapus log lokal + snackbar. |
| **MiniPlayer & Full Player** | Ketuk kapsul buka Full Player; tombol Play/Pause & Next di kapsul; di Full Player: drag turun atau Back hardware tutup ke kapsul, Shuffle ON/OFF persisten, Prev/Play-Pause/Next, tombol Download buka link / dropdown mirror (pindah ke Queue jika dari Inbox), elastic scrubber & slider volume tersinkron dengan volume fisik; tombol media hardware `KEYCODE_MEDIA_NEXT`/`PREVIOUS` tetap jalan. |

---

## 7. Pengukuran Performa & Memori (Poco X8 Pro)

| Metrik | Hasil Terukur | Keterangan |
|---|---|---|
| **Cold Start** (`am force-stop` + `am start -W`, 3 run) | Run 1: `281 ms` (`WaitTime 283 ms`)<br>Run 2: `180 ms` (`WaitTime 185 ms`)<br>Run 3: `176 ms` (`WaitTime 177 ms`)<br>**Median: `180 ms`** | Cepat dan stabil untuk build rilis R8 + Baseline Profile. |
| **Memori (`dumpsys meminfo com.djlibandro`)** | **Total PSS: `62.2 MB`** (`62.235 KB`)<br>Total RSS: `213.9 MB` (`213.884 KB`)<br>Java Heap: `3.2 MB`, Native Heap: `14.7 MB`, Code: `15.4 MB`, Graphics: `8.9 MB`, Private Other: `12.1 MB`, System: `6.8 MB` | Sangat hemat memori untuk 1.769 lagu di Room + Coil + Media3. |
| **Jank / Scroll (`dumpsys gfxinfo com.djlibandro`)** | **Terblokir layar terkunci (`Total frames rendered: 0`)** | Saat batch `gfxinfo` dijalankan setelah pengambilan 43 screenshot, layar Poco X8 Pro sempat masuk timeout kunci (`mCurrentFocus=Window{... NotificationShade}`), sehingga input swipe tidak mencapai jendela app dan menghasilkan `0` frame. Data jank layar tidak dikarang; siap diukur ulang (~15 detik) begitu layar dibuka kuncinya. Layar lain selain Inbox (`Queue` 1 item, `Library` 0 item, `Sources` 2 item, `Crates` 0 item) memang tidak memiliki daftar panjang untuk digulir. |

---

## 8. Masalah Visual & Konsistensi Lintas Layar

### 8.1 Tabel Masalah Visual per Layar (Urut Keparahan)

| Keparahan | Layar | Area | Masalah | Bukti Screenshot |
|---|---|---|---|---|
| **Tinggi** | Diagnostics | Top Header | Pada font 1.0, judul `Diagnostics` menabrak ikon `Copy All` dan `Purge Logs` terpecah 2 baris; pada font 1.3, `Purge Logs` hancur vertikal menjadi 5 baris (`Pu/rg/e/Lo/gs`). | [01_diagnostics_normal.png](08_diagnostics/01_diagnostics_normal.png), [08_diagnostics_f13.png](10_variants/font13/08_diagnostics_f13.png) |
| **Tinggi** | MiniPlayer (Lintas Tab) | Kapsul 48dp | Pada font 1.3, tinggi kapsul yang dikunci `48.dp` memotong bagian bawah teks artis (`LÉO DPL`). | [01_inbox_f13.png](10_variants/font13/01_inbox_f13.png), [03_queue_f13.png](10_variants/font13/03_queue_f13.png), [05_library_f13.png](10_variants/font13/05_library_f13.png) |
| **Tinggi** | Full Player | Hierarki Aksesibilitas | Saat Full Player terbuka penuh, seluruh elemen layar belakang (`Inbox`, tab bar) tetap terekspos di pohon aksesibilitas (`uiautomator dump`), berisiko terfokus TalkBack. | Dump `09_player__02_full_player_shuffle_off.xml` |
| **Sedang** | Library | `CrateChipRow` | Chip `All` dan `+ New Crate` rata kanan (menyisakan ruang kosong besar di kiri) dan membengkak setinggi `62.dp` karena salah urutan modifier `.padding(vertical=7.dp)` sebelum `.sizeIn(minHeight=48.dp)`. | [01_library_normal.png](03_library/01_library_normal.png), [05_library_f13.png](10_variants/font13/05_library_f13.png) |
| **Sedang** | Inbox (Akun) | `AccountRow` | Tinggi baris dikunci `52.dp`; pada font 1.3 subjudul `All accounts and playlists` dan `Likes` menempel langsung ke hairline bawah tanpa ruang napas. | [01_inbox_f13.png](10_variants/font13/01_inbox_f13.png) |
| **Sedang** | Full Player | Judul & Artis Marquee | Masker fade tepi kiri 32dp selalu aktif sehingga memudarkan huruf pertama (`L` pada `LÉO DPL`, `P` pada `Prospa`) walau teks pendek dan tidak bergulir. | [02_full_player_shuffle_off.png](09_player/02_full_player_shuffle_off.png), [03_full_player_gesture.png](10_variants/gesture/03_full_player_gesture.png) |
| **Sedang** | Full Player | Timestamp & Volume | Warna abu redup (`00:10`, `-04:16`, ikon volume) di atas gradien cerah/zaitun memiliki kontras rendah. | [02_full_player_shuffle_off.png](09_player/02_full_player_shuffle_off.png), [09_full_player_f13.png](10_variants/font13/09_full_player_f13.png) |
| **Sedang** | MyTagSheet | Bahasa UI | Pencampuran bahasa Inggris (`GENRE`, `No`, `Yes`, `Back`, `Select Manually`) dan Indonesia (`Jangan menilai dari siapa penyanyinya...`, `Durasinya pendek atau berupa loop?`) dalam satu sheet. | [03_mytag_sheet.png](02_queue/03_mytag_sheet.png), [04_mytag_sheet_f13.png](10_variants/font13/04_mytag_sheet_f13.png) |
| **Sedang** | Queue / Add to Crate | Nama Default Crate | Nilai bawaan input nama crate tampil tanpa spasi (`Crate2026-12-16 20:10` alih-alih `Crate 2026-12-16 20:10`). | [04_add_to_crate_dialog.png](02_queue/04_add_to_crate_dialog.png) |
| **Sedang** | Sources | `AddSourceDialog` & Metadata | Tombol `Resolve` (pil merah) bertumpuk vertikal di atas `Cancel` (teks) meninggalkan ruang kosong janggal di kiri; pada font 1.3, teks `Scan: 10 Dec, 18:59` terpotong menjadi `Scan: 10 ...`. | [02_add_source_dialog.png](06_sources/02_add_source_dialog.png), [06_sources_f13.png](10_variants/font13/06_sources_f13.png) |
| **Sedang** | Inbox / Queue / SelectionBar | Area Sentuh `< 48dp` | `SegmentedControl` tinggi `32dp`, tombol `SelectionBar` tinggi `36dp`, tombol pil Queue (`Done`/`Not done`/folder) tinggi `40dp`, dan tombol ikon header `44dp`. | [02_tracks_normal.png](01_inbox/02_tracks_normal.png), [07_selection_mode.png](01_inbox/07_selection_mode.png), [01_queue_normal.png](02_queue/01_queue_normal.png) |
| **Rendah** | Settings & Diagnostics | Wadah Kartu / Kotak Log | Permukaan `SurfaceDark` bersudut tajam `0.dp`, tidak serasi dengan radius membulat (`10dp`/`12dp`/`18dp`) di seluruh layar lain. | [01_settings_normal.png](07_settings/01_settings_normal.png), [01_diagnostics_normal.png](08_diagnostics/01_diagnostics_normal.png) |
| **Rendah** | Library | Kotak Pencarian | Kotak `Search by title or artist...` muncul di atas `LargeTitle("Library")`, mendorong judul besar ke bawah. | [02_library_search_open.png](03_library/02_library_search_open.png) |
| **Rendah** | Inbox (Akun) | Chevron Kanan | Ikon chevron `StrokeGray` (`#464549`) di atas `BgBlack` sangat samar (~2.1:1) dan padding horizontal baris `20dp` berbeda dari `LargeTitle` (`16dp`). | [01_accounts_normal.png](01_inbox/01_accounts_normal.png) |
| **Rendah** | Layar Sekunder | Kontinuitas MiniPlayer | MiniPlayer hilang saat masuk ke `Sources`, `Settings`, `Diagnostics`, atau `Crates` karena hanya dipasang di `HomeNavKey`. | [01_sources_normal.png](06_sources/01_sources_normal.png), [01_crates_normal.png](04_crates/01_crates_normal.png) |

### 8.2 Konsistensi Lintas Layar

1. **Header & Navigasi:** Terdapat **4 pola header berbeda** di 8 layar (`NavBar + LargeTitle` di 3 tab utama, `NavBar` judul tengah di `Crates`/`CrateDetail`, `Row` kustom padding 8dp di `Sources`, dan `Row` kustom padding 16dp judul `22sp` di `Settings`/`Diagnostics`). Ikon kembali juga berbeda gaya: chevron merah `< Inbox` di drill-down Inbox vs panah putih `<-` di layar sekunder.
2. **Gaya Tombol Aksi Utama:** Aksi tambah/utama tidak seragam: teks merah polos (`Scan`, `Crates`), ikon merah polos (`+` di Crates), pil merah penuh besar (`+ Add` di Sources), pil gelap teks merah (`Done` di Queue), dan kapsul penuh (`AppleMusicButton`).
3. **Spacing & Radius:** Padding horizontal bergeser antara `16dp` (mayoritas), `20dp` (`InboxAccountsView`), dan `8dp` (`Sources` header). Sudut permukaan melompat dari `0dp` (`Settings`, `Diagnostics`), `5dp` (`CrateDetailScreen` artwork), `6dp` (`TrackRow` artwork), `8dp`/`10dp`/`12dp` (hardcoded di `MyTagSheet` & dropdown), hingga `62dp` oval di `CrateChipRow`.
4. **Tipografi:** 3 tab utama memakai token `Type.kt` (`LargeTitle`, `RowTitle`, `RowSubtitle`), sementara layar sekunder (`Sources`, `Settings`, `Diagnostics`, `MyTagSheet`) memakai angka `.sp` hardcode yang tidak terhubung ke skala `Type.kt`.
5. **Ikonografi:** 5 set ikon Material bercampur (`Outlined`, `AutoMirrored.Outlined`, `Rounded`, `Default`/Filled, `AutoMirrored.Filled`), dengan warna ikon header yang tidak konsisten (ikon `Settings` putih di `Sources`, sedangkan `Sources`/`Search`/`Sort`/`Add` merah di layar lain).
6. **Tema Gelap/Terang:** Aplikasi mengunci dark mode di `Theme.kt` dan `MainActivity.kt`. Pada mode terang sistem, seluruh layar dan bar sistem tetap gelap tanpa teks tak terbaca, sehingga konsisten secara fungsional tetapi tidak menyediakan mode terang.
