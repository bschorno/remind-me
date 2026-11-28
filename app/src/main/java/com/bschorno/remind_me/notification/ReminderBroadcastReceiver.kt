package com.bschorno.remind_me.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.bschorno.remind_me.R
import com.bschorno.remind_me.RemindMeApplication
import com.bschorno.remind_me.data.repository.ToDoRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val todoId = intent.getLongExtra(NotificationHelper.EXTRA_TODO_ID, -1L)
        if (todoId == -1L) return

        when (action) {
            AlarmScheduler.ACTION_SHOW_REMINDER -> {
                val title = intent.getStringExtra(NotificationHelper.EXTRA_TODO_TITLE) ?: context.getString(R.string.notification_fallback_title)
                val desc = intent.getStringExtra(NotificationHelper.EXTRA_TODO_DESC) ?: ""
                NotificationHelper.showNotification(context, todoId, title, desc)
            }
            NotificationHelper.ACTION_COMPLETE_TODO -> {
                NotificationHelper.cancelNotification(context, todoId)
                runInRepository(context) { it.completeToDo(todoId) }
            }
            NotificationHelper.ACTION_SNOOZE_TODO -> {
                // Dismiss right away so the tap feels instant; the DB write follows.
                NotificationHelper.cancelNotification(context, todoId)
                val until = System.currentTimeMillis() + NotificationHelper.SNOOZE_DURATION_MILLIS
                runInRepository(context) { it.snoozeToDo(todoId, until) }
            }
        }
    }

    private fun runInRepository(context: Context, block: suspend (ToDoRepository) -> Unit) {
        val pendingResult = goAsync()
        val repository = (context.applicationContext as? RemindMeApplication)?.repository
        CoroutineScope(Dispatchers.IO).launch {
            try {
                repository?.let { block(it) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
