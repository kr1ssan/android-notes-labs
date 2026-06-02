package com.example.notes.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

class NoteRepository(
    private val dao: NoteDao,
    private val apiService: NotesApiService = NotesApiService.create()
) {
    enum class Filter { ALL, IMPORTANT, COMPLETED }
    enum class SortOrder { BY_DATE, BY_TITLE }

    fun getNotes(
        filter: Filter = Filter.ALL,
        sortOrder: SortOrder = SortOrder.BY_DATE
    ): Flow<List<Note>> {
        return when {
            filter == Filter.IMPORTANT -> dao.getImportantNotes()
            filter == Filter.COMPLETED -> dao.getCompletedNotes()
            sortOrder == SortOrder.BY_TITLE -> dao.getNotesSortedByTitle()
            else -> dao.getAllNotes()
        }
    }

    suspend fun addNote(note: Note) = dao.insert(note)

    suspend fun updateNote(note: Note) = dao.update(
        note.copy(updatedAt = LocalDateTime.now().toString())
    )

    suspend fun deleteNote(id: String) = dao.deleteById(id)

    suspend fun getById(id: String): Note? = dao.getById(id)

    suspend fun syncWithServer(): String? {
        return try {
            val response = apiService.getNotes()
            if (response.isSuccessful) {
                val remoteNotes = response.body()?.notes ?: emptyList()
                mergeWithLocal(remoteNotes)
                null
            } else {
                "Ошибка сервера: ${response.code()}"
            }
        } catch (e: Exception) {
            "Нет соединения с сервером"
        }
    }

    private suspend fun mergeWithLocal(remoteNotes: List<RemoteNote>) {
        remoteNotes.forEach { remote ->
            val existing = dao.getById(remote.id)

            dao.insert(
                Note(
                    id = remote.id,
                    title = remote.title,
                    content = remote.content,

                    isImportant = existing?.isImportant ?: false,
                    isCompleted = existing?.isCompleted ?: false,

                    createdAt = remote.createdAt,
                    updatedAt = remote.updatedAt,
                    reminderAt = remote.reminderAt
                )
            )
        }
    }
}