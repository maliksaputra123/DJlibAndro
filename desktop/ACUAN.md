# ACUAN — DJ Crate (Aplikasi Desktop Baru)

> Dokumen acuan teknis aplikasi desktop **DJ Crate** (Windows). Mengikuti konvensi proyek `djlibandro`.
> Rujukan: `RENCANA_FITUR_BARU.md` §1–4, §8; `DESKTOP-1_PROMPT.md`.

## 1. Stack & Lingkungan
- **Bahasa/Runtime:** Python 3.14.7 (Windows 10/11 x64)
- **GUI Engine:** pywebview 6.2.1 dengan Microsoft Edge WebView2 (`edgechromium`)
- **Frontend:** HTML5, CSS3, Vanilla JavaScript (tanpa framework/bundler)
- **Repo Git:** Berbagi repo yang sama dengan `djlibandro` (subfolder `desktop/`, prefix commit `D1-Pn`)

## 2. Cara Kerja
1. Pengguna mengimpor berkas `.djcrate` yang diekspor dari aplikasi HP `djlibandro`.
2. Berkas divalidasi (`format == "djcrate"`, `schemaVersion == 1`, max 10 MB, max 5.000 lagu, URL hanya `http/https`).
3. Crate disimpan ke `%APPDATA%\djcrate\crates\<crate.id>.djcrate`.
4. State status tautan yang telah dibuka disimpan ke `%APPDATA%\djcrate\state.json`.
5. Tampilan menyajikan daftar lagu, artwork, judul, artis, chip MyTag (`GENRE · ENERGY · VOCAL · STATUS`), link pertama, dan status opened (✓).
6. Tombol **Open all links** membuka link download secara berurutan dengan jeda 300 ms di peramban bawaan sistem.

## 3. Lokasi Fungsi & Struktur Berkas
```
desktop/
  ACUAN.md                  # Dokumen acuan ini
  README.md                 # Petunjuk instalasi dan menjalankan
  requirements.txt          # Pin dependensi pywebview
  build.ps1                 # Skrip build kemasan PyInstaller
  app/
    main.py                 # Entrypoint GUI pywebview dan bridge Api
    core/
      crate_file.py         # Parsing dan validasi berkas .djcrate v1
      store.py              # Manajemen penyimpanan lokal (%APPDATA%\djcrate)
      opener.py             # Orkestrasi pembukaan tautan aman bertahap
  web/
    index.html              # Struktur DOM antarmuka Apple Music dark
    style.css               # Desain tokens Apple Music dark theme
    app.js                  # Logika interaksi frontend dan bridge pywebview
  tests/
    fixtures/               # Golden file dan contoh .djcrate
    test_crate_file.py      # Unit test parsing dan validasi berkas
    test_store.py           # Unit test penyimpanan dan state
    test_opener.py          # Unit test pembuka link terinjeksi
  evidence/                 # Tangkapan layar dan log pengujian
```

## 4. Keputusan Kunci
- **K1:** Aplikasi baru mandiri, bukan ekstensi SCDL Exporter.
- **K2:** Komunikasi HP ↔ Desktop hanya melalui file export `.djcrate`.
- **K3:** Hanya link pertama per lagu yang diproses; dibuka di peramban bawaan.
- **K4:** Tag hanya ditampilkan untuk disalin manual oleh pengguna ke rekordbox My Tag; tidak menulis XML/database rekordbox.
- **K10:** Desain gelap Apple Music diselaraskan dengan aplikasi HP (`#000000`, `#1D1D1F`, `#FA243C`).
- **I10:** Lokasi `d:\08_VIBECODE_PROJECT\djlibandro\desktop\`.
- **I11:** Jeda pembukaan link 300 ms, konfirmasi jika > 25 link, URL http/https saja.
- **I12:** Impor ulang crate dengan ID sama mengganti berkas namun mempertahankan status opened track.

## 5. Status Pengerjaan
- [x] P0: Prasyarat & kerangka proyek (Python 3.14, pywebview 6.2.1, WebView2)
- [ ] P1: `crate_file.py` & tes unit parsing berkas .djcrate
- [ ] P2: `store.py` & `opener.py` beserta tes unit
- [ ] P3: Jendela antarmuka GUI, API bridge & interaksi frontend
- [ ] P4: Validasi menyeluruh dengan server lokal & fixture asli
- [ ] P5: Kemasan executable (PyInstaller)
- [ ] P6: Dokumentasi final & pelaporan

## 6. Log Sesi
- **Sesi 1 (2026-10-27):** Inisialisasi struktur desktop, verifikasi Python 3.14.7 + pywebview 6.2.1 + WebView2, pembuatan kerangka antarmuka bertema gelap.
