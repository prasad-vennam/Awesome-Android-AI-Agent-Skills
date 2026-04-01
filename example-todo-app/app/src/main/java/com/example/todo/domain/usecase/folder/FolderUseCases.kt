package com.example.todo.domain.usecase.folder

import com.example.todo.domain.model.Folder
import com.example.todo.domain.repository.FolderRepository
import kotlinx.coroutines.flow.Flow

class GetFolders(private val repository: FolderRepository) {
    operator fun invoke(): Flow<List<Folder>> = repository.getAllFolders()
}

class AddFolder(private val repository: FolderRepository) {
    suspend operator fun invoke(folder: Folder) {
        require(folder.name.isNotBlank()) { "Folder name cannot be empty" }
        repository.saveFolder(folder)
    }
}

class DeleteFolder(private val repository: FolderRepository) {
    suspend operator fun invoke(folder: Folder) = repository.deleteFolder(folder)
}

data class FolderUseCases(
    val getFolders: GetFolders,
    val getFolder: GetFolder,
    val addFolder: AddFolder,
    val deleteFolder: DeleteFolder,
    val syncFoldersFromCloud: SyncFoldersFromCloud,
)
