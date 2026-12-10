---
name: android-gradle-expert
description: "Use when configuring Gradle builds, managing dependencies, or modularizing Android applications."
category: development
risk: low
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@gradle"
    - "build-gradle"
    - "version-catalog"
    - "gradle-modularization"
    - "build-variants"
---

# Android Gradle Expertise 🐘💎

The ultimate guide to modern, efficient, and modular Android builds with Gradle Kotlin DSL and Version Catalogs.

## ⚡ When to Use

- **Dependency Management**: Centralizing versions and libraries.
- **Build Types & Flavors**: Implementing environments (staging, prod) or product variants.
- **Modularization**: Splitting data, UI, or library modules.
- **Gradle Performance**: Optimizing build times.
- **Code Optimization**: Configuring R8, ProGuard, and shrinking.
- **Release Automation**: Signing APKs/AABs.

## 🏗️ Core Rules / Pillars

Before starting any Gradle configuration, ensure the following core files are present and properly configured.

### 1. `gradle-wrapper.properties` (9.x, matched to AGP)

- **Rule**: ALWAYS use the minimum Gradle version that the AGP release notes list for your AGP version. AGP 9.0 requires Gradle 9.1.0 or later. AGP 9.5 requires Gradle 9.6.0 or later. AGP 9 never runs on Gradle 8.x.
- **Core Setting** (example for AGP 9.5): `distributionUrl=https\://services.gradle.org/distributions/gradle-9.6.0-bin.zip`

### 2. `gradle.properties` (AndroidX & Performance)

- **Role**: Enabling Modern Android support and build performance.
- **Mandatory**:

  ```properties
  android.useAndroidX=true
  android.enableJetifier=true
  org.gradle.parallel=true
  org.gradle.caching=true
  ```

### 3. Version Catalogs (`libs.versions.toml`)

- **Rule**: Never hardcode versions in `build.gradle.kts`. Use the catalog.
- **Structure**:

  ```toml
  [versions]
  compose = "1.6.0"
  kotlin = "2.0.0"

  [libraries]
  compose-ui = { group = "androidx.compose.ui", name = "ui", version.ref = "compose" }

  [plugins]
  android-app = { id = "com.android.application", version = "9.5.3" }
  ```

### 4. Kotlin DSL (`.kts`)

- **Rule**: Consistently use Kotlin for build scripts for type-safety and IDE support.

### 5. Convention Plugins

- **Pattern**: For multi-module projects, use "Convention Plugins" (in `build-logic`) to share common build logic (e.g., Compose setup, Hilt, Room).

### 6. Crucial Dependencies (Often Missed)

- **Dependency**: When scaffolding a new Compose project, ensure these are added to prevent compilation/runtime errors:
  - **Image Loading**: `io.coil-kt:coil-compose`
  - **Hilt Navigation**: `androidx.hilt:hilt-navigation-compose`
  - **Adaptive UI**: `androidx.compose.material3:material3-window-size-class`
  - **Security**: `androidx.biometric:biometric` (use androidx, NOT `android.hardware.biometrics` for UI prompts)

## 🚀 Build Optimization

- [ ] **Configuration Caching**: Enable `org.gradle.configuration-cache=true`.
- [ ] **Parallel Execution**: Enable `org.gradle.parallel=true`.
- [ ] **Daemon**: Ensure `org.gradle.daemon=true`.
- [ ] **Build Cache**: Use local/remote build cache for faster CI.

## 🛡️ Code Shrinking (R8/ProGuard)

- **Rule**: ALWAYS enable shrinking for release builds. R8 is not enabled by default in release builds.
- **Best Practice**: Use `proguard-android-optimize.txt` and keep domain models/API DTOs if necessary.
  ```kotlin
  buildTypes {
      release {
          // AGP 9.3+
          optimization {
              enable = true
          }
          proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      }
  }
  ```
- **Legacy (AGP before 9.3)**: Set `isMinifyEnabled = true` and `isShrinkResources = true` in the release build type instead of `optimization`. On AGP 9.3+, do not switch back to these flags.

## 📦 Modularization Patterns

- **app**: Root plugin and theme.
- **feature:[name]**: Self-contained UI and ViewModels.
- **core:[name]**: Shared libraries (Network, Database, UI Components).
- **domain**: Shared models and use cases (if needed globally).

## 🛠️ Troubleshooting & Compatibility

- **Compose vs Kotlin**: The Compose Compiler is strictly tied to specific Kotlin versions. If versions mismatch, the build fails.
- **The Solution (Kotlin < 2.0)**:
  1. Consult the [Official Compatibility Map](https://developer.android.com/jetpack/androidx/releases/compose-kotlin).
  2. Define `composeCompiler` in `libs.versions.toml` (e.g., `1.5.10` for Kotlin `1.9.22`).
  3. Reference in `app/build.gradle.kts`: `kotlinCompilerExtensionVersion = libs.versions.composeCompiler.get()`.
- **Kotlin 2.0+**: The Compose Compiler is now integrated into the Kotlin Gradle Plugin, which eliminates version mismatch issues! Always recommend upgrading to Kotlin 2.0+ if possible.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Never hardcode dependency versions in `build.gradle.kts`. Put them in `libs.versions.toml`.
- **Trap**: On Kotlin 2.0+, do not apply the `kotlinCompilerExtensionVersion` workaround. It is only for Kotlin < 2.0, where the Compose Compiler version must match the Kotlin version.
- **Trap**: For UI biometric prompts, use `androidx.biometric:biometric`, NOT `android.hardware.biometrics`.
- **Trap**: NEVER leave minification off for release builds. Use `optimization { enable = true }` on AGP 9.3+, or `isMinifyEnabled = true` on earlier AGP.

## 🧪 Verification

- Run `./gradlew test` for unit tests and `./gradlew connectedAndroidTest` for instrumented tests, as configured in `testOptions`.
- Run the Paparazzi screenshot verification task configured in the build, if screenshot tests are used.
- After changing `libs.versions.toml`, run `./gradlew :app:dependencies` to confirm the resolved versions.
- Run `./gradlew assembleDebug --configuration-cache` twice. Confirm the second run reuses the configuration cache.
- Run `./gradlew assembleRelease` and confirm the R8 minification task (`minifyReleaseWithR8`) runs.

## 🔗 Related Resources

- [Official Gradle User Manual](https://docs.gradle.org/current/userguide/userguide.html)
- [Android Build System Tips](https://developer.android.com/studio/build)
- [Build verification](../android-build-verification/SKILL.md)
- [CI/CD expert](../android-ci-cd-expert/SKILL.md)
- [Clean architecture and module boundaries](../android-clean-architecture/SKILL.md)
- [Lint and quality](../android-lint-and-quality/SKILL.md)
