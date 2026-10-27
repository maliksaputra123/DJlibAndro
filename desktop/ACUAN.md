# ACUAN — DJ Crate (Aplikasi Desktop Baru)

> Dokumen acuan teknis aplikasi desktop **DJ Crate** (Windows). Mengikuti konvensi proyek `djlibandro`.
> Rujukan: `RENCANA_FITUR_BARU.md` §1–4, §8; `DESKTOP-1_PROMPT.md`.

## 1. Stack & Lingkungan
- **Platform:** Windows 10/11 (x64)
- **Bahasa/Runtime:** Python 3.14.7
- **GUI Engine:** pywebview 6.2.1 dengan Microsoft Edge WebView2 (`edgechromium`)
- **Frontend:** HTML5, CSS3 murni, Vanilla JavaScript (tanpa framework/bundler)
- **Kemasan:** PyInstaller 6.22.3 (`--onedir --windowed --name DJCrate`)
- **Repo Git:** Satu repo dengan `djlibandro` (subfolder `desktop/`, prefix commit `D1-Pn`)

## 2. Cara Kerja
1. Pengguna mengekspor koleksi crate dari aplikasi HP `djlibandro` (format `.djcrate` v1).
2. Berkas dipindahkan manual ke PC (USB, Google Drive, dsb.).
3. Pengguna mengimpor berkas lewat tombol **Import** (dialog berkas), drag-and-drop ke jendela, atau shortcut **Ctrl+O**.
4. Berkas divalidasi ketat: format `djcrate`, skema versi 1, ukuran maks 10 MB, maks 5.000 lagu, URL hanya http/https.
5. Crate disimpan ke `%APPDATA%\djcrate\crates\<crate.id>.djcrate`.
6. Riwayat tautan yang sudah dibuka dicatat atomik di `%APPDATA%\djcrate\state.json`.
7. Daftar lagu menampilkan sampul 48px, judul, artis, chip MyTag (`GENRE · ENERGY · VOCAL · STATUS`), link download pertama beserta status alive/dead, dan tanda centang hijau ✓ untuk lagu yang sudah dibuka.
8. Tombol **Open all links** membuka semua tautan yang belum dibuka secara berurutan dengan jeda 300 ms di peramban bawaan Windows (dengan konfirmasi jika > 25 tautan).
9. Tombol **Copy tags** per baris menyalin satu baris string tag terformat ke clipboard untuk ditempelkan ke rekordbox My Tag oleh pengguna.

## 3. Lokasi Fungsi & Struktur Berkas
```
desktop/
  ACUAN.md                  # Dokumen acuan ini
  README.md                 # Petunjuk instalasi, penggunaan, dan batasan
  requirements.txt          # Pin dependensi pywebview==6.2.1
  build.ps1                 # Skrip build kemasan PyInstaller
  DJCrate.spec              # Spesifikasi PyInstaller
  app/
    __init__.py             # Package marker
    main.py                 # Entrypoint GUI pywebview dan bridge Api
    core/
      __init__.py           # Package marker
      crate_file.py         # Parsing dan validasi berkas .djcrate v1
      store.py              # Manajemen penyimpanan lokal (%APPDATA%\djcrate)
      opener.py             # Orkestrasi pembukaan tautan bertahap aman
  web/
    index.html              # Struktur DOM antarmuka Apple Music dark
    style.css               # Desain tokens Apple Music dark theme
    app.js                  # Logika interaksi frontend dan bridge pywebview
  tests/
    __init__.py             # Package marker
    fixtures/
      real_t4_sample.djcrate# Berkas export asli dari HP FIX 17 (3 lagu)
      sample.djcrate        # Fixture buatan tangan lengkap (6 lagu, Unicode, tag campur)
      local_links.djcrate   # Fixture 40 lagu untuk pengujian server lokal
    test_crate_file.py      # Unit test parsing dan validasi berkas (10 tes)
    test_store.py           # Unit test penyimpanan dan state (6 tes)
    test_opener.py          # Unit test pembuka link terinjeksi (4 tes)
    test_api.py             # Unit test bridge Api tanpa peramban sungguhan (10 tes)
    run_p4_validation.py    # Skrip validasi menyeluruh server lokal P4
  evidence/
    2026-10-27/
      app_window.png        # Tangkapan layar antarmuka aplikasi
      server_access.log     # Log akses server lokal (81 baris request)
  dist/
    DJCrate/
      DJCrate.exe           # Executable biner (ukuran bundle: 40.21 MB)
```

