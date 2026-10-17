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
