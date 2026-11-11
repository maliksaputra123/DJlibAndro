# BUKU CAKUPAN AUDIT (Coverage Ledger) - Siklus 4

Tanggal Pembaruan: 2026-11-11
Baseline Git: `ad68a5c` (`DOC-2`, `346`) -> `a4453fe` (`DOC-3`, `347`) -> `899b9d5` (`REL-1`, `347`) -> `9b1733f` (`DOC-4`, `349`) -> `296db60` (`AU-2`, `+1` `MyTagSheetRestorationTest.kt` = `350`) -> `0cfa595` (`AU-3`) -> `4e8645c` (`REL-2`, `350` file terlacak; tanpa file lock sementara `KUNCI_emulator-*.txt`).
Status: Reconciled terhadap kode aktual di disk pada Siklus 4 (`W8`/`W10`/pasca-review), menggantikan angka Siklus 3 yang sudah usang (`111`/`195`) dan menghapus semua nama kelas uji fiktif.

---

## 1. Ringkasan Kuantitatif Sumber Aktif di Disk

| Kategori | Jumlah File | Basis Perhitungan |
| --- | ---: | --- |
| Kotlin Produksi (`app/src/main/java/**/*.kt`) | 101 | Inventory langsung tree `app/src/main/java` |
| Android Manifest & Aturan Backup Produksi | 3 | `AndroidManifest.xml`, `backup_rules.xml`, `data_extraction_rules.xml` |
| Android Sumber Khusus Debug (`app/src/debug/**/*`) | 3 | `app/src/debug/AndroidManifest.xml`, `DatabaseSeeder.kt`, `EmulatorGuard.kt` |
| Android Resources (`app/src/main/res/**/*`) | 18 | `strings.xml` (`212` entries: `208` `<string>` + `4` `<plurals>`), `themes.xml`, `xml/*`, mipmap & drawable |
| Desktop Python Inti (`desktop/app/**/*.py`) | 6 | Inventory langsung `desktop/app` |
| Desktop Web UI (`desktop/web/*`) | 3 | `index.html`, `app.js`, `style.css` |
| Skrip Build & Utilitas (`scripts/**/*` + `desktop/*.ps1`) | 26 | `24` file di bawah `scripts/` + `desktop/build.ps1`, `desktop/package_portable.ps1` |
| JVM Unit Test (`app/src/test/java/**/*Test.kt`) | 56 | `56` kelas test (+ `FakeAudioPlayer.kt` helper & `sample.djcrate` fixture) = `409` kasus |
| Android Instrumented Test (`app/src/androidTest/java/**/*Test.kt`) | 9 | `9` kelas test Android (`26` kasus aktif di `AVD-J7` & `AVD-36`) |
| Desktop Python Unit/Seam Test (`desktop/tests/test_*.py`) | 6 | `6` modul `unittest` (`63` kasus: `62` lulus, `1` diskip kondisional `test_t5_tagged_if_available`) + `run_e2e_openall.py` + `5` fixture `.djcrate` |

Aturan Kejujuran:
- Seluruh kelas test yang disebut di dokumen ini ada secara nyata di `app/src/test`, `app/src/androidTest`, atau `desktop/tests`.
- Uji release fisik pada `PHY-J7` (`3300dae0968f937b`) ditandai `PENDING-PHY` (`C30`) selama perangkat fisik tidak tersambung.

---

## 2. Katalog Lengkap Kotlin Produksi (`app/src/main/java` - 101 File)

### 2.1 Root, Navigasi, Crash & Export (`7` file)

| File | Baris | Simbol Utama / Peran | Cakupan Test Terdekat | Catatan Review |
| --- | ---: | --- | --- | --- |
| `com/djlibandro/AppContainer.kt` | 82 | `interface AppContainer`, `DefaultAppContainer` DI manual (`OkHttpClient`, `AppDatabase`, `SoundCloudClient`, `DjRepository`, `AudioPreviewPlayer`, `StreamResolver`) | `AppContainerTest`, `VerticalSeamI1ToI8Test` | Satu sumber DI tanpa framework eksternal; aman dari siklus |
| `com/djlibandro/DjLibAndroApplication.kt` | 62 | `class DjLibAndroApplication`, uncaught crash handler & Coil `ImageLoaderFactory` | `CrashLoggerTest` | Menginisialisasi crash logger sebelum UI aktif; debug seeder terpisah |
| `com/djlibandro/MainActivity.kt` | 47 | `class MainActivity`, edge-to-edge system bars & Compose host | `MainScreenTest`, `VerticalSeamInstrumentedTest` | Menggunakan `DjLibAndroApplication.container`; minim logika UI |
| `com/djlibandro/Navigation.kt` | 359 | `MainNavigation`, Navigation3 back stack per tab, `ExpandablePlayer`, snackbar global, callback S11 & `CompositionLocalProvider` | `MainScreenTest`, `VerticalSeamInstrumentedTest`, `PageBoundaryPlaybackTest` | State backstack per-tab dijaga agar scroll tidak reset; `84455f6` menyambungkan callback error S11 |
| `com/djlibandro/NavigationKeys.kt` | 25 | `sealed interface AppNavKey` (`HomeNavKey`, `SourcesNavKey`, `CratesNavKey`, `CrateDetailNavKey`, `SettingsNavKey`, `DiagnosticsNavKey`) | `MainScreenTest` | Key Navigation3 tipe-aman dan ringkas |
| `com/djlibandro/crash/CrashLogger.kt` | 159 | `object CrashLogger`, penulisan & rotasi log crash maks `64 KB` ke `filesDir/crash` | `CrashLoggerTest` | Redaksi/rotasi berjalan; tetap perhatikan batas disk saat loop crash |
| `com/djlibandro/crate/DjCrateExporter.kt` | 157 | `DjCrateFile`, serialisasi JSON `.djcrate` skema v1 (format kontrak I9 Android-Desktop) | `DjCrateExporterTest`, `VerticalSeamI1ToI8Test` | Kontrak sinkron dengan `desktop/app/core/crate_file.py` |

