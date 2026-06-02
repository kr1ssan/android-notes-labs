package com.example.notes.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val title: String,
    val content: String,

    val isImportant: Boolean = false,
    val isCompleted: Boolean = false,

    val createdAt: String? = null,
    val updatedAt: String? = null,
    val reminderAt: String? = null
)