package com.example.todo.ui.task

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todo.ui.task.components.DeleteTaskDialog
import com.example.todo.ui.task.components.TaskDatePickerDialog
import com.example.todo.ui.task.components.TaskDetailContent
import com.example.todo.ui.task.components.TaskDetailTopBar
import com.example.todo.ui.task.components.TimePickerDialogCustom
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    taskId: String,
    onNavigateBack: () -> Unit,
    viewModel: TaskDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onNavigateBack()
    }

    LaunchedEffect(taskId) {
        viewModel.onEvent(TaskDetailEvent.LoadTask(taskId))
    }

    Scaffold(
        topBar = {
            TaskDetailTopBar(
                isLoading = state.isLoading,
                onBack = onNavigateBack,
                onDeleteClick = { showDeleteDialog = true },
                onSaveClick = { viewModel.onEvent(TaskDetailEvent.SaveTask) },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                state.task?.let { task ->
                    TaskDetailContent(
                        task = task,
                        availableFolders = state.availableFolders,
                        isAiProcessing = state.isAiProcessing,
                        onEvent = viewModel::onEvent,
                        onDateClick = { showDatePicker = true },
                        onTimeClick = { showTimePicker = true },
                    )
                }
            }
        }
    }

    TaskDetailDialogs(
        showDeleteDialog = showDeleteDialog,
        showDatePicker = showDatePicker,
        showTimePicker = showTimePicker,
        taskDueDate = state.task?.dueDate,
        onDeleteConfirm = {
            showDeleteDialog = false
            viewModel.onEvent(TaskDetailEvent.DeleteTask)
        },
        onDeleteDismiss = { showDeleteDialog = false },
        onDateSelected = { date ->
            showDatePicker = false
            viewModel.onEvent(TaskDetailEvent.DueDateChanged(date.time))
        },
        onDateDismiss = { showDatePicker = false },
        onTimeSelected = { hour, minute ->
            showTimePicker = false
            viewModel.onEvent(TaskDetailEvent.TimeChanged(hour, minute))
        },
        onTimeDismiss = { showTimePicker = false },
    )
}

@Composable
private fun TaskDetailDialogs(
    showDeleteDialog: Boolean,
    showDatePicker: Boolean,
    showTimePicker: Boolean,
    taskDueDate: Long?,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
    onDateSelected: (Date) -> Unit,
    onDateDismiss: () -> Unit,
    onTimeSelected: (Int, Int) -> Unit,
    onTimeDismiss: () -> Unit,
) {
    if (showDeleteDialog) {
        DeleteTaskDialog(onConfirm = onDeleteConfirm, onDismiss = onDeleteDismiss)
    }
    if (showDatePicker) {
        val initialDate = taskDueDate?.let { Date(it) } ?: Date()
        TaskDatePickerDialog(initialDate = initialDate, onDateSelected = onDateSelected, onDismiss = onDateDismiss)
    }
    if (showTimePicker) {
        val initialDate = taskDueDate?.let { Date(it) } ?: Date()
        TimePickerDialogCustom(initialDate = initialDate, onTimeSelected = onTimeSelected, onDismiss = onTimeDismiss)
    }
}

