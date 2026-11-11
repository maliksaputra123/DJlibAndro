# Register Risiko Sistem & Penutupan Temuan Keamanan (RISIKO.md)

Terakhir diperbarui: 2026-11-11 (Siklus 4)

---

## 1. Penutupan Lead Keamanan Historis dengan Bukti (W7 - `21e3781`)

| Lead Risiko | Akar Masalah Pra-W7 | Penutupan & Bukti Terverifikasi | Status |
|---|---|---|---|
| **XSS di Desktop `DJ Crate`** | WebView2 mengeksekusi JS dengan akses jembatan Python `window.pywebview.api`; konten crate impor (judul, artis, URL) tidak dibatasi CSP `<meta>` atau uji live XSS | Komit **`21e3781` (`AU-SEC-1`)** menambahkan CSP ketat di `desktop/web/index.html`, guard URL `artworkUrl ^https?://` dan lookup `dataset` aman di `desktop/web/app.js`, stripping karakter kontrol/bidi & kedalaman JSON maks `64` di `crate_file.py`. **Bukti:** `desktop/tests/test_security_w7.py::TestSecurityW7::test_live_webview2_hostile_fixture_renders_inert_text_and_zero_api_calls` menjalankan WebView2 nyata atas `hostile.djcrate` (`<img onerror>`, `"><script>`, `javascript:`) menghasilkan **0** mutasi `Api` dan seluruh payload dirender sebagai teks murni. | **CLOSED (PROVEN)** |
| **LAN-Steering / SSRF di `LinkValidator`** | OkHttp default mengizinkan redirect dari URL publik deskripsi trek ke IP internal (`127.0.0.1`, `10.x`, `169.254.x`, `192.168.x`) dan membaca body HTML tanpa batas ukuran ketat | Komit **`21e3781` (`AU-SEC-1`)** menulis ulang `LinkValidator.kt` dengan skema `http/https` only, blokir host lokal (`.localhost`/`.local`/`.internal`), parser literal IPv4 (desimal, hex, oktal, shorthand) & IPv6/IPv4-mapped, `SafeDns`, iterasi redirect manual maks 5 hop dengan re-check IP di setiap hop, serta batas baca body `65_536L` byte. **Bukti:** `LinkValidatorSecurityTest` + `VerticalSeamI1ToI8Test.seamI2_linkValidation_extractorValidatorRoomBadges_withFailures` (`requestCount == 0` untuk target private, redirect loop berhenti dengan `"error"`). | **CLOSED (PROVEN)** |
| **Binding Eksternal `PlaybackService`** | `android:exported="true"` di `AndroidManifest.xml` memungkinkan komponen eksternal memanggil service langsung | Komit **`ab93d10` (`AU-BUILD-2`, `DR-001`)** mengubah menjadi `android:exported="false"` tanpa merusak kontrol notifikasi & media keys (teruji via `PlaybackServiceControlsTest` di API 27 & API 36). | **CLOSED (PROVEN)** |

---

## 2. Register Risiko Eksternal Aktif

| ID | Risiko Eksternal | Dampak | Probabilitas | Mitigasi Saat Ini & Aksi Lanjut |
|---|---|---|---|---|
| **RSK-01** | **SoundCloud `api-v2` tanpa kontrak resmi & rotasi `client_id`** | Scan feed atau pemutaran preview gagal jika SoundCloud mengubah struktur JSON/bundel web `client_id` | Sedang-Tinggi | Parser `soundCloudJson` toleran field tidak dikenal, refresh otomatis `401` (`SoundCloudClient.kt`), fallback `/resolve`, pesan error ramah di UI (`R.string.soundcloud_error_*`). |
| **RSK-02** | **Ketergantungan Microsoft Edge WebView2 di Windows Desktop** | `DJCrate.exe` tidak bisa membuka jendela WebView2 jika WebView2 Runtime terhapus/tidak terpasang | Rendah (terpasang bawaan di Win11) | `check_webview2_runtime()` di `desktop/app/main.py` mendeteksi ketiadaan runtime sebelum boot GUI dan menampilkan dialog error ramah beserta tautan Evergreen installer (`test_missing_webview2_runtime_shows_friendly_error`). |
| **RSK-03** | **Samsung Galaxy J7 Prime (Android 8.1 Oreo End-of-Support & Smart Manager)** | API 27 sudah di luar dukungan pembaruan keamanan Google; OEM Smart Manager Samsung agresif membunuh proses audio/latar | Tinggi pada HP fisik | Target perangkat terisolasi untuk penggunaan pribadi offline Malik (`C1`); mitigasi CPU/memori lewat Coil 25 MB RGB_565, off-main-thread shuffle, dan `PlaybackService` foreground mediaPlayback. Pengujian layar-mati 10 menit dan Smart Manager tetap berstatus **`PENDING-PHY`**. |
| **RSK-04** | **Kehilangan Keystore (`release.jks`) / Eksposur Kata Sandi Historis (`KM-02`, `KM-03`)** | Jika `release.jks` hilang, pembaruan `install -r` biner rilis di masa depan tertolak Android; kata sandi lama tercatat di histori git terdahulu | Rendah (file `.jks` tidak pernah di-commit) | Disiapkan panduan perintah lokal `keytool` untuk rotasi password (`KM-02`) dan instruksi backup eksternal `release.jks` + `keystore.properties` (`KM-03`) di `docs/koordinasi/KEPUTUSAN-MENUNGGU.md`. |
| **RSK-05** | **Ketersediaan Host Pihak Ketiga (`hypeddit`, `toneden`, dll.)** | Tautan download berumur lama mati atau memakai proteksi Cloudflare bot challenge | Tinggi | `LinkValidator` menandai soft-404 sebagai `dead` dan Cloudflare/captcha sebagai `blocked` (`Can't verify`) tanpa pernah menghapus URL asli track di database Room. |
