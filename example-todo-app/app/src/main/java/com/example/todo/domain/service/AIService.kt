package com.example.todo.domain.service

import com.example.todo.domain.model.TaskPriority

/**
 * Domain service for interacting with Generative AI.
 */
interface AIService {
    /**
     * Parses a natural language string into structured task data.
     */
    suspend fun parseTask(input: String): ParsedTask?

    /**
     * Suggests subtasks for a given task title.
     */
    suspend fun suggestSubtasks(title: String): List<String>

    /**
     * Suggests tags for a given task title and description.
     */
    suspend fun suggestTags(title: String, description: String): List<String>

    /**
     * Suggests a priority for a given task title and description.
     */
    suspend fun suggestPriority(title: String, description: String): TaskPriority?
}

data class ParsedTask(
    val title: String,
    val description: String = "",
    val dueDate: Long? = null,
    val priority: TaskPriority? = null,
    val tags: List<String> = emptyList(),
)
