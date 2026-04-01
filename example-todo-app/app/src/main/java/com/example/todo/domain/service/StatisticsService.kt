package com.example.todo.domain.service

import kotlinx.coroutines.flow.Flow

/**
 * Domain service for calculating task statistics.
 */
interface StatisticsService {
    /**
     * Returns the completion rate per day for the last 7 days.
     */
    fun getCompletionRateLast7Days(): Flow<Map<Long, Float>>

    /**
     * Returns the distribution of tasks by priority.
     */
    fun getPriorityDistribution(): Flow<Map<com.example.todo.domain.model.TaskPriority, Int>>

    /**
     * Returns total completed vs total pending tasks.
     */
    fun getOverallProgress(): Flow<Pair<Int, Int>>
}
