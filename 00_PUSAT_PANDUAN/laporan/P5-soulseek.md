# Laporan Fase P5 - Integrasi Soulseek (`slskd`, Gerbang S0, Hub Watcher, `djlibandro` v1.8.0)

Tanggal: 2026-12-17  
Status: **LULUS** (Fase P6 belum mulai)

## 1. Keamanan & Konfigurasi `slskd` (Tanpa Rahasia)
- **SoulseekQt:** dicek `0` proses berjalan sebelum `slskd` dinyalakan.
- **Instalasi resmi:** `slskd 0.26.2` (`slskd-0.26.2-win-x64.zip` dari GitHub Releases resmi `slskd/slskd`) di `C:\Users\BAJAK-LAUT\AppData\Local\djhub\slskd\bin\slskd.exe`.
- **Konfigurasi lokal (tidak tersinkron, tidak masuk git):** `C:\Users\BAJAK-LAUT\AppData\Local\djhub\slskd\config\slskd.yml`.
  - **Folder berbagi (OPSI 2 - keputusan Malik):** hanya folder kosong `C:\dj-share` (`0` file). `E:\MAIN\LIBRARY DJ` **tidak** dibagikan.
  - **Folder unduhan:** `downloads: E:\MAIN\LIBRARY DJ\_MASUK\soulseek`, `incomplete: C:\Users\BAJAK-LAUT\AppData\Local\djhub\slskd\incomplete`.
  - **Jaringan & UPnP:** `upnp: false`, port API lokal `5030`, batas CIDR privat `127.0.0.1/32,192.168.0.0/24,10.0.0.0/8,100.64.0.0/10` (IP PC `192.168.0.103`), `role: administrator`.
  - **Rotasi rahasia:** password web `slskd` dan API key `djlibandro` dibuat acak langsung ke `slskd.yml` tanpa dicetak ke chat, log, git, atau dokumen. Kredensial Soulseek Malik tidak dibaca ulang maupun dicetak.
- **Pengecualian Syncthing (`.stignore`):** PC (`E:\MAIN\LIBRARY DJ\.stignore`) & Poco (`/sdcard/Music/DJLIB/.stignore`) memuat `/_TOOLS`, `/_MASUK`, `/_STEMS`, `/VirtualDJ`, `*.serato-stems`, `/incomplete`. Terverifikasi di Poco: `/sdcard/Music/DJLIB/_MASUK` dan `/sdcard/Music/DJLIB/incomplete` tidak ada (`No such file or directory`).
- **Autostart Windows tanpa jendela:**
  - `Startup\DJHub-Slskd.lnk` -> `%LOCALAPPDATA%\djhub\slskd\start-slskd-hidden.vbs` (`MainWindowHandle = 0`, login Soulseek `state=Connected, LoggedIn`).
  - `Startup\DJHub-Watcher.lnk` -> `%LOCALAPPDATA%\djhub\start-hub-watcher-hidden.vbs` (`libcore_py.cli --root "E:\MAIN\LIBRARY DJ" watch --apply --interval 10 --cycles 0`, memproses `download.requested` dan `_MASUK`).

## 2. Gerbang S0 & Uji Ujung-ke-Ujung (SHA-256)
- **Gerbang S0:** pencarian `"Fisher Losing It mp3"` (`661` hasil free-slot) -> unduh `FISHER (OZ) - Losing It (Extended) (1).mp3` (`10.170.960` byte) ke `_MASUK\soulseek\` -> Hub Watcher memindahkannya otomatis ke `FILE LAGU\_BARU\FISHER (OZ) - Losing It (Extended).mp3` -> Syncthing menyinkronkannya ke Poco.
  - SHA-256 PC == HP: `48f615fb4eff8113647e9d06f8439e49062e237c0abd63a7efdf4c11939c5727` (**MATCH**).
- **Uji Ujung-ke-Ujung `download.requested` (Poco -> PC -> `slskd` -> `_BARU` -> Poco):**
  - Event `download.requested` ditulis di Poco (`/sdcard/Music/DJLIB/_HUB/events/poco_x8_pro.jsonl`, `Daft Punk One More Time mp3`) -> tersinkron ke PC -> Hub Watcher mengantrekan ke `slskd` -> selesai 100% -> Hub Watcher menamai S4 & memindahkan ke `E:\MAIN\LIBRARY DJ\FILE LAGU\_BARU\Daft Punk - One More Time Aerodynamic.mp3` (`9.274.637` byte) -> Syncthing menyinkronkannya ke Poco.
  - SHA-256 PC == HP: `df6fa5e89014f00adb8e14443f839ab690b8280297b645d619ef03e03d486a76` (**MATCH**).

## 3. Implementasi Kode & Verifikasi
- **`hub\` (`libcore_py`):**
  - Tambah `hub/libcore_py/soulseek_worker.py` (`load_local_slskd_api_key`, `find_pending_download_requests`, `process_download_requests`) dan integrasi ke `hub/libcore_py/cli.py` (`process-requests` + loop `watch`).
  - Unit test `hub/tests/test_soulseek_worker.py`: `python -m unittest discover -s tests -v` **13/13 OK**.
- **`app\` (`djlibandro` v1.8.0 build 31):**
  - `SoulseekTokenStore.kt` (AndroidKeyStore AES-GCM + validasi IP privat LAN/Tailscale), `SlskdClient.kt`, `SoulseekViewModel.kt` (menulis `download.requested` ke `_HUB/events/poco_x8_pro.jsonl`), `SoulseekScreen.kt`, wiring navigasi dari `LocalLibraryScreen` (`SoulseekNavKey`).
  - Gradle `:libcore:test` **7/7 PASS**, `:app:testDebugUnitTest` **431/431 PASS** (termasuk `SlskdClientTest`), `:app:assembleDebug` **BUILD SUCCESSFUL**.
  - Debug APK `djlibandro-v1.8.0-build31-debug.apk` terpasang di Poco (`com.djlibandro.debug` b31, meluncur bersih); `com.djlibandro` release (`v1.7.0` b30, 1.770 lagu) tetap utuh.

## 4. Sisa Kerja Opsional untuk Malik
1. **Firewall LAN Port 5030 (khusus pencarian langsung dari HP saat satu Wi-Fi):** jalankan sekali di PowerShell Administrator:
   `New-NetFirewallRule -DisplayName "DJHub slskd LAN API (5030)" -Direction Inbound -Protocol TCP -LocalPort 5030 -RemoteAddress 192.168.0.0/24 -Action Allow -Profile Private,Domain`
   *(Catatan: antrean `download.requested` via Syncthing berjalan tanpa membuka port 5030.)*
2. **Ganti password Soulseek (opsional sesuai rencana Malik):** edit langsung di `C:\Users\BAJAK-LAUT\AppData\Local\djhub\slskd\config\slskd.yml`, lalu jalankan ulang `slskd`.
