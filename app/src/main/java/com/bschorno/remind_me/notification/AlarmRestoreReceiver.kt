package com.bschorno.remind_me.notification

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.bschorno.remind_me.RemindMeApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Re-arms reminder alarms after system events that drop them or leave them stale.
 * Reminders are absolute instants: a time zone change doesn't move them, it only changes
 * how they're displayed.
 */
class AlarmRestoreReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val restore = restoreModeFor(intent.action) ?: return
        val pendingResult = goAsync()
        val repository = (context.applicationContext as? RemindMeApplication)?.repository
        CoroutineScope(Dispatchers.IO).launch {
            try {
                repository?.rescheduleAllNotifications(notifyOverdue = restore.notifyOverdue)
            } finally {
                pendingResult.finish()
            }
        }
    }

    enum class RestoreMode(val notifyOverdue: Boolean) {
        /** Alarms were wiped while time passed: also post reminders missed meanwhile. */
        ALARMS_LOST(notifyOverdue = true),

        /**
         * Alarms still exist but may be stale: re-arm future ones only. Overdue ones are
         * delivered by AlarmManager itself (e.g. when the clock jumps past them), so posting
         * them here would alert twice.
         */
        REFRESH(notifyOverdue = false)
    }

    companion object {
        fun restoreModeFor(action: String?): RestoreMode? = when (action) {
            Intent.ACTION_BOOT_COMPLETED -> RestoreMode.ALARMS_LOST
            // Unchanged from before: treated like a reboot in case the update dropped alarms.
            // Notifications still on screen are not re-posted (isNotificationActive).
            Intent.ACTION_MY_PACKAGE_REPLACED -> RestoreMode.ALARMS_LOST
            // Manual clock change: re-arm so nothing depends on how the OEM rebatches alarms.
            Intent.ACTION_TIME_CHANGED -> RestoreMode.REFRESH
            Intent.ACTION_TIMEZONE_CHANGED -> RestoreMode.REFRESH
            // Exact-alarm permission granted: alarms armed before it were inexact
            // (setAndAllowWhileIdle) and can fire minutes late until re-armed as exact.
            // (On revoke the system kills the app; RemindMeApplication re-arms on next start.)
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED -> RestoreMode.REFRESH
            else -> null
        }
    }
}
