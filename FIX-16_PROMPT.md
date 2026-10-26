# FIX 16 — MyTag: aturan dari PDF, wizard pertanyaan, penyimpanan tag (Room v3 → v4)

> **Cara pakai:** taruh `Cheat_Sheet_My_Tag_rekordbox.pdf` di `D:\08_VIBECODE_PROJECT\djlibandro\docs\referensi\`, lalu taruh prompt ini di `D:\08_VIBECODE_PROJECT\djlibandro\FIX-16_PROMPT.md` bersama `RENCANA_FITUR_BARU.md`. Perintah: *"Baca ACUAN.md dan RENCANA_FITUR_BARU.md, lalu kerjakan FIX-16_PROMPT.md."*
>
> **Dasar:** `Cheat_Sheet_My_Tag_rekordbox.pdf` (sumber kebenaran aturan; teks pertanyaan di bawah disalin dari PDF) dan `djlibandro.zip` build 17 (1.2.2, Room v3). Nomor baris dari zip itu; **verifikasi dulu**. Gradle dan HP tidak dijalankan saat prompt ditulis.
>
> **Keputusan terkunci:** K4 (tag hanya ditampilkan; tanpa impor/tulis rekordbox), K5 (tag diisi di HP), K6 (ENERGY dipilih langsung, **BPM tidak diaktifkan**), I1–I4 di `RENCANA_FITUR_BARU.md` §8. **Perlu keputusan Malik (I2):** sub-pertanyaan berisi BPM dibuang; Afro dan House jadi hanya 2 pertanyaan sehingga keduanya harus Ya semua. Satu tabel data memudahkan perubahan.

## PROMPT

Tambahkan fitur MyTag di HP: mesin aturan sesuai PDF, wizard pertanyaan (bottom sheet) untuk menentukan GENRE / ENERGY / VOCAL / STATUS per lagu, penyimpanan tag di tabel `tracks`, dan ringkasan tag di baris **Queue** dan **Library**. Migrasi Room **v3 → v4** non-destruktif. Rilis **1.4.0** (`versionCode` = saat ini + 1).

### 1. Aturan non-negotiable

- `ACUAN.md` §3.1 dan §13b: **migrasi eksplisit** `MIGRATION_3_4`, `exportSchema` menghasilkan `app/schemas/4.json` (dicommit), **tanpa** `fallbackToDestructiveMigration`.
- **Cadangan sebelum `install -r`:** `adb backup -f D:\08_VIBECODE_PROJECT\djlibandro\_uji_adb\fix16\cadangan_fix16.ab -noapk com.djlibandro` (≤ 1 KB = "cadangan gagal", tulis di laporan). Dilarang `adb uninstall`, `pm uninstall`, `pm clear`, `run-as`, `git clean`.
- **TDD:** tes aturan dan migrasi ditulis dulu dan **harus gagal**; tempel keluaran gagal lalu lulus.
- **Tanpa BPM/key:** tidak membaca, menulis, atau menampilkan `bpm`/`key_*` di fitur ini.
- Lingkup: hanya berkas di §3. Filter/cari berdasarkan tag **tidak** diminta (jangan menambah). Satu butir = satu commit `F16-Pn:`.
- Keluaran disimpan di `D:\08_VIBECODE_PROJECT\djlibandro\_uji_adb\fix16\<tanggal>\`. Tangkapan layar yang memuat notifikasi/pesan HP dilarang; pakai `uiautomator dump`.
- Penilaian rasa/tampilan = **PERLU MALIK**.

### 2. Fakta kode (zip build 17 (1.2.2, Room v3))

| Berkas:baris | Fakta |
|---|---|
| `data/db/AppDatabase.kt:22-33` | `@Database(entities = [SourceEntity, TrackEntity, TrackSourceCrossRef, LinkEntity, CrateEntity, CrateTrackCrossRef, SettingEntity], version = 3, exportSchema = true)`. |
| `AppDatabase.kt:46, 62, 105` | `MIGRATION_1_2`, `MIGRATION_2_3` ada di `companion` (dipakai tes sebagai `AppDatabase.MIGRATION_2_3`); `.addMigrations(MIGRATION_1_2, MIGRATION_2_3)` di `:105`. |
| `app/build.gradle.kts:223` | `arg("room.schemaLocation", "$projectDir/schemas")`; `app/schemas/3.json` ada. |
| `data/db/entity/TrackEntity.kt:8-69` | tabel `tracks`; kolom terakhir `analysis_note` (`:68-69`). Semua konstruktor di tes memakai argumen bernama dan bawaan → menambah properti berbawaan di akhir aman. |
| `data/db/dao/TrackDao.kt:55-56` | pola `@Query("UPDATE tracks SET … WHERE id = :id")`. |
| `data/repo/DjRepository.kt:139-141` | `updateTrackState` → `trackDao…`; pola repositori. |
| `ui/queue/QueueTrackRow.kt:89-103` | `QueueTrackRow(trackWithLinks, isPlaying, onPlayPreviewClick, onDoneClick, onNotDoneClick, onDownloadLinkClick, onSocialLinkClick, modifier, isActive, onExpandedChange)`. |
| `ui/library/LibraryTrackRow.kt` | baris Library; satu-satunya yang memakai `TrackEntity` langsung. |
| `ui/queue/QueueViewModel.kt:91-101` | `markDone/markNotDone` → `repository.updateTrackState`; pola ViewModel. |
| `test/…/data/db/Migration2To3Test.kt:68-100` | pola tes migrasi: bangun DB v2 manual, buka dengan `.addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)`, cek hasil. **Ikuti pola ini** untuk `Migration3To4Test`. |

### 3. Paket kerja

#### P1 — Migrasi dan penyimpanan (TDD)

Tes dulu `Migration3To4Test.kt` (pola `Migration2To3Test`): DB v3 berisi lagu inbox/queue/library; setelah migrasi: semua baris dan kolom lama utuh; `tag_genre`, `tag_energy`, `tag_vocal` = `NULL`; `tag_status` = `'Untested'`. Tes DAO: `updateTags` menulis dan membaca ulang; nilai `null` untuk genre/energy/vocal diterima.

Kode:
```kotlin
// TrackEntity.kt — tambah setelah analysisNote (:68-69)
@ColumnInfo(name = "tag_genre")  val tagGenre: String? = null,
@ColumnInfo(name = "tag_energy") val tagEnergy: String? = null,
@ColumnInfo(name = "tag_vocal")  val tagVocal: String? = null,
@ColumnInfo(name = "tag_status", defaultValue = "'Untested'") val tagStatus: String = "Untested"

