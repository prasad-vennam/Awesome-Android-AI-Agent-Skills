---
name: android-security-hardened
description: "Use when securing Android applications, implementing Biometric auth, or encrypting sensitive data locally."
category: security
risk: high
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@android-security"
    - "biometric-auth"
    - "keystore"
    - "encrypted-prefs"
    - "root-detection"
---

# Android Security Hardening 🛡️🔐

Professional security practices for protecting sensitive user data, identity, and application integrity on Android devices.

## ⚡ When to Use
- **Biometric Authentication**: Fingerprint/Face ID for app lock.
- **Local Encryption**: Securing login tokens or user profiles.
- **Keystore Management**: Safe storage of cryptographic keys.
- **Root/Emulator Detection**: Verifying device integrity for high-risk apps.
- **Certificate Pinning**: Hardening HTTPS via network security config.

## 🏗️ Core Rules / Pillars

### 1. Identity
- **Pattern**: Strong authentication (OIDC, Biometrics).
- **Implementation**: Use the **androidx.biometric** library (BiometricPrompt) for consistent UI across devices.
- **Guiderail**: **Class 3 (Strong)**: Highest security, requires biological match.
- **Guiderail**: **Class 2 (Weak)**: Fallback for older devices.

### 2. Confidentiality
- **Pattern**: Encrypting data at rest and in transit.
- **Anti-Pattern**: NEVER store encryption keys in resources or hardcoded.
- **Implementation**: In the Android Keystore System, use `KeyGenerator` initialized with a `KeyGenParameterSpec` built from `KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT` and `setBlockModes(KeyProperties.BLOCK_MODE_GCM)`.
- **Guiderail**: Use **GCM (Galois/Counter Mode)** for authenticated encryption.
- **Deprecated (verify before use)**: `androidx.security:security-crypto` (`EncryptedSharedPreferences`, `MasterKey`) is deprecated. Its release notes for 1.1.0-beta01 (June 4, 2025) say: "Deprecated all APIs in favour of existing platform APIs and direct use of Android Keystore." The maven metadata checked on 2026-12-07 still lists 1.1.0 (July 30, 2025) as the latest release. Re-check the release notes before adding the dependency. The release notes name no specific replacement artifact; they point to existing platform APIs and direct use of the Android Keystore System.
- **Legacy example (deprecated library)**: Use `Jetpack Security` to encrypt standard `SharedPreferences` (EncryptedSharedPreferences). Do not copy this into new code without checking the status above:
```kotlin
val masterKey = MasterKey.Builder(context).setKeyScheme(AES256_GCM).build()
val sharedPrefs = EncryptedSharedPreferences.create(
    context, "secret_prefs", masterKey, AES256_SIV, AES256_GCM
)
```
- **Implementation** (No Backup): Use `android:allowBackup="false"` for sensitive data.
- **Guiderail**: Always use **HTTPS** (TLS 1.2+).
- **Implementation** (Cleartext Traffic): Use `android:usesCleartextTraffic="false"` in the manifest.
- **Implementation** (Certificate Pinning): Use the `network-security-config.xml` to limit trusted CAs.

### 3. Integrity
- **Pattern**: Preventing tampering (App signing, Root check).
- **Implementation** (Root Detection): Use libraries like `RootBeer` or `Google Play Integrity API`.
- **Implementation** (Emulator Detection): Verify system properties (`ro.product.model`, `ro.hardware`).
- **Implementation** (ProGuard/R8): Obfuscate sensitive classes and strings. **CRITICAL WARNING**: Misconfigured R8 rules *will* crash the app if reflection relies on stripped classes. (See [CI/CD Expert Skill](../android-ci-cd-expert/SKILL.md) for R8 configuration guidelines).
- **Guiderail**: Sanitize all external inputs (Intents, WebViews).

### 4. Available
- **Pattern**: Ensuring resilience (DDoS protection, Offline access control).

### 5. Audit
- **Pattern**: Logging security-relevant events safely.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: NEVER store encryption keys in resources or hardcode them. Keep keys in the Android Keystore System.
- **Trap**: `androidx.security:security-crypto` is deprecated (see Confidentiality). Confirm its current status before adding the dependency.
- **Trap**: Misconfigured R8 rules *will* crash the app if reflection relies on stripped classes. Review R8 rules as described in the [CI/CD Expert Skill](../android-ci-cd-expert/SKILL.md).
- **Trap**: Do NOT leave backups enabled for sensitive data. Set `android:allowBackup="false"`.
- **Trap**: Do NOT allow cleartext traffic. Set `android:usesCleartextTraffic="false"` and use HTTPS (TLS 1.2+).
- **Trap**: Do NOT pass external inputs (Intents, WebViews) into sensitive logic without sanitizing them.

## 🧪 Verification

- **MobSF**: Use Mobile Security Framework to scan for vulnerabilities.
- **Runtime Checks**: Use ADB to verify private data is NOT accessible to other apps.
- **OWASP MSTG**: Follow the Mobile Security Testing Guide.

## 🔗 Related Resources
- [Android Security Best Practices](https://developer.android.com/topic/security/best-practices)
- [Jetpack Security (Crypto)](https://developer.android.com/topic/security/data)
- [Play Integrity API](https://developer.android.com/google/play/integrity)
- [CI/CD Expert Skill](../android-ci-cd-expert/SKILL.md)
- [Enterprise Security Skill](../android-enterprise-security/SKILL.md)
- [Networking (Retrofit) Skill](../android-networking-retrofit/SKILL.md)
