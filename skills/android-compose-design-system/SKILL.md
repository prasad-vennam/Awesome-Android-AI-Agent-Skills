---
name: android-compose-design-system
description: "Use when auditing or refactoring Jetpack Compose screens to replace hardcoded colors, dp and sp values, shapes, fonts, and strings with centralized design-system tokens and reusable components."
category: ui-ux
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@android-compose-design-system"
    - "hardcoded-values"
    - "token-refactor"
    - "design-token-audit"
---

# Android Compose Design Token Enforcement 🎨

Make sure Compose screens consume centralized design-system tokens and components instead of defining their own visual values.

This skill audits and refactors screens and components. For other work, use:
- Building the theme itself (`Theme.kt`, `Color.kt`, dynamic color, XML bridge): [Design System (M3)](../android-design-system-m3/SKILL.md)
- General composable patterns (state hoisting, slots, performance): [Jetpack Compose](../android-jetpack-compose/SKILL.md)
- Translating Figma, Sketch, or XD specs: [Design to Code](../android-design-to-code/SKILL.md)

## ⚡ When to Use

- **Refactoring**: A screen has hardcoded `.dp`, `.sp`, colors, font values, or shapes.
- **Code review**: A Compose change introduces visual literals.
- **New visual requirement**: No existing token fits, so the token set needs extending first.
- **Extraction**: Repeated UI should become a design-system component.

## 🏗️ Core Rules

### 1. Token Locations

Keep non-theme tokens in the `theme` package. Adapt the layout to the project's existing structure rather than creating a second theme system.

```
core/
└── design/
    └── theme/
        ├── Spacing.kt
        ├── Dimensions.kt
        ├── Radius.kt
        ├── Elevation.kt
        ├── Opacity.kt
        ├── IconSize.kt
        └── ComponentTokens.kt
```

Color, typography, and shape tokens live in the Material 3 theme files (`Color.kt`, `Type.kt`, `Shapes.kt`). See the M3 skill.

### 2. Token Groups

The M3 skill covers color, typography, and shapes. This skill adds the groups M3 doesn't define:

- **Spacing**: A named scale such as `AppSpacing.medium`.
- **Dimensions**: Minimum touch targets, standard heights, and widths.
- **Radius and elevation**: Named levels instead of raw values.
- **Opacity**: Disabled, subtle, medium, and prominent.
- **Icon sizes**: Small, medium, large, and extra-large.
- **Component tokens**: Button heights, card padding, text-field dimensions, dialog shapes.

Prefer semantic names over numeric ones.

### 3. Zero Hardcoded Design Values

Screens and components must not contain design literals.

- **Anti-pattern**:

  ```kotlin
  Text(
      text = "Welcome",
      fontSize = 16.sp,
      color = Color(0xFF000000)
  )

  Card(shape = RoundedCornerShape(16.dp)) { /* ... */ }

  Column(modifier = Modifier.padding(16.dp))
  ```

- **Correct**:

  ```kotlin
  Text(
      text = stringResource(R.string.welcome),
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface
  )

  Card(shape = MaterialTheme.shapes.medium) { /* ... */ }

  Column(modifier = Modifier.padding(AppSpacing.medium))
  ```

This covers:
- Colors and color literals
- `.dp` and `.sp` values
- `RoundedCornerShape` and corner radii
- Font families, font weights, and text sizes
- Elevation and shadows
- Border widths
- Icon and component dimensions
- Animation durations that represent design-system behavior

When a design file gives a value, map it to an existing token first. Add a new token only if none fits.

### 4. Fonts

- Store custom font files in Android resources.
- Define font families and weights in one place.
- Screens reference text styles. They never set font sizes or weights directly.

### 5. Reusable Components

Extract repeated styling into components that consume tokens, for example:

- `PrimaryButton`, `SecondaryButton`, `OutlinedButton`
- `AppTextField`, `AppCard`, `AppTopBar`
- `AppDialog`, `AppBottomSheet`
- `LoadingIndicator`, `EmptyState`, `ErrorState`
- `AppDivider`

Components must not duplicate styling logic that already exists in another component.

### 6. Strings, Icons, and Images

- Every user-facing string and content description comes from `strings.xml` via `stringResource()`. For plurals, translations, and per-app language, see [Localization](../android-localization-per-app-language/SKILL.md).
- Icon sizes come from `IconSize` tokens, not inline `.dp` values.
- Image shapes, placeholders, and error states follow shared conventions. For loading and playback, see [Media and Image](../android-media-and-image-expert/SKILL.md).

### 7. Accessibility and Responsive Layouts

Token-specific checks only:
- Touch targets meet the minimum from `Dimensions`.
- Text containers don't use fixed heights, so text still fits when font scaling increases.

For full rules, see [Accessibility](../android-accessibility/SKILL.md) and [Adaptive Layouts](../android-adaptive-layouts/SKILL.md).

### 8. Architecture

- Token definitions don't depend on feature modules.
- Expose tokens through a shared design-system module, and avoid circular dependencies.
- Use `CompositionLocal` only for cross-cutting custom values.
- Keep existing tokens backward compatible when changing them.

## 🔄 Refactoring an Existing Screen

1. Inspect the existing theme and token files.
2. Identify hardcoded colors, dimensions, text styles, shapes, and strings.
3. Map each value to an existing token. Add a token only if none fits.
4. Refactor the screen to consume tokens.
5. Extract repeated patterns into components.
6. Keep business logic and UI behavior unchanged.
7. Check light and dark themes.
8. Check accessibility and responsive layouts.

Don't introduce visual regressions while refactoring.

## 🧪 Validation Checklist

- [ ] No hardcoded colors.
- [ ] No `.dp` or `.sp` literals in screen code.
- [ ] No hardcoded corner radii.
- [ ] No hardcoded font families, weights, or sizes.
- [ ] No hardcoded user-facing strings or content descriptions.
- [ ] No duplicated spacing, dimension, or typography definitions.
- [ ] Reusable components consume tokens.
- [ ] Light and dark themes both work.
- [ ] Font scaling and responsive layouts work.
- [ ] Business logic is unchanged.

## 🔗 Related Resources

- [Design System (M3)](../android-design-system-m3/SKILL.md)
- [Jetpack Compose](../android-jetpack-compose/SKILL.md)
- [Design to Code](../android-design-to-code/SKILL.md)
- [Accessibility](../android-accessibility/SKILL.md)
- [Adaptive Layouts](../android-adaptive-layouts/SKILL.md)
- [Localization](../android-localization-per-app-language/SKILL.md)
- [Media and Image](../android-media-and-image-expert/SKILL.md)

## 🧭 Final Principle

**Screens describe what to display. The design system defines how it looks.**

If a visual requirement can't be met with existing tokens, extend the design system first, then consume the new token in the UI.
