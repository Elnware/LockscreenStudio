# Build Lockscreen Studio online (no Android Studio)

This project includes a GitHub Actions workflow that builds the APK on a GitHub-hosted cloud machine. Your laptop only needs a browser and an internet connection.

## One-time setup

1. Sign in to [GitHub](https://github.com/) or create a free account.
2. Create a new repository named `LockscreenStudio`. Choose **Private** if you do not want the source code to be public.
3. Extract `LockscreenStudio-Android-Project.zip` on your computer.
4. Open the extracted `LockscreenStudio` folder in your file manager. Show hidden files (usually `Ctrl+H` on Linux), so that `.github` is visible.
5. In the GitHub repository, choose **Add file → Upload files**.
6. Drag the *contents* of the extracted `LockscreenStudio` folder into the upload area. Upload the files and folders inside it, including the hidden `.github` folder. Do not upload the outer `LockscreenStudio` folder itself; the Gradle project files must be at the repository root.
7. Commit the uploaded files to the `main` branch.

GitHub's browser uploader supports dragging files or folders into the upload area. Keep the `.github/workflows/build-apk.yml` file in exactly that path; GitHub uses it to recognize the build workflow.

## Build and download the APK

1. Open the repository's **Actions** tab.
2. Select **Build Lockscreen Studio APK** from the workflow list.
3. Choose **Run workflow**, keep the `main` branch selected, then confirm **Run workflow**. A push to `main` also starts a build automatically.
4. Open the newly created workflow run. Wait until the job shows a green check mark.
5. At the bottom of that run's **Summary** page, find **Artifacts** and download `LockscreenStudio-debug-apk`.
6. Extract the downloaded artifact ZIP. It contains `app-debug.apk`.
7. Transfer `app-debug.apk` to your Realme 6 Pro, open it, and allow installation from that source if Android asks.

## Notes

- No Android Studio, Android SDK, emulator, or local Gradle installation is needed on your laptop.
- The workflow uses Java 17, Gradle 8.9, and Android SDK 35 on GitHub's cloud runner.
- The APK is a debug build for personal installation, not a Play Store release.
- GitHub Actions usage is free on standard runners for public repositories. Private repositories use the included minutes/storage for the account's plan; check the account's Actions usage before enabling paid overages.
- The app customizes the lock-screen wallpaper only. Realme UI 2.0 continues to draw the actual system clock, notifications, and secure unlock screen.
- The project has not yet been compiled and tested on a real device. The workflow will reveal any build errors, if present.
