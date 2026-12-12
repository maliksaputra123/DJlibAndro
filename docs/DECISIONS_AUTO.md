# Keputusan Otonom (`DECISIONS_AUTO.md`)

Dokumen ini mencatat seluruh keputusan yang diambil secara otonom selama pelaksanaan Fase P0–P10 beserta alasan dan sumbernya.

| ID | Fase | Topik | Keputusan Otonom | Alasan & Sumber |
|---|---|---|---|---|
| **AUTO-01** | P0 | Deteksi DDJ-FLX4 fisik aktif | Tidak menjalankan emulator MIDI virtual (`loopMIDI`) bernama `DDJ-FLX4` bersamaan dengan hardware fisik; menggunakan jalur cadangan P2 (Network Control `/query` & `/execute` VDJScript + screenshot/OCR VDJ). | `Get-PnpDevice -PresentOnly` mendeteksi `MidiEndpoint: DDJ-FLX4` aktif (`Status=OK`). Mandat P0 & P2e melarang konflik nama dengan hardware fisik dan menginstruksikan jalur cadangan P2 + menandai kontrol fisik yang tak dapat distimulasi tanpa tekanan tangan sebagai `UNVERIFIABLE`. |
| **AUTO-02** | P0 | Perluasan `Check-Secrets.ps1` | Memblokir file gambar di luar `reference/`, bearer token, tag `networkControlToken`, nama pengguna Windows aktif, dan path `%USERPROFILE%`, serta memastikan `artifacts/` & `.venv/` masuk `.gitignore` dan 0 file ter-track Git. | Mandat Bagian 3 (Keamanan & Screenshot). |
