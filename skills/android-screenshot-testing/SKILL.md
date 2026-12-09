---
name: android-screenshot-testing
description: "Use when implementing visual regression tests, verifying UI layouts, or using Paparazzi/Roborazzi for Android."
category: testing
risk: low
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@screenshot-testing"
    - "paparazzi-testing"
    - "roborazzi-testing"
    - "visual-regression"
    - "ui-verification"
---

# Android Screenshot Testing 📸🛡️

Expert techniques for implementing visual regression testing to ensure UI consistency and catch unintended layout changes automatically.

## ⚡ When to Use
- **UI Consistency**: Verifying complex layouts across screen sizes.
- **Visual Regression**: Catching pixel-level changes in CI/CD.
- **Design System Audit**: Verifying components against design specs.
- **Screenshot Automation**: Generating millions of UI variants (Dark mode, RTL, Font scales).
- **Test-Driven Design**: Testing UI before deploying to devices.

## 🏗️ Core Rules / Pillars

### 1. Paparazzi (Cash App)
- **Benefit**: Runs entirely on the JVM (Host). NO DEVICE/EMULATOR REQUIRED.
- **Use Case**: Testing Jetpack Compose components fast and frequently.
- **Gradle Task**: `./gradlew recordPaparazziDebug` / `./gradlew verifyPaparazziDebug`

### 2. Roborazzi (Droidkaigi)
- **Benefit**: Works with Robolectric and provides screenshots in standard unit tests.
- **Use Case**: Testing with existing Robolectric mocks and complex native view hierarchies.

### 3. Showkase (Airbnb)
- **Benefit**: Auto-generates a library of previews for your app's design system.
- **Use Case**: Creating a "living design system" documentation.

## 📐 Screenshot Strategy

### 1. The "Base" Screenshot
- Record a "Golden Screenshot" that represents the correct state.
- **Rule**: Commit these screenshots to your repository.

### 2. Verification (The Diff)
- The test compares the current output with the "Golden" version.
- Any pixel difference (even 1px) will cause the test to fail.
- Use **Redline** or **Side-by-side** views to inspect failures.

## 🚀 Modern Screenshot Workflow

- [ ] **Multi-config Previews**: Test every component in:
  - Light vs. Dark mode.
  - Large font scales (Accessibility).
  - RTL (Right-to-Left) languages.
  - Different screen densities (ldpi to xxxhdpi).
- [ ] **Data Mocking**: Use hardcoded, stable mocks for screenshots (Avoid dynamic dates or network data).
- [ ] **Stable Animations**: Disable animations or use `FixedTime` during screenshot capture to avoid timing issues.

## 📦 Gradle Configuration

```kotlin
plugins {
    id("app.cash.paparazzi") version "2.0.0-alpha04"
}

paparazzi {
    // Optional: customize screen size or theme
    deviceConfig = DeviceConfig.PIXEL_5
}
```

Use Paparazzi 2.0.0-alpha04 or higher for AGP 9, because it is required for Gradle 9. Version 1.3.1 is for AGP 8.x and earlier. With 2.0.0-alpha04, also set `reports.html.required = false` on the `Test` tasks as a workaround (Paparazzi issue 2111).

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Do NOT record golden screenshots with dynamic dates, network data, or running animations. Use hardcoded, stable mocks, and disable animations or use `FixedTime` during capture.
- **Trap**: `recordPaparazziDebug` writes the golden screenshots. CI must run `verifyPaparazziDebug`, which compares against them.
- **Trap**: Paparazzi runs entirely on the JVM. Do NOT add a device or emulator requirement to Paparazzi tests.
- **Trap**: Roborazzi works with Robolectric and standard unit tests. Do NOT assume it works as a drop-in replacement for Paparazzi without that setup.

## 🧪 Verification

- **Atomic Components**: Favor testing individual atoms (e.g., buttons, chips) over full screens.
- **CI/CD Integration**: Automatically run `./gradlew verifyPaparazziDebug` on every Pull Request.
- **Review Workflow**: Use tools like **GitHub PR comments** to display screenshot diffs directly to reviewers.

## 🔗 Related Resources
- [Paparazzi Documentation](https://github.com/cashapp/paparazzi)
- [Roborazzi Documentation](https://github.com/takahirom/roborazzi)
- [Unit Testing Skill](../android-unit-testing/SKILL.md)
- [Compose UI Testing Skill](../android-compose-ui-testing/SKILL.md)
