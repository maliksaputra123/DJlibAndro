# 02 - Panduan Aplikasi: `PadDeck`

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Aplikasi desktop (Tauri/React) untuk mengendalikan Novation Launchpad Mini MK1 (alternatif terjangkau Stream Deck). Kode lokal di SSD drive `D:` hilang karena SSD dijual.
2. **KABAR BAIK (Pencarian 2026-12-17):** Salinan **kode sumber penuh versi `2.0.0`** ditemukan utuh di repo GitHub privat `maliksaputra123/PadDeck` (`main`, push terakhir `2026-10-16`, ukuran `4.490 KB`).
3. Di PC ini juga masih utuh data profil aktif AppData, cache ikon, backup profil Desktop, serta installer lama `v0.1.0` di `E:\`, sehingga sangat siap dipulihkan via `git clone` setelah Malik setuju.

---

## Ringkasan Fakta Utama

| Bidang | Fakta Terverifikasi | Sumber |
|---|---|---|
| Tujuan | Aplikasi desktop (Tauri + React) untuk menjadikan Novation Launchpad Mini MK1 sebagai pengontrol pintasan (alternatif Stream Deck). | Deskripsi GitHub `maliksaputra123/PadDeck` & daftar Malik |
| Path lengkap | **Kode lokal di `D:` hilang (SSD dijual).** Path sejarah dari shortcut: `D:\08_VIBECODE_PROJECT\launchpad v2\paddeck\src-tauri\target\build-main\paddeck.exe`. **Salinan penuh ada di GitHub privat.** | Konfirmasi Malik, shortcut Desktop, `gh repo list` 2026-12-17 |
| Bahasa / teknologi | Tauri 2 (Rust) + React + TypeScript + Vite. | `gh api repos/maliksaputra123/PadDeck/contents` & branches |
| Versi sekarang | **`2.0.0`** di GitHub (`paddeck/package.json`), sedangkan installer lokal di `E:\` adalah versi lama `0.1.0`. | `gh api .../paddeck/package.json` & `E:\paddeck_0.1.0_x64-setup.exe` |
| Repo GitHub + branch | `https://github.com/maliksaputra123/PadDeck` (**PRIVATE**, branch utama `main`, 15 branch total, push terakhir `2026-10-16T16:16:00Z`, ukuran `4.490 KB`). | `gh repo list maliksaputra123` 2026-12-17 |
| Kondisi git lokal | Belum di-clone ke `C:\08_VIBECODE_PROJECT\` (menunggu persetujuan Malik). | Pencarian salinan 2026-12-17 |
| Status | **Kode asli di `D:` hilang (SSD dijual), salinan penuh v2.0.0 ditemukan di GitHub privat (siap dipulihkan).** | Pencarian salinan 2026-12-17 |

---

## 3 Commit Terakhir di GitHub (`maliksaputra123/PadDeck`, branch `main`)

| Hash | Tanggal (UTC) | Pesan Commit |
|---|---|---|
| `d4b25e3` | 2026-10-10 | `merge: v2.0.0 final hardening` |
| `0fb899c` | 2026-10-10 | `docs(changelog): [DOC-12] record v2.0.0 build checksums` |
| `9173dcc` | 2026-10-10 | `docs(changelog): [DOC-11] record v2.0.0 hardening and release preparation` |

---

## Aset Lokal & Bukti Sejarah yang Masih Ada di PC Ini

| Lokasi di PC | Tanggal | Isi yang Diverifikasi | Catatan |
|---|---|---|---|
| `E:\paddeck_0.1.0_x64-setup.exe` | BELUM DICEK | Installer Windows x64 PadDeck versi lama `0.1.0`. | Versi di GitHub jauh lebih baru (`2.0.0`). |
| `C:\Users\BAJAK-LAUT\AppData\Roaming\com.bajak-laut.paddeck` | Aktif | `.window-state.json`, `app-cache.json`, `settings.json`, folder `profiles/`. | Pengaturan dan profil aktif PadDeck masih utuh. |
| `C:\Users\BAJAK-LAUT\AppData\Local\com.bajak-laut.paddeck` | Aktif | 20+ file gambar ikon/cache `.png`. | Cache aset visual PadDeck. |
| `C:\Users\BAJAK-LAUT\Desktop\paddeck-profiles-backup-20260930-1634` | 2026-09-30 | 12 file `.json` / `.bak` backup profil. | Cadangan profil Launchpad. |
| `C:\Users\BAJAK-LAUT\.gemini\antigravity\brain\088bbe98-24ab-4cb1-91c4-7feb17cf87de\changelog_update.md` | 2026-09-25 | Ringkasan update besar Launchpad Controller v2.0 (8,5 KB). | Dokumen riwayat versi sebelumnya. |
| `C:\Users\BAJAK-LAUT\.gemini\antigravity\brain\42515b2b-3434-4d98-869b-8cf9644fae94\prompt_draft.md` | 2026-09-25 | Draf prompt audit dan optimasi performa Novation Launchpad Controller. | Dokumen riwayat. |
| `C:\Users\BAJAK-LAUT\Desktop\paddeck - Shortcut.lnk` & `Novation Launchpad Controller.lnk` | Lama | Shortcut ke `D:\08_VIBECODE_PROJECT\launchpad v2\paddeck\...` dan `D:\08_VIBECODE_PROJECT\launchpad\launch.vbs`. | Bukti sejarah; target mati karena SSD `D:` dijual. |
| `C:\Users\BAJAK-LAUT\Documents\ChatGPT\launchpad` | Lama | Folder `.git` kosong tanpa commit dan tanpa remote. | Sisa percobaan lama. |

---

## Rekomendasi

- **Pulihkan** dengan `git clone https://github.com/maliksaputra123/PadDeck.git "C:\08_VIBECODE_PROJECT\paddeck"` setelah Malik menyetujui, lalu perbarui shortcut Desktop agar tidak lagi menunjuk ke drive `D:`.
