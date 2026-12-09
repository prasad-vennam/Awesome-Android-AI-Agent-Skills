---
name: android-sdui-compose
description: "Use when building Server-Driven UI (SDUI) architecture in Jetpack Compose apps, so screens can change without an app store release."
category: architecture
risk: high
source: community
date_added: "2026-04-09"
metadata:
  triggers:
    - "@sdui"
    - "server driven ui"
    - "dynamic UI"
    - "backend driven"
---

# Server-Driven UI (SDUI) & Jetpack Compose 🧩

Server-Driven UI allows you to dynamically change an app's UI layout, components, and logic on the fly without issuing an app store update, heavily leveraging polymorphic JSON and dynamic Compose renderers.

## ⚡ When to Use
- When building highly dynamic screens (like eCommerce homepages, onboarding flows, or promotional dashboards).
- When asked to parse view definitions from an API and translate them into screen components.

## 🏗️ Core Rules / Pillars

### 1. Component Registry Pattern
- **Pattern**: DO NOT hardcode enormous `when` statements mapping strings to Composable functions scattered throughout the code.
- **Implementation**: Build a robust `ComponentRegistry`. Bind unique component type identifiers to specific Composable factory functions, usually through Kotlin serialization combined with a sealed class hierarchy or a dependency injection framework (like Dagger/Hilt Map Multibindings).

### 2. Strict State Separation
- **Pattern**: SDUI descriptions from the server (the schema) are pure *view configurations*. They should not contain complex application state.
- **Implementation**: The backend provides the JSON describing the layout. The ViewModel holds the dynamic data state and handles user intents/actions. Composable renderers should accept action callbacks instead of launching network requests themselves.

### 3. Graceful Fallbacks (Unknown Components)
- **Pattern**: Outdated app versions will inevitably receive new component types from the backend that they do not understand.
- **Implementation**: ALWAYS implement an `UnknownComponentRenderer` that silently ignores or gracefully placeholders unknown structures without crashing the app or breaking the compose tree.

## 🚧 Critical Anti-Hallucination Guards
- **Trap**: Do not hallucinate massive third-party legacy SDUI libraries (like Lithium or Epoxy) for new Compose apps! Always write a pure Jetpack Compose pipeline using Kotlin Serialization Polymorphic dispatch instead of relying on outdated RecyclerView-based dynamic rendering.
