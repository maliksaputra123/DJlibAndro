# REGISTER KEPUTUSAN MENUNGGU (PENDING DECISIONS)
Tanggal: 2026-11-11
Siklus: Siklus 4 (Dokumen kanonik detail ada di [`docs/koordinasi/KEPUTUSAN-MENUNGGU.md`](koordinasi/KEPUTUSAN-MENUNGGU.md))
Status: PROVISIONAL (Menunggu Tinjauan & Keputusan Akhir Malik untuk `KM-01`..`KM-05`; `KM-06` **CLOSED**)

Sesuai dengan ketentuan `TOTAL_AUDIT_PROMPT.md` Part 0.D (Rule Charter), seluruh butir yang memerlukan keputusan atau validasi langsung dari Malik diringkas di bawah ini dan dirinci lengkap (termasuk tabel 1:1 `KM-01`, panduan `keytool` `KM-02`, serta daftar cek fisik `KM-04`/`KM-05`) di [`docs/koordinasi/KEPUTUSAN-MENUNGGU.md`](koordinasi/KEPUTUSAN-MENUNGGU.md).

---

## Daftar Keputusan Menunggu (Ringkasan Sinkron Siklus 4)

| ID | Topik & Butir | Konteks & Pertanyaan untuk Malik | Nilai Default yang Diterapkan | Status |
|---|---|---|---|---|
| **KM-01** | Tabel Terjemahan Wizard MyTag (C13, F7) | Seluruh string chrome UI telah berada di `strings.xml` (212 entri, `0` pelanggaran `audit_f7_strings.py`). Apakah tabel terjemahan 42 literal bahasa Indonesia (`33` pertanyaan + `1` catatan + `4` pasangan Energi) di [`docs/koordinasi/KEPUTUSAN-MENUNGGU.md`](koordinasi/KEPUTUSAN-MENUNGGU.md) disetujui untuk diintegrasikan? | Konten wizard di `MyTagRules.kt` dan `MyTagValues.kt` tetap beku; gerbang G1 berlabel `IMPLEMENTED-EXCEPT-WIZARD`. | **PROVISIONAL** |
| **KM-02** | Rotasi Password Keystore Rilis (F6) | Fallback password literal telah dihapus dari `app/build.gradle.kts` dan build rilis gagal aman bila `keystore.properties` tidak ditemukan. Apakah Malik ingin melakukan rotasi password lokal via `keytool -storepasswd` karena riwayat git lama pernah mencatat password lama? | Memakai keystore lokal via `keystore.properties` (diabaikan di `.gitignore`). | **PROVISIONAL** |
| **KM-03** | Pencadangan Eksternal Keystore Rilis (F15) | Berkas kunci `app/release.jks` dan `keystore.properties` bersifat lokal (untracked). Terverifikasi cadangan lokal ada di `C:\backup\keystore\` (`release.jks` & `keystore.properties`, dicek 2026-12-17) agar pembaruan `install -r` pada **Poco X8 Pro** tidak pernah terblokir. | Cadangan lokal terverifikasi di `C:\backup\keystore\`; salinan media terpisah tetap disarankan. | **PROVISIONAL** |
| **KM-04** | Validasi Rasa Fisik & Kinerja pada HP J7 (Historis) | Samsung Galaxy J7 Prime (`PHY-J7`) sudah pensiun; target aktif kini **Poco X8 Pro** (`9XOJCIHAQGNBT8VW`, sudah teruji fisik pada v1.6.3 dan v1.6.4). | Tidak relevan lagi untuk J7 Prime. | **OBSOLETE (J7 pensiun)** |
| **KM-05** | Konfirmasi Target Kinerja Shuffle S13 pada Exynos 7870 (Historis) | Samsung Galaxy J7 Prime (`PHY-J7`) sudah pensiun; target aktif kini **Poco X8 Pro** (120 Hz). | Tidak relevan lagi untuk J7 Prime. | **OBSOLETE (J7 pensiun)** |
| **KM-06** | Penonaktifan Aturan Lint `LocalContextGetResourceValueCall` | **SELESAI (Siklus 4 W3):** `disable += "LocalContextGetResourceValueCall"` telah dihapus dari `app/build.gradle.kts` dan seluruh 15 pemanggilan di `CrateDetailScreen.kt`, `InboxScreen.kt`, dan `QueueScreen.kt` diperbaiki menggunakan `LocalResources.current`. `lintDebug`: `0 errors`. | Aturan lint kembali aktif; seluruh resource lookup memakai `LocalResources.current`. | **CLOSED (W3)** |


---

## Log Otorisasi

- *Catatan*: Keputusan terkait pencadangan database `djlibandro.db` pada tingkat OS (Google Cloud Backup dan `adb backup`) telah disahkan secara final oleh Malik pada 2026-10-31 (Charter C36 / Priority Fix F2) dan telah dicatat secara permanen di `docs/KEPUTUSAN.md` (tidak berstatus provisional).
