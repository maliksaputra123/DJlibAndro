# FIX 10 — Rilis besar 1.2.0: scan kokoh, daftar besar (Paging 3), pemutaran rapi, ketahanan jangka panjang, kode mati dibuang

> **Untuk Malik (bukan bagian prompt):** taruh di `D:\08_VIBECODE_PROJECT\djlibandro\FIX-10_PROMPT.md`, lalu suruh agent: *"Baca FIX-10_PROMPT.md lalu kerjakan."*
>
> **Dasar analisis:** saya membaca seluruh kode di zip (commit `235a401`, build 14, ±21.700 baris) dan `ACUAN.md`, `LOG-SESI.md`, `FIX-9_PROMPT.md`. **Saya tidak menjalankan aplikasinya dan tidak membangunnya** (tidak ada Android SDK/HP di sini). Semua temuan di bawah berasal dari **membaca kode**, nomor baris dari zip ini. **Status FIX 9:** menurut Malik semua masalah dari FIX 9 (kedip, tutup, dropdown) sudah beres, dan `LOG-SESI.md` mencatat tes FIX 9 lulus 100% (tanpa menyebut angka), APK 1.1.2 build 14 bertanda tangan v2, `PLAYER_DIAG = false`. Jadi FIX 10 adalah **penyempurnaan saja**: tidak ada perbaikan tampilan. Satu-satunya sentuhan ke kode pemutar adalah **membuang kode diagnosa** yang sudah tidak dibutuhkan (P7c), tanpa mengubah perilaku. **Revisi 2:** temuan #1–#10 dicocokkan ulang ke zip (nomor baris cocok); yang dikoreksi: P0 (hitungan tes), P3 (tidak ada MockWebServer), P5 (cakupan `derivedStateOf`), P7 (daftar DAO terverifikasi), P7c (baris persis), urutan DoD, P9 (ukur gfxinfo bila ada HP). **Revisi 3:** keputusan Malik dimasukkan: lagu selesai lanjut otomatis (P4), Scan tetap semua akun, tanpa fitur cadangan. **Revisi 4:** audit skala dan ketahanan jangka panjang menambah temuan #15–#18 dan paket P10. **Revisi 5:** dicocokkan dengan `PRD.md` dan `ACUAN.md`; semua keputusan Malik dimasukkan (Paging 3, hapus sumber, log crash, PRD diperbarui, versi 1.2.0, kode diagnosa dibuang); asumsi yang tersisa ditulis eksplisit sebagai A2–A5, A7–A9, A11–A14. **Revisi 6:** dicocokkan ulang dengan riwayat chat dan isi zip. Dikoreksi: angka "183 tes" (tidak ada di `LOG-SESI.md`, `ACUAN.md`, maupun `FIX-9_PROMPT.md`), versi Paging (3.5.2 dan tanggal rilis tidak terbukti), `cancelActiveScanAndJoin` tidak akan membatalkan scan yang dimulai `scanOneSource` (P1/P10d), penomoran P10b yang bentrok, teks usang ("FIX 11", "daftar butuh keputusanmu"), dan cakupan dokumen P9 (`ACUAN.md` §8/§10). Ditambah: tabel "Belum diaudit", bukti Coil sudah sesuai `PRD.md` §13, temuan #21 (`allowBackup`) yang **menunggu keputusan Malik**. **Revisi 7:** A12 dikonfirmasi Malik; Malik meminta audit layar non-pemutar dan aksesibilitas ditambahkan sebagai paket baru, hasilnya temuan #22–#23 dan **P12** (tanpa perubahan tampilan). **Revisi 8:** keputusan terakhir Malik masuk (Auto Backup dibiarkan menyala, ikon header tetap 44dp, nama crate dibatasi 40 karakter = P12c). Pemeriksaan ulang ke zip menemukan dan memperbaiki: (1) aturan lama FIX-7 butir 3–4 dan daftar "dilarang" FIX-8 bertabrakan dengan izin FIX 10 (urutan aturan sekarang tertulis di PROMPT); (2) tes P1/P10 menyebut "fake client" padahal `SoundCloudScannerTest` memakai `OkHttpClient` + `Interceptor`, dan `insertLink` tidak bisa dibuat gagal lewat client (sekarang lewat trigger SQLite); (3) rujukan `LinkValidatorTest` bergeser (`:108`).
>
> **Dua hal untuk kamu sendiri, di luar pekerjaan agent:**
> 1. **Salin `app\release.jks` dan `keystore.properties` ke tempat lain** (flashdisk / Drive pribadi). Keduanya sengaja tidak masuk GitHub. Kalau hilang, APK baru tidak bisa dipasang menimpa yang lama, dan satu-satunya jalan adalah uninstall, yang **menghapus semua crate dan Library-mu**.
> 2. Aplikasi belum punya fitur cadangan data (keputusan Malik: tidak perlu, A9). Kalau HP rusak, crate hilang. Lihat juga temuan #21 (`allowBackup`) dan tabel "Menunggu keputusan Malik".
>
> ## Temuan (urut keparahan): `[area] → [repro] → [akar] → [perbaikan] → [bukti]`
>
> | # | Area | Repro | Akar | Perbaikan | Status bukti |
> |---|---|---|---|---|---|
> | 1 | **Aplikasi bisa crash saat menambah akun/playlist** | Sources → tambah akun saat internet putus / SoundCloud error | `SourcesViewModel.kt:112` memanggil `scanner.scanSource(insertedSource)` di dalam `viewModelScope.launch` **tanpa try/catch**. Kalau `scanSource` melempar error jaringan, tidak ada yang menangkap, aplikasi tertutup. Scan ini juga tidak lewat `scanProgress`, jadi Inbox tidak menampilkan apa pun | P1 | Dari kode; belum direproduksi |
> | 2 | **Scan gagal tanpa pesan apa pun** | Tekan Scan tanpa internet | `ScanProgress.error` terisi di `SoundCloudScanner`, tetapi **tidak ada satu pun layar yang membacanya** (cari `scanProgress.error`: nol hasil di `ui/`). Tombol berhenti berputar, tidak ada penjelasan | P2 | Dari kode |
> | 3 | **Scan ganda bisa jalan bersamaan** | Tekan Scan dua kali cepat, atau tambah akun saat scan jalan | `SoundCloudScanner.kt:37` mendeklarasikan `activeScanJob`, `:43` membatalkannya, tetapi **tidak ada baris yang pernah mengisinya**. Pembatalan itu tidak pernah terjadi; dua scan menulis ke sumber yang sama dan saling menimpa `scanProgress` | P1 | Dari kode |
> | 4 | **Gagal satu kali bisa memblokir scan terus-menerus** | Internet putus-nyambung saat scan pertama setelah update lama | `backfillLikesTimestampsIfNeeded` dan `backfillActedAtIfNeeded` menelusuri **seluruh** likes. Error di tengah → keluar dari seluruh `scanAllActiveSources` sebelum `scanSource` dijalankan; penanda "selesai" tidak pernah ditulis, jadi terulang tiap scan | P1 | Dari kode |
> | 5 | **Link bagus bisa divonis "dead" saat HP offline** | Buka dropdown "Download links" tanpa internet | `LinkValidator.kt:123` dan `:163`: `UnknownHostException` → `"dead"`. Link berstatus `dead` baru dicek ulang setelah 7 hari (`onTrackExpanded`), dan disembunyikan filter `Has link`. Bertentangan dengan aturan PRD "validasi harus benar" | P3 | Dari kode |
> | 6 | **Cek link bisa mengunduh seluruh berkas** | Link langsung ke file besar (zip/WAV) yang server-nya mengabaikan header `Range` | `LinkValidator.kt:148`: `response.body?.string()?.take(65536)`. `string()` membaca **seluruh** isi lebih dulu, baru dipotong. Memori dan kuota HP terbuang | P3 | Dari kode |
> | 7 | **Tap lagu A lalu cepat lagu B: bisa terputar A** | Dua tap berjarak < 1 detik di jaringan lambat | Tiga ViewModel (Inbox/Queue/Library) masing-masing punya `playPreview` salinan yang sama: `viewModelScope.launch { resolveStream(...) → player.playPreview(...) }` tanpa membatalkan yang sebelumnya. Siapa yang selesai paling akhir menang | P4 | Dari kode |
> | 8 | **Tombol Next mengulang dari lagu pertama** | Putar lagu di Inbox, tekan link download (lagu pindah ke Queue, hilang dari daftar), tekan Next | `playNext/playPrevious` (3 salinan): bila lagu sedang diputar tidak ada di daftar (`currentIndex == -1`) → putar `first()`. Juga: Next dari notifikasi/layar kunci memakai daftar **tab yang sedang dipilih** (`Navigation.kt` `setNavigationCallbacks` dikunci ke `selectedTab`) | P4 (hanya kasus lagu hilang dari daftar; aturan tab tetap, lihat A2) | Dari kode |
> | 9 | **Cabut headset tidak menjeda musik** | Putar lewat headset kabel, cabut | `AudioPreviewPlayer.kt:141` `ExoPlayer.Builder(...)` tanpa `setHandleAudioBecomingNoisy(true)` (cari `BecomingNoisy` di seluruh proyek: nol hasil) | P4 | Dari kode |
> | 10 | **Pilihan tab dan filter hilang saat layar dibuat ulang** | Ubah ukuran huruf / mode gelap sistem / putar layar, saat berada di Library | `Navigation.kt:63-94`: `selectedTab` dan keempat ViewModel dibuat dengan `remember`, bukan lewat penyimpan ViewModel; `rememberSaveable` dipakai **0 kali** di proyek. Akibat: tab kembali ke Inbox, pencarian/filter/crate terpilih hilang, dan ViewModel lama tidak pernah dibersihkan (pengumpul data Room-nya `Eagerly` tetap hidup, bocor satu set tiap pembuatan ulang) | P5 | Dari kode |
> | 11 | **Kode mati dari fitur BPM/key yang sudah kamu hapus** | — | Folder `analysis/` (8 berkas), `native/essentia-lite/`, `AnalysisQueueHeader.kt`, `EditBpmKeyDialog.kt` ada di folder kerja tetapi **tidak ada di git** (`??`); `ACUAN.md` menulis folder native "telah dihapus bersih", jadi catatan dan kenyataan berbeda. Ditambah `NowPlayingSheet.kt` (588 baris, hanya hidup demi satu tes), `docs/benchmark/*` (tracked), dan ±45 fungsi DAO/Repository yang tidak dipanggil kode utama (heuristik saya, agent wajib memverifikasi). Total ±2.500 baris yang tidak dipakai | P7 | Dari kode + `git status` |
> | 12 | **Dokumen tertinggal** | — | `ACUAN.md`: Bagian 7 masih "menunggu tes build 9", Bagian 14 menyebut file build 9/12, poin Library masih menyebut BPM/Key, jumlah tes lama (146 vs 181) | P9 | Dari kode |
> | 13 | **Ongkos kecil yang terukur dari kode** | — | `Navigation.kt` membaca `playerState` penuh di cakupan Scaffold, padahal hanya butuh "ada lagu atau tidak"; `playerState` berubah 4× per detik (pelacak posisi 250 ms), jadi cakupan itu dikomposisi ulang 4× per detik. `LibraryViewModel` mengamati `getAllCrateTracks()` **tiga kali**. `SoundCloudClient` mencari `client_id` (halaman utama + sampai 10 berkas JS) **setiap kali aplikasi dibuka**; panggilan OkHttp tidak bisa dibatalkan | P5, P6, P7 | Dari kode; dampak **tidak terukur** |
> | 14 | **Lagu selesai lalu diam** | Biarkan satu lagu habis | `AudioPreviewPlayer.kt:98-101`: cabang `STATE_ENDED` hanya mengosongkan posisi dan menghentikan pelacak; `onNextCallback` tidak dipanggil. Keputusan Malik: harus lanjut otomatis | P4 | Dari kode |
> | 15 | **Lagu setengah tersimpan bila scan terputus** | Matikan paksa aplikasi / baterai habis saat scan | `SoundCloudScanner.kt:350-366`: `insertTrack`, `addTrackToSource`, lalu `insertLink` satu per satu **tanpa transaksi**. Terputus di tengah → lagu tanpa sumber/link, dan scan berikutnya menganggapnya sudah ada (`existing != null`, `:322`) sehingga tidak dilengkapi | P10 | Dari kode |
> | 16 | **Satu lagu baru memicu banyak kueri ulang** | Scan dengan banyak lagu baru | Tiap `insert` membatalkan semua Flow Room yang membaca tabel itu (Inbox, Queue, Library, hitungan); satu lagu baru = 2 + jumlah link penulisan terpisah | P10 (sebagian), sisanya ditahan | Dari kode; dampak **tidak terukur** |
> | 17 | **Scan tidak tahan gangguan sementara** | Sinyal naik-turun, atau SoundCloud membatasi permintaan | Tidak ada percobaan ulang per halaman; HTTP 429 hanya dipetakan ke teks (`SoundCloudUrlHelper.kt:58`), tetapi scan tetap lanjut menghantam akun berikutnya. Timeout 15 dtk, hanya 401 yang diulang | P10 | Dari kode |
> | 18 | **Tidak ada jejak crash; skema DB tidak diekspor** | Aplikasi tertutup sendiri di HP tanpa kabel | Tidak ada `UncaughtExceptionHandler` (`DjLibAndroApplication.kt`); `exportSchema = false` (`AppDatabase.kt:33`) sehingga migrasi ke versi 4 kelak tidak bisa diuji | P10 | Dari kode |
> | 19 | **Library menyaring dan mengurutkan semua lagu di memori** | Library besar, ketik pencarian | `LibraryViewModel.kt:76-108`: `getLibraryTracks()` memuat seluruh lagu Library, lalu filter crate (`allCrateTracks.filter{}` per perubahan), pencarian, dan sort dikerjakan di Kotlin. Inbox/Queue juga memuat seluruh daftar (`Flow<List<TrackWithLinks>>`). `PRD.md` §13 meminta Paging 3 ("jangan memuat ribuan baris sekaligus"); `ACUAN.md` §8 menundanya. Keputusan Malik: kerjakan sekarang | P11 | Dari kode + PRD |
> | 20 | **Hapus sumber meninggalkan lagu yatim di Inbox** | Sources → hapus satu akun | `SourceDao.deleteSourceById` hanya menghapus baris sumber; lagu Inbox dari sumber itu tetap ada tanpa sumber. Keputusan Malik: ikut dihapus (Queue/Library aman) | P10d | Dari kode |
> | 21 | **Cadangan otomatis Android aktif tanpa aturan** | — | `AndroidManifest.xml`: `android:allowBackup="true"`; manifest tidak memakai atribut `fullBackupContent` maupun `dataExtractionRules`, dan `res/xml/backup_rules.xml` serta `data_extraction_rules.xml` hanyalah berkas contoh yang seluruh isinya dikomentari. Dokumentasi Android (`developer.android.com/identity/data/autobackup`): secara bawaan hampir seluruh data aplikasi ikut dicadangkan, kecuali direktori cache. Saya **tidak bisa memastikan** apakah cadangan perangkat aktif di HP-mu. `PRD.md` §2.2 memasukkan "cloud backup" ke daftar TIDAK termasuk | **Keputusan Malik: dibiarkan menyala, tidak diubah** (A14) | Dari kode + dokumentasi; perilaku di HP tidak terukur |
> | 22 | **Resolve ganda di Sources** | Add source → ketuk Resolve dua kali cepat | `SourcesViewModel.resolveUrl`: `viewModelScope.launch(Dispatchers.IO)` tanpa menyimpan Job; dua panggilan jaringan berjalan, yang selesai terakhir menang, dan `isResolving` bisa menjadi `false` saat yang lain masih jalan (pola sama dengan #7) | P12b | Dari kode; belum direproduksi |
> | 23 | **Elemen ketuk tidak punya peran untuk TalkBack** | Aktifkan TalkBack, sentuh tombol/chip/tab | Pencarian `semantics`, `Role.`, `onClickLabel` di `ui/`: nol hasil. Semua `clickable` tanpa `role`, jadi tidak dibacakan sebagai tombol atau tab | P12a | Dari kode; perilaku TalkBack tidak diuji |
>
> ## Keputusan Malik (sudah dijawab)
>
> | Pertanyaan | Jawaban | Dampak |
> |---|---|---|
> | Lagu selesai | Lanjut otomatis ke berikutnya | Dikerjakan di P4 (A7) |
> | Tombol Scan di dalam satu akun | Tetap scan semua akun | Tidak ada perubahan (A8) |
> | Cadangan/ekspor-impor crate dan Library | Tidak perlu | Tidak dikerjakan (A9) |
> | Paging 3 | Ya, sekarang | P11 |
> | Hapus sumber, lagu Inbox-nya | Ikut dihapus (Queue/Library aman) | P10d |
> | Baris "Copy last crash log" di Sources | Ya | P10b |
> | Perbarui `PRD.md` | Ya | P9 |
> | Huruf non-Latin/beraksen di Library | Sedikit saja | Pencarian/urutan dikerjakan SQLite (huruf besar/kecil diabaikan hanya untuk A–Z), dicatat sebagai batas yang diketahui |
> | Nomor versi | 1.2.0 (build 15) | P9 |
> | Lagu di dua akun, salah satu akun dihapus | Tetap di Inbox | A12 (dikonfirmasi) |
> | Bagian yang belum diperiksa (layar selain Inbox/pemutar, aksesibilitas) | Periksa dari kode dan tambahkan sebagai paket | P12 |
> | Cadangan otomatis Google (`allowBackup`) | Biarkan menyala | Tidak diubah (A14) |
> | Ukuran tombol ikon header | Biarkan 44dp | Tidak diubah, dicatat di `ACUAN.md` |
> | Panjang nama crate | Batasi 40 huruf (angka dari saya; Malik boleh mengganti) | P12c |
> | Pemutar build 14 sudah benar di HP | Ya | Kode diagnosa dibuang (P7c) |
>
> ## Belum diaudit di FIX 10 (supaya tidak ada klaim "semua aspek")
>
> | Hal | Keadaan |
> |---|---|
> | Tampilan tiap layar (Library, Queue, Sources, dialog) | Kodenya dibaca di revisi 7 (hasil: #22, #23, dan catatan di P12). Tampilannya sendiri tidak dicek lewat screenshot; FIX 10 sengaja tidak mengubah tampilan |
> | `LinkExtractor`, `StreamResolver` | Tidak ditinjau; dilarang disentuh di FIX 10 |
> | Aksesibilitas | Diaudit sebagian di revisi 7: 33 `contentDescription` berisi, 16 `null` (12 diperiksa, semuanya ikon dekoratif; 4 sisanya didaftar agent di P12a), tidak ada `Role`/`semantics` (#23). TalkBack sungguhan tidak diuji |
> | Performa nyata di J7 | Butuh HP tersambung; semua angka "tidak terukur" |
>
> ## Yang sengaja TIDAK dikerjakan (butuh bukti dari HP atau keputusan nanti)
>
> | Hal | Kenapa ditahan |
> |---|---|
> | `WAKE_MODE_NETWORK` (cegah putus-putus saat layar mati) | Perlu bukti putus-putus dulu; catat di uji bawah |
> | Izin notifikasi runtime (Android 13+) | HP-mu Android 8.1; urus saat ganti HP |
> | Validasi link otomatis saat scan (sekarang hanya saat dropdown dibuka) | Pilihan desain lama di ACUAN; mengubahnya menambah ribuan permintaan jaringan |
> | Ganti/hapus kolom BPM/key di database | Membuang kolom butuh migrasi berisiko untuk data ±623 lagu; kolom tetap ada, hanya kode yang memakainya dibuang (A4) |
>
> ## Sudah beres di kode (diperiksa, tidak disentuh)
>
> | Hal | Bukti di zip |
> |---|---|
> | R8 dan penyusutan sumber daya | `isMinifyEnabled = true`, `isShrinkResources = true`, `proguard-android-optimize.txt` |
> | Indeks Room | `SourceEntity`, `CrateEntity`, `CrateTrackCrossRef`, `TrackSourceCrossRef` punya `indices` |
> | Daftar panjang | `items(... key = ...)` + `contentType` di Inbox, Queue, Library; `key` di Sources |
> | Baseline profile | `baseline-prof.txt` ada (hanya dirapikan di P7/P7c) |
> | Gambar (Coil), `PRD.md` §13 | `DjLibAndroApplication.kt`: cache disk dibatasi 25 MB, cache memori 15%, `RGB_565`; thumbnail memakai `toThumbnailUrl()` di `TrackRow`, `LibraryTrackRow`, `ExpandablePlayer` |
> | Pelacak posisi | satu `delay(250L)` di `AudioPreviewPlayer.kt:363`; sengaja tidak diubah |
> | Migrasi aman | Tanpa `fallbackToDestructiveMigration`; `MIGRATION_1_2`, `MIGRATION_2_3` ada, jadi data tidak terhapus diam-diam |
> | Hapus berantai | Tabel silang (`track_sources`, `crate_tracks`) memakai `ForeignKey.CASCADE` |
> | Scan bisa dilanjutkan | Progres disimpan per halaman (`updateScanProgress`, `:299`) |
> | Validasi link santun | Jeda per host (`PER_HOST_DELAY_MS`) di `LinkValidator` |
>
> **Asumsi (edit satu baris kalau salah):**
> - **A1:** Rilis `versionCode = 15`, `versionName = "1.2.0"` (keputusan Malik). Kode diagnosa dibuang seluruhnya (P7c), jadi tidak ada lagi flag `-PplayerDiag`. Pasang menimpa build 14, **jangan uninstall**.
> - **A2:** Next/Previous tetap mengikuti daftar **tab yang sedang dipilih** (perilaku sekarang). Hanya kasus "lagu yang sedang diputar sudah hilang dari daftar" yang diperbaiki.
> - **A3:** Scan dari Sources memakai banner dan penghitung Inbox yang sama (tidak ada indikator baru).
> - **A4:** Skema database **tidak berubah** (tanpa migrasi). Kolom BPM/key tetap ada di tabel, hanya kode yang memakainya dibuang.
> - **A5:** Pesan error ke layar memakai `SoundCloudUrlHelper.toFriendlyErrorMessage` yang sudah ada (teks Inggris, sesuai aturan UI).
> - **A7:** Lagu selesai memanggil callback Next yang sama dengan tombol Next (aturan daftar tab terpilih dan `PlaybackOrder` berlaku). Akhir daftar: berhenti seperti sekarang. Tidak ada pengaturan on/off baru.
> - **A8:** Scan dari dalam satu akun tetap memindai semua akun. Tidak diubah.
> - **A9:** Tidak ada fitur cadangan/ekspor-impor.
> - **A11:** Transaksi dipasang **per lagu** di `saveTrackItem`, bukan per halaman, karena per halaman menyentuh algoritma berhenti-bertahap yang dilarang disentuh. `debounce` hanya untuk kolom pencarian Library (P11); Flow UI lain ditahan sampai ada bukti patah-patah saat scan (uji 12).
> - **A12:** Lagu yang berasal dari **dua** sumber dan salah satunya dihapus tetap ada di Inbox (hanya lagu yang sumbernya tinggal sumber yang dihapus yang ikut hilang). **Dikonfirmasi Malik.**
> - **A13:** Lagu Queue/Library yang sumbernya sudah dihapus tetap ada tanpa sumber. Bila kelak dikembalikan ke Inbox (`Delete from Library`, `PRD.md` §3 butir 11), ia muncul di Inbox tanpa sumber (hanya terlihat di "All"). Perilaku sekarang, **tidak diubah**; tidak setuju, beri tahu saya sebelum agent berjalan.
> - **A14:** `allowBackup="true"` tidak diubah (keputusan Malik). Akibatnya: setelah pasang ulang atau ganti HP dengan akun Google yang sama, data bisa kembali otomatis (tergantung pengaturan cadangan HP, tidak terukur dari sini); aplikasi tetap tidak punya fitur cadangan sendiri (A9).

---

## PROMPT

Kamu agent Antigravity untuk `D:\08_VIBECODE_PROJECT\djlibandro` (Kotlin 2.3.20, Jetpack Compose, Coil 2.7.0, Media3 1.5.1, Room 2.7.2, `minSdk = 27`, target Samsung J7 Prime 1080×1920 px, 1dp = 3px). Keadaan awal: `1.1.2 build 14`, HEAD `235a401`. Aturan 1–9 di `FIX-7_PROMPT.md` Bagian 0 dan tambahan `FIX-8_PROMPT.md` berlaku penuh (tanpa tebakan, tanpa `git add -A`/`git add .`, tanpa push, tes lama tidak diedit kecuali yang tertulis eksplisit di P7, P7c, dan P11b, laporan berupa checklist tanpa pembuka, "tidak terukur" bila tanpa HP, dilarang menulis "mulus/terverifikasi di HP" tanpa bukti). Bahasa non-teknis di laporan untuk Malik.

**Urutan aturan (bila dokumen lama bertabrakan, yang ini menang):** dari `FIX-7_PROMPT.md` Bagian 0 berlaku butir 1 (baca dokumen dan kode saat ini), 2 (dilarang menebak), 5 (nama baru untuk fungsi baru; tes yang dikunci tidak diubah), 7 (nilai animasi/scroll hanya dibaca di fase layout/draw atau lewat `derivedStateOf`), 8 dan 9 (tanpa klaim tanpa bukti, satu commit per paket, tanpa `git add -A`, tanpa push). Butir 6 FIX-7 / FIX-6 (tanpa font baru, `blur`, `RenderEffect`, AGSL; teks UI Inggris; API ≤ 27 atau dicek `Build.VERSION`) berlaku, **dengan dua pengecualian tertulis**: library Paging (P11a) dan UI baru yang hanya ada di FIX 10, yaitu baris "Copy last crash log" (P10b) serta teks dialog hapus sumber (P10d). Butir 3–4 FIX-7 dan daftar "Dilarang" tambahan `FIX-8_PROMPT.md` (ViewModel, DAO/Room, `LinkValidator`, `SoundCloudScanner`, `AudioPreviewPlayer`, `NowPlayingSheet.kt`) **digantikan seluruhnya** oleh daftar "Boleh disentuh" dan "Dilarang disentuh" di bawah.

**Boleh disentuh (P7c menambah izin sempit untuk `ui/diag/PlayerDiag.kt` (dihapus), `ExpandablePlayer.kt`, `GradientField.kt`, `MorphingArtwork.kt`, `MainActivity.kt`: hanya membuang kode diagnosa):** `data/soundcloud/SoundCloudScanner.kt`, `data/soundcloud/SoundCloudClient.kt`, `data/links/LinkValidator.kt`, `ui/sources/SourcesViewModel.kt`, `ui/inbox/{InboxViewModel,InboxScreen}.kt`, `ui/queue/QueueViewModel.kt`, `ui/library/LibraryViewModel.kt`, `Navigation.kt`, `AppContainer.kt`, `AndroidManifest.xml` (tidak perlu; bila tersentuh laporkan), `player/AudioPreviewPlayer.kt` (**hanya** `setHandleAudioBecomingNoisy(true)` dan pemanggilan `onNextCallback` di cabang `STATE_ENDED`, keduanya di P4), berkas baru (`player/TrackPlaybackLauncher.kt`, `player/PlaybackOrder.kt`, `ui/DjViewModelFactory.kt`), DAO/Repository (menghapus fungsi tak terpakai di P7; **menambah** `inTransaction` di P10), `DjLibAndroApplication.kt` dan `ui/sources/SourcesScreen.kt` (hanya P10b butir b1 dan b2), `data/db/AppDatabase.kt` (hanya `exportSchema`, P10b butir b3), `app/schemas/`, `app/build.gradle.kts` (versi), `baseline-prof.txt` (menambah; menghapus hanya yang tertulis di P7), dokumen, `.gitignore`, `.gitattributes`, `PRD.md`. **P10d/P11 menambah:** `data/db/dao/SourceDao.kt`, `data/db/dao/TrackDao.kt` (menambah PagingSource dan kueri id; menghapus kueri Flow-List yang tak terpakai lagi di P11c), `ui/sources/SourcesScreen.kt` (hanya teks dialog hapus), `ui/inbox/InboxScreen.kt`, `ui/queue/QueueScreen.kt`, `ui/library/LibraryScreen.kt` (**hanya** cara mengambil data daftar; ukuran, jarak, warna, dan tampilan apa pun dilarang berubah), berkas baru `data/db/LibraryQueryBuilder.kt`, `gradle/libs.versions.toml`. **P12 menambah:** `ui/sources/SourcesViewModel.kt` (hanya `resolveUrl` dan `clearDialogState`) dan, **hanya menambah argumen `role` pada `clickable(...)`**, `ui/components/{HeaderPill,BackToTopButton,AppTextButton,AppleMusicButton,LinkStatusInline,TrackRow,SegmentedControl,AppBottomBar}.kt`, `ui/library/{LibraryTrackRow,CrateChipRow,CrateDialogs}.kt`, `ui/queue/QueueTrackRow.kt`, `ui/sources/SourcesScreen.kt`, `ui/inbox/{InboxScreen,InboxAccountsView,DateFilterBottomSheet}.kt`. **P12c juga:** `ui/library/CrateName.kt` (baru), `ui/library/LibraryViewModel.kt` (hanya `createCrate` dan `renameCrate`), `ui/library/CrateDialogs.kt` (hanya `onValueChange` kedua dialog).

**Dilarang disentuh:** `ExpandablePlayer.kt`, `MiniPlayer.kt`, `MorphingArtwork.kt`, `GradientField.kt` (kecuali yang diizinkan P7c), `PlayerGeometry.kt`, `PlayerSpring`, `playerFrame`, `listBottomPadding`, kueri `@Query` yang masih dipakai (P10d dan P11 hanya **menambah** kueri baru dan menghapus yang sudah tak terpakai), skema/versi Room, `MIGRATION_*`, algoritma berhenti-bertahap pada `scanSource` (logika `stopIncremental`, `reconcileRecentUnlikes`), `LinkExtractor`, `StreamResolver`. Library baru **hanya** Paging (P11); selain itu tidak ada (`lifecycle-viewmodel-compose` sudah ada di `app/build.gradle.kts:141`).

### P0 — Audit awal (tanpa commit kode)

- `git log --oneline -n 6` harus menunjukkan `F9-P4` di puncak. `git status --short`: tempel keluaran penuh.
- `./gradlew testDebugUnitTest`: catat jumlah tes **sebelum** apa pun diubah. Di zip ada 211 anotasi `@Test`, 28 di antaranya di `app\src\test\...\analysis\` (5 berkas); `LOG-SESI.md` mencatat 181 untuk FIX 8 dan tidak menyebut angka untuk FIX 9 (angka 183 dari draf lama tidak ditemukan di dokumen mana pun). Laporkan angka nyata Gradle **dan** apakah tes `analysis/` ikut terhitung, supaya selisih setelah P7 bisa dijelaskan.
- Konfirmasi tiap temuan #1–#10 dengan **satu kalimat + nomor baris** dari kode saat ini. Bila kode berbeda dari yang ditulis di tabel, **berhenti dan laporkan** paket itu, jangan menebak.
- `adb devices` (jalur penuh: `C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe devices`). Bila HP terdeteksi dan build 14 terpasang: `dumpsys gfxinfo <applicationId> reset`, buka-tutup pemutar 10× dan gulir Inbox, lalu catat % frame patah, p90, p95, frame > 100 ms sebagai **angka awal**. Bila tidak ada HP: tulis "tidak terukur".
- `git diff -w --ignore-cr-at-eol --stat` harus kosong (perubahan `PlayerTransitionMathTest.kt` hanya akhir baris). Tempel hasilnya.

### P1 — Scan: tidak crash, tidak ganda, tidak diblokir backfill

Di `SoundCloudScanner.kt` (nama publik yang sudah ada **tidak berubah**: `scanAllActiveSources(): Job`, `scanSource`, `saveTrackItem`, `parseIsoInstant`, `backfill*`):

1. Tambah `private val scanMutex = Mutex()`. Semua pekerjaan scan (semua sumber, atau satu sumber) berjalan di dalam `scanMutex.withLock { ... }`, jadi tidak pernah ada dua scan menulis bersamaan.
2. `scanAllActiveSources()`: **isi** `activeScanJob`. Bila `activeScanJob?.isActive == true`, kembalikan job itu dan jangan mulai yang kedua:
   ```kotlin
   fun scanAllActiveSources(): Job {
       activeScanJob?.takeIf { it.isActive }?.let { return it }
       val job = scope.launch { scanMutex.withLock { runAllSources() } }
       activeScanJob = job
       return job
   }
   ```
   `runAllSources()` = isi lambda sekarang, tidak berubah selain butir 4.
3. Fungsi baru `fun scanOneSource(source: SourceEntity): Job = scope.launch { scanMutex.withLock { runSingleSource(source) } }`, dan **daftarkan** Job-nya: `private val oneSourceJobs = java.util.Collections.synchronizedSet(mutableSetOf<Job>())`; `oneSourceJobs += job` lalu `job.invokeOnCompletion { oneSourceJobs -= job }`. Daftar ini dipakai P10d supaya scan akun yang sedang dihapus ikut berhenti. `runSingleSource` memakai `_scanProgress` yang sama (set `isScanning = true`, `currentSourceTitle`, tambahkan hitungan baru, akhirnya `isScanning = false` hanya bila tidak ada scan lain yang berjalan) dan **menangkap semua error non-pembatalan** seperti loop di `runAllSources` (set `error`, jangan lempar). `CancellationException` tetap dilempar ulang.
4. Backfill (`backfillLikesTimestampsIfNeeded`, `backfillActedAtIfNeeded`) dipanggil di `runAllSources` masing-masing dibungkus `try { } catch (ce: CancellationException) { throw ce } catch (e: Exception) { Log.w(...) }`. Gagal backfill **tidak** boleh menghentikan `scanSource`; penanda "selesai" tetap tidak ditulis sehingga dicoba lagi scan berikutnya (perilaku sekarang dipertahankan).
5. `SourcesViewModel.saveSource` (`:112`): ganti `scanner.scanSource(insertedSource)` dengan `scanner.scanOneSource(insertedSource)`. Tidak ada `scanSource` yang boleh dipanggil dari ViewModel lagi (cari dengan `Select-String "scanSource\("` dan tempel hasilnya).
6. Pesan error: di kedua tempat yang mengisi `error = ...` pakai `SoundCloudUrlHelper.toFriendlyErrorMessage(e)`. Format lama `"Error scanning ${source.title}: ..."` **tidak** dipakai lagi; sebelum mengubah, `Select-String "Error scanning" app\src` untuk memastikan tidak ada tes lama yang menguncinya (saat saya periksa: tidak ada).

Tes baru (berkas baru `SoundCloudScannerRobustnessTest.kt`; tes lama tidak diedit), memakai pola `SoundCloudScannerTest` (`OkHttpClient` dengan `Interceptor` palsu dan `SoundCloudClient(mockClient, "fake_client_id")`, lihat `SoundCloudScannerTest.kt:259-270`):
- `scanOneSource` dengan client yang melempar `IOException`: tidak melempar, `scanProgress.error` terisi, `isScanning` akhirnya `false`.
- `scanAllActiveSources()` dipanggil dua kali berturut-turut: job yang sama, `getCollection` dipanggil sesuai **satu** scan.
- Backfill melempar `IOException`, `scanSource` tetap dipanggil dan sumber tetap ter-scan; penanda `liked_at_backfilled` **tidak** ditulis.
- `scanOneSource` saat `scanAllActiveSources` berjalan: tidak ada penulisan bersamaan (urutan terserialisasi).
Commit `F10-P1`.

### P2 — Kegagalan scan terlihat di Inbox

- `InboxViewModel`: tambah `fun dismissScanError()` yang mengosongkan `error` di `ScanProgress` (tambahkan `fun clearScanError()` di `SoundCloudScanner` yang hanya menyentuh field `error`).
- `InboxScreen.kt` (sudah punya `snackbarHostState`): `LaunchedEffect(scanProgress.error) { val msg = scanProgress.error ?: return@LaunchedEffect; snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short); viewModel.dismissScanError() }`. Pesan "Scan cancelled" (pembatalan sengaja, mis. P10d) **tidak** ditampilkan. Satu snackbar per kejadian; tidak menumpuk dengan snackbar Undo yang sudah ada (snackbar Material mengantre).
- Teks pesan tidak boleh memuat nama kelas/Exception. Tes: pesan hasil `toFriendlyErrorMessage` untuk `IOException("HTTP 503")`, `UnknownHostException`, dan `Exception()` tidak mengandung `Exception` atau `java.`.
Commit `F10-P2`.

### P3 — Validasi link: offline bukan "dead", baca isi maksimal 64 KB

Di `LinkValidator.kt` (`checkUrl`, `checkUrlWithGetFallback`; `validateLink`, `mapHttpCodeToStatus`, penanda soft-404 **tidak diubah**):

1. Konstruktor: `class LinkValidator(private val client: OkHttpClient = defaultOkHttpClient(), private val isOnline: () -> Boolean = { true })`. Di `AppContainer.kt`: `LinkValidator(isOnline = { /* ConnectivityManager.activeNetworkInfo?.isConnected == true, aman API 27 */ })`. `ACCESS_NETWORK_STATE` sudah ada di manifest.
2. Di kedua `catch (e: UnknownHostException)`: `if (isOnline()) ValidationResult("dead", null, null) else ValidationResult("error", null, null)`. Offline → `error`, yang otomatis dicek ulang di pembukaan dropdown berikutnya (`onTrackExpanded` sudah menganggap `error` perlu dicek).
3. `:148` ganti `response.body?.string()?.take(65536)?.lowercase()` dengan `response.peekBody(65_536).string().lowercase()` (membaca paling banyak 65.536 byte dari sumber, tidak memuat seluruh isi). Tutup `response` seperti sekarang (`use`).
Tes baru (berkas baru `LinkValidatorOfflineTest.kt`):
- `UnknownHostException` + `isOnline = { false }` → `error`; dengan `isOnline = { true }` → `dead` (tes lama di `LinkValidatorTest.kt:108` tetap lulus karena default `isOnline = { true }`).
- `MockWebServer` **tidak ada** di dependensi tes (`app/build.gradle.kts:155-160`) dan **tidak boleh ditambah**. Pakai `Interceptor` OkHttp yang membungkus `ResponseBody` dengan `Source` penghitung byte; server palsu mengirim 5 MB tanpa menghormati `Range`: hasil `alive`, dan jumlah byte yang benar-benar dibaca dari badan ≤ 65.536 + ukuran buffer OkHttp (laporkan angka terukur dari tes).
Commit `F10-P3`.

### P4 — Pemutaran: satu pemuat bersama, Next/Previous yang benar, headset

1. **Berkas baru `player/TrackPlaybackLauncher.kt`** (kelas biasa tanpa Android; menggantikan tiga salinan `playPreview`):
   ```kotlin
   class TrackPlaybackLauncher(
       private val player: AudioPlayer,
       private val streamResolver: StreamResolver,
       private val scope: CoroutineScope,
       private val ioDispatcher: CoroutineDispatcher
   ) {
       private var resolveJob: Job? = null
       fun play(track: TrackEntity) {
           if (player.playerState.value.currentTrack?.id == track.id) { player.togglePlayPause(); return }
           resolveJob?.cancel()
           resolveJob = scope.launch(ioDispatcher) {
               val res = streamResolver.resolveStream(track)
               ensureActive()   // hasil lama dibuang bila ada tap lagu lain
               when (res) {
                   is StreamResolutionResult.Success -> player.playPreview(track, res.streamUrl, res.isSnippet, res.snippetNotice)
                   is StreamResolutionResult.NotStreamable, is StreamResolutionResult.NetworkError ->
                       player.playError(track, "Can't play this track right now")
               }
           }
       }
   }
   ```
   `InboxViewModel`, `QueueViewModel`, `LibraryViewModel`: `playPreview(track)` mendelegasikan ke launcher milik masing-masing (`TrackPlaybackLauncher(player, streamResolver, viewModelScope, ioDispatcher)`). **Konstruktor ViewModel tidak berubah** (tes lama membuatnya langsung).
2. **Berkas baru `player/PlaybackOrder.kt`** (fungsi murni):
   ```kotlin
   /** Indeks lagu yang diputar setelah ini; null = tidak ada. lastIndex = posisi terakhir lagu yang sedang diputar saat masih ada di daftar (-1 bila belum pernah). */
   fun nextPlayIndex(ids: List<Long>, currentId: Long?, lastIndex: Int): Int? {
       if (ids.isEmpty()) return null
       if (currentId == null) return 0
       val i = ids.indexOf(currentId)
       return when {
           i >= 0 -> if (i + 1 < ids.size) i + 1 else null
           lastIndex >= 0 -> if (lastIndex < ids.size) lastIndex else null   // lagu hilang: yang menggeser ke posisi itu
           else -> 0                                                       // lagu asing (dari tab lain): perilaku lama
       }
   }
   fun previousPlayIndex(ids: List<Long>, currentId: Long?, lastIndex: Int): Int? {
       if (ids.isEmpty()) return null
       if (currentId == null) return 0
       val i = ids.indexOf(currentId)
       return when {
           i >= 0 -> if (i > 0) i - 1 else null
           lastIndex >= 1 -> (lastIndex - 1).coerceAtMost(ids.size - 1)
           lastIndex == 0 -> null
           else -> 0
       }
   }
   ```
   Tiap ViewModel menyimpan `private var lastIndex = -1`, diperbarui di `playPreview` dan setelah `next/previous` memilih lagu (`lastIndex = indeksTerpilih`). `playNext/playPrevious` memakai dua fungsi di atas. **Tes lama** yang menguji kasus "lagu asing → mulai dari lagu pertama" (`InboxViewModelTest` ±277–287, Queue/Library setara) harus tetap lulus tanpa diedit **pada P4**; bila tidak, **berhenti dan laporkan**. (Setelah P11b, izin di P11 butir 9 berlaku: tes yang membaca `.tracks` boleh diubah cara bacanya, maknanya tetap.)
3. `AudioPreviewPlayer.kt:141`: tambahkan **satu baris** `.setHandleAudioBecomingNoisy(true)` pada rantai `ExoPlayer.Builder(context)`. 
4. **Lanjut otomatis (A7):** di `onPlaybackStateChanged`, cabang `Player.STATE_ENDED` (`:98-101`), setelah dua baris yang sudah ada (`isPlaying = false, currentPositionMs = 0L` dan `stopProgressTracker()`), tambahkan `onNextCallback?.invoke()`. Itu callback yang sama dengan tombol Next, jadi aturan tab terpilih dan `PlaybackOrder` otomatis berlaku. Lagu terakhir di daftar: `nextPlayIndex` mengembalikan `null`, tidak ada lanjutan (berhenti seperti sekarang); tombol play setelahnya tetap memutar ulang (`:280`). Bila `onNextCallback == null` (Activity tidak aktif), tidak lanjut dan **jangan diakali**; catat di laporan. Tidak ada perubahan lain di berkas itu.
Tes baru: `PlaybackOrderTest` (daftar kosong; `currentId = null`; di tengah; di ujung → null; lagu hilang dengan `lastIndex` 2 dari daftar 5 → 2; `lastIndex` di luar daftar → null; lagu asing → 0; `previous` dari indeks 0 → null; `previous` saat hilang dengan `lastIndex = 0` → null) dan `TrackPlaybackLauncherTest` (tap A lalu B sebelum A selesai resolve: hanya B yang masuk `player.playPreview`; tap lagu yang sedang diputar: `togglePlayPause`, tanpa resolve).
Tes untuk butir 4: tulis hanya bila `AudioPreviewPlayer` bisa dibuat di Robolectric **tanpa mengubah konstruktor**; bila tidak, tulis "lanjut otomatis tidak teruji otomatis" di laporan (kasus akhir daftar sudah tercakup `PlaybackOrderTest`).
Commit `F10-P4`.

### P5 — Keadaan bertahan, ViewModel dibersihkan benar, komposisi hemat

1. **Berkas baru `ui/DjViewModelFactory.kt`**: `ViewModelProvider.Factory` yang membuat `InboxViewModel`, `QueueViewModel`, `LibraryViewModel`, `SourcesViewModel` dari `AppContainer` dengan argumen **bernama** (urutan konstruktor tidak boleh tertukar). Tipe lain → `IllegalArgumentException`.
2. `Navigation.kt:63-94`: ganti `remember(container) { XViewModel(...) }` dengan `val factory = remember(container) { DjViewModelFactory(container) }` lalu `val inboxViewModel: InboxViewModel = viewModel(factory = factory)` (dan tiga lainnya). `selectedTab` → `rememberSaveable { mutableStateOf(AppTab.INBOX) }`.
3. `Navigation.kt`: `val hasTrack by remember { derivedStateOf { playerState.currentTrack != null } }` tepat setelah `:103`, dipakai **hanya** pada `listBottomPadding(hasTrack = ...)` (`:159`, di dalam lambda konten `Scaffold`, cakupan yang memuat seluruh layar tab). Syarat `if (playerState.currentTrack != null)` (`:188`) dan `playerState = playerState` (`:190`) **dibiarkan**: `ExpandablePlayer` memang butuh state yang berubah 4× per detik, jadi cakupan itu tetap dikomposisi ulang. Hasilnya hanya mengecilkan cakupan layar tab, bukan nol rekomposisi. `listBottomPadding` tidak diubah.
4. Tes: `DjViewModelFactoryTest` (empat tipe terbuat; tipe asing melempar). Tes `Navigation`/`listBottomPadding` lama tetap lulus.
Laporan wajib: tulis "perilaku setelah pembuatan ulang layar **tidak terukur** di HP; hanya terbukti lewat kode dan tes pabrik".
Commit `F10-P5`.

### P6 — `SoundCloudClient`: panggilan bisa dibatalkan, `client_id` diingat

1. Ganti `client.newCall(request).execute()` di `executeWithClientIdRetry` dengan fungsi `suspend fun Call.awaitResponse(): Response` (privat di berkas yang sama) memakai `suspendCancellableCoroutine` + `invokeOnCancellation { cancel() }` dan `enqueue`. Perilaku lain (retry satu kali pada 401, pesan `IOException("SoundCloud API error: HTTP …")`) **tidak berubah**, karena `toFriendlyErrorMessage` bergantung pada teks itu.
2. `client_id` diingat di tabel `settings` yang sudah ada (kunci `soundcloud_client_id`; **tanpa perubahan skema**): `SoundCloudClient` menerima `loadClientId: suspend () -> String?` dan `saveClientId: suspend (String) -> Unit` (default no-op supaya tes lama tidak berubah). `getClientId()` mencoba memori → `loadClientId()` → `extractClientIdFromWeb()` → `FALLBACK_CLIENT_ID`; hasil `extractClientIdFromWeb()` disimpan. `invalidateClientId()` juga menghapus yang tersimpan. `AppContainer` menyambungkan ke `repository.getSetting/setSetting`.
3. `getStreamUrl`: `track_authorization` di-URL-encode (`URLEncoder.encode(trackAuth, "UTF-8")`).
Tes baru: pembatalan coroutine membatalkan `Call` (pakai `OkHttpClient` dengan `Interceptor` yang menunda); `client_id` tersimpan dipakai tanpa memanggil halaman utama; 401 → id tersimpan dibuang dan diganti.
Commit `F10-P6`.

### P7 — Bersihkan kode mati (satu kali, rapi)

**Aturan ketat: hapus hanya yang terbukti tak terpakai.** Sebelum menghapus tiap berkas/fungsi, jalankan `Select-String` nama simbolnya di `app\src\main` dan `app\src\test` dan tempel hasilnya.
1. Hapus dari folder kerja (belum ada di git, cukup hapus): `app\src\main\java\com\djlibandro\analysis\` (8 berkas), `app\src\test\java\com\djlibandro\analysis\` (5 tes), `native\`, `ui\library\AnalysisQueueHeader.kt`, `ui\library\EditBpmKeyDialog.kt`. Sebelum itu pastikan **tidak ada** berkas yang ter-track memanggilnya (`git grep -n "djlibandro.analysis"`: harus kosong; saat saya periksa, hanya `FIX-2_PROMPT.md` dan `docs/LOG-SESI.md` yang menyebut, itu dokumen). `app/build.gradle.kts` tidak punya `externalNativeBuild`/CMake, jadi `native/` aman dihapus; `AndroidManifest.xml` tidak mendeklarasikan `AnalysisService`.
2. `git rm` `docs/benchmark/` (BPM) dan `app/src/main/java/com/djlibandro/ui/components/NowPlayingSheet.kt`. **Izin eksplisit mengedit tes lama untuk ini saja:** hapus tepat satu baris `assertTrue(content.contains("Lcom/djlibandro/ui/components/NowPlayingSheetKt;"))` di `OptimizationAssetsTest.kt` dan entri `NowPlayingSheetKt` di `baseline-prof.txt`; tes `testBaselineProfile_allDeclaredClassesExistOnClasspath` tetap harus lulus. Hapus juga entri `analysis/*` di `baseline-prof.txt` bila ada.
3. DAO/Repository: hapus fungsi yang **nol** pemakaian di `main` dan `test` setelah butir 1–2. **Terverifikasi nol di zip:** `deleteLink`, `getAll` (SettingsDao), `getCrateIdsForTrack`, `getInboxTracksHasLink`, `getQueueTracks`, `getSourceByScIdAndKind`, `getTracksWithLinksByStateHasLink`, `insertLinks`, `insertSources`, `insertTracks`, `updateCrate`, `updateLink`, `updateTrack`, `checkAndPerformFix2Reanalysis`. **Jangan hapus:** `getTracksByStateHasLink` (dipakai 1 tes) dan fungsi yang dipakai tes lama (mis. `getCurrentlyAnalyzingTrack`, `getPendingAnalysisCount`, `resetAnalyzingToPending`, `updateTrackBpmManual`). `getInboxTracksWithLinks`, `getInboxTracksWithLinksHasLink`, `getUncheckedDownloadLinks`, `resetAllSourceScanMarkers` **tidak terbukti mati** di zip: hapus hanya bila `Select-String` agen menunjukkan nol. Kueri analisis lain (`getNextPendingLibraryTrack`, `updateTrackAnalysis*`, `updateTrackKeyManual`, dst.) hanya bila nol pemakaian setelah butir 1–2. Fungsi yang **masih dipakai tes lama** dibiarkan (tes lama tidak diedit) dan dilaporkan. **Entity, kolom, `@Database(version = 3)`, `MIGRATION_1_2`, `MIGRATION_2_3` tidak diubah** (A4); setelah penghapusan, `Select-String "version = 3" AppDatabase.kt` tetap muncul.
4. `LibraryViewModel`: satu `val allCrateTracks = repository.getAllCrateTracks().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())` dipakai bersama oleh `crateTrackMap`, `crateTrackCounts`, dan `combine` untuk `tracks` (sekarang tiga pengamat Room terpisah). Hasil keluaran ketiga flow harus identik (tes lama `LibraryViewModelTest` lulus tanpa diedit).
5. `ndk { abiFilters }` di `app/build.gradle.kts`: **jangan diubah**. Laporkan hasil `unzip -l` APK rilis untuk berkas `.so` (ada/tidak) sebagai informasi.
6. Laporkan: jumlah baris sebelum/sesudah (`git diff --stat`), daftar tes yang ikut terhapus (nama berkas + jumlah; `analysis/` = 28 `@Test` di 5 berkas), dan jumlah tes sebelum/sesudah.
Commit `F10-P7` (boleh dipecah `F10-P7a` untuk penghapusan berkas, `F10-P7b` untuk DAO/Repository).

### P7c — Buang kode diagnosa pemutar (tanpa mengubah perilaku)

Dikerjakan **setelah** P1–P7b dan **sebelum** P8, dalam commit sendiri `F10-P7c` supaya bisa dibatalkan terpisah. Aturan: perilaku pemutar harus identik; yang hilang hanya log, HUD, dan saklar uji.
- Hapus berkas: `ui/diag/PlayerDiag.kt` (termasuk `PlayerDiagHud`) dan `app/src/test/java/com/djlibandro/ui/diag/PlayerDiagTest.kt` (izin eksplisit menghapus tes lama ini). Hapus baris `buildConfigField("boolean", "PLAYER_DIAG", ...)` di `app/build.gradle.kts:32` (`buildFeatures.buildConfig` dibiarkan). Hapus blok `if (BuildConfig.PLAYER_DIAG) { PlayerDiag.init(this) }` di `MainActivity.kt:17-19`. Hapus entri `Lcom/djlibandro/ui/diag/PlayerDiag;` dan `...PlayerDiagKt;` di `baseline-prof.txt` (baris ±101-102).
- `ExpandablePlayer.kt`: hapus semua `PlayerDiag.log(...)` (±25 titik, mis. baris 155, 173, 180, 182, 199, 241, 253, 267, 271, 307, 324, 330, 333, 344, 362, 375, 503, 515, 575, 641), penghitung rekomposisi `expandablePlayerRecompCount` / `regularRecompCount` beserta blok yang hanya memakainya, blok `if (BuildConfig.PLAYER_DIAG) { PlayerDiag.init(context) }` (±158), blok `if (BuildConfig.PLAYER_DIAG) { PlayerDiagHud(...) }` (±591), dan dua impor `PlayerDiag`, `PlayerDiagHud`.
- Ekspresi bersyarat disederhanakan **persis** begini (terverifikasi di zip: baris 436, 460, 721, 754 persis berbentuk ini; penghitung rekomposisi di 152–155 dan 638–641; `ExpandablePlayer.kt` memuat 28 kemunculan `PlayerDiag`; bila bentuknya berbeda, berhenti dan laporkan): `clip = !BuildConfig.PLAYER_DIAG || !PlayerDiag.noClip` → `clip = true`; `isExpanded = isGradientExpanded && (!BuildConfig.PLAYER_DIAG || !PlayerDiag.noGradientLoop)` → `isExpanded = isGradientExpanded`; pada dua modifier marquee (±721, ±754) buang hanya bagian `(!BuildConfig.PLAYER_DIAG || !PlayerDiag.noMarquee)` sehingga syaratnya tinggal `isOpen`.
- `GradientField.kt` (±187-251) dan `MorphingArtwork.kt` (±39-47): hapus hanya `PlayerDiag.log(...)` dan, di `MorphingArtwork`, pendengar Coil yang tidak punya fungsi lain; pertahankan semua logika lainnya.
- **Bukti wajib:** tempel `git show --stat F10-P7c` dan `git show F10-P7c -- app/src/main/java/com/djlibandro/ui/components/ExpandablePlayer.kt app/src/main/java/com/djlibandro/ui/components/GradientField.kt app/src/main/java/com/djlibandro/ui/components/MorphingArtwork.kt`. Setiap baris `-` harus mengandung `PlayerDiag`, `PLAYER_DIAG`, `RecompCount`, atau berupa ekspresi yang disederhanakan seperti di atas; setiap baris `+` hanya hasil penyederhanaan itu. Ada baris lain → berhenti dan laporkan.
- **Tidak boleh berubah:** `playerFrame`, `PlayerSpring`, rumus geometri, `cardClipCorner`, `shouldDismissPlayer`, `scrollDeltaToReveal`, `PlayerAnimMillis`. Semua tes geometri lama lulus tanpa diedit.
- Setelah selesai: `Select-String -Path app\src\*,app\build.gradle.kts -Pattern "PlayerDiag|PLAYER_DIAG|playerDiag"` (rekursif) harus kosong. Tulis di laporan: "perilaku pemutar tidak diubah; kebenarannya di HP bergantung pada uji regresi Malik (butir 1 uji bawah)".
Commit `F10-P7c`.

### P10 — Ketahanan dan skala jangka panjang

Dikerjakan **setelah** P7c dan **sebelum** P11. Satu commit per butir kecil (`F10-P10a`, `F10-P10b`, `F10-P10c`, `F10-P10d`).

**P10a — Scan atomik dan tahan gangguan** (`SoundCloudScanner.kt`, `DjRepository.kt`, `SoundCloudClient.kt`)
1. `DjRepository`: `suspend fun <T> inTransaction(block: suspend () -> T): T = database.withTransaction { block() }` (`room-ktx` sudah ada; konstruktor **tidak berubah**, `database` sudah menjadi propertinya).
2. `saveTrackItem` (`:321-370`): hitung `links = linkExtractor.extractLinks(...)` **sebelum** transaksi (CPU murni, tanpa jaringan), lalu bungkus `insertTrack` + `addTrackToSource` + semua `insertLink` dalam satu `repository.inTransaction { }`. Nilai kembalian dan cabang `existing != null` identik. **Dilarang:** panggilan jaringan di dalam transaksi; mengubah `stopIncremental`, `reconcileRecentUnlikes`, `updateScanProgress`.
3. Percobaan ulang di `SoundCloudClient.executeWithClientIdRetry` (atau pembungkus tipis di atasnya): untuk `IOException` jaringan sementara (timeout, `SocketException`, 5xx kecuali 501) ulang maksimal 2 kali dengan jeda 1 dtk lalu 3 dtk, memakai `delay` yang bisa dibatalkan. **Tidak** diulang: 401 (jalur `client_id` yang sudah ada), 404, 403. Pesan `IOException("SoundCloud API error: HTTP …")` tidak berubah.
4. HTTP 429 (dan 503 setelah dua kali ulang): hentikan **seluruh** `runAllSources` (jangan lanjut ke akun berikutnya), isi `error` lewat `toFriendlyErrorMessage` (429 sudah dipetakan ke "SoundCloud isn't responding. Try again in a moment.", sesuai `PRD.md` §12.4: bahasa biasa + langkah berikutnya); **tanpa teks baru**. Progres halaman yang sudah tersimpan tetap dipakai scan berikutnya.
Tes baru (`SoundCloudScannerRobustnessTest.kt`, tambahan di berkas P1): trigger SQLite (`CREATE TRIGGER ... BEFORE INSERT ON links BEGIN SELECT RAISE(ABORT, 'x'); END`, dijalankan lewat `openHelper.writableDatabase` pada Room in-memory, tanpa mengubah kode produksi) yang membuat `insertLink` gagal → tidak ada lagu tanpa `track_sources` (transaksi batal); `IOException` dua kali lalu sukses → halaman tetap tersimpan, `error` kosong; 429 pada akun ke-1 dari 3 → `getCollection` akun 2 dan 3 **tidak** dipanggil, `error` berisi pesan itu, `isScanning` akhirnya `false`.

**P10b — Jejak crash dan skema** 
b1. `DjLibAndroApplication.onCreate`: `val old = Thread.getDefaultUncaughtExceptionHandler()`; pasang handler yang menulis stack trace + versi aplikasi + waktu ke `filesDir/crash/last_crash.txt` (timpa, maksimal 64 KB, seluruhnya dibungkus `try/catch` supaya handler tidak melempar), lalu `old?.uncaughtException(t, e)`. Tidak ada library baru, tidak ada kirim jaringan.
b2. `SourcesScreen.kt`: bila `last_crash.txt` ada, **satu baris** teks kecil "Copy last crash log" (menyalin isi ke clipboard, lalu menghapus berkas). Pakai gaya baris dan warna yang sudah ada di layar itu; **tidak mengubah** ukuran elemen lain. Tes: fungsi tulis/baca/hapus log (berkas sementara), potong 64 KB.
b3. `AppDatabase.kt:33` `exportSchema = true`; di `app/build.gradle.kts` blok `ksp { arg("room.schemaLocation", "$projectDir/schemas") }`; commit `app/schemas/.../3.json` (di-`git add` per berkas). **Versi tetap 3**, tanpa migrasi baru, entity tidak berubah. Bukti: `Select-String "version = 3"` masih ada dan berkas `3.json` terbentuk dari build.

**P10c — Uji beban (informasi, bukan klaim)**
6. Berkas baru `LargeLibraryLoadTest.kt` (Room in-memory + Robolectric seperti tes DB yang ada): isi 5.000 lagu, 20 sumber, 100 crate, tautan acak; periksa **hanya kebenaran** (hitungan Inbox/Queue/Library, hasil `searchTracks`, hapus satu sumber tidak menghapus lagu); **catat** waktu per kueri di laporan sebagai informasi (tidak boleh ada `assert` pada waktu, supaya tidak rapuh).
7. Tulis di laporan: batas beban yang teruji hanya 5.000 lagu di mesin pengembangan, **bukan** di J7. Daftar besar ditangani Paging di P11.

**P10d — Hapus sumber membersihkan lagu Inbox (keputusan Malik; A12)** (`SourceDao.kt`, `DjRepository.kt`, `SourcesViewModel.kt`, `SourcesScreen.kt`, `SoundCloudScanner.kt`)
8. `SourceDao`: `@Query("DELETE FROM tracks WHERE state = 'inbox' AND id IN (SELECT track_id FROM track_sources WHERE source_id = :sourceId) AND id NOT IN (SELECT track_id FROM track_sources WHERE source_id != :sourceId)") suspend fun deleteInboxOnlyTracksOfSource(sourceId: Long): Int`. `DjRepository.deleteSourceAndInboxTracks(id) = inTransaction { sourceDao.deleteInboxOnlyTracksOfSource(id); sourceDao.deleteSourceById(id) }`; `SourcesViewModel.deleteSource` memanggilnya. Link ikut terhapus lewat `CASCADE`. Lagu di Queue/Library dan lagu yang juga berasal dari sumber lain **tidak** dihapus.
9. Bila scan sedang berjalan: tambah `SoundCloudScanner.cancelAllScansAndJoin()` yang membatalkan `activeScanJob` **dan** semua Job di `oneSourceJobs` (scan akun baru dari `scanOneSource`, P1 butir 3), `joinAll` untuk semuanya, lalu `clearScanError()`. `SourcesViewModel.deleteSource` memanggilnya sebelum penghapusan. Alasan: tanpa `oneSourceJobs`, scan awal akun yang baru ditambah dan sedang dihapus tidak akan berhenti. Scan tidak dimulai ulang otomatis; "Scan cancelled" tidak muncul sebagai kegagalan.
10. `SourcesScreen.kt:310`: teks dialog hapus (English, `PRD.md` §3 butir 14): "Tracks from this source that are still in Inbox will be removed. Tracks in Queue and Library are kept." Hanya teks; ukuran dan tombol tidak berubah.
Tes: lagu hanya dari sumber itu di Inbox → terhapus beserta link; lagu dari dua sumber → tetap; lagu Queue/Library dari sumber itu → tetap; `crate_tracks` tidak berubah; hapus saat `scanAllActiveSources` berjalan **dan** saat `scanOneSource` untuk sumber itu berjalan → scan berhenti dan `error` kosong.

Commit `F10-P10a`, `F10-P10b`, `F10-P10c`, `F10-P10d`.

### P11 — Paging 3: daftar besar tidak dimuat sekaligus (keputusan Malik; `PRD.md` §13)

Dikerjakan **setelah** P10 dan **sebelum** P8. Tiga commit supaya bisa dibatalkan terpisah: `F10-P11a` (tambah, belum dipakai), `F10-P11b` (pindahkan ViewModel dan layar), `F10-P11c` (hapus yang tak terpakai). **Tampilan tidak boleh berubah sama sekali** (ukuran, jarak, warna, header, urutan baris).

**P11a — Fondasi (belum dipakai UI)**
1. Dependensi: di `gradle/libs.versions.toml` tambah satu `paging` dan entri `androidx-paging-compose` dan `androidx-paging-testing` (tes); `androidx-room-paging` sudah ada di katalog (versi = `room`), tambahkan ke `app/build.gradle.kts`. **Versi:** pilih rilis **stabil** terbaru yang umurnya ≥ 14 hari, setelah membuka `https://developer.android.com/jetpack/androidx/releases/paging` dan menempel barisnya di laporan. Dari pencarian saya, halaman rilis menampilkan 3.5.1 sebagai stabil terbaru (3.5.0 sebelumnya); halaman itu tidak menampilkan tanggal dan saya tidak menemukan 3.5.2, jadi **agent yang memastikan versi dan umurnya**. Pastikan cocok dengan Kotlin, `compileSdk = 36`, BOM Compose, dan Room 2.7.2. Bila ada konflik: **berhenti dan laporkan**. Laporkan ukuran APK sebelum/sesudah (acuan: 3,45 MB di `ACUAN.md` §11).
2. `TrackDao`: tambah (SQL **disalin persis** dari kueri yang ada, hanya tipe kembalian berbeda):
   - `getFilteredInboxTracksWithLinksPaged(scId, kind, actedAtMin, actedAtMax, hasLink): PagingSource<Int, TrackWithLinks>` (`@Transaction`, dari `:186-200`) dan `getFilteredInboxTrackIds(...)`: `Flow<List<Long>>` (`SELECT t.id` dengan FROM/WHERE/GROUP BY/ORDER BY yang sama).
   - `getQueueTracksWithLinksPaged()` (`state = 'queue' ORDER BY state_changed_at DESC`) dan `getQueueTrackIds()`.
   - Library lewat `@RawQuery(observedEntities = [TrackEntity::class, CrateTrackCrossRef::class])`: `getLibraryTracksPaged(query: SupportSQLiteQuery): PagingSource<Int, TrackEntity>` dan `getLibraryTrackIds(query): Flow<List<Long>>`. Bila Room 2.7.2 tidak mendukung `@RawQuery` + `PagingSource` di proyek ini: **berhenti dan laporkan**, jangan menebak alternatif.
3. Berkas baru `data/db/LibraryQueryBuilder.kt` (fungsi murni, tanpa Android): `build(crateId: Long?, query: String, sort: LibrarySortOrder, idsOnly: Boolean): SimpleSQLiteQuery`.
   - Dasar: `SELECT t.* FROM tracks t` (atau `SELECT t.id`), bila `crateId != null` tambah `INNER JOIN crate_tracks ct ON ct.track_id = t.id AND ct.crate_id = ?`, `WHERE t.state = 'library'`.
   - Pencarian: `query.trim()` dipecah per spasi (token kosong dibuang). Aturan lama `fullText.contains(q) || semua token terkandung` **setara** dengan "semua token terkandung" (frasa utuh mengandung tiap token), jadi cukup per token: `AND (t.artist || ' ' || t.title) LIKE ? ESCAPE '\'` dengan argumen `%token%` dan karakter `%`, `_`, `\` di token di-escape. SQLite `LIKE` mengabaikan huruf besar/kecil hanya untuk A–Z (**batas yang diketahui, keputusan Malik: huruf non-Latin sedikit**; tulis di `ACUAN.md`).
   - Urutan (tie-break akhir selalu `t.state_changed_at DESC, t.id DESC` supaya halaman stabil): `DATE_ADDED` → `t.state_changed_at DESC, t.id DESC`; `TITLE` → `LOWER(t.title) ASC, LOWER(t.artist) ASC, ...`; `ARTIST` → `LOWER(t.artist) ASC, LOWER(t.title) ASC, ...`.
4. `DjRepository`: fungsi `...Paged(...)`: `Flow<PagingData<T>>` dari `Pager(PagingConfig(pageSize = 40, initialLoadSize = 80, prefetchDistance = 40, enablePlaceholders = false)) { dao... }.flow`. Angka ini titik awal **tidak terukur**; jangan diubah tanpa pengukuran. Plus wrapper `...Ids`.
5. **Tes paritas (wajib sebelum P11b):** `PagingParityTest.kt` mengisi data acak (±300 lagu, beberapa sumber, crate, link, tanggal) dan membuktikan hasil Paging (`asSnapshot`, paging-testing) **sama urutan dan isinya** dengan kueri lama untuk: Inbox (All, Has link, filter tanggal, akun, kind), Queue, Library (tiga sort, pencarian satu dan dua token, token berisi `%` dan `_`, filter crate, kombinasi). Satu-satunya selisih yang boleh: huruf non-ASCII beda kapital (tes terpisah yang mendokumentasikannya). Selisih lain → **berhenti dan laporkan**. Tes `LibraryQueryBuilderTest` (string SQL dan argumen untuk kombinasi di atas).
Commit `F10-P11a`.

**P11b — Pindahkan ViewModel dan layar**
6. `InboxViewModel`, `QueueViewModel`, `LibraryViewModel`: ganti `val tracks: StateFlow<List<...>>` dengan `val pagedTracks: Flow<PagingData<...>> = <filter>.flatMapLatest { repository.xxxPaged(...) }.cachedIn(viewModelScope)` dan `val orderedIds: StateFlow<List<Long>>` (`SharingStarted.Eagerly`, hanya Long, bukan baris penuh). **Konstruktor tidak berubah.** Library: kolom pencarian melewati `.debounce(250)` sebelum membuat kueri; sort/crate tidak di-debounce.
7. `playNext`/`playPrevious` (dan `lastIndex` dari P4): daftar sumbernya `orderedIds.value` (menggantikan `currentList`); lagu dimuat dengan `repository.getTrackById(id)` lalu `launcher.play`. Next/Previous harus tetap bekerja melewati batas halaman (lagu ke-40, ke-80). `Navigation.kt` tidak berubah.
8. Layar: `val items = viewModel.pagedTracks.collectAsLazyPagingItems()`; `LazyColumn { items(count = items.itemCount, key = items.itemKey { it.track.id }, contentType = items.itemContentType { "<nama lama>" }) { i -> val row = items[i] ?: return@items; <baris yang sama> } }`. Nama `contentType` lama dipertahankan (`track_row`, `queue_track_row`, `library_track_row`). Keadaan kosong dan `titleAlpha`: `items.loadState.refresh is LoadState.NotLoading && items.itemCount == 0` (menggantikan `tracks.isEmpty()`; efek samping baik: tidak ada kilatan "kosong" saat memuat pertama). Pull-to-refresh, Undo, snackbar, `ListStateStore`: tidak berubah.
9. **Izin eksplisit mengedit tes lama** yang membaca `.tracks.value`/`.tracks.first()`: `InboxViewModelTest` (12), `LibraryViewModelTest` (11), `QueueViewModelTest` (4). Maknanya dipertahankan; dibaca lewat `orderedIds` atau `asSnapshot()`. Tempel daftar tes yang diubah (nama + alasan). Tes lain tidak boleh diedit.
Commit `F10-P11b`.

**P11c — Bersih-bersih**
10. Hapus kueri DAO/Repository `Flow<List<TrackEntity|TrackWithLinks>>` yang nol pemakaian setelah P11b (bukti `Select-String`); `PagingParityTest` diubah dari membandingkan dengan kueri lama menjadi membandingkan dengan nilai yang diharapkan (hasil kueri lama dicatat sebagai data tetap sebelum dihapus). Fungsi yang masih dipakai tes lama dibiarkan dan dilaporkan.
11. Tulis di laporan: "perilaku scroll dan memori di HP **tidak terukur**"; tempel hasil `dumpsys gfxinfo` sebelum/sesudah bila HP ada (gulir Inbox/Library 10×).
Commit `F10-P11c`.

### P12 — Hasil audit layar non-pemutar (keputusan Malik): peran elemen ketuk dan resolve ganda

Dikerjakan **setelah** P11 (supaya tidak bentrok dengan perubahan layar di P11b) dan **sebelum** P8. **Tanpa perubahan tampilan.** Tiga commit: `F10-P12a`, `F10-P12b`, `F10-P12c`.

**P12a — Peran elemen yang bisa diketuk (TalkBack)**
1. Bukti: `Select-String "semantics|Role\.|onClickLabel" app\src\main -Recurse` kosong (saat saya periksa: nol hasil). Tambahkan **hanya** argumen `role` pada `clickable(...)` yang sudah ada, nama fungsi dicocokkan ulang bila nomor baris bergeser setelah P11b (nomor di bawah dari zip build 14): `Role.Button` untuk `HeaderPill.kt:44`, `BackToTopButton.kt:49`, `AppTextButton.kt:51`, `AppleMusicButton.kt:62`, `LinkStatusInline.kt:86`, `TrackRow.kt:118, 193, 296, 380`, `LibraryTrackRow.kt:93, 148`, `QueueTrackRow.kt:123, 197, 227, 260, 380, 447`, `CrateChipRow.kt:71, 91, 121`, `CrateDialogs.kt:422, 455`, `SourcesScreen.kt:118, 361`, `InboxScreen.kt:334`, `InboxAccountsView.kt:138`, `DateFilterBottomSheet.kt:191`; `Role.Tab` untuk `SegmentedControl.kt:65` dan `AppBottomBar.kt:94`. **Tidak disentuh:** `MiniPlayer.kt`, `ExpandablePlayer.kt` (dilarang), `PlayerIconButton.kt` (dipakai pemutar), `ElasticSliders.kt`. Baris `CrateDialogs.kt:422` (centang crate) tetap `Role.Button`: peran `Checkbox` butuh keterangan status, itu fitur baru dan tidak ditambahkan.
2. **Bukti wajib:** `git show F10-P12a`. Setiap baris `-` dan `+` hanya beda karena penambahan `role = Role.…` (dan satu impor `androidx.compose.ui.semantics.Role` per berkas). Ada selisih lain → berhenti dan laporkan. Tidak boleh ada perubahan ukuran, warna, jarak, atau perilaku.
3. Agent mendaftar semua `contentDescription = null` yang tersisa setelah P7 (di zip ada 16, 4 di antaranya tidak saya lihat) dan menulis di laporan untuk tiap satu: dekoratif (di samping teks atau gambar) atau tidak. **Tidak diubah.**
4. Dicatat di `ACUAN.md` §10 sebagai "keputusan Malik, tidak diubah": tombol ikon header 44dp (`LibraryScreen.kt:134, 148`, `InboxScreen.kt:148`) di bawah anjuran Material 48dp, Malik memilih tetap 44dp; tinggi tombol pil tetap 40dp (`QueueTrackRow.kt:224, 257`) sementara teks mengikuti ukuran huruf sistem (belum diuji, lihat uji 20).

**P12b — Sources: resolve ganda**
5. `SourcesViewModel`: `private var resolveJob: Job? = null`. Di `resolveUrl`, setelah dua pengecekan awal (kosong, `/you`): `resolveJob?.cancel()`; simpan hasil `launch` ke `val job`, lalu `resolveJob = job` dan `job.invokeOnCompletion { if (resolveJob === job) _isResolving.value = false }`; hapus `_isResolving.value = false` dari blok `finally` (blok `finally` dibuang atau dikosongkan). `clearDialogState()` juga memanggil `resolveJob?.cancel()` dan tetap mengosongkan tiga state-nya. Teks pesan, `toFriendlyErrorMessage`, dan `SourcesScreen.kt` **tidak berubah**. Konstruktor tidak berubah (P5 membuatnya lewat pabrik).
6. Tes baru `SourcesViewModelResolveTest.kt` (folder `ui/sources` belum punya tes): dua `resolveUrl` berurutan, yang pertama ditunda → hanya hasil kedua masuk `resolvedData`; `clearDialogState()` saat resolve berjalan → `isResolving` akhirnya `false`, `resolvedData` tetap kosong. Bila `SourcesViewModel` tidak bisa dibuat dengan fake **tanpa mengubah konstruktor**, tulis "tidak teruji otomatis" di laporan; jangan mengubah konstruktor.

**P12c — Batas panjang nama crate: 40 karakter (keputusan Malik; angka 40 dari saya, Malik boleh menggantinya sebelum agent berjalan)**
7. Berkas baru `ui/library/CrateName.kt`: `const val CRATE_NAME_MAX_LENGTH = 40` dan fungsi murni `fun capCrateName(input: String): String` = `input.take(CRATE_NAME_MAX_LENGTH)`, lalu bila karakter terakhir hasilnya `isHighSurrogate()` buang satu karakter itu (supaya emoji tidak terbelah).
8. `CrateDialogs.kt`: pada `onValueChange` **kedua** dialog (New Crate dan Rename Crate) ganti `crateName = it` dengan `crateName = capCrateName(it)`. Tidak ada elemen UI baru, tidak ada penghitung; ukuran tidak berubah. Nama crate lama yang lebih panjang tetap utuh dan tetap bisa dipakai; ia baru terpotong ke 40 karakter bila Malik mengedit namanya di dialog Rename.
9. `LibraryViewModel.createCrate` dan `renameCrate`: setelah pengecekan kosong dan sebelum `viewModelScope.launch`, `if (trimmed.length > CRATE_NAME_MAX_LENGTH) { onResult(false, "Crate name must be 40 characters or fewer"); return }` (English, pola sama dengan pesan yang ada). `DjRepository.insertCrate` dan `renameCrate` **tidak diubah** (tes lama memanggilnya langsung).
10. Tes baru `CrateNameLimitTest.kt` (tes lama tidak diedit): `capCrateName` pada 39, 40, 41 karakter; emoji di batas 40 tidak terbelah; `createCrate` 40 karakter berhasil, 41 karakter gagal dengan pesan itu dan tanpa baris baru di database; 41 karakter yang berakhir spasi (jadi 40 setelah `trim`) berhasil; `renameCrate` 41 karakter gagal; crate 55 karakter yang dimasukkan lewat `repository.insertCrate` tetap terbaca.
Commit `F10-P12c`.

### P8 — Kerapian repositori

- Tambah `.gitattributes` berisi `* text=auto` (menghentikan kebisingan akhir baris di Windows). **Jangan** menormalkan ulang seluruh riwayat.
- `git checkout -- app/src/test/java/com/djlibandro/ui/components/PlayerTransitionMathTest.kt` **hanya bila** `git diff -w --ignore-cr-at-eol` untuk berkas itu kosong (bukti dari P0); jika tidak kosong, jangan sentuh dan laporkan.
- Tambahkan ke `.gitignore`: `/caveman-3.0.0/`, `/ponytail-4.10.0/`, `/superpowers-7.0.0/`, `/ui-ux-pro-max-skill-2.15.0/`, `/no-ai-slop-plugin-1.0.6/`, `/*.zip` (salinan skill di akar yang menggandakan `skills/` dan `.agent/skills/`; **jangan dihapus dari disk**).
- Satu commit dokumen: `FIX-5_PROMPT.md` … `FIX-10_PROMPT.md` dan `apple-music.design.md` yang masih `??`, di-stage per berkas.
Commit `F10-P8`.

### P9 — Dokumen dan rilis 1.2.0

- `app/build.gradle.kts`: `versionCode = 15`, `versionName = "1.2.0"`. Bangun normal; tempel `Select-String` yang menunjukkan `PLAYER_DIAG` **sudah tidak ada** di `app\src`, `app\build.gradle.kts`, dan `BuildConfig.java` rilis.
- `testDebugUnitTest` (jumlah sebelum dan sesudah dilaporkan, 0 gagal), `assembleRelease`, tempel keluaran nyata `Get-ChildItem app\build\outputs\apk\release`, `apksigner verify --verbose --min-sdk-version 27`, `aapt2 dump badging | findstr "versionName versionCode"` (harus `15` dan `1.2.0`); konfirmasi APK lebih baru dari commit terakhir (`git log -1 --format=%cd`).
- `ACUAN.md`: perbarui **hanya bagian yang berubah**: Bagian 1 (status), 3 butir 7 (hapus sisa BPM/Key), 4 (peta kode: tambah `TrackPlaybackLauncher`, `PlaybackOrder`, `DjViewModelFactory`, `LibraryQueryBuilder`; hapus `NowPlayingSheet` dan analisis), 7 (masih "menunggu tes build 9"), 8 (butir "Evaluasi Paging 3" ditandai selesai: dikerjakan di FIX 10 atas keputusan Malik; **status B1–B9 jangan diubah**: Malik hanya mengonfirmasi kedip, tutup, dan dropdown di build 14), 10 (hapus catatan `NowPlayingSheet.kt` dipertahankan demi `OptimizationAssetsTest`, karena dihapus di P7; tambah catatan "diketahui, tidak diubah" dari P12a butir 4), 11 (jumlah tes nyata), dan **tambah Bagian "Batas dan aturan jangka panjang"** (lihat bawah), dan **tulis ulang Bagian 14** untuk build 15 (nama file APK, langkah tes). Jangan menulis ulang bagian yang tidak berubah. `docs/LOG-SESI.md`: tambah Sesi baru (temuan 1–23, keputusan A1–A14, hal yang ditahan dan yang belum diaudit, angka tes sebelum/sesudah).
- `PRD.md` (keputusan Malik; perbarui **hanya** yang berubah, tandai bagian lama "DIHAPUS/DIGANTI" tanpa menghapus sejarah, dan tambah tabel "Amandemen" di akhir §18 berisi tanggal dan keputusan): (1) BPM/key dan antrean analisis dihapus dari aplikasi (§2.1, §3 butir 10 dan 17, §7.3, §10, §18 butir 6; kolom di database tetap, A4); (2) pemutar fokus (mini player → layar penuh) menggantikan "tidak membuka layar penuh" (§2.2, §7.4, §18 butir 3); (3) lagu selesai lanjut otomatis, sedangkan stream gagal **tetap tidak** lanjut otomatis (§7.4); (4) hapus sumber ikut menghapus lagu Inbox-nya, Queue/Library aman (§7.5); (5) Paging 3 diterapkan (§13); (6) log crash lokal + baris "Copy last crash log" bukan "crash reporting pihak ketiga" (§2.2); (7) batas huruf non-Latin pada pencarian Library (§7.3); (8) nama crate maksimal 40 karakter (§7.3); (9) Android Auto Backup bawaan tetap menyala, aplikasi tidak punya fitur cadangan sendiri (§2.2 "cloud backup"; keputusan Malik).
- Bagian "Batas dan aturan jangka panjang" di `ACUAN.md` memuat: (a) **jangan pernah** `fallbackToDestructiveMigration`; migrasi baru wajib punya tes dengan `app/schemas/`; (b) aplikasi bergantung pada API SoundCloud **tidak resmi** dan penarikan `client_id` dari web, sehingga bisa rusak sewaktu-waktu tanpa perubahan kode; gejalanya pesan scan gagal, bukan crash; (c) `release.jks` dan `keystore.properties` wajib punya salinan di luar HP/PC kerja; (d) batas beban yang teruji hanya 5.000 lagu di mesin pengembangan; (e) log crash lokal ada di Sources; (f) Auto Backup bawaan Android menyala (`allowBackup="true"`, tanpa aturan khusus), jadi data bisa kembali otomatis setelah pasang ulang dan migrasi database baru wajib diuji juga terhadap data lama; (g) batas nama crate 40 karakter, ikon header 44dp, dan tinggi tombol pil 40dp adalah keputusan sadar, bukan kelalaian.
- Bila HP terdeteksi: ulangi pengukuran `dumpsys gfxinfo` dari P0 pada build 15 dan tabelkan sebelum/sesudah (% frame patah, p90, p95, frame > 100 ms). Tanpa HP: "tidak terukur".
- Tulis di laporan: "belum terverifikasi di HP".
Commit `F10-P9`.

### Definition of Done

- [ ] P0: keluaran `git status`, jumlah tes awal (dengan keterangan tes `analysis/`), `adb devices`, dan konfirmasi baris untuk temuan #1–#10 tertempel; ketidaksesuaian dilaporkan, bukan ditebak.
- [ ] P1: tes 4 kasus baru lulus; `scanOneSource` mendaftarkan Job-nya di `oneSourceJobs`; `Select-String "scanSource\("` menunjukkan tidak ada pemanggilan dari ViewModel; `activeScanJob` kini terisi.
- [ ] P2: snackbar kegagalan scan ada; tes pesan ramah lulus.
- [ ] P3: tes `isOnline` dan batas 64 KB lulus; angka byte terbaca dilaporkan.
- [ ] P4: tiga ViewModel memakai `TrackPlaybackLauncher`; `PlaybackOrderTest` dan `TrackPlaybackLauncherTest` lulus; **tes lama playNext/playPrevious lulus tanpa diedit (pada P4)**; `Select-String "BecomingNoisy"` menunjukkan tepat satu baris; `onNextCallback?.invoke()` muncul tepat sekali di cabang `STATE_ENDED` (tempel `git show` bagian itu).
- [ ] P5: `Select-String "remember\(container\)" Navigation.kt` tidak lagi menemukan pembuatan ViewModel; `rememberSaveable` dipakai untuk `selectedTab`; tes pabrik lulus.
- [ ] P6: pembatalan coroutine membatalkan `Call` (tes); `client_id` tersimpan dipakai (tes); teks `IOException` tidak berubah.
- [ ] P7: bukti `Select-String` per penghapusan; `version = 3` dan `MIGRATION_2_3` utuh; hanya satu baris tes lama yang diedit (yang diizinkan); angka sebelum/sesudah baris dan tes.
- [ ] P7c: `Select-String` `PlayerDiag|PLAYER_DIAG|playerDiag` kosong; `git show` menunjukkan hanya baris diagnosa yang berubah; semua tes geometri lama lulus tanpa diedit.
- [ ] P10: `saveTrackItem` memakai `inTransaction` (tempel `git show` bagiannya; `extractLinks` di luar transaksi); tes atomik, ulang-lalu-sukses, dan 429 lulus; handler crash dipasang dan tes berkas lulus; `3.json` terbentuk, `version = 3` utuh; `LargeLibraryLoadTest` lulus dengan waktu **dilaporkan**, bukan di-assert; `stopIncremental`/`reconcileRecentUnlikes` tidak berubah (`git diff` ditempel).
- [ ] P10d: hapus sumber menghapus lagu Inbox yang hanya dari sumber itu (beserta link) dan tidak menyentuh Queue/Library/lagu dua-sumber; hapus saat scan berjalan (semua akun **atau** scan akun itu sendiri) membatalkan scan tanpa pesan error; teks dialog diperbarui; tes lulus.
- [ ] P11: versi Paging stabil ≥ 14 hari (baris halaman rilis ditempel); `PagingParityTest` lulus **sebelum** P11b; layar memakai `collectAsLazyPagingItems` dengan `key` dan `contentType` lama; Next/Previous melewati batas halaman (tes); hanya tes `.tracks` yang diizinkan yang diedit (daftar ditempel); tidak ada perubahan ukuran/jarak/warna (`git diff` layar ditempel); ukuran APK sebelum/sesudah; gfxinfo atau "tidak terukur".
- [ ] P12: `git show F10-P12a` hanya menambah `role` dan impor (ditempel); daftar `contentDescription = null` tersisa dilaporkan; `resolveUrl` hanya menjalankan satu panggilan aktif (tes atau "tidak teruji otomatis"); `ACUAN.md` §10 memuat catatan 44dp dan tinggi tombol pil; P12c: `CrateNameLimitTest` lulus, `DjRepository` crate tidak berubah (`git diff` ditempel), dialog hanya berubah di `onValueChange`.
- [ ] P8: `.gitattributes`, `.gitignore`, satu commit dokumen; tanpa `git add -A`.
- [ ] P9: `PLAYER_DIAG` tidak ada lagi di proyek (terbukti); APK 1.2.0 build 15 cocok; ACUAN dan LOG-SESI diperbarui hanya di bagian yang berubah; tabel gfxinfo sebelum/sesudah atau "tidak terukur".
- [ ] Satu commit per paket (`F10-P1`, `F10-P2`, `F10-P3`, `F10-P4`, `F10-P5`, `F10-P6`, `F10-P7`, `F10-P7c`, `F10-P10a`–`d`, `F10-P11a`–`c`, `F10-P12a`–`c`, `F10-P8`, `F10-P9`); tanpa `git add -A`; tanpa push.
- [ ] Tidak ada klaim "kedip hilang", "mulus", "terverifikasi di HP", "lebih cepat" tanpa angka dari perangkat. Semua dampak performa ditulis "tidak terukur".
- [ ] Tidak ada satu pun berkas di daftar **Dilarang disentuh** yang berubah, kecuali yang diizinkan P7c (`git diff --stat 235a401..HEAD` ditempel, dipisah per paket).

---

## Uji untuk Malik (J7, rekam layar, kirim videonya)

Pasang `djlibandro-v1.2.0-build15` **menimpa** build 14 (jangan uninstall).

0. **Regresi pemutar (penting, karena kode diagnosa dibuang):** buka pemutar 3 kali; tarik ±100 px lalu lepas 6 kali (tidak boleh kedip); tarik ±200 px lalu lepas (menutup); sentak cepat (menutup); dropdown link di baris paling bawah (panel naik di atas kapsul). Semuanya harus sama seperti build 14. Kalau ada yang berubah, kabari saya dan batalkan commit `F10-P7c`.

1. **Data utuh:** jumlah lagu, crate, dan isi Queue sama seperti sebelum update.
2. **Tambah akun tanpa internet:** matikan Wi-Fi dan data, Inbox → ikon akun → tambah sumber SoundCloud. **Aplikasi tidak boleh menutup sendiri.** Nyalakan internet lagi, tekan Scan: scan berjalan normal.
3. **Pesan scan gagal:** matikan internet, tekan **Scan**. Harus muncul pesan singkat berbahasa biasa (bukan kode error).
4. **Dua kali Scan cepat:** tekan Scan dua kali berturut-turut: hanya satu scan berjalan (satu banner).
5. **Link saat offline:** matikan internet, buka dropdown "Download links" di satu lagu. Statusnya **bukan** "Dead" (boleh "Can't verify"). Nyalakan internet, tutup-buka dropdown: status benar muncul.
6. **Tap cepat dua lagu:** di Inbox ketuk lagu A lalu langsung lagu B. Yang berputar harus **B**.
7. **Next setelah lagu pindah:** putar lagu di Inbox, tekan link downloadnya (lagu pindah ke Queue), lalu tekan Next di kapsul: lanjut ke lagu **setelahnya di daftar**, bukan balik ke lagu paling atas.
8. **Cabut headset:** putar lewat headset kabel, cabut: musik berhenti sendiri. (Lewati bila tidak punya headset kabel.)
9. **Ubah ukuran huruf:** Pengaturan HP → ukuran huruf, saat aplikasi terbuka di tab Library dengan satu crate terpilih: kembali ke aplikasi, tab dan crate masih sama.
10. **Layar mati:** putar lagu, matikan layar 2 menit. **Catat** apakah ada putus-putus (ini bukti untuk keputusan `WAKE_MODE_NETWORK` di FIX 11).
11. **Lanjut otomatis:** putar lagu di Queue, geser ke ±10 detik terakhir, biarkan selesai: lagu berikutnya di daftar terputar sendiri. Di lagu **terakhir** daftar: berhenti, tombol play memutar ulang. Ulangi dengan layar mati saat lagu selesai dan **catat** apakah lanjut (bila tidak, laporkan; jangan dianggap gagal dulu).
12. **Banyak akun (beban):** tambah minimal 3 akun SoundCloud (boleh yang kecil), tekan Scan. Selama scan: gulir Inbox dan putar lagu. **Catat** apakah daftar patah-patah atau musik tersendat (bukti apakah Flow UI lain perlu ditahan, A11).
13. **Matikan paksa saat scan:** saat banner Scanning tampil, geser aplikasi dari daftar aplikasi terbaru, buka lagi, tekan Scan. Tidak boleh ada lagu ganda, dan lagu baru yang tersimpan harus punya sumber dan link.
14. **Sinyal jelek:** matikan data di tengah scan lalu nyalakan lagi dalam 10 detik: scan selesai sendiri tanpa pesan error. Matikan data lebih lama: pesan ramah muncul dan aplikasi tidak menutup.
15. **Log crash:** bila aplikasi pernah menutup sendiri, buka Sources: baris "Copy last crash log" ada; salin dan kirim ke saya.
16. **Paging (tampilan harus sama):** Inbox, Queue, Library: gulir cepat naik-turun, daftar tidak boleh kosong sesaat atau melompat. Library: ketik pencarian (satu dan dua kata), ganti sort (tiga jenis), pilih satu crate lalu All. Inbox: pindah akun, All/Has link, filter tanggal, tarik untuk Scan. Undo di ketiga layar. Bandingkan tampilan dengan build 14: ukuran baris, jarak, dan urutan harus sama.
17. **Next melewati halaman:** di Library putar lagu ke-39, tekan Next berturut-turut sampai lewat lagu ke-41 dan ke-81: lanjut ke lagu berikutnya di daftar tanpa balik ke atas. Lagu selesai sendiri: lanjut otomatis.
18. **Hapus sumber:** Sources → hapus satu akun yang punya lagu di Inbox. Dialog menyebut lagu Inbox akan dihapus. Setelah dikonfirmasi, lagu Inbox dari akun itu hilang, lagu di Queue dan Library tetap. Coba juga saat scan berjalan: scan berhenti, aplikasi tidak menutup.
19. **Resolve ganda:** Sources → Add source, tempel link akun, ketuk tombol Resolve dua kali cepat: hasil muncul sekali, tidak ada pesan error ganda, tombol kembali normal.
20. **Huruf besar sistem (hanya dicatat, tanpa perubahan kode):** Pengaturan HP → ukuran huruf terbesar. Buka Queue (tombol Done/Not done), header Inbox dan Library, dropdown crate. **Catat** bagian yang terpotong atau menumpuk (kirim screenshot). Bukan kegagalan FIX 10; bahan keputusan berikutnya.
21. **TalkBack (opsional, lewati bila tidak mau):** aktifkan TalkBack, sentuh tombol header, chip crate, dan tab bawah: terdengar "tombol" atau "tab".
22. **Batas nama crate:** Library → New Crate: ketik atau tempel lebih dari 40 huruf: hanya 40 huruf pertama yang masuk. Rename crate lama yang namanya panjang (bila ada): tersimpan setelah terpotong ke 40 huruf.
