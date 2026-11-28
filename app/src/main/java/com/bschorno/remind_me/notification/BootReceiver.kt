package com.bschorno.remind_me.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.bschorno.remind_me.RemindMeApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pendingResult = goAsync()
            val repository = (context.applicationContext as? RemindMeApplication)?.repository
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    repository?.rescheduleAllNotifications(notifyOverdue = true)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
