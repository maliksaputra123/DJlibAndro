# FIX 17 — Crate download sementara + export berkas `.djcrate` (Room v4 → v5)

> **Cara pakai:** taruh di `D:\08_VIBECODE_PROJECT\djlibandro\FIX-17_PROMPT.md` bersama `RENCANA_FITUR_BARU.md`. Perintah: *"Baca ACUAN.md dan RENCANA_FITUR_BARU.md, lalu kerjakan FIX-17_PROMPT.md."*
>
> **Prasyarat:** FIX 16 terpasang (skema v4, kolom `tag_*` ada). **Spesifikasi berkas ada di `RENCANA_FITUR_BARU.md` §4 dan sudah dibekukan** — jangan mengubahnya; aplikasi desktop dikembangkan paralel terhadap spesifikasi itu.
>
> **Dasar:** `djlibandro.zip` build 17 (1.2.2, Room v3). Nomor baris dari zip itu; **verifikasi dulu**. Gradle dan HP tidak dijalankan saat prompt ditulis.
>
> **Keputusan terkunci:** K2 (file export, tanpa server), K7 (crate sementara, **terpisah** dari crate Library), K9 (tombol **Add to crate** per lagu di Queue), I5, I6, I8, I9 di `RENCANA_FITUR_BARU.md` §8.

## PROMPT

Tambahkan **crate download**: dari tab Queue, tiap lagu punya tombol **Add to crate**; crate dikelola di layar baru; tombol **Export** menulis berkas `.djcrate` (JSON, spesifikasi §4) lewat Storage Access Framework ke lokasi pilihan Malik. Crate download adalah tabel baru yang **tidak menyentuh** `crates`/`crate_tracks` (crate Library). Migrasi Room **v4 → v5**. Rilis **1.5.0** (`versionCode` = saat ini + 1).

### 1. Aturan non-negotiable

