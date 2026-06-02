package com.example.notes.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notes.data.Note
import com.example.notes.data.NoteRepository
import com.example.notes.notifications.NoteReminderScheduler
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NoteViewModel(
    private val repository: NoteRepository,
    private val reminderScheduler: NoteReminderScheduler
) : ViewModel() {

    private val _filter = MutableStateFlow(NoteRepository.Filter.ALL)
    private val _sortOrder = MutableStateFlow(NoteRepository.SortOrder.BY_DATE)

    private val _selectedNote = MutableStateFlow<Note?>(null)
    val selectedNote: StateFlow<Note?> = _selectedNote.asStateFlow()

    fun loadNoteById(id: String) {
        viewModelScope.launch {
            _selectedNote.value = repository.getById(id)
        }
    }

    val notes: StateFlow<List<Note>> = combine(_filter, _sortOrder) { filter, sort ->
        filter to sort
    }.flatMapLatest { (filter, sort) ->
        repository.getNotes(filter, sort)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filter: StateFlow<NoteRepository.Filter> = _filter.asStateFlow()
    val sortOrder: StateFlow<NoteRepository.SortOrder> = _sortOrder.asStateFlow()

    private val _message = MutableSharedFlow<String>()
    val message: SharedFlow<String> = _message.asSharedFlow()

    fun setFilter(filter: NoteRepository.Filter) {
        _filter.value = filter
    }

    fun setSortOrder(order: NoteRepository.SortOrder) {
        _sortOrder.value = order
    }

    fun addNote(
        title: String,
        content: String,
        isImportant: Boolean,
        reminderAt: String? = null
    ) {
        viewModelScope.launch {
            val note = Note(
                title = title,
                content = content,
                isImportant = isImportant,
                reminderAt = reminderAt
            )

            repository.addNote(note)

            if (note.isImportant && note.reminderAt != null) {
                reminderScheduler.schedule(note)
            }

            _message.emit("Заметка добавлена")
        }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch {
            repository.updateNote(note)

            if (note.isImportant && note.reminderAt != null) {
                reminderScheduler.schedule(note)
            } else {
                reminderScheduler.cancel(note)
            }

            _message.emit("Изменения сохранены")
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            val note = repository.getById(id)

            if (note != null) {
                reminderScheduler.cancel(note)
            }

            repository.deleteNote(id)
            _message.emit("Заметка удалена")
        }
    }

    fun toggleImportant(note: Note) {
        viewModelScope.launch {
            val updated = note.copy(isImportant = !note.isImportant)
            repository.updateNote(updated)

            if (updated.isImportant && updated.reminderAt != null) {
                reminderScheduler.schedule(updated)
            } else {
                reminderScheduler.cancel(updated)
            }
        }
    }

    fun toggleCompleted(note: Note) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isCompleted = !note.isCompleted))
        }
    }

    fun syncWithServer() {
        viewModelScope.launch {
            val error = repository.syncWithServer()
            _message.emit(error ?: "Заметки обновлены")
        }
    }
}