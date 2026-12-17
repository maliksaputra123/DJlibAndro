# Laporan Fase P7: Sumber SoundCloud & Dasbor

Terakhir dicek: 2026-12-17 (Claude, sesi P7)

Status: **P7 LULUS untuk semua uji nonfisik** (PC utama ⇄ Poco X8 Pro). Langkah yang butuh tangan Malik digabung ke **Checklist Tes Fisik Akhir** di bagian 5 (bersama FLX4, Y0, laptop kedua).

## 1. Yang dibangun

| Bagian | Isi | Lokasi |
|---|---|---|
| Tautan SoundCloud ↔ katalog | Perintah `link-sources` (default dry-run) + otomatis di watcher `watch --apply`. Mencocokkan slug judul di URL SoundCloud (`soundcloud.com/<pengunggah>/<judul>`) dengan artis/judul/nama file lagu aktif. Cocok hanya bila **tepat satu** lagu memenuhi (semua kata judul ada); bila ragu, nama pengunggah dipakai mempersempit; tetap ragu = tidak ditautkan. Hasil = event `source.linked` baru berisi `id` lagu. File lagu tidak disentuh. | `hub\libcore_py\sources.py`, `cli.py` |
| Data dasbor Hub | Perintah `dashboard` (hanya baca): antrean masuk (`_MASUK` per sumber + permintaan Soulseek tertunda), karantina & duplikat, status sinkron (Syncthing REST lokal, API key dibaca dari config dan tidak pernah dicetak), kesehatan HDD (ruang kosong, penanda `.djlib`, status volume Windows), 20 event terakhir, daftar perangkat, "stems siap X/Y", jumlah link SoundCloud yang sudah tertaut. | `hub\libcore_py\dashboard.py` |
| Tab "Library Hub" | DJ Crate **0.2.0**: item "Library Hub" di sidebar + kartu-kartu dasbor + tombol Refresh. `.djcrate` v1 dan semua fungsi 0.1.0 tetap (66 tes lulus). | `desktop\app\core\hub_bridge.py`, `desktop\web\*` |
| HP: lagu dari folder Download | Local Library menampilkan baris "N new songs in Downloads · Tap to add to library". Sekali ketuk = salin ke `FILE LAGU/_BARU` (nama S4, `track.added` sumber `browser`); file asli di Download **tidak dihapus**; file yang sudah ditangani tidak ditawarkan lagi. | `LocalLibraryRepository.kt`, `PrefsDownloadSeenStore.kt`, `LocalLibraryScreen.kt` |
| Perbaikan HP | (1) Link SoundCloud dari HP dulu ditulis `link_status: "unchecked"` (di luar enum spec S5) → kini `"unknown"`; Hub juga menormalkan event lama. (2) Impor file tanpa tag dulu bernama `Unknown Artist - import_<angka>` (nama file sementara) → kini memakai nama file asli. | `LocalLibraryRepository.kt` |
| Daftar perangkat | `_HUB\devices.json` kini juga berisi `poco_x8_pro` (role `peer`, valid terhadap `devices.schema.json`). | `E:\MAIN\LIBRARY DJ\_HUB\devices.json` |

Browser PC → `_MASUK\browser`: Hub sudah memproses folder ini sejak P2 (dan menunggu file selesai disalin; file `.crdownload` diabaikan). Pengaturan folder unduhan browser **tidak** diubah Claude karena memengaruhi semua unduhan Malik; langkahnya ada di checklist akhir.

## 2. Hasil uji otomatis

| Uji | Hasil |
|---|---|
| `hub` unit + spec | **26/26 OK** (5 tes baru P7) |
| DJ Crate | **66 OK**, 1 skipped (3 tes baru tab Hub) |
| Android `:app:testDebugUnitTest` + `:libcore:test` | **433/433 PASS** (2 tes baru: impor Download sekali saja + file asli tetap, `link_status` sesuai spec) |
| `assembleDebug` | OK, `djlibandro-v1.8.0-build31-debug.apk` dipasang ke Poco (`install -r`, data tidak dihapus; `com.djlibandro` rilis tidak disentuh) |

## 3. Uji ujung-ke-ujung (library asli, 2 nada uji FLAC 8 detik buatan Claude)

| Sumber | Jalur | Hasil |
|---|---|---|
| Browser PC | Nada uji ditaruh di `_MASUK\browser` → watcher | `FILE LAGU\_BARU\DJHub Test - P7 PC Browser.flac` + `track.added` (sumber `browser`) dalam < 20 dtk; tersinkron ke Poco; muncul di Local Library HP setelah Scan. |
| Download HP | Nada uji di `/sdcard/Download` → Local Library → ketuk baris Download (via adb) | `FILE LAGU/_BARU/DJHub Test - P7 Phone Download.flac` + `track.added` dari `poco_x8_pro`; tersinkron ke `E:`; **SHA-256 PC = sumber** (`1389aa0271f9335b…`). |
| SoundCloud | Link `https://soundcloud.com/djhub-test/p7-pc-browser` disimpan dari Add Track HP | Event HP (`link_status: unknown`) tersinkron → watcher Hub menulis `source.linked` ber-`id` lagu "P7 PC Browser" ±14 dtk kemudian. Dasbor: "1 of 1 matched to a song". |
| Dasbor | DJ Crate 0.2.0 → Library Hub | Semua kartu terisi data asli (bukti: `laporan\P7-library-hub-tab.jpg`). |

