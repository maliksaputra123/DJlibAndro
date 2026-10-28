# Kronologi Perjalanan Proyek (PERJALANAN-PROYEK.md)

Dokumen ini mencatat evolusi kronologis rekayasa perangkat lunak sistem kurasi musik dari inisiasi awal (FIX-1) hingga tercapainya rilis komersial v1.0.0.

---

## 1. Fase Inisiasi & Arsitektur Inti (FIX-1 hingga FIX-5)
- **FIX-1 (Fondasi Proyek):** Pembentukan struktur dasar modul Android Kotlin, konfigurasi Gradle KTS, dan penyiapan entitas SQLite awal untuk lagu dan akun sumber SoundCloud.
- **FIX-2 (Integrasi Audio Media3):** Penggantian MediaPlayer lawas dengan AndroidX Media3 ExoPlayer, implementasi foreground service untuk pemutaran audio di latar belakang.
- **FIX-4 (Sistem Antrean & Inbox):** Pemisahan konsep Inbox (lagu baru hasil pantauan) dan Antrean (Queue untuk lagu yang sedang dipilah).
- **FIX-5 (Migrasi Desain Apple Music):** Penerapan palet gelap kanonikal Apple Music (`#000000` Canvas, `#1D1D1F` Surface, `#2C2C2E` Raised, `#FA243C` Red Accent).

---

## 2. Fase Crate & Penandaan Cerdas (FIX-6 hingga FIX-11)
- **FIX-6 (Download Crates):** Penambahan fitur pengelompokan lagu ke dalam krate unduhan lokal dan migrasi Room Database ke versi 2.
- **FIX-7 (Ekstraksi & Validasi Tautan):** Implementasi modul ekstraksi tautan pihak ketiga (Hypeddit, Toneden, Bandcamp, Dropbox, Google Drive) dengan deteksi status tautan aktif (*alive link*).
- **FIX-8 & FIX-9 (Format Rekordbox My Tag):** Desain wizard penandaan Genre, Energy level, Vocal presence, dan Track status yang selaras dengan sistem taksonomi Pioneer DJ Rekordbox.
- **FIX-10 & FIX-11 (Performa Exynos 7870):** Optimasi alokasi bitmap Coil (RGB_565), pemangkasan alokasi memori heap, dan pembatasan cache gambar disk 25 MB untuk perangkat Samsung Galaxy J7 Prime dengan RAM 3 GB.

---

## 3. Fase Integrasi Desktop & Spesifikasi .djcrate (FIX-12 hingga FIX-17 & DESKTOP 1-2)
- **FIX-12 s/d FIX-17 (Spesifikasi Kontrak Data):** Pembentukan format portabel `.djcrate` skema v1 berbasis JSON UTF-8 yang diekspor melalui Storage Access Framework (SAF) Android.
- **DESKTOP-1 (Aplikasi Windows Mandiri):** Pembangunan aplikasi desktop DJ Crate berbasis Python 3 dan Microsoft Edge WebView2 runtime.
- **DESKTOP-2 & DESKTOP-2V (Pengerasan & Review Independen):** Audit komprehensif terhadap keamanan path traversal pada identifier crate, mitigasi nama perangkat Windows (CON, NUL), sinkronisasi status tautan yang telah dibuka, dan pembatasan pemotongan teks elipsis CSS.

---

## 4. Fase Penyempurnaan Akhir Komersial (Fase 0 hingga Fase 8)
- **Fase 0 & 1 (Pre-Flight & Baseline):** Audit integritas hardware fisik (Samsung J7 Prime SM-G610F), perekaman baseline 333 tes JVM dan 52 tes desktop, serta ratifikasi 8 keputusan arsitektur (G1–G8).
- **Fase 2 & 3 (Dosir & Registri Defek):** Rekonstruksi akar masalah Bug B1 (pergeseran layout swipe seleksi pada Inbox) dan Bug B2 (pembekuan ketukan pertama wizard My Tag).
- **Fase 4 (Penyelesaian Arsitektural Root-Cause):**
  - Mengganti `SwipeToDismissBox` dengan gestur pointer input horizontal murni dan interpolasi pegas di `SwipeSelectRow.kt`.
  - Mengangkat state `GenreWizard` dan `VocalWizard` ke dalam Compose snapshot state model dengan `rememberSaveable` dan debounce 200ms di `MyTagSheet.kt`.
  - Peningkatan tes unit JVM Android dari 333 menjadi 337 tes hijau.
- **Fase 5 (Standarisasi Komersial & Anti-Slop):** Pembersihan seluruh blok catch kosong, penegakan target sentuh minimum 48dp x 48dp pada seluruh chip interaktif, penanganan ramah pengguna pada kegagalan intent peramban eksternal.
- **Fase 6 (Appendix A Desktop 2R):** Pengambilan bukti visual WebView2 (`app_window_v3.png`), metrik DOM tanpa scrollbar horizontal, probe keamanan 11 payload path traversal, dan pengujian kontrak data Unicode dengan fidelitas 100%.
- **Fase 7 & 8 (Sanitasi Repositori & Verifikasi Rilis):** Pemindahan seluruh berkas historis ke `docs/arsip/` dan `_arsip/`, penataan 100% buku cakupan berkas, dan build biner rilis tertanda tangan.
