# Awesome Android AI Agent Skills 🤖📱

A curated collection of **AI Agent Skills** designed for modern Android development. These skills empower AI agents (like Antigravity, Claude Code, or custom subagents) to build, test, and maintain Android applications using industry-standard practices.

## 🌟 Why this repository?

Modern Android development is complex, involving Jetpack Compose, Clean Architecture, Dependency Injection (Hilt/Koin), and advanced Gradle configurations. This repository provides a set of structured **Skills** that:

- **Codify Best Practices**: Enforce Google's recommended architecture and modern Kotlin patterns.
- **Automate Workflows**: Provide ready-to-use scripts for ADB, testing, and modularization.
- **Enhance Agent Intelligence**: Give your AI coding partner the specific context and tools it needs for Android excellence.

## 🛠️ Available Skills

| Category      | Skill                                                                    | Status     | Description                                              |
| ------------- | ------------------------------------------------------------------------ | ---------- | -------------------------------------------------------- |
| **Foundation** | [android-jetpack-compose](skills/android-jetpack-compose/SKILL.md)       | 🎨 Stable  | UI building, custom themes, and animations with Compose. |
| **Logic**     | [android-clean-architecture](skills/android-clean-architecture/SKILL.md) | 🏗️ Stable  | MVI/MVVM patterns, Domain/Data/UI separation.            |
| **Data**      | [android-offline-first](skills/android-offline-first/SKILL.md)           | 📡 Stable  | Room + WorkManager for offline data synchronization.     |
| **Build**     | [android-gradle-expert](skills/android-gradle-expert/SKILL.md)           | 🛠️ Stable  | Version Catalog, Convention Plugins, and Modularization. |
| **Testing**   | [android-unit-testing](skills/android-unit-testing/SKILL.md)             | 🧪 Stable  | JUnit 5, MockK, and Flow testing strategies.             |
| **Testing**   | [android-screenshot-testing](skills/android-screenshot-testing/SKILL.md) | 📸 Stable  | Paparazzi & Roborazzi for visual regression.             |
| **Performance**| [android-performance-audit](skills/android-performance-audit/SKILL.md)   | 🚀 Stable  | Profiling, memory leak detection, and startup speed.      |
| **Security**  | [android-security-hardened](skills/android-security-hardened/SKILL.md)   | 🛡️ Stable  | Biometrics, KeyStore, and data encryption.               |
| **UI/UX**     | [android-design-system-m3](skills/android-design-system-m3/SKILL.md)     | 🎨 **New**  | Material 3 themes, custom tokens, and dynamic color.     |
| **UI/UX**     | [android-motion-animations](skills/android-motion-animations/SKILL.md)   | 🎭 **New**  | Shared element transitions and physics-based motion.     |
| **UI/UX**     | [android-adaptive-layouts](skills/android-adaptive-layouts/SKILL.md)     | 📱 **New**  | Tablets, foldables, and responsive multi-pane UI.        |
| **UI/UX**     | [android-custom-drawing-canvas](skills/android-custom-drawing-canvas/SKILL.md) | ✏️ **New**  | Custom charts, pixel-level graphics, and AGSL shaders.   |
| **UI/UX**     | [android-media-and-image-expert](skills/android-media-and-image-expert/SKILL.md) | 🎞️ **New**  | High-performance loading with Coil and Media3 video.     |
| **UI/UX**     | [android-design-to-code](skills/android-design-to-code/SKILL.md)         | 📐 **New**  | Figma translation and pixel-perfect implementation.      |
| **Inclusion** | [android-accessibility](skills/android-accessibility/SKILL.md)           | ♿ Stable  | WCAG compliance, TalkBack, and semantic tags.            |
| **Cross-Plat**| [android-kmp-shared](skills/android-kmp-shared/SKILL.md)               | 🌍 Beta    | Kotlin Multiplatform (KMP) shared modules.               |
| **Quality**   | [android-code-review-expert](skills/android-code-review-expert/SKILL.md) | 🧐 Stable  | Rigorous PR review framework for Android.                |
| **Quality**   | [android-detekt-expert](skills/android-detekt-expert/SKILL.md)           | 🔍 Stable  | Advanced logic analysis and code smell detection.        |
| **Quality**   | [android-ktlint-formatting](skills/android-ktlint-formatting/SKILL.md)   | 🧹 Stable  | Official Android style guide and reformatting.           |
| **Quality**   | [android-lint-and-quality](skills/android-lint-and-quality/SKILL.md)     | 🧹 Stable  | Overall Detekt, KtLint, and custom Lint aggregator.      |
| **Operations**| [android-adb-terminal](skills/android-adb-terminal/SKILL.md)             | ⌨️ Stable  | ADB automation, Logcat, and device management.           |

## 🚀 How to use

Clone this repository and point your AI Agent to the `skills/` directory. If you are using **Antigravity** or **Claude Code**, you can copy these skills to your local config or reference them directly.

```bash
git clone https://github.com/vprasad-v/awesome-android-ai-agent-skills.git
```

## 📜 Standards

Each skill follows the **Agent Skill Excellence** standards:

- **Triggers**: optimized "Use when..." descriptions.
- **Patterns**: Modern Android (Kotlin 2.0+, Compose, Coroutines).
- **Automation**: Includes bash/python scripts for common tasks.

## 🤝 Contributing

Contributions are welcome! If you have a skill that solves a specific Android problem (e.g., Bluetooth, CameraX, WearOS), please submit a PR.

---

Built with ❤️ for the Android Community.
