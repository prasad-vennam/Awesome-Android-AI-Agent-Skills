---
name: android-google-workspace-expert
description: "Use when integrating Google Workspace APIs (Calendar, Drive, Docs) or implementing Google Sign-In with OAuth Scopes."
category: integrations
risk: high
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@google-workspace"
    - "google-calendar"
    - "google-drive"
    - "oauth-scopes"
    - "google-credentials"
    - "credential-manager"
---

# Google Workspace Integration Expert 📅🔐

A robust guideline for implementing Google Workspace APIs (Calendar, Drive) in modern Android applications. Credential Manager handles sign-in; the Google Identity `AuthorizationClient` requests scoped OAuth access.

## ⚡ When to Use
- **Google Sign-In**: Authenticating users securely.
- **Calendar Sync**: Reading/writing events to the user's Google Calendar.
- **Drive Backup**: Saving or restoring app data via Google Drive.

## 🏗️ Core Rules / Pillars

### 1. Authentication (Credential Manager for Sign-In, Authorization API for Scopes)

- **Sign-In**: Use Credential Manager (`androidx.credentials`) to authenticate the user. Legacy Google Sign-In (`GoogleSignInClient`) is deprecated. Credential Manager is for sign-in only. It does **NOT** issue Calendar or other Workspace access tokens.
- **Authorization**: Request Workspace scopes with the Google Identity authorization API: `Identity.getAuthorizationClient(activity).authorize(AuthorizationRequest)`. The result contains an access token, or a `PendingIntent` when the user must consent first.
- **Dependencies**: Add these to `build.gradle.kts`:
  ```kotlin
  implementation("androidx.credentials:credentials:1.6.0")
  implementation("androidx.credentials:credentials-play-services-auth:1.6.0")
  implementation("com.google.android.libraries.identity.googleid:googleid:1.2.1")
  implementation("com.google.android.gms:play-services-auth:22.0.0")
  ```
- **Implementation**: If an agent needs to add a Todo item to a calendar, request this scope and handle the consent result:
  ```kotlin
  private val CALENDAR_SCOPE = Scope("https://www.googleapis.com/auth/calendar.events")

  private val consentLauncher = registerForActivityResult(
      ActivityResultContracts.StartIntentSenderForResult()
  ) { result ->
      try {
          val authorizationResult = Identity.getAuthorizationClient(this)
              .getAuthorizationResultFromIntent(result.data)
          onAccessToken(authorizationResult.accessToken)
      } catch (e: ApiException) {
          Log.e("Calendar", "Consent not granted", e)
      }
  }

  fun requestCalendarAccess() {
      val request = AuthorizationRequest.builder()
          .setRequestedScopes(listOf(CALENDAR_SCOPE))
          .build()

      Identity.getAuthorizationClient(this)
          .authorize(request)
          .addOnSuccessListener { authorizationResult ->
              if (authorizationResult.hasResolution()) {
                  // User consent is required first. Launch the PendingIntent.
                  val pendingIntent = authorizationResult.pendingIntent ?: return@addOnSuccessListener
                  consentLauncher.launch(IntentSenderRequest.Builder(pendingIntent.intentSender).build())
              } else {
                  // Scope already granted. The access token is available without UI.
                  onAccessToken(authorizationResult.accessToken)
              }
          }
          .addOnFailureListener { e -> Log.e("Calendar", "Authorization request failed", e) }
  }

  // Placeholder: store the token and pass it to the Calendar client (Rule 2).
  private fun onAccessToken(accessToken: String) { /* ... */ }
  ```

### 2. Google Calendar Integration

- **Anti-Pattern**: NEVER manually craft HTTP requests to `www.googleapis.com/calendar/v3/...`. This invites token expiration crashes and parsing errors.
- **Pattern**: Use the official Google API Client Libraries for Android.
- **Dependency**: Add these to `build.gradle.kts`:
  ```kotlin
  implementation("com.google.api-client:google-api-client-android:2.9.3")
  implementation("com.google.apis:google-api-services-calendar:v3-rev20261030-2.9.2")
  ```
