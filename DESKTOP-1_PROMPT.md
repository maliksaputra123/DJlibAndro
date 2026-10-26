# DESKTOP 1 — Aplikasi desktop baru "DJ Crate": impor `.djcrate`, buka semua link di tab browser, tampilkan tag

> **Cara pakai:** `DESKTOP-1_PROMPT.md` dan `RENCANA_FITUR_BARU.md` ditaruh di `D:\08_VIBECODE_PROJECT\djlibandro\` (sejajar prompt FIX lain). Proyek desktop dibuat di subfolder `D:\08_VIBECODE_PROJECT\djlibandro\desktop\` (I10) dan **berbagi repo git yang sama** dengan aplikasi HP (I16). Perintah ke agent: *"Baca RENCANA_FITUR_BARU.md, lalu kerjakan DESKTOP-1_PROMPT.md dari awal."*
>
> **Proyek baru, tanpa kode lama.** Sumber kebenaran antarmuka data: **`RENCANA_FITUR_BARU.md` §4** (spesifikasi berkas `.djcrate` v1, dibekukan). Sumber kebenaran tampilan: token desain HP di bawah dan `D:\08_VIBECODE_PROJECT\djlibandro\docs\design\tokens.md` + `apple-music.design.md`. Python, pywebview, dan WebView2 tidak diperiksa saat prompt ditulis; **buktikan di §3 P0**.
>
> **Keputusan terkunci:** K1 (aplikasi baru), K2 (file export), K3 (buka semua link di tab browser, hanya link pertama per lagu), K4 (tag hanya **ditampilkan**), K10 (UI disamakan dengan HP, disesuaikan untuk desktop), I10–I12 di `RENCANA_FITUR_BARU.md` §8. **Windows saja.**

## PROMPT

Bangun aplikasi desktop Windows **DJ Crate**: Malik mengimpor berkas `.djcrate` dari HP, melihat daftar lagu (sampul, judul, artis, tag, link pertama), lalu menekan **Open all links** agar semua link terbuka sebagai tab di peramban bawaan. Tag per lagu ditampilkan jelas supaya ia bisa menyalinnya sendiri ke My Tag rekordbox. Rilis **0.1.0**.

### 1. Aturan non-negotiable

- **Tanpa over-engineering:** tidak ada unduh otomatis, akun, sinkronisasi, jaringan selain memuat sampul, penulisan ke rekordbox, pustaka UI berat, dan **tidak ada berkas balik ke HP**. Hanya yang tertulis di §3.
- **Keamanan:** hanya buka URL berskema `http` atau `https` (tolak `file:`, `javascript:`, `data:`, dll.); batas berkas **10 MB** dan **5.000** lagu; semua teks dari berkas ditampilkan **tanpa `innerHTML`** (gunakan `textContent`/atribut aman). *Alasan:* berkas dipindah manual dan bisa dimodifikasi.
- **TDD** untuk logika Python (parsing, validasi, state, orkestrasi buka-link). Tes dijalankan dengan `python -m unittest discover tests` (konvensi Malik). Tes **tidak boleh** membuka peramban sungguhan (pembuka dan jeda disuntikkan).
- Satu butir = satu commit `D1-Pn:` di repo git `djlibandro` yang sama (tanpa `git init` baru; I16). Tanpa kode mati, tanpa dependensi tak terpakai.
- Mengikuti struktur `ACUAN.md` seperti proyek `djlibandro` (versi ringkas): bahasa/stack, cara kerja, lokasi fungsi, sedang dikerjakan, belum dikerjakan, keputusan, log sesi. **Baca dan perbarui ACUAN.md tiap sesi.**
- Keputusan keterampilan agen (I14): pakai langsung lima skill di `D:\08_VIBECODE_PROJECT\djlibandro\.agent\skills` (caveman, ponytail, ui-ux-pro-max, no-ai-slop-plugin, superpowers) **tanpa menyalin**; gunakan seperlunya.
- Semua keluaran/tangkapan layar jendela aplikasi disimpan di `D:\08_VIBECODE_PROJECT\djlibandro\desktop\evidence\<tanggal>\`. Tangkapan layar hanya jendela aplikasi (bukan seluruh layar).

### 2. Spesifikasi

**Stack (I10):** Python 3.x + pywebview + HTML/CSS/JS murni (tanpa framework), Windows 10/11, WebView2. Bila `python --version` < 3.10 atau WebView2 tidak ada: **berhenti dan laporkan**, jangan memasang diam-diam.

**Struktur proyek (tetap):**
```
desktop/            # = D:\08_VIBECODE_PROJECT\djlibandro\desktop
  ACUAN.md  README.md  requirements.txt  build.ps1
  app/main.py              # jendela pywebview + class Api (dipanggil dari JS)
  app/core/crate_file.py   # parse + validasi .djcrate (spesifikasi §4)
  app/core/store.py        # %APPDATA%\djcrate\ (salinan crate + state.json)
  app/core/opener.py       # buka link berurutan (pembuka & jeda disuntikkan)
  web/index.html  web/style.css  web/app.js
  tests/  tests/fixtures/  evidence/
