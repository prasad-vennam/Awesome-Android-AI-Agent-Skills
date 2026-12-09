---
name: android-modernization
description: "Use when migrating an existing Android project to newer tooling or architecture, such as Java to Kotlin, XML to Jetpack Compose, RxJava to Coroutines and Flow, Dagger to Hilt, legacy architecture to Clean Architecture, or Gradle and Android Gradle Plugin upgrades, without changing app behavior."
category: development
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@modernization"
    - "java-to-kotlin"
    - "rxjava-to-flow"
    - "dagger-to-hilt"
    - "agp-upgrade"
---

# Android Modernization 🔄

Migrate existing Android code in small, verified steps. The app must behave the same after each step. Modernization that changes behavior is a rewrite, and it needs a different plan.

## ⚡ When to Use

- **Language migration**: Converting Java classes or files to Kotlin.
- **UI migration**: Moving XML layouts and Fragments to Jetpack Compose.
- **Reactive migration**: Replacing RxJava chains, or `LiveData`, with Coroutines and Flow.
- **DI migration**: Replacing hand-written Dagger components with Hilt.
- **Architecture migration**: Moving a tangled codebase toward layered Clean Architecture.
- **Build migration**: Upgrading Gradle, Android Gradle Plugin (AGP), Kotlin, or replacing `kapt` with KSP.

## 🏗️ Core Rules

### 1. Inventory Before Migrating

Count what you are migrating and where it lives. Use the counts to set the scope and to track progress.

```bash
rg -l "extends (AppCompat)?Activity|extends Fragment" --glob "*.java" | wc -l
rg -l "import io.reactivex" --glob "*.kt" --glob "*.java" | wc -l
rg -l "@Component|@Subcomponent|DaggerAppComponent" --glob "*.java" --glob "*.kt" | wc -l
```

Plan the work as a list of slices. Each slice is one module, feature, or screen that can be migrated and verified alone.

### 2. Write Characterization Tests First

Before changing code, write tests that capture the current behavior, including the bugs you know about. These tests tell you when a migration changed something.

- Unit tests for ViewModels, repositories, and mappers.
- Compose or Espresso tests for screens you are about to rewrite.
- Note any behavior the tests do not cover and verify it by hand.

### 3. One Migration Per Change

- Don't combine a language migration, a UI rewrite, and a DI change in one pull request.
- Keep each slice behind the same public interface so callers don't change at the same time.
- Build and run tests after every slice.

### 4. Java to Kotlin

- Convert one file at a time with the IDE, then fix the output by hand. The converter output is a starting point, not finished code.
- Check nullability. Java platform types (`String!`) can become nulls in Kotlin, so add explicit `?` only where the value can really be null.
- Keep Java callers working. Use `@JvmStatic`, `@JvmField`, or `@JvmOverloads` where Java code calls the API.
- Replace `static` helpers with top-level functions or companion objects, and remove the Java file only after all callers are updated.

### 5. XML to Jetpack Compose

- Migrate one screen or one reusable component at a time.
- Host Compose inside existing views with `ComposeView`, and host views inside Compose with `AndroidView`. See [View and Compose Interop](../android-view-compose-interop/SKILL.md).
- Keep the existing theme in place until the Compose screens are finished. Then unify the theme. See [Jetpack Compose](../android-jetpack-compose/SKILL.md).
- Remove the XML layout only after no code refers to its IDs.

### 6. RxJava to Coroutines and Flow

- Add the bridge artifact `org.jetbrains.kotlinx:kotlinx-coroutines-rx3` (or the `rx2`/`rx3` variant that matches your RxJava version) and convert at the edges first. Convert the data layer, then the ViewModel, then the UI.
- Use `await()` to turn a `Single`, `Maybe`, or `Completable` into a suspend function. Use `asFlow()` to turn an `Observable` or `Flowable` into a `Flow`.
- Replace `subscribeOn` and `observeOn` with `withContext(Dispatchers.IO)` and the appropriate collection context.
- Replace `CompositeDisposable` with a `Job` or a `viewModelScope` that cancels automatically.
- Remove the RxJava dependency only after no module imports it.