// AppDatabase.kt
@Database(entities = [ … tidak berubah … ], version = 4, exportSchema = true)
// companion, setelah MIGRATION_2_3:
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE tracks ADD COLUMN tag_genre TEXT")
        db.execSQL("ALTER TABLE tracks ADD COLUMN tag_energy TEXT")
        db.execSQL("ALTER TABLE tracks ADD COLUMN tag_vocal TEXT")
        db.execSQL("ALTER TABLE tracks ADD COLUMN tag_status TEXT NOT NULL DEFAULT 'Untested'")
    }
}
// :105
.addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)

// TrackDao.kt
@Query("UPDATE tracks SET tag_genre = :genre, tag_energy = :energy, tag_vocal = :vocal, tag_status = :status WHERE id = :id")
suspend fun updateTags(id: Long, genre: String?, energy: String?, vocal: String?, status: String)

// DjRepository.kt
suspend fun updateTags(trackId: Long, tags: TrackTags) =
    trackDao.updateTags(trackId, tags.genre, tags.energy, tags.vocal, tags.status)
```
`TrackTags` = `data class TrackTags(val genre: String?, val energy: String?, val vocal: String?, val status: String = "Untested")` di paket `com.djlibandro.mytag`. Pastikan `app/schemas/4.json` terbentuk dan **ikut commit**; periksa bahwa kolom di `4.json` cocok dengan SQL migrasi (tempel potongan JSON kolom `tag_*`).

**Selesai bila:** tes migrasi dan DAO gagal-lalu-lulus ditempel; `git status` memuat `app/schemas/4.json`; seluruh tes lama (Migration1To2/2To3, RoomDatabaseTest, PagingParityTest, LargeLibraryLoadTest) lulus.

#### P2 — Mesin aturan (TDD, Kotlin murni, tanpa Android)

Paket baru `com.djlibandro.mytag`, berkas `MyTagRules.kt` dan `MyTagValues.kt`. **Nilai tag persis label PDF** (`MyTagValuesTest` membandingkan daftar dengan literal PDF).

```kotlin
object MyTagValues {
    val GENRES  = listOf("House","Afro","UK Garage","Jersey Club","Baile/Miami","Hip-Hop","R&B","Pop/Dance","Bass","Breaks","Sample")
    val ENERGIES = listOf("Low","Mid","High","Peak")
    val VOCALS   = listOf("Pop","R&B","Rap","Indo","Instrumental")
    val STATUSES = listOf("Untested","Proven","Flopped")
    const val GENRE_FALLBACK = "Pop/Dance"
}
data class GenreRule(val genre: String, val questions: List<String>, val minYes: Int = 2)
```

Tabel aturan (urutan **tetap**; teks disalin dari PDF; item BPM dibuang sesuai I2 — jangan menambah tanda baca/angka):

| Urut | Genre | Pertanyaan (Ya/Tidak) |
|---|---|---|
| 1 | Sample | 1) Durasinya pendek atau berupa loop? 2) Tidak ada struktur lagu (intro, verse, drop)? 3) Hanya satu elemen (drum, vokal, atau efek)? |
| 2 | Jersey Club | 1) Kick patah-patah dan cepat, bukan lurus? 2) Ada vokal yang dipotong-potong berulang atau bunyi cicit kasur? 3) Judul ada kata Jersey? *(PDF "c) BPM 130-150?" dibuang)* |
| 3 | Baile/Miami | 1) Bass 808 panjang dan bergetar? 2) Perkusi ramai seperti drum Brasil? 3) Judul ada Baile, Miami, Funk, atau Booty? |
| 4 | UK Garage | 1) Ritme melompat atau shuffle, kick tidak di tiap ketukan? 2) Bass dalam dan bergoyang? 3) Vokal R&B dipotong-potong? 4) Judul ada UKG, Garage, Bassline, atau 2-Step? |
| 5 | Afro | 1) Ada bunyi bass bulat "dug-dug" (log drum) atau perkusi Afrika? 2) Judul ada Amapiano atau Afro? *(PDF "b) BPM 110-125?" dibuang)* |
| 6 | Bass | 1) Ada bunyi wobble atau growl? 2) Drop berat dan agresif? 3) Judul ada Dubstep atau Bass? |
| 7 | Breaks | 1) Drum patah-patah (break) tanpa kick lurus? 2) Judul ada Breaks? |
| 8 | House | 1) Kick lurus di tiap ketukan (dug-dug-dug-dug)? 2) Hi-hat "tss" di sela kick? *(PDF "b) BPM 118-130?" dibuang)* |
| 9 | Hip-Hop | 1) Ada rap di dalam lagu? 2) Beat trap (hi-hat cepat) atau boom-bap (snare tebal)? 3) Artisnya rapper? |
| 10 | R&B | 1) Vokal halus atau sensual? 2) Tempo pelan atau berupa blend? *(PDF: "Tempo pelan (85-110) atau berupa blend?", angka dibuang)* 3) Judul ada R&B, RNB, Blend, atau Slowed? |
| 11 | Pop/Dance | tidak ada pertanyaan: **cadangan** bila tidak ada tag yang mencapai 2 Ya |

Catatan tampil di atas pertanyaan: *"Jangan menilai dari siapa penyanyinya. Nilai dari pola drum."* (PDF).

VOCAL (urutan tetap, **Ya pertama dipakai**; kosongkan bila ragu/semua Tidak):
1) Instrumental — Tidak ada vokal utama, atau hanya chop pendek dan teriakan? 2) Indo — Liriknya bahasa Indonesia? 3) Rap — Ada bagian rap? 4) R&B — Vokalnya halus, soulful, atau gaya diva? 5) Pop — Ada hook catchy yang mudah dinyanyikan bareng?

ENERGY (pilih langsung; teks bantu dari PDF): **Low** — "Bisa ngobrol sambil dengar" · Opener, chill. **Mid** — "Goyang pelan" · Warm-up, builder. **High** — "Orang sudah joget" · Isi set. **Peak** — "Semua teriak atau lompat" · Puncak set.

STATUS: Untested / Proven / Flopped, bawaan **Untested** (I3; tanpa pertanyaan).

**Algoritma GENRE (tes dulu):** untuk tiap aturan berurutan, hitung jumlah Ya. **Berhenti dan pakai genre itu begitu mencapai `minYes`** (pertanyaan sisanya dilewati). **Lewati ke aturan berikutnya** begitu sisa pertanyaan tidak mungkin lagi mencapai `minYes` (mis. Afro: Tidak di pertanyaan 1 → lewati). Bila semua aturan 1–10 habis tanpa mencapai `minYes` → `Pop/Dance`. Antarmuka mesin:
```kotlin
class GenreWizard {                       // state machine murni
    val current: Question?                // aturan + pertanyaan yang sedang ditanya, null bila selesai
    fun answer(yes: Boolean)              // maju
    fun back()                            // mundur satu jawaban
    val result: String?                   // genre bila selesai (Pop/Dance bila fallback)
}
class VocalWizard { /* pola sama; result: String? (null = kosong) */ }
```

Tes (`MyTagRulesTest`; semua diturunkan dari aturan PDF, bukan dari data lagu):
- Semua jawaban Tidak → `Pop/Dance`.
- Sample Ya,Ya → `Sample`, pertanyaan ke-3 **tidak** ditanyakan.
- Sample Tidak,Tidak (lewati) lalu Jersey Ya,Ya → `Jersey Club`; Jersey tidak menanyakan pertanyaan ke-3.
- Prioritas: Sample dan Jersey sama-sama ≥ 2 Ya → `Sample` (yang pertama menang).
- Afro hanya 1 Ya dari 2 → bukan Afro (konsekuensi I2); House sama.
- Breaks: Ya,Ya → `Breaks`; Ya,Tidak → lanjut.
- `back()` mengembalikan ke pertanyaan sebelumnya dan menghapus jawabannya.
- VOCAL: Tidak,Ya → `Indo`; semua Tidak → `null`; Ya pertama menang walau yang lain Ya.
- `MyTagValuesTest`: daftar nilai sama persis dengan literal PDF.

**Selesai bila:** semua tes gagal-lalu-lulus; berkas `mytag/` tidak mengimpor `android.*`.

#### P3 — Wizard UI dan ringkasan tag

1. **`ui/mytag/MyTagSheet.kt`** — `ModalBottomSheet` (token `ui/theme`, gelap, tanpa RenderEffect). Seluruh isi **Bahasa Indonesia** (I1): judul langkah `GENRE`, `ENERGY`, `VOCAL`, `STATUS`; tombol **Ya** / **Tidak** / **Kembali** / **Kosongkan** / **Ubah** / **Simpan**. Judul lagu + artis di atas.
   - **GENRE:** kartu pertanyaan satu per satu dengan penanda "Sample · 2/3"; setelah hasil keluar tampil "GENRE: X" dengan tombol **Ubah** (chip semua genre) agar bisa dikoreksi manual.
   - **ENERGY:** empat kartu (nama, kalimat "rasanya", "cocok untuk"); bila lagu sudah punya tag, kartu terpilih disorot.
   - **VOCAL:** pertanyaan berurutan; **Kosongkan** selalu tersedia; hasil dapat diubah lewat chip (termasuk "Kosong").
   - **STATUS:** tiga chip; bawaan Untested.
   - **Ringkasan** akhir 4 baris + **Simpan** (panggil `viewModel.saveTags(trackId, TrackTags(...))`), **Batal**.
   - Lagu yang sudah bertag membuka sheet pada ringkasan (bukan mengulang pertanyaan) dengan tombol per baris untuk mengubah.
2. **`TagSummaryRow`** (komponen kecil di `ui/mytag/`): teks `"{genre} · {energy} · {vocal} · {status}"` (bagian null dilewati) ukuran 12sp `TextSecondary`; bila belum ada tag: teks **"Add tags"** `MusicRed`. Ketuk → buka sheet. Tanpa label "BPM/key".
3. **Penempatan (I4):** `QueueTrackRow` (di bawah subjudul; ikuti tata letak yang ada dan jaga tinggi baris rapi; **jangan** mengubah tombol Done/Not done) dan `LibraryTrackRow`. Tambah `saveTags` di `QueueViewModel` dan `LibraryViewModel` (memanggil `repository.updateTags`).
4. Sheet tidak boleh dibuka bila `viewModel` lagi memutar ulang daftar (tidak ada kerja di thread utama selain UI).

**Selesai bila:** build lolos; tes unit lulus; `git diff` untuk P3 hanya menyentuh `ui/mytag/`, `QueueTrackRow`, `LibraryTrackRow`, kedua ViewModel (+ tesnya).

#### P4 — Validasi di HP (ADB)

Ketuk lewat pusat `bounds` node dari `uiautomator dump` (koordinat hanya untuk gulir/swipe). Catat jumlah Inbox/Queue/Library sebelum/sesudah (harus sama).
- [ ] Setelah `install -r` dari 1.3.0 ke 1.4.0: **data utuh** (jumlah sama), aplikasi terbuka tanpa crash (`logcat -b crash` kosong).
- [ ] Jalur skrip 1 — semua Tidak → ringkasan **GENRE: Pop/Dance**.
- [ ] Jalur 2 — Sample: Ya, Ya → **Sample** (pertanyaan ke-3 tidak muncul).
- [ ] Jalur 3 — Sample: Tidak, Tidak; Jersey Club: Ya, Ya → **Jersey Club**.
- [ ] Jalur 4 — pilih ENERGY **High**, VOCAL **Kosongkan**, STATUS bawaan → Simpan → baris Queue memuat `"… · High · Untested"`; tutup-buka aplikasi, tag tetap ada.
- [ ] Buka ulang lagu bertag → sheet langsung ke ringkasan; ubah ENERGY → Peak → Simpan → baris berubah.
- [ ] Tombol kembali sistem menutup sheet tanpa menyimpan.
- [ ] Library: baris menampilkan tag yang sama bila lagu dipindah ke Library (Done).
- [ ] Teks wizard Indonesia sesuai tabel (tempel dump satu pertanyaan).

#### P5 — Rilis dan dokumen

`versionCode` = saat ini + 1, `versionName = "1.4.0"`; `testDebugUnitTest` (jumlah dari keluaran), `assembleRelease`, `apksigner verify`, `aapt2 dump badging`, `install -r`. `ACUAN.md`: §1, §2 (BPM tetap nonaktif; MyTag), §4, §9 (K4–K6, I1–I4), **skema Room §(tabel skema) v4**, §11, §14.4 (butir uji MyTag); `docs/LOG-SESI.md`. Commit `F16-P5`.

### 4. DILARANG di FIX 16

BPM/key, filter/cari/urut berdasarkan tag, impor/ekspor rekordbox, XML, mengubah `CrateEntity`/`crate_tracks`, mengubah pemutar/PlaybackService, menambah "tag semua", menerjemahkan teks PDF ke Inggris, mengubah angka/ambang aturan selain yang tertulis di I2.

### 5. Laporan akhir (checklist, tanpa pembuka)

`[ ] Pn — status — alasan satu kalimat — jalur berkas bukti`. Lalu: `git show --stat` tiap commit, potongan `app/schemas/4.json` (kolom `tag_*`), keluaran tes gagal-lalu-lulus, tabel P4, jumlah tes, riwayat perintah adb, `git status --short`. Temuan baru: `[area] → [repro] → [akar masalah] → [fix] → [bukti validasi]`.

### 6. PERLU MALIK

- [ ] **Putuskan I2:** Afro dan House hanya dua pertanyaan (keduanya harus Ya). Setuju atau ingin pertanyaan pengganti tanpa BPM?
- [ ] Jalankan wizard pada 5 lagu nyata (contoh PDF: *Family Ties (UKG Edit)*, *Peggy Gou – Nanana*, *Holy Grail*, *RNB WET DREAMZ*, *I WANT IT THATAWAY MIAMI BASS*): apakah hasil GENRE/VOCAL sesuai harapanmu?
- [ ] Rasa alur (jumlah ketukan, teks jelas, ringkasan di baris tidak membuat daftar sesak).

## Definition of Done

- [ ] Migrasi v3 → v4 lulus; `4.json` dicommit; data HP utuh setelah `install -r`.
- [ ] Mesin aturan lulus semua tes turunan PDF; nilai tag persis label PDF.
- [ ] Wizard menghasilkan jalur 1–4 di HP; tag bertahan setelah tutup-buka.
- [ ] Tidak ada BPM/key; tidak ada `uninstall`/`pm clear`/`run-as`.
- [ ] Dokumen diperbarui; cadangan dicoba.
