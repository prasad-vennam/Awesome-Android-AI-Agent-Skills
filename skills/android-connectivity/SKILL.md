---
name: android-connectivity
description: "Use when checking or observing network connectivity in Android apps with ConnectivityManager: detecting the online state, reacting to network changes with NetworkCallback, choosing Wi-Fi or cellular, and requesting a specific network. Covers validated internet access, metered networks, location redaction, and deprecated APIs."
category: core-android
risk: low
source: community
date_added: "2026-12-08"
metadata:
  triggers:
    - "@connectivity"
    - "connectivity-manager"
    - "network-callback"
    - "network-capabilities"
    - "network-request"
    - "metered-network"
    - "is-online"
---

# Android Connectivity 📶

Network state changes often, so a check that was true a moment ago can be false now. Use the platform callbacks to react to changes, and read the capabilities that the network reports. Do not poll, and do not treat "connected" as "internet works".

For HTTP clients and retry logic, see the [Networking with Retrofit skill](../android-networking-retrofit/SKILL.md). For exposing network changes as a Flow, see the [Coroutines & Concurrency Expert skill](../android-coroutines-expert/SKILL.md).

## ⚡ When to Use

- **Online State**: Showing an offline banner or deferring a sync.
- **Network Changes**: Reacting when Wi-Fi comes back or cellular drops.
- **Cost Decisions**: Skipping large downloads on a metered connection.
- **Network Selection**: Sending a request over a specific transport, such as Wi-Fi.
- **Deprecation Cleanup**: Replacing old `NetworkInfo` and `TYPE_*` checks.

## 🏗️ Core Rules / Pillars

### 1. Declare the Permission

- **Dependency**: `android.permission.ACCESS_NETWORK_STATE` in `AndroidManifest.xml`. Every `ConnectivityManager` call in this skill needs it.
- **Guiderail**: Without the permission, these calls throw `SecurityException`.

### 2. Observe Changes with NetworkCallback

- **Pattern**: Register a `ConnectivityManager.NetworkCallback` with `registerDefaultNetworkCallback` to follow the default network. Use `registerNetworkCallback` with a `NetworkRequest` to follow a specific kind of network. Call `unregisterNetworkCallback` when you stop observing.
- **Anti-Pattern**: Do not poll `getActiveNetwork()` on a timer. It is a snapshot, and it misses changes between polls.
- **Anti-Pattern**: Do not call synchronous `ConnectivityManager` methods inside a callback. Read the `Network` and `NetworkCapabilities` values that the callback passes in.
- **Implementation**:
  ```kotlin
  class ConnectivityObserver(private val connectivityManager: ConnectivityManager) {

      fun observeInternet(): Flow<Boolean> = callbackFlow {
          val callback = object : ConnectivityManager.NetworkCallback() {
              override fun onCapabilitiesChanged(
                  network: Network,
                  networkCapabilities: NetworkCapabilities,
              ) {
                  trySend(networkCapabilities.hasValidatedInternet())
              }

              override fun onLost(network: Network) {
                  trySend(false)
              }
          }
          connectivityManager.registerDefaultNetworkCallback(callback)
          awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
      }.distinctUntilChanged()

      private fun NetworkCapabilities.hasValidatedInternet(): Boolean =
          hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
              hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
  }
  ```
- **Guiderail**: A `callbackFlow` must call `awaitClose`, and `awaitClose` is where the callback is unregistered. `distinctUntilChanged()` stops collectors from seeing repeated values.

### 3. Check Validated Internet, Not Just a Link

- **Pattern**: Require both `NET_CAPABILITY_INTERNET` and `NET_CAPABILITY_VALIDATED` before you say the app is online. The system sets `VALIDATED` after it confirms that the network can reach the internet.
- **Anti-Pattern**: Do not treat `onAvailable` as "internet works". It fires when a network appears. Validation can arrive later, in `onCapabilitiesChanged`.
- **Anti-Pattern**: Do not use `getActiveNetworkInfo()?.isConnected` as the online check. It reports that a link exists, not that the internet is reachable.

### 4. Choose by Transport and Cost

- **Pattern**: Check transports with `capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)` and `TRANSPORT_CELLULAR`.
- **Pattern**: Check `NET_CAPABILITY_NOT_METERED` before a large download, such as a video or a model file. Wi-Fi is usually unmetered, but a Wi-Fi hotspot can be metered, so check the capability and not the transport.
- **Anti-Pattern**: Do not check `TYPE_WIFI` or `TYPE_MOBILE`. They are deprecated since API 28.

