---
name: android-code-review-expert
description: "Use when performing a code review for Android pull requests, focusing on architecture, memory safety, and UI excellence."
category: quality
risk: low
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@code-review"
    - "review-pr"
    - "diff-analysis"
    - "security-check"
    - "performance-check"
---

# Android Code Review Excellence 🧐🛡️

A rigorous framework for AI agents and developers to perform high-quality, professional Android code reviews.

## ⚡ When to Use

- **PR Review**: Analyzing a Pull Request for logic, style, and regressions.
- **Pre-commit Audit**: Self-checking code before pushing.
- **Architectural Check**: Ensuring new features follow the established team patterns.
- **Security Audit**: Spotting sensitive data exposure or insecure networking.
- **Performance Audit**: Detecting potential memory leaks or UI jank.

## 🏗️ Core Rules / Pillars

### 1. Clean Architecture
- **Guiderail**: Is logic properly separated into Domain/Data/Presentation?

### 2. State Flow
- **Guiderail**: Does the ViewModel expose `StateFlow`? Is state properly hoisted?

### 3. Dependency Injection
- **Guiderail**: Are dependencies injected via Hilt/Koin?
- **Anti-Pattern**: No manual `new Class()` for dependencies.

### 4. Manifest Scaffolding
- **Guiderail**: Are required permissions (like `INTERNET` for Coil/Retrofit) actually defined? Is the `@HiltAndroidApp` class correctly designated in `AndroidManifest.xml` via `android:name`?

### 5. Type-Safe Navigation
- **Guiderail**: Is the app using Compose `NavHost` with Kotlin Serialization (type-safe routes) instead of anti-pattern manual state swapping?

### 6. Modularity
- **Guiderail**: Is the code placed in the correct module?

### 7. Recomposition
- **Guiderail**: Are there expensive calculations inside `@Composable`? Use `remember`.

### 8. Previews
- **Guiderail**: Does the new component have `@Preview` for light/dark mode and accessibility?

### 9. Stability
- **Guiderail**: Are the UI state models in the presentation layer marked `@Stable` or `@Immutable` where Compose reads them? Keep domain models free of Compose annotations.

### 10. Material 3
- **Guiderail**: Is the code using the theme's `MaterialTheme.colorScheme` instead of hardcoded hex values?

### 11. Theme Bridge
- **Guiderail**: If XML resources are used (e.g. `res/`), is the **Material Components XML Bridge** correctly set up in themes?

### 12. Error Handling
- **Guiderail**: Are network calls wrapped in `Result` or `try/catch` with proper UI feedback?

### 13. Coroutine Scopes
- **Pattern**: Use `viewModelScope` for ViewModels and `lifecycleScope` for Fragments/Activities.

### 14. Flow Lifecycle
- **Guiderail**: Is `collectAsStateWithLifecycle()` used instead of base `collectAsState()`? (Critical for avoiding resource leaks when the app goes into the background).

### 15. Room TypeConverters
- **Guiderail**: If caching domain models with complex definitions (e.g. `LocalDateTime`, `List<String>`), did you verify a `@TypeConverter` is written and registered on the Database? ROOM WILL CRASH without this.

### 16. Memory Leaks
- **Guiderail**: Are there references to `Context` held in long-lived objects?

### 17. Lazy Lists
- **Guiderail**: Are `key` parameters provided for `items()` in `LazyColumn`/`LazyRow`?

### 18. Heavy Work
- **Guiderail**: Is heavy computation moved to `Dispatchers.Default`?

### 19. Sensitive Data
- **Anti-Pattern**: Ensure NO passwords, keys, or PII are logged or stored in plain text.

### 20. Networking
- **Guiderail**: Is all communication over HTTPS?
- **Anti-Pattern**: No cleartextTraffic allowed.

### 21. Permissions
- **Guiderail**: Is the app requesting minimum necessary permissions?

## 📜 Reviewer Best Practices

- **The "Why", Not Just the "What"**: Explain the reasoning behind a request (e.g., "Use `remember` here to prevent re-calculating on every frame").
- **Prioritize**: Distinguish between "Critical" (security, crashes) and "Nitpick" (formatting, naming).
- **Compliment**: Acknowledge good code, elegant solutions, and clear documentation.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Base `collectAsState()` in Compose UI. Use `collectAsStateWithLifecycle()`; the base version keeps collecting in the background and wastes resources.
- **Trap**: Manual `new Class()` construction of dependencies. Dependencies must come from Hilt/Koin.
- **Trap**: Manual state swapping for navigation. Use Compose `NavHost` with Kotlin Serialization (type-safe routes).
- **Trap**: Caching domain models with complex types (e.g., `LocalDateTime`, `List<String>`) without a `@TypeConverter` registered on the Database. Room will crash.
- **Trap**: Hardcoded hex colors in Compose. Use the theme's `MaterialTheme.colorScheme`.
- **Trap**: Holding `Context` references in long-lived objects (memory leak).
- **Trap**: `items()` in `LazyColumn`/`LazyRow` without `key` parameters.
- **Trap**: Logging or storing passwords, keys, or PII in plain text, or allowing `cleartextTraffic`.

## 🧪 Verification

### Check Lint

  ```bash
  ./gradlew lintDebug
  ```

### Check Style

  ```bash
  ./gradlew ktlintCheck
  ```

### Run Logic Tests

  ```bash
  ./gradlew testDebugUnitTest
  ```

## 🔗 Related Resources
- [Google Official Review Guide](https://google.github.io/eng-practices/review/)
- [Lint & Quality Skill](../android-lint-and-quality/SKILL.md)
