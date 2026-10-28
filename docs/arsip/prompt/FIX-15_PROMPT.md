# FIX 15 — Bulk select di Inbox (geser kiri → centang → pindah massal ke Queue)

> **Cara pakai:** taruh di `D:\08_VIBECODE_PROJECT\djlibandro\FIX-15_PROMPT.md` bersama `RENCANA_FITUR_BARU.md`. Perintah ke agent: *"Baca ACUAN.md dan RENCANA_FITUR_BARU.md, lalu kerjakan FIX-15_PROMPT.md."*
>
> **Dasar:** `djlibandro.zip` build 17 (1.2.2, Room v3). Nomor baris dari zip itu; **verifikasi dulu** (`view`/`git blame`) karena FIX 13/14 mengubah beberapa berkas. Gradle dan HP tidak dijalankan saat prompt ditulis. **HIPOTESIS** = buktikan sebelum kode.
>
> **Keputusan terkunci (jangan ditanya ulang):** K8 (geser kiri = centang, aksi massal lewat tombol, hanya Inbox), I5 (lagu tanpa link download tidak bisa dipilih), I7 (pilihan bertahan di layar akun yang sama), I13 (satu Undo mengembalikan tepat id yang dipindah). Tanpa perubahan skema Room.

## PROMPT

Tambahkan seleksi banyak lagu di layar daftar lagu Inbox (tampilan **All** dan tampilan per akun): geser baris ke kiri mencentang lagu; saat ada centang muncul bilah aksi dengan tombol **Move to Queue** dan **Clear**. Rilis **1.3.0** (`versionCode` = nilai saat ini + 1).

### 1. Aturan non-negotiable

