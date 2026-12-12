# Keputusan Otonom djay Pro (`docs/djay/DECISIONS_AUTO.md`)

Mencatat setiap keputusan otonom yang diambil sepanjang Fase Q0–Q10 beserta alasan dan sumbernya.

| ID | Fase | Topik | Keputusan Otonom | Alasan & Sumber |
|---|---|---|---|---|
| **DJAY-01** | Q0 | Deteksi DDJ-FLX4 fisik aktif | Tidak menjalankan emulator `loopMIDI` bernama `DDJ-FLX4` bersamaan dengan hardware fisik; menggunakan analisis statis file `.djayMidiMapping` (Q3b), OSC keluar (`127.0.0.1:10000`, Q3c), shortcut keyboard, dan UI Automation (Q3a), lalu menandai kontrol yang hanya bisa diuji tekan tangan fisik sebagai `UNVERIFIABLE` di checklist akhir. | `Get-PnpDevice -PresentOnly` mendeteksi `DDJ-FLX4` (`USB\VID_2B73&PID_0045`, `Status=OK`). Mandat Q0 & Q3e melarang konflik nama dengan FLX4 fisik. |
| **DJAY-02** | Q0 | Lokasi repo & pemisahan pekerjaan VirtualDJ | Menyimpan seluruh kode djay Pro di `djay\` dan dokumen di `docs\djay\` dalam repo `rekorbox to virtual dj` tanpa mengubah file profil VirtualDJ yang sudah ada. Hanya memperluas `.gitignore` dan `scripts\Check-Secrets.ps1` agar mencakup `djay/.venv/` dan `djay/snapshots/`. | Mandat Bagian 1 & Bagian 3 (`PROMPT_ULTIMATE_Autonomous_djayPro_Rekordbox7_FLX4.md`). |
| **DJAY-03** | Q0 | Backup awal sebelum perubahan | Membuat `%USERPROFILE%\Documents\djay-backups\2026-12-12_182856\` dengan penanda `MIDI_MAPPINGS_EMPTY.txt` (karena `%USERPROFILE%\Music\djay\MIDI Mappings` belum ada) serta salinan read-only `com.algoriddim.djay-windows.plist`. | Mandat Bagian 3 (Backup & rollback otomatis). |
