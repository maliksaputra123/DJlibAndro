# Temuan Lokasi Penyimpanan djay Pro (`STORAGE_FINDINGS.md`)

Pemeriksaan dilakukan secara **read-only** pada Fase Q0. Semua path menggunakan variabel lingkungan (tanpa nama pengguna lokal, email, token, atau ID akun).

## 1. Instalasi Aplikasi

| Atribut | Nilai Terverifikasi | Sumber |
|---|---|---|
| Metode instalasi | **Microsoft Store (MSIX / AppX)** | `Get-AppxPackage *djay*` |
| Nama Paket | `59BEBC1A.djay` | `Get-AppxPackage` |
| PackageFamilyName | `59BEBC1A.djay_e3tqh12mt5rj6` | `Get-AppxPackage` |
| Versi Terpasang | `6.0.2438.0` (`ARFirstOpenVersion: 6.0.2`) | `Get-AppxPackage` & plist |
| Lokasi Instalasi (read-only) | `C:\Program Files\WindowsApps\59BEBC1A.djay_6.0.2438.0_x64__e3tqh12mt5rj6` | `Get-AppxPackage` |
| Proses & Kelas Jendela | `djayApp` (`MainWindow_QMLTYPE_753`, Qt/QML, UIA aktif) | `Get-Process` & `pywinauto` |

## 2. Lokasi Data & Pengaturan (Read-Only)

| Jenis Data | Lokasi | Format / Catatan |
|---|---|---|
| Preferensi Aplikasi | `%LOCALAPPDATA%\Packages\59BEBC1A.djay_e3tqh12mt5rj6\LocalCache\Local\Algoriddim\djay\Preferences\com.algoriddim.djay-windows.plist` | XML Property List (`<?xml version="1.0"...>`), 133 kunci pada Q0. Menyimpan pengaturan Decks/Mixer/OSC/FX/Neural Mix/UI. **Jangan diedit langsung sebelum pembuktian aman; ubah lewat UI + verifikasi baca-balik.** |
| AppX Settings Container | `%LOCALAPPDATA%\Packages\59BEBC1A.djay_e3tqh12mt5rj6\Settings\settings.dat` | Registry hive MSIX (8 KB), jangan diedit langsung. |
| Kunci Internal / Cache / Metadata | `%LOCALAPPDATA%\Packages\59BEBC1A.djay_e3tqh12mt5rj6\LocalCache\Local\Algoriddim\djay\{.keys, cache, Metadata, Beatport}` | **Dilarang disentuh** (berisi kunci/sesi internal). |
| Media Library & Backups djay | `%USERPROFILE%\Music\djay\{djay Media Library, Backups}` | Database library djay Pro. |
| MIDI Mappings Kustom | `%USERPROFILE%\Music\djay\MIDI Mappings\` | Belum ada pada Q0 (dibuat saat user/editor menduplikasi atau menyimpan mapping kustom; manual resmi: `https://help.algoriddim.com/user-manual/djay-pro-windows/midi/sharing`). |
| MIDI Mappings Bawaan (Read-Only) | `<InstallLocation>\Resources\MIDI Mappings\Pioneer DDJ-FLX4.djayMidiMapping` | File mapping pabrik bawaan FLX4 (hanya dibaca untuk analisis statis Q3b, tidak pernah ditimpa). |
| Backup Proyek (Mandat Bagian 3) | `%USERPROFILE%\Documents\djay-backups\2026-12-12_182856\` | Berisi penanda `MIDI_MAPPINGS_EMPTY.txt` dan salinan read-only `com.algoriddim.djay-windows.plist` sebelum perubahan apa pun. |

## 3. Deteksi Hardware & Library Eksternal

- **Pioneer DDJ-FLX4 fisik:** **TERDETEKSI TERCOLOK** (`USB\VID_2B73&PID_0045`, `MidiEndpoint: DDJ-FLX4`, `Status=OK`). Sesuai mandat Q0 & Q3d/Q3e, emulator virtual (`loopMIDI`) dengan nama `DDJ-FLX4` **tidak dijalankan** agar tidak bentrok dengan hardware fisik.
- **Rekordbox AppData:** `%APPDATA%\Pioneer\rekordbox` terdeteksi ada (`True`); akan diperiksa secara read-only pada Fase Q8 setelah backup penuh.