### 2.2 Data Layer: Database, DAO, Entity, Links, Repo & SoundCloud (`27` file)

| File | Baris | Simbol Utama / Peran | Cakupan Test Terdekat | Catatan Review |
| --- | ---: | --- | --- | --- |
| `data/db/AppDatabase.kt` | 135 | `@Database` Room v5 (`8` entitas + `settings`), `MIGRATION_1_2`..`MIGRATION_4_5` | `RoomDatabaseTest`, `Migration1To2Test`, `Migration2To3Test`, `Migration3To4Test`, `Migration4To5Test` | Semua migrasi v1->v5 diuji per segmen dan via `v1.5.0 -> v1.6.0` |
| `data/db/LibraryQueryBuilder.kt` | 48 | `object LibraryQueryBuilder`, `escapeLikeToken`, SQL filter & sort terparameter | `LibraryQueryBuilderTest`, `PagingParityTest` | Escaping LIKE aman terhadap karakter `%`, `_`, `\` |
| `data/db/dao/CrateDao.kt` | 70 | `@Dao interface CrateDao`, CRUD crate & cross-ref urutan track | `RoomDatabaseTest`, `CratesViewModelTest` | Query terindeks pada `crateId` & `trackId` |
| `data/db/dao/DownloadCrateDao.kt` | 74 | `DownloadCrateWithCount`, `@Dao DownloadCrateDao` | `RoomDatabaseTest`, `DjCrateExporterTest` | Mengelompokkan link unduhan aktif untuk ekspor crate |
| `data/db/dao/LinkDao.kt` | 37 | `@Dao interface LinkDao`, status tautan (`alive`/`dead`/`blocked`/`error`/`unchecked`) | `RoomDatabaseTest`, `LinkStatusInlineTest`, `VerticalSeamI1ToI8Test` | Mendukung update status hasil `LinkValidator` |
| `data/db/dao/SettingsDao.kt` | 24 | `@Dao interface SettingsDao`, key-value preferensi (`haptics_enabled`, `client_id`) | `RoomDatabaseTest`, `VerticalSeamI1ToI8Test` | Sederhana; akses lewat `Flow` dan `suspend` |
| `data/db/dao/SourceDao.kt` | 64 | `@Dao interface SourceDao`, sumber SoundCloud & toggle aktif | `SourceDeletionTest`, `RoomDatabaseTest`, `SourcesViewModelResolveTest` | `deleteSourceWithOrphanCleanup` menjaga integritas FK |
| `data/db/dao/TrackDao.kt` | 267 | `@Dao interface TrackDao`, query state (`inbox`/`queue`/`library`), `PagingSource`, bulk updates | `PagingParityTest`, `LargeLibraryLoadTest`, `SourceDeletionTest`, `RoomDatabaseTest` | Mendukung paging & raw SQL terparameter lewat `LibraryQueryBuilder` |
| `data/db/entity/CrateEntity.kt` | 22 | `@Entity CrateEntity` | `RoomDatabaseTest`, `CratesViewModelTest` | Nama crate dikunci maks 40 karakter di UI/ViewModel |
| `data/db/entity/CrateTrackCrossRef.kt` | 39 | `@Entity CrateTrackCrossRef`, FK CASCADE ke `crates` & `tracks` | `RoomDatabaseTest` | Menjaga relasi many-to-many crate dan track |
| `data/db/entity/DownloadCrateEntity.kt` | 14 | `@Entity DownloadCrateEntity`, UUID unik | `RoomDatabaseTest`, `DjCrateExporterTest` | Entitas riwayat ekspor crate |
| `data/db/entity/DownloadCrateTrackCrossRef.kt` | 21 | `@Entity DownloadCrateTrackCrossRef` | `RoomDatabaseTest` | Relasi histori ekspor track |
| `data/db/entity/LinkEntity.kt` | 51 | `@Entity LinkEntity`, URL, kategori, `status`, `checkedAt`, `httpCode` | `RoomDatabaseTest`, `LinkValidatorTest`, `TrackWithLinksTest` | Menyimpan hasil validasi tautan |
| `data/db/entity/SettingEntity.kt` | 12 | `@Entity SettingEntity` | `RoomDatabaseTest` | Tabel pasangan `key`/`value` |
| `data/db/entity/SourceEntity.kt` | 41 | `@Entity SourceEntity`, `scId`, `isPlaylist`, `permalinkUrl` | `SourceDeletionTest`, `SoundCloudScannerTest` | Menyimpan akun/playlist sumber |
| `data/db/entity/TrackEntity.kt` | 82 | `@Entity TrackEntity`, metadata SoundCloud + field MyTag & `state` | `RoomDatabaseTest`, `TrackWithLinksTest`, `LargeLibraryLoadTest` | Skema inti untuk Inbox, Queue, dan Library |
| `data/db/entity/TrackSourceCrossRef.kt` | 40 | `@Entity TrackSourceCrossRef`, FK CASCADE | `SourceDeletionTest` | Menjaga pelacakan asal sumber saat satu akun dihapus |
| `data/db/entity/TrackWithLinks.kt` | 29 | `data class TrackWithLinks`, `isDownloadLinkActive` | `TrackWithLinksTest`, `LinkDisplayStateTest` | Agregasi track dan daftar link |
| `data/links/LinkExtractor.kt` | 175 | `class LinkExtractor`, regex URL, sanitasi tanda baca, klasifikasi link unduhan vs sosial | `LinkExtractorTest` | Memisahkan tautan download potensial dari profil/sosial |
| `data/links/LinkValidator.kt` | 541 | `class LinkValidator`, proteksi SSRF (`isBlockedIpLiteral`, `SafeDns`, non-redirect + revalidasi hop, wrap custom client DNS) | `LinkValidatorTest`, `LinkValidatorOfflineTest`, `LinkValidatorSecurityTest` | Diperkeras di W7 (`21e3781`) & `AU-1` (`84455f6`) terhadap DNS rebinding, custom-client DNS bypass, IP privat, dan skema non-HTTP(S) |
| `data/repo/DjRepository.kt` | 297 | `class DjRepository`, fasad transaksi DB Inbox/Queue/Library/Crates/Settings | `VerticalSeamI1ToI8Test`, `PagingParityTest`, `SourceDeletionTest`, `InboxViewModelTest`, `QueueViewModelTest`, `LibraryViewModelTest` | `CM-1` merapikan komentar usang tanpa mengubah logika transaksi |
| `data/soundcloud/ArtworkUtils.kt` | 25 | `toThumbnailUrl`, `toLargeArtworkUrl` regex varian ukuran artwork SoundCloud | `ArtworkUtilsTest` | Transformasi murni URL gambar SoundCloud |
| `data/soundcloud/SoundCloudClient.kt` | 333 | `class SoundCloudClient`, resolusi user/playlist/tracks + rotasi `client_id` + rate limit | `SoundCloudClientTest`, `SoundCloudClientRobustnessTest`, `SoundCloudFriendlyErrorTest`, `VerticalSeamI1ToI8Test` | Menggunakan `SoundCloudClient.friendlyError` dengan token terstruktur untuk ViewModel |
| `data/soundcloud/SoundCloudDto.kt` | 198 | `soundCloudJson`, `SafeResolveTrackListSerializer`, DTO JSON `kotlinx.serialization` | `SoundCloudClientTest`, `SoundCloudClientRobustnessTest` | `SafeResolveTrackListSerializer` tahan terhadap item playlist parsial/rusak |
| `data/soundcloud/SoundCloudScanner.kt` | 490 | `class SoundCloudScanner`, orkestrasi pemindaian bertahap sumber aktif & persistensi incremental | `SoundCloudScannerTest`, `SoundCloudScannerRobustnessTest`, `VerticalSeamI1ToI8Test` | Menggunakan `SoundCloudScanner.friendlyError`; progress state via `StateFlow` |
| `data/soundcloud/SoundCloudUrlHelper.kt` | 81 | `object SoundCloudUrlHelper`, `sanitizeUrl`, `isPersonalYouUrl`, normalisasi URL SoundCloud | `SoundCloudUrlHelperTest`, `SourcesViewModelResolveTest` | Menolak tautan `/you/` personal yang tidak bisa di-resolve publik |
| `data/soundcloud/StreamResolver.kt` | 114 | `class StreamResolver`, `StreamResolutionResult`, resolusi HLS/progressive stream | `StreamResolverTest`, `TrackPlaybackLauncherTest` | `CM-1` membersihkan komentar usang; caching + fallback aman |

### 2.3 MyTag & Audio Player / Service Layer (`10` file)

| File | Baris | Simbol Utama / Peran | Cakupan Test Terdekat | Catatan Review |
| --- | ---: | --- | --- | --- |
| `mytag/MyTagRules.kt` | 295 | `GenreRule`, wizard keputusan berbasis pertanyaan genre, `minYes` & fallback | `MyTagRulesTest`, `MyTagWizardStateTest` | Aturan domain DJ tanpa ketergantungan UI |
| `mytag/MyTagValues.kt` | 42 | `object MyTagValues`, konstanta `GENRES`, `ENERGIES`, `VOCALS`, `STATUSES` | `MyTagValuesTest` | Sumber daftar tag baku UI & filter |
| `mytag/TrackTags.kt` | 8 | `data class TrackTags` | `MyTagValuesTest` | Model nilai tag ringkas per track |
| `player/AudioPreviewPlayer.kt` | 412 | `AudioPlayer`, `AudioPreviewPlayer`, wrapper Media3 `ExoPlayer` + fallback progresif + lifecycle callbacks | `AudioPreviewPlayerTest`, `PlaybackControllerTest` | Mengelola `PlayerState`, play/pause, seek, error ramah pengguna, serta callback siap/error S11 (`84455f6`) |
| `player/DjForwardingPlayer.kt` | 69 | `class DjForwardingPlayer`, `ForwardingSimpleBasePlayer` untuk kontrol next/prev/shuffle di notifikasi | `PlaybackServiceControlsTest` | Sinkronisasi state shuffle ke sistem MediaSession |
| `player/PlaybackContext.kt` | 329 | `PlaybackContextType`, `PlaybackController`, antrean & reshuffle non-blocking di `Dispatchers.Default` + guard epoch | `PlaybackControllerTest`, `PageBoundaryPlaybackTest`, `PlaybackShuffleInstrumentedTest` | Diperbaiki pada W2 (`a89d4f6`) & `AU-1` (`84455f6`) dengan `stateEpoch`/`contextEpoch`/`shuffleEpoch` |
| `player/PlaybackOrder.kt` | 28 | `nextPlayIndex`, `previousPlayIndex` | `PlaybackOrderTest` | Perhitungan indeks murni & bebas mutasi |
| `player/PlaybackService.kt` | 151 | `class PlaybackService : MediaSessionService`, layanan foreground playback | `PlaybackServiceTest`, `PlaybackServiceControlsTest` | `AndroidManifest.xml` sudah `exported="false"` (`AU-BUILD-2`) |
| `player/ShuffleOrder.kt` | 306 | `class ShuffleOrder`, `PreparedBag`, Fisher-Yates bag anti-pengulangan berdekatan | `ShuffleOrderTest`, `PlaybackShuffleInstrumentedTest` | `next()` menjaga failure streak S11 (`84455f6`); `spreadArtists` memakai `LongArray` (`0cfa595`) |
| `player/TrackPlaybackLauncher.kt` | 82 | `class TrackPlaybackLauncher`, pembatalan job resolusi sebelumnya, auto-skip S11 & retry track error | `TrackPlaybackLauncherTest`, `PageBoundaryPlaybackTest` | Mencegah race condition, retry track error, dan menghentikan pemutaran pada gagal ke-3 (`84455f6`) |

### 2.4 UI Screens, ViewModels, Components & Theme (`57` file)

| File | Baris | Simbol Utama / Peran | Cakupan Test Terdekat | Catatan Review |
| --- | ---: | --- | --- | --- |
| `ui/DjViewModelFactory.kt` | 69 | `class DjViewModelFactory` | `DjViewModelFactoryTest` | Factory tanpa reflection untuk 5 ViewModel utama |
| `ui/components/AppBottomBar.kt` | 130 | `enum AppTab`, `AppBottomBar` | `MainScreenTest` | Bar navigasi 4 tab mengikuti token Apple Music gelap |
| `ui/components/AppTextButton.kt` | 128 | `AppTextButton`, tombol teks konsisten dengan touch target memadai | `DesignTokensTest`, `InboxRecompositionTest` | Menggunakan warna & tipografi tema |
| `ui/components/AppleMusicButton.kt` | 94 | `AppleMusicButton`, tombol kapsul aksen dengan animasi tekan | `DesignTokensTest` | Digunakan untuk aksi primer |
| `ui/components/ArtworkView.kt` | 97 | `ArtworkView`, loader Coil dengan placeholder gelap & corner radius token | `ArtworkUtilsTest`, `InboxRecompositionTest` | Menghindari flicker dengan ukuran request eksplisit |
| `ui/components/AudioActivityIndicator.kt` | 95 | `AudioActivityIndicator`, bar animasi equalizer responsif lifecycle `RESUMED` | `MainScreenTest` | Berhenti menganimasikan saat layar background untuk hemat baterai |
| `ui/components/BackToTopButton.kt` | 75 | `BackToTopButton` | `MainScreenTest` | Muncul kondisional saat list digulir jauh |
| `ui/components/ComposeDebugObserver.kt` | 9 | `LocalRecompositionObserver` | `InboxRecompositionTest` | CompositionLocal ringan (no-op di jalur produksi) |
| `ui/components/DominantColors.kt` | 202 | `object DominantColors`, `Lab`, `deltaECIE94` + LRU cache 30 item | `DominantColorsTest` | Ekstraksi palet warna artwork untuk latar gradien player |
| `ui/components/ElasticSliders.kt` | 280 | `ElasticPlaybackSlider`, slider elastis drag & scrub posisi lagu | `ElasticSlidersTest`, `PlayerGeometryTest` | Mengisolasi state scrub dari playback tick agar smooth |
| `ui/components/EmptyState.kt` | 88 | `EmptyState`, status kosong seragam untuk Inbox/Queue/Library/Crates | `MainScreenTest` | Semua copy dipindah ke `strings.xml` |
| `ui/components/ExpandablePlayer.kt` | 1022 | `ExpandablePlayer`, transisi morphing mini->full player, gradien, lyric/kontrol & download | `PlayerGeometryTest`, `PlayerTransitionMathTest`, `PlaybackShuffleInstrumentedTest` | File terbesar; layar interaktif penuh dengan sheet metadata & kontrol gesture |
| `ui/components/GradientField.kt` | 292 | `GradientPoint`, `ensureGradientColors`, `computeGradientPixels` | `GradientCrossfadeTest` | Perhitungan gradien berbiaya terukur & crossfade halus |
| `ui/components/HeaderPill.kt` | 55 | `HeaderPill` | `LargeTitleTest` | Pill header seragam lintas tab |
| `ui/components/LargeTitle.kt` | 56 | `LargeTitle`, `largeTitleCollapse` | `LargeTitleTest` | Animasi collapse judul gaya iOS |
| `ui/components/LinkStatusInline.kt` | 199 | `enum LinkDisplayState`, `linkDisplayState`, badge status inline link | `LinkDisplayStateTest`, `LinkStatusInlineTest`, `VerticalSeamI1ToI8Test` | Konsisten dengan warna status `ALIVE`/`DEAD`/`CHECKING` |
| `ui/components/ListInsets.kt` | 7 | `LocalListBottomInset`, `LocalHapticsEnabled` | `VerticalSeamInstrumentedTest` | Memberikan ruang bawah bagi `MiniPlayer` dan bar bawah |
| `ui/components/ListStateStore.kt` | 12 | `class ListStateStore<K>` | `ListStateStoreTest` | Menjaga `LazyListState` per kunci sub-filter |
| `ui/components/MiniPlayer.kt` | 190 | `MiniPlayer`, bilah pemutar mengambang bawah | `MainScreenTest`, `PlaybackShuffleInstrumentedTest` | Terkait langsung dengan `ExpandablePlayer` |
| `ui/components/MorphingArtwork.kt` | 116 | `artworkLargeRequest`, `MorphingArtwork` | `PlayerGeometryTest` | Menyelaraskan transisi gambar thumb ke artwork besar |
| `ui/components/NavBar.kt` | 114 | `NavBar` | `LargeTitleTest` | Top bar translucent dengan hairline divider |
| `ui/components/PlayerGeometry.kt` | 221 | `playerDownloadLinks`, `shouldMoveToQueueOnDownload`, `PlayerFrame` | `PlayerGeometryTest`, `PlayerTransitionMathTest` | Logika murni geometri dan perilaku tombol download |
| `ui/components/PlayerIconButton.kt` | 94 | `PlayerIconButton` | `PlayerGeometryTest` | Touch target min 48dp untuk kontrol media |
| `ui/components/SegmentedControl.kt` | 85 | `SegmentedControl` | `MainScreenTest` | Switch segmen filter Tracks vs Accounts / tag |
| `ui/components/SelectionBar.kt` | 135 | `SelectionBar` | `VerticalSeamInstrumentedTest` | Bar multi-seleksi mengambang di atas daftar |
| `ui/components/SwipeSelectRow.kt` | 153 | `SwipeSelectRow`, swipe horizontal dengan threshold & haptic opt-in | `SwipeSelectRowTest` | Mengisolasi modifier gesture dari sel konten |
| `ui/components/TrackRow.kt` | 458 | `TrackRow`, item standar Inbox/detail dengan artwork, judul, badge link & preview | `InboxRecompositionTest`, `SwipeSelectRowTest` | W1 meredam recomposition berlebih lewat lambda stabil & key |
| `ui/crates/AddToCrateDialog.kt` | 218 | `AddToCrateSelectionDialog`, `CreateCrateAndAddDialog` | `CratesViewModelTest`, `CrateNameLimitTest` | Batas 40 karakter nama crate diterapkan di dialog |
| `ui/crates/CrateDetailScreen.kt` | 400 | `CrateDetailScreen`, detail crate, sortir/hapus track, ekspor `.djcrate` | `CratesViewModelTest`, `DjCrateExporterTest` | Memicu Share Sheet Android untuk kontrak I9 |
| `ui/crates/CratesScreen.kt` | 257 | `CratesScreen`, daftar crate + jumlah track & stempel waktu | `CratesViewModelTest`, `MainScreenTest` | Menggunakan `pluralStringResource(R.plurals.track_count)` |
| `ui/crates/CratesViewModel.kt` | 184 | `class CratesViewModel`, CRUD crate, `exportCrateToFile`, retry S11 | `CratesViewModelTest`, `VerticalSeamI1ToI8Test` | Meneruskan error ramah ke UI lewat `strings.xml` & retry S11 (`84455f6`) |
| `ui/diagnostics/DiagnosticsScreen.kt` | 184 | `DiagnosticsScreen`, penampil crash log & tombol salin/bersihkan | `CrashLoggerTest`, `MainScreenTest` | Membantu debugging offline tanpa ADB |
| `ui/inbox/DateFilterBottomSheet.kt` | 224 | `DateFilterBottomSheet`, preset rentang tanggal + Material3 `DateRangePicker` | `InboxViewModelTest` | Sheet tanggal kustom untuk filter Inbox |
| `ui/inbox/InboxAccountsView.kt` | 204 | `InboxAccountsView`, tab Accounts di Inbox & pemindaian per sumber | `InboxViewModelTest`, `MainScreenTest` | Menampilkan status aktif dan jumlah track per akun |
| `ui/inbox/InboxModels.kt` | 137 | `sealed class DateFilter`, enum tab & model ringkasan Inbox | `InboxViewModelTest` | Model terstruktur untuk filter tanggal dan tab |
| `ui/inbox/InboxScreen.kt` | 692 | `InboxScreen`, daftar Inbox, filter, scan, multi-seleksi, Undo snackbar | `InboxRecompositionTest`, `VerticalSeamInstrumentedTest`, `InboxViewModelTest` | W6 memindahkan `coroutineScope` ke `InboxScreen` agar Undo bulk move tetap muncul saat list kosong |
| `ui/inbox/InboxViewModel.kt` | 346 | `class InboxViewModel`, filter, bulk move/delete + restore, pemindaian SC & retry S11 | `InboxViewModelTest`, `VerticalSeamI1ToI8Test` | Error jaringan terstruktur di W4 memakai resource ID lokal & retry S11 (`84455f6`) |
| `ui/library/CrateChipRow.kt` | 167 | `CrateChipRow`, deretan filter chip crate horizontal di Library | `LibraryViewModelTest` | Chip `All` plus crate pengguna |
| `ui/library/CrateDialogs.kt` | 500 | `CreateCrateDialog`, `RenameCrateDialog`, dialog tambah/kelola crate dari Library | `CrateNameLimitTest`, `LibraryViewModelTest` | Menjaga panjang nama & validasi kosong |
| `ui/library/CrateName.kt` | 12 | `CRATE_NAME_MAX_LENGTH = 40`, `capCrateName` | `CrateNameLimitTest` | Konstanta tunggal batas nama crate |
| `ui/library/LibraryScreen.kt` | 417 | `LibraryScreen`, `LazyPagingItems`, search bar, chip filter & MyTag | `PagingParityTest`, `LibraryViewModelTest`, `MainScreenTest` | Terintegrasi `Paging 3` untuk ribuan track tanpa lag |
| `ui/library/LibrarySortOrder.kt` | 10 | `enum class LibrarySortOrder` | `LibraryQueryBuilderTest`, `LibraryViewModelTest` | Enum opsi urutan Library dengan label `@StringRes` |
| `ui/library/LibraryTrackRow.kt` | 263 | `LibraryTrackRow`, tampilan tag ringkas & status link di Library | `TagSummaryRowTest`, `InboxRecompositionTest` | Dioptimalkan agar scroll panjang tetap hemat recomposition |
| `ui/library/LibraryViewModel.kt` | 321 | `class LibraryViewModel`, `pagedTracks` flow, search debounce, filter crate & MyTag | `LibraryViewModelTest`, `PagingParityTest`, `VerticalSeamI1ToI8Test` | W4 melokalisasi pesan error validasi link |
| `ui/mytag/MyTagSheet.kt` | 1016 | `MyTagSheet`, wizard 5 langkah via `rememberSaveable` + `StepTapDebouncer` + 48dp touch bounds | `MyTagWizardRapidTapTest`, `MyTagSheetRestorationTest`, `MyTagWizardStateTest`, `MyTagRulesTest` | Wizard rapid-tap aman dari double-submit & bounce; catatan teks bahasa wizard di `KM-01` |
| `ui/mytag/TagSummaryRow.kt` | 74 | `formatTagSummary`, `TagSummaryRow` | `TagSummaryRowTest` | Menampilkan ringkasan Genre, Energy, Vocal, Status secara ringkas |
| `ui/queue/QueueScreen.kt` | 404 | `QueueScreen`, antrean unduhan, validasi link, pill Shuffle >= 48dp, aksi MyTag & Archive | `QueueViewModelTest`, `VerticalSeamInstrumentedTest`, `PlaybackShuffleInstrumentedTest` | Menjalankan alur antrean menuju Library setelah tagged; ukuran sentuh pill Shuffle >= 48dp (`296db60`) |
| `ui/queue/QueueTrackRow.kt` | 562 | `QueueTrackRow`, kartu track Queue dengan daftar tautan & tombol status | `LinkStatusInlineTest`, `QueueViewModelTest` | Memisahkan state pengecekan link dari baris lain |
| `ui/queue/QueueViewModel.kt` | 259 | `class QueueViewModel`, operasi Queue -> Library, validasi tautan, MyTag & retry S11 | `QueueViewModelTest`, `VerticalSeamI1ToI8Test` | Pesan error resolusi stream terstruktur di W4 & retry track error (`84455f6`) |
| `ui/settings/SettingsScreen.kt` | 262 | `SettingsScreen`, Haptics toggle, Diagnostics link, versi aplikasi | `VerticalSeamInstrumentedTest` | W6 menambahkan `.verticalScroll` & `weight(1f)` agar aman di `fontScale=1.5f`; `CM-1` merapikan komentar |
| `ui/sources/SourcesScreen.kt` | 574 | `SourcesScreen`, kelola akun/playlist SoundCloud, resolve URL & tambah sumber | `SourcesViewModelResolveTest`, `MainScreenTest` | Menolak URL `/you/` & menuntun pengguna memperbaiki format |
| `ui/sources/SourcesViewModel.kt` | 146 | `SourceWithCount`, `SourcesViewModel` | `SourcesViewModelResolveTest`, `SourceDeletionTest`, `VerticalSeamI1ToI8Test` | Error resolusi memakai resource string di W4 |
| `ui/theme/Color.kt` | 44 | Palet gelap (`BgBlack`, `SurfaceDark`, `SurfaceRaised`, `SurfaceCard`, `LinkCheckingMuted`, `SegmentedTrack`, `EnergyCardSelectedBg`) | `DesignTokensTest` | Selaras dengan `docs/design/tokens.md`; nol warna hex hardcoded di UI (`296db60`) |
| `ui/theme/Dimens.kt` | 35 | Dimensi `ScreenHeaderHeight`, `HeaderPillHeight`, jarak standar | `DesignTokensTest` | Token layout baku |
| `ui/theme/Shape.kt` | 27 | `RadiusSm`, `RadiusMd`, `RadiusLg`, `RadiusPill` | `DesignTokensTest` | Konsistensi radius kartu & pill |
| `ui/theme/Theme.kt` | 58 | `DjlibandroTheme`, skema gelap tunggal | `DesignTokensTest` | Tidak menyediakan tema terang untuk menjaga kontras gelap DJ booth |
| `ui/theme/Type.kt` | 117 | `DjlibandroTypography`, skala `LargeTitle`, `NavTitle`, `SectionTitle` | `DesignTokensTest` | Mendukung dynamic font scaling |

---

## 3. Android Manifest, Backup Rules & Debug-Only Files (`6` File)

| File | Baris | Peran | Verifikasi / Status |
| --- | ---: | --- | --- |
| `app/src/main/AndroidManifest.xml` | 42 | Izin `INTERNET`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `POST_NOTIFICATIONS`; deklarasi `MainActivity` & `PlaybackService` (`android:exported="false"`) | Lulus lint & install/upgrade API 27 & API 36 (`AU-BUILD-2`) |
| `app/src/main/res/xml/backup_rules.xml` | 7 | Menyertakan `djlibandro.db`, `-wal`, dan `sharedpref` dalam Android Auto Backup (< API 31); mengecualikan hanya `djlibandro.db-shm` (`C36`) | Diperiksa manual W8 & pasca-review |
| `app/src/main/res/xml/data_extraction_rules.xml` | 15 | Aturan cloud-backup & device-transfer (>= API 31) menyertakan `djlibandro.db`, `-wal`, `sharedpref`; mengecualikan hanya `-shm` (`C36`) | Diperiksa manual W8 & pasca-review |
| `app/src/debug/AndroidManifest.xml` | 8 | Merge khusus varian debug | Tidak masuk ke build release |
| `app/src/debug/java/com/djlibandro/debug/DatabaseSeeder.kt` | - | Seeder skenario uji di build debug | `EmulatorGuardTest`; diverifikasi tidak masuk release DEX |
| `app/src/debug/java/com/djlibandro/debug/EmulatorGuard.kt` | - | Penanda pengaman saat berjalan di emulator pada varian debug | `EmulatorGuardTest`, `EmulatorGuardEmpiricalChallengeTest` |

---

## 4. Desktop Application: Python Core & Web UI (`9` File)

### 4.1 `desktop/app/**/*.py` (`6` File)

| File | Baris | Simbol / Peran | Cakupan Test Terdekat | Catatan Review |
| --- | ---: | --- | --- | --- |
| `desktop/app/__init__.py` | 2 | Penanda paket Python `desktop.app` | `test_api.py` | Kosong/minimal |
| `desktop/app/core/__init__.py` | 1 | Penanda paket `desktop.app.core` | `test_crate_file.py` | Kosong/minimal |
| `desktop/app/core/crate_file.py` | 300 | Parser & validator skema `.djcrate` (`parse_djcrate`, validasi URL & skema JSON) | `test_crate_file.py`, `test_security_w7.py`, `test_seams_i9_i10.py` | Menolak host non-HTTP(S) / IP berbahaya sebelum diteruskan ke UI & opener |
| `desktop/app/core/opener.py` | 106 | Peluncur link aman (`open_url` via Windows Shell / webbrowser dengan allowlist skema & proteksi argumen) | `test_opener.py`, `test_security_w7.py`, `test_seams_i9_i10.py` | Memblok skema `file://`, `javascript:`, `cmd:`, atau argumen injeksi |
| `desktop/app/core/store.py` | 294 | Penyimpanan lokal state crate/status unduhan JSON atomic write (`%LOCALAPPDATA%` / mode portabel) | `test_store.py`, `test_security_w7.py`, `test_seams_i9_i10.py` | Atomic write + toleransi file korup diperkeras di W7 |
| `desktop/app/main.py` | 448 | Host `pywebview`, API JS-Python (`Api`), CSP, penolakan dev tools & pengelola portabel | `test_api.py`, `test_security_w7.py`, `test_seams_i9_i10.py` | Seluruh endpoint API dipantau oleh `test_security_w7.py` & `test_seams_i9_i10.py` |

