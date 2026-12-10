---
name: android-room-datastore
description: "Use when implementing local persistence in Android with Room databases (entities, DAOs, migrations, Flow queries) or DataStore (Preferences and Proto) for settings and small structured data."
category: architecture
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@room"
    - "@datastore"
    - "room-database"
    - "preferences-datastore"
    - "proto-datastore"
    - "room-migration"
---

# Android Room and DataStore Persistence 🗄️

Room is the SQL persistence layer. DataStore stores key-value settings and small typed objects. This skill covers the API details. For the sync architecture around them, such as the SSOT repository and `RemoteMediator`, see the [Offline-First skill](../android-offline-first/SKILL.md).

## ⚡ When to Use

- **Local Tables**: Creating entities, DAOs, and a database for cached or user-owned data.
- **Reactive Queries**: Exposing query results as `Flow` to the UI.
- **Schema Changes**: Adding columns or tables, and writing migrations.
- **Settings**: Storing user preferences, feature flags, or session tokens.
- **Migrating Settings**: Moving from `SharedPreferences` to DataStore.

## 🏗️ Core Rules / Pillars

### 1. Dependencies

- **Dependency**: Use these versions, or the ones your version catalog pins.
  - `androidx.room:room-runtime:2.8.5`
  - `androidx.room:room-ktx:2.8.5` (coroutine and `Flow` support)
  - `androidx.room:room-compiler:2.8.5` (added with `ksp`, not `implementation`)
  - `androidx.datastore:datastore-preferences:1.3.0`
  - `androidx.datastore:datastore:1.3.0` (only for Proto DataStore)
- **Plugin**: Apply `com.google.devtools.ksp` in the module, and configure the Room schema location.
  ```kotlin
  ksp {
      arg("room.schemaLocation", "$projectDir/schemas")
  }
  ```

### 2. Room Entities, DAOs, and Database

- **Pattern**: Keep the Room entity separate from the domain model. Map between them in the repository. The entity carries the storage concerns.
- **Pattern**: Make DAO functions that observe data return `Flow`. Make functions that write data `suspend`.
- **Implementation**:
  ```kotlin
  @Entity(tableName = "tasks")
  data class TaskEntity(
      @PrimaryKey val id: String,
      val title: String,
      val completed: Boolean,
      val updatedAt: Long,
  )

  @Dao
  interface TaskDao {
      @Query("SELECT * FROM tasks ORDER BY updatedAt DESC")
      fun observeAll(): Flow<List<TaskEntity>>

      @Upsert
      suspend fun upsert(tasks: List<TaskEntity>)
  }

  @Database(entities = [TaskEntity::class], version = 1, exportSchema = true)
  abstract class AppDatabase : RoomDatabase() {
      abstract fun taskDao(): TaskDao
  }
  ```
- **Guiderail**: Keep `exportSchema = true` and commit the generated `schemas/` folder. Migrations and auto-migration tests depend on those files.

### 3. Migrations

- **Guiderail**: Every schema change needs a version bump and a `Migration` (or an `@AutoMigration`). Test each migration in `androidTest` with `MigrationTestHelper`.
- **Anti-Pattern**: Do not call `fallbackToDestructiveMigration()` in production. It deletes user data on every schema change.

### 4. DataStore (Preferences)

- **Pattern**: Declare one DataStore per file, at the top level, with the `preferencesDataStore` delegate. Create it once. Two DataStore instances for the same file throw an error.
- **Pattern**: Read through `data` as a `Flow`. Write inside `edit {}`, which is `suspend`.
- **Implementation**:
  ```kotlin
  private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

  object SettingsKeys {
      val DARK_MODE = booleanPreferencesKey("dark_mode")
  }

  class SettingsRepository @Inject constructor(
      @ApplicationContext private val context: Context,
  ) {
      val darkMode: Flow<Boolean> = context.settingsDataStore.data
          .catch { error ->
              if (error is IOException) emit(emptyPreferences()) else throw error
          }
          .map { prefs -> prefs[SettingsKeys.DARK_MODE] ?: false }

      suspend fun setDarkMode(enabled: Boolean) {
          context.settingsDataStore.edit { prefs -> prefs[SettingsKeys.DARK_MODE] = enabled }
      }
  }
  ```

### 5. DataStore (Proto) for Typed Objects

- **Pattern**: Use Proto DataStore when the stored object has several typed fields, and you want compile-time safety. Define the schema in a `.proto` file and implement a `Serializer<T>`.
- **Anti-Pattern**: Do not store large lists or relational data in DataStore. Use Room for that.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Room cannot store `LocalDateTime` or custom objects without a `@TypeConverter` class registered on `@Database`. See the [Clean Architecture skill](../android-clean-architecture/SKILL.md).
- **Trap**: `room-compiler` is added with `ksp(...)`, not `implementation(...)`. Without the processor, the generated `AppDatabase_Impl` class does not exist and the build fails.
- **Trap**: Do not query Room on the main thread. Use `suspend` DAO functions or `Flow` queries, which run off the main thread.
- **Trap**: Room `@Insert(onConflict = REPLACE)` deletes the existing row and then inserts the new one, so delete-side effects such as delete triggers and `@OnDelete` cascades can run. Prefer `@Upsert` for updates.
- **Trap**: `preferencesDataStore` must be declared at the top level, not inside a class or function. A second delegate for the same file name creates a second instance and throws `IllegalStateException`.
- **Trap**: `DataStore.edit {}` is `suspend`. Calling it from a non-suspend function fails to compile. Launch it in a coroutine or make the caller `suspend`.
- **Trap**: DataStore `data` can throw `IOException` when the file is corrupt. Catch it and emit empty preferences, as the example above does, or the collector crashes.
- **Trap**: Do not write new code against `SharedPreferences`. Migrate settings to DataStore with `SharedPreferencesMigration`.

## 🧪 Verification

- **Build**: `./gradlew :app:assembleDebug` succeeds, and `schemas/` contains a JSON file for the current version.
- **DAO tests**: Run in `androidTest` with an in-memory `Room.inMemoryDatabaseBuilder`.
- **Migration tests**: Use `MigrationTestHelper` with the exported schemas. A passing unit test does not prove a migration works.
- **DataStore tests**: Use a temporary file with `TemporaryFolder`, and build a DataStore with `PreferenceDataStoreFactory.create`.

## 🔗 Related Resources

- [Room documentation](https://developer.android.com/training/data-storage/room)
- [DataStore documentation](https://developer.android.com/topic/libraries/architecture/datastore)
- [Offline-First Skill](../android-offline-first/SKILL.md)
- [Clean Architecture Skill](../android-clean-architecture/SKILL.md)
- [Hilt Skill](../android-dependency-injection-hilt/SKILL.md)
