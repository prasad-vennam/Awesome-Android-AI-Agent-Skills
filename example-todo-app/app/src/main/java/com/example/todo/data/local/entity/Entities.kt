package com.example.todo.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val colorHex: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = FolderEntity::class,
            parentColumns = ["id"],
            childColumns = ["folderId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index(value = ["folderId"])],
)
data class TaskEntity(
    @PrimaryKey val id: String = "",
    val folderId: String? = null,
    val title: String = "",
    val description: String = "",
    // Stored as Enum name
    val priority: String = "NONE",
    val isCompleted: Boolean = false,
    val dueDate: Long? = null,
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "checklist_items",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["taskId"])],
)
data class ChecklistItemEntity(
    @PrimaryKey val id: String = "",
    val taskId: String = "",
    val text: String = "",
    val isCompleted: Boolean = false,
)
