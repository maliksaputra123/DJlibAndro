# Daftar Keterbatasan Skin: `RB7 Performance` (`RB7_SKIN_GAPS.md`)

Hal-hal visual pada layar **Rekordbox 7 Performance Mode** yang **tidak bisa** ditiru persis di VirtualDJ karena perbedaan arsitektur mesin skin dan aturan legal/performa:

1. **Aset Grafis, Ikon, Logo, dan Font Proprietary Rekordbox:**
   - Dilarang menyalin bitmap, ikon, logo, atau font milik AlphaTheta/rekordbox. Skin tetap memakai grafis vektor/atlas `gfx-pro.png` milik `Default:Performance` Atomix Productions dengan font `Arial` (standar Windows, ringan untuk Intel Iris Xe).
2. **Urutan Vertikal Track Info Bar vs Enlarged Waveform:**
   - Pada arsitektur `Default:Performance`, masing-masing deck menaruh artwork/title/overview di dalam blok deck di bawah waveform gulir utama (sudah sangat mirip posisi RB7: Enlarged Waveform di atas → Track Info/Overview → Jog/Pads/Mixer → Browser). Menulis ulang seluruh koordinat 7.900 baris XML dari nol berisiko tinggi merusak mode 4-deck, rack, dan scaling DPI `3440x1440`; karena itu kita melakukan restyle palet RB7, highlight/aksen RB7, indikator platter/status (`VINYL`, `SLIP`, `Q`, `MT`, `SYNC`, `MASTER`), dan panel pad/mixer di atas kerangka responsif `Default:Performance` yang terbukti stabil.
3. **Phrase Bar (Verse / Chorus / Bridge) & Vocal Waveform Overlay:**
   - Mesin skin VirtualDJ tidak membaca metadata frasa Rekordbox sehingga bar warna *Intro/Verse/Chorus* di bawah overview tidak tersedia.
4. **Warna Waveform 3-Band Exact RB7 (`Blue / Amber / White`) vs VDJ Frequency Colors:**
   - Di VirtualDJ (`waveUseFrequency=yes`, `coloredWaveforms=neutral`), pemetaan frekuensi mengikuti palet RGB/frequency internal mesin VirtualDJ (merah/oranye=bass, hijau/kuning=mid, biru/putih=high), sedangkan RB7 `3Band` memakai biru=low, oranye=mid, putih=high. Di VDJ tampilan tersebut lebih dekat ke mode **`RGB`** milik Rekordbox 7 (`rb7_manual` hal. 130 & 235) dan tidak bisa dibalik per-pita frekuensinya hanya dari XML `skin.xml` saat `coloredWaveforms=neutral`.
5. **Beat FX Bar Global Horizontal Persis di Atas Waveform (`FX1` / `FX2` strip):**
   - Pada `Default:Performance`, rack Effects (`$fx_rack=1`) muncul di antara deck dan browser (dan mini FX berada di samping deck pada mode `Full` / `Small`, sedangkan `Compact` menyembunyikan mini FX agar area deck bersih dan fokus ke Jog + Pads + Mixer). Menyalakan `$fx_rack=1` tetap memungkinkan melihat 3 slot Beat FX + Master FX di layar, meski posisinya di tengah (bukan di atas waveform).
6. **Tombol `PAD` Editor / `MIDI` Learn / `LINK` / `Mix Point Link` / `Groove Circuit`:**
   - Tidak ada di arsitektur UI VirtualDJ; digantikan tombol akses fitur VDJ (Layout, Rack, Settings, Master VU, CPU, Clock).
7. **Screenshot Otomatis Saat Lagu Termuat:**
   - Pengambilan screenshot otomatis lewat PowerShell membuka VirtualDJ pada kondisi startup (tanpa memaksa play audio otomatis atau mengubah `database.xml`), sehingga tampilan waveform lagu aktif/marker cue penuh diverifikasi melalui definisi XML & tes manual user saat memuat track di laptop.
8. **Indikator `SYNC RATE` & Beat Count Countdown ke Memory Cue (`RB730` hlm. 130, 231):**
   - Deck menampilkan BPM, `%` pitch, elapsed/remaining, dan `beatCounterRange=16`, namun tidak memiliki hitung mundur otomatis ke Memory Cue berikutnya karena VDJ tidak memisahkan pool Memory Cue dari Hot Cue.
9. **Panel Selector 9 Sound Color FX Permanen di Samping Mixer (`RB730` hlm. 186):**
   - Pada `RB7 Performance`, pemilihan Color FX dilakukan lewat dropdown di atas knob Filter/CFX per channel (`filter_selectcolorfx`), bukan 9 tombol grid permanen di kiri/kanan mixer.

---

## Anggaran Performa GPU (Intel Iris Xe) & Metode Pengukuran

Rujuk juga [docs/RB7_FULL_PARITY_MATRIX.md](RB7_FULL_PARITY_MATRIX.md) (Bagian E).

- **Target FPS minimum:** `≥ 26–30 FPS` (`skinFPS=30` di `settings/settings.keep.json`) pada resolusi `1920×1080` dengan 2 deck bermain + waveform frekuensi + Stems 2.0 aktif.
- **Batasan aset skin:** Dilarang menambah efek blur dinamis, shadow berlapis, atau bitmap besar resolusi tinggi di luar atlas `gfx-pro.png` bawaan agar beban Intel Iris Xe tetap minimal.
- **Cara mengukur FPS:**
  1. Buka VirtualDJ, muat 2 track ke Deck 1 & Deck 2, aktifkan Stems mute/unmute, mainkan selama ±60 detik.
  2. Tutup VirtualDJ secara normal.
  3. Periksa baris FPS / frame rate di `%LOCALAPPDATA%\VirtualDJ\systemreport_session.txt` atau `%LOCALAPPDATA%\VirtualDJ\Log Report.txt`. Jika turun di bawah `26 FPS`, pastikan `skinFPS=30` dan tutup aplikasi akselerasi GPU lain di background.