- `ACUAN.md` §3.1 dan §13b: **migrasi eksplisit** `MIGRATION_4_5`, `app/schemas/5.json` ikut commit, tanpa `fallbackToDestructiveMigration`.
- **Cadangan sebelum `install -r`:** `adb backup -f D:\08_VIBECODE_PROJECT\djlibandro\_uji_adb\fix17\cadangan_fix17.ab -noapk com.djlibandro` (≤ 1 KB = "cadangan gagal", tulis di laporan). Dilarang `adb uninstall`, `pm uninstall`, `pm clear`, `run-as`, `git clean`.
- **TDD** untuk migrasi, DAO, dan pembentuk JSON.
- **Izin:** **tidak menambah izin penyimpanan.** Gunakan `ActivityResultContracts.CreateDocument("application/json")` (SAF; minSdk 27 mendukung). Tidak ada FileProvider/`ACTION_SEND` (belum ada di kode; jangan ditambah).
- Lingkup: hanya berkas di §3. Tanpa sync, jaringan baru, atau "kirim" otomatis. Satu butir = satu commit `F17-Pn:`.
- Keluaran disimpan di `D:\08_VIBECODE_PROJECT\djlibandro\_uji_adb\fix17\<tanggal>\`. Tangkapan layar yang memuat notifikasi/pesan HP dilarang; pakai `uiautomator dump`.
- Penilaian rasa/tampilan = **PERLU MALIK**.

### 2. Fakta kode (zip build 17 (1.2.2, Room v3))

| Berkas:baris | Fakta |
|---|---|
| `data/db/entity/CrateEntity.kt` | `crates(id, name, created_at)`; `CrateTrackCrossRef.kt` `crate_tracks`. **Crate Library — jangan diubah.** |
| `data/db/AppDatabase.kt:22-33, 105` | daftar entitas dan `.addMigrations(...)`; setelah FIX 16: `version = 4`, `MIGRATION_3_4`. |
| `data/db/entity/LinkEntity.kt` | `links(id, track_id, url, kind, category, host, status, http_code, final_url, checked_at)`; `kind`: `download_button|buy_link|description`; `category`: `download|social`; indeks unik `(track_id, url)`. |
| `ui/components/TrackRow.kt:101` | `links.filter { it.category == "download" }` = daftar link dropdown → **definisi "link pertama" (I6)**. |
| `data/db/entity/TrackWithLinks.kt`, `TrackDao.kt:45` | relasi `TrackWithLinks`; `getTracksWithLinksByState(state)`. |
| `ui/queue/QueueTrackRow.kt:89-103` | baris Queue; `Done`/`Not done` sudah ada; setelah FIX 16 memuat `TagSummaryRow`. |
| `ui/queue/QueueScreen.kt:127-166` | `LazyColumn` + `QueueTrackRow(...)`; aksi `viewModel.markDone/markNotDone`. |
| `Navigation.kt` (Navigation 3: `entry<…NavKey>`) | cara menambah layar baru; baca pola `HomeNavKey` dan layar lain (mis. Sources) sebelum menambah `CrateNavKey`. |
| `ui/sources/SourcesScreen.kt` | pola layar sekunder + dialog tambah/hapus (nama, konfirmasi) — **ikuti pola dialog yang sama**. |
| Manifest | tidak ada `<provider>`; tidak ada izin penyimpanan. |

### 3. Paket kerja

#### P1 — Skema dan DAO (TDD)

Tes dulu: `Migration4To5Test` (pola `Migration2To3Test`): DB v4 dengan lagu bertag; setelah migrasi semua data lama utuh, dua tabel baru ada dan kosong. Tes DAO: buat crate; tambah lagu; **lagu yang sama tidak ganda** dalam satu crate; hapus crate menghapus entri tabel penghubungnya (cascade) **tanpa** menghapus lagu; hapus lagu dari tabel `tracks` menghapus entri crate-nya; ambil lagu crate dalam urutan ditambahkan; `crate_id` yang berbeda boleh memuat lagu yang sama.

```kotlin
// data/db/entity/DownloadCrateEntity.kt
@Entity(tableName = "download_crates", indices = [Index("uuid", unique = true)])
data class DownloadCrateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uuid: String,                                  // untuk berkas .djcrate (crate.id)
    val name: String,
    @ColumnInfo(name = "created_at") val createdAt: Long
)

