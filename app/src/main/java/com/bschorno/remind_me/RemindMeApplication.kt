package com.bschorno.remind_me

import android.app.Application
import com.bschorno.remind_me.data.local.AppDatabase
import com.bschorno.remind_me.data.repository.ToDoRepository
import com.bschorno.remind_me.data.repository.ToDoRepositoryImpl
import com.bschorno.remind_me.notification.NotificationHelper

class RemindMeApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: ToDoRepository by lazy {
        ToDoRepositoryImpl(database.toDoDao(), applicationContext)
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
    }
}
