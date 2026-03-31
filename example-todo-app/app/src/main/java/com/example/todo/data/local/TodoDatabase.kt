package com.example.todo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.todo.data.local.dao.TodoDao
import com.example.todo.data.local.entity.TodoEntity

/**
 * Room Database class.
 * Verify: Schema version and entity list must match.
 */
@Database(entities = [TodoEntity::class], version = 1, exportSchema = false)
abstract class TodoDatabase : RoomDatabase() {
    abstract fun todoDao(): TodoDao
}