### 5. Request a Specific Network

- **Pattern**: Build a `NetworkRequest` with `NetworkRequest.Builder()`, then call `requestNetwork`. Use the `Network` that `onAvailable` passes in to open a connection on that network.
- **Implementation**:
  ```kotlin
  val request = NetworkRequest.Builder()
      .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
      .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
      .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
      .build()

  val callback = object : ConnectivityManager.NetworkCallback() {
      override fun onAvailable(network: Network) {
          val connection = network.openConnection(url) as HttpURLConnection
          // Read the response, then release the request.
      }
  }
  connectivityManager.requestNetwork(request, callback)
  // Later, when the work is finished:
  connectivityManager.unregisterNetworkCallback(callback)
  ```
- **Guiderail**: Prefer `network.openConnection(url)` or `network.socketFactory` for one request. `bindProcessToNetwork(network)` routes every socket in the process, so call `bindProcessToNetwork(null)` to unbind when you finish.

### 6. Limit Location Data

- **Guiderail**: From API 31, the system redacts location data from `NetworkCapabilities`, such as Wi-Fi SSID details, unless the callback is created with `NetworkCallback(FLAG_INCLUDE_LOCATION_INFO)`.
- **Guiderail**: Set the flag only when the app uses the data, and request the location permission first. Do not set it for a plain online check.

### 7. Replace Deprecated APIs

- **Replace**: `getActiveNetworkInfo()` and `getNetworkInfo(Network)` (API 29) with `getActiveNetwork()` and `getNetworkCapabilities(network)`.
- **Replace**: `getAllNetworkInfo()` and `getNetworkInfo(int)` (API 23) with the callbacks in rule 2.
- **Replace**: `getAllNetworks()` (API 31) with `registerNetworkCallback`.
- **Replace**: `TYPE_*` constants (API 28) with `hasTransport(...)`.
- **Replace**: The `CONNECTIVITY_ACTION` broadcast with a `NetworkCallback`. Apps targeting API 24 and higher do not receive it through a receiver declared in the manifest.
- **Replace**: `getProcessDefaultNetwork` (API 23) with `getBoundNetworkForProcess()`, and `setProcessDefaultNetwork` (API 23) with `bindProcessToNetwork`. For a single request, prefer `Network.openConnection`.
- **Do Not Call**: `reportBadNetwork` (API 23).

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `onAvailable` does not mean the internet works. Wait for `NET_CAPABILITY_VALIDATED`.
- **Trap**: Do not use a `NetworkCallback` instance for two registrations. Create one instance per registration, or the second register call throws `IllegalArgumentException`.
- **Trap**: `unregisterNetworkCallback` throws `IllegalArgumentException` if the callback is not registered. Keep one owner for each registration, such as the `awaitClose` block above.
- **Trap**: `bindProcessToNetwork` changes routing for the whole process, not one request. Unbind it when the work is done.
- **Trap**: Do not call `connectivityManager.getNetworkCapabilities(network)` inside `onCapabilitiesChanged`. Use the `networkCapabilities` argument.
- **Trap**: `TYPE_WIFI`, `TYPE_MOBILE`, and `CONNECTIVITY_ACTION` are deprecated. Do not generate new code that uses them.
- **Trap**: `FLAG_INCLUDE_LOCATION_INFO` is the only way to get location-restricted details on API 31 and later. Setting it without the location permission does not return the data.

## 🧪 Verification

- **Permission**: Remove `ACCESS_NETWORK_STATE` from a debug build and confirm the first call fails with `SecurityException`. Restore it afterward.
- **Offline**: Turn on airplane mode while the observer is collecting. Confirm it emits `false`, then `true` after you turn airplane mode off.
- **No Internet**: Connect to a Wi-Fi network with no uplink, or a captive portal. Confirm the observer does not report `true` until the network validates.
- **Callbacks**: Run `adb shell dumpsys connectivity` and check that the app's callbacks are removed after the screen closes.
- **Metered**: Connect to a metered hotspot and confirm `NET_CAPABILITY_NOT_METERED` is absent.

## 🔗 Related Resources

- [Reading network state](https://developer.android.com/develop/connectivity/network-ops/reading-network-state)
- [Networking with Retrofit Skill](../android-networking-retrofit/SKILL.md)
- [Coroutines & Concurrency Expert Skill](../android-coroutines-expert/SKILL.md)
