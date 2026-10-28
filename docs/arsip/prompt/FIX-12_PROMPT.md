# FIX 12 — Uji lapangan otomatis lewat adb (tanpa perubahan kode)

> **Dasar:** build 15 (1.2.0), repo di commit terakhir FIX 11. `applicationId = com.djlibandro`, Activity `.MainActivity`, tab bawah `Inbox`, `Queue`, `Library`. Tidak ada `testTag`; elemen dicari lewat teks atau `content-desc` dari `uiautomator dump` (ikon: `Sources`, `Search`, `Sort`, `Date Filter`, `Manage Crates`, `New Crate`, `Next`, `Previous`, `Download`, `Back to top`, `Delete Source`; tombol teks: `Add`, `Resolve`, `Copy last crash log`; snackbar: "Moved to Queue/Library/Inbox"). **Saya tidak menjalankan apa pun di sini**; semua klaim di bawah adalah rencana uji, bukan hasil.
>
> **FIX 12 tidak mengubah kode, tidak menaikkan versi, tidak membangun ulang APK, tidak mengubah isi repo.** Semua skrip dan hasil disimpan di `D:\08_VIBECODE_PROJECT\_uji_adb\<tanggal>\` (di luar repo). Agent **menjalankan, mengumpulkan bukti, dan melapor**; tidak memperbaiki apa pun.

## ISIAN MALIK (wajib diisi sebelum agent berjalan)

Agent membaca blok ini. **Isian kosong = uji yang bergantung padanya dilewati dan ditulis "DILEWATI: isian kosong". Agent dilarang menebak.**

| # | Isian | Dibutuhkan oleh | Jawaban Malik |
|---|---|---|---|
| I1 | URL akun uji A | Uji 2, 18, 19 | `https://soundcloud.com/officialmonomusic/sets/mono-usb-001` (playlist) |
| I2 | URL akun uji B dan C | Uji 12, 13, 14, 18 | B: `https://soundcloud.com/user-782639107/likes`  C: `https://soundcloud.com/egnevermusic/likes` |
| I3 | Saya sudah mencadangkan data | Semua uji yang mengubah data | **TIDAK.** Agent menjalankan `adb backup` di P0 dan Malik menyetujuinya di layar HP |
| I4 | HP terhubung internet lewat | Uji 2, 3, 5, 14 | **WI-FI** (agent mematikan juga data seluler saat uji offline, lalu mengembalikannya) |
| I5 | Kunci layar dimatikan sementara | Uji 0, 10, 11 | **YA** (Malik mematikannya sendiri sebelum agent mulai; agent hanya memverifikasi) |
| I6 | Jumlah awal | Uji 1 | Inbox **1704**, Queue **0**, Library **0**; jumlah crate **tidak diisi** (agent membaca dan mencatat, tidak membandingkan) |
| I7 | Crate dengan nama > 40 huruf | Uji 22 (rename) | **Tidak ada** (bagian rename dilewati) |
| I8 | Batas waktu total uji | Semua | **Bebas sampai semua uji selesai** (batas per uji di bawah tetap berlaku) |
| I9 | Setuju mengisi Library 90 lagu untuk menguji Paging Library. **Efek samping:** tiap pemindahan Inbox → Queue lewat tombol link **membuka browser** (rancangan aplikasi), jadi ±90 halaman web terbuka (tab Chrome/Samsung Internet menumpuk; agent tidak berinteraksi dengan halamannya). Tulis YA atau TIDAK | P1b (Uji 16L, 17L) | **YA** (Malik setuju browser terbuka ±90×) |
| I10 | Setelah uji, lagu Library dikembalikan ke Inbox (KEMBALIKAN) atau dibiarkan di Library (BIARKAN). Kosong = KEMBALIKAN | P1b, P3 | **KEMBALIKAN** |

## Akibat isian di atas (sudah diputuskan, bukan asumsi)

