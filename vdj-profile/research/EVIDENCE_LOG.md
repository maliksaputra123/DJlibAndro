# Evidence Log — Riset Paritas Rekordbox 7 vs VirtualDJ 2026 (DDJ-FLX4)

Dokumen ini mencatat seluruh sumber primer & sekunder yang diunduh, diverifikasi, dan dijadikan rujukan untuk [docs/RB7_FULL_PARITY_MATRIX.md](../docs/RB7_FULL_PARITY_MATRIX.md) serta implementasi profil `vdj-rekordbox7-flx4`.

> **Catatan repositori:** File mentah (`.pdf`, `.html`, `.xml`) disimpan di `research/raw/` yang masuk `.gitignore` agar hak cipta manual pihak ketiga tidak ter-commit ke Git.

---

## 1. Daftar Sumber Resmi & Terverifikasi

| Kode | Judul Sumber | URL Resmi | Versi / Cakupan | Status Pembacaan |
|---|---|---|---|---|
| **RB730** | *rekordbox 7.3.0 Operating Instructions (EN)* | `https://cdn.rekordbox.com/files/20251202145921/rekordbox7.3.0_manual_EN.pdf` | v7.3.0, 267 hlm | Dibaca penuh (PERFORMANCE mode hlm. 127–228, Preferences hlm. 230–252, Menu list hlm. 253–258) |
| **RB728** | *rekordbox 7.2.8 Operating Instructions (EN)* | `https://cdn.rekordbox.com/files/20251021162205/rekordbox7.2.8_manual_EN.pdf` | v7.2.8 | Diunduh sebagai pembanding nomor halaman (~6–9 hlm lebih awal dari RB730) |
| **FLX4M** | *Pioneer DJ DDJ-FLX4 Instruction Manual (EN)* | `https://docs.pioneerdj.com/Manuals/DDJ_FLX4_DRI1798A_manual/` (`DDJ-FLX4_manual_EN.pdf`) | Rev. DRI1798A, 165 hlm | Dibaca penuh (Part Names & Functions hlm. 11–36, Performance Pads hlm. 56–65, Beat FX / Smart CFX / Smart Fader hlm. 68–76, Settings hlm. 77–80) |
| **PADED** | *rekordbox 7.2.8 Pad Editor Operation Guide (EN)* | `https://cdn.rekordbox.com/files/20251021163547/rekordbox7.2.8_pad_editor_operation_guide_EN.pdf` | v7.2.8, 14 hlm | Dibaca penuh (seluruh daftar fungsi Pad Editor hlm. 10–13) |
| **RBKBD** | *rekordbox 7.0.5 Default Keyboard Shortcut Reference (EN)* | `https://cdn.rekordbox.com/files/20240924115438/rekordbox7.0.5_default_keyboard_shortcut_reference_EN.pdf` | v7.0.5, 10 hlm | Dibaca penuh (Performance 1 Preset hlm. 3–5, Browser/Export/View hlm. 6–10) |
| **VDJVRB** | *VirtualDJ Official VDJScript Verbs Reference* | `https://www.virtualdj.com/manuals/virtualdj/appendix/vdjscriptverbs.html` | 925 verb ter-parse | Diunduh & di-parse lokal (`research/raw/vdj_verbs.html`) |
| **VDJOPT** | *VirtualDJ Official Options List* | `https://www.virtualdj.com/manuals/virtualdj/appendix/optionslist.html` | 463 opsi ter-parse | Diunduh & di-parse lokal (`research/raw/vdj_options.html`) |
| **VDJPAD** | *VirtualDJ Official Pads & Pads Editor Manual* | `https://www.virtualdj.com/manuals/virtualdj/interface/pads.html` & `.../padseditor.html` | VDJ 2026 | Diunduh lokal (`vdj_pads.html`, `vdj_padseditor.html`) |
| **VDJFXDB** | *VirtualDJ 2026 FX + Parameters Database* (Forum Teknis Resmi VDJ) | `https://virtualdj.com/forums/266455/VirtualDJ_Technical_Support/VDJ_2026_FX_%2B_parameters_%28database%29.html` | 53 efek VDJ 2026 lengkap dengan nomor slider & tombol | Diunduh & di-parse lokal (`vdj_2026_fx_db.html`) |
| **DJKBFX** | *Pedro Estrela DJ Knowledge Base — Effects Cross-Reference* | `https://pestrela.github.io/dj_kb/effects/` | Perbandingan DSP/efek Pioneer vs VDJ/Traktor | Diunduh lokal (`dj_kb_effects.html`) |
| **MIXXXFLX4** | *Mixxx Official Pioneer DDJ-FLX4 MIDI Preset* | `https://raw.githubusercontent.com/mixxxdj/mixxx/main/res/controllers/Pioneer-DDJ-FLX4.midi.xml` | 281 MIDI input controls, 112 MIDI output LEDs | **PERINGATAN JUJUR:** PDF *List of MIDI Messages* resmi Pioneer/AlphaTheta (`pioneerdj.com` / `support.alphatheta.com`) **TIDAK BISA DIUNDUH** (HTTP 403 Cloudflare, tersimpan sebagai halaman blokir `flx4_midi_article.html` 919 byte). Oleh karena itu, audit kontrol MIDI Bagian B **dicocokkan ke Mixxx (`mixxx_flx4.midi.xml`) + manual `FLX4M` saja**, dan **tidak diklaim 100% terhadap MIDI list resmi Pioneer**. |
| **VDJLIVE** | *Inspeksi Read-Only Instalasi Lokal VirtualDJ 2026 b9644* | `C:\Users\Gram\AppData\Local\VirtualDJ\settings.xml` | VDJ 2026 b9644 | Inspeksi read-only nilai live `padsPagesChanged`, `crossfaderCurve`, `keyDisplay`, `eqMode`, `fxProcessing`, dll. |

