# 🗺️ Awesome Android AI Agent Skills - Roadmap

Our vision is to make this repository the **de facto standard** for AI-assisted Android Development. When a developer asks an AI IDE (like Cursor, Windsurf, or GitHub Copilot) to "build an Android feature," the AI should leverage these exact skills to ensure the code is robust, performant, and correctly architected.

Here is the current focus and future direction of the project:

## 🗂️ Phase 1: Foundation & Architecture (Current)
- [x] Base Jetpack Compose skills (`android-jetpack-compose`, `android-motion-animations`)
- [x] Clean Architecture, Domain Layer, and Data Layer paradigms
- [x] Navigation patterns with Type-Safe Kotlin Serialization
- [x] Testing foundations (Screenshot testing, Unit testing)
- [x] Comprehensive Skill Catalog (`SKILLS.md`)

## 🤖 Phase 2: Advanced AI-Native Android Skills (Up Next)
With the rise of on-device ML and Edge AI, agents need to know how to integrate these capabilities seamlessly.
- [ ] **Gemini Nano On-Device Integration**: Best practices for integrating AICore and Gemini Nano.
- [ ] **RAG on Android**: Implementing Retrieval-Augmented Generation using local SQLite/Vector databases.
- [ ] **CameraX & ML Kit**: Seamless integration of CameraX with Google ML Kit for vision tasks.
- [ ] **On-Device Speech & Translation**: Patterns for local STT/TTS without cloud latency.

## 📈 Phase 3: Performance & Enterprise Scale
- [ ] **Macrobenchmark & Baseline Profiles**: Agent skills for automatically generating performance profiles.
- [ ] **Enterprise Security Rules**: Deep-dive skills for banking and healthcare apps (ProGuard rules, DexGuard, Root detection).
- [ ] **KMP (Kotlin Multiplatform) Expansion**: Expanding `android-kmp-shared` to cover specific Compose Multiplatform iOS/Web edge-cases.

## 🛠️ Phase 4: CI/CD & Automation
- [ ] **Automated Skill Validation**: CI scripts to ensure new skills follow the strict `TEMPLATE.md`.
- [ ] **GitHub Copilot "Rules" generator**: An automated way to export this catalog directly into `.github/copilot-instructions.md`.

---
*Got ideas for the roadmap? Open an issue or start a discussion to propose a new direction!*
