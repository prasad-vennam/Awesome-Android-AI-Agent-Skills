---
name: android-adb-terminal
description: "Use when interacting with Android emulators or physical devices via ADB (Android Debug Bridge)."
category: operations
risk: low
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@adb"
    - "emulator-control"
    - "logcat"
    - "device-management"
    - "adb-shell"
---

# Android ADB Automation 📲⌨️

Expert commands and scripts for seamless Android device interaction and debugging.

## ⚡ When to Use

- **App Installation**: Installing APKs or bundles.
- **Logcat Debugging**: Filtering and searching system logs.
- **Device Interaction**: Typing text, tapping buttons, or swiping via shell.
- **Data Cleanup**: Clearing application data or cache.
- **Screen Captures**: Taking screenshots or recording videos.
- **Port Forwarding**: Connecting local servers to the device.

## 🏗️ Core Rules / Pillars

### 1. Device Discovery

```bash
adb devices
adb get-serialno
```

### 2. Package & Activity Management

- **Force Stop**: `adb shell am force-stop <package_name>`
- **Launch Activity**: `adb shell am start -n <package_name>/<activity_name>`
- **Clear Data**: `adb shell pm clear <package_name>`
- **List Installed Packages**: `adb shell pm list packages | grep <filter>`

### 3. Screen Interaction (Agent Favorites)

- **Type Text**: `adb shell input text "HelloAgent"`
- **Tap Coordinate**: `adb shell input tap 500 500`
- **Back Button**: `adb shell input keyevent 4`
- **Send the Menu key (KEYCODE_MENU)**: `adb shell input keyevent 82`. Its effect on a swipe lock is device-specific, and it does not unlock a PIN, pattern, or password device (see the trap below).

### 4. File Transfers

```bash
adb push local_file /sdcard/remote_path
adb pull /sdcard/remote_path local_destination
```

## 📜 Advanced Automation

### Port Forwarding (Connect Host to Device)

```bash
adb forward tcp:8080 tcp:8080
```

### Port Reverse (Connect Device to Host - e.g. Local Backend)

```bash
adb reverse tcp:3000 tcp:3000
```

### Advanced Logcat Filtering

```bash
adb logcat -v time *:E # All errors with timestamps
adb logcat MyTag:D *:S # Show 'MyTag' debug only, silent for everything else
```

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `adb shell input tap 500 500` is a hardcoded coordinate that is specific to one screen size. Read `adb shell wm size` first and compute positions for the target device.
- **Trap**: `adb shell input text` does not accept literal spaces. Encode them as `%s`, for example `"Hello%sAgent"`. Non-ASCII text may not type correctly.
- **Trap**: `adb shell input keyevent 82` sends KEYCODE_MENU. It is not a reliable unlock on a device protected by a PIN, pattern, or password, and its effect on a swipe lock is device-specific and undocumented.
- **Trap**: `adb shell pm clear <package_name>` erases all app data, including any signed-in session. Use it only when a clean state is intended.

## 🧪 Verification

- **Device connected**: `adb devices` should list the target serial with state `device`.
- **Package present**: After an install, confirm it with `adb shell pm list packages | grep <filter>`.
- **Errors**: After launching or interacting with the app, check for errors with `adb logcat -v time *:E`.
- **Screen state**: Capture the screen with `adb shell screencap -p /sdcard/screen.png`, then `adb pull` it to inspect the result.
- **Coordinates**: Confirm the screen size with `adb shell wm size` before running any tap.

## 🧪 Scripting Patterns

### Wait for Device Online

```bash
adb wait-for-device
```

### Get Screen Dimensions

```bash
adb shell wm size
```

### Take and Pull Screenshot

```bash
adb shell screencap -p /sdcard/screen.png
adb pull /sdcard/screen.png ./screenshot.png
```

## 🔗 Related Resources

- [Maestro E2E Skill](../android-maestro-e2e/SKILL.md)
- [Screenshot Testing Skill](../android-screenshot-testing/SKILL.md)
- [Official ADB Guide](https://developer.android.com/tools/adb)
