package com.example.todo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.todo.domain.model.TodoItem
import java.time.LocalDateTime

/**
 * Room database entity representing a To-Do item.
 */
@Entity(tableName = "todo_items")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomainModel(): TodoItem = TodoItem(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted
    )

    companion object {
        fun fromDomainModel(todo: TodoItem): TodoEntity = TodoEntity(
            id = todo.id,
            title = todo.title,
            description = todo.description,
            isCompleted = todo.isCompleted
        )
    }
}
