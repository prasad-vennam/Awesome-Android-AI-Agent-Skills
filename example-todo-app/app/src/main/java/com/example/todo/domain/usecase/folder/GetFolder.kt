package com.example.todo.domain.usecase.folder

import com.example.todo.domain.model.Folder
import com.example.todo.domain.repository.FolderRepository

class GetFolder(
    private val repository: FolderRepository
) {
    suspend operator fun invoke(id: String): Folder? {
        return repository.getFolderById(id)
    }
}