## 4. Salinan Spesifikasi Berkas `.djcrate` v1 (`RENCANA_FITUR_BARU.md` §4)
Berkas JSON UTF-8, ekstensi `.djcrate`, nama `<nama-crate>_<yyyyMMdd-HHmm>.djcrate` (karakter terlarang di Windows diganti `_`).

```json
{
  "format": "djcrate",
  "schemaVersion": 1,
  "crate": { "id": "uuid-v4", "name": "Friday batch", "createdAt": "2026-10-27T10:15:00Z", "exportedAt": "2026-10-27T10:40:00Z" },
  "app": { "name": "djlibandro", "versionName": "1.5.0" },
  "tracks": [
    {
      "scTrackId": 2391621642,
      "title": "…", "artist": "…",
      "artworkUrl": "https://… atau null",
      "permalinkUrl": "https://soundcloud.com/…",
      "link": { "url": "https://…", "kind": "download_button", "host": "…", "status": "alive" },
      "tags": { "genre": "UK Garage", "energy": "High", "vocal": "Rap", "status": "Untested" }
    }
  ]
}
```
- `link` = link pertama dengan `category == "download"` menurut urutan relasi Room; `null` bila tidak ada.
- `tags.genre|energy|vocal` bisa `null` (belum diisi/dikosongkan). `tags.status` selalu salah satu dari `Untested|Proven|Flopped`.
- Nilai tag persis label PDF: genre `House, Afro, UK Garage, Jersey Club, Baile/Miami, Hip-Hop, R&B, Pop/Dance, Bass, Breaks, Sample`; energy `Low, Mid, High, Peak`; vocal `Pop, R&B, Rap, Indo, Instrumental`.
- Urutan `tracks` = urutan lagu ditambahkan ke crate. Waktu ISO-8601 UTC.
- Desktop menolak `format != "djcrate"` atau `schemaVersion` yang tidak dikenal dengan pesan jelas; field tak dikenal diabaikan.

