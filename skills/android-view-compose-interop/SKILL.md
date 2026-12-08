---
name: android-view-compose-interop
description: "Use when mixing Android Views and Jetpack Compose: hosting Compose in a View or Fragment with ComposeView, hosting a View in Compose with AndroidView or AndroidViewBinding, embedding a Fragment with AndroidFragment, and bridging framework state such as Context, Configuration, and broadcast receivers into Compose."
category: ui-ux
risk: low
source: community
date_added: "2026-12-08"
metadata:
  triggers:
    - "@interop"
    - "compose-view"
    - "android-view"
    - "android-view-binding"
    - "android-fragment"
    - "view-composition-strategy"
    - "tools-composable-name"
---

# Android View and Compose Interop 🧩

Many apps run Views and Compose side by side for a long time. Interop is safe when each side owns its own lifecycle: a View owns its window and its Fragment, and a composition owns its own state. Most bugs come from crossing that boundary without cleaning up.

For Compose screen rules, see the [Jetpack Compose skill](../android-jetpack-compose/SKILL.md). For a WebView inside Compose, see the [WebView skill](../android-webview/SKILL.md).

## ⚡ When to Use

- **Adding Compose to Views**: Putting a new Compose widget into an existing Activity, Fragment, or XML layout.
- **Adding Views to Compose**: Hosting a legacy View, such as a player or a map, in a Compose screen.
- **Incremental Migration**: Moving one screen at a time away from XML.
- **Framework Values**: Reading `Context`, `Configuration`, or a broadcast inside Compose.
- **Tooling**: Previewing a composable from an XML layout.

## 🏗️ Core Rules / Pillars

### 1. Host Compose in a View with ComposeView

- **Pattern**: Create a `ComposeView`, or add one to the layout, and call `setContent { }` on it.
- **Pattern**: In a Fragment, set `ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed`. The composition is then disposed with the Fragment's view, not with the window.
- **Anti-Pattern**: Do not use `DisposeOnDetachedFromWindow`. It is superseded.
- **Implementation**:
  ```kotlin
  class ProfileFragment : Fragment() {
      override fun onCreateView(
          inflater: LayoutInflater,
          container: ViewGroup?,
          savedInstanceState: Bundle?,
      ): View = ComposeView(requireContext()).apply {
          setViewCompositionStrategy(
              ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed,
          )
          setContent {
              ProfileScreen()
          }
      }
  }
  ```
- **Guiderail**: The default strategy, `DisposeOnDetachedFromWindowOrReleasedFromPool`, is correct for Activities and plain Views. Use `DisposeOnLifecycleDestroyed(lifecycle)` when you need to tie the composition to a specific lifecycle.

### 2. Host a View in Compose with AndroidView

- **Pattern**: Create the View in `factory`, which runs once. Apply state changes in `update`, which runs on recomposition. Release resources in `onRelease`.
- **Implementation**:
  ```kotlin
  @Composable
  fun LegacyPlayer(player: Player, modifier: Modifier = Modifier) {
      AndroidView(
          modifier = modifier,
          factory = { context -> PlayerView(context) },
          update = { playerView -> playerView.player = player },
          onRelease = { playerView -> playerView.player = null },
      )
  }
  ```
- **Guiderail**: Add `onReset` when the View sits inside a lazy list. Compose 1.4.0-rc01 and later can then reuse the View for a different item, and `onReset` clears the View's state before reuse.
- **Guiderail**: Keep `update` cheap. It runs on every recomposition where its inputs change, so do not do I/O or heavy work there.
- **Anti-Pattern**: Do not create the View inside `remember { }` in the composable body. That bypasses `factory`, and the View never gets its lifecycle callbacks.

### 3. Use AndroidViewBinding for XML Layouts

- **Pattern**: Use `AndroidViewBinding(ExampleLayoutBinding::inflate)` to inflate a layout and read its views in the trailing `update` lambda.
- **Dependency**: `androidx.compose.ui:ui-viewbinding`. The module must also enable `viewBinding = true` in `buildFeatures`.
- **Implementation**:
  ```kotlin
  @Composable
  fun ExampleBlock() {
      AndroidViewBinding(ExampleLayoutBinding::inflate) {
          // Illustrative: "title" must be an id in example_layout.xml.
          title.text = "Hello from XML"
      }
  }
  ```

