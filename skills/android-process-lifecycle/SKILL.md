---
name: android-process-lifecycle
description: "Use when state must survive activity recreation or process death, when choosing between ViewModel, SavedStateHandle, rememberSaveable, and persistent storage, or when testing how the app restores after the system kills it in the background."
category: core-android
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@process-lifecycle"
    - "process-death"
    - "savedstatehandle"
    - "rememberSaveable"
    - "state-restoration"
---

# Android Process Lifecycle 🔄

Android recreates an activity on configuration changes, and it can kill the whole app process when the app is in the background. These are different events with different survival rules. Design state for both.

## ⚡ When to Use

- **Process death**: A screen loses input or navigation state after the app has been in the background for a while.
- **Recreation**: State resets on rotation, or a dialog or selection disappears.
- **State placement**: Deciding where a piece of state belongs.
- **Testing restoration**: Verifying the app restores correctly without manually swapping apps.

## 🏗️ Core Rules

### 1. Know What Survives What

| State holder | Configuration change | Process death |
|---|---|---|
| `remember` | Lost | Lost |
| `rememberSaveable` | Kept | Kept |
| `ViewModel` fields | Kept | Lost |
| `SavedStateHandle` in a ViewModel | Kept | Kept |
| Room or DataStore | Kept | Kept |

A ViewModel survives rotation because the system hands the same instance to the new activity. Nothing is saved, so a process death clears it.

### 2. Choose Where State Lives

- **Transient UI state**: `remember`. Example: whether an animation is running.
- **Small UI state that must come back**: `rememberSaveable` in Compose, or `SavedStateHandle` in a ViewModel. Example: a search query or the selected tab.
- **Large or long-lived data**: Room or DataStore. Example: a draft the user may return to days later.
- **Network data**: Keep the repository as the source of truth. Don't copy full responses into saved state.
- Keep saved state small. It is sent through Binder, which has a size limit, so store values and IDs only.

### 3. Restore ViewModel State With SavedStateHandle

```kotlin
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val query: StateFlow<String> = savedStateHandle.getStateFlow("query", "")

    fun onQueryChange(value: String) {
        savedStateHandle["query"] = value
    }
}
```

### 4. Save Types That Aren't Parcelable

- For a type that `rememberSaveable` can't store by default, pass a `Saver` to `rememberSaveable(saver = ...)`.
- Keep the saved form small, such as an ID rather than the whole object.

### 5. Test Process Death

- **Recreation only**: Enable "Don't keep activities" in Developer options. The activity is destroyed on every background, but the process survives.
- **Process death**: Background the app, then run `adb shell am kill com.example.app`. The system kills background processes of that package. Reopen the app from recents and check that the screen restored.
- Don't use `adb shell am force-stop` for this. It also cancels alarms and scheduled jobs, which a real process death doesn't do.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Storing state in a ViewModel field and assuming it survives process death. Use `SavedStateHandle` for state that must survive.
- **Trap**: Simulating process death with `adb shell am force-stop`. It also clears alarms and jobs. Use `am kill` after backgrounding the app.
- **Trap**: Saving large objects or full network responses in saved state.
- **Trap**: Using `isChangingConfigurations` to decide what to keep. Decide by the placement rules above.

## 🧪 Verification

- [ ] Each piece of screen state is placed according to the table in Rule 1.
- [ ] Rotation and "Don't keep activities" keep the state in place.
- [ ] `adb shell am kill` followed by reopening the app restores the screen.
- [ ] Saved state holds only small values and IDs.

## 🔗 Related Resources

- [Coroutines Expert](../android-coroutines-expert/SKILL.md)
- [Background Execution](../android-background-execution/SKILL.md)
- [Navigation Expert](../android-navigation-expert/SKILL.md)
- [Room and DataStore](../android-room-datastore/SKILL.md)
- [Debugging Expert](../android-debugging-expert/SKILL.md)
