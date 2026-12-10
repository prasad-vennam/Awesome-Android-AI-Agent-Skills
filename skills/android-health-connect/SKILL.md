---
name: android-health-connect
description: "Use when reading or writing fitness and health data on Android with Health Connect, including SDK availability, permissions, record types, time-range queries, background reads, and Play health policy requirements."
category: integrations
risk: high
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@health-connect"
    - "health-connect"
    - "connect-client"
    - "health-permission"
    - "fitness-data"
---

# Android Health Connect Excellence ❤️

Patterns for health and fitness data through Health Connect. The user owns this data. Request only the record types the feature needs, explain why before you ask, and store only what the feature requires.

## ⚡ When to Use

- **Reading data**: Showing steps, sleep, heart rate, or workouts from Health Connect.
- **Writing data**: Saving a workout or measurement the user records in the app.
- **Permissions**: Requesting access, handling denial, and showing the rationale screen.
- **Background sync**: Reading new data while the app is not open.

## 🏗️ Core Rules / Pillars

### 1. Availability and Client

- **Pattern**: Check the SDK status before creating the client. Handle the unavailable and update-required states with a clear message and a way to install or update Health Connect.
- **Dependency**: `androidx.health.connect:connect-client:1.2.0-alpha06` (the version the Health Connect docs show; check the releases page for newer). Versions `1.1.0` and later require `compileSdk = 36` and AGP `8.9.1` or higher.
- **Implementation**:
  ```kotlin
  when (HealthConnectClient.getSdkStatus(context)) {
      HealthConnectClient.SDK_AVAILABLE -> HealthConnectClient.getOrCreate(context)
      else -> showHealthConnectSetup()
  }
  ```
- **Anti-Pattern**: NEVER call `getOrCreate` without checking the SDK status first.
- **Guiderail**: Declare the Health Connect package in `<queries>` so the app can detect it on Android 11 and later.

### 2. Permissions

- **Pattern**: Request only the read or write permissions for the record types you use. Check what is already granted before you ask again. Show a rationale screen first, and link to your privacy policy from it.
- **Implementation**:
  ```kotlin
  val permissions = setOf(HealthPermission.getReadPermission(StepsRecord::class))
  val requestPermissions = rememberLauncherForActivityResult(
      PermissionController.createRequestPermissionResultContract()
  ) { granted -> onPermissionsResult(granted) }

  val granted = client.permissionController.getGrantedPermissions()
  if (!granted.containsAll(permissions)) requestPermissions.launch(permissions)
  ```
- **Anti-Pattern**: NEVER request every record type up front. NEVER keep asking after the user has declined without a clear reason in the UI.

### 3. Read Records

- **Pattern**: Query with a time range and handle pagination. Aggregate on the device, and keep only what the feature shows.
- **Implementation**:
  ```kotlin
  val response = client.readRecords(
      ReadRecordsRequest(
          recordType = StepsRecord::class,
          timeRangeFilter = TimeRangeFilter.between(start, end),
      )
  )
  val total = response.records.sumOf { it.count }
  ```
- **Guiderail**: Use `Instant` values and the zone offsets on each record. Don't mix local date-times without an offset.

### 4. Write Records

- **Pattern**: Insert records with metadata that says where they came from. Use `Metadata.manualEntry()` for values the user typed in.
- **Implementation**:
  ```kotlin
  client.insertRecords(
      listOf(
          StepsRecord(
              count = 1200,
              startTime = start,
              startZoneOffset = zone,
              endTime = end,
              endZoneOffset = zone,
              metadata = Metadata.manualEntry(),
          )
      )
  )
  ```
- **Anti-Pattern**: NEVER write data that the user didn't create or that another source already recorded, unless the user asked for it.

### 5. Background Reads and Policy

- **Pattern**: For background reads, use WorkManager with the separate background-read permission and its Play declaration. Check the current Health Connect docs for the exact steps.
- **Anti-Pattern**: NEVER use health data for advertising or sell it. NEVER share it beyond what the user consented to. Google Play's health apps policy requires a privacy policy and a Health Connect declaration.
- **Guiderail**: Ask for background access only when the feature needs data while the app is closed.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Health Connect is a separate app on Android 13 and earlier, and part of the framework on Android 14 and later. Handle both cases.
- **Trap**: `HealthPermission.getReadPermission` returns a permission string. Don't write the string by hand, because the record type decides it.
- **Trap**: `StepsRecord.count` is a `Long`. Use `sumOf` with a `Long` result, not an `Int`.
- **Trap**: `readRecords` returns one page. Follow `pageToken` if you need every record.

## 🧪 Verification

- Test on a device with Health Connect installed, and check the app's permission screen in Health Connect.
- Insert test records with the app, then read them back and compare the totals.
- Test denial, partial grant, and revoking a permission from the Health Connect settings.
- Check the privacy policy link on the rationale screen.

## 🔗 Related Resources

- [Health Connect for Android](https://developer.android.com/health-and-fitness/health-connect)
- [Health Connect permissions](https://developer.android.com/health-and-fitness/health-connect/permissions)
- [Offline-First Skill](../android-offline-first/SKILL.md)
- [Enterprise Security Skill](../android-enterprise-security/SKILL.md)
- [Background Execution Skill](../android-background-execution/SKILL.md)
