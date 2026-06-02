package com.example.notes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.notes.data.NoteRepository
import com.example.notes.navigation.NavGraph
import com.example.notes.ui.theme.NotesTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val repository = NoteRepository(applicationContext)

        setContent {
            NotesTheme {
                val navController = rememberNavController()

                NavGraph(
                    navController = navController,
                    repository = repository
                )
            }
        }
    }
}