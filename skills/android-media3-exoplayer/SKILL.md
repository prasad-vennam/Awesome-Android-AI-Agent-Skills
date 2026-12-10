---
name: android-media3-exoplayer
description: "Use when implementing background playback, audio focus, or Picture-in-Picture mode for the playing Activity."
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
- **Pattern**: If building a music app, you MUST use a `MediaSession` owned by a `MediaSessionService`, which runs the playback foreground service.
- **Manifest**: Declare the `MediaSessionService` with `android:foregroundServiceType="mediaPlayback"`, and request `<uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />`. Android 14 (API 34) and later require both for media playback foreground services.
- **Implementation**: Request Audio Focus automatically using Media3's `player.setAudioAttributes(..., handleAudioFocus = true)` so the player pauses gracefully when a phone call comes in.

### 3. Picture-in-Picture

- **Pattern**: Declare `android:supportsPictureInPicture="true"` on the activity, and add `android:configChanges="screenSize|smallestScreenSize|screenLayout|orientation"` so resizing into PiP doesn't recreate the activity. Enter PiP with `enterPictureInPictureMode(...)`. On Android 12 (API 31) and later, set `setAutoEnterEnabled(true)` so the system enters PiP when the user leaves during playback.
- **Implementation**:
  ```kotlin
  val params = PictureInPictureParams.Builder()
      .setAspectRatio(Rational(16, 9))
      .setAutoEnterEnabled(true) // Android 12+
      .build()
  setPictureInPictureParams(params)
  ```
- **Guiderail**: Hide the playback controls while `isInPictureInPictureMode` is true. Keep playback running in the `MediaSessionService`, so audio continues in PiP.

## 🚧 Critical Anti-Hallucination Guards
- **Trap**: Do not drop browse support when migrating from `MediaBrowserServiceCompat`. Media3 replaces it with `MediaLibraryService`, which extends `MediaSessionService` and stays compatible with `MediaBrowserCompat` clients. A playback-only service can use `MediaSessionService`. Media3 replaces `MediaSessionCompat` with `androidx.media3.session.MediaSession`.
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
