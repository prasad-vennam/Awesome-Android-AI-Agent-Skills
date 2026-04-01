package com.example.todo.ui.list.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.example.todo.domain.model.Task
import com.example.todo.domain.model.TaskPriority
import com.example.todo.domain.model.Folder
import com.example.todo.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun TaskDrawerContent(
    userEmail: String?,
    selectedFolderId: String?,
    folders: List<Folder>,
    onFolderSelected: (String?) -> Unit,
    onNewFolderClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        drawerTonalElevation = 0.dp,
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        
        DrawerUserHeader(userEmail)
        
        DrawerMainActions(
            selectedFolderId = selectedFolderId,
            onFolderSelected = onFolderSelected,
            onStatisticsClick = onStatisticsClick
        )

        DrawerFoldersList(
            folders = folders,
            selectedFolderId = selectedFolderId,
            onFolderSelected = onFolderSelected,
            onNewFolderClick = onNewFolderClick
        )

        Spacer(modifier = Modifier.weight(1f))
        
        DrawerFooter(onLogoutClick)
    }
}

@Composable
fun DrawerUserHeader(userEmail: String?) {
    if (userEmail != null) {
        Column(modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp)) {
            Text(
                text = "Signed in as",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
            Text(
                text = userEmail,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
        )
    }
}

@Composable
fun DrawerMainActions(
    selectedFolderId: String?,
    onFolderSelected: (String?) -> Unit,
    onStatisticsClick: () -> Unit,
) {
    NavigationDrawerItem(
        label = { Text("All Tasks") },
        selected = selectedFolderId == null,
        onClick = { onFolderSelected(null) },
        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = PrimaryBlue.copy(alpha = 0.1f),
            selectedIconColor = PrimaryBlue,
            selectedTextColor = PrimaryBlue,
        ),
    )
    
    NavigationDrawerItem(
        label = { Text("Productivity Insights") },
        selected = false,
        onClick = onStatisticsClick,
        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryBlue) },
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
    )

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
    )
}

@Composable
fun DrawerFoldersList(
    folders: List<Folder>,
    selectedFolderId: String?,
    onFolderSelected: (String?) -> Unit,
    onNewFolderClick: () -> Unit,
) {
    folders.forEach { folder ->
        NavigationDrawerItem(
            label = { Text(folder.name) },
            selected = selectedFolderId == folder.id,
            onClick = { onFolderSelected(folder.id) },
            icon = {
                Icon(
                    Icons.Default.Folder,
                    contentDescription = null,
                    tint = try {
                        Color(android.graphics.Color.parseColor(folder.colorHex))
                    } catch (e: Exception) {
                        PrimaryBlue
                    }
                )
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
            colors = NavigationDrawerItemDefaults.colors(
                selectedContainerColor = PrimaryBlue.copy(alpha = 0.1f),
                selectedIconColor = PrimaryBlue,
                selectedTextColor = PrimaryBlue,
            ),
        )
    }

    NavigationDrawerItem(
        label = { Text("New Folder") },
        selected = false,
        onClick = onNewFolderClick,
        icon = { Icon(Icons.Default.Add, contentDescription = null) },
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
    )
}

@Composable
fun DrawerFooter(onLogoutClick: () -> Unit) {
    NavigationDrawerItem(
        label = { Text("Logout") },
        selected = false,
        onClick = onLogoutClick,
        icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
        colors = NavigationDrawerItemDefaults.colors(
            unselectedTextColor = MaterialTheme.colorScheme.error,
            unselectedIconColor = MaterialTheme.colorScheme.error,
        ),
    )
    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
fun PremiumTopBar(
    searchQuery: String,
    isSyncing: Boolean,
    onSearchChange: (String) -> Unit,
    onMenuClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = 8.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 24.dp, end = 24.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "My Tasks",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                    )
                    if (isSyncing) {
                        Spacer(modifier = Modifier.width(12.dp))
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = PrimaryBlue
                        )
                    }
                }
            }
            IconButton(
                onClick = onMenuClick,
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            ) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onSurface)
            }
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp),
        ) {
            PremiumSearchBar(query = searchQuery, onQueryChange = onSearchChange)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Search tasks...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrimaryBlue) },
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
        colors =
            TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
        singleLine = true,
    )
}

