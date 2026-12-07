---
name: android-compose-ui-testing
description: "Use when writing or fixing Jetpack Compose UI tests with ComposeTestRule, including finders, semantics, test tags, synchronization, and Hilt-enabled instrumented tests."
category: testing
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@compose-ui-testing"
    - "compose-test-rule"
    - "testTag"
    - "semantics-testing"
    - "createComposeRule"
---

# Android Compose UI Testing Excellence 🧪

Patterns for testing Compose screens by what the user sees and does. Test stateless composables with plain parameters, and reach for semantics before test tags.

## ⚡ When to Use

- **New screen tests**: Verifying that a screen shows the right content for a given state.
- **Interaction tests**: Clicking, typing, and scrolling, then asserting the result.
- **Flaky tests**: Fixing waits, animations, or timing issues in Compose tests.
- **Hilt-enabled tests**: Running a full `Activity` with injected dependencies.

## 🏗️ Core Rules / Pillars

### 1. Test Stateless Composables

- **Pattern**: Split screens into a stateful route (ViewModel wiring) and a stateless content composable. Test the stateless one with plain data, so no ViewModel, DI, or Navigation is needed.
- **Anti-Pattern**: NEVER start a full `Activity` just to check that a button label renders.
- **Implementation**:
  ```kotlin
  class ItemListTest {
      @get:Rule val composeRule = createComposeRule()

      @Test
      fun showsEmptyState_whenNoItems() {
          composeRule.setContent {
              MyTheme { ItemListContent(items = emptyList(), onItemClick = {}) }
          }
          composeRule.onNodeWithText("No items yet").assertIsDisplayed()
      }
  }
  ```
- **Dependency**: `androidTest` uses `androidx.compose.ui:ui-test-junit4`. For JVM tests, `createComposeRule()` also works under Robolectric.

### 2. Finders: Prefer Semantics Over Test Tags

- **Pattern**: Find by text, content description, or role first. Use `Modifier.testTag` only when no semantic property identifies the node.
- **Anti-Pattern**: NEVER add `testTag` to every element by default. It couples tests to implementation and skips the accessibility check that semantics give you for free.
- **Implementation**:
  ```kotlin
  composeRule.onNodeWithContentDescription("Add item").performClick()
  composeRule.onNodeWithTag("price-label").assertTextEquals("$4.99")
  composeRule.onNode(hasText("Save") and hasClickAction()).performClick()
  ```
- **Guiderail**: For UiAutomator or cross-process tests, set `Modifier.semantics { testTagsAsResourceId = true }` on the root.

### 3. Actions and Assertions

- **Pattern**: Use `performClick()`, `performTextInput()`, `performScrollTo()`, and `performTouchInput { swipeUp() }`. Assert with `assertIsDisplayed()`, `assertExists()`, `assertIsEnabled()`, `assertIsSelected()`, and `assertTextEquals()`.
- **Anti-Pattern**: NEVER mix Espresso `onView` with Compose nodes in the same test. They don't share a semantics tree.
- **Guiderail**: Use `onAllNodesWithTag("row").assertCountEquals(3)` for lists, not index-based guesses.

### 4. Synchronization and Time

- **Pattern**: Compose waits for idle before each action and assertion, so most tests need no waits. For async work, use `composeRule.waitUntil(timeoutMillis) { ... }`.
- **Anti-Pattern**: NEVER use `Thread.sleep` or `delay()` in UI tests. They are flaky and slow.
- **Implementation**:
  ```kotlin
  composeRule.mainClock.autoAdvance = false
  composeRule.onNodeWithTag("fab").performClick()
  composeRule.mainClock.advanceTimeBy(300) // step through an animation deterministically
  composeRule.waitUntil(5_000) {
      composeRule.onAllNodesWithText("Loaded").fetchSemanticsNodes().isNotEmpty()
  }
  ```

### 5. Hilt and Activity Tests

- **Pattern**: Use `createAndroidComposeRule<MainActivity>()` for a real `Activity`. With Hilt, order `HiltAndroidRule` before the Compose rule in a `RuleChain`, and inject in `@Before`.
- **Anti-Pattern**: NEVER put business logic assertions in UI tests. Test ViewModels and use cases in unit tests.

### 6. Debugging Failing Tests

- **Pattern**: Print the semantics tree with `composeRule.onRoot().printToLog("UI")` when a finder fails.
- **Guiderail**: If a node is missing from the tree, check for `Modifier.clearAndSetSemantics` or `invisibleToUser`, which hide it from finders.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `composeRule.onNodeWithText(...)` matches merged semantics. If a parent uses `mergeDescendants = true`, the child text is not a separate node. Assert on the parent, or split the semantics.
- **Trap**: `assertIsDisplayed()` checks visibility on screen, not existence. Use `assertExists()` for nodes that may be scrolled off.
- **Trap**: `Modifier.testTag` values are visible to `ComposeTestRule` finders by default. UiAutomator only sees them as resource IDs when `testTagsAsResourceId` is set on the root.
- **Trap**: `createComposeRule()` does not create an `Activity`, so code that reads a real `Context` from the Activity may fail. Use `createAndroidComposeRule<T>()` when the test needs the real Activity.

## 🧪 Verification

- Run `./gradlew connectedDebugAndroidTest` for instrumented tests, or `./gradlew testDebugUnitTest` for Robolectric.
- Pair with `android-screenshot-testing` for visual regression, and with `android-unit-testing` for ViewModel logic.

## 🔗 Related Resources

- [Compose testing docs](https://developer.android.com/develop/ui/compose/testing)
- [Screenshot Testing Skill](../android-screenshot-testing/SKILL.md)
- [Unit Testing Skill](../android-unit-testing/SKILL.md)
