# INVENTARISASI BERKAS ROOT REPOSITORI (INVENTARIS.md)

Tanggal Audit: 2026-10-29  
Auditor: A0 (Integrator) & A6 (Documentation Sanitizer)  
Tujuan: Sanitasi direktori root repositori sesuai Protokol §10 `PENYEMPURNAAN_PROMPT.md` tanpa menghapus riwayat historis.

---

## 1. Tabel Inventaris Berkas Root

| Nama Berkas / Direktori | Tipe | Status Git | Kategori §10 | Tindakan Sanitasi | Lokasi Tujuan / Keterangan |
|---|---|---|---|---|---|
| `app/` | Direktori | Tracked | Source module | Pertahankan di root | Modul utama Android |
| `desktop/` | Direktori | Tracked | Source module | Pertahankan di root | Modul desktop DJ Crate |
| `gradle/` | Direktori | Tracked | Tooling module | Pertahankan di root | Gradle wrapper |
| `scripts/` | Direktori | Tracked | Tooling module | Pertahankan di root | Script automasi |
| `docs/` | Direktori | Tracked | Documentation | Pertahankan di root | Dokumentasi sistem & koordinasi |
| `_uji_adb/` | Direktori | Ignored | Test evidence | Pertahankan di root | Bukti uji ADB & backup fisik |
| `_arsip/` | Direktori | Tracked/Ignored | Archive | Pertahankan di root | Arsip alat eksternal & artefak |
| `build.gradle.kts` | Berkas | Tracked | Config file | Pertahankan di root | Root build config |
| `settings.gradle.kts` | Berkas | Tracked | Config file | Pertahankan di root | Gradle settings |
| `gradle.properties` | Berkas | Tracked | Config file | Pertahankan di root | JVM memory & AndroidX flags |
| `gradlew` | Berkas | Tracked | Config file | Pertahankan di root | Unix gradlew wrapper |
| `gradlew.bat` | Berkas | Tracked | Config file | Pertahankan di root | Windows gradlew wrapper |
| `.gitignore` | Berkas | Tracked | Config file | Pertahankan di root | Aturan ignore git |
| `.gitattributes` | Berkas | Tracked | Config file | Pertahankan di root | Normalisasi EOL CRLF/LF |
| `README.md` | Berkas | Tracked | Canonical spec | Pertahankan di root | Dokumentasi utama repositori |
| `ACUAN.md` | Berkas | Tracked | Canonical spec | Pertahankan di root | Dokumen acuan Android |
| `PRD.md` | Berkas | Tracked | Canonical spec | Pertahankan di root | Product Requirements Document |
| `CHANGELOG.md` | Berkas | Tracked | Canonical spec | Pertahankan di root | Riwayat rilis sistem |
| `RENCANA_FITUR_BARU.md`| Berkas | Tracked | Canonical spec | Pertahankan di root | Spesifikasi teknis fitur baru |
| `PENYEMPURNAAN_PROMPT.md`| Berkas | Tracked | Canonical spec | Pertahankan di root | Spesifikasi penyempurnaan aktif |
| `FIX-1_PROMPT.md` s/d `FIX-17_PROMPT.md` | Berkas (16) | Tracked | Historical prompt | Pindahkan (`git mv`) | `docs/arsip/prompt/` |
| `DESKTOP-1_PROMPT.md` | Berkas | Tracked | Historical prompt | Pindahkan (`git mv`) | `docs/arsip/prompt/` |
| `DESKTOP-2_PROMPT.md` | Berkas | Tracked | Historical prompt | Pindahkan (`git mv`) | `docs/arsip/prompt/` |
| `DESKTOP-2V_PROMPT.md`| Berkas | Untracked | Historical prompt | Pindahkan (`Move-Item`) | `docs/arsip/prompt/` |
| `apple-music.design.md`| Berkas | Tracked | Design spec | Pindahkan (`git mv`) | `docs/design/` (sudah ada duplikat) |
| `Screenshot_2026-10-28_212316.105.mp4` | Berkas | Untracked | Test evidence | Pindahkan (`Move-Item`) | `_uji_adb/penyempurnaan/2026-10-28/` |
| `skills/` | Direktori | Ignored | External tooling | Pindahkan (`Move-Item`) | `_arsip/alat/skills/` |
| `.agent/` | Direktori | Ignored | Local agent skill | Pertahankan / arsipkan | Konfigurasi agent IDE lokal |

---

## 2. Verifikasi Hasil Sanitasi
Setelah pemindahan dilakukan, root repositori hanya akan memuat berkas kanonikal dan konfigurasi proyek resmi sesuai Aturan §10.
Semua dokumen historis tetap dapat diakses di subdirektori `docs/arsip/` dan `_arsip/` dengan integritas riwayat git yang utuh.
