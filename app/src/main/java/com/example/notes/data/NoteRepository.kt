package com.example.notes.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class NoteRepository(context: Context) {

    private val prefs = context.getSharedPreferences("notes_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val apiService = NotesApiService.create()

    private val keyNotes = "notes_list"

    fun getNotes(): List<Note> {
        val json = prefs.getString(keyNotes, null) ?: return emptyList()

        val type = object : TypeToken<List<Note>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveNotes(notes: List<Note>) {
        val json = gson.toJson(notes)
        prefs.edit()
            .putString(keyNotes, json)
            .apply()
    }

    fun addNote(note: Note) {
        val notes = getNotes().toMutableList()
        notes.add(note)
        saveNotes(notes)
    }

    fun updateNote(updatedNote: Note) {
        val notes = getNotes().map { note ->
            if (note.id == updatedNote.id) updatedNote else note
        }
        saveNotes(notes)
    }

    fun deleteNote(id: String) {
        val notes = getNotes().filter { note ->
            note.id != id
        }
        saveNotes(notes)
    }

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

    private fun mergeWithLocal(remoteNotes: List<RemoteNote>) {
        val localNotes = getNotes()
        val localMap = localNotes.associateBy { it.id }

        val mergedRemoteNotes = remoteNotes.map { remote ->
            val existing = localMap[remote.id]

            Note(
                id = remote.id,
                title = remote.title,
                content = remote.content,
                isImportant = existing?.isImportant ?: false,
                isCompleted = existing?.isCompleted ?: false
            )
        }

        val remoteIds = remoteNotes.map { it.id }.toSet()

        val localOnlyNotes = localNotes.filter { local ->
            local.id !in remoteIds
        }

        saveNotes(localOnlyNotes + mergedRemoteNotes)
    }
}