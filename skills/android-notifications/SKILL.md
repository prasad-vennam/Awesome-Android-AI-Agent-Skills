---
name: android-notifications
description: "Use when posting notifications in Android apps: notification channels, the POST_NOTIFICATIONS runtime permission on Android 13+, PendingIntent mutability, notification styles, and full-screen intent restrictions."
category: core-android
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@notifications"
    - "notification-channel"
    - "post-notifications"
    - "pending-intent"
    - "full-screen-intent"
    - "notification-permission"
---

# Android Notifications 🔔

Notifications are the main way an app reaches the user while it is in the background. Android 8.0 requires a channel for each notification. Android 13 requires a runtime permission to post them. Android 14 limits full-screen intents. This skill covers the current rules and the mistakes that cause a notification to be silently dropped.

## ⚡ When to Use

- **Creating Channels**: Setting up the importance and sound of a category of notifications.
- **Permission Flow**: Asking for `POST_NOTIFICATIONS` at the right moment on Android 13+.
- **Posting and Updating**: Showing a notification, updating it, or cancelling it.
- **Tap Actions**: Opening the right screen when the user taps a notification.
- **Alerts**: Showing a full-screen intent for calls or alarms.
- **Foreground Service Notices**: Showing the persistent notification for a foreground service. See the [Background Execution skill](../android-background-execution/SKILL.md).

## 🏗️ Core Rules / Pillars

### 1. Channels

- **Pattern**: Create each channel once, at app start or before the first notification. Creating an existing channel again does not change its settings.
- **Anti-Pattern**: Do not change a channel's importance or sound in code after release. Users own those settings, and the code cannot override them. Create a new channel ID instead.
- **Implementation**:
  ```kotlin
  object NotificationChannels {
      const val REMINDERS = "reminders"

      fun createAll(context: Context) {
          val channel = NotificationChannelCompat.Builder(
              REMINDERS,
              NotificationManagerCompat.IMPORTANCE_DEFAULT,
          )
              .setName(context.getString(R.string.channel_reminders_name))
              .setDescription(context.getString(R.string.channel_reminders_description))
              .build()
          NotificationManagerCompat.from(context).createNotificationChannel(channel)
      }
  }
  ```

### 2. Runtime Permission (Android 13+)

- **Dependency**: `android.permission.POST_NOTIFICATIONS` in the manifest. It is required only on API 33 and above.
- **Pattern**: Ask at the moment the feature needs notifications, with the user's context visible, not on first launch.
- **Guiderail**: Check the permission before posting. On API 33+, a notification posted without the permission is dropped silently.
- **Implementation**:
  ```kotlin
  @Composable
  fun NotificationPermissionGate(content: @Composable () -> Unit) {
      val context = LocalContext.current
      val launcher = rememberLauncherForActivityResult(
          ActivityResultContracts.RequestPermission(),
      ) { granted -> /* update state: granted or denied */ }

      LaunchedEffect(Unit) {
          val granted = Build.VERSION.SDK_INT < 33 ||
              ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
              PackageManager.PERMISSION_GRANTED
          if (!granted) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
      content()
  }
  ```

### 3. Building and Posting

- **Pattern**: Use `NotificationCompat.Builder` with a channel ID, a small icon, a title, and a text. Use a stable notification ID so updates replace the old notification.
- **Guiderail**: `setSmallIcon()` must be a monochrome icon. A missing or invalid small icon stops the notification from showing.
- **Implementation**:
  ```kotlin
  fun showReminder(context: Context, id: Int, title: String, body: String) {
      val notification = NotificationCompat.Builder(context, NotificationChannels.REMINDERS)
          .setSmallIcon(R.drawable.ic_notification)
          .setContentTitle(title)
          .setContentText(body)
          .setStyle(NotificationCompat.BigTextStyle().bigText(body))
          .setContentIntent(openAppIntent(context, id))
          .setAutoCancel(true)
          .build()

      NotificationManagerCompat.from(context).notify(id, notification)
  }
  ```

### 4. PendingIntent Flags

- **Pattern**: Use `PendingIntent.FLAG_IMMUTABLE` unless the system must fill in extras. Use `FLAG_MUTABLE` only for inline replies or other `RemoteInput` cases.
- **Guiderail**: Apps that target API 31+ must choose a mutability flag explicitly, or `PendingIntent` creation throws.
- **Implementation**:
  ```kotlin
  private fun openAppIntent(context: Context, requestCode: Int): PendingIntent {
      val intent = Intent(context, MainActivity::class.java)
      return PendingIntent.getActivity(
          context,
          requestCode,
          intent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
  }
  ```

### 5. Full-Screen Intents

- **Pattern**: Use `setFullScreenIntent()` only for incoming calls and alarms, where the user expects a full-screen UI.
- **Guiderail**: On API 34+, `USE_FULL_SCREEN_INTENT` is granted by default only to apps whose category is calling or alarms. Check `NotificationManager.canUseFullScreenIntent()` before you rely on it, and fall back to a normal notification.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: On API 33+, a notification without the `POST_NOTIFICATIONS` grant is silently dropped. Check the permission first, and do not expect an exception.
- **Trap**: `POST_NOTIFICATIONS` is not needed on API 32 and below, and asking for it there does nothing. Gate the request on `Build.VERSION.SDK_INT >= 33`.
- **Trap**: Channels are required on API 26+. A `NotificationCompat.Builder` without a valid channel ID fails to post on those versions.
- **Trap**: Changing a channel's importance in code after it exists has no effect. Create a new channel ID to change behavior.
- **Trap**: `PendingIntent.getActivity(...)` without `FLAG_IMMUTABLE` or `FLAG_MUTABLE` throws when the app targets API 31+.
- **Trap**: `NotificationCompat.Builder` does not exist under `android.app`. Import it from `androidx.core.app`.
- **Trap**: Do not use `setFullScreenIntent()` for ordinary messages. On API 34+ it is denied by default for most apps, so it does nothing without the user's grant.
- **Trap**: Do not post notifications from a `Worker` without checking the permission. Work can run when the app has no UI, and it does not prompt for the permission.

## 🧪 Verification

- **Permission**: On an emulator running API 33+, deny the permission with `adb shell pm revoke <package> android.permission.POST_NOTIFICATIONS`, then confirm the app does not crash and asks at the right time.
- **Channel**: Open the channel settings in the device's app notification screen. Confirm the name and importance are right.
- **Tap**: Tap a posted notification and confirm it opens the expected screen. Test the cold-start case, where the app is not running.
- **Lint**: Fix the `MissingPermission` warnings. Do not suppress them.

## 🔗 Related Resources

- [Notification runtime permission](https://developer.android.com/develop/ui/views/notifications/notification-permission)
- [Create a notification](https://developer.android.com/develop/ui/views/notifications/build-notification)
- [Background Execution Skill](../android-background-execution/SKILL.md)
