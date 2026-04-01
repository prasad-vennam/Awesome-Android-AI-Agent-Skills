package com.example.todo.domain.usecase.task

import com.example.todo.domain.model.Task
import com.example.todo.domain.repository.TaskRepository

class DeleteTask(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(task: Task) {
        taskRepository.deleteTask(task)
    }
}
