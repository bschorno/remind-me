package com.bschorno.remind_me.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.bschorno.remind_me.data.model.ToDoItem

object AlarmScheduler {
    private const val TAG = "AlarmScheduler"
    const val ACTION_SHOW_REMINDER = "com.bschorno.remind_me.ACTION_SHOW_REMINDER"

    fun scheduleAlarm(context: Context, item: ToDoItem) {
        val now = System.currentTimeMillis()
        // The snooze time when snoozed past the due date, otherwise the due date; for an
        // overdue task that repeats daily, its next daily repeat.
        val dueDateMillis = item.nextReminderAtMillis(now) ?: return
        if (dueDateMillis <= now || !item.notificationEnabled || item.isCompleted) {
            cancelAlarm(context, item.id)
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_SHOW_REMINDER
            putExtra(NotificationHelper.EXTRA_TODO_ID, item.id)
            putExtra(NotificationHelper.EXTRA_TODO_TITLE, item.title)
            putExtra(NotificationHelper.EXTRA_TODO_DESC, item.description)
            item.dueDateMillis?.let { putExtra(NotificationHelper.EXTRA_DUE_MILLIS, it) }
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            item.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        dueDateMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        dueDateMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    dueDateMillis,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Permission denied for exact alarm, falling back to non-exact alarm", e)
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                dueDateMillis,
                pendingIntent
            )
        }
    }

    fun cancelAlarm(context: Context, todoId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_SHOW_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            todoId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
