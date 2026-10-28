# DOSIR DEFECT B1: INBOX ROW SWIPE-TO-SELECT LAYOUT SHIFT & VISUAL JITTER

Tanggal: 2026-10-28
Penemu: Malik (Ground Truth Video: `Screenshot_2026-10-28_212316.105.mp4`)
Investigasi & Analisis: A1 (Android Bug Hunter) & A2 (Motion Specialist)
Klasifikasi: Defect (Bug)

---

## 1. Gejala & Bukti Video
- **Gejala visual pada Samsung Galaxy J7 Prime:**
  Saat pengguna melakukan swipe ke kiri secara berulang pada baris lagu di Inbox:
  1. Daftar LazyColumn melompat secara vertikal dan tersentak (layout shift).
  2. Terlihat kedipan/seam hitam di belakang item.
  3. Tipografi teks terpotong sebagian selama animasi (contoh: *"OVE FOUND LOVE"*).
  4. Bar seleksi bawah (*"N selected / Move to Queue"*) muncul/hilang secara tiba-tiba tanpa interpolasi halus.

---

## 2. Analisis Akar Masalah Arsitektur (Mathematical & Architectural Proof)

### Akar 1: Perubahan Dinamis Content Padding LazyColumn
- Lokasi: `app\src\main\java\com\djlibandro\ui\inbox\InboxScreen.kt` (baris 408–412)
  ```kotlin
  val listBottomPadding = LocalListBottomInset.current + if (selectedIds.isNotEmpty()) 64.dp else 0.dp
  LazyColumn(
      state = listState,
      contentPadding = PaddingValues(bottom = listBottomPadding),
      modifier = Modifier.fillMaxSize()
  )
  ```
- **Mekanisme Kegagalan:**
  Saat baris pertama di-swipe, `selectedIds` berubah dari kosong (`0`) menjadi berisi (`1`).
  Hal ini mengubah `listBottomPadding` sebesar `+64.dp` secara instan pada frame yang sama ketika jari pengguna masih menyelesaikan swipe.
  Perubahan `contentPadding` pada `LazyColumn` memaksa pass ukur-dan-tata-letak (measure and layout) ulang penuh, menggeser koordinat item yang sedang disentuh pengguna.

### Akar 2: Konflik AnchoredDraggable Snap-Back pada SwipeToDismissBox
- Lokasi: `app\src\main\java\com\djlibandro\ui\components\SwipeSelectRow.kt` (baris 38–46)
  ```kotlin
  val state = rememberSwipeToDismissBoxState(
      confirmValueChange = { value ->
          if (value == SwipeToDismissBoxValue.EndToStart) {
              currentOnSwipeSelect()
          }
          false // Memaksa snap kembali
      },
      positionalThreshold = { distance -> distance * 0.3f }
  )
  ```
- **Mekanisme Kegagalan:**
  Dalam Material3 `SwipeToDismissBox`, mengembalikan `false` pada `confirmValueChange` membatalkan dismiss dan memaksa animasi snap-back internal menuju `Settled`.
  Namun, velocity tracker pointer gesture masih aktif saat animasi dimulai, dan pemanggilan `currentOnSwipeSelect()` memicu recomposition induk yang mengubah padding LazyColumn di saat bersamaan. Benturan ini menghasilkan hentakan posisi tanpa interpolasi mulus.

---

## 3. Rencana Solusi Arsitektur
1. Pisahkan buffer padding bawah `LazyColumn` agar konstan (reserve constant inset buffer), dan animasikan bar seleksi bawah secara independen menggunakan `AnimatedVisibility` dengan slide/fade tanpa memodifikasi `contentPadding` LazyColumn.
2. Ganti pendekatan hacky `SwipeToDismissBox(confirmValueChange = false)` dengan custom horizontal pointer input drag handler yang stabil dengan spring interpolation, atau pastikan swipe offset tidak pernah merusak batas layout item.
3. Isolasi pembacaan state seleksi agar toggle baris tidak memicu rekomposisi seluruh baris non-target di `LazyColumn`.

---

## 4. Kriteria Keberhasilan (Definition of Done B1)
- 20 swipe berurutan menghasilkan 0 frame drop >16ms dan 0 lonjakan layout pada SM-G610F.
- Verifikasi visual membuktikan nol pemotongan teks atau kedipan hitam latar belakang.
- Compose unit test membuktikan bahwa seleksi baris tidak memicu rekomposisi pada baris lain.
