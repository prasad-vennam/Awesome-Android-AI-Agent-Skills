# Awesome Android AI Agent Skills 🤖📱

<div align="center">
  <img src="./assets/social-preview.png" alt="Awesome Android AI Agent Skills" width="100%" />
</div>

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Skills Count](https://img.shields.io/badge/Skills-82-brightgreen.svg)](./SKILLS.md)
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](./CONTRIBUTING.md)

A curated collection of industrial-grade **AI Agent Skills** designed for modern Android development. These skills empower AI agents (like Antigravity, Claude Code, or custom subagents) to build, test, and maintain Android applications from scratch using Google's latest recommended practices.

📚 **[Browse the Full Skill Catalog](./SKILLS.md)** | 🗺️ **[View the Roadmap](./ROADMAP.md)** | 🤝 **[Contribute a Skill](./CONTRIBUTING.md)**

## 🚀 What are AI Agent Skills?

An **AI Agent Skill** is a structured directory that provides an AI agent with:
- **Triggers**: "Use when..." rules that tell the agent exactly when to activate its specialized knowledge.
- **Patterns**: Modern, opinionated architectural and code patterns (Kotlin 2.0, Compose, Coroutines, etc.).
- **Scripts/Tools**: Ready-to-use bash or python utilities for automation (ADB, Gradle, Testing).

By pointing your agent to these skills, you ensure your code is not just "functional," but follows elite engineering standards.

## 📦 Install

You need Node.js 18 or newer.

1. Open a terminal in the root folder of your Android project.
2. Run the installer:

   ```bash
   npx awesome-android-ai-agent-skills install
   ```

3. The skills are copied into `.claude/skills/`. Claude Code reads them from there.

Using another agent? Pass `--agent` with one of these names:

- `copilot`: GitHub Copilot. Skills go into `.github/skills/`, and `.github/copilot-instructions.md` gets a list of them.
- `cursor`: Cursor. Skills go into `.cursor/skills/`, and `.cursor/rules/android-skills.mdc` gets a list of them. The path is not yet verified against Cursor's docs.
- `antigravity`: Antigravity. Skills are copied into `.agent/skills/`. The path is not yet verified against Antigravity's docs.
- `other`: any tool that reads `AGENTS.md`. Skills go into `.agents/skills/`, and `AGENTS.md` gets a list of them.

Other commands:

```bash
npx awesome-android-ai-agent-skills list                                  # show every skill
npx awesome-android-ai-agent-skills install --skill android-coroutines-expert
npx awesome-android-ai-agent-skills install --agent copilot               # GitHub Copilot: .github/skills + instructions index
npx awesome-android-ai-agent-skills install --dir path/to/skills --force  # custom folder, overwrite existing skills
```

`--agent` accepts `claude` (default), `copilot`, `cursor`, `antigravity`, or `other`. Existing skills are skipped unless you pass `--force`. Index files keep any text you wrote outside their managed block.

```mermaid
flowchart LR
    A["npx awesome-android-ai-agent-skills install"] --> B{"--agent"}
    B -->|"claude (default)"| C[".claude/skills/"]
    B -->|copilot| D[".github/skills/"]
    D --> E[".github/copilot-instructions.md"]
    B -->|cursor| F[".cursor/skills/"]
    F --> G[".cursor/rules/android-skills.mdc"]
    B -->|antigravity| H[".agent/skills/"]
    B -->|other| I[".agents/skills/"]
    I --> J["AGENTS.md"]
```

## 🏗️ How to build any Android App (Agentic Workflow)

Follow this 5-phase workflow to build a production-ready app from scratch using this library:

<!-- Keep this chart in sync with the phase lists below. -->
```mermaid
flowchart LR
  P1["Phase 1: Foundation & Architecture<br/>android-gradle-expert<br/>android-clean-architecture"] --> P2["Phase 2: Core Logic & Concurrency<br/>android-coroutines-expert<br/>android-navigation-expert"]
  P2 --> P3["Phase 3: Data & Offline-First<br/>android-offline-first<br/>android-google-workspace-expert<br/>android-security-hardened"]
  P3 --> P4["Phase 4: Modern UI with Compose<br/>android-jetpack-compose<br/>android-design-system-m3<br/>android-motion-animations"]
  P4 --> P5["Phase 5: Performance & Quality<br/>android-unit-testing<br/>android-screenshot-testing<br/>android-performance-audit<br/>android-lint-and-quality"]
```

