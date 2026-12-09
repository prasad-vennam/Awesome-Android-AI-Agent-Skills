---
name: android-repo-exploration
description: "Use when starting work in an unfamiliar Android repository and you need to identify modules, dependencies, navigation, architecture, conventions, or how a feature flows across modules before making changes."
category: architecture
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@repo-exploration"
    - "architecture-map"
    - "codebase-onboarding"
    - "module-graph"
    - "feature-trace"
---

# Android Repository Exploration 🗺️

Build an accurate map of an Android codebase before editing it. Every claim in the map must come from code or build files you have read, not from guesses about how Android projects usually look.

## ⚡ When to Use

- **First task in a repo**: You have no prior context about its modules or structure.
- **Before a feature or fix**: You need to know which modules and layers a change touches.
- **Tracing a flow**: You need to follow a user action from a screen to the data layer.
- **Onboarding documentation**: You need to produce an architecture overview.

## 🏗️ Core Rules

### 1. Read Build Files First

Build files define the module structure. Read them before any source files.

- `settings.gradle.kts` (or `settings.gradle`): the module list, via `include(...)`.
- `build.gradle.kts` in each module: plugins, namespace, and dependencies.
- `gradle/libs.versions.toml`: the version catalog, which shows what libraries the project uses.
- `build-logic/` or `buildSrc/`: convention plugins that define shared module setup.

Confirm the module graph with Gradle instead of inferring it:

```bash
./gradlew projects
./gradlew :app:dependencies --configuration debugRuntimeClasspath
```

Pipe long dependency output through `grep` for the module you care about.

### 2. Classify Each Module

For each module, record its type and responsibility:

- **app**: entry point, `Application` class, top-level navigation host.
- **feature**: screens, ViewModels, and feature-specific UI.
- **core / common**: shared utilities, design system, networking, or database setup.
- **data**: repository implementations, data sources, DTOs, and mappers.
- **domain**: models, use cases, and repository interfaces. Check for Android imports here; a domain module that imports `android.*` breaks the layering.

Map the dependencies between modules. Note any cycles or features that depend on each other directly.

### 3. Map Navigation

Find the navigation entry points, which depend on the navigation library in use:

```bash
rg -n "NavHost|NavDisplay|composable<|@Serializable" --glob "*.kt"
rg -n "navigation" --glob "*.xml" -l
```

- Jetpack Navigation Compose: `NavHost` and typed routes (`composable<Route>`).
- Navigation 3: `NavDisplay` and entry providers.
- Fragment-based apps: `res/navigation/*.xml` nav graphs.

Record each route and the screen it opens.

### 4. Map Dependency Injection

```bash
rg -n "@HiltAndroidApp|@Module|@InstallIn|@Provides|@Binds|startKoin|module \{" --glob "*.kt"
```

Record the DI framework, where the graph root lives, and which modules provide which bindings.

### 5. Discover Conventions

Conventions are the rules the existing code already follows. Look for them in:

- `README.md`, `CONTRIBUTING.md`, and any `AGENTS.md` or `CLAUDE.md`.
- Lint and formatting config: `detekt.yml`, `.editorconfig`, `lint.xml`.
- Recurring patterns in existing files: state holder shape, naming of ViewModels and use cases, error handling, and test style.

Match the conventions you find. Don't introduce a new pattern because it's more familiar.

### 6. Trace a Feature End to End

Pick one feature or user action and follow it through the layers:

1. Entry point: the route or screen composable.
2. ViewModel: state, events, and the use cases it calls.
3. Domain: use case and repository interface.
4. Data: repository implementation, data source, and API or database call.
5. DI wiring: the binding that connects the interface to the implementation.

Search by symbol name, not by file name. Start with the screen or class name and follow references with `rg`.

### 7. Skip Generated and Build Output

Ignore `build/`, `generated/`, `.gradle/`, and `.idea/`. Generated code can look like real architecture and mislead the map.

## 🗂️ Output: Architecture Map

Produce the map in this order. Keep each section short and cite file paths for every claim.

1. **Modules**: a table with module, type, and responsibility.
2. **Dependency graph**: which modules depend on which, plus any violations of the layering.
3. **Navigation**: routes, the host that owns them, and the screens they open.
4. **Dependency injection**: framework, graph roots, and key bindings.
5. **Feature trace**: the path for the feature you traced, layer by layer.
6. **Conventions**: patterns the team follows, each with one example file.
7. **Open questions**: anything you could not confirm from the code.

Save the map to a file only if the user asks for one.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Assuming a module structure from the project name. Read `settings.gradle.kts` instead.
- **Trap**: Trusting docs over code. A README can describe an architecture the code no longer follows. Report the discrepancy.
- **Trap**: Listing every file. Trace one feature deeply rather than skimming everything.
- **Trap**: Editing code during exploration. Exploration is read-only until the plan is agreed.
- **Trap**: Mapping generated code as hand-written architecture.

## 🧪 Verification

- [ ] Every module in the map appears in `settings.gradle.kts` or the Gradle `projects` output.
- [ ] Every claim has a file path or command output behind it.
- [ ] The traced feature was followed through the actual call chain, not reconstructed from naming.
- [ ] Open questions are listed rather than filled with assumptions.

## 🔗 Related Resources

- [Clean Architecture](../android-clean-architecture/SKILL.md)
- [Navigation Expert](../android-navigation-expert/SKILL.md)
- [Dependency Injection with Hilt](../android-dependency-injection-hilt/SKILL.md)
- [Gradle Expert](../android-gradle-expert/SKILL.md)
- [Feature Implementation](../android-feature-implementation/SKILL.md)
