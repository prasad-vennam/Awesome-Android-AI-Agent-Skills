---
name: android-performance-audit
description: "Use when profiling Android apps, debugging memory leaks, optimizing Compose UI, or improving app startup time."
category: performance
risk: low
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@performance"
    - "memory-leak"
    - "profiling"
    - "startup-time"
    - "recomposition-tracking"
---

# Android Performance Auditing 🚀⏱️

Expert strategies for profiling and optimizing Android applications to ensure smooth, responsive, and efficient user experiences.

## ⚡ When to Use
- **UI Lag**: Fixing jank in lists or complex Compose layouts.
- **Memory Issues**: Debugging `OutOfMemoryError` or high memory growth.
- **App Startup**: Reducing the time from icon tap to first usable frame.
- **Battery Drain**: Identifying excessive network calls or background work.
- **Leak Detection**: Investigating persistent objects after activity destruction.

## 🏗️ Core Rules / Pillars

Profile first, change code second, and re-measure with the same tool.

### 1. Android Studio Profiler
- **CPU Profiler**: Inspect call stacks and thread activity.
- **Memory Profiler**: Capture heap dumps and track allocations.
- **Network Profiler**: Analyze traffic and payload sizes.
- **Energy Profiler**: Monitor battery impact.

### 2. LeakCanary
- **Rule**: ALWAYS include LeakCanary in debug builds.
- Use it to detect memory leaks automatically during development.

## 🎥 Compose Optimization

- [ ] **Recomposition Tracking**: Use the "Layout Inspector" in Android Studio to count recompositions.
- [ ] **Stability Rules**: Apply `@Stable` or `@Immutable` to domain models only when the type meets that contract. Don't annotate everything; see the Compose stability guidance.
- [ ] **Lambda Stability**: Avoid pass-through lambdas that capture unstable variables; use method references where possible.
- [ ] **remember & derivedStateOf**: Minimize expensive calculations within the composition loop.

## 🏁 App Startup Optimization

- **Baseline Profiles**: Use Baseline Profiles to pre-compile critical startup and interaction code paths (AOT). Measure before and after with Macrobenchmark to quantify the gain for your app.
- **Lazy Initialization**: Use `Lazy` or `Hilt` entry points to avoid unnecessary object creation during `Application.onCreate`.
- **App Startup Library**: Utilize `androidx.startup` for organized component initialization.

## 🔍 Memory Leak Diagnosis

1. **Reproduce**: In the debug build, open and close the screen several times.
2. **Read the LeakCanary trace**: It names the leaking object and the reference chain that keeps it alive. Fix the chain, not the symptom.
3. **Heap dump fallback**: If LeakCanary reports nothing but memory still grows, capture a heap dump in the Memory Profiler and look for instances of the screen's classes after the screen has closed.

Common causes:
- A static field or singleton holding an `Activity`, `View`, or `Context`.
- A listener, callback, or receiver that is registered and never unregistered.
- A coroutine or `Handler` that outlives its owner.
- A non-static inner class or lambda that captures the `Activity`.

Don't declare a leak fixed from one run. Repeat the open-and-close cycle and confirm LeakCanary reports nothing.

## 📦 Memory Management Checklist

- [ ] **Context Leaks**: Ensure no long-lived references to `Activity` context (use `ApplicationContext` if possible).
- [ ] **Bitmap Scaling**: Never load full-resolution bitmaps into small `Image` views. Use **Coil** with `size()` transformations.
- [ ] **Flow/Coroutine Cleanup**: Use `viewModelScope` to ensure background tasks are canceled with the UI.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Do not state a fixed startup percentage for Baseline Profiles. Measure before and after with Macrobenchmark.
- **Trap**: Do not load full-resolution bitmaps into small `Image` views. Use Coil with `size()` as described above.
- **Trap**: Do not hold `Activity` context in long-lived objects. Use the application context where it works.
- **Trap**: Do not add LeakCanary to release builds. The file requires it in debug builds only.
- **Trap**: Do not create heavy objects eagerly in `Application.onCreate`. Use lazy initialization.
- **Trap**: `@Stable` and `@Immutable` are promises to the Compose compiler. Apply them to domain models only when the type really meets the contract.

## 🧪 Verification

- [ ] **Profile before and after**: Record with the Android Studio Profiler (CPU, Memory) and compare the results.
- [ ] **Leaks**: Run the debug build with LeakCanary and confirm no leaks are reported after the screen closes.
- [ ] **Recomposition**: Count recompositions for the changed screen in the Layout Inspector.
- [ ] **Benchmarks**: Compare Macrobenchmark results for startup and scrolling before and after the change.

- **Macrobenchmark**: Measure high-level user interactions (Startup, Scrolling).
- **Microbenchmark**: Measure isolated code loops or CPU-intensive algorithms.

## 🔗 Related Resources
- [Android Performance Documentation](https://developer.android.com/topic/performance)
- [Baseline Profiles Guide](https://developer.android.com/topic/performance/baselineprofiles/overview)
- [Macrobenchmark Skill](../android-macrobenchmark/SKILL.md)
