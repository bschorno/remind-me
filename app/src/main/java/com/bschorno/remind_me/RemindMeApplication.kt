package com.bschorno.remind_me

import android.app.Application
import android.util.Log
import com.bschorno.remind_me.data.local.AppDatabase
import com.bschorno.remind_me.data.repository.ToDoRepository
import com.bschorno.remind_me.data.repository.ToDoRepositoryImpl
import com.bschorno.remind_me.notification.NotificationHelper
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class RemindMeApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: ToDoRepository by lazy {
        ToDoRepositoryImpl(database.toDoDao(), applicationContext)
    }

    private val appScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, e ->
            Log.e(TAG, "Failed to restore reminder alarms", e)
        }
    )

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        // A force-stop (Settings > Force stop, or some OEM battery savers) silently drops
        // every alarm, and nothing else re-arms them until the next reboot. Re-arm future
        // alarms on every process start; overdue ones are only notified after a reboot.
        appScope.launch {
            repository.rescheduleAllNotifications(notifyOverdue = false)
        }
    }

    private companion object {
        const val TAG = "RemindMeApplication"
    }
}
