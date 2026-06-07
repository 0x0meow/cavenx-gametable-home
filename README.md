# CheatCode Lounge — Arcade Game-Table Launcher

A locked-down Android **tablet launcher** for the CheatCode Lounge bar, built to recreate the feel of the
discontinued Arcade1Up game tables. The tablet boots straight into a full-screen, neon arcade grid
of large game tiles, stays on, and keeps patrons out of everything except the games you choose. Staff
unlock a PIN-protected **Manager Mode** to add/remove games, change settings, or service the device.

![Home grid](docs/home.png)

## Features

- **Arcade1Up-style home** — CheatCode Lounge logo over a grid of big, glowing cabinet tiles.
- **Replaces the system launcher** — it's the HOME app, so Home/boot always land on the games.
- **Two-phase lock-down** (one app, same code):
  - **Device Admin + screen pinning** — for development and quick testing (no factory reset).
  - **Device Owner (COSU)** — production lock-down: whitelist only your games, **hide the Play
    Store**, disable the status bar & keyguard, block factory reset, and auto-relaunch on boot.
- **PIN-protected Manager Mode** — salted-PBKDF2 hash in EncryptedSharedPreferences (default `1234`,
  nags you to change it). Hidden entry: **long-press the CheatCode Lounge logo**.
- **Hybrid game list** — ships a default lineup; managers add/remove from installed apps, rename,
  reorder, and assign custom banner art.
- **Keeps the screen on** and runs a lightweight foreground watchdog so the kiosk stays up.

## Tech

Kotlin · Jetpack Compose (Material 3) · `DevicePolicyManager` · DataStore · EncryptedSharedPreferences.
`minSdk 30` (Android 11+), `targetSdk/compileSdk 36`. AGP 8.13 · Gradle 8.13 · JDK 17/21.

## Build

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"   # or any JDK 17+
./gradlew :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Or just open the folder in Android Studio and Run.

## Install & try it

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.cavenx.launcher/.ui.MainActivity
```

Long-press the **CheatCode Lounge** logo → enter PIN **1234** → Manager Mode.

## Locking the tablet down

See **[MANAGER_GUIDE.md](MANAGER_GUIDE.md)** for the full provisioning steps (setting CheatCode Lounge as the
default home app, activating Device Admin, and the ADB Device Owner provisioning that delivers the
airtight, Play-Store-proof kiosk).

> **Note:** Only **Device Owner** mode can truly block the Play Store and prevent escape. Device
> Admin + screen pinning is best-effort and intended for testing before a tablet is provisioned.
