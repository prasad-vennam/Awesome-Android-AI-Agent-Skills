---
name: android-location-maps
description: "Use when integrating the Google Maps SDK, FusedLocationProvider, or background GeoFencing."
category: hardware-form-factors
risk: medium
source: community
date_added: "2026-04-07"
metadata:
  triggers:
    - "@maps"
    - "location"
    - "geofence"
---

# Location Services & Maps Integration 🌍

Location is sensitive data. Apps must gracefully handle denial of permissions and battery-friendly location polling.

## ⚡ When to Use
- When drawing maps, plotting markers, or grabbing user coordinates.

## 🏗️ Core Rules / Pillars

### 1. Fused Location Provider
- **Pattern**: Directly calling `LocationManager` is an outdated anti-pattern.
- **Implementation**: ALWAYS use `FusedLocationProviderClient` from Google Play Services, which intelligently coalesces GPS, Wi-Fi, and Cell signals to save battery.

### 2. Compose Maps
- **Pattern**: Use the official Google Maps Compose library (`com.google.maps.android:maps-compose`).
- **Prerequisites**: Add `<meta-data android:name="com.google.android.geo.API_KEY" android:value="YOUR_API_KEY" />` inside `<application>` in `AndroidManifest.xml`. The Maps SDK (`play-services-maps`, pulled in by `maps-compose`) needs Google Play services on the device.
- **Implementation**:
  ```kotlin
  val cameraPositionState = rememberCameraPositionState {
      position = CameraPosition.fromLatLngZoom(singapore, 10f)
  }
  GoogleMap(
      modifier = Modifier.fillMaxSize(),
      cameraPositionState = cameraPositionState
  ) {
      Marker(
          state = MarkerState(position = singapore),
          title = "Singapore",
          snippet = "Marker in Singapore"
      )
  }
  ```
- **API key**: Declare the Maps key in `AndroidManifest.xml` inside `<application>` as `<meta-data android:name="com.google.android.geo.API_KEY" android:value="YOUR_API_KEY" />`. Inject the value from local properties or secrets, and never hardcode it in source.

## 🚧 Critical Anti-Hallucination Guards
- **Trap**: Do not ask for `ACCESS_BACKGROUND_LOCATION` up front. Android explicitly rejects apps that do this. You must ask for Foreground location first, explain the need, and only then ask the user to elevate to Background location.
- **Trap**: Do not call `LocationManager` directly. Use `FusedLocationProviderClient` from Google Play Services.

## 🧪 Verification

- Deny location permission and confirm the map and location-dependent screens still work without crashing.
- Confirm the background location request appears only after foreground location has been granted.
- Check battery impact with the Energy Profiler (View > Tool Windows > Profiler in Android Studio) to confirm location updates are not polling continuously while the app is idle.
- Search for leftover direct platform usage with `grep -rn "LocationManager" app/src`.

## 🔗 Related Resources

- [Jetpack Compose skill](../android-jetpack-compose/SKILL.md): building the Compose UI around `GoogleMap`.
- [Background execution skill](../android-background-execution/SKILL.md): background work such as geofencing and location updates.
- [Performance audit skill](../android-performance-audit/SKILL.md): profiling battery and performance impact.