| Isian | Akibat pada uji |
|---|---|
| Library 0 dan Queue 0 | Uji Library bergantung pada **I9**: bila YA, P1b mengisi Library 90 lagu lalu menguji; bila kosong atau TIDAK, **Uji 16L dan 17L "DILEWATI"**. Paging selalu diuji juga di **Inbox (1704 lagu)**. Uji 7 dan 11 membutuhkan Queue: agent boleh memindahkan **maksimal 3 lagu** Inbox ke Queue (ketuk link di dropdown `DOWNLOAD LINKS` atau `Download` di pemutar; **browser akan terbuka**, agent kembali dengan `am start -n com.djlibandro/.MainActivity`) dan **wajib mengembalikannya** ke Inbox lewat `Not done` di P3 |
| Playlist A, likes B dan C | Ukuran akun **belum diketahui**. Bila scan akun A, B, atau C belum selesai setelah **15 menit**, ketuk `Delete Source` untuk akun itu, tulis "GAGAL: akun terlalu besar", lanjut uji berikutnya |
| Inbox sudah 1704 | Uji 1 dijalankan **pertama**, sebelum akun uji ditambahkan. Selesai uji, **seluruh akun uji (A, B, C) dihapus** supaya lagu uji yang khusus dari akun itu hilang dari Inbox; selisih total terhadap 1704 dilaporkan |
| Wi-Fi + data seluler | Offline = `svc wifi disable` **dan** `svc data disable`. Keadaan awal dicatat (`settings get global mobile_data`) dan dipulihkan persis |

## Aturan keselamatan (tidak boleh dilanggar)

- **Dilarang:** `adb uninstall`, `pm clear`, `pm uninstall`, memasang APK lain (termasuk build 14), `run-as`, `rm` di luar `/sdcard/uji_*`, menghapus crate atau sumber **selain** yang dibuat atau diisi di I1–I2. Semua crate uji berawalan `UJI_`.
- **Browser terbuka karena rancangan aplikasi:** hanya saat memindahkan lagu ke Queue (Uji 7, 11, P1b). Agent **tidak berinteraksi** dengan halaman web (tanpa ketuk, tanpa isi form, tanpa unduh) dan langsung kembali ke aplikasi. Boleh `am force-stop` paket browser untuk menghentikan muatan; **dilarang** menonaktifkan atau menghapus paket browser.
- Setiap perubahan pengaturan HP **wajib dikembalikan** di akhir (dan setelah tiap uji yang mengubahnya): Wi-Fi dan data menyala, `font_scale` kembali `1.0`, `stay_on_while_plugged_in` kembali `0`.
- Bila aplikasi crash: hentikan uji itu, simpan `adb logcat -d -b crash`, lanjut ke uji berikutnya. **Jangan memperbaiki.**
- Batas 5 menit per uji (kecuali Uji 10 dan 17); lewat batas = "GAGAL: waktu habis" dengan bukti terakhir.
- Dilarang klaim "mulus", "tidak berkedip", "terdengar", "terasa" tanpa penilaian Malik. Yang tidak bisa dinilai mesin ditandai **PERLU MALIK**.
- Koordinat tap tetap dilarang, kecuali swipe gulir. Ketuk lewat pusat `bounds` node hasil `uiautomator dump`. Bila node tidak ditemukan: "GAGAL: elemen tidak ditemukan" dengan dump terlampir.
- Tanpa asumsi: bila perintah gagal atau hasil berbeda dari harapan, tempel keluaran nyata dan berhenti di uji itu.

## PROMPT

### P0 — Persiapan (tanpa mengubah aplikasi)

