---
name: android-dependency-audit
description: "Use when auditing Gradle dependencies for outdated versions, known vulnerabilities, version conflicts, and unused libraries before a release or a dependency upgrade."
category: quality
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@dependency-audit"
    - "dependency-conflict"
    - "dependencyInsight"
    - "vulnerable-dependency"
    - "unused-dependency"
---

# Android Dependency Audit 📦

Audit what the app ships, not what the build files declare. Declarations hide transitive versions, and the release classpath is the only list that matters for the store build.

## ⚡ When to Use

- Before a release or a dependency upgrade.
- A library has a reported vulnerability.
- The build reports version conflicts, or the app size grew without a clear cause.
- Removing libraries that are no longer used.

## 🏗️ Core Rules

### 1. Read the Resolved Release Classpath

```bash
./gradlew :app:dependencies --configuration releaseRuntimeClasspath
./gradlew :app:dependencyInsight --dependency okhttp --configuration releaseRuntimeClasspath
```

- Use `--configuration releaseRuntimeClasspath` so debug and test-only libraries don't appear in the audit.
- `dependencyInsight` shows why a version was selected. Use it before you change a version.
- Pipe long output through `grep` for the library you're checking.

### 2. Check for Known Vulnerabilities

- Run a dependency scanner in CI. For example, the OWASP Dependency-Check Gradle plugin adds a `dependencyCheckAnalyze` task when it's applied.
- Use an update bot such as Dependabot or Renovate to open upgrade pull requests.
- Triage each finding. Note whether the vulnerable code path is reachable in the app. A finding in an unused path needs a note, not an emergency upgrade.

### 3. Keep Versions in One Place

- Declare versions in `gradle/libs.versions.toml`. Hardcoded versions in module build files cause drift.
- Use a BOM, such as the Compose BOM or the Firebase BOM, so libraries in one family stay aligned.

### 4. Remove Unused Dependencies

- Search for imports before removing a library: `rg -n "import com.example.library" --glob "*.kt"`.
- Check libraries with no imports. Some are loaded by reflection or by a service loader, and they never show up in a search.
- Remove one library per change, then run the release build.

### 5. Upgrade Deliberately

- Upgrade one family at a time, and read its release notes first.
- After each upgrade, run unit tests and a release build.
- For Gradle, AGP, and Kotlin, follow the order in [Modernization](../android-modernization/SKILL.md).

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Quoting the latest version number from memory. Check Google Maven or Maven Central.
- **Trap**: Auditing only declared dependencies. Transitive versions are what ships.
- **Trap**: Running `dependencies` without `--configuration`. It prints every configuration, including test ones.
- **Trap**: Removing a library that only reflection or a service loader uses.
- **Trap**: Forcing a version with `resolutionStrategy.force` without knowing why the conflict exists.

## 🧪 Verification

- [ ] The audit used the release classpath.
- [ ] Each vulnerability finding was triaged, with reachability noted.
- [ ] Versions live in `libs.versions.toml`, with no hardcoded versions in module files.
- [ ] `testDebugUnitTest` and `assembleRelease` pass after each upgrade.

## 🔗 Related Resources

- [Gradle Expert](../android-gradle-expert/SKILL.md)
- [Modernization](../android-modernization/SKILL.md)
- [Release Readiness](../android-release-readiness/SKILL.md)
- [Repository Exploration](../android-repo-exploration/SKILL.md)
