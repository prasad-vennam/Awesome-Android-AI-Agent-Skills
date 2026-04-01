package com.example.todo.ui.list

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.domain.model.Folder
import com.example.todo.domain.model.Task
import com.example.todo.domain.service.AIService
import com.example.todo.domain.usecase.folder.FolderUseCases
import com.example.todo.domain.usecase.task.TaskUseCases
import com.example.todo.domain.usecase.user.UserUseCases
import com.example.todo.data.remote.AuthManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class TaskListState(
    val isLoading: Boolean = false,
    val tasks: List<Task> = emptyList(),
    val folders: List<Folder> = emptyList(),
    val selectedFolderId: String? = null,
    val searchQuery: String = "",
    val error: String? = null,
    val isAiParsing: Boolean = false,
    val isSyncing: Boolean = false,
    val userEmail: String? = null,
)

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val taskUseCases: TaskUseCases,
    private val folderUseCases: FolderUseCases,
    private val userUseCases: UserUseCases,
    private val authManager: AuthManager,
    private val aiService: AIService,
) : ViewModel() {
    private val _state = MutableStateFlow(TaskListState(isLoading = true))
    val state: StateFlow<TaskListState> = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFolderId = MutableStateFlow<String?>(null)

    init {
        _state.update { it.copy(userEmail = authManager.getUserEmail()) }
        loadData()
        syncWithCloud()
    }

    private fun loadData() {
        loadTasks()
        loadFolders()
    }

    private fun syncWithCloud() {
        viewModelScope.launch {
            if (authManager.isUserSignedIn() && !authManager.isAnonymous()) {
                _state.update { it.copy(isSyncing = true) }
                try {
                    folderUseCases.syncFoldersFromCloud()
                    taskUseCases.syncTasksFromCloud()
                } catch (e: Exception) {
                    Log.e("TaskListViewModel", "Task generation failed: ${e.message}", e)
                } finally {
                    _state.update { it.copy(isSyncing = false) }
                }
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            userUseCases.logout()
            onComplete()
        }
    }

    private fun loadFolders() {
        viewModelScope.launch {
            folderUseCases.getFolders().collect { folders ->
                _state.update { it.copy(folders = folders) }
            }
        }
    }

    private fun loadTasks() {
        viewModelScope.launch {
            combine(
                taskUseCases.getTasks(),
                folderUseCases.getFolders(),
                _searchQuery,
                _selectedFolderId,
            ) { tasks, folders, query, folderId ->
                val folderMap = folders.associateBy { it.id }
                tasks.map { task ->
                    val folder = folderMap[task.folderId]
                    task.copy(
                        folderName = folder?.name,
                        folderColor = folder?.colorHex,
                    )
                }.filter { task ->
                    val matchesSearch =
                        query.isEmpty() ||
                            task.title.contains(query, ignoreCase = true) ||
                            task.description.contains(query, ignoreCase = true)
                    val matchesFolder =
                        folderId == null ||
                            task.folderId == folderId
                    matchesSearch && matchesFolder
                }
            }.collect { filteredTasks ->
                _state.update { it.copy(isLoading = false, tasks = filteredTasks) }
            }
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            try {
                taskUseCases.addTask(task.copy(isCompleted = !task.isCompleted))
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Failed to toggle completion") }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        _state.update { it.copy(searchQuery = query) }
    }

    fun onDeleteTask(task: Task) {
        viewModelScope.launch {
            taskUseCases.deleteTask(task)
        }
    }

    fun onFolderSelected(folderId: String?) {
        _selectedFolderId.value = folderId
        _state.update { it.copy(selectedFolderId = folderId) }
    }

    fun onCreateFolder(name: String, colorHex: String) {
        viewModelScope.launch {
            try {
                val newFolder = Folder(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    colorHex = colorHex,
                    createdAt = System.currentTimeMillis(),
                )
                folderUseCases.addFolder(newFolder)
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Failed to create folder") }
            }
        }
    }

    fun parseTaskWithAI(input: String) {
        if (input.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(isAiParsing = true) }
            try {
                val parsed = aiService.parseTask(input)
                if (parsed != null) {
                    val newTask = Task(
                        id = UUID.randomUUID().toString(),
                        folderId = _selectedFolderId.value,
                        title = parsed.title,
                        description = parsed.description,
                        priority = parsed.priority ?: com.example.todo.domain.model.TaskPriority.NONE,
                        isCompleted = false,
                        dueDate = parsed.dueDate,
                        tags = parsed.tags,
                    )
                    taskUseCases.addTask(newTask)
                } else {
                    _state.update { it.copy(error = "AI could not parse the task. Please try again.") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(error = "AI Error: ${e.message}") }
            } finally {
                _state.update { it.copy(isAiParsing = false) }
            }
        }
    }

    fun onErrorConsumed() {
        _state.update { it.copy(error = null) }
    }
}
