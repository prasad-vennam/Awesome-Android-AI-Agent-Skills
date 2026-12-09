---
name: android-feature-implementation
description: "Use when implementing a new Android feature end to end in an existing project: clarifying requirements, identifying affected modules, planning, implementing UI, domain, and data layers, adding tests, and verifying the build."
category: development
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@feature-implementation"
    - "end-to-end-feature"
    - "implementation-plan"
    - "feature-workflow"
---

# Android Feature Implementation 🧩

Build a feature in an existing codebase by following its conventions, in layers, with tests and verification at each step. Plan first, then implement, then prove it works.

## ⚡ When to Use

- **New screen or flow**: A feature that spans UI, business logic, and data.
- **Feature in a multi-module project**: The change touches more than one module.
- **Requirement with edge cases**: The acceptance criteria need clarifying before coding.

For a small bug fix or a one-line change, this workflow is too heavy. Use the relevant debugging or design skill instead.

## 🏗️ Core Rules

### 1. Clarify Requirements

Write down the acceptance criteria before touching code:

- What the user can do, and what they see when it succeeds.
- Empty, loading, error, and offline states.
- Edge cases: permissions denied, process death mid-flow, configuration changes, and long or empty content.
- Out of scope.

If a requirement is ambiguous, list the open questions and ask before implementing the ambiguous part. Implement the parts that are clear.

### 2. Understand the Existing Code

Use [Repository Exploration](../android-repo-exploration/SKILL.md) to find:

- Modules that already contain similar features. Copy their structure, not their code.
- The state, event, and error patterns that the team uses.
- Navigation and DI wiring points.
- Existing test helpers and fixtures.

### 3. Write an Implementation Plan

For anything larger than a single file, write the plan before implementing it:

- **Affected modules**: each module and why it changes.
- **New types**: models, use cases, repository interfaces, ViewModel state and events, and UI composables.
- **Data flow**: source of truth, caching, and how errors reach the UI.
- **Tests**: which layer each test covers.
- **Risks and rollout**: migrations, feature flags, and anything that changes existing behavior.

Show the plan to the user when it changes module boundaries, adds a dependency, or changes a public API.

### 4. Implement Layer by Layer

Implement from the inside out, so each layer compiles before the next depends on it:

1. **Domain**: models, repository interfaces, and use cases. No Android imports.
2. **Data**: repository implementation, data sources, DTOs, and mappers. Map DTOs to domain models at the boundary.
3. **Presentation state**: a ViewModel that exposes one `StateFlow<UiState>` and accepts events. Keep business logic out of composables.
4. **UI**: Compose screens that render `UiState` and send events. Hoist state so previews and tests can pass fake state.
5. **Wiring**: DI bindings and navigation routes.

Build after each layer: `./gradlew :module:assembleDebug`.

### 5. Follow Existing Conventions

- Use the existing naming, package layout, and error types.
- Use the design system's tokens for colors, spacing, typography, and strings. See [Compose Design System](../android-compose-design-system/SKILL.md).
- Don't add a new library when an existing one solves the problem. If you must add one, say why.
- Use the existing navigation and DI approach. See [Navigation Expert](../android-navigation-expert/SKILL.md) and [Dependency Injection with Hilt](../android-dependency-injection-hilt/SKILL.md).

### 6. Add Tests

- **Domain**: unit tests for use cases and business rules.
- **ViewModel**: tests for state transitions and events, using `runTest` and a test dispatcher. See [Unit Testing](../android-unit-testing/SKILL.md).
- **Data**: tests for mapping and repository behavior, including error paths.
- **UI**: Compose UI tests for the main flows and their empty, loading, and error states. See [Compose UI Testing](../android-compose-ui-testing/SKILL.md).

Test the behavior the acceptance criteria describe, not the implementation details.

### 7. Handle Platform Concerns

- Persist state that must survive process death, using `SavedStateHandle` or `rememberSaveable`.
- Check the feature under rotation, font scaling, dark theme, and small or large screens.
- Handle permissions and denial paths.
- Make sure text and touch targets work with accessibility services. See [Accessibility](../android-accessibility/SKILL.md).

### 8. Verify Before Reporting Done

Run the checks in this order and report each result:

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
```

Then run the feature on a device or emulator and walk through the acceptance criteria. Report what you verified on device and what you did not.

## 📋 Output

End with a short report:

1. What changed, by module.
2. Tests added and their results.
3. Acceptance criteria met, and any not met.
4. Anything not verified on device, and why.
5. Open questions or follow-up work.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Inventing a new architecture for one feature. Match the project's existing pattern.
- **Trap**: Importing `android.*` classes into the domain layer. Domain code must stay platform-independent.
- **Trap**: Putting business logic inside composables. Move it to the ViewModel or use case.
- **Trap**: Hardcoding colors, spacing, or strings in the new UI. Use the design system and resources.
- **Trap**: Reporting the feature as done without running the build and tests. State what you did and did not run.
- **Trap**: Leaving TODOs or commented-out code in place of finished implementation.

## 🧪 Verification

- [ ] Acceptance criteria are written down, and each has a test or a manual check.
- [ ] Each layer was built before the next layer depended on it.
- [ ] Domain code has no Android imports.
- [ ] `assembleDebug`, `testDebugUnitTest`, and `lintDebug` pass.
- [ ] The feature was checked on a device or emulator, or the report says it was not.

## 🔗 Related Resources

- [Repository Exploration](../android-repo-exploration/SKILL.md)
- [Clean Architecture](../android-clean-architecture/SKILL.md)
- [Compose Design System](../android-compose-design-system/SKILL.md)
- [Navigation Expert](../android-navigation-expert/SKILL.md)
- [Room and DataStore](../android-room-datastore/SKILL.md)
- [Networking with Retrofit](../android-networking-retrofit/SKILL.md)
- [Unit Testing](../android-unit-testing/SKILL.md)
- [Compose UI Testing](../android-compose-ui-testing/SKILL.md)
- [Build Verification](../android-build-verification/SKILL.md)
