# FIX 9 — Kedip ketemu penyebabnya, ambang tutup dari data, dropdown tertutup kapsul

> **Untuk Malik (bukan bagian prompt):** taruh di `D:\08_VIBECODE_PROJECT\djlibandro\FIX-9_PROMPT.md`, lalu suruh agent: *"Baca FIX-9_PROMPT.md lalu kerjakan."*
>
> **Dasar analisis:** video `084952` (73 detik; jam `t=` di HUD terbaca di setiap frame) dicocokkan dengan `player-diag.txt` (29 kejadian lepas-tarikan, 6 di antaranya terekam di video). Kode setelah FIX 8 belum saya lihat; nama fungsi di bawah dari rancangan FIX 6/8 dan harus dicari agent lewat selektor yang disebut.
>
> ## Yang sudah terbukti beres (dari video + log)
> - **Sentak menutup:** kecepatan lepas 3.410 sampai 22.566 px/s semuanya `dismiss=true`. Akar FIX 8 (handler di node yang bergeser) terbukti benar.
> - **Handler akar tidak memblokir apa pun:** daftar tergulung dan tab diketuk normal saat pemutar tertutup.
> - **Buka pemutar mulus:** dari 6 kejadian `OPEN` yang diperiksa, jank paling besar 50 ms (3 frame); 3 di antaranya nol.
> - **Artwork tajam:** cover "Bitch Better Have My Drip" tajam di resolusi penuh (tidak ada lagi kotak ±9 px).
> - **Daftar di belakang kapsul + tombol Top di atasnya:** berfungsi. HUD dan log aktif (flag diag hidup).
> - Saklar `G/M/C` tidak kamu pakai di rekaman ini (semua `ON` di setiap frame yang saya baca). Tidak masalah, penyebabnya sudah ketemu tanpa itu.
>
> ## Temuan (urut keparahan): `[area] → [repro] → [akar] → [perbaikan] → [bukti]`
>
> | # | Area | Repro | Akar | Perbaikan | Status bukti |
> |---|---|---|---|---|---|
> | 1 | **Kedip setelah lepas tarikan** | Tarik pemutar, lepas, kartu kembali ke atas | **6 dari 6 snap-back di video menimbulkan kedip, 0 dari 0 dismiss.** Kecerahan layar 82 → 63 selama ±0,2 s, lalu pulih seketika. Pada HUD, kedip **hanya muncul saat `dy` berada di antara ±4 px dan 0** (contoh: `dy=3,8 → br 75`, `0,4 → 68`, `0,0 → 63`), dan **berakhir tepat saat `dy` menjadi 0,0 persis** (`SNAP` tercatat). Semua kedip terjadi saat `p=1,00` dan `settled=false`, tetapi `settled=false` juga berlaku selama tarikan (tanpa kedip), jadi bukan itu. Radius sudut kartu mengikuti `dy`: `r = 0,5 × dy` px (`playerCardCorner`, ramp 144 px → 72 px). Jadi saat `dy` < ±4 px, **klip kartu berbentuk rounded-rect dengan radius < ±2 px**, dan seluruh lapisan klip (latar, gradien, teks, kontrol; artwork di luar klip tetap padat) tampil tembus ±30%. Pulih saat `r = 0` karena bentuk berubah menjadi persegi biasa. Cocok dengan kedip satu-frame di akhir animasi buka pada build 9 (`RoundedCornerShape(lerp(24.dp, 0.dp, p))` juga melewati radius mendekati nol). Dugaan mekanisme: klip rounded-rect berjari-jari sangat kecil dirender salah di GPU Mali-T830 J7 | P1: radius klip di bawah 8 px diganti persegi (`RectangleShape`) | **Korelasi 6/6 + HUD terbukti; mekanisme GPU = dugaan.** Cara menyalahkan hipotesis: kalau kedip masih ada setelah P1, hipotesis salah |
> | 2 | **Tutup masih berat** | Tarik ±1/4 layar, lepas | Dari 11 snap-back di log: `dy` 105 sampai 289 px (**5,5% sampai 15% tinggi layar, bukan 1/4**), kecepatan lepas ≈ 0 karena jari berhenti dulu. Ambang 0,15 × 1920 = 288 px berada di ujung atas kebiasaanmu: **0 dari 11** snap-back yang akan menutup. Dengan 0,10 (192 px): **8 dari 11** menutup; 105, 170 (dan 289 dengan jari bergerak naik) tetap kembali | P2: ambang 0,10, batal bila jari sedang naik cepat | Terbukti dari log |
> | 3 | **Dropdown link tertutup kapsul** | Buka dropdown "Download links" di baris terbawah | Akibat P2 FIX 8 (daftar kini sampai dasar layar): panel dropdown berakhir di bawah kapsul dan tombol Top menimpa baris link (terlihat di video detik ±42) | P3: gulir otomatis agar panel terlihat penuh | Terbukti dari video |
>
> **Belum tercakup rekaman ini (tolong rekam di putaran berikutnya):** posisi scroll bertahan saat pindah tab (Inbox → Queue → Library → Inbox), tombol download di pemutar penuh (buka link + pindah ke Queue + Toast), dan penanda lagu aktif setelah kembali ke daftar.
>
> **Asumsi (edit satu baris kalau salah):**
> - **A1:** Build ini **normal** (tanpa HUD/log): `versionCode = 14`, `versionName = "1.1.2"`. Kode diagnosa tetap ada tetapi mati (`-PplayerDiag` tidak diberikan). Kedip bisa dinilai dari video saja (saya mengukur kecerahan per frame). **Jangan uninstall**; pasang menimpa build 13.
> - **A2:** Angka estimasi: radius klip minimum 8 px (±2,7dp), ambang tutup 0,10, batal saat kecepatan < −300 px/s, margin gulir dropdown 60dp. Disetel setelah kamu tes.

