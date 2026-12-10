# Changelog

All notable changes to this project are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). New changes are grouped under `Unreleased` until the next tagged release.

## [Unreleased]

### Fixed

- The npm CLI entrypoint is executable, preventing `npx awesome-android-ai-agent-skills` from failing with `Permission denied`.

## [0.3.1] - 2026-12-10

### Fixed

- Antigravity skills install to `.agents/skills/`, not `.agent/skills/`. The 0.3.0 entry had the old path. `.agent` is the legacy location.
- Gradle guidance for AGP 9: AGP 9.0 requires Gradle 9.1.0 or later, and AGP 9.5 requires Gradle 9.6.0 or later. The `gradle-expert` skill now states these minimums.
- Screenshot testing: Paparazzi 2.0.0-alpha05.1 or later is needed for AGP 9.0. The earlier note that alpha04 was required for Gradle 9 was incorrect.
- Trigger keywords that collided across skills were removed from `android-jetpack-compose`, `android-passkeys-credential-manager`, `android-google-workspace-expert`, and `android-offline-first`. `npm run validate` reports no collisions.
- Technical accuracy corrections across the skills, based on official Android, Gradle, SQLite, and library documentation.
- Connectivity: `CONNECTIVITY_ACTION` is not delivered to manifest receivers for apps targeting API 24 and higher. `getProcessDefaultNetwork` and `setProcessDefaultNetwork` are replaced by `getBoundNetworkForProcess()` and `bindProcessToNetwork`.
- Background execution: `canScheduleExactAlarms()` is guarded for API 31 and higher. The skill names `SCHEDULE_EXACT_ALARM` and `USE_EXACT_ALARM`, and notes that `SCHEDULE_EXACT_ALARM` is denied by default for most new installs on Android 14 and higher.
- Offline-first: the repository maps entities to domain models before it returns a Flow. The broadcast advice now uses `NetworkCallback`. The `REPLACE` note says that delete triggers can fire.
- Security: `androidx.security:security-crypto` is marked deprecated as of 1.1.0-beta01. The `MasterKey` and `EncryptedSharedPreferences` example is labelled legacy.
- Lint and quality: the `lint { }` block sits inside `android { }`. The ktlint tasks need a ktlint Gradle plugin. The Detekt plugin IDs are given for 1.x and 2.x.
- Room: enums are removed from the list of types that need a `@TypeConverter`.
- Sensors: the `registerListener` overload with `samplingPeriodUs` is available from API 9.
- WebView: `setSafeBrowsingAllowlist` is wrapped in a `WebViewFeature` check. The `onRelease` prose matches the `destroy()` code.
- Media and playback: Media3 playback names the `mediaPlayback` foreground service type and `FOREGROUND_SERVICE_MEDIA_PLAYBACK`. The Coil 3 package note is added. Macrobenchmark no longer says it generates Baseline Profiles.
- Other skills: the AppFunctions sample no longer uses `isEnabled`. Bluetooth peripheral mode names `BLUETOOTH_ADVERTISE`. The sqlite-vec claims in `android-rag-local` are scoped to what was verified. The Wear Compose focus replacement is stated from the release notes. The SDUI skill no longer lists Epoxy as an SDUI library. The motion checklist uses "Remove animations". The speech recognizer note says to create it on the main thread.
- Technical accuracy follow-ups: navigation-compose examples use 2.10.2, the latest stable. Health Connect pins `connect-client` 1.1.0, the first stable release. The `keycode 82` claim is device-specific. AppFunctions replaces the `isEnabled` metadata with `AppFunctionState` (1.0.0-alpha11). Media3 picture-in-picture wording applies to the playing Activity. The design-to-code shadow trap no longer contradicts its rule. Enterprise security treats Play Integrity as one signal, verified on a backend. Accessibility uses `@PreviewFontScale`, the only preview annotation in `ui-tooling-preview` 1.13.1. The KMP note says `Flow.collect` compiles to Swift completion handlers. Retrofit explains that `runBlocking` in an `Authenticator` holds a dispatcher slot.

### Added

