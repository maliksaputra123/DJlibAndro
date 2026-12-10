# Perangkat Uji DJlibAndro

Dokumen acuan perangkat uji resmi proyek DJlibAndro per 2026-12-10.

## Perbandingan Spek Terverifikasi (ADB)

| Parameter | Poco X8 Pro (Perangkat Utama) | Samsung J7 Prime (Spek Minimum) |
|---|---|---|
| Serial ADB | `9XOJCIHAQGNBT8VW` | `3300dae0968f937b` |
| Model / Device | `2511FPC34G` (`POCO X8 Pro` / `klee`) | `SM-G610F` (`on7xelte`) |
| OS / API | Android 16 (API 36), HyperOS `OS3.0` (`V816`) | Android 8.1.0 (API 27) |
| SoC | MediaTek `MT6899` (Dimensity 8500-Ultra) | Exynos 7870 |
| Resolusi Fisik | `1268 x 2756` px (~460.15 ppi) | `1080 x 1920` px (~401 ppi) |
| Density / Scale | `520 dpi` (`3.25x`) | `480 dpi` (`3.0x`) |
| Ukuran Logis (dp) | `390.2 x 848.0 dp` | `360.0 x 640.0 dp` |
| Refresh Rate | `120 Hz` aktif (30/60/90/120 Hz) | `60 Hz` |
| RAM | `11,597,816 kB` (~12 GB) | `3 GB` |
| Cutout / Status Bar | Punch-hole tengah `Rect(594,0-674,156)` (`48.0 dp`) | Tanpa cutout (`24 dp`) |
| Navigasi | 3-button (`47.1 dp`) & gesture nav | Tombol kapasitif fisik (`0 dp`) |

## Emulator Pendamping (AVD)

- `PocoX8Pro_API36`: `system-images;android-36;google_apis_playstore;x86_64`, `1268x2756`, `520 dpi`, RAM `4096 MB`.
- `J7Prime_API27`: `system-images;android-27;google_apis;x86`.

## Ringkasan Performa 120Hz (Poco X8 Pro)

- Scroll cepat daftar Inbox 1.163 lagu (1.544 frame): `1` janky (`0.06%`), `0` missed vsync, p50 `7ms`, p90 `10ms`, p95 `11ms`, p99 `12ms`, GPU p99 `3ms`.
- Transisi Mini ke Full Player (646 frame): `0` janky (`0.00%`), `0` missed vsync, p50 `7ms`, p90 `9ms`, p95 `10ms`, p99 `11ms`, GPU p99 `4ms`.
- Cold start rilis (`am start -W`): `257 ms`; warm resume: `67 ms`.
- Monkey stress (3 seed x 5.000 event = 15.000 event di `com.djlibandro.debug`): `0` crash, `0` ANR (pasca perbaikan `popBackStackSafely()` `c026170`).
- Font scale `0.85`, `1.3`, `2.0`: Shuffle dan kontrol Full Player tetap di dalam bounds layar (`docs/uji/poco-x8-pro/stress/`).

## Bukti Tangkapan Layar (`docs/uji/poco-x8-pro/after_fix/`)

- `debug_01_inbox_3btn.png`: Inbox pada mode 3-tombol (area nav bar tertutup penuh `BgBlack`, HyperIsland bersih di cutout 48dp).
- `debug_02_queue_3btn.png`: Queue pada mode 3-tombol.
- `debug_04_sources_3btn.png`: Sources pada mode 3-tombol dengan `navigationBarsPadding()`.
- `debug_05_inbox_gesture.png`: Mode gesture nav.
- `debug_06_notif_prompt_or_inbox.png`: Dialog izin runtime `POST_NOTIFICATIONS` di Android 16 / HyperOS 3.
- `debug_07_settings_hyperos.png`: Baris panduan *Background Playback (HyperOS)* di Settings.

## Catatan Uji Manual Malik

- Uji soak pemutaran latar belakang 30 menit layar mati di Poco X8 Pro setelah mengatur **Battery -> No restrictions** dan **Autostart** lewat Settings -> Background Playback (HyperOS).
- Jalankan `connectedDebugAndroidTest` dan tangkapan layar berdampingan di J7 Prime fisik saat J7 dicolok kembali.
