---
name: android-wear-os-compose
description: "Use when building Jetpack Compose for Wear OS, including rotary input and ambient modes."
category: hardware-form-factors
risk: medium
source: community
date_added: "2026-04-07"
metadata:
  triggers:
    - "@wearos"
    - "watch app"
    - "wear compose"
---

# Wear OS Compose & Hardware Inputs ⌚

Building for the wrist comes with entirely new constraints regarding battery life, input mechanisms, and screen real estate.

## ⚡ When to Use
- When asked to build a Wear OS companion app or standalone watch app.

## 🏗️ Core Rules / Pillars

### 1. Wear Compose Dependencies
- **Pattern**: Standard compose material will look incorrect and tiny on Wear OS. ALWAYS use `androidx.wear.compose:compose-material` or `compose-material3` specifically meant for watches.
- **Implementation**: Use `AppScaffold` from `androidx.wear.compose.material3` once at the app root, and `ScreenScaffold` on each screen inside it. `ScreenScaffold` handles the time text and the `ScrollIndicator` and animates them for scrolling content. Do not mix in the Wear Material 2 `Scaffold` or `PositionIndicator` in Material 3 code.

```kotlin
AppScaffold {
    val transformationSpec = rememberTransformationSpec()
    val listState = rememberTransformingLazyColumnState()

    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(
            state = listState,
            contentPadding = contentPadding,
            modifier = Modifier.fillMaxSize(),
        ) {
            items(10) {
                Button(
                    onClick = {},
                    label = { Text("Item ${it + 1}") },
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier.transformedHeight(this, transformationSpec)
                        .fillMaxWidth(),
                )
            }
        }
    }
}
```

### 2. Rotary Input (Crown support)
- **Pattern**: Scrolling lists MUST support the physical rotating crown on the watch.
- **Implementation**: `TransformingLazyColumn` and `ScalingLazyColumn` have built-in rotary support and accept a `RotaryScrollableBehavior` parameter. For a custom scrollable, attach `Modifier.rotaryScrollable(behavior, focusRequester)`. The full signature is:

```kotlin
fun Modifier.rotaryScrollable(
    behavior: RotaryScrollableBehavior,
    focusRequester: FocusRequester,
    reverseDirection: Boolean = false,
    overscrollEffect: OverscrollEffect? = null
): Modifier
```

Use `RotaryScrollableDefaults.behavior(scrollState)` for scrolling with fling, or `RotaryScrollableDefaults.snapBehavior(...)` when snapping is required. Pair it with `Modifier.requestFocusOnHierarchyActive()` so the list has crown focus. The deprecated `rememberActiveFocusRequester()` is replaced by `remember { FocusRequester() }` plus `Modifier.hierarchicalFocusRequester(focusRequester)`.

```kotlin
import androidx.wear.compose.foundation.requestFocusOnHierarchyActive
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable

val scrollState = rememberLazyListState()
val focusRequester = remember { FocusRequester() }

LazyColumn(
    modifier = Modifier.fillMaxSize()
        .requestFocusOnHierarchyActive()
        .rotaryScrollable(
            behavior = RotaryScrollableDefaults.behavior(scrollState),
            focusRequester = focusRequester,
        ),
    state = scrollState,
) {
    items(300) { BasicText("item $it") }
}
```

## 🚧 Critical Anti-Hallucination Guards
- **Trap**: Do not hallucinate massive long-running background workers for Wear OS! In a companion app, use Google Play Services `DataClient` or `MessageClient` to proxy network requests through the attached phone and save watch battery life. A standalone watch app makes its own network calls, because no phone proxy exists.

## 🧪 Verification

- [ ] **Build**: Run `./gradlew assembleDebug` to confirm the Wear OS module compiles.
- [ ] **Rotary input**: On a Wear OS emulator (Android Studio: Tools > Device Manager), use the rotary input control in Extended Controls to confirm every scrollable list responds to the crown.
- [ ] **Network path**: Use the Network Inspector (View > Tool Windows > App Inspection) to confirm the watch does not make its own network calls where the phone proxy is expected.
- [ ] **Battery**: Profile the watch app with the Android Studio Profiler (View > Tool Windows > Profiler) to check for background activity.

## 🔗 Related Resources

- [Jetpack Compose Skill](../android-jetpack-compose/SKILL.md)
- [Background Execution Skill](../android-background-execution/SKILL.md)
- [Compose UI Testing Skill](../android-compose-ui-testing/SKILL.md)
