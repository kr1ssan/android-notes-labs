package com.example.notes

import android.app.Application
import com.example.notes.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import com.example.notes.notifications.NotificationHelper

class NotesApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        NotificationHelper.createNotificationChannel(this)

        startKoin {
            androidContext(this@NotesApplication)
            modules(appModule)
        }
    }
}