---

## PROMPT

Kamu agent Antigravity untuk `D:\08_VIBECODE_PROJECT\djlibandro` (Kotlin 2.3.20, Jetpack Compose, Coil 2.7.0, `minSdk = 27`, target Samsung J7 Prime 1080×1920 px, 1dp = 3px). Keadaan awal: `1.1.2-diag build 13`. Aturan 1–9 `FIX-7_PROMPT.md` Bagian 0 dan tambahan `FIX-8_PROMPT.md` berlaku penuh (tanpa tebakan, tanpa `git add -A`, tanpa push, tes lama tidak diedit, laporan checklist tanpa pembuka, "tidak terukur" bila tanpa HP). Dilarang menyentuh ViewModel, DAO/Room, `LinkValidator`, `SoundCloudScanner`, `AudioPreviewPlayer`, `NowPlayingSheet.kt`, `playerFrame`, `PlayerSpring`, `GradientField.kt`, `listBottomPadding`. **Boleh disentuh:** `ExpandablePlayer.kt`, `PlayerGeometry.kt` (+ `PlayerGeometryTest`), `ui/inbox/InboxScreen.kt`, `ui/queue/QueueScreen.kt`, `ui/library/LibraryScreen.kt`, `ui/components/TrackRow.kt`, `ui/queue/QueueTrackRow.kt`, `ui/library/LibraryTrackRow.kt`, berkas pure baru, `app/build.gradle.kts` (versi), dokumen, `baseline-prof.txt` (hanya menambah).

### P1 — Kedip: jangan pernah memotong dengan rounded-rect berjari-jari kecil

**Bukti (dari video + HUD, jangan diubah):** enam snap-back, enam kedip. Tiap kedip: kecerahan rata-rata layar 82 → 63 (±23%) bertahap ±0,1–0,15 s sambil `dy` turun dari ±4 px ke 0, bertahan sampai `dy = 0,0`, lalu kembali 82 seketika. Tidak ada kedip selama `dy` > ±6 px atau saat dismiss. Cuplikan hubungan `dy` dan kecerahan: `6,6 → 82`, `3,8 → 75`, `0,8 → 69`, `0,4 → 68`, `0,0 → 63`, lalu frame berikutnya `0,0 → 82`.

**Akar (verifikasi dulu):** di rantai modifier kartu `ExpandablePlayer.kt`, cari blok `graphicsLayer {` yang berisi `translationY = dragY.floatValue`. Bentuknya sekarang kurang lebih:
```kotlin
// SEBELUM
.graphicsLayer {
    translationY = dragY.floatValue
    shape = RoundedCornerShape(playerCardCorner(frame().cornerRadius, dragY.floatValue, dragCornerPx, rampPx))
    clip = !PlayerDiag.noClip          // atau: clip = true
}
```
`playerCardCorner` = `maxOf(frameCorner, dragCornerPx × (dragY / rampPx))` dengan `dragCornerPx = 72`, `rampPx = 144`, jadi `r = 0,5 × dy` px; di `p = 1` `frameCorner = 0`. Tulis satu kalimat konfirmasi dengan nomor baris. Jika bentuknya ternyata beda (misal memakai `Modifier.clip(...)` atau shape di tempat lain), **berhenti dan laporkan**.