---

## 2. Catatan Pemetaan Klaim Kunci ke Sumber

- **T1 / T8 / T9 (8 Pad Modes DDJ-FLX4):** **FLX4M** hlm. 17–18, 56–65 (HOT CUE / KEYBOARD, PAD FX1 / PAD FX2, BEAT JUMP / BEAT LOOP, SAMPLER / KEY SHIFT) & **PADED** hlm. 10–13. Live VDJ `padsPagesChanged` (**VDJLIVE**): `PIFLX4-page1=hotcues`, `page2=RB Pad FX 1`, `page4=keycue`, `page5=RB Loops`, `page6=Stems R`, `page7=Stems S`, `page0=Stems R`, `page3=Stems R`.
- **T3 (`SHIFT + BEAT SYNC` = Tempo Range):** **FLX4M** hlm. 17 & 21 (`±6%` → `±10%` → `±16%` → `WIDE`); **MIXXXFLX4** (`0x90 0x60` `cycleTempoRange`); **VDJVRB** (`pitch_range`).
- **T4 (`SHIFT + PLAY/PAUSE`):** **FLX4M** hlm. 23 menegaskan `SHIFT + PLAY/PAUSE` = Stutter hanya berlaku di Serato DJ Lite/Pro, **tidak** memiliki fungsi di rekordbox.
- **T5 (`SHIFT + CUE`):** **FLX4M** hlm. 18 (`Return to start of track`); **VDJVRB** (`goto_start`).
- **T6 (`SHIFT + BEAT FX ON/OFF`):** **FLX4M** hlm. 32 & 69 (`Release FX ON/OFF`); **RB730** hlm. 183–188.
- **T7 (`SHIFT + LOAD 1/2` & `SHIFT + BROWSE`):** **FLX4M** hlm. 12–13 (`SHIFT+LOAD1` = Related Tracks, `SHIFT+LOAD2` = Enlarged Browse View, `SHIFT+BROWSE turn` = Enlarged Waveform Zoom, `SHIFT+BROWSE press` = Switch tree/track list & close folder).
- **4 Mode Efek RB7:** **RB730** hlm. 183–194 (Beat FX Single/Multi, Sound Color FX Single/Multi + Smart CFX 8 preset di **FLX4M** hlm. 70, Release FX + `Apply RELEASE FX on CFX` di **RB730** hlm. 243, Merge FX MFX1–4 di **RB730** hlm. 191–194).
- **Pad FX 1 Default RB7:** **RB730** hlm. 134 (1=`SWEEP 50`, 2=`ECHO 1/1`, 3=`SLIP LOOP 1/4`, 4=`DELAY 1/1`, 5=`SLIP LOOP 1/2`, 6=`FILTER LFO 4/1`, 7=`[R] BACKSPIN 1/1`, 8=`[R] ECHO 1/8`).
- **Pad FX 2 FLX4:** **FLX4M** hlm. 58 (Slot Q–X, SHIFT=Y–AF) & hlm. 124 (contoh preset Pad FX 2: `SLIP LOOP 1/4, 1/2, 1/1`, `R.ECHO 3/4`, `TRANS 1/8, 1/4, 1/2`, `R.ECHO 1/2`).
- **Beat Jump Default FLX4:** **FLX4M** hlm. 59–60 (`-1/+1/-2/+2/-4/+4/-8/+8` beats; `SHIFT+Pad7/8` = ubah ukuran lompatan). Di VDJ **VDJVRB**: `goto -1` / `goto +1` dst. (dan `beatjump` / `beatjump_select` / `beatjump_pad`).
- **Key Shift Default FLX4:** **FLX4M** hlm. 65 (`+4,+5,+6,+7` baris atas, `±0,+1,+2,+3` baris bawah, `SHIFT+7/8` geser range) & **PADED** hlm. 12 (`KEY SYNC`, `KEY RESET`, `SEMITONE UP/DOWN`). Di VDJ **VDJVRB**: `key_move`, `key_match_button`, `key_smooth`.
- **`crossfaderCurve` valid values:** **VDJVRB** (`crossfader_curve`: `"smooth"`, `"full"`, `"scratch"`, `"cut"`, atau `0%..100%`).

