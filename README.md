# Nova Launcher

Nova is a native Android home-screen launcher built with Kotlin, Jetpack Compose and AndroidX Media3.

## Included in this repository

- Android HOME / DEFAULT launcher entry point
- Minimalist Nothing-inspired home screen
- Persistent light/dark theme switch
- Nova Music local audio library using Android MediaStore
- Background audio playback through a Media3 media-session service
- GitHub Actions workflow to build a debug APK

## Build locally

Requirements: JDK 17, Android SDK Platform 35 and Gradle 8.9+.

From the repository root:

```bash
gradle assembleDebug
```

APK output:

`app/build/outputs/apk/debug/app-debug.apk`

Install on a connected Android device:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Build with GitHub Actions

Open the **Actions** tab and run **Build Nova APK**, or push a commit to `main`. When the workflow completes, download the `nova-debug-apk` artifact from that workflow run.

## Nova Music

Nova Music is offline-first. It reads audio files stored on the device after the user grants Android audio permission. Playback uses AndroidX Media3 and can continue outside the activity. It does not stream or upload music.

## Current development status

This is an early implementation, not a feature-complete launcher. The home screen and music playback foundation are present. App drawer management, widget hosting, icon packs, folders, playlists, album art, queue editing, equalizer controls, backup/restore, accessibility checks, device testing and release signing remain to be implemented and tested.

The APK workflow is provided, but a successful build has not yet been confirmed.