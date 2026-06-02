package com.example.notes.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.notes.data.Note
import com.example.notes.data.NoteRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(
    repository: NoteRepository,
    onNoteClick: (String) -> Unit
) {
    var notes by remember { mutableStateOf(repository.getNotes()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun refresh() {
        notes = repository.getNotes()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мои заметки") },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                isLoading = true

                                val error = repository.syncWithServer()

                                isLoading = false
                                refresh()

                                snackbarHostState.showSnackbar(
                                    error ?: "Заметки обновлены"
                                )
                            }
                        },
                        enabled = !isLoading
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Обновить"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Добавить заметку")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->

        if (notes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Text("Нет заметок. Нажмите + чтобы добавить.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notes, key = { it.id }) { note ->
                    NoteCard(
                        note = note,
                        onClick = { onNoteClick(note.id) },
                        onDelete = {
                            repository.deleteNote(note.id)
                            refresh()

                            scope.launch {
                                snackbarHostState.showSnackbar("Заметка удалена")
                            }
                        },
                        onToggleImportant = {
                            repository.updateNote(
                                note.copy(isImportant = !note.isImportant)
                            )
                            refresh()
                        },
                        onToggleCompleted = {
                            repository.updateNote(
                                note.copy(isCompleted = !note.isCompleted)
                            )
                            refresh()
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        NoteEditDialog(
            title = "Новая заметка",
            onDismiss = { showAddDialog = false },
            onConfirm = { title, content, important ->
                repository.addNote(
                    Note(
                        title = title,
                        content = content,
                        isImportant = important
                    )
                )

                refresh()
                showAddDialog = false

                scope.launch {
                    snackbarHostState.showSnackbar("Заметка добавлена")
                }
            }
        )
    }
}

@Composable
fun NoteCard(
    note: Note,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onToggleImportant: () -> Unit,
    onToggleCompleted: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (note.isCompleted) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Checkbox(
                checked = note.isCompleted,
                onCheckedChange = {
                    onToggleCompleted()
                }
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = note.title.ifBlank { "Без заголовка" },
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (note.isCompleted) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    }
                )

                if (note.content.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = note.content,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        textDecoration = if (note.isCompleted) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    )
                }
            }

            IconButton(onClick = onToggleImportant) {
                Icon(
                    imageVector = if (note.isImportant) {
                        Icons.Filled.Star
                    } else {
                        Icons.Outlined.StarBorder
                    },
                    contentDescription = "Важная заметка",
                    tint = if (note.isImportant) {
                        Color(0xFFFFC107)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Удалить"
                )
            }
        }
    }
}

@Composable
fun NoteEditDialog(
    title: String,
    initialTitle: String = "",
    initialContent: String = "",
    initialImportant: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Boolean) -> Unit
) {
    var noteTitle by remember { mutableStateOf(initialTitle) }
    var noteContent by remember { mutableStateOf(initialContent) }
    var isImportant by remember { mutableStateOf(initialImportant) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = noteTitle,
                    onValueChange = { noteTitle = it },
                    label = { Text("Заголовок") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = noteContent,
                    onValueChange = { noteContent = it },
                    label = { Text("Текст заметки") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row {
                    Checkbox(
                        checked = isImportant,
                        onCheckedChange = { isImportant = it }
                    )
                    Text("Важная заметка")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(noteTitle, noteContent, isImportant)
                }
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}