# Bilingual String Dictionary (ID <-> EN) - MyTag Wizard

**Gate G1 Status**: `IMPLEMENTED-EXCEPT-WIZARD`  
**Governing Charter**: Charter C13 (Wizard content localization deferred pending Malik review & approval; UI chrome localized to English immediately). Active Siklus 4 `KM-01` approval table (with proposed resource keys) lives in [`docs/koordinasi/KEPUTUSAN-MENUNGGU.md`](../koordinasi/KEPUTUSAN-MENUNGGU.md).  
**Source Files**:
- `app/src/main/java/com/djlibandro/mytag/MyTagRules.kt` (`GENRE_RULES`, `VOCAL_RULES`)
- `app/src/main/java/com/djlibandro/mytag/MyTagValues.kt` (`MyTagValues.GENRE_NOTE` & `MyTagDescriptions.ENERGIES`)

---

## 1. Genre Guidance Note (`wizard_genre_note`)

| Key | Indonesian (Active Source) | Proposed English Translation |
|---|---|---|
| `wizard_genre_note` | "Jangan menilai dari siapa penyanyinya. Nilai dari pola drum." | "Do not judge by the vocalist. Judge by the drum pattern." |

---

## 2. Genre Rule Questions (`GENRE_RULES`)

### Rule 1: Sample
| # | Indonesian (Active Source) | Proposed English Translation |
|---|---|---|
| 1 | Durasinya pendek atau berupa loop? | Short duration or a loop? |
| 2 | Tidak ada struktur lagu (intro, verse, drop)? | No song structure (intro, verse, drop)? |
| 3 | Hanya satu elemen (drum, vokal, atau efek)? | Only a single element (drums, vocal, or FX)? |

### Rule 2: Jersey Club
| # | Indonesian (Active Source) | Proposed English Translation |
|---|---|---|
| 1 | Kick patah-patah dan cepat, bukan lurus? | Broken and fast kick pattern, not straight four-on-the-floor? |
| 2 | Ada vokal yang dipotong-potong berulang atau bunyi cicit kasur? | Chopped repetitive vocal samples or bed-squeak sound? |
| 3 | Judul ada kata Jersey? | Title contains the word Jersey? |

### Rule 3: Baile/Miami
| # | Indonesian (Active Source) | Proposed English Translation |
|---|---|---|
| 1 | Bass 808 panjang dan bergetar? | Long vibrating 808 sub-bass? |
| 2 | Perkusi ramai seperti drum Brasil? | Dense percussion like Brazilian drums? |
| 3 | Judul ada Baile, Miami, Funk, atau Booty? | Title contains Baile, Miami, Funk, or Booty? |

### Rule 4: UK Garage
| # | Indonesian (Active Source) | Proposed English Translation |
|---|---|---|
| 1 | Ritme melompat atau shuffle, kick tidak di tiap ketukan? | Skipping or shuffled rhythm, kick not on every beat? |
| 2 | Bass dalam dan bergoyang? | Deep, groovy, bouncing bassline? |
| 3 | Vokal R&B dipotong-potong? | Chopped R&B vocal cuts? |
| 4 | Judul ada UKG, Garage, Bassline, atau 2-Step? | Title contains UKG, Garage, Bassline, or 2-Step? |

### Rule 5: Afro
| # | Indonesian (Active Source) | Proposed English Translation |
|---|---|---|
| 1 | Ada bunyi bass bulat "dug-dug" (log drum) atau perkusi Afrika? | Rounded "thud-thud" bass (log drum) or African percussion? |
| 2 | Judul ada Amapiano atau Afro? | Title contains Amapiano or Afro? |

### Rule 6: Bass
| # | Indonesian (Active Source) | Proposed English Translation |
|---|---|---|
| 1 | Ada bunyi wobble atau growl? | Wobble or growl bass synthesis? |
| 2 | Drop berat dan agresif? | Heavy, aggressive drop? |
| 3 | Judul ada Dubstep atau Bass? | Title contains Dubstep or Bass? |

### Rule 7: Breaks
| # | Indonesian (Active Source) | Proposed English Translation |
|---|---|---|
| 1 | Drum patah-patah (break) tanpa kick lurus? | Broken beat / breakbeat without a four-on-the-floor kick? |
| 2 | Judul ada Breaks? | Title contains Breaks? |

### Rule 8: House
| # | Indonesian (Active Source) | Proposed English Translation |
|---|---|---|
| 1 | Kick lurus di tiap ketukan (dug-dug-dug-dug)? | Four-on-the-floor kick on every beat? |
| 2 | Hi-hat "tss" di sela kick? | Off-beat open hi-hat between kick hits? |

