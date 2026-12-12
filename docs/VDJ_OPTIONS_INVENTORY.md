# Inventaris VirtualDJ Options & Tweaks (`VDJ_OPTIONS_INVENTORY.md`)

Dokumen ini menginventarisasi seluruh opsi resmi **VirtualDJ** per kategori dan membandingkannya secara *read-only* dengan `settings.xml` pada instalasi lokal **VirtualDJ 2026 build 9644**. Semua nilai sensitif, path folder lokal, akun, lisensi, dan ID perangkat audio disensor (`[REDACTED]`).

## Sumber Resmi

| Kode | Dokumen | URL Resmi |
|---|---|---|
| **VDJOPT** | VirtualDJ Official Options List (463 opsi, 17 kategori) | `https://www.virtualdj.com/manuals/virtualdj/appendix/optionslist.html` |
| **VDJOPTUI** | VirtualDJ Settings > Options Manual | `https://virtualdj.com/manuals/virtualdj/settings/options.html` |
| **VDJXML** | Inspeksi *read-only* `settings.xml` lokal (VirtualDJ 2026 b9644) | Lokal (tanpa modifikasi, data sensitif/path disensor) |

> **Catatan penamaan kategori:** Pada UI Options & Tweaks, kategori `Skins` tampil sebagai **Interface**, dan `Controllers` tampil sebagai **Controller**. Kategori di luar cakupan (Aturan 5: `Video`, `Karaoke`, `Timecode`, `Internet`, `Record`, `Broadcast`) diringkas statusnya tanpa menyentuh nilainya.

## Ringkasan Jumlah Opsi per Kategori

| Kategori UI | Kategori Resmi (`VDJOPT`) | Tag XML | Opsi di Daftar Resmi | Kunci di `settings.xml` | Modified (`yes`) | Cakupan |
|---|---|---|---|---|---|---|
| Automation | `Automation` | `<automation>` | 27 | 27 | 7 | Dibahas |
| Controls | `Controls` | `<controls>` | 46 | 48 | 12 | Dibahas |
| Interface | `Skins` | `<skins>` | 50 | 51 | 7 | Dibahas |
| Audio | `Audio` | `<audio>` | 21 | 21 | 1 | Dibahas |
| Video | `Video` | `<video>` | 31 | 31 | 2 | Tidak dibahas (Aturan 5) |
| Karaoke | `Karaoke` | `<karaoke>` | 8 | 8 | 0 | Tidak dibahas (Aturan 5) |
| Controller | `Controllers` | `<controllers>` | 20 | 25 | 0 | Dibahas |
| Timecode | `Timecode` | `<timecode>` | 9 | 9 | 0 | Tidak dibahas (Aturan 5) |
| Sampler | `Sampler` | `<sampler>` | 24 | 24 | 0 | Dibahas |
| Browser | `Browser` | `<browser>` | 89 | 93 | 4 | Dibahas |
| Tags | `Tags` | `<tags>` | 12 | 11 | 1 | Dibahas |
| Automix | `Automix` | `<automix>` | 10 | 10 | 0 | Dibahas |
| Internet | `Internet` | `<internet>` | 32 | 45 | 0 | Tidak dibahas (Aturan 5) |
| Record | `Record` | `<record>` | 15 | 15 | 0 | Tidak dibahas (Aturan 5) |
| Broadcast | `Broadcast` | `<broadcast>` | 15 | 16 | 0 | Tidak dibahas (Aturan 5) |
| Options | `Options` | `<options>` | 30 | 44 | 4 | Dibahas |
| Performance | `Performance` | `<performance>` | 24 | 27 | 4 | Dibahas |

---

## 1. Automation (Resmi: `Automation` / XML: `<automation>`)