- **Implementation**: Build the Calendar client from the access token returned in Rule 1. Do not use `GoogleAccountCredential.usingOAuth2`. It is the legacy account-based path and needs an `Account` from legacy sign-in. Access tokens expire, so re-run `authorize()` for a fresh token instead of caching one indefinitely.
  ```kotlin
  // accessToken: the String from AuthorizationResult.accessToken (Rule 1)
  val calendarService = Calendar.Builder(
      NetHttpTransport(),
      GsonFactory.getDefaultInstance(),
      HttpRequestInitializer { request ->
          request.headers.authorization = "Bearer $accessToken"
      }
  ).setApplicationName("TodoApp").build()
  ```

### 3. Background Sync via WorkManager

- **Guiderail**: Never sync to Google Calendar on the main thread or directly from the UI layer. Ensure event-creation happens in the background. WorkManager does not inject constructor parameters by default, so supply `calendarService` through a custom `WorkerFactory`. A Worker cannot show the consent UI, so obtain consent in the foreground before enqueuing the sync.
- **Implementation**:
  ```kotlin
  class CalendarSyncWorker(
      context: Context,
      params: WorkerParameters,
      private val calendarService: Calendar, // built in Rule 2
  ) : CoroutineWorker(context, params) {
      override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
          val todoId = inputData.getString("TODO_ID") ?: return@withContext Result.failure()
          
          try {
              val event = Event().apply {
                  summary = "Complete Todo: $todoId"
                  start = EventDateTime().setDateTime(DateTime(System.currentTimeMillis()))
                  end = EventDateTime().setDateTime(DateTime(System.currentTimeMillis() + 3600000))
              }
              
              // calendarService is injected by the WorkerFactory
              calendarService.events().insert("primary", event).execute()
              Result.success()
          } catch (e: Exception) {
              Result.retry() // WorkManager will automatically retry on network failure!
          }
      }
  }
  ```

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: NEVER manually craft HTTP requests to the Calendar REST endpoints. Use the official Google API Client Libraries for Android.
- **Trap**: API Keys: Google Workspace APIs (Calendar/Drive) require **OAuth 2.0 Client IDs**, NOT restricted API Keys.
- **Trap**: Consent is not implicit. Do not call Calendar until `authorize()` returns a result with `hasResolution()` false, or until you have processed the result from `getAuthorizationResultFromIntent()`. If `hasResolution()` is true, launch the `PendingIntent` so the user can consent. Do not rely on the legacy `UserRecoverableAuthIOException` path.
- **Trap**: Do NOT run Calendar or Drive calls on the main thread or from the UI layer. Run them in a WorkManager worker.
- **Trap**: Verified against source: the Authorization API calls in Pillar 1 (`authorize`, `hasResolution`, `pendingIntent`, `getAuthorizationResultFromIntent`, `accessToken`); the `Scope(String)` form (docs use `Scope(DriveScopes.DRIVE_FILE)`); the four Pillar 1 artifacts (`credentials` 1.6.0, `credentials-play-services-auth` 1.6.0, `googleid` 1.2.1, `play-services-auth` 22.0.0 POMs resolve); the Calendar `v3-rev20261030-2.9.2` and `google-api-client-android` 2.9.3 coordinates; `Calendar.Builder(HttpTransport, JsonFactory, HttpRequestInitializer)` and `setApplicationName`; `NetHttpTransport()`, `GsonFactory.getDefaultInstance()`; `events().insert(String, Event)`; and `EventDateTime.setDateTime`.
- **Trap**: NOT verified: the `CalendarSyncWorker` and `WorkerFactory` wiring in Pillar 3 is a project sketch, not a library API. The `ApiException` and `IntentSenderRequest` import paths and the Background Task Inspector steps in Verification were not checked against the docs. Confirm them before copying.

## 🧪 Verification

- Run `./gradlew :app:dependencies` after adding the Calendar client libraries to confirm they resolve.
- Confirm the requested scope list is limited to the scopes the feature needs (for example, `calendar.events` only).
- Remove the app's Calendar access in the Google Account settings (or deny consent). Then confirm the next `authorize()` call returns `hasResolution()` true and shows the consent prompt instead of crashing.
- Disable network and trigger the sync. Confirm the worker returns `Result.retry()` and is retried. Use the Background Task Inspector in Android Studio (App Inspection) to check the worker's state.

## 🔗 Related Resources

- [Background execution](../android-background-execution/SKILL.md)
- [Enterprise and security hardening](../android-security-hardened/SKILL.md)
