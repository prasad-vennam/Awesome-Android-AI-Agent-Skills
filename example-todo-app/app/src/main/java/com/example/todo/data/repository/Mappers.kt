package com.example.todo.data.repository

import com.example.todo.data.local.entity.ChecklistItemEntity
import com.example.todo.data.local.entity.FolderEntity
import com.example.todo.data.local.entity.TaskEntity
import com.example.todo.data.local.entity.TaskWithSubtasks
import com.example.todo.domain.model.ChecklistItem
import com.example.todo.domain.model.Folder
import com.example.todo.domain.model.Task
import com.example.todo.domain.model.TaskPriority

fun FolderEntity.toDomain(): Folder {
    return Folder(
        id = id,
        name = name,
        colorHex = colorHex,
        createdAt = createdAt,
    )
}

fun Folder.toEntity(): FolderEntity {
    return FolderEntity(
        id = id,
        name = name,
        colorHex = colorHex,
        createdAt = createdAt,
    )
}

fun ChecklistItemEntity.toDomain(): ChecklistItem {
    return ChecklistItem(
        id = id,
        taskId = taskId,
        text = text,
        isCompleted = isCompleted,
    )
}

fun ChecklistItem.toEntity(): ChecklistItemEntity {
    return ChecklistItemEntity(
        id = id,
        taskId = taskId,
        text = text,
        isCompleted = isCompleted,
    )
}

fun TaskEntity.toDomain(subtasks: List<ChecklistItemEntity> = emptyList()): Task {
    return Task(
        id = id,
        folderId = folderId,
        title = title,
        description = description,
        priority = TaskPriority.valueOf(priority),
        isCompleted = isCompleted,
        dueDate = dueDate,
        tags = tags,
        subtasks = subtasks.map { it.toDomain() },
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun TaskWithSubtasks.toDomain(): Task {
    return task.toDomain(subtasks)
}

fun Task.toEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        folderId = folderId,
        title = title,
        description = description,
        priority = priority.name,
        isCompleted = isCompleted,
        dueDate = dueDate,
        tags = tags,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}