@Composable
fun TaskList(
    tasks: List<Task>,
    onTaskClick: (String?) -> Unit,
    onToggleComplete: (Task) -> Unit,
) {
    if (tasks.isEmpty()) {
        EmptyState()
    } else {
        val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    bottom = 88.dp + navBarPadding,
                    start = 24.dp,
                    end = 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(tasks, key = { it.id }) { task ->
                PremiumTaskItem(
                    task = task,
                    onTaskClick = { onTaskClick(task.id) },
                    onToggleComplete = { onToggleComplete(task) },
                )
            }
        }
    }
}

@Composable
fun EmptyState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "All caught up!",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.outline,
            )
            Text(
                "Enjoy your day",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumTaskItem(
    task: Task,
    onTaskClick: () -> Unit,
    onToggleComplete: () -> Unit,
) {
    val priorityColor =
        when (task.priority) {
            TaskPriority.HIGH -> PriorityHigh
            TaskPriority.MEDIUM -> PriorityMedium
            TaskPriority.LOW -> PriorityLow
            else -> PriorityNone
        }

    Card(
        onClick = onTaskClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (task.isCompleted) {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (task.isCompleted) 0.dp else 2.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TaskCheckIcon(isCompleted = task.isCompleted, priorityColor = priorityColor, onToggle = onToggleComplete)
            Spacer(modifier = Modifier.width(16.dp))
            TaskItemMainContent(task = task, modifier = Modifier.weight(1f))
            TaskItemTrailingDetails(task = task)
        }
    }
}

@Composable
fun TaskCheckIcon(
    isCompleted: Boolean,
    priorityColor: Color,
    onToggle: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (isCompleted) priorityColor else Color.Transparent)
                .border(
                    width = 2.dp,
                    color = if (isCompleted) priorityColor else priorityColor.copy(alpha = 0.5f),
                    shape = CircleShape,
                )
                .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center,
    ) {
        if (isCompleted) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun TaskItemMainContent(
    task: Task,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                color =
                    if (task.isCompleted) {
                        MaterialTheme.colorScheme.outline
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (task.folderName != null) {
                Spacer(modifier = Modifier.width(8.dp))
                FolderIndicator(name = task.folderName, colorHex = task.folderColor)
            }
        }
        if (task.description.isNotEmpty()) {
            Text(
                text = task.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun FolderIndicator(
    name: String,
    colorHex: String?,
) {
    val color = colorHex?.let { Color(it.toColorInt()) } ?: MaterialTheme.colorScheme.outline
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(4.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(color),
            )
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun TaskItemTrailingDetails(task: Task) {
    val dateFormatter = remember { SimpleDateFormat("MMM dd", Locale.getDefault()) }

    Column(horizontalAlignment = Alignment.End) {
        if (task.dueDate != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(12.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = dateFormatter.format(task.dueDate),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
        }
    }
}

@Composable
fun CreateFolderDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
) {
    var folderName by remember { mutableStateOf("") }
    val colors = listOf("#4285F4", "#EA4335", "#FBBC05", "#34A853", "#8E44AD", "#F39C12")
    var selectedColor by remember { mutableStateOf(colors[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Folder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text("Folder Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                Text("Select Color", style = MaterialTheme.typography.labelLarge)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    colors.forEach { colorHex ->
                        Box(
                            modifier =
                                Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(colorHex)))
                                    .border(
                                        width = 2.dp,
                                        color =
                                            if (selectedColor == colorHex) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                Color.Transparent
                                            },
                                        shape = CircleShape,
                                    )
                                    .clickable { selectedColor = colorHex },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (folderName.isNotBlank()) onConfirm(folderName, selectedColor) },
                enabled = folderName.isNotBlank(),
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
fun SmartAddBar(
    isParsing: Boolean,
    onSend: (String) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            
            SmartAddTextField(
                isParsing = isParsing,
                onSend = onSend,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SmartAddTextField(
    isParsing: Boolean,
    onSend: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by remember { mutableStateOf("") }

    TextField(
        value = text,
        onValueChange = { text = it },
        modifier = modifier,
        placeholder = {
            Text(
                "Smart Add: 'Meeting tomorrow at 10am'",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        },
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            imeAction = androidx.compose.ui.text.input.ImeAction.Done
        ),
        keyboardActions = androidx.compose.foundation.text.KeyboardActions(
            onDone = {
                if (text.isNotBlank()) {
                    onSend(text)
                    text = ""
                }
            }
        ),
        trailingIcon = {
            if (isParsing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = PrimaryBlue,
                )
            } else {
                IconButton(
                    onClick = {
                        if (text.isNotBlank()) {
                            onSend(text)
                            text = ""
                        }
                    },
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium,
    )
}
