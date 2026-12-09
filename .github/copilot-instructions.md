# Android AI Agent Skills

You are an expert Android developer. When the user asks you to implement a specific feature or pattern, you MUST refer to the local `skills/` directory for exact architectural guidelines and guardrails. Below is an index of locally available knowledge:

## agent-codebase-navigation
- **Scope**: Use when an agent must find the files relevant to a change and trace how a symbol, route, or data flow connects across modules, including its definitions, callers, dependencies, and tests.
- **File Path**: `skills/agent-codebase-navigation/SKILL.md`

## agent-context-engineering
- **Scope**: Use when an agent must work in a large codebase or a long session and should retrieve only the context the current step needs, instead of loading every file or relying on memory of earlier reads.
- **File Path**: `skills/agent-context-engineering/SKILL.md`

## agent-regression-analysis
- **Scope**: Use when an agent must identify what a code change could break, by finding its callers, public API changes, shared state, and the tests that cover the affected behavior, either before or after the change.
- **File Path**: `skills/agent-regression-analysis/SKILL.md`

## agent-task-planning
- **Scope**: Use when breaking a requirement into ordered milestones before implementing it, so that each milestone has an exit condition that can be verified.
- **File Path**: `skills/agent-task-planning/SKILL.md`

## agent-technical-documentation
- **Scope**: Use when an agent must write architecture or implementation documentation for a codebase, grounded in the code it has read, with file citations, explicit open questions, and no claims that the code does not support.
- **File Path**: `skills/agent-technical-documentation/SKILL.md`

## agent-verification-gates
- **Scope**: Use when an agent is about to report a change as complete, fixed, or passing, so that the claim is backed by named checks that were actually run and whose results are reported as they came out.
- **File Path**: `skills/agent-verification-gates/SKILL.md`

## android-accessibility
- **Scope**: Use when improving app accessibility, ensuring WCAG compliance, or fixing TalkBack navigation for Android.
- **File Path**: `skills/android-accessibility/SKILL.md`

## android-adaptive-layouts
- **Scope**: Use when supporting tablets, foldables, and different screen sizes in Android apps with Jetpack Compose.
- **File Path**: `skills/android-adaptive-layouts/SKILL.md`

## android-adb-terminal
- **Scope**: Use when interacting with Android emulators or physical devices via ADB (Android Debug Bridge).
- **File Path**: `skills/android-adb-terminal/SKILL.md`

## android-api-compatibility
- **Scope**: Use when code calls Android APIs newer than the app's minSdk, when raising minSdk or targetSdk, or when fixing NewApi and ObsoleteSdkInt lint issues by guarding calls or choosing AndroidX and desugared alternatives.
- **File Path**: `skills/android-api-compatibility/SKILL.md`

## android-appfunctions
- **Scope**: Use when exposing app actions to AI agents and system assistants with AppFunctions (androidx.appfunctions): declaring functions and serializable types, registering the AppFunctionService, gating functions at runtime, and verifying them with adb. Experimental preview; check the version before you use it.
- **File Path**: `skills/android-appfunctions/SKILL.md`

## android-automotive-apps
- **Scope**: Use when building apps for Android Auto or Android Automotive OS, including Car App Library templates, car media apps with Media3, host validation, and driver-distraction rules.
- **File Path**: `skills/android-automotive-apps/SKILL.md`

## android-background-execution
- **Scope**: Use when implementing background work in Android apps (API 30+), including WorkManager tasks, foreground services, and exact alarms, while respecting Doze mode and background execution limits.
- **File Path**: `skills/android-background-execution/SKILL.md`

## android-bluetooth-ble
- **Scope**: Use when implementing Bluetooth Low Energy features, wrapping BLE callbacks in Flows, or handling Android 12+ Bluetooth permissions.
- **File Path**: `skills/android-bluetooth-ble/SKILL.md`

## android-build-verification
- **Scope**: Use when you change any file in an Android project and need to confirm it still compiles. MANDATORY after every change: run an assembledDebug build to catch compilation or schema errors.
- **File Path**: `skills/android-build-verification/SKILL.md`

## android-camerax-mlkit
- **Scope**: Use when integrating CameraX with Google ML Kit for vision tasks.
- **File Path**: `skills/android-camerax-mlkit/SKILL.md`

