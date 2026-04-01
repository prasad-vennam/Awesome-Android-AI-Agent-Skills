package com.example.todo.ui.task

import app.cash.turbine.test
import com.example.todo.domain.model.Task
import com.example.todo.domain.model.TaskPriority
import com.example.todo.domain.usecase.folder.FolderUseCases
import com.example.todo.domain.usecase.folder.GetFolders
import com.example.todo.domain.usecase.task.AddTask
import com.example.todo.domain.usecase.task.DeleteTask
import com.example.todo.domain.usecase.task.GetTask
import com.example.todo.domain.usecase.task.GetTasks
import com.example.todo.domain.usecase.task.TaskUseCases
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for TaskDetailViewModel using MockK and Turbine.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TaskDetailViewModelTest {
    private val getTasks: GetTasks = mockk()
    private val getTask: GetTask = mockk()
    private val addTask: AddTask = mockk()
    private val deleteTask: DeleteTask = mockk()
    private val taskUseCases = TaskUseCases(getTasks, getTask, addTask, deleteTask)

    private val getFolders: GetFolders = mockk()
    private val folderUseCases =
        mockk<FolderUseCases> {
            every { getFolders } returns this@TaskDetailViewModelTest.getFolders
        }

    private lateinit var viewModel: TaskDetailViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val sampleTask =
        Task(
            id = "1",
            title = "Test Task",
            description = "Test Description",
            priority = TaskPriority.MEDIUM,
            isCompleted = false,
            dueDate = null,
            folderId = null,
            tags = emptyList(),
        )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { getFolders.invoke() } returns flowOf(emptyList())
        viewModel = TaskDetailViewModel(taskUseCases, folderUseCases)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadTask success updates state with task`() =
        runTest {
            coEvery { getTask("1") } returns sampleTask

            viewModel.loadTask("1")
            testDispatcher.scheduler.advanceUntilIdle()

            viewModel.state.test {
                val state = awaitItem()
                assertEquals(sampleTask, state.task)
                assertEquals(false, state.isLoading)
            }
        }

    @Test
    fun `onTitleChanged updates task title in state`() =
        runTest {
            coEvery { getTask("1") } returns sampleTask
            viewModel.loadTask("1")
            testDispatcher.scheduler.advanceUntilIdle()

            viewModel.onTitleChanged("New Title")

            viewModel.state.test {
                val state = awaitItem()
                assertEquals("New Title", state.task?.title)
            }
        }

    @Test
    fun `saveTask calls addTask use case`() =
        runTest {
            coEvery { getTask("1") } returns sampleTask
            coEvery { addTask(any()) } returns Unit

            viewModel.loadTask("1")
            testDispatcher.scheduler.advanceUntilIdle()

            viewModel.saveTask()
            testDispatcher.scheduler.advanceUntilIdle()

            coVerify { addTask(match { it.title == sampleTask.title }) }
            assertTrue(viewModel.state.value.isSaved)
        }
}
