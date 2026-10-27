# DESKTOP 2 — Perbaikan DJ Crate 0.1.0 (hasil review DESKTOP 1)

> **Cara pakai:** taruh di `D:\08_VIBECODE_PROJECT\djlibandro\` (sejajar `DESKTOP-1_PROMPT.md`). Sesi agent baru. Perintah: *"Baca desktop\ACUAN.md dan RENCANA_FITUR_BARU.md, lalu kerjakan DESKTOP-2_PROMPT.md dari awal."*
>
> **Asal prompt:** review Claude atas kode dan laporan DESKTOP 1. 37 tes asli lulus (dijalankan ulang oleh Claude), tetapi ditemukan celah keamanan, bug data, dan bukti uji yang berupa simulasi. Semua temuan di bawah sudah dibuktikan lewat pembacaan kode atau skrip uji kecil.
>
> **Keputusan terkunci:** tidak berubah (K1–K4, K10, I10–I12, I15, I16; `RENCANA_FITUR_BARU.md` §4 **dibekukan**). Windows saja. Aplikasi Android **tidak disentuh**.

## PROMPT

Perbaiki aplikasi desktop **DJ Crate** di `D:\08_VIBECODE_PROJECT\djlibandro\desktop\` sesuai paket kerja P1–P6. Satu butir = satu commit berawalan `D2-Pn:` (repo `djlibandro`, tanpa `git init`). Perbaikan susulan berawalan `D2-Rn`.

### 1. Aturan non-negotiable

- **TDD:** tulis tes yang **gagal dulu** untuk tiap bug, tempel keluaran gagalnya, lalu perbaiki sampai lulus. Tes dijalankan dengan `python -m unittest discover tests` dari folder `desktop\`. Tes **tidak boleh** membuka peramban sungguhan.
- **Tanpa over-engineering:** hanya yang tertulis di bawah. Tanpa dependensi baru, tanpa kode mati, tanpa pustaka UI, tanpa `innerHTML` untuk teks dari berkas.
- **Jangan mengarang hasil.** Laporan hanya boleh menyebut "LULUS" bila ada keluaran asli perintah atau berkas:baris sebagai bukti. Bila sesuatu tidak bisa dijalankan, tulis `TIDAK TERBUKTI` dan alasannya. (Laporan DESKTOP 1 menyebut "sanitasi ID" padahal tidak ada; jangan ulangi.)
- Baca dan perbarui `desktop\ACUAN.md` pada sesi ini.
- Bukti disimpan di `desktop\evidence\<tanggal hari ini>\` (ambil tanggal dari `Get-Date -Format yyyy-MM-dd`, **jangan** menulis tanggal tetap di skrip).

### 2. Paket kerja

#### P0 — Baseline (tanpa commit)

`git status --short`, `python --version`, `pip show pywebview`, versi WebView2 (registry `HKLM\SOFTWARE\WOW6432Node\Microsoft\EdgeUpdate\Clients\{F3017226-FE2A-4295-8BDF-00C3A9A7E4C5}` nilai `pv`), lalu `python -m unittest discover tests` (harus 37 OK). Tempel keluaran aslinya. Bila WebView2 atau Python < 3.10 tidak ada: **berhenti dan lapor**.

#### P1 — Keamanan: `crate.id` dipakai mentah sebagai nama berkas (path traversal)

**Bukti:** `parse_crate_dict` hanya mengecek `id` tidak kosong, lalu `store.py` memakai `f"{crate_id}.djcrate"` untuk jalur. Dengan `"id": "../../evil"`, berkas ditulis **di luar** folder `crates\` (terbukti: `evil.djcrate` muncul dua tingkat di atas). `"id": "a/b"` menghasilkan pesan galat mentah dengan jalur. `get_crate` dan `delete_crate` (dipanggil dari JS) juga menerima id mentah.

**Perbaikan:**
- Satu fungsi `is_valid_crate_id(value)` di `crate_file.py`: hanya `^[A-Za-z0-9][A-Za-z0-9_-]{0,63}$` **dan** bukan nama perangkat Windows (`CON, PRN, AUX, NUL, COM1–COM9, LPT1–LPT9`, tanpa membedakan huruf besar/kecil). Semua id di fixture dan tes sekarang (`1`, `test-id`, `crate-uuid-1`, `local-links-40-tracks`, UUID HP) tetap sah; **jangan** mengubahnya.
- `parse_crate_dict`: id tidak sah → `CrateFileError("Crate id is not valid")`.
- `store.py`: satu helper `_crate_path(crate_id)` yang memakai fungsi di atas; `save_crate` melempar `ValueError`, `get_crate` mengembalikan `None`, `delete_crate` mengembalikan `False` bila id tidak sah. Selain regex, pastikan hasil jalur ada di dalam `crates_dir` (`os.path.commonpath`).
- `Api.import_file` dan `Api.import_content`: galat tak terduga → pesan ramah `"Import failed: could not save the crate"` (detail hanya ke log), **tanpa** jalur atau `[Errno ...]` di pesan ke pengguna.

**Tes:** id `../../evil`, `..\\evil`, `a/b`, `a\\b`, `a:b`, `con`, `NUL`, `""`, 65 karakter, `.hidden` → ditolak di parser; `get_crate`/`delete_crate` dengan id itu tidak menyentuh berkas apa pun di luar `crates\`; tidak ada berkas baru di luar folder uji (cek isi folder induk).
**Selesai bila:** tes gagal-lalu-lulus; commit `D2-P1`.

#### P2 — Parser: data aneh dari berkas yang dimodifikasi

**Bukti:** `title: null` tampil sebagai teks `"None"` (`str(None)`); dua lagu ber-`scTrackId` sama sama-sama lolos dan berbagi tanda ✓; fallback `scTrackId` null memakai indeks (angka) yang bisa **bertabrakan** dengan id lagu asli; `app` yang hilang diisi `versionName "1.5.0"` karangan.

**Perbaikan:**
- `title` dan `artist`: `None` atau bukan teks → `""` (UI sudah menampilkan "Unknown Title/Artist" untuk kosong). Angka tetap diubah jadi teks.
- `scTrackId` hanya `int` (bukan `bool`) atau `str` tidak kosong yang dipakai; selain itu fallback berupa teks `"idx-<n>"` (bukan angka murni). Perbarui `test_sc_track_id_null_fallback`.
- `scTrackId` kembar dalam satu crate: **pertahankan yang pertama**, abaikan sisanya, catat peringatan di log (jumlah lagu di ringkasan mengikuti hasil akhir).
- `app`: bila bukan objek → `{}`; jangan mengarang isi.

**Tes:** judul null, artis null, judul angka, id kembar (urutan dan isi yang dipertahankan), id fallback tidak bertabrakan dengan id asli bernilai `3` pada indeks 3, `app` hilang.
**Selesai bila:** tes gagal-lalu-lulus; commit `D2-P2`.

#### P3 — Pembuka link: jujur soal hasil, aman terhadap balapan data

**Bukti:** `webbrowser.open_new_tab` mengembalikan `False` bila tidak ada peramban, tetapi `opener.py` dan `Api.open_link` mengabaikannya, sehingga lagu tetap diberi ✓. `is_safe_http_url` ada **dua salinan** (`crate_file.py` dan `opener.py`). `Api.open_all` mengecek lalu mengisi `_is_opening` tanpa kunci; `mark_opened` (baca-ubah-tulis `state.json`) bisa saling timpa antara `open_link` dan thread pekerja.

**Perbaikan:**
- `open_links`: bila `open_fn(url)` mengembalikan **tepat `False`** → hitung gagal (masuk `failed`, tidak memanggil `on_progress`, tidak diberi ✓). Nilai lain (`None`, `True`, objek) = sukses (supaya fungsi palsu di tes tetap jalan). `Api.open_link`: `False` → `{"success": False, "error": "Could not open the browser"}` dan tidak menandai.
- Satu `is_safe_http_url` saja (di `crate_file.py`); `opener.py` dan `main.py` mengimpornya.
- `CrateStore`: `threading.RLock` di sekitar `mark_opened` dan `delete_crate` (bagian ubah state). `Api.open_all`: pengecekan dan pengisian `_is_opening` di bawah `threading.Lock`.
- `Api.__init__(store=None, open_fn=None, sleep_fn=None)`: pembuka dan jeda bisa disuntikkan (bawaan `webbrowser.open_new_tab` dan `time.sleep`); `_run_open_all` memakainya. Simpan thread pekerja di `self._worker` supaya tes bisa `join()`.

**Tes:** `open_fn` mengembalikan `False` → masuk `failed`, tanpa ✓; 20 thread memanggil `mark_opened` untuk id berbeda → ke-20-nya ada di `state.json`; `open_all` kedua saat yang pertama berjalan → ditolak.
**Selesai bila:** tes gagal-lalu-lulus; commit `D2-P3`.

#### P4 — Antarmuka (`web\`)

**Bukti:** (a) tombol **Copy tags** menampilkan "Copied!" walau salin gagal; (b) `handleOpenAll` mengatur `isOpeningBatch = true` dan menonaktifkan tombol **sebelum** mengecek `api`, bisa macet; (c) status Proven dan Flopped diberi warna hijau `#30D158` dan merah `#FF453A`, padahal aturan: **satu-satunya warna aksi `#FA243C`**, hijau/abu hanya untuk status link (HP menampilkan status sebagai teks abu biasa); (d) pada tangkapan layar, chip tag rata kanan dengan lebar berbeda-beda sehingga tepi kirinya tidak sejajar antar baris; (e) versi **0.1.0** (disebut di prompt DESKTOP 1) tidak tercatat di mana pun.