## android-ci-cd-expert
- **Scope**: Use when setting up continuous integration/deployment (GitHub Actions), Gradle Play Publisher, Fastlane, or R8 Proguard rules for Release builds.
- **File Path**: `skills/android-ci-cd-expert/SKILL.md`

## android-clean-architecture
- **Scope**: Use when designing the architecture, data layer, domain models, or business logic for Android apps.
- **File Path**: `skills/android-clean-architecture/SKILL.md`

## android-code-review-expert
- **Scope**: Use when performing a code review for Android pull requests, focusing on architecture, memory safety, and UI excellence.
- **File Path**: `skills/android-code-review-expert/SKILL.md`

## android-compose-design-system
- **Scope**: Use when auditing or refactoring Jetpack Compose screens to replace hardcoded colors, dp and sp values, shapes, fonts, and strings with centralized design-system tokens and reusable components.
- **File Path**: `skills/android-compose-design-system/SKILL.md`

## android-compose-ui-testing
- **Scope**: Use when writing or fixing Jetpack Compose UI tests with ComposeTestRule, including finders, semantics, test tags, synchronization, and Hilt-enabled instrumented tests.
- **File Path**: `skills/android-compose-ui-testing/SKILL.md`

## android-connectivity
- **Scope**: Use when checking or observing network connectivity in Android apps with ConnectivityManager: detecting the online state, reacting to network changes with NetworkCallback, choosing Wi-Fi or cellular, and requesting a specific network. Covers validated internet access, metered networks, location redaction, and deprecated APIs.
- **File Path**: `skills/android-connectivity/SKILL.md`

## android-coroutines-expert
- **Scope**: Use when enforcing safe concurrency, correct Dispatcher usage, and proper Channel vs StateFlow patterns in ViewModels.
- **File Path**: `skills/android-coroutines-expert/SKILL.md`

## android-custom-drawing-canvas
- **Scope**: Use when creating custom UI components, charts, shaders, or hardware-accelerated drawing in Android with Jetpack Compose Canvas.
- **File Path**: `skills/android-custom-drawing-canvas/SKILL.md`

## android-debugging-expert
- **Scope**: Use when diagnosing an Android crash, ANR, lifecycle bug, or coroutine or Flow failure, where the fix must start from logcat, stack traces, and a reproduction rather than trial-and-error code changes.
- **File Path**: `skills/android-debugging-expert/SKILL.md`

## android-deep-links-app-links
- **Scope**: Use when adding deep links, verified App Links, or custom URI schemes to an Android app, including intent filters, Navigation Compose deep links, assetlinks.json hosting, and link verification.
- **File Path**: `skills/android-deep-links-app-links/SKILL.md`

## android-dependency-audit
- **Scope**: Use when auditing Gradle dependencies for outdated versions, known vulnerabilities, version conflicts, and unused libraries before a release or a dependency upgrade.
- **File Path**: `skills/android-dependency-audit/SKILL.md`

## android-dependency-injection-hilt
- **Scope**: Use when setting up or changing dependency injection in an Android app with Hilt: Application and Activity setup, ViewModel injection, modules, bindings, scopes, and Hilt tests.
- **File Path**: `skills/android-dependency-injection-hilt/SKILL.md`

## android-design-system-m3
- **Scope**: Use when creating Material 3 design systems, custom themes, or dynamic color implementations in Android apps with Jetpack Compose.
- **File Path**: `skills/android-design-system-m3/SKILL.md`

## android-design-to-code
- **Scope**: Use when translating Figma, Sketch, or Adobe XD designs into Jetpack Compose code for Android.
- **File Path**: `skills/android-design-to-code/SKILL.md`

## android-detekt-expert
- **Scope**: Use when performing logic-based static analysis, detecting code smells, or configuring Detekt for Android.
- **File Path**: `skills/android-detekt-expert/SKILL.md`

## android-edge-to-edge-predictive-back
- **Scope**: Use when making a Jetpack Compose app draw edge-to-edge with correct window insets, or when adding predictive back gesture support and back handling in Compose.
- **File Path**: `skills/android-edge-to-edge-predictive-back/SKILL.md`