1. `adb devices` dengan jalur penuh yang sudah terbukti di FIX 11: `C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe devices`. Status harus `device`; `unauthorized` atau kosong: berhenti dan lapor.
2. Catat: `getprop ro.product.model`, `getprop ro.build.version.release`, `wm size`, `dumpsys package com.djlibandro | findstr versionName versionCode` (harus `1.2.0` dan `15`; bila beda, berhenti).
3. `settings put global stay_on_while_plugged_in 3`; `logcat -c`; buat folder hasil.
4. Tulis dua fungsi bantu PowerShell di folder uji (bukan di repo): `Get-UiNode` (dump `uiautomator dump /sdcard/uji_ui.xml`, `pull`, cari node menurut `text`/`content-desc`, kembalikan pusat `bounds`) dan `Tap-Node`. Screenshot: `adb shell screencap -p /sdcard/uji_s.png` lalu `adb pull` (**jangan** `adb exec-out ... > file` di PowerShell: merusak biner). Video: `adb shell screenrecord --time-limit 60 /sdcard/uji_v.mp4`.
5. Status pemutar: `dumpsys media_session` (baca `metadata`, `state=PlaybackState {state=...}`, `position`).
6. **Cadangan (I3):** `adb backup -f D:\08_VIBECODE_PROJECT\_uji_adb\cadangan.ab -noapk com.djlibandro`. Layar HP menampilkan konfirmasi; **Malik menyetujuinya tanpa kata sandi**. Periksa ukuran berkas > 1 KB (berkas kosong ±47 byte = ditolak). Gagal: **uji yang mengubah data tidak dijalankan** (hanya Uji 1, 21, 9/20, 0, dan gulir Inbox); lapor.
7. **Kunci layar (I5):** `input keyevent 224`, `input swipe` ke atas, screenshot: harus terlihat aplikasi/launcher, bukan layar kunci. Bila masih terkunci: berhenti dan lapor, **jangan** menebak PIN.
8. Catat keadaan awal jaringan: `settings get global mobile_data`, `dumpsys wifi | findstr Wi-Fi`. Dipulihkan di P3.

### P1 — Uji (urut dari yang paling aman)

Kategori: **[A]** mesin menilai penuh, **[B]** mesin kumpulkan bukti, Malik menilai, **[C]** hanya Malik. Nomor mengikuti `ACUAN.md` §14.4.

