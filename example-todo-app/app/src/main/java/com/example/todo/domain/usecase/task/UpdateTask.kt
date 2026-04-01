package com.example.todo.domain.usecase.task

import com.example.todo.domain.model.Task
import com.example.todo.domain.repository.TaskRepository

class UpdateTask(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(task: Task) {
        repository.saveTask(task)
    }
}
