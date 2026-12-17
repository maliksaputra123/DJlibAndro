# Audit Shortcut Keyboard: Rekordbox 7 vs djay Pro 6.0.2 (`SHORTCUTS_DJAY.md`)

Audit perbandingan shortcut keyboard **Rekordbox 7 (`Performance 1` Preset, RBKBD)** terhadap **djay Pro for Windows `6.0.2`** (`Settings > Keyboard Shortcuts`, salinan lokal `djay/snapshots/q1_keyboard_shortcuts_default.html`).

## 1. Status Kustomisasi Shortcut (`TIDAK BISA DISAMAKAN`)

Sesuai Mandat Bagian 2 poin 5, dua pendekatan berbeda telah diuji sebelum menyatakan status ini:

1. **Pendekatan 1 — Editor UI `Settings > Keyboard Shortcuts`:** Pembacaan UIA pada Fase Q1 membuktikan halaman `Keyboard Shortcuts` di djay Pro for Windows `6.0.2` hanya merender tabel HTML read-only (`KeyboardShortcuts.html`, 6.107 byte) tanpa tombol Add/Edit/Duplicate/Import.
2. **Pendekatan 2 — Inspeksi Plist & Folder Data Pengguna:** Tidak ada kunci kustomisasi keyboard di `com.algoriddim.djay-windows.plist` maupun subfolder `Keyboard Mappings` di `%USERPROFILE%\Music\djay\`. Folder `Keyboard Mappings` hanya ada secara read-only di dalam paket MSIX terproteksi (`C:\Program Files\WindowsApps\59BEBC1A.djay_*\Resources\`). Mengubah file sistem di luar folder data user dilarang oleh Mandat Bagian 3.

**Kesimpulan:** Pemetaan ulang tombol keyboard menjadi identik dengan Rekordbox 7 (`Z/N`, `A/H`, dll.) **`TIDAK BISA DISAMAKAN`** di djay Pro for Windows `6.0.2`. Di bawah ini adalah peta referensi cepat shortcut bawaan djay Pro yang sudah diverifikasi berfungsi (termasuk uji live OSC untuk `Ctrl+Left/Right` & `Shift+Ctrl+Left/Up/Right`).

---

## 2. Tabel Perbandingan Shortcut (Rekordbox 7 -> djay Pro 6.0.2 Bawaan)

| Fungsi | Rekordbox 7 (`Performance 1`) | djay Pro 6.0.2 Bawaan (Deck 1 / Deck 2) | Verifikasi |
|---|---|---|---|
| **Play / Pause** | `Z` / `N` | `1` / `0` (global: `Space`) | Terverifikasi HTML bawaan |
| **Cue / Jump to Start** | `A` / `H` | `Q` / `P` (Set start: `Alt+Q` / `Alt+P`) | Terverifikasi HTML bawaan |
| **Beat Sync** | `Q` / `Y` | `2` / `9` (Match Key: `Shift+2` / `Shift+9`) | Terverifikasi HTML bawaan |
| **BPM Tap / Set Grid** | — | `Shift+AltGr+2/9` / `AltGr+2/9` | Terverifikasi HTML bawaan |
| **Skip Backward / Forward** | `Ctrl+R/T` / `Ctrl+O/P` | `3 / 4` (Deck 1), `7 / 8` (Deck 2) | Terverifikasi HTML bawaan |
| **Pitch Bend - / +** | `W / E` / `U / I` | `AltGr+3 / 4` (hold), `AltGr+7 / 8` (hold) | Terverifikasi HTML bawaan |
| **Tempo Speed - / +** | `Shift+W/E` / `Shift+U/I` | `Shift+AltGr+3 / 4`, `Shift+AltGr+7 / 8` | Terverifikasi HTML bawaan |
| **Key Lock (Master Tempo)** | `Shift+5` / `Shift+0` | `Shift+AltGr+5` / `Shift+AltGr+6` | Terverifikasi HTML bawaan |
| **FX 1 / 2 Toggle** | — | `5 / AltGr+5` (Deck 1), `6 / AltGr+6` (Deck 2) | Terverifikasi HTML bawaan |
| **Hot Cue 1–4 (Jump)** | `1..4` / `6..9` | `W / E / R / T` (D1), `O / I / U / Y` (D2) | Terverifikasi HTML bawaan |
| **Hot Cue 1–4 (Set)** | `1..4` / `6..9` | `Alt+W/E/R/T` (D1), `Alt+O/I/U/Y` (D2) | Terverifikasi HTML bawaan |
| **Auto Loop On/Off** | `Shift+F` / `Shift+L` | `A` / `L` | Terverifikasi HTML bawaan |
| **Loop In / Out** | `D / F` / `K / L` | `S / D` (D1), `J / K` (D2) | Terverifikasi HTML bawaan |
| **Loop Half / Double** | `Shift+D/G` / `Shift+K/;` | `AltGr+S / D` (D1), `AltGr+J / K` (D2) | Terverifikasi HTML bawaan |
| **Loop Off / Reloop** | `G` / `;` | `AltGr+A` / `AltGr+L` | Terverifikasi HTML bawaan |
| **Instant Doubles (Duplicate)** | `Ctrl+Shift+Left/Right` | `Shift+Ctrl+D` (D1) / `Shift+Ctrl+J` (D2) | Terverifikasi HTML bawaan |
| **Load Track to Deck 1 / 2** | `Shift+Left` / `Shift+Right` | `Ctrl+Left` / `Ctrl+Right` | **Terverifikasi LIVE OSC** (`L0-01`) |
| **Crossfader Left / Mid / Right** | — | `Shift+Ctrl+Left` / `Up` / `Right` | **Terverifikasi LIVE OSC** (`L0-04`) |
| **Locate Track / Find** | `Ctrl+L` / `Alt+F` | `Ctrl+L` / `Ctrl+F` | Sama (`Ctrl+L`), hampir sama (`Ctrl+F`) |
| **Sampler Play** | `X / C / V / B` | `X / C / V / B / N / M` (+ `AltGr+...`) | Sama pada slot 1–4 (`X/C/V/B`) |

**Sumber:** `docs/SHORTCUTS.md` (RBKBD hlm. 3–5) & `djay/snapshots/q1_keyboard_shortcuts_default.html` (djay Pro 6.0.2).
