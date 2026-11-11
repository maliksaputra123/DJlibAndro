# Panduan Pengujian Otomatis ADB (PANDUAN-UJI-ADB.md)

Panduan langkah-demi-langkah bagi pengembang dan QA untuk menjalankan rangkaian pengujian otomatis pada perangkat fisik Samsung Galaxy J7 Prime via PowerShell dan Android Debug Bridge (ADB).

---

## 1. Prasyarat Lingkungan & Matriks Perangkat (§0.2 & §0.3)

1. **Perangkat Fisik (PHY-J7):** Samsung Galaxy J7 Prime (`SM-G610F`, Serial `3300dae0968f937b`), Android 8.1.0 (API 27), kabel data micro-USB terhubung langsung ke PC.
2. **AVD J7 Profile (AVD-J7):** AVD `J7Prime_API27` (`emulator-5554`), Android 8.1.0 (API 27), resolusi 1080x1920, kepadatan 480 dpi, RAM 3 GB.
3. **AVD Target SDK 36 (AVD-36):** AVD `medium_phone` (`emulator-5556`), Android 16 (API 36).
4. **Aturan Mutlak ADB:** Setiap perintah ADB/skrip WAJIB menggunakan argumen `-s <serial>` atau parameter `-Serial <serial>`.
5. **Lokasi Eksekutabel ADB:** Terletak di `$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe`.

### Batasan Pengujian Emulator vs Perangkat Fisik

| Dapat Dibuktikan di Emulator | Tidak Dapat Dibuktikan di Emulator (Wajib `PHY-J7 ONLY`) |
|---|---|
| Logika aplikasi, state snapshot, penanganan gesture, pergeseran layout/flicker akibat rekomposisi atau padding, perilaku API Android 8.1 & API 36, uji destruktif (`uninstall`, `pm clear`, kill process, low-memory), data seeded (200 / 2.000 / 10.000 trek), uji instrumentasi Compose. | Angka kecepatan/jank absolut (CPU/GPU emulator diakselerasi host), konsumsi baterai, termal, pembunuh proses agresif Samsung OEM / Smart Manager, audio Bluetooth fisik, sensasi rabaan sentuh (*feel*). **Target jank dinilai pada PHY-J7 saja.** Gfxinfo emulator dicatat namun berlabel `EMULATOR-NOT-VALID-FOR-TARGET`. |

---

## 3. Pemasangan Build Terkini

Pastikan APK release atau debug terbaru dipasang ke perangkat:

```powershell
# Pemasangan APK release
& $adb -s 3300dae0968f937b install -r app\build\outputs\apk\release\djlibandro-v1.6.0-build24-release.apk

# Menjalankan aplikasi
& $adb -s 3300dae0968f937b shell "am start -n com.djlibandro/.MainActivity"
```

---

## 4. Rangkaian Pengujian Otomatis

### 4.1 Uji Regresi Bug B1 (20x Swipe Seleksi Inbox)
Menguji kestabilan layout list, tidak adanya lompatan viewport, dan animasi pegas kembali ke 0f:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$device = "3300dae0968f937b"

# Reset profil grafis
& $adb -s $device shell "dumpsys gfxinfo com.djlibandro reset"

# Jalankan 20 siklus gestur geser kiri
for ($i=1; $i -le 20; $i++) {
    Write-Host "Menjalankan Swipe Seleksi Siklus ke-$i..." -ForegroundColor Cyan
    # Geser dari koordinat X:900 ke X:300 pada baris lagu (Y:650)
    & $adb -s $device shell "input swipe 900 650 300 650 150"
    Start-Sleep -Milliseconds 350
}

# Periksa metrik frame jank
& $adb -s $device shell "dumpsys gfxinfo com.djlibandro"
```
*Kriteria Lulus:* 0 layout jump, janky frames <= 5,0%, counter seleksi bertambah akurat.

---

### 4.2 Uji Regresi Bug B2 (Siklus Wizard Penandaan My Tag)
Menguji responsivitas ketukan pertama (<50ms) dan determinisme transisi pertanyaan:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$device = "3300dae0968f937b"

# Buka lembar penandaan pada baris lagu pertama di antrean
& $adb -s $device shell "input tap 950 480"
Start-Sleep -Milliseconds 600

# Ketuk 'Ya' pada pertanyaan 1 (Genre)
Write-Host "Ketukan 1: Menjawab Ya pada Pertanyaan 1..."
& $adb -s $device shell "input tap 780 1450"
Start-Sleep -Milliseconds 300

# Ketuk 'Tidak' pada pertanyaan 2
Write-Host "Ketukan 2: Menjawab Tidak pada Pertanyaan 2..."
& $adb -s $device shell "input tap 280 1450"
Start-Sleep -Milliseconds 300

# Verifikasi transisi ke pertanyaan 3
Write-Host "Siklus pengujian selesai."
```
*Kriteria Lulus:* Teks pertanyaan 1 berganti langsung ke pertanyaan 2 pada sentuhan pertama tanpa jeda beku.

---

### 4.3 Uji Ketahanan Interupsi Fokus Audio (Sesuai Charter C29)
Dilarang keras memakai `android.intent.action.CALL` atau mendial nomor darurat (`tel:112` / `911`). Gunakan simulasi emulator `emu gsm call` dengan nomor uji non-darurat, atau panggilan manual dari ponsel kedua pada perangkat fisik `PHY-J7`:

```powershell
# Simulasi panggilan masuk di emulator (AVD-J7 / AVD-36) dengan nomor uji non-darurat
& $adb -s emulator-5554 emu gsm call 5551234
Start-Sleep -Seconds 2
# Tolak / putuskan simulasi panggilan
& $adb -s emulator-5554 emu gsm cancel 5551234
```
*Kriteria Lulus:* Audio berhenti sementara saat panggilan aktif, dan kembali pulih dengan bersih tanpa crash saat panggilan berakhir.

---

## 5. Pengujian Ulang Kalibrasi Skill (W9 K4)

Master skill global `semua` berada di `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\` (lihat `docs/koordinasi/SKILLS.md`). Untuk mengulang kalibrasi secara deterministik tanpa mengubah kode proyek:

1. **Integritas 11 Modul Skill:**
   ```powershell
   # Wajib sertakan <MASTER_DIR> dan path manifest sumber <SOURCES_JSON>
   py -3 "C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\tools\verify_master.py" "_uji_adb\total_audit\2026-11-10\skills\semua" "<SOURCES_JSON>"
   py -3 "C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\tools\verify_smoke.py" "_uji_adb\total_audit\2026-11-10\skills\semua"
   ```
2. **Audit Copywriting UI (`avoid-ai-writing` engine pada `strings.xml`):**
   Jalankan detector lokal Node (`modules/avoid-ai-writing/detector/patterns.js`) pada string `app/src/main/res/values/strings.xml`, gabungkan dengan audit tag string:
   ```powershell
   python scripts/audit_f7_strings.py
   ```
3. **Verifikasi Diff Khusus Komentar (`antislop-code`):**
   ```powershell
   python scripts/verify_comment_only_diff.py --staged --require-changes
   ```
4. **Tangkapan Layar Compose & Uji Skala Font `1.5f` (`AVD-J7`):**
   Pastikan seluruh suite `:app:connectedDebugAndroidTest` (termasuk `VerticalSeamInstrumentedTest`, `MyTagWizardRapidTapTest`, dan `MyTagSheetRestorationTest`) lulus pada `AVD-J7` & `AVD-36`, dan ambil `screencap -p` biner untuk layar Inbox, Queue, dan Library guna memeriksa kepatuhan `DESIGN.md`.

