package com.example.notes.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.notes.ui.NoteDetailScreen
import com.example.notes.ui.NoteListScreen

object Routes {
    const val NOTE_LIST = "note_list"
    const val NOTE_DETAIL = "note_detail/{noteId}"
    fun noteDetail(noteId: String) = "note_detail/$noteId"
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startNoteId: String? = null
) {
    NavHost(
        navController = navController,
        startDestination = Routes.NOTE_LIST
    ) {
        composable(Routes.NOTE_LIST) {
            NoteListScreen(
                onNoteClick = { noteId ->
                    navController.navigate(Routes.noteDetail(noteId))
                }
            )
        }

        composable(
            route = Routes.NOTE_DETAIL,
            arguments = listOf(navArgument("noteId") { type = NavType.StringType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")

            NoteDetailScreen(
                noteId = noteId,
                onBack = { navController.popBackStack() }
            )
        }
    }

    LaunchedEffect(startNoteId) {
        if (startNoteId != null) {
            navController.navigate(Routes.noteDetail(startNoteId))
        }
    }
}