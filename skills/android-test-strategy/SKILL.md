---
name: android-test-strategy
description: "Use when deciding which layer of an Android app should test a behavior, which test tool fits each layer, how much coverage to aim for, and how to keep the suite fast and reliable enough to run on every pull request."
category: testing
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@test-strategy"
    - "test-pyramid"
    - "flaky-tests"
    - "test-layers"
    - "pr-test-gate"
---

# Android Test Strategy 🧪

Choose the lowest layer that can prove a behavior, make every test deterministic, and keep the pull request gate fast. Strategy decides what to test. The layer-specific skills decide how.

## ⚡ When to Use

- Setting up testing for a new project.
- Deciding which test layer a change needs.
- A test suite is slow, flaky, or ignored by the team.

## 🏗️ Core Rules

### 1. Pick the Layer for Each Behavior

| Layer | Proves | Tools | Runs on |
|---|---|---|---|
| Unit | Business rules, ViewModel state transitions, mappers | JUnit, MockK, `runTest` | JVM |
| Integration | Repository with a real database or a mocked HTTP server | Room in-memory database, MockWebServer | JVM or device |
| UI | A screen renders and responds to input | Compose UI tests | Device or emulator |
| Screenshot | Visual regressions | Screenshot testing | JVM or device |
| End-to-end | A full user journey | Maestro | Device or emulator |

- Put each behavior in the lowest row that can prove it. A ViewModel rule belongs in a unit test, not a UI test.
- Use the matching skill for setup: [Unit Testing](../android-unit-testing/SKILL.md), [Compose UI Testing](../android-compose-ui-testing/SKILL.md), [Screenshot Testing](../android-screenshot-testing/SKILL.md), [Maestro E2E](../android-maestro-e2e/SKILL.md).

### 2. Test Behavior, Not Structure

- Assert on outputs and state. Don't assert on the order of private calls.
- Verify effects, such as an analytics event, through a fake that records them.
- Prefer fakes to mocks for repositories and data sources. Use mocks when the only question is whether a call happened.

### 3. Treat Coverage as a Signal

- Use coverage to find untested code. It isn't a goal in itself.
- A high percentage with weak assertions passes the gate and proves little. Review what the tests assert.

### 4. Keep the Pull Request Gate Fast

- Run unit tests and lint on every pull request.
- Run UI, screenshot, and end-to-end tests on a schedule or before a release, unless they're fast enough to run per pull request.
- Quarantine a flaky test with an owner and a deadline. Don't retry until it passes.

### 5. Make Tests Deterministic

- Inject dispatchers and clocks. Use `runTest` with a test dispatcher.
- Replace fixed sleeps with waits for a condition. In Compose tests, use `waitUntil`. In coroutine tests, use `advanceUntilIdle`.
- Use fixed test data. Don't call the real network.

### 6. Define Acceptance Per Layer

- For each feature, list the behaviors and the layer that tests each one. See [Feature Implementation](../android-feature-implementation/SKILL.md).

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Testing private implementation details. Tests break on refactors without catching regressions.
- **Trap**: Using `Thread.sleep` to wait for UI or coroutines. Wait for the condition instead.
- **Trap**: Retrying flaky tests until they pass. Find the source of nondeterminism.
- **Trap**: Writing a UI test for logic a unit test can cover faster.
- **Trap**: Quoting a coverage number that wasn't produced by running the coverage task.

## 🧪 Verification

- [ ] Each changed behavior has a test in the lowest layer that can prove it.
- [ ] The pull request gate runs unit tests and lint, and it finishes in a time the team accepts.
- [ ] No flaky test is retried silently or left without an owner.
- [ ] Tests use injected dispatchers and no fixed sleeps.

## 🔗 Related Resources

- [Unit Testing](../android-unit-testing/SKILL.md)
- [Compose UI Testing](../android-compose-ui-testing/SKILL.md)
- [Screenshot Testing](../android-screenshot-testing/SKILL.md)
- [Maestro E2E](../android-maestro-e2e/SKILL.md)
- [Coroutines Expert](../android-coroutines-expert/SKILL.md)
- [CI/CD and Release Architect](../android-ci-cd-expert/SKILL.md)
