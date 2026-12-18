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

10. **Tab Library Hub (0.2.0, P7):** item "Library Hub" di sidebar menampilkan dasbor Hub hanya-baca (antrean masuk, karantina/duplikat, sinkron, kesehatan HDD, perangkat, stems siap X/Y, link SoundCloud tertaut, 20 event terakhir). Data dari `hub\libcore_py\dashboard.py` lewat `app/core/hub_bridge.py`; library dicari di `E:\MAIN\LIBRARY DJ`, env `DJLIB_ROOT`, lalu pindai drive. Error ditampilkan ramah tanpa stack trace.

12. **Lagu dobel lewat suara (0.4.0, gelombang 2):** kartu *Quarantine & duplicates* punya tombol **Find duplicates by sound** (`hub_find_duplicates` -> `libcore_py.dupes`, hanya laporan, hasil tetap tampil saat auto-refresh) dan **Show** per file (`hub_reveal_file`, hanya path di dalam library, `explorer /select`). `build.ps1` kini membangun dari `DJCrate.spec`.
14. **Club ready (0.5.0, R2):** kartu **Club ready (CDJ)** di kolom utama Library Hub: pilih jenis CDJ (`hub-select`), tombol **Check for club** (`hub_club_check` -> `libcore_py.club_check`, crate Hub bila ada, kalau kosong semua lagu), maksimal 12 lagu bermasalah + **Show** di Explorer, hasil bertahan saat auto-refresh. Hanya baca. Tes `tests/test_r2_club_check.py`.
15. **djay hot cues (R2c):** kartu **djay hot cues** di kolom utama Library Hub, tombol **Add djay cues now** (`hub_djay_cues` -> `libcore_py.cue_bridge.sync_djay_cues`, nyata): cue djay dari database djay masuk ke file lagu (tag Serato, dibaca VirtualDJ); tag Serato lama dipertahankan. Hub watcher juga melakukannya otomatis. Tes `tests/test_r2b_djay_cues.py`. Tampil di `DJCrate.exe` setelah dibangun ulang.
13. **Poles UI (0.4.1, U1):** Library Hub = strip 4 ringkasan (`hub-stats`: Songs, Phone sync, Incoming, Library drive) lalu dua kolom (`hub-cols`): utama = Setup check, Quick actions (`hub-action` berjudul + keterangan), Recent activity; samping = Background services, Connect your phone, **Library details** (gabungan karantina/duplikat/stems/SoundCloud/perangkat + Find duplicates by sound), Settings. Satu kolom di bawah 1180 px, strip 2x2 di bawah 1100 px. Judul kartu kalimat biasa, status di kanan kepala kartu. Sidebar berlabel *Crates* (+ teks bila kosong), `btn-sm` min 28 px, `btn-ghost` untuk Delete crate, Refresh terlihat aktif. Pratinjau: salin `web\` ke scratch + `mock.js` (lihat memori), tangkap dengan Chrome headless.

11. **Library Hub = pusat kendali (0.3.0, audit A1):** aplikasi langsung membuka Library Hub. Kartu **Setup check** (`libcore_py.doctor`, masalah di atas, yang lulus dilipat), **Background services** (tombol Start), **Quick actions** (Open library / drop folder / new songs, Export crates for VirtualDJ, Run weekly check, Open last report), **Connect your phone** (alamat LAN + Copy, **Show API key** hanya saat diklik, sembunyi lagi setelah 60 dtk), **Settings** (Change library folder… divalidasi `.djlib`, disimpan di `%APPDATA%\djcrate\settings.json`), aktivitas dengan label manusia, muat ulang otomatis 30 dtk. Jalur folder selalu ditentukan Python (`hub_bridge.PLACES`), tidak pernah dari halaman.

## 3. Lokasi Fungsi & Struktur Berkas
```
desktop/
  ACUAN.md                  # Dokumen acuan ini
  README.md                 # Petunjuk instalasi, penggunaan, dan batasan
  requirements.txt          # Pin dependensi pywebview==6.2.1
  build.ps1                 # Skrip build kemasan PyInstaller
  DJCrate.spec              # Spesifikasi PyInstaller
  app/
    __init__.py             # Package marker dan deklarasi VERSION = "0.1.0"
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
    test_crate_file.py      # Unit test parsing dan validasi berkas (17 tes, 1 skipped)
    test_store.py           # Unit test penyimpanan dan state (12 tes)
    test_opener.py          # Unit test pembuka link terinjeksi (5 tes)
    test_api.py             # Unit test bridge Api tanpa peramban sungguhan (18 tes)
    run_e2e_openall.py      # Skrip validasi e2e batch open tautan server lokal
  evidence/
    2026-10-27/
      app_window.png        # Tangkapan layar antarmuka aplikasi awal (Sesi 2)
      app_window_v2.png     # Tangkapan layar antarmuka aplikasi v0.1.0 (Sesi 3)
      server_access.log     # Log akses server lokal simulasi Sesi 1 (81 baris request)
      server_access_full.log # Log akses server lokal skenario full 40 link autentik
      server_access_stop_resume.log # Log akses server lokal skenario stop-resume (15 lalu 25)
  dist/
    DJCrate/
      DJCrate.exe           # Executable biner (ukuran bundle: 40.22 MB)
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

