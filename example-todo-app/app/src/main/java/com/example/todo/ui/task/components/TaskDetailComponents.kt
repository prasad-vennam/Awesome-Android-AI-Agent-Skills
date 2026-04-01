package com.example.todo.ui.task.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.toColorInt
import com.example.todo.domain.model.ChecklistItem
import com.example.todo.domain.model.Folder
import com.example.todo.domain.model.Task
import com.example.todo.domain.model.TaskPriority
import com.example.todo.ui.task.TaskDetailEvent
import com.example.todo.ui.theme.PrimaryBlue
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun FolderTile(
    name: String,
    color: Color?,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = if (isSelected) PrimaryBlue.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        border = if (isSelected) {
            BorderStroke(2.dp, PrimaryBlue)
        } else {
            null
        },
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color ?: MaterialTheme.colorScheme.outline),
            )
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun LabelItem(
    icon: ImageVector,
    label: String,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                },
            ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        content()
    }
}

@Composable
fun TagItem(
    tag: String,
    onRemove: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "#$tag",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(24.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove tag",
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagListAndSuggest(
    tags: List<String>,
    isAiProcessing: Boolean,
    onTagRemoved: (String) -> Unit,
    onSuggestTags: () -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tags.forEach { tag ->
            TagItem(tag = tag, onRemove = { onTagRemoved(tag) })
        }

        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(enabled = !isAiProcessing, onClick = onSuggestTags),
            color = PrimaryBlue.copy(alpha = 0.1f),
            shape = RoundedCornerShape(8.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (isAiProcessing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = PrimaryBlue,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = PrimaryBlue,
                    )
                }
                Text(
                    text = if (isAiProcessing) "Analyzing..." else "Suggest Tags",
                    style = MaterialTheme.typography.labelLarge,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun TagInputField(onTagAdded: (String) -> Unit) {
    var tagInput by remember { mutableStateOf("") }

    OutlinedTextField(
        value = tagInput,
        onValueChange = { tagInput = it },
        placeholder = { Text("Add new tag...") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        trailingIcon = {
            if (tagInput.isNotBlank()) {
                IconButton(
                    onClick = {
                        onTagAdded(tagInput.trim())
                        tagInput = ""
                    },
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Tag")
                }
            }
        },
        keyboardActions = KeyboardActions(
            onDone = {
                if (tagInput.isNotBlank()) {
                    onTagAdded(tagInput.trim())
                    tagInput = ""
                }
            },
        ),
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

@Composable
fun PriorityChip(
    priority: TaskPriority,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val color = when (priority) {
        TaskPriority.LOW -> Color(0xFF4CAF50)
        TaskPriority.MEDIUM -> Color(0xFFFF9800)
        TaskPriority.HIGH -> Color(0xFFF44336)
        else -> {
            Color(0xFF3B3F3B)
        }
    }

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = if (isSelected) color.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        border = if (isSelected) {
            BorderStroke(2.dp, color)
        } else {
            null
        },
        shape = RoundedCornerShape(12.dp),
    ) {
        Text(
            text = priority.name,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) color else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun SubtaskItem(
    subtask: ChecklistItem,
    onToggle: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onToggle) {
            Icon(
                imageVector = if (subtask.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = if (subtask.isCompleted) "Unmark" else "Mark Complete",
                tint = if (subtask.isCompleted) PrimaryBlue else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = subtask.text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (subtask.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (subtask.isCompleted) TextDecoration.LineThrough else null,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove",
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialogCustom(
    initialDate: Date,
    onTimeSelected: (Int, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val calendar = Calendar.getInstance().apply { time = initialDate }
    val timePickerState = rememberTimePickerState(
        initialHour = calendar.get(Calendar.HOUR_OF_DAY),
        initialMinute = calendar.get(Calendar.MINUTE),
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Select Time",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(bottom = 16.dp),
                )
                TimePicker(state = timePickerState)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    TextButton(
                        onClick = {
                            onTimeSelected(timePickerState.hour, timePickerState.minute)
                        },
                    ) {
                        Text("OK")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailTopBar(
    isLoading: Boolean,
    onBack: () -> Unit,
    onDeleteClick: () -> Unit,
    onSaveClick: () -> Unit,
) {
    TopAppBar(
        modifier = Modifier.padding(top = 8.dp),
        title = { },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        },
        actions = {
            IconButton(onClick = onDeleteClick, enabled = !isLoading) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Task",
                    tint = if (isLoading) {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            }
            SaveButton(isLoading = isLoading, onSaveClick = onSaveClick)
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
fun SaveButton(
    isLoading: Boolean,
    onSaveClick: () -> Unit,
) {
    TextButton(onClick = onSaveClick, enabled = !isLoading) {
        Text(
            "Save",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = if (isLoading) PrimaryBlue.copy(alpha = 0.5f) else PrimaryBlue,
            ),
        )
    }
}

@Composable
fun DeleteTaskDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Task") },
        text = { Text("Are you sure you want to delete this task? This action cannot be undone.") },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDatePickerDialog(
    initialDate: Date?,
    onDateSelected: (Date) -> Unit,
    onDismiss: () -> Unit,
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate?.time ?: System.currentTimeMillis(),
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { onDateSelected(Date(it)) }
                },
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
fun TaskDetailContent(
    task: Task,
    availableFolders: List<Folder>,
    isAiProcessing: Boolean,
    onEvent: (TaskDetailEvent) -> Unit,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(
                top = 16.dp,
                bottom = 24.dp + WindowInsets.navigationBars.asPaddingValues().calculateTopPadding(),
            ),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        TaskTitleInput(title = task.title, onTitleChange = { onEvent(TaskDetailEvent.TitleChanged(it)) })
        TaskDescriptionInput(
            description = task.description,
            onDescriptionChange = { onEvent(TaskDetailEvent.DescriptionChanged(it)) },
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            TaskFolderSection(
                currentFolderId = task.folderId,
                availableFolders = availableFolders,
                onFolderChange = { onEvent(TaskDetailEvent.FolderChanged(it)) },
            )
            TaskPrioritySection(
                currentPriority = task.priority,
                onPriorityChange = { onEvent(TaskDetailEvent.PriorityChanged(it)) },
            )
            TaskTagsSection(
                tags = task.tags,
                isAiProcessing = isAiProcessing,
                onTagAdded = { onEvent(TaskDetailEvent.TagAdded(it)) },
                onTagRemoved = { onEvent(TaskDetailEvent.TagRemoved(it)) },
                onSuggestTags = { onEvent(TaskDetailEvent.SuggestTags) },
            )
            TaskSubtasksSection(
                subtasks = task.subtasks,
                onSubtaskAdded = { onEvent(TaskDetailEvent.SubtaskAdded(it)) },
                onSubtaskToggled = { onEvent(TaskDetailEvent.SubtaskToggled(it)) },
                onSubtaskRemoved = { onEvent(TaskDetailEvent.SubtaskRemoved(it)) },
            )
            TaskDueDateTimeSection(
                dueDate = task.dueDate?.let { Date(it) },
                onDateClick = onDateClick,
                onTimeClick = onTimeClick,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskFolderSection(
    currentFolderId: String?,
    availableFolders: List<Folder>,
    onFolderChange: (String?) -> Unit,
) {
    LabelItem(Icons.Default.Folder, "Folder") {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FolderTile(
                name = "None",
                color = null,
                isSelected = currentFolderId == null,
                onClick = { onFolderChange(null) },
            )
            availableFolders.forEach { folder ->
                FolderTile(
                    name = folder.name,
                    color = Color(folder.colorHex!!.toColorInt()),
                    isSelected = currentFolderId == folder.id,
                    onClick = { onFolderChange(folder.id) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskTagsSection(
    tags: List<String>,
    isAiProcessing: Boolean,
    onTagAdded: (String) -> Unit,
    onTagRemoved: (String) -> Unit,
    onSuggestTags: () -> Unit,
) {
    LabelItem(Icons.Default.Tag, "Tags") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TagListAndSuggest(tags, isAiProcessing, onTagRemoved, onSuggestTags)
            TagInputField(onTagAdded)
        }
    }
}

@Composable
fun TaskSubtasksSection(
    subtasks: List<ChecklistItem>,
    onSubtaskAdded: (String) -> Unit,
    onSubtaskToggled: (String) -> Unit,
    onSubtaskRemoved: (String) -> Unit,
) {
    var subtaskInput by remember { mutableStateOf("") }
    var isAdding by remember { mutableStateOf(false) }

    LabelItem(Icons.AutoMirrored.Filled.List, "Subtasks") {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            subtasks.forEach { subtask ->
                SubtaskItem(
                    subtask = subtask,
                    onToggle = { onSubtaskToggled(subtask.id) },
                    onRemove = { onSubtaskRemoved(subtask.id) },
                )
            }

            AnimatedVisibility(
                visible = isAdding,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                OutlinedTextField(
                    value = subtaskInput,
                    onValueChange = { subtaskInput = it },
                    placeholder = { Text("What needs to be done?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (subtaskInput.isNotBlank()) {
                                    onSubtaskAdded(subtaskInput.trim())
                                    subtaskInput = ""
                                    isAdding = false
                                }
                            },
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Add")
                        }
                    },
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (subtaskInput.isNotBlank()) {
                                onSubtaskAdded(subtaskInput.trim())
                                subtaskInput = ""
                                isAdding = false
                            }
                        },
                    ),
                    shape = RoundedCornerShape(12.dp),
                )
            }

            if (!isAdding) {
                TextButton(
                    onClick = { isAdding = true },
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Subtask")
                }
            }
        }
    }
}

@Composable
fun TaskDueDateTimeSection(
    dueDate: Date?,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
) {
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    LabelItem(Icons.Default.DateRange, "Due Date", onClick = onDateClick) {
        Text(
            text = dueDate?.let { dateFormatter.format(it) } ?: "Set date",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )
    }

    LabelItem(Icons.Default.Schedule, "Time", onClick = onTimeClick) {
        Text(
            text = dueDate?.let { timeFormatter.format(it) } ?: "Set time",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
fun TaskTitleInput(
    title: String,
    onTitleChange: (String) -> Unit,
) {
    TextField(
        value = title,
        onValueChange = onTitleChange,
        placeholder = {
            Text(
                "Task title",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                ),
            )
        },
        textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier.fillMaxWidth(),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
fun TaskDescriptionInput(
    description: String,
    onDescriptionChange: (String) -> Unit,
) {
    TextField(
        value = description,
        onValueChange = onDescriptionChange,
        placeholder = {
            Text(
                "Add description",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                ),
            )
        },
        textStyle = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.fillMaxWidth(),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
fun TaskPrioritySection(
    currentPriority: TaskPriority,
    onPriorityChange: (TaskPriority) -> Unit,
) {
    LabelItem(Icons.Default.Star, "Priority") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskPriority.entries.forEach { priority ->
                PriorityChip(
                    priority = priority,
                    isSelected = currentPriority == priority,
                    onClick = { onPriorityChange(priority) },
                )
            }
        }
    }
}
