package com.example.todo.data.repository

import com.example.todo.data.local.dao.TodoDao
import com.example.todo.data.local.entity.TodoEntity
import com.example.todo.domain.model.TodoItem
import com.example.todo.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Repository implementation that acts as a Single Source of Truth (SSOT).
 */
class TodoRepositoryImpl @Inject constructor(
    private val todoDao: TodoDao
) : TodoRepository {

    override fun getAllTodos(): Flow<List<TodoItem>> {
        return todoDao.getAllTodos().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getTodoById(id: Int): TodoItem? {
        return todoDao.getTodoById(id)?.toDomainModel()
    }

    override suspend fun insertTodo(todo: TodoItem) {
        todoDao.insertTodo(TodoEntity.fromDomainModel(todo))
    }

    override suspend fun updateTodo(todo: TodoItem) {
        todoDao.updateTodo(TodoEntity.fromDomainModel(todo))
    }

    override suspend fun deleteTodo(todo: TodoItem) {
        todoDao.deleteTodo(TodoEntity.fromDomainModel(todo))
    }
}
