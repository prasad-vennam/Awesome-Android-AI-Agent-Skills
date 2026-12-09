---
name: android-gemini-nano
description: "Use when integrating Google Gemini Nano via AICore for on-device ML."
category: ai-native
risk: medium
source: community
date_added: "2026-04-07"
metadata:
  triggers:
    - "@gemini-nano"
    - "aicore"
    - "on-device ai"
---

# Android Gemini Nano On-Device Integration 🧠

Gemini Nano allows for powerful, completely on-device AI generation. Because it runs locally via the AICore Android system service, careful life-cycle and asynchronous resource management is required.

## ⚡ When to Use

- When building chat interfaces, generating summaries, or drafting text without cloud latency.
- When the user asks to integrate "Gemini Nano" or "AICore".

## 🏗️ Core Rules / Pillars

### 1. AICore Dependency and Availability Check

- **Pattern**: AICore might not be downloaded or fully initialized. Always check availability before starting a session.
- **Implementation**:
  ```kotlin
  // Dependency: com.google.mlkit:genai-prompt:1.0.0
  // Imports: com.google.mlkit.genai.prompt.Generation,
  //          com.google.mlkit.genai.common.FeatureStatus, com.google.mlkit.genai.common.DownloadStatus
  val generativeModel = Generation.getClient()  // Call generativeModel.close() when the owner is destroyed (for example in onCleared())
  
  // ALWAYS check status first. checkStatus() returns an Int matching FeatureStatus.
  viewModelScope.launch {
      when (generativeModel.checkStatus()) {
          FeatureStatus.AVAILABLE -> { /* Ready: start a session */ }
          FeatureStatus.DOWNLOADABLE -> {
              // Model is not on the device yet. Start the download and report progress.
              generativeModel.download().collect { status ->
                  when (status) {
                      is DownloadStatus.DownloadStarted -> { /* Show progress UI */ }
                      is DownloadStatus.DownloadProgress -> { /* Update progress */ }
                      DownloadStatus.DownloadCompleted -> { /* Ready: start a session */ }
                      is DownloadStatus.DownloadFailed -> { /* Show fallback UI */ }
                  }
              }
          }
          FeatureStatus.DOWNLOADING -> { /* Download in progress: show waiting UI */ }
          FeatureStatus.UNAVAILABLE -> { /* Device cannot run the model: show fallback UI */ }
      }
  }
  ```

### 2. Streaming Responses with Flow

- **Pattern**: Because generation can take time on low-end devices, always use `generateContentStream` to stream the UI update instead of waiting for the full response.
- **Anti-Pattern**: NEVER block the main thread.
- **Implementation**:
  ```kotlin
  viewModelScope.launch {
      generativeModel.generateContentStream(prompt)
          .catch { e -> handleError(e) }
          .collect { chunk ->
              _uiState.update { it.copy(text = it.text + chunk.candidates[0].text) }
          }
  }
  ```

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: The on-device API is the ML Kit GenAI Prompt API, package `com.google.mlkit.genai.prompt`. Do NOT use `com.google.ai.client.generativeai`; that is the cloud Google AI SDK. Do NOT hallucinate custom `AICoreManager` wrapper singletons.
- **Trap**: Do NOT start a session before checking `checkStatus()`. The model may need a download (`DOWNLOADABLE`, `DOWNLOADING`) or may be unsupported on the device (`UNAVAILABLE`).
- **Trap**: NEVER block the main thread while generating. Collect the response as a stream, as shown in Pillar 2.
- **Trap**: Class, method, and constant names in Pillar 1 and 2 were checked against `genai-prompt:1.0.0` (`Generation.getClient()`, `checkStatus()`, `download()`, `generateContentStream(String)`, `candidates[0].text`) and the ML Kit Prompt API docs. Re-check these names against developers.google.com/ml-kit/genai/prompt/android before each upgrade. Device availability behavior has NOT been verified on hardware.

## 🧪 Verification

- On a device where Gemini Nano is available, confirm the streamed text appears incrementally rather than all at once.
- On a device or state where `checkStatus()` returns `DOWNLOADABLE` or `UNAVAILABLE`, confirm the download flow or fallback UI is shown.
- Trigger a failure and confirm the `.catch` handler (`handleError`) runs.
- Record a CPU trace with the Android Studio Profiler while a response streams, and confirm there is no main-thread blocking or jank.

## 🔗 Related Resources

- [Google AI Edge / AICore SDK](https://developer.android.com/ai/custom/aicore)
- [RAG and local on-device AI](../android-rag-local/SKILL.md)
- [Coroutines and Flow](../android-coroutines-expert/SKILL.md)
