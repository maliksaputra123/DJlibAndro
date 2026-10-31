# djlibandro & DJ Crate

Solusi kurasi dan penandaan musik komersial untuk DJ, terdiri dari aplikasi Android (**djlibandro**) untuk kurasi mobile dan aplikasi desktop (**DJ Crate**) untuk pembukaan batch tautan unduhan dan integrasi Rekordbox My Tag.

---

## 1. Arsitektur Solusi

Sistem dirancang dengan pemisahan tanggung jawab yang tegas:

```mermaid
flowchart LR
    A["Samsung Galaxy J7 Prime\n(Android 8.1 / API 27)\nExynos 7870 · 3 GB RAM"] -- ".djcrate (SAF JSON UTF-8)" --> B["DJ Crate Desktop\n(Windows 10/11)\nPython + Edge WebView2"]
    B -- "Clipboard Text / File" --> C["Pioneer DJ Rekordbox\n(My Tag Windows)"]
```

- **djlibandro (Android):**
  - Antarmuka Jetpack Compose murni bertema Apple Music Dark (`#000000`, `#1D1D1F`, `#FA243C`).
  - Basis data Room v5 dengan SQLite teroptimasi untuk perangkat entry-level.
  - Media3 / ExoPlayer untuk pratinjau audio instan.
  - Wizard My Tag deterministik (Genre, Energy, Vocal, Status) dengan snapshot state saveable.
  - Ekspor koleksi ke format standar `.djcrate` via Storage Access Framework (SAF).

- **DJ Crate (Desktop):**
  - Aplikasi mandiri Windows berbasis Python dan Microsoft Edge WebView2 runtime.
  - Pengimpor format `.djcrate` dengan proteksi penuh terhadap path traversal dan injeksi nama file.
  - Pembuka batch tautan unduhan sekuensial dengan jeda acak (1,5–3,0 detik) untuk mencegah blokir rate limit.
  - Tombol salin metadata tags terformat khusus untuk Rekordbox My Tag clipboard.

---

## 2. Struktur Direktori Repositori

```text
djlibandro/
├── app/                        # Modul kode sumber Android (Kotlin, Jetpack Compose, Room)
│   ├── src/main/java/          # Logika aplikasi, basis data, UI, player, exporter
│   └── src/test/java/          # Rangkaian tes unit JVM (352 tes)
├── desktop/                    # Modul kode sumber aplikasi desktop (Python, WebView2)
│   ├── app/                    # Backend Python (API bridge, parser .djcrate, store, opener)
│   ├── web/                    # Frontend aset web (HTML, CSS Apple Music dark, JavaScript)
│   ├── tests/                  # Rangkaian tes unit Python (52 tes)
│   └── dist/DJCrate/           # Biner mandiri PyInstaller (DJCrate.exe)
├── docs/                       # Dokumentasi teknis komprehensif (Bahasa Indonesia)
│   ├── arsitektur.md           # Arsitektur sistem Android & Desktop
│   ├── perjalanan-proyek.md    # Kronologi evolusi proyek dari FIX-1 hingga Rilis
│   ├── keputusan.md            # Log keputusan arsitektur (G1-G8)
│   ├── panduan-pengguna.md     # Panduan kurasi dan ekspor untuk pengguna
│   ├── bug/                    # Dosir bug B1, B2, dan registri temuan
│   ├── koordinasi/             # Baseline, papan multi-agent, buku cakupan 100%
│   ├── performa/               # Laporan benchmark memori, jank, dan startup
│   └── uji/                    # Panduan uji otomatis ADB pada perangkat fisik
├── _uji_adb/                   # Bukti pengujian perangkat fisik & arsip cadangan ADB
├── _arsip/                     # Arsip perkakas eksternal
├── ACUAN.md                    # Dokumen acuan teknis Android
├── PRD.md                      # Product Requirements Document
├── RENCANA_FITUR_BARU.md       # Spesifikasi teknis fitur baru & skema .djcrate
├── CHANGELOG.md                # Catatan rilis resmi (v1.6.0 Build 22)
└── PENYEMPURNAAN_PROMPT_V2.md  # Master spesifikasi eksekusi Cycle 2 aktif
```

---

## 3. Prasyarat Sistem & Lingkungan

### 3.1 Perangkat Keras Uji Android
- **Model:** Samsung Galaxy J7 Prime (`SM-G610F`).
- **Sistem Operasi:** Android 8.1.0 (API Level 27).
- **SoC:** Samsung Exynos 7870 Octa-Core (Cortex-A53 @ 1.6 GHz, 32-bit armeabi-v7a).
- **RAM:** 3 GB LPDDR3.
- **Koneksi:** USB Debugging aktif via Android Debug Bridge (ADB).

### 3.2 Lingkungan Desktop
- **Sistem Operasi:** Windows 10 / Windows 11 (64-bit).
- **Python:** Python 3.10 atau lebih tinggi (teruji pada Python 3.14).
- **Runtime:** Microsoft Edge WebView2 Evergreen Runtime.
- **Toolchain:** Java OpenJDK 17/21, Android SDK Platform 35, Build Tools 35.0.0.

---

## 4. Panduan Kompilasi & Pengujian

### 4.1 Modul Android (`djlibandro`)
```powershell
# Menjalankan seluruh tes unit JVM (352 tes)
.\gradlew testDebugUnitTest --offline

# Mengompilasi APK debug
.\gradlew assembleDebug --offline

# Mengompilasi APK release teroptimasi R8 & tertanda tangan
.\gradlew assembleRelease --offline

# Memasang APK ke perangkat fisik via ADB
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s 3300dae0968f937b install -r app\build\outputs\apk\release\app-release.apk
```

### 4.2 Modul Desktop (`DJ Crate`)
```powershell
# Berpindah ke direktori desktop
cd desktop

# Menjalankan seluruh tes unit Python (52 tes)
python -B -m unittest discover tests -v

# Membangun biner mandiri (.exe) via PyInstaller
.\build.ps1
```

---

## 5. Lisensi & Hak Cipta
Hak Cipta (c) 2026 Malik / djlibandro. Seluruh hak cipta dilindungi undang-undang.