- `npm run validate` and `npm run matrix` scripts for skill validation and README matrix generation.
- `docs/model-knowledge-verification.json`, which records the status and evidence for the 59 model-knowledge-only audit findings. Most findings that are not verified are still open.

## [0.3.0] - 2026-12-09

### Added

- `install --agent <name>` option with five adapters in `cli/agents.js`: `claude` (default, `.claude/skills/`), `copilot` (`.github/skills/` plus `.github/copilot-instructions.md`), `cursor` (`.cursor/skills/` plus `.cursor/rules/android-skills.mdc`), `antigravity` (`.agent/skills/`), and `other` (`.agents/skills/` plus `AGENTS.md`). Index files keep any text outside their managed block.

### Changed

- `install` takes its default folder from the selected agent instead of a fixed `.claude/skills/`. Claude installs are unchanged.
- The CLI and tests share one skill-folder lookup, `listSkillFolders`, so `list` and `install` always agree.
- `scripts/validate_skills.py` parses the YAML frontmatter instead of searching the whole file. It validates required fields and types, requires `name` to match the folder name, checks `category`, `risk`, `source`, and `date_added`, requires a "Use when" description, rejects duplicate or padded triggers, warns on triggers shared across skills, and fails on broken relative links. It still uses only the standard library.
- `CONTRIBUTING.md` describes the validator's checks and explains that `ai-native` also covers on-device AI skills with the `android-` prefix.

### Fixed

- `android-sdui-compose` description now starts with "Use when" so it passes the validator.

## [0.2.0] - 2026-12-09

### Added

- Android skills: `android-repo-exploration`, `android-debugging-expert`, `android-modernization`, `android-feature-implementation`, `android-privacy-compliance`, `android-compose-design-system`.
- Android skills: `android-process-lifecycle`, `android-release-readiness`, `android-dependency-audit`, `android-api-compatibility`, `android-test-strategy`.
- Agent-engineering skills in the `ai-native` category: `agent-task-planning`, `agent-context-engineering`, `agent-codebase-navigation`, `agent-verification-gates`, `agent-regression-analysis`, `agent-technical-documentation`.

### Changed

- Folded related guidance into existing skills: memory-leak diagnosis into `android-performance-audit`, app startup measurement into `android-macrobenchmark`, the accessibility audit procedure into `android-accessibility`, app size budgets into `android-ci-cd-expert` and shrinking guidance into `android-enterprise-security`, and architecture decisions into `android-clean-architecture`.
- `CONTRIBUTING.md` documents the `agent-` prefix and the `ai-native` category.
- Regenerated `SKILLS.md`, `.github/copilot-instructions.md`, and `README.md`.
- Material 3 shapes and design-to-code spacing now point to `MaterialTheme.shapes` and `AppSpacing` tokens instead of inline values.
- npm releases now use trusted publishing (OIDC) from the `publish.yml` workflow, so no npm token is stored in the repository.

## [0.1.0] - 2026-12-08

### Added

- npm package `awesome-android-ai-agent-skills` with a zero-dependency CLI: `install` (with `--dir`, `--skill`, and `--force`), `list`, `--help`, and `--version`.
- GitHub Actions workflow that publishes to npm with provenance on `v*` tags.
- Four Android skills: `android-appfunctions`, `android-connectivity`, `android-sensors`, and `android-view-compose-interop`.
- Skills for Hilt, Room and DataStore, notifications, Navigation 3, and WebView.
- Server-Driven UI skill, `android-sdui-compose`, and a roadmap phase for it.
- `SECURITY.md`, `CODE_OF_CONDUCT.md`, and this changelog.

### Changed

- Standardized every skill on the `skills/TEMPLATE.md` format.
- Regenerated the README skill matrix (65 skills) and the `SKILLS.md` catalog.
- Fixed the setup links in the README to point at `vennamprasad/Awesome-Android-AI-Agent-Skills`.

### Removed

- `example-todo-app/` sample project, along with its Android CI workflows (`android.yml`, `android-verify.yml`) and the README case-study and setup sections that described it. The `skill_validation.yml` workflow remains.