## 6. Status Pengerjaan

### Sedang dikerjakan
- Tidak ada (tahap implementasi kode dan tes otomatis selesai).

### Belum dikerjakan
- Tahap pengujian manual oleh Malik di lingkungan fisik Windows nyata (lihat daftar checklist `PERLU MALIK` pada laporan akhir).

## 7. Log Sesi
- **Sesi 1 (2026-10-27):**
  - **P0:** Verifikasi lingkungan (Python 3.14.7, pip 26.2.1, pywebview 6.2.1, WebView2 `edgechromium`). Kerangka struktur folder desktop, `.gitignore`, pin `requirements.txt`, kerangka jendela gelap. Commit `D1-P0`.
  - **P1:** TDD `crate_file.py`: parsing format `.djcrate` v1, batasan ukuran 10 MB, 5.000 trek, sanitasi URL aman http/https, fixture buatan tangan `sample.djcrate` (6 lagu, Unicode, kutip, `&`, tag null, status kustom), dan verifikasi parsing berkas asli HP `real_t4_sample.djcrate`. Commit `D1-P1`.
  - **P2:** TDD `store.py` dan `opener.py`: manajemen penyimpanan `%APPDATA%\djcrate`, penulisan atomik, toleransi `state.json` rusak, orkestrasi pembuka tautan dengan jeda 300 ms dan pembatalan `should_stop`. Commit `D1-P2`.
  - **P3:** Implementasi bridge `Api` di `main.py` dan antarmuka web Apple Music dark (`index.html`, `style.css`, `app.js`). Eliminasi total `innerHTML` pada teks data berkas, pintasan keyboard `Ctrl+O`, navigasi keyboard, interaksi chip tag dan copy tags. Commit `D1-P3`.
  - **P4:** Validasi awal: 30 tes unit, fixture 40 tautan `local_links.djcrate` terhadap HTTP server lokal `127.0.0.1:8765`. *Catatan:* log awal mencatat 81 baris request (bukan 81 request unik, melainkan dua kali t01–t40 ditambah `t_safe`). Penolakan URL `javascript:` dan `file:`, penanganan berkas rusak/versi 2/ukuran berlebih, retensi tanda opened pada re-impor, clipboard Copy tags, tangkapan layar `evidence/2026-10-27/app_window.png`. Commit `D1-P4`.
  - **P5:** Pembuatan skrip kemasan `build.ps1` via PyInstaller, integrasi `get_web_dir()` mode frozen, pembuatan biner `dist\DJCrate\DJCrate.exe` (40.21 MB), dan verifikasi peluncuran jendela. Commit `D1-P5`.
  - **P6:** Dokumentasi final `ACUAN.md` dan `README.md`. Commit `D1-P6`.
