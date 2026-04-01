package com.example.todo.domain.model

data class Folder(
    val id: String,
    val name: String,
    val colorHex: String?,
    val createdAt: Long = System.currentTimeMillis(),
)