## android-enterprise-security
- **Scope**: Use when hardening Android release builds against reverse engineering and tampering, covering R8 and ProGuard keep rules, root and tamper detection with the Play Integrity API, and removal of deprecated SafetyNet attestation calls.
- **File Path**: `skills/android-enterprise-security/SKILL.md`

## android-feature-implementation
- **Scope**: Use when implementing a new Android feature end to end in an existing project: clarifying requirements, identifying affected modules, planning, implementing UI, domain, and data layers, adding tests, and verifying the build.
- **File Path**: `skills/android-feature-implementation/SKILL.md`

## android-firebase-engagement
- **Scope**: Use when adding Firebase Cloud Messaging push notifications, Crashlytics crash reporting, Firebase Analytics events, or Remote Config flags to an Android app.
- **File Path**: `skills/android-firebase-engagement/SKILL.md`

## android-gemini-nano
- **Scope**: Use when integrating Google Gemini Nano via AICore for on-device ML.
- **File Path**: `skills/android-gemini-nano/SKILL.md`

## android-google-workspace-expert
- **Scope**: Use when integrating Google Workspace APIs (Calendar, Drive, Docs) or implementing Google Sign-In with OAuth Scopes.
- **File Path**: `skills/android-google-workspace-expert/SKILL.md`

## android-gradle-expert
- **Scope**: Use when configuring Gradle builds, managing dependencies, or modularizing Android applications.
- **File Path**: `skills/android-gradle-expert/SKILL.md`

## android-hardware-testing
- **Scope**: Use when writing automated UIAutomator tests or setting up hardware mocking for Android tests.
- **File Path**: `skills/android-hardware-testing/SKILL.md`

## android-health-connect
- **Scope**: Use when reading or writing fitness and health data on Android with Health Connect, including SDK availability, permissions, record types, time-range queries, background reads, and Play health policy requirements.
- **File Path**: `skills/android-health-connect/SKILL.md`

## android-in-app-updates-review
- **Scope**: Use when prompting users to update an Android app with the Play In-App Updates API, or asking for a Play In-App Review, including flexible and immediate update flows, install state handling, and review quota rules.
- **File Path**: `skills/android-in-app-updates-review/SKILL.md`

## android-jetpack-compose
- **Scope**: Use when creating, refactoring, or optimizing Android UI components using Jetpack Compose.
- **File Path**: `skills/android-jetpack-compose/SKILL.md`

## android-kmp-compose-ui
- **Scope**: Use when expanding shared UI in a Kotlin Multiplatform project to cover Compose Multiplatform edge cases.
- **File Path**: `skills/android-kmp-compose-ui/SKILL.md`

## android-kmp-platform-channels
- **Scope**: Use when bridging native iOS and Desktop APIs back into a Kotlin Multiplatform shared module.
- **File Path**: `skills/android-kmp-platform-channels/SKILL.md`

## android-kmp-shared
- **Scope**: Use when building Kotlin Multiplatform (KMP) shared modules, integrating with iOS, or sharing business logic across platforms.
- **File Path**: `skills/android-kmp-shared/SKILL.md`

## android-ktlint-formatting
- **Scope**: Use when formatting Kotlin code, enforcing the Android style guide, or configuring KtLint for Android.
- **File Path**: `skills/android-ktlint-formatting/SKILL.md`

## android-lint-and-quality
- **Scope**: Use when setting up static analysis, enforcing coding standards, or configuring Detekt/KtLint for Android.
- **File Path**: `skills/android-lint-and-quality/SKILL.md`

## android-local-stt-tts
- **Scope**: Use when adding on-device Speech-to-Text or Text-to-Speech without cloud latency.
- **File Path**: `skills/android-local-stt-tts/SKILL.md`

## android-localization-per-app-language
- **Scope**: Use when adding translations to an Android app, including string resources, plurals, RTL layouts, per-app language selection with AppCompatDelegate, and the locale config for Android 13 and later.
- **File Path**: `skills/android-localization-per-app-language/SKILL.md`

## android-location-maps
- **Scope**: Use when integrating the Google Maps SDK, FusedLocationProvider, or background GeoFencing.
- **File Path**: `skills/android-location-maps/SKILL.md`

## android-macrobenchmark
- **Scope**: Use when evaluating App Startup Time, frame timing, and writing Baseline Profiles.
- **File Path**: `skills/android-macrobenchmark/SKILL.md`

