---
name: android-appfunctions
description: "Use when exposing app actions to AI agents and system assistants with AppFunctions (androidx.appfunctions): declaring functions and serializable types, registering the AppFunctionService, gating functions at runtime, and verifying them with adb. Experimental preview; check the version before you use it."
category: ai-native
risk: medium
source: community
date_added: "2026-12-08"
metadata:
  triggers:
    - "@appfunctions"
    - "app-functions"
    - "appfunction-declaration"
    - "appfunction-serializable"
    - "app-function-service"
    - "app-metadata-xml"
    - "app-function-manager"
---

# Android AppFunctions 🤖🔌

AppFunctions let your app publish a small set of actions, such as creating a task or playing a playlist, so that the system and AI agents can run them without opening the app UI. Every function you publish is an entry point that an agent can call, so treat each one as a public API with its own input validation and permission checks.

This is an experimental preview. The API changes between release candidates, and this skill pins the version that the official guide uses. For a guided workflow that finds candidate functions in your app, see the official `appfunctions` skill (`android skills add appfunctions`, source `github.com/android/skills`, path `device-ai/appfunctions`).

For the security checks that apply to any exported component, see the [Security Hardened skill](../android-security-hardened/SKILL.md). The `android-intent-security` skill from the official catalog covers exported components in more depth.

## ⚡ When to Use

- **Exposing Actions**: Publishing an app action, such as "create a note", so that assistants can run it.
- **Function Design**: Choosing which actions to expose and how to describe them for an agent.
- **Service Setup**: Adding the `AppFunctionService` and its manifest entries.
- **Runtime Control**: Turning a function on or off after the user changes a setting.
- **Testing**: Running a published function with `adb` before you ship it.

## 🏗️ Core Rules / Pillars

### 1. Requirements and Dependencies

- **Dependency**: `androidx.appfunctions:appfunctions:1.0.0-rc01` and `ksp("androidx.appfunctions:appfunctions-compiler:1.0.0-rc01")`. The official guide pins `rc01`. A `1.0.0` release also exists. Check the catalog before you pick a version, and use the one your project already pins.
- **Requirement**: The official guide requires `compileSdk` 37 or later and AGP 9.1.0 or later. The sample targets `@RequiresApi(36)`.
- **Guiderail**: Apply the KSP plugin in the app module. The compiler generates the function IDs and the service code from your annotations.
- **Guiderail**: Check `AppFunctionManager.getInstance(context)` for null. It returns null on devices that do not support AppFunctions.

### 2. Declare Functions and Types

- **Pattern**: Put `@AppFunctionDeclaration(isDescribedByKDoc = true)` on a `suspend` function. Put `@AppFunctionSerializable(isDescribedByKDoc = true)` on each parameter and return data class. Since 1.0.0-beta01, `isDescribedByKDoc` has no default, so set it on every annotation.
- **Pattern**: Write the KDoc on each function and each property. The agent reads it to decide when to call the function.
- **Anti-Pattern**: Do not expose a function that deletes data, sends money, or sends a message without a confirmation step in the app. An agent can call it without the user looking at the screen.
- **Implementation**:
  ```kotlin
  @AppFunctionSerializable(isDescribedByKDoc = true)
  data class NewTaskRequest(
      /** The title of the task. */
      val title: String,
      /** The due date in ISO 8601 format, if the user gave one. */
      val dueDate: String? = null,
  )

  /**
   * Creates a task in the user's task list.
   */
  @AppFunctionDeclaration(isDescribedByKDoc = true)
  suspend fun createTask(request: NewTaskRequest): TaskResult
  ```
- **Guiderail**: Run the function on `Dispatchers.IO` for blocking work. Functions run on the UI thread by default.

### 3. Handle Defaults and Errors

- **Pattern**: Resolve defaults in the function body. An omitted optional parameter can arrive as `null`, `0`, `false`, or an empty list. For example, `limit: Int = 10` arrives as `0`, not `10`.
- **Pattern**: Throw `AppFunctionInvalidArgumentException` for bad input, and `AppFunctionElementNotFoundException` when an item the agent named does not exist.
- **Guiderail**: Any other uncaught exception reaches the agent as `AppFunctionAppUnknownException`. Catch expected failures and throw the specific exception type, so the agent can recover.

### 4. Register the Service

- **Pattern**: Extend `AppFunctionService` in an abstract base class annotated with `@AppFunctionServiceEntryPoint`. Give the service a name and an XML file name, and the compiler generates the rest.
- **Implementation**:
  ```kotlin
  @RequiresApi(36)
  @AndroidEntryPoint
  @AppFunctionServiceEntryPoint(
      serviceName = "TaskAppFunctionService",
      appFunctionXmlFileName = "task_app_function_service",
  )
  abstract class BaseTaskAppFunctionService : AppFunctionService()
  ```
  Declare the concrete service in the manifest:
  ```xml
  <service
      android:name="com.example.snippets.ai.TaskAppFunctionService"
      android:permission="android.permission.BIND_APP_FUNCTION_SERVICE"
      android:exported="true"
      tools:targetApi="36">
      <property
          android:name="android.app.appfunctions.schema"
          android:value="app_functions_schema.xsd" />
      <property
          android:name="android.app.appfunctions.v2"
          android:value="task_app_function_service.xml" />
      <intent-filter>
          <action android:name="android.app.appfunctions.AppFunctionService" />
      </intent-filter>
  </service>
  <property
      android:name="android.app.appfunctions.app_metadata"
      android:resource="@xml/app_metadata" />
  ```
