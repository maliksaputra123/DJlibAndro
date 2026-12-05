# Daftar Tugas Manual User (`TODO_SAYA.md`)

Seluruh konfigurasi yang aman diterapkan otomatis sudah dikerjakan pada Fase I–L. Daftar di bawah ini berisi **hanya** hal yang secara fisik/UI hanya bisa dilakukan oleh Anda sendiri (pengguna) saat di depan VirtualDJ dan controller **DDJ-FLX4**.

---

## 1. Langkah UI Awal yang Wajib Dicek Saat Membuka VirtualDJ

1. **Verifikasi Controller (`Settings → Controllers`):**
   - Pastikan **Keyboard** terpilih **`Keyboard - RB-Style`**.
   - Pastikan **DDJ-FLX4 (`PIFLX4`)** memakai mapping **bawaan (`factory default` / tidak memakai `PIFLX4 - RB-Style`)** sehingga semua tombol, jogwheel, fader, dan LED FLX4 merespons normal.
2. **Verifikasi Skin (`Settings → Interface`):**
   - Pastikan skin aktif adalah **`RB7 Performance`**.
3. **Verifikasi Audio (`Settings → Audio`):**
   - Pilih **Skenario A** (soundcard DDJ-FLX4: Master 1–2, Headphones 3–4) atau **Skenario B** (Speaker Laptop Realtek), lihat [AUDIO_SETUP.md](file:///d:/rekord%20to%20vdj/docs/AUDIO_SETUP.md).
4. **Verifikasi Urutan Daftar Beat FX (jika perlu):**
   - Klik ikon dropdown **FX** pada deck → pastikan list **`RB7 Beat FX`** atau **`Default`** terpilih sesuai preferensi.

---

## 2. Pengujian Fisik & Penyelarasan Tambahan (Opsional — Hanya Jika Tes Fisik Menemukan Selisih)

Jalankan dulu tes gabungan di [TEST_CHECKLIST.md](file:///d:/rekord%20to%20vdj/docs/TEST_CHECKLIST.md). Jika ada butir di bawah ini yang perilakunya masih berbeda dari keinginan Anda, barulah buat **salinan mapping bawaan FLX4 lewat UI VirtualDJ** *(jangan pernah membuat file mapper FLX4 dari nol)*:

### Cara Membuat Salinan Lengkap Mapping Bawaan FLX4 (Jika Diperlukan)
> **Trade-off:** Setelah menyimpan mapper custom hasil salinan UI, perbaikan/update mapping bawaan `PIFLX4` di rilis VirtualDJ masa depan tidak otomatis masuk ke file salinan Anda.

1. Buka VirtualDJ dengan **DDJ-FLX4 tersambung**.
2. Buka **Settings → Controllers** → pilih **DDJ-FLX4**.
3. Klik salah satu tombol/kontrol sembarang di daftar (misal lihat nama tombol di kolom *Key*), ubah sementara lalu kembalikan lagi (atau tambah spasi di action) → klik **Save** / beri nama (mis. `PIFLX4 - MyCustom`). VirtualDJ akan menyimpan **salinan penuh** mapper bawaan ke `C:\Users\Gram\AppData\Local\VirtualDJ\Mappers\PIFLX4 - MyCustom.xml`.
4. Tutup VirtualDJ, lalu minta saya mengedit **hanya baris yang perlu** pada file salinan tersebut:
   - **`SHIFT + PLAY`:** jika tidak otomatis melakukan stutter dari cue, ubah ke `goto_cue & play` atau `play_stutter`.
   - **`SHIFT + BEAT SYNC`:** jika ingin siklus rentang persis `±6%, ±10%, ±16%, WIDE` ala RB7, ubah ke `pitch_range "6,10,16,100" +1`.
   - **Skenario B `MASTER LEVEL` knob fisik:** jika ingin knob hardware `MASTER LEVEL` FLX4 mengontrol volume speaker laptop saat memakai Realtek Audio, tambahkan `fake_master off & master_volume` pada key knob Master Level.
   - **Indeks Pad Pages (`Set-FLX4PageIndex.ps1`):** jika tombol fisik mode pad di FLX4 tertukar halamannya, catat nama halaman yang muncul di layar saat menekan masing-masing dari 8 tombol mode (`HOT CUE`, `PAD FX1`, `BEAT JUMP`, `SAMPLER`, dan masing-masing dengan `SHIFT`), lalu jalankan `scripts\Set-FLX4PageIndex.ps1`.
