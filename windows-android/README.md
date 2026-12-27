# Should I open the windows? — native Android widget

Source project for a genuine Android home-screen widget. Default Toronto, ON and indoor temperature 22°C; tap to edit settings or tap the refresh symbol. Supports Android 6.0 and later (API 23+). No location permissions, accounts, ads or cookies. City, temperature and most recent weather are stored locally; all widgets share the same settings. City search and current weather use Open-Meteo. The settings app opens the existing website for the forecast; its location and temperature are separate from widget settings. Periodic updates are scheduled every 30 minutes, subject to Android's battery and background scheduling.

## Build with Android Studio (recommended)
1. Install free Android Studio from https://developer.android.com/studio.
2. Unzip the project and open the `windows-android` folder in Android Studio. Allow Gradle sync and accept prompts to install Android SDK 35. Use JDK 17 or compatible embedded JDK.
3. Select Build > Generate App Bundles or APKs > Generate APKs (or Build APK(s), depending on version). The debug APK is under `app/build/outputs/apk/debug/app-debug.apk`. This project does not include a Gradle wrapper; if Studio requests Gradle, select Gradle 8.9 or create a wrapper using `gradle wrapper --gradle-version 8.9` from a local Gradle installation.
4. Send the APK to your Android phone and open it. Android may prompt to allow installation from that source; only install APKs you trust. Once installed, open the app, or long-press an empty area of the home screen > Widgets > Should I open the windows? and place it.

## Alternative: build with GitHub Actions
Upload this project's contents into a **new** public repository, including `.github/workflows/build.yml`. If the browser does not upload hidden folders, use Add file > Create new file and enter `.github/workflows/build.yml`, then paste its contents. Go to Actions > Build Android APK > Run workflow, or let the push trigger run. Download the `windows-widget-apk` artifact from the completed run and unzip it. Standard runners are free for public repositories; the download may require a GitHub account. This builds a debug APK, not a Play Store release.

For future updates, sign successive APKs with the same key. Android Studio's local debug key remains stable on the same machine, but GitHub-hosted runners generate a new debug key per clean run; uninstall the old version before installing a new differently signed APK (settings will be lost), or set up a stable private signing key. Do not commit private signing keys to a public repo.

## Status
The source and humidity rules were prepared and statically checked; this environment has no Android SDK or emulator, so the APK build and device behavior are not yet verified. No Play Store publishing is required for personal sideloading.
