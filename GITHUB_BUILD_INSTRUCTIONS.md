# GyroMouse Android project

This project was exported from Google AI Studio and prepared for a GitHub Actions cloud build.

## Build an APK

1. Create a new **private** GitHub repository.
2. Upload the contents of this project ZIP to the repository root (not the ZIP file itself).
3. Open the repository's **Actions** tab.
4. Select **Build GyroMouse APK**.
5. Click **Run workflow** (or push to `main`/`master` to trigger it).
6. Wait for the workflow to finish successfully.
7. Open the completed workflow run and download the `GyroMouse-debug-apk` artifact.
8. Extract the downloaded artifact ZIP. It contains `app-debug.apk`.

The workflow installs Java 17, Android SDK Platform 36 and Gradle 9.3.1 on GitHub's hosted runner. It generates the debug keystore required by this project's debug signing configuration. No Android SDK or Gradle installation is needed on your Ubuntu laptop.

## Install on your phone

Transfer `app-debug.apk` to your Android phone, open it, and allow installation from that file manager/browser if Android asks. This is a debug-signed APK for personal testing, not a Play Store release.

## Network

The default laptop endpoint in the app is `192.168.10.10:5555`. The phone and laptop must be on the same trusted Wi-Fi network, and the laptop's Python receiver must be running. UDP is unauthenticated; do not expose the receiver to the public internet.
