# Changelog

All notable changes to this project are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). The project does not use version numbers yet; entries are grouped under `Unreleased` until the first tagged release.

## [Unreleased]

### Added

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
