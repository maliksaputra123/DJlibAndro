# Ringkasan Konsolidasi Sistem Desain (Sebelum vs Sesudah)

- **Baseline Audit:** HEAD `e8ea04b` (`v1.6.2` build 27)
- **Pasca Konsolidasi (Tahap 1–4):** `v1.6.3` build 28

## Metrik Kode Sebelum vs Sesudah

| Indikator Sistem Desain | Sebelum (`e8ea04b`) | Sesudah (Tahap 2–4) | Perubahan |
|---|---:|---:|---|
| Hardcode `Color.White` / `Color.Black` / hex di luar `Color.kt` | 29 | **0** | 100% beralih ke token (`PureWhite`, `PureBlack`, `OnAccent`, `ArtworkOverlay`, `ChevronMuted`, `SegmentedThumb`) |
| `RoundedCornerShape(N.dp)` statis di luar `Shape.kt` | 25 | **0** | 100% beralih ke token (`RadiusXs`, `RadiusItem`, `RadiusSm`, `RadiusCard`, `RadiusMd`, `RadiusLg`, `RadiusPill`) |
| Pola header lintas 8 layar | 4 pola berbeda | **2 pola terdefinisi** (`NavBar + LargeTitle` di 3 tab utama; `NavBar` standar di 5 layar sekunder) | `Sources`, `Settings`, `Diagnostics` disatukan ke `NavBar` |
| Kartu / box `SurfaceDark` bersudut tajam `0.dp` | 4 (`Settings` 3 grup + `Diagnostics` 1 kotak log) | **0** | Semua kartu memakai `RadiusCard` (`12.dp`) / `RadiusSm` (`10.dp`) |
| Implementasi duplikat artwork baris & dropdown link | 3 baris lagu + 2 dropdown link penuh | **1 komponen bersama** (`TrackRowShared.kt`: `TrackRowArtwork` + `ExpandableLinksCard`) | Menghapus ~220 baris UI duplikat (net -104 baris di commit Tahap 2) |
| Radius artwork baris daftar | 2 ukuran (`5.dp` di `CrateDetailScreen` vs `6.dp` di tab utama) | **1 ukuran seragam** (`RowArtworkRadius = 6.dp`) | Seragam di seluruh daftar lagu |
| Token thumb `SegmentedControl` | Menyalahgunakan `LinkDead` (`#636366`) | Token semantik `SegmentedThumb` (`#636366`) | Tidak lagi bercampur dengan status link |
| Kontras ikon chevron `InboxAccountsView` & `SettingsScreen` | `StrokeGray` `#464549` (~2.1:1 di atas `BgBlack`) | `ChevronMuted` `#6E6E73` (~4.1:1 di atas `BgBlack`) | Memenuhi kontras komponen UI >= 3:1 |
| Area sentuh `< 48dp` pada kontrol utama | `SegmentedControl` (32dp), `SelectionBar` (36dp), pil Queue (40dp), tombol header Library/Crates (44dp), Download Full Player (40dp) | **Semua >= 48dp** | Memenuhi standar target sentuh Material & Android |
| Dukungan "Remove animations" sistem | Tidak ada | `MotionPrefs.kt` (`LocalReducedMotion` membaca `ANIMATOR_DURATION_SCALE == 0f`) | Seluruh transisi tab, segmen, highlight, equalizer, dan player mematuhi aksesibilitas gerak |

## Catatan Keputusan Arsitektur
- **MiniPlayer di layar sekunder:** `ExpandablePlayer` tetap dipasang hanya di `HomeNavKey` (`Navigation.kt`). Memindahkannya keluar dari `NavDisplay` berisiko memunculkan regresi inset bawah dan prioritas `BackHandler` di `Sources`, `Settings`, `Diagnostics`, `Crates`, dan `CrateDetail`. Dicatat sesuai aturan agar tidak mengorbankan stabilitas navigasi.
