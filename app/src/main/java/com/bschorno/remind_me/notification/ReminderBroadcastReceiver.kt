package com.bschorno.remind_me.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.bschorno.remind_me.RemindMeApplication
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
                val title = intent.getStringExtra(NotificationHelper.EXTRA_TODO_TITLE) ?: "Task Reminder"
                val desc = intent.getStringExtra(NotificationHelper.EXTRA_TODO_DESC) ?: ""
                NotificationHelper.showNotification(context, todoId, title, desc)
            }
            NotificationHelper.ACTION_COMPLETE_TODO -> {
                NotificationHelper.cancelNotification(context, todoId)
                val pendingResult = goAsync()
                val repository = (context.applicationContext as? RemindMeApplication)?.repository
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        repository?.completeToDo(todoId)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
