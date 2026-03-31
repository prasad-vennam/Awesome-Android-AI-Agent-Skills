package com.example.todo.domain.repository

import com.example.todo.domain.model.TodoItem
import kotlinx.coroutines.flow.Flow

/**
 * Interface defining operations on the To-Do data source.
 */
interface TodoRepository {
    fun getAllTodos(): Flow<List<TodoItem>>
    suspend fun getTodoById(id: Int): TodoItem?
    suspend fun insertTodo(todo: TodoItem)
    suspend fun deleteTodo(todo: TodoItem)
    suspend fun updateTodo(todo: TodoItem)
}
