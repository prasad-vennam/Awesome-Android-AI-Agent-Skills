---
name: android-lint-and-quality
description: "Use when setting up static analysis, enforcing coding standards, or configuring Detekt/KtLint for Android."
category: quality
risk: low
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@lint-quality"
    - "detekt"
    - "ktlint"
    - "custom-lint-rules"
    - "coding-standards"
---

# Android Code Quality & Linting 🧹🛡️

Professional strategies for enforcing team standards and preventing technical debt through automated static analysis.

## ⚡ When to Use
- **Code Review Readiness**: Automatically checking Pull Requests for common errors.
- **Enforcing Style**: Ensuring all developers follow the same Kotlin formatting.
- **Complex Bug Prevention**: Using custom Lint rules to catch project-specific issues.
- **CI/CD Automation**: Failing builds on logic or style violations.
- **Gradual Refactoring**: Deprecating legacy methods and encouraging migration.

## 🏗️ Core Rules / Pillars

### 1. Android Lint (Built-in)
- **Rules**: Catch memory leaks, missing accessibility labels, and incorrect resource usages.
- **Customization**: Use `lint-rules` module to write your own rules specific to your app architecture.

### 2. Detekt (Core Logic Static Analysis)
- **Benefit**: Checks for code smells (Long methods, deep nested loops, cognitive complexity).
- **Gradle Task**: `./gradlew detekt`

### 3. KtLint (Formatting)
- **Benefit**: Focuses purely on coding style (Indentation, line length, spacing).
- **Rule**: Follow the **Official Android Kotlin Style Guide**.
- **Gradle Task**: `./gradlew ktlintCheck` / `./gradlew ktlintFormat`
- **Plugin**: These tasks exist only after a ktlint Gradle plugin is applied (for example `org.jlleitschuh.gradle.ktlint`). Without one, Gradle reports that the task is not found.

## 🚀 Quality Enforcement Checklist

- [ ] **Fail Fast**: Set `warningsAsErrors = true` and `abortOnError = true` in the `android { lint { } }` block so warnings and errors fail the build and bad code never stays in the repo.
- [ ] **Custom Rules**: For example: "No `Log.d` allowed in production" or "All ViewModels must inherit from `BaseViewModel`".
- [ ] **Baseline Files**: Use `baseline.xml` to ignore existing issues in older code and only enforce rules on new changes.

## 🛠️ Configuration Example

```kotlin
// build.gradle.kts
android {
    lint {
        warningsAsErrors = true
        abortOnError = true
        xmlReport = true
        htmlReport = true
    }
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom("$projectDir/config/detekt.yml")
}
```

The `detekt { }` block only works after the Detekt Gradle plugin is applied in `plugins { }`. Use `io.gitlab.arturbosch.detekt` for Detekt 1.x and `dev.detekt` for 2.x. The Detekt 2.0 alpha README uses `config.setFrom(...)`, so use that form in both versions.

## 📐 Team Policy Best Practices

- **Pre-commit Hooks**: Use `Git Hooks` to run KtLint locally before pushing.
- **CI Report Annotation**: Configure CI (e.g., GitHub Actions) to comment directly on PR lines with Lint/Detekt findings.
- **Quality Gates**: Maintain a score using tools like **SonarQube** or **Codecov**.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: KtLint is style-only. Code smells such as long methods and high complexity belong to Detekt, not KtLint.
- **Trap**: Android Lint covers Android-specific issues (memory leaks, missing accessibility labels, resource misuse). Do not expect it to catch formatting or general code smells.
- **Trap**: Baselines (`baseline.xml`) hide existing issues. Do not treat them as permanent; review and clean them up over time.

## 🧪 Verification

- **Lint Tests**: Use `LintDetectorTest` to verify that your custom rules actually catch what they should.
- **Baseline Evolution**: Regularly review and clean up baseline files to pay down technical debt.
- **Static analysis runs**: `./gradlew lint`, `./gradlew detekt`, and `./gradlew ktlintCheck` complete without violations.

## 🔗 Related Resources
- [Android Lint Official Guide](https://developer.android.com/studio/write/lint)
- [Detekt Documentation](https://detekt.dev)
- [KtLint Documentation](https://pinterest.github.io/ktlint)
