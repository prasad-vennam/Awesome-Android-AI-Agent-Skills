package com.example.todo.data.remote

import com.example.todo.data.local.entity.FolderEntity
import com.example.todo.data.local.entity.TaskEntity
import com.example.todo.data.local.entity.ChecklistItemEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreDataSource @Inject constructor() {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun getUserDoc() = auth.currentUser?.uid?.let { 
        firestore.collection("users").document(it) 
    }

    suspend fun saveFolder(folder: FolderEntity) {
        val userDoc = getUserDoc() ?: return
        userDoc.collection("folders")
            .document(folder.id)
            .set(folder, SetOptions.merge())
            .await()
    }

    suspend fun deleteFolder(folderId: String) {
        val userDoc = getUserDoc() ?: return
        userDoc.collection("folders")
            .document(folderId)
            .delete()
            .await()
    }

    suspend fun saveTask(task: TaskEntity) {
        val userDoc = getUserDoc() ?: return
        userDoc.collection("tasks")
            .document(task.id)
            .set(task, SetOptions.merge())
            .await()
    }

    suspend fun deleteTask(taskId: String) {
        val userDoc = getUserDoc() ?: return
        userDoc.collection("tasks")
            .document(taskId)
            .delete()
            .await()
    }

    suspend fun saveChecklistItems(taskId: String, items: List<ChecklistItemEntity>) {
        val userDoc = getUserDoc() ?: return
        val batch = firestore.batch()
        
        // Remove old items first (simplified for demo) or update existing
        // For efficiency in a real app, we'd only sync diffs.
        items.forEach { item ->
            val ref = userDoc.collection("tasks")
                .document(taskId)
                .collection("checklist")
                .document(item.id)
            batch.set(ref, item, SetOptions.merge())
        }
        batch.commit().await()
    }

    suspend fun getAllFolders(): List<FolderEntity> {
        val userDoc = getUserDoc() ?: return emptyList()
        return userDoc.collection("folders")
            .get()
            .await()
            .toObjects(FolderEntity::class.java)
    }

    suspend fun getAllTasks(): List<TaskEntity> {
        val userDoc = getUserDoc() ?: return emptyList()
        return userDoc.collection("tasks")
            .get()
            .await()
            .toObjects(TaskEntity::class.java)
    }
}
