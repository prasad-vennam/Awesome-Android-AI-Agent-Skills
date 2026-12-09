---
name: android-release-readiness
description: "Use when preparing an Android app release for Google Play, checking version codes, release signing, release build behavior, native library alignment, staged rollout, and the crash, ANR, and privacy checks that must pass before upload."
category: devops
risk: high
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@release-readiness"
    - "release-checklist"
    - "version-code"
    - "staged-rollout"
    - "play-console-vitals"
---

# Android Release Readiness 🚦

Check the release before it reaches users, and keep a rollback path ready. A release is ready when the build, the signing, the platform requirements, the stability baseline, and the privacy disclosures all agree.

## ⚡ When to Use

- Before uploading a production build to Google Play.
- Before starting a staged rollout or promoting a build to a new track.
- Reviewing a release branch for blockers.

## 🏗️ Core Rules

### 1. Version and Signing

- Increase `versionCode` for every upload to a track. Set it from CI or the version catalog, not by hand.
- Sign release builds with the upload key, supplied from GitHub Secrets as described in [CI/CD](../android-ci-cd-expert/SKILL.md).
- Build the release variant with `./gradlew bundleRelease`. A debug-signed or debug-variant artifact must never reach Play.
- For an APK, confirm the signature with `apksigner verify --print-certs app-release.apk`.

### 2. Release Build Behavior

- Smoke-test the release build with R8 enabled, especially reflection, serialization, and JNI paths. See [CI/CD](../android-ci-cd-expert/SKILL.md).
- Confirm the release build isn't debuggable, and that debug-only dependencies such as LeakCanary aren't in it.
- Check release logs for personal data. See [Privacy Compliance](../android-privacy-compliance/SKILL.md).

### 3. Platform Requirements

- Check `targetSdk` against the current Play requirement in the Play Console. Don't rely on a remembered number.
- When the app targets Android 15 or later, check native libraries for 16 KB page size support. Confirm the current Play requirement in the Console before you rely on a date.
- Compare the permissions in the merged manifest with the Data safety form. See [Privacy Compliance](../android-privacy-compliance/SKILL.md).

### 4. Stability Baseline

- Record crash-free sessions and ANR rate for the current release from Play Console Android vitals before you ship the next one.
- Review the pre-launch report, if it ran, before promoting a build.
- Compare the new release's vitals with the baseline after each rollout step.

### 5. Staged Rollout and Rollback

- Start with a small staged rollout percentage. Increase it only while vitals stay at or near the baseline.
- To stop a bad release, halt the rollout in Play Console. Halting stops new installs but doesn't roll back devices that already updated.
- Play won't accept an older `versionCode`, so the fix for a bad build is a new build with a higher `versionCode`. Plan for that before you ship.

### 6. Release Notes

- Write release notes from the merged changes, in terms users understand.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Uploading a `versionCode` that already exists or is lower than the last upload. Play rejects it.
- **Trap**: Shipping a debug-signed or debug-variant build.
- **Trap**: Promoting to 100% without checking vitals after the earlier rollout steps.
- **Trap**: Stating a Play deadline or `targetSdk` requirement from memory. Check the Play Console.
- **Trap**: Hardcoding signing passwords or committing the keystore. Read them from secrets.

## 🧪 Verification

- [ ] `versionCode` is higher than the last uploaded build.
- [ ] The release build is signed with the upload key and passes the release smoke test.
- [ ] `targetSdk` and native library alignment were checked in the Play Console.
- [ ] Pre-launch report and vitals were reviewed against the baseline.
- [ ] Rollout percentage and rollback steps are recorded before the rollout starts.

## 🔗 Related Resources

- [CI/CD and Release Architect](../android-ci-cd-expert/SKILL.md)
- [Privacy Compliance](../android-privacy-compliance/SKILL.md)
- [Build Verification](../android-build-verification/SKILL.md)
- [Debugging Expert](../android-debugging-expert/SKILL.md)
- [Dependency Audit](../android-dependency-audit/SKILL.md)