### 7. LiveData to StateFlow

- Expose `StateFlow` from ViewModels. Collect it with `collectAsStateWithLifecycle()` in Compose or `repeatOnLifecycle` in views.
- `StateFlow` requires an initial value and skips equal values, so check any code that relied on `LiveData` emitting duplicates.

### 8. Dagger to Hilt

- Put `@HiltAndroidApp` on the `Application`, `@AndroidEntryPoint` on each Activity and Fragment, and `@HiltViewModel` with `@Inject constructor` on each ViewModel.
- Move `@Provides` and `@Binds` into modules annotated with `@InstallIn` that match each binding's lifetime (`SingletonComponent`, `ActivityRetainedComponent`, and so on).
- Remove the hand-written components only after the Hilt graph provides every binding they used.
- See [Dependency Injection with Hilt](../android-dependency-injection-hilt/SKILL.md).

### 9. Legacy Architecture to Clean Architecture

- Don't move everything at once. Wrap one feature at a time: create its domain interfaces and use cases, then point the old code at them.
- Keep the old and new paths working side by side until the old path has no callers. Then delete it.
- See [Clean Architecture](../android-clean-architecture/SKILL.md).

### 10. Gradle and AGP Upgrades

- Read the release notes for the target AGP, Gradle, and Kotlin versions. Check their compatibility table before changing any version.
- Upgrade in this order: Gradle wrapper, then AGP, then Kotlin and KSP, then libraries.
- Move versions into `gradle/libs.versions.toml` if they are still hardcoded.
- Replace `kapt` with `ksp` for Room, Hilt, and Moshi where the library supports it. Check each library's KSP support before switching. For AGP 9, use KSP 2.3.6 or higher and Hilt 2.59.2 or higher.
- Run a build after each step: `./gradlew assembleDebug`. Don't run the `clean` task for routine verification.
- See [Gradle Expert](../android-gradle-expert/SKILL.md).

### 11. Remove Dead Code Last

- Delete the old code only after the new code has no callers and tests pass.
- Remove the old dependency from the build file after the last import is gone.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Treating the IDE's Java-to-Kotlin conversion as finished. It often keeps Java patterns that should be idiomatic Kotlin.
- **Trap**: Removing RxJava while some module still imports it. The build will fail, or worse, a transitive dependency will still need it.
- **Trap**: Changing behavior during a migration. Keep behavior identical and file separate changes for fixes.
- **Trap**: Switching `kapt` to `ksp` without checking library support. Some processors do not support KSP yet.
- **Trap**: Upgrading AGP and Kotlin together without checking the compatibility table. Mismatched versions fail with unclear errors.
- **Trap**: Deleting a legacy class before its Hilt or Dagger replacement covers every binding.

## 🧪 Verification

- [ ] Characterization tests existed before the change and still pass.
- [ ] Each change migrates one slice and can be reviewed alone.
- [ ] `./gradlew assembleDebug` and `./gradlew testDebugUnitTest` pass after each slice.
- [ ] The migrated screens or flows behave the same as before, including rotation and process death.
- [ ] No legacy import, dependency, or XML layout is left without a caller that is also being removed.

## 🔗 Related Resources

- [Jetpack Compose](../android-jetpack-compose/SKILL.md)
- [View and Compose Interop](../android-view-compose-interop/SKILL.md)
- [Coroutines Expert](../android-coroutines-expert/SKILL.md)
- [Dependency Injection with Hilt](../android-dependency-injection-hilt/SKILL.md)
- [Clean Architecture](../android-clean-architecture/SKILL.md)
- [Gradle Expert](../android-gradle-expert/SKILL.md)
- [Repository Exploration](../android-repo-exploration/SKILL.md)
