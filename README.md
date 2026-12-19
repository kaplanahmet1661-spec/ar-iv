# Kurumsal Arşiv (Android, çevrimdışı)

Kotlin + Jetpack Compose + Room. Sunucu yok, internet yok, root yok.

## APK üretme (Android Studio)
1. Android Studio'da **File > Open** ile bu klasörü açın, Gradle sync bitsin.
2. **Build > Build Bundle(s) / APK(s) > Build APK(s)**
3. Çıktı: `app/build/outputs/apk/debug/app-debug.apk` -> telefona atıp kurun
   (telefonda "bilinmeyen kaynaklardan yükleme" iznini açın).

## Android Studio olmadan
Klasörü GitHub'a yükleyin; Actions > "Build APK" çalışınca APK'yı artifact olarak indirirsiniz.
