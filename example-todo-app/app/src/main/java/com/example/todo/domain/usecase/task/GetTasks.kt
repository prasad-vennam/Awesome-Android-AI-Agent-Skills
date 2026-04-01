package com.example.todo.domain.usecase.task

import com.example.todo.domain.model.Task
import com.example.todo.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

class GetTasks(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(folderId: String? = null): Flow<List<Task>> {
        return if (folderId != null) {
            taskRepository.getTasksForFolder(folderId)
        } else {
            taskRepository.getAllTasks()
        }
    }
}