**Perbaikan:**
- (a) "Copied!" hanya bila salin berhasil; gagal → "Copy failed" selama 1,5 dtk.
- (b) cek `api` di awal `handleOpenAll`, sebelum mengubah state atau tampilan.
- (c) hapus warna hijau/merah pada `.tag-status-proven` dan `.tag-status-flopped`; **penanda teks `★ ✕ •` tetap**; teks status selain Untested memakai `--text-primary`, tebal 600.
- (d) kolom chip lebar tetap (mis. 240 px), isi rata kiri, supaya tepi kiri chip sejajar antar baris; teks terlalu panjang dipotong elipsis (title-nya boleh berisi teks penuh).
- (e) konstanta `VERSION = "0.1.0"` di `app\__init__.py`; `Api.get_version()`; tampil kecil (`text-tertiary`) di dasar sidebar sebagai `v0.1.0`.

**Bukti:** perbarui tangkapan layar jendela aplikasi (jendela saja, bukan seluruh layar; pakai cara `CapturePreviewAsync` yang sudah ada) dengan crate `sample.djcrate` **dan** `real_t4_sample.djcrate`; simpan di `evidence\<tanggal>\app_window_v2.png`. Tampilkan sedikitnya satu lagu `Proven`, satu `Flopped`, satu status kustom.
**Selesai bila:** semua butir (a)–(e) terlihat di kode dan tangkapan layar; tes yang ada tetap lulus; commit `D2-P4`.

