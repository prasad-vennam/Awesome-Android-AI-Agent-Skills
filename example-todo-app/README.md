# 📱 Example To-Do App

This is a reference implementation of a modern Android application, built to demonstrate the [Awesome Android AI Agent Skills](../../README.md) in this repository.

## 🌟 Skills Demonstrated

| Skill | Implementation Detail |
| :--- | :--- |
| **Android Clean Architecture** | Used Domain / Data / UI layers to separate concerns. |
| **Android Jetpack Compose** | Built reactive UI using M3 components and state hoisting. |
| **Android Offline-First** | Integrated Room for persistent local storage. |
| **Android Unit Testing** | Tested ViewModels using MockK and Turbine (Flow testing). |
| **Android Performance Audit** | Used `animateContentSize` for smooth UI transitions with low overhead. |
| **Android Accessibility** | Added custom semantic properties and content descriptions. |
| **Android Gradle Expert** | Configured dependency management using Version Catalogs. |
| **Android Detekt & KtLint** | Enforced coding standards via custom `.editorconfig` and `detekt.yml`. |

## 🏗️ Technical Architecture

- **`com.example.todo.domain`**: Pure Kotlin logic, including the `TodoItem` model and `TodoRepository` interface.
- **`com.example.todo.data`**: Room Database, entities, DAOs, and the Repository implementation (SSOT).
- **`com.example.todo.ui`**: Compose-based ViewModels and Screens using `StateFlow` and Material 3.
- **`com.example.todo.di`**: Hilt modules for dependency injection.

## 🚀 Key Patterns

- **SSOT (Single Source of Truth)**: The database is the only way to fetch To-Dos.
- **Unidirectional Data Flow (UDF)**: Actions flow up (e.g., `onToggleComplete`), and state flows down (`TodoListState`).
- **Flow Everything**: Real-time updates from Room using `Flow<List<TodoItem>>`.

---

Built as an academic and practical reference for the **Awesome Android AI Agent Skills** project.
