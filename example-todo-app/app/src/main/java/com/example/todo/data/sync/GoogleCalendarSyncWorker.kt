package com.example.todo.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.api.client.util.DateTime
import com.google.api.services.calendar.Calendar
import com.google.api.services.calendar.model.Event
import com.google.api.services.calendar.model.EventDateTime
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Executes Google Calendar Sync in the background.
 * Follows the android-google-workspace-expert skill and android-coroutines-expert dispatchers!
 */
@HiltWorker
class GoogleCalendarSyncWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted workerParams: WorkerParameters,
        private val taskRepository: com.example.todo.domain.repository.TaskRepository,
        private val calendarApiClient: Calendar,
    ) : CoroutineWorker(appContext, workerParams) {
        override suspend fun doWork(): Result =
            withContext(Dispatchers.IO) {
                val taskId = inputData.getString("TASK_ID") ?: return@withContext Result.failure()

                try {
                    // Simulated: Fetch Todo from local DB
                    val todo = taskRepository.getTaskById(taskId) ?: return@withContext Result.failure()

                    // Simulated: Setup Google Calendar Event following the official SDK constraints

                    val event =
                        Event().apply {
                            summary = "Task: ${todo.title}"
                            description = todo.description.ifEmpty { "Automated sync from Todo App" }
                            // Example: set the task for today for 1 hour duration
                            start = EventDateTime().setDateTime(DateTime(System.currentTimeMillis()))
                            end = EventDateTime().setDateTime(DateTime(System.currentTimeMillis() + ONE_HOUR_IN_MS))
                        }
                    calendarApiClient.events().insert("primary", event).execute()

                    // Success logs would go here
                    Result.success()
                } catch (e: Exception) {
                    // Rule Applied: Handle network errors and request WorkManager to back-off and retry!
                    e.printStackTrace()
                    Result.retry()
                }
            }

        companion object {
            private const val ONE_HOUR_IN_MS = 3600000L
        }
    }
