# AGENTS.md - Aturan Agen Monorepo `djlibandro` (DJ Environment Malik)

## Baca Dulu (Berurutan)
1. `00_PUSAT_PANDUAN\KONTEKS-AI.md` (konteks tunggal semua proyek)
2. `00_PUSAT_PANDUAN\PRD\dj-environment-prd.md` (PRD v2.0 FINAL + AMD-006..011)
3. `00_PUSAT_PANDUAN\spec\spec.md` (Library Spec v1) dan `ACUAN.md` komponen yang disentuh (`ACUAN.md`, `desktop\ACUAN.md`, `hub\ACUAN.md`, `vdj-profile\docs\STATUS.md`)

## Struktur Satu Repo (`C:\08_VIBECODE_PROJECT\djlibandro`)
- `app\` (Android `djlibandro`) · `desktop\` (`DJ Crate`) · `hub\` (`libcore_py` + DJ Hub Lite, dulu `dj-hub`) · `vdj-profile\` (profil VDJ/djay FLX4, dulu `rekorbox to virtual dj`) · `00_PUSAT_PANDUAN\` (panduan, PRD, kartu, spec, laporan).

## Larangan Keras (PRD §14 & §18C)
- Dilarang menghapus/menimpa data lagu atau data pengguna (app rilis `com.djlibandro` 1.770 lagu: JANGAN clear data/uninstall).
- Dilarang `fallbackToDestructiveMigration`; migrasi Room wajib eksplisit non-destruktif + tes migrasi.
- Dilarang menulis rahasia (password, API key, token, `keystore.properties`, `release.jks`, `license.dat`) ke kode/log/dokumen/git.
- Dilarang force-push; dilarang mengubah file milik Malik di `E:\MAIN\LIBRARY DJ`; dilarang SQLite di folder sinkron; dilarang menulis/menyinkron database VirtualDJ (`database.xml`); dilarang override destruktif mapper pabrik FLX4.
- Dilarang memakai salinan lama `C:\djlibandro` (arsip). Arsip lama hanya dipindah ke `C:\08_VIBECODE_PROJECT\_ARSIP\` atas izin Malik.
- Aturan produk: Dark mode only (Apple Music), tanpa BPM/Key, tanpa UI backup manual baru di `djlibandro`, UI Inggris / dokumen Indonesia, `.djcrate` v1 & `DJ Crate` 0.1.0 tidak dirusak, mode `dry-run` default di `hub\`.
- Target HP aktif: Poco X8 Pro (`-s 9XOJCIHAQGNBT8VW`, 120 Hz); Samsung J7 Prime pensiun.

## Disiplin Kerja & Penutup Sesi (PRD §14 Butir 8)
- Ambigu / fakta belum ada: STOP dan tanya Malik dengan bahasa sederhana. Bukti nyata sebelum klaim selesai.
- Sebelum menyatakan selesai, WAJIB:
  1. Perbarui `00_PUSAT_PANDUAN\kartu\*.md`, `CATATAN-SESI.md`, dan `ACUAN.md`/`CHANGELOG.md` komponen terkait.
  2. Jalankan `python 00_PUSAT_PANDUAN\build-konteks.py` (salin ke `E:\MAIN\LIBRARY DJ\_TOOLS\KONTEKS-AI.md` bila menyentuh `E:`).
  3. Jalankan `powershell -ExecutionPolicy Bypass -File "00_PUSAT_PANDUAN\cek-panduan.ps1"` (`EXIT 0`) dan lampirkan hasilnya.
  4. Commit lokal hanya file yang diubah (JANGAN sentuh `docs\uji\` untracked; JANGAN push tanpa izin).
