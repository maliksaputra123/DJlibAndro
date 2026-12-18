# Kartu Aplikasi: `djlibandro`

- `id`: `djlibandro`
- `git_repo_path`: `C:\08_VIBECODE_PROJECT\djlibandro`
- `version_source`: `gradle:app/build.gradle.kts`

| Bidang | Nilai |
|---|---|
| Nama | `djlibandro` |
| Jenis | Aplikasi Android (Kotlin + Jetpack Compose) untuk kurasi SoundCloud, MyTag, dan (rencana P3/P5) Local Library + Soulseek |
| Path | `C:\08_VIBECODE_PROJECT\djlibandro` |
| Repo GitHub | `https://github.com/maliksaputra123/DJlibAndro` (`main`) |
| Versi | `1.8.0` (build 31) |
| Status | Aktif (Poles UI U1 2026-12-18, hanya app debug di Poco: Local Library, Soulseek, Settings dirapikan, lihat `laporan\U1-poles-ui.md`; Audit A1 2026-12-18, **belum dirilis, dicek di emulator `PocoX8Pro_API36`**: Settings › Library & PC + Save & Test (slskd asli menjawab "kunci salah" dengan benar), ⚙ di tab Library, kemajuan pencarian Soulseek, judul NavBar tidak tertimpa, istilah dirapikan; 457 tes PASS; Fase P8 2026-12-18: **rilis 1.8.0 build 31 terpasang** di Poco di atas 1.7.0 (1.770 lagu utuh, backup cloud Android sebelum pasang); perbaikan: impor ulang lagu yang pernah dikarantina, Scan cek Download, pencarian Soulseek menunggu slskd selesai, tombol Downloaded/Retry; 437+7 tes lulus. Fase P7 2026-12-17: Local Library menawarkan lagu baru di folder Download (sekali ketuk, file asli tetap), `link_status` SoundCloud sesuai spec, impor tanpa tag pakai nama file asli; 433/433 tes lulus, debug b31 dipasang ulang di Poco. Fase P5 **LULUS**: layar Soulseek + `EncryptedSoulseekTokenStore` AES-GCM + `download.requested`, 431/431 unit test Android + 7/7 `:libcore` lulus, E2E -> `FILE LAGU/_BARU` -> Poco SHA-256 2/2 MATCH, `com.djlibandro.debug` b31 terpasang & release utuh 1.770 lagu; 2026-12-17: pencarian Soulseek dari HP diperbaiki (izin HTTP LAN + baris hasil), E2E asli dari tombol app LULUS, SHA-256 PC = Poco) |
| Perintah build/test | `.\gradlew.bat :libcore:test :app:testDebugUnitTest` / `.\gradlew.bat assembleRelease` |
| Panduan detail | [02-APP-djlibandro.md](../02-APP-djlibandro.md) |
