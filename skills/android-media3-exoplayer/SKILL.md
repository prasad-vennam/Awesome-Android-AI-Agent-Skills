---
name: android-media3-exoplayer
description: "Use when implementing background playback, audio focus, or Picture-in-Picture mode with Media3."
category: core-android
risk: medium
source: community
date_added: "2026-04-07"
metadata:
  triggers:
    - "@media3"
    - "exoplayer"
    - "video player"
    - "pip"
---

# Android Media3 & ExoPlayer 🎬

Handling streaming audio, video playback, and Picture-in-Picture.

## ⚡ When to Use
- When asked to build video players, music streaming services, or complex media apps.

## 🏗️ Core Rules / Pillars

### 1. Migrating to Media3
- **Pattern**: `com.google.android.exoplayer2` is fully deprecated. You MUST use `androidx.media3:media3-exoplayer`.
- **Implementation**: Instantiate the `ExoPlayer.Builder(context).build()` and strictly manage its lifecycle, hooking it to Compose's `DisposableEffect` to trigger `player.release()` when leaving the screen.

### 2. Audio Focus & Background Playback
- **Pattern**: If building a music app, you MUST use `MediaSession` connected to a Foreground Service.
- **Implementation**: Request Audio Focus automatically using Media3's `player.setAudioAttributes(..., handleAudioFocus = true)` so the player pauses gracefully when a phone call comes in.

## 🚧 Critical Anti-Hallucination Guards
- **Trap**: Do not hallucinate `MediaBrowserServiceCompat`. Media3 replaces the entire legacy MediaSessionCompat stack with a unified `MediaSessionService`.
- **Trap**: Do not add `com.google.android.exoplayer2` dependencies to new code. Use `androidx.media3:media3-exoplayer`.
- **Trap**: Do not leave an ExoPlayer instance alive after its screen leaves composition. Release it in `onDispose`.

## 🧪 Verification

- Run `./gradlew :app:dependencies` (replace `:app` if your module differs). The output should show `androidx.media3` artifacts and no legacy `com.google.android.exoplayer` artifacts.
- Navigate away from the player screen and confirm with the Memory Profiler (View > Tool Windows > Profiler in Android Studio) that the player instance is released.
- Start playback, then trigger another audio source such as a phone call or another media app. Playback should pause when audio focus is lost.
- While the app is in the background, run `adb shell dumpsys media_session` to confirm the media session is still active during background playback.
- Search for legacy usage with `grep -rn "MediaBrowserServiceCompat\|com.google.android.exoplayer2" app/src`. It should return nothing.

## 🔗 Related Resources

- [Media & image expert skill](../android-media-and-image-expert/SKILL.md): image loading and media metadata.
- [Background execution skill](../android-background-execution/SKILL.md): foreground services for background playback.
- [Jetpack Compose skill](../android-jetpack-compose/SKILL.md): Compose lifecycle with `DisposableEffect`.
- [Performance audit skill](../android-performance-audit/SKILL.md): finding memory leaks during playback.
