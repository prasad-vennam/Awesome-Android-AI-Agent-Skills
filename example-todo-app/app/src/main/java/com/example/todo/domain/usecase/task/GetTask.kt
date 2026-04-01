package com.example.todo.domain.usecase.task

import com.example.todo.domain.model.Task
import com.example.todo.domain.repository.TaskRepository

class GetTask(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(id: String): Task? {
        return taskRepository.getTaskById(id)
    }
}
