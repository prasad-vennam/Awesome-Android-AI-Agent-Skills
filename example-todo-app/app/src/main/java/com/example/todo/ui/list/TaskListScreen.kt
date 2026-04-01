package com.example.todo.ui.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todo.ui.list.components.CreateFolderDialog
import com.example.todo.ui.list.components.PremiumTopBar
import com.example.todo.ui.list.components.SmartAddBar
import com.example.todo.ui.list.components.TaskDrawerContent
import com.example.todo.ui.list.components.TaskList
import com.example.todo.ui.theme.PrimaryBlue
import kotlinx.coroutines.launch

@Composable
fun TaskListScreen(
    onTaskClick: (String?) -> Unit,
    onNavigateToStats: () -> Unit,
    onLogout: () -> Unit,
    viewModel: TaskListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }

    androidx.compose.runtime.LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onErrorConsumed()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            TaskDrawerContent(
                userEmail = state.userEmail,
                selectedFolderId = state.selectedFolderId,
                folders = state.folders,
                onFolderSelected = { folderId ->
                    viewModel.onFolderSelected(folderId)
                    scope.launch { drawerState.close() }
                },
                onNewFolderClick = {
                    scope.launch { drawerState.close() }
                    showCreateFolderDialog = true
                },
                onStatisticsClick = {
                    scope.launch { drawerState.close() }
                    onNavigateToStats()
                },
                onLogoutClick = {
                    viewModel.logout {
                        onLogout()
                    }
                }
            )
        },
    ) {
        if (showCreateFolderDialog) {
            CreateFolderDialog(
                onDismiss = { showCreateFolderDialog = false },
                onConfirm = { name, color ->
                    viewModel.onCreateFolder(name, color)
                    showCreateFolderDialog = false
                },
            )
        }
        Scaffold(
            topBar = {
                PremiumTopBar(
                    searchQuery = state.searchQuery,
                    isSyncing = state.isSyncing,
                    onSearchChange = viewModel::onSearchQueryChanged,
                    onMenuClick = { scope.launch { drawerState.open() } },
                )
            },
            snackbarHost = { 
                androidx.compose.material3.SnackbarHost(hostState = snackbarHostState) 
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { onTaskClick(null) },
                    containerColor = PrimaryBlue,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier =
                        Modifier
                            .padding(16.dp),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Task")
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
            content = { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                ) {
                    SmartAddBar(
                        isParsing = state.isAiParsing,
                        onSend = viewModel::parseTaskWithAI,
                    )

                    TaskList(
                        tasks = state.tasks,
                        onTaskClick = onTaskClick,
                        onToggleComplete = viewModel::toggleTaskCompletion,
                    )
                }
            },
        )
    }
}
