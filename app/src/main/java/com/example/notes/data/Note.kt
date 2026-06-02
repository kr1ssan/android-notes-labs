package com.example.notes.data

import java.util.UUID

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val isImportant: Boolean = false,
    val isCompleted: Boolean = false
)