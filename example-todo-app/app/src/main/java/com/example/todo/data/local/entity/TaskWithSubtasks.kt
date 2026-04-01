package com.example.todo.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class TaskWithSubtasks(
    @Embedded
    val task: TaskEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "taskId",
    )
    val subtasks: List<ChecklistItemEntity>,
)
