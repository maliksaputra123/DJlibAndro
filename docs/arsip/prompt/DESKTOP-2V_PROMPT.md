# DESKTOP 2V — Verifikasi independen hasil DESKTOP 2 (TANPA mengubah kode)

> **Cara pakai:** taruh di `D:\08_VIBECODE_PROJECT\djlibandro\`. Sesi agent **baru** (bukan sesi yang mengerjakan DESKTOP 2). Perintah: *"Kerjakan DESKTOP-2V_PROMPT.md dari awal. Jangan mengubah kode, tes, atau dokumen."*
>
> **Alasan:** laporan agent pernah salah (bukti merekam aplikasi lain, butir "LULUS" padahal ada yang kurang, klaim "sanitasi ID" yang tidak ada). Prompt ini mengecek ulang laporan DESKTOP 2 dengan bukti berkas:baris dan keluaran asli perintah.

## PROMPT

Kamu **verifikator**, bukan pembangun. Periksa hasil `DESKTOP-2_PROMPT.md` di `D:\08_VIBECODE_PROJECT\djlibandro\desktop\` (HEAD harus `1764128 D2-R1` atau lebih baru; tulis hash HEAD yang kamu temukan).

### 1. Aturan

- **Dilarang mengubah** apa pun yang dilacak git, dan dilarang `git commit`, `git stash`, `git checkout`, `git reset`, `git clean`. Skrip bantu ditulis **hanya** di `$env:TEMP\d2v\`. Satu-satunya berkas yang boleh kamu tulis di repo: laporan `desktop\evidence\<tanggal>\VERIFIKASI_D2.md` (folder `evidence\` di-`.gitignore`; tanggal dari `Get-Date -Format yyyy-MM-dd`).
- Setiap status wajib disertai **keluaran asli perintah** atau **berkas:baris**. Tanpa bukti = `TIDAK TERBUKTI`. Jangan mengarang, jangan menebak, jangan mengutip laporan agent sebagai bukti.
- Di akhir, `git status --short` harus **kosong**. Tempel keluarannya.
- Windows: pindah drive pakai `cd /d`. Jalankan Python dengan `python -B` supaya tidak membuat `__pycache__` baru.

### 2. Paket verifikasi

#### V0 — Baseline

`git rev-parse --short HEAD`, `git log --oneline -9`, `git status --short`, lalu dari folder `desktop\`:
`python -B -m unittest discover tests -v 2>&1 | Tee-Object $env:TEMP\d2v\unittest_verbose.txt`.
Catat: jumlah tes, jumlah skipped **dan alasannya**, jumlah tes **per berkas** (hitung dari baris `-v`, bukan menebak). Laporan agent mengklaim: 52 tes, 1 skipped; test_api 18, test_crate_file 17, test_opener 5, test_store 12. Cocokkan.

#### V1 — Apakah tes baru benar-benar gagal di kode lama?

Tanpa menyentuh repo: `git archive e9fe942 desktop | tar -x -C $env:TEMP\d2v\old` (e9fe942 = D1-R1, kode sebelum perbaikan). Salin **berkas tes terbaru** (`tests\test_crate_file.py`, `test_store.py`, `test_opener.py`) ke salinan lama itu, jalankan `python -B -m unittest discover tests -v` di sana. Tabel: tiap tes baru → `FAIL` / `ERROR` / `OK`. Harapan: tes id berbahaya, judul null, id kembar, id fallback, `open_fn` mengembalikan `False`, dan thread `mark_opened` **gagal** di kode lama. Tes yang `ERROR` karena tanda tangan baru (mis. `Api(open_fn=...)`) dicatat sebagai `ERROR (API baru)`, bukan bukti gagal. Tes yang `OK` di kode lama = tes tidak membuktikan apa-apa: tandai.

#### V2 — Uji ulang keamanan dan data dari luar

Tulis skrip di `$env:TEMP\d2v\probe.py` yang memakai `CrateStore(base_dir=<folder temp baru>)` dan `Api` (lewat `import_content`), tanpa menyentuh `%APPDATA%`. Catat tabel `input → diterima/ditolak → pesan`:

| Kelompok | Input `crate.id` |
|---|---|
| Traversal | `../../evil`, `..\\evil`, `a/b`, `a\\b`, `a:b`, `.hidden`, `a.b`, `" a"`, `"a "` |
| Nama perangkat | `con`, `CON`, `Nul`, `COM1`, `lpt9` |
| Panjang | 64 dan 65 karakter |
| **Bukan teks** | `0`, `true`, `false`, `1.5`, `[]`, `{}`, `null`, `""` |
| Unicode | `ａ` (fullwidth), `é` |

Setelah **tiap** impor, daftar isi folder induk `crates\` dan folder temp induknya: **tidak boleh ada berkas baru di luar `crates\`** dan tidak ada sisa `.tmp`. Lalu `get_crate` dan `delete_crate` dengan id berbahaya yang sama.

Catat khusus: laporan R1 mengubah pemeriksaan id menjadi `raw_id is None or raw_id == ""` sehingga id `0` kini **diterima**. Prompt DESKTOP 2 tidak memintanya. Tulis apa yang terjadi pada `true`, `false`, `0` (diterima menjadi `"True"`, `"False"`, `"0"`?) dan apakah itu sesuai spesifikasi `RENCANA_FITUR_BARU.md` §4 (`id` = uuid). **Jangan memperbaiki;** cukup lapor sebagai temuan.

Juga (parser): judul `null`, artis `null`, judul angka, `scTrackId` kembar (yang dipertahankan harus yang pertama), `scTrackId` null pada indeks 3 bersama lagu ber-id `3` (tidak boleh bertabrakan), `scTrackId` bertipe `true`/`[]`, `app` hilang. Tabel hasil.

#### V3 — Pembacaan kode (berkas:baris, tempel potongan)

Jawab ya/tidak dengan bukti:

1. `Select-String -Path app\*.py,app\core\*.py -Pattern "def is_safe_http_url"` → tepat **satu** hasil; `opener.py` dan `main.py` mengimpornya.
2. `Select-String -Path web\*.js,web\*.html -Pattern "innerHTML"` → kosong.
3. Semua operasi `store.py` yang membentuk jalur dari `crate_id` memakai satu helper (`_crate_path` atau setara) dan memeriksa `commonpath`. Daftar tiap `os.path.join(... crate_id ...)` yang **masih** memakai id mentah (harus nol).
4. `opener.py`: kegagalan hanya bila hasil `open_fn` **tepat `False`** (`is False`), bukan "falsy" (`None` harus tetap sukses).
5. `main.py`: `_is_opening` dicek dan diisi di bawah satu `threading.Lock`; `Api.__init__` menerima `open_fn` dan `sleep_fn`; thread pekerja disimpan di `self._worker`.
6. `store.py`: `_load_state`, `_save_state`, `mark_opened`, `delete_crate` berada di bawah `RLock`.
7. `app.js`: (a) "Copied!" hanya bila salin berhasil, "Copy failed" bila gagal; (b) di `handleOpenAll` pengecekan `api` terjadi **sebelum** `isOpeningBatch = true`; (c) tidak ada `setTimeout` yang menimpa label asli secara permanen pada klik ganda.
8. `style.css`: `Select-String -Pattern "#30D158|#FF453A|30D158|FF453A"` → hanya boleh tersisa pada status **link** (`alive`), tidak pada `.tag-status-*`. Daftar semua warna heksa selain token di `:root`.
9. Tanggal tetap di skrip: `Select-String -Path tests\*.py -Pattern "2026-10-27"` → harus kosong.
10. Nasib `tests\run_p4_validation.py`: dihapus, atau ditandai jelas sebagai simulasi? Tulis yang mana, dan apakah README/ACUAN masih merujuknya sebagai bukti.
11. `VERSION = "0.1.0"` ada di `app\__init__.py`; `Api.get_version()`; teks `v0.1.0` tampil di `index.html`/`app.js`.

#### V4 — Kesegaran bukti (temuan yang paling dicurigai)

Urutan commit: `D2-P6` (kemasan ulang `.exe`, tangkapan layar P4) terjadi **sebelum** `D2-R1`, padahal R1 mengubah `app.js`, `style.css`, `store.py`. Buktikan atau bantah:

1. `git log --format="%h %cI %s" -9` (waktu tiap commit).
2. `Get-Item dist\DJCrate\DJCrate.exe | Select LastWriteTime`; `Get-ChildItem dist\DJCrate -Recurse | Sort LastWriteTime -desc | select -First 3`.
3. `Get-FileHash web\app.js, web\style.css` **dibandingkan dengan** `dist\DJCrate\_internal\web\app.js, style.css` (hash SHA256 berdampingan: sama atau beda?). Bila beda: `.exe` di `dist\` **kedaluwarsa** terhadap kode saat ini. **Jangan build ulang**; cukup lapor.
4. `evidence\<tgl>\app_window_v2.png`: waktu tulisnya dibanding waktu commit R1. **Buka dan deskripsikan gambarnya:** apakah ada lagu `Proven`, `Flopped`, dan status kustom? Apakah `v0.1.0` terlihat? Apakah tepi kiri chip sejajar? Apakah ada warna hijau/merah pada teks status? Apakah chip yang panjang terpotong elipsis? Tangkapan layar yang diambil **sebelum** R1 tidak membuktikan perilaku CSS R1: tandai.
5. Log e2e (`server_access_full.log`, `server_access_stop_resume.log`): hitung sendiri dengan skrip di `$env:TEMP\d2v\` — jumlah baris permintaan, urutan `t01`…`t40`, jalur unik, selisih antar-permintaan (min, maks, rata-rata), total waktu dari baris pertama ke terakhir, pemisah 15/25 pada log kedua. Bandingkan dengan klaim laporan (40 baris; min 0,315 dtk; total 13,361 dtk; 15 + 25 permintaan; tak ada duplikat). Catat selisih yang tak masuk akal.
6. **Jalankan ulang** `python -B tests\run_e2e_openall.py` sekali (±30 dtk; server lokal 127.0.0.1:8765; tanpa peramban sungguhan). Sebelumnya salin log lama ke `$env:TEMP\d2v\old_logs\`. Hitung ulang butir 5 pada log baru. `git status --short` harus tetap kosong (folder `evidence\` diabaikan git).

#### V5 — Dokumen

`Select-String` di `ACUAN.md` dan `README.md`: (a) ada bagian **Sedang dikerjakan** dan **Belum dikerjakan**; (b) tidak ada lagi frasa "81 request unik"; (c) jumlah tes per berkas di ACUAN **sama** dengan hasil V0 (bukan angka lama 10/6/4/10); (d) `0.1.0` tertulis; (e) log sesi 3 ada dan memuat D2-R1 (perubahan sesudah P6, mis. kunci state, elipsis chip, id `0`); (f) README menyebut `run_e2e_openall.py`; (g) nilai "ukuran dist" dan versi (Python 3.14.7, pywebview 6.2.1, WebView2 155.0.4283.62, PyInstaller 6.22.3) cocok dengan keluaran perintah yang **kamu jalankan sendiri** (`python --version`, `pip show pywebview pyinstaller`, registry WebView2 `pv`, ukuran `dist\DJCrate`).

#### V6 — Cakupan (apakah semua yang diminta ada)

Dari `DESKTOP-2_PROMPT.md`, tabel `butir → ada/tidak → berkas:baris`:

- **P1:** `is_valid_crate_id` (regex + nama perangkat), `_crate_path` + `commonpath`, pesan galat ramah tanpa jalur/`[Errno`, tes "tidak ada berkas baru di luar folder uji".
- **P2:** judul/artis null → `""`; `scTrackId` hanya int bukan bool atau teks tidak kosong; fallback `"idx-<n>"`; duplikat → yang pertama; `app` hilang → `{}`.
- **P3:** tes 20 thread (`mark_opened`); tes `open_all` kedua ditolak; `Api(open_fn, sleep_fn)`.
- **P5:** di `test_api.py`: urutan `t01`…`t40`; `sleep_fn` dipanggil **39 kali** dengan nilai `0.3` dan tidak sebelum link pertama; `onLinkOpened` 40 kali; `onOpenAllFinished(..., false, 0, 0)` sekali; stop di 15 → `onOpenAllFinished(..., true, 25, 0)`; `open_all` kedua membuka tepat 25; 40 jalur unik; `state.json` memuat 40; link `False`/galat di tengah tidak menghentikan sisanya.
- **P6:** proses exe hidup + judul jendela `DJ Crate` (bukti: ulangi sendiri `Start-Process`, tunggu 8 dtk, `Get-Process` dan judul jendela, lalu tutup proses); `_internal\web\index.html` ada.

#### V7 — Tidak ada yang melenceng

1. `git diff --stat e9fe942..HEAD -- app build.gradle* settings.gradle*` (kode Android) → harus **kosong**.
2. `git diff e9fe942..HEAD -- desktop\requirements.txt` → kosong (tanpa dependensi baru).
3. `git diff --stat e5a50bf..1764128` (isi R1): untuk **tiap** perubahan, apakah diminta `DESKTOP-2_PROMPT.md`? Yang tidak diminta ditulis sebagai temuan (mis. id `0`).
4. Spesifikasi `.djcrate` v1 di `ACUAN.md` §4 tidak berubah dibanding `RENCANA_FITUR_BARU.md` §4.

### 3. Dilarang

Mengubah kode/tes/dokumen/fixture; `git commit/stash/checkout/reset/clean`; memasang paket; membuka peramban sungguhan; menyentuh `%APPDATA%\djcrate` milik Malik; membuat atau menimpa `dist\`.

### 4. Laporan (berkas `VERIFIKASI_D2.md` + ringkasan di chat, tanpa pembuka)

`[ ] Vn — LULUS / GAGAL / TIDAK TERBUKTI / KEDALUWARSA — alasan satu kalimat — berkas:baris atau jalur bukti`. Lalu: hash HEAD; keluaran `unittest -v` (ringkasan + jumlah per berkas); tabel V1 dan V2; tabel hash V4.3; hitungan log V4.5–V4.6; `git status --short` (kosong). Temuan baru: `[area] → [repro] → [akar masalah] → [saran fix] → [bukti]`. **Satu kalimat vonis:** apakah DESKTOP 2 memenuhi Definition of Done-nya, butir mana yang belum.

## PERLU MALIK

Sama seperti `DESKTOP-2_PROMPT.md` §5 (uji manual ditunda sampai akhir).
