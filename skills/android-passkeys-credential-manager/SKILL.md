---
name: android-passkeys-credential-manager
description: "Use when adding passkeys, saved passwords, or Sign in with Google to an Android app with Credential Manager, including Digital Asset Links setup and server-side WebAuthn verification."
category: security
risk: medium
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@passkeys"
    - "credential-manager"
    - "passkey"
    - "webauthn"
    - "assetlinks"
---

# Android Passkeys and Credential Manager Excellence 🔑

Patterns for sign-in with passkeys, saved passwords, and Google accounts through Jetpack Credential Manager. The client gathers and returns credentials. The server issues challenges and verifies every response. Passwords stay as a fallback until passkey sign-in works end to end.

## ⚡ When to Use

- **Sign-in**: Offering passkeys, saved passwords, or Google sign-in on the login screen.
- **Registration**: Creating a passkey after a user signs in with a password.
- **Account linking**: Connecting an existing account to the app's domain for passkeys.
- **Server work**: Issuing challenges and verifying WebAuthn responses.

## 🏗️ Core Rules / Pillars

### 1. Dependencies

- **Dependency**: `androidx.credentials:credentials`, plus `androidx.credentials:credentials-play-services-auth` for passkeys and saved passwords on devices that need the Play services provider. For Google sign-in, add `com.google.android.libraries.identity.googleid:googleid`. Check the Credential Manager release notes for the current set.
- **Guiderail**: Use the Jetpack `androidx.credentials` API, not the framework `android.credentials` API. The Jetpack library works across API levels.

### 2. Sign-In Request

- **Pattern**: Ask for all supported credential types in one request. The server sends the passkey challenge JSON, and the request includes the password option. Pass the Activity to `getCredential`, because the system sheet needs it.
- **Anti-Pattern**: NEVER pass the application context to `getCredential`. The sheet needs an Activity. NEVER generate the challenge on the client.
- **Implementation**:
  ```kotlin
  val request = GetCredentialRequest(
      credentialOptions = listOf(
          GetPublicKeyCredentialOption(requestJson = challengeJsonFromServer),
          GetPasswordOption(),
      ),
  )

  val result = credentialManager.getCredential(context = activity, request = request)
  when (val credential = result.credential) {
      is PublicKeyCredential -> verifyOnServer(credential.authenticationResponseJson)
      is PasswordCredential -> signInWithPassword(credential.id, credential.password)
      else -> handleUnknownCredential(credential)
  }
  ```

### 3. Create a Passkey

- **Pattern**: After a successful sign-in with another method, ask the user to create a passkey. Send the registration options from the server and send the response back for verification.
- **Implementation**:
  ```kotlin
  val request = CreatePublicKeyCredentialRequest(requestJson = registrationJsonFromServer)
  val response = credentialManager.createCredential(context = activity, request = request)
  val registration = (response as CreatePublicKeyCredentialResponse).registrationResponseJson
  verifyRegistrationOnServer(registration)
  ```
- **Guiderail**: Save a password with `CreatePasswordRequest` after a password sign-in, so the user gets saved-password support too.

### 4. Server Verification

- **Pattern**: Generate a random challenge on the server for each request. Make it single-use with a short expiry. Verify the origin, the RP ID, the signature, and the counter before you accept a response.
- **Origin**: For Android apps, the origin is `android:apk-key-hash:` followed by the base64url-encoded SHA-256 of the app's signing certificate.
- **Anti-Pattern**: NEVER accept a challenge the client produced. NEVER skip origin or signature verification to make tests pass.

### 5. Digital Asset Links

- **Pattern**: Host `/.well-known/assetlinks.json` on the domain that the app and the passkeys are tied to. List the package name and the signing certificate SHA-256. Use the relation that Google's passkey docs specify for Credential Manager.
- **Implementation**:
  ```json
  [{
    "relation": ["delegate_permission/common.get_login_creds"],
    "target": {
      "namespace": "android_app",
      "package_name": "com.example.app",
      "sha256_cert_fingerprints": ["AA:BB:CC:..."]
    }
  }]
  ```
- **Guiderail**: Include the Play App Signing certificate fingerprint for Play builds, and the debug fingerprint for local testing.

### 6. Errors and Fallbacks

- **Pattern**: Handle `NoCredentialException` by offering sign-up, and handle `GetCredentialCancellationException` as a normal dismissal with no error message. Keep the password form as a visible fallback.
- **Anti-Pattern**: NEVER show an error when the user cancels the sheet. NEVER remove password sign-in until passkey sign-in has shipped and been tested.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `CredentialManager.create(context)` accepts any Context, but `getCredential` and `createCredential` need an Activity to show UI. Pass the Activity.
- **Trap**: `GetCredentialException` has subclasses such as `NoCredentialException` and `GetCredentialCancellationException`. Catch the subclasses before the parent type.
- **Trap**: `PublicKeyCredential` responses are JSON strings. Send them to the server as-is. Don't reparse or reformat them before verification.
- **Trap**: Passkeys won't work without matching Digital Asset Links on the domain. A passkey sheet that shows nothing usually means the links are missing or wrong.

## 🧪 Verification

- Test on a device with Google Password Manager signed in, and on an emulator with the Play Store image if you need saved-password flows.
- Check the Digital Asset Links file with Google's Digital Asset Links tester, and confirm the response is HTTP 200 without a redirect.
- Test cancel, no-credential, and offline cases, and confirm the password fallback still works.

## 🔗 Related Resources

- [Credential Manager for Android](https://developer.android.com/identity/sign-in/credential-manager)
- [Passkeys on Android](https://developer.android.com/identity/passkeys)
- [Google Workspace Expert Skill](../android-google-workspace-expert/SKILL.md)
- [Security Hardened Skill](../android-security-hardened/SKILL.md)
- [Enterprise Security Skill](../android-enterprise-security/SKILL.md)
