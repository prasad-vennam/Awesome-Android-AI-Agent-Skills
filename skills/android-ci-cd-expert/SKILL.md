---
name: android-ci-cd-expert
description: "Use when setting up continuous integration/deployment (GitHub Actions), Gradle Play Publisher, Fastlane, or R8 Proguard rules for Release builds."
category: devops
risk: high
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@ci-cd"
    - "github-actions"
    - "release-build"
    - "r8-obfuscation"
    - "proguard-rules"
    - "fastlane"
---

# Android CI/CD & Release Architect 🚀🤖

A masterclass framework for configuring flawless Android CI/CD pipelines, automating Play Store releases, and safely applying R8 obfuscation without breaking reflection.

## ⚡ When to Use

- **GitHub Actions**: Setting up `pull_request` checks or `push` release workflows.
- **R8 / ProGuard**: Configuring rules to shrink, obfuscate, and optimize the release APK/AAB.
- **Signing Keystores**: Safely extracting and using Base64 Keystore secrets in CI.
- **Fastlane / Gradle Play Publisher**: Automating deployments to Google Play Console.

## 🏗️ Core Rules / Pillars

### 1. R8 Obfuscation & ProGuard Rules (Critical)

- **Pattern**: R8 is not enabled by default in release builds; set `isMinifyEnabled = true` explicitly in the release build type. It strips unused code and renames classes to single letters, which **will crash your app** if you use Reflection or JSON serialization (like Gson/Moshi) without proper rules.
- **Implementation** (Architect's checklist for R8):
  1. **Reflection and Serialization Models**: If a reflection-based serializer (for example, Gson's reflective adapters) reads your models, keep only the classes or fields it reads. Use an annotation-based rule such as `-keepclassmembers,allowobfuscation class * { @com.google.gson.annotations.SerializedName <fields>; }`, or keep the specific classes in `proguard-rules.pro`. Room and Retrofit interfaces don't need `@Keep` on DTOs, and a package-wide `-keep` disables shrinking for every class in that package.
  2. **JNI / C++**: If using NDK, you must keep native methods using `-keepclasseswithmembernames class * { native <methods>; }`.
  3. **Empty Projects**: When scaffolding an empty project intended for production, you must NEVER leave `proguard-rules.pro` completely blank. At minimum, scaffold standard safeguards for Android endpoints.
  4. **Testing R8**: Advise the user to test the release build using `./gradlew installRelease` (rather than just debug) before shipping.

### 2. GitHub Actions Pipeline Excellence

When generating `.github/workflows/android.yml`, adhere to the following Senior Architect standards.

- **Pattern** (Build & Test on PRs):
  - **Base OS**: Use `ubuntu-latest`.
  - **Java Setup**: Use `actions/setup-java@v4` with `distribution: 'zulu'` and `java-version: '17'` (or 21 for latest AGP).
  - **Gradle Caching**: Use `gradle/actions/setup-gradle` to cache dependencies and speed up CI. Pin it to the current major version listed on the GitHub Marketplace.
  - **Verification**: Run `./gradlew lintDebug ktlintCheck testDebugUnitTest` sequentially.
- **Guiderail** (Signing & Release): When generating a release workflow, never hardcode passwords. Ensure these environment variables are documented for the user to add to GitHub Secrets:
  - `KEYSTORE_BASE64`
  - `SIGNING_KEY_ALIAS`
  - `SIGNING_KEY_PASSWORD`
  - `SIGNING_STORE_PASSWORD`
- **Implementation** (Example Release Snippet):

```yaml
      - name: Decode Keystore
        env:
          KEYSTORE_BASE64: ${{ secrets.KEYSTORE_BASE64 }}
        run: |
          printf '%s' "$KEYSTORE_BASE64" | base64 --decode > app/keystore.jks
      
      - name: Build Release AAB
        run: ./gradlew bundleRelease
        env:
          SIGNING_KEY_ALIAS: ${{ secrets.SIGNING_KEY_ALIAS }}
          SIGNING_KEY_PASSWORD: ${{ secrets.SIGNING_KEY_PASSWORD }}
          SIGNING_STORE_PASSWORD: ${{ secrets.SIGNING_STORE_PASSWORD }}
```

### 3. Fastlane & Deployment

- **Pattern**: Prefer **Gradle Play Publisher (GPP)** if you only need Play Store automation without iOS overhead.
- **Guiderail**: If using **Fastlane**, store the `play-store-credentials.json` via GitHub secrets and inject it securely.
- **Pattern**: Automate track progression (Internal -> Alpha -> Beta -> Production).

### 4. App Size Budget

- **Pattern**: Publish an Android App Bundle with `bundleRelease`. Play generates per-device APKs, so users download less than the universal APK would contain.
- **Pattern**: Enable shrinking for release with `isMinifyEnabled = true` and `isShrinkResources = true` in the release build type.
- **Pattern**: Drop ABIs only when no target device needs them, using `ndk { abiFilters += listOf(...) }` in `defaultConfig`.
- **Measure in CI**: After `bundleRelease`, build an APK set with `bundletool build-apks`, run `bundletool get-size total --apks=<file>.apks`, and fail or warn when the size exceeds a budget the team has set.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: NEVER commit `.jks` keystore files directly to Git.
- **Trap**: NEVER manually fetch Android SDK archives (e.g., `tools_r25...zip`). Use `setup-android` or standard runners, which come pre-installed with the SDK.
- **Trap**: Do NOT use matrix builds on every PR for multiple API levels unless explicitly maintaining a fundamental Library. App tests should just run standard local unit tests on PRs to save CI minutes.
- **Trap**: NEVER hardcode signing passwords in the workflow file. Read them from GitHub Secrets.
- **Trap**: NEVER leave `proguard-rules.pro` blank for a production scaffold. Shipping without keep rules for reflection or serialization models crashes release builds.

## 🧪 Verification

- **PR checks**: `./gradlew lintDebug ktlintCheck testDebugUnitTest` must pass in CI.
- **Release bundle**: `./gradlew bundleRelease` must produce a signed AAB when the secrets are present.
- **R8 behavior**: Run `./gradlew installRelease` and smoke-test the release build, especially any reflection or JSON paths, before shipping.
- **Secrets hygiene**: Confirm no `.jks` file or password is committed; signing values come only from GitHub Secrets.

## 🔗 Related Resources
- [Build Verification Skill](../android-build-verification/SKILL.md)
- [Code Review Expert (For PR triggers)](../android-code-review-expert/SKILL.md)
