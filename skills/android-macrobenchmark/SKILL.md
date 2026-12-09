---
name: android-macrobenchmark
description: "Use when evaluating App Startup Time, frame timing, and writing Baseline Profiles."
category: performance
risk: medium
source: community
date_added: "2026-04-07"
metadata:
  triggers:
    - "@macrobenchmark"
    - "baseline profile"
    - "app startup time"
---

# Android Macrobenchmark & Baseline Profiles 🏎️

App Startup Time and UI performance are crucial. Macrobenchmark allows us to write standard JUnit 4 tests to measure end-to-end user journeys (like app startup or scrolling a list). Baseline Profiles are a separate step: a profile generator (such as `BaselineProfileRule`) records the critical code paths, and ART uses that profile to pre-compile them.

## ⚡ When to Use

- When the prompt mentions "speeding up app startup time"
- When writing a Macrobenchmark module
- When generating or applying Baseline Profiles (`baseline-prof.txt`)

## 🏗️ Core Rules / Pillars

### 1. Separate Macrobenchmark Module

- **Pattern**: Macrobenchmarks MUST be in a separate `com.android.test` module. They launch your application by its `applicationId` externally.
- **Anti-Pattern**: Do NOT attempt to run Macrobenchmark tests inside the standard `app/src/androidTest` directory.
- **Build type**: Benchmark a non-debuggable, release-like build of the target app. Debuggable builds give misleading numbers.

### 2. Writing a Scrolling Benchmark

- **Implementation**:
  ```kotlin
  @RunWith(AndroidJUnit4::class)
  class ScrollBenchmark {
      @get:Rule
      val benchmarkRule = MacrobenchmarkRule()

      @Test
      fun scrollTimeline() = benchmarkRule.measureRepeated(
          packageName = "com.example.app",
          metrics = listOf(FrameTimingMetric()),
          iterations = 5,
          startupMode = StartupMode.COLD
      ) {
          pressHome()
          startActivityAndWait()
          
          // Using UIAutomator to find the scrollable list and scroll
          val list = device.findObject(By.res("com.example.app", "timeline_list"))
          list.setGestureMargin(device.displayWidth / 5)
          list.fling(Direction.DOWN)
      }
  }
  ```

### 3. Measuring App Startup

- **Pattern**: Use `StartupTimingMetric` with `StartupMode.COLD` to measure a cold start. Call `reportFullyDrawn()` on the first screen once it shows usable content, so the benchmark can report time to full display.
- Run the benchmark with and without a Baseline Profile, and compare the medians.
  ```kotlin
  @get:Rule
  val benchmarkRule = MacrobenchmarkRule()

  @Test
  fun startup() = benchmarkRule.measureRepeated(
      packageName = "com.example.app",
      metrics = listOf(StartupTimingMetric()),
      iterations = 5,
      startupMode = StartupMode.COLD,
  ) {
      pressHome()
      startActivityAndWait()
  }
  ```
- `timeToInitialDisplayMs` is the first frame. `timeToFullDisplayMs` is reported only when the app calls `reportFullyDrawn()`.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Baseline Profiles generation requires a rooted device OR a device running **Android 13 (API 33)**+. 

## 🧪 Verification

- Run the benchmark module's instrumentation tests with `./gradlew :<benchmark-module>:connectedCheck`, replacing `<benchmark-module>` with your `com.android.test` module name.
- Before generating Baseline Profiles, confirm the device runs Android 13 (API 33) or higher, or is rooted: `adb shell getprop ro.build.version.sdk` should print 33 or more.
- Compare `FrameTimingMetric` results across runs (the example uses `iterations = 5`) before and after a change to confirm the improvement is real.

## 🔗 Related Resources
- [Macrobenchmark Documentation](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
- [Performance audit skill](../android-performance-audit/SKILL.md): profiling startup and frame timing.
- [Gradle expert skill](../android-gradle-expert/SKILL.md): Gradle module setup.
