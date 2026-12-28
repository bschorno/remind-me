package com.bschorno.remind_me.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.bschorno.remind_me.MainActivity
import com.bschorno.remind_me.R

object NotificationHelper {
    const val CHANNEL_ID = "remind_me_channel"
    const val EXTRA_TODO_ID = "extra_todo_id"
    const val EXTRA_TODO_TITLE = "extra_todo_title"
    const val EXTRA_TODO_DESC = "extra_todo_desc"
    const val EXTRA_DUE_MILLIS = "extra_due_millis"
    const val ACTION_COMPLETE_TODO = "com.bschorno.remind_me.ACTION_COMPLETE_TODO"
    const val ACTION_SNOOZE_TODO = "com.bschorno.remind_me.ACTION_SNOOZE_TODO"
    const val SNOOZE_DURATION_MILLIS = 15 * 60 * 1000L

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, context.getString(R.string.notification_channel_name), importance).apply {
                description = context.getString(R.string.notification_channel_description)
                enableVibration(true)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showNotification(
        context: Context,
        todoId: Long,
        title: String,
        description: String,
        isOverdue: Boolean = false
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        createNotificationChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            // SINGLE_TOP: reuse a running MainActivity (delivered via onNewIntent) instead of
            // destroying and recreating it, which CLEAR_TOP alone would do.
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_TODO_ID, todoId)
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            todoId.toInt(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val completeIntent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_COMPLETE_TODO
            putExtra(EXTRA_TODO_ID, todoId)
        }
        val completePendingIntent = PendingIntent.getBroadcast(
            context,
            (todoId + 10000).toInt(),
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Distinct from the complete PendingIntent through its action (PendingIntents match on
        // action + component + data, not extras), so the same request code is fine.
        val snoozeIntent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_SNOOZE_TODO
            putExtra(EXTRA_TODO_ID, todoId)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            todoId.toInt(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(ContextCompat.getColor(context, R.color.notification_accent))
            .setContentTitle(title)
            .setContentText(
                when {
                    description.isNotBlank() -> description
                    isOverdue -> context.getString(R.string.notification_overdue)
                    else -> context.getString(R.string.notification_due_now)
                }
            )
            .setStyle(NotificationCompat.BigTextStyle().bigText(if (description.isNotBlank()) description else title))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent)
            .addAction(
                R.drawable.ic_notification_check,
                context.getString(R.string.notification_action_complete),
                completePendingIntent
            )
            .addAction(
                R.drawable.ic_notification_snooze,
                context.getString(R.string.notification_action_snooze, (SNOOZE_DURATION_MILLIS / 60_000).toInt()),
                snoozePendingIntent
            )
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        notificationManager.notify(todoId.toInt(), notification)
    }

    fun isNotificationActive(context: Context, todoId: Long): Boolean {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        return notificationManager.activeNotifications.any { it.id == todoId.toInt() }
    }

    fun cancelNotification(context: Context, todoId: Long) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        notificationManager.cancel(todoId.toInt())
    }
}
