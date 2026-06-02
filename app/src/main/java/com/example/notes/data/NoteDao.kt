package com.example.notes.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun getAllNotes(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE isImportant = 1 ORDER BY updatedAt DESC")
    fun getImportantNotes(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE isCompleted = 1 ORDER BY updatedAt DESC")
    fun getCompletedNotes(): Flow<List<Note>>

    @Query("SELECT * FROM notes ORDER BY title ASC")
    fun getNotesSortedByTitle(): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: Note)

    @Update
    suspend fun update(note: Note)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: String): Note?
}