```

**Data berkas (`RENCANA_FITUR_BARU.md` §4):** `format == "djcrate"`, `schemaVersion == 1` (lainnya ditolak dengan pesan jelas "File format not supported (schemaVersion X)"); field tak dikenal diabaikan; `link` boleh `null`; `tags.genre|energy|vocal` boleh `null`; `tags.status ∈ {Untested, Proven, Flopped}`; nilai tag tak dikenal **tetap ditampilkan apa adanya** (tidak menolak berkas).

**Penyimpanan (I11, I12):** `%APPDATA%\djcrate\crates\<crate.id>.djcrate` (salinan terakhir yang diimpor) dan `%APPDATA%\djcrate\state.json` = `{"opened": {"<crate.id>": {"<scTrackId>": "<ISO-8601>"}}}`. Impor ulang `crate.id` yang sama **mengganti** salinan; tanda "sudah dibuka" dipertahankan untuk `scTrackId` yang sama. Penulisan `state.json` atomik (tulis ke `.tmp` lalu `os.replace`). Berkas rusak/hilang → mulai kosong, tanpa crash.

**Antarmuka (gaya Apple Music gelap, versi desktop):**
- Token (sama dengan HP): `bg #000000`, `surface #1D1D1F`, `surface-raised #2C2C2E`, `hairline #38383A`, `text-primary #F5F5F7`, `text-secondary #86868B`, `text-tertiary #6E6E73`, `accent #FA243C` (satu-satunya warna aksi), status link `alive #30D158`, `dead #636366`. Pilihan font: `-apple-system, "Segoe UI Variable", "Segoe UI", system-ui`. Tombol pil (radius penuh). **Tanpa blur/bayangan berat.**
- **Tata letak:** sidebar kiri 260 px (judul "DJ Crate", tombol **Import**, daftar crate: nama, jumlah lagu, progres "12/30 opened") + panel kanan (judul besar nama crate, ringkasan "30 tracks · 28 links · exported 27 Oct 2026", tombol **Open all links** (aksen) dan **Delete crate**; lalu daftar lagu).
- **Baris lagu** (tinggi 64 px, hairline 0,5 px): sampul 48 px radius 6 (placeholder abu bila `artworkUrl` null/gagal), judul (primary, satu baris elipsis), artis (secondary), **chip tag** `GENRE · ENERGY · VOCAL · STATUS` (bagian null dilewati; chip kecil `surface-raised`; STATUS selain Untested diberi penanda teks), host link dengan titik status (hijau/abu sesuai `link.status`), tanda ✓ bila sudah dibuka, tombol **Open** (per baris) dan **Copy tags** (menyalin satu baris teks `GENRE: X | ENERGY: Y | VOCAL: Z | STATUS: S` ke clipboard). Baris tanpa link: teks "No link" redup, tombol Open nonaktif.
- **Open all links:** bila > 25 link → dialog konfirmasi "Open N tabs?". Membuka **berurutan** dengan jeda **300 ms** dan menampilkan progres "Opened 12/30" serta tombol **Stop**; setelah dihentikan/gagal, tombol berubah **Open remaining (N)**. Link tanpa URL dilewati dan dicatat di ringkasan ("2 tracks without link").
- **Drag & drop** berkas `.djcrate` ke jendela, **Ctrl+O** untuk Import; Enter pada baris terpilih = Open. Fokus keyboard terlihat; elemen interaktif punya `aria-label`.
- Semua teks UI **English** (keputusan lama proyek HP); pesan galat ramah, tanpa tumpukan jejak.

