---
name: android-edge-to-edge-predictive-back
description: "Use when making a Jetpack Compose app draw edge-to-edge with correct window insets, or when adding predictive back gesture support and back handling in Compose."
category: ui-ux
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@edge-to-edge"
    - "predictive-back"
    - "window-insets"
    - "enableEdgeToEdge"
    - "BackHandler"
---

# Android Edge-to-Edge and Predictive Back Excellence 📱

Patterns for two platform behaviors that break layouts and back navigation when ignored: content drawn behind system bars, and the predictive back gesture.

## ⚡ When to Use

- **Edge-to-edge**: Content hidden behind the status or navigation bar, or overlapped by the keyboard.
- **Insets**: Adding padding for system bars, cutouts, and the IME.
- **System bar icons**: Status bar or navigation bar icons that are unreadable on the background.
- **Predictive back**: Adding the back gesture preview animation, or migrating from `onBackPressed`.

## 🏗️ Core Rules / Pillars

### 1. Enable Edge-to-Edge

- **Pattern**: Call `enableEdgeToEdge()` in `onCreate` before `setContent`. It is part of `androidx.activity`.
- **Anti-Pattern**: NEVER set `window.statusBarColor` or `navigationBarColor` to fake edge-to-edge. It is deprecated behavior and breaks on newer Android versions.
- **Implementation**:
  ```kotlin
  class MainActivity : ComponentActivity() {
      override fun onCreate(savedInstanceState: Bundle?) {
          super.onCreate(savedInstanceState)
          enableEdgeToEdge()
          setContent { MyApp() }
      }
  }
  ```
- **Rule**: Apps targeting Android 15 (API 35) and later display edge-to-edge by default. Plan layouts for it from the start. Check the Android 16 behavior changes for the current opt-out rules.

### 2. Insets: Pad the Content, Not the Background

- **Pattern**: Let backgrounds draw under the bars. Pad the content so it isn't covered. Material 3 `Scaffold` passes `innerPadding` for this, so apply it to the root content.
- **Anti-Pattern**: NEVER add a fixed `statusBarHeight` dimension. The height varies with cutouts and display modes.
- **Implementation**:
  ```kotlin
  Scaffold(
      modifier = Modifier.fillMaxSize(),
  ) { innerPadding ->
      LazyColumn(
          contentPadding = innerPadding,
          modifier = Modifier.fillMaxSize(),
      ) { /* items */ }
  }
  ```
- **Custom layouts**: Use `Modifier.windowInsetsPadding(WindowInsets.safeDrawing)` for the root, `WindowInsets.navigationBars` for bottom bars, and `Modifier.imePadding()` for text fields near the keyboard.
- **Guiderail**: Consume insets once. If a parent pads for the status bar, a child padding for it again doubles the gap. Use `Modifier.consumeWindowInsets(...)` where nested layouts apply insets.

### 3. System Bar Icon Style

- **Pattern**: Pass a `SystemBarStyle` to `enableEdgeToEdge` so icons match the background. Use `SystemBarStyle.dark(...)` for dark backgrounds, `SystemBarStyle.light(...)` for light ones, or `SystemBarStyle.auto(...)` to follow the theme.
- **Anti-Pattern**: NEVER hardcode light icons on a light background. Test both themes.
- **Implementation**:
  ```kotlin
  enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.auto(
          lightScrim = Color.TRANSPARENT,
          darkScrim = Color.TRANSPARENT,
      ),
  )
  ```

### 4. Predictive Back: Enable It in the Manifest

- **Pattern**: Set `android:enableOnBackInvokedCallback="true"` on the `<application>` or `<activity>` element. On Android 15, the system back animations appear only for apps that opt in with this flag. On Android 16, they are enabled by default for apps targeting API 36, and `false` opts out.
- **Anti-Pattern**: NEVER call `finish()` from inside a back callback when your navigation state should decide what happens. Let the navigation layer pop the back stack.

### 5. Back Handling in Compose

- **Pattern**: Use `BackHandler(enabled = ...)` for simple "intercept back" logic, such as closing a bottom sheet. Use `PredictiveBackHandler` when the UI should animate with the gesture progress.
- **Anti-Pattern**: NEVER override `onBackPressed()`. It is deprecated. Register an `OnBackPressedCallback` through `onBackPressedDispatcher` or use the Compose helpers.
- **Implementation**:
  ```kotlin
  var showSheet by remember { mutableStateOf(false) }

  BackHandler(enabled = showSheet) { showSheet = false }

  PredictiveBackHandler(enabled = showDetail) { progress: Flow<BackEventCompat> ->
      try {
          progress.collect { event -> detailScale = 1f - event.progress * 0.1f }
          showDetail = false // gesture committed
      } catch (e: CancellationException) {
          detailScale = 1f // gesture cancelled, restore the UI
      }
  }
  ```
- **Guiderail**: Use the same pattern in the navigation layer. If you use Navigation 3 or the `navigation-event` library, route back events through them rather than mixing handlers. `navigation-event` requires `compileSdk` 36 or higher. In Compose, use `NavigationBackHandler` as the entry point.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `enableEdgeToEdge()` must be called before `setContent`. Calling it after has no effect on the first frame.
- **Trap**: `BackHandler` in `androidx.activity.compose` is not the same as the `BackHandler` in some older libraries. Check the import.
- **Trap**: `PredictiveBackHandler` is marked experimental in some `androidx.activity` versions. Check the API status for your version before shipping, and opt in explicitly.
- **Trap**: `WindowInsets.safeDrawing` includes the IME (keyboard) insets. A `Scaffold(contentWindowInsets = WindowInsets.safeDrawing)` covers the keyboard, so adding `imePadding()` on top of it doubles the padding. Add `imePadding()` only to an element the parent insets don't cover.
- **Trap**: `Modifier.systemBarsPadding()` and `Modifier.windowInsetsPadding(WindowInsets.systemBars)` do the same job. Pick one style and use it across the project.

## 🧪 Verification

- Test on a device or emulator running Android 15 or later, with 3-button and gesture navigation.
- Swipe in from each edge with a bottom sheet, dialog, and nested screen open. Check that the back animation runs and that the right screen closes.
- Rotate the device, open the keyboard in a form, and confirm nothing is covered.

## 🔗 Related Resources

- [Edge-to-edge guide](https://developer.android.com/develop/ui/compose/layouts/insets)
- [Predictive back guide](https://developer.android.com/guide/navigation/predictive-back)
- [Jetpack Compose Skill](../android-jetpack-compose/SKILL.md)
- [Navigation Expert Skill](../android-navigation-expert/SKILL.md)