### 4.2 `desktop/web/*` (`3` File)

| File | Baris | Peran | Cakupan Test Terdekat | Catatan Review |
| --- | ---: | --- | --- | --- |
| `desktop/web/index.html` | 56 | Dokumen tunggal UI crate desktop dengan meta CSP | `test_security_w7.py`, `test_seams_i9_i10.py` | Audit statis K4 lulus |
| `desktop/web/app.js` | 723 | State UI, filter, progress download & pemanggilan `pywebview.api`; DOM rendering bebas `innerHTML` tidak aman | `test_security_w7.py`, `test_seams_i9_i10.py` | W7 menghilangkan sink XSS; `CM-1` merapikan komentar |
| `desktop/web/style.css` | 523 | Gaya gelap Apple-like selaras Android, perbaikan responsif lebar `800px` di W11 & `.crate-title` wrap (`296db60`) | `test_seams_i9_i10.py`, `test_security_w7.py`, `w11_ui_metrics.json` (`0` overflow di `800px`..`1440px`) | 1 catatan minor W11 (`sidebar` 232px sedikit di bawah 240px) dicatat di `METRICS.md` |

---

## 5. Skrip Build, Verifikasi & Utilitas (`26` File)

### 5.1 Skrip Aktif Inti & Build (`8` file)

