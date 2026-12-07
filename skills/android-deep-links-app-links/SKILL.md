---
name: android-deep-links-app-links
description: "Use when adding deep links, verified App Links, or custom URI schemes to an Android app, including intent filters, Navigation Compose deep links, assetlinks.json hosting, and link verification."
category: integrations
risk: medium
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@deep-links"
    - "app-links"
    - "deep-link"
    - "autoVerify"
    - "assetlinks"
---

# Android Deep Links and App Links Excellence 🔗

Patterns for opening specific screens from links. Use verified App Links for `https` links you own, so they open the app directly without a chooser. Treat every value from a link as untrusted input.

## ⚡ When to Use

- **Link routing**: Opening a product, profile, or item screen from a web URL or message.
- **Verification**: Making `https` links open the app directly, with no disambiguation dialog.
- **Custom schemes**: Adding an internal or fallback scheme such as `myapp://`.
- **Navigation wiring**: Mapping link patterns to Navigation Compose destinations.

## 🏗️ Core Rules / Pillars

### 1. Intent Filters

- **Pattern**: Add an `https` intent filter with `android:autoVerify="true"` for each host you own. Use `pathPrefix` or `pathPattern` for the paths you handle. Keep the filter as narrow as the screens you support.
- **Anti-Pattern**: NEVER use `autoVerify` for a host you don't control or haven't set up in `assetlinks.json`. Verification fails, and the link shows a chooser.
- **Implementation**:
  ```xml
  <activity android:name=".MainActivity" android:exported="true" android:launchMode="singleTop">
      <intent-filter android:autoVerify="true">
          <action android:name="android.intent.action.VIEW" />
          <category android:name="android.intent.category.DEFAULT" />
          <category android:name="android.intent.category.BROWSABLE" />
          <data android:scheme="https" android:host="www.example.com" android:pathPrefix="/items" />
      </intent-filter>
  </activity>
  ```

### 2. Host assetlinks.json

- **Pattern**: Serve `/.well-known/assetlinks.json` from each host. Include the package name and the SHA-256 fingerprint of each signing certificate that the app ships with.
- **Implementation**:
  ```json
  [{
    "relation": ["delegate_permission/common.handle_all_urls"],
    "target": {
      "namespace": "android_app",
      "package_name": "com.example.app",
      "sha256_cert_fingerprints": ["AA:BB:CC:..."]
    }
  }]
  ```
- **Guiderail**: Serve the file over HTTPS with a 200 response and no redirects. Include the Play App Signing fingerprint for Play builds, and the debug fingerprint if you test verified links in debug builds.

### 3. Route to Screens

- **Pattern**: Map link patterns to destinations in Navigation Compose with `navDeepLink`. Parse IDs from the path in the destination, not in the Activity.
- **Implementation**:
  ```kotlin
  composable(
      route = "item/{id}",
      deepLinks = listOf(navDeepLink { uriPattern = "https://www.example.com/items/{id}" }),
  ) { backStackEntry ->
      ItemScreen(id = backStackEntry.arguments?.getString("id").orEmpty())
  }
  ```
- **Guiderail**: For `singleTop` activities, handle new links in `onNewIntent` as well as `onCreate`, and pass the new intent to the navigation host.

### 4. Validate Everything from a Link

- **Pattern**: Validate IDs, query parameters, and any URL before you use them. Accept only expected formats, and fail to a safe screen.
- **Anti-Pattern**: NEVER open an arbitrary URL taken from a link parameter. That creates an open redirect. NEVER pass a link's raw value into a database query, file path, or WebView without validation.
- **Guiderail**: For the wider intent surface, see `android-intent-security`.

### 5. Custom Schemes

- **Pattern**: Use a custom scheme such as `myapp://` for internal routing or as a fallback. Custom schemes aren't verified, so any app can register the same scheme.
- **Anti-Pattern**: NEVER use a custom scheme as the redirect for sign-in or payment callbacks without state and PKCE checks. Use an App Link for those callbacks.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `android:autoVerify` only applies to `http` and `https` intent filters. It has no effect on custom schemes.
- **Trap**: Verification runs at install time and uses the signing certificate of the installed build. A debug build fails verification if its fingerprint is missing from the file.
- **Trap**: `pathPattern` supports glob patterns, not regex. Use `pathPrefix` when you can, because it's easier to reason about.
- **Trap**: Navigation Compose deep links match the URI pattern you give. A pattern that doesn't match the intent's data never routes, and the app opens the start destination.

## 🧪 Verification

- Check the state of each host with `adb shell pm get-app-links com.example.app`.
- Re-run verification with `adb shell pm verify-app-links --re-verify com.example.app`, then check the state again.
- Open a link from the command line: `adb shell am start -a android.intent.action.VIEW -d "https://www.example.com/items/42"`.
- Use the App Links Assistant in Android Studio (Tools > App Links Assistant) to check the manifest.

## 🔗 Related Resources

- [App Links](https://developer.android.com/training/app-links)
- [Navigation deep links](https://developer.android.com/guide/navigation/design/deep-link)
- [Navigation Expert Skill](../android-navigation-expert/SKILL.md)
- [Security Hardened Skill](../android-security-hardened/SKILL.md)