---

## 3. Audit Spot-Check Acak (Fase G7 — 20 Klaim Terverifikasi Silang)

Audit otomatis & silang pada **2026-12-06** terhadap 20 klaim acak dari `docs/RB7_FULL_PARITY_MATRIX.md` (mencakup kategori A–F) langsung ke sumber primer lokal (`vdj_verbs.html`, `vdj_options.html`, `vdj_2026_fx_db.html`, `mixxx_flx4.midi.xml`, `rekordbox7.0.5_default_keyboard_shortcut_reference_EN.pdf`, `settings/settings.keep.json`):

- **Temuan Awal Sebelum Koreksi:** **13 / 20 LULUS, 7 / 20 SALAH** (seluruh 7 kesalahan berupa nama opsi/verb VDJ yang tidak ada di `VDJOPT`/`VDJVRB` — semuanya telah dikoreksi di `docs/RB7_FULL_PARITY_MATRIX.md`).
- **Hasil Setelah Koreksi:** **20 / 20 LULUS (100%)**.

| # | ID | Klaim yang Diaudit | Sumber Primer (Kode + Lokasi) | Sebelum Koreksi | Koreksi / Hasil Akhir |
|---|---|---|---|---|---|
| 1 | `A03` | `filter_selectcolorfx`, `effect_colorfx`, `colorfx_slider` | `VDJVRB` (`vdj_verbs.html`) | ✅ LULUS | ✅ LULUS |
| 2 | `A05` | `is_releasefx` verb | `VDJVRB` (`vdj_verbs.html`) | ✅ LULUS | ✅ LULUS |
| 3 | `A06` | `MergeFX` ada di VDJ 2026 | `VDJFXDB` (`vdj_2026_fx_db.html`) | ✅ LULUS | ✅ LULUS |
| 4 | `A07` | `fxProcessing=Post-fader` | `VDJOPT` + `settings.keep.json` | ✅ LULUS | ✅ LULUS |
| 5 | `A15` | `Cut` & `Choppa` ada di VDJ 2026 | `VDJFXDB` (`vdj_2026_fx_db.html`) | ✅ LULUS | ✅ LULUS |
| 6 | `A23` | `FDR Ring` ada di VDJ 2026 | `VDJFXDB` (`vdj_2026_fx_db.html`) | ✅ LULUS | ✅ LULUS |
| 7 | `B03` | `SHIFT+Rotary` turn = `0xB6 0x64` (`waveformZoom`) | `MIXXXFLX4` + `FLX4M` hlm. 12 | ✅ LULUS | ✅ LULUS |
| 8 | `B11` | `SHIFT+CUE` = `0x90 0x48` & `goto_start` | `MIXXXFLX4` + `VDJVRB` + `FLX4M` hlm. 18 | ✅ LULUS | ✅ LULUS |
| 9 | `B17` | `SHIFT+BEAT SYNC` = `0x90 0x60` & `pitch_range` | `MIXXXFLX4` + `VDJVRB` + `FLX4M` hlm. 17, 21 | ✅ LULUS | ✅ LULUS |
| 10 | `B20` | Active Loop verb disebut `cue_type` | `VDJVRB` (`vdj_verbs.html`) | ❌ SALAH (`cue_type` tidak ada) | ✅ Dikoreksi → `reloop_exit` / `loop_load` (Saved Loop) |
| 11 | `B30` | `smart_fader` & `effect_mixfx` | `VDJVRB` (`vdj_verbs.html`) | ✅ LULUS | ✅ LULUS |
| 12 | `C02` | Opsi font browser disebut `browserFontSize` | `VDJOPT` (`vdj_options.html`) | ❌ SALAH (`browserFontSize` tidak ada) | ✅ Dikoreksi → `fontSize` |
| 13 | `C07` | Opsi klik waveform disebut `needleDrop` | `VDJOPT` (`vdj_options.html`) | ❌ SALAH (`needleDrop` tidak ada) | ✅ Dikoreksi → `song_pos` (`VDJVRB`) |
| 14 | `C13` | `rampStopTime` & `rampStartTime` | `VDJOPT` (`vdj_options.html`) | ✅ LULUS | ✅ LULUS |
| 15 | `C15` | Opsi sync disebut `smartSync` / `pitchSync` | `VDJOPT` (`vdj_options.html`) | ❌ SALAH (tidak ada di `VDJOPT`) | ✅ Dikoreksi → `autoBPMMatch=no`, `autoPitchLock`, `smartPlay` |
| 16 | `C18` | Opsi headroom disebut `headroom` / `limiter` | `VDJOPT` (`vdj_options.html`) | ❌ SALAH (tidak ada di `VDJOPT`) | ✅ Dikoreksi → `zeroDB` + `autoGain=auto` |
| 17 | `C19` | Opsi EQ kill disebut `eqKill` | `VDJOPT` (`vdj_options.html`) | ❌ SALAH (`eqKill` tidak ada) | ✅ Dikoreksi → `equalizerFrequencySpread=Default`/`Full Kill` + `eq_kill_high/mid/low` |
| 18 | `C25` | `W/E` = Pitch Bend `-`/`+`, `SPACE` = Toggle Layout | `RBKBD` hlm. 3, 5 (`rekordbox7.0.5_...pdf`) | ✅ LULUS | ✅ LULUS |
| 19 | `F06` | Opsi headroom/limiter disebut `limiter` | `VDJOPT` (`vdj_options.html`) | ❌ SALAH (`limiter` tidak ada) | ✅ Dikoreksi → `zeroDB` + `autoGain=auto` |
| 20 | `F08` | `crossfader_hamster` (`VDJVRB`) & `touchWheelBackspin` (`VDJOPT`) | `VDJVRB` + `VDJOPT` | ✅ LULUS | ✅ LULUS |

