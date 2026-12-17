# 05 - Daftar Dokumen Usang & Saling Bertentangan

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Dokumen ini mencatat semua file dokumentasi di repo Malik yang isinya sudah usang atau bertentangan dengan kondisi sekarang.
2. Drive `D:` (SSD) sudah dijual, sehingga seluruh rujukan path `D:\08_VIBECODE_PROJECT\...` kini bersifat sejarah/mati.
3. Sesuai aturan hanya-baca, tidak ada satu pun file di bawah ini yang diubah diam-diam; perbaikan baru dilakukan setelah Malik menyetujui.

---

## Daftar Temuan Dokumen Usang / Bertentangan

| No | File & Lokasi | Masalah yang Ditemukan | Bukti | Saran Perbaikan (Belum Dikerjakan) |
|---|---|---|---|---|
| 1 | `C:\08_VIBECODE_PROJECT\djlibandro\ACUAN.md` (baris 4 vs baris 19) | Baris 4 masih menulis *"library DJ dengan metadata BPM/key"*, padahal baris 19 menyatakan *"BPM & Key Analisis: Ditiadakan (keputusan permanen)"*. Selain itu ada 24 kemunculan `D:\08_VIBECODE_PROJECT` (SSD sudah dijual) dan 24 sebutan `J7 Prime`. | `ACUAN.md:4`, `ACUAN.md:19`, scan regex 2026-12-17 | Ubah ringkasan baris 4 agar tidak menyebut BPM/key; rapikan path `D:\` ke `C:\` dan tandai bagian J7 lama sebagai arsip historis. |
| 2 | `C:\08_VIBECODE_PROJECT\djlibandro\docs\RISIKO.md` (baris 23) | Masih memasukkan `RSK-03` untuk Samsung Galaxy J7 Prime sebagai risiko aktif dengan status `PENDING-PHY`, padahal J7 Prime sudah resmi pensiun di `ACUAN.md:6`. | `RISIKO.md:23` vs `ACUAN.md:6` | Tutup `RSK-03` dengan status `RETIRED (J7 Prime pensiun)` dan tambah catatan target aktif Poco X8 Pro. |
| 3 | `C:\08_VIBECODE_PROJECT\djlibandro\docs\KEPUTUSAN-MENUNGGU.md` (baris 16-18) | `KM-03`, `KM-04`, dan `KM-05` masih menanyakan/menunggu uji fisik pada `PHY-J7` (Samsung J7 Prime / Exynos 7870). | `KEPUTUSAN-MENUNGGU.md:16-18` | Tandai `KM-04` dan `KM-05` sebagai `OBSOLETE (J7 pensiun)` dan perbarui `KM-03` ke Poco X8 Pro (backup keystore sendiri sudah ada di `C:\backup\keystore\`). |
| 4 | `C:\08_VIBECODE_PROJECT\djlibandro\PRD.md`, `PRODUCT.md`, `DESIGN.md`, `README.md`, `RENCANA_FITUR_BARU.md` | Masih menyimpan banyak referensi lama: `PRD.md` (24x J7, 33x BPM), `PRODUCT.md` (1x J7, 2x BPM), `DESIGN.md` (1x J7), `README.md` (2x J7), `RENCANA_FITUR_BARU.md` (5x `D:\08_VIBECODE_PROJECT`, 6x BPM). | Scan regex 2026-12-17 | Beri catatan header *"Arsip spesifikasi awal"* pada `PRD.md` dan `RENCANA_FITUR_BARU.md`; perbarui `README.md` dan `DESIGN.md` agar sesuai Poco X8 Pro. |
| 5 | `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\MODULES.lock.md` & `djlibandro\docs\arsip\prompt\MASTER_SKILL_PROMPT.md` | Masih mencatat path lama `D:\08_VIBECODE_PROJECT\djlibandro\...` (SSD `D:` sudah dijual; repo sekarang di `C:\08_VIBECODE_PROJECT\djlibandro\...`). | `MODULES.lock.md:11-14,29`, `MASTER_SKILL_PROMPT.md:4` | Biarkan arsip prompt apa adanya (historis), atau beri catatan lokasi baru saat update skill `semua` berikutnya. |
| 6 | `C:\08_VIBECODE_PROJECT\rekorbox to virtual dj\README.md` (baris 24) | Contoh perintah `git clone` memakai `D:\vdj-rekordbox-profile` sementara drive `D:` sudah dijual. | `README.md:24` | Boleh diubah ke `C:\08_VIBECODE_PROJECT\...` bila ingin seragam. |
| 7 | `C:\Users\BAJAK-LAUT\Desktop\djlib_kirim_20261031-2031` (+ `.zip`, 3,54 MB) | Nama folder `djlib_kirim` mudah disangka sebagai web app `DJLib`, padahal isinya sudah diverifikasi 100% adalah snapshot `djlibandro` v1.6.0 (1.689 entri: `src/app/build.gradle.kts`, `src/desktop/`). | Scan isi zip & `git/log.txt:1` 2026-12-17 | Pindahkan ke `C:\backup\` dan beri nama jelas `arsip_djlibandro_v1.6.0_20261031` jika Malik setuju. |
| 8 | 3 Shortcut mati di Desktop (`main - Shortcut.lnk`, `paddeck - Shortcut.lnk`, `Novation Launchpad Controller.lnk`) | Ketiganya menunjuk ke SSD drive `D:\08_VIBECODE_PROJECT\...` yang sudah dijual. | Scan shortcut WScript.Shell & konfirmasi Malik 2026-12-17 | Hapus shortcut mati (`main`, `Novation Launchpad Controller`); untuk `paddeck`, arahkan ulang setelah `maliksaputra123/PadDeck` di-clone dan di-build ulang di `C:\`. |
| 9 | `E:\paddeck_0.1.0_x64-setup.exe` | Installer PadDeck versi lama `0.1.0`, sedangkan kode sumber terbaru di GitHub `maliksaputra123/PadDeck` sudah versi `2.0.0` (2026-10-16). | `gh api .../paddeck/package.json` vs `E:\` 2026-12-17 | Jangan pakai installer `0.1.0` untuk pemulihan; bangun dari repo GitHub `v2.0.0` atau arsipkan installer lama. |