| File | Peran | Status |
| --- | --- | --- |
| `desktop/build.ps1` | Membekukan DJ Crate Desktop via PyInstaller menjadi `desktop/dist/DJCrate/DJCrate.exe` | Aktif; dipakai memverifikasi build W11 |
| `desktop/package_portable.ps1` | Memaketkan folder portabel & zip rilis desktop | Aktif; dipakai di W11 & pasca `296db60` |
| `scripts/audit_f7_strings.py` | Audit kelengkapan terjemahan & hardcoded UI string Compose (`audit_f7_strings.py`) | Aktif; 0 pelanggaran pada `60` file Kotlin |
| `scripts/verify_cited_tests.py` | Memastikan seluruh nama kelas/metode uji, notasi paket-lengkap, dan `test_*.py` yang dikutip di 6 dokumen koordinasi/audit ada di disk | Aktif; diperbaiki di W6 & `296db60` |
| `scripts/verify_comment_only_diff.py` | Verifikasi red-green bahwa commit `CM-1` hanya mengubah komentar/whitespace | Aktif; baru ditambahkan di W9 |
| `scripts/clean_unused_strings.py` | Pemindai string resource yang tidak terpakai | Aktif (`212` entries aktif, `0` unused) |
| `scripts/desktop/Create-Shortcut.ps1` | Membuat shortcut desktop Windows untuk aplikasi portabel | Aktif |
| `scripts/ShuffleBenchmark.java` | Benchmark performa algoritma shuffle pada ribuan item | Aktif (referensi metrik shuffle JVM) |