- Ikuti `ACUAN.md` §3.1 (workflow 5-tahap) dan §13b. **Tanpa skema Room baru**, tanpa `fallbackToDestructiveMigration`.
- Dilarang `adb uninstall`, `pm uninstall`, `pm clear`, `run-as`, `git clean`. APK baru hanya `adb install -r` (tanpa `-d`), setelah `adb backup -f D:\08_VIBECODE_PROJECT\djlibandro\_uji_adb\fix15\cadangan_fix15.ab -noapk com.djlibandro` (Malik menyetujui di HP; ≤ 1 KB = "cadangan gagal", tulis di laporan, tetap boleh `install -r`).
- **TDD:** tes yang mereproduksi perilaku ditulis dulu dan **harus gagal**; tempel keluaran gagal lalu lulus.
- **Lingkup terkunci:** hanya berkas di §3. `Queue`/`Library`/pemutar tidak diubah. Temuan lain dicatat, tidak diperbaiki.
- Satu butir = satu commit `F15-Pn:`. Tanpa over-engineering (tanpa "pilih semua", tanpa seleksi di tab lain).
- **Semua berkas proyek tinggal di `D:\08_VIBECODE_PROJECT\djlibandro`** (kode, prompt, bukti uji, cadangan, aplikasi desktop di `desktop\`). Di awal sesi ini, tambahkan ke `.gitignore` (bila belum ada) baris: `/_uji_adb/`, `*.ab`, `/desktop/.venv/`, `/desktop/dist/`, `/desktop/build/`, `/desktop/evidence/`, `__pycache__/`; commit `F15-P0`. *Alasan:* berkas `.ab` memuat data HP dan bukti uji besar; jangan masuk git.\n- Semua keluaran disimpan sebagai berkas di `D:\08_VIBECODE_PROJECT\djlibandro\_uji_adb\fix15\<tanggal>\`. Tangkapan layar yang memuat bilah notifikasi/pesan HP **dilarang**; pakai `uiautomator dump`.
- Klaim "mulus/enak" butuh penilaian Malik = **PERLU MALIK**.

### 2. Fakta kode (zip build 17 (1.2.2, Room v3))

| Berkas:baris | Fakta |
|---|---|
| `ui/inbox/InboxViewModel.kt:177-181` | `fun moveToQueue(trackId: Long)` → `repository.updateTrackState(trackId, "queue")`; `:183-187` `undoMoveToQueue(trackId)` → `"inbox"`. |
| `data/repo/DjRepository.kt:139-141` | `updateTrackState(trackId, newState)` → `trackDao.updateTrackState(trackId, newState, System.currentTimeMillis())`. |
| `data/db/dao/TrackDao.kt:55-56` | `@Query("UPDATE tracks SET state = :newState, state_changed_at = :changedAt WHERE id = :id")` (tanpa penjaga status asal). |
| `ui/components/TrackRow.kt:81-91` | `TrackRow(trackWithLinks, isPlaying, onPlayPreviewClick, onDownloadLinkClick, onSocialLinkClick, modifier, isActive, sourceTitle, onExpandedChange)`. Dropdown link: `links.filter { it.category == "download" }` (`:101`). Klik badan baris membuka/menutup dropdown (cari `isExpanded` toggle ±`:124`). |
| `ui/inbox/InboxScreen.kt:405-413` | `LazyColumn` memakai `items(...)`; `TrackRow(` dipanggil di `:414`. `playerState` dibaca di `:411-412` (jangan menambah pembacaan state yang berubah tiap 250 ms di dalam `items`). |
| `ui/inbox/InboxScreen.kt:396-397` | daftar dibungkus `PullToRefreshBox`. Gestur geser horizontal pada baris belum dipakai di mana pun kecuali `NowPlayingSheet.kt` (`detectHorizontalDragGestures`). Tidak ada `HorizontalPager`. |
| `ui/components/` | tidak ada komponen seleksi/swipe. Toast dipakai saat pindah satu lagu (pola Undo yang sudah ada: cari pemanggil `undoMoveToQueue`). |
| `gradle/libs.versions.toml:6` | Compose BOM `2026.03.01`, Kotlin `2.3.20`, Room `2.7.2`, Paging `3.5.1`. |
| Batas SQLite | Android 8.1 (J7 Prime) memakai SQLite dengan batas **999 variabel** per pernyataan → `IN (:ids)` wajib dipecah (chunk ≤ 500). |

### 3. Paket kerja

#### P1 — Data: pindah massal (TDD)

Tes dulu, di `RoomDatabaseTest.kt`/berkas tes DAO yang ada (ikuti pola di sana):
- `updateTracksState_movesOnlyMatchingFromState` (id campur inbox/queue → hanya yang `inbox` berpindah, `state_changed_at` terisi).
- `updateTracksState_handlesMoreThan999Ids`: 1.200 id lolos tanpa `SQLiteException: too many SQL variables`.

Kode:
```kotlin
// TrackDao.kt — tambah setelah :56
@Query("UPDATE tracks SET state = :newState, state_changed_at = :changedAt WHERE id IN (:ids) AND state = :fromState")
suspend fun updateTracksState(ids: List<Long>, newState: String, fromState: String, changedAt: Long): Int

// DjRepository.kt — setelah updateTrackState (:139-141)
suspend fun updateTracksState(ids: Collection<Long>, newState: String, fromState: String): Int {
    val now = System.currentTimeMillis()
    var changed = 0
    ids.chunked(500).forEach { changed += trackDao.updateTracksState(it, newState, fromState, now) }
    return changed
}
```
Bila repositori punya pola transaksi (`withTransaction`), bungkus loop-nya; baca berkasnya dulu. Satu `now` untuk semua baris.

**Selesai bila:** dua tes gagal-lalu-lulus ditempel.

#### P2 — ViewModel (TDD)

Tes dulu (`InboxViewModelTest`): `toggleSelection` menambah/mengurangi id; `clearSelection` mengosongkan; `moveSelectedToQueue` memindahkan **tepat** id terpilih, mengosongkan seleksi, dan mengeluarkan hasil (jumlah dan daftar id) untuk Undo; `undoBulkMove(ids)` mengembalikan ke `inbox`; lagu tanpa link download **tidak** masuk seleksi (I5).

```kotlin
// InboxViewModel.kt
private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())
val selectedIds: StateFlow<Set<Long>> = _selectedIds.asStateFlow()

fun toggleSelection(trackId: Long, hasDownloadLink: Boolean): Boolean {   // false = ditolak (tanpa link)
    if (!hasDownloadLink && trackId !in _selectedIds.value) return false
    _selectedIds.update { if (trackId in it) it - trackId else it + trackId }
    return true
}
fun clearSelection() { _selectedIds.value = emptySet() }

/** hasil: id yang dipindah, untuk Undo */
suspend fun moveSelectedToQueue(): List<Long> {
    val ids = _selectedIds.value.toList()
    if (ids.isEmpty()) return emptyList()
    withContext(ioDispatcher) { repository.updateTracksState(ids, "queue", "inbox") }
    _selectedIds.value = emptySet()
    return ids
}
fun undoBulkMove(ids: List<Long>) { viewModelScope.launch(ioDispatcher) { repository.updateTracksState(ids, "inbox", "queue") } }
```
Gaya penamaan, `ioDispatcher`, dan cara memancarkan peristiwa Toast/Undo **mengikuti pola yang sudah ada** di berkas (baca dulu). Seleksi dibersihkan saat ViewModel keluar dari layar akun (I7): cari tempat layar akun ditutup (tombol kembali `NavButton`) dan panggil `clearSelection()` di sana.

**Selesai bila:** tes gagal-lalu-lulus; `git diff` hanya menyentuh `InboxViewModel` dan tesnya.

#### P3 — UI: geser kiri, centang, bilah aksi

1. **Komponen baru** `ui/components/SwipeSelectRow.kt`: membungkus konten baris dengan `SwipeToDismissBox` (Material 3 dari BOM; **verifikasi API ada** di versi ini, bila tidak, pakai `detectHorizontalDragGestures` dengan ambang ≈ 30% lebar):
```kotlin
@Composable
fun SwipeSelectRow(onSwipeSelect: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val state = rememberSwipeToDismissBoxState(confirmValueChange = { value ->
        if (value == SwipeToDismissBoxValue.EndToStart) onSwipeSelect()
        false   // baris selalu kembali ke posisi semula; yang berubah hanya status centang
    })
    SwipeToDismissBox(
        state = state, modifier = modifier,
        enableDismissFromStartToEnd = false,
        backgroundContent = { /* ikon centang di sisi kanan, warna MusicRed; token dari ui/theme */ },
        content = { content() }
    )
}
```
2. **`TrackRow`** (`TrackRow.kt:81-91`): tambah parameter bawaan `isSelected: Boolean = false`, `selectionActive: Boolean = false`, `onToggleSelect: (() -> Unit)? = null`. Saat `isSelected`: lencana centang di pojok artwork (`RowArtworkSize` 48dp) dan latar `SurfaceRaised`; **jangan** memakai merah+equalizer (itu penanda baris aktif). Saat `selectionActive`: ketuk badan baris **mengganti centang** (bukan membuka dropdown); tombol putar tetap memutar. Tambahkan `Modifier.semantics { selected = isSelected }` dan `contentDescription` yang memuat "Selected" agar bisa diuji lewat `uiautomator`.
3. **`InboxScreen`** (`:405-414`): bungkus `TrackRow` dengan `SwipeSelectRow`; `onSwipeSelect = { if (!viewModel.toggleSelection(id, hasDownloadLink)) Toast "No download link" }`. `hasDownloadLink = trackWithLinks.links.any { it.category == "download" }`. Kumpulkan `selectedIds` **di luar** `items`; di dalam `items` baca lewat `derivedStateOf` seperti pola `isCurrent`/`isPlaying` (hindari rekomposisi tiap tik pemutar).
4. **Bilah aksi** baru `ui/components/SelectionBar.kt`: pil di atas bar tab dan **di atas kapsul pemutar bila aktif** (baca `Navigation.kt:111-180` dan token tinggi di `ui/theme/` untuk padding bawah; ikuti pola kapsul, tanpa RenderEffect/blur). Isi: teks `N selected`, tombol **Move to Queue** (aksen `MusicRed`), tombol **Clear**. Hanya tampil bila `selectedIds` tidak kosong dan layar di dalam daftar lagu (bukan daftar akun).
5. **`moveSelectedToQueue`** dipanggil dari tombol; hasilnya memunculkan Toast "N moved to Queue" dengan Undo mengikuti pola `undoMoveToQueue` yang sudah ada.
6. **BackHandler:** bila seleksi tidak kosong, tombol kembali sistem menghapus seleksi lebih dulu.
7. Teks UI English (keputusan lama). Tanpa animasi baru selain default Material.

**Selesai bila:** build lolos; tes unit lulus; tidak ada pembacaan `playerState` baru di dalam `items`.

#### P4 — Validasi di HP (ADB)

Pakai `uiautomator dump` dan ketuk lewat pusat `bounds`; **koordinat hanya untuk `input swipe` geser** (dan gulir).
- [ ] Geser kiri baris yang punya link download (`input swipe` dari x≈85% ke x≈15% lebar, durasi 200 ms) → dump memuat node baris `selected="true"` dan bilah `1 selected`.
- [ ] Geser 3 baris lagi, ketuk satu baris terpilih → centang hilang (jadi 3). Ketuk **Move to Queue** → Inbox turun 3, Queue naik 3 (catat angka tab sebelum/sesudah).
- [ ] **Undo** mengembalikan tepat 3 lagu ke Inbox (judul sama).
- [ ] Geser baris **tanpa link** → tidak terpilih, Toast "No download link" (cari lewat filter `Has link` off).
- [ ] Ganti filter (`Has link`) dan scroll jauh → seleksi bertahan (I7).
- [ ] Tombol kembali sistem menghapus seleksi lebih dulu; tombol kembali berikutnya keluar layar akun.
- [ ] **Beban:** pilih ±50 lagu (geser berulang) lalu pindah; waktu aksi dicatat; tidak ada ANR/crash (`logcat -b crash` kosong).
- [ ] Putar lagu, lalu pilih beberapa lagu: pemutar tetap berjalan; bilah aksi tidak tertutup kapsul.
- [ ] Matriks tombol media singkat (5 kunci × 3 skenario) tidak crash; regresi gulir Inbox: `dumpsys gfxinfo` p95 sebelum/sesudah dicatat (tanpa target; hanya untuk jejak).

#### P5 — Rilis dan dokumen

`versionCode` = saat ini + 1, `versionName = "1.3.0"`; `.\gradlew.bat testDebugUnitTest` (jumlah dari keluaran asli), `assembleRelease`, `apksigner verify`, `aapt2 dump badging`; `install -r`. `ACUAN.md`: §1, §4 (fitur bulk select), §9 (keputusan K8/I5/I7), §11, §14.4 (butir uji manual baru); `docs/LOG-SESI.md` entri baru. Commit `F15-P5`.

### 4. DILARANG di FIX 15

Skema Room, seleksi di Queue/Library, "pilih semua", pengurutan ulang, mengubah perilaku `moveToQueue(trackId)` tunggal, mengubah pemutar atau `PlaybackService`, menyentuh jank/crossfade.

### 5. Laporan akhir (checklist, tanpa pembuka)

`[ ] Pn — status (LULUS / GAGAL / TIDAK TERBUKTI / PERLU MALIK) — alasan satu kalimat — jalur berkas bukti`. Lalu: diff `git show --stat` tiap commit, tabel P4 (dengan angka tab sebelum/sesudah), jumlah tes, `apksigner`, riwayat perintah adb (bukti tanpa `uninstall/pm clear/run-as`), `git status --short`. Temuan baru: `[area] → [repro] → [akar masalah] → [fix] → [bukti validasi]`, urut severity.

### 6. PERLU MALIK

- [ ] Rasa geser (ambang, kecepatan, tidak bentrok dengan gulir vertikal) dan tampilan centang/bilah aksi di J7.
- [ ] Bilah aksi tidak menutup kapsul pemutar / bar tab.
- [ ] Pilih banyak lagu di sesi nyata dan pindah ke Queue.

## Definition of Done

- [ ] Dua tes DAO dan tes ViewModel gagal-lalu-lulus ditempel; tes lama lulus.
- [ ] Geser kiri mencentang; tombol aksi memindahkan tepat yang dipilih; Undo tepat; lagu tanpa link ditolak.
- [ ] Tidak ada pembacaan `playerState` baru di dalam `items`.
- [ ] APK 1.3.0 terpasang (`install -r`), data utuh (Inbox/Queue/Library dicatat sebelum/sesudah).
- [ ] Dokumen diperbarui; tidak ada `uninstall`, `pm clear`, `run-as`.
