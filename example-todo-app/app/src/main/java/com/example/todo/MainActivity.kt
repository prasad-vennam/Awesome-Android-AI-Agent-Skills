package com.example.todo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todo.ui.list.TodoListScreen
import com.example.todo.ui.list.TodoListViewModel
import com.example.todo.ui.theme.TodoAppTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main activity where the app's UI is hosted.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        
        setContent {
            TodoAppTheme {
                val viewModel: TodoListViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsState()
                
                TodoListScreen(
                    state = state,
                    onToggleComplete = viewModel::onToggleComplete,
                    onDeleteTodo = viewModel::onDeleteTodo,
                    onAddTodo = { /* Future Implementation */ }
                )
            }
        }
    }
}
