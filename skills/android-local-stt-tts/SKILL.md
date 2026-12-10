---
name: android-local-stt-tts
description: "Use when adding on-device Speech-to-Text or Text-to-Speech without cloud latency."
category: ai-native
risk: low
source: community
date_added: "2026-04-07"
metadata:
  triggers:
    - "@stt"
    - "@tts"
    - "speech recognition"
---

# Android On-Device Speech (TTS & STT) 🎤

Implementing accessible voice interfaces.

## ⚡ When to Use
- When handling local voice commands or reading text aloud.

## 🏗️ Core Rules / Pillars

### 1. Standard TTS initialization
- **Pattern**: Initialize `TextToSpeech` and pass `OnInitListener`. Always wait until initialization is successful before calling `.speak()`.

### 2. SpeechRecognizer Intent
- **Pattern**: Create the recognizer with `SpeechRecognizer.createSpeechRecognizer(context)`, set a `RecognitionListener`, and pass a `RecognizerIntent.ACTION_RECOGNIZE_SPEECH` intent to `startListening`. Add `RecognizerIntent.EXTRA_PREFER_OFFLINE` to ask for offline recognition.
- **Not a guarantee**: `createSpeechRecognizer` does not guarantee on-device recognition, and `EXTRA_PREFER_OFFLINE` is a request. The docs do not say what happens when no offline engine is available, so handle recognizer errors.
- **API levels**: `RecognizerIntent.EXTRA_PREFER_OFFLINE` added-in level not confirmed (the reference page and AOSP source show no `@since`). `SpeechRecognizer.isOnDeviceRecognitionAvailable(context)` and `SpeechRecognizer.createOnDeviceSpeechRecognizer(context)` added-in level not confirmed. The reference page labels both "Deprecated in API level 10000" (the in-development placeholder), but the AOSP `main` source has no `@Deprecated` annotation on either method, so treat that label as a docs artifact and verify on your target SDK before use.

```kotlin
// Offline is a preference, not a guarantee.
// Create, configure, and destroy the recognizer on the main thread.
val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
recognizer.setRecognitionListener(listener) // set before startListening
val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
    putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
}
recognizer.startListening(intent)
// Call recognizer.destroy() when the screen is disposed (required by the docs).
```

## 🚧 Critical Anti-Hallucination Guards
- **Trap**: Ensure `RECORD_AUDIO` permission is requested *before* initializing the SpeechRecognizer.
- **Trap**: Do not call `.speak()` until the `OnInitListener` reports successful initialization.
- **Trap**: Do not describe `createSpeechRecognizer` as on-device. The docs do not guarantee on-device recognition.
- **Trap**: Do not state an added-in API level for `EXTRA_PREFER_OFFLINE` or the on-device factory methods. None is confirmed in the reference or AOSP source ("level not confirmed").

## 🧪 Verification

- Trigger a read-aloud action immediately after the screen opens and confirm in Logcat that `.speak()` is not reached before the `OnInitListener` success callback.
- Deny `RECORD_AUDIO` (Settings > Apps > [your app] > Permissions) and confirm the app requests the permission before creating the recognizer and handles the denial without crashing.
- Run the voice command flow on a physical device, since speech behavior depends on the device's own speech engines.
- Run one dictation with the network turned off and confirm the app handles any recognizer error without crashing. Success alone does not prove on-device recognition.

## 🔗 Related Resources

- [Accessibility skill](../android-accessibility/SKILL.md): voice interfaces and TalkBack navigation.
