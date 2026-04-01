package com.example.todo.ui.list

import app.cash.turbine.test
import com.example.todo.domain.model.TodoItem
import com.example.todo.domain.repository.TodoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for TodoListViewModel using MockK and Turbine.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TodoListViewModelTest {
    private val repository: TodoRepository = mockk(relaxed = true)
    private lateinit var viewModel: TodoListViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val sampleTodos =
        listOf(
            TodoItem(id = 1, title = "Task 1", description = "Desc 1"),
            TodoItem(id = 2, title = "Task 2", description = "Desc 2", isCompleted = true),
        )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        coEvery { repository.getAllTodos() } returns flowOf(sampleTodos)
        viewModel = TodoListViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `viewModel init loads todos from repository`() =
        runTest {
            viewModel.uiState.test {
                val state = awaitItem()
                assertEquals(sampleTodos, state.todos)
            }
        }

    @Test
    fun `toggleComplete updates todo via repository`() =
        runTest {
            val todo = sampleTodos[0]
            viewModel.onToggleComplete(todo)

            // Advance time to allow coroutine to execute
            testDispatcher.scheduler.advanceUntilIdle()

            coVerify { repository.updateTodo(match { it.id == todo.id && it.isCompleted == !todo.isCompleted }) }
        }
}