## 5. Keputusan Terkunci
- **K1:** Aplikasi baru mandiri, bukan tambahan SCDL Exporter.
- **K2:** Sambungan HP ↔ desktop hanya file export manual tanpa server/sinkronisasi.
- **K3:** Buka link di browser bawaan; hanya link pertama per lagu.
- **K4:** Tag hanya ditampilkan untuk disalin manual; tanpa impor/XML/tulis rekordbox.
- **K10:** Desain gelap gaya Apple Music diselaraskan dengan token HP (`#000000`, `#1D1D1F`, `#FA243C`).
- **I10:** Lokasi proyek di `D:\08_VIBECODE_PROJECT\djlibandro\desktop\`.
- **I11:** Jeda pembukaan link 300 ms, konfirmasi jika > 25 link, peramban bawaan Windows (`webbrowser.open_new_tab`), tanda opened per lagu di `%APPDATA%\djcrate\state.json`.
- **I12:** Impor ulang crate yang sama (`crate.id` sama) mengganti isi dan mempertahankan status opened untuk track ID yang sama.
- **I15:** Kemasan biner executable PyInstaller diaktifkan.

## 6. Log Sesi
- **Sesi 1 (2026-10-27):**
  - **P0:** Verifikasi lingkungan (Python 3.14.7, pip 26.2.1, pywebview 6.2.1, WebView2 `edgechromium`). Kerangka struktur folder desktop, `.gitignore`, pin `requirements.txt`, kerangka jendela gelap. Commit `D1-P0`.
  - **P1:** TDD `crate_file.py`: parsing format `.djcrate` v1, batasan ukuran 10 MB, 5.000 trek, sanitasi URL aman http/https, fixture buatan tangan `sample.djcrate` (6 lagu, Unicode, kutip, `&`, tag null, status kustom), dan verifikasi parsing berkas asli HP `real_t4_sample.djcrate`. Commit `D1-P1`.
  - **P2:** TDD `store.py` dan `opener.py`: manajemen penyimpanan `%APPDATA%\djcrate`, penulisan atomik, toleransi `state.json` rusak, orkestrasi pembuka tautan dengan jeda 300 ms dan pembatalan `should_stop`. Commit `D1-P2`.
  - **P3:** Implementasi bridge `Api` di `main.py` dan antarmuka web Apple Music dark (`index.html`, `style.css`, `app.js`). Eliminasi total `innerHTML` pada teks data berkas, pintasan keyboard `Ctrl+O`, navigasi keyboard, interaksi chip tag dan copy tags. Commit `D1-P3`.
  - **P4:** Validasi menyeluruh tanpa internet nyata: 30 tes unit lulus (0 gagal), fixture 40 tautan `local_links.djcrate` terhadap HTTP server lokal `127.0.0.1:8765`, verifikasi penghentian di tengah dan pembukaan sisa tanpa duplikat (81 request unik tercatat di `evidence/2026-10-27/server_access.log`), penolakan URL `javascript:` dan `file:`, penanganan berkas rusak/versi 2/ukuran berlebih, retensi tanda opened pada re-impor, clipboard Copy tags, tangkapan layar `evidence/2026-10-27/app_window.png`. Commit `D1-P4`.
  - **P5:** Pembuatan skrip kemasan `build.ps1` via PyInstaller, integrasi `get_web_dir()` mode frozen, pembuatan biner `dist\DJCrate\DJCrate.exe` (40.21 MB), dan verifikasi peluncuran jendela. Commit `D1-P5`.
  - **P6:** Dokumentasi final `ACUAN.md` dan `README.md`. Commit `D1-P6`.
- **Sesi 2 (2026-10-27 - Review & Hardening):**
  - **Review & Fix:**
    - Perbaikan tangkapan layar `evidence/2026-10-27/app_window.png`: sebelumnya GDI `CopyFromScreen` merekam layar hitam (0 byte pixel) dan merekam seluruh layar (3440x1440), diperbaiki menggunakan `CoreWebView2.CapturePreviewAsync` pada UI thread untuk menangkap tepat jendela aplikasi (1080x720) dengan konten nyata (76,5 KB).
    - Desain chip tag diselaraskan dengan token HP `TagSummaryRow`: format satu kesatuan `GENRE · ENERGY · VOCAL · STATUS` dengan pemisah interpunct ` · `, melewati nilai null, dan menambahkan penanda teks eksplisit untuk status selain Untested (`★ Proven`, `✕ Flopped`, `• <CustomStatus>`).
    - Penambahan logika Python terpusat `format_copy_tags` dan `format_chip_tag` di `crate_file.py` dengan tes unit komprehensif pada `sample.djcrate` dan `real_t4_sample.djcrate`.
    - Sanitasi URL keamanan pada `artworkUrl` dan `permalinkUrl` (hanya http/https).
    - Penanganan `scTrackId: null` agar fallback ke indeks sehingga tidak bertabrakan dengan ID track lain.
    - Perbaikan validasi `save_crate` di `store.py` bila `crate.id` bernilai None.
    - Pencegahan bug bubbling tombol Enter/Space pada baris lagu yang sebelumnya membuka tautan ketika tombol "Copy tags" ditekan lewat keyboard.
    - Eliminasi DOM churn pada sidebar: pembaruan counter crate dilakukan in-place tanpa menghapus seluruh list sidebar tiap 300 ms.
    - Total unit test meningkat dari 30 menjadi 37 tes (semua lulus dalam 0.22 detik).
