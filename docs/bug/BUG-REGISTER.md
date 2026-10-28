# REGISTER CACAT & TEMUAN SISTEM (BUG-REGISTER.md)

Tanggal: 2026-10-28
Penanggung Jawab: A1 (Android Bug Hunter)
Verifikasi Audit: A7 (Adversarial Red Team)

---

## 1. Defect (Bug)

### B1: Inbox Row Swipe-to-Select Layout Shift & Visual Jitter
- **Komponen:** `app\src\main\java\com\djlibandro\ui\components\SwipeSelectRow.kt`, `ui\inbox\InboxScreen.kt`
- **Symptom:** Swipe baris berulang memicu lompatan scroll LazyColumn, clipping teks tipografi, dan kedipan frame hitam.
- **Akar Masalah:**
  1. `listBottomPadding` pada `LazyColumn` berubah dinamis (+64dp) saat `selectedIds.isNotEmpty()`, memicu remeasure/layout pass seketika di tengah animasi swipe.
  2. `SwipeToDismissBox(confirmValueChange = { false })` memicu konflik internal snap-back dengan velocity gesture.
- **Tingkat Keparahan:** HIGH (Merusak UX navigasi utama & gesture)
- **Status:** Direproduksi -> Siap Diperbaiki di Fase 4

### B2: MyTag Genre/Vocal Wizard First-Tap Freeze & Step Skips
- **Komponen:** `app\src\main\java\com\djlibandro\ui\mytag\MyTagSheet.kt`, `mytag\MyTagRules.kt`
- **Symptom:** Ketukan pertama pada tombol Ya/Tidak di wizard Genre tidak merespons secara visual (pertanyaan tidak berganti). Ketukan berulang memicu lompatan beberapa langkah sekaligus.
- **Akar Masalah:** `GenreWizard` dan `VocalWizard` adalah Kotlin POJO biasa tanpa observasi Compose Snapshot State (`mutableStateOf`). Karena `selectedGenre` tetap `null` pada pertanyaan 1, Compose melewatkan rekomposisi secara total.
- **Tingkat Keparahan:** HIGH (Menghambat alur kurasi MyTag)
- **Status:** Direproduksi -> Siap Diperbaiki di Fase 4

### B3: Silent Swallowing Exception on External Link Intent
- **Komponen:** `app\src\main\java\com\djlibandro\Navigation.kt:183`, `ui\inbox\InboxScreen.kt:470`
- **Symptom:** Jika browser eksternal tidak ditemukan atau `startActivity` gagal karena pembatasan sistem, exception ditelan tanpa feedback ke pengguna.
- **Tingkat Keparahan:** LOW (Resiliensi intent)
- **Status:** Diidentifikasi -> Diremediasi di Fase 5

---

## 2. Design Flaw (Cacat Desain)
*Nihil temuan aktif yang membutuhkan eskalasi ke Malik di luar B1 dan B2.*

---

## 3. Spec-Compliant Behavior (Perilaku Sesuai Spesifikasi)
- **Playback Otomatis Trek Berikutnya:** Pemutaran sekuensial setelah trek selesai adalah perilaku yang diinginkan (Klausul Kunci 2.1).
- **Penghapusan BPM/Key:** Tetap dihapus dan dilarang dikembalikan (Klausul Kunci 2.1).

---

## 4. Hardware Boundary (Batas Perangkat Fisik)
- **Exynos 7870 (14nm Cortex-A53 8-core) & 3GB RAM:**
  - Keterbatasan decoding grafis: Image loading pada `LazyColumn` wajib dibatasi ke Coil disk cache 25MB RGB_565 untuk mencegah GC thrashing.
  - Alokasi memori budget ketat: dilarang retain bitmap tak terkompresi di UI state.
