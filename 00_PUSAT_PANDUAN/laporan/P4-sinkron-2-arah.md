# Laporan Fase P4: Sinkronisasi 2 Arah PC <-> Poco X8 Pro (Syncthing)

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. `AMD-015` (Y1 ditunda = `belum diuji`) dan `AMD-016` (uji Y0 semalam dilewati = `belum diuji`) dicatat di PRD §19; share uji `dj-y0-test` dihentikan tanpa menghapus file uji (`C:\dj-test\sync` & `/sdcard/Music/DJLIB_Y0_TEST` utuh).
2. Sinkron Tahap 1 (`E:\MAIN\LIBRARY DJ` **Send Only** -> `/sdcard/Music/DJLIB` **Receive Only**, `.stignore` + **Staggered File Versioning** aktif sebelum mulai) selesai **100% dalam 7m17s** (`409/409` file = `6,72 GB`, `0` error, `0` delete, `0` Override/Revert), terverifikasi **SHA-256 `409/409 MATCH`** dan **`0` file pengecualian** (`_TOOLS`, `_MASUK`, `_STEMS`, `VirtualDJ`, `*.serato-stems`).
3. Setelah 100% cocok, kedua perangkat diubah ke **Send & Receive** dan lulus uji 2 arah + Staggered versioning: HP -> PC **14 dtk**, PC -> HP **12 dtk**, timpa v2 mengarsipkan v1 utuh ke `.stversions/_HUB/log/p4_2way_probe_from_pc~20261217-161018.txt`. Sisa ruang Poco: **`378 GB` / `478 GB`**.

---

## 1. Hasil Verifikasi Fase P4 (PC Utama + Poco X8 Pro)

| Pemeriksaan | Hasil Terukur | Status |
|---|---|---|
| Izin & baterai Syncthing-Fork (`com.github.catfriend1.syncthingandroid`) | `MANAGE_EXTERNAL_STORAGE=allow`, `POST_NOTIFICATIONS` + `READ_MEDIA_AUDIO` granted, `deviceidle whitelist` aktif | **LULUS** |
| Pairing LAN PC <-> Poco | `PC-Utama-Malik` (`192.168.0.103`) <-> `Poco-X8-Pro` (`192.168.0.107`), `connected=True` | **LULUS** |
| Tahap 1 (`Send Only` -> `Receive Only`) | `409/409` file (`6,72 GB`), `100.00%`, `needItems=0`, `needDeletes=0`, `errors=0`, `0` Override/Revert | **LULUS** |
| Verifikasi SHA-256 penuh (`verify_p4_stage1.py`) | `pc_files=409`, `phone_files=409`, **`matched=409`**, `missing=0`, `mismatch=0`, `extra=0` | **LULUS** |
| Pengecualian `.stignore` (`_TOOLS`, `_MASUK`, `_STEMS`, `VirtualDJ`, `*.serato-stems`) | `EXCLUDED_ON_PHONE = 0` | **LULUS** |
| Tahap 2 (`Send & Receive` 2 arah, `verify_p4_2way.py`) | HP -> PC `p4_2way_probe_from_phone.txt` **14 dtk**; PC -> HP `p4_2way_probe_from_pc.txt` **12 dtk** | **LULUS** |
| Bukti Staggered File Versioning | Timpa v2 di PC mengarsipkan v1 (`P4-2WAY-FROM-PC-v1`) ke `/sdcard/Music/DJLIB/.stversions/_HUB/log/p4_2way_probe_from_pc~20261217-161018.txt` | **LULUS** |
| Gerbang Y0 (semalam) & Y1 (laptop kedua) | `AMD-016` & `AMD-015`: status **`belum diuji`** (bukan lulus) | **TERCATAT** |

---

## 2. Perapian P4 (Lokasi Tetap, Autostart Tanpa Jendela, Tombol Stop)

| Item | Lokasi / Bukti | Status |
|---|---|---|
| Lokasi tetap Syncthing PC | `C:\Users\BAJAK-LAUT\AppData\Local\djhub\syncthing\bin\syncthing.exe` + `config\` (salinan portabel juga di `E:\MAIN\LIBRARY DJ\_TOOLS\syncthing\syncthing.exe`) | **LULUS** |
| Device ID tetap (tanpa pairing ulang HP) | `MW4X2FH-I4XYQC3-MGQQU67-UYASUWV-HTXZDO7-Q7DQXI5-JLJJROF-CSO5EA5` -> `POCO_RECONNECTED: 192.168.0.107:22000` | **LULUS** |
| Autostart Windows login tanpa jendela | `C:\Users\BAJAK-LAUT\AppData\Roaming\Microsoft\Windows\Start Menu\Programs\Startup\DJHub-Syncthing.lnk` -> `wscript.exe //B start-syncthing-hidden.vbs` (`MainWindowHandle = 0`) | **LULUS** |
| Uji pemicu otomatis + sinkron `_HUB/log` | Dimatikan (`0` proses) -> picu `DJHub-Syncthing.lnk` -> `_HUB/log/p4_autostart_probe.txt` sampai ke Poco dalam **10 dtk** (`sha256=096bffa9ff015902`) | **LULUS** |
| Tombol cabut HDD aman | Desktop: `Stop Syncthing.lnk` (shutdown rapi via API `/rest/system/shutdown` + popup konfirmasi aman Eject `E:`) & `Start Syncthing.lnk` | **LULUS** |
