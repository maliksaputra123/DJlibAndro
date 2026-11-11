# Daftar Keputusan & Tindakan Menunggu Malik (`KEPUTUSAN-MENUNGGU.md`)

Tanggal Pembuatan: 2026-11-11 (Siklus 4 - W13)
Status: **Menunggu Masukan & Persetujuan Malik (`KM-01`..`KM-05`)**
Catatan: Tidak memblokir penutupan Siklus 4 pada lingkungan terverifikasi (JVM, AVD-J7, AVD-36, Desktop Win11), tetapi wajib dikonfirmasi untuk menutup status `PENDING-PHY` (`C30`) serta `IMPLEMENTED-EXCEPT-WIZARD` (`G1`).

---

## `KM-01` - Persetujuan Tabel Terjemahan Wizard MyTag (`G1`)

Saat ini seluruh string UI aplikasi (`212` entri pada `app/src/main/res/values/strings.xml`: `208` `<string>` + `4` `<plurals>`) sudah berbahasa Inggris baku tanpa teks campuran (`audit_f7_strings.py`: `0` pelanggaran). Satu-satunya pengecualian yang sengaja dibekukan per Charter `C13` / `KM-01` adalah **42 literal Bahasa Indonesia** pada `app/src/main/java/com/djlibandro/mytag/MyTagRules.kt` (`33` pertanyaan) dan `app/src/main/java/com/djlibandro/mytag/MyTagValues.kt` (`1` `GENRE_NOTE` + `4` pasangan `feel`/`fit` pada `MyTagDescriptions.ENERGIES`).

Jika Malik menyetujui tabel 1:1 di bawah ini (selaras dengan draf kamus `docs/design/strings-id-en.md`), agen berikutnya tinggal memindahkan teks ke `strings.xml` tanpa mengubah urutan aturan, nilai `minYes`, atau logika `GenreWizard`/`VocalWizard` sehingga Gerbang **G1** berubah dari `IMPLEMENTED-EXCEPT-WIZARD` menjadi **`PROVEN`**.

### A. Tabel Pertanyaan `GENRE_RULES` (`28` Pertanyaan di `MyTagRules.kt`)

| No | Rule | Key Usulan (`strings.xml`) | Teks Saat Ini (ID - Beku) | Usulan Terjemahan (EN) |
|---:|---|---|---|---|
| 1 | Sample | `wizard_q_sample_1` | `Durasinya pendek atau berupa loop?` | `Is it short or a loop?` |
| 2 | Sample | `wizard_q_sample_2` | `Tidak ada struktur lagu (intro, verse, drop)?` | `Does it lack song structure (intro, verse, drop)?` |
| 3 | Sample | `wizard_q_sample_3` | `Hanya satu elemen (drum, vokal, atau efek)?` | `Is it only a single element (drums, vocals, or FX)?` |
| 4 | Jersey Club | `wizard_q_jersey_1` | `Kick patah-patah dan cepat, bukan lurus?` | `Are the kicks fast and syncopated rather than straight?` |
| 5 | Jersey Club | `wizard_q_jersey_2` | `Ada vokal yang dipotong-potong berulang atau bunyi cicit kasur?` | `Are there repeated vocal chops or bed-squeak sounds?` |
| 6 | Jersey Club | `wizard_q_jersey_3` | `Judul ada kata Jersey?` | `Does the title contain the word Jersey?` |
| 7 | Baile/Miami | `wizard_q_baile_1` | `Bass 808 panjang dan bergetar?` | `Are there long, booming 808 sub-bass hits?` |
| 8 | Baile/Miami | `wizard_q_baile_2` | `Perkusi ramai seperti drum Brasil?` | `Is there busy Brazilian-style drum percussion?` |
| 9 | Baile/Miami | `wizard_q_baile_3` | `Judul ada Baile, Miami, Funk, atau Booty?` | `Does the title contain Baile, Miami, Funk, or Booty?` |
| 10 | UK Garage | `wizard_q_ukg_1` | `Ritme melompat atau shuffle, kick tidak di tiap ketukan?` | `Does the rhythm bounce or shuffle with off-beat kicks?` |
| 11 | UK Garage | `wizard_q_ukg_2` | `Bass dalam dan bergoyang?` | `Is the bassline deep and swinging?` |
| 12 | UK Garage | `wizard_q_ukg_3` | `Vokal R&B dipotong-potong?` | `Are R&B vocals chopped into snippets?` |
| 13 | UK Garage | `wizard_q_ukg_4` | `Judul ada UKG, Garage, Bassline, atau 2-Step?` | `Does the title contain UKG, Garage, Bassline, or 2-Step?` |
| 14 | Afro | `wizard_q_afro_1` | `Ada bunyi bass bulat "dug-dug" (log drum) atau perkusi Afrika?` | `Are there rounded log-drum bass hits or African percussion?` |
| 15 | Afro | `wizard_q_afro_2` | `Judul ada Amapiano atau Afro?` | `Does the title contain Amapiano or Afro?` |
| 16 | Bass | `wizard_q_bass_1` | `Ada bunyi wobble atau growl?` | `Are there wobble or growl bass synths?` |
| 17 | Bass | `wizard_q_bass_2` | `Drop berat dan agresif?` | `Is the drop heavy and aggressive?` |
| 18 | Bass | `wizard_q_bass_3` | `Judul ada Dubstep atau Bass?` | `Does the title contain Dubstep or Bass?` |
| 19 | Breaks | `wizard_q_breaks_1` | `Drum patah-patah (break) tanpa kick lurus?` | `Does it use broken breakbeat drums without a four-on-the-floor kick?` |
| 20 | Breaks | `wizard_q_breaks_2` | `Judul ada Breaks?` | `Does the title contain Breaks?` |
| 21 | House | `wizard_q_house_1` | `Kick lurus di tiap ketukan (dug-dug-dug-dug)?` | `Is there a steady four-on-the-floor kick on every beat?` |
| 22 | House | `wizard_q_house_2` | `Hi-hat "tss" di sela kick?` | `Are there off-beat open hi-hats between the kicks?` |
| 23 | Hip-Hop | `wizard_q_hiphop_1` | `Ada rap di dalam lagu?` | `Does the track feature rapping?` |
| 24 | Hip-Hop | `wizard_q_hiphop_2` | `Beat trap (hi-hat cepat) atau boom-bap (snare tebal)?` | `Does it have a trap beat (fast hi-hats) or boom-bap (heavy snare)?` |
| 25 | Hip-Hop | `wizard_q_hiphop_3` | `Artisnya rapper?` | `Is the artist a rapper?` |
| 26 | R&B | `wizard_q_rnb_1` | `Vokal halus atau sensual?` | `Are the vocals smooth or soulful?` |
| 27 | R&B | `wizard_q_rnb_2` | `Tempo pelan atau berupa blend?` | `Is the tempo slow or structured as a blend?` |
| 28 | R&B | `wizard_q_rnb_3` | `Judul ada R&B, RNB, Blend, atau Slowed?` | `Does the title contain R&B, RNB, Blend, or Slowed?` |