- **Sesi 2 (2026-10-27 - Review & Hardening):**
  - **Review & Fix:**
    - Perbaikan tangkapan layar `evidence/2026-10-27/app_window.png`: diperbaiki menggunakan `CoreWebView2.CapturePreviewAsync` pada UI thread untuk menangkap tepat jendela aplikasi (1080x720) dengan konten nyata (76,5 KB).
    - Desain chip tag diselaraskan dengan token HP `TagSummaryRow`: format satu kesatuan `GENRE · ENERGY · VOCAL · STATUS` dengan pemisah interpunct ` · `, melewati nilai null, dan menambahkan penanda teks eksplisit untuk status selain Untested (`★ Proven`, `✕ Flopped`, `• <CustomStatus>`).
    - Penambahan logika Python terpusat `format_copy_tags` dan `format_chip_tag` di `crate_file.py` dengan tes unit komprehensif pada `sample.djcrate` dan `real_t4_sample.djcrate`.
    - Sanitasi URL keamanan pada `artworkUrl` dan `permalinkUrl` (hanya http/https).
    - Penanganan `scTrackId: null` agar fallback ke indeks sehingga tidak bertabrakan dengan ID track lain.
    - Perbaikan validasi `save_crate` di `store.py` bila `crate.id` bernilai None.
    - Pencegahan bug bubbling tombol Enter/Space pada baris lagu yang sebelumnya membuka tautan ketika tombol "Copy tags" ditekan lewat keyboard.
    - Eliminasi DOM churn pada sidebar: pembaruan counter crate dilakukan in-place tanpa menghapus seluruh list sidebar tiap 300 ms.
    - Total unit test meningkat dari 30 menjadi 37 tes.
- **Sesi 3 (2026-10-27 - DESKTOP-2 Hardening & Verification):**
  - **P1:** Validasi `crate.id` ketat (`^[A-Za-z0-9][A-Za-z0-9_-]{0,63}$` dan penolakan nama device Windows) pada parser dan store `_crate_path` via `os.path.commonpath`, penanganan error ramah pada `Api.import_file` / `import_content`. Commit `D2-P1`.
  - **P2:** Robust parsing data abnormal: `title`/`artist` non-string/null dikonversi aman, `scTrackId` null/invalid fallback ke `idx-<n>`, deduplikasi track dengan `scTrackId` kembar (pertama disimpan, sisanya diabaikan), fallback `app` ke `{}`. Commit `D2-P2`.
  - **P3:** Honest link opener: pembuka return `False` dihitung failed dan tidak ditandai opened, konsolidasi `is_safe_http_url` ke `crate_file.py` (hapus duplikasi di `opener.py`), thread-safety pada `CrateStore` (`threading.RLock`) dan `Api` (`_opening_lock`, `self._worker`). Commit `D2-P3`.
  - **P4:** Penyempurnaan antarmuka: feedback teks copy tags ("Copied!" / "Copy failed"), validasi `api` di awal `handleOpenAll`, penyelarasan warna status tag (hanya teks tebal tanpa merah/hijau), pembatasan lebar chip container 240px dengan text truncation dan tooltip `title`, versi `v0.1.0`, tangkapan layar `evidence/2026-10-27/app_window_v2.png`. Commit `D2-P4`.
  - **P5:** Bukti uji autentik: tes `test_t5_tagged_if_available` menggunakan `self.skipTest`, 3 tes unit thread pekerja di `test_api.py` (40 sequential delay 39x0.3s, stop 15 & resume 25, handling failure), penggantian skrip simulasi dengan `tests/run_e2e_openall.py` (server HTTP lokal `127.0.0.1:8765`, delay asli >=0.25s, log terpisah `server_access_full.log` dan `server_access_stop_resume.log`). Total 52 tes unit (18 `test_api.py`, 17 `test_crate_file.py` [1 skipped], 5 `test_opener.py`, 12 `test_store.py`). Commit `D2-P5`.
  - **P6:** Pembuatan ulang executable `dist\DJCrate\DJCrate.exe` (40.22 MB), verifikasi proses hidup dan window title Win32 `DJ Crate`, pembaruan dokumentasi `ACUAN.md` dan `README.md`. Commit `D2-P6`.
- **Review & Hardening Lanjutan:**
  - Perbaikan `store.save_crate` untuk mendukung `id: 0` (int/str) tanpa salah anggap kosong.
  - Sinkronisasi penuh `_load_state` dan `_save_state` dengan `_state_lock` agar pembacaan konkuren kebal konflik berkas Windows.
  - Perbaikan CSS `.tag-chip` menjadi `inline-block` agar pemotongan teks elipsis (`text-overflow: ellipsis`) aktif secara native di WebView2/Chromium.
  - Pengamanan tombol "Copy tags" terhadap klik cepat beruntun (debounce) agar teks tombol tidak tertimpa permanen.