#### P5 — Bukti uji yang jujur (ganti simulasi)

**Bukti masalah:** `tests\run_p4_validation.py` memanggil `open_links` langsung dengan jeda palsu **0,01 dtk** dan pembuka `urllib`; jalur `Api.open_all` (thread, jeda 300 ms, tombol Stop) tidak pernah dijalankan. `server_access.log` menunjukkan 40 permintaan dalam ±1,5 dtk, bukan 40 × 300 ms ≈ 12 dtk. Log berisi 81 baris (dua kali t01–t40 ditambah `t_safe`), tetapi `ACUAN.md` menyebutnya "81 request unik". Tes `test_t5_tagged_if_available` selalu lulus karena cabang `else` hanya `assertIsNone(t5_path)` (isinya pasti benar).

**Perbaikan:**
1. Ganti cabang `else` tes itu dengan `self.skipTest("t5_tagged.djcrate tidak ditemukan")`, sehingga tampil sebagai *skipped*, bukan lulus palsu.
2. Tes `tests\test_api.py` baru memakai `Api(store, open_fn=fake, sleep_fn=fake)` dan thread pekerja asli:
   - 40 link: urutan benar (`t01`…`t40`), `sleep_fn` dipanggil **39 kali** dengan nilai `0.3`, tidak sebelum link pertama; `evaluate_js` palsu menerima `onLinkOpened` 40 kali dan `onOpenAllFinished(..., false, 0, 0)` sekali.
   - Berhenti di 15 (`stop_open()` dari `fake_open` ke-15): `onOpenAllFinished(..., true, 25, 0)`; `open_all` kedua membuka **tepat 25** sisanya; gabungan 40 jalur unik, tanpa duplikat; `state.json` memuat 40 tanda.
   - Link `False`/galat di tengah: tidak berhenti, dihitung `failed`, tidak diberi ✓.
3. Skrip baru `tests\run_e2e_openall.py` (di luar `discover`): server lokal 127.0.0.1:8765 **dengan stempel waktu milidetik**, `Api` asli, `time.sleep` **asli** (jeda 0,3), pembuka = permintaan HTTP GET (bukan peramban). Dua skenario **dengan log terpisah**: `server_access_full.log` (40 baris) dan `server_access_stop_resume.log` (15 lalu 25 baris). Skrip mencetak jarak antar-permintaan terkecil (harus ≥ 0,25 dtk) dan total waktu (≈ 12 dtk). Hapus `run_p4_validation.py` **atau** tandai jelas di kepalanya bahwa itu simulasi dan jangan jadikan bukti (pilih satu; bila dihapus, perbarui README dan ACUAN).
**Selesai bila:** jumlah tes baru dan jumlah *skipped* dibaca dari keluaran asli; skrip e2e dijalankan dan log disimpan; commit `D2-P5`.

