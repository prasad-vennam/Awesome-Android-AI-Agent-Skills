---
name: android-offline-first
description: "Use when implementing local data persistence, offline synchronization, or background data fetching for Android."
category: architecture
risk: low
source: community
date_added: "2026-03-31"
metadata:
  triggers:
    - "@offline-first"
    - "work-manager"
    - "offline-sync"
    - "local-first"
---

# Android Offline-First Excellence 📶🛡️

Standard patterns for architecting professional-grade Android applications that are resilient to poor network conditions and function seamlessly offline.

## ⚡ When to Use
- **Local Persistence**: Caching API responses in Room.
- **Sync Logic**: Synchronizing local changes with remote APIs.
- **Background Work**: Using WorkManager for data-heavy tasks.
- **Reliable Data Fetching**: Building "SSOT" (Single Source of Truth) repositories.
- **Conflict Resolution**: Managing data versioning between local and remote.

## 🏗️ Core Rules / Pillars

### 1. Single Source of Truth (SSOT)
- **Pattern**: The UI ALWAYS reads from the Local Database (Room).
- **Pattern**: The Network Layer ALWAYS writes to the Local Database (Room).
- **Implementation**:
  ```kotlin
  class MyRepository(
      private val localSource: RoomDao,
      private val remoteSource: APIInterface
  ) {
      fun getItems(): Flow<List<Item>> = localSource.observeAll()
          .map { entities -> entities.map { it.toDomain() } }

      suspend fun refreshItems() {
          val items = remoteSource.fetchItems()
          localSource.insertAll(items) // UI updates automatically via Flow
      }
  }
  ```

### 2. Paging 3 with RemoteMediator
- **Guiderail**: For large lists, you MUST use `RemoteMediator`. The RemoteMediator intercepts the pagination request, fetches the remote page, dumps it into Room, and signals the `PagingSource` to re-read from the DB.

## 🛠️ Essential Tools

### 1. Room (SQL Persistence)
- Use **Kotlin Flows** for observing database changes.
- Use **Transactions** for atomic operations.
- Always implement **Migrations** for schema changes.
- See the [Room and DataStore skill](../android-room-datastore/SKILL.md) for entities, DAOs, and migration tests.

### 2. WorkManager (Guaranteed Execution)
- Use for tasks that MUST complete even if the app closes (e.g., uploading a post).
- Set constraints: `NetworkType.CONNECTED`, `RequiresCharging(true)`.

### 3. DataStore (Key-Value)
- Use for user preferences, simple settings, or session tokens.
- Choose `Preferences DataStore` or `Proto DataStore` (Type-safe).

## 🚀 Sync Strategies

- **On Demand**: Refresh data when the user opens the screen.
- **Periodic Sync**: Use WorkManager to sync data every few hours.
- **Immediate Push**: Sync when the network changes, using `ConnectivityManager.NetworkCallback`. A receiver declared in the manifest for `CONNECTIVITY_ACTION` is not delivered to apps that target API 24 and higher.

## 📦 Data Resiliency Checklist

- [ ] **Error Handling**: Differentiate between network errors (Retry later) and server errors (Alert user).
- [ ] **Optimistic UI**: Update the local state immediately, then sync with the server in the background.
- [ ] **Data Expiration**: Add `timestamp` to local entries to decide when to refresh from the network.
- [ ] **Conflict Resolution**: Prefer `@Upsert` over `OnConflictStrategy.REPLACE`, which deletes and reinserts the row and can fire delete triggers. Or use custom logic based on "last modified" fields.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Do not let the UI or ViewModel read network responses directly. The UI reads only from Room, and the network layer only writes to Room.
- **Trap**: Large paginated lists must go through `RemoteMediator`, not a hand-written fetch-and-append in the ViewModel.
- **Trap**: Work that MUST complete even if the app closes belongs in WorkManager, not in a `viewModelScope` coroutine.
- **Trap**: Every Room schema change needs a `Migration`. Do not bump the database version without one.
- **Trap**: Do not default to `OnConflictStrategy.REPLACE` when local edits are unsynced. Compare the "last modified" fields first.
- **Trap**: Do not treat every failure the same. Network errors should retry later, and server errors should alert the user.

## 🧪 Verification

- **Room Tests**: Test migrations and DAO queries in a separate `androidTest`.
- **WorkManager Tests**: Use `WorkManagerTestInitHelper` for unit testing workers.
- **Network Simulation**: Manually test the app in "Airplane Mode".

## 🔗 Related Resources
- [Android Offline-First Guide](https://developer.android.com/topic/architecture/data-layer/offline-first)
- [Clean Architecture Skill](../android-clean-architecture/SKILL.md)
