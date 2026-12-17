# djlibandro & DJ Crate

Solusi kurasi dan penandaan musik komersial untuk DJ, terdiri dari aplikasi Android (**djlibandro**) untuk kurasi mobile dan aplikasi desktop (**DJ Crate**) untuk pembukaan batch tautan unduhan dan integrasi Rekordbox My Tag.

---

## 1. Arsitektur Solusi

Sistem dirancang dengan pemisahan tanggung jawab yang tegas:

```mermaid
flowchart LR
    A["Poco X8 Pro\n(Android 16 / API 36)\n120 Hz · 12 GB RAM"] -- ".djcrate (SAF JSON UTF-8)" --> B["DJ Crate Desktop\n(Windows 10/11)\nPython + Edge WebView2"]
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
  - Pembuka batch tautan unduhan sekuensial dengan jeda aman (`300 ms`) untuk mencegah pemblokiran peramban, lengkap dengan konfirmasi batch `> 25` tautan.
  - Tombol salin metadata tags terformat khusus untuk Rekordbox My Tag clipboard.

---

## 2. Struktur Direktori Repositori

```text
djlibandro/
├── app/                        # Modul kode sumber Android (Kotlin, Jetpack Compose, Room)
│   ├── src/main/java/          # Logika aplikasi, basis data, UI, player, exporter
│   └── src/test/java/          # Rangkaian tes unit JVM (409 tes)
├── desktop/                    # Modul kode sumber aplikasi desktop (Python, WebView2)
│   ├── app/                    # Backend Python (API bridge, parser .djcrate, store, opener)
│   ├── web/                    # Frontend aset web (HTML, CSS Apple Music dark, JavaScript)
│   ├── tests/                  # Rangkaian tes unit Python (63 tes: 62 lulus, 1 skip kondisional)
│   └── dist/DJCrate/           # Biner mandiri PyInstaller (DJCrate.exe)
├── docs/                       # Dokumentasi teknis komprehensif (Bahasa Indonesia)
│   ├── ARSITEKTUR.md           # Arsitektur sistem Android & Desktop
│   ├── PERJALANAN-PROYEK.md    # Kronologi evolusi proyek dari FIX-1 hingga Rilis
│   ├── KEPUTUSAN.md            # Log keputusan arsitektur (G1-G8, DR-001)
│   ├── PANDUAN-PENGGUNA.md     # Panduan kurasi dan ekspor untuk pengguna
│   ├── audit/                  # Audit lapisan L1-L9, peta sistem, metrik, dan seams I1-I12
│   ├── bug/                    # Dosir bug B1, B2, dan registri temuan
│   ├── koordinasi/             # Baseline, gate status, buku cakupan 100%, paket A7
│   ├── performa/               # Catatan performa historis (rujuk docs/audit/METRICS.md untuk Siklus 4)
│   └── uji/                    # Panduan uji otomatis ADB pada perangkat target
├── _uji_adb/                   # Bukti pengujian perangkat & emulator (gitignored)
├── _arsip/                     # Arsip perkakas eksternal
├── ACUAN.md                    # Dokumen acuan teknis Android
├── PRD.md                      # Product Requirements Document
├── RENCANA_FITUR_BARU.md       # Spesifikasi teknis fitur baru & skema .djcrate
├── CHANGELOG.md                # Catatan rilis resmi (v1.6.0-rc Build 24)
└── TOTAL_AUDIT_PROMPT.md       # Master spesifikasi audit Siklus 3-4 (prompt lama di docs/arsip/prompt/)
```

---

## 3. Prasyarat Sistem & Lingkungan

### 3.1 Perangkat Keras Uji Android
- **Model:** Poco X8 Pro (`2511FPC34G` / `klee`, serial ADB `9XOJCIHAQGNBT8VW`). *(Historis: Samsung Galaxy J7 Prime sudah pensiun).*
- **Sistem Operasi:** Android 16 (API Level 36, HyperOS), minSdk tetap 27.
- **Layar & Memori:** `390x848 dp`, `120 Hz`, RAM `12 GB`.
- **Path Repo Lokal:** `C:\08_VIBECODE_PROJECT\djlibandro`.
- **Koneksi:** USB Debugging aktif via Android Debug Bridge (ADB).

### 3.2 Lingkungan Desktop
- **Sistem Operasi:** Windows 10 / Windows 11 (64-bit).
- **Python:** Python 3.10 atau lebih tinggi (teruji pada Python 3.14).
- **Runtime:** Microsoft Edge WebView2 Evergreen Runtime.
- **Toolchain:** Java OpenJDK 17/21, Android SDK Platform 36, Build Tools 36.

---

## 4. Panduan Kompilasi & Pengujian

### 4.1 Modul Android (`djlibandro`)
```powershell
# Menjalankan seluruh tes unit JVM (409 tes)
.\gradlew :app:testDebugUnitTest --no-daemon

# Mengompilasi APK debug
.\gradlew :app:assembleDebug --no-daemon

# Mengompilasi APK release teroptimasi R8 & tertanda tangan
.\gradlew :app:assembleRelease --no-daemon

# Memasang APK kandidat rilis ke perangkat fisik via ADB (tap backup X1 terlebih dahulu)
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s 3300dae0968f937b install -r app\build\outputs\apk\release\djlibandro-v1.6.0-build24-release.apk
```

### 4.2 Modul Desktop (`DJ Crate`)
```powershell
# Menjalankan seluruh tes unit Python (63 tes: 62 lulus, 1 skip kondisional)
python -B -m unittest discover -s desktop/tests -t desktop -v

# Membangun biner mandiri (.exe) dan paket portabel zip
cd desktop
.\build.ps1
.\package_portable.ps1
```

---

## 5. Lisensi & Hak Cipta
Hak Cipta (c) 2026 Malik / djlibandro. Seluruh hak cipta dilindungi undang-undang.
