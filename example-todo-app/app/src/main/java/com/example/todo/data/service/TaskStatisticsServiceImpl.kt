package com.example.todo.data.service

import com.example.todo.data.local.dao.TaskDao
import com.example.todo.domain.model.TaskPriority
import com.example.todo.domain.service.StatisticsService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject

class TaskStatisticsServiceImpl @Inject constructor(
    private val taskDao: TaskDao
) : StatisticsService {

    companion object {
        private const val DAYS_IN_WEEK = 7
    }

    override fun getCompletionRateLast7Days(): Flow<Map<Long, Float>> {
        return taskDao.getAllTasks().map { tasks ->
            val now = Calendar.getInstance()
            val stats = mutableMapOf<Long, Float>()
            
            for (i in 0 until DAYS_IN_WEEK) {
                val day = now.clone() as Calendar
                day.add(Calendar.DAY_OF_YEAR, -i)
                day.set(Calendar.HOUR_OF_DAY, 0)
                day.set(Calendar.MINUTE, 0)
                day.set(Calendar.SECOND, 0)
                day.set(Calendar.MILLISECOND, 0)
                
                val dayStart = day.timeInMillis
                day.add(Calendar.DAY_OF_YEAR, 1)
                val dayEnd = day.timeInMillis
                
                // For simplicity in this demo, we use createdAt or hardcoded logic
                // In a real app, we'd have a 'completedAt' field.
                // Here we'll simulate stats based on some logic if it was available.
                // For now, let's just return a mock trend or real data if tasks have timestamps.
                val totalInDay = tasks.count { it.task.createdAt in dayStart until dayEnd }
                val completedInDay = tasks.count { it.task.isCompleted && it.task.createdAt in dayStart until dayEnd }
                
                val rate = if (totalInDay > 0) completedInDay.toFloat() / totalInDay else 0f
                stats[dayStart] = rate
            }
            stats
        }
    }

    override fun getPriorityDistribution(): Flow<Map<TaskPriority, Int>> {
        return taskDao.getAllTasks().map { tasks ->
            tasks.groupBy { TaskPriority.valueOf(it.task.priority) }.mapValues { it.value.size }
        }
    }

    override fun getOverallProgress(): Flow<Pair<Int, Int>> {
        return taskDao.getAllTasks().map { tasks ->
            val completed = tasks.count { it.task.isCompleted }
            val pending = tasks.count { !it.task.isCompleted }
            Pair(completed, pending)
        }
    }
}
