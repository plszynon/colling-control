# Colling Control — by Colling Studio
CONTROL YOUR DEVICE. Kotlin · Jetpack Compose · MVVM · min API 29.

## Build
- Android Studio: open this folder, let it sync, press Run.
- GitHub: push; the "Build APK" workflow uploads `colling-control-debug` (app-debug.apk) as an artifact.
- Command line (Gradle 8.10+, JDK 17): `gradle assembleDebug`

## Honesty notes
Device-wide CPU usage, battery capacity and cycle count are NOT readable by normal apps on modern Android, so they are shown as unavailable instead of being faked.
