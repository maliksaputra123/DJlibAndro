# FIX 4 (v2) — UI/UX gaya Apple Music dari dua repo, fitur lama tetap aman

> **Untuk Malik (bukan bagian prompt):** taruh file ini di `D:\08_VIBECODE_PROJECT\djlibandro\FIX-4_PROMPT.md` (timpa versi sebelumnya), lalu suruh agent Antigravity: *"Baca FIX-4_PROMPT.md lalu kerjakan."*
>
> **Dua repo, satu penulis, dua generasi desain.**
> - `AppleMusicStylePlayer` (Sep 2025): demo gaya iOS 18, isinya mini player, Now Playing, tab bar, daftar.
> - `Sim-Radio-SwiftUI` (Nov 2025): aplikasi lengkap gaya iOS 26, memakai kode dasar yang sama, tapi sudah berubah (mini player jadi kapsul, efek layar mengecil dibuang, ada layar Library, baris daftar dengan indikator putar, empty state).
>
> **Aturan gue: kalau dua repo beda, pakai Sim-Radio (lebih baru, aplikasi nyata)**, kecuali bagian yang cuma bisa di iOS 26 (tab bar bawaan sistem, kaca "Liquid Glass"), yang diambil dari repo pertama dan disesuaikan. Tabel bedanya ada di Bagian 2.
>
> **Soal "samanya persis":** keduanya SwiftUI untuk iPhone. HP lu Android 8.1, yang belum punya blur real-time (Android 12) dan shader AGSL (Android 13). Jadi tampilan dan gerakannya **ditiru dengan cara lain yang jalan di J7 Prime**, bukan disalin. Mirip, bukan identik 100%.
>
> **Fitur lama aman:** perubahan hanya di lapisan tampilan. Bagian 1 memuat daftar fitur yang dilindungi, dan Bagian 5 mewajibkan tes dan uji manual sebelum dan sesudah tiap paket.
>
> **Asumsi gue (edit satu baris kalau salah):**
> - **A1:** Aksen tetap **Music Red `#FA243C`**. Repo 1 memakai pink iOS dan repo 2 memakai hijau (`#619537`), jadi tidak ada yang cocok dengan Apple Music asli; ganti `MusicRed` di `Color.kt` setelah FIX 4 kalau mau.
> - **A2:** Efek "layar belakang mengecil" **tidak dibuat** (repo 2 sudah membuangnya, dan berat untuk J7).
> - **A3:** Latar warna-warni Now Playing bergerak pelan hanya saat player terbuka dan lagu diputar; selain itu diam.
> - **A4:** Mini player mengikuti repo 2: kapsul 48dp, dua baris (judul dan artis). Garis progres tipis dihapus.
> - **A5:** Fitur yang hanya ada di repo (menu mode, indikator Live, tombol AirPlay, lirik, Play/Shuffle di header, geser untuk aksi, menu tekan lama) **tidak disalin** karena app lu tidak punya fungsinya. Tidak ada tombol palsu.
> - **A6:** Font SF Pro tidak boleh dipakai di Android; font app sekarang dipertahankan, ukuran dan bobot mengikuti repo.
> - **A7:** Indikator "lagu sedang diputar" di baris daftar (batang equalizer) adalah **animasi hias** yang mengikuti status play/pause. Android tidak punya data spektrum seperti repo, jadi jangan dipresentasikan sebagai data.
> - **A8:** Agent tidak bisa menjalankan repo (butuh Mac). Pembanding visual: video di README repo 1 (https://github.com/f728743/AppleMusicStylePlayer) dan video YouTube repo 2 (https://youtu.be/zcUebp7Oofc). Kalau agent minta, lu kirim potongan gambarnya.

---

## PROMPT

Kamu agent Antigravity untuk `D:\08_VIBECODE_PROJECT\djlibandro` (Kotlin, Jetpack Compose BOM 2026.03.01, Coil 2.7.0, Media3 1.5.1, `minSdk = 27`, versi sekarang `4` / `1.0.3`). Tujuan FIX 4: mengubah **tampilan dan gerakan** mini player, Now Playing, tab bar, baris daftar, daftar akun Inbox, dan empty state supaya mengikuti dua repo referensi (MIT, © 2025 Alexey Vorobyov):
- `github.com/f728743/AppleMusicStylePlayer` commit `ef83185`
- `github.com/f728743/Sim-Radio-SwiftUI` commit `ad7e50a`

**Fungsi, data, dan alur aplikasi tidak berubah.**

### 0. Aturan wajib

1. Baca `ACUAN.md`, `PRD.md` Bagian 12, `docs/design/tokens.md`, lalu skill di `.agent/skills/` (terutama `ui-ux-pro-max` dan `no-ai-slop`, disesuaikan untuk Compose). Zero-Assumption dan Workflow 5-Tahap tetap berlaku.
2. **Clone kedua repo di luar folder project** (mis. `D:\ref\`), `git clone --depth 1`, pastikan commit di atas. Baca file Swift yang disebut di Bagian 3 sebelum menulis kode; cocokkan angka prompt ini dengan sumbernya, jangan hanya percaya.
3. Tulis atribusi MIT di ACUAN dan di kepala file yang mengadaptasi algoritma repo (`DominantColors`, gradien).
4. **Tidak ada perubahan fungsi:** `AudioPreviewPlayer`, `PlaybackService`, semua ViewModel, DAO/Room, scan, analisis, validasi link tidak disentuh. `PlayerState` tidak berubah. Callback dan parameter yang dipakai pemanggil (`onTogglePlayPause`, `onNextClick`, `onPreviousClick`, `onSeekTo`, dll.) tetap sama.
5. Tidak ada library baru (hanya Compose, Coil, Material icons extended yang sudah ada). **Dilarang**: `Modifier.blur`, `RenderEffect`, `RuntimeShader`/AGSL, dan API di atas Android 8.1 tanpa cek `Build.VERSION`.
6. Tidak ada fitur atau tombol baru (A5). Teks UI tetap Inggris.
7. **Dilarang menulis "mirip repo", "mulus", atau "fitur aman" tanpa bukti**: tangkapan layar J7 dibandingkan dengan video repo, angka frame (Bagian 6), dan hasil tes (Bagian 5). "Terverifikasi di HP" hanya setelah Malik mengonfirmasi.
8. Kerjakan berurutan U0 → U7, satu paket selesai dengan bukti sebelum yang berikutnya, **satu commit per paket** supaya bisa dibatalkan.
9. Laporan akhir: checklist, tanpa pembuka. Temuan diurutkan severity dengan pola `[area] → [repro] → [akar masalah] → [perbaikan] → [bukti validasi]`.

### 1. Fitur yang dilindungi (harus berjalan sama sebelum dan sesudah)

| Area | Yang harus tetap berfungsi |
|---|---|
| Inbox | daftar akun + baris `All`, daftar lagu per akun, segmented `Likes/Reposts` bila ada, filter `All`/`Has link`, filter tanggal (`DateFilterBottomSheet`, `Today`/`7 days`/`30 days`/`Custom range`/`Clear`), dropdown link dengan status validasi, ketuk link → buka browser + lagu pindah ke Queue (+ Undo), tombol back-to-top, layar Sources (tambah sumber, scan) |
| Queue | `Done` → Library, `Not done` → Inbox, dropdown link |
| Library | crate (buat, ubah, hapus, satu lagu di banyak crate), search, sort, filter crate, tampil BPM/key, edit BPM/key manual, header antrean analisis (pause/resume), alasan gagal analisis |
| Pemutar | play/pause, next, previous, seek, volume, pesan galat, catatan `30-sec preview`, putar dari Inbox/Queue/Library, mini player muncul saat ada lagu, **notifikasi dan layar kunci** (`PlaybackService`), musik tetap jalan saat layar mati |
| Data | skema database, scan, analisis, validasi link: tidak disentuh |

### 2. Beda dua repo dan yang dipakai

| Elemen | AppleMusicStylePlayer | Sim-Radio | **Dipakai** |
|---|---|---|---|
| Bentuk mini player | kartu 56, radius 14, margin 12 | **kapsul 48, radius 24** | Sim-Radio |
| Artwork mini | 40, radius 7 | **30, radius 5** | Sim-Radio |
| Teks mini | judul saja, 15 medium | **judul 13 semibold + artis 12 regular** | Sim-Radio |
| Tombol mini | play 20, forward 30 | **play 16, forward 26** | Sim-Radio |
| Padding kapsul | 8 | **kiri 16, kanan 13** | Sim-Radio |
| Lapisan abu latar Now Playing | `white 0.4 @ 0.5` | **`white 0.4 @ 0.4`** | Sim-Radio |
| Window mengecil saat terbuka | ada | **dibuang** | tidak dibuat (A2) |
| Tab bar | kustom, blur + fade 30, label 10 | bawaan iOS 26 (kaca, mengecil saat scroll) | **repo 1**, disesuaikan |
| Tombol Apple Music | radius 10 | **kapsul** | Sim-Radio |
| Baris daftar, empty state, indikator putar, baris navigasi | sebagian | **lengkap** | Sim-Radio |
| Prev/next saat tak aktif | tidak ada | `disabled` + warna `PlayerCard.translucent` | Sim-Radio (bila tombol bisa nonaktif) |

| Padanan iOS → Android (Android 8.1) | |
|---|---|
| `.thickMaterial` (blur) | warna solid; mulai `SurfaceRaised`, cocokkan ke video |
| Shader Metal gradien | **medan gradien resolusi rendah di CPU**: bobot `1/(bias + dist^power)` (`bias 0.05`, `power 2.5`) per titik warna, dinormalisasi, digambar di bitmap kecil (mis. 32×56) lalu dibesarkan dengan filter bilinear |
| `matchedGeometryEffect` | **satu `ExpandablePlayer` dengan satu nilai `progress` 0..1** (`Animatable`); ukuran, posisi, radius di-lerp dari `progress` |
| SF Symbols | `Icons.Rounded.*`: `PlayArrow`, `Pause`, `FastForward`, `FastRewind`, `ChevronRight` |
| `blendMode(.overlay)` | putih dengan alpha (≈0.6 teks sekunder, ≈0.3 track tak aktif) |
| Haptic, `swipeActions`, `contextMenu` | tidak disalin |

### 3. Nilai desain dari kode repo (cocokkan ke sumber; `pt` ≈ `dp`)

**Mini player kapsul** — `Sim-Radio: SimRadio/Screens/NowPlaying/CompactNowPlaying.swift`, `NowPlayingBackground.swift`
- Tinggi **48**, radius **24** (`compactNowPlayingHeight / 2`), padding kiri **16**, kanan **13**. Artwork **30×30 radius 5**. Teks: judul `13 semibold`, artis `12 regular`, jarak kiri 8, 1 baris, rata kiri. Tombol: play ikon **16**, forward ikon **26**, area sentuh 44 (di Android **48** minimum).
- Posisi: menempel tepat di atas tab bar (di iOS dipasang sistem lewat `tabViewBottomAccessory`). Di Android: lebar layar dikurangi margin ≈12 per sisi (cocokkan ke video), jarak ≈8 di atas tab bar.
- Ketuk di mana saja → mengembang. Efek tekan tombol (`PlayerButton.swift`): label skala **0.9**, tombol skala **0.85**, lingkaran `white 0.784 @ 0.816` × 0.3 muncul lalu hilang ±0.2 dtk.

**Animasi dan gestur** — `ExpandableNowPlaying.swift` (kedua repo)
- **0.3 dtk, tanpa pantulan** (`.smooth(duration: 0.3, extraBounce: 0)`). Compose: `spring(DampingRatioNoBouncy)` yang selesai ≈300 ms, atau `tween(300, FastOutSlowInEasing)`; pilih yang terasa sama di J7.
- Tarik turun: `offsetY = max(translation, 0)`, `progress = 1 − offsetY/tinggiLayar`. Lepas: tutup jika `translation + velocity/5 > 0.3 × tinggiLayar`, kalau tidak kembali terbuka (satuan `velocity` dan `translation` disamakan).
- Sim-Radio: `ExpandableNowPlaying` memakai `collapsedFrame` (posisi kapsul diukur) sehingga kapsul mengembang **dari posisinya sendiri**; di Compose cukup lerp dari posisi kapsul ke layar penuh.

**Layar penuh** — `RegularNowPlaying.swift`, `PlayerControls/*.swift`
- Susunan vertikal jarak 12: grip kapsul 40×5 (putih ±40%), artwork, kontrol. Padding atas = inset status bar, bawah = inset navigation bar.
- Artwork persegi: lebar layar − 2×25. Padding vertikal **30**, atau **10** bila tinggi layar < 700dp (J7 kemungkinan 360×640dp; baca `adb shell wm size` dan `wm density`). Radius **10** (mini: 5/7, di-lerp).
- **Dijeda → artwork mengecil**: inset **48** semua sisi, shadow tipis. Diputar: shadow alpha **0.33**, radius 8, y 10; dijeda: alpha **0.13**, radius 3, y 3. Animasi halus. (Ciri khas, wajib.)
- Kontrol: tinggi tersedia `H`, jarak `0.04·H`. Blok atas `H/2.5`: judul `title3` semibold (20), subjudul putih redup, slider durasi. Tombol: jarak `lebar × 0.14`, ikon **34**. Blok bawah `H/2.5` rata bawah: slider volume. Judul dan subjudul **marquee** dengan fade tepi 32 (`Modifier.basicMarquee()` + mask gradien).
- Slider (`ElasticSlider.swift`): track **7** diam, **17** saat disentuh; `growth 9`; durasi tanpa efek elastis (`maxStretch 0`); label waktu di bawah, 12 semibold, jarak atas 11; label kanan = sisa waktu bertanda minus. Volume: `maxStretch 10`, ikon speaker kiri/kanan, tinggi 50.
- Tombol: crossfade + skala antar `PlayArrow`/`Pause` (animasi `AnimatedForwardLabel` tidak disalin).

**Latar** — `NowPlayingBackground.swift`, `Background/*`, `DominantColors.swift`
- Dasar solid → `ColorfulBackground` (opacity 0→1 mengikuti mengembang) → lapisan abu **`Color(0x66666666)`** (white 0.4 @ 0.4, nilai Sim-Radio).
- Warna dominan: perkecil gambar, hitung frekuensi warna, ≤500 teratas, gabungkan mirip pakai **CIE94 di Lab** (ambang **6** lalu **18**, maksimal **6** warna), buang frekuensi < 0.5%.
- Titik warna bergerak linear **20 dtk**, diacak ulang tiap 18 dtk; warna berganti dengan animasi saat lagu ganti.

**Tab bar** (repo 1: `CustomTabView.swift`): ikon **24**, label **10 regular**, aktif = aksen, nonaktif abu; tanpa garis pemisah; fade **30** di tepi atas.

**Baris daftar** (Sim-Radio: `MediaList/MediaItemView.swift`, `MediaListScreen.swift`, `ArtworkView.swift`)
- Tinggi **56**, padding atas 4, jarak ikon-teks 12. Artwork **48×48 radius 5**, garis tepi putih 20% (0.5dp), latar `#272729`. Judul **16 regular**, subjudul **13 regular** `#808080`. Padding kiri/kanan layar **20**. Pemisah pendek mulai x = **60**, pemisah terakhir penuh. Saat ditekan: latar baris berkedip ±**80 ms** (warna abu sistem, `#3A3A3C`).
- **Indikator lagu aktif**: di atas artwork lapisan hitam 40% radius 5, lalu 5 batang putih di kotak **16×22** (lebar batang ≈2.56, jarak ≈0.8, tinggi min = lebar, ujung bulat). Diputar: batang bergerak (A7). Dijeda atau buffering: batang diam setinggi minimum (titik).

**Baris navigasi** (Sim-Radio: `NavigationLink.swift`, dipakai di `LibraryScreen.swift`): ikon **22** warna aksen dalam kotak lebar **36**, judul **20**, chevron **14 semibold** warna `stroke` `#464549`, tinggi **52**, jarak 11; pemisah mulai x = **60**.

**Empty state** (`EmptyScreenView.swift`): ikon **48** warna `stroke`, judul **22 semibold** (jarak atas 16), deskripsi **17 regular** `#808080` (jarak atas 8), rata tengah.

**Tombol utama** (`AppleMusicButtonStyle.swift`): tinggi **48**, bentuk **kapsul**, latar `#1C1C1F`, teks aksen, 17 semibold, saat ditekan alpha **0.65**.

### 4. Kondisi app sekarang dan token (verifikasi ulang sebelum mengubah)

| Bagian | Sekarang | Lokasi |
|---|---|---|
| Mini player | baris lebar penuh `SurfaceDark`, garis progres 2dp, artwork 42dp radius 6, judul 14 SemiBold, artis 12, ikon 26/26 | `ui/components/MiniPlayer.kt:60-64, 65-73, 82-105, 121-137, 163, 177` |
| Now Playing | `ModalBottomSheet`, `BgBlack`, sudut atas 24 | `ui/components/NowPlayingSheet.kt:91, 133-138` |
| Penempatan | mini player di `bottomBar` Scaffold; sheet via `isNowPlayingOpen` | `Navigation.kt:78, 99, 106-120, 125-131, 144-152` |
| Tab bar | `BgBlack`, `HorizontalDivider` di atas, tinggi 56, ikon 24, label **11sp** | `ui/components/AppBottomBar.kt:57-64, 66-69, 97-104` |
| Baris lagu | artwork **52dp radius 8**, judul 15 SemiBold, subjudul 13 | `ui/components/TrackRow.kt:107-148`, `ui/library/LibraryTrackRow.kt:78-119`, `ui/queue/QueueTrackRow.kt` |
| Baris akun Inbox | kotak ikon 40dp (ikon 20), judul 15, subjudul 12/13, chevron 12dp, `HorizontalDivider` | `ui/inbox/InboxAccountsView.kt:65, 99, 127-136, 149-189` |
| Empty state | ikon 48dp, judul **18sp**, deskripsi **14sp** | `ui/components/EmptyState.kt:50-54, 62, 72` |
| Token | `TextSecondary #86868B`, `TextTertiary #6E6E73` | `ui/theme/Color.kt:9-19` |
| Tes token | `DesignTokensTest.kt` memeriksa token | akan gagal bila nilai berubah |

```diff
 // ui/theme/Color.kt
-val TextSecondary = Color(0xFF86868B)
-val TextTertiary = Color(0xFF6E6E73)
+val TextSecondary = Color(0xFF8D8D93)   // repo: Palette.textSecondary (dark)
+val TextTertiary = Color(0xFF808080)    // repo: Palette.textTertiary (dark)
+val ArtworkBackground = Color(0xFF272729)
+val ArtworkBorder = Color(0x33FFFFFF)
+val ButtonBackground = Color(0xFF1C1C1F)
+val StrokeGray = Color(0xFF464549)      // repo: Palette.stroke (dark)
+val RowPressed = Color(0xFF3A3A3C)      // abu sistem iOS (systemGray4 dark), bukan dari repo
+val PlayerVeil = Color(0x66666666)      // white 0.4 @ 0.4 (Sim-Radio)
+val PlayerTranslucent = Color(0xD0C8C8C8) // white 0.784 @ 0.816
```
```diff
 // ui/theme/Shape.kt
 val RadiusPill = RoundedCornerShape(980.dp)
+val RadiusMiniPlayer = RoundedCornerShape(24.dp)
+val RadiusArtworkRow = RoundedCornerShape(5.dp)
+val RadiusArtworkMini = 5.dp
+val RadiusArtworkFull = 10.dp
```
`DesignTokensTest.kt` **diperbarui dengan sengaja** dan alasannya dicatat di ACUAN; tes lain tidak boleh diubah hanya agar lulus. Setelah mengganti `TextSecondary`/`TextTertiary`, periksa kontras teks kecil.

### 5. Paket kerja

**Tiap paket: sebelum dan sesudah, jalankan `.\gradlew.bat testDebugUnitTest` (jumlah lulus tidak boleh turun) dan cek baris yang terkait di Bagian 1.**

**U0 — Baseline.** Build release di J7. Catat jumlah tes lulus. Ambil tangkapan layar semua tab, Now Playing, dropdown link, sheet filter tanggal, Sources. Ukur frame: `adb shell dumpsys gfxinfo com.djlibandro reset`, skenario (scroll Inbox/Library, buka-tutup Now Playing), lalu `dumpsys gfxinfo com.djlibandro` → % frame patah, p90/p95. Catat `wm size` dan `wm density`. Jalankan checklist Bagian 1 sekali dan catat hasilnya.

**U1 — Token dan komponen bersama.** Token (Bagian 4). `ArtworkView` composable bersama (radius, latar `ArtworkBackground`, garis tepi, placeholder) dipakai oleh mini player, baris, dan layar penuh. `AppleMusicButton` kapsul (Bagian 3) untuk tombol utama yang **sudah ada** (dialog crate, sheet filter tanggal, Sources), hanya gaya. `EmptyState.kt` mengikuti Bagian 3 (ikon 48 `StrokeGray`, judul 22 semibold, deskripsi 17). Perbarui `DesignTokensTest`.
- **Selesai kalau:** tes lulus; empty state di Inbox, Queue, Library tampil sesuai spesifikasi; tombol utama kapsul; tidak ada teks terpotong.

**U2 — Tab bar dan mini player kapsul (statis).**
- `AppBottomBar.kt`: label 10sp, hapus `HorizontalDivider` (`:61-64`), tambah fade 24–30dp di atas bar (Box gradien `Transparent → BgBlack`). Ikon dan warna aktif tetap.
- `MiniPlayer.kt`:
```diff
-    Column(modifier = modifier.fillMaxWidth().background(SurfaceDark)) {
-        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(2.dp), color = MusicRed, trackColor = SurfaceRaised)
-        Row(... .padding(horizontal = 16.dp, vertical = 6.dp) ...) {
+    Row(modifier = modifier
+            .padding(horizontal = 12.dp)
+            .fillMaxWidth().height(48.dp)
+            .clip(RadiusMiniPlayer).background(SurfaceRaised)
+            .clickable(...) { onExpandClick?.invoke() }
+            .padding(start = 16.dp, end = 13.dp),
+        verticalAlignment = Alignment.CenterVertically) {
-        .size(42.dp).clip(RoundedCornerShape(6.dp))
+        ArtworkView(size = 30.dp, radius = RadiusArtworkMini)
-        fontSize = 14.sp, fontWeight = FontWeight.SemiBold      // judul
+        fontSize = 13.sp, fontWeight = FontWeight.SemiBold
-        fontSize = 12.sp                                         // artis (tetap ada)
+        fontSize = 12.sp, fontWeight = FontWeight.Normal
-        Icon(... modifier = Modifier.size(26.dp))               // play/pause
+        Icon(Icons.Rounded.PlayArrow/Pause, modifier = Modifier.size(16.dp))
-        Icon(Icons.Default.SkipNext, modifier = Modifier.size(26.dp))
+        Icon(Icons.Rounded.FastForward, modifier = Modifier.size(26.dp))
```
  `errorMessage` (merah) tetap di slot judul; spinner `isBuffering` tetap di slot ikon. Efek tekan: skala 0.9/0.85 + lingkaran `PlayerTranslucent` alpha 0.3 yang memudar, tanpa ripple Material.
- **Selesai kalau:** tangkapan J7 vs video repo 2 cocok (48/24/30/13/12/16/26); galat dan buffering masih tampil; putar/jeda/next dari mini player berfungsi.

**U3 — `ExpandablePlayer` (container dan gestur).** File baru `ui/components/ExpandablePlayer.kt` menggantikan pemanggilan `MiniPlayer` (`Navigation.kt:109-116`) dan `NowPlayingSheet` (`:144-152`).
- `progress: Animatable<Float>` 0..1. Kapsul ↔ layar penuh di-lerp dari posisi kapsul (ukur dengan `onGloballyPositioned`). Ketuk → `animateTo(1f)`. Tarik turun dan `BackHandler` sesuai Bagian 3. `isNowPlayingOpen` diganti `progress`.
- Konten utama diberi `padding(bottom = 56.dp)` ekstra saat ada lagu (`Navigation.kt:125-131`) supaya baris terakhir tidak tertutup.
- Tidak ada efek layar mengecil (A2).
- **Selesai kalau:** buka/tutup mengikuti jari tanpa lompatan; lepas di bawah ambang kembali terbuka; Back menutup; ganti lagu saat terbuka tidak merusak state; tidak ada `ModalBottomSheet` tersisa.

**U4 — Latar warna dominan.**
- `DominantColors.kt` (port algoritma repo: ±64×64, kuantisasi, CIE94 Lab, ≤6 warna, buang <0.5%) di `Dispatchers.Default`, cache kecil per track id. Sumber = artwork yang sudah dimuat Coil (`ArtworkUtils.kt`), tanpa unduhan baru. Tanpa artwork → abu `SurfaceRaised`.
- `GradientField.kt`: medan gradien di `IntArray` kecil, digambar membesar. Titik bergerak linear 20 dtk (A3), berhenti saat tak terlihat atau dijeda, batas ±30 fps, lalu `PlayerVeil`.
- **Selesai kalau:** ganti lagu → warna berubah halus sesuai artwork; tangkapan J7 vs video; biaya frame tercatat.

**U5 — Isi layar penuh.**
- Pindahkan isi `NowPlayingSheet` (artwork, judul/artis, galat/catatan snippet, `CapsuleScrubber`, prev/play/next, `CapsuleVolumeSlider` + penerima `VOLUME_CHANGED_ACTION`) ke tata letak Bagian 3: grip, artwork dengan status dijeda mengecil, judul marquee, slider durasi (7→17dp saat disentuh), tombol (jarak `0.14·lebar`, ikon 34), slider volume. **Hanya gaya yang berubah; perilaku seek dan volume sistem sama.**
- **Selesai kalau:** semua kontrol lama berfungsi (uji manual satu per satu, termasuk seek dan volume tombol fisik); artwork mengecil saat jeda; marquee jalan untuk judul panjang; catatan `30-sec preview` dan galat tampil.

**U6 — Baris daftar, baris akun, indikator putar (hanya gaya).**
- `TrackRow`, `LibraryTrackRow`, `QueueTrackRow`: artwork 48dp radius 5 (`ArtworkView`), judul 16 regular, subjudul 13 `TextTertiary`, padding kiri/kanan 20, pemisah pendek inset 60, kedip tekan 80 ms `RowPressed`. **Struktur baris tidak berubah**: chip status link, BPM/key, tombol, dropdown tetap. Kalau ukuran baru membuat elemen tak muat, utamakan tidak merusak tata letak dan laporkan.
- Indikator lagu aktif (Bagian 3, A7) pada artwork baris yang `track.id == playerState.currentTrack?.id`; hanya satu baris dianimasikan.
- `InboxAccountsView.kt`: baris `All` dan akun mengikuti gaya baris navigasi (ikon aksen 22 dalam kotak 36, judul 20, chevron `StrokeGray`, tinggi 52, pemisah inset 60). **Nama, jumlah, dan perilaku ketuk tidak berubah.**
- **Selesai kalau:** tiga tab dan daftar akun konsisten dengan gaya repo; tidak ada teks terpotong di J7; scroll tidak lebih buruk dari baseline; semua baris Bagian 1 (Inbox/Queue/Library) lulus uji manual.

**U7 — Gerbang performa, dokumen, rilis.** Bagian 6, lalu Bagian 7.

### 6. Gerbang performa (J7, build release; usulan gue, boleh diubah)
- Buka/tutup Now Playing: frame patah ≤ 10%, tanpa frame > 100 ms.
- Latar bergerak (U4) saat diputar: frame patah ≤ 10%; kalau lewat, jadikan statis dan catat.
- Scroll Inbox/Library/Queue (dengan indikator putar aktif): selisih persentase patah vs baseline ≤ 2 poin.
- Memori: Now Playing terbuka + analisis berjalan tidak membuat app dimatikan sistem.

### 7. Di luar scope
Fitur baru (lirik, AirPlay, antrean, Play/Shuffle header, geser/tekan-lama aksi, menu mode, indikator Live), perubahan pemutaran/data, font, tema terang, efek layar mengecil, tab bar yang mengecil saat scroll, haptic, spektrum audio asli.

### 8. Versi, laporan, uji manual, DoD
- Naikkan `versionCode`/`versionName` satu tingkat (`app/build.gradle.kts:25-26`). Keystore sama (`keystore.properties`). `assembleRelease`, `apksigner verify --min-sdk-version 27`.
- Update `ACUAN.md`: peta kode (file baru), keputusan (repo mana dipakai per elemen, hasil gerbang U7), atribusi MIT, log sesi.
- **Laporan ke Malik** (bahasa sederhana, checklist, tanpa pembuka): per paket apa yang berubah, bukti (tangkapan layar J7, angka frame, jumlah tes), apa yang tidak bisa disamakan dengan iPhone dan kenapa, hal yang dimatikan karena berat, hasil checklist fitur Bagian 1, keputusan yang butuh jawaban Malik.
- **Uji manual Malik:** (1) pasang di atas yang lama, semua lagu, crate, Queue masih ada; (2) Inbox: pilih akun, ganti filter, buka dropdown link, ketuk link; (3) Queue: `Done` dan `Not done`; (4) Library: crate, search, sort, edit BPM/key; (5) putar lagu, lihat kapsul, ketuk untuk membuka, tarik turun pelan dan cepat; (6) jeda/putar, artwork mengecil/membesar; (7) kunci layar, musik tetap jalan dan notifikasi berfungsi; (8) bandingkan dengan video kedua repo dan bilang bagian mana yang masih beda.

**Definition of Done**
- [ ] U0: baseline tes, frame, tangkapan layar, dan checklist fitur tercatat.
- [ ] U1–U6 selesai; angka cocok dengan Bagian 3; jumlah tes lulus tidak turun (selain `DesignTokensTest` yang diperbarui dengan alasan); semua baris Bagian 1 lulus.
- [ ] Tidak ada `ModalBottomSheet`, `blur`, `RenderEffect`, atau AGSL; jalan di API 27.
- [ ] Gerbang performa lolos atau efek berat dimatikan dengan catatan.
- [ ] Atribusi MIT dan ACUAN diperbarui; APK rilis bertanda tangan terpasang di atas versi lama tanpa kehilangan data.
- [ ] Tidak ada klaim "terverifikasi di HP" sebelum Malik mengonfirmasi.
