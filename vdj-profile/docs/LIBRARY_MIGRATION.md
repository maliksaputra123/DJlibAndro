# Riset Migrasi Library Rekordbox 7 ke VirtualDJ 2026 (`LIBRARY_MIGRATION.md`)

Dokumen ini adalah hasil **riset baca-saja (Fase P7)** tentang cara **VirtualDJ 2026 (b9644)** membaca library **Rekordbox 7**. **Tidak ada eksekusi migrasi atau penulisan apa pun ke database Rekordbox** selama riset ini.

> **PERINGATAN WAJIB SEBELUM MENCOBA:**
> Sebelum membuka atau mengimpor library Rekordbox di VirtualDJ (atau alat konversi pihak ketiga), **wajib buat backup library Rekordbox terlebih dahulu** lewat menu Rekordbox:
> `File > Library > Backup Library` (dan simpan salinan folder `%APPDATA%\Pioneer\rekordbox\` ke lokasi aman).

---

## 1. Sumber Resmi & Status Lokal

| Sumber | Keterangan | URL / Lokasi |
|---|---|---|
| **VDJOPT** (`Browser` & `Options`) | Opsi `rekordboxFolder` dan kelompok `cdjExport*` (`cdjExportCuesAsMemoryPoints`, `cdjExportAutoSyncCues`, `cdjExportCompatibility`) | `https://www.virtualdj.com/manuals/virtualdj/appendix/optionslist.html` |
| **RB730** | `Preferences > Advanced > Database > rekordbox xml` (`Export BeatGrid information`, `Imported Library`, `Database management`) | `https://cdn.rekordbox.com/files/20261125175011/rekordbox7.3.0_manual_EN.pdf` (hlm. 247) |
| **VirtualDJ Docs / Support** | Integrasi baca langsung node `RekordBox` di bawah `Local Music` | `https://www.virtualdj.com/` (ringkasan terverifikasi di Bagian 2) |
| **Inspeksi read-only lokal** | Terdeteksi folder database Rekordbox aktif di `%APPDATA%\Pioneer\rekordbox` (`master.db` ~17.8 MB, `datafile.edb`) dan `%APPDATA%\Pioneer\rekordbox6` | Read-only, tidak dibuka/diubah sama sekali |

---

## 2. Bagaimana VirtualDJ Membaca Library Rekordbox

Di `settings.xml`, VirtualDJ menyediakan dua mekanisme:
1. **Folder Virtual `RekordBox` di Browser (`Local Music > RekordBox`):** Diatur melalui opsi `rekordboxFolder` (`Browser`, bersifat lokal per laptop, **dikecualikan dari profil portabel** sesuai Aturan 4). Secara bawaan `rootFoldersLocation` sudah menempatkan `RekordBox=LocalMusic`.
2. **Ekspor `rekordbox.xml` dari Rekordbox 7:** Rekordbox dapat mengekspor koleksi ke file XML (`File > Export Collection in xml format`, dengan opsi `Export BeatGrid information` di `Preferences > Advanced > Database > rekordbox xml`, RB730 hlm. 247).

### Apa yang Terbaca vs Tidak Terbaca Secara Bawaan (Native)

| Elemen Library Rekordbox | Terbaca Native di VirtualDJ? | Catatan & Risiko |
|---|---|---|
| **Daftar Track & Struktur Playlist** | **Ya** (lewat `Local Music > RekordBox` atau `rekordbox.xml`) | VirtualDJ membaca daftar playlist secara *read-only* dan memutar file audio asli dari lokasinya di disk. |
| **Metadata Tag Standar** (Judul, Artis, Album, Genre, Rating, Komentar/My Tag) | **Ya** (jika sudah ditulis ke tag file; `getRatingFromTags=yes`, `getCommentFromTags=yes` sudah aktif) | `setTagsAuto` **wajib tetap `no`** (`modified="yes"`) agar VirtualDJ tidak pernah menimpa tag file musik yang juga dipakai Rekordbox. |
| **Key (Tangga Nada)** | **Sebagian** | VirtualDJ menghitung key sendiri secara bawaan (`useKeyFromTag=no`). Jika ingin persis sama dengan key RB7 di tag ID3, perlu `useKeyFromTag=yes` (Malik memilih tetap `no`). |
| **Hot Cue & Memory Cue** | **Terbatas / tidak selalu penuh secara native dari `master.db` terenkripsi RB6/RB7** | Database `master.db` Rekordbox 6/7 terenkripsi; membaca Hot Cue/Memory Cue secara utuh biasanya lebih konsisten lewat ekspor `rekordbox.xml` atau alat konversi khusus (Lexicon, MIXO, CrateBridge). Selain itu, VirtualDJ tidak membedakan pool Memory Cue dan Hot Cue (keduanya masuk POI/Cue terpadu). |
| **Beatgrid** | **Tidak identik penuh** | VirtualDJ dan Rekordbox menyimpan analisis beatgrid pada database masing-masing (`database.xml` vs `master.db`). Setelah impor, grid track dengan tempo dinamis mungkin perlu dicek ulang (`fluidAnalysis=auto`). |
| **Track Color (8 warna RB7)** | **Terbatas** | Skema warna track internal RB7 tidak otomatis memetakan 1-ke-1 ke aturan warna VirtualDJ tanpa penyesuaian atau konverter. |
| **Ekspor Balik ke USB CDJ (`cdjExport*`)** | **Ada di VirtualDJ** | Opsi `cdjExportCuesAsMemoryPoints` (default `no`), `cdjExportAutoSyncCues` (`Full`), dan `cdjExportCompatibility` (`CDJ2000nexus`) hanya berlaku saat mengekspor flashdisk CDJ dari VirtualDJ, **tidak** menyentuh `master.db` Rekordbox lokal. |

---

## 3. Risiko & Peringatan Keamanan

1. **Risiko menulis ke file musik:** Dapat terjadi jika `tags/setTagsAuto` bernilai `yes`. Pada profil ini, `setTagsAuto=no` (`modified="yes"`) sudah dikunci dan diuji oleh kasus keamanan `L0-06`.
2. **Risiko konflik kunci database:** Jangan membuka VirtualDJ mengakses folder database Rekordbox sementara aplikasi Rekordbox sedang menulis ke `master.db`.
3. **Portabilitas:** Opsi `rekordboxFolder` berisi path lokal mesin, sehingga **dilarang** masuk `settings/settings.keep.json`.

---

## 4. Rencana Langkah Aman (Menunggu Persetujuan Malik)

1. Tutup VirtualDJ. Buka Rekordbox 7 -> jalankan **`File > Library > Backup Library`** dan simpan salinannya.
2. *(Opsional untuk cue/playlist paling bersih)* Di Rekordbox 7, jalankan **`File > Export Collection in xml format`** ke folder terpisah (bukan menimpa database).
3. Tutup Rekordbox 7.
4. Buka VirtualDJ -> buka `Local Music > RekordBox` di panel kiri browser untuk mengecek daftar playlist secara *read-only* tanpa mengubah database Rekordbox.
5. Jika butuh menyalin Hot Cue, Memory Cue, dan playlist secara penuh dari `master.db` RB7 ke `database.xml` VDJ, gunakan konverter khusus (mis. Lexicon / MIXO / CrateBridge) pada **salinan backup**, bukan pada database aktif.
