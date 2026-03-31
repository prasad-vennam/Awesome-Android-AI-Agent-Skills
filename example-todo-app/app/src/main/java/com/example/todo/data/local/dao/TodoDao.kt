package com.example.todo.data.local.dao

import androidx.room.*
import com.example.todo.data.local.entity.TodoEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for the To-Do table.
 */
@Dao
interface TodoDao {
    @Query("SELECT * FROM todo_items ORDER BY createdAtMillis DESC")
    fun getAllTodos(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todo_items WHERE id = :id")
    suspend fun getTodoById(id: Int): TodoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodo(todo: TodoEntity)

    @Update
    suspend fun updateTodo(todo: TodoEntity)

    @Delete
    suspend fun deleteTodo(todo: TodoEntity)
}
