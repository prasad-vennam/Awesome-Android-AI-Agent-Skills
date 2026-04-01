package com.example.todo.domain.model

enum class TaskPriority {
    NONE,
    LOW,
    MEDIUM,
    HIGH,
}

data class Task(
    val id: String,
    val folderId: String?,
    val title: String,
    val description: String,
    val priority: TaskPriority,
    val isCompleted: Boolean,
    val dueDate: Long?,
    val folderName: String? = null,
    val folderColor: String? = null,
    val tags: List<String>,
    val subtasks: List<ChecklistItem> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class ChecklistItem(
    val id: String,
    val taskId: String,
    val text: String,
    val isCompleted: Boolean = false,
)
