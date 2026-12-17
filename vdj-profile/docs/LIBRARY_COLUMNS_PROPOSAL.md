# Usulan Daftar Kolom Library ala Rekordbox 7 (Belum Diterapkan)

Sesuai Keputusan **6e**, daftar kolom ini **belum diterapkan** ke `<browserColumns>` pada `settings.xml` dan disajikan sebagai referensi usulan.

---

## Kondisi `<browserColumns>` Saat Ini di `settings.xml`

Urutan aktif sekarang:
- `Title` (`titl`, 21.87%)
- `Artist` (`arti`, 21.87%)
- `Remix / Mix` (`mix`, 17.5%)
- `Length` (`leng`, 8.75%)
- `BPM` (`bpm`, 8.75%)
- `Key` (`key`, 8.75%)
- `Wave / Preview` (`wave`, 12.5%)

---

## Usulan Kolom ala Rekordbox 7 Performance Mode

Di Rekordbox 7, tabel track umumnya menonjolkan **Artwork / Preview** di paling kiri, diikuti **Track Title**, **Artist**, **BPM**, **Key**, **Time / Length**, **Rating / Color**, **Genre**, dan **Comments**.

| Urutan | Kolom Rekordbox 7 | Kode Kolom VirtualDJ (Usulan) | Lebar Usulan | Keterangan |
|---|---|---|---|---|
| 1 | **Artwork / Preview** | `wave` / cover *(klik kanan header)* | 10% | Preview waveform / play cepat di browser |
| 2 | **Track Title** | `titl` | 22% | Judul lagu |
| 3 | **Artist** | `arti` | 18% | Nama artis |
| 4 | **BPM** | `bpm` | 7% | Tempo lagu |
| 5 | **Key** | `key` | 7% | Mengikuti `keyDisplay` (`Harmonic` / `Musical`) |
| 6 | **Time** | `leng` | 7% | Durasi lagu |
| 7 | **Genre** | `genr` | 10% | Genre musik |
| 8 | **Rating** | `rate` *(cek di menu klik kanan kolom VDJ)* | 7% | Bintang 1–5 ala Rekordbox |
| 9 | **Comments** | `comm` | 12% | Catatan cue/energi/transisi |

### Cara Menerapkan Nanti (Jika Disetujui)
Klik kanan pada **header kolom daftar lagu** di browser VirtualDJ → centang/tarik urutan kolom sesuai tabel di atas, lalu jalankan `scripts\Export-VDJProfile.ps1` jika ingin memasukkannya ke profil.
