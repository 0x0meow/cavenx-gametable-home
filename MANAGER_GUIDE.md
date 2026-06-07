# CheatCode Lounge — Manager & Setup Guide

This guide is for CheatCode Lounge staff setting up and running the arcade tablets.

---

## 1. Quick concepts

- **Manager Mode** — the staff-only area. Open it by **long-pressing the `CheatCode Lounge` logo** on the
  home screen, then enter the **Manager PIN** (default **`1234`** — change it immediately).
- **Lock-down modes** — how tightly the tablet is sealed:
  | Mode | How it's set | What patrons can do |
  |------|--------------|---------------------|
  | **Device Owner** (production) | ADB on a factory-reset tablet (§4) | Only the games you enable. Play Store hidden, status bar gone, can't escape, can't factory-reset. |
  | **Device Admin** (testing) | Tap a button in Settings (§3) | Screen-pinned to the games, but a determined user may escape and the Play Store is only discouraged. |
  | **Not provisioned** | default after install | Nothing locked — use only while configuring. |

The Manager Dashboard shows which mode is active under **Kiosk Status**.

---

## 2. First-time setup (every tablet)

1. **Install the app** (see README) and open it.
2. **Change the PIN:** Manager Mode → **Settings → Change Manager PIN**.
3. **Add your games:** Manager Mode → **Manage Games**.
   - Sideload your game APKs onto the tablet first (or install them however you normally do).
   - Under **Add from installed apps**, tap **ADD** next to each game.
   - For each tile you can: toggle it **on/off**, **↑/↓** reorder, **🖼 set custom banner art**,
     **✏️ rename**, or **🗑 remove**.
   - The default placeholder lineup (Pac-Man, Asteroids, …) is just an example — remove those and add
     your real games. Tiles only appear on the home grid once the game is actually installed.
4. **Set CheatCode Lounge as the default home app:**
   - Press the system Home button → choose **CheatCode Lounge** → **Always**, or
   - Android **Settings → Apps → Default apps → Home app → CheatCode Lounge**.
   (In Device Owner mode this is set automatically.)

---

## 3. Basic lock-down for testing (Device Admin)

Manager Mode → **Settings → Lock-down → Activate Device Admin** → confirm the system dialog.
The tablet will now screen-pin to the games. Good enough to demo; **not** airtight.

---

## 4. Full production lock-down (Device Owner)  ★ recommended for the floor

Device Owner is the only mode that fully hides the Play Store and stops patrons escaping. It must be
set on a **freshly factory-reset tablet with no Google/other accounts added**.

1. **Factory reset** the tablet. During setup, **do not sign into any account** (skip Wi-Fi if it
   forces an account, or remove the account afterward). Device Owner cannot be set if an account
   exists.
2. Enable **Developer Options** (tap Build Number 7×) and turn on **USB debugging**.
3. Connect the tablet to a computer with the Android platform-tools and install the APK:
   ```bash
   adb install -r app-debug.apk
   ```
4. Provision CheatCode Lounge as Device Owner:
   ```bash
   adb shell dpm set-device-owner com.cavenx.launcher/.kiosk.CavenXAdminReceiver
   ```
   You should see `Success: Device owner set...`.
   - *If it fails* with "not allowed / accounts on device," an account still exists — remove all
     accounts (Settings → Passwords & accounts) or factory-reset again.
5. Reboot. The tablet now boots straight into the locked CheatCode Lounge arcade: no status bar, no Play
   Store, only your enabled games launchable, and it re-locks automatically after any restart.

Re-run **Manage Games** any time — newly enabled games are added to the lock-task whitelist
automatically.

---

## 5. Day-to-day

- **Add / remove a game:** Manager Mode → Manage Games.
- **Service the tablet (Device Owner):** Manager Mode → **Unlock device for servicing** temporarily
  lifts the restrictions; **Return to Arcade** re-locks. **Open Android Settings** is also available
  from the Dashboard.
- **Forgot the PIN:** reinstall/clear app data (Device Admin/testing), or `adb shell pm clear
  com.cavenx.launcher` — this resets the PIN to `1234` and clears the game list. (In Device Owner
  mode, do this from a servicing session.)

---

## 6. Removing the kiosk (decommission)

```bash
# From a servicing session / adb:
adb shell dpm remove-active-admin com.cavenx.launcher/.kiosk.CavenXAdminReceiver
adb uninstall com.cavenx.launcher
```
Then set another launcher as the default Home app.