| Uji | Kat. | Langkah adb | Lulus jika | Bukti |
|---|---|---|---|---|
| 1 Data utuh | B | **Jalankan pertama.** Buka tiap tab, baca hitungan dari dump dan screenshot | Inbox 1704, Queue 0, Library 0 (I6); jumlah crate dicatat tanpa pembanding | dump + screenshot |
| 21 TalkBack | B | Dump tiap tab, chip crate, tombol header; catat atribut `class` dan `clickable` | Atribut tercatat (suara tetap diuji Malik) | dump |
| 9, 20 Ukuran huruf | B | Buka Library dengan satu crate terpilih, `settings put system font_scale 1.3`, kembali ke app; ulangi 1.5; screenshot Queue, header Inbox dan Library | Tab dan crate sama setelah kembali (9). Bagian terpotong: **PERLU MALIK** (20). Kembalikan `1.0` | screenshot |
| 6 Tap cepat A lalu B | A | Dua `input tap` berjarak < 1 dtk pada lagu berbeda; baca `media_session` | Judul yang berputar = B | `media_session` |
| 7 Next setelah lagu pindah | A | Putar lagu Inbox, ketuk `Download` (pindah ke Queue), ketuk `Next` | Lagu berikutnya di daftar, bukan lagu pertama | judul sebelum/sesudah |
| 5 Link offline | A | Buka dropdown "DOWNLOAD LINKS" pada lagu bertaut; matikan jaringan (sesuai I4); buka dropdown lagu lain; nyalakan; buka lagi | Offline: status bukan `Dead`; online: status benar | dump tiap langkah |
| 3 Pesan scan gagal | A | Matikan jaringan, ketuk Scan | Muncul pesan berbahasa biasa, tidak crash | dump + `logcat -b crash` kosong |
| 4 Dua kali Scan | A | Dua ketukan Scan berurutan | Hanya satu banner scanning | dump |
| 2 Tambah akun tanpa internet | A | Matikan jaringan, `Sources` → `Add` → `input text` I1 → `Resolve` | Tidak crash, ada pesan; nyalakan jaringan lalu Scan berjalan normal | dump + logcat |
| 19 Resolve ganda | A | Dialog `Add SoundCloud Source`, tempel I1, ketuk `Resolve` dua kali cepat | Hasil muncul sekali, tanpa error ganda | dump |
| 22 Batas nama crate | A | `New Crate` → `input text` 45 huruf `a`. Rename crate panjang: **DILEWATI (I7)** | Isi kolom tepat 40 karakter (dari atribut `text`). Hapus crate `UJI_*` sesudahnya | dump |
| 0 Regresi pemutar | B | Buka pemutar 3×; `input swipe` turun ±100 px lalu lepas 6×; ±200 px; sentak cepat; buka dropdown link paling bawah; `screenrecord` tiap rangkaian | Kedip, tutup, dropdown: **PERLU MALIK** dari video. Mesin hanya melaporkan crash atau tidak | video + logcat |
| 16 Paging | B | `gfxinfo reset`; 20× `input swipe 540 1500 540 500 200` di **Inbox** (1704 lagu) dan Queue; pencarian (`Search`) satu dan dua kata di Inbox bila ada. Library: lihat **P1b** (bergantung I9) | Tidak crash. Daftar kosong sesaat atau melompat: **PERLU MALIK** dari video. Catat angka gfxinfo | gfxinfo + video |
| 17 Next melewati halaman | A | **Inbox**: putar lagu pertama, ketuk `Next` 85× (jeda 2 dtk), catat judul tiap kali | Urutan judul tidak kembali ke lagu pertama dan tidak ada judul ganda, termasuk lewat urutan ke-41 dan ke-81. Batas 15 menit. Library: lihat **P1b** | daftar judul |
| 11 Lanjut otomatis | B | Pindahkan 3 lagu Inbox ke Queue (lihat tabel akibat isian); putar lagu pertama di Queue; geser penggeser ke ±10 dtk terakhir (node pada dump); tunggu. Node tidak ditemukan: **PERLU MALIK** | Lagu berikutnya berputar sendiri; di lagu terakhir berhenti dan `Play` memutar ulang | `media_session` |
| 10 Layar mati | B | Putar lagu, `input keyevent 26`, 2 menit; baca `media_session` tiap 10 dtk, `logcat` kata `BUFFERING`/`underrun` | Posisi terus maju. Putus-putus terdengar: **PERLU MALIK** | log berkala |
| 15 Log crash | A | `am crash com.djlibandro`; buka lagi; `Sources` | Baris `Copy last crash log` ada; ketuk, lalu baris hilang | dump sebelum/sesudah |
| 14 Sinyal jelek | A | Scan akun I2; matikan jaringan 5 dtk, nyalakan; ulangi dengan jeda 90 dtk | Jeda singkat: scan selesai tanpa error. Jeda lama: pesan ramah, tidak crash | dump + logcat |
| 13 Matikan paksa saat scan | A | Scan akun I2; saat banner tampil, `am force-stop`; buka lagi; Scan | Tidak ada lagu ganda; lagu baru punya sumber dan link | dump sebelum/sesudah |
| 12 Beban banyak akun | B | Tambah A, B, C (3 akun), Scan semua; selama scan 10× swipe Inbox, `gfxinfo`. Batas 15 menit per akun | Selesai tanpa crash. Patah-patah: angka gfxinfo + **PERLU MALIK** | gfxinfo + video |
| 18 Hapus sumber | A | Catat total Inbox dan hitungan per sumber di layar `Sources`. `Delete Source` untuk **A** → konfirmasi (dialog menyebut lagu Inbox akan dihapus); catat lagi. Ulangi untuk **C saat scan C berjalan** | Hitungan Inbox turun sebesar hitungan khusus A; hitungan sumber lain dan Queue/Library tidak berubah; scan C berhenti tanpa crash | hitungan sebelum/sesudah + dump dialog |
| 8 Cabut headset | C | — | Malik | — |

### P1b — Isi Library 90 lagu dan uji Library (hanya bila I9 = YA)

Bila I9 kosong atau TIDAK: tulis "DILEWATI: I9" untuk Uji 16L dan 17L dan lewati seluruh bagian ini. Jalankan **setelah** Uji 18 dan **sebelum** P2. Bukan uji kecil: perkiraan puluhan menit.