### Phase 1: Foundation & Architecture
Start by defining the project structure and build system.
- **Skills**: `android-gradle-expert`, `android-clean-architecture`.
- **Workflow**: Initialize the project with a Version Catalog and set up the multi-module Clean Architecture (Domain, Data, UI).

### Phase 2: Core Logic & Concurrency
Implement the business rules using safe concurrent patterns.
- **Skills**: `android-coroutines-expert`, `android-navigation-expert`.
- **Workflow**: Define UseCases, Models, and type-safe navigation routes using Kotlin Serialization.

### Phase 3: Data & Offline-First
Set up persistence and remote integrations.
- **Skills**: `android-offline-first`, `android-google-workspace-expert`, `android-security-hardened`.
- **Workflow**: Implement Room databases, secure sensitive data in KeyStore, and integrate external APIs like Google Calendar/Drive.

### Phase 4: Modern UI with Compose
Build the interface using Material 3 and pixel-perfect design.
- **Skills**: `android-jetpack-compose`, `android-design-system-m3`, `android-motion-animations`.
- **Workflow**: Create a reusable design system, implement screens with Jetpack Compose, and add smooth shared element transitions.

### Phase 5: Performance & Quality
Verify the build and ensure elite code quality.
- **Skills**: `android-unit-testing`, `android-screenshot-testing`, `android-performance-audit`, `android-lint-and-quality`.
- **Workflow**: Write JUnit tests, verify UI with Paparazzi, and run automated performance audits.

---

## 🛠️ Available Skill Matrix

We have **82 specialized skills** categorized by their role in the development lifecycle:

<details>
<summary><b>Accessibility</b> (1)</summary>

| Skill | Description |
| :--- | :--- |
| [android-accessibility](skills/android-accessibility/SKILL.md) | Use when improving app accessibility, ensuring WCAG compliance, or fixing TalkBack navigation for Android. |

</details>

<details>
<summary><b>AI-Native</b> (11)</summary>

| Skill | Description |
| :--- | :--- |
| [agent-codebase-navigation](skills/agent-codebase-navigation/SKILL.md) | Use when an agent must find the files relevant to a change and trace how a symbol, route, or data flow connects across modules, including its… |
| [agent-context-engineering](skills/agent-context-engineering/SKILL.md) | Use when an agent must work in a large codebase or a long session and should retrieve only the context the current step needs, instead of loading… |
| [agent-regression-analysis](skills/agent-regression-analysis/SKILL.md) | Use when an agent must identify what a code change could break, by finding its callers, public API changes, shared state, and the tests that cover… |
| [agent-task-planning](skills/agent-task-planning/SKILL.md) | Use when breaking a requirement into ordered milestones before implementing it, so that each milestone has an exit condition that can be verified. |
| [agent-technical-documentation](skills/agent-technical-documentation/SKILL.md) | Use when an agent must write architecture or implementation documentation for a codebase, grounded in the code it has read, with file citations… |
| [agent-verification-gates](skills/agent-verification-gates/SKILL.md) | Use when an agent is about to report a change as complete, fixed, or passing, so that the claim is backed by named checks that were actually run and… |
| [android-appfunctions](skills/android-appfunctions/SKILL.md) | Use when exposing app actions to AI agents and system assistants with AppFunctions (androidx.appfunctions): declaring functions and serializable… |
| [android-camerax-mlkit](skills/android-camerax-mlkit/SKILL.md) | Use when integrating CameraX with Google ML Kit for vision tasks. |
| [android-gemini-nano](skills/android-gemini-nano/SKILL.md) | Use when integrating Google Gemini Nano via AICore for on-device ML. |
| [android-local-stt-tts](skills/android-local-stt-tts/SKILL.md) | Use when adding on-device Speech-to-Text or Text-to-Speech without cloud latency. |
| [android-rag-local](skills/android-rag-local/SKILL.md) | Use when implementing local Retrieval-Augmented Generation using Room and vector embeddings. |

