---
name: android-bluetooth-ble
description: "Use when implementing Bluetooth Low Energy features, wrapping BLE callbacks in Flows, or handling Android 12+ Bluetooth permissions."
category: hardware-form-factors
risk: high
source: community
date_added: "2026-04-07"
metadata:
  triggers:
    - "@ble"
    - "bluetooth"
    - "iot"
---

# Android Bluetooth Low Energy (BLE) & Permissions 📡

Working with IoT devices, Gatt Servers, and BLE scanning requires precise lifecycle control and permission handling.

## ⚡ When to Use
- When connecting to hardware devices via Bluetooth.

## 🏗️ Core Rules / Pillars

### 1. The Android 12+ Permission Shift
- **Pattern**: Location permissions are NO LONGER explicitly required for BLE *if* you declare that you are not using BLE for location tracking.
- **Implementation**: Use `BLUETOOTH_CONNECT` and `BLUETOOTH_SCAN` permissions in the manifest, and optionally set `android:usesPermissionFlags="neverForLocation"` on `BLUETOOTH_SCAN`. If the app advertises as a peripheral (GATT server through `BluetoothLeAdvertiser`), also declare and request `BLUETOOTH_ADVERTISE`.
- **Pre-Android 12**: If `minSdk` is below 31, also declare `BLUETOOTH` and `BLUETOOTH_ADMIN` with `android:maxSdkVersion="30"`. On those versions, scanning still requires location permission (`ACCESS_FINE_LOCATION`).

### 2. Reactive BLE Wrappers
- **Pattern**: The native `BluetoothGattCallback` is entirely callback-based and prone to race conditions if used directly.
- **Implementation**: You MUST wrap BLE reads, writes, and connection states in Kotlin `callbackFlow { }` or `MutableStateFlow` to guarantee state correctness across coroutines.

## 🚧 Critical Anti-Hallucination Guards
- **Trap**: NEVER fire multiple BLE GATT operations at exactly the same time. The Android BLE stack will drop packets quietly. Always queue GATT operations sequentially!
- **Trap**: Requesting location permissions for BLE on Android 12+ by default. If the app does not use BLE for location, the file's guidance is `BLUETOOTH_SCAN` with `neverForLocation`.
- **Trap**: Reading BLE connection or characteristic state straight from `BluetoothGattCallback` in coroutine code. Wrap it in `callbackFlow { }` or `MutableStateFlow`.

## 🧪 Verification
- **Manifest**: Confirm `BLUETOOTH_CONNECT` and `BLUETOOTH_SCAN` are declared in `AndroidManifest.xml`, plus `BLUETOOTH_ADVERTISE` when acting as a peripheral. Set `neverForLocation` on `BLUETOOTH_SCAN` only when the app does not derive location from BLE scans.
- **Permission paths**: On an Android 12+ physical device, test scanning with the permissions granted and denied. To grant one manually, use `adb shell pm grant <package_name> android.permission.BLUETOOTH_SCAN`.
- **Operation order**: Exercise connect, read, and write sequences, and confirm each GATT callback arrives before the next operation starts.
- **Logs**: Filter for Bluetooth output with `adb logcat | grep -i bluetooth`.
- **Build**: After changing the manifest or Gradle files, run `./gradlew assembleDebug`.

## 🔗 Related Resources
- [Coroutines Expert Skill](../android-coroutines-expert/SKILL.md) - `callbackFlow`, `StateFlow`, and Dispatcher usage.
- [Location & Maps Skill](../android-location-maps/SKILL.md) - Location permissions and FusedLocationProvider, if BLE is used for location.
- [Security Hardened Skill](../android-security-hardened/SKILL.md) - Permission and data-security practices.
- [Hardware Testing Skill](../android-hardware-testing/SKILL.md) - Hardware mocking and UIAutomator tests.
