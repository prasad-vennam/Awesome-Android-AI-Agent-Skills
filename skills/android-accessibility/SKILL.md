---
name: android-accessibility
description: "Use when improving app accessibility, ensuring WCAG compliance, or fixing TalkBack navigation for Android."
category: accessibility
risk: low
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@accessibility"
    - "wcag-compliance"
    - "talkback-support"
    - "content-description"
    - "semantic-tags"
---

# Android Accessibility Excellence ♿🛡️

Standard practices for creating inclusive, easy-to-use Android applications that comply with WCAG 2.1+ standards.

## ⚡ When to Use
- **Accessibility Audit**: Reviewing current UI for screen reader issues.
- **Compose Semantics**: Customizing how UI elements are announced.
- **Contrast Ratios**: Ensuring text is readable for low-vision users.
- **Screen Reader Support**: Optimizing navigation with TalkBack.
- **Touch Target Sizes**: Ensuring buttons and links are easy to hit.

## 🏗️ Core Rules / Pillars

### 1. Perceivable
- **Pattern**: Users can perceive all info via sight, sound, or touch.

### 2. Operable
- **Pattern**: Users can interact with the app via various methods.

### 3. Understandable
- **Pattern**: UI and navigation are predictable.

### 4. Robust
- **Pattern**: Compatible with many assistive tools.

## 🛠️ Compose Semantics Essentials

### 1. `contentDescription`
- **Rule**: Every `Image`, `IconButton`, or clickable decorative icon MUST have a descriptive `contentDescription`.
- **Bad**: `contentDescription = "icon"` or `null` for meaningful icons.
- **Good**: `contentDescription = "Search for products"` or `contentDescription = null` for purely decorative items.

### 2. Semantic Properties
- Use `Modifier.semantics { ... }` for custom descriptions or element roles.
- Use `Modifier.clearAndSetSemantics { ... }` to hide complex child hierarchies from screen readers.

### 3. Merging Descendants
- For a list item, use `Modifier.semantics(mergeDescendants = true)` to announce the whole item at once.
  ```kotlin
  Row(modifier = Modifier.semantics(mergeDescendants = true).clickable { ... }) {
      Text("Order #123")
      Text("Status: Shipped")
  }
  ```

## 📐 Design Best Practices

- **Contrast**: Aim for 4.5:1 for normal text and 3:1 for large text.
- **Touch Targets**: Minimum size of **48dp x 48dp**.
- **Font scale**: Ensure layouts resize correctly for large font scales, the user's font size setting on Android (`@PreviewFontScales`). Size text in `sp` so it responds to the setting.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `contentDescription = "icon"` or `null` on a meaningful icon. Use a description of its purpose, such as "Search for products"; `null` is only for purely decorative items.
- **Trap**: Generic labels such as "Delete" on actionable items. State the purpose, such as "Delete Comment".
- **Trap**: Dynamic updates (e.g., "Added to cart") left unannounced. In Compose, use `Modifier.semantics { liveRegion = LiveRegionMode.Polite }`; in Views, call `View.announceForAccessibility(CharSequence)`.
- **Trap**: Touch targets smaller than **48dp x 48dp**.
- **Trap**: Text contrast below 4.5:1 for normal text or 3:1 for large text.
- **Trap**: Focus order that does not follow a logical left-to-right, top-to-bottom order.

## 🧪 Verification

- **Accessibility Scanner**: Use the Google app to automatically scan screens for common issues.
- **TalkBack**: Manually test with the screen reader enabled on a physical device.
- **Automated Scan**: Run the Accessibility Scanner app on the device to flag missing labels, touch-target, and contrast issues. Its checks use the Accessibility Test Framework, which the testing docs describe.
- **Android Lint**: The `ContentDescription` issue ("Missing `contentDescription` attribute on image") flags XML `ImageView` and `ImageButton` views that lack the attribute. This check was confirmed in the Lint `lint-checks` 32.6.0-alpha08 jar; I did not confirm a Lint check that covers Compose `Image` or `IconButton`.

## 🔎 Accessibility Audit Procedure

Run these steps for each screen, in order:

1. **Scan**: Run Accessibility Scanner on the screen and record each finding.
2. **TalkBack pass**: Turn on TalkBack and move through the screen by swiping. Each control should announce its purpose and state, in a logical order.
3. **Large font**: Set the font scale to the largest setting, and check that no text is clipped or overlapped.
4. **Contrast and targets**: Check text contrast and the size of every tappable target against the rules above.
5. **Record**: List each issue with its screen, element, and the rule it breaks.

A screen passes when the scanner reports no new findings and TalkBack can complete the screen's main task.

## 📜 Checklist for Developers

- [ ] **Descriptive Labels**: All actionable items state their purpose (e.g., "Delete Comment" vs "Delete").
- [ ] **State Announcements**: Use `liveRegion` (Compose) or `announceForAccessibility` (Views) for dynamic updates (e.g., "Added to cart").
- [ ] **Navigation Order**: Ensure focus moves in a logical left-to-right, top-to-bottom order.
- [ ] **Role Identification**: Mark elements as buttons, checkboxes, or headers.

## 🔗 Related Resources
- [Android Accessibility Help](https://developer.android.com/guide/topics/ui/accessibility)
- [Compose Accessibility Guide](https://developer.android.com/jetpack/compose/accessibility)
