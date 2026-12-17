# 01 - Peta Hubungan Antar Aplikasi (Sudah Ada vs Rencana)

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Saat ini alur utama Malik yang berjalan nyata adalah `SoundCloud -> djlibandro (HP) -> file .djcrate -> DJ Crate (PC) -> browser download`, plus profil VirtualDJ/djay Pro untuk DDJ-FLX4.
2. Beberapa alat lama (`SCDL Exporter`, `DJLib`, `PadDeck`) belum ditemukan di PC ini karena drive `D:` tidak terpasang.
3. Rencana proyek berikutnya ("DJ Environment") akan menyatukan unduhan SoundCloud dan Soulseek (`slskd`) ke satu folder "Masuk", dirapikan otomatis, disinkronkan PC-HP lewat Syncthing, lalu dipakai di VirtualDJ.

---

## Diagram Peta Hubungan

```mermaid
flowchart LR
    subgraph SUDAH_ADA["SUDAH ADA (Aktif di PC/HP)"]
        SC["SoundCloud api-v2"] -->|"Scan & preview"| DJA["djlibandro (Poco X8 Pro)"]
        DJA -->|"Ekspor file .djcrate v1 (manual)"| DJC["DJ Crate (Windows Desktop)"]
        DJC -->|"Open all links (browser) & Copy tags"| BRW["Browser & Rekordbox/VDJ"]
        RBVDJ["rekorbox to virtual dj (Profil VDJ & djay)"] -->|"Mapping, Skin, Settings"| VDJ["VirtualDJ 2026 + DDJ-FLX4"]
        RBVDJ -->|"Mapping & Settings"| DJAY["djay Pro + DDJ-FLX4"]
    end

    subgraph TIDAK_DI_PC["SUDAH ADA (Tapi Drive D: Tidak Terpasang)"]
        SCDL["SCDL Exporter (Python)"] -.->|"Format .djcrate (klaim lama)"| DJC
        PAD["PadDeck (Tauri)"] -.->|"Kontrol MIDI"| LP["Launchpad Mini MK1"]
        DJLIB["DJLib (Web React+SQLite)"]
    end

    subgraph RENCANA["RENCANA (Proyek DJ Environment Tahap 0-8)"]
        SC2["SoundCloud"] -->|"Unduh"| MASUK["Folder 'Masuk' di PC"]
        SLSK["Soulseek via slskd"] -->|"Unduh"| MASUK
        MASUK -->|"Perapi otomatis (nama, tag, format)"| LIB["Library Pusat PC (E:\\LIBRARY DJ atau lokasi baru)"]
        LIB <-->|"Sinkron 2 arah (Syncthing)"| HP["HP Poco X8 Pro"]
        LIB -->|"Baca koleksi rapi"| VDJ2["VirtualDJ 2026"]
    end
```

---

## Tabel Status Hubungan

| Sumber | Tujuan | Cara Terhubung | Status | Bukti / Catatan |
|---|---|---|---|---|
| SoundCloud (`api-v2`) | `djlibandro` (HP) | Direct HTTP via OkHttp & Media3 | **SUDAH ADA** | `djlibandro/ACUAN.md:15,18,25` |
| `djlibandro` (HP) | `DJ Crate` (PC) | Ekspor berkas `.djcrate` v1, pindah manual (USB/Drive), impor ke `DJ Crate` | **SUDAH ADA** | `djlibandro/desktop/ACUAN.md:15-18` |
| `DJ Crate` (PC) | Browser & Rekordbox/VDJ | Buka semua link di browser + Copy tags ke clipboard | **SUDAH ADA** | `djlibandro/desktop/ACUAN.md:22-23` |
| `rekorbox to virtual dj` | VirtualDJ 2026 + DDJ-FLX4 | Skrip PowerShell `Import-VDJProfile.ps1` memasang XML mapper, pad, skin, settings | **SUDAH ADA** | `rekorbox to virtual dj/README.md:19-34` |
| `rekorbox to virtual dj` (`djay/`) | djay Pro + DDJ-FLX4 | `apply_settings.py` + `FLX4 RB7-Style.djayMidiMapping` | **SUDAH ADA** | `rekorbox to virtual dj/docs/djay/TEST_REPORT_DJAY.md:3` |
| `SCDL Exporter` | `DJ Crate` | Format `.djcrate` | **BELUM TERVERIFIKASI** | Folder `SCDL Exporter` tidak ditemukan di PC (drive `D:` tidak terpasang). |
| `PadDeck` | Novation Launchpad Mini MK1 | Aplikasi Tauri/React | **TIDAK DI PC INI** | Shortcut ke `D:\`; installer ada di `E:\paddeck_0.1.0_x64-setup.exe`. |
| SoundCloud + Soulseek (`slskd`) | Folder "Masuk" di PC | Unduhan terpusat | **RENCANA** | Bagian dari proyek DJ Environment (lihat [06-RENCANA-DJ-ENVIRONMENT.md](06-RENCANA-DJ-ENVIRONMENT.md)). |
| Folder "Masuk" | Library Pusat PC | Perapi otomatis (rapikan nama file, tag, duplikat) | **RENCANA** | Belum dibangun. |
| Library Pusat PC | HP Poco X8 Pro | Sinkron otomatis lewat Syncthing | **RENCANA** | Belum dipasang/dikonfigurasi. |
| Library Pusat PC | VirtualDJ 2026 | VirtualDJ membaca folder library pusat yang sudah rapi | **RENCANA** | Riset migrasi library sudah ada di `rekorbox to virtual dj/docs/LIBRARY_MIGRATION.md`. |
