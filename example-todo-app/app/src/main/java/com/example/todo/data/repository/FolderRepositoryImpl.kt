package com.example.todo.data.repository

import android.util.Log
import com.example.todo.data.local.dao.FolderDao
import com.example.todo.data.remote.FirestoreDataSource
import com.example.todo.domain.model.Folder
import com.example.todo.domain.repository.FolderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@Suppress("TooGenericExceptionCaught")
class FolderRepositoryImpl
    @Inject
    constructor(
        private val folderDao: FolderDao,
        private val firestoreDataSource: FirestoreDataSource,
    ) : FolderRepository {
        
        private val repositoryScope = CoroutineScope(Dispatchers.IO)

        override fun getAllFolders(): Flow<List<Folder>> {
            return folderDao.getAllFolders().map { list -> list.map { it.toDomain() } }
        }

        override suspend fun getFolderById(id: String): Folder? {
            return folderDao.getFolderById(id)?.toDomain()
        }

        override suspend fun saveFolder(folder: Folder) {
            val entity = folder.toEntity()
            folderDao.insertFolder(entity)
            
            repositoryScope.launch {
                try {
                    firestoreDataSource.saveFolder(entity)
                } catch (e: Exception) {
                    Log.e("FolderRepository", "Cloud save folder failed: ${e.message}", e)
                }
            }
        }

        override suspend fun deleteFolder(folder: Folder) {
            val entity = folder.toEntity()
            folderDao.deleteFolder(entity)
            
            repositoryScope.launch {
                 try {
                    firestoreDataSource.deleteFolder(entity.id)
                } catch (e: Exception) {
                    Log.e("FolderRepository", "Cloud delete folder failed: ${e.message}", e)
                }
            }
        }

        override suspend fun syncFromCloud() {
            try {
                val cloudFolders = firestoreDataSource.getAllFolders()
                if (cloudFolders.isNotEmpty()) {
                    folderDao.insertFolders(cloudFolders)
                }
            } catch (e: Exception) {
                Log.e("FolderRepository", "Folder sync failed: ${e.message}", e)
            }
        }
    }
