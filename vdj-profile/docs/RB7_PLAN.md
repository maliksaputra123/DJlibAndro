# Rencana Penerapan Berurutan (`RB7_PLAN.md`)

Seluruh butir berisiko rendah telah disetujui otomatis oleh **Mode Otonom (bagian 0 butir 3)**. Butir yang membutuhkan **salinan mapper FLX4 lewat UI VirtualDJ** tidak memblokir pekerjaan otomatis dan dicatat di [TODO_SAYA.md](file:///d:/rekord%20to%20vdj/docs/TODO_SAYA.md).

---

## Urutan Eksekusi (Fase I → Fase L)

| Fase | Lingkup & Butir Penerapan | Cara Penerapan | Risiko | Status |
|---|---|---|---|---|
| **Fase I** | **Deck, Cue, Loop, Jog, Sync:** set `pitchRange=6.0`, `quantizeScratch=no`, `loadSecurity=silent`, `hotcueMode=play`, `cueMode=cue`, `vinylMode=yes`, `masterTempo=yes`, `loopDefault=4.0`, `autoCue=skip silence`, `faderStart=no`, `PIFLX4-FaderStartStop=no`; pertahankan `padsPagesChanged` `Stems S` & `Stems R` aktif | `settings.xml` + `settings.keep.json` | Rendah | Siap dikerjakan |
| **Fase I** | Hapus override `PIFLX4 - RB-Style` dari `settings.keep.json`, `profile.json`, & `Mappers\` agar tidak ada mapper kosong yang mematikan FLX4 | `settings.keep.json`, `profile.json`, hapus file mapper kosong di VDJ `Mappers\` | Rendah (memulihkan FLX4!) | Siap dikerjakan |
| **Fase I** | **Opsional jika butuh saat tes fisik:** `SHIFT+PLAY`, `SHIFT+SYNC` daftar persis `6/10/16/100`, toggle `SLIP`/`VINYL` di FLX4 | `salinan mapper FLX4 (butuh langkah UI user)` | Menengah | Dicatat di `TODO_SAYA.md` |
| **Fase J** | **FX (`RB Pad FX 1`, `Stems R` Slot 4 & 8, Beat FX):** perbarui `RB Pad FX 1.xml` sesuai `rb7_manual` hal. 134 (`while_pressed` + `padfx_single` untuk Release FX); isi `Stems R.xml` Pad 1 (`delay 1bt while_pressed`) & Pad 5 (`echo out 1/8bt while_pressed`); set `audio/fxProcessing=Post-fader`, `controls/effects`, `pluginBanks`, dan `fxLists` (`RB7 Beat FX`) | `pad XML` (`Pads\`) + `settings.xml` | Rendah | Siap dikerjakan |
| **Fase K** | **Mixer, Browse, Library, Shortcut:** set `crossfaderCurve=0.5`, `autoHeadphones=no`, `pflOnSelect=no`, `keyDisplay=Musical`, `browserBPMDigits=2`, `getRatingFromTags=yes`, `browserColumns` ala RB7; perbaiki arah `W/E` & `U/I` serta lengkapi `Keyboard - RB-Style.xml` | `settings.xml` + `mapper keyboard` | Rendah | Siap dikerjakan |
| **Fase K2** | **Skin `RB7 Performance`:** terapkan palet gelap RB7 (`#0E0F11`/`#18191C`), aksen RB7 Cyan `#0099FF` & Oranye `#E85A1B`, browser highlight `#193B57`, platter `$spinner=2`, indikator `VINYL/SLIP/Q/MT/SYNC/MASTER`, lalu uji screenshot otomatis vs `reference/rekordbox_ui/` & cek FPS (maks 3 putaran) | `skin` (`RB7 Performance.zip`) | Rendah (tidak edit skin bawaan) | Siap dikerjakan |
| **Fase L** | **Setting Portable, Skrip & Penutup:** perbaiki bug `$PSScriptRoot` di `Check-Secrets.ps1` jika dipanggil tanpa argumen, perbarui `Import-VDJProfile.ps1` & `Export-VDJProfile.ps1` (tanpa `PIFLX4 - RB-Style`), perbarui `settings.keep.json`, jalankan uji `-WhatIf` & `Check-Secrets`, tulis `TEST_CHECKLIST.md` (≤ 15 langkah) & `TODO_SAYA.md`, update `STATUS.md` & `CHANGES.md` | `scripts/*.ps1`, `settings.keep.json`, `docs/*.md` | Rendah | Siap dikerjakan |
