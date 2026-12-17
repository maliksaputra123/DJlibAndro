# AGENTS.md - Aturan Agen untuk `djlibandro` (+ `desktop/` DJ Crate)

## Baca Dulu (Berurutan)
1. `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\KONTEKS-AI.md` (konteks tunggal semua proyek)
2. `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\PRD\dj-environment-prd.md` (PRD v2.0 FINAL)
3. `ACUAN.md` dan `docs\KEPUTUSAN.md` di repo ini (`desktop\ACUAN.md` jika menyentuh DJ Crate)

## Larangan Keras (PRD §14 & §18C)
- Dilarang menghapus/menimpa data lagu atau data pengguna (app rilis `com.djlibandro` berisi 1.770 lagu asli: JANGAN clear data/uninstall).
- Dilarang `fallbackToDestructiveMigration`; migrasi Room wajib eksplisit non-destruktif + tes migrasi.
- Dilarang menulis rahasia (password, API key, token, isi `keystore.properties`, `release.jks`) ke kode, log, dokumen, atau git.
- Dilarang force-push ke GitHub; dilarang mengubah folder buatan Malik di `E:\LIBRARY DJ`; dilarang menaruh SQLite di folder yang disinkron.
- Dilarang memakai salinan lama `C:\djlibandro` (arsip); kerja hanya di `C:\08_VIBECODE_PROJECT\djlibandro`.
- Aturan produk terkunci: Dark mode only (Apple Music), tanpa BPM/Key, tanpa UI backup/restore manual baru, UI Inggris / dokumen Indonesia, `.djcrate` v1 & `DJ Crate` 0.1.0 tidak dirusak.
- Target HP aktif: Poco X8 Pro (`-s 9XOJCIHAQGNBT8VW`, 120 Hz); Samsung J7 Prime pensiun.

## Disiplin Kerja & Penutup Sesi (PRD §14 Butir 8)
- Ambigu atau fakta belum ada: STOP dan tanya Malik dengan bahasa Indonesia sederhana. Jangan menebak.
- Bukti sebelum klaim selesai: lampirkan hasil nyata perintah/tes (`.\gradlew.bat testDebugUnitTest`, `py -3.14 -m unittest discover -s tests`).
- Sebelum menyatakan selesai, WAJIB:
  1. Perbarui `kartu\djlibandro.md` / `kartu\dj-crate.md` bila berubah, lalu jalankan `python build-konteks.py` di `00_PUSAT_PANDUAN`.
  2. Tambah 1 baris di `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\CATATAN-SESI.md`.
  3. Perbarui `02-APP-djlibandro.md` / `02-APP-dj-crate.md` serta `ACUAN.md` dan `CHANGELOG.md` repo ini.
  4. Jalankan `powershell -ExecutionPolicy Bypass -File "C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\cek-panduan.ps1"` dan lampirkan hasilnya.
  5. Catat path baru di `00-MULAI-DI-SINI.md` bila ada folder/file penting baru.
