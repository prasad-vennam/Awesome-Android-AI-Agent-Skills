---
name: android-build-verification
description: "Use when you change any file in an Android project and need to confirm it still compiles. MANDATORY after every change: run an assembledDebug build to catch compilation or schema errors."
category: quality
risk: medium
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@build-verify"
    - "verify-changes"
    - "changed-files"
    - "build-broken"
    - "compile-check"
---

# Android Build Verification 🛠️🔍

A foundational quality guard for Android AI Agents that ensures no code is committed or merged without a successful compilation.

## ⚡ When to Use

- **After EVERY edit**: After you modify more than 2 files or 20 lines of code.
- **Dependency Changes**: After updating `libs.versions.toml` or `build.gradle.kts`.
- **DI/Schema Changes**: After adding a new `@HiltAndroidApp`, `@Entity`, or `@Dao`.
- **Resource Changes**: If you add new icons or strings to `res/`.

## 🏗️ Core Rules / Pillars

### 1. Fast Compilation Check

- **Command**: `./gradlew assembleDebug --parallel --build-cache`
- **Purpose**: Verify that the entire project compiles.

### 2. Unit Verification

- **Command**: `./gradlew testDebugUnitTest`
- **Purpose**: Ensure that logic didn't regress after the build script was changed.

### 3. Manifest & Resource Consistency (Critical)
- **Hilt Entry Point**: Verify that the `Application` class (annotated with `@HiltAndroidApp`) is registered in `AndroidManifest.xml` under `android:name`.
- **Theme Bridge**: If using Material 3 XML themes, ensure `com.google.android.material:material` is present in dependencies.
- **Icon Resources**: Check that `res/mipmap-anydpi-v26` and `res/drawable` contain valid XML vectors for adaptive icons to avoid AAPT linking errors.

## 🚧 Critical Anti-Hallucination Guards

When explicitly tasked to **create a project** or **scaffold a new feature** from scratch, agents MUST verify these items before claiming completion:
- **Trap**: Claiming a scaffold is complete without creating `Theme.kt`, `Color.kt`, and `Type.kt`. A missing theme causes `Theme not found` errors.
- **Trap**: A `composeCompiler` version that does not explicitly match the `kotlin` plugin version in `libs.versions.toml`.
- **Trap**: Referencing libraries you never added, such as `coil-compose`, `hilt-navigation-compose`, or `windowsizeclass`.
- **Trap**: Leaving UI buttons wired to an empty `{ /* TODO */ }` block instead of ViewModel methods that hit a Repository. Do not leave disconnected UIs.

## 🧪 Verification

- **Step 1**: Make the intended change.
- **Step 2**: Run `./gradlew assembleDebug`.
- **Step 3**: If it fails, fix the code immediately.
- **Step 4**: Report "Build Successful" alongside the code changes to the user.

## 🧪 Error & Symptom Checker

- **"Unresolved Reference"**: Check imports or if the target module is missing from `settings.gradle.kts`.
- **"Duplicate Class"**: Check for version conflicts in `libs.versions.toml`.
- **"Hilt Error"**: Ensure the `@AndroidEntryPoint` or `@Module` classes have the correct annotations and that the Hilt compiler runs through `ksp`. Prefer KSP over `kapt`.
- **"Room Schema Export"**: Verify if you moved database versioning without updating the `exportSchema` config.

## 🚀 Performance Strategies

- [ ] **Daemon Speed**: Keep the Gradle daemon warm by running consecutive tasks.
- [ ] **Offline Mode**: If building frequently without dependency changes, use `--offline` to skip network checks.
- [ ] **Task Selection**: If only one module changed (e.g., `:feature:auth`), only build that module: `./gradlew :feature:auth:assembleDebug`.

## 📜 Checklist for Reliability

- [ ] **Local Build**: Did it pass locally before saying "I'm done"?
- [ ] **Syncing**: Stage and commit only when the user asks.
- [ ] **Lint**: Are there no critical lint errors that would prevent a release?

## 🔗 Related Resources
- [Detekt Expert Skill](../android-detekt-expert/SKILL.md)
- [Unit Testing Skill](../android-unit-testing/SKILL.md)
- [Gradle Expert Skill](../android-gradle-expert/SKILL.md)
