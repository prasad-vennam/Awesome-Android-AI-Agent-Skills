package com.example.todo.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.todo.data.local.entity.ChecklistItemEntity
import com.example.todo.data.local.entity.TaskEntity
import com.example.todo.data.local.entity.TaskWithSubtasks
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Transaction
    @Query("SELECT * FROM tasks ORDER BY priority DESC, dueDate ASC, createdAt DESC")
    fun getAllTasks(): Flow<List<TaskWithSubtasks>>

    @Transaction
    @Query("SELECT * FROM tasks WHERE folderId = :folderId ORDER BY priority DESC, dueDate ASC, createdAt DESC")
    fun getTasksForFolder(folderId: String): Flow<List<TaskWithSubtasks>>

    @Transaction
    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: String): TaskWithSubtasks?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChecklistItems(items: List<ChecklistItemEntity>)

    @Query("DELETE FROM checklist_items WHERE taskId = :taskId")
    suspend fun deleteChecklistItemsForTask(taskId: String)

    @Transaction
    suspend fun insertTaskWithChecklist(
        task: TaskEntity,
        checklist: List<ChecklistItemEntity>,
    ) {
        insertTask(task)
        deleteChecklistItemsForTask(task.id)
        insertChecklistItems(checklist)
    }
}
