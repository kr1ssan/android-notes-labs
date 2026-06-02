package com.example.notes.data

data class RemoteNote(
    val id: String,
    val title: String,
    val content: String,
    val createdAt: String,
    val updatedAt: String,
    val reminderAt: String?
)