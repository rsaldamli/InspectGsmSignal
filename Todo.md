# TODO --- GSM Signal Analyzer App (Android / Kotlin)

## 1. Project Overview

-   Android cihazın GSM sinyal seviyesini gerçek zamanlı izleyen
    uygulama.
-   LTE/3G/2G (veya cihaz destekliyorsa NR/5G) teknolojisini tespit
    eder.
-   Sinyal gücünü 10 seviyeli dinamik bir göstergede sunar.
-   Sinyal gücüne göre değişen "bip" sesi üretir (yüksek sinyal = hızlı
    tekrar, düşük sinyal = yavaş tekrar).
-   Sürekli dinleme, modern API'lerle uyumlu olmalı.

------------------------------------------------------------------------

## 2. Core Requirements

-   **TelephonyManager** ve **PhoneStateListener** ile sinyal seviyesini
    dinleme.
-   LTE/NR için **SignalStrength** API'lerini (R16+ uyumlu) kullanma.
-   Arka planda çalışabilecek bir sinyal dinleme servisi.
-   Bip sesi için düşük latency'li ses API'si (SoundPool).
-   Compose tabanlı modern UI.

------------------------------------------------------------------------

## 3. Features Breakdown (To-Do Tasks)

### 3.1. Telephony Monitoring Module

-   [ ] TelephonyManager instance oluştur.
-   [ ] PhoneStateListener ile aşağıdaki metrikleri al:
    -   GSM/UMTS RSSI
    -   LTE RSRP/RSRQ/SINR
    -   5G NR SSRSRP / SSRSRQ / SSSINR (cihaz uygunsa)
    -   NetworkType (2G/3G/4G/5G ayırma)
-   [ ] API Level kontrolü yap (Android 12+ için gelişmiş
    SignalStrength).
-   [ ] Sinyal değişimlerinde UI'ya gerçek zamanlı state akışı gönder.

------------------------------------------------------------------------

### 3.2. Signal Level Normalization

-   [ ] RSRP/RSSI değerlerini unified 0--10 scale'e dönüştür.
-   [ ] 2G/3G için farklı scale mapping tanımla.
-   [ ] "0 çubuk = çok zayıf" → "10 çubuk = çok güçlü".
-   [ ] Hatalı/Unknown değerlerde fallback mantığı.

------------------------------------------------------------------------

### 3.3. UI Layer (Jetpack Compose)

-   [ ] 10 bar'lı dikey/horizontal signal indicator.
-   [ ] Network tipi (2G / 3G / 4G / 5G) gösterimi.
-   [ ] Anlık RSRP / RSSI değerini sayısal olarak göster.
-   [ ] UI state management için ViewModel + StateFlow.
-   [ ] Dark/Light Mode desteği.

------------------------------------------------------------------------

### 3.4. Audio Feedback System

-   [ ] SoundPool yapılandır.
-   [ ] "bip.mp3" veya benzeri düşük gecikmeli ses ekle.
-   [ ] Sinyal gücüne göre tekrar süresi hesapla:
    -   Güçlü sinyal → 100--150 ms arası interval
    -   Orta sinyal → 300--500 ms
    -   Zayıf sinyal → 700--1200 ms
-   [ ] ViewModel üzerinden interval dinamik kontrol.
-   [ ] Battery optimization için ses modülü throttling.

------------------------------------------------------------------------

### 3.5. Permissions & System Requirements

-   [ ] **READ_PHONE_STATE** izni.
-   [ ] Android 12+ için ek izin kontrolleri (READ_PRECISE_PHONE_STATE
    gerekiyorsa).
-   [ ] Background service için foreground service bildirimi.

------------------------------------------------------------------------

### 3.6. Optional Advanced Features

-   [ ] Sinyal geçmişini grafik olarak kaydetme (MPAndroidChart /
    Compose Charts).
-   [ ] RSRP histogramı.
-   [ ] Lokasyona göre sinyal haritası (Google Maps SDK).
-   [ ] 5G Non-Standalone / Standalone ayrımı.

------------------------------------------------------------------------

## 4. Technologies & Libraries

-   **Kotlin** --- Core language
-   **Jetpack Compose** --- UI
-   **Android Telephony API** --- Sinyal verileri
-   **Coroutines + StateFlow** --- Asenkron veri akışı
-   **SoundPool** --- Düşük gecikmeli ses kontrolü
-   **ViewModel** --- Uygulama durumu yönetimi
-   **Foreground Service** (opsiyonel) --- Sürekli sinyal izleme

------------------------------------------------------------------------

## 5. Build & Integration Steps

-   [ ] Gradle: minimum SDK 26, target SDK güncel
-   [ ] Manifest izinlerini ekle
-   [ ] Telephony listener yaz ve test et
-   [ ] ViewModel + StateFlow bağla
-   [ ] UI Compose ile sinyal bar'larını çiz
-   [ ] Ses motorunu bağla
-   [ ] Debug: değerlerin doğru normalize edildiğini doğrula
-   [ ] Release build

------------------------------------------------------------------------

## 6. Summary

-   Modern Android API'leriyle GSM/LTE/NR sinyalini dinle.
-   10 seviyeli göstergede kullanıcıya sun.
-   Sinyal gücüne paralel bip frekansı üret.
-   Telephony + Compose + SoundPool üçlüsü ile yüksek performanslı
    uygulama.

------------------------------------------------------------------------

## 7. How It Works - Technical Details

### 7.1. Signal Strength Handling

-   **`MainActivity.kt`**: This is the core of the application. It requests the necessary permissions (`ACCESS_FINE_LOCATION` and `READ_PHONE_STATE`) and then starts the signal listener.
-   **`startSignalListener()`**: This method checks the Android version. 
    -   For Android 12 (API 31) and above, it uses the modern **`TelephonyCallback`**.
    -   For older versions, it falls back to the deprecated **`PhoneStateListener`**.
-   **`handleSignalStrengthChange(signalStrength: SignalStrength)`**: This is the central method for processing signal data. It extracts the raw signal strength in **dBm** (decibel-milliwatts).
    -   For modern devices, it uses `signalStrength.cellSignalStrengths.firstOrNull()?.dbm`.
    -   For older devices, it uses the deprecated `signalStrength.gsmSignalStrength`.
-   **`SignalViewModel.kt`**: The raw dBm value is passed to the ViewModel, which then calculates a normalized **signal level** on a scale of 0 to 10. This level is used to drive the UI (the signal bars) and the audio feedback.

### 7.2. Understanding Signal Strength (dBm)

Signal strength is measured in **dBm**, which is a logarithmic scale. The values are always negative, and a value closer to 0 indicates a stronger signal.

-   **-70 dBm or higher (e.g., -65 dBm)**: **Excellent signal**. This is a very strong and reliable connection, equivalent to full bars.
-   **-71 dBm to -85 dBm**: **Good signal**. You can expect reliable data speeds and clear calls.
-   **-86 dBm to -100 dBm**: **Fair signal**. The connection is usable, but you might experience slower data or occasional call drops.
-   **-101 dBm to -110 dBm**: **Poor signal**. The connection is weak and likely to be unreliable.
-   **-111 dBm or lower (e.g., -120 dBm)**: **Very poor or no signal**. It is highly unlikely you will be able to make calls or use data.

This guide helps in understanding what the raw dBm values displayed in the app mean in practical terms.