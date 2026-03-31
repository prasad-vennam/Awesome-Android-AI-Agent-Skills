package com.example.todo.ui.list

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todo.domain.model.TodoItem

/**
 * Adaptive Todo Screen that handles Phone vs. Tablet layouts.
 */
@Composable
fun AdaptiveTodoScreen(
    windowSize: WindowWidthSizeClass,
    state: TodoListState,
    onToggleComplete: (TodoItem) -> Unit,
    onDeleteTodo: (TodoItem) -> Unit,
    onAddTodo: () -> Unit
) {
    // Logic to select layout based on WindowSizeClass
    when (windowSize) {
        WindowWidthSizeClass.Compact -> {
            // Standard Single Pane for Phones
            TodoListScreen(state, onToggleComplete, onDeleteTodo, onAddTodo)
        }
        else -> {
            // Dual Pane for Tablets/Desktop (Adaptive Layout Skill)
            TodoTwoPaneLayout(state, onToggleComplete, onDeleteTodo, onAddTodo)
        }
    }
}

@Composable
fun TodoTwoPaneLayout(
    state: TodoListState,
    onToggleComplete: (TodoItem) -> Unit,
    onDeleteTodo: (TodoItem) -> Unit,
    onAddTodo: () -> Unit
) {
    Row(modifier = Modifier.fillMaxSize()) {
        // Left Pane: List
        Box(modifier = Modifier.weight(1f)) {
            TodoListScreen(state, onToggleComplete, onDeleteTodo, onAddTodo)
        }
        
        // Right Pane: Detail (Placeholder for actual detail screen)
        Surface(
            modifier = Modifier.weight(1.5f).fillMaxHeight(),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            TodoDetailPlaceholder()
        }
    }
}

@Composable
fun TodoDetailPlaceholder() {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Select a task to view details", style = MaterialTheme.typography.headlineSmall)
    }
}
