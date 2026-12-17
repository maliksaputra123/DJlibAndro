# 02 - Panduan Alat: Skill `semua` (Master Skill Antigravity)

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Master skill global Antigravity milik Malik yang menyatukan 11 modul skill (gaya bahasa ringkas, disiplin proses, anti-AI-slop, dan desain UI) dalam satu perintah `/boost /semua <tugas>`.
2. Terpasang secara global di `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua`, dengan file prompt pembuatannya diarsipkan di `djlibandro\docs\arsip\prompt\MASTER_SKILL_PROMPT.md`.
3. Dibangun pada `2026-11-10`, aktif dipakai, dan pada sesi ini **TIDAK diubah** (usulan tambahan Aturan Penutup Sesi dicatat terpisah menunggu persetujuan Malik).

---

## Ringkasan Fakta Utama

| Bidang | Fakta Terverifikasi | Sumber |
|---|---|---|
| Tujuan | Menjadi router induk satu panggilan (`/semua`) yang memuat dan mengatur urutan 11 modul skill serta menyelesaikan konflik antar skill secara otomatis (aturan proyek selalu menang di atas skill). | `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\SKILL.md:1-24`, `CONFLICTS.md:7` |
| Path lengkap | `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua` (arsip prompt pembangun: `C:\08_VIBECODE_PROJECT\djlibandro\docs\arsip\prompt\MASTER_SKILL_PROMPT.md`). | Scan disk 2026-12-17 |
| Bahasa / teknologi | Markdown (`SKILL.md`, `ROUTER.md`, `CONFLICTS.md`, `PATHS.md`, `MODULES.lock.md`) + salinan verbatim 11 modul di `modules/` dan lisensi di `licenses/`. | `SKILL.md:9,24`, `MODULES.lock.md:1-30` |
| Versi sekarang | Build `2026-11-10` (11 modul: 4 lokal + 7 remote GitHub). | `MODULES.lock.md:3,11-26` |
| Repo GitHub + branch | Tidak ada repo git sendiri (terpasang lokal di folder global Antigravity). | Scan `.git` 2026-12-17 |
| Kondisi git | Tidak berlaku (bukan repo git). | Scan `.git` 2026-12-17 |
| Status | **Aktif** (dipakai global di Antigravity saat Malik mengetik `/semua` atau `/boost /semua`). | `SKILL.md:3,12` |

---

## Daftar 11 Modul di Dalam Skill `semua`

Sumber: `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\MODULES.lock.md:11-26`.

| Asal | Modul | Peran Singkat |
|---|---|---|
| Lokal (4) | `caveman`, `ponytail`, `ui-ux-pro-max`, `superpowers` (15 sub-skill) | Bahasa ringkas hemat token, solusi kode minimalis + cek runnable, desain UI, disiplin proses & verifikasi. |
| Remote GitHub (7) | `no-ai-slop`, `taste-skill`, `anti-slop` (6 skill), `impeccable`, `humanizer`, `stop-slop`, `avoid-ai-writing` | Menyaring pola tulisan & UI ala AI agar terasa alami, jujur, dan terverifikasi. |

---

## Cara Pakai, Catatan Usang, dan Usulan Perubahan

| Aspek | Detail | Sumber |
|---|---|---|
| Cara memanggil | Malik mengetik `/boost /semua <tugas>` di chat baru Antigravity. Untuk mematikan: `/semua off` atau `stop semua`. | `SKILL.md:3,22` |
| Catatan usang yang ditemukan | `MODULES.lock.md:11-14,29` dan `MASTER_SKILL_PROMPT.md:4` masih menunjuk path lama `D:\08_VIBECODE_PROJECT\djlibandro\...` (sekarang di `C:\08_VIBECODE_PROJECT\djlibandro\...`). | [05-DOKUMEN-USANG.md](05-DOKUMEN-USANG.md) |
| Usulan perubahan (BELUM diterapkan) | Menambahkan **Aturan Penutup Sesi** (update `KONTEKS-AI.md`, `CATATAN-SESI.md`, `02-APP-*.md`, jalankan `cek-panduan.ps1`) ke `ROUTER.md` dan `SKILL.md` agar otomatis berlaku di semua proyek. Lihat teks lengkapnya di [03-KEPUTUSAN-DAN-ATURAN.md](03-KEPUTUSAN-DAN-ATURAN.md). | LANGKAH 6 (menunggu persetujuan Malik) |
