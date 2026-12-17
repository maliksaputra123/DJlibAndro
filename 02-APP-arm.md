# 02 - Panduan Proyek: `arm` (Tubes Robot Arm ESP32-S3)

Terakhir dicek: 2026-12-17

Ringkasan 3 baris:
1. Proyek non-DJ (tugas besar kuliah Embedded System RTOS + Kecerdasan Buatan) berupa firmware FreeRTOS di ESP32-S3 dan file 3D print lengan robot sortir objek.
2. Bukan repositori Git; seluruh kode sumber firmware disusun datar di subfolder `firmware/` agar bisa langsung diunggah ke simulator Wokwi.
3. Paket A (simulasi Wokwi dengan stub kamera & AI) sudah lulus 13/13 kriteria uji; belum diuji pada hardware ESP32-S3 nyata.

---

## Ringkasan Fakta Utama

| Bidang | Fakta Terverifikasi | Sumber |
|---|---|---|
| Tujuan | Mengendalikan lengan robot 4 sendi (servo) sortir objek (Triangle, Square, Circle) secara soft real-time offline memakai FreeRTOS pada ESP32-S3 dengan E-Stop dan layar OLED. | `PROMPT_Antigravity_FreeRTOS_Firmware_v2.md:3-4`, `firmware/docs/README_FIRMWARE.md:3` |
| Path lengkap | `C:\08_VIBECODE_PROJECT\arm` | Scan disk 2026-12-17 |
| Bahasa / teknologi | C++ / Arduino-ESP32 Core `3.3.12`, FreeRTOS (6 task di Core 0 & Core 1), OLED SSD1306 (`Adafruit GFX` + `Adafruit SSD1306`), simulator Wokwi. | `firmware/docs/README_FIRMWARE.md:7-14` |
| Versi sekarang | Paket A (Simulasi Wokwi, Arduino-ESP32 Core `3.3.12`). | `firmware/docs/README_FIRMWARE.md:1,8` |
| Repo GitHub + branch | Tidak ada repo git (folder lokal biasa). | Scan `.git` 2026-12-17 |
| Kondisi git | Tidak berlaku (bukan repo git). | Scan `.git` 2026-12-17 |
| Status | **Selesai tahap simulasi Wokwi (Paket A)**, belum uji hardware nyata. | `firmware/docs/TEST_REPORT.md:1-21` |

---

## Cara Menjalankan & Menguji (Dari Dokumen, Tidak Dijalankan di Sesi Ini)

| Kebutuhan | Langkah | Sumber |
|---|---|---|
| Jalankan simulasi di Wokwi | Buka `https://wokwi.com/projects/new/esp32-s3`, hapus `sketch.ino` dan `diagram.json` bawaan, unggah semua file dari `C:\08_VIBECODE_PROJECT\arm\firmware\` kecuali `legacy_sketch.txt` dan folder `docs/`, klik Play, buka Serial Monitor (`115200` baud). | `firmware/docs/README_FIRMWARE.md:29-34` |

---

## Hasil Tes Terakhir yang Tercatat

| Tanggal | Ringkasan Hasil | Sumber |
|---|---|---|
| BELUM DIKETAHUI (tidak ada tanggal di file laporan) | **13/13 kriteria Paket A LULUS di simulasi Wokwi**: 6 task aktif (`Safety`, `ArmControl`, `Comm`, `Display`, `Camera`, `Inference`), jitter `ArmControl` maks `<= 19 us` (target `<= 2000 us`, `0` deadline miss), latensi E-Stop `27-28 us` (deadline `<= 50000 us`), `heap_free=323036 B`, semua stack sisa `>= 680 B`. | `firmware/docs/TEST_REPORT.md:5-34` |

---

## Struktur, Dokumen, Ketergantungan, dan Masalah

| Aspek | Detail | Sumber |
|---|---|---|
| Isi folder | `firmware/` (kode `.ino`, `.h`, `.cpp`, `diagram.json`, `libraries.txt`), `print_out/` (file 3D print), `Tubes Robot Arm/` & `Tubes Robot Arm.rar`, serta 3 file prompt Markdown. | Scan folder 2026-12-17 |
| Dokumen yang ada | `firmware/docs/README_FIRMWARE.md`, `PINMAP.md`, `TASKS.md`, `TEST_REPORT.md`, `PROMPT_Antigravity_FreeRTOS_Firmware.md`, `PROMPT_Antigravity_FreeRTOS_Firmware_v2.md`, `prompt_antigravity_robot_arm_print.md`. | Scan folder 2026-12-17 |
| Ketergantungan ke aplikasi lain | Tidak ada (proyek kuliah terpisah dari ekosistem DJ). | Analisis struktur 2026-12-17 |
| Masalah / catatan penting | Semua angka uji masih hasil simulasi Wokwi (bukan hardware ESP32-S3 asli); kamera dan model AI FOMO masih stub, dan nilai kalibrasi fisik bertanda `TODO(user)` di `config.h`. | `firmware/docs/TEST_REPORT.md:3,21`, `firmware/docs/README_FIRMWARE.md:3,21` |
