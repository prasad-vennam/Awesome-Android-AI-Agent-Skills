package com.example.todo.domain.usecase.task

import com.example.todo.domain.repository.TaskRepository

class SyncTasksFromCloud(
    private val repository: TaskRepository
) {
    suspend operator fun invoke() {
        repository.syncFromCloud()
    }
}
