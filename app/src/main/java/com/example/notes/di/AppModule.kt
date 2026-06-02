package com.example.notes.di

import com.example.notes.data.NotesDatabase
import com.example.notes.data.NoteRepository
import com.example.notes.notifications.NoteReminderScheduler
import com.example.notes.ui.NoteViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single { NotesDatabase.create(androidContext()) }

    single { get<NotesDatabase>().noteDao() }

    single { NoteRepository(get()) }

    single { NoteReminderScheduler(androidContext()) }

    viewModel { NoteViewModel(get(), get()) }
}