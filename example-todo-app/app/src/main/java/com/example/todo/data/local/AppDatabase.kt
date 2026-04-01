package com.example.todo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.todo.data.local.dao.FolderDao
import com.example.todo.data.local.dao.TaskDao
import com.example.todo.data.local.entity.ChecklistItemEntity
import com.example.todo.data.local.entity.FolderEntity
import com.example.todo.data.local.entity.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        FolderEntity::class,
        ChecklistItemEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract val taskDao: TaskDao
    abstract val folderDao: FolderDao

    companion object {
        const val DATABASE_NAME = "ticktick_clone_db"
    }
}