## android-maestro-e2e
- **Scope**: Use when writing end-to-end Android UI flows with Maestro YAML, running them on emulators or devices, or adding them to CI alongside Compose and Espresso tests.
- **File Path**: `skills/android-maestro-e2e/SKILL.md`

## android-media-and-image-expert
- **Scope**: Use when loading images with Coil/Glide, implementing video playback with Media3/ExoPlayer, or handling media metadata in Android.
- **File Path**: `skills/android-media-and-image-expert/SKILL.md`

## android-media3-exoplayer
- **Scope**: Use when implementing background playback, audio focus, or Picture-in-Picture mode with Media3.
- **File Path**: `skills/android-media3-exoplayer/SKILL.md`

## android-modernization
- **Scope**: Use when migrating an existing Android project to newer tooling or architecture, such as Java to Kotlin, XML to Jetpack Compose, RxJava to Coroutines and Flow, Dagger to Hilt, legacy architecture to Clean Architecture, or Gradle and Android Gradle Plugin upgrades, without changing app behavior.
- **File Path**: `skills/android-modernization/SKILL.md`

## android-motion-animations
- **Scope**: Use when creating advanced Compose animations, shared element transitions, or physics-based motions for Android.
- **File Path**: `skills/android-motion-animations/SKILL.md`

## android-navigation-3
- **Scope**: Use when building Android navigation with Jetpack Navigation 3 (androidx.navigation3): NavKey routes, the back stack as state, entry providers, NavDisplay, and migrating from Navigation Compose. Pre-release library; check the version before you use it.
- **File Path**: `skills/android-navigation-3/SKILL.md`

## android-navigation-expert
- **Scope**: Use when scaffolding or debugging Jetpack Compose Navigation. Enforces Type-Safe navigation with Kotlin Serialization instead of legacy String routes.
- **File Path**: `skills/android-navigation-expert/SKILL.md`

## android-networking-retrofit
- **Scope**: Use when building or fixing the HTTP/REST layer of an Android app with Retrofit, OkHttp, and kotlinx.serialization, including auth headers, token refresh, timeouts, error mapping, and logging.
- **File Path**: `skills/android-networking-retrofit/SKILL.md`

## android-notifications
- **Scope**: Use when posting notifications in Android apps: notification channels, the POST_NOTIFICATIONS runtime permission on Android 13+, PendingIntent mutability, notification styles, and full-screen intent restrictions.
- **File Path**: `skills/android-notifications/SKILL.md`

## android-offline-first
- **Scope**: Use when implementing local data persistence, offline synchronization, or background data fetching for Android.
- **File Path**: `skills/android-offline-first/SKILL.md`

## android-passkeys-credential-manager
- **Scope**: Use when adding passkeys, saved passwords, or Sign in with Google to an Android app with Credential Manager, including Digital Asset Links setup and server-side WebAuthn verification.
- **File Path**: `skills/android-passkeys-credential-manager/SKILL.md`

## android-performance-audit
- **Scope**: Use when profiling Android apps, debugging memory leaks, optimizing Compose UI, or improving app startup time.
- **File Path**: `skills/android-performance-audit/SKILL.md`

## android-play-billing
- **Scope**: Use when implementing in-app products or subscriptions with the Google Play Billing Library, including connection, product queries, purchase flow, acknowledgment, consumption, restore, and server verification.
- **File Path**: `skills/android-play-billing/SKILL.md`

## android-privacy-compliance
- **Scope**: Use when auditing or implementing privacy and data protection in an Android app: sensitive data storage, permission scope, logging of personal data, backup and export exposure, data leakage, and alignment of the Play Data safety form with the app's actual behavior.
- **File Path**: `skills/android-privacy-compliance/SKILL.md`

## android-process-lifecycle
- **Scope**: Use when state must survive activity recreation or process death, when choosing between ViewModel, SavedStateHandle, rememberSaveable, and persistent storage, or when testing how the app restores after the system kills it in the background.
- **File Path**: `skills/android-process-lifecycle/SKILL.md`

## android-rag-local
- **Scope**: Use when implementing local Retrieval-Augmented Generation using Room and vector embeddings.
- **File Path**: `skills/android-rag-local/SKILL.md`

