# REGISTER KEPUTUSAN ARSITEKTUR & PRODUK (G1 – G8)
Tanggal: 2026-10-28
Status: LOCKED / FINAL (Disahkan oleh Malik)

---

## 1. Gerbang Keputusan Pra-Selesai (Pre-Resolved Decisions)

| Gerbang | Domain | Keputusan | Mandat Operasional |
|---|---|---|---|
| **G1** | Bahasa & Lokalisasi | **English untuk UI Aplikasi; Bahasa Indonesia untuk Dokumentasi** | Seluruh string UI in-app, button, dialog, toast, dan accessibility label harus berada di `strings.xml` dalam bahasa Inggris yang alami dan baku. Seluruh dokumentasi teknis, catatan arsitektur, dan log kemajuan ditulis dalam Bahasa Indonesia. |
| **G2** | Penanganan Error | **Pesan Ramah & Solutif (Bebas Tech Slop)** | Dilarang menampilkan raw exception, kode HTTP 500/404, atau stack trace langsung ke komponen UI pengguna. Gunakan pesan yang solutif, empatik, dan actionable (contoh: *"Connection lost. Tap to retry"* alih-alih *"SocketTimeoutException: failed to connect"*). |
| **G3** | Telemetri Crash | **Layar Diagnostik Lokal (Offline & Privat)** | Layar Diagnostik ringan (dapat diakses via Settings/About). Menyimpan log crash lokal selama 7 hari dengan opsi Lihat, Salin, atau Hapus. Nol analitik eksternal atau transmisi jaringan pihak ketiga. |
| **G4** | Haptik | **Umpan Balik Haptik Halus (Dapat Dinonaktifkan)** | Haptik taktil ringan (`HapticFeedbackType.TextHandleMove` atau tactile tick singkat) pada swipe-to-select dan ketukan tombol utama. Sediakan toggle global di pengaturan aplikasi untuk mematikan haptik. |
| **G5** | Tema Desktop | **Dark Mode Eksklusif (Paritas 1:1 Mobile)** | DJ Crate (Desktop) wajib mematuhi tema gelap Apple Music persis sesuai `docs\design\tokens.md` (`#000000` canvas, `#1D1D1F` surface, `#F5F5F7` text). Jangan buat tema terang Windows. |
| **G6** | Pengemasan Desktop | **Direktori Portabel + Desktop Shortcut** | Kemas DJ Crate sebagai zip portabel bersih berisi executable standalone dan aset web, dilengkapi generator shortcut PowerShell (`Create-Shortcut.ps1`). |
| **G7** | Pembersihan Kode Warisan | **Penghapusan Bersih Kode Analisis Audio Mati** | Hapus semua referensi build residu, dependensi tak terpakai, atau paket mati terkait analisis BPM/Key lama (`analysis\*`, native build flags) untuk menghemat ukuran APK dan alokasi memori. |
| **G8** | Tanda Tangan Akhir | **Verifikasi Berkelanjutan (Tanpa Tunggu Buatan)** | Tandai rilis final segera setelah seluruh automated test suite ADB, Compose tests, dan checklist Definition of Done lulus 100%. Tidak ada masa tunggu buatan 7 hari. |

---

## 2. Klausul Kunci Fleksibel (Flexible Locks Clause)

Aturan struktural berikut terkunci secara default:
1. Bidang BPM dan Key tetap dihapus dan dilarang dikembalikan.
2. Selesainya pemutaran satu trek memicu pemutaran sekuensial trek berikutnya secara instan.
3. Tindakan Scan di dalam satu akun memindai seluruh sumber konfigurasi akun tersebut.
4. Tidak ada fitur backup/restore di dalam aplikasi (in-app manual UI) untuk database Perpustakaan utama. Pencadangan tingkat sistem operasi (Google Cloud Backup, Device-to-Device Transfer, dan ADB backup) untuk database `djlibandro.db` diizinkan dan aktif demi keselamatan data (Charter C36, Disetujui Malik 2026-10-31).
5. Unduhan Crate terpisah dari crate Perpustakaan.
6. Migrasi SQLite Room wajib eksplisit dan non-destruktif (dilarang menggunakan `fallbackToDestructiveMigration`).

*Protokol Perubahan:* Modifikasi hanya diizinkan melalui RFC formal di `docs\koordinasi\RFC-<topik>.md` dengan persetujuan tertulis dari Malik.

---

## 3. Log Amandemen Keputusan Terkunci

| Tanggal | Target | Perubahan & Keputusan | Dasar Keputusan & Otorisasi |
|---|---|---|---|
| **2026-10-31** | Klausul Kunci Fleksibel #4 (`docs/KEPUTUSAN.md`, `backup_rules.xml`, `data_extraction_rules.xml`) | Mengklarifikasi bahwa batasan hanya berlaku untuk fitur/UI cadangan manual di dalam aplikasi (*in-app backup/restore UI*). Pencadangan tingkat sistem operasi (Android Auto Backup / Google Cloud Backup, Device-to-Device Transfer, dan `adb backup`) untuk `djlibandro.db` dan `djlibandro.db-wal` diizinkan dan diaktifkan. Berkas sementara SQLite shared memory (`djlibandro.db-shm`) tetap dikecualikan. | **Charter C36 (APPROVED by Malik 2026-10-31)** / Priority Fix F2. Bertujuan memulihkan *safety net* Law 3 (Zero-Data-Loss Backup Protocol) pada Android 8.1 / API 27 (Samsung J7 Prime) dan Android 12+ (API 31+). |
| **2026-11-10** | Lint Compose `LocalContextGetResourceValueCall` (`app/build.gradle.kts`, `KM-06`) | Mengaktifkan kembali aturan `LocalContextGetResourceValueCall` yang sebelumnya dinonaktifkan di `app/build.gradle.kts:90` dan mengganti 15 pemanggilan `context.getString(...)` di lambda UI (`CrateDetailScreen`, `InboxScreen`, `QueueScreen`) dengan `LocalResources.current.getString(...)`. Hasil verifikasi `lintDebug`: `0 errors, 53 warnings`. | **Siklus 4 W3** (`SELESAIKAN_PROMPT.md`); menutup **KM-06** dengan standar Android Compose resmi. |

