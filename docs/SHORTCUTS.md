# Shortcut Keyboard — Rekordbox 7 vs VirtualDJ (`Keyboard - RB-Style.xml`)

File mapper: [Keyboard - RB-Style.xml](file:///d:/rekord%20to%20vdj/files/Mappers/Keyboard%20-%20RB-Style.xml) (`device="KEYBOARD"`), disusun dari preset bawaan VirtualDJ `[(Rekordbox compat.)]` dan dilengkapi shortcut Rekordbox 7 Performance Mode.

> **Catatan:** Di VirtualDJ, pilih `Keyboard - RB-Style` pada `Settings → Controllers → Keyboard` (atau lewat script `Import-VDJProfile.ps1`). Seluruh verb VDJscript sudah diverifikasi terhadap `English.xml` internal VDJ 2026 b9644 kecuali yang bertanda `# UNVERIFIED`.

---

## 1. Kontrol Deck (Deck 1 Kiri / Deck 2 Kanan)

| Fungsi Rekordbox 7 | Deck 1 | Deck 2 | Aksi VDJscript (`Keyboard - RB-Style.xml`) | Status Verifikasi |
|---|---|---|---|---|
| **Play / Pause** | `Z` | `N` | `deck 1 play_pause` / `deck 2 play_pause` | Terverifikasi `English.xml` |
| **Cue (CDJ-style)** | `A` | `H` | `deck 1 cue_stop` / `deck 2 cue_stop` | Terverifikasi `English.xml` |
| **Kembali ke Awal Lagu** | `SHIFT+A` | `SHIFT+H` | `deck 1 goto_start` / `deck 2 goto_start` | Terverifikasi `English.xml` |
| **Beat Sync** | `Q` | `Y` | `deck 1 sync` / `deck 2 sync` | Terverifikasi `English.xml` |
| **Set Master Deck** | `SHIFT+Q` | `SHIFT+Y` | `deck 1 masterdeck` / `deck 2 masterdeck` | Terverifikasi `English.xml` |
| **Pitch Bend + / -** | `W` / `E` | `U` / `I` | `deck N pitch_bend +2%` / `-2%` | Terverifikasi `English.xml` |
| **Pitch Slider + / -** | `SHIFT+W` / `SHIFT+E` | `SHIFT+U` / `SHIFT+I` | `deck N pitch +0.5%` / `-0.5%` | Terverifikasi `English.xml` |
| **Slip Reverse (tahan)** | `S` | `J` | `deck 1 dump while_pressed` / `deck 2 dump while_pressed` | Terverifikasi `English.xml` |
| **Jump Reverse / Forward** | `CTRL+R` / `CTRL+T` | `CTRL+O` / `CTRL+P` | `deck N goto -2` / `goto +2` | Terverifikasi `English.xml` |
| **Master Tempo (Key Lock)** | `SHIFT+5` | `SHIFT+0` | `deck 1 master_tempo` / `deck 2 master_tempo` | Terverifikasi `English.xml` |

---

## 2. Hot Cues & Loops

| Fungsi Rekordbox 7 | Deck 1 | Deck 2 | Aksi VDJscript | Status Verifikasi |
|---|---|---|---|---|
| **Hot Cue 1–4** | `1`, `2`, `3`, `4` | `6`, `7`, `8`, `9` | `deck N hot_cue 1..4` | Terverifikasi `English.xml` |
| **Hapus Hot Cue 1–4** | `CTRL+SHIFT+1..4` | `CTRL+SHIFT+6..9` | `deck N delete_cue 1..4` | Terverifikasi `English.xml` |
| **Loop In** | `D` | `K` | `deck 1 loop_in` / `deck 2 loop_in` | Terverifikasi `English.xml` |
| **Loop Out** | `F` | `L` | `deck 1 loop_out` / `deck 2 loop_out` | Terverifikasi `English.xml` |
| **Reloop / Exit** | `G` | `;` | `deck 1 reloop_exit` / `deck 2 reloop_exit` | `;` `# UNVERIFIED` (perlu tes tombol fisik `;` di layout US/ID) |

---

## 3. Browser, Track Loading & Tampilan

| Fungsi Rekordbox 7 | Shortcut | Aksi VDJscript | Status Verifikasi |
|---|---|---|---|
| **Scroll Atas / Bawah** | `UP` / `DOWN` | `browser_scroll -1` / `browser_scroll +1` | Terverifikasi `English.xml` |
| **Fokus Folder / Daftar Lagu** | `LEFT` / `RIGHT` | `browser_window 'folders'` / `browser_window 'songs'` | Terverifikasi `English.xml` |
| **Pindah Fokus Folder ↔ Lagu** | `TAB` | `browser_window 'folders,songs'` | Terverifikasi `English.xml` |
| **Buka Folder / Muat ke Deck Aktif** | `RETURN` | `browser_enter` | Terverifikasi `English.xml` |
| **Load Lagu ke Deck 1 / Deck 2** | `SHIFT+LEFT` / `SHIFT+RIGHT` | `deck 1 load` / `deck 2 load` | Terverifikasi `English.xml` |
| **Instant Doubles (Clone Deck)** | `CTRL+SHIFT+LEFT` / `CTRL+SHIFT+RIGHT` | `deck 1 clone_from_deck` / `deck 2 clone_from_deck` | Terverifikasi `English.xml` |
| **Load Lagu Prev / Next** | `ALT+Q` / `ALT+A` (D1), `ALT+Y` / `ALT+H` (D2) | `deck N load_previous` / `deck N load_next` | Terverifikasi `English.xml` |
| **Undo Track Load** | `CTRL+Z` | `undo_load any` | Terverifikasi `English.xml` |
| **Cari di Koleksi** | `ALT+F` | `search` | Terverifikasi `English.xml` |
| **Info Tag Track** | `CTRL+I` | `browsed_file_info` | Terverifikasi `English.xml` |
| **Toggle Layar Browse Penuh** | `SPACE` | `browser_zoom` | `# UNVERIFIED` (verifikasi via `Performance.xml` & string binary; tes saat search fokus) |
