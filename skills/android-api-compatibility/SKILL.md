---
name: android-api-compatibility
description: "Use when code calls Android APIs newer than the app's minSdk, when raising minSdk or targetSdk, or when fixing NewApi and ObsoleteSdkInt lint issues by guarding calls or choosing AndroidX and desugared alternatives."
category: core-android
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@api-compatibility"
    - "minsdk"
    - "sdk-int"
    - "newapi-lint"
    - "core-library-desugaring"
---

# Android API Compatibility 📱

Every API call must work on every device the app supports. Find the floor, guard or replace anything above it, and test the floor and the target.

## ⚡ When to Use

- Calling an API that was added after the app's `minSdk`.
- Raising `minSdk` or `targetSdk`.
- Lint reports `NewApi` or `ObsoleteSdkInt`.
- Behavior changed after a `targetSdk` bump.

## 🏗️ Core Rules

### 1. Find the Floor

- Read `minSdk` from the module's build file or the version catalog. Don't assume a value.
- Find the API level of each API you call. The developer docs show "Added in API level" for each class and method.

### 2. Prefer AndroidX Compatibility Helpers

- Use helpers that work across levels, such as `ContextCompat`, `ActivityCompat`, and `NotificationManagerCompat`.
- Use core library desugaring for `java.time` and other newer Java APIs on older devices. Enable it with `isCoreLibraryDesugaringEnabled = true` in `compileOptions` and add the `coreLibraryDesugaring` dependency.

### 3. Guard Newer Calls

```kotlin
fun Context.canPostNotifications(): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        NotificationManagerCompat.from(this).areNotificationsEnabled()
    }
```

- Compare against `Build.VERSION_CODES` constants, not raw numbers.
- Mark helper functions with `@RequiresApi` so lint checks every caller, or with `@ChecksSdkIntAtLeast` so lint recognizes your own guard.

### 4. Raising minSdk

- Check the device and OS distribution in the Play Console before dropping a level.
- Remove guards for levels below the new `minSdk`. Lint reports them as `ObsoleteSdkInt`.
- Confirm that each library you use supports the new floor.

### 5. Raising targetSdk

- Read the behavior-change list for each new target API.
- Test the affected flows on an emulator or device at the new level. Permissions, background work, and foreground services change most often. See [Background Execution](../android-background-execution/SKILL.md).

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Calling a newer API without a guard or annotation. On older devices it fails at runtime, often with `NoSuchMethodError` or `NoClassDefFoundError`.
- **Trap**: Using raw SDK numbers such as `>= 33`. Use `Build.VERSION_CODES` constants.
- **Trap**: Recalling an API's level from memory. Check its docs page.
- **Trap**: Suppressing `NewApi` with `@SuppressLint` without a guard. The suppression hides the crash.
- **Trap**: Raising `targetSdk` without testing the behavior changes.

## 🧪 Verification

- [ ] Every newer API call has a guard, a helper, or a `@RequiresApi` annotation.
- [ ] Lint reports no `NewApi` issues.
- [ ] Lint reports no `ObsoleteSdkInt` for guards below the current `minSdk`.
- [ ] The app runs at `minSdk` and at `targetSdk`, on an emulator or device.

## 🔗 Related Resources

- [Gradle Expert](../android-gradle-expert/SKILL.md)
- [Lint and Quality](../android-lint-and-quality/SKILL.md)
- [Background Execution](../android-background-execution/SKILL.md)
- [Release Readiness](../android-release-readiness/SKILL.md)
