package com.example.todo.domain.usecase.task

import com.example.todo.domain.model.Task
import com.example.todo.domain.repository.TaskRepository

class AddTask(
    private val taskRepository: TaskRepository,
) {
    @Throws(InvalidTaskException::class)
    suspend operator fun invoke(task: Task) {
        if (task.title.isBlank()) {
            throw InvalidTaskException("The title of the task cannot be empty.")
        }
        taskRepository.saveTaskWithChecklist(task, task.subtasks)
    }
}

class InvalidTaskException(message: String) : Exception(message)
