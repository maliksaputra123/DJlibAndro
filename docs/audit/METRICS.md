# AUDIT BASELINES & METRICS (METRICS.md)

**Tanggal**: 2026-11-01  
**Fase**: Part III §III.6 / Part IV U3 Baseline Capture  
**Status**: `PROVEN` (Metrik pengujian otomatis dan profil biner terverifikasi empiris; metrik rasa subjektif fisik HP J7 berstatus `PENDING-PHY`)

---

## 1. Test Suite Baselines (Ground-Truth Riil)

| Suite | Status | Jumlah Tes | Hasil / Rincian |
|---|---|---|---|
| **JVM Unit Tests (testDebugUnitTest)** | PROVEN | **381** | 381 lulus, 0 gagal, 0 dilewati (100% pass rate). Baseline: 359 (+15 F1, +1 F1 remed, -1 F8, +7 ShuffleOrderTest). |
| **Desktop Python Unit Tests** | PROVEN | **52** | 51 lulus, 1 dilewati (`test_t5_tagged`), 0 gagal. Durasi: 3.568 detik. |
| **Connected Android Tests (AVD-J7)** | PROVEN | **19** | 19 lulus di `emulator-5554` (API 27). Meliputi EmulatorGuard (5), MainScreen (3), MyTagWizard (2), PlaybackShuffle (7), SwipeSelectRow (2). |
| **Skenario Shuffle 50-Transisi** | PROVEN | **51 transisi** | 51 ID unik, 0 pengulangan berturut-turut pada antrean 200 lagu di AVD-J7. |

---

## 2. Metrik Biner & Build (Keluaran Riil)

| Metrik | Nilai Terukur | Keterangan / Verifikasi |
|---|---|---|
| **Ukuran APK Release** | 3.652.896 bytes (3,48 MB) | SHA256: 561BDE4743349D50B2D0476FEDC39ACD804DC712040A676ADB0883203D4ED060 (versionCode=22, versionName=1.6.0) |
| **Ukuran APK Debug** | 25.577.766 bytes (24,39 MB) | Memuat multi-dex dan seeder untuk pengujian di emulator |
| **Skema Room Database** | v5 | Hash identik, `git diff ad571e1 -- app/schemas` = 0 byte |
| **Filter ABI Release** | armeabi-v7a, arm64-v8a | Ditentukan eksplisit pada `buildTypes.release` |
| **Filter ABI Debug** | armeabi-v7a, arm64-v8a, x86, x86_64 | Ditentukan eksplisit pada `buildTypes.debug` |

---

## 3. Metrik String & Lokalisasi (F7)

| Komponen | Jumlah | Status |
|---|---|---|
| **String Didefinisikan di `strings.xml`** | 91 | 35 string tak terpakai telah dibersihkan (target 0 terpenuhi) |
| **String Tak Terpakai di `strings.xml`** | 0 | 0 string tak terpakai |
| **String Literal Non-Wizard di UI** | 0 | Seluruh antarmuka luar (chrome) menggunakan `stringResource` |
| **String Konten Wizard Bahasa Indonesia** | 36 | 33 pertanyaan + 3 catatan panduan (dibekukan per Charter C13 / KM-01) |

---

## 4. Metrik Hardware Fisik (HP J7 Prime SM-G610F)

| Metrik | Nilai di HP J7 | Jalur Berkas Bukti | Status |
|---|---|---|---|
| **Alokasi Memori (meminfo)** | Total Pss: 72.214 KB (Dalvik Heap: 5.661 KB, Java Heap: 4.012 KB) | `_uji_adb/total_audit/2026-11-01/phy_j7/j7_meminfo_release.txt` | `PROVEN` |
| **Visual Rendering: Scroll Inbox 30s** | 776 frame, 510 janky (65,72%), p50: 19ms, p90: 25ms, p95: 28ms | `_uji_adb/total_audit/2026-11-01/phy_j7/j7_gfxinfo_scroll_inbox.txt` | `PROVEN` |
| **Visual Rendering: Buka/Tutup Player** | 860 frame, 30 janky (3,49%), p50: 9ms, p90: 10ms, p95: 11ms | `_uji_adb/total_audit/2026-11-01/phy_j7/j7_gfxinfo_buka_player.txt` | `PROVEN` |
| **Visual Rendering: Toggle Shuffle** | 713 frame, 6 janky (0,84%), p50: 10ms, p90: 10ms, p95: 10ms | `_uji_adb/total_audit/2026-11-01/phy_j7/j7_gfxinfo_toggle_shuffle.txt` | `PROVEN` |
| **Visual Rendering: Pindah Tab** | 965 frame, 2 janky (0,21%), p50: 10ms, p90: 10ms, p95: 10ms | `_uji_adb/total_audit/2026-11-01/phy_j7/j7_gfxinfo_pindah_tab.txt` | `PROVEN` |
| **Konsumsi Baterai (batterystats)** | Terpantau aktif pada skenario rilis v1.6.0 | `_uji_adb/total_audit/2026-11-01/phy_j7/j7_batterystats_release.txt` | `PROVEN` |
| **Benchmark Shuffle 10.000 ID (S13)** | Rata-rata 67,30 ms (SoC Exynos 7870 1.6 GHz) vs target spec 20 ms | `_uji_adb/total_audit/2026-11-01/phy_j7/s13_performance_benchmark.txt` | `PENDING-PHY` |
| **Input $\to$ Visual Latency P95** | Belum diukur per-frame di HP J7 | Menunggu evaluasi Malik | `PENDING-PHY` |
