---
name: android-xr-jetpack-compose
description: "Use when building Android XR headset apps with the Jetpack XR SDK and Jetpack Compose for XR, including spatial panels, subspace layouts, spatial input, and XR permissions. Display glasses are out of scope."
category: hardware-form-factors
risk: medium
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@android-xr"
    - "jetpack-xr"
    - "compose-for-xr"
    - "spatial-panel"
    - "subspace"
---

# Android XR with Jetpack Compose Excellence 🥽

Patterns for Android XR headset apps. Start from the 2D Compose UI you already have, place it in a spatial panel, and add spatial layout only where it helps the user. The API surface is newer than the other form factors, so check every name against the current Jetpack XR release.

## ⚡ When to Use

- **New XR app**: Building a headset app with Compose for XR.
- **Porting**: Moving a phone or tablet Compose UI into a spatial panel.
- **Spatial layout**: Arranging panels or 3D content in the user's space.
- **Input and comfort**: Handling gaze, pinch, and hand input, and keeping the experience comfortable.

Display glasses with the Glimmer toolkit are a different product. Use the `display-glasses-with-jetpack-compose-glimmer` skill for them.

## 🏗️ Core Rules / Pillars

### 1. Dependencies

- **Dependency**: Add the Jetpack XR artifacts from the current Jetpack XR docs. The usual set is Compose for XR, SceneCore for spatial objects, and Runtime for the session. Pin versions in your version catalog, because preview releases change names.
- **Guiderail**: Use the Android XR emulator in Android Studio for development. Test on a headset before you ship.

### 2. Start with a Spatial Panel

- **Pattern**: Wrap the existing 2D UI in a `SpatialPanel` inside `Subspace { }`. Give the panel a size with `SubspaceModifier`, not with phone `Modifier` sizes.
- **Anti-Pattern**: NEVER assume `Modifier.width(400.dp)` creates a spatial panel. Spatial layout uses `SubspaceModifier` from Compose for XR.
- **Implementation**:
  ```kotlin
  setContent {
      Subspace {
          SpatialPanel(SubspaceModifier.width(960.dp).height(640.dp)) {
              MyApp()
          }
      }
  }
  ```
- **Guiderail**: Material 3 components work inside a panel. Confirm the panel's size and layout on the emulator, since the panel isn't a phone screen.

### 3. Spatial Layout

- **Pattern**: Arrange several panels with spatial row and column layouts, or attach secondary UI to a panel with an orbiter. Keep the primary content in front of the user at a comfortable distance.
- **Anti-Pattern**: NEVER place content that follows the user's head unless the feature needs it. Head-locked UI causes discomfort fast.
- **Guiderail**: Put the most important panel at the user's eye level and in the center of the field of view.

### 4. Input: Gaze, Pinch, and Hands

- **Pattern**: Design for pinch and gaze selection. Make every interactive element large enough to target, and show a clear pressed and hover state.
- **Anti-Pattern**: NEVER make hover the only way to reveal an action. Users on a headset can't hover over everything.
- **Guiderail**: Keep text input to a minimum, and offer voice or a visible keyboard panel as the alternative.

### 5. Permissions and Session Lifecycle

- **Pattern**: Declare and request the permissions for the features you use, such as hand tracking or scene understanding, at the point of use. Handle the session's lifecycle with the Activity so spatial content is created and released with it.
- **Anti-Pattern**: NEVER request a spatial permission at app launch if the feature isn't used there. Explain the permission first, like any other permission.

### 6. Comfort

- **Pattern**: Keep motion smooth and predictable. Fade transitions instead of cutting, and avoid moving the user's camera unless they start it.
- **Anti-Pattern**: NEVER take control of the user's viewpoint. NEVER add motion that the user didn't trigger.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Jetpack XR APIs change between preview releases. Check the names against the release you pin, not against a blog post.
- **Trap**: `SpatialPanel`, `Subspace`, and `SubspaceModifier` come from Compose for XR, not from `androidx.compose.ui`. Check the import.
- **Trap**: Display glasses (Glimmer) and headsets (Compose for XR) have different layouts and input models. Don't reuse one's components for the other.
- **Trap**: Android XR apps can run as 2D apps in Home Space. Don't assume a full spatial experience is required unless the product needs one.

## 🧪 Verification

- Run on the Android XR emulator. Check the Home Space panel and any Full Space content.
- Check each panel's size, the eye-level placement, and that no content moves with the head by accident.
- Check pinch and gaze selection on every interactive element.
- Repeat on a headset before release.

## 🔗 Related Resources

- [Jetpack XR overview](https://developer.android.com/develop/xr)
- [Compose for XR](https://developer.android.com/develop/xr/jetpack-xr-sdk)
- [Jetpack Compose Skill](../android-jetpack-compose/SKILL.md)
- [Adaptive Layouts Skill](../android-adaptive-layouts/SKILL.md)
- [Design System M3 Skill](../android-design-system-m3/SKILL.md)
