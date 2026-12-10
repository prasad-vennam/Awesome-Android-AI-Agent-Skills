---
name: android-adaptive-layouts
description: "Use when supporting tablets, foldables, and different screen sizes in Android apps with Jetpack Compose."
category: ui-ux
risk: low
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@adaptive-layout"
    - "tablet-support"
    - "foldable-devices"
    - "window-size-class"
    - "canonical-layouts"
---

# Android Adaptive Layouts 📱💻💻

Professional strategies for building flexible, responsive Android applications that scale beautifully from phones to tablets and foldables.

## ⚡ When to Use
- **Multi-Device Support**: Designing a UI that works on all screen sizes.
- **Foldable Support**: Adapting layout based on hinge position (Tabletop mode).
- **Tablet Optimization**: Using extra screen space for "List-Detail" or complex dashboards.
- **ChromeOS Support**: Adapting for resizable desktop-style windows.
- **Dynamic Orientation**: Handling rotations without losing state.

## 🏗️ Core Rules / Pillars

### 1. Window Size Classes
- **Compact (Phone)**: 0-599dp width. Single column.
- **Medium (Small Tablet/Large Phone)**: 600-839dp width. Navigation rail or multi-pane.
- **Expanded (Large Tablet/Desktop)**: 840dp+ width. Fixed navigation drawer or complex dashboards.

### 2. Canonical Layouts (Google Standard)
- **List-Detail**: Compact shows the list, then navigates to the detail screen. Expanded shows the list and detail side by side (always visible).
- **Supporting Pane**: Expanded shows a central work area with a persistent tool or info pane beside it.
- **Feed/Grid**: Compact uses 1-2 columns. Expanded uses 4-6 columns with responsive grid margins.

### 3. Adaptive Layout Tools
- **`WindowSizeClass` (Material 3 Adaptive)**: Automatically categorizes the current window size. Read it from `currentWindowAdaptiveInfo()` (in `androidx.compose.material3.adaptive`, the `material3-adaptive` artifact) and use it to decide which UI to show.
- **`WindowAdaptiveInfo` + `calculatePaneScaffoldDirective()` (Foldable Support)**: `WindowAdaptiveInfo` combines the `WindowSizeClass` with the device posture (folding features and hinges). `calculatePaneScaffoldDirective(windowAdaptiveInfo, verticalHingePolicy)` returns the recommended pane layout for single-screen vs dual-screen/foldable devices. Both are `ExperimentalMaterial3AdaptiveApi`, so opt in explicitly.
  - **Rule**: Drive the pane count from the directive result, not from device type checks.

## 📐 Layout Execution Best Practices

- [ ] **Responsive Grid**: Use `FlowRow` and `FlowColumn` for wrapping content automatically.
- [ ] **Dynamic Margins**: Use larger horizontal margins (e.g., 24dp or 32dp) for wider screens.
- [ ] **Modal Bottom Sheets**: Replace phone-only `ModalBottomSheet` navigation with `NavigationSuiteScaffold`, which picks a bottom bar, navigation rail, or drawer from the window size class.
- [ ] **Fixed Content Width**: For text content, avoid full-screen width on tablets (Keep it between 400dp and 600dp for readability).

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Losing app state (navigation, scroll position, media playback) when the device is rotated, folded or unfolded, or resized. The file expects state to persist across these changes.
- **Trap**: Stretching text content to full screen width on tablets. Keep it between 400dp and 600dp.
- **Trap**: Keeping `ModalBottomSheet` as the navigation pattern on tablets. Use `NavigationSuiteScaffold` so the navigation component adapts to the window size.
- **Trap**: Assuming touch-only input. Check that the UI also works with a mouse, keyboard, or stylus.
- **Trap**: Ignoring ultra-wide or ultra-narrow (split-screen) windows.

## 🧪 Verification

- **`@PreviewScreenSizes`**: Use this annotation to see your UI on every standard device.
- **`@PreviewFontScales`**: Check how your responsive layout handles large accessibility fonts.
- **Physical Foldables**: If no device is available, use the "Foldable" emulator in Android Studio.

## 📜 Checklist for Adaptive Design

- [ ] **Touch Targets**: Ensure targets are easy to hit even when scaled up.
- [ ] **Continuity**: Does the app state persist when the device is unfolded or rotated?
- [ ] **Input Methods**: Is the UI easy to use with a mouse, keyboard, or stylus (not just touch)?
- [ ] **Aspect Ratios**: Does the UI handle ultra-wide or ultra-narrow (split-screen) windows?

## 🔗 Related Resources
- [Android Adaptive Layouts Guide](https://developer.android.com/guide/topics/ui/adaptive)
- [Canonical Layout Patterns](https://developer.android.com/guide/topics/ui/layout/canonical-layouts)
- [Window Size Classes Documentation](https://developer.android.com/guide/topics/ui/layout/window-size-classes)
