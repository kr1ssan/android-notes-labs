package com.example.notes.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.notes.data.Note
import java.time.LocalDateTime
import java.time.ZoneId

class NoteReminderScheduler(
    private val context: Context
) {

    fun schedule(note: Note): Boolean {
        val reminderAt = note.reminderAt ?: return false
        if (!note.isImportant) return false

        val triggerTime = try {
            LocalDateTime.parse(reminderAt)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        } catch (e: Exception) {
            return false
        }

        if (triggerTime <= System.currentTimeMillis()) return false

        val intent = Intent(context, NoteReminderReceiver::class.java).apply {
            putExtra("noteId", note.id)
            putExtra("title", note.title.ifBlank { "Важная заметка" })
            putExtra("content", note.content)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            note.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(AlarmManager::class.java)

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )

        return true
    }

    fun cancel(note: Note) {
        val intent = Intent(context, NoteReminderReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            note.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.cancel(pendingIntent)
    }
}