### 3. Paket kerja

#### P0 — Prasyarat dan kerangka

`python --version`, `pip --version`, `pip install pywebview` (catat versi), cek WebView2 (jendela pywebview "hello" terbuka). Buat struktur (tanpa `git init`; pakai repo `djlibandro`; pastikan `.gitignore` induk sudah memuat `/desktop/.venv/`, `/desktop/dist/`, `/desktop/build/`, `/desktop/evidence/`, `__pycache__/`), `requirements.txt` (hanya `pywebview`; pin versi), `ACUAN.md` awal, `README.md` singkat (cara menjalankan). **Selesai bila:** jendela kosong bertema gelap terbuka dari `python app/main.py`; commit `D1-P0`.

#### P1 — `crate_file.py` (TDD)

Tes dulu (`tests/test_crate_file.py`, fixture `tests/fixtures/sample.djcrate` **dibuat tangan** mengikuti §4: ≥ 6 lagu, satu `link: null`, satu judul Unicode+tanda kutip+`&`, tag campur null): parse sukses; urutan lagu dipertahankan; `format` salah, `schemaVersion` tak dikenal, JSON rusak, > 10 MB, > 5.000 lagu, `tracks` bukan daftar → galat jelas; field ekstra diabaikan; URL non-http(s) pada `link.url` → `link` diperlakukan `null` dengan peringatan; tag asing tetap lewat. Lalu kode. **Selesai bila:** tes gagal-lalu-lulus ditempel; commit `D1-P1`.

#### P2 — `store.py` dan `opener.py` (TDD)

Tes dulu: simpan/ambil salinan crate; impor ulang mengganti isi dan mempertahankan tanda "opened"; `state.json` rusak → kosong; penulisan atomik (tes dengan galat di tengah tidak merusak berkas lama). `opener`: `open_links(urls, open_fn, sleep_fn, on_progress, should_stop)` — tes dengan `open_fn`/`sleep_fn` palsu: urutan benar; jeda 0,3 dtk dipanggil antar-link (bukan sebelum yang pertama); `should_stop` menghentikan dan melaporkan sisa; hanya `http/https`; galat satu link tidak menghentikan sisanya (dicatat). **Selesai bila:** tes gagal-lalu-lulus; commit `D1-P2`.

#### P3 — Jendela dan antarmuka

Implementasi `main.py` (`Api`: `import_file(path)`, `pick_file()` via dialog pywebview, `list_crates()`, `get_crate(id)`, `open_link(crate_id, sc_track_id)`, `open_all(crate_id)`, `stop_open()`, `copy_text(text)`, `delete_crate(id)`) dan `web/`. Pembukaan link memakai `webbrowser.open_new_tab`. Progres dikirim ke JS lewat `window.evaluate_js`. Ikuti §2 persis. **Selesai bila:** jalankan aplikasi, impor `sample.djcrate`: daftar tampil sesuai §2; commit `D1-P3`.

#### P4 — Validasi (tanpa menyentuh internet nyata)

1. `python -m unittest discover tests` → tempel ringkasan (0 gagal).
2. Siapkan `tests/fixtures/local_links.djcrate`: 40 lagu dengan `link.url = http://127.0.0.1:8765/t<n>`; jalankan server lokal sederhana (`python -m http.server 8765` di folder kosong) dengan log akses. **Open all** → konfirmasi muncul (> 25), 40 permintaan masuk berurutan (log server), baris bertanda ✓, tutup-buka aplikasi → tanda ✓ dan progres tetap.
3. **Stop** di tengah (≈ 15) → tombol **Open remaining (25)** → selesai tanpa duplikat (log: 40 jalur unik).
4. URL `javascript:alert(1)` dan `file:///C:/Windows/win.ini` di berkas uji → **tidak** dibuka (log server kosong untuk itu; tidak ada jendela baru).
5. Berkas rusak, `schemaVersion: 2`, berkas > 10 MB → pesan ramah, aplikasi tidak crash.
6. Impor ulang crate sama (`crate.id` sama): isi diganti, ✓ lama dipertahankan.
7. **Copy tags** → tempel ke Notepad: satu baris sesuai format.
8. Simpan tangkapan layar jendela aplikasi (sidebar + daftar) di `evidence/`.
9. Bila tersedia: impor **`t4_sample.djcrate` asli dari FIX 17** (Malik menaruhnya di `tests/fixtures/real/`); catat apakah semua lagu terbaca. Bila belum ada: tulis "belum diuji dengan berkas asli".

