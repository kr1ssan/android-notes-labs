package com.example.notes.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notes.data.Note
import com.example.notes.data.NoteRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

    private val _filter = MutableStateFlow(NoteRepository.Filter.ALL)
    private val _sortOrder = MutableStateFlow(NoteRepository.SortOrder.BY_DATE)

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

    fun addNote(title: String, content: String, isImportant: Boolean) {
        viewModelScope.launch {
            repository.addNote(Note(title = title, content = content, isImportant = isImportant))
            _message.emit("Заметка добавлена")
        }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch {
            repository.updateNote(note)
            _message.emit("Изменения сохранены")
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            repository.deleteNote(id)
            _message.emit("Заметка удалена")
        }
    }

    fun toggleImportant(note: Note) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isImportant = !note.isImportant))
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