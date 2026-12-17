# Checklist Pengujian Fisik DDJ-FLX4 + VirtualDJ 2026 (`TEST_CHECKLIST.md` v2)

Jalankan daftar ini setelah membuka VirtualDJ dengan **Pioneer DDJ-FLX4** tercolok. Setiap item mencantumkan **Langkah → Hasil Diharapkan → Jika Gagal (Penyebab & Solusi) → Rollback**.

> **Rollback Darurat (jika profil bermasalah):**
> Tutup VirtualDJ, lalu jalankan:
> `powershell -ExecutionPolicy Bypass -File scripts\Rollback-VDJProfile.ps1`

---

## Bagian 1 — Regresi Wajib (Fitur Lama yang Harus Tetap Bekerja)

| # | Item Uji | Langkah | Hasil Diharapkan | Jika Gagal → Penyebab & Solusi |
|---|---|---|---|---|
| 1 | **Skin `RB7 Performance`** | Buka VDJ, lihat tampilan awal | Tema gelap `#0E0F11`, Enlarged Waveform bertumpuk di atas, Center Mixer, Browser ~48% | Cek `Settings → Interface → Skin = RB7 Performance` |
| 2 | **Stems S (`page7`)** | Tekan `BEAT JUMP` di FLX4, uji Pad 1–8 + `SHIFT+Pad 1–4` | Mute/Unmute Vocal/Melody/Bass/Drums, Pad 5–8 Echo/Braker, `SHIFT+1..4` Solo | Cek `padsPagesChanged` di `settings.xml`; `Stems S.xml` tidak diubah di G5 |
| 3 | **Stems R (`page6`)** | Tekan `SHIFT + BEAT JUMP`, uji Pad 1–8 | Layout Stems Rekordbox Anda tetap bekerja identik | Sama seperti #2; rollback ke `2026-12-06_072017_pre_G5` jika indeks bergeser |
| 4 | **Hot Cue & Keyboard** | Tekan `HOT CUE` & `SHIFT + HOT CUE` | Pad 1–8 = Hot Cue (`hotcues`); `SHIFT+HOT CUE` = Keyboard (`keycue`) | Cek `PIFLX4-page1=hotcues` & `PIFLX4-page4=keycue` |
| 5 | **Keyboard RB-Style** | Uji `Z`/`N` (Play), `A`/`H` (Cue), `W`/`E` (Pitch Bend), `SPACE` (Browser Zoom), `ALT+F` (Search) | Semua merespons sesuai `docs/SHORTCUTS.md` | Pastikan `Settings → Controllers → Keyboard = Keyboard - RB-Style` |

---

## Bagian 2 — Pengujian Fitur Baru v2 (Fase G5)

| # | Item Uji | Langkah | Hasil Diharapkan | Jika Gagal → Penyebab & Solusi |
|---|---|---|---|---|
| 6 | **`RB Pad FX 1` + SHIFT 9–16** | Tekan `PAD FX1`. Tahan Pad 1–8 (momentary), lalu tahan `SHIFT + Pad 1–8` | Pad 1–8: Filter HP 75%, Echo 1/1, Slip Loop 1/4, Delay 1/1, Slip Loop 1/2, Filter LFO 4/1, R:Backspin 1/1, R:Echo Out 1/8. `SHIFT+Pad 1–8`: Reverb, Flanger, Phaser, Spiral, LowCut Echo, Pitch Up, R:V.Brake 1/1, R:Echo Out 1/4 — berhenti saat dilepas | Jika 1 efek tidak bunyi, cek nama efek di daftar FX VDJ 2026 (`VDJFXDB`) dan laporkan nama persisnya |
| 7 | **`RB Pad FX 2` (Baru)** | Pilih halaman `RB Pad FX 2` di dropdown pad layar. Tahan Pad 1–8 & `SHIFT+Pad 1–8` | Pad 1–3 Slip Loop 1/4–1/1, Pad 4/8 R:Echo 3/4 & 1/2, Pad 5–7 Trans (Cut) 1/8–1/2; `SHIFT+1–8` Helix, Mobius Saw/Tri, Enigma Jet, Choppa, Distortion, R:V.Brake 2bt, R:Backspin 2bt | Jika `Cut` tidak memotong ritmis, ganti ke `Choppa` di `RB Pad FX 2.xml` |
| 8 | **`RB Beat Jump` (Baru)** | Pilih `RB Beat Jump` di dropdown pad layar saat track main. Tekan Pad 1–8 & `SHIFT+Pad 1–8` | Lompat `-1/+1/-2/+2/-4/+4/-8/+8` beat tetap on-beat; `SHIFT` lompat `±1/4, ±1/2, ±16, ±32` beat | Jika lompatan tidak sinkron grid, pastikan `quantizeLoop=yes` & beatgrid track sudah teranalisis |
| 9 | **`RB Key Shift` + Key Sync** | Pilih `RB Key Shift` di dropdown pad layar. Tekan Pad 1–8, lalu `SHIFT+Pad 2` (Key Sync) & `SHIFT+Pad 1` (Reset) | Pitch nada geser `-4..+4` semitone; `SHIFT+Pad 2` menyamakan key dengan deck lawan; `SHIFT+Pad 1` reset ke `0` | Pastikan `masterTempo=yes` aktif |