- **Guiderail**: The `android:permission` value `BIND_APP_FUNCTION_SERVICE` keeps other apps from binding to the service directly. Keep `android:exported="true"` only because the system needs to bind to it.
- **Unverified**: The full contents of `res/xml/app_metadata.xml`. Copy the structure from the official sample or the official `appfunctions` skill, and do not write it from memory.

### 5. Gate Functions at Runtime

- **Pattern**: Don't put the enabled state in the declaration. The `isEnabled` field on `AppFunctionMetadata` was replaced by `AppFunctionState` (1.0.0-alpha11). `@AppFunctionDeclaration(isEnabled = ...)` still exists and defaults to true. You read the state with `AppFunctionManager.getAppFunctionStates`. Change the state from app code when the user turns the feature on. Confirm the setter's signature against the androidx.appfunctions 1.0.0-rc01 API before you copy the call.
- **Implementation**:
  ```kotlin
  @AppFunctionDeclaration(isDescribedByKDoc = true)
  suspend fun createTask(request: NewTaskRequest): TaskResult

  suspend fun onAgentFeatureEnabled(context: Context) {
      try {
          AppFunctionManager.getInstance(context)?.setAppFunctionEnabled(
              BaseTaskAppFunctionServiceIds.CREATE_TASK_ID,
              AppFunctionManager.APP_FUNCTION_STATE_ENABLED,
          )
      } catch (e: Exception) {
          // Indexing may not be complete at startup. Retry later.
          Log.w("AppFunctions", "Could not enable createTask", e)
      }
  }
  ```
- **Guiderail**: The compiler generates the ID constant, such as `BaseTaskAppFunctionServiceIds.CREATE_TASK_ID`. Check the generated names in the build output before you use them.

### 6. Design for Agents

- **Pattern**: Make each function do one natural-language task, with narrow parameters. Prefer `createTask(title, dueDate)` over a generic `runCommand(String)`.
- **Pattern**: Return only the data the agent needs. Do not return the user's full profile.
- **Anti-Pattern**: Do not expose sensitive data, such as tokens, payment details, or health records, through a function. Do not expose destructive actions without a safe, non-destructive default.
- **Guiderail**: Test that each function returns a useful error when the user is signed out. Do not assume the agent checks login state first.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: The annotation is `@AppFunctionDeclaration`. The name `@AppFunction` was renamed in 1.0.0-alpha13. Do not generate the old name.
- **Trap**: The KDoc attribute was renamed from `appfn:description` to `appfn:instructions` in 1.0.0-beta01. Do not generate the old attribute.
- **Trap**: The `appfunctions:aggregateAppFunctions` KSP argument was removed in 1.0.0-rc01. Do not add it.
- **Trap**: `AppFunctionManager.getInstance(context)` can return null. Do not call it with `!!` on devices you have not checked.
- **Trap**: Functions run on the UI thread by default. Do not do blocking I/O in the body without `withContext(Dispatchers.IO)`.
- **Trap**: Omitted optional parameters arrive as `0`, `null`, `false`, or an empty list. A default value in the Kotlin signature does not apply when an agent omits the argument.
- **Trap**: Calling an AppFunction needs `android.permission.EXECUTE_APP_FUNCTIONS`, which only system assistants hold. Do not generate an app-side caller that depends on it. Building an agent that calls AppFunctions is outside this skill.
- **Trap**: The service does not check the user's sign-in state for you. Check it inside each function, and throw an exception the agent can read.

## 🧪 Verification

- **Build**: `./gradlew :app:assembleDebug` succeeds with `compileSdk` 37 and the KSP plugin applied. The compiler generates the service and the ID constants.
- **List**: `adb shell cmd app_function list-app-functions --package $myPackageName` shows each function you declared.
- **Execute**: `adb shell "cmd app_function execute-app-function --package <pkg> --function '<Class>#<method>' --parameters '{...}'"` runs one function with JSON parameters. Test the success path and at least one invalid input.
- **Gating**: Turn the feature off in the app. Confirm `list-app-functions` no longer lists the function.
- **Manifest**: Confirm the service has `BIND_APP_FUNCTION_SERVICE` and `android:exported="true"`, and no other component is exported without a permission.

## 🔗 Related Resources

- [Official `appfunctions` skill](https://github.com/android/skills) (`device-ai/appfunctions`; install with `android skills add appfunctions`)
- [Security Hardened Skill](../android-security-hardened/SKILL.md)
- [Dependency Injection with Hilt Skill](../android-dependency-injection-hilt/SKILL.md)