**Perbaikan** (`PlayerGeometry.kt` + blok di atas):
```kotlin
const val PlayerMinClipRadiusPx = 8f      // ±2,7dp, estimasi
fun cardClipCorner(rPx: Float, minPx: Float = PlayerMinClipRadiusPx): Float = if (rPx < minPx) 0f else rPx

// SESUDAH
.graphicsLayer {
    translationY = dragY.floatValue
    val r = cardClipCorner(playerCardCorner(frame().cornerRadius, dragY.floatValue, dragCornerPx, rampPx))
    shape = if (r == 0f) RectangleShape else RoundedCornerShape(r)
    clip = !PlayerDiag.noClip          // pertahankan persis apa yang sekarang ada
}
```
Efek: setiap radius di bawah 8 px diganti persegi biasa. Ini juga menutup radius mendekati nol di akhir animasi buka (`lerp(72, 0, p)` saat `p > 0,89`). `playerCardCorner`, `playerFrame`, dan tesnya **tidak diubah**. Tidak ada tempat lain yang boleh memakai `RoundedCornerShape` dengan radius dinamis yang bisa mendekati nol; cari dengan `Select-String "RoundedCornerShape\("` di `ExpandablePlayer.kt`, `MorphingArtwork.kt`, `MiniPlayer.kt` dan laporkan hasilnya (artwork memakai radius 7 sampai 10dp = 21 sampai 30 px, aman; laporkan bila ada yang lain).

Tes (`PlayerGeometryTest`): `cardClipCorner(0f) = 0`, `(1.5f) = 0`, `(7.9f) = 0`, `(8f) = 8`, `(72f) = 72`, `(-3f) = 0`.

Laporan wajib: "mekanisme GPU belum terbukti; hipotesis diuji lewat rekaman Malik: setelah perbaikan, kecerahan layar di jendela snap-back harus tetap ≥ 80 (sebelumnya 63)". Commit `F9-P1`.

### P2 — Ambang tutup dari data lepas-tarikan

**Data (log `player-diag.txt`, 29 `REL`):** 11 snap-back, semuanya `dy` 105–289 px dengan kecepatan lepas −380 sampai +430 px/s (jari berhenti sebelum lepas); semua dismiss punya `dy` ≥ 289 atau kecepatan > 1.400.

Ganti isi `shouldDismissPlayer` dan konstanta (nama dan tanda tangan sama; tes F8 untuk fungsi ini **boleh diperbarui**):
```kotlin
const val PlayerDismissFraction = 0.10f      // 192 px di 1920 (sebelumnya 0,15 = 288 px)
const val PlayerFlingVelocityPx = 1200f
const val PlayerCancelVelocityPx = -300f     // jari bergerak naik cepat = batal
fun shouldDismissPlayer(dragY: Float, vPxPerSec: Float, hPx: Float): Boolean {
    if (vPxPerSec < PlayerCancelVelocityPx) return false
    return vPxPerSec > PlayerFlingVelocityPx ||
        (dragY > 0f && dragY + vPxPerSec / 5f > hPx * PlayerDismissFraction)
}
```
Tes (H = 1920), nilai dari log: `(105, 428.5) = false`, `(170, 99.6) = false`, `(200, 0) = true`, `(218, -31.1) = true`, `(235, -6.2) = true`, `(237, -25.2) = true`, `(257, -31.7) = true`, `(263, -84.4) = true`, `(280, 0) = true`, `(284, -80.4) = true`, `(289, -379.5) = false` (batal), `(0, 1300) = true`, `(20, 1100) = false`, `(191, 0) = false`, `(193, 0) = true`. Perhitungan saya: dari 11 snap-back di log, 8 berubah jadi menutup (sisanya 105, 170, dan 289 yang dibatalkan). Commit `F9-P2`.

### P3 — Dropdown link tidak boleh tertutup kapsul

**Bukti:** di video detik ±42 (Inbox, baris "Somebody's Watching Me"): panel "DOWNLOAD LINKS · dropload.com · Alive" berakhir di bawah kapsul, dan tombol Top menimpa baris link. Penyebab: sejak P2 FIX 8 daftar memanjang sampai dasar layar, jadi panel yang terbuka di dekat bawah tidak otomatis naik.

