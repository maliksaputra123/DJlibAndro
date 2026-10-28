# DOSIR DEFECT B2: MYTAG GENRE/VOCAL WIZARD FIRST-TAP FREEZE & STEP SKIPS

Tanggal: 2026-10-28
Penemu: Malik (Ground Truth Video: `Screenshot_2026-10-28_212316.105.mp4`)
Investigasi & Analisis: A1 (Android Bug Hunter) & A2 (Motion Specialist)
Klasifikasi: Defect (Bug)

---

## 1. Gejala & Bukti Video
- **Gejala visual pada Samsung Galaxy J7 Prime:**
  1. Saat membuka MyTag bottom sheet pada trek, mengetuk tombol **Ya** atau **Tidak** pada wizard Genre tidak memberikan respons visual pada ketukan pertama (ripple tombol menyala, tetapi teks pertanyaan tetap diam pada Pertanyaan 1).
  2. Karena merasa ketukan tidak masuk, pengguna mengetuk berkali-kali.
  3. Setelah ketukan berulang, wizard tiba-tiba melompati beberapa pertanyaan sekaligus atau langsung meloncat ke layar energi/ringkasan dengan tag yang tidak sesuai niat pengguna.

---

## 2. Analisis Akar Masalah Arsitektur (Mathematical & Architectural Proof)

### Akar 1: Pelanggaran Model Snapshot State Compose
- Lokasi: `app\src\main\java\com\djlibandro\ui\mytag\MyTagSheet.kt` (baris 130 & 250–270)
  ```kotlin
  val genreWizard = remember { GenreWizard() }
  // ...
  val currentQ = genreWizard.current
  // ...
  SheetPrimaryButton(
      text = "Ya",
      onClick = {
          genreWizard.answer(true)
          if (genreWizard.result != null) {
              selectedGenre = genreWizard.result
          }
      }
  )
  ```
- Lokasi Kelas Sumber: `app\src\main\java\com\djlibandro\mytag\MyTagRules.kt` (baris 122–188)
  ```kotlin
  class GenreWizard {
      private var ruleIndex: Int = 0
      private var questionIndex: Int = 0
      private var yesCountInCurrentRule: Int = 0
      var result: String? = null
      // ...
  }
  ```
- **Mekanisme Kegagalan:**
  `GenreWizard` adalah objek Kotlin murni (POKO) dengan properti internal `var` biasa yang **TIDAK diobservasi oleh Compose Snapshot System** (bukan `mutableStateOf` atau `StateFlow`).
  Saat pengguna mengetuk "Ya" pada pertanyaan 1:
  1. `genreWizard.answer(true)` mengubah `ruleIndex` atau `questionIndex` internal.
  2. Karena pertanyaan 1 belum menghasilkan `result != null`, variabel `selectedGenre` di `MyTagSheet` tetap `null`.
  3. **Tidak ada satu pun Compose State yang berubah nilainya!**
  4. Compose runtime melihat Snapshot State tidak mengalami mutasi, sehingga Compose **melewati rekomposisi secara total** (recomposition skipped).
  5. Layar tetap membeku menampilkan Pertanyaan 1.
  6. Pengguna mengetuk berkali-kali. Setiap ketukan mengubah mutasi internal `genreWizard` di latar belakang.
  7. Ketika `genreWizard.result != null` akhirnya tercapai (atau event UI lain memicu rekomposisi tak terduga), seluruh kemajuan step langsung terproses sekaligus dalam satu frame, memicu "lompatan multi-langkah" (step skips).

### Akar 2: Tidak Ada Persistensi Antar-Konfigurasi (remember vs rememberSaveable)
- `remember { GenreWizard() }` dan `remember { VocalWizard() }` akan hilang dan ter-reset ke Pertanyaan 1 jika terjadi rotasi layar atau pemulihan proses Android.

---

## 3. Rencana Solusi Arsitektur
1. Integrasikan state wizard ke dalam Compose State yang reaktif:
   - Membuat `GenreWizardState` dan `VocalWizardState` sebagai immutable data class yang di-wrap dalam `mutableStateOf` / `StateFlow` atau custom `rememberSaveable` state holder dengan `Saver`.
   - Setiap pemanggilan `answer(Boolean)` atau `back()` mengembalikan instance state baru yang meng-update observable state, menjamin rekomposisi instan pada frame berikutnya (<=16ms).
2. Terapkan debounce tap (menolak klik ganda <200ms) untuk mencegah double-tap aksidental saat animasi pergantian pertanyaan sedang berjalan.
3. Terapkan perbaikan identik pada `VocalWizard`.

---

## 4. Kriteria Keberhasilan (Definition of Done B2)
- Unit test Compose membuktikan: Mengetuk "Ya" pada Pertanyaan 1 memperbarui teks pertanyaan ke Pertanyaan 2 pada frame berikutnya secara sinkron.
- 30 siklus pengujian ADB otomatis pada SM-G610F menghasilkan 100% transisi deterministik tanpa tap hilang atau step terlompati.
- Rotasi layar saat wizard sedang dijawab mempertahankan posisi dan riwayat jawaban.
