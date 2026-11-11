# Peta Sistem & Batas Kepercayaan (SYSTEM-MAP.md)

Terakhir diverifikasi: 2026-11-11 (Siklus 4)
Rujukan spesifikasi: `TOTAL_AUDIT_PROMPT.md` Part III §III.2 (diagram (a)-(f), setiap kotak mengutip lokasi `file:line`).

---

## (a) Grafik Modul & Arah Ketergantungan

```mermaid
flowchart TB
    Main[MainActivity / Navigation.kt:69] --> UI[ui/* Screens & ViewModels]
    Main --> Container[AppContainer.kt:17]
    UI --> ViewModels[Inbox/Queue/Library/Sources/CratesViewModel]
    UI --> MyTag[mytag/MyTagRules.kt & MyTagValues.kt]
    ViewModels --> Repo[data/repo/DjRepository.kt:24]
    ViewModels --> Player[player/AudioPreviewPlayer & PlaybackContext]
    ViewModels --> Exporter[crate/DjCrateExporter.kt]
    Container --> Repo
    Container --> SC[data/soundcloud/*]
    Container --> Links[data/links/*]
    Container --> Player
    Repo --> DB[data/db/AppDatabase.kt:40 + DAO/Entity]
    App[DjLibAndroApplication.kt:12] --> Crash[crash/CrashLogger.kt:11]
```

| Paket | Tanggung Jawab | Ketergantungan Ke Bawah | Siklus / Pelanggaran Arah? |
|---|---|---|---|
| `com.djlibandro` (`MainActivity.kt:13`, `Navigation.kt:69`, `AppContainer.kt:17`) | Entrypoint UI, DI singleton manual, routing | `ui`, `player`, `data`, `crash` | Nihil (tidak ada package bawah mengimpor `Navigation` atau `ui/*` kecuali `LibraryQueryBuilder` mengimpor enum `LibrarySortOrder`) |
| `ui/*` (`InboxScreen.kt:112`, `QueueScreen.kt`, `LibraryScreen.kt`, `SettingsScreen.kt:55`) | Komponen & layar Jetpack Compose, ViewModel StateFlow | `data/repo`, `player`, `mytag`, `crate`, `crash` | Bersih pada mayoritas ViewModel via `resolveString` injector `DjViewModelFactory.kt` (kecuali `CratesViewModel.exportCrate` menerima `Context` untuk SAF `ContentResolver`) |
| `player/*` (`AudioPreviewPlayer.kt:58`, `PlaybackContext.kt:115`, `ShuffleOrder.kt:20`, `PlaybackService.kt:18`) | Streaming preview Media3 + MediaSession + shuffle bag `O(N)` | `data/db/entity`, `data/soundcloud/StreamResolver`, `DjLibAndroApplication` (`PlaybackService.kt:85`) | `PlaybackService` mengakses `applicationContext.container` lewat interface aplikasi |
| `data/*` (`DjRepository.kt:24`, `AppDatabase.kt:40`, `LinkValidator.kt`, `SoundCloudClient.kt:73`) | Persistensi SQLite Room v5, jaringan SoundCloud, validasi tautan | `kotlinx.serialization`, `OkHttp`, `Room` | Bersih |
| `mytag/*`, `crate/*`, `crash/*` | Aturan MyTag beku, serialisasi `.djcrate`, log crash lokal | `data/db/entity` (oleh `DjCrateExporter`) | Murni / tanpa UI framework |

---

## (b) Aliran Data: SoundCloud -> Room -> ViewModel -> Compose & Aksi Pengguna

```mermaid
sequenceDiagram
    participant UI as Compose UI (Inbox/Queue/Library)
    participant VM as ViewModel (Inbox/Queue/Library)
    participant SC as SoundCloudScanner / StreamResolver
    participant HTTP as SoundCloudClient / LinkValidator
    participant Repo as DjRepository.kt:24
    participant DB as AppDatabase Room v5

    UI->>VM: triggerScan() (InboxViewModel.kt:185)
    VM->>SC: scanAllActiveSources()
    SC->>HTTP: getCollection() + LinkExtractor.kt
    SC->>Repo: insertTrack / updateTracks / insertLink
    Repo->>DB: Room withTransaction() (DjRepository.kt:26)
    DB-->>Repo: Flow<PagingData> & Flow<List<Long>> invalidation
    Repo-->>VM: StateFlow orderedIds & pagedTracks
    VM-->>UI: derivedStateOf & LazyColumn items (InboxScreen.kt:444)
    UI->>VM: moveSelectedToQueue() / markDone()
    VM->>Repo: updateTracksState / updateTrackState (DjRepository.kt:142,149)
```

---

## (c) Skema Database Room v5 (`AppDatabase.kt:25-118`)