#### P6 — Kemasan ulang dan dokumen

1. Jalankan `build.ps1` ulang setelah P1–P5. Catat ukuran folder `dist\DJCrate`. Luncurkan `dist\DJCrate\DJCrate.exe`, tunggu 8 dtk, buktikan **proses hidup** dan `MainWindowTitle` = `DJ Crate` (keluaran `Get-Process`), cek `dist\DJCrate\_internal\web\index.html` ada, lalu tutup proses. Tampilan dan kegunaan exe **tidak** bisa dibuktikan oleh agent: tandai `PERLU MALIK`.
2. `ACUAN.md`: tambahkan bagian **Sedang dikerjakan** dan **Belum dikerjakan** (belum ada, padahal diminta konvensi); perbaiki kalimat "81 request unik" dan jumlah tes per berkas (ambil dari `unittest -v`, bukan menebak); catat versi 0.1.0; log sesi 3 ringkas. `README.md`: versi dan cara menjalankan skrip e2e.
**Selesai bila:** `git status --short` bersih; commit `D2-P6`.

### 3. DILARANG di DESKTOP 2

Mengubah spesifikasi `.djcrate` v1; menyentuh kode Android; dependensi baru; framework JS/CSS; `innerHTML` untuk teks dari berkas; membuka peramban sungguhan di tes; mengunduh file; menulis ke rekordbox; mengubah lokasi penyimpanan (`%APPDATA%\djcrate\crates\<crate.id>.djcrate`); tema terang; menyalin ulang `is_safe_http_url`.

### 4. Laporan akhir (checklist, tanpa pembuka)

`[ ] Pn — status (LULUS / GAGAL / TIDAK TERBUKTI / PERLU MALIK / DILEWATI) — alasan satu kalimat — berkas:baris atau jalur bukti`.

Lalu **wajib**: keluaran asli `python -m unittest discover tests` (jumlah tes, jumlah skipped); keluaran gagal-lalu-lulus tiap bug P1–P3; potongan dua log e2e dengan jarak antar-permintaan dan total waktu; versi Python, pywebview, WebView2; ukuran `dist`; bukti proses exe (P6.1); daftar hash commit `D2-P1…P6`; `git status --short`. Temuan baru: `[area] → [repro] → [akar masalah] → [fix] → [bukti validasi]`.

### 5. PERLU MALIK (uji manual, dijalankan di akhir)

- [ ] **Open all links** pada crate nyata di Edge/Chrome: tab terbuka bertahap, PC kuat, tidak ada tab ganda.
- [ ] Konfirmasi "Open N tabs?" muncul untuk > 25 link; **Stop** → **Open remaining (N)**.
- [ ] Tutup lalu buka lagi aplikasi (`.exe`): tanda ✓ dan progres tetap.
- [ ] Drag & drop berkas `.djcrate` ke jendela; **Ctrl+O**.
- [ ] Impor `.djcrate` hasil ekspor FIX 17 terbaru (idealnya yang bertag): semua lagu, sampul, tag, link pertama cocok dengan HP.
- [ ] **Copy tags** ditempel ke Notepad: satu baris sesuai format.
- [ ] Tampilan `DJCrate.exe` terasa sama dengan HP (gelap, satu warna aksi) dan chip tag mudah dibaca.

## Definition of Done

- [ ] `crate.id` berbahaya ditolak di parser **dan** di store; tidak ada berkas tertulis di luar `crates\`.
- [ ] Judul null, id lagu kembar, dan tabrakan id fallback tertangani dengan tes.
- [ ] Link yang gagal dibuka tidak diberi ✓; tidak ada kode `is_safe_http_url` ganda.
- [ ] Jalur `Api.open_all` (thread, 39 × 0,3 dtk, Stop, Open remaining) teruji tanpa peramban dan lewat skrip e2e dengan jeda asli; dua log terpisah.
- [ ] Tidak ada tes yang lulus palsu; *skipped* terlihat jelas.
- [ ] Tampilan: satu warna aksi `#FA243C`, chip sejajar, `v0.1.0` tampil; tangkapan layar baru.
- [ ] `ACUAN.md` dan `README.md` akurat (jumlah tes dari keluaran asli); `git status --short` bersih.
