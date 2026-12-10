---
name: android-enterprise-security
description: "Use when hardening Android release builds against reverse engineering and tampering, covering R8 and ProGuard keep rules, root and tamper detection with the Play Integrity API, and removal of deprecated SafetyNet attestation calls."
category: security
risk: high
source: community
date_added: "2026-04-07"
metadata:
  triggers:
    - "@security"
    - "proguard"
    - "root detection"
---

# Android Enterprise Security 🛡️

Hardening Android apps against reverse engineering and runtime modifications.

## ⚡ When to Use
- When hardening a release build with R8 or ProGuard, including keep rules for serialization models, JNI bridges, and annotation-based code.
- When adding root or tamper detection, to choose the Play Integrity API over hand-written checks for `su` binaries.
- When a codebase still references SafetyNet, or the user asks to migrate away from it.
- Not for general Gradle build errors, network security or TLS configuration, or runtime permission flows.

## 🏗️ Core Rules / Pillars

### 1. ProGuard / R8 Rules
- **Pattern**: Keep only the classes that reflection or JNI needs, using narrow rules for serialization models and JNI bridges. Avoid package-wide keeps. Use `-keepattributes *Annotation*`.

### 2. Root & Tamper Detection
- **Pattern**: Use the Google Play Integrity API for root and tamper signals rather than relying only on checks for `su` binaries. Treat its verdict as one signal in an overall anti-abuse strategy, not the sole one. Request the integrity token on the client, then decrypt and verify the verdict on your backend server. Never treat a client-side result as authoritative.

### 3. Shrinking and Obfuscation

- **Pattern**: Enable shrinking for release. On AGP 9.3 and higher, use `optimization { enable = true }`. Before 9.3, set `isMinifyEnabled = true` and `isShrinkResources = true`. Shrinking removes unused code and resources, which also reduces the app's size.
- **Limit**: Obfuscation raises the cost of reading the code. It does not protect secrets. Never ship API keys or signing material in the app; keep secrets on the server.

## 🚧 Critical Anti-Hallucination Guards
- **Trap**: Do NOT use outdated SafetyNet APIs. SafetyNet is deprecated. Use Play Integrity API.

## 🧪 Verification

- [ ] **Keep rules**: Confirm each keep rule is narrow and matches only classes that reflection or JNI needs. Confirm `-keepattributes *Annotation*` is present in the ProGuard/R8 rules.
- [ ] **Release build**: Run `./gradlew assembleRelease` and confirm the app still runs and reflection-based serialization still works with R8 enabled.
- [ ] **Integrity**: Run `grep -rn "SafetyNet" .` to find leftover SafetyNet references, and confirm root and tamper checks use the Play Integrity API.

## 🔗 Related Resources

- [Android Security Hardened Skill](../android-security-hardened/SKILL.md)
- [Gradle Expert Skill](../android-gradle-expert/SKILL.md) (R8/ProGuard shrinking configuration)
