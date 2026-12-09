# Changelog

All notable changes to this project are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). New changes are grouped under `Unreleased` until the next tagged release.

## [Unreleased]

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
