# Checklist Tes Fisik Akhir DDJ-FLX4 di djay Pro (`CHECKLIST_TES_AKHIR_DJAY.md`)

> **LANGKAH DARURAT (ROLLBACK CEPAT):**
> Jika FLX4 terasa tidak responsif atau ada tombol yang tidak wajar:
> 1. Buka `Settings (ikon ≡ kiri atas) > MIDI Devices > DDJ-FLX4 > Configure` dan pilih kembali mapping bawaan **`Pioneer DDJ-FLX4 (built-in)`**.
> 2. Backup awal seluruh preferensi & penanda MIDI Mappings tersedia di:
>    `%USERPROFILE%\Documents\djay-backups\2026-12-12_182856\`
>    (berisi `com.algoriddim.djay-windows.plist`, `MIDI_MAPPINGS_EMPTY.txt`, dan backup read-only 17 file inti DB Rekordbox di `rekordbox-db-backup\`).
> 3. Untuk menerapkan ulang seluruh 19 pengaturan djay Pro di laptop baru: jalankan `djay\.venv\Scripts\python.exe djay\apply_settings.py` (gunakan `--dry-run` untuk membandingkan tanpa mengubah).

---

## 1. Persiapan Tes Fisik

1. Pastikan **Pioneer DDJ-FLX4** tercolok via USB-C ke laptop (output audio Master RCA / headphone terpasang sesuai kebutuhan).
2. Buka **djay Pro** (versi `6.0.2`).
3. Buka `Settings > MIDI Devices > DDJ-FLX4 > Configure`, pastikan mapping **`FLX4 RB7-Style`** terpilih (file sudah dipasang di `%USERPROFILE%\Music\djay\MIDI Mappings\FLX4 RB7-Style.djayMidiMapping`; salinan repo ada di `djay/mappings/FLX4 RB7-Style.djayMidiMapping`).
4. Muat 2 lagu lokal dari koleksi Anda ke Deck 1 dan Deck 2, lalu uji tabel di bawah ini.

---

## 2. Tabel Uji Fisik (Hanya `UNVERIFIABLE` & Risiko Tinggi)

*Urutan: konfigurasi mapping & D1 dulu, lalu performance pads, lalu jog/fader/LED/audio hardware.*

| # | Tombol / Pad (Normal & Shift) | Seharusnya (Sama Seperti Rekordbox 7 / D1) | Hasil di djay Pro (Isi: OK / Beda / Catatan) |
|---|---|---|---|
| **1** | **Mapping aktif `FLX4 RB7-Style`** | Terpilih di `MIDI Devices > DDJ-FLX4 > Configure`, semua tombol & LED merespons normal tanpa lag | [ ] |
| **2** | **Mode Pad `BEAT JUMP` (D1 — Layout `stem_ultimate.csv`)** | Masuk mode **Neural Mix Stems** (`Pad Mode for Stems = Beat Jump`): **Pad 1** = Instant FX 4 (`PAD4_PadFx1`); **Pad 2/3/4** = Mute/Unmute **Vocal / Harmonic(Inst) / Drums**; **Pad 5** = Instant FX 8 (`PAD8_PadFx1`); **Pad 6/7/8** = Route Pad FX ke **Vocal / Harmonic(Inst) / Drums**. **Shift:** `SHIFT+Pad 1/5` = Echo Out / Brake Out; `SHIFT+Pad 3/7` = Mute/FX Routing **Bass**; `SHIFT+Pad 2/4` = Solo Vocal/Drums; `SHIFT+Pad 6/8` = Scheduled Mute Vocal/Drums | [ ] |
| **3** | **Mode Pad `HOT CUE` (Normal & Shift)** | Pad 1–8 pasang/panggil Hot Cue A–H (saat pause langsung play karena `Start playback when triggering cue = On`); `SHIFT + Pad 1–8` hapus Hot Cue | [ ] |
| **4** | **Mode Pad `BEAT LOOP` (`SHIFT + BEAT JUMP`)** | Pad 1–8 memicu Auto Loop `1/4, 1/2, 1, 2, 4, 8, 16, 32` beats | [ ] |
| **5** | **Mode Pad `PAD FX 1` & `SHIFT + PAD FX 1`** | Normal = 8 Instant FX momentary; `SHIFT + PAD FX 1` = Bounce Loop (Slip Roll 1..1/12 beat) | [ ] |
| **6** | **Mode Pad `KEYBOARD` (`SHIFT+HOT CUE`), `SAMPLER`, `KEY SHIFT` (`SHIFT+SAMPLER`)** | Pitch Play pada Hot Cue, 8 slot Sampler, dan geser semitone Key Shift berjalan responsif | [ ] |
| **7** | **JOG WHEEL — Platter Atas (Touch/Scratch)** | Sentuh bagian atas platter = berhenti & scratch terasa natural tanpa jeda/jitter | [ ] |
| **8** | **JOG WHEEL — Sisi Luar (Pitch Bend) & `SHIFT + JOG`** | Putar sisi luar = nudging tempo halus; `SHIFT + JOG` = fast forward / rewind cepat | [ ] |
| **9** | **TEMPO SLIDER (Sapuan Fisik) & `SHIFT + BEAT SYNC`** | Tarik slider **ke bawah** = BPM **naik** (rentang default `±10%`); `SHIFT + BEAT SYNC` mengganti tempo range | [ ] |
| **10** | **CROSSFADER (`Cut` curve) & `SHIFT + Fader Start`** | Geser sedikit dari tepi langsung membuka penuh (kurva `Cut`/Scratch); `SHIFT + geser` dari tepi memicu Fader Start | [ ] |
| **11** | **EQ HI/MID/LOW (`Classic`), `CFX` Filter, `SMART CFX`, `SMART FADER`** | EQ terasa natural (`Classic`), knob CFX menyapu LPF/HPF, `SMART CFX` & `SMART FADER` toggle normal | [ ] |
| **12** | **LED Hardware & VU Meter** | LED Play/Cue/Sync/Pad menyala sesuai status djay Pro; bar VU meter Deck 1 & 2 bergerak mengikuti level audio | [ ] |
| **13** | **Audio Output FLX4 (Master RCA, Headphone CUE/MIX, Mic)** | Suara bersih bebas crackle; tombol `CUE` channel memilih headphone secara manual (`Auto Select = Off`); knob `HEADPHONES MIXING` & `LEVEL` bekerja | [ ] |
| **14** | **Protect Active Deck & History 60 Detik** | Mencoba `LOAD` ke deck yang sedang bermain memunculkan dialog proteksi; lagu yang diputar ≥ 60 detik masuk ke History | [ ] |

---

## 3. Daftar Penyimpangan & Keterbatasan

1. **Penyimpangan Disengaja D1 — DITERAPKAN (Layout `stem_ultimate.csv`):**
   - `Settings > MIDI Devices > Stems > Pad Mode for Stems = Beat Jump` (`GlobalPadModeToReplaceWithNeuralMix == 10`).
   - 32 entri pad Beat Jump Neural Mix (Deck 1 & 2, Normal & Shift) di `FLX4 RB7-Style.djayMidiMapping` dipetakan persis ke `reference/rekordbox/stem_ultimate.csv`: Pad 1/5 = `instantFx4`/`instantFx8`, Pad 2–4 = Mute Vocal/Harmonic/Drums, Pad 6–8 = `padFxRouting` Vocal/Harmonic/Drums, ditambah `SHIFT+Pad 3/7` untuk Bass dan `SHIFT+Pad 1/5` untuk Echo/Brake Out. Catatan: `padFxRouting.routingGenericChannel*` perlu diverifikasi 1x langsung di FLX4 fisik.
2. **Tempo Range `10%` (bukan `12%`):**
   - djay Pro 6.0.2 menyediakan `6%, 8%, 10%, 16%, ...`; dipilih `10%` sebagai nilai terdekat dari target `12%`.
3. **`TIDAK BISA DISAMAKAN` (Keterbatasan djay Pro Windows 6.0.2):**
   - **Custom Keyboard Shortcuts:** Halaman `Keyboard Shortcuts` di Windows 6.0.2 hanya HTML read-only tanpa editor kustomisasi (lihat peta shortcut bawaan di `docs/djay/SHORTCUTS_DJAY.md`).
   - **Waveform Blue / 3-Band & Custom Skin:** Hanya tersedia warna waveform `RGB` (sudah diaktifkan) dan `Sections`; tidak ada custom skin maupun kustomisasi kolom library mendalam.
   - **Memory Cue terpisah & Release FX identik RB7:** djay Pro memakai sistem Cue Points/Saved Loops terpadu.
   - **`SHIFT + BROWSE Rotary` Waveform Zoom:** Tetap memakai `sectionRotary` bawaan karena djay hanya menyediakan aksi tombol diskret `waveformZoomFactorPlus/Minus`.
4. **Langkah Manual Opsional (Migrasi Library Rekordbox via OneLibrary):**
   - Jika suatu saat ingin memindahkan playlist/cue dari Rekordbox 7 ke djay Pro, ikuti panduan aman read-only di `docs/djay/LIBRARY_MIGRATION_DJAY.md` (jangan lupa cek posisi beatgrid pada 3–5 lagu sampel).