Pembersihan: kedua nada uji dipindah ke `_KARANTINA\dihapus\` dengan event `track.removed` (aturan S7, bisa dipulihkan); file uji di Download HP dihapus. `FILE LAGU\_BARU` kembali berisi 3 lagu Malik.

## 4. Temuan penting

1. **HDD `E:` ditandai Windows "Warning / Full Repair Needed"** (sistem file exFAT, biasanya karena dicabut tanpa eject aman). Disk fisik (Seagate Expansion) sehat. Lagu masih terbaca dan sinkron normal. Pemeriksaan baca-saja `chkdsk E:` butuh hak Administrator, jadi masuk checklist. Jangan perbaiki sebelum `backup-audio` terbaru terverifikasi. Dasbor sekarang menampilkan peringatan ini.
2. `_TOOLS\dj-hub-lite.exe` di HDD masih build P2 (sebelum `p1` hash, Soulseek, ekspor VDJ, P7). Harus dibangun ulang sebelum dipakai di laptop kedua.

## 5. Checklist Tes Fisik Akhir (gabungan, dikerjakan Malik di akhir proyek)

| No | Dari | Langkah | Hasil yang benar |
|---|---|---|---|
| 1 | P7 | Buka PowerShell **sebagai Administrator** → `chkdsk E:` (tanpa `/f`, hanya memeriksa) | Laporan tanpa error, atau daftar masalah. Bila ada masalah: jalankan `backup-audio` dulu, lalu baru `chkdsk E: /f` saat VirtualDJ/Syncthing/Hub ditutup. |
| 2 | P7 | Di browser PC (Chrome/Vivaldi) → Settings → Downloads → pilih **"Ask where to save each file"** (disarankan) atau ubah lokasi ke `E:\MAIN\LIBRARY DJ\_MASUK\browser` | Saat unduh lagu, simpan ke `_MASUK\browser`. |
| 3 | P7 | Unduh 1 lagu gratis (tombol "Free Download" resmi SoundCloud) ke `_MASUK\browser` | ≤ 30 dtk: pindah ke `FILE LAGU\_BARU`, muncul di DJ Crate → Library Hub (event `track.added`), lalu di HP (Local Library → Scan). |
| 4 | P7 | Di HP: buka link SoundCloud lagu itu → simpan link lewat Local Library → **+** → Save Link Event | Library Hub: "1 of 1 matched to a song" bertambah. |
| 5 | P7 | Di HP: unduh 1 lagu gratis lewat browser HP → buka Local Library | Muncul baris merah "1 new song in Downloads"; ketuk → lagu masuk; muncul di PC `FILE LAGU\_BARU`. |
| 6 | P6 | Colok **DDJ-FLX4** → VirtualDJ → tes Play/Cue, Jog, EQ, Stems Pad, Hot Cue, Loop, Beat Jump | Semua merespons sesuai `vdj-profile`, mapper pabrik tidak rusak. |
| 7 | P4 (Y0) | Malam hari: HP tidak dicas-paksa, Wi-Fi nyala, layar mati; taruh ±1 GB lagu baru di library PC | Pagi: Syncthing-Fork di HP "Up to Date", Library Hub → Sync "Up to date" + Poco terakhir terlihat semalam. |
| 8 | P4/P6 (Y1) | Laptop kedua: patok huruf drive HDD ke `E:` (Disk Management) → jalankan Hub/Syncthing portabel dari `_TOOLS` (setelah dibangun ulang) → buka VirtualDJ | Lagu, MyTag (Genre/Comment) dan crate `_CRATES` tampil; event sinkron ke HP. |

## 6. Saran pengembangan (untuk diputuskan Malik)

1. **Rapikan HDD**: selalu "Stop Syncthing" + eject aman; setelah backup, perbaiki tanda "Full Repair Needed" (checklist no 1).
2. **Bangun ulang paket portabel `_TOOLS\dj-hub-lite`** dari kode terbaru (wajib sebelum laptop kedua).
3. **Impor Download otomatis di latar belakang** (tanpa perlu membuka Local Library), misalnya cek tiap 15 menit.
4. **Tombol "Find on Soulseek"** di kartu SoundCloud yang belum tertaut, agar lagu yang link-nya mati langsung dicari.
5. **Dasbor yang sama di HP** (baca event dari folder sinkron), supaya status library terlihat tanpa PC.
6. **Backup otomatis mingguan** (`backup-audio` lewat Task Scheduler) + tampil "backup terakhir" di dasbor.
7. Samakan nomor versi `hub` (`__init__`/`pyproject` masih 0.1.0, CHANGELOG sudah 0.3.0).
