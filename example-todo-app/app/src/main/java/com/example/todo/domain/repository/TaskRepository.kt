package com.example.todo.domain.repository

import com.example.todo.domain.model.ChecklistItem
import com.example.todo.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getAllTasks(): Flow<List<Task>>

    fun getTasksForFolder(folderId: String): Flow<List<Task>>

    suspend fun getTaskById(taskId: String): Task?

    suspend fun saveTask(task: Task)

    suspend fun deleteTask(task: Task)

    suspend fun saveTaskWithChecklist(task: Task, items: List<ChecklistItem>)

    suspend fun syncFromCloud()
}
