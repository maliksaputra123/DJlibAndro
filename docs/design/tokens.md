# Design Tokens — Apple Music Dark Theme (djlibandro)

Referensi Utama: `apple-music.design.md` & `PRD.md` Bagian 12.

## 1. Color Palette

| Token | Hex | Pemakaian |
|---|---|---|
| `bg` | `#000000` | Background canvas utama seluruh aplikasi |
| `surface` | `#1D1D1F` | Permukaan baris, card, container |
| `surface-raised` | `#2C2C2E` | Tombol sekunder, segmented control aktif, dialog |
| `surface-card` | `#161618` | Kontras card halus di atas background hitam |
| `hairline` | `#38383A` | Garis pembatas tipis (0.5dp) pada top bar & bottom bar |
| `hairline-subtle` | `#33FFFFFF` | Divider transparan tipis |
| `text-primary` | `#F5F5F7` | Judul, nama track, teks utama |
| `text-secondary` | `#86868B` | Nama artis, label status, metadata sekunder |
| `text-tertiary` | `#6E6E73` | Keterangan kecil, timestamp |
| `accent` | `#FA243C` | Apple Music Red (satu-satunya warna aksi aktif) |
| `accent-deep` | `#D6143A` | Varian gelap aksen untuk container |

### Status Link (Aturan Mutlak: Jangan Pakai Merah)
| Token | Hex | Keterangan |
|---|---|---|
| `link-alive` | `#30D158` | Titik hijau lembut + teks `Alive` |
| `link-dead` | `#636366` | Abu redup tercoret + teks `Dead` |
| `link-unverified` | `#8E8E93` | Abu netral + tanda tanya `Can't verify` |
| `link-checking` | `#0A84FF` | Biru halus + teks `Checking...` |

## 2. Corner Radius

| Token | Nilai | Pemakaian |
|---|---|---|
| `radius-sm` | `10.dp` | Artwork thumbnail baris, status badge kecil |
| `radius-md` | `18.dp` | Card, artwork detail, dialog popup |
| `radius-lg` | `30.dp` | Surface sheet besar |
| `radius-pill` | `980.dp` | Tombol CTA (Scan, Add, Play), chip segmented |

## 3. Spacing Grid (4dp Multiple)
- `2.dp` (hairline gap)
- `4.dp` (icon spacing, sub-item margin)
- `8.dp` (horizontal badge padding, item spacing)
- `12.dp` (vertical row padding, pill vertical padding)
- `16.dp` (screen margin standar)
- `24.dp` (section spacing)
- `32.dp` (empty state vertical offset)

## 4. Typography Scale
- `headlineLarge`: 32sp / SemiBold / tracking -0.5sp
- `headlineMedium`: 24sp / SemiBold / tracking -0.3sp
- `titleLarge`: 20sp / SemiBold / tracking -0.2sp
- `titleMedium`: 16sp / SemiBold / tracking 0sp
- `bodyLarge`: 15sp / Regular / tracking 0sp
- `bodyMedium`: 13sp / Regular / tracking 0sp
- `labelSmall`: 11sp / SemiBold / tracking +0.2sp

## 5. Accessibility & Touch Targets
- Seluruh elemen sentuh (tab bar, tombol scan, switch, menu tiga titik) memiliki target klik minimal **48dp x 48dp** (`Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)`).

## 6. Layout & Pill Tokens (FIX 5 — Dimens.kt)

| Token | Nilai | Pemakaian |
|---|---|---|
| `HeaderTopPadding` | `12.dp` | Jarak atas dari status bar ke header ketiga layar utama |
| `HeaderRowHeight` | `44.dp` | Tinggi baris judul (Large Title) ketiga layar utama |
| `HeaderToSubheaderGap` | `6.dp` | Jarak antara baris judul dengan baris filter/pills di bawahnya |
| `HeaderTotalHeight` | `62.dp` | Total tinggi reserved baris header (12 + 44 + 6) |
| `HeaderPillHeight` | `40.dp` | Tinggi seragam tombol pil: Scan, Date, Done, Not done, BackToTop |
| `HeaderPillWidth` | `108.dp` | Lebar standar tombol pil header (Scan, Date) agar teks Scanning… muat |
| `ActionPillWidth` | `108.dp` | Lebar tombol aksi baris (Done, Not done di QueueTrackRow) |
| `ActionPillGap` | `8.dp` | Jarak horizontal antar pil aksi Done dan Not done |
| `MiniPlayerHeight` | `48.dp` | Tinggi kapsul Mini Player |
| `MiniPlayerGap` | `6.dp` | Jarak melayang kapsul Mini Player di atas tab bar |
| `TabBarFadeHeight` | `30.dp` | Tinggi gradien fade di atas tab bar |
| `TabBarRowHeight` | `56.dp` | Tinggi baris solid ikon tab bar |

## 7. FIX-6 Design Tokens (Tahap A & B — Dimens.kt & Type.kt)

| Token | Nilai | Pemakaian |
|---|---|---|
| `NavBarHeight` | `44.dp` | Bar atas standar top-level |
| `LargeTitleRowHeight` | `52.dp` | Baris judul besar (LargeTitle) |
| `RowArtworkSize` | `48.dp` | Artwork thumbnail baris lagu |
| `RowArtworkRadius` | `6.dp` | Radius sudut artwork baris lagu |
| `RowVerticalPadding` | `7.dp` | Padding vertikal baris lagu (tinggi 48 + 14 = 62dp) |
| `RowHorizontalPadding` | `16.dp` | Padding horizontal baris lagu |
| `RowArtworkGap` | `12.dp` | Jarak horizontal artwork ke kolom teks (divider offset = 76dp) |
| `HairlineThickness` | `0.5.dp` | Ketebalan garis pemisah hairline |
| `SegmentedHeight` | `32.dp` | Tinggi kontrol segmented Apple Music |
| `SegmentedRadius` | `9.dp` | Radius track segmented Apple Music |
| `TextButtonMinHeight` | `44.dp` | Tinggi area sentuh minimum tombol teks / AppTextButton |
| `MiniArtworkSize` | `36.dp` | Ukuran slot artwork kapsul mini & artwork terbang |
| `MiniArtworkRadius` | `7.dp` | Radius artwork kapsul mini player |
| `PlayerSpringStiffness` | `438.65f` | Konstanta spring (2π / 0.3)² untuk transisi pemutar |
| `PlayerSpringDampingRatio` | `1f` | Damping ratio bounce 0 untuk transisi pemutar |
| `PlayerDragCornerDp` | `24.dp` | Radius sudut kartu saat ditarik ke bawah |

### Tipografi FIX-6
- `LargeTitle`: 34sp / Bold / tracking -0.4sp / lineHeight 41sp
- `NavTitle`: 17sp / SemiBold / tracking -0.2sp
- `SectionTitle`: 20sp / Bold / tracking -0.2sp
- `RowTitle`: 16sp / Normal
- `RowSubtitle`: 14sp / Normal
- `NavButton`: 17sp / Normal / MusicRed