## android-release-readiness
- **Scope**: Use when preparing an Android app release for Google Play, checking version codes, release signing, release build behavior, native library alignment, staged rollout, and the crash, ANR, and privacy checks that must pass before upload.
- **File Path**: `skills/android-release-readiness/SKILL.md`

## android-repo-exploration
- **Scope**: Use when starting work in an unfamiliar Android repository and you need to identify modules, dependencies, navigation, architecture, conventions, or how a feature flows across modules before making changes.
- **File Path**: `skills/android-repo-exploration/SKILL.md`

## android-room-datastore
- **Scope**: Use when implementing local persistence in Android with Room databases (entities, DAOs, migrations, Flow queries) or DataStore (Preferences and Proto) for settings and small structured data.
- **File Path**: `skills/android-room-datastore/SKILL.md`

## android-screenshot-testing
- **Scope**: Use when implementing visual regression tests, verifying UI layouts, or using Paparazzi/Roborazzi for Android.
- **File Path**: `skills/android-screenshot-testing/SKILL.md`

## android-sdui-compose
- **Scope**: Use when building Server-Driven UI (SDUI) architecture in Jetpack Compose apps, so screens can change without an app store release.
- **File Path**: `skills/android-sdui-compose/SKILL.md`

## android-security-hardened
- **Scope**: Use when securing Android applications, implementing Biometric auth, or encrypting sensitive data locally.
- **File Path**: `skills/android-security-hardened/SKILL.md`

## android-sensors
- **Scope**: Use when reading device hardware sensors with SensorManager: accelerometer, gyroscope, rotation vector, step counter, significant motion, and ambient sensors. Covers registration lifecycle, sampling rates, background limits, coordinate systems, and manifest feature declarations.
- **File Path**: `skills/android-sensors/SKILL.md`

## android-storage-media-access
- **Scope**: Use when reading, picking, or saving user photos, videos, audio, and documents on Android, including the Photo Picker, MediaStore, scoped storage rules, and the Storage Access Framework.
- **File Path**: `skills/android-storage-media-access/SKILL.md`

## android-test-strategy
- **Scope**: Use when deciding which layer of an Android app should test a behavior, which test tool fits each layer, how much coverage to aim for, and how to keep the suite fast and reliable enough to run on every pull request.
- **File Path**: `skills/android-test-strategy/SKILL.md`

## android-tv-compose
- **Scope**: Use when building an Android TV or Google TV app with Compose for TV (androidx.tv), including D-pad focus, remote navigation, TV-safe layouts, launcher setup, and moving a Leanback app to Compose.
- **File Path**: `skills/android-tv-compose/SKILL.md`

## android-unit-testing
- **Scope**: Use when writing or fixing unit tests, mocking objects, or testing reactive flows in Android.
- **File Path**: `skills/android-unit-testing/SKILL.md`

## android-view-compose-interop
- **Scope**: Use when mixing Android Views and Jetpack Compose: hosting Compose in a View or Fragment with ComposeView, hosting a View in Compose with AndroidView or AndroidViewBinding, embedding a Fragment with AndroidFragment, and bridging framework state such as Context, Configuration, and broadcast receivers into Compose.
- **File Path**: `skills/android-view-compose-interop/SKILL.md`

## android-wear-os-compose
- **Scope**: Use when building Jetpack Compose for Wear OS, including rotary input and ambient modes.
- **File Path**: `skills/android-wear-os-compose/SKILL.md`

## android-webview
- **Scope**: Use when embedding a WebView in an Android app, including Compose AndroidView wrappers, WebView security settings, Safe Browsing, URL allowlists, SSL error handling, serving local web content, and JavaScript bridges.
- **File Path**: `skills/android-webview/SKILL.md`

## android-xr-jetpack-compose
- **Scope**: Use when building Android XR headset apps with the Jetpack XR SDK and Jetpack Compose for XR, including spatial panels, subspace layouts, spatial input, and XR permissions. Display glasses are out of scope.
- **File Path**: `skills/android-xr-jetpack-compose/SKILL.md`

---
Always use `cat` or read the contents of these specific `SKILL.md` files BEFORE providing implementation details for related topics to ensure you adhere to our project's strict standards.
