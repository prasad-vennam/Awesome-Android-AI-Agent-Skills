---
name: android-navigation-3
description: "Use when building Android navigation with Jetpack Navigation 3 (androidx.navigation3): NavKey routes, the back stack as state, entry providers, NavDisplay, and migrating from Navigation Compose. Pre-release library; check the version before you use it."
category: architecture
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@navigation-3"
    - "navigation3"
    - "nav-display"
    - "nav-key"
    - "entry-provider"
    - "back-stack-state"
---

# Android Navigation 3 🧭

Navigation 3 treats the back stack as an ordinary Compose state list that you own. You add and remove keys from it, and `NavDisplay` shows the top of the list. There is no `NavController`. Navigation 3 is a pre-release library, and its API changes between alpha releases. This skill covers the verified API surface, and marks what is not verified.

For the stable Navigation Compose library, see the [Navigation Expert skill](../android-navigation-expert/SKILL.md).

## ⚡ When to Use

- **New Navigation**: Starting a Compose app that needs a type-safe back stack.
- **Migration**: Moving from `NavHost` and `NavController` to Navigation 3.
- **Adaptive Layouts**: Showing list-detail or two-pane scenes on large screens with `SceneStrategy`.
- **Dialogs and Overlays**: Showing a dialog as a scene on top of the current screen.
- **Back Stack State**: Saving and restoring the stack across process death.

## 🏗️ Core Rules / Pillars

### 1. Dependencies (Pre-Release)

- **Dependency**: Use the version your catalog pins. This skill was checked against `1.3.0-alpha06`.
  - `androidx.navigation3:navigation3-runtime:1.3.0-alpha06`
  - `androidx.navigation3:navigation3-ui:1.3.0-alpha06`
- **Guiderail**: Pre-release versions can change names and signatures between releases. Read the release notes before you upgrade, and expect to update call sites.
- **Guiderail**: Add the `kotlinx.serialization` plugin. Routes are serializable, and that is what lets the back stack survive process death.

### 2. Routes Are `NavKey` Objects

- **Pattern**: Define each destination as a `@Serializable` object or data class that implements `NavKey`. A key carries the arguments for its screen.
- **Anti-Pattern**: Do not pass a `NavController` or a `ViewModel` inside a key. Keys are data, and screens get their dependencies another way.
- **Implementation**:
  ```kotlin
  @Serializable
  data object TaskList : NavKey

  @Serializable
  data class TaskDetail(val taskId: String) : NavKey
  ```

### 3. The Back Stack Is State

- **Pattern**: Create the stack with `rememberNavBackStack(...)`. It is saved and restored with the Activity, using the keys' serializers.
- **Pattern**: Navigate by changing the list. Add a key to go forward. Remove the last key to go back.
- **Implementation**:
  ```kotlin
  @Composable
  fun AppNavigation() {
      val backStack = rememberNavBackStack(TaskList)

      NavDisplay(
          backStack = backStack,
          onBack = { backStack.removeAt(backStack.lastIndex) },
          entryProvider = entryProvider {
              entry<TaskList> {
                  TaskListRoute(onTaskClick = { id -> backStack.add(TaskDetail(id)) })
              }
              entry<TaskDetail> { key ->
                  TaskDetailRoute(taskId = key.taskId)
              }
          },
      )
  }
  ```
- **Guiderail**: Remove the last key in `onBack`. If you leave `onBack` empty, the system back gesture does nothing.

### 4. Entry Providers

- **Pattern**: Map each key type to a composable with `entryProvider { }`. Keep the route composables small, and pass them only what they need.
- **Pattern**: Give `entryProvider` a fallback for unknown keys, so an unhandled key fails loudly during development.
- **Guiderail**: Put ViewModel creation inside the entry, with `hiltViewModel()` for Hilt apps. See the [Hilt skill](../android-dependency-injection-hilt/SKILL.md).

### 5. Scenes and Adaptive Layouts

- **Pattern**: Use `SceneStrategy` to decide how keys display. `SinglePaneSceneStrategy` shows one entry. `DialogSceneStrategy` shows an entry as a dialog over the previous one.
- **Guiderail**: Add a list-detail or two-pane strategy for large screens. Use `WindowAdaptiveInfo` and `calculatePaneScaffoldDirective()` to choose the layout. See the [Adaptive Layouts skill](../android-adaptive-layouts/SKILL.md).

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Navigation 3 has no `NavController`. Do not call `navController.navigate(...)`. Change the back stack list instead.
- **Trap**: Navigation 3 keys must be serializable. A key that holds a non-serializable object fails when the stack is saved.
- **Trap**: Do not copy Navigation Compose `NavHost` code into Navigation 3. The `NavHost`, `composable<Route>()`, and `navArgument` APIs do not exist there.
- **Trap**: The API is pre-release. A `1.3.0-alpha06` sample can break in the next alpha. Do not present it as stable.
- **Trap**: The reified `entry<T> { }` shorthand and the named parameters of `NavDisplay` are not verified against the release. Check the signature in your IDE before you copy the sample.
- **Trap**: `rememberNavBackStack` takes `NavKey` values. A `String` or `Int` route does not compile.

## 🧪 Verification

- **Build**: `./gradlew :app:assembleDebug` succeeds with the pinned alpha version.
- **Back**: Press the system back gesture on each screen. The app should go back one key at a time, and exit from the start key.
- **Restore**: Background the app and kill the process (`adb shell am kill <package>`). Reopen it and confirm the stack is restored.
- **Adaptive**: Test on a tablet or a resized window if you use a list-detail strategy.

## 🔗 Related Resources

- [Navigation 3 documentation](https://developer.android.com/guide/navigation/navigation-3)
- [Navigation Expert Skill](../android-navigation-expert/SKILL.md)
- [Hilt Skill](../android-dependency-injection-hilt/SKILL.md)
- [Adaptive Layouts Skill](../android-adaptive-layouts/SKILL.md)
