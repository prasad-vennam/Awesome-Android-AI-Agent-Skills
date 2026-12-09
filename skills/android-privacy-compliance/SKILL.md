---
name: android-privacy-compliance
description: "Use when auditing or implementing privacy and data protection in an Android app: sensitive data storage, permission scope, logging of personal data, backup and export exposure, data leakage, and alignment of the Play Data safety form with the app's actual behavior."
category: security
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@privacy-compliance"
    - "data-safety"
    - "pii-logging"
    - "backup-security"
    - "permission-audit"
---

# Android Privacy Compliance 🔏

Find where an app collects, stores, logs, shares, and exposes personal data, and fix what it shouldn't do. This skill produces evidence and recommendations. It does not certify legal compliance, so findings that depend on legal interpretation go to the privacy or legal team.

## ⚡ When to Use

- **Privacy audit**: Before a release, or when reviewing a change that adds data collection.
- **Permissions review**: Checking whether the app requests more permissions than its features need.
- **Sensitive data handling**: Tokens, credentials, health, location, or contact data.
- **Data safety form**: Checking that the Play Console disclosures match the code.
- **Logging review**: Finding personal data written to logcat, crash reports, or analytics.

For storage encryption, key management, and hardening, see [Security Hardened](../android-security-hardened/SKILL.md) and [Enterprise Security](../android-enterprise-security/SKILL.md). This skill covers the data-handling side.

## 🏗️ Core Rules

### 1. Inventory the Data

Before judging any code, list what personal or sensitive data the app handles and where it goes.

- **Collected**: user input, device identifiers, location, health, contacts, photos, and account data.
- **Stored**: Room, DataStore, SharedPreferences, files, and caches.
- **Transmitted**: API calls, analytics, crash reporting, and advertising SDKs.
- **Shared**: intents, content providers, clipboard, and third-party SDKs.

Find SDKs that collect data from the dependency list:

```bash
rg -n "analytics|crashlytics|firebase|sentry|ads|tracking" gradle/libs.versions.toml
```

### 2. Request Only the Permissions You Need

- Check the merged manifest, not only the app's own `AndroidManifest.xml`. Libraries add permissions during the manifest merge.
- Remove any permission no feature uses. Remove the `tools:node="remove"` override only if a library permission is confirmed unnecessary.
- Prefer permissions that don't require access to all data. Use the Photo Picker instead of `READ_MEDIA_IMAGES` when the user picks a few files. See [Storage and Media Access](../android-storage-media-access/SKILL.md).
- Request coarse location unless the feature needs fine location. Justify `ACCESS_BACKGROUND_LOCATION` to the user before asking for it.
- Show a rationale before the system permission prompt when the user might not understand why the app needs it.

### 3. Store Sensitive Data Carefully

- Don't store data you don't need. Shorten retention for anything you keep.
- Keep secrets and tokens out of plain `SharedPreferences`, logs, and build config. Use Android Keystore-backed encryption as described in [Security Hardened](../android-security-hardened/SKILL.md).
- Clear sensitive data on sign-out and account deletion.

### 4. Never Log Personal Data

- Don't log tokens, passwords, emails, phone numbers, precise location, health values, or full request and response bodies.
- Check every `Log.*`, `println`, and `Timber` call that includes variables from user or network data.
- Strip debug logging in release builds with R8 rules, and don't rely on that alone. Remove the sensitive log statement.
- Apply the same rule to crash reports and analytics events. Don't attach user input as custom keys or event parameters.

```bash
rg -n "Log\.[dviwe]\(|println\(|Timber\." --glob "*.kt" --glob "*.java"
```

### 5. Control Backup and Export