Kerjakan di Inbox, Queue, dan Library (cari state baris yang sedang terbuka: selektor `expandedTrackId` / `isExpanded` / `onTrackExpanded` di `InboxScreen.kt`, `QueueScreen.kt`, `LibraryScreen.kt`; jika Library tidak punya dropdown, lewati dan laporkan):
- Fungsi murni di berkas pure baru atau `PlayerGeometry.kt`:
  ```kotlin
  /** > 0 = gulir ke bawah sebesar ini (px) supaya dasar item tidak melewati batas terlihat */
  fun scrollDeltaToReveal(itemOffset: Int, itemSize: Int, viewportEnd: Int, afterContentPadding: Int, marginPx: Int): Int {
      val visibleEnd = viewportEnd - afterContentPadding - marginPx
      return (itemOffset + itemSize - visibleEnd).coerceAtLeast(0)
  }
  ```
  Tes: item di tengah → 0; dasar item 50 px melewati batas → 50; margin diperhitungkan; nilai negatif → 0.
- Pemakaian: setelah panel selesai membuka (ukuran item tidak berubah selama 2 frame berturut-turut, maksimum 600 ms), ambil `listState.layoutInfo`: item dengan `key == trackId`, lalu `listState.animateScrollBy(scrollDeltaToReveal(item.offset, item.size, layoutInfo.viewportEndOffset, layoutInfo.afterContentPadding, marginPx = 60.dp.toPx()).toFloat())`. `marginPx` 60dp sengaja menyisakan ruang untuk tombol Top. Tidak boleh mengubah posisi bila panel sudah terlihat penuh, tidak mengubah perilaku validasi/pindah-ke-Queue dropdown, dan tidak menggulir saat panel ditutup.
- Jangan membuat state scroll baru: pakai `listState` yang sudah ada (hasil P4 FIX 7, dari `ListStateStore`/parameter layar).
Commit `F9-P3`.

### P4 — Rilis normal 1.1.2

`versionCode = 14`, `versionName = "1.1.2"`. Bangun **tanpa** `-PplayerDiag` (`BuildConfig.PLAYER_DIAG = false`): tempel hasil `Select-String "PLAYER_DIAG" app\build\generated\source\buildConfig\release\com\djlibandro\BuildConfig.java` yang menunjukkan `false`. `testDebugUnitTest` (≥ 181 + tes baru, 0 gagal), `assembleRelease`, tempel keluaran nyata `Get-ChildItem app\build\outputs\apk\release`, `apksigner verify --verbose --min-sdk-version 27`, `aapt2 dump badging | findstr "versionName versionCode"` (harus `14` dan `1.1.2`). Konfirmasi APK dibangun dari HEAD (`git log -1 --format=%cd` dibandingkan waktu berkas APK). Perbarui hanya bagian yang berubah di `ACUAN.md` dan tambah Sesi baru di `docs/LOG-SESI.md` (catat akar kedip, data ambang, dan bahwa build diag 13 sudah digantikan). Tulis "belum terverifikasi di HP". Commit `F9-P4`.

### Definition of Done

- [ ] P1: konfirmasi akar dengan nomor baris; blok `graphicsLayer` sebelum/sesudah; tes `cardClipCorner`; hasil `Select-String "RoundedCornerShape\("` tertempel.
- [ ] P2: tes 15 kasus di atas lulus; `playerCardCorner`, `playerFrame`, `shouldDismiss` lama tidak berubah.
- [ ] P3: tes `scrollDeltaToReveal`; dilaporkan layar mana yang punya dropdown dan di mana pemicu gulirnya.
- [ ] P4: `BuildConfig.PLAYER_DIAG = false` terbukti; APK 1.1.2 build 14 cocok; satu commit per paket; tanpa `git add -A`; tanpa push.
- [ ] Tidak ada klaim "kedip hilang"/"mulus"/"terverifikasi di HP".

---

## Uji untuk Malik (J7, rekam layar, **tanpa HUD**; kirim videonya saja)

Pasang `djlibandro-v1.1.2-build14` **menimpa** build 13 (jangan uninstall).

1. **Kedip (terpenting):** tarik pemutar ±100 px, lepas, tunggu 2 detik; ulangi **6 kali**. Saya ukur kecerahan per frame: harus tidak ada penurunan (sebelumnya 82 → 63).
2. **Tutup:** tarik pelan ±1/5 layar (±200 px), lepas: menutup. Tarik ±50 px: kembali. Sentak cepat: menutup.
3. **Buka pemutar** 3 kali: tetap tanpa kedip di ujung animasi.
4. **Dropdown:** buka dropdown "Download links" di baris paling bawah yang terlihat, dengan lagu yang sedang diputar: panel naik sampai terlihat penuh di atas kapsul.
5. **Belum tercakup sebelumnya:** gulir Inbox ke tengah → Queue → Library → Inbox: posisi sama. Lagu yang sedang diputar: judul merah + latar tipis terlihat.
6. **Tombol download di pemutar penuh** pada lagu dari Inbox: link terbuka, muncul "Moved to Queue", lagu pindah ke Queue.
