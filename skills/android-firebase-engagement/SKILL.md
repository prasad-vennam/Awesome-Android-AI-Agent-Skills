---
name: android-firebase-engagement
description: "Use when adding Firebase Cloud Messaging push notifications, Crashlytics crash reporting, Firebase Analytics events, or Remote Config flags to an Android app."
category: integrations
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@firebase-engagement"
    - "fcm"
    - "push-notifications"
    - "crashlytics"
    - "firebase-analytics"
    - "remote-config"
---

# Android Firebase Engagement Excellence 🔥

Patterns for the Firebase services that tell you what your app is doing in production: push messages, crashes, usage events, and remotely changed config.

## ⚡ When to Use

- **Push**: Receiving FCM messages, handling tokens, and showing notifications.
- **Crash reporting**: Recording non-fatal errors and adding context to crashes.
- **Analytics**: Logging events and user properties.
- **Remote config**: Feature flags and tunable values that change without a release.

## 🏗️ Core Rules / Pillars

### 1. Setup

- **Dependency**: Use the Firebase BoM so every Firebase library shares one version.
  - `com.google.firebase:firebase-bom` (platform), then `firebase-messaging`, `firebase-crashlytics`, `firebase-analytics`, `firebase-config`.
- **Guiderail**: Add the `com.google.gms.google-services` and `com.google.firebase.crashlytics` Gradle plugins. Do not add `-ktx` artifacts in new code. Current BoMs merged the Kotlin extensions into the main modules.
- **Guiderail**: Commit `google-services.json` only if your repo policy allows it. Never commit service account keys.

### 2. Cloud Messaging (FCM)

- **Pattern**: Subclass `FirebaseMessagingService`, register it in the manifest with the `com.google.firebase.MESSAGING_EVENT` intent filter, and send new tokens to your backend in `onNewToken`.
- **Anti-Pattern**: NEVER assume the token is stable. It can rotate after reinstall, restore, or app data clear, so always re-register it.
- **Implementation**:
  ```kotlin
  class AppMessagingService : FirebaseMessagingService() {
      override fun onNewToken(token: String) {
          // enqueue a WorkManager job to upload the token; don't do network work here
          registrationWorker.enqueue(token)
      }

      override fun onMessageReceived(message: RemoteMessage) {
          notifier.show(
              channelId = "updates",
              title = message.notification?.title ?: message.data["title"],
              body = message.notification?.body ?: message.data["body"],
          )
      }
  }
  ```
- **Rule**: Create a notification channel before posting (Android 8+). On Android 13+ (API 33), request `POST_NOTIFICATIONS` at runtime before showing notifications, and explain why first.
- **Rule**: `onMessageReceived` gets roughly 10 seconds. Anything longer goes to WorkManager.
- **Rule**: Notification payloads shown while the app is in the background bypass your service. Data-only payloads reach `onMessageReceived` in the background, so design the payload you send to match the behavior you need.

### 3. Crashlytics

- **Pattern**: Record handled errors with `FirebaseCrashlytics.getInstance().recordException(e)`. Add context with `setCustomKey` and `log`.
- **Anti-Pattern**: NEVER put PII in keys, logs, or user IDs. Use an opaque internal ID with `setUserId`.
- **Guiderail**: Disable collection in debug with `setCrashlyticsCollectionEnabled(false)` so local crashes don't pollute production data.
- **Guiderail**: R8-minified release builds need the mapping file uploaded. The Crashlytics Gradle plugin does this when it runs during the release build. Verify it in CI, see `android-ci-cd-expert`.

### 4. Analytics

- **Pattern**: Prefer the standard events in `FirebaseAnalytics.Event` (e.g., `LOGIN`, `PURCHASE`, `SCREEN_VIEW`) over custom names when they fit.
- **Anti-Pattern**: NEVER log PII, such as email, full name, or precise location, as event parameters.
- **Implementation**:
  ```kotlin
  analytics.logEvent(FirebaseAnalytics.Event.LOGIN) {
      param(FirebaseAnalytics.Param.METHOD, "google")
  }
  ```
- **Limits**: Event and parameter names are snake_case, at most 40 characters. Each event supports up to 25 parameters.
- **Guiderail**: Respect consent. Call `setAnalyticsCollectionEnabled(false)` until the user consents where required by law.

### 5. Remote Config

- **Pattern**: Define defaults in an in-app resource (`R.xml.remote_config_defaults`) so the app works offline and before the first fetch. Fetch with `fetchAndActivate()`.
- **Anti-Pattern**: NEVER read a flag before defaults are set. NEVER fetch on every app launch. Throttling is handled by `minimumFetchIntervalInSeconds`.
- **Implementation**:
  ```kotlin
  val config = Firebase.remoteConfig  // or FirebaseRemoteConfig.getInstance()
  config.setConfigSettingsAsync(remoteConfigSettings { minimumFetchIntervalInSeconds = 3600 })
  config.setDefaultsAsync(R.xml.remote_config_defaults)
  config.fetchAndActivate().addOnCompleteListener { /* flags now current */ }
  val enabled = config.getBoolean("new_checkout_enabled")
  ```

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `FirebaseMessaging.getInstance().token` returns a `Task`, not a value. Use `Task.await()` from `kotlinx-coroutines-play-services` in coroutine code, or `addOnCompleteListener`.
- **Trap**: `onMessageReceived` is not called for notification messages when the app is in the background. Don't rely on it for those.
- **Trap**: `minimumFetchIntervalInSeconds` is not a fetch guarantee. The default is 12 hours in production and is shorter in debug.
- **Trap**: Analytics events are batched and uploaded later. Do not expect real-time results in the console, and do not use Analytics to measure startup latency. Use Macrobenchmark for that.

## 🧪 Verification

- Send a test message from the Firebase console or `FCM v1` API to a single device token.
- Force a test crash in a debug build, verify it appears in Crashlytics DebugView, then remove it.
- Use DebugView for Analytics: run `adb shell setprop debug.firebase.analytics.app <package>`.

## 🔗 Related Resources

- [Firebase Cloud Messaging for Android](https://firebase.google.com/docs/cloud-messaging/android/client)
- [Crashlytics for Android](https://firebase.google.com/docs/crashlytics/get-started?platform=android)
- [Remote Config for Android](https://firebase.google.com/docs/remote-config/get-started?platform=android)
- [Offline-First Skill](../android-offline-first/SKILL.md)
