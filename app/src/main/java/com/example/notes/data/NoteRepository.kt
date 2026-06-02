package com.example.notes.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class NoteRepository(context: Context) {

    private val prefs = context.getSharedPreferences("notes_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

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
}