### 3.2 Audit Spot-Check Acak Sampel #2 (`seed=20261206`, 20 Klaim BARU — 0 Tumpang Tindih dengan Sampel #1)

Sampel acak baru (`System.Random(20261206)`) atas 20 ID yang **belum pernah dicek pada Sampel #1**: `A10, A18, A20, A24, B07, B14, B26, B36, B38, B45, C08, C12, C27, C33, D05, D15, E10, E13, F04, F05`.

- **Hasil Sebelum Koreksi:** **19 / 20 LULUS, 1 / 20 KURANG PRESISI** (`F05`: menulis `eqMode=frequency` huruf kecil & belum menyebut `equalizerFrequencySpread=Default`, padahal di `settings.keep.json` nilainya `eqMode=Frequency` + `equalizerFrequencySpread=Default`).
- **Hasil Setelah Koreksi:** **20 / 20 LULUS (100%)**. Seluruh FX (`MT Delay`, `Phaser`, `Slip Roll`, `Rider`, `Scale Down`, `FDR Tone`), verb (`loop_roll`, `browser_zoom`, `effect_active`, `keycue_pad`, `keycue_pad_page`, `get_key_color`, `slicer`, `filter_selectcolorfx`), dan opsi (`autoCue=skip silence`, `masterTempo=yes`, `eqMode=Frequency`) cocok persis dengan `VDJFXDB`, `VDJVRB`, `VDJOPT`, dan `settings.keep.json`.
- **Audit Otomatis Penuh Seluruh File Profil:** lihat [research/VDJ_SYMBOL_AUDIT.md](VDJ_SYMBOL_AUDIT.md) (`0` verb/opsi salah pada `files/Pads/*.xml`, `Keyboard - RB-Style.xml`, `settings.keep.json`, dan `profile.json`).

