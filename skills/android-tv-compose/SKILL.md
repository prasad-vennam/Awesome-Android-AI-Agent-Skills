---
name: android-tv-compose
description: "Use when building an Android TV or Google TV app with Compose for TV (androidx.tv), including D-pad focus, remote navigation, TV-safe layouts, launcher setup, and moving a Leanback app to Compose."
category: hardware-form-factors
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@android-tv"
    - "android-tv"
    - "leanback"
    - "d-pad"
    - "tv-material"
---

# Android TV with Compose Excellence 📺

Patterns for TV apps, where the only input is a remote with a D-pad. Focus is the interaction model: every screen must have a visible focused item, a predictable path between items, and a place to return to.

## ⚡ When to Use

- **New TV app**: Building a TV screen or a whole TV app with Compose.
- **Focus bugs**: Focus lost after navigation, or the highlight not visible.
- **Layout**: Rows, carousels, and grids sized for a 10-foot screen.
- **Migration**: Replacing Leanback fragments and presenters with Compose. The `leanback-to-compose-tv-migration` skill covers the step-by-step workflow.

## 🏗️ Core Rules / Pillars

### 1. Declare the TV Surface

- **Pattern**: Mark the app as optional for touchscreen and Leanback so it can install on TV and phones, and add a launcher banner for TV.
- **Implementation**:
  ```xml
  <uses-feature android:name="android.software.leanback" android:required="false" />
  <uses-feature android:name="android.hardware.touchscreen" android:required="false" />

  <application android:banner="@drawable/tv_banner" ...>
      <activity android:name=".MainActivity" android:exported="true">
          <intent-filter>
              <action android:name="android.intent.action.MAIN" />
              <category android:name="android.intent.category.LAUNCHER" />
              <category android:name="android.intent.category.LEANBACK_LAUNCHER" />
          </intent-filter>
      </activity>
  </application>
  ```
- **Guiderail**: The TV banner is a 320x180 image. Without it, the launcher shows a generic tile.

### 2. Use TV Components for TV Screens

- **Dependency**: `androidx.tv:tv-material` for TV-styled `Card`, `Button`, `Surface`, `TabRow`, and `NavigationDrawer`. `androidx.tv:tv-foundation` provides the TV-specific focus behavior.
- **Anti-Pattern**: NEVER build TV screens from phone Material 3 components. They don't show the focus treatment a TV user relies on.
- **Implementation**:
  ```kotlin
  import androidx.tv.material3.Card
  import androidx.tv.material3.Text

  Card(onClick = { onItemClick(item.id) }) {
      Text(item.title)
  }
  ```

### 3. Focus Is the Interaction Model

- **Pattern**: Give the first item of each screen an initial focus. Put `Modifier.focusRestorer()` on rows and grids so focus returns to the last item when the user comes back. `focusRestorer()` is experimental, so opt in with `@OptIn(ExperimentalFocusRestorerApi::class)`.
- **Anti-Pattern**: NEVER rely on touch-only input such as swipe, long-press, or drag as the only way to act. NEVER remove the focus indicator to make the UI look cleaner.
- **Implementation**:
  ```kotlin
  val firstItem = remember { FocusRequester() }

  LaunchedEffect(Unit) { firstItem.requestFocus() }

  LazyRow(modifier = Modifier.focusRestorer()) {
      itemsIndexed(items) { index, item ->
          Card(
              onClick = { onItemClick(item.id) },
              modifier = if (index == 0) Modifier.focusRequester(firstItem) else Modifier,
          ) { Text(item.title) }
      }
  }
  ```
- **Guiderail**: Test the D-pad path through every screen. If a press goes nowhere, the focus graph has a gap.

### 4. Layout for the Couch

- **Pattern**: Keep content inside the TV safe area. Use the margins from the Android TV design guidance rather than phone edge padding, because TV overscan crops the edges.
- **Anti-Pattern**: NEVER put text or controls at the screen edge. NEVER use small text: viewers read from several meters away.
- **Guiderail**: Put navigation on the left or top, and keep each screen to a few rows so the D-pad path stays short.

### 5. Playback and Remote Control

- **Pattern**: Use Media3 for playback (see `android-media3-exoplayer`). Publish a `MediaSession` so the remote's play and pause buttons and the system media controls work.
- **Guiderail**: Pause or stop playback when the Activity leaves the foreground, unless the app is a media app that plays in the background.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `androidx.tv.material3` and `androidx.compose.material3` have components with the same names and different behavior. Check the import before you use one in a TV screen.
- **Trap**: `Modifier.clickable` on a non-focusable element never gets D-pad input. Use a TV component, or make the element focusable.
- **Trap**: `focusRestorer()` only works on a container that holds the focusable children. Putting it on a single item does nothing.
- **Trap**: A phone-only feature such as the camera or touch gestures can be missing on TV. Declare it with `required="false"` and check for it at runtime.

## 🧪 Verification

- Run on an Android TV or Google TV emulator. Move focus with the D-pad: `adb shell input keyevent KEYCODE_DPAD_DOWN`.
- Check that every screen has a focused item when it opens, and that Back returns focus to the item that was selected.
- Check the launcher tile for the banner.

## 🔗 Related Resources

- [Compose for TV](https://developer.android.com/training/tv/start/compose)
- [Android TV design guidelines](https://developer.android.com/design/ui/tv)
- [Adaptive Layouts Skill](../android-adaptive-layouts/SKILL.md)
- [Media3 ExoPlayer Skill](../android-media3-exoplayer/SKILL.md)
- [Compose UI Testing Skill](../android-compose-ui-testing/SKILL.md)
