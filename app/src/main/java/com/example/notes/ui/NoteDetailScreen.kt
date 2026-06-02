package com.example.notes.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.notes.data.NoteRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailScreen(
    repository: NoteRepository,
    noteId: String?,
    onBack: () -> Unit
) {
    if (noteId == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    val existingNote = remember(noteId) {
        repository.getNotes().find { it.id == noteId }
    }

    if (existingNote == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    var title by remember { mutableStateOf(existingNote.title) }
    var content by remember { mutableStateOf(existingNote.content) }
    var isImportant by remember { mutableStateOf(existingNote.isImportant) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Заметка") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { isImportant = !isImportant }) {
                        Icon(
                            imageVector = if (isImportant) {
                                Icons.Filled.Star
                            } else {
                                Icons.Outlined.StarBorder
                            },
                            contentDescription = "Важная",
                            tint = if (isImportant) {
                                Color(0xFFFFC107)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Заголовок") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Текст заметки") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                maxLines = Int.MAX_VALUE
            )

            Button(
                onClick = {
                    if (title.isBlank() && content.isBlank()) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Заполните хотя бы одно поле")
                        }
                        return@Button
                    }

                    repository.updateNote(
                        existingNote.copy(
                            title = title,
                            content = content,
                            isImportant = isImportant
                        )
                    )

                    scope.launch {
                        snackbarHostState.showSnackbar("Изменения сохранены")
                    }

                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Сохранить изменения")
            }
        }
    }
}