---

## Bagian 3 — Verifikasi Fisik Kontrol `⚪ TIDAK TERVERIFIKASI` (`RB7_FULL_PARITY_MATRIX.md`)

Catat hasil **LULUS / BEDA** untuk setiap tombol di bawah agar status `⚪` bisa diperbarui di matriks:

| # | ID Matriks | Tombol Fisik FLX4 | Hasil Diharapkan (RB7) | Jika Beda → Solusi |
|---|---|---|---|---|
| 10 | **B17 (T3)** | `SHIFT + BEAT SYNC` | Siklus Tempo Range: `±6% → ±10% → ±16% → WIDE` | Jika masih `6/12/25/100`, terapkan override 1 baris di `TODO_SAYA.md` (`pitch_range "6,10,16,100" +1`) |
| 11 | **B36 (T6)** | `SHIFT + BEAT FX ON/OFF` | Mengaktifkan Release FX (Vinyl Brake / Echo Out) | Jika tidak memicu Release FX, gunakan Pad 7–8 `RB Pad FX 1` atau Pad 4/8 `RB Pad FX 2` |
| 12 | **B03 (T7)** | `SHIFT + Rotary Browse (Putar)` | Zoom in / Zoom out Enlarged Waveform | Cek apakah arah zoom terbalik atau belum aktif di `PIFLX4` |
| 13 | **B04 (T7)** | `SHIFT + Rotary Browse (Tekan)` | Pindah fokus tree ↔ track list / tutup folder | Catat perilaku aktual `PIFLX4` |
| 14 | **B27** | `SHIFT + Channel CUE 1/2` | BPM Tap untuk deck bersangkutan | Catat apakah `PIFLX4` memicu Tap BPM atau Quantize |
| 15 | **B34** | `SHIFT + BEAT ◀ / ▶` | `◀` = FX BPM Auto, `▶` = FX BPM Tap | Catat perilaku aktual `PIFLX4` |

---

## Bagian 4 — Uji Performa GPU Intel Iris Xe & Audio

| # | Item Uji | Langkah | Hasil Diharapkan | Jika Gagal → Solusi |
|---|---|---|---|---|
| 16 | **FPS Skin Intel Iris Xe** | Mainkan 2 deck + aktifkan Stems 2.0 selama 60 detik → tutup VDJ → cek `%LOCALAPPDATA%\VirtualDJ\systemreport_session.txt` | FPS rata-rata **≥ 26–30 FPS**, waveform mulus tanpa stutter | Pastikan `skinFPS=30` dan tutup browser/overlay GPU berat |
| 17 | **Latensi & Post-Fader FX** | Aktifkan Echo di Deck 1 lalu turunkan Channel Fader 1 ke 0 | Ekor Echo tetap terdengar (Post-Fader) tanpa crackle/dropout | Naikkan buffer audio ke `512 samples` di `Settings → Audio` (`docs/AUDIO_SETUP.md`) |
