---
name: android-camerax-mlkit
description: "Use when integrating CameraX with Google ML Kit for vision tasks."
category: ai-native
risk: medium
source: community
date_added: "2026-04-07"
metadata:
  triggers:
    - "@camerax"
    - "mlkit"
    - "barcode"
    - "vision"
---

# CameraX & ML Kit Vision Integration 📸

Efficient real-time image analysis.

## ⚡ When to Use
- When asked to build barcode scanners, text recognition, or live face detection.

## 🏗️ Core Rules / Pillars

### 1. ImageAnalysis UseCase
- **Pattern**: ALWAYS use CameraX's `ImageAnalysis` use case bound to the lifecycle.
- **Implementation**: Use `MlKitAnalyzer` (from `camera-mlkit-vision`) as the analyzer on a lifecycle-bound `ImageAnalysis` use case. Only wire the `ImageProxy` to an `InputImage` by hand when `MlKitAnalyzer` cannot be used, and in that case ensure you call `imageProxy.close()` inside the `.addOnCompleteListener`.

## 🚧 Critical Anti-Hallucination Guards
- **Trap**: NEVER hold references to `ImageProxy` outside the analyzer scope to avoid out-of-memory errors!

## 🧪 Verification

- **Lifecycle binding**: Confirm the `ImageAnalysis` use case is bound to the lifecycle, not created outside it.
- **Frame release**: Confirm `imageProxy.close()` runs in the `.addOnCompleteListener` for every analyzed frame, including failures.
- **No leaked frames**: Confirm no `ImageProxy` is stored in fields or captured by callbacks that outlive the analyzer.
- **Compile**: Run `./gradlew assembleDebug`.
- **Memory**: Run the app with a live camera preview and watch memory in the Android Studio Profiler (View > Tool Windows > Profiler). Memory should stay flat over time; steady growth points to unclosed frames.

## 🔗 Related Resources

- [Media & Image Expert](../android-media-and-image-expert/SKILL.md)
- [Coroutines & Concurrency Expert](../android-coroutines-expert/SKILL.md)
- [Performance Audit](../android-performance-audit/SKILL.md)