- Set backup rules explicitly. On Android 12 and later, use `android:dataExtractionRules`. On Android 6 through 11, use `android:fullBackupContent`. `allowBackup` defaults to true, so the rules must exclude sensitive files.
- Exclude tokens, databases with personal data, and caches from cloud backup and device transfer.
- Set `android:exported` explicitly on every activity, service, receiver, and provider. On targets of Android 12 and later, components with intent filters must declare it.
- Restrict `FileProvider` to the specific paths it shares, and grant URI permissions only when needed.
- See [Deep Links and App Links](../android-deep-links-app-links/SKILL.md) for exported entry points that accept external input.

### 6. Prevent Leakage Through the UI and System

- **Screenshots and recents**: Set `FLAG_SECURE` on windows that show sensitive data. In Compose dialogs and popups, use `SecureFlagPolicy`.
- **Clipboard**: On Android 13 and later, mark sensitive clipboard content with `ClipDescription.EXTRA_IS_SENSITIVE`, and clear it when it's no longer needed.
- **WebView**: Don't load untrusted content with JavaScript bridges or file access enabled. See [WebView](../android-webview/SKILL.md).
- **Cleartext traffic**: Keep `usesCleartextTraffic` off, and declare any exceptions in a network security config.

### 7. Check Third-Party SDKs

- For each SDK, confirm what data it collects, whether it collects it by default, and whether it can be turned off.
- Make sure SDK data collection is disclosed in the privacy policy and in the Play Data safety form.
- See [Firebase Engagement](../android-firebase-engagement/SKILL.md) for Crashlytics and Analytics setup, and check which events and user properties are sent.

### 8. Align the Play Data Safety Form

- Compare the data categories the app and its SDKs collect against the Data safety form in Play Console. Undeclared collection is a policy issue.
- If the app lets users create accounts, check the current Play policy for in-app account deletion. Confirm the wording in the Play Console policy center before relying on it.
- Keep the privacy policy URL current and consistent with the code.

## 🔍 Audit Procedure

1. Inventory data and SDKs (Rule 1).
2. Check the merged manifest for permissions and exported components (Rules 2 and 5).
3. Review storage code for what is saved and for how long (Rule 3).
4. Search for logging of user or network data (Rule 4).
5. Check backup rules and exported components (Rule 5).
6. Check UI and clipboard handling for sensitive screens (Rule 6).
7. Compare findings with the Data safety form and privacy policy (Rule 8).

Report each finding with the file and line, the data involved, the risk, and the suggested fix. Mark any finding that needs legal review as such.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Declaring the app compliant. This skill finds evidence and recommends fixes; it does not certify compliance.
- **Trap**: Checking only the app's manifest. Library permissions appear in the merged manifest.
- **Trap**: Treating release R8 stripping as the fix for logging. Remove the sensitive log statement.
- **Trap**: Leaving `allowBackup` at its default for an app that stores tokens or personal data.
- **Trap**: Disabling `FLAG_SECURE` or certificate checks to make a screen or network call work in testing. Fix the test setup instead.
- **Trap**: Stating Play policy requirements from memory. Confirm them in the current Play Console policy center.

## 🧪 Verification

- [ ] Every collected data type appears in the inventory, with its storage and transmission path.
- [ ] Permissions were checked in the merged manifest, and each one maps to a feature.
- [ ] No tokens, credentials, or personal data appear in logs, crash reports, or analytics in a test run.
- [ ] Backup rules exclude sensitive data, and every component declares `android:exported`.
- [ ] The Data safety form and privacy policy were compared with the inventory.
- [ ] Findings that need legal review are marked.

## 🔗 Related Resources

- [Security Hardened](../android-security-hardened/SKILL.md)
- [Enterprise Security](../android-enterprise-security/SKILL.md)
- [Storage and Media Access](../android-storage-media-access/SKILL.md)
- [Deep Links and App Links](../android-deep-links-app-links/SKILL.md)
- [WebView](../android-webview/SKILL.md)
- [Firebase Engagement](../android-firebase-engagement/SKILL.md)
- [Health Connect](../android-health-connect/SKILL.md)
- [Location and Maps](../android-location-maps/SKILL.md)
