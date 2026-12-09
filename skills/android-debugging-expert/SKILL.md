---
name: android-debugging-expert
description: "Use when diagnosing an Android crash, ANR, lifecycle bug, or coroutine or Flow failure, where the fix must start from logcat, stack traces, and a reproduction rather than trial-and-error code changes."
category: quality
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@debugging-expert"
    - "anr-investigation"
    - "crash-root-cause"
    - "logcat-analysis"
    - "lifecycle-bug"
---

# Android Debugging Expert 🐛

Find the root cause before changing code. Reproduce the failure, read the evidence, form a hypothesis, test it, then fix it and lock the fix in with a regression test.

## ⚡ When to Use

- **Crash**: The app force-closes, or a `FATAL EXCEPTION` appears in logcat.
- **ANR**: The app stops responding and the system shows "App isn't responding".
- **Lifecycle bug**: State is lost on rotation, a screen crashes after backgrounding, or a callback fires after the view is gone.
- **Coroutine or Flow bug**: Work is never cancelled, an exception disappears, or a collector stops receiving values.
- **Intermittent failure**: The bug only happens sometimes, and you need to find the conditions that trigger it.

## 🏗️ Core Rules

### 1. Reproduce Before Changing Code

- Get the exact steps, device, Android version, and build variant.
- Reproduce on a debug build first. If it only happens in release, check R8 and ProGuard rules before assuming a logic error.
- If you cannot reproduce it, say so. Don't ship a speculative fix.

### 2. Read the Evidence

**Crash stack traces**

- Capture the crash buffer, or the process output for your app's PID:

  ```bash
  adb logcat -b crash
  adb logcat --pid=$(adb shell pidof -s com.example.app)
  ```

- Read the `Caused by:` chain from the bottom up. The innermost cause is usually the real problem.
- The first frame that belongs to your package is usually where your code made the mistake. Frames from `android.*` or `kotlinx.*` show where the failure surfaced.
- For process exits, check the system's exit reason:

  ```bash
  adb shell dumpsys activity exit-info com.example.app
  ```

**ANRs**

- Input ANRs fire when the main thread does not respond to input within 5 seconds. Foreground broadcast receivers have a 10-second limit, and foreground services have 20 seconds.
- Find the ANR in logcat (`Input dispatching timed out`, `ANR in`) and the trace of the main thread.
- On non-rooted devices, get traces from `adb bugreport` or Play Console Android vitals. Don't assume `/data/anr` is readable.
- Look for the main thread state. `Blocked` or `Waiting` on a lock, `Binder` call, or disk I/O points to the cause. `Native` or `Runnable` inside your code points to busy work on the main thread.

### 3. Form One Hypothesis at a Time

- Write down what you think is happening and what evidence would prove or disprove it.
- Change one thing, then observe. Don't stack several fixes and hope one works.
- If a fix makes the symptom disappear without explaining why, the bug is still there.

### 4. Lifecycle Bugs

Common causes and checks:

- **Work tied to the wrong scope**: Use `viewModelScope` for ViewModel work and `lifecycleScope` or `repeatOnLifecycle` for UI collection. Work in `GlobalScope` outlives the screen.
- **Collecting flows without a lifecycle**: Use `collectAsStateWithLifecycle()` in Compose and `repeatOnLifecycle(Lifecycle.State.STARTED)` in views.
- **Fragment view references**: Clear the view binding in `onDestroyView`. A reference kept after that causes `IllegalStateException` or leaks.
- **Configuration changes**: Check whether state lives in `remember` (lost on recreation) or in `rememberSaveable` or the ViewModel. Don't rely on `isChangingConfigurations` to decide what to keep.
- **Callbacks after destruction**: Check for listeners that are registered in `onCreate` but never unregistered, and calls to `findNavController()` or `requireActivity()` after the view is gone.

### 5. Coroutine and Flow Bugs

- **Swallowed cancellation**: `catch (e: Exception)` catches `CancellationException`, which breaks structured concurrency. Rethrow it or catch a narrower type.
- **Exceptions in `async`**: An exception in `async` is rethrown when you call `await()`. In a regular scope, a failed `async` cancels its parent right away, even if nobody awaits it. Only under a `SupervisorJob` or `supervisorScope` does the error stay in the `Deferred` until `await()` is called, so an unawaited failure there is silent.
- **Exception handlers**: A `CoroutineExceptionHandler` only handles uncaught exceptions in root coroutines. It does not catch exceptions from `async`.
- **Hot flow emissions lost**: A `SharedFlow` with no replay and no subscriber drops values. A `StateFlow` drops consecutive equal values. Check which one you need.
- **Dispatcher blocking**: Blocking calls such as `Thread.sleep`, synchronous I/O, or `runBlocking` on the main dispatcher cause ANRs.
- **Readable traces**: Enable assembly-time coroutine traces in debug builds by setting `kotlinx.coroutines.debug` to `on` before coroutines start.

### 6. Use the Debugger for State

- Use breakpoints and conditional breakpoints in Android Studio. Use Evaluate Expression to inspect state without editing code.
- Use Logpoints instead of adding `Log.d` calls that you have to remove later.
- Enable `StrictMode` in debug builds to catch disk or network access on the main thread.
- Use the Layout Inspector for recomposition and layout issues.

### 7. Verify the Fix With a Regression Test

- Write a test that fails on the bug and passes on the fix. Use a unit test for ViewModel and coroutine logic, and a Compose UI test for UI behavior.
- Run the full test suite and a debug build after the fix.
- Confirm the original reproduction steps no longer produce the failure.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Wrapping the failing code in `try/catch` to make the crash go away. This hides the bug.
- **Trap**: Adding `Thread.sleep` or `delay` to fix a race. Find the ordering problem instead.
- **Trap**: Calling `runBlocking` on the main thread to fix a coroutine error. This causes ANRs.
- **Trap**: Turning off `StrictMode` to silence a warning. The warning points to a real main-thread violation.
- **Trap**: Logging tokens, emails, or other personal data while debugging. Remove those logs before finishing. See [Privacy Compliance](../android-privacy-compliance/SKILL.md).
- **Trap**: Clearing logcat before capturing the failure. You lose the evidence.

## 🧪 Verification

- [ ] The failure was reproduced, or the report states that it could not be.
- [ ] The root cause is stated with the evidence behind it (stack frame, trace, or log line).
- [ ] A regression test fails before the fix and passes after it.
- [ ] `./gradlew testDebugUnitTest` and a debug build pass.
- [ ] No temporary logs, sleeps, or suppressions were left in the code.

## 🔗 Related Resources

- [Performance Audit](../android-performance-audit/SKILL.md)
- [Macrobenchmark](../android-macrobenchmark/SKILL.md)
- [Coroutines Expert](../android-coroutines-expert/SKILL.md)
- [Unit Testing](../android-unit-testing/SKILL.md)
- [Compose UI Testing](../android-compose-ui-testing/SKILL.md)
- [Build Verification](../android-build-verification/SKILL.md)
