package com.example.todo.domain.usecase.folder

import com.example.todo.domain.repository.FolderRepository

class SyncFoldersFromCloud(
    private val repository: FolderRepository
) {
    suspend operator fun invoke() {
        repository.syncFromCloud()
    }
}