**Selesai bila:** semua butir lulus dengan bukti; `git status --short` bersih; commit `D1-P4`.

#### P5 — Kemasan (opsional; lewati bila I15 = TIDAK)

`build.ps1` memanggil PyInstaller (`--onedir --windowed --name DJCrate`, ikon opsional); jalankan `dist\DJCrate\DJCrate.exe` pada jendela bersih, ulangi butir P4.2 secara singkat. Catat ukuran folder `dist`. **Selesai bila:** exe terbuka dan bertemakan gelap; jalur `dist` di ACUAN.md. Commit `D1-P5`.

#### P6 — Dokumen

`ACUAN.md` lengkap (stack, struktur, lokasi fungsi, spesifikasi §4 disalin, keputusan K1–K4/K10/I10–I12, log sesi 1), `README.md` (menjalankan, mengimpor, batas). Commit `D1-P6`.

### 4. DILARANG di DESKTOP 1

Mengunduh file otomatis, akun/sync/server, menulis ke rekordbox (XML/DB/My Tag), berkas balik ke HP, framework JS/CSS, tema terang, versi macOS/Linux, telemetri, membuka URL selain `http`/`https`, `innerHTML` untuk teks dari berkas, perubahan pada spesifikasi §4 (bila perlu field baru: **berhenti dan tanya**).

### 5. Laporan akhir (checklist, tanpa pembuka)

`[ ] Pn — status (LULUS / GAGAL / TIDAK TERBUKTI / PERLU MALIK / DILEWATI) — alasan satu kalimat — jalur berkas bukti`. Lalu: ringkasan tes, log server P4 (potongan jalur dan jumlah), hash commit, `git status --short`, versi Python/pywebview/WebView2, tangkapan layar jendela. Temuan baru: `[area] → [repro] → [akar masalah] → [fix] → [bukti validasi]`.

### 6. PERLU MALIK

- [ ] Impor berkas **asli** dari HP (FIX 17) dan cek: semua lagu, sampul, tag, link pertama sesuai HP.
- [ ] **Open all links** pada crate nyata: apakah peramban dan PC kuat membuka jumlah tab segitu? (atur I11 bila perlu).
- [ ] Rasa tampilan: terasa sama dengan HP (gelap, bergaya Apple Music); keterbacaan chip tag; **Copy tags** cocok untuk menyalin ke My Tag.
- [ ] Peramban yang terbuka adalah yang kamu inginkan (peramban bawaan Windows).

## ISIAN tambahan (di luar `RENCANA_FITUR_BARU.md` §8)

| # | Isian | Nilai bawaan |
|---|---|---|
| I14 | Lima skill agen | **YA**, dipakai langsung dari `..\.agent\skills` (tanpa salin) |
| I16 | Repo git desktop | **Satu repo dengan `djlibandro`** (prefiks commit `D1-Pn`); tanpa `git init` baru |
| I15 | P5 kemasan `.exe` (PyInstaller) | **YA** |

## Definition of Done

- [ ] Tes unit lulus (jumlah dari keluaran asli); parsing, state, dan pembuka teruji tanpa peramban sungguhan.
- [ ] Impor, daftar, Open all (≥ 40 link lokal), Stop/Open remaining, ✓ persisten, Copy tags berfungsi dengan bukti log server.
- [ ] URL berbahaya tidak dibuka; berkas rusak/besar/versi asing ditangani ramah.
- [ ] Tampilan sesuai token HP; hanya satu warna aksi (`#FA243C`).
- [ ] `ACUAN.md` dan `README.md` lengkap; `git status --short` bersih (repo `djlibandro`).
