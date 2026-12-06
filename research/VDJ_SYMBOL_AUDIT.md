# Audit Otomatis Verb & Opsi VirtualDJ (`VDJ_SYMBOL_AUDIT.md`)

Diekstrak otomatis dari `files/Pads/*.xml`, `files/Mappers/Keyboard - RB-Style.xml`, `settings/settings.keep.json`, `profile.json`, dan `files/Skins/RB7 Performance.zip` (`skin.xml`), lalu dicocokkan satu per satu dengan `research/raw/vdj_verbs.html` (**VDJVRB**) dan `research/raw/vdj_options.html` (**VDJOPT**).

- **Hasil File Kustom (`Pads/*.xml`, `Keyboard - RB-Style.xml`, `profile.json`):** **100% ADA** (`0` verb/opsi salah).
- **`settings/settings.keep.json`:** **52/53 ADA** di `VDJOPT`; 1 pengecualian (`PIFLX4-FaderStartStop`) adalah opsi dinamis bawaan controller `PIFLX4` di `<controllers>` live `settings.xml` (bukan typo).
- **`RB7 Performance.zip/skin.xml`:** 7 simbol tidak tercantum di tabel publik `VDJVRB` (`auto_sync`, `browser_buttonselected`, `browser_selected`, `browsergrid_selected`, `goto_bar`, `temporary`, `zoom_scratch`) — seluruhnya adalah kode bawaan upstream `Default:Performance` milik VirtualDJ (tidak diubah/ditambah oleh profil ini).

## Tabel Audit: `nama | ada/tidak | file:baris`

