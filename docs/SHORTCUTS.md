# Shortcut Keyboard — Rekordbox 7 vs VirtualDJ (`Keyboard - RB-Style.xml`)

File mapper: [Keyboard - RB-Style.xml](file:///d:/rekord%20to%20vdj/files/Mappers/Keyboard%20-%20RB-Style.xml) (`device="KEYBOARD"`), diselaraskan dengan dokumentasi resmi **rekordbox 7.0.5 Default Keyboard Shortcut Reference** (*Performance 1 Preset*, hal. 3–5).

> **Catatan:** Pastikan `Keyboard - RB-Style` terpilih pada `Settings → Controllers → Keyboard`. Seluruh verb VDJscript diverifikasi terhadap `English.xml` VDJ 2026 b9644; tombol bertanda OEM (`;`, `SHIFT+;`, `=`, `-`, `SPACE`) ditandai `# UNVERIFIED` hingga diuji di keyboard fisik Anda.

---

## 1. Kontrol Deck (Deck 1 Kiri / Deck 2 Kanan)

| Fungsi Rekordbox 7 | Deck 1 | Deck 2 | Aksi VDJscript (`Keyboard - RB-Style.xml`) | Status Verifikasi |
|---|---|---|---|---|
| **Play / Pause** | `Z` | `N` | `deck 1 play_pause` / `deck 2 play_pause` | Terverifikasi `English.xml` |
| **Cue (CDJ-style)** | `A` | `H` | `deck 1 cue_stop` / `deck 2 cue_stop` | Terverifikasi `English.xml` |
| **Kembali ke Awal Lagu** | `SHIFT+A` | `SHIFT+H` | `deck 1 goto_start` / `deck 2 goto_start` | Terverifikasi `English.xml` |
| **Beat Sync** | `Q` | `Y` | `deck 1 sync` / `deck 2 sync` | Terverifikasi `English.xml` |
| **Set Master Deck** | `SHIFT+Q` | `SHIFT+Y` | `deck 1 masterdeck` / `deck 2 masterdeck` | Terverifikasi `English.xml` |
| **Pitch Bend - / +** *(diperbaiki Fase K)* | `W` / `E` | `U` / `I` | `deck N pitch_bend -2%` / `+2%` | Terverifikasi `English.xml` |
| **Tempo Slider - / +** *(diperbaiki Fase K)* | `SHIFT+W` / `SHIFT+E` | `SHIFT+U` / `SHIFT+I` | `deck N pitch -0.5%` / `+0.5%` | Terverifikasi `English.xml` |
| **Slip Reverse (tahan)** | `S` | `J` | `deck 1 dump while_pressed` / `deck 2 dump while_pressed` | Terverifikasi `English.xml` |
| **Jump Reverse / Forward** | `CTRL+R` / `CTRL+T` | `CTRL+O` / `CTRL+P` | `deck N goto -2` / `goto +2` | Terverifikasi `English.xml` |
| **Master Tempo (Key Lock)** | `SHIFT+5` | `SHIFT+0` | `deck 1 master_tempo` / `deck 2 master_tempo` | Terverifikasi `English.xml` |

---

## 2. Hot Cues & Loops

| Fungsi Rekordbox 7 | Deck 1 | Deck 2 | Aksi VDJscript | Status Verifikasi |
|---|---|---|---|---|
| **Hot Cue 1–4** | `1`, `2`, `3`, `4` | `6`, `7`, `8`, `9` | `deck N hot_cue 1..4` | Terverifikasi `English.xml` |
| **Hapus Hot Cue 1–4** | `CTRL+SHIFT+1..4` | `CTRL+SHIFT+6..9` | `deck N delete_cue 1..4` | Terverifikasi `English.xml` |
| **Loop In / Out** | `D` / `F` | `K` / `L` | `deck N loop_in` / `loop_out` | Terverifikasi `English.xml` |
| **Reloop / Exit** | `G` | `;` | `deck 1 reloop_exit` / `deck 2 reloop_exit` | `;` `# UNVERIFIED` |
| **Halve / Double Loop** | `SHIFT+D` / `SHIFT+G` | `SHIFT+K` / `SHIFT+;` | `deck N loop_half` / `loop_double` | `SHIFT+;` `# UNVERIFIED` |
| **Auto Beat Loop ON/OFF** | `SHIFT+F` | `SHIFT+L` | `deck 1 loop` / `deck 2 loop` | Terverifikasi `English.xml` |
| **Beat Loop 1/2, 1, 2, 4, 8** | `CTRL+1..5` | `CTRL+6..0` | `deck N loop 0.5 / 1 / 2 / 4 / 8` | Terverifikasi `English.xml` |

---

## 3. Sampler, Waveform Zoom, Browser & Recording

| Fungsi Rekordbox 7 | Shortcut | Aksi VDJscript | Status Verifikasi |
|---|---|---|---|
| **Sampler Play Slots 1–4** | `X`, `C`, `V`, `B` | `sampler_play 1..4` | Terverifikasi `English.xml` |
| **Sampler Stop Slots 1–4** | `SHIFT+X/C/V/B` | `sampler_stop 1..4` | Terverifikasi `English.xml` |
| **Waveform Zoom In / Out / Reset** | `=` / `-` / `SHIFT+=` | `zoom -10%` / `zoom +10%` / `setting rhythmZoom 0.250` | `=`/`-` `# UNVERIFIED` |
| **Scroll Atas / Bawah** | `UP` / `DOWN` | `browser_scroll -1` / `browser_scroll +1` | Terverifikasi `English.xml` |
| **Fokus Folder / Lagu / Toggle** | `LEFT` / `RIGHT` / `TAB` | `browser_window 'folders'` / `'songs'` / `'folders,songs'` | Terverifikasi `English.xml` |
| **Buka Folder / Muat ke Deck Aktif** | `RETURN` | `browser_enter` | Terverifikasi `English.xml` |
| **Load Lagu ke Deck 1 / Deck 2** | `SHIFT+LEFT` / `SHIFT+RIGHT` | `deck 1 load` / `deck 2 load` | Terverifikasi `English.xml` |
| **Instant Doubles (Clone Deck)** | `CTRL+SHIFT+LEFT` / `RIGHT` | `deck 1 clone_from_deck` / `deck 2 clone_from_deck` | Terverifikasi `English.xml` |
| **Load Lagu Prev / Next** | `ALT+Q`/`A` (D1), `ALT+Y`/`H` (D2) | `deck N load_previous` / `load_next` | Terverifikasi `English.xml` |
| **Undo Track Load** | `CTRL+Z` | `undo_load any` | Terverifikasi `English.xml` |
| **Locate Folder / Tag List (Sidelist)** | `CTRL+L` / `CTRL+SHIFT+L` | `browser_gotofolder` / `browser_window 'sidelist'` | Terverifikasi `English.xml` |
| **Cari di Koleksi / Info Tag** | `ALT+F` / `CTRL+I` | `search` / `browsed_file_info` | Terverifikasi `English.xml` |
| **Start / Pause Recording** | `CTRL+RETURN` | `record` | Terverifikasi `English.xml` |
| **Toggle Layar Browse Penuh** | `SPACE` | `browser_zoom` | `# UNVERIFIED` |
