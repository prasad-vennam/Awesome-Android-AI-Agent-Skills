# Awesome Android AI Agent Skills 🤖📱

<div align="center">
  <img src="./assets/banner.png" alt="Awesome Android AI Agent Skills Banner" width="100%" />
</div>

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Skills Count](https://img.shields.io/badge/Skills-27-brightgreen.svg)]()
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](./CONTRIBUTING.md)

A curated collection of industrial-grade **AI Agent Skills** designed for modern Android development. These skills empower AI agents (like Antigravity, Claude Code, or custom subagents) to build, test, and maintain Android applications from scratch using Google's latest recommended practices.

📚 **[Browse the Full Skill Catalog](./SKILLS.md)** | 🗺️ **[View the Roadmap](./ROADMAP.md)** | 🤝 **[Contribute a Skill](./CONTRIBUTING.md)**

## 🚀 What are AI Agent Skills?

An **AI Agent Skill** is a structured directory that provides an AI agent with:
- **Triggers**: "Use when..." rules that tell the agent exactly when to activate its specialized knowledge.
- **Patterns**: Modern, opinionated architectural and code patterns (Kotlin 2.0, Compose, Coroutines, etc.).
- **Scripts/Tools**: Ready-to-use bash or python utilities for automation (ADB, Gradle, Testing).

By pointing your agent to these skills, you ensure your code is not just "functional," but follows elite engineering standards.

## 🏗️ How to build any Android App (Agentic Workflow)

Follow this 5-phase workflow to build a production-ready app from scratch using this library:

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

We have **27 specialized skills** categorized by their role in the development lifecycle:

### 1. Foundation & Build
| Skill | Status | Description |
| :--- | :--- | :--- |
| [android-gradle-expert](skills/android-gradle-expert/SKILL.md) | 🛠️ Stable | Version Catalog, Convention Plugins, and Modularization. |
| [android-clean-architecture](skills/android-clean-architecture/SKILL.md) | 🏗️ Stable | MVI/MVVM patterns, Domain/Data/UI separation. |
| [android-ci-cd-expert](skills/android-ci-cd-expert/SKILL.md) | 🚀 **New** | GitHub Actions, Bitrise, and Release workflows. |
| [android-kmp-shared](skills/android-kmp-shared/SKILL.md) | 🌍 Beta | Kotlin Multiplatform (KMP) shared modules. |

### 2. Core Logic & Background
| Skill | Status | Description |
| :--- | :--- | :--- |
| [android-coroutines-expert](skills/android-coroutines-expert/SKILL.md) | 🧵 **New** | Safe concurrency, Flow, and proper Dispatchers. |
| [android-background-execution](skills/android-background-execution/SKILL.md) | 🔋 **New** | WorkManager and Background Services (API 30+). |
| [android-navigation-expert](skills/android-navigation-expert/SKILL.md) | 🗺️ **New** | Type-safe Compose Navigation with Serialization. |
| [android-security-hardened](skills/android-security-hardened/SKILL.md) | 🛡️ Stable | Biometrics, KeyStore, and data encryption. |

### 3. Modern UI (Jetpack Compose)
| Skill | Status | Description |
| :--- | :--- | :--- |
| [android-jetpack-compose](skills/android-jetpack-compose/SKILL.md) | 🎨 Stable | UI building, custom themes, and animations. |
| [android-design-system-m3](skills/android-design-system-m3/SKILL.md) | 📐 Stable | Material 3 themes and dynamic color tokens. |
| [android-motion-animations](skills/android-motion-animations/SKILL.md) | 🎭 Stable | Shared element transitions and physics motion. |
| [android-adaptive-layouts](skills/android-adaptive-layouts/SKILL.md) | 📱 Stable | Tablet, Foldable, and Multi-pane support. |
| [android-custom-drawing-canvas](skills/android-custom-drawing-canvas/SKILL.md) | ✏️ Stable | Charts, pixel graphics, and AGSL shaders. |
| [android-media-and-image-expert](skills/android-media-and-image-expert/SKILL.md) | 🎞️ Stable | High-performance Coil & Media3 integrations. |
| [android-design-to-code](skills/android-design-to-code/SKILL.md) | 📐 Stable | Figma to Compose pixel-perfect translation. |

