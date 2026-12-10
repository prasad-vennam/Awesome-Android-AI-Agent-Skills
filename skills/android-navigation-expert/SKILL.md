---
name: android-navigation-expert
description: "Use when scaffolding or debugging Jetpack Compose Navigation. Enforces Type-Safe navigation with Kotlin Serialization instead of legacy String routes."
category: architecture
risk: low
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@navigation"
    - "compose-navigation"
    - "nav_graph"
    - "type-safe-navigation"
    - "navcontroller"
---

# Type-Safe Compose Navigation 🧭🚀

A strict guideline prohibiting legacy string-based navigation in Jetpack Compose, enforcing the modern Kotlinx Serialization approach for robust, crash-free routing.

## ⚡ When to Use
- **Creating a NavHost**: Scaffolding the screen routing for a new app.
- **Passing Arguments**: Sending IDs, details, or objects between screens.
- **Refactoring Navigation**: Upgrading a codebase from string-based routes to Type-Safe routes.

## 🏗️ Core Rules / Pillars

**ALWAYS DO THIS.** Use Compose Navigation 2.8.0+ and `kotlinx.serialization`.

### 1. No String Routes

- **Anti-Pattern**: **NEVER DO THIS.** AI Agents trained on older data routinely hallucinate this pattern. It is fragile, cannot pass complex objects easily, and crashes frequently if strings are mismatched:
```kotlin
// BAD - DO NOT USE
navController.navigate("profile/${user.id}")
```

### 2. Define Routes as Data Objects/Classes
- **Pattern**: Define each route as a `@Serializable` object or data class.
In your presentation layer, define the screens using `@Serializable`.
```kotlin
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
data class ProfileRoute(val userId: String, val isLoggedIn: Boolean)
```

### 3. Scaffold the NavHost
- **Pattern**: Pass the route objects or classes to `NavHost`, `composable<T>`, and `navigate()`. Read arguments with `toRoute()`.
Use the objects/classes directly in the `NavHost` builder.
```kotlin
NavHost(navController = navController, startDestination = HomeRoute) {
    composable<HomeRoute> {
        HomeScreen(
            onNavigateToProfile = { id -> 
                navController.navigate(ProfileRoute(userId = id, isLoggedIn = true))
            }
        )
    }
    composable<ProfileRoute> { backStackEntry ->
        // Extract arguments safely!
        val profile: ProfileRoute = backStackEntry.toRoute()
        ProfileScreen(userId = profile.userId)
    }
}
```

### 4. Agent Guardrails for Navigation
1. **Dependencies**: Ensure `androidx.navigation:navigation-compose:2.8.9` (latest stable 2.8.x; `2.8.+` floats to whatever is newest) and an exact-version `org.jetbrains.kotlinx:kotlinx-serialization-json` are in the `build.gradle.kts` or version catalog.
2. **Plugins**: Ensure `alias(libs.plugins.kotlin.serialization)` is applied in the module-level `build.gradle.kts`.
3. **No Strings Attached**: If you type `"/"` or `"?"` inside a `navigate()` call, you are breaking the rules of this workspace. Use `@Serializable` data classes.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `navController.navigate("profile/${user.id}")` is a string route. Do not generate it. Use a `@Serializable` route type.
- **Trap**: A `"/"` or `"?"` inside a `navigate()` call means a string route slipped in. Replace it with a route class.
- **Trap**: Type-safe `composable<Route>` and `toRoute()` depend on Compose Navigation 2.8.0+. Do not use them with older navigation versions.
- **Trap**: `@Serializable` routes do not work without the `kotlin.serialization` plugin and `kotlinx-serialization-json`. Check both before writing route code.

## 🧪 Verification

- [ ] **Dependencies**: `build.gradle.kts` includes `androidx.navigation:navigation-compose:2.8.9` (pinned) and `org.jetbrains.kotlinx:kotlinx-serialization-json` at an exact version, and `alias(libs.plugins.kotlin.serialization)` is applied in the module.
- [ ] **No string routes**: `grep -rn -e 'navigate("' -e 'composable("' -e 'route = "' --include=*.kt .` returns no matches.
- [ ] **Build**: `./gradlew assembleDebug` succeeds.
- [ ] **Arguments**: Navigate to a screen with arguments and confirm `backStackEntry.toRoute()` yields the expected values in the Android Studio debugger or Logcat.

## 🔗 Related Resources

- [Jetpack Compose Skill](../android-jetpack-compose/SKILL.md)
- [Deep Links and App Links Skill](../android-deep-links-app-links/SKILL.md)
- [Navigation 3 Skill](../android-navigation-3/SKILL.md) (pre-release library, for new back-stack-as-state navigation)
