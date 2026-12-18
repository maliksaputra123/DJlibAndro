# Video Panduan DJ Environment

Terakhir dicek: 2026-12-18 (Claude, versi bernarasi)

Ringkasan 3 baris:
1. `Panduan-DJ-Environment.mp4` = video panduan workflow dari awal sampai akhir (7 menit 13 detik, 16 bagian) dengan **narasi suara AI** Indonesia (`id-ID-GadisNeural`) + teks di layar; UI aplikasi tetap Inggris. Naskah dari [PANDUAN-HARIAN.md](../PANDUAN-HARIAN.md) dan [PANDUAN-CDJ.md](../PANDUAN-CDJ.md).
2. Rekaman mentah ada di `mentah\` (`pc_*` = jendela PC, `hp_*` = layar Poco via `adb screenrecord`); video dan rekaman tidak masuk git (lihat `.gitignore`).
3. Bangun ulang: ubah teks di `tools\naskah.py`, lalu jalankan `python tools\susun_video.py` dari folder ini (butuh ffmpeg full build 9.x di PATH, Pillow, dan `pip install edge-tts` + internet untuk narasi; teks narasi = kunci `suara` di naskah).

## Alat
| File | Fungsi |
|---|---|
| `tools\rekam_jendela.py` | Rekam satu jendela Windows (walau tertutup jendela lain) memakai `PrintWindow`, contoh: `python tools\rekam_jendela.py "DJ Crate" 20 mentah\pc_hub.mp4 15` |
| `tools\ui.sh` | Fungsi bantu Git Bash untuk adb: `dump`, `tap`, `shot`, `recstart <nama>`, `recstop <nama>` |
| `tools\naskah.py` | Daftar segmen: kartu teks atau rekaman + teks samping |
| `tools\susun_video.py` | Membuat latar teks (Pillow) lalu menggabung semua segmen jadi MP4 1920x1080 30 fps |

## Aturan saat merekam ulang
- Jangan tekan **Download** di layar Soulseek kecuali memang mau mengunduh.
- File uji untuk demo `_MASUK` dipindah ke `_KARANTINA\dihapus` + event `track.removed` sesudahnya (jangan dihapus).
