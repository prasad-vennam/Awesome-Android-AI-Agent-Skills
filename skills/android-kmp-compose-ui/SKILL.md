---
name: android-kmp-compose-ui
description: "Use when expanding shared UI in a Kotlin Multiplatform project to cover Compose Multiplatform edge cases."
category: cross-platform
risk: medium
source: community
date_added: "2026-04-07"
metadata:
  triggers:
    - "@kmp-ui"
    - "compose multiplatform"
---

# Compose Multiplatform UI Edge Cases 🖥️

Sharing Compose UI across Android, iOS, and Web.

## ⚡ When to Use
- When writing multiplatform Compose UI.

## 🏗️ Core Rules / Pillars

### 1. Resources matching
- **Pattern**: Use the official Compose Multiplatform Resources library (`org.jetbrains.compose.resources`) instead of Moko-Resources for new projects.

### 2. System UI Insets
- **Pattern**: Use the `WindowInsets` APIs in `commonMain`, such as `WindowInsets.safeDrawing` and `WindowInsets.statusBars`. The library supplies the per-platform actuals, so app code does not need its own `expect`/`actual` bridge for insets.

## 🚧 Critical Anti-Hallucination Guards
- **Trap**: Do NOT hallucinate Android-specific imports (like `androidx.compose.ui.platform.LocalContext`) in the completely `commonMain` UI layers.

## 🧪 Verification

- **No Android imports in shared UI**: Search the shared UI module, e.g. `grep -rn "androidx.compose.ui.platform" <shared-module>/src/commonMain`. Expect no matches.
- **Expect/actual pairs are complete**: Every `expect` declaration you add for a platform-only UI API (such as a status bar color bridge) has an `actual` in both `androidMain` and `iosMain`.
- **Multiplatform build**: `./gradlew build` succeeds across the configured targets.

## 🔗 Related Resources

- [KMP shared modules](../android-kmp-shared/SKILL.md)
- [KMP native bridging (expect/actual, platform APIs)](../android-kmp-platform-channels/SKILL.md)
- [Jetpack Compose UI patterns](../android-jetpack-compose/SKILL.md)
