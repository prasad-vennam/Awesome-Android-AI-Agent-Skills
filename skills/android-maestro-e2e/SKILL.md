---
name: android-maestro-e2e
description: "Use when writing end-to-end Android UI flows with Maestro YAML, running them on emulators or devices, or adding them to CI alongside Compose and Espresso tests."
category: testing
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@maestro"
    - "maestro"
    - "e2e-testing"
    - "yaml-flow"
    - "end-to-end"
---

# Android End-to-End Testing with Maestro Excellence 🎭

Patterns for black-box end-to-end tests that drive the installed app the way a user does. Keep the flows few and focused on critical journeys. Unit and Compose tests cover the logic and the screens.

## ⚡ When to Use

- **Critical journeys**: Onboarding, sign-in, checkout, or a purchase flow that must work in a release build.
- **Smoke tests**: A quick check after each build that the app launches and reaches the main screen.
- **CI gates**: Running flows on an emulator in the pipeline.
- **Screenshots**: Capturing screens at key steps for review.

## 🏗️ Core Rules / Pillars

### 1. Install and Run

- **Pattern**: Install the Maestro CLI from the official docs, then run a flow with `maestro test`. Install the app on the device first. The flow launches an installed app and does not install it.
- **Implementation**:
  ```bash
  maestro --version
  maestro test flows/login.yaml
  maestro test -e EMAIL=qa@example.com flows/login.yaml
  ```
- **Guiderail**: Check the current install command in the Maestro docs before you add it to CI.

### 2. Write Flows

- **Pattern**: Start each flow with `appId`, then the steps after `---`. Use text for visible labels and `id` for stable resource IDs. Assert on what the user should see.
- **Implementation**:
  ```yaml
  appId: com.example.app
  ---
  - launchApp:
      clearState: true
  - tapOn: "Sign in"
  - inputText: "${EMAIL}"
  - tapOn:
      id: "password_field"
  - inputText: "secret"
  - tapOn: "Submit"
  - assertVisible: "Welcome"
  ```
- **Guiderail**: Put shared steps in a flow and call it with `runFlow: flows/login.yaml`.

### 3. Waits, Not Sleeps

- **Pattern**: Maestro waits for elements to appear within a timeout. For slow screens, use `extendedWaitUntil` with a longer timeout on the element you expect.
- **Anti-Pattern**: NEVER add fixed sleep steps. They make flows slow and still flaky.
- **Implementation**:
  ```yaml
  - extendedWaitUntil:
      visible: "Dashboard"
      timeout: 15000
  ```

### 4. Stable Selectors

- **Pattern**: Give test-relevant elements stable identifiers. In Compose, expose test tags as resource IDs by setting `testTagsAsResourceId` on the root, as described in `android-compose-ui-testing`.
- **Anti-Pattern**: NEVER select by position or by a label that is likely to change, such as a price or a timestamp.

### 5. Scope and CI

- **Pattern**: Keep the suite to a handful of critical journeys. Run it on an emulator in CI against the release-like build, and save screenshots with `takeScreenshot` as artifacts.
- **Anti-Pattern**: NEVER use Maestro to check business logic. Test that in unit tests.
- **Guiderail**: See `android-ci-cd-expert` for emulator setup in the pipeline.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Maestro text selectors are regular expressions matched against the element's text. Escape characters such as `$`, `(`, and `.` when you mean them literally.
- **Trap**: `id` selectors use the Android resource ID. A Compose test tag is visible only when `testTagsAsResourceId` is set.
- **Trap**: Maestro is black-box. It reads the accessibility tree, which includes Compose text and semantics, but not Espresso matchers. Use `maestro studio` to inspect what it sees.
- **Trap**: `clearState: true` resets app data. Use it on purpose, not in every step.

## 🧪 Verification

- Run `maestro test` on an emulator with the release-like build and check each assertion.
- Open `maestro studio` to confirm the selectors match the elements you expect.
- Run the suite twice in CI to check for flakiness, and fix any flow that fails on the second run.

## 🔗 Related Resources

- [Maestro documentation](https://docs.maestro.dev/)
- [Compose UI Testing Skill](../android-compose-ui-testing/SKILL.md)
- [Screenshot Testing Skill](../android-screenshot-testing/SKILL.md)
- [CI/CD Expert Skill](../android-ci-cd-expert/SKILL.md)
