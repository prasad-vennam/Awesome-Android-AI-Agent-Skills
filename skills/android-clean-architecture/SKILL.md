---
name: android-clean-architecture
description: "Use when designing the architecture, data layer, domain models, or business logic for Android apps."
category: architecture
risk: low
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@clean-architecture"
    - "data-layer"
    - "domain-layer"
    - "presentation-layer"
    - "use-case"
    - "repository-pattern"
---

# Android Clean Architecture Excellence 🏗️

Standardized architectural patterns for scalable, testable, and maintainable Android applications.

## ⚡ When to Use

- **App Structure**: Planning or refactoring the module/package layout.
- **Data Fetching**: Implementing Retrofit or Room repositories.
- **Business Logic**: Writing Use Cases or Interactors.
- **UI Architecture**: Choosing between MVI, MVVM, or custom patterns.
- **State Management**: Consuming data from Flow/StateFlow in ViewModels.

## 🏗️ Core Rules / Pillars

### 1. Presentation Layer (UI & ViewModels)

- **Pattern**: Always use **Jetpack ViewModel**.
- **State**: Use `MutableStateFlow` in ViewModel. In Compose UI, ALWAYS collect using `collectAsStateWithLifecycle()` (requires `androidx.lifecycle:lifecycle-runtime-compose`). NEVER use `collectAsState()` as it wastes resources in the background.
- **MVI/MVVM**: Prefer **State + Events + Effects** for complex screens.
- **Anti-Pattern (No Stubs)**: NEVER generate stubbed empty callbacks (e.g., `onClicked = { /* Future implementation */ }`) when scaffolding. If tasked to build a feature, ALWAYS implement the full event flow from UI to ViewModel to Repository.
- **Navigation**: Navigation 3 is the current Jetpack navigation library. See the [Navigation 3 skill](../android-navigation-3/SKILL.md). For existing Navigation 2 apps, use **Compose Navigation** (Navigation 2.8.0+) with type-safe routes defined as `@Serializable` objects or classes (Kotlin Serialization plugin) instead of manual screen swapping.

### 2. Domain Layer (The Core)

- **Rule**: NO Android dependencies (except maybe `@Inject`). Pure Kotlin.
- **Use Cases**: Each Use Case should have a single responsibility.

  ```kotlin
  class GetUserUseCase @Inject constructor(private val repository: UserRepository) {
      operator fun invoke(id: String): Flow<User> = repository.getUser(id)
  }
  ```

- **Models**: Pure Kotlin data classes (Domain-specific). 
- **CRITICAL ANTI-HALLUCINATION GUARD**: NEVER assume or guess the properties of a data class (e.g., guessing a `TodoItem` has a `dueDate`). You MUST explicitly read the data classes in `domain/model/` before writing ViewModel or Repository mapping logic to prevent `Unresolved reference` or constructor errors.

### 3. Data Layer (Sources & Repositories)

- **Pattern**: Repository as a single source of truth.
- **DTOs**: Data Transfer Objects (e.g., Json objects from Retrofit). Always map DTOs to Domain Models before passing to the Domain Layer.
- **Sources**: Remote (Retrofit/Ktor) and Local (Room/DataStore).
- **Room TypeConverters (CRITICAL)**: If your domain model contains non-primitive types (e.g., `LocalDateTime`, Enums, Custom Objects), you MUST create a `@TypeConverter` class and explicitly register it on the `@Database` class before compiling. Room cannot natively store them!

## 💉 Dependency Injection (Hilt)

Hilt is the standard DI library. Ensure the following foundational setup is ALWAYS present:

### 1. Mandatory Application Class
- **Rule**: Create a class inheriting from `Application` and annotate it with `@HiltAndroidApp`.
  ```kotlin
  @HiltAndroidApp
  class BaseApplication : Application()
  ```

### 2. Manifest Registration
- **Rule**: Register your application class in `AndroidManifest.xml` using `android:name=".BaseApplication"`.

### 3. Usage Patterns
- Use `@HiltViewModel` for ViewModels.
- Use `@AndroidEntryPoint` for Activities/Fragments (if any).
- Use `@Inject constructor` for Use Cases and Repositories.
- Create `@Module` and `@InstallIn(SingletonComponent::class)` for platform dependencies.
- For scopes, `@Binds` versus `@Provides`, and Hilt tests, see the [Hilt skill](../android-dependency-injection-hilt/SKILL.md).

## 🧭 Architecture Decisions

Record each structural decision where the team will see it, such as an ADR file in `docs/adr/`, with the context, the options considered, and the choice made.

### When to Add a Layer

- **Use case**: Add one when a business rule combines more than one repository, or when several ViewModels share the rule. For a single pass-through call, have the ViewModel call the repository.
- **Module split**: Split by feature when teams work in parallel or features have separate dependencies. Keep the layer rules inside each feature module.
- **Thin apps**: A CRUD screen with no business rules doesn't need a domain layer. Add one when the first rule appears, not in advance.

### Dependency Direction

- Presentation depends on domain. Data depends on domain. Domain depends on nothing Android.
- Check the direction in the build files. A domain module with an Android dependency is a violation.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Adding a use case that only forwards one repository call. It adds a file without adding a rule.
- **Trap**: NEVER guess the properties of a domain data class (e.g., assuming `TodoItem` has a `dueDate`). Read the classes in `domain/model/` before writing ViewModel or Repository mapping logic.
- **Trap**: NEVER generate stubbed empty callbacks (e.g., `onClicked = { /* Future implementation */ }`). Implement the full event flow from UI to ViewModel to Repository.
- **Trap**: NEVER use `collectAsState()` in Compose UI. Use `collectAsStateWithLifecycle()`.
- **Trap**: Room cannot natively store `LocalDateTime`, Enums, or custom objects. Without a `@TypeConverter` class registered on the `@Database` class, the code will not work.
- **Trap**: The Domain Layer must have NO Android dependencies (except maybe `@Inject`). Keep it pure Kotlin.
- **Trap**: NEVER pass DTOs into the Domain Layer. Map them to Domain Models first.
- **Trap**: Without `android:name=".BaseApplication"` in `AndroidManifest.xml`, the `@HiltAndroidApp` class is never used.

## 🧪 Verification

- **Unit Tests**: Place in `test/`. Use **MockK** for mocking interfaces.
- **Test Coroutines**: Use `runTest` and `TestDispatcher`.
- **Fakes vs Mocks**: Prefer **Fakes** for complex Data sources and **Mocks** for simple verification.

## 🚀 Modern Reactive Flows

- [ ] **StateFlow**: For state that needs initial value and persistence.
- [ ] **Channel + `receiveAsFlow()`**: For one-off events (e.g., Navigation, Snackbar). Do not use `SharedFlow` with `replay = 0` or `MutableStateFlow` for these. See the [Coroutines & Concurrency Expert](../android-coroutines-expert/SKILL.md) skill.
- [ ] **Error Handling**: Use a `Result` wrapper or `Resource` object to encapsulate Success/Error states.

## 🔗 Related Resources

- [Google Official Architecture Guide](https://developer.android.com/topic/architecture)
- [Compose Skill](../android-jetpack-compose/SKILL.md)
- [Coroutines & Concurrency Expert](../android-coroutines-expert/SKILL.md)
- [Unit Testing Skill](../android-unit-testing/SKILL.md)
