---
name: android-automotive-apps
description: "Use when building apps for Android Auto or Android Automotive OS, including Car App Library templates, car media apps with Media3, host validation, and driver-distraction rules."
category: hardware-form-factors
risk: medium
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@automotive"
    - "android-auto"
    - "car-app-library"
    - "automotive-os"
    - "carcontext"
---

# Android Automotive and Android Auto Excellence 🚗

Patterns for apps that run in a car. Two surfaces matter: Android Auto, where the phone projects onto the car's screen, and Android Automotive OS, where the car runs Android itself. Both put the driver first, so the UI is built from templates and kept short.

## ⚡ When to Use

- **Car templates**: Building a Car App Library app with lists, navigation, or messages.
- **Car media**: Making an app's audio available on the car screen and steering wheel controls.
- **Host setup**: Configuring the `CarAppService`, manifest, and host validation.
- **Review risk**: Checking whether a feature is allowed in a car at all.

## 🏗️ Core Rules / Pillars

### 1. Choose the App Type First

- **Pattern**: Use a media app for audio (music, podcasts, audiobooks), built on Media3. Use the Car App Library only for the categories Google approves, such as navigation, parking, EV charging, fueling, messaging and calling, and points of interest. Check the current category list in the docs before you start.
- **Anti-Pattern**: NEVER build a general-purpose app for the Car App Library outside the approved categories. Play review rejects these apps.
- **Guiderail**: Declare the category in the manifest, and make it match the app's behavior.

### 2. Car App Library: Templates, Not Custom Views

- **Pattern**: Your `Screen` returns a `Template` from `onGetTemplate()`. The car's host renders it. Use `ListTemplate`, `NavigationTemplate`, `MessageTemplate`, `PaneTemplate`, and `SearchTemplate`.
- **Anti-Pattern**: NEVER try to draw custom Compose or View UI on the car screen. The Car App Library doesn't render it.
- **Implementation**:
  ```kotlin
  class MainCarAppService : CarAppService() {
      override fun createHostValidator(): HostValidator =
          HostValidator.Builder(applicationContext)
              .addAllowedHosts(R.array.allowed_car_hosts)
              .build()

      override fun onCreateSession(): Session = object : Session() {
          override fun onCreateScreen(intent: Intent): Screen = ItemListScreen(carContext)
      }
  }

  class ItemListScreen(carContext: CarContext) : Screen(carContext) {
      override fun onGetTemplate(): Template {
          val list = ItemList.Builder()
              .addItem(Row.Builder().setTitle("Morning mix").build())
              .build()
          return ListTemplate.Builder()
              .setSingleList(list)
              .setHeaderAction(Action.APP_ICON)
              .setTitle("Library")
              .build()
      }
  }
  ```
- **Guiderail**: Use `HostValidator.ALLOW_ALL_HOSTS_VALIDATOR` only in debug builds. Release builds should allow-list the car hosts.

### 3. Manifest and Descriptors

- **Pattern**: Register the `CarAppService` with the `androidx.car.app.CarAppService` action and the category that matches your app type. Set `androidx.car.app.minCarApiLevel` to the lowest API level your templates need.
- **Implementation**:
  ```xml
  <service android:name=".MainCarAppService" android:exported="true">
      <intent-filter>
          <action android:name="androidx.car.app.CarAppService" />
          <category android:name="androidx.car.app.category.NAVIGATION" />
      </intent-filter>
  </service>
  <meta-data android:name="androidx.car.app.minCarApiLevel" android:value="1" />
  ```
- **Guiderail**: For Android Automotive OS, also add the automotive app descriptor that the docs require for your app type.

### 4. Driver Distraction

- **Pattern**: Keep lists short, show one task per screen, and use voice for text input. Refresh content with `invalidate()` on the `Screen` when the data changes.
- **Anti-Pattern**: NEVER show video, free-form text entry, or dense UI while the car is moving. NEVER work around the template limits.
- **Guiderail**: Check each screen with the driver in mind. If it needs more than a glance and a tap, move the detail to the phone.

### 5. Media Apps

- **Pattern**: Serve audio with a Media3 `MediaLibraryService` and a `MediaLibrarySession`. Return a browsable root and playable children from the session callback so the car's media browser can show them.
- **Dependency**: `androidx.media3:media3-session`, plus the Media3 ExoPlayer module for playback. See `android-media3-exoplayer`.
- **Guiderail**: Test the browse tree and the steering wheel controls. Those are the parts drivers use.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Android Auto and Android Automotive OS are different. Android Auto projects the phone's apps. Automotive OS apps run on the car's own system and are distributed differently. Confirm which one you're targeting.
- **Trap**: The Car App Library doesn't use Compose. Templates are plain data classes built with builders.
- **Trap**: `Screen` holds a `CarContext`, not an `Activity`. Don't store an Activity reference in a `Screen`.
- **Trap**: A media app and a Car App Library app are separate. Using the media session alone does not give you a navigation or messaging template.

## 🧪 Verification

- Android Auto: enable developer mode, install the Desktop Head Unit (DHU) from the Android Auto developer docs, and run it against your phone build.
- Android Automotive OS: use the Automotive system image in the Android Studio emulator.
- Check the browse tree, list refresh, and steering wheel controls. Confirm the app appears only in the car categories you declared.

## 🔗 Related Resources

- [Car App Library overview](https://developer.android.com/training/cars)
- [Android for Cars app library](https://developer.android.com/training/cars/apps)
- [Media3 ExoPlayer Skill](../android-media3-exoplayer/SKILL.md)
- [Adaptive Layouts Skill](../android-adaptive-layouts/SKILL.md)
- [Background Execution Skill](../android-background-execution/SKILL.md)
