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
4. Tidak ada backup/restore otomatis untuk database Perpustakaan utama.
5. Unduhan Crate terpisah dari crate Perpustakaan.
6. Migrasi SQLite Room wajib eksplisit dan non-destruktif (dilarang menggunakan `fallbackToDestructiveMigration`).

*Protokol Perubahan:* Modifikasi hanya diizinkan melalui RFC formal di `docs\koordinasi\RFC-<topik>.md` dengan persetujuan tertulis dari Malik.
