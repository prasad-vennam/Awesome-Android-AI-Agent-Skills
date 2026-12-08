# Changelog

All notable changes to this project are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). New changes are grouped under `Unreleased` until the next tagged release.

## [Unreleased]

## [1.0.0] - 2026-12-08

### Changed

- First stable release. The CLI and the skill set are unchanged from 0.1.0.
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