---

## 4. Bukti Dokumentasi Sintaks `padfx` Multi-Kata (`RB Pad FX 1/2.xml`)

1. **Dokumentasi Resmi VDJScript Verbs (`VDJVRB` — `vdj_verbs.html`):**
   - Contoh resmi verbatim memakai nama efek multi-kata dengan spasi di dalam tanda kutip:
     - `padfx "echo out" 80% "solostem:vocal"`
     - `padfx "echo out" "mutestem:rhythm"`
   - Di XML pad VDJ, kutip tunggal (`&apos;...&apos;`) setara dengan kutip ganda (`"..."`) sebagai literal string VDJScript.
2. **Inspeksi Instalasi Live VDJ 2026 b9644 (`VDJLIVE` — `Plugins64\native_*.ini`):**
   - Nama internal preset bawaan VDJ mempertahankan spasi: `native_Echo Out.ini`, `native_Slip Roll.ini`, `native_Beat Grid.ini`, `native_Scale Down.ini`, `native_Loop Out.ini`.
3. **Database FX VDJ 2026 (`VDJFXDB` — `vdj_2026_fx_db.html`):**
   - Nama resmi seluruh efek multi-kata yang dipakai di `RB Pad FX 1.xml` & `RB Pad FX 2.xml`: `Echo Out`, `LFO Filter`, `Low Cut Echo`, `Mobius Saw`, `Mobius Tri`, `Enigma Jet`.
4. **Catatan Kehati-hatian:** Pada tag `fxLists` di `settings.xml`, VDJ menyimpan bentuk tanpa spasi (`EchoOut`, `LfoFilter`, `LowCutEcho`, `EnigmaJet`). Karena 5 efek selain `echo out` belum diuji dengar secara live di VDJ 2026 b9644, **varian aman (tanpa spasi & fallback 1-kata)** disiapkan di [docs/TODO_SAYA.md](../docs/TODO_SAYA.md).
