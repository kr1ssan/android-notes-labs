package com.example.notes.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.notes.data.Note
import com.example.notes.data.NoteRepository
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDateTime
import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(
    onNoteClick: (String) -> Unit,
    viewModel: NoteViewModel = koinViewModel()
) {
    val notes by viewModel.notes.collectAsState()
    val currentFilter by viewModel.filter.collectAsState()
    val currentSort by viewModel.sortOrder.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddDialog by remember { mutableStateOf(false) }
    var noteToEdit by remember { mutableStateOf<Note?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.message.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мои заметки") },
                actions = {
                    var showSortMenu by remember { mutableStateOf(false) }

                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.Default.List, contentDescription = "Сортировка")
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("По дате") },
                            onClick = {
                                viewModel.setSortOrder(NoteRepository.SortOrder.BY_DATE)
                                showSortMenu = false
                            },
                            trailingIcon = {
                                if (currentSort == NoteRepository.SortOrder.BY_DATE) {
                                    Icon(Icons.Default.Check, contentDescription = null)
                                }
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("По заголовку") },
                            onClick = {
                                viewModel.setSortOrder(NoteRepository.SortOrder.BY_TITLE)
                                showSortMenu = false
                            },
                            trailingIcon = {
                                if (currentSort == NoteRepository.SortOrder.BY_TITLE) {
                                    Icon(Icons.Default.Check, contentDescription = null)
                                }
                            }
                        )
                    }

                    IconButton(
                        onClick = {
                            isLoading = true
                            viewModel.syncWithServer()
                            isLoading = false
                        },
                        enabled = !isLoading
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить с сервера")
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            FilterChipsRow(
                currentFilter = currentFilter,
                onFilterSelected = { viewModel.setFilter(it) }
            )

            if (notes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Нет заметок. Нажмите + чтобы добавить.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(notes, key = { it.id }) { note ->
                        NoteCard(
                            note = note,
                            onClick = { onNoteClick(note.id) },
                            onDelete = { viewModel.deleteNote(note.id) },
                            onEdit = { noteToEdit = note },
                            onToggleImportant = { viewModel.toggleImportant(note) },
                            onToggleCompleted = { viewModel.toggleCompleted(note) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        NoteEditDialog(
            title = "Новая заметка",
            onDismiss = { showAddDialog = false },
            onConfirm = { title, content, important, reminderAt ->
                viewModel.addNote(title, content, important, reminderAt)
                showAddDialog = false
            }
        )
    }

    noteToEdit?.let { note ->
        NoteEditDialog(
            title = "Редактирование заметки",
            initialTitle = note.title,
            initialContent = note.content,
            initialImportant = note.isImportant,
            initialReminderAt = note.reminderAt,
            onDismiss = { noteToEdit = null },
            onConfirm = { title, content, important, reminderAt ->
                viewModel.updateNote(
                    note.copy(
                        title = title,
                        content = content,
                        isImportant = important,
                        reminderAt = reminderAt
                    )
                )
                noteToEdit = null
            }
        )
    }
}

@Composable
fun FilterChipsRow(
    currentFilter: NoteRepository.Filter,
    onFilterSelected: (NoteRepository.Filter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = currentFilter == NoteRepository.Filter.ALL,
            onClick = { onFilterSelected(NoteRepository.Filter.ALL) },
            label = { Text("Все") }
        )

        FilterChip(
            selected = currentFilter == NoteRepository.Filter.IMPORTANT,
            onClick = { onFilterSelected(NoteRepository.Filter.IMPORTANT) },
            label = { Text("Важные") }
        )

        FilterChip(
            selected = currentFilter == NoteRepository.Filter.COMPLETED,
            onClick = { onFilterSelected(NoteRepository.Filter.COMPLETED) },
            label = { Text("Выполненные") }
        )
    }
}

@Composable
fun NoteEditDialog(
    title: String,
    initialTitle: String = "",
    initialContent: String = "",
    initialImportant: Boolean = false,
    initialReminderAt: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Boolean, String?) -> Unit
) {
    val context = LocalContext.current

    var noteTitle by remember { mutableStateOf(initialTitle) }
    var noteContent by remember { mutableStateOf(initialContent) }
    var isImportant by remember { mutableStateOf(initialImportant) }
    var reminderAt by remember { mutableStateOf(initialReminderAt ?: "") }

    val speechLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val text = result.data
                    ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    ?.firstOrNull()

                if (!text.isNullOrBlank()) {
                    noteContent += if (noteContent.isBlank()) text else "\n$text"
                }
            }
        }

    fun startSpeechRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault()
            )
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Продиктуйте текст заметки"
            )
        }

        speechLauncher.launch(intent)
    }

    fun pickReminderDateTime() {
        val now = LocalDateTime.now()

        DatePickerDialog(
            context,
            { _, year, month, day ->
                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        reminderAt = LocalDateTime
                            .of(year, month + 1, day, hour, minute)
                            .toString()
                    },
                    now.hour,
                    now.minute,
                    true
                ).show()
            },
            now.year,
            now.monthValue - 1,
            now.dayOfMonth
        ).show()
    }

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

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { startSpeechRecognition() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.Mic,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text("Голосовой ввод")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isImportant,
                        onCheckedChange = {
                            isImportant = it
                            if (!it) reminderAt = ""
                        }
                    )
                    Text("Важная заметка")
                }

                if (isImportant) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { pickReminderDateTime() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (reminderAt.isBlank())
                                "Выбрать дату и время напоминания"
                            else
                                "Напоминание: $reminderAt"
                        )
                    }

                    if (reminderAt.isNotBlank()) {
                        TextButton(
                            onClick = { reminderAt = "" },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Убрать напоминание")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        noteTitle,
                        noteContent,
                        isImportant,
                        reminderAt.ifBlank { null }
                    )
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

@Composable
fun NoteCard(
    note: Note,
    onClick: () -> Unit,
    onEdit: () -> Unit,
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
            containerColor = if (note.isCompleted)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = note.isCompleted,
                onCheckedChange = { onToggleCompleted() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onClick() }
            ) {
                Text(
                    text = note.title.ifBlank { "Без заголовка" },
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (note.isCompleted)
                        TextDecoration.LineThrough else TextDecoration.None
                )

                if (note.content.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = note.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }

                if (note.reminderAt != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Напоминание: ${note.reminderAt}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            IconButton(onClick = onToggleImportant) {
                Icon(
                    imageVector = if (note.isImportant) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Важная заметка",
                    tint = if (note.isImportant) Color(0xFFFFC107)
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Редактировать")
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Удалить",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}