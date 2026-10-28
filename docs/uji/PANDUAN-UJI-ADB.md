# Panduan Pengujian Otomatis ADB (PANDUAN-UJI-ADB.md)

Panduan langkah-demi-langkah bagi pengembang dan QA untuk menjalankan rangkaian pengujian otomatis pada perangkat fisik Samsung Galaxy J7 Prime via PowerShell dan Android Debug Bridge (ADB).

---

## 1. Prasyarat Lingkungan

1. **Perangkat Fisik:** Samsung Galaxy J7 Prime (`SM-G610F`), kabel data micro-USB terhubung langsung ke PC.
2. **Konektivitas ADB:** Opsi pengembang (*Developer Options*) dan USB Debugging aktif serta terotorisasi.
3. **Lokasi Eksekutabel ADB:** Terletak di `$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe`.

---

## 2. Pengecekan Awal Konektivitas

Jalankan perintah berikut di PowerShell untuk memverifikasi kesiapan perangkat:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l
# Verifikasi muncul perangkat serial 3300dae0968f937b dengan status 'device'
```

---

## 3. Pemasangan Build Terkini

Pastikan APK release atau debug terbaru dipasang ke perangkat:

```powershell
# Pemasangan APK release
& $adb -s 3300dae0968f937b install -r app\build\outputs\apk\release\app-release.apk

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

### 4.3 Uji Ketahanan Interupsi Fokus Audio
```powershell
# Simulasikan panggilan telepon masuk saat lagu sedang berputar
& $adb -s $device shell "am start -a android.intent.action.CALL -d tel:112"
Start-Sleep -Seconds 2
# Putuskan panggilan
& $adb -s $device shell "input keyevent 6"
```
*Kriteria Lulus:* Audio berhenti sementara saat panggilan aktif, dan kembali berputar saat panggilan berakhir.