| Nama Option | Nilai Sekarang (`settings.xml`) | Bentuk Nilai | Modified | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `autoBPMMatch` | `no` | boolean (yes/no) | tidak | Automatically change the pitch to match the BPM of the other deck when a new song is loaded ("smart" means only when the song's bpm is within 10% of the othe... | `VDJOPT` (`Automation`), `VDJXML` |
| `autoPitchLock` | `no` | boolean (yes/no) | tidak | Automatically engages pitch_lock whenever BPMs are matched, so that moving manually one pitch slider will move the other in order to keep the match | `VDJOPT` (`Automation`), `VDJXML` |
| `autoGain` | `auto` | string/enum | `yes` | Automatically set the gain to make the song's overall volume 0dbA when a song is loaded (or remember any previous manual modification of the gain) | `VDJOPT` (`Automation`), `VDJXML` |
| `autoKey` | `no` | boolean (yes/no) | `yes` | Automatically change the key when a song is loaded to match the key of the song on the other deck when the key difference is up to 1 semitone | `VDJOPT` (`Automation`), `VDJXML` |
| `autoCue` | `skip silence` | string/enum | tidak | Automatically goes to the first cue or first beat when a song is loaded | `VDJOPT` (`Automation`), `VDJXML` |
| `smartPlay` | `no` | boolean (yes/no) | tidak | Automatically start playing from the nearest position that would get the song beatmatched | `VDJOPT` (`Automation`), `VDJXML` |
| `smartPlayLimitPitchRange` | `yes` | boolean (yes/no) | tidak | When on, smartPlay will only match bpm if it is within 10% of the current bpm, preventing too big speed differences | `VDJOPT` (`Automation`), `VDJXML` |
| `smartCue` | `no` | boolean (yes/no) | tidak | Automatically adjust the jump position to keep the song beatmatched | `VDJOPT` (`Automation`), `VDJXML` |
| `smartLoop` | `yes` | boolean (yes/no) | tidak | Automatically adjust the loop points when setting a loop so that the loop is seamless | `VDJOPT` (`Automation`), `VDJXML` |
| `autoBpmStabilizer` | `yes` | boolean (yes/no) | tidak | Automatically stabilize the bpm of fluid tracks during transitions | `VDJOPT` (`Automation`), `VDJXML` |
| `autoBpmStabilizerKeepBpmOnExit` | `yes` | boolean (yes/no) | tidak | If autoBpmStabilizer locked the bpm during a transition, move the pitch at the end of the transition to also keep this bpm after the bpm stabilizer disengage | `VDJOPT` (`Automation`), `VDJXML` |
| `autoBpmStabilizerMaxRange` | `20.0` | desimal | tidak | Maximum bpm difference in % that the bpm stabilizer will stabilize | `VDJOPT` (`Automation`), `VDJXML` |
| `quantizeLoop` | `yes` | boolean (yes/no) | `yes` | Automatically adjust the loop position to the quantized position | `VDJOPT` (`Automation`), `VDJXML` |
| `quantizeSetCue` | `yes` | boolean (yes/no) | `yes` | Automatically adjust setting cue position to the quantized position | `VDJOPT` (`Automation`), `VDJXML` |
| `quantizeScratch` | `no` | boolean (yes/no) | `yes` | Keep the song synchronized by quantizing after releasing the jog wheel | `VDJOPT` (`Automation`), `VDJXML` |
| `globalQuantize` | `1 beat` | string/enum | tidak | Select 1 to make quantized functions jump to beat boundaries, 4 to jump to measures boundaries, or 0.25 to jump on quarters boundaries. | `VDJOPT` (`Automation`), `VDJXML` |
| `smartScratch` | `no` | boolean (yes/no) | tidak | Automatically mute the volume when scratching backward | `VDJOPT` (`Automation`), `VDJXML` |
| `cueLoopAutoSync` | `yes` | boolean (yes/no) | tidak | When on, cue_loop will be quantized to the beat | `VDJOPT` (`Automation`), `VDJXML` |
| `resetPitchOnLoad` | `no` | boolean (yes/no) | tidak | Automatically reset the pitch to +0% when you load a new song | `VDJOPT` (`Automation`), `VDJXML` |
| `resetEqOnLoad` | `no` | boolean (yes/no) | tidak | Automatically reset all the equalizers and filter to 0 when you load a new song | `VDJOPT` (`Automation`), `VDJXML` |
| `resetStemsOnLoad` | `Pads` | string/enum | tidak | Automatically reset the stems when you load a new song | `VDJOPT` (`Automation`), `VDJXML` |
| `resetFXOnLoad` | `no` | boolean (yes/no) | tidak | Automatically stop all the effects when you load a new song | `VDJOPT` (`Automation`), `VDJXML` |
| `resetKeyOnLoad` | `yes` | boolean (yes/no) | tidak | Reset key to normal when you load a new song. | `VDJOPT` (`Automation`), `VDJXML` |
| `resetGainOnLoad` | `yes` | boolean (yes/no) | tidak | Reset gain and apply autoGain when enabled when you load a new song. This option has no effect when a controller that applies gain in hardware is used | `VDJOPT` (`Automation`), `VDJXML` |
| `autoHeadphones` | `no` | boolean (yes/no) | `yes` | Automatically switch the headphones and selected deck to the song that has just been loaded or touched | `VDJOPT` (`Automation`), `VDJXML` |
| `pflOnSelect` | `no` | boolean (yes/no) | `yes` | Automatically switch the PFL when a deck is selected | `VDJOPT` (`Automation`), `VDJXML` |
| `keyMatching` | `standard` | string/enum | tidak | Standard allows automatic key matching to change the key by one semi-tone, in order to harmonically match to the other song. Fuzzy will also allow changes fr... | `VDJOPT` (`Automation`), `VDJXML` |

---

## 2. Controls (Resmi: `Controls` / XML: `<controls>`)

| Nama Option | Nilai Sekarang (`settings.xml`) | Bentuk Nilai | Modified | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `playMode` | `play-pause` | string/enum | tidak | Select if the play and stop buttons act as play-stutter and pause-stop, or play-pause and stop | `VDJOPT` (`Controls`), `VDJXML` |
| `cueMode` | `cue` | string/enum | tidak | Select if the cue button act as cue, cue-hold (will keep playing if cue is pressed more than 2s), or cue-cup (play on release, stop and rewind on push) | `VDJOPT` (`Controls`), `VDJXML` |
| `hotcueMode` | `play` | string/enum | `yes` | Select if hotcue buttons play or stutter | `VDJOPT` (`Controls`), `VDJXML` |
| `updateHotCueOnCueCombo` | `yes` | boolean (yes/no) | `yes` | When a hot cue is pressed while holding the deck's CUE button, it will update the cue to the current cue position instead of jumping to the cue | `VDJOPT` (`Controls`), `VDJXML` |
| `hotcueSavesLoop` | `yes` | boolean (yes/no) | tidak | When a hot cue is saved while a loop is active, the loop will be saved with the hot cue | `VDJOPT` (`Controls`), `VDJXML` |
| `loopBackMode` | `smart` | string/enum | tidak | Select, when a loop is set by number of beats ('loop 4'), if the loop starts from the current position (no) or ends at the current position (yes). Smart mean... | `VDJOPT` (`Controls`), `VDJXML` |
| `loopAutoMove` | `yes` | boolean (yes/no) | tidak | Select if the loop is kept and moved to the new position when a cue is called during a loop | `VDJOPT` (`Controls`), `VDJXML` |
| `loopDefault` | `4.0` | desimal | `yes` | Default number of beats used in loops | `VDJOPT` (`Controls`), `VDJXML` |
| `loopRollDefault` | `0.250` | desimal | tidak | Default number of beats used in loopRolls | `VDJOPT` (`Controls`), `VDJXML` |
| `beatjump` | `1.0` | desimal | tidak | Number of beats the beatjump script will jump | `VDJOPT` (`Controls`), `VDJXML` |
| `keepPlayingPastEnd` | `no` | boolean (yes/no) | tidak | When on, the song keeps playing after the end and you have to press cue manually to stop the song | `VDJOPT` (`Controls`), `VDJXML` |
| `keepPlayStatusOnLoadSong` | `no` | boolean (yes/no) | tidak | When on, a new song loaded to the deck will start playing automatically if the previous song in the deck was playing | `VDJOPT` (`Controls`), `VDJXML` |
| `eqMode` | `Frequency` | string/enum | `yes` | Select which algorithm the EQ knobs control | `VDJOPT` (`Controls`), `VDJXML` |
| `eqModeDual` | `Inner` | string/enum | tidak | Use extra decks on 4-deck mixers to control both frequency and modern EQs at the same time | `VDJOPT` (`Controls`), `VDJXML` |
| `stemsBleedMuteVocal` | `0.80` | desimal | tidak | Control how much the "fast" stems separation algorithm will allow bleeding when muting vocals. 0% means strict separation (remove more vocal, but might remov... | `VDJOPT` (`Controls`), `VDJXML` |
| `stemsBleedMuteInstru` | `0.30` | desimal | tidak | Control how much the "fast" stems separation algorithm will allow bleeding when muting instruments. 0% means strict separation (remove more instrument, but m... | `VDJOPT` (`Controls`), `VDJXML` |
| `stemsBleedOnlyVocal` | `0.0` | desimal | tidak | Control how much the "fast" stems separation algorithm will allow bleeding when isolating vocals. 0% means strict separation (isolate better, but might remov... | `VDJOPT` (`Controls`), `VDJXML` |
| `stemsBleedOnlyInstru` | `0.0` | desimal | tidak | Control how much the "fast" stems separation algorithm will allow bleeding when isolating instruments. 0% means strict separation (isolate better, but might ... | `VDJOPT` (`Controls`), `VDJXML` |
| `stemsSplitLeftRight` | `no` | boolean (yes/no) | tidak | When enabled, stems_split will split from deck 1->2 and 3->4. When false, split from deck 1->3 and deck 2->4 | `VDJOPT` (`Controls`), `VDJXML` |
| `vinylMode` | `yes` | boolean (yes/no) | `yes` | In Vinyl mode, touching the disc on the skin or the jogwheel on a controller stop the song and scratch. In CD mode, it speed up or slow down a little the song. | `VDJOPT` (`Controls`), `VDJXML` |
| `masterTempo` | `yes` | boolean (yes/no) | `yes` | Make the pitch slider changes the speed of the song, but not its key | `VDJOPT` (`Controls`), `VDJXML` |
| `pitchRange` | `6.0` | desimal | `yes` | Set how far the pitch slider can move | `VDJOPT` (`Controls`), `VDJXML` |
| `autoPitchRange` | `yes` | boolean (yes/no) | tidak | Automatically adjust the range of the pitch when pitch-matching requires a broader range | `VDJOPT` (`Controls`), `VDJXML` |
| `pitchResetSpeed` | `1.0` | desimal | tidak | How fast pitch reset moves the pitch (in percent per second, default 1 percent per second) | `VDJOPT` (`Controls`), `VDJXML` |
| `faderStart` | `no` | boolean (yes/no) | tidak | Automatically starts to play when the volume fader is moved up | `VDJOPT` (`Controls`), `VDJXML` |
| `faderStartStop` | `no` | boolean (yes/no) | tidak | Automatically stops to play when the volume fader is moved down to zero (requires faderStart to be enabled as well) | `VDJOPT` (`Controls`), `VDJXML` |
| `crossfaderCurve` | `Full` | string/enum | `yes` | Defines how the crossfader behaves | `VDJOPT` (`Controls`), `VDJXML` |
| `crossfaderDisable` | `no` | boolean (yes/no) | tidak | Disable the crossfader | `VDJOPT` (`Controls`), `VDJXML` |
| `crossfaderCustom` | *(kosong)* | kosong | tidak | Save a custom configuration for the crossfader | `VDJOPT` (`Controls`), `VDJXML` |
| `crossfaderHamster` | `no` | boolean (yes/no) | tidak | Invert the crossfader (so that putting the crossfader to the left-most position makes the right deck audible and the left deck silenced) | `VDJOPT` (`Controls`), `VDJXML` |
| `levelfaderHamster` | `no` | boolean (yes/no) | tidak | Invert the fader (so that it is fully on when down and fully off when up) | `VDJOPT` (`Controls`), `VDJXML` |
| `effects` | `Echo,Flanger,Reverb\|Echo,Delay,Reverb` | daftar dipisah '|' | `yes` | remember the plugins loaded on the deck slots | `VDJOPT` (`Controls`), `VDJXML` |
| `fxLists` | `RB7 Beat FX=Echo,Delay,EchoOut,PingPong,Spiral,Reverb,Choppa,LfoFilter,Flanger,Phaser,Pitch,SlipRoll,Vinylbrake,Helix...` | daftar dipisah '|' | `yes` | Lists of audio effects to show in the selection menu | `VDJOPT` (`Controls`), `VDJXML` |
| `fxListsCurrent` | `RB7 Beat FX` | string/enum | `yes` |  | `VDJOPT` (`Controls`), `VDJXML` |
| `fxShowLegacyIgnore` | `no` | boolean (yes/no) | tidak | Show legacy "ignore" and "move to folder" menus on old effect lists | `VDJOPT` (`Controls`), `VDJXML` |
| `masterEffects` | *(kosong)* | kosong | tidak | remember the plugins loaded on the master effect slots | `VDJOPT` (`Controls`), `VDJXML` |
| `mixFx` | `Echo` | string/enum | tidak | The last selected mix effect when using the crossfader | `VDJOPT` (`Controls`), `VDJXML` |
| `pluginBanks` | `Echo,Flanger,Reverb\|Delay,Choppa,Spiral` | daftar dipisah '|' | `yes` |  | `VDJOPT` (`Controls`), `VDJXML` |
| `padsPagesOrder` | *(kosong)* | kosong | tidak |  | `VDJOPT` (`Controls`), `VDJXML` |
| `padsPagesHidden` | *(kosong)* | kosong | tidak | List of pages hidden from the page selection drop-down | `VDJOPT` (`Controls`), `VDJXML` |
| `sixteenPadsMode` | `Auto` | string/enum | tidak | When on auto, 16-pads mode is enabled only when a controller with 16 pads is connected. | `VDJOPT` (`Controls`), `VDJXML` |
| `padsPagesChanged` | `PIFLX4-page0=Stems R, PIFLX4-page1=hotcues, PIFLX4-page2=RB Pad FX 1, PIFLX4-page3=Stems R, PIFLX4-page4=keycue, PIFL...` | string panjang/terstruktur | tidak | Pads Pages modified from the controller defaults | `VDJOPT` (`Controls`), `VDJXML` |
| `padsSkinIndependent` | `no` | boolean (yes/no) | tidak | Set to true to keep the pads on the skin independent from the controllers | `VDJOPT` (`Controls`), `VDJXML` |
| `loopPadPage` | `0` | integer | tidak | Loop pad page currently selected on each deck | `VDJOPT` (`Controls`), `VDJXML` |
| `autoSortCues` | `no` | boolean (yes/no) | tidak | Automatically sort cue points chronologically | `VDJOPT` (`Controls`), `VDJXML` |
| `autoBpmTransitionLength` | `4.0` | desimal | tidak | Length of transition done by auto_bpm_transition in beats | `VDJOPT` (`Controls`), `VDJXML` |

---

## 3. Interface (Resmi: `Skins` / XML: `<skins>`)

| Nama Option | Nilai Sekarang (`settings.xml`) | Bentuk Nilai | Modified | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `skinWaveformType` | `colors` | string/enum | tidak | Set waveform type in skins that support it | `VDJOPT` (`Skins`), `VDJXML` |
| `coloredWaveforms` | `neutral` | string/enum | tidak | Select which color scheme is used on the waveforms to identify the beat, vocal and instrumental areas | `VDJOPT` (`Skins`), `VDJXML` |
| `skinWaveformType` | `colors` | string/enum | tidak | Set waveform type in skins that support it | `VDJOPT` (`Skins`), `VDJXML` |
| `skinOverviewType` | `auto` | string/enum | tidak | Set the waveform type for the overview display in decks ('auto' follows the main waveform type) | `VDJOPT` (`Skins`), `VDJXML` |
| `skinWaveformScratchType` | `colors` | string/enum | tidak | Set the waveform type for vertical scratch waves | `VDJOPT` (`Skins`), `VDJXML` |
| `coloredWaveforms` | `neutral` | string/enum | tidak | Select which color scheme is used on the waveforms to identify the beat, vocal and instrumental areas | `VDJOPT` (`Skins`), `VDJXML` |
| `coloredWaveformsDynamicStems` | `no` | boolean (yes/no) | `yes` | When true, the colors of the colored waveform change as stems are muted or boosted. When set to minimal, no grey borders are shown for the muted stems | `VDJOPT` (`Skins`), `VDJXML` |
| `waveUseFrequency` | `yes` | boolean (yes/no) | `yes` | Use frequencies instead of stems to calculate the colors in the colors waveform | `VDJOPT` (`Skins`), `VDJXML` |
| `waveGrayOnKill` | `yes` | boolean (yes/no) | tidak | Show in gray the stems that are removed on the shape waveform | `VDJOPT` (`Skins`), `VDJXML` |
| `showLyrics` | `yes` | boolean (yes/no) | tidak | Show lyrics on the waveform when available | `VDJOPT` (`Skins`), `VDJXML` |
| `lyricsWaveformSize` | `1.0` | desimal | tidak | Size of the lyrics on the waveform (1=standard, 0.5=half size, 2=double size, etc) | `VDJOPT` (`Skins`), `VDJXML` |
| `getLyrics` | `always` | string/enum | tidak | Should VirtualDJ analyze new tracks for lyrics. If set to always, some audio data might be uploaded to our server for analysis | `VDJOPT` (`Skins`), `VDJXML` |
| `waveformCenter` | `Centered` | string/enum | tidak |  | `VDJOPT` (`Skins`), `VDJXML` |
| `skinPlayheadShadow` | `yes` | boolean (yes/no) | tidak | Set whether songpos waveform shows the shadow on the playhead marker | `VDJOPT` (`Skins`), `VDJXML` |
| `showGridLines` | `yes` | boolean (yes/no) | `yes` | Show grid lines on the scratch and rhythm waves | `VDJOPT` (`Skins`), `VDJXML` |
| `showBpmChangesAbove` | `0.0` | desimal | tidak | Show markers on the waveform to indicate if BPM changed by more than this value (for fluid grids) | `VDJOPT` (`Skins`), `VDJXML` |
| `beatCounterRange` | `16` | integer | tidak | Set over how many beats the beat counter on the skin is counting (default: 16) | `VDJOPT` (`Skins`), `VDJXML` |
| `rhythmZoom` | `0.218750` | desimal | `yes` | Zoom level of the horizontal rhythm and scratch display | `VDJOPT` (`Skins`), `VDJXML` |
| `scratchZoomVertical` | `0.250` | desimal | tidak | Zoom level of the vertical scratch display | `VDJOPT` (`Skins`), `VDJXML` |
| `touchScreenMode` | `no` | boolean (yes/no) | tidak | force a set of options usually used with touchscreens (gridview in the browser, maximized window, bigger handles on splitviews) | `VDJOPT` (`Skins`), `VDJXML` |
| `multiTouchTwoFingerScroll` | `no` | boolean (yes/no) | tidak | Enable scrolling with two fingers on touch-screens | `VDJOPT` (`Skins`), `VDJXML` |
| `onScreenKeyboard` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Show an on-screen keyboard when you need to edit something | `VDJOPT` (`Skins`), `VDJXML` |
| `keyboardShowKeymapOverlay` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | While holding CTRL or ALT, show keyboard mapping overlay in browser area on supported mappers | `VDJOPT` (`Skins`), `VDJXML` |
| `keyboardKeymapOverlayOnStickyKeys` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | While sticky keys is on (double-press ALT, or key assigned to keyboard_shortcuts) the keyboard mapping overlay will stay visible | `VDJOPT` (`Skins`), `VDJXML` |
| `skinEmptyButtons` | `no` | boolean (yes/no) | tidak | Show or hide some extra empty customizable buttons on the default skins | `VDJOPT` (`Skins`), `VDJXML` |
| `customButtons` | *(kosong)* | kosong | tidak | Actions saved for the various custom buttons and custom knobs | `VDJOPT` (`Skins`), `VDJXML` |
| `skin3FxLayout` | `no` | boolean (yes/no) | tidak | Switch between "1 FX with 3 knobs" and "3 FX with 1 knob each" layouts | `VDJOPT` (`Skins`), `VDJXML` |
| `skin6FxLayout` | `no` | boolean (yes/no) | tidak | Switch to "6 FX with 1 knob" layout | `VDJOPT` (`Skins`), `VDJXML` |
| `vuMeter` | `Power` | string/enum | tidak |  | `VDJOPT` (`Skins`), `VDJXML` |
| `clockDisplay` | `12h` | string/enum | tidak |  | `VDJOPT` (`Skins`), `VDJXML` |
| `dateFormat` | `yyyy/mm/dd` | string/enum | tidak | Select how dates are shown in the browser | `VDJOPT` (`Skins`), `VDJXML` |
| `cueDisplay` | `name` | string/enum | tidak | Select what is shown on hotcue buttons | `VDJOPT` (`Skins`), `VDJXML` |
| `savedLoopDisplay` | `name` | string/enum | tidak | Select what is shown on the saved loop buttons | `VDJOPT` (`Skins`), `VDJXML` |
| `displayTime` | `left` | string/enum | tidak | Select the way song time is displayed (elapsed, remain, total) | `VDJOPT` (`Skins`), `VDJXML` |
| `keyDisplay` | `Musical` | string/enum | `yes` | Show keys on deck and browser either in Musical format (C, C#, D, etc...) or Harmonic (01A, 02A, 01B, ...) | `VDJOPT` (`Skins`), `VDJXML` |
| `cpuMeter` | `audio` | string/enum | tidak | Show in the CPU meter how fast the whole system is running, or how fast the audio subsystem is running. | `VDJOPT` (`Skins`), `VDJXML` |
| `hideSongInfo` | `no` | boolean (yes/no) | tidak | Hide the song's title and artist from the skin, if you don't want people behind you to be able to see which tracks you are playing | `VDJOPT` (`Skins`), `VDJXML` |
| `tooltip` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Show or hide the tooltips | `VDJOPT` (`Skins`), `VDJXML` |
| `tooltipDelay` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Delay during which the mouse must stop before the tooltip is shown | `VDJOPT` (`Skins`), `VDJXML` |
| `showCoverForDragDrop` | `yes` | boolean (yes/no) | tidak | show the cover of the files being dragged during drag-and-drop operations | `VDJOPT` (`Skins`), `VDJXML` |
| `RPM` | `33 RPM` | string/enum | tidak | Rotation speed of the domes on the skin (default: 33) | `VDJOPT` (`Skins`), `VDJXML` |
| `dialogsColorTheme` | `automatic` | string/enum | tidak | Force the dialogs and menus to use a light-color or dark-color theme | `VDJOPT` (`Skins`), `VDJXML` |
| `cleartype` | `yes` | boolean (yes/no) | tidak | Use ClearType to show sharper text on laptops | `VDJOPT` (`Skins`), `VDJXML` |
| `maximized` | `2` | integer | `yes` | Select if the skin is maximized to use the full desktop (1), use the full desktop including the taskbar (2), or windowed (0) | `VDJOPT` (`Skins`), `VDJXML` |
| `skin` | `RB7 Performance` | string/enum | `yes` | Name of the current skin file | `VDJOPT` (`Skins`), `VDJXML` |
| `skinWindows` | *(kosong)* | kosong | tidak |  | `VDJOPT` (`Skins`), `VDJXML` |
| `skinPanels` | `!@hotcues_2row_deck1, @fxknobs_deck1, !@hotcues_deck1, @customs_custom_deck1, !@savedloops_savedloops_top_deck1, !!@t...` | string panjang/terstruktur | tidak | Skin panel visibility | `VDJOPT` (`Skins`), `VDJXML` |
| `skinTextzones` | *(kosong)* | kosong | tidak | Skin text zones | `VDJOPT` (`Skins`), `VDJXML` |
| `skinSplitState` | `cover=0.150, sideview=0.643625, folders=0.180, info=0.860, effects=(1.0), ads=(0.919571)` | string panjang/terstruktur | tidak | Skin split state | `VDJOPT` (`Skins`), `VDJXML` |
| `skinRacks` | *(kosong)* | kosong | tidak | Skin rack state | `VDJOPT` (`Skins`), `VDJXML` |

---

## 4. Audio (Resmi: `Audio` / XML: `<audio>`)

| Nama Option | Nilai Sekarang (`settings.xml`) | Bentuk Nilai | Modified | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `audioAutoDetect` | `yes` | boolean (yes/no) | tidak | Keep checking for new devices to detect when a known soundcard is plugged in | `VDJOPT` (`Audio`), `VDJXML` |
| `exclusiveAudioAccess` | `no` | boolean (yes/no) | tidak | When set to yes, VirtualDJ will take exclusive control of your soundcard, meaning that all other applications running in the background will stop to make any... | `VDJOPT` (`Audio`), `VDJXML` |
| `splitHeadphones` | `no` | boolean (yes/no) | tidak | If set to true, the headphones will have the master in the left ear and the PFL in the right ear | `VDJOPT` (`Audio`), `VDJXML` |
| `equalizerInHeadphones` | `yes` | boolean (yes/no) | tidak | Set to yes (default) if you want to hear the equalizer on the PFL, or no if you want to hear the original song | `VDJOPT` (`Audio`), `VDJXML` |
| `headphonesGain` | `0.50` | desimal | tidak | Set the gain applied to the headphones output | `VDJOPT` (`Audio`), `VDJXML` |
| `prelistenOutput` | `0` | integer | tidak | Selects which deck is used to output the prelisten sound (from the editors or the info panel preview). 0 means automatically select the deck that is not curr... | `VDJOPT` (`Audio`), `VDJXML` |
| `boothMicrophone` | `no` | boolean (yes/no) | tidak | The microphone input is also heard on the booth audio output | `VDJOPT` (`Audio`), `VDJXML` |
| `microphoneToMaster` | `yes` | boolean (yes/no) | tidak | The microphone input is heard on the master audio output (when false, microphone will be included in recording, but not heard on master output) | `VDJOPT` (`Audio`), `VDJXML` |
| `metronomeVolume` | `2.0` | desimal | tidak | Set the volume used by the metronome ticks in the BPM Editor | `VDJOPT` (`Audio`), `VDJXML` |
| `gainSliderIncludesAutoGain` | `yes` | boolean (yes/no) | tidak | when set to yes, the gain knob on the skin shows at 100% when the gain is equal to the automatic value. When set to no, 100% on the knobs means no gain applied. | `VDJOPT` (`Audio`), `VDJXML` |
| `faderCurve` | `0.50` | desimal | tidak | Set the curve for the volume sliders (0=linear, 0.5=quadratic, 1=logarithmic) | `VDJOPT` (`Audio`), `VDJXML` |
| `zeroDB` | `Default` | string/enum | tidak | Add additional headroom to prevent distortion when mixing several tracks together by lowering the volume | `VDJOPT` (`Audio`), `VDJXML` |
| `rampStartTime` | `0.0` | desimal | tidak | Simulate how a real turntable needs time to reach its full speed when started | `VDJOPT` (`Audio`), `VDJXML` |
| `rampStopTime` | `0.0` | desimal | tidak | Simulate how a real turntable brakes to reach full stop when stopped | `VDJOPT` (`Audio`), `VDJXML` |
| `rampScratchTime` | `0.10` | desimal | tidak | Simulate how a real turntable needs time to react when the disc is touched | `VDJOPT` (`Audio`), `VDJXML` |
| `equalizerFrequencySpread` | `Default` | string/enum | tidak | Defines the spread of the equalizer bands. "Default" has each band narrow around their frequency, while "Full Kill" has each band extending to share its bord... | `VDJOPT` (`Audio`), `VDJXML` |
| `equalizerLowFrequency` | `200` | integer | tidak | Set the central frequency used by the Low equalizer | `VDJOPT` (`Audio`), `VDJXML` |
| `equalizerMidFrequency` | `1700` | integer | tidak | Set the central frequency used by the Mid equalizer | `VDJOPT` (`Audio`), `VDJXML` |
| `equalizerHighFrequency` | `6500` | integer | tidak | Set the central frequency used by the High equalizer | `VDJOPT` (`Audio`), `VDJXML` |
| `filterDefaultResonance` | `Default` | string/enum | tidak | Set the amount of resonance applied by the filter | `VDJOPT` (`Audio`), `VDJXML` |
| `fxProcessing` | `Post-fader` | string/enum | `yes` | Select if effects are processed before or after level fader and crossfader (pre-fader or post-fader) | `VDJOPT` (`Audio`), `VDJXML` |

---

## 5. Video (Resmi: `Video` / XML: `<video>`)

Kategori ini berstatus **tidak dibahas** sesuai Aturan 5 (tidak relevan atau tidak memiliki padanan di Rekordbox untuk profil FLX4). Total 31 opsi di daftar resmi (`VDJOPT` bagian `Video`, `https://www.virtualdj.com/manuals/virtualdj/appendix/optionslist.html`):

`useVideoSkin`, `videoSkin`, `showVideoSkinOnPreview`, `videoLogo`, `videoLogoImage`, `videoLogoSize`, `videoLogoPosition`, `videoCrossfader`, `videoVolumeLink`, `videoTransition`, `videoTransitionList`, `videoRandomTransition`, `videoFx`, `videoAudioOnlyVisualisation`, `letterBoxing`, `videoFPS`, `videoMicroFrames`, `videoResampleQuality`, `videoShaderQuality`, `videoUseDXVA`, `videoDriver`, `videoMaxMemory`, `videoDelay`, `videoWindowAlwaysOnTop`, `videoWindowPosition`, `videoCreateLinkOnDrop`, `startVideoOnLoad`, `lyricsCensoredWords`, `lyricsCensorMatching`, `lyricsCensorVideo`, `lyricsCensorAudio`.

---

## 6. Karaoke (Resmi: `Karaoke` / XML: `<karaoke>`)

Kategori ini berstatus **tidak dibahas** sesuai Aturan 5 (tidak relevan atau tidak memiliki padanan di Rekordbox untuk profil FLX4). Total 8 opsi di daftar resmi (`VDJOPT` bagian `Karaoke`, `https://www.virtualdj.com/manuals/virtualdj/appendix/optionslist.html`):

`karaokeBackground`, `karaokeBackgroundMusic`, `karaokeBackgroundImage`, `karaokeBackgroundVolume`, `karaokeVideoSkin`, `karaokeSkipSilence`, `karaokeAutoRemovePlayed`, `karaokeDualDeck`.

---

## 7. Controller (Resmi: `Controllers` / XML: `<controllers>`)

| Nama Option | Nilai Sekarang (`settings.xml`) | Bentuk Nilai | Modified | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `mixerOrder` | `3124` | integer | tidak | For 4-deck controllers, defines the order of the decks from left to right | `VDJOPT` (`Controllers`), `VDJXML` |
| `controllerTakeoverMode` | `Pickup` | string/enum | tidak | Defines how sliders and knob are behaving when the value on the controller doesn't match the value on the skin: "Instant" means as soon as you touch the slid... | `VDJOPT` (`Controllers`), `VDJXML` |
| `controllerTakeoverModePitch` | `Pickup` | string/enum | tidak | Defines how the pitch slider on the controller is behaving when it doesn't match the software pitch value: "Instant" means as soon as you touch the slider on... | `VDJOPT` (`Controllers`), `VDJXML` |
| `touchWheelBackspin` | `yes` | boolean (yes/no) | tidak | Moving a touchweel backward with the touch part pressed, and releasing it while the wheel is still spinning backward, will continue like if the wheel was sti... | `VDJOPT` (`Controllers`), `VDJXML` |
| `touchWheelForwardspin` | `no` | boolean (yes/no) | tidak | Moving a touchweel forward with the touch part pressed, and releasing it while the wheel is still spinning forward, will continue like if the wheel was still... | `VDJOPT` (`Controllers`), `VDJXML` |
| `touchWheelSpinThreshold` | `0.80` | desimal | tidak | Minimum speed jogwheel needs to have on release before backspin or forwardspin will be triggered | `VDJOPT` (`Controllers`), `VDJXML` |
| `jogSensitivityScratch` | `1.0` | desimal | tidak | Set the sensitivity of the controllers jogwheels when scratching | `VDJOPT` (`Controllers`), `VDJXML` |
| `jogSensitivityCue` | `0.50` | desimal | tidak | Set the sensitivity of the controllers jogwheels when cueing | `VDJOPT` (`Controllers`), `VDJXML` |
| `jogSensitivityBend` | `0.050` | desimal | tidak | Set the sensitivity of the controllers jogwheels when pitch-bending | `VDJOPT` (`Controllers`), `VDJXML` |
| `jogVibrationProtection` | `0` | integer | tidak | If the track is moving on it's own while paused, increase this value to prevent it (Leave on 0 unless there are issues) | `VDJOPT` (`Controllers`), `VDJXML` |
| `motorWheelInstantPlay` | `yes` | boolean (yes/no) | tidak | On controllers with motorized jogwheel, when you press play, the song will play instantly at its normal speed, even if the motor takes some time to reach its... | `VDJOPT` (`Controllers`), `VDJXML` |
| `motorWheelInstantStop` | `yes` | boolean (yes/no) | tidak | On controllers with motorized jogwheel, when you press pause, the song will stop, even if the motor takes some time to slow down | `VDJOPT` (`Controllers`), `VDJXML` |
| `motorWheelSmoothPercent` | `75.0` | desimal | tidak | Helps smoothing the motorized jogwheel speed against fluctuations due to the OS delays in receiving the MIDI or HID messages | `VDJOPT` (`Controllers`), `VDJXML` |
| `motorWheelLockTime` | `1.0` | desimal | tidak | Set the number of seconds that VirtualDJ stops to interpret the motorized jogwheel movements after a play or stop action is done (to prevent the wobbling mov... | `VDJOPT` (`Controllers`), `VDJXML` |
| `controllerRefreshRate` | `0` | integer | tidak | Maximum refresh rate of MIDI/HID controllers (in ms between refresh). 0 means as fast as possible, which is refresh every 10ms (100 times per seconds). | `VDJOPT` (`Controllers`), `VDJXML` |
| `controllerWaveFormZoom` | `3` | integer | tidak | Zoom level for certain controllers with a waveform display | `VDJOPT` (`Controllers`), `VDJXML` |
| `disableBuiltInDefinitions` | `no` | boolean (yes/no) | tidak | Set to yes if you don't want VirtualDJ to use its built-in controller list to recognize MIDI or HID devices | `VDJOPT` (`Controllers`), `VDJXML` |
| `createMidiLog` | `no` | boolean (yes/no) | tidak | When on, will create a log file for your MIDI controller, that can be used by our engineers to find problems or help write native support. | `VDJOPT` (`Controllers`), `VDJXML` |
| `midiLogLevel` | `Default` | string/enum | tidak |  | `VDJOPT` (`Controllers`), `VDJXML` |
| `showControllersSubDevices` | `no` | boolean (yes/no) | tidak | Show display and main device as separate controllers on certain devices for development purposes | `VDJOPT` (`Controllers`), `VDJXML` |

---

## 8. Timecode (Resmi: `Timecode` / XML: `<timecode>`)

Kategori ini berstatus **tidak dibahas** sesuai Aturan 5 (tidak relevan atau tidak memiliki padanan di Rekordbox untuk profil FLX4). Total 9 opsi di daftar resmi (`VDJOPT` bagian `Timecode`, `https://www.virtualdj.com/manuals/virtualdj/appendix/optionslist.html`):

`timecodeMode`, `timecodeType`, `timecodeLeadInTime`, `timecodeAntiSkip`, `timecodeNeedleDropSync`, `timecodePitchSliderIgnoreBend`, `timecodeSilence`, `timecodeCalibrationVolume`, `timecodeCalibrationPhase`.

---

## 9. Sampler (Resmi: `Sampler` / XML: `<sampler>`)

| Nama Option | Nilai Sekarang (`settings.xml`) | Bentuk Nilai | Modified | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `samplerBank` | `MY BANK` | string/enum | tidak | Name of the sample bank that is currently loaded | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerTriggerMode` | `on/off` | string/enum | tidak | Defines how the sampler slots are triggered: "on/off" means the sample starts when you press once, and stop when it reaches the end of the sample or when you... | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerDefaultLoopMode` | `locked` | string/enum | tidak | Set the default sync mode that is used when a new loop is recorded. | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerForceNbColumns` | `0` | integer | tidak | Force a layout for the sample pad in the sideView | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerSpanAcrossDecks` | `no` | boolean (yes/no) | tidak | When set to yes, if a bank with 16 samples is loaded, deck 2 will automatically show the second half (9-16) | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerExportLossless` | `no` | boolean (yes/no) | tidak | When set to yes, new samples that are recorded will be saved using a lossless algorithm (FLAC). When set to false (default), they will be slightly compressed... | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerDontSaveSource` | `no` | boolean (yes/no) | tidak | When set to yes, new samples that are recorded will not save their source file filepath (if you want to distribute the sample file without exposing your fold... | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerRootFolder` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Let you change the default folder where the samples are stored | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerHideDefaultBanks` | `no` | boolean (yes/no) | tidak | Let you hide the default banks | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerHideLegacyBanks` | `yes` | boolean (yes/no) | tidak | Hide the old legacy banks from VirtualDJ v8 if they're still in the folder | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerOutputDeck` | `0` | integer | tidak | Where to route the output from samples in non-stemSwap banks (or triggered from sideview sampler). 0 for master/all decks, -2 for trigger deck, -1 for headph... | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerApplyEffectsOnDeckOutput` | `no` | boolean (yes/no) | tidak | When samplerOutputDeck is set to a fixed deck and this setting is turned on, deck effects, equalizer and filter are also applied to the sampler. Otherwise on... | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerVideoVolumeLink` | `yes` | boolean (yes/no) | tidak | Video samples fade to black with sample volume when on | `VDJOPT` (`Sampler`), `VDJXML` |
| `autoSideview` | `no` | boolean (yes/no) | tidak | Switch sideview to sampler when sampler_bank action is used to change sample bank | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerImageSize` | `small` | string/enum | tidak | Specifies the size of the image on a sampler pad | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerHeadphones` | `yes` | boolean (yes/no) | tidak | Sampler can be heard in headphones | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerShowEffects` | `no` | boolean (yes/no) | tidak | Show effect toolbar in sampler sideview | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerShowWaveform` | `yes` | boolean (yes/no) | tidak | Show sample waveforms in the sampler sideview | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerIndependentDeckBanks` | `no` | boolean (yes/no) | tidak | Each deck and master can have their own sample bank | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerRecordStemsPads` | `Vocal, Vocal, Vocal, Vocal, HiHat+Kick, HiHat+Kick, HiHat+Kick, HiHat+Kick` | string panjang/terstruktur | tidak | Select which pads will record which stems for stemsSwap banks | `VDJOPT` (`Sampler`), `VDJXML` |
| `samplerRecordLength` | `followloop` | string/enum | tidak | When recording a stem slot on the pads, record for the duration specified | `VDJOPT` (`Sampler`), `VDJXML` |
| `shoutoutStyle` | `shout` | string/enum | tidak | Select a style for the shoutout voice | `VDJOPT` (`Sampler`), `VDJXML` |
| `shoutoutVoice` | `Male` | string/enum | tidak | Select a gender ("Male" or "Female") for the shoutout voice, or force a specific voice by using its number (like "M12" or "F5") | `VDJOPT` (`Sampler`), `VDJXML` |
| `shoutoutOver` | `stemswap` | string/enum | tidak | Make shoutouts clearer by attenuating the current music (talkover) or removing the tracks vocal stem (stemswap) | `VDJOPT` (`Sampler`), `VDJXML` |

---

## 10. Browser (Resmi: `Browser` / XML: `<browser>`)

| Nama Option | Nilai Sekarang (`settings.xml`) | Bentuk Nilai | Modified | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `fileFormats` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | List of extensions that will be displayed in the browser | `VDJOPT` (`Browser`), `VDJXML` |
| `rootFoldersLocation` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | List of root folders that will be displayed in the tree view | `VDJOPT` (`Browser`), `VDJXML` |
| `browserShortcuts` | `mylists:` | string/enum | tidak | Quick shortcuts to folders to display on the left toolbar | `VDJOPT` (`Browser`), `VDJXML` |
| `browserShortcutsIcons` | *(kosong)* | kosong | tidak | Icons for the folder shortcuts | `VDJOPT` (`Browser`), `VDJXML` |
| `browserShortcutsCustomIconFile` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | If you want to use your own icon collection, select an image with a grid of 64x64 icons | `VDJOPT` (`Browser`), `VDJXML` |
| `browserShortcutsDefaultIcon` | `-1` | integer | tidak | Default icon number used when adding a new shortcut. -1 to popup the list. | `VDJOPT` (`Browser`), `VDJXML` |
| `iTunesDatabaseFile` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Path to your iTunes database file | `VDJOPT` (`Browser`), `VDJXML` |
| `seratoFolder` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Path to your Serato crates folder | `VDJOPT` (`Browser`), `VDJXML` |
| `traktorFolder` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak |  | `VDJOPT` (`Browser`), `VDJXML` |
| `rekordboxFolder` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Path to your rekordbox library | `VDJOPT` (`Browser`), `VDJXML` |
| `importV7Databases` | `yes` | boolean (yes/no) | tidak | Automatically import databases from VirtualDJ 7.x or earlier into the new VirtualDJ 8.x format if needed | `VDJOPT` (`Browser`), `VDJXML` |
| `ignoreDrives` | *(kosong)* | kosong | tidak | List of drives to ignore when looking for VirtualDJ databases | `VDJOPT` (`Browser`), `VDJXML` |
| `readOnly` | `no` | boolean (yes/no) | tidak | Set VirtualDJ in read-only mode, the databases on the drives will not be modified | `VDJOPT` (`Browser`), `VDJXML` |
| `searchInFolder` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Search results display results from the current folder first | `VDJOPT` (`Browser`), `VDJXML` |
| `searchInDB` | `yes` | boolean (yes/no) | tidak | Search results display all results from the database | `VDJOPT` (`Browser`), `VDJXML` |
| `searchInOnlineCatalogs` | `yes` | boolean (yes/no) | tidak | Search results display results from online catalogs if an Internet connection is available | `VDJOPT` (`Browser`), `VDJXML` |
| `folderSearch` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Show a search bar above the folder list | `VDJOPT` (`Browser`), `VDJXML` |
| `folderSearchOptions` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | List of what to scan in folder search | `VDJOPT` (`Browser`), `VDJXML` |
| `folderSearchAdditionalListFolders` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Specify additional folders to look for Lists | `VDJOPT` (`Browser`), `VDJXML` |
| `OnlineCatalogsWhenEmpty` | `yes` | boolean (yes/no) | tidak | Only search online catalogs if no local result was found | `VDJOPT` (`Browser`), `VDJXML` |
| `OnlineCatalogs` | *(kosong)* | kosong | tidak | Specify which catalog(s) to use for online search | `VDJOPT` (`Browser`), `VDJXML` |
| `onlineCatalogsContentPreference` | `All` | string/enum | tidak |  | `VDJOPT` (`Browser`), `VDJXML` |
| `showMusic` | `no` | boolean (yes/no) | tidak | Activate filter to show only Audio tracks | `VDJOPT` (`Browser`), `VDJXML` |
| `showVideo` | `no` | boolean (yes/no) | tidak | Activate filter to show only Video tracks | `VDJOPT` (`Browser`), `VDJXML` |
| `showKaraoke` | `no` | boolean (yes/no) | tidak | Activate filter to show only Karaoke tracks | `VDJOPT` (`Browser`), `VDJXML` |
| `searchFields` | `7` | integer | tidak | Fields used by the search engine | `VDJOPT` (`Browser`), `VDJXML` |
| `browserColumns` | `file=wave(7),alba(3),titl(21),arti(16),albu(11),genr(8),bpm(6.5),rati(6.5),leng(6),key(6),comm(9)\|side=titl(40),arti(...` | daftar dipisah '|' | `yes` | Columns displayed in the various browser windows | `VDJOPT` (`Browser`), `VDJXML` |
| `browserSort` | `\|file(virt)=Title;Original Sort Order` | daftar dipisah '|' | tidak | Sort column used in the various browser windows | `VDJOPT` (`Browser`), `VDJXML` |
| `browserGridColumns` | *(kosong)* | kosong | tidak | Columns displayed in the various browser windows while in grid view | `VDJOPT` (`Browser`), `VDJXML` |
| `infoviewColumns` | `alba,titl,arti,mix,year,albu,genr,bpm,key,leng,1see,Xply,play,comm,usr1,usr2` | string panjang/terstruktur | tidak | Fields displayed in the info side-panel | `VDJOPT` (`Browser`), `VDJXML` |
| `showHorizontalSideList` | `no` | boolean (yes/no) | tidak | Show the horizontal sidelist like in older VirtualDJ versions | `VDJOPT` (`Browser`), `VDJXML` |
| `lockFolderOrder` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | When active, the order of folders is locked and can't be moved accidentally by dragging them around | `VDJOPT` (`Browser`), `VDJXML` |
| `keepSortOrder` | `yes` | boolean (yes/no) | tidak | Keep the sort order when you change folder | `VDJOPT` (`Browser`), `VDJXML` |
| `rememberRecurse` | `no` | boolean (yes/no) | tidak | Remember if recurse was used on a folder | `VDJOPT` (`Browser`), `VDJXML` |
| `browserSearchByFirstLetter` | `no` | boolean (yes/no) | tidak | When the focus is on the browser, typing on the keyboard will select the song starting with this letter, instead of using the keyboard mapper | `VDJOPT` (`Browser`), `VDJXML` |
| `lastSelectedFolder` | `[REDACTED]` | REDACTED (sensitif/lokal) | `yes` | Last selected folder (saved for the next session) | `VDJOPT` (`Browser`), `VDJXML` |
| `coverFlow` | `no` | boolean (yes/no) | tidak | Select how to display the cover pictures on the coverflow band | `VDJOPT` (`Browser`), `VDJXML` |
| `lastTrackListDate` | `2026/12/12` | string/enum | `yes` | Last date from the tracklisting.txt file | `VDJOPT` (`Browser`), `VDJXML` |
| `historyDelay` | `45` | integer | tidak | Number of seconds a song needs to be playing before it's considered 'played' and added to the history, tracklisting, etc (default: 45 seconds) | `VDJOPT` (`Browser`), `VDJXML` |
| `writeHistory` | `yes` | boolean (yes/no) | tidak | When disabled, don't log tracks in history and don't update play count or last play date | `VDJOPT` (`Browser`), `VDJXML` |
| `prelistenVisible` | `yes` | boolean (yes/no) | tidak | Show the prelisten control in the info panel | `VDJOPT` (`Browser`), `VDJXML` |
| `prelistenStopOnChange` | `no` | boolean (yes/no) | tidak | Stop the prelisten if it was playing when you switch to a new file in the browser | `VDJOPT` (`Browser`), `VDJXML` |
| `prelistenStartPos` | `-1.0` | desimal | tidak | -1=default, 0 to 1: start at that location in the song | `VDJOPT` (`Browser`), `VDJXML` |
| `autoSearchDB` | `yes` | boolean (yes/no) | tidak | Automatically add any song that VirtualDJ encounters while browsing your folders and drives, to the search database | `VDJOPT` (`Browser`), `VDJXML` |
| `showZipKaraoke` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | When browsing the content of a folder, check for all .zip files to see if it's a karaoke file (.mp3 + .cdg) inside | `VDJOPT` (`Browser`), `VDJXML` |
| `showM3UAsFolders` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | When opening a folder, check if it has .m3u playlist files inside, and if so show them as subfolders | `VDJOPT` (`Browser`), `VDJXML` |
| `fontSize` | `1.0` | desimal | tidak | Font size modifier for the browser | `VDJOPT` (`Browser`), `VDJXML` |
| `browserPadding` | `Small` | string/enum | tidak | Padding around lines in the browser | `VDJOPT` (`Browser`), `VDJXML` |
| `browserBPMDigits` | `2` | integer | `yes` | How many digits after the dot should be displayed in the browser when showing a BPM | `VDJOPT` (`Browser`), `VDJXML` |
| `savePlaylist` | `yes` | boolean (yes/no) | tidak | Automatically save the automix/sidelist/karaoke list between sessions | `VDJOPT` (`Browser`), `VDJXML` |
| `saveUnplayedToSidelist` | `no` | boolean (yes/no) | tidak | When you load a song on a deck, but change your mind and don't play it and load something else, automatically put the song in the sidelist for later | `VDJOPT` (`Browser`), `VDJXML` |
| `removePlayedFromSidelist` | `no` | boolean (yes/no) | tidak | When you play a song long enough to mark it as played, and the song was in the sidelist, remove it from the sidelist | `VDJOPT` (`Browser`), `VDJXML` |
| `browserTextFit` | `smart` | string/enum | tidak | How to display large text in the browser when it's too long to fit | `VDJOPT` (`Browser`), `VDJXML` |
| `tracklistFormat` | `%author - %titleremix` | string/enum | tidak | format used when writing the tracklist.txt file (use the same syntax as the skin engine's text elements) | `VDJOPT` (`Browser`), `VDJXML` |
| `shellIcons` | `no` | boolean (yes/no) | tidak | Display the real OS icons instead of the VirtualDJ flat one, for regular folders | `VDJOPT` (`Browser`), `VDJXML` |
| `sideviewShortcuts` | *(kosong)* | kosong | tidak | List of the folders that have shortcut buttons in the sideview | `VDJOPT` (`Browser`), `VDJXML` |
| `sideView` | *(kosong)* | kosong | tidak | Save the sideview view between sessions | `VDJOPT` (`Browser`), `VDJXML` |
| `gridView` | `no` | boolean (yes/no) | tidak | Display the lists of files as a grid instead of row by row | `VDJOPT` (`Browser`), `VDJXML` |
| `gridViewMaxColumns` | *(tidak ada di `settings.xml`)* | belum terverifikasi | tidak | Maximum number of columns to display in grid view | `VDJOPT` (`Browser`), `VDJXML` |
| `triggerPadView` | `yes` | boolean (yes/no) | tidak | Display the sampler as a pad in the sideview instead of as a list | `VDJOPT` (`Browser`), `VDJXML` |
| `sideViewReco` | `remixes` | string/enum | tidak | Set the mode of the sideview recommendation panel | `VDJOPT` (`Browser`), `VDJXML` |
| `RemixesViewProvider` | `iDJPool` | string/enum | tidak |  | `VDJOPT` (`Browser`), `VDJXML` |
| `liveFeedbackProviders` | `Online` | string/enum | tidak |  | `VDJOPT` (`Browser`), `VDJXML` |
| `logUnsuccessfulSearches` | `no` | boolean (yes/no) | tidak | Automatically save all unsuccessful searches into the file SearchLog.txt | `VDJOPT` (`Browser`), `VDJXML` |
| `chartsCountry` | *(kosong)* | kosong | tidak | Force the charts to show results from another country than where you are currently located | `VDJOPT` (`Browser`), `VDJXML` |
| `filterFolderSplitGenreBySlash` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | When enabled, a slash is seperating genres in filter folders | `VDJOPT` (`Browser`), `VDJXML` |
| `browserAutoZoom` | `no` | boolean (yes/no) | tidak | Automatically zoom the browser on mouse-over | `VDJOPT` (`Browser`), `VDJXML` |
| `browserFontSizeButtons` | `no` | boolean (yes/no) | tidak | Show buttons on the browser toolbar to fine tune the font size, instead of the quick big/small button | `VDJOPT` (`Browser`), `VDJXML` |
| `browserPreviousFoldersButton` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Show a button on the browser toolbar to go back to previous folders | `VDJOPT` (`Browser`), `VDJXML` |
| `browserDaysSongsAreNew` | `7` | integer | tidak | Number of days after first seen a file that it gets the new file icon | `VDJOPT` (`Browser`), `VDJXML` |
| `browserShowSideviewInLists` | `no` | boolean (yes/no) | tidak | Show the sideview's automix, sidelist and karaoke lists in the MyLists folder | `VDJOPT` (`Browser`), `VDJXML` |
| `disableHotplugForNewLists` | `no` | boolean (yes/no) | tidak | Set all new Lists to "disable Hotplug", which will keep the list on the main drive instead of splitting it across the various drives where the content is | `VDJOPT` (`Browser`), `VDJXML` |
| `disableDuplicateForNewLists` | `no` | boolean (yes/no) | tidak | Set all new Lists to "no Duplicates" by default | `VDJOPT` (`Browser`), `VDJXML` |
| `browserAutoExportM3U` | `no` | boolean (yes/no) | tidak | Automatically save a .m3u copy in %AppData%/VirtualDJ/Playlists/ for each list in MyLists (in case you use an external utility that reads only m3u format) | `VDJOPT` (`Browser`), `VDJXML` |
| `browserShowLegacyM3UPlaylists` | `no` | boolean (yes/no) | tidak | Show the old .m3u playlists to keep working with them (in case you use an external utility that also modifies them) | `VDJOPT` (`Browser`), `VDJXML` |
| `browserAutoOpenNewDrive` | `yes` | boolean (yes/no) | tidak | Automatically select a new external drive or usb key when plugged in | `VDJOPT` (`Browser`), `VDJXML` |
| `cdjExportStemsConfig` | `Acapella=vocals, Instrumental=instru+bass+kick+hihat, Melody=instru+bass, Beat=kick+hihat` | string panjang/terstruktur | tidak | List of possible combinations of stems to export on CDJ flash drives | `VDJOPT` (`Browser`), `VDJXML` |
| `cdjExportStems` | `Acapella` | string/enum | tidak | List of stems combinations to export on CDJ flash drive when exporting a new file | `VDJOPT` (`Browser`), `VDJXML` |
| `cdjExportCompatibility` | `CDJ2000nexus` | string/enum | tidak | Minimum level of compatibility for CDJ flash drive databases | `VDJOPT` (`Browser`), `VDJXML` |
| `cdjExportShowAllDrives` | `no` | boolean (yes/no) | tidak | Show all USB drives under the CDJ Export folder | `VDJOPT` (`Browser`), `VDJXML` |
| `cdjExportAutoSyncCues` | `Full` | string/enum | tidak | Automatically keep the cue points synchronized when modified inside VirtualDJ and on a CDJ | `VDJOPT` (`Browser`), `VDJXML` |
| `cdjExportCuesAsMemoryPoints` | `no` | boolean (yes/no) | tidak | Store cue points as memory points as well on cdj export | `VDJOPT` (`Browser`), `VDJXML` |
| `quickFilters` | *(kosong)* | kosong | tidak | List of available quick filters | `VDJOPT` (`Browser`), `VDJXML` |
| `colorRules` | *(kosong)* | kosong | tidak | List of color rules | `VDJOPT` (`Browser`), `VDJXML` |
| `user1FieldName` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Display name for the user-definable tags field | `VDJOPT` (`Browser`), `VDJXML` |
| `user2FieldName` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Display name for the user-definable tags field | `VDJOPT` (`Browser`), `VDJXML` |
| `favoriteGenres` | *(kosong)* | kosong | tidak | List of genres to be offered first when editing the genre field | `VDJOPT` (`Browser`), `VDJXML` |
| `favoriteTags1` | `hit, crowd pleaser, early night, late night, popular, high energy` | string panjang/terstruktur | tidak | List of tags to be offered first when editing the user1 field | `VDJOPT` (`Browser`), `VDJXML` |
| `favoriteTags2` | `wedding, birthday, kids, bar mitzvah, church, underground` | string/enum | tidak | List of tags to be offered first when editing the user2 field | `VDJOPT` (`Browser`), `VDJXML` |

---

## 11. Tags (Resmi: `Tags` / XML: `<tags>`)

| Nama Option | Nilai Sekarang (`settings.xml`) | Bentuk Nilai | Modified | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `getTagsAuto` | `yes` | boolean (yes/no) | tidak | Automatically get infos from the file's tags when a new file is encountered | `VDJOPT` (`Tags`), `VDJXML` |
| `setTagsAuto` | `no` | boolean (yes/no) | tidak | Automatically write infos to the file's tags when something is modified inside VirtualDJ | `VDJOPT` (`Tags`), `VDJXML` |
| `coverDownload` | `exact` | string/enum | tidak | Automatically download cover pictures when a new file without cover is encountered | `VDJOPT` (`Tags`), `VDJXML` |
| `getTitleFromTags` | `yes` | boolean (yes/no) | tidak | Get the title and artist fields from the tag | `VDJOPT` (`Tags`), `VDJXML` |
| `getRatingFromTags` | `yes` | boolean (yes/no) | `yes` | Get the rating field from the tag | `VDJOPT` (`Tags`), `VDJXML` |
| `getCommentFromTags` | `yes` | boolean (yes/no) | tidak | Get the comment field from the tag | `VDJOPT` (`Tags`), `VDJXML` |
| `getCuesFromTags` | `for new files` | string/enum | tidak | Get the cues field from the tag | `VDJOPT` (`Tags`), `VDJXML` |
| `getTagFromZip` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Open zip files to see if there is a mp3 or mp4 file inside to get tags from | `VDJOPT` (`Tags`), `VDJXML` |
| `getRemixWhenParsingFilenames` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Get the remix field when filename are formated like "artist - title (remix)" or "artist - title [remix]" | `VDJOPT` (`Tags`), `VDJXML` |
| `useKeyFromTag` | `no` | boolean (yes/no) | tidak | Prefer to use the key from the tag instead of the value calculated by VirtualDJ | `VDJOPT` (`Tags`), `VDJXML` |
| `cleanTagsInDeckDisplay` | `yes` | boolean (yes/no) | tidak | title, artist, featuring and remix are uniformly formatted for display in the deck's tag info display | `VDJOPT` (`Tags`), `VDJXML` |
| `folderTreeDoubleClick` | *(tidak ada di `settings.xml`)* | belum terverifikasi | tidak | Select what happens when double-clicking a folder in the folder tree | `VDJOPT` (`Tags`), `VDJXML` |

---

## 12. Automix (Resmi: `Automix` / XML: `<automix>`)

| Nama Option | Nilai Sekarang (`settings.xml`) | Bentuk Nilai | Modified | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `automixMode` | `smart` | string/enum | tidak | Force the automix engine to use one particular mode | `VDJOPT` (`Automix`), `VDJXML` |
| `fadeLength` | `4.0` | desimal | tidak | Length (in seconds) of the transition when using "fade" automix. Negative length adds delay between songs | `VDJOPT` (`Automix`), `VDJXML` |
| `automixRepeat` | `no` | boolean (yes/no) | tidak | The automix playlist will repeat from the beginning when it reaches the end | `VDJOPT` (`Automix`), `VDJXML` |
| `automixAutoRemovePlayed` | `no` | boolean (yes/no) | tidak | Files will be removed from the automix playlist when they get played during automix, or when they get played any time | `VDJOPT` (`Automix`), `VDJXML` |
| `automixDualDeck` | `no` | boolean (yes/no) | tidak | Use both decks and the crossfader to perform the automix, instead of doing everything on a single deck | `VDJOPT` (`Automix`), `VDJXML` |
| `autoMixBeatMatchOnFade` | `yes` | boolean (yes/no) | tidak | When automix mode is set to fade and songs tempo is close to each other, they will be beatmatched | `VDJOPT` (`Automix`), `VDJXML` |
| `automixSkipLength` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Number of beats to fade when forcing automix to skip to a different song (double-click or mix_now for example) | `VDJOPT` (`Automix`), `VDJXML` |
| `automixMaxLength` | `0` | integer | tidak | Maximum time (in seconds) a song will play in automix before skipping to the next song | `VDJOPT` (`Automix`), `VDJXML` |
| `automixDoubleClick` | `mix now` | string/enum | tidak | While automix is active, select what happens when double-clicking a song | `VDJOPT` (`Automix`), `VDJXML` |
| `automixTempoMode` | `keep pitch` | string/enum | tidak | When automix mixes to the next song, it can either go back to 0% pitch, keep the pitch the same, or keep the bpm the same (when possible within a pitch of +-... | `VDJOPT` (`Automix`), `VDJXML` |

---

## 13. Internet (Resmi: `Internet` / XML: `<internet>`)

Kategori ini berstatus **tidak dibahas** sesuai Aturan 5 (tidak relevan atau tidak memiliki padanan di Rekordbox untuk profil FLX4). Total 32 opsi di daftar resmi (`VDJOPT` bagian `Internet`, `https://www.virtualdj.com/manuals/virtualdj/appendix/optionslist.html`):

`internetProxyURL`, `internetProxyPort`, `internetProxyUsername`, `internetProxyPassword`, `stayLoggedIn`, `dontLogin`, `checkUpdates`, `earlyAccessUpdates`, `sendHistory`, `sendAnonymousStats`, `autoRefreshDRM`, `liveFeedback`, `liveFeedbackUseBpm`, `netsearchVideoQuality`, `netsearchAudioQuality`, `spotifyAudioQuality`, `spotifySharedPlaylists`, `cloudDriveEngine`, `cloudDriveSynchronization`, `cloudDriveFullAccess`, `cloudDriveSync`, `cloudDrivePauseSync`, `vdjRemoteDevices`, `vdjRemoteIPs`, `os2l`, `os2lDirectIp`, `os2lBeatOffset`, `oscPort`, `oscPortBack`, `oscInitSubscribe`, `askTheDJMonitoring`, `askTheDJFrequency`.

---

## 14. Record (Resmi: `Record` / XML: `<record>`)

Kategori ini berstatus **tidak dibahas** sesuai Aturan 5 (tidak relevan atau tidak memiliki padanan di Rekordbox untuk profil FLX4). Total 15 opsi di daftar resmi (`VDJOPT` bagian `Record`, `https://www.virtualdj.com/manuals/virtualdj/appendix/optionslist.html`):

`recordFile`, `recordFormat`, `recordQuality`, `recordAutoStart`, `recordWaitForSound`, `recordPauseOnSilence`, `recordOverwrite`, `recordAutoSplit`, `recordWriteCueFile`, `recordVideoResolution`, `recordVideoHardwareAcceleration`, `recordMicrophone`, `recordBitDepth`, `recordVideoFps`, `recordVideoCodec`.

---

## 15. Broadcast (Resmi: `Broadcast` / XML: `<broadcast>`)

Kategori ini berstatus **tidak dibahas** sesuai Aturan 5 (tidak relevan atau tidak memiliki padanan di Rekordbox untuk profil FLX4). Total 15 opsi di daftar resmi (`VDJOPT` bagian `Broadcast`, `https://www.virtualdj.com/manuals/virtualdj/appendix/optionslist.html`):

`broadcastMode`, `broadcastVideoQuality`, `broadcastVideoQualityCustom`, `broadcastServer`, `broadcastDirectFormat`, `broadcastDirectPort`, `broadcastDirectQuality`, `broadcastDirectMaxClients`, `broadcastDirectName`, `broadcastSongInfo`, `broadcastSongInfoFormat`, `podcastName`, `broadcastVideoProvider`, `broadcastVideoURL`, `broadcastVideoKey`.

---

## 16. Options (Resmi: `Options` / XML: `<options>`)

| Nama Option | Nilai Sekarang (`settings.xml`) | Bentuk Nilai | Modified | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `ABtesting` | *(tidak ada di `settings.xml`)* | belum terverifikasi | tidak |  | `VDJOPT` (`Options`), `VDJXML` |
| `language` | `English` | string/enum | tidak | Language-file used for translation | `VDJOPT` (`Options`), `VDJXML` |
| `loadSecurity` | `silent` | string/enum | `yes` | Ask a confirmation message if you try to load a song on a deck that is already playing. Silent will not load and not show a confirmation dialog. | `VDJOPT` (`Options`), `VDJXML` |
| `endOfSongWarning` | `30` | integer | tidak | Time left in song (in seconds) when to show the end-of-song warning | `VDJOPT` (`Options`), `VDJXML` |
| `autoDiscMarker` | `no` | boolean (yes/no) | tidak | Automatically put the disc marker back to 0 degrees on cue points | `VDJOPT` (`Options`), `VDJXML` |
| `sandboxSplitHeadphones` | `yes` | boolean (yes/no) | tidak | In sandbox mode, sends the sandbox master to the left ear of your headphones, and the sandbox pfl to the right ear | `VDJOPT` (`Options`), `VDJXML` |
| `sandboxPreviewOnly` | `no` | boolean (yes/no) | tidak | In preview only sandbox mode, only the song position is reflected in the sandbox. volumes, crossfaders, equalizers and effects are still applied to the main ... | `VDJOPT` (`Options`), `VDJXML` |
| `VDJScriptGlobalVariables` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | List of persistent global variables saved by your scripts | `VDJOPT` (`Options`), `VDJXML` |
| `crashGuard` | `yes` | boolean (yes/no) | tidak | CrashGuard constantly monitors the VirtualDJ process, and silently reboot it without interruption if something goes wrong | `VDJOPT` (`Options`), `VDJXML` |
| `crashReportLevel` | `0` | integer | tidak | If you experience some problems and the technical support ask you to submit more detailed dump files, set this to the value the technical support agent told you | `VDJOPT` (`Options`), `VDJXML` |
| `poiEditorShowAll` | `no` | boolean (yes/no) | tidak | Show system POIs in the POI Editor | `VDJOPT` (`Options`), `VDJXML` |
| `poiEditorSnap` | `no` | boolean (yes/no) | tidak | Snap POIs to the beat in the POI Editor | `VDJOPT` (`Options`), `VDJXML` |
| `nonColoredPoi` | `Default` | string/enum | tidak | Specify how to choose the default color for CUEs and other POIs that don't have a specific color | `VDJOPT` (`Options`), `VDJXML` |
| `colorPicker` | `auto` | string/enum | tidak | Select which colorPicker to use. 'auto' uses gradient in tag editor and simple otherwise | `VDJOPT` (`Options`), `VDJXML` |
| `settingPage` | `Options` | string/enum | `yes` | Last page used in settings | `VDJOPT` (`Options`), `VDJXML` |
| `dontShowAgain` | `AutoSmartKey` | string/enum | tidak | Dialogs that you asked not to show again | `VDJOPT` (`Options`), `VDJXML` |
| `vstFxFolder` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Folder where your VST3 effects are installed. On Mac this is typically /Library/Audio/Plug-Ins/VST3 and on Windows C:\Program Files\Common Files\VST3 | `VDJOPT` (`Options`), `VDJXML` |
| `showTipOfTheDay` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | show Tip Of The Day when new ones are available | `VDJOPT` (`Options`), `VDJXML` |
| `tipOfTheDayAlreadySeen` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | list of Tip Of The Day already clicked or closed (that won't be shown again) | `VDJOPT` (`Options`), `VDJXML` |
| `skinStarterTip` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak |  | `VDJOPT` (`Options`), `VDJXML` |
| `startOfDayHour` | `8` | integer | tidak | Hour (in 24h format) at which to cut into a new date in tracklisting.txt (default: 8 AM) | `VDJOPT` (`Options`), `VDJXML` |
| `automaticDatabaseBackupPeriod` | `0` | integer | tidak | Number of days between each automatic database backup, or 0 for no automatic backup | `VDJOPT` (`Options`), `VDJXML` |
| `databaseBackupLocation` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Folder to store database backups | `VDJOPT` (`Options`), `VDJXML` |
| `watchFolders` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | Comma-separated list of folders to automatically scan on startup to check for new files | `VDJOPT` (`Options`), `VDJXML` |
| `fluidAnalysis` | `auto` | string/enum | tidak | If set to auto, fluid grid analysis will be perfomed automatically on tracks that require it | `VDJOPT` (`Options`), `VDJXML` |
| `fluidRange` | `60-180` | string/enum | tidak | Set the range that the AI engine will use to set fluid grids | `VDJOPT` (`Options`), `VDJXML` |
| `fluidSensitivity` | `30` | integer | tidak | Sensitivity of the fluid grid engine. smaller value means better beat position precision, but more fluctuations. (in max ms between anchor and real beat posi... | `VDJOPT` (`Options`), `VDJXML` |
| `fluidDownbeatSensitivity` | `8` | integer | tidak | Sensitivity of the fluid grid engine to set downbeat changes. (in number of consecutive stable downbeats) | `VDJOPT` (`Options`), `VDJXML` |
| `actionEditorDefaultView` | `natural language` | string/enum | tidak | Select which view to show by default in the action editor | `VDJOPT` (`Options`), `VDJXML` |
| `aiPromptQuality` | *(tidak ada di `settings.xml`)* | belum terverifikasi | tidak | Select if AIPrompt should provide more thoughful answers, or try to answer faster | `VDJOPT` (`Options`), `VDJXML` |

---

## 17. Performance (Resmi: `Performance` / XML: `<performance>`)

| Nama Option | Nilai Sekarang (`settings.xml`) | Bentuk Nilai | Modified | Ringkasan Fungsi | Sumber |
|---|---|---|---|---|---|
| `stemsRealtimeSeparation` | `Always` | string/enum | tidak | - Always: separate every song when loading\n- On-Demand: only separate songs that make use of stems (will have a small delay with reduced quality when starti... | `VDJOPT` (`Performance`), `VDJXML` |
| `stemsSavedStems` | `Automatic` | string/enum | `yes` | Choose if a prepared stems file should be saved automatically after a real-time separation | `VDJOPT` (`Performance`), `VDJXML` |
| `stemsGPU` | `NVIDIA GeForce RTX 3050 6GB Laptop GPU` | string/enum | `yes` |  | `VDJOPT` (`Performance`), `VDJXML` |
| `stemsFix` | *(kosong)* | kosong | tidak | If your computer is a little too old, try one of these options | `VDJOPT` (`Performance`), `VDJXML` |
| `stemsSavedFolder` | `[REDACTED]` | REDACTED (sensitif/lokal) | `yes` | By default prepared stems files are saved alongside their source file in the source file's folder. If you want all the prepared stems to be saved instead in ... | `VDJOPT` (`Performance`), `VDJXML` |
| `skinUseLowPowerGPU` | `Default` | string/enum | tidak | For laptop with dual-GPU, select if the skin and video should use the internal low-power GPU (to preserve battery) or the discrete high-power GPU. The low-po... | `VDJOPT` (`Performance`), `VDJXML` |
| `skinUseLowPowerGPU` | `Default` | string/enum | tidak |  | `VDJOPT` (`Performance`), `VDJXML` |
| `skinFPS` | `30` | integer | tidak | Set the number of frames per seconds the skin is updated. A higher value will make animation smoother, a lower value will make cpu usage lower | `VDJOPT` (`Performance`), `VDJXML` |
| `sampleRate` | `44100` | integer | tidak | Force the internal samplerate. If set to "Automatic" VirtualDJ will use the samplerate recommended by your soundcard. If you are playing mostly music files, ... | `VDJOPT` (`Performance`), `VDJXML` |
| `latency` | `0` | integer | tidak | latency in samples | `VDJOPT` (`Performance`), `VDJXML` |
| `ultraLatency` | `yes` | boolean (yes/no) | tidak | Set to yes to minimize the latency when using ASIO sound drivers. If you hear some cracks in ASIO, try to turn this off. | `VDJOPT` (`Performance`), `VDJXML` |
| `maxPreloadLength` | `60` | integer | tidak | Prevent overloading your memory, by not fully preloading any song that is longer than this value (in minutes). Set to -1 to always preload. 0 to select autom... | `VDJOPT` (`Performance`), `VDJXML` |
| `maxStemLength` | `59` | integer | tidak | Prevent overloading your memory, by not fully preloading stems for any song that is longer than this value (in minutes). Set to -1 to always try to allocate ... | `VDJOPT` (`Performance`), `VDJXML` |
| `pitchQuality` | `3` | integer | tidak | Choose which algorithm to use when pitching/scratching/mastertempo. 1 is fastest, 2 is good quality, 3 is excellent quality, 4 is best quality but requires f... | `VDJOPT` (`Performance`), `VDJXML` |
| `scratchFilterQuality` | `14` | integer | tidak | Choose the quality of the algorithm used for the scratching. Higher values increase sound quality but also increase cpu usage. Default is 14, maximum is 48 | `VDJOPT` (`Performance`), `VDJXML` |
| `songLoadPriority` | `normal` | string/enum | tidak | Lower song load priority to prevent audio drop-outs while loading | `VDJOPT` (`Performance`), `VDJXML` |
| `experimentalBeatAnalyzer` | `no` | boolean (yes/no) | tidak |  | `VDJOPT` (`Performance`), `VDJXML` |
| `experimentalSkinEngine` | `auto` | string/enum | tidak | Improve skin rendering performance | `VDJOPT` (`Performance`), `VDJXML` |
| `experimentalWaveColors` | `yes` | boolean (yes/no) | tidak |  | `VDJOPT` (`Performance`), `VDJXML` |
| `experimentalFasterStartup` | `no` | boolean (yes/no) | tidak |  | `VDJOPT` (`Performance`), `VDJXML` |
| `safeVideoDecode` | `yes` | boolean (yes/no) | tidak | Use this if your are experiencing troubles with old video drivers using hardware decoding of videos | `VDJOPT` (`Performance`), `VDJXML` |
| `analyzeSongsOnView` | `yes` | boolean (yes/no) | tidak | When enabled, unscanned files are automatically scanned as they are browsed | `VDJOPT` (`Performance`), `VDJXML` |
| `keepBPMonAnalyzerUpdate` | `no` | boolean (yes/no) | tidak | When enabled, automatically detected bpm and beat-grid will not be updated when the bpm analyzer has been updated. Only manual re-scan will then update the b... | `VDJOPT` (`Performance`), `VDJXML` |
| `disableMidi2` | `no` | boolean (yes/no) | `yes` | Disable the MIDI2 Windows Update that caused many controllers to stop working | `VDJOPT` (`Performance`), `VDJXML` |

---

## 18. Selisih Daftar Resmi (`VDJOPT`) vs `settings.xml` Lokal (b9644)

### 18.1 Kunci di `settings.xml` lokal yang TIDAK ada di Daftar Resmi (`VDJOPT`)

Sebagian merupakan kunci internal/baru di VirtualDJ 2026 b9644, pengaturan khusus hardware (`PIFLX4-*`), atau state UI/panel. Nilai sensitif tetap disensor.

| Grup XML | Nama Kunci | Nilai Sekarang | Bentuk Nilai | Modified | Sumber |
|---|---|---|---|---|---|
| `<broadcast>` | `broadcastServers` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<browser>` | `ContentUnlimitedCatalogs` | *(kosong)* | kosong | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<browser>` | `ContentUnlimitedWhenEmpty` | `yes` | boolean (yes/no) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<browser>` | `searchInContentUnlimited` | `yes` | boolean (yes/no) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<browser>` | `shazam` | *(kosong)* | kosong | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<browser>` | `sideViewShortcutsHidden` | *(kosong)* | kosong | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<controllers>` | `PIFLX4-FaderStartStop` | `no` | boolean (yes/no) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<controllers>` | `controllerMenu` | *(kosong)* | kosong | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<controllers>` | `controllerState` | *(kosong)* | kosong | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<controllers>` | `controllersCustomization` | *(kosong)* | kosong | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<controllers>` | `djcButtons` | *(kosong)* | kosong | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<controls>` | `defaultStemsEqMode` | `EZRemix` | string/enum | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<controls>` | `internalPluginLocations` | *(kosong)* | kosong | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `deezerAccessCode` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `dropboxRefreshCode` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `gdriveRefreshCode` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `iRemote` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `iRemoteDefaultPort` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `iRemoteList` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `icloudRefreshCode` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `internetLogin` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `oneTimeMsg` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `onedriveRefreshCode` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `soundcloudRefreshCode` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `sprftk` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `tidalRefreshCode` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<internet>` | `usageStats` | `[REDACTED]` | REDACTED (sensitif/lokal) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `autoUpdateFailedCount` | `0` | integer | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `autoUpdateFailedSvn` | `0` | integer | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `autoUpdateFailedTime` | *(kosong)* | kosong | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `colorPickersystemCustom` | *(kosong)* | kosong | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `database` | `1797051642` | integer | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `databaseBackupLast` | `1797051642` | integer | `yes` | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `eventSchedule` | *(kosong)* | kosong | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `forceLite` | `no` | boolean (yes/no) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `guid` | `47ac851c-4214-4417-b2b4-c64b7eda397f` | string/enum | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `lastUse` | `0` | integer | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `lastUsedBuild` | `9644` | integer | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `lightShowProgram` | `Auto` | string/enum | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `limitedEdition` | `no` | boolean (yes/no) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `shopDemoMode` | `no` | boolean (yes/no) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `showTutorials` | `no` | boolean (yes/no) | `yes` | `VDJXML` (tidak ada di `VDJOPT`) |
| `<options>` | `timestamp` | `2115033173` | integer | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<performance>` | `peakAudioCpu` | `0.0` | desimal | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<performance>` | `peakAudioCpuStems` | `0.0` | desimal | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<performance>` | `stemsFixExtra` | *(kosong)* | kosong | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<performance>` | `stemsSpeed` | `187, 1023` | daftar (2 nilai) | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<skins>` | `rhythmZoomSaved` | `0.250` | desimal | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<skins>` | `scratchZoomSaved` | `0.250` | desimal | tidak | `VDJXML` (tidak ada di `VDJOPT`) |
| `<skins>` | `skinPosition` | *(kosong)* | kosong | tidak | `VDJXML` (tidak ada di `VDJOPT`) |

### 18.2 Kunci di Daftar Resmi (`VDJOPT`) yang TIDAK ada di `settings.xml` lokal

| Kategori Resmi (`VDJOPT`) | Nama Option | Catatan | Sumber |
|---|---|---|---|
| `Browser` | `gridViewMaxColumns` | Tidak muncul di `settings.xml` lokal (kemungkinan deprecated, khusus macOS, atau hanya ditulis jika diubah) | `VDJOPT` (`Browser`) |
| `Internet` | `spotifySharedPlaylists` | Tidak muncul di `settings.xml` lokal (kemungkinan deprecated, khusus macOS, atau hanya ditulis jika diubah) | `VDJOPT` (`Internet`) |
| `Options` | `ABtesting` | Tidak muncul di `settings.xml` lokal (kemungkinan deprecated, khusus macOS, atau hanya ditulis jika diubah) | `VDJOPT` (`Options`) |
| `Options` | `aiPromptQuality` | Tidak muncul di `settings.xml` lokal (kemungkinan deprecated, khusus macOS, atau hanya ditulis jika diubah) | `VDJOPT` (`Options`) |
| `Tags` | `folderTreeDoubleClick` | Tidak muncul di `settings.xml` lokal (kemungkinan deprecated, khusus macOS, atau hanya ditulis jika diubah) | `VDJOPT` (`Tags`) |