| Jenis | Nama | Ada di VDJVRB/VDJOPT? | Lokasi Pertama (`file:baris`) |
|---|---|---|---|
| OPT(keep) | `PIFLX4-FaderStartStop` | **TIDAK** | `settings/settings.keep.json:226 (n=1)` |
| VERB | `auto_sync` | **TIDAK** | `RB7 Performance.zip/skin.xml:2904 (n=4)` |
| VERB | `browser_buttonselected` | **TIDAK** | `RB7 Performance.zip/skin.xml:1538 (n=1)` |
| VERB | `browser_selected` | **TIDAK** | `RB7 Performance.zip/skin.xml:1521 (n=1)` |
| VERB | `browsergrid_selected` | **TIDAK** | `RB7 Performance.zip/skin.xml:1524 (n=1)` |
| VERB | `goto_bar` | **TIDAK** | `RB7 Performance.zip/skin.xml:1975 (n=48)` |
| VERB | `temporary` | **TIDAK** | `RB7 Performance.zip/skin.xml:917 (n=28)` |
| VERB | `zoom_scratch` | **TIDAK** | `RB7 Performance.zip/skin.xml:2525 (n=1)` |
| OPT(keep) | `autoBPMMatch` | **ADA** | `settings/settings.keep.json:46 (n=1)` |
| OPT(keep) | `autoCue` | **ADA** | `settings/settings.keep.json:40 (n=1)` |
| OPT(keep) | `autoGain` | **ADA** | `settings/settings.keep.json:34 (n=1)` |
| OPT(keep) | `autoHeadphones` | **ADA** | `settings/settings.keep.json:52 (n=1)` |
| OPT(keep) | `beatCounterRange` | **ADA** | `settings/settings.keep.json:280 (n=1)` |
| OPT(keep) | `browserBPMDigits` | **ADA** | `settings/settings.keep.json:298 (n=1)` |
| OPT(keep) | `browserColumns` | **ADA** | `settings/settings.keep.json:304 (n=1)` |
| OPT(keep) | `browserPadding` | **ADA** | `settings/settings.keep.json:292 (n=1)` |
| OPT(keep) | `coloredWaveforms` | **ADA** | `settings/settings.keep.json:250 (n=1)` |
| OPT(keep) | `coloredWaveformsDynamicStems` | **ADA** | `settings/settings.keep.json:256 (n=1)` |
| OPT(keep) | `crossfaderCurve` | **ADA** | `settings/settings.keep.json:178 (n=1)` |
| OPT(keep) | `cueMode` | **ADA** | `settings/settings.keep.json:106 (n=1)` |
| OPT(keep) | `effects` | **ADA** | `settings/settings.keep.json:184 (n=1)` |
| OPT(keep) | `eqMode` | **ADA** | `settings/settings.keep.json:142 (n=1)` |
| OPT(keep) | `equalizerFrequencySpread` | **ADA** | `settings/settings.keep.json:214 (n=1)` |
| OPT(keep) | `faderCurve` | **ADA** | `settings/settings.keep.json:220 (n=1)` |
| OPT(keep) | `faderStart` | **ADA** | `settings/settings.keep.json:166 (n=1)` |
| OPT(keep) | `faderStartStop` | **ADA** | `settings/settings.keep.json:172 (n=1)` |
| OPT(keep) | `fxLists` | **ADA** | `settings/settings.keep.json:196 (n=1)` |
| OPT(keep) | `fxListsCurrent` | **ADA** | `settings/settings.keep.json:202 (n=1)` |
| OPT(keep) | `fxProcessing` | **ADA** | `settings/settings.keep.json:208 (n=1)` |
| OPT(keep) | `getRatingFromTags` | **ADA** | `settings/settings.keep.json:310 (n=1)` |
| OPT(keep) | `globalQuantize` | **ADA** | `settings/settings.keep.json:82 (n=1)` |
| OPT(keep) | `hotcueMode` | **ADA** | `settings/settings.keep.json:112 (n=1)` |
| OPT(keep) | `hotcueSavesLoop` | **ADA** | `settings/settings.keep.json:124 (n=1)` |
| OPT(keep) | `keyDisplay` | **ADA** | `settings/settings.keep.json:268 (n=1)` |
| OPT(keep) | `loadSecurity` | **ADA** | `settings/settings.keep.json:316 (n=1)` |
| OPT(keep) | `loopBackMode` | **ADA** | `settings/settings.keep.json:130 (n=1)` |
| OPT(keep) | `loopDefault` | **ADA** | `settings/settings.keep.json:136 (n=1)` |
| OPT(keep) | `masterTempo` | **ADA** | `settings/settings.keep.json:160 (n=1)` |
| OPT(keep) | `pflOnSelect` | **ADA** | `settings/settings.keep.json:58 (n=1)` |
| OPT(keep) | `pitchRange` | **ADA** | `settings/settings.keep.json:148 (n=1)` |
| OPT(keep) | `playMode` | **ADA** | `settings/settings.keep.json:100 (n=1)` |
| OPT(keep) | `pluginBanks` | **ADA** | `settings/settings.keep.json:190 (n=1)` |
| OPT(keep) | `quantizeLoop` | **ADA** | `settings/settings.keep.json:64 (n=1)` |
| OPT(keep) | `quantizeScratch` | **ADA** | `settings/settings.keep.json:76 (n=1)` |
| OPT(keep) | `quantizeSetCue` | **ADA** | `settings/settings.keep.json:70 (n=1)` |
| OPT(keep) | `rhythmZoom` | **ADA** | `settings/settings.keep.json:274 (n=1)` |
| OPT(keep) | `showGridLines` | **ADA** | `settings/settings.keep.json:238 (n=1)` |
| OPT(keep) | `showTipOfTheDay` | **ADA** | `settings/settings.keep.json:322 (n=1)` |
| OPT(keep) | `skin` | **ADA** | `settings/settings.keep.json:232 (n=1)` |
| OPT(keep) | `skinFPS` | **ADA** | `settings/settings.keep.json:334 (n=1)` |
| OPT(keep) | `skinPanels` | **ADA** | `settings/settings.keep.json:286 (n=1)` |
| OPT(keep) | `skinWaveformType` | **ADA** | `settings/settings.keep.json:262 (n=1)` |
| OPT(keep) | `smartCue` | **ADA** | `settings/settings.keep.json:94 (n=1)` |
| OPT(keep) | `smartLoop` | **ADA** | `settings/settings.keep.json:88 (n=1)` |
| OPT(keep) | `stemsRealtimeSeparation` | **ADA** | `settings/settings.keep.json:340 (n=1)` |
| OPT(keep) | `stemsSavedStems` | **ADA** | `settings/settings.keep.json:346 (n=1)` |
| OPT(keep) | `updateHotCueOnCueCombo` | **ADA** | `settings/settings.keep.json:118 (n=1)` |
| OPT(keep) | `VDJScriptGlobalVariables` | **ADA** | `settings/settings.keep.json:328 (n=1)` |
| OPT(keep) | `vinylMode` | **ADA** | `settings/settings.keep.json:154 (n=1)` |
| OPT(keep) | `waveUseFrequency` | **ADA** | `settings/settings.keep.json:244 (n=1)` |
| OPT(script) | `rhythmZoom` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:88 (n=1)` |
| VERB | `browsed_file_info` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:110 (n=1)` |
| VERB | `browser_enter` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:96 (n=1)` |
| VERB | `browser_gotofolder` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:106 (n=1)` |
| VERB | `browser_scroll` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:91 (n=2)` |
| VERB | `browser_window` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:93 (n=4)` |
| VERB | `browser_zoom` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:112 (n=3)` |
| VERB | `clone_from_deck` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:99 (n=8)` |
| VERB | `cue_stop` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:6 (n=2)` |
| VERB | `delete_cue` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:22 (n=8)` |
| VERB | `dump` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:15 (n=4)` |
| VERB | `effect_stems` | **ADA** | `files/Pads/Stems R.xml:12 (n=7)` |
| VERB | `goto` | **ADA** | `files/Pads/RB Beat Jump.xml:6 (n=24)` |
| VERB | `goto_start` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:7 (n=2)` |
| VERB | `hot_cue` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:18 (n=8)` |
| VERB | `key_match_button` | **ADA** | `files/Pads/RB Key Shift.xml:13 (n=6)` |
| VERB | `key_move` | **ADA** | `files/Pads/RB Key Shift.xml:4 (n=24)` |
| VERB | `load` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:97 (n=8)` |
| VERB | `load_next` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:102 (n=8)` |
| VERB | `load_previous` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:101 (n=2)` |
| VERB | `loop` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:31 (n=33)` |
| VERB | `loop_double` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:30 (n=9)` |
| VERB | `loop_half` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:29 (n=9)` |
| VERB | `loop_in` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:26 (n=5)` |
| VERB | `loop_out` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:27 (n=5)` |
| VERB | `loop_pad` | **ADA** | `files/Pads/RB Loops.xml:4 (n=8)` |
| VERB | `loop_roll` | **ADA** | `files/Pads/RB Pad FX 1.xml:6 (n=10)` |
| VERB | `master_tempo` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:37 (n=6)` |
| VERB | `masterdeck` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:9 (n=12)` |
| VERB | `padfx` | **ADA** | `files/Pads/RB Pad FX 1.xml:4 (n=57)` |
| VERB | `padfx_single` | **ADA** | `files/Pads/RB Pad FX 1.xml:10 (n=9)` |
| VERB | `pitch` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:13 (n=6)` |
| VERB | `pitch_bend` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:11 (n=8)` |
| VERB | `play_pause` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:5 (n=2)` |
| VERB | `record` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:108 (n=2)` |
| VERB | `reloop_exit` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:28 (n=2)` |
| VERB | `sampler_play` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:77 (n=4)` |
| VERB | `sampler_stop` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:81 (n=4)` |
| VERB | `search` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:109 (n=1)` |
| VERB | `stem_color` | **ADA** | `files/Pads/Stems R.xml:16 (n=7)` |
| VERB | `stem_pad` | **ADA** | `files/Pads/Stems R.xml:6 (n=17)` |
| VERB | `sync` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:8 (n=9)` |
| VERB | `undo_load` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:105 (n=1)` |
| VERB | `zoom` | **ADA** | `files/Mappers/Keyboard - RB-Style.xml:86 (n=3)` |