### 5.2 Skrip Bantu ADB, Diagnostik & Dokumentasi (`18` file)

| File | Peran | Catatan / Keterbatasan |
| --- | --- | --- |
| `scripts/generate_verifications.py` | Pembantu generasi laporan verifikasi terstruktur | Utilitas Siklus sebelumnya |
| `scripts/inspect_j7_screen.py` | Dump hirarki layar `PHY-J7` / emulator via ADB | Utilitas inspeksi ADB |
| `scripts/j7_helper.py` | Helper koneksi & perintah ADB perangkat target | Utilitas ADB |
| `scripts/j7_backup_pre_upgrade.py` | Snapshot database pra-upgrade via ADB backup/`run-as` | Utilitas backup (butuh tap manual di fisik sesuai `X1`) |
| `scripts/j7_backup_and_verify.py` | Penarikan backup & cek integritas `PRAGMA` | Utilitas backup (`PENDING-PHY` untuk fisik) |
| `scripts/j7_backup_post_upgrade.py` | Penarikan backup pasca-upgrade | Utilitas backup (`PENDING-PHY` untuk fisik) |
| `scripts/j7_backup_final.py` | Snapshot backup akhir | Utilitas backup (`PENDING-PHY` untuk fisik) |
| `scripts/j7_scenarios_and_metrics.py` | Pelari skenario uji ADB & pencatat metrik | Utilitas skenario perangkat |
| `scripts/run_emulator_test.py` | Pembungkus jalankan instrumented test di emulator | Utilitas runner emulator |
| `scripts/test_links_extraction.py` | Skrip uji cepat ekstraksi URL deskripsi track | Eksplorasi/manual (`LinkExtractorTest` versi JUnit utama) |
| `scripts/test_soundcloud_m0.py` | Skrip uji manual endpoint SoundCloud publik | Tidak masuk suite Gradle/pytest; butuh jaringan publik |
| `scripts/uji_adb/assert_m1_handoff_authenticity.ps1` | Verifikasi keaslian bukti artefak ADB | Skrip audit ADB |
| `scripts/uji_adb/run_smoke_test.ps1` | Smoke test antarmuka dasar via ADB | Skrip uji ADB |
| `scripts/uji_adb/seed_data.ps1` | Injeksi data uji melalui debug app/ADB | Hanya untuk build debug |
| `scripts/uji_adb/test_b1_swipe.ps1` | Skenario swipe select baris via ADB input | Skrip uji ADB |
| `scripts/uji_adb/test_b2_wizard.ps1` | Skenario wizard MyTag via ADB input | Skrip uji ADB |
| `scripts/uji_adb/test_shuffle.ps1` | Skenario uji playback shuffle via ADB | Skrip uji ADB |
| `scripts/uji_adb/verify_f1_f2_avd.ps1` | Verifikasi F1/F2 di emulator | Skrip uji ADB |

