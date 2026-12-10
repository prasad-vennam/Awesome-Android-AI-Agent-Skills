---
name: android-background-execution
description: "Use when implementing background work in Android apps (API 30+), including WorkManager tasks, foreground services, and exact alarms, while respecting Doze mode and background execution limits."
category: core-android
risk: medium
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@background-execution"
    - "workmanager"
    - "foreground-service"
    - "alarm-manager"
    - "doze-mode"
---

# Android Background Execution Skill

This skill provides a structured approach to implementing background work in Android, ensuring high performance, battery efficiency, and compliance with modern system restrictions (API 30 and above).

## ⚡ When to Use

- Implementing deferred tasks (e.g., database sync, log uploading).
- Running immediate, user-perceivable tasks (e.g., media playback, active navigation).
- Scheduling time-sensitive actions (e.g., calendar reminders, exact alarms).
- Navigating background execution limits and battery optimization (Doze Mode).

## 🏗️ Core Rules / Pillars

### 1. Choose the Right Tool

| Requirement | Recommended Tool |
| :--- | :--- |
| Deferrable, restart-resilient | `WorkManager` (OneTime/Periodic) |
| Immediate, continues when app is closed | `WorkManager` (Expedited) |
| User-visible, real-time | `Foreground Service` |
| Specific clock time (e.g. 8:00 AM) | `AlarmManager` |

- **Pattern**: Start with WorkManager. Use a foreground service only for work the user can see and that is the focus of the app. Use AlarmManager only when the time itself matters.
- **Anti-Pattern**: NEVER use AlarmManager for general background work to save battery.

### 2. WorkManager (Recommended)

Use for **persistent, deferrable work** that must execute even if the app exits or the device restarts.

- **Immediate**: Tasks that should start as soon as possible (can use `setExpedited(true)`).
- **Long-Running**: Work can run longer than 10 minutes with a `CoroutineWorker`. Work the user can see and that must keep running should call `setForeground()` with a notification (`ForegroundInfo`) from the worker.
- **Periodic**: Recurring tasks (minimum 15-minute interval).
- **Implementation**:
  ```kotlin
  class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
      override suspend fun doWork(): Result {
          return try {
              // Background logic here
              Result.success()
          } catch (e: Exception) {
              if (runAttemptCount < 3) Result.retry() else Result.failure()
          }
      }
  }
  ```
- **Enqueue**: Add constraints and backoff, then enqueue the request.
  ```kotlin
  val constraints = Constraints.Builder()
      .setRequiredNetworkType(NetworkType.CONNECTED)
      .setRequiresBatteryNotLow(true)
      .build()

  val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
      .setConstraints(constraints)
      .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
      .build()

  WorkManager.getInstance(context).enqueue(syncRequest)
  ```

### 3. Foreground Services (Typed; Required When Targeting API 34+)

Use for **immediate, user-visible work** that is the primary focus of the app (e.g., Music Player, Step Tracker).

- **Pattern**: Show a persistent notification, and declare a `foregroundServiceType` for the work the service does.
- **Anti-Pattern**: If the app targets API 34+, NEVER call `startForeground()` for a service that has no `foregroundServiceType` in the manifest. The system throws `MissingForegroundServiceTypeException`.
- **Manifest Declaration**: Targeting API 34+ also requires the `FOREGROUND_SERVICE` permission and the permission for the service type (here, `FOREGROUND_SERVICE_DATA_SYNC`).
  ```xml
  <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
  <uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />

  <service
      android:name=".MyService"
      android:foregroundServiceType="dataSync"
      android:exported="false" />
  ```
- **Channel**: On API 26+, every notification needs a `NotificationChannel`. Create the channel that `CHANNEL_ID` names once, for example in `Application.onCreate()`, before the service calls `startForeground()`.
- **Service Implementation**:
  ```kotlin
  class MyService : Service() {
      companion object {
          const val CHANNEL_ID = "sync_channel"
      }

      override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
          val notification = NotificationCompat.Builder(this, CHANNEL_ID)
              .setContentTitle("Syncing Data")
              .setSmallIcon(R.drawable.ic_sync)
              .build()

          ServiceCompat.startForeground(this, 1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
          // logic...
          return START_NOT_STICKY
      }
  }
  ```

### 4. Alarms (`AlarmManager`)

Use for **exact, time-based scheduling**.

- **Pattern**: Use `setExactAndAllowWhileIdle()` only for high-precision needs (e.g., clocks, user-set reminders).
- **Permission**: Declare `SCHEDULE_EXACT_ALARM` (user-grantable on API 31+) or `USE_EXACT_ALARM` (for apps whose core function is alarms or calendars; available when you target API 33+, and Google Play limits it to alarm-clock and calendar apps) in the manifest before you schedule exact alarms.
- **Guiderail**: `canScheduleExactAlarms()` exists only on API 31+. Guard it with `if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms())`, and handle the case where the user has revoked the permission. On API 30, exact alarms need no runtime check, so don't call the method there.
- **Guiderail (fresh install)**: On Android 14 (API 34) and higher, a newly installed app that targets API 33 or higher and declares `SCHEDULE_EXACT_ALARM` starts with the permission denied, unless it is a calendar or alarm-clock app or falls under an exemption. Existing apps keep the grant when the device upgrades. Handle the denied state on first launch, and listen for `AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED` so you can schedule alarms once the user grants the permission.

## 🚀 Implementation Workflow

- **Connectivity**: Always use `Constraints` in `WorkManager` to prevent unnecessary wakeups when offline.
- **Battery Optimization**: Respect Doze Mode. `WorkManager` handles this automatically by batching requests.
- **Expedited Work**: For WorkManager tasks that need to start immediately, use `setExpedited(true)`. Note that this has quotas.
- **Error Handling**: Implement exponential backoff for retries to avoid "looping" failures.

## 📂 Project Organization

- Place Workers in `com.example.app.data.worker` or `com.example.app.ui.background`.
- Place Services in `com.example.app.service`.
- Keep business logic in `Repository` classes, not inside `Worker` or `Service` classes.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Don't use `AlarmManager` for periodic sync. Use `WorkManager` Periodic work, which has a 15-minute minimum interval.
- **Trap**: Expedited work has quotas. Don't assume it always starts immediately, and handle the case where it runs as regular work.
- **Trap**: On Android 12+, starting a foreground service from the background is restricted. Start it from a user-visible state, or from work that the system allows.
- **Trap**: `Result.retry()` retries with the backoff you set. Cap retries with `runAttemptCount`, or the work repeats forever.
- **Trap**: `dataSync` foreground services in apps targeting API 35+ get a total of 6 hours per 24-hour period while the app is in the background. After that, the system calls `Service.onTimeout(int, int)`, and the service must call `stopSelf()` within a few seconds or the app ANRs. Stop the service in `onTimeout`, or move long transfers to WorkManager.

## 🧪 Verification

- Test workers in unit and integration tests with `WorkManagerTestInitHelper`, so you don't wait for real-world constraints.
- Inspect scheduled jobs on a device with `adb shell dumpsys jobscheduler`.
- Simulate Doze with `adb shell dumpsys deviceidle force-idle`, then check that your work runs or defers as you expect.
- Use the Background Task Inspector in Android Studio (View > Tool Windows > App Inspection) to see the work your app schedules.

## 🔗 Related Resources

- [Background work overview](https://developer.android.com/guide/background)
- [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- [Offline-First Skill](../android-offline-first/SKILL.md)
- [Performance Audit Skill](../android-performance-audit/SKILL.md)