### 4. Data & Integrations
| Skill | Status | Description |
| :--- | :--- | :--- |
| [android-offline-first](skills/android-offline-first/SKILL.md) | 📡 Stable | Room + WorkManager for offline-syncing apps. |
| [android-google-workspace-expert](skills/android-google-workspace-expert/SKILL.md) | 🗓️ **New** | Google Drive, Calendar, and Workspace APIs. |

### 5. Quality, Testing & Operations
| Skill | Status | Description |
| :--- | :--- | :--- |
| [android-unit-testing](skills/android-unit-testing/SKILL.md) | 🧪 Stable | JUnit 5, MockK, and Flow testing. |
| [android-screenshot-testing](skills/android-screenshot-testing/SKILL.md) | 📸 Stable | Paparazzi & Roborazzi visual regression. |
| [android-build-verification](skills/android-build-verification/SKILL.md) | 🛠️ **New** | Mandatory schema and compilation checks. |
| [android-performance-audit](skills/android-performance-audit/SKILL.md) | 🚀 Stable | Profiling, Memory leaks, and Startup optimization. |
| [android-lint-and-quality](skills/android-lint-and-quality/SKILL.md) | 🔍 **New** | Static analysis and standard coding enforcement. |
| [android-detekt-expert](skills/android-detekt-expert/SKILL.md) | 🔎 Stable | Deep logic analysis and code smell detection. |
| [android-ktlint-formatting](skills/android-ktlint-formatting/SKILL.md) | 🖋️ **New** | Enforce Android coding style via KtLint. |
| [android-code-review-expert](skills/android-code-review-expert/SKILL.md) | 🧐 Stable | Expert PR review framework for Android. |
| [android-accessibility](skills/android-accessibility/SKILL.md) | ♿ Stable | WCAG compliance and TalkBack support. |
| [android-adb-terminal](skills/android-adb-terminal/SKILL.md) | ⌨️ Stable | ADB automation and device management. |

---

## 🏅 Case Study: Building the Example App with AI

We used these exact AI Agent Skills to build the included `example-todo-app`. By enforcing these strict guidelines, the AI autonomously delivered a production-grade Android application without hallucinating legacy APIs.

* **Architecture:** Guided by `android-clean-architecture` and `android-offline-first`, the AI built a robust Room Database, mapping strictly to domain models.
* **UI & Aesthetics:** Through `android-design-system-m3` and `android-motion-animations`, the app features Dynamic Material You coloring and smooth FAB transformations, ensuring visual excellence.
* **Concurrency:** Using `android-coroutines-expert`, the AI correctly handled Dispatchers and avoided memory leaks.

---

## 🏗️ Project Setup (`example-todo-app`)

The `example-todo-app/` directory contains a reference implementation using many of these skills.

### Prerequisites
- **Android Studio Ladybug** (or newer)
- **JDK 17+**
- **Git**

### Step-by-Step Setup
1. **Clone the Repo**
   ```bash
   git clone https://github.com/vprasad-v/awesome-android-ai-agent-skills.git
   cd awesome-android-ai-agent-skills
   ```
2. **Configure SDK Path**
   Create a `local.properties` file in the project root (or let Android Studio generate it):
   ```properties
   sdk.dir=/path/to/your/android/sdk
   ```
3. **Build the Project**
   ```bash
   ./gradlew assembleDebug
   ```
4. **Run Unit Tests**
   ```bash
   ./gradlew test
   ```

---

## 🤝 How to use with your AI Agent

Point your agent (Antigravity, Claude Code, etc.) to the `skills/` directory.

**Example Prompt**:
> "I want to build a feature that syncs tasks with Google Calendar. Use the patterns in `skills/android-google-workspace-expert/SKILL.md` and ensure concurrency follows `skills/android-coroutines-expert/SKILL.md`."

Built with ❤️ for the Android Community.