### 4. Embed a Fragment with AndroidFragment

- **Dependency**: `androidx.fragment:fragment-compose`.
- **Pattern**: Use `AndroidFragment<MyFragment>(modifier, arguments = bundle)` to host an existing Fragment inside Compose. From Fragment 1.9.0, pass `maxLifecycle` to limit how far the Fragment's lifecycle moves.
- **Guiderail**: Write new screens in Compose. Use `AndroidFragment` only to keep an existing Fragment working.

### 5. Bring Framework Values into Compose

- **Pattern**: Read `LocalContext`, `LocalConfiguration`, and `LocalView` inside a composable. Do not pass them down through every parameter.
- **Pattern**: Register a system broadcast in `DisposableEffect`, unregister it in `onDispose`, and wrap the lambda in `rememberUpdatedState`. The receiver then sees the latest lambda without registering again.
- **Implementation**:
  ```kotlin
  @Composable
  fun BatteryLevel(onLevelChanged: (Int) -> Unit) {
      val currentOnLevelChanged by rememberUpdatedState(onLevelChanged)
      val context = LocalContext.current

      DisposableEffect(context) {
          val receiver = object : BroadcastReceiver() {
              override fun onReceive(context: Context, intent: Intent) {
                  currentOnLevelChanged(intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1))
              }
          }
          ContextCompat.registerReceiver(
              context,
              receiver,
              IntentFilter(Intent.ACTION_BATTERY_CHANGED),
              ContextCompat.RECEIVER_NOT_EXPORTED,
          )
          onDispose { context.unregisterReceiver(receiver) }
      }
  }
  ```
- **Guiderail**: Compose recomposes on configuration changes. Read `LocalConfiguration.current` instead of adding a view-level `onConfigurationChanged` handler.

### 6. Preview Composables in XML Layouts

- **Pattern**: Set `tools:composableName` on a `ComposeView` in an XML layout. The Layout Editor then renders that composable.
- **Guiderail**: The value is the fully qualified name of a composable with no required parameters, such as `com.example.ui.ProfileScreenPreview`.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `ComposeView` needs a `ViewTreeLifecycleOwner` and a `ViewTreeSavedStateRegistryOwner`. Activities and Fragments set them. A `ComposeView` in a custom container that does not can crash when it attaches.
- **Trap**: `DisposeOnDetachedFromWindow` is superseded. Do not generate it for new code.
- **Trap**: Do not create a View inside `remember { }` in a composable. Use `AndroidView` so the View gets its `factory`, `update`, and `onRelease` calls.
- **Trap**: `AndroidViewBinding` needs `viewBinding = true` and the `ui-viewbinding` artifact. Without both, the binding class does not compile.
- **Trap**: `AndroidFragment` embeds one Fragment in Compose. It is not a composable version of `FragmentContainerView`.
- **Trap**: A broadcast receiver registered without `unregisterReceiver` in `onDispose` keeps running after the composable leaves. Pair every registration with an unregister.
- **Trap**: Without `rememberUpdatedState`, a receiver that captures a lambda sees the lambda from the first composition only.

## 🧪 Verification

- **Build**: `./gradlew :app:assembleDebug` succeeds with `viewBinding = true` set when `AndroidViewBinding` is used.
- **Fragment**: Open the screen with a `ComposeView`, navigate away, and come back. Confirm the state is kept and there is no crash.
- **Rotation**: Rotate the device with a View inside `AndroidView`. Confirm the View keeps its state.
- **Lazy List**: Scroll a list that contains `AndroidView` quickly. With `onReset` set, the View count stays flat.
- **Broadcast**: Leave the composable and confirm the receiver is gone with `adb shell dumpsys activity broadcasts`.
- **Preview**: Open the XML layout in Android Studio and confirm the `tools:composableName` preview renders.

## 🔗 Related Resources

- [Interoperability APIs](https://developer.android.com/develop/ui/compose/migrate/interoperability-apis)
- [Jetpack Compose Skill](../android-jetpack-compose/SKILL.md)
- [WebView Skill](../android-webview/SKILL.md)
