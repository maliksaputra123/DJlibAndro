# Panduan Setup Audio Dua Skenario (`AUDIO_SETUP.md`)

Pengaturan perangkat audio (`<audioConfig>`) bergantung pada hardware masing-masing laptop dan venue sehingga **tidak ikut diekspor/diimpor otomatis** dalam profil portable. Berikut panduan langkah demi langkah untuk dua skenario Anda di VirtualDJ 2026 (`build 9644`).

---

## Skenario A — Master & Headphone Lewat Soundcard DDJ-FLX4

Gunakan skenario ini saat DDJ-FLX4 tersambung ke speaker/monitor via kabel RCA di belakang controller dan headphone dicolokkan ke port depan FLX4.

1. Pastikan driver/perangkat audio **DDJ-FLX4** terhubung ke laptop sebelum membuka VirtualDJ (atau klik **Auto-detect** di Settings → Audio).
2. Buka **Settings → Audio** (ikon roda gigi).
3. Pada bagian **Soundcard**: pilih **DDJ-FLX4** *(atau klik tombol cepat **Controller** / **DDJ-FLX4** jika tersedia)*.
4. Pada bagian **Output**: pilih **Master + Headphones** (2 channel stereo):
   - **Master:** `DDJ-FLX4` — Channels **1 & 2**
   - **Headphones (PFL):** `DDJ-FLX4` — Channels **3 & 4**
5. Klik **Apply** (tombol kanan bawah).
6. *(Opsional — Simpan Preset Lokal di Mesin Ini):* VirtualDJ mendukung penyimpanan preset di panel atas **Settings → Audio** (`Config 1`, klik `+` untuk membuat `Config 2`), sehingga Anda cukup berpindah antara `Config 1` (FLX4) dan `Config 2` (Laptop) tanpa menyetel ulang channel.

---

## Skenario B — Master Langsung dari Speaker Laptop

Gunakan skenario ini saat latihan tanpa speaker eksternal (audio keluar langsung dari speaker/headphone jack laptop).

1. Buka **Settings → Audio**.
2. Pilih preset output **Computer** / **PC Speakers**, atau atur manual:
   - **Output:** **Master only** *(jika tidak memakai splitter headphone)*, atau **Master + Headphones** jika memakai splitter/kartu suara terpisah.
   - **Master:** pilih soundcard internal laptop (mis. **Speakers / Headphones (Realtek Audio)**).
3. *(Opsional:* Jika ingin tombol/aksi cepat berpindah antara speaker laptop dan controller, VirtualDJ menyediakan verb `select_master_output`.)*
4. Klik **Apply**.

### Catatan Penting Knob Fisik `MASTER LEVEL` FLX4 pada Skenario B (`fake_master`)
- Pada mapping bawaan `PIFLX4`, VirtualDJ mengaktifkan **`fake_master on`** karena knob `MASTER LEVEL` di bodi DDJ-FLX4 secara fisik mengontrol sirkuit output RCA FLX4 secara hardware.
- Akibatnya, saat audio Master diarahkan ke **speaker laptop** (Skenario B), memutar knob fisik `MASTER LEVEL` di FLX4 **tidak mengubah volume speaker laptop** — atur volume lewat slider master di layar VirtualDJ atau tombol volume Windows.
- *(Catatan: Pengaturan `fake_master` sengaja tidak dijadikan setting portable karena hanya dibutuhkan bila menggunakan speaker laptop dengan knob hardware FLX4. Jika Anda menginginkannya suatu saat, Anda dapat menambahkan `<map value="MASTER_VOLUME" action="fake_master off &amp; master_volume" />` — `# UNVERIFIED` nama kontrol `MASTER_VOLUME` pada `PIFLX4` sampai dicek di `Settings → Controllers`).*
