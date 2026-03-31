package com.example.todo.domain.model

import java.time.LocalDateTime

/**
 * Domain model representing a single To-Do item.
 */
data class TodoItem(
    val id: Int = 0,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val createdAt: LocalDateTime = LocalDateTime.now()
)
