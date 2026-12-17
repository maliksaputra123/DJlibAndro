# 03 - Keputusan dan Aturan Lintas Aplikasi

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Dokumen ini mengumpulkan semua aturan permanen yang wajib dipatuhi lintas proyek Malik beserta sumber resminya.
2. Bagian 2 memuat Aturan Penutup Sesi yang wajib dijalankan setiap AI sebelum menyatakan tugas selesai.
3. Bagian 3 berisi USULAN teks tambahan untuk skill `semua` (belum diterapkan, menunggu persetujuan Malik).

---

## 1. Keputusan & Aturan Lintas Aplikasi

| No | Aturan / Keputusan | Berlaku Untuk | Sumber |
|---|---|---|---|
| 1 | **Dark mode saja (Apple Music dark)**, tanpa tema terang. | `djlibandro`, `DJ Crate` | `djlibandro/docs/KEPUTUSAN.md:15` (G5) |
| 2 | **Tanpa fitur analisis BPM dan Key** (keputusan permanen; kode Essentia sudah dihapus). | `djlibandro` | `djlibandro/ACUAN.md:19`, `KEPUTUSAN.md:25` |
| 3 | **Tanpa fitur backup/restore manual baru di UI aplikasi**; backup tingkat OS (Google Cloud Backup, `adb backup`) tetap aktif. | `djlibandro` | `djlibandro/docs/KEPUTUSAN.md:28,40` (Charter C36) |
| 4 | **Dilarang hapus data pengguna**: migrasi Room wajib eksplisit dan non-destruktif (dilarang `fallbackToDestructiveMigration`). | `djlibandro`, semua proyek data | `djlibandro/docs/KEPUTUSAN.md:30` |
| 5 | **Bahasa UI Inggris, Dokumentasi Indonesia** (santai dan sederhana). | `djlibandro` (dan dokumentasi semua proyek) | `djlibandro/docs/KEPUTUSAN.md:11` (G1) |
| 6 | **Pesan error ramah pengguna**, dilarang tampilkan stack trace atau kode mentah di UI. | `djlibandro`, `DJ Crate` | `djlibandro/docs/KEPUTUSAN.md:12` (G2) |
| 7 | **Target HP aktif = Poco X8 Pro** (`9XOJCIHAQGNBT8VW`, 120 Hz); Samsung J7 Prime resmi pensiun. | `djlibandro`, DJ Environment | `djlibandro/ACUAN.md:6` |
| 8 | **Tanpa rahasia di dokumen atau git**: dilarang menyalin password, token, API key, atau isi keystore. Catat lokasinya saja (`file:baris`). | Semua proyek | Aturan Wajib Inventaris 2026-12-17 & `rekorbox to virtual dj/scripts/Check-Secrets.ps1` |
| 9 | **Bukti sebelum klaim selesai**: setiap klaim lulus/selesai wajib disertai hasil tes/perintah nyata. | Semua proyek | Skill `semua` (`verification-before-completion`) |
| 10 | **Dilarang force-push** ke GitHub, dan jangan ubah kode/hapus folder di luar cakupan tugas. | Semua repo | Aturan kerja aman Malik |
| 11 | **Ambigu -> STOP dan tanya Malik** dengan bahasa non-teknis. Jangan menebak. | Semua proyek | Aturan Wajib Inventaris 2026-12-17 |
| 12 | **Pertahankan mapper pabrik DDJ-FLX4** di VirtualDJ (jangan override destruktif). | `rekorbox to virtual dj` | `rekorbox to virtual dj/docs/STATUS.md:26` |

---

## 2. ATURAN PENUTUP SESI (Permanen untuk Semua Agen AI)

Sebelum menyatakan tugas apa pun selesai di proyek Malik, setiap agen AI **WAJIB** melakukan 5 langkah berikut secara berurutan:

| Langkah | Kewajiban | Lokasi Target |
|---|---|---|
| 1 | Perbarui bagian `KONTEKS-AI.md` yang terpengaruh (versi, status, perangkat, keputusan, pekerjaan berjalan) dan ubah tanggal `Terakhir dicek`. | `C:\08_VIBECODE_PROJECT\djlibandro\00_PUSAT_PANDUAN\KONTEKS-AI.md` |
| 2 | Tambahkan 1 baris baru di tabel log sesi (tanggal, AI/alat, aplikasi, yang diubah, hasil tes, sisa kerja). | `C:\08_VIBECODE_PROJECT\djlibandro\00_PUSAT_PANDUAN\CATATAN-SESI.md` |
| 3 | Perbarui panduan aplikasi terkait (`02-APP-<nama>.md`) serta `ACUAN.md` dan `CHANGELOG.md` di dalam repo aplikasi yang disentuh. | `00_PUSAT_PANDUAN\02-APP-*.md` + repo terkait |
| 4 | Jalankan skrip cek hanya-baca `cek-panduan.ps1` dan lampirkan ringkasan hasilnya di laporan akhir ke Malik. | `C:\08_VIBECODE_PROJECT\djlibandro\00_PUSAT_PANDUAN\cek-panduan.ps1` |
| 5 | Catat path lengkapnya di `00-MULAI-DI-SINI.md` dan `KONTEKS-AI.md` apabila ada folder atau file penting baru yang dibuat. | `00_PUSAT_PANDUAN\` |

---

## 3. USULAN Teks Tambahan untuk Skill `semua` (BELUM DITERAPKAN)

> Catatan: Sesuai aturan, file skill `semua` (`C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\SKILL.md` dan `ROUTER.md`) **TIDAK diubah** pada sesi ini. Berikut adalah usulan teks yang bisa ditambahkan ke bagian `Gate` di `ROUTER.md` dan langkah `7` di `SKILL.md` setelah Malik menyetujuinya.

```markdown
## Session Closeout Gate (Malik's Pusat Panduan)
Before declaring any project task done (for code, config, release, or new folder/app):
1. Update affected sections and "Terakhir dicek" date in `C:\08_VIBECODE_PROJECT\djlibandro\00_PUSAT_PANDUAN\KONTEKS-AI.md`.
2. Append one row to `C:\08_VIBECODE_PROJECT\djlibandro\00_PUSAT_PANDUAN\CATATAN-SESI.md`.
3. Update the matching `02-APP-<nama>.md` plus the repo's own `ACUAN.md` / `CHANGELOG.md`.
4. Run `powershell -ExecutionPolicy Bypass -File "C:\08_VIBECODE_PROJECT\djlibandro\00_PUSAT_PANDUAN\cek-panduan.ps1"` and include its summary in the final reply.
5. Record any newly created important folder/file path in `00-MULAI-DI-SINI.md` and `KONTEKS-AI.md`.
```