---

## 6. Inventaris Resmi Suite Pengujian (`71` Modul Test)

### 6.1 JVM Unit Tests (`56` modul, `409` kasus - `app/src/test/java`)
`AppContainerTest`, `ArtworkUtilsTest`, `AudioPreviewPlayerTest`, `CrashLoggerTest`, `CrateNameLimitTest`, `CratesViewModelTest`, `DesignTokensTest`, `DjCrateExporterTest`, `DjViewModelFactoryTest`, `DominantColorsTest`, `ElasticSlidersTest`, `EmulatorGuardTest`, `GradientCrossfadeTest`, `InboxViewModelTest`, `LargeLibraryLoadTest`, `LibraryQueryBuilderTest`, `LibraryViewModelTest`, `LinkDisplayStateTest`, `LinkExtractorTest`, `LinkValidatorOfflineTest`, `LinkValidatorSecurityTest`, `LinkValidatorTest`, `ListStateStoreTest`, `Migration1To2Test`, `Migration2To3Test`, `Migration3To4Test`, `Migration4To5Test`, `MyTagRulesTest`, `MyTagValuesTest`, `MyTagWizardStateTest`, `OptimizationAssetsTest`, `PageBoundaryPlaybackTest`, `PagingParityTest`, `PlaybackControllerTest`, `PlaybackOrderTest`, `PlaybackServiceTest`, `QueueViewModelTest`, `RoomDatabaseTest`, `ShuffleOrderTest`, `SoundCloudClientRobustnessTest`, `SoundCloudClientTest`, `SoundCloudFriendlyErrorTest`, `SoundCloudScannerRobustnessTest`, `SoundCloudScannerTest`, `SoundCloudUrlHelperTest`, `SourceDeletionTest`, `SourcesViewModelResolveTest`, `StreamResolverTest`, `TagSummaryRowTest`, `TrackPlaybackLauncherTest`, `TrackWithLinksTest`, `VerticalSeamI1ToI8Test`, `PlayerGeometryTest`, `PlayerTransitionMathTest`, `LargeTitleTest`, `LinkStatusInlineTest`
(Helper non-test: `FakeAudioPlayer.kt`; fixture: `app/src/test/resources/golden/sample.djcrate`).