### B. Tabel Pertanyaan `VOCAL_RULES` (`5` Pertanyaan di `MyTagRules.kt`)

| No | Tag | Key Usulan (`strings.xml`) | Teks Saat Ini (ID - Beku) | Usulan Terjemahan (EN) |
|---:|---|---|---|---|
| 29 | Instrumental | `wizard_q_vocal_inst` | `Tidak ada vokal utama, atau hanya chop pendek dan teriakan?` | `Are there no lead vocals, only short chops or shouts?` |
| 30 | Indo | `wizard_q_vocal_indo` | `Liriknya bahasa Indonesia?` | `Are the lyrics in Indonesian?` |
| 31 | Rap | `wizard_q_vocal_rap` | `Ada bagian rap?` | `Is there a rap section?` |
| 32 | R&B | `wizard_q_vocal_rnb` | `Vokalnya halus, soulful, atau gaya diva?` | `Are the vocals smooth, soulful, or diva-style?` |
| 33 | Pop | `wizard_q_vocal_pop` | `Ada hook catchy yang mudah dinyanyikan bareng?` | `Is there a catchy sing-along hook?` |

### C. Catatan & Deskripsi Energi (`MyTagValues.kt`)

| Konstanta | Key Usulan (`strings.xml`) | Teks Saat Ini (ID - Beku) | Usulan Terjemahan (EN) |
|---|---|---|---|
| `MyTagValues.GENRE_NOTE` | `mytag_genre_note` | `Jangan menilai dari siapa penyanyinya. Nilai dari pola drum.` | `Judge by the drum groove, not by who is singing.` |
| `EnergyOption("Low")` feel / fit | `energy_low_feel` / `energy_low_fit` | `Bisa ngobrol sambil dengar` / `Opener, chill` | `Easy to talk over` / `Opener, chill` |
| `EnergyOption("Mid")` feel / fit | `energy_mid_feel` / `energy_mid_fit` | `Goyang pelan` / `Warm-up, builder` | `Light head-nod groove` / `Warm-up, builder` |
| `EnergyOption("High")` feel / fit | `energy_high_feel` / `energy_high_fit` | `Orang sudah joget` / `Isi set` | `People are dancing` / `Main set body` |
| `EnergyOption("Peak")` feel / fit | `energy_peak_feel` / `energy_peak_fit` | `Semua teriak atau lompat` / `Puncak set` | `Hands up, peak energy` / `Peak hour` |

**Keputusan Malik (`KM-01`):** `[ ] Setuju pakai terjemahan di atas` / `[ ] Tetap pakai Bahasa Indonesia untuk wizard` / `[ ] Revisi khusus`

---

## `KM-02` - Rotasi Kata Sandi Keystore Opsional (`release.jks`)

