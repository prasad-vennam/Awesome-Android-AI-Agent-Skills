package com.example.todo.ui.task

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.domain.model.Folder
import com.example.todo.domain.model.Task
import com.example.todo.domain.model.TaskPriority
import com.example.todo.domain.service.AIService
import com.example.todo.domain.usecase.folder.FolderUseCases
import com.example.todo.domain.usecase.task.TaskUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject

data class TaskDetailState(
    val isLoading: Boolean = false,
    val task: Task? = null,
    val availableFolders: List<Folder> = emptyList(),
    val isSaved: Boolean = false,
    val error: String? = null,
    val isAiProcessing: Boolean = false,
)

sealed class TaskDetailEvent {
    data class LoadTask(val taskId: String) : TaskDetailEvent()
    data class TitleChanged(val title: String) : TaskDetailEvent()
    data class DescriptionChanged(val description: String) : TaskDetailEvent()
    data class PriorityChanged(val priority: TaskPriority) : TaskDetailEvent()
    data class FolderChanged(val folderId: String?) : TaskDetailEvent()
    data class TagAdded(val tag: String) : TaskDetailEvent()
    data class TagRemoved(val tag: String) : TaskDetailEvent()
    object SuggestTags : TaskDetailEvent()
    data class SubtaskAdded(val text: String) : TaskDetailEvent()
    data class SubtaskToggled(val subtaskId: String) : TaskDetailEvent()
    data class SubtaskRemoved(val subtaskId: String) : TaskDetailEvent()
    data class DueDateChanged(val dateMillis: Long?) : TaskDetailEvent()
    data class TimeChanged(val hour: Int, val minute: Int) : TaskDetailEvent()
    object SaveTask : TaskDetailEvent()
    object DeleteTask : TaskDetailEvent()
}

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    private val taskUseCases: TaskUseCases,
    private val folderUseCases: FolderUseCases,
    private val aiService: AIService,
) : ViewModel() {
    private val _state = MutableStateFlow(TaskDetailState(isLoading = true))
    val state: StateFlow<TaskDetailState> = _state.asStateFlow()

    private var currentTaskId: String = "-1"

    init {
        fetchFolders()
    }

    fun onEvent(event: TaskDetailEvent) {
        when (event) {
            is TaskDetailEvent.LoadTask -> loadTask(event.taskId)
            is TaskDetailEvent.TitleChanged -> updateTask { it.copy(title = event.title) }
            is TaskDetailEvent.DescriptionChanged -> updateTask { it.copy(description = event.description) }
            is TaskDetailEvent.PriorityChanged -> updateTask { it.copy(priority = event.priority) }
            is TaskDetailEvent.FolderChanged -> updateTask { it.copy(folderId = event.folderId) }
            is TaskDetailEvent.TagAdded -> addTag(event.tag)
            is TaskDetailEvent.TagRemoved -> removeTag(event.tag)
            TaskDetailEvent.SuggestTags -> suggestTags()
            is TaskDetailEvent.SubtaskAdded -> addSubtask(event.text)
            is TaskDetailEvent.SubtaskToggled -> toggleSubtask(event.subtaskId)
            is TaskDetailEvent.SubtaskRemoved -> removeSubtask(event.subtaskId)
            is TaskDetailEvent.DueDateChanged -> updateTask { it.copy(dueDate = event.dateMillis) }
            is TaskDetailEvent.TimeChanged -> updateTime(event.hour, event.minute)
            TaskDetailEvent.SaveTask -> saveTask()
            TaskDetailEvent.DeleteTask -> deleteTask()
        }
    }

    private fun fetchFolders() {
        folderUseCases.getFolders()
            .onEach { folders ->
                _state.update { it.copy(availableFolders = folders) }
            }.launchIn(viewModelScope)
    }

    fun loadTask(taskId: String) {
        currentTaskId = taskId
        if (taskId == "-1") {
            _state.update { it.copy(isLoading = false, task = createDefaultTask()) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val fetchedTask = taskUseCases.getTask(taskId)
                _state.update {
                    it.copy(
                        isLoading = false,
                        task = fetchedTask ?: createDefaultTask(),
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.message ?: "Failed to load task")
                }
            }
        }
    }

    private fun createDefaultTask() =
        Task(
            id = UUID.randomUUID().toString(),
            folderId = null,
            title = "",
            description = "",
            priority = TaskPriority.NONE,
            isCompleted = false,
            dueDate = null,
            tags = emptyList(),
        )

    private fun updateTask(update: (Task) -> Task) {
        _state.update { currentState ->
            currentState.copy(
                task = currentState.task?.let(update),
            )
        }
    }

    private fun addTag(tag: String) {
        _state.update { currentState ->
            val currentTags = currentState.task?.tags ?: emptyList()
            if (tag !in currentTags) {
                currentState.copy(
                    task = currentState.task?.copy(tags = currentTags + tag),
                )
            } else {
                currentState
            }
        }
    }

    private fun removeTag(tag: String) {
        _state.update { currentState ->
            val currentTags = currentState.task?.tags ?: emptyList()
            currentState.copy(
                task = currentState.task?.copy(tags = currentTags - tag),
            )
        }
    }

    private fun suggestTags() {
        val task = _state.value.task ?: return
        if (task.title.isBlank() && task.description.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isAiProcessing = true) }
            try {
                val suggestions = aiService.suggestTags(task.title, task.description)
                _state.update { currentState ->
                    val currentTags = currentState.task?.tags ?: emptyList()
                    val newTags = (currentTags + suggestions).distinct()
                    currentState.copy(
                        task = currentState.task?.copy(tags = newTags),
                        isAiProcessing = false
                    )
                }
                } catch (e: Exception) {
                    Log.e("TaskDetailViewModel", "Tag suggestion failed: ${e.message}", e)
                    _state.update { it.copy(isAiProcessing = false, error = "Failed to suggest tags") }
                }
        }
    }

    private fun addSubtask(text: String) {
        _state.update { currentState ->
            val task = currentState.task ?: return@update currentState
            val newSubtask =
                com.example.todo.domain.model.ChecklistItem(
                    id = java.util.UUID.randomUUID().toString(),
                    taskId = task.id,
                    text = text,
                    isCompleted = false,
                )
            currentState.copy(task = task.copy(subtasks = task.subtasks + newSubtask))
        }
    }

    private fun toggleSubtask(subtaskId: String) {
        _state.update { currentState ->
            val task = currentState.task ?: return@update currentState
            val updatedSubtasks =
                task.subtasks.map {
                    if (it.id == subtaskId) it.copy(isCompleted = !it.isCompleted) else it
                }
            currentState.copy(task = task.copy(subtasks = updatedSubtasks))
        }
    }

    private fun removeSubtask(subtaskId: String) {
        _state.update { currentState ->
            val task = currentState.task ?: return@update currentState
            val updatedSubtasks = task.subtasks.filter { it.id != subtaskId }
            currentState.copy(task = task.copy(subtasks = updatedSubtasks))
        }
    }

    private fun updateTime(hour: Int, minute: Int) {
        val currentTask = _state.value.task ?: return
        val currentDueDate = currentTask.dueDate ?: System.currentTimeMillis()
        val calendar = Calendar.getInstance().apply {
            timeInMillis = currentDueDate
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        updateTask { it.copy(dueDate = calendar.timeInMillis) }
    }

    fun saveTask() {
        val currentTask = _state.value.task ?: return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                taskUseCases.addTask(currentTask)
                _state.update { it.copy(isLoading = false, isSaved = true) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Failed to save") }
            }
        }
    }

    private fun deleteTask() {
        val currentTask = _state.value.task ?: return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                taskUseCases.deleteTask(currentTask)
                _state.update { it.copy(isLoading = false, isSaved = true) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Failed to delete") }
            }
        }
    }
}
