# Tenge Converter (Android App)

Native Android currency converter built with **Kotlin** and **Jetpack Compose** (`android/`) for converting Kazakhstani Tenge (`KZT`, `₸`) simultaneously into US Dollars (`USD`, `$`) and Russian Rubles (`RUB`, `₽`).

## Features

- **Simultaneous bidirectional conversion**: Edit any of `KZT`, `USD`, or `RUB` to recalculate the other two in real time. All inputs start empty on launch.
- **3-source combined market rate**: Fetches live rates from Global Mid-Market (`ExchangeRate-API`), the National Bank of Kazakhstan (`NBK`), and the Central Bank of Russia (`CBR`), and calculates the combined average.
- **Offline fallback (no internet required)**: Caches the latest fetched bank rates locally in `SharedPreferences` and falls back to cached rates—or built-in reference rates on first launch—when offline.
- **Custom rates & presets**: Quick amount chips, common conversion table, tap-to-copy amounts, and manual rate overrides.
- **Themes & languages**: Light mode and pure black (`#000000`) Dark OLED mode, plus English (`EN`) and Russian (`RU`).

## Building the Android APK

### Option 1: GitHub Actions (Automated & Manual Trigger)

The repository includes `.github/workflows/android-apk.yml` configured to run on push/PR to `main`/`master` and manually via **workflow_dispatch**:

1. Push this repository to GitHub.
2. Open the **Actions** tab, select **Build Android APK**, and click **Run workflow** (or push a commit).
3. Download the compiled `tenge-converter-debug-apk` artifact containing `app-debug.apk` and install it on your Android device.

### Option 2: Android Studio / Gradle Locally

1. Open the `android` directory in **Android Studio** (or run from a terminal inside `android/`).
2. Let Gradle sync (JDK 17, Android SDK 35, Gradle 9.9.4).
3. Run **Build → Build Bundle(s) / APK(s) → Build APK(s)** or execute:

```bash
cd android
gradle testDebugUnitTest assembleDebug
```

The generated APK will be at `android/app/build/outputs/apk/debug/app-debug.apk`.