### Rule 9: Hip-Hop
| # | Indonesian (Active Source) | Proposed English Translation |
|---|---|---|
| 1 | Ada rap di dalam lagu? | Does the track contain rapping? |
| 2 | Beat trap (hi-hat cepat) atau boom-bap (snare tebal)? | Trap beat (rolling hi-hats) or boom-bap (heavy punchy snare)? |
| 3 | Artisnya rapper? | Is the performing artist a rapper? |

### Rule 10: R&B
| # | Indonesian (Active Source) | Proposed English Translation |
|---|---|---|
| 1 | Vokal halus atau sensual? | Smooth, sensual vocal delivery? |
| 2 | Tempo pelan atau berupa blend? | Slow tempo or a blend edit? |
| 3 | Judul ada R&B, RNB, Blend, atau Slowed? | Title contains R&B, RNB, Blend, or Slowed? |

---

## 3. Vocal Rule Questions (`VOCAL_RULES`)

| Tag | Indonesian Question (Active Source) | Proposed English Translation |
|---|---|---|
| `Instrumental` | Tidak ada vokal utama, atau hanya chop pendek dan teriakan? | No lead vocal, or only short chops and hype chants? |
| `Indo` | Liriknya bahasa Indonesia? | Lyrics in Indonesian? |
| `Rap` | Ada bagian rap? | Contains rap verse/sections? |
| `R&B` | Vokalnya halus, soulful, atau gaya diva? | Smooth, soulful, or diva-style vocal? |
| `Pop` | Ada hook catchy yang mudah dinyanyikan bareng? | Catchy melodic hook that is easy to sing along? |

---

## 4. Energy Descriptions (`MyTagDescriptions.ENERGIES`)

| Level | Indonesian Feel / Fit (Active Source) | Proposed English Feel / Fit |
|---|---|---|
| `Low` | "Bisa ngobrol sambil dengar" / "Opener, chill" | "Can converse while listening" / "Opener, chill" |
| `Mid` | "Goyang pelan" / "Warm-up, builder" | "Gentle groove" / "Warm-up, builder" |
| `High` | "Orang sudah joget" / "Isi set" | "Crowd is dancing" / "Set body" |
| `Peak` | "Semua teriak atau lompat" / "Puncak set" | "Everyone screams or jumps" / "Set peak" |

---

## 5. Track Testing Statuses

| Tag | Meaning / Indonesian | English Equivalent |
|---|---|---|
| `Untested` | Belum diuji di lantai dansa | Untested in a live set |
| `Proven` | Sudah terbukti bekerja di kerumunan | Crowd-tested & proven |
| `Flopped` | Gagal mengangkat kerumunan | Tested but did not connect |

---

## 6. Chrome Strings (Migrated to English in `strings.xml` & `MyTagSheet.kt`)

| String Resource ID | English Value | Indonesian Prior Value |
|---|---|---|
| `wizard_action_yes` | Yes | Ya |
| `wizard_action_no` | No | Tidak |
| `wizard_action_select_manually` | Select Manually | Pilih Manual |
| `wizard_action_save_to_summary` | Save to Summary | Simpan ke Ringkasan |
| `wizard_action_continue_energy` | Continue to ENERGY | Lanjut ke ENERGY |
| `wizard_action_continue_vocal` | Continue to VOCAL | Lanjut ke VOCAL |
| `wizard_action_continue_status` | Continue to STATUS | Lanjut ke STATUS |
| `wizard_action_continue_summary` | Continue to SUMMARY | Lanjut ke RINGKASAN |
| `wizard_status_prompt` | Select track test status: | Pilih status pengujian lagu: |
| `wizard_action_change` | Change | Ubah |
| `wizard_vocal_none` | None | Tidak ada / Kosong |
| `wizard_summary_title` | Summary | Ringkasan |
| `wizard_action_clear` | Clear | Kosongkan |
| `action_selected` | Selected | Terpilih |
| `action_undo` | Undo | Batal |
| `player_snippet_notice` | 30-sec preview from SoundCloud | Cuplikan 30 detik SoundCloud |
| `toast_no_download_link` | No download link | Tidak ada tautan unduhan |
| `toast_added_to_crate` | Added to crate | Ditambahkan ke crate |
| `toast_already_in_crate` | Already in crate | Sudah ada di crate |
| `toast_exported_tracks` | Exported %1$d tracks | Berhasil mengekspor %1$d trek |
| `inbox_count_moved_to_queue` | %1$d moved to Queue | %1$d dipindahkan ke Queue |
| `inbox_date_filter` | Date | Tanggal |
| `inbox_date_filter_desc` | Date Filter | Filter Tanggal |
| `inbox_clear_date_filter` | Clear date filter | Hapus filter tanggal |
