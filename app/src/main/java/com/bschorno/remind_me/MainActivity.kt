package com.bschorno.remind_me

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.bschorno.remind_me.notification.NotificationHelper
import com.bschorno.remind_me.ui.screens.MainAdaptiveContent
import com.bschorno.remind_me.ui.theme.RemindMeTheme
import com.bschorno.remind_me.ui.viewmodel.ToDoViewModel
import com.bschorno.remind_me.ui.viewmodel.ToDoViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: ToDoViewModel by viewModels {
        val app = application as RemindMeApplication
        ToDoViewModelFactory(app.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Only handle the launch intent on a fresh start; after a config change or
        // process death the selection is already restored and must not be re-applied.
        if (savedInstanceState == null) {
            handleOpenToDoIntent(intent)
        }
        setContent {
            RemindMeTheme {
                MainAdaptiveContent(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleOpenToDoIntent(intent)
    }

    private fun handleOpenToDoIntent(intent: Intent?) {
        if (intent == null) return
        // Relaunching from Recents re-delivers the original intent; don't reopen the task.
        if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return
        val todoId = intent.getLongExtra(NotificationHelper.EXTRA_TODO_ID, -1L)
        if (todoId == -1L) return
        intent.removeExtra(NotificationHelper.EXTRA_TODO_ID)
        viewModel.openToDoFromExternal(todoId)
    }
}
