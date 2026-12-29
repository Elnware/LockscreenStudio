# Lockscreen Studio — Realme 6 Pro

A small native Android wallpaper designer tailored to the Realme 6 Pro (RMX2061, 1080 × 2400, Android 11 / Realme UI 2.0).

## What it does

- Previews a lock-screen-style composition on a phone-shaped canvas.
- Offers five gradient palettes.
- Imports a photo using Android's system document picker.
- Adjusts background dimming.
- Exports a 1080 × 2400 JPEG wallpaper.
- Applies the result to the **lock screen only** through Android's `WallpaperManager.FLAG_LOCK` API.
- Does not request broad storage access, notification access, accessibility access, or overlay permissions.

## Build the APK online — no Android Studio required

This project includes a GitHub Actions workflow that builds the APK in the cloud. Your computer only needs a web browser and internet connection.

Follow the full browser-only instructions in [`CLOUD_BUILD.md`](CLOUD_BUILD.md). In summary: create a GitHub repository, upload the *contents* of this project folder (including the hidden `.github` folder) to the repository root, then run **Actions → Build Lockscreen Studio APK → Run workflow**. Download the `LockscreenStudio-debug-apk` artifact from the completed workflow run.

## Important Android / Realme limitation

This app changes the lock-screen background. Android and Realme UI still draw the real clock, notification cards, fingerprint prompt, and unlock animation. The clock displayed in the editor is only a visual preview; its font, position, and style are not installed onto the system lock screen. Realme UI 2.0 does not expose an official third-party clock-style API.

The app deliberately does not replace the secure system keyguard or ask you to disable your PIN, pattern, password, or fingerprint security.

## Device compatibility

- Minimum Android version: Android 7.0 (API 24)
- Designed and targeted for: Android 11 (API 30)
- Screen export size: 1080 × 2400
- No runtime permissions are required for the included features. Photo selection and wallpaper export use Android's document picker.

## Project structure

- `app/src/main/java/com/hossam/lockscreenstudio/MainActivity.java` — editor UI, preview drawing, photo import, wallpaper generation and apply/export logic.
- `app/src/main/AndroidManifest.xml` — launcher activity and `SET_WALLPAPER` permission.
- `app/src/main/res/` — app theme and launcher icon.
- `.github/workflows/build-apk.yml` — cloud build workflow.
