package com.example.todo.domain.usecase.task

import com.example.todo.domain.usecase.task.SyncTasksFromCloud
import com.example.todo.domain.usecase.task.AddTask
import com.example.todo.domain.usecase.task.DeleteTask
import com.example.todo.domain.usecase.task.GetTask
import com.example.todo.domain.usecase.task.GetTasks
import com.example.todo.domain.usecase.task.UpdateTask

data class TaskUseCases(
    val getTasks: GetTasks,
    val getTask: GetTask,
    val addTask: AddTask,
    val deleteTask: DeleteTask,
    val updateTask: UpdateTask,
    val syncTasksFromCloud: SyncTasksFromCloud,
)
