# AGENTS.md - Aturan Agen untuk `rekorbox to virtual dj` (+ `djay/`)

## Baca Dulu (Berurutan)
1. `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\KONTEKS-AI.md` (konteks tunggal semua proyek)
2. `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\PRD\dj-environment-prd.md` (PRD v2.0 FINAL)
3. `README.md`, `profile.json`, dan `docs\STATUS.md` di repo ini

## Larangan Keras (PRD §14 & §18C)
- Dilarang mengubah nama folder repo ini (`rekorbox to virtual dj`).
- Dilarang merusak profil `rekorbox to virtual dj` atau melakukan override destruktif pada mapper pabrik `DDJ-FLX4` (`PIFLX4`).
- Dilarang menulis langsung ke database internal VirtualDJ (`database.xml`) atau menyinkronkannya (PRD U11).
- Dilarang menulis rahasia (`license.dat`, token Network Control, password) ke dokumen atau git; selalu jalankan `.\scripts\Check-Secrets.ps1`.
- Dilarang force-push ke GitHub; dilarang menghapus/memindah file atau folder buatan Malik di `E:\LIBRARY DJ`.
- Dilarang memakai salinan lama `C:\djlibandro`.

## Disiplin Kerja & Penutup Sesi (PRD §14 Butir 8)
- Ambigu atau fakta belum ada: STOP dan tanya Malik dengan bahasa Indonesia sederhana. Jangan menebak.
- Bukti sebelum klaim selesai: lampirkan hasil nyata perintah/tes (`python tests\run_all.py`, `.\scripts\Check-Secrets.ps1`).
- Sebelum menyatakan selesai, WAJIB:
  1. Perbarui `kartu\rekorbox-to-vdj.md` bila berubah, lalu jalankan `python build-konteks.py` di `00_PUSAT_PANDUAN`.
  2. Tambah 1 baris di `C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\CATATAN-SESI.md`.
  3. Perbarui `02-APP-rekorbox-to-vdj.md` serta `docs\STATUS.md` / `docs\CHANGES.md` repo ini.
  4. Jalankan `powershell -ExecutionPolicy Bypass -File "C:\08_VIBECODE_PROJECT\00_PUSAT_PANDUAN\cek-panduan.ps1"` dan lampirkan hasilnya.
  5. Catat path baru di `00-MULAI-DI-SINI.md` bila ada folder/file penting baru.
