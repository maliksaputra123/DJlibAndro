# Rekonsiliasi Audit Klaim Lintas Siklus (CLAIMS-AUDIT.md)

Terakhir diperbarui: 2026-11-11 (Siklus 4)
Melanjutkan catatan Siklus 2 (`V1-V14`) dengan pemeriksaan fakta Siklus 3 vs Siklus 4 pada disk:

---

## Klaim Siklus 3 yang Terbantahkan & Diperbaiki di Siklus 4

| Klaim Siklus 3 | Fakta di Disk saat Resumption (`W1-W11`) | Tindakan & Bukti Perbaikan Siklus 4 |
|---|---|---|
| "`0` non-wizard hardcoded UI strings" (`80`-`91` / `150+` strings) | `scripts/audit_f7_strings.py` ternyata mengecualikan seluruh `*ViewModel.kt`, menyembunyikan pesan error & toast hardcoded di `SoundCloudUrlHelper`, `SourcesViewModel`, `LibraryViewModel`, `CratesViewModel`; `strings.xml` asli berjumlah 199 -> kini `212` (`208` `<string>` + `4` `<plurals>`) pasca `W4` & `84455f6` | Pengecualian `*ViewModel.kt` dicabut di `5f317b8` (`AU-COPY-2`); 12+ error strings diekstrak ke `strings.xml` (`212` entri total, `0` unused, `0` violations). |
| "`L1-L9` teraudit komersial & `SEAMS-I1-I12` lulus penuh" | `L1..L9.md` hanyalah stub ~400 byte; `SEAMS-I1-I12.md` mencantumkan 5 nama tes fiktif yang tidak eksis di codebase | `W6` (`477cf7a`) menulis seam nyata (`VerticalSeamI1ToI8Test`, `VerticalSeamInstrumentedTest`, `test_seams_i9_i10.py`) & `scripts/verify_cited_tests.py` RED->GREEN; `W8` menulis ulang `L1..L9.md` berdasarkan telaah baris kode nyata (Law 13). |
| "`BUKU-CAKUPAN.md` 100% ditinjau per baris" | Mengutip 7 nama kelas tes fiktif (`NavigationTest`, `DatabaseDaoTest`, `UiComponentTest`, `DjRepositoryTest`, `InboxScreenTest`, `MyTagSheetTest`, `MigrationTest`) & angka statis usang `111`/`195` | `BUKU-CAKUPAN.md` Siklus 4 direkonsiliasi langsung dengan `git ls-files` (`341` pra-W8 -> `350` file terlacak pasca `REL-2`) dan hanya mencantumkan kelas tes yang terbukti ada oleh `verify_cited_tests.py`. |
| "Security & Desktop `DONE`" | `LinkValidator` rentan redirect ke IP LAN / DNS rebinding tanpa batas body; Desktop `index.html` belum memiliki CSP `<meta>`, layout 800px kolaps `.track-info`, belum ada single-instance mutex & live XSS WebView2 test | Ditutup di `W7` (`21e3781` `AU-SEC-1`) dan `W11` (`40a6db4` `AU-DESK-1`). |
| "Main-thread shuffle & scroll jank selesai" | `PlaybackContext` menyusun shuffle 10k ID sinkron di main thread (`67.30ms` di J7); `InboxScreen` belum mengisolasi `playbackStatus`/`selectedIdsState` dan `SettingsScreen` gagal pada `fontScale = 1.5f`; `InboxBottomOverlays` membunuh Undo Snackbar di track terakhir | Ditutup di `W2` (`a89d4f6`), `W1` (`3104ad9`), dan `W6` (`477cf7a`). Uji target GPU & baterai pada HP fisik `PHY-J7` dilabeli jujur **`PENDING-PHY`** (Charter `C30`). |