| Tabel | Kunci Utama | Foreign Key / Indeks | Lokasi Definisi |
|---|---|---|---|
| `sources` | `id` (auto) | `sc_id`, `kind`, `resume_cursor`, `pending_newest_sc_track_id` | `SourceEntity.kt`, `SourceDao.kt:13` |
| `tracks` | `id` (auto) | `sc_track_id`, `state` (`inbox`/`queue`/`library`), tag `MyTag`, kolom legacy `bpm`/`key` | `TrackEntity.kt`, `TrackDao.kt:1` |
| `track_sources` | `(track_id, source_id)` | FK ke `tracks` & `sources`, indeks `acted_at` (`MIGRATION_2_3`) | `TrackSourceCrossRef.kt`, `TrackDao.kt:107` |
| `links` | `id` (auto) | FK ke `tracks`, `category` (`download`/`social`), `status` (`unchecked`/`alive`/`dead`/`blocked`/`error`) | `LinkEntity.kt`, `LinkDao.kt:1` |
| `crates` & `crate_tracks` | `id` / `(crate_id, track_id)` | Koleksi crate **Library** (terisolasi dari Queue) | `CrateEntity.kt`, `CrateDao.kt:14` |
| `download_crates` & `download_crate_tracks` | `id` / `(crate_id, track_id)` | Indeks unik `uuid`; FK `CASCADE` ke `download_crates` & `tracks` (`MIGRATION_4_5` `AppDatabase.kt:110-117`) | `DownloadCrateEntity.kt`, `DownloadCrateDao.kt:1` |
| `settings` | `key` | Kunci `haptics_enabled`, `shuffle_enabled`, `soundcloud_client_id`, `fix3_rescan_sources_done` | `SettingEntity.kt`, `SettingsDao.kt:11` |

---

## (d) Aliran Audio Player, MediaSession & ShuffleOrder

```mermaid
flowchart LR
    Tap["UI Tap Play / Next (Inbox/Queue/LibraryViewModel)"] --> Launcher["TrackPlaybackLauncher.kt:24"]
    Launcher --> Resolver["StreamResolver.kt:29 (progressive -> hls)"]
    Resolver --> Player["AudioPreviewPlayer.kt:58 (ExoPlayer)"]
    Player --> Fwd["DjForwardingPlayer.kt:13 -> MediaSession"]
    Fwd --> Service["PlaybackService.kt:18 (exported=false, mediaPlayback FGS)"]
    Tap --> Ctrl["PlaybackController.kt:115 (buildMutex + Dispatchers.Default)"]
    Ctrl --> Bag["ShuffleOrder.kt:20 (Fisher-Yates + O(N) Artist Spread)"]
```

---

## (e) Aliran Lintas Platform `.djcrate` JSON v1 (Android <-> Desktop)

```mermaid
flowchart LR
    And["Android Queue/Crates (CratesViewModel.kt)"] --> Exp["DjCrateExporter.kt (UTF-8 JSON v1)"]
    Exp --> SAF["SAF CreateDocument (.djcrate)"]
    SAF --> Win["Windows Desktop UI (desktop/web/index.html + app.js)"]
    Win --> Bridge["pywebview JS->Python Api (desktop/app/main.py)"]
    Bridge --> Parser["crate_file.py: depth<=64, strip ctrl/bidi, http/https only"]
    Parser --> Store["store.py: _state_lock, atomic temp write, state.json"]
    Store --> Open["opener.py: webbrowser.open + 300ms pacing"]
```

---

## (f) Daftar Batas Kepercayaan Eksternal (Trust Boundaries)

| Batas | Input / Risiko | Mekanisme Pengaman & Lokasi Kode |
|---|---|---|
| **1. SoundCloud API v2** | JSON tak bertipe / perubahan skema / HTTP 429 & 401 | `soundCloudJson` lenient serializer (`SoundCloudDto.kt:11`), retry `5xx` & refresh 401 (`SoundCloudClient.kt:166-248`), error mapping ke `R.string` |
| **2. Link Validator HTTP/DNS** | URL sewenang-wenang dari deskripsi SoundCloud (SSRF, DNS rebinding, redirect ke LAN, respons raksasa) | Skema `http/https` only, blokir `localhost`/`.local`/`.internal`, CIDR parser IPv4/IPv6/hex/oktal/decimal, `SafeDns`, redirect loop manual maks 5 hop, batas baca 64 KB (`LinkValidator.kt`) |
| **3. Intent Browser Eksternal Android** | Tautan rusak / tidak ada browser terpasang | `try/catch` + Toast ramah `R.string.player_unable_open_link` (`Navigation.kt:234-241`, `InboxScreen.kt:500-506`) |
| **4. MediaSession & Android Components** | Component external binding ke foreground service | `<service android:name=".player.PlaybackService" android:exported="false">` (`AndroidManifest.xml:33`) |
| **5. Berkas `.djcrate` Impor Desktop** | Payload XSS `<img onerror>`, `javascript:`, JSON dalam `>64`, path traversal `../../`, kontrol/bidi Unicode | Strict CSP `<meta>` (`desktop/web/index.html`), 0 `innerHTML` & guard `artworkUrl` (`desktop/web/app.js`), parser iteratif & validator skema (`crate_file.py`), path validation pada `import`/`rename`/`list` (`store.py`) |
| **6. Desktop Single-Instance & Opener** | Race kondisi dua instance menimpa `state.json`; tab bomb >25 link | Mutex kernel32 `SingleInstanceGuard` (`main.py`), konfirmasi modal JS bila link > 25 (`app.js`), `webbrowser.open` hanya `http/https` (`opener.py`) |
