package com.example.todo.data.repository

import android.util.Log
import com.example.todo.data.local.dao.TaskDao
import com.example.todo.data.remote.FirestoreDataSource
import com.example.todo.domain.model.ChecklistItem
import com.example.todo.domain.model.Task
import com.example.todo.domain.repository.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@Suppress("TooGenericExceptionCaught")
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val firestoreDataSource: FirestoreDataSource,
) : TaskRepository {

    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    override fun getAllTasks(): Flow<List<Task>> {
        return taskDao.getAllTasks().map { list -> list.map { it.toDomain() } }
    }

    override fun getTasksForFolder(folderId: String): Flow<List<Task>> {
        return taskDao.getTasksForFolder(folderId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getTaskById(taskId: String): Task? {
        return taskDao.getTaskById(taskId)?.toDomain()
    }

    override suspend fun saveTask(task: Task) {
        val entity = task.toEntity()
        taskDao.insertTask(entity)
        
        repositoryScope.launch {
            try {
                firestoreDataSource.saveTask(entity)
            } catch (e: Exception) {
                Log.e("TaskRepository", "Cloud save task failed: ${e.message}", e)
            }
        }
    }

    override suspend fun deleteTask(task: Task) {
        val entity = task.toEntity()
        taskDao.deleteTask(entity)
        
        repositoryScope.launch {
            try {
                firestoreDataSource.deleteTask(entity.id)
            } catch (e: Exception) {
                Log.e("TaskRepository", "Cloud delete task failed: ${e.message}", e)
            }
        }
    }

    override suspend fun saveTaskWithChecklist(
        task: Task,
        items: List<ChecklistItem>,
    ) {
        val taskEntity = task.toEntity()
        val itemEntities = items.map { it.toEntity() }
        
        taskDao.insertTaskWithChecklist(taskEntity, itemEntities)
        
        repositoryScope.launch {
            try {
                firestoreDataSource.saveTask(taskEntity)
                firestoreDataSource.saveChecklistItems(taskEntity.id, itemEntities)
            } catch (e: Exception) {
                Log.e("TaskRepository", "Cloud save task with checklist failed: ${e.message}", e)
            }
        }
    }

    override suspend fun syncFromCloud() {
        try {
            val cloudTasks = firestoreDataSource.getAllTasks()
            if (cloudTasks.isNotEmpty()) {
                taskDao.insertTasks(cloudTasks)
            }
        } catch (e: Exception) {
            Log.e("TaskRepository", "Task sync failed: ${e.message}", e)
        }
    }
}