// data/db/entity/DownloadCrateTrackCrossRef.kt
@Entity(
    tableName = "download_crate_tracks",
    primaryKeys = ["crate_id", "track_id"],
    foreignKeys = [
        ForeignKey(DownloadCrateEntity::class, ["id"], ["crate_id"], onDelete = ForeignKey.CASCADE),
        ForeignKey(TrackEntity::class, ["id"], ["track_id"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("track_id")]
)
data class DownloadCrateTrackCrossRef(
    @ColumnInfo(name = "crate_id") val crateId: Long,
    @ColumnInfo(name = "track_id") val trackId: Long,
    @ColumnInfo(name = "added_at") val addedAt: Long
)
```
Migrasi (SQL harus **persis** mengikuti `5.json` yang dihasilkan KSP; cocokkan dengan pola `MIGRATION_2_3` untuk indeks/FK dan tempel perbandingannya):
```kotlin
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS download_crates (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, uuid TEXT NOT NULL, name TEXT NOT NULL, created_at INTEGER NOT NULL)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_download_crates_uuid ON download_crates (uuid)")
        db.execSQL("CREATE TABLE IF NOT EXISTS download_crate_tracks (crate_id INTEGER NOT NULL, track_id INTEGER NOT NULL, added_at INTEGER NOT NULL, PRIMARY KEY(crate_id, track_id), FOREIGN KEY(crate_id) REFERENCES download_crates(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(track_id) REFERENCES tracks(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_download_crate_tracks_track_id ON download_crate_tracks (track_id)")
    }
}
// AppDatabase: entities += DownloadCrateEntity, DownloadCrateTrackCrossRef; version = 5; .addMigrations(..., MIGRATION_3_4, MIGRATION_4_5)
```
`DownloadCrateDao`: `insertCrate`, `deleteCrate(id)`, `getCratesWithCount(): Flow<List<…>>`, `addTrack(crateId, trackId, addedAt)` (`OnConflictStrategy.IGNORE`), `removeTrack`, `getCrateTracksWithLinks(crateId): Flow<List<TrackWithLinks>>` urut `added_at ASC`, `getCrateIdsForTrack(trackId)`. Pasang di `AppDatabase` dan `DjRepository`.

**Selesai bila:** tes migrasi dan DAO gagal-lalu-lulus; `5.json` dicommit; tes lama lulus; aktifkan `PRAGMA foreign_keys`: **cek** bagaimana FK dipakai di tabel lain (Room mengaktifkan FK otomatis); tempel bukti cascade di tes.

#### P2 — Pembentuk JSON `.djcrate` (TDD, Kotlin murni)

`com.djlibandro.crate.DjCrateExporter` (tanpa `android.*`, bisa diuji unit; JSON lewat `kotlinx.serialization` yang sudah dipakai proyek, **tanpa** pustaka baru). Tes dulu, termasuk **golden file** `src/test/resources/golden/sample.djcrate` yang cocok dengan spesifikasi §4:
- Urutan `tracks` = urutan ditambahkan.
- `link` = elemen pertama `links.filter { category == "download" }` (I6) dengan `url, kind, host, status`; `null` bila tidak ada.
- `tags` dari kolom `tag_*` (null tetap `null`; `status` bawaan `Untested`).
- `crate.id` = `uuid`; waktu ISO-8601 UTC (`createdAt`, `exportedAt`); `app.versionName` dari `BuildConfig`.
- Nama berkas: `<nama-crate>_<yyyyMMdd-HHmm>.djcrate`, karakter `\ / : * ? " < > |` → `_`; panjang ≤ 80.
- Karakter Unicode dan tanda kutip pada judul lolos benar; 1.000 lagu dibentuk < 1 dtk di JVM.

**Selesai bila:** semua tes gagal-lalu-lulus ditempel; `git diff` hanya `crate/` dan tesnya.

#### P3 — UI: Add to crate, layar Crate, Export

1. **Add to crate (Queue):** di `QueueTrackRow` tambah aksi **Add to crate** (teks atau ikon dengan `contentDescription = "Add to crate"`; **tanpa** mengubah tombol Done/Not done). Ketuk → bila tidak ada crate: dialog buat crate (nama bawaan `Crate yyyy-MM-dd HH:mm`, I9) lalu tambah; bila ada: sheet kecil memilih crate atau **New crate**. Lagu tanpa link download **tidak bisa ditambahkan** (Toast "No download link", I5). Lagu yang sudah ada di crate itu: Toast "Already in crate". Lencana kecil/teks pada baris menunjukkan jumlah crate yang memuat lagu bila > 0 (opsional, ikuti ruang yang ada).
2. **Layar Crate:** akses dari tab Queue (tombol kecil "Crates" di header Queue; ikuti tata letak header yang ada). Isi: daftar crate (nama, jumlah lagu, tanggal); ketuk crate → layar detail: daftar lagu (komponen baris sederhana memakai `ArtworkView`, judul, artis, `TagSummaryRow`, tombol hapus lagu dari crate), tombol **Export** dan **Delete crate** (dialog konfirmasi seperti `SourcesScreen`). Layar baru didaftarkan di `Navigation.kt` mengikuti pola layar lain; tombol kembali sistem berfungsi.
3. **Export:** tombol **Export** → `CreateDocument("application/json")` dengan nama bawaan dari P2 → tulis isi lewat `contentResolver.openOutputStream` di `Dispatchers.IO` → Toast "Exported N tracks". Crate dan lagu **tetap ada** (I8). Gagal (pengguna batal, ruang penuh): pesan ramah, tanpa crash; tidak ada berkas setengah jadi bila ditulis ulang.
4. UI English (keputusan lama); gelap; token `ui/theme`. Tanpa animasi baru.

**Selesai bila:** build lolos; tes unit lulus; `git diff` P3 hanya `ui/`, `Navigation.kt`, ViewModel baru/terkait.

