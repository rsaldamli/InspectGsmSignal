# GSM Signal Listener

This is an Android application that monitors real-time GSM/LTE/5G signal strength. It provides a visual representation of the signal level with 10 bars and dynamic audio feedback that corresponds to the signal quality.

## Features

-   **Real-time Signal Monitoring**: Displays the raw signal strength in dBm.
-   **Dynamic Signal Bars**: A 10-bar indicator visually represents the current signal level.
-   **Audio Feedback**: A "beep" sound plays at a rate corresponding to the signal strength—faster for strong signals and slower for weak ones.
-   **Detailed Network Info**: Shows comprehensive details about the connected network, including operator name, network type, MCC, MNC, Cell ID, and LAC/TAC.
-   **Event Log**: A scrollable log at the bottom of the screen records all network changes with timestamps.

## Technologies Used

-   **Kotlin**: The core programming language.
-   **Jetpack Compose**: Used for building the modern, declarative UI.
-   **Android Telephony API**: Provides access to real-time cellular network information.
-   **ViewModel & StateFlow**: For robust state management and handling the flow of data to the UI.
-   **SoundPool**: For low-latency audio playback.

## How to Use

1.  **Clone the Repository**: Get a local copy of the project.
2.  **Open in Android Studio**: Open the project in Android Studio.
3.  **Build & Run**: Build and run the application on an Android device or emulator.
4.  **Grant Permissions**: When prompted, grant the `ACCESS_FINE_LOCATION` and `READ_PHONE_STATE` permissions.
5.  The app will automatically start monitoring and displaying the signal information.

---

# GSM Sinyal Dinleyici

Bu, gerçek zamanlı GSM/LTE/5G sinyal gücünü izleyen bir Android uygulamasıdır. Sinyal seviyesini 10 çubuklu görsel bir gösterge ve sinyal kalitesine göre değişen dinamik sesli geri bildirim ile sunar.

## Özellikler

-   **Gerçek Zamanlı Sinyal İzleme**: Ham sinyal gücünü dBm cinsinden gösterir.
-   **Dinamik Sinyal Çubukları**: 10 çubuklu bir gösterge, mevcut sinyal seviyesini görsel olarak temsil eder.
-   **Sesli Geri Bildirim**: Sinyal gücüne karşılık gelen bir oranda "bip" sesi çalar—güçlü sinyaller için daha hızlı, zayıf sinyaller için daha yavaş.
-   **Detaylı Ağ Bilgisi**: Operatör adı, ağ türü, MCC, MNC, Hücre Kimliği ve LAC/TAC dahil olmak üzere bağlı ağ hakkında kapsamlı ayrıntılar gösterir.
-   **Olay Günlüğü**: Ekranın altındaki kaydırılabilir bir günlük, tüm ağ değişikliklerini zaman damgalarıyla kaydeder.

## Kullanılan Teknolojiler

-   **Kotlin**: Ana programlama dili.
-   **Jetpack Compose**: Modern, bildirimsel kullanıcı arayüzünü oluşturmak için kullanılır.
-   **Android Telephony API**: Gerçek zamanlı hücresel ağ bilgilerine erişim sağlar.
-   **ViewModel & StateFlow**: Sağlam durum yönetimi ve kullanıcı arayüzüne veri akışını yönetmek için.
-   **SoundPool**: Düşük gecikmeli ses çalma için.

## Nasıl Kullanılır

1.  **Depoyu Klonlayın**: Projenin yerel bir kopyasını alın.
2.  **Android Studio'da Açın**: Projeyi Android Studio'da açın.
3.  **Derleyin ve Çalıştırın**: Uygulamayı bir Android cihazda veya emülatörde derleyip çalıştırın.
4.  **İzinleri Verin**: İstendiğinde, `ACCESS_FINE_LOCATION` ve `READ_PHONE_STATE` izinlerini verin.
5.  Uygulama, sinyal bilgilerini otomatik olarak izlemeye ve görüntülemeye başlayacaktır.

## Screenshot


