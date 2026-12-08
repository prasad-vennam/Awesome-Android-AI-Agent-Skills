---
name: android-coroutines-expert
description: "Use when enforcing safe concurrency, correct Dispatcher usage, and proper Channel vs StateFlow patterns in ViewModels."
category: performance
risk: medium
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@coroutines"
    - "concurrency"
    - "flow-vs-channel"
    - "viewmodelscope"
    - "dispatchers"
---

# Coroutines & Concurrency Mastery ⚡🧵

A strict rulebook to prevent thread-blocking, memory leaks, and lost UI events in modern Android applications.

## ⚡ When to Use
- **ViewModel Logic**: Launching coroutines for network/database requests.
- **One-Time UI Events**: Showing Snackbars, Toasts, or Navigation triggers.
- **Parallel Work**: Running multiple non-blocking tasks.

## 🏗️ Core Rules / Pillars

### 1. The UI Event Dilemma (StateFlow vs Channel)

You must explicitly distinguish between **UI State** (things that persist on rotation) and **UI Events** (things that happen once, like a Toast or Navigation).

- **Pattern** (UI STATE): Use `MutableStateFlow`.
- **Pattern** (UI EVENTS): Use an un-buffered `Channel` exported as a `Flow`.
- **Anti-Pattern**: **NEVER** use `SharedFlow` with `replay = 0` or `MutableStateFlow` for one-time events, because if the app rotates, the event might be dropped or replayed twice.
- **Implementation** (**The Golden Implementation**):
```kotlin
class MyViewModel : ViewModel() {
    // 1. UI STATE
    private val _uiState = MutableStateFlow(MyState())
    val uiState = _uiState.asStateFlow()

    // 2. ONE-TIME EVENTS
    private val _uiEvent = Channel<MyAction>()
    val uiEvent = _uiEvent.receiveAsFlow()

    fun triggerSnackbar() {
        viewModelScope.launch {
             _uiEvent.send(MyAction.ShowSnackbar)
        }
    }
}
```

### 2. Dispatcher Discipline
Agents frequently launch heavy database or network calls on the default dispatcher (`Dispatchers.Main` inside a `viewModelScope.launch`).

- **Pattern**: If you are using Retrofit or Room, they are naturally "main-safe", so `viewModelScope.launch { }` is fine.
- **Guiderail**: If you are doing manual file I/O, heavy JSON parsing, or bitmap manipulation, you **MUST** switch to `Dispatchers.IO` using `withContext(Dispatchers.IO) { ... }`.
- **Guiderail**: If you are doing CPU-heavy sorting or filtering on massive lists, use `Dispatchers.Default`.

### 3. Structured Concurrency
Failure behavior depends on how the calls are started:

- **Sequential calls**: If `apiA.fetch()` throws, the exception propagates at that line and later calls never run. Nothing is cancelled, because there is no sibling.
- **`async` children in `coroutineScope`**: If one child fails, the scope cancels its other children and rethrows the failure.
- **`async` children in `supervisorScope`**: A failing child does not cancel its siblings. Handle each `await()` separately.

`viewModelScope` uses a `SupervisorJob`, so separate `launch` blocks do not cancel each other. An uncaught exception in a `launch` still crashes the app, so catch failures inside the block.

**Sequential calls (the second call depends on the first, or stopping at the first failure is intended):**
```kotlin
viewModelScope.launch {
    // If apiA.fetch() throws, apiB.fetch() never runs. Wrap in try/catch to handle the failure.
    val resultA = apiA.fetch() 
    val resultB = apiB.fetch()
}
```

**Parallel calls, fail-fast (`coroutineScope` + `async`): both results are needed, so one failure cancels the other:**
```kotlin
viewModelScope.launch {
    try {
        coroutineScope {
            val deferredA = async { apiA.fetch() }
            val deferredB = async { apiB.fetch() }
            // If either child throws, the other is cancelled and coroutineScope rethrows.
            val a = deferredA.await()
            val b = deferredB.await()
            // use a and b
        }
    } catch (e: Exception) {
        // handle the failure
    }
}
```

**Parallel calls, independent failures (`supervisorScope` + `async`): each result can succeed or fail on its own:**
```kotlin
viewModelScope.launch {
    // Both run. A failure yields null for that value, and the other call still completes.
    supervisorScope {
        val deferredA = async { apiA.fetch() }
        val deferredB = async { apiB.fetch() }
        
        val a = try { deferredA.await() } catch (e: Exception) { null }
        val b = try { deferredB.await() } catch (e: Exception) { null }
    }
}
```

### 4. collectAsStateWithLifecycle
As enforced in our Code Review checklists, NEVER use `collectAsState()` in Compose UI. Always use `collectAsStateWithLifecycle()` to ensure Coroutines pause fetching when the screen goes to the background.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: NEVER use `SharedFlow` with `replay = 0` or `MutableStateFlow` for one-time UI events. Use an un-buffered `Channel` exported with `receiveAsFlow()`.
- **Trap**: NEVER use `collectAsState()` in Compose UI. Use `collectAsStateWithLifecycle()`.
- **Trap**: NEVER run manual file I/O, heavy JSON parsing, or bitmap work on `Dispatchers.Main`. Wrap it in `withContext(Dispatchers.IO) { ... }`.
- **Trap**: NEVER run independent requests sequentially in one `launch` when one failure should not stop the others. Use `supervisorScope` with `async`, as in Rule 3.

## 🧪 Verification

- **Compose state**: Run `grep -rn "collectAsState()" --include="*.kt" .` and confirm there are no matches in Compose UI code.
- **Unit tests**: Run `./gradlew testDebugUnitTest`.

## 🔗 Related Resources

- [Clean Architecture Skill](../android-clean-architecture/SKILL.md)
- [Compose Skill](../android-jetpack-compose/SKILL.md)
- [Code Review Expert](../android-code-review-expert/SKILL.md)
- [Performance Audit](../android-performance-audit/SKILL.md)
