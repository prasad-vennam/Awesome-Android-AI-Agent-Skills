---
name: android-jetpack-compose
description: "Use when creating, refactoring, or optimizing Android UI components using Jetpack Compose."
category: development
risk: low
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@jetpack-compose"
    - "compose-ui"
    - "build-screen"
    - "material-3"
    - "composable"
---

# Android Jetpack Compose Excellence 🎨

Expert guidance for building modern, high-performance Android UI with Jetpack Compose.

## ⚡ When to Use

- **New Feature UI**: Starting a new screen or custom component.
- **UI Refactoring**: Moving from XML to Compose or legacy Compose to modern patterns.
- **Theming**: Implementing Material 3, Dark Mode, or Custom Design Systems.
- **Performance Fixes**: Debugging recomposition issues or laggy lists.
- **Animations**: Adding smooth transitions and micro-interactions.

## 🏗️ Core Rules / Pillars

### 1. State Management (Hoisting)

- **Pattern**: Composables should be stateless where possible. Hoist state to the caller.
- **Anti-Pattern**: Local state in a reusable component, as below.
  ```kotlin
  @Composable
  fun SearchBar() {
      val text = remember { mutableStateOf("") } // Local state in reusable component
      TextField(value = text.value, onValueChange = { text.value = it })
  }
  ```
- **Implementation**:
  ```kotlin
  @Composable
  fun SearchBar(
      query: String,
      onQueryChange: (String) -> Unit
  ) {
      TextField(value = query, onValueChange = onQueryChange)
  }
  ```

### 2. Slot API Pattern

- **Pattern**: For complex components, use "Slots" (content parameters) to increase flexibility.
- **Implementation**:
  ```kotlin
  @Composable
  fun AppHeader(
      title: @Composable () -> Unit,
      actions: @Composable RowScope.() -> Unit = {}
  ) { ... }
  ```

### 3. Material 3 (M3)

- **Pattern**: Always prefer `androidx.compose.material3` components.
- **Guiderail**: Use `ColorScheme`, `Typography`, and `Shapes` from the theme.

## 🚀 Performance Checklist

- [ ] **Lambda Stability**: Method references (`::onAction`) or bound lambdas `(val -> action(val))` are safer for stability than capturing unstable variables.
- [ ] **derivedStateOf**: Use when a state depends on another state that changes frequently (e.g., scroll position).
- [ ] **remember(key)**: Correctly keying `remember` blocks to avoid stale data.
- [ ] **Lists**: Use `LazyColumn` / `LazyRow` and ALWAYS provide a `key` to `items`.

## 🎨 Animations

- `AnimatedVisibility`: For simple appear/disappear.
- `animateColorAsState`: For smooth color changes.
- `Transition`: For complex, multi-state animations.
- `Lottie`: Use `lottie-compose` for complex vector animations.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Do NOT keep state local in a reusable component. Hoist it to the caller with a value and an `onValueChange`-style callback.
- **Trap**: Do NOT capture unstable variables in lambdas. Use method references (`::onAction`) or bound lambdas instead.
- **Trap**: Do NOT use `remember` without the correct keys. It can return stale data.
- **Trap**: Do NOT omit `key` in `items` for `LazyColumn` / `LazyRow`.
- **Trap**: Do NOT hardcode colors, typography, or shapes. Use `ColorScheme`, `Typography`, and `Shapes` from the theme.

## 🧪 Verification

- **Previews**: Use `@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)` to check dark mode in the Android Studio preview pane.
- **Multi-device Previews**: Use `@PreviewScreenSizes` and `@PreviewFontScales` to check layouts across screen sizes and font scales.
- **UI Testing**: Use `createComposeRule()` and `onNodeWithTag()` in instrumented tests, run with `./gradlew connectedAndroidTest`.
- **Recomposition**: Use the Layout Inspector in Android Studio to check recomposition counts when debugging laggy UI.
- **Lists**: Review each `items(...)` call in `LazyColumn` / `LazyRow` to confirm a `key` is provided.

## 🔗 Related Resources

- [Google Official Compose Samples](https://github.com/android/nowinandroid)
- [Clean Architecture Skill](../android-clean-architecture/SKILL.md)
- [Motion and animations](../android-motion-animations/SKILL.md)
- [Design system with Material 3](../android-design-system-m3/SKILL.md)
- [Compose UI testing](../android-compose-ui-testing/SKILL.md)
- [Screenshot testing](../android-screenshot-testing/SKILL.md)
- [Performance audit](../android-performance-audit/SKILL.md)
