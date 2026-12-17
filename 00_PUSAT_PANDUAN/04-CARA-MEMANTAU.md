# 04 - Cara Memantau Proyek (Checklist Rutin Malik)

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Panduan ini berisi langkah sederhana untuk mengecek kesehatan semua aplikasi Malik tiap minggu atau sebelum rilis.
2. Semua perintah di sini bersifat hanya-baca (aman, tidak mengubah kode atau data).
3. Kalau muncul tanda bahaya di tabel bawah, jangan lanjut rilis sebelum diperiksa.

---

## Checklist Mingguan (Cukup 2 Menit)

| No | Tugas | Perintah PowerShell (Salin & Tempel) | Cara Membaca Hasil |
|---|---|---|---|
| 1 | Cek kecocokan Pusat Panduan dengan kondisi PC | `powershell -ExecutionPolicy Bypass -File "C:\08_VIBECODE_PROJECT\djlibandro\00_PUSAT_PANDUAN\cek-panduan.ps1"` | Semua baris idealnya `OK`. Kalau ada `BASI` (lebih dari 14 hari) atau `HILANG`, perlu diperbarui. |
| 2 | Cek kondisi git `djlibandro` | `git -C "C:\08_VIBECODE_PROJECT\djlibandro" status -sb` | Baris pertama harus `## main...origin/main` tanpa `[ahead ...]` atau `[behind ...]` bila sudah rapi. |
| 3 | Cek kondisi git `rekorbox to virtual dj` | `git -C "C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile" status -sb` | Sama: `## main...origin/main`. File untracked di `tests/results/` wajar tapi perlu dibersihkan bila tidak perlu. |
| 3b | Cek keutuhan library DJ + backup + sinkron (HDD tercolok) | `powershell -ExecutionPolicy Bypass -File "C:\08_VIBECODE_PROJECT\djlibandro\hub\scripts\cek-mingguan.ps1"` | Akhir: `SEMUA OK`. Bila ada `PERHATIAN`, lihat [PANDUAN-HARIAN.md](PANDUAN-HARIAN.md) bagian 4. |
| 4 | Cek apakah backup keystore masih aman | `Test-Path "C:\backup\keystore\release.jks"` | Harus keluar `True`. |

---

## Checklist Sebelum Rilis Aplikasi

| Aplikasi | Yang Harus Dicek | Perintah / Sumber |
|---|---|---|
| `djlibandro` | Unit test Android lulus 100%, versi di `app/build.gradle.kts` naik, `CHANGELOG.md` dan `ACUAN.md` diperbarui, `apksigner` valid, tidak ada rahasia di APK. | Lihat bagian Cara Build & Test di [02-APP-djlibandro.md](02-APP-djlibandro.md). |
| `DJ Crate` | Unit test Python `desktop/tests` lulus, versi di `desktop/app/__init__.py` sesuai `desktop/README.md`, `DJCrate.exe` jalan tanpa error. | Lihat [02-APP-dj-crate.md](02-APP-dj-crate.md). |
| `rekorbox to virtual dj` | `Check-Secrets.ps1` lulus 0 temuan, `tests/run_all.py` 0 FAIL, backup folder VirtualDJ tersedia sebelum import. | Lihat [02-APP-rekorbox-to-vdj.md](02-APP-rekorbox-to-vdj.md). |
| Semua aplikasi | Jalankan Aturan Penutup Sesi (5 langkah) di [03-KEPUTUSAN-DAN-ATURAN.md](03-KEPUTUSAN-DAN-ATURAN.md). | Jalankan `cek-panduan.ps1`. |

---

## Tanda Bahaya (Red Flags)

| Tanda Bahaya | Artinya | Tindakan Aman |
|---|---|---|
| `cek-panduan.ps1` mencetak `BEDA_VERSI` | Versi di `KONTEKS-AI.md` tidak sama dengan versi di kode asli. | Jangan kirim `KONTEKS-AI.md` ke AI lain sebelum angkanya disamakan. |
| `cek-panduan.ps1` mencetak `HILANG` pada folder aktif | Folder proyek pindah atau drive terlepas. | Cek kabel/drive dulu; jangan buat ulang folder sembarangan. |
| `git status` menampilkan `keystore.properties` atau `release.jks` sebagai untracked/modified yang mau di-commit | Bahaya kebocoran kunci rilis APK ke GitHub! | STOP! Pastikan kedua file itu tetap diabaikan `.gitignore`, JANGAN pernah di-commit. |
| `git status` menampilkan `[behind N]` | Repo di GitHub lebih baru dari PC. | Tarik perubahan dulu (`git pull`) sebelum mengedit, jangan force-push. |
| Tanggal `Terakhir dicek` > 14 hari | Catatan panduan mulai basi. | Jalankan sesi cek singkat bersama AI untuk memperbarui `KONTEKS-AI.md`. |
