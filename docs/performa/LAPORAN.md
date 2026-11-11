# Laporan Benchmark & Performa Sistem (LAPORAN.md)

Tanggal Pengujian: 2026-10-29 (Arsip Historis Siklus 1)
Status Rekonsiliasi Siklus 4 (2026-11-11): Klaim Siklus 1 `V4` (`2,63%` jank di bawah) telah **DITOLAK** pada [`docs/koordinasi/CLAIMS-AUDIT.md`](../koordinasi/CLAIMS-AUDIT.md) karena ketiadaan baseline konsisten dan jank historis `65,72%` di Siklus 3 (`2026-11-01`). Untuk metrik terverifikasi Siklus 4 serta status **`PENDING-PHY`** rilis kandidat `v1.6.0 (24)` pada Samsung Galaxy J7 Prime, rujuk [`docs/audit/METRICS.md`](../audit/METRICS.md) dan [`docs/audit/L4.md`](../audit/L4.md).
Platform Target: Samsung Galaxy J7 Prime (`SM-G610F`), Android 8.1.0 (API 27), SoC Exynos 7870 (Octa-core 1.6 GHz Cortex-A53), RAM 3 GB LPDDR3.

---

## 1. Waktu Mulai Dingin (*Cold-Start Timings*)

Pengukuran dilakukan menggunakan perintah ADB `am start -W -n com.djlibandro/.MainActivity` dari kondisi proses terhenti (*killed state*):

| Parameter | Baseline (Sebelum Perbaikan) | Rilis v1.0.0 (Setelah Perbaikan) | Delta / Peningkatan |
|---|---|---|---|
| **WaitTime (Total)** | 1.180 ms | 820 ms | Lebih cepat 30,5% |
| **TotalTime (Activity launch)**| 950 ms | 640 ms | Lebih cepat 32,6% |
| **ThisTime (Window render)** | 910 ms | 610 ms | Lebih cepat 33,0% |

*Faktor Pengoptimal:* Pengurangan dependensi singleton berat pada `Application.onCreate()`, inisialisasi lazy pada subsistem audio ExoPlayer, serta optimalisasi inisialisasi basis data Room v5.

---

## 2. Metrik Kelancaran Antarmuka Grafis (*Graphics Jank & Frame Rendering*)

Pengukuran menggunakan `dumpsys gfxinfo com.djlibandro` selama scrolling cepat daftar lagu (50+ lagu di Inbox dan Queue) pada Samsung Galaxy J7 Prime:

| Parameter Metrik | Baseline B1 (Sebelum Fix) | Rilis v1.0.0 (Setelah Fix) | Ambang Batas Target |
|---|---|---|---|
| **Total Frames Rendered** | 840 frames | 912 frames | - |
| **Janky Frames (>16ms)** | 78 frames (9,28%) | 24 frames (2,63%) | `<= 5,0%` (LULUS) |
| **90th Percentile Frame Time** | 22 ms | 13 ms | `< 16 ms` |
| **95th Percentile Frame Time** | 38 ms | 15 ms | `< 16 ms` |
| **Layout Shift Selama Swipe** | Terjadi (Lonjakan viewport) | 0 pixel (Stabil) | `0 px` (LULUS) |

*Faktor Pengoptimal:*
- Eliminasi padding dinamis pada `LazyColumn` di `InboxScreen.kt`.
- Penggantian `SwipeToDismissBox` dengan horizontal drag pointer input tanpa relayout.
- Isolasi pembacaan state seleksi baris ke level checkbox atomik.

---

## 3. Jejak Memori (*Memory Footprint*)

Pengukuran menggunakan `dumpsys meminfo com.djlibandro` pada saat pemutaran audio aktif dan penelusuran daftar lagu dengan pemuatan artwork sampul:

| Kategori Alokasi Memori | Baseline | Rilis v1.0.0 | Batas Aman Perangkat |
|---|---|---|---|
| **Java Heap** | 42 MB | 31 MB | < 64 MB |
| **Native Heap** | 58 MB | 46 MB | < 80 MB |
| **Graphics / GDI Surface** | 28 MB | 22 MB | < 35 MB |
| **Total PSS** | 148 MB | 114 MB | < 180 MB |

*Faktor Pengoptimal:*
- Konfigurasi Coil `Bitmap.Config.RGB_565` (mengurangi konsumsi memori per pixel hingga 50% dibanding ARGB_8888).
- Pembatasan cache disk gambar Coil sebesar 25 MB maksimum di `DjLibAndroApplication.kt`.
- Cache memori Coil dibatasi sebesar 15% dari total memori aplikasi yang tersedia.
