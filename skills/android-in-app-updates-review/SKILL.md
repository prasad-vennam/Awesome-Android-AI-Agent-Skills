---
name: android-in-app-updates-review
description: "Use when prompting users to update an Android app with the Play In-App Updates API, or asking for a Play In-App Review, including flexible and immediate update flows, install state handling, and review quota rules."
category: operations
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@in-app-updates"
    - "in-app-update"
    - "in-app-review"
    - "app-update-manager"
    - "review-manager"
---

# Android In-App Updates and Reviews Excellence ⬆️

Patterns for two Play features that ask the user for something. In-App Updates moves the user to a newer version. In-App Review asks for a rating. Both must be used sparingly, because a poorly timed prompt hurts the app more than it helps.

## ⚡ When to Use

- **Update prompts**: Telling users about a newer version, or requiring one for a critical fix.
- **Update completion**: Finishing a downloaded flexible update, or resuming an immediate one.
- **Reviews**: Asking for a Play rating at a good moment in the user's journey.

## 🏗️ Core Rules / Pillars

### 1. Dependencies

- **Dependency**: `com.google.android.play:app-update-ktx` for updates and `com.google.android.play:review-ktx` for reviews. Use the versions from the Play In-App docs and pin them in your version catalog.
- **Guiderail**: Updates and reviews work only for apps installed through Google Play, including internal test tracks. They don't work on sideloaded builds or on emulators without Play.

### 2. Flexible or Immediate Updates

- **Pattern**: Use `FLEXIBLE` for an update the user can finish later, with the download in the background. Use `IMMEDIATE` only for updates the app can't run without, such as a critical security fix. Check that the type is allowed before you start.
- **Implementation**:
  ```kotlin
  val appUpdateManager = AppUpdateManagerFactory.create(context)

  appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
      if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
          info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
      ) {
          appUpdateManager.startUpdateFlow(
              info,
              updateLauncher,
              AppUpdateOptions.defaultOptions(AppUpdateType.FLEXIBLE),
          )
      }
  }
  ```
- **Guiderail**: Check for an update once per session, not on every screen.

### 3. Finish and Resume

- **Pattern**: For flexible updates, listen for `InstallStatus.DOWNLOADED` and call `completeUpdate()` after asking the user. For immediate updates, check in `onResume` for `DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS` and resume the flow.
- **Anti-Pattern**: NEVER ignore a downloaded flexible update. The user gets stuck on the old version until the app restarts. NEVER route users to a store page instead of using the in-app flow for an update Play can deliver.
- **Guiderail**: Register the `InstallStateUpdatedListener` before starting an update and unregister it when status updates are no longer needed. Tying this to `onStart` and `onStop` is a common pattern, not a documented requirement.

### 4. In-App Review

- **Pattern**: Ask for the review flow after a success moment, such as a finished task. Request the flow, then launch it with the `ReviewInfo` you got back.
- **Implementation**:
  ```kotlin
  val manager = ReviewManagerFactory.create(context)
  val reviewInfo = manager.requestReviewFlow().await()
  manager.launchReviewFlow(activity, reviewInfo).await()
  ```
- **Anti-Pattern**: NEVER show a "Rate us" button that goes straight to the review. NEVER prompt after an error or a complaint. NEVER branch your UI on whether the dialog appeared.
- **Guiderail**: Play limits how often the review dialog shows. Don't assume it appears each time, and don't show your own follow-up UI that depends on it.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `startUpdateFlow` needs the `AppUpdateInfo` from the same check. Don't reuse an old `info` after the user has changed state.
- **Trap**: `Task` results need `.await()` from `kotlinx-coroutines-play-services` in coroutine code, or an `addOnCompleteListener`.
- **Trap**: `launchReviewFlow` can complete without showing anything. Don't chain UI after it.
- **Trap**: `isUpdateTypeAllowed` depends on the update's policy. Check it for each type you want to offer.

## 🧪 Verification

- Upload a build with a higher version code to an internal test track, install the older build from Play, and run the update flow.
- For flexible updates, confirm the snackbar or prompt appears after the download and that `completeUpdate()` restarts the app.
- For reviews, confirm the flow starts from a real device with Play, and that your app works when the flow shows nothing.

## 🔗 Related Resources

- [In-app updates](https://developer.android.com/guide/playcore/in-app-updates)
- [In-app review](https://developer.android.com/guide/playcore/in-app-review)
- [Play Billing Skill](../android-play-billing/SKILL.md)
- [Firebase Engagement Skill](../android-firebase-engagement/SKILL.md)
