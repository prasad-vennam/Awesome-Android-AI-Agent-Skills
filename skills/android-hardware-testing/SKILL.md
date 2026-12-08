---
name: android-hardware-testing
description: "Use when writing automated UIAutomator tests or setting up hardware mocking for Android tests."
category: testing
risk: medium
source: community
date_added: "2026-04-07"
metadata:
  triggers:
    - "@uiautomator"
    - "hardware test"
    - "e2e"
---

# Android UIAutomator & System Testing 🤖

Testing that extends beyond a single application boundary into the OS itself.

## ⚡ When to Use
- When writing tests spanning multiple apps, interacting with system notifications, or performing Home button interactions.

## 🏗️ Core Rules / Pillars

### 1. UIAutomator Fundamentals
- **Pattern**: Espresso / Compose Rule testing CANNOT interact with System Dialogs (like Permission Popups). You MUST use UIAutomator to click system buttons.
- **Implementation**: Use `UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())` to find notification shades, click permission "Allow" buttons, and press the physical hardware back button.

### 2. Mocking Hardware Sensors
- **Pattern**: End-to-end tests relying on BLE, GPS, or NFC will randomly flake on CI servers.
- **Implementation**: Introduce a Fake/Mock layer behind an interface (e.g., `LocationProvider`) to stub out sensor values during test variants instead of simulating complex location spoofing over ADB.

## 🚧 Critical Anti-Hallucination Guards
- **Trap**: Never use `Thread.sleep()` to wait for a system animation. Always use `UiDevice.wait(Until.hasObject(By.text("Welcome")), 5000)` to ensure tests don't flake on slow emulators.
- **Trap**: Do NOT rely on Espresso or Compose Rule finders to tap system dialogs or notification shade items. Use UIAutomator's `UiDevice` instead.
- **Trap**: Do NOT simulate BLE, GPS, or NFC hardware over ADB in CI. Swap in the Fake/Mock implementation behind the interface.

## 🧪 Verification

- Run the instrumented UIAutomator tests on an emulator or device: `./gradlew connectedDebugAndroidTest`, or the connected task for the test variant that uses fakes.
- Search the androidTest sources for sleeps and confirm none are used to wait on system UI: `grep -rn "Thread.sleep" app/src/androidTest`.
- Confirm the test variant binds the fake `LocationProvider` (or equivalent interface) instead of the real hardware implementation.
- Run the flow once with the Android Studio Device Manager emulator and confirm the system dialog or notification step is handled by UIAutomator.

## 🔗 Related Resources

- [Compose UI testing](../android-compose-ui-testing/SKILL.md)
- [Unit testing](../android-unit-testing/SKILL.md)
- [Maestro end-to-end testing](../android-maestro-e2e/SKILL.md)
- [Bluetooth and BLE](../android-bluetooth-ble/SKILL.md)
- [Location and maps](../android-location-maps/SKILL.md)
