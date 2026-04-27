# FocusFly

FocusFly is a native Android app that uses Google Maps to animate a focus timer flight.

## Windows Setup

1. Install Android Studio and the Android SDK.
2. Open PowerShell and go to the project directory:

```powershell
cd C:\Users\bilal\OneDrive\Desktop\FocusFly-main
```

3. Open `local.properties`:

```powershell
notepad .\local.properties
```

4. Make sure it contains your Android SDK path and Google Maps API key:

```properties
sdk.dir=C\:\\Users\\bilal\\AppData\\Local\\Android\\Sdk
MAPS_API_KEY=your_google_maps_api_key_here
```

Do not commit `local.properties`. It is machine-local and already ignored by Git.

## Build

Build a debug APK:

```powershell
.\gradlew.bat assembleDebug
```

Install on a connected emulator or Android device:

```powershell
.\gradlew.bat installDebug
```

## Google Maps Key

The app injects the Maps key into `AndroidManifest.xml` at build time through the `MAPS_API_KEY` Gradle manifest placeholder. Keep the key in `local.properties`, then restrict it in Google Cloud Console to this Android package:

```text
com.bilal.focusfly
```
