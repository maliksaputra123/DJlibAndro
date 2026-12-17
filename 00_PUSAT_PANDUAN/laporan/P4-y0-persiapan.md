# Laporan Persiapan Fase P4 & Gerbang Y0 (PC + Poco X8 Pro)

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. `AMD-015` dicatat di PRD §19: gerbang **Y1** (laptop kedua) **DITUNDA** atas keputusan Malik (status **`belum diuji`**, bukan lulus); P4 berjalan khusus untuk PC utama + Poco X8 Pro.
2. Folder tes P3 `/sdcard/Music/DJLIB` diganti nama menjadi arsip `/sdcard/Music/DJLIB_P3_ARSIP_20261217` (tidak dihapus) agar event tes tidak masuk library asli; folder uji Y0 `/sdcard/Music/DJLIB_Y0_TEST` disiapkan.
3. Syncthing PC resmi `v2.2.0` aktif (`dj-y0-test` -> `C:\dj-test\sync`, **103 file = 1,05 GB**, Staggered versioning + 5 pola `.stignore` terverifikasi); APK resmi Syncthing-Fork `v2.2.0.2` dan `.stignore` disalin ke Poco X8 Pro. `E:\MAIN\LIBRARY DJ` belum disinkron (STOP sampai Y0 lulus & persetujuan Malik).

---

## 1. Perangkat Lunak Resmi yang Dipasang / Disiapkan

| Komponen | Sumber Resmi | Versi | Lokasi |
|---|---|---|---|
| Syncthing (PC Windows amd64) | `github.com/syncthing/syncthing` | `v2.2.0` | `C:\dj-test\syncthing-pc\syncthing-windows-amd64-v2.2.0\syncthing.exe` (aktif di `http://127.0.0.1:8384`, LAN `192.168.0.103`) |
| Syncthing-Fork (Android) | `github.com/Catfriend1/syncthing-android` (`researchxxl/syncthing-android`) | `v2.2.0.2` | `/sdcard/Download/com.github.catfriend1.syncthingfork_release_v2.2.0.2.apk` (63.429.342 B, SHA-256 `259881bc8fde7f37...`) |

- **PC Device ID:** `MW4X2FH-I4XYQC3-MGQQU67-UYASUWV-HTXZDO7-Q7DQXI5-JLJJROF-CSO5EA5`

---

## 2. Dataset Uji Y0 (`C:\dj-test\sync` <-> `/sdcard/Music/DJLIB_Y0_TEST`)

- **File in-scope:** `103` file (`102` salinan audio dari `C:\backup\audio` + `1` file `FILE LAGU/versioning_probe.txt`) = **`1.131.867.607` byte (`1,05 GB`)**.
- **Manifest SHA-256 baseline:** `C:\dj-test\y0_sha256_manifest.json` (`103/103` file ter-hash).
- **Pengecualian `.stignore` (terpasang di PC & Poco):** `/_TOOLS`, `/_MASUK`, `/_STEMS`, `/VirtualDJ`, `*.serato-stems`.
  - 5 file umpan pengecualian (`_TOOLS/excluded_tool.txt`, `_MASUK/excluded_masuk.mp3`, `_STEMS/excluded_stem.vdjstems`, `VirtualDJ/excluded_database.xml`, `FILE LAGU/excluded_track.serato-stems`) terbukti **diabaikan** Syncthing PC (`localFiles = 103`, `ignorePatterns = 5`).
- **Versioning:** `staggered` (`cleanInterval=3600`, `maxAge=31536000`).
- **Skrip verifikasi pasca-Y0:** `C:\dj-test\verify_y0.py` (cek 0 file terlarang di HP + cocokkan SHA-256 103/103 file).

---

## 3. Rencana Sinkron Nyata `E:\MAIN\LIBRARY DJ` (Ditahan Sampai Y0 Lulus & Persetujuan Malik)

- **Verifikasi Backup SHA-256 terbaru (`E:\MAIN\LIBRARY DJ` vs `C:\backup\audio`):** **`425/425 MATCH`** (`missing_in_backup=0`, `mismatch=0`).
- **Cakupan `E:\MAIN\LIBRARY DJ` (setelah pengecualian PRD/spec):** `409` file = **`6,72 GB`** (`7.220.488.189` byte).
- **Sisa ruang Poco X8 Pro (terukur live):** **`384 GB`** dari `478 GB` (kebutuhan `6,72 GB + 20% = 8,06 GB`, sangat aman).
- **Status Y1:** **`belum diuji`** (`AMD-015`, ditunda karena belum ada laptop kedua).