1. **Isi:** Inbox → filter `Has link` → ketuk baris lagu → ketuk link pertama di dropdown `DOWNLOAD LINKS` (lagu pindah ke Queue, browser terbuka) → `am start -n com.djlibandro/.MainActivity` → ulangi sampai Queue berisi **90** lagu. Lalu di tab Queue ketuk `Done` pada tiap baris sampai Queue 0 dan Library 90. Cek jumlah dari dump. **Bila 3 percobaan berturut-turut gagal pada satu lagu: lewati lagu itu dan lanjut.**
2. **Uji 16L (Library):** `gfxinfo reset`; 20× swipe gulir; pencarian satu kata dan dua kata (ambil dari judul yang terbaca di dump); `Sort` tiga jenis; buat crate `UJI_C`, `Add to Crate` untuk 5 lagu, filter crate (harus 5 baris), lalu hapus crate. Lulus bila tidak crash, hasil pencarian hanya memuat lagu yang judul/artisnya mengandung kata itu, dan urutan sort konsisten (Title/Artist naik A–Z pada 10 baris pertama). Kedip/lompat: **PERLU MALIK** dari video.
3. **Uji 17L (Next melewati halaman, Library):** gulir seluruh Library dan catat urutan judul dari dump (90 judul). Putar lagu pertama, ketuk `Next` 85×. **Lulus** bila urutan judul yang diputar = urutan daftar, tanpa judul ganda dan tanpa kembali ke atas, termasuk lewat urutan ke-41 dan ke-81. Batas 20 menit.
4. **Kembalikan (I10):** KEMBALIKAN atau kosong: pada tiap baris Library, menu `⋮` → `Delete from Library` (lagu kembali ke Inbox) sampai Library 0. BIARKAN: tidak ada tindakan, catat Library 90.
5. `am force-stop` paket browser (jangan menonaktifkan). Tulis di laporan: "tab browser menumpuk: Malik menutupnya manual".

### P2 — Performa (angka mentah, tanpa kesimpulan)

| Skenario | Cara | Catat |
|---|---|---|
| Cold start | `am force-stop`, `am start -W -n com.djlibandro/.MainActivity`, 3 kali | TotalTime |
| Gulir Inbox dan Library | sudah di Uji 16 | % frame patah, p90, p95, frame > 100 ms |
| Memori | setelah gulir, `dumpsys meminfo com.djlibandro` | TOTAL PSS |

Tanpa pembanding build 14 (memasangnya = uninstall = data hilang). Tulis "tanpa pembanding".

### P3 — Pembersihan dan laporan

1. Pindahkan semua lagu di Queue kembali ke Inbox (`Not done`); Queue harus 0. Library harus 0 (atau 90 bila I10 = BIARKAN). **Hapus sumber A, B, C** (`Delete Source`) bila belum. Kembalikan Wi-Fi dan data seluler ke keadaan awal P0, `font_scale 1.0`, `stay_on_while_plugged_in 0`; `rm /sdcard/uji_*`; hapus crate `UJI_*`. Catat total Inbox akhir dan **selisih terhadap 1704**.
2. Laporan `laporan.md` di folder uji, satu baris per uji: **LULUS / GAGAL / PERLU MALIK / DILEWATI**, alasan singkat, jalur bukti. Tempel tabel yang sama di chat.
3. Daftar **PERLU MALIK** dikumpulkan di akhir, lengkap dengan jalur video/screenshot yang harus ditonton.
4. Bila ada GAGAL: tempel `logcat -d -b crash` dan, bila ada, isi `last_crash.txt` (lewat Uji 15). **Tidak memperbaiki.**

## Definition of Done

- [ ] P0: model HP, versi Android, versi aplikasi `1.2.0 (15)` tertempel.
- [ ] Setiap uji punya status dan bukti (bukan hanya kalimat).
- [ ] Tidak ada uninstall, `pm clear`, atau pemasangan APK (riwayat perintah ditempel).
- [ ] Pengaturan HP dikembalikan (keluaran `settings get` ditempel).
- [ ] Queue = 0, sumber A/B/C terhapus, total Inbox akhir dan selisih terhadap 1704 dilaporkan.
- [ ] P1b: Library terisi 90 lalu diuji, atau tertulis "DILEWATI: I9"; keadaan akhir sesuai I10; tidak ada interaksi dengan halaman browser.
- [ ] Bukti cadangan (`cadangan.ab` > 1 KB) atau alasan gagal tertempel.
- [ ] Repo tidak berubah (`git status --short` ditempel).
- [ ] Daftar PERLU MALIK dan Uji 8 jelas.
