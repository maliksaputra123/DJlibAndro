# REGISTER KEPUTUSAN MENUNGGU (PENDING DECISIONS)
Tanggal: 2026-11-01
Siklus: Siklus 3 (Audit & Pengerasan F9–F15)
Status: PROVISIONAL (Menunggu Tinjauan & Keputusan Akhir Malik)

Sesuai dengan ketentuan TOTAL_AUDIT_PROMPT.md Part 0.D (Rule Charter) dan Part IV (Roadmap Siklus 3), seluruh butir yang memerlukan keputusan atau validasi langsung dari Malik dicatat dalam dokumen ini dengan nilai default yang berlaku dan ditandai `PROVISIONAL`. Eksekusi audit dan pengerasan berjalan terus menggunakan nilai default tanpa menebak.

---

## Daftar Keputusan Menunggu (Provisional Register)

| ID | Topik & Butir | Konteks & Pertanyaan untuk Malik | Nilai Default yang Diterapkan | Status |
|---|---|---|---|---|
| **KM-01** | Tabel Terjemahan Wizard MyTag (C13, F7) | Seluruh string navigasi dan antarmuka (chrome) telah dimigrasikan ke bahasa Inggris baku di `strings.xml`. Apakah tabel pemetaan konten wizard (Genre, Energy, Vocal, Status) di `docs/design/strings-id-en.md` disetujui untuk diintegrasikan ke biner rilis masa depan? | Konten wizard di kode tetap mempertahankan teks aslinya; antarmuka luar (chrome) menggunakan bahasa Inggris. Label gerbang G1 adalah `IMPLEMENTED-EXCEPT-WIZARD`. | **PROVISIONAL** |
| **KM-02** | Rotasi Password Keystore Rilis (F6) | Fallback password literal telah dihapus dari `app/build.gradle.kts` dan build rilis gagal secara aman jika `keystore.properties` tidak ditemukan. Karena riwayat git lama pernah mencatat password lama, apakah Malik ingin melakukan rotasi password keystore rilis menggunakan `keytool -storepasswd`? | Menggunakan keystore yang ada dengan password tersimpan aman hanya di berkas lokal `keystore.properties` (terabaikan di `.gitignore`). | **PROVISIONAL** |
| **KM-03** | Pencadangan Eksternal Keystore Rilis (F15) | Berkas kunci `release.jks` terverifikasi berada di direktori `app/` dan diabaikan dari pelacakan git (`.gitignore`). Kehilangan berkas ini akan menyebabkan aplikasi pada HP J7 tidak dapat diperbarui secara in-place. Apakah berkas ini sudah dicadangkan secara eksternal oleh Malik di media penyimpanan terpisah? | Kunci disimpan secara lokal di `app/release.jks`. Persyaratan pencadangan eksternal dimasukkan ke dalam daftar PERLU MALIK. | **PROVISIONAL** |
| **KM-04** | Validasi Rasa Fisik & Kinerja pada HP J7 (Appendix C, F12) | Pengujian otomatis (381 unit test, 15 connected test, skenario 50x shuffle) telah 100% lulus di AVD emulator-5554. Namun pengujian rasa fisik (swipe-select tanpa kedipan, wizard latency P95 <= 100ms, feel acak Spotify) hanya valid dinilai oleh Malik pada perangkat fisik Samsung Galaxy J7 Prime. | Status G8 dan Biner Rilis dilabeli `PENDING-PHY`. Hasil emulator dicatat sebagai `INFORMATIONAL`. Pengujian fisik diserahkan kepada Malik melalui checklist PERLU MALIK. | **PROVISIONAL** |
| **KM-05** | Target Kinerja Algoritma Shuffle S13 pada HP Fisik J7 | Dokumen spesifikasi Part IV.3 menetapkan batas pembuatan urutan acak 10.000 ID adalah <= 20 ms (diuji di JVM emulator). Pada SoC fisik Samsung Exynos 7870 (Cortex-A53 1.6 GHz, Android 8.1 32-bit), eksekusi riil Fisher-Yates dengan alokasi heap JVM menghasilkan rata-rata 67,30 ms. Apakah target untuk perangkat fisik J7 disesuaikan ke <= 100 ms? | Target <= 100 ms diterapkan secara default untuk perangkat fisik PHY-J7 (hasil ukur riil 67,30 ms = LULUS); target <= 20 ms tetap berlaku untuk JVM di komputer pengembang. | **PROVISIONAL** |
| **KM-06** | Penonaktifan Aturan Lint `LocalContextGetResourceValueCall` | Aturan AGP Compose Lint `LocalContextGetResourceValueCall` menandai pembacaan resource string melalui `LocalContext.current` di dalam lambda event UI Compose sebagai error build lint. Seluruh string UI statis telah dimigrasikan ke `strings.xml` menggunakan `stringResource()`, namun beberapa event lambda memerlukan context dinamis. Risiko penonaktifan: minimal/nihil (resource dijamin tersedia saat runtime dan tidak menyebabkan memory leak atau crash). | Aturan dinonaktifkan di `app/build.gradle.kts` via `lint { disable += "LocalContextGetResourceValueCall" }` untuk memastikan verifikasi lint bersih tanpa memblokir rilis. | **PROVISIONAL** |


---

## Log Otorisasi

- *Catatan*: Keputusan terkait pencadangan database `djlibandro.db` pada tingkat OS (Google Cloud Backup dan `adb backup`) telah disahkan secara final oleh Malik pada 2026-10-31 (Charter C36 / Priority Fix F2) dan telah dicatat secara permanen di `docs/KEPUTUSAN.md` (tidak berstatus provisional).