</details>

<details>
<summary><b>Architecture</b> (9)</summary>

| Skill | Description |
| :--- | :--- |
| [android-clean-architecture](skills/android-clean-architecture/SKILL.md) | Use when designing the architecture, data layer, domain models, or business logic for Android apps. |
| [android-dependency-injection-hilt](skills/android-dependency-injection-hilt/SKILL.md) | Use when setting up or changing dependency injection in an Android app with Hilt: Application and Activity setup, ViewModel injection, modules… |
| [android-kmp-shared](skills/android-kmp-shared/SKILL.md) | Use when building Kotlin Multiplatform (KMP) shared modules, integrating with iOS, or sharing business logic across platforms. |
| [android-navigation-3](skills/android-navigation-3/SKILL.md) | Use when building Android navigation with Jetpack Navigation 3 (androidx.navigation3): NavKey routes, the back stack as state, entry providers… |
| [android-navigation-expert](skills/android-navigation-expert/SKILL.md) | Use when scaffolding or debugging Jetpack Compose Navigation. |
| [android-offline-first](skills/android-offline-first/SKILL.md) | Use when implementing local data persistence, offline synchronization, or background data fetching for Android. |
| [android-repo-exploration](skills/android-repo-exploration/SKILL.md) | Use when starting work in an unfamiliar Android repository and you need to identify modules, dependencies, navigation, architecture, conventions, or… |
| [android-room-datastore](skills/android-room-datastore/SKILL.md) | Use when implementing local persistence in Android with Room databases (entities, DAOs, migrations, Flow queries) or DataStore (Preferences and… |
| [android-sdui-compose](skills/android-sdui-compose/SKILL.md) | Use when building Server-Driven UI (SDUI) architecture in Jetpack Compose apps, so screens can change without an app store release. |

</details>

<details>
<summary><b>Core Android</b> (7)</summary>

| Skill | Description |
| :--- | :--- |
| [android-api-compatibility](skills/android-api-compatibility/SKILL.md) | Use when code calls Android APIs newer than the app's minSdk, when raising minSdk or targetSdk, or when fixing NewApi and ObsoleteSdkInt lint issues… |
| [android-background-execution](skills/android-background-execution/SKILL.md) | Use when implementing background work in Android apps (API 30+), including WorkManager tasks, foreground services, and exact alarms, while respecting… |
| [android-connectivity](skills/android-connectivity/SKILL.md) | Use when checking or observing network connectivity in Android apps with ConnectivityManager: detecting the online state, reacting to network changes… |
| [android-media3-exoplayer](skills/android-media3-exoplayer/SKILL.md) | Use when implementing background playback, audio focus, or Picture-in-Picture mode with Media3. |
| [android-notifications](skills/android-notifications/SKILL.md) | Use when posting notifications in Android apps: notification channels, the POST_NOTIFICATIONS runtime permission on Android 13+, PendingIntent… |
| [android-process-lifecycle](skills/android-process-lifecycle/SKILL.md) | Use when state must survive activity recreation or process death, when choosing between ViewModel, SavedStateHandle, rememberSaveable, and persistent… |
| [android-webview](skills/android-webview/SKILL.md) | Use when embedding a WebView in an Android app, including Compose AndroidView wrappers, WebView security settings, Safe Browsing, URL allowlists, SSL… |

</details>

<details>
<summary><b>Cross-Platform</b> (2)</summary>

| Skill | Description |
| :--- | :--- |
| [android-kmp-compose-ui](skills/android-kmp-compose-ui/SKILL.md) | Use when expanding shared UI in a Kotlin Multiplatform project to cover Compose Multiplatform edge cases. |
| [android-kmp-platform-channels](skills/android-kmp-platform-channels/SKILL.md) | Use when bridging native iOS and Desktop APIs back into a Kotlin Multiplatform shared module. |

</details>

<details>
<summary><b>Development</b> (5)</summary>

| Skill | Description |
| :--- | :--- |
| [android-feature-implementation](skills/android-feature-implementation/SKILL.md) | Use when implementing a new Android feature end to end in an existing project: clarifying requirements, identifying affected modules, planning… |
| [android-gradle-expert](skills/android-gradle-expert/SKILL.md) | Use when configuring Gradle builds, managing dependencies, or modularizing Android applications. |
| [android-jetpack-compose](skills/android-jetpack-compose/SKILL.md) | Use when creating, refactoring, or optimizing Android UI components using Jetpack Compose. |
| [android-modernization](skills/android-modernization/SKILL.md) | Use when migrating an existing Android project to newer tooling or architecture, such as Java to Kotlin, XML to Jetpack Compose, RxJava to Coroutines… |
| [android-storage-media-access](skills/android-storage-media-access/SKILL.md) | Use when reading, picking, or saving user photos, videos, audio, and documents on Android, including the Photo Picker, MediaStore, scoped storage… |

</details>

<details>
<summary><b>DevOps</b> (2)</summary>

| Skill | Description |
| :--- | :--- |
| [android-ci-cd-expert](skills/android-ci-cd-expert/SKILL.md) | Use when setting up continuous integration/deployment (GitHub Actions), Gradle Play Publisher, Fastlane, or R8 Proguard rules for Release builds. |
| [android-release-readiness](skills/android-release-readiness/SKILL.md) | Use when preparing an Android app release for Google Play, checking version codes, release signing, release build behavior, native library alignment… |

</details>

<details>
<summary><b>Hardware & Form Factors</b> (7)</summary>

| Skill | Description |
| :--- | :--- |
| [android-automotive-apps](skills/android-automotive-apps/SKILL.md) | Use when building apps for Android Auto or Android Automotive OS, including Car App Library templates, car media apps with Media3, host validation… |
| [android-bluetooth-ble](skills/android-bluetooth-ble/SKILL.md) | Use when implementing Bluetooth Low Energy features, wrapping BLE callbacks in Flows, or handling Android 12+ Bluetooth permissions. |
| [android-location-maps](skills/android-location-maps/SKILL.md) | Use when integrating the Google Maps SDK, FusedLocationProvider, or background GeoFencing. |
| [android-sensors](skills/android-sensors/SKILL.md) | Use when reading device hardware sensors with SensorManager: accelerometer, gyroscope, rotation vector, step counter, significant motion, and ambient… |
| [android-tv-compose](skills/android-tv-compose/SKILL.md) | Use when building an Android TV or Google TV app with Compose for TV (androidx.tv), including D-pad focus, remote navigation, TV-safe layouts… |
| [android-wear-os-compose](skills/android-wear-os-compose/SKILL.md) | Use when building Jetpack Compose for Wear OS, including rotary input and ambient modes. |
| [android-xr-jetpack-compose](skills/android-xr-jetpack-compose/SKILL.md) | Use when building Android XR headset apps with the Jetpack XR SDK and Jetpack Compose for XR, including spatial panels, subspace layouts, spatial… |

</details>

<details>
<summary><b>Integrations</b> (6)</summary>

| Skill | Description |
| :--- | :--- |
| [android-deep-links-app-links](skills/android-deep-links-app-links/SKILL.md) | Use when adding deep links, verified App Links, or custom URI schemes to an Android app, including intent filters, Navigation Compose deep links… |
| [android-firebase-engagement](skills/android-firebase-engagement/SKILL.md) | Use when adding Firebase Cloud Messaging push notifications, Crashlytics crash reporting, Firebase Analytics events, or Remote Config flags to an… |
| [android-google-workspace-expert](skills/android-google-workspace-expert/SKILL.md) | Use when integrating Google Workspace APIs (Calendar, Drive, Docs) or implementing Google Sign-In with OAuth Scopes. |
| [android-health-connect](skills/android-health-connect/SKILL.md) | Use when reading or writing fitness and health data on Android with Health Connect, including SDK availability, permissions, record types, time-range… |
| [android-networking-retrofit](skills/android-networking-retrofit/SKILL.md) | Use when building or fixing the HTTP/REST layer of an Android app with Retrofit, OkHttp, and kotlinx.serialization, including auth headers, token… |
| [android-play-billing](skills/android-play-billing/SKILL.md) | Use when implementing in-app products or subscriptions with the Google Play Billing Library, including connection, product queries, purchase flow… |

</details>

<details>
<summary><b>Operations</b> (2)</summary>

| Skill | Description |
| :--- | :--- |
| [android-adb-terminal](skills/android-adb-terminal/SKILL.md) | Use when interacting with Android emulators or physical devices via ADB (Android Debug Bridge). |
| [android-in-app-updates-review](skills/android-in-app-updates-review/SKILL.md) | Use when prompting users to update an Android app with the Play In-App Updates API, or asking for a Play In-App Review, including flexible and… |

</details>

<details>
<summary><b>Performance</b> (3)</summary>

| Skill | Description |
| :--- | :--- |
| [android-coroutines-expert](skills/android-coroutines-expert/SKILL.md) | Use when enforcing safe concurrency, correct Dispatcher usage, and proper Channel vs StateFlow patterns in ViewModels. |
| [android-macrobenchmark](skills/android-macrobenchmark/SKILL.md) | Use when evaluating App Startup Time, frame timing, and writing Baseline Profiles. |
| [android-performance-audit](skills/android-performance-audit/SKILL.md) | Use when profiling Android apps, debugging memory leaks, optimizing Compose UI, or improving app startup time. |

</details>

<details>
<summary><b>Quality</b> (7)</summary>

| Skill | Description |
| :--- | :--- |
| [android-build-verification](skills/android-build-verification/SKILL.md) | Use when you change any file in an Android project and need to confirm it still compiles. |
| [android-code-review-expert](skills/android-code-review-expert/SKILL.md) | Use when performing a code review for Android pull requests, focusing on architecture, memory safety, and UI excellence. |
| [android-debugging-expert](skills/android-debugging-expert/SKILL.md) | Use when diagnosing an Android crash, ANR, lifecycle bug, or coroutine or Flow failure, where the fix must start from logcat, stack traces, and a… |
| [android-dependency-audit](skills/android-dependency-audit/SKILL.md) | Use when auditing Gradle dependencies for outdated versions, known vulnerabilities, version conflicts, and unused libraries before a release or a… |
| [android-detekt-expert](skills/android-detekt-expert/SKILL.md) | Use when performing logic-based static analysis, detecting code smells, or configuring Detekt for Android. |
| [android-ktlint-formatting](skills/android-ktlint-formatting/SKILL.md) | Use when formatting Kotlin code, enforcing the Android style guide, or configuring KtLint for Android. |
| [android-lint-and-quality](skills/android-lint-and-quality/SKILL.md) | Use when setting up static analysis, enforcing coding standards, or configuring Detekt/KtLint for Android. |

</details>

<details>
<summary><b>Security</b> (4)</summary>

| Skill | Description |
| :--- | :--- |
| [android-enterprise-security](skills/android-enterprise-security/SKILL.md) | Use when hardening Android release builds against reverse engineering and tampering, covering R8 and ProGuard keep rules, root and tamper detection… |
| [android-passkeys-credential-manager](skills/android-passkeys-credential-manager/SKILL.md) | Use when adding passkeys, saved passwords, or Sign in with Google to an Android app with Credential Manager, including Digital Asset Links setup and… |
| [android-privacy-compliance](skills/android-privacy-compliance/SKILL.md) | Use when auditing or implementing privacy and data protection in an Android app: sensitive data storage, permission scope, logging of personal data… |
| [android-security-hardened](skills/android-security-hardened/SKILL.md) | Use when securing Android applications, implementing Biometric auth, or encrypting sensitive data locally. |

</details>

<details>
<summary><b>Testing</b> (6)</summary>

| Skill | Description |
| :--- | :--- |
| [android-compose-ui-testing](skills/android-compose-ui-testing/SKILL.md) | Use when writing or fixing Jetpack Compose UI tests with ComposeTestRule, including finders, semantics, test tags, synchronization, and Hilt-enabled… |
| [android-hardware-testing](skills/android-hardware-testing/SKILL.md) | Use when writing automated UIAutomator tests or setting up hardware mocking for Android tests. |
| [android-maestro-e2e](skills/android-maestro-e2e/SKILL.md) | Use when writing end-to-end Android UI flows with Maestro YAML, running them on emulators or devices, or adding them to CI alongside Compose and… |
| [android-screenshot-testing](skills/android-screenshot-testing/SKILL.md) | Use when implementing visual regression tests, verifying UI layouts, or using Paparazzi/Roborazzi for Android. |
| [android-test-strategy](skills/android-test-strategy/SKILL.md) | Use when deciding which layer of an Android app should test a behavior, which test tool fits each layer, how much coverage to aim for, and how to… |
| [android-unit-testing](skills/android-unit-testing/SKILL.md) | Use when writing or fixing unit tests, mocking objects, or testing reactive flows in Android. |

</details>

<details>
<summary><b>UI & UX</b> (10)</summary>

| Skill | Description |
| :--- | :--- |
| [android-adaptive-layouts](skills/android-adaptive-layouts/SKILL.md) | Use when supporting tablets, foldables, and different screen sizes in Android apps with Jetpack Compose. |
| [android-compose-design-system](skills/android-compose-design-system/SKILL.md) | Use when auditing or refactoring Jetpack Compose screens to replace hardcoded colors, dp and sp values, shapes, fonts, and strings with centralized… |
| [android-custom-drawing-canvas](skills/android-custom-drawing-canvas/SKILL.md) | Use when creating custom UI components, charts, shaders, or hardware-accelerated drawing in Android with Jetpack Compose Canvas. |
| [android-design-system-m3](skills/android-design-system-m3/SKILL.md) | Use when creating Material 3 design systems, custom themes, or dynamic color implementations in Android apps with Jetpack Compose. |
| [android-design-to-code](skills/android-design-to-code/SKILL.md) | Use when translating Figma, Sketch, or Adobe XD designs into Jetpack Compose code for Android. |
| [android-edge-to-edge-predictive-back](skills/android-edge-to-edge-predictive-back/SKILL.md) | Use when making a Jetpack Compose app draw edge-to-edge with correct window insets, or when adding predictive back gesture support and back handling… |
| [android-localization-per-app-language](skills/android-localization-per-app-language/SKILL.md) | Use when adding translations to an Android app, including string resources, plurals, RTL layouts, per-app language selection with AppCompatDelegate… |
| [android-media-and-image-expert](skills/android-media-and-image-expert/SKILL.md) | Use when loading images with Coil/Glide, implementing video playback with Media3/ExoPlayer, or handling media metadata in Android. |
| [android-motion-animations](skills/android-motion-animations/SKILL.md) | Use when creating advanced Compose animations, shared element transitions, or physics-based motions for Android. |
| [android-view-compose-interop](skills/android-view-compose-interop/SKILL.md) | Use when mixing Android Views and Jetpack Compose: hosting Compose in a View or Fragment with ComposeView, hosting a View in Compose with AndroidView… |

</details>

---

## 🤝 How to use with your AI Agent

Point your agent (Antigravity, Claude Code, etc.) to the `skills/` directory.

**Example Prompt**:
> "I want to build a feature that syncs tasks with Google Calendar. Use the patterns in `skills/android-google-workspace-expert/SKILL.md` and ensure concurrency follows `skills/android-coroutines-expert/SKILL.md`."

Built with ❤️ for the Android Community.

## 📄 Project Docs

- [Contributing guide](./CONTRIBUTING.md): how to add or update a skill.
- [Code of Conduct](./CODE_OF_CONDUCT.md): expected behavior in this community.
- [Security policy](./SECURITY.md): how to report a vulnerability privately.
- [Roadmap](./ROADMAP.md): planned skills and phases.
- [Skill audit](./docs/skill-audit.json): machine-readable audit of every skill, with each finding's severity and whether it was verified against upstream sources.
- [Changelog](./CHANGELOG.md): notable changes to skills and tooling.
- [License](./LICENSE): MIT.