- **Konteks:** File `app/release.jks` sendiri **tidak** pernah masuk commit git, namun kata sandi historis pernah tercatat di riwayat commit lama sebelum `keystore.properties` dikeluarkan dari indeks git. Risiko nyata tergolong rendah selama distribusi dilakukan lokal/offline, namun rotasi password tetap disarankan.
- **Perintah lokal untuk dijalankan Malik sendiri (jangan pernah commit hasilnya):**

```powershell
# 1. Lihat nama alias yang ada di dalam app\release.jks (masukkan password lama saat diminta)
keytool -list -v -keystore app\release.jks

# 2. Ubah password keystore (storePassword)
keytool -storepasswd -keystore app\release.jks

# 3. Ubah password key alias (keyPassword) - ganti <ALIAS_KEY> sesuai langkah 1 / keystore.properties
keytool -keypasswd -alias <ALIAS_KEY> -keystore app\release.jks

# 4. Perbarui nilai storePassword & keyPassword di file lokal keystore.properties (tanpa git add)
```

---

## `KM-03` - Cadangan Eksternal Keystore (`release.jks` + `keystore.properties`)

- **Tindakan Malik:** Salin `app\release.jks` dan `keystore.properties` ke media cadangan luring terpisah (mis. USB terenkripsi atau password manager pribadi di luar PC kerja).
- **Alasan:** Jika `release.jks` hilang atau rusak, pembaruan aplikasi rilis via `adb install -r` di masa depan tidak dapat ditandatangani dengan sertifikat yang sama tanpa menghapus data aplikasi.

---

## `KM-04` - Daftar Uji Rasa & Perangkat Fisik `PHY-J7` (`PENDING-PHY` / Appendix C)

Silakan sambungkan HP fisik Samsung Galaxy J7 Prime (`3300dae0968f937b`), ketuk **Back up my data** secara manual bila diminta prompt backup (`X1`), pasang `app/build/outputs/apk/release/djlibandro-v1.6.0-build24-release.apk` (`install -r`), lalu uji item berikut:

| No | Item Feel Check | Yang Dinilai di HP Fisik J7 / Desktop |
|---:|---|---|
| 1 | **Swipe-select di Inbox (`B1`)** | Sapuan horizontal di daftar Inbox mulus pada layar Super AMOLED J7 tanpa kedipan seam hitam atau lag. |
| 2 | **MyTag Genre Wizard (`B2`)** | Ketukan pertama pada jawaban Ya/Tidak bereaksi seketika tanpa double-tap; perubahan opsi manual responsif. |
| 3 | **Spotify-Style Shuffle** | Variasi urutan antrean menghindari artis bertumpuk berurutan; toggle Shuffle di tengah lagu tidak mengulang lagu aktif dari awal. |
| 4 | **Tombol Shuffle di Header List** | Keterbacaan dan keterjangkauan tombol Shuffle di bagian atas Queue & Crate Detail. |
| 5 | **Haptik & Switch Pengaturan** | Kekuatan tactile tick pada swipe-select nyaman dan switch *Settings -> Haptic Feedback* langsung mematikan/menyalakan getaran. |
| 6 | **Layar Diagnostik** | *Settings -> Diagnostics & Crash Logs* mudah dibaca; tombol Copy to Clipboard dan Purge Logs bekerja jelas. |
| 7 | **Headset Unplug & Layar-Mati 10 Menit** | Melepas headset/Bluetooth mem-pause audio bersih; memutar preview saat layar mati 10 menit tidak dihentikan Smart Manager. |
| 8 | **Impresi Baterai Harian + `batterystats`** | Konsumsi baterai wajar selama pemakaian sesi DJ normal (di luar uji sintetis 30 menit). |
| 9 | **Desktop `DJCrate.exe` Harian** | Menggunakan hasil ekstrak `desktop/dist/DJCrate-portable.zip` memakai mouse & keyboard pada lebar jendela harian tanpa scrollbar horizontal. |

---

## `KM-05` - Konfirmasi Budget Performa Shuffle & Jank `PHY-J7` (`W1` & `W2`)

- **Shuffle (`W2`):** Komit `a89d4f6` sudah memindahkan perhitungan Fisher-Yates & artist-spread `10.000` ID ke `Dispatchers.Default` (di luar main thread UI). Konfirmasikan di perangkat fisik `PHY-J7` bahwa perpindahan/reshuffle terasa instan dan tidak mengganggu pemutaran (`<= 8 ms` main thread terukur di JVM/profiler; pembuktian waktu nyata Exynos 7870 masih `PENDING-PHY`).
- **Jank Rendering (`W1`):** Komit `3104ad9` meredam rekomposisi `TrackRow` dan memperluas `baseline-prof.txt`. Bila pengukuran `gfxinfo` **3x run median** di rilis resmi `v1.6.0 (24)` pada fisik `PHY-J7` ternyata melebihi ambang batas `5,0%`, Malik perlu memutuskan opsi lanjutan (A: optimasi daftar tambahan / kurangi efek visual di J7, atau B: terima ambang baru khusus profil Exynos 7870).
