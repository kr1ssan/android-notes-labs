package com.example.notes.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.notes.data.NoteRepository
import com.example.notes.ui.NoteDetailScreen
import com.example.notes.ui.NoteListScreen

object Routes {
    const val NOTE_LIST = "note_list"
    const val NOTE_DETAIL = "note_detail/{noteId}"

    fun noteDetail(noteId: String): String {
        return "note_detail/$noteId"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    repository: NoteRepository
) {
    NavHost(
        navController = navController,
        startDestination = Routes.NOTE_LIST
    ) {
        composable(Routes.NOTE_LIST) {
            NoteListScreen(
                repository = repository,
                onNoteClick = { noteId ->
                    navController.navigate(Routes.noteDetail(noteId))
                }
            )
        }

        composable(
            route = Routes.NOTE_DETAIL,
            arguments = listOf(
                navArgument("noteId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")

            NoteDetailScreen(
                repository = repository,
                noteId = noteId,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}