# Daftar Tugas Manual & Decision Gates (`TODO_SAYA.md`)

Daftar singkat hal yang memerlukan tangan / keputusan Anda di VirtualDJ & Pioneer DDJ-FLX4, diurutkan berdasarkan prioritas. Seluruh file profil dan halaman pad baru (`RB Pad FX 1` + SHIFT 9–16, `RB Pad FX 2`, `RB Beat Jump`, `RB Key Shift` + Key Sync) sudah terpasang otomatis di `%LOCALAPPDATA%\VirtualDJ\Pads\`.

> **Backup terbaru sebelum perubahan G5:**
> - `C:\Users\Gram\Documents\VDJ-Backups\2026-12-06_072017_pre_G5`
> - `C:\Users\Gram\Documents\VDJ-Backups\2026-12-06_072147` (otomatis oleh `Import-VDJProfile.ps1`)
> - Rollback 1 perintah kapan saja (tutup VDJ dulu): `powershell -ExecutionPolicy Bypass -File scripts\Rollback-VDJProfile.ps1`

---

## Prioritas 1 — Verifikasi Fisik DDJ-FLX4 (`TEST_CHECKLIST.md` v2)

Colokkan DDJ-FLX4, buka VirtualDJ, dan jalankan [docs/TEST_CHECKLIST.md](TEST_CHECKLIST.md) (terutama bagian **V2** untuk item `⚪ TIDAK TERVERIFIKASI` di `RB7_FULL_PARITY_MATRIX.md`: `SHIFT+BEAT SYNC`, `SHIFT+BEAT FX ON/OFF`, `SHIFT+BROWSE`, `SHIFT+LOAD 1/2`, serta `SHIFT+Pad 1–8` di `RB Pad FX 1`).

---

## Prioritas 2 — Decision Gates (G-A .. G-D)

### Gate G-A: Penempatan Slot `Stems S` / `Stems R` vs `RB Beat Jump` / `RB Beat Loop` / `RB Pad FX 2`
Saat ini `Stems S` (`page7`) dan `Stems R` (`page6`) tetap dipertahankan di tombol `BEAT JUMP` / `SHIFT+BEAT JUMP` agar konfigurasi yang sudah Anda uji fisik **tidak rusak**.
- **Opsi 1 (Rekomendasi jika ingin 8 mode pad FLX4 100% sesuai label fisik RB7):** Kembalikan `RB Beat Jump` ke `BEAT JUMP`, `RB Loops` ke `SHIFT+BEAT JUMP`, dan `RB Pad FX 2` ke `SHIFT+PAD FX1`, lalu akses `Stems S` / `Stems R` lewat klik menu halaman pad di layar (atau tukar ke `page3`/`page0` Sampler).
- **Opsi 2 (Aktif saat ini — aman):** Biarkan `Stems S` di `page7` & `Stems R` di `page6`; gunakan `RB Beat Jump` & `RB Pad FX 2` dari dropdown pad di layar VirtualDJ saat diperlukan.
- **Cara ubah (tutup VDJ dulu):**
  ```powershell
  powershell -ExecutionPolicy Bypass -File scripts\Set-FLX4PageIndex.ps1 -StemsSPage 7 -StemsRPage 6
  ```
  *(Atau pilih langsung halaman `RB Pad FX 2` / `RB Beat Jump` dari dropdown pad di layar VDJ saat FLX4 tersambung — VDJ otomatis menyimpannya ke `padsPagesChanged`, lalu jalankan `scripts\Export-VDJProfile.ps1`.)*

### Gate G-B: Slot `RB Key Shift` (`SHIFT + SAMPLER`)
`RB Key Shift.xml` kini memiliki `Pad 1–8` (`-4..-1`, `+1..+4` semitone) serta `SHIFT+Pad 1/8` (`Reset Key`) dan `SHIFT+Pad 2/7` (`Key Sync` via `key_match_button`).
- **Opsi 1 (Rekomendasi):** Di VirtualDJ saat FLX4 tersambung, tekan `SHIFT + SAMPLER` pada FLX4 lalu pilih halaman **`RB Key Shift`** dari dropdown pad di layar (1x saja, akan tersimpan permanen).
- **Opsi 2:** Jika lebih suka tata letak manual FLX4 persis (`+4..+7` di baris atas, `±0..+3` di baris bawah), beri tahu untuk menukar urutan 8 pad di `RB Key Shift.xml`.

### Gate G-C: Kurva Crossfader (`Full` vs `Smooth`) & Format Key (`Musical` vs `Harmonic`)
- **`crossfaderCurve`:** Saat ini di `settings.keep.json` bernilai **`Full`** (kedua deck penuh di tengah, cocok untuk transisi tajam/EDM). Jika Anda lebih suka fade lembut ala kurva tengah DJM/RB7, ubah di `Settings → Options → crossfaderCurve` menjadi **`Smooth`** (terverifikasi di `vdj_verbs.html`: `smooth` / `full` / `scratch` / `cut`).
- **`keyDisplay`:** Saat ini **`Musical`** (setara `Classic` di RB7: `Cm`, `Fm`). Jika terbiasa Camelot (`5A`, `4A` / `Alphanumeric` di RB7), ubah di `Settings → Options → keyDisplay` menjadi **`Harmonic`**.

### Gate G-D: Tombol `CUE/LOOP CALL ◀ / ▶` (Memory Cue vs Hot Cue)
VirtualDJ tidak memiliki pool *Memory Cue* terpisah dari *Hot Cue* seperti Rekordbox 7.
- Saat **loop aktif**: `◀ / ▶` sudah native `1/2X` dan `2X` (identik RB7).
- Saat **di luar loop**: tombol memanggil cue sebelumnya/berikutnya (`goto_cue -1/+1`). Jika Anda memakai Saved Loops di VDJ, gunakan panel `Saved Loops` di layar atau halaman `RB Loops`.

---

## Prioritas 3 — Override Opsional 1-Baris di UI VDJ (Hanya Jika Hasil Tes Fisik Berbeda)

> **PERINGATAN:** JANGAN pernah membuat file mapper FLX4 dari nol. Jika ingin menyesuaikan 1–2 tombol di bawah, lakukan **hanya** melalui `Settings → Controllers → Pioneer DDJ-FLX4 → Mapping` (VDJ menyimpan override kecil secara aman di atas mapper native `PIFLX4`):

1. **Jika `SHIFT + BEAT SYNC` (T3) belum memutar range `±6% / ±10% / ±16% / WIDE`:**
   - Cari tombol `SHIFT_SYNC` → ubah action menjadi: `pitch_range "6,10,16,100" +1`
2. **Jika `SHIFT + LOAD 2` (T7) belum memperbesar layar Browser:**
   - Cari tombol `SHIFT_LOAD2` → ubah action menjadi: `browser_zoom`
3. **Pengaturan Audio Lokal (`docs/AUDIO_SETUP.md`):**
   - Tidak di-commit ke repo agar profil tetap portable. Pastikan `Settings → Audio` memilih `DDJ-FLX4` (WASAPI Exclusive / ASIO) saat FLX4 tercolok.

---

## Prioritas 4 — Uji `padfx` Multi-Kata & Varian Aman (`RB Pad FX 1/2.xml`)

Sintaks resmi `VDJVRB` membuktikan `padfx` mendukung nama efek multi-kata ber-spasi (`padfx "echo out" 80% ...`; lihat [research/EVIDENCE_LOG.md](../research/EVIDENCE_LOG.md#4-bukti-dokumentasi-sintaks-padfx-multi-kata-rb-pad-fx-12xml)). Saat tes live di VirtualDJ 2026 b9644, jika ada salah satu dari 6 pad multi-kata di bawah yang **tidak memicu suara FX**, ganti isi pad dengan **Varian Aman A** (CamelCase tanpa spasi seperti `fxLists`) atau **Varian Aman B** (FX 1-kata terverifikasi di `Plugins64\native_*.ini`):

| File & Pad | Sintaks Terpasang Saat Ini | Varian Aman A (Tanpa Spasi) | Varian Aman B (1-Kata Pasti Jalan) |
|---|---|---|---|
| `RB Pad FX 1` — `pad8` / `shift_pad8` | `padfx_single 'echo out' 72% 0.125bt 50% 0% while_pressed` | `padfx_single 'echoout' 72% 0.125bt 50% 0% while_pressed` | `padfx_single 'echo' 72% 0.125bt 50% while_pressed` |
| `RB Pad FX 1` — `pad6` | `padfx 'lfo filter' 50% 4bt while_pressed` | `padfx 'lfofilter' 50% 4bt while_pressed` | `padfx 'filter' 70% while_pressed` |
| `RB Pad FX 1` — `shift_pad5` | `padfx 'low cut echo' 65% 0.5bt while_pressed` | `padfx 'lowcutecho' 65% 0.5bt while_pressed` | `padfx 'echo' 65% 0.5bt while_pressed` |
| `RB Pad FX 2` — `shift_pad2` | `padfx 'mobius saw' 70% 1bt 30% while_pressed` | `padfx 'mobiussaw' 70% 1bt 30% while_pressed` | `padfx 'flanger' 70% 1bt while_pressed` |
| `RB Pad FX 2` — `shift_pad3` | `padfx 'mobius tri' 70% 1bt 30% while_pressed` | `padfx 'mobiustri' 70% 1bt 30% while_pressed` | `padfx 'phaser' 70% 1bt while_pressed` |
| `RB Pad FX 2` — `shift_pad4` | `padfx 'enigma jet' 75% 4bt while_pressed` | `padfx 'enigmajet' 75% 4bt while_pressed` | `padfx 'flanger' 75% 4bt while_pressed` |
