---
name: android-dependency-injection-hilt
description: "Use when setting up or changing dependency injection in an Android app with Hilt: Application and Activity setup, ViewModel injection, modules, bindings, scopes, and Hilt tests."
category: architecture
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@hilt"
    - "dependency-injection"
    - "hilt-android"
    - "hilt-viewmodel"
    - "dagger-module"
    - "install-in"
---

# Android Dependency Injection with Hilt 💉

Hilt is the standard dependency injection library for Android. It builds on Dagger and generates the component graph at compile time, tied to Android lifecycles. This skill covers the setup and the patterns that agents most often get wrong. The short setup in the [Clean Architecture skill](../android-clean-architecture/SKILL.md) is the starting point. This skill covers the rest.

## ⚡ When to Use

- **Project Setup**: Adding Hilt to a new or existing app, or fixing a build that fails with missing `_HiltComponents` or `Hilt_` classes.
- **ViewModel Injection**: Injecting repositories and use cases into `@HiltViewModel` classes.
- **Bindings**: Mapping an interface to an implementation, or providing a third-party class.
- **Scopes**: Deciding between singleton, activity, and ViewModel lifetimes.
- **Testing**: Replacing real bindings with fakes in instrumented tests.

## 🏗️ Core Rules / Pillars

### 1. Setup

- **Dependency**: Use these versions, or the ones your version catalog pins. Check them against the release notes before you upgrade.
  - `com.google.dagger:hilt-android:2.61`
  - `com.google.dagger:hilt-compiler:2.61` (KSP. Use `hilt-android-compiler` only with kapt.)
  - `androidx.hilt:hilt-navigation-compose:1.4.0` (for `hiltViewModel()` in Compose)
- **Plugin**: Apply `com.google.dagger.hilt.android` in the module `build.gradle.kts`, together with `com.google.devtools.ksp`.
- **Pattern**: Annotate the `Application` with `@HiltAndroidApp` and register it in the manifest with `android:name=".BaseApplication"`. Without the manifest entry, the Hilt graph is never created.
- **Pattern**: Annotate each Activity that uses injected objects with `@AndroidEntryPoint`. Compose screens get their ViewModels through the owning Activity, which is annotated.

### 2. ViewModels and Constructor Injection

- **Pattern**: Annotate ViewModels with `@HiltViewModel` and a `@Inject constructor`. Obtain them in Compose with `hiltViewModel()`.
- **Anti-Pattern**: Do not create ViewModels with `ViewModelProvider(this)` in a Hilt-enabled screen. The factory skips injection.
- **Implementation**:
  ```kotlin
  @HiltViewModel
  class TasksViewModel @Inject constructor(
      private val tasksRepository: TasksRepository,
  ) : ViewModel()

  @Composable
  fun TasksRoute(viewModel: TasksViewModel = hiltViewModel()) {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      TasksScreen(uiState = uiState)
  }
  ```

### 3. Bindings and Modules

- **Pattern**: Use `@Binds` in an `abstract class` to map an interface to its implementation. It generates no code at runtime.
- **Pattern**: Use `@Provides` in an `object` for classes you do not own, such as Retrofit, Room, or DataStore.
- **Implementation**:
  ```kotlin
  @Module
  @InstallIn(SingletonComponent::class)
  abstract class RepositoryModule {
      @Binds
      abstract fun bindTasksRepository(impl: OfflineTasksRepository): TasksRepository
  }

  @Module
  @InstallIn(SingletonComponent::class)
  object DatabaseModule {
      @Provides
      @Singleton
      fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
          Room.databaseBuilder(context, AppDatabase::class.java, "app.db").build()
  }
  ```
- **Guiderail**: Use `@ApplicationContext` to inject a `Context` into singletons. Never inject an Activity context into a `@Singleton`, because that leaks the Activity.

### 4. Scopes and Components

- **Guiderail**: Pick the narrowest scope that fits the lifetime. Use `@Singleton` (in `SingletonComponent`) for database, network, and repository instances. Use `@ViewModelScoped` for per-ViewModel objects. Use `@ActivityRetainedScoped` for objects that must outlive configuration changes but not the Activity.
- **Anti-Pattern**: Do not mark a ViewModel's dependencies `@Singleton` unless they are shared on purpose. Shared state leaks between screens.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `@HiltViewModel` requires `@Inject constructor`. A ViewModel with a plain constructor fails at compile time with an error that points to the generated `Hilt_` classes.
- **Trap**: `@HiltAndroidApp` does nothing unless the `Application` class is set in `AndroidManifest.xml` with `android:name`.
- **Trap**: `@AndroidEntryPoint` works on Activities, Fragments, Services, and BroadcastReceivers. It does not work on Workers or plain Kotlin classes. Inject Workers with `@HiltWorker`, an `@AssistedInject` constructor, and `HiltWorkerFactory`. Inject plain Kotlin classes through `@Inject` constructors.
- **Trap**: `hiltViewModel()` comes from `androidx.hilt:hilt-navigation-compose`. It is not in `androidx.lifecycle`. Without that dependency, the import fails.
- **Trap**: `@Binds` requires an `abstract` function with exactly one parameter in an `abstract class`. A function with a body in an `object` must use `@Provides`.
- **Trap**: Hilt does not run in plain JVM modules. Put Hilt code in an Android module, or keep the domain layer free of DI annotations and wire it in the app module.
- **Trap**: Do not write `hilt-android-compiler` and `hilt-compiler` in the same module. Pick one processor (KSP or kapt).

## 🧪 Verification

- **Build**: `./gradlew :app:assembleDebug` succeeds. A missing `Hilt_` class usually means the plugin or processor is not applied to that module.
- **Graph**: Missing bindings show up at compile time as `[Dagger/MissingBinding]`. Fix the binding rather than suppressing the error.
- **Tests**: Annotate instrumented tests with `@HiltAndroidTest`, add `HiltAndroidRule`, and call `hiltRule.inject()` in `@Before`. Replace production bindings with `@TestInstallIn` modules that provide fakes.
- **Unit tests**: Do not use Hilt for plain unit tests. Construct the classes directly with fakes, as the [Unit Testing skill](../android-unit-testing/SKILL.md) describes.

## 🔗 Related Resources

- [Hilt on Android](https://developer.android.com/training/dependency-injection/hilt-android)
- [Clean Architecture Skill](../android-clean-architecture/SKILL.md)
- [Room and DataStore Skill](../android-room-datastore/SKILL.md)
- [Navigation 3 Skill](../android-navigation-3/SKILL.md)
- [Unit Testing Skill](../android-unit-testing/SKILL.md)