### 6.2 Android Instrumented Tests (`9` modul, `26` kasus aktif - `app/src/androidTest/java`)
`EmulatorGuardEmpiricalChallengeTest`, `InboxRecompositionTest`, `MainScreenTest`, `MyTagSheetRestorationTest`, `MyTagWizardRapidTapTest`, `PlaybackServiceControlsTest`, `PlaybackShuffleInstrumentedTest`, `SwipeSelectRowTest`, `VerticalSeamInstrumentedTest`.

### 6.3 Desktop Python Tests (`6` modul aktif `unittest` - `desktop/tests`)
`test_api.py`, `test_crate_file.py`, `test_opener.py`, `test_seams_i9_i10.py`, `test_security_w7.py`, `test_store.py` (`63` kasus: `62` lulus, `1` diskip kondisional `test_t5_tagged_if_available`).

---

## 7. Daftar Kesenjangan Cakupan & Jujur `PENDING-PHY`

1. UI screens skala besar tanpa unit-test UI Compose murni di JVM (`ExpandablePlayer.kt` 1022L, `MyTagSheet.kt` 1016L, `SourcesScreen.kt` 574L, `CrateDetailScreen.kt` 400L) mengandalkan matematika/helper murni yang teruji + `MyTagSheetRestorationTest`, `MyTagWizardRapidTapTest`, `VerticalSeamInstrumentedTest` & `MainScreenTest` di emulator.
2. Live network round-trip SoundCloud & Media3 release APK di perangkat fisik `PHY-J7` (`3300dae0968f937b`) belum dapat dijalankan karena perangkat tidak terpasang (`PENDING-PHY` sesuai aturan `C30`).
