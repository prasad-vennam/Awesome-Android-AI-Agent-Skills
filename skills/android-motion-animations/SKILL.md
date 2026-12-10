---
name: android-motion-animations
description: "Use when creating advanced Compose animations, shared element transitions, or physics-based motions for Android."
category: ui-ux
risk: low
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@android-animation"
    - "shared-element-transition"
    - "animate-content-size"
    - "lookahead-layout"
    - "physics-animation"
---

# Android Motion & Animations 🎭✨

Expert strategies for building fluid, high-performance, and delightful user experiences using the Jetpack Compose animation system.

## ⚡ When to Use
- **Screen Transitions**: Implementing Shared Element Transitions (Compose 1.7.0 or newer, opt-in).
- **Interactive UI**: Creating elastic or physics-based movements.
- **Dynamic Layouts**: Animating content size changes or visibility.
- **Micro-interactions**: Adding subtle "magic" to buttons, icons, or cards.
- **Lottie/Rive**: Integrating complex vector-based animations.

## 🏗️ Core Rules / Pillars

The four layers of Compose animation:

### 1. High-Level (Simple)
- `AnimatedVisibility`: Slide/Fade in and out.
- `AnimatedContent`: Transition between different UI states.
- `Modifier.animateContentSize()`: Smoothly resize a container as children change.

### 2. Intermediate (Transition)
- `updateTransition`: Manage multiple animation states (e.g., Expanded/Collapsed).
- `rememberInfiniteTransition`: For looping animations (e.g., Shimmer).

### 3. Low-Level (Control)
- `Animatable`: Precise control over a single value (Float, Color).
- `AnimationSpec`: Customizing `spring`, `tween`, or `keyframes`.

### 4. Layout-Level (Lookahead)
- Use `LookaheadScope { ... }` (public, `androidx.compose.ui.layout`) with `Modifier.approachLayout { ... }` for custom layout morphs that need intermediate positions.
- For shared-element motion, prefer the `SharedTransitionLayout` APIs below over hand-written lookahead logic.

## 🚀 Premium Motion Patterns

### 1. Shared Element Transitions (The Gold Standard)
- Use `SharedTransitionLayout` to morph an image from a list into a detail view.
- Use `Modifier.sharedElement(...)` for content that is the same on both sides, and `Modifier.sharedBounds(...)` for visually different content (container transforms).
- Pass the `animatedVisibilityScope` from `AnimatedContent` or `AnimatedVisibility` into both modifiers.
- **Rule**: Give each shared element a unique `key` (created with `rememberSharedContentState(key = ...)`).

### 2. Physics-Based Motion (Springs)
- Avoid rigid `tween` (linear/ease). Use `spring` for a natural feel.
- **Damping Ratio**: `Spring.DampingRatioLowBouncy` for personality.
- **Stiffness**: `Spring.StiffnessMedium` for responsiveness.

### 3. Content Shimmer
- Use a `Brush.linearGradient` with an infinite transition to create skeleton loading effects.

## 📦 Performance & Tips

- [ ] **State Read Isolation**: Prefer "Lambda modifiers" (e.g., `Modifier.graphicsLayer { ... }`) to avoid excessive recompositions during high-frequency animations.
- [ ] **Avoid Clipping**: Use `clip = false` on parents if elements need to overlap during transitions.
- [ ] **Hardware Acceleration**: Always use `graphicsLayer` for translations, rotations, and scale to ensure GPU rendering.

## 📏 Design Best Practices

- **Duration**: Keep UI transitions between **200ms and 400ms**.
- **User Control**: Ensure animations can be skipped or disabled via system accessibility settings.
- **Purpose**: Every animation should serve a purpose (e.g., providing feedback or guidance).

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `SharedTransitionLayout`, `Modifier.sharedElement`, `Modifier.sharedBounds`, and `rememberSharedContentState` first appear in `androidx.compose.animation` 1.7.0 (absent from 1.6.0, checked in the library binary). They are annotated `@ExperimentalSharedTransitionApi`, so opt in. `Modifier.approachLayout` first appears in stable `androidx.compose.ui` 1.7.0, and `LookaheadScope` in 1.5.0. Confirm the project's Compose version before generating them, and flag the upgrade if it is older.
- **Trap**: Every shared element needs a unique `key`. Do not reuse keys across elements.
- **Trap**: Do not use rigid `tween` (linear or ease) for interactive, physics-like motion. Use `spring`.
- **Trap**: Do not read animated state directly in composition for high-frequency animations. Use lambda modifiers such as `Modifier.graphicsLayer { ... }`.
- **Trap**: Do not make UI transitions longer than the 200–400 ms range from Design Best Practices.
- **Trap**: Every animation must be skippable or disable-able through system accessibility settings.

## 🧪 Verification

- [ ] **No Jank**: Check for dropped frames using the "Profile GPU Rendering" tool.
- [ ] **Accessibility**: Does the animation obey the "Remove animations" system setting?
- [ ] **Recomposition**: Does the animation cause the whole screen to recompose? (Optimize!)
- [ ] **Edge Cases**: What happens if the animation is interrupted?

## 🔗 Related Resources
- [Compose Animation Guide](https://developer.android.com/jetpack/compose/animation)
- [Shared Element Transitions](https://developer.android.com/jetpack/compose/animation/shared-elements)
- [Lottie for Android](https://github.com/airbnb/lottie-android)
