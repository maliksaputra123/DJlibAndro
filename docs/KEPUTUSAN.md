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
| **2026-11-11** | **DR-001** `PlaybackService` (`app/src/main/AndroidManifest.xml`) | Memilih opsi (a) `android:exported="false"` (skor terbobot: Opsi a = 4×5 + 3×5 + 2×5 + 1×5 = 50 vs Opsi b `exported="true"` = 4×5 + 3×3 + 2×5 + 1×3 = 42). Alasan: blokir binding pihak ketiga (`MediaSessionService`/`MEDIA_BUTTON`), sedangkan tombol notifikasi (`Seek to previous item`, `Pause`, `Seek to next item`), kontrol layar kunci, dan `KEYCODE_MEDIA_NEXT`/`PLAY_PAUSE`/`PREVIOUS` tetap lulus 100% di `AVD-J7` (API 27) & `AVD-36` (API 36) via `PlaybackServiceControlsTest` (`PENDING-PHY` untuk HP fisik J7 Prime). | **Siklus 4 W5** (`SELESAIKAN_PROMPT.md`), Decision Protocol Charter. |

---

## 4. Register Keputusan Terstruktur (`DR-nnn`)

### DR-001: Visibilitas `PlaybackService` (`android:exported`)
- **Tanggal & Pembuat**: 2026-11-11 (Siklus 4 W5, A0 + Q-PLAY).
- **Konteks**: Riwayat `git log -p` menunjukkan `ad571e1` mengubah `PlaybackService` menjadi `exported="false"`, lalu `689c304` mengembalikannya ke `exported="true"` bersama `<action android:name="android.intent.action.MEDIA_BUTTON" />` saat membenahi hilangnya `MediaSession` pada `playError()`. Dokumen `GATE-STATUS.md` sebelumnya masih mengklaim `exported="false"`.
- **Opsi yang Diuji**:
  - **Opsi (a)**: `android:exported="false"` (tidak dapat di-bind aplikasi eksternal; kontrol sistem memakai `MediaSession` Binder + `PendingIntent` UID aplikasi sendiri).
  - **Opsi (b)**: `android:exported="true"` dengan pembatasan pemanggil di `onGetSession`.
- **Evaluasi L1 & Skor (UX×4, Stabilitas/Keamanan×3, Performa/Baterai J7×2, Maintainability×1)**:
  - Keduanya lolos gerbang keras L1; Opsi (a) lebih aman karena menutup permukaan serangan binding eksternal tanpa mengorbankan integrasi sistem.
  - Uji empiris `PlaybackServiceControlsTest` dengan pemutaran WAV nyata di `AVD-J7` (API 27) dan `AVD-36` (API 36) membuktikan: notifikasi Media3, tombol aksi notifikasi, kontrol saat layar mati/terkunci (`KEYCODE_SLEEP`), serta tombol media (`NEXT`, `PLAY_PAUSE`, `PREVIOUS`) seluruhnya tetap berfungsi pada Opsi (a). Pada API 36, `MediaSessionCompat` mencetak peringatan `Couldn't find a unique registered media button receiver` secara identik baik pada `exported="false"` maupun `exported="true"`. Catatan: pada kematian proses (`kill -9`) ketika belum ada antrean aktif/persisten di memori, sistem tidak merestorasi `PlaybackService` pada kedua opsi (`PlaybackService.onStartCommand` memang memanggil `stopSelf()` bila antrean kosong). Verifikasi perangkat fisik J7 Prime berstatus `PENDING-PHY`.
  - **Skor**: Opsi (a) = **50** (`5×4 + 5×3 + 5×2 + 5×1`) > Opsi (b) = **42** (`5×4 + 3×3 + 5×2 + 3×1`).
- **Keputusan**: **Opsi (a) `android:exported="false"`**.
- **Rencana Pembalikan**: Ubah `android:exported="true"` di `app/src/main/AndroidManifest.xml` jika pada HP fisik `PHY-J7` terbukti ada pengontrol Bluetooth/headset OEM Samsung yang membutuhkannya.

