package com.example.todo.domain.repository

import com.example.todo.domain.model.Folder
import kotlinx.coroutines.flow.Flow

interface FolderRepository {
    fun getAllFolders(): Flow<List<Folder>>

    suspend fun getFolderById(id: String): Folder?

    suspend fun saveFolder(folder: Folder)

    suspend fun deleteFolder(folder: Folder)

    suspend fun syncFromCloud()
}