#### P4 — Validasi di HP (ADB)

Ketuk lewat pusat `bounds`; koordinat hanya untuk gulir. Catat Inbox/Queue/Library sebelum/sesudah.
- [ ] `install -r` dari 1.4.0: **data utuh**, tag lama tetap, tanpa crash (`logcat -b crash` kosong).
- [ ] Add to crate pada 3 lagu Queue → layar Crate: crate berisi 3 lagu urut ditambahkan; lagu tanpa link ditolak.
- [ ] Tambah lagu yang sama lagi → "Already in crate".
- [ ] Hapus 1 lagu dari crate → 2; hapus crate → lagu **tetap** di Queue.
- [ ] **Export:** berkas tersimpan di Download (atau lokasi pilihan); tarik dengan `adb pull` → validasi: JSON valid, `format == "djcrate"`, `schemaVersion == 1`, jumlah dan urutan lagu benar, `link.url` = link pertama di dropdown lagu yang sama (cocokkan dua lagu), `tags` sama dengan yang tampil di HP. Simpan berkas sebagai `t4_sample.djcrate` di folder bukti (dipakai untuk menguji aplikasi desktop).
- [ ] Judul dengan karakter khusus (emoji, tanda kutip, `&`) terbawa benar.
- [ ] Export batal di pemilih berkas → tanpa crash, tanpa berkas.
- [ ] Beban: crate 150 lagu → export < 3 dtk (catat), tanpa ANR.
- [ ] Layar Crate dan tombol kembali sistem; putar lagu dari Queue tetap normal; matriks tombol media (5 kunci × 3 skenario) tidak crash.

#### P5 — Rilis dan dokumen

`versionCode` = saat ini + 1, `versionName = "1.5.0"`; `testDebugUnitTest`, `assembleRelease`, `apksigner verify`, `aapt2 dump badging`, `install -r`. `ACUAN.md`: §1, §4, §9 (K2, K7, K9, I5–I9), **skema Room v5** (dua tabel), §11, §14.4; **tambahkan §baru "Spesifikasi berkas .djcrate v1"** (salin dari `RENCANA_FITUR_BARU.md` §4). `docs/LOG-SESI.md`. Commit `F17-P5`.

### 4. DILARANG di FIX 17

Menyentuh `crates`/`crate_tracks` (crate Library), izin penyimpanan, FileProvider/`ACTION_SEND`, jaringan/sync, berkas balik dari desktop, seleksi massal di Queue, menambah field di berkas di luar spesifikasi §4 (bila perlu, **berhenti dan tanya**), BPM/key, perubahan pemutar.

### 5. Laporan akhir (checklist, tanpa pembuka)

`[ ] Pn — status — alasan satu kalimat — jalur berkas bukti`. Lalu: `git show --stat`, potongan `5.json` (dua tabel), keluaran tes gagal-lalu-lulus, **berkas `t4_sample.djcrate` terlampir**, tabel P4, jumlah tes, riwayat perintah adb, `git status --short`. Temuan baru: `[area] → [repro] → [akar masalah] → [fix] → [bukti validasi]`.

### 6. PERLU MALIK

- [ ] Alur nyata: Inbox (FIX 15) → Queue → Tag (FIX 16) → Add to crate → Export → kirim berkas ke PC (USB/Drive).
- [ ] Rasa tombol Add to crate di baris Queue (tidak sesak), nama crate, lokasi penyimpanan yang dipilih mudah dijangkau.
- [ ] Ukuran dan kelancaran layar Crate pada daftar panjang.

## Definition of Done

- [ ] Migrasi v4 → v5 lulus; `5.json` dicommit; data HP utuh.
- [ ] `.djcrate` hasil HP lolos validasi §4 (golden test dan `adb pull`).
- [ ] Crate Library tidak berubah; tidak ada izin baru.
- [ ] APK 1.5.0 terpasang; tidak ada `uninstall/pm clear/run-as`; dokumen diperbarui.
