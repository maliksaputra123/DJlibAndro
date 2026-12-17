# Langkah Manual Tersisa via UI VirtualDJ (`MANUAL_STEPS.md`)

Dokumen ini mencatat pengaturan yang **tidak dimasukkan ke profil portabel** (karena bersifat per-laptop, sensitif, atau hanya bisa dikonfigurasi langsung melalui UI **VirtualDJ 2026 build 9644**).

---

## 1. Lisensi & Akun (Per Laptop)
1. Buka VirtualDJ, klik ikon gerigi **Settings** (kanan atas).
2. Pilih tab **LICENSES** di panel kiri.
3. Pastikan akun berlisensi Pro (`VDJ PRO` / `Infinity` / `Subscriber` / `PLUS`) aktif dengan tanda centang hijau (tanpa lisensi ini, DDJ-FLX4 hanya aktif 10 menit per sesi).

## 2. Audio Setup & Mikrofon (Per Laptop)
Lihat panduan lengkap di [AUDIO_SETUP.md](file:///C:/08_VIBECODE_PROJECT/rekorbox%20to%20virtual%20dj/docs/AUDIO_SETUP.md):
- **Skenario A (Speaker tersambung ke RCA Master Out FLX4):** `Settings > AUDIO` -> pilih tombol preset **DDJ-FLX4** -> klik **Apply**.
- **Skenario B (Speaker laptop + headphone di FLX4):** `Settings > AUDIO` -> tambahkan line Master kedua ke speaker laptop sambil mempertahankan Master FLX4 (Ch 1-2) dan Headphones FLX4 (Ch 3-4). Jika ingin knob `MASTER LEVEL` FLX4 mengatur volume speaker laptop, buka `Settings > CONTROLLERS` -> pilih `Pioneer DDJ-FLX4` -> cari kunci `ONINIT` -> hapus `fake_master on` (simpan sebagai salinan custom mapping lokal; jangan commit ke profil portabel).

## 3. Verifikasi `Show modified` di Options & Tweaks
1. Buka `Settings > OPTIONS`.
2. Klik tombol **Show modified** di bagian atas.
3. Pastikan daftar opsi yang bertanda modified cocok dengan 54 kunci terkelola di [settings.keep.json](file:///C:/08_VIBECODE_PROJECT/rekorbox%20to%20virtual%20dj/settings/settings.keep.json), termasuk:
   - `crossfaderCurve = Scratch`
   - `keyDisplay = Harmonic`
   - `pitchRange = 12.0`
   - `rhythmZoom = 0.218750`
   - `historyDelay = 60`
   - `equalizerFrequencySpread = Default`
   - `coloredWaveformsDynamicStems = no`
   - `useKeyFromTag = no`
   - `setTagsAuto = no`
   - `stemsRealtimeSeparation = Prepared`
   - `autoBPMMatch = smart`

## 4. Pengaturan Browser & Kolom Tambahan (Opsional via UI)
- Kolom browser utama gaya Rekordbox 7 sudah terpasang otomatis lewat `browserColumns` di `settings.keep.json` (`wave`, `alba`, `titl`, `arti`, `albu`, `genr`, `bpm`, `rati`, `leng`, `key`, `comm`).
- Jika ingin menambah kolom `Color` atau `Date Added` di browser: klik kanan header kolom track list di layar utama VirtualDJ -> centang **Color** dan/atau **First Seen**.
- Untuk membaca library Rekordbox di browser VirtualDJ secara aman (read-only), ikuti prosedur di [LIBRARY_MIGRATION.md](file:///C:/08_VIBECODE_PROJECT/rekorbox%20to%20virtual%20dj/docs/LIBRARY_MIGRATION.md) setelah membuat backup library Rekordbox terlebih dahulu.

## 5. Kategori Tidak Dibahas (Sesuai Aturan 5)
Kategori **Video**, **Karaoke**, **Timecode**, **Internet**, **Record**, dan **Broadcast** sengaja dibiarkan pada nilai lokal masing-masing laptop dan tidak disentuh oleh profil portabel.
