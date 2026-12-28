package com.bschorno.remind_me.ui.components

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bschorno.remind_me.ui.theme.PersonalStyle
import com.bschorno.remind_me.ui.theme.PsType
import com.bschorno.remind_me.ui.theme.Radius
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.bschorno.remind_me.R
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

fun hasExactAlarmPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        alarmManager?.canScheduleExactAlarms() ?: true
    } else {
        true
    }
}

fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        try {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            val fallbackIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(fallbackIntent)
        }
    }
}

@Composable
fun NotificationPermissionBanner(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasPermission by remember { mutableStateOf(hasNotificationPermission(context)) }
    var dismissed by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
    }

    val showBanner = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission && !dismissed

    AnimatedVisibility(
        visible = showBanner,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        PsAlert(
            title = stringResource(R.string.permission_notifications_title),
            text = stringResource(R.string.permission_notifications_body),
            icon = R.drawable.ic_lucide_bell_off,
            tone = PsTone.Warning,
            onDismiss = { dismissed = true },
            dismissLabel = stringResource(R.string.action_dismiss_banner),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        ) {
            PsButton(
                text = stringResource(R.string.permission_notifications_enable),
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                variant = PsButtonVariant.Secondary,
                size = PsButtonSize.Small
            )
        }
    }
}

@Composable
fun ExactAlarmPermissionBanner(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasAlarmPermission by remember { mutableStateOf(hasExactAlarmPermission(context)) }
    var dismissed by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasAlarmPermission = hasExactAlarmPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val showBanner = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !hasAlarmPermission && !dismissed

    AnimatedVisibility(
        visible = showBanner,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        PsAlert(
            title = stringResource(R.string.permission_exact_alarm_title),
            text = stringResource(R.string.permission_exact_alarm_body),
            icon = R.drawable.ic_lucide_alarm_clock_off,
            tone = PsTone.Info,
            onDismiss = { dismissed = true },
            dismissLabel = stringResource(R.string.action_dismiss_banner),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        ) {
            PsButton(
                text = stringResource(R.string.permission_exact_alarm_fix),
                onClick = { openExactAlarmSettings(context) },
                variant = PsButtonVariant.Secondary,
                size = PsButtonSize.Small
            )
        }
    }
}

@Composable
fun ExactAlarmPermissionDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val c = PersonalStyle.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = Radius.xl,
        containerColor = c.surface1,
        icon = { PsIcon(R.drawable.ic_lucide_bell_ring, contentDescription = null, size = 24.dp, tint = c.ink) },
        title = {
            Text(
                text = stringResource(R.string.permission_exact_dialog_title),
                style = PsType.title3,
                color = c.ink
            )
        },
        text = {
            Text(
                text = stringResource(R.string.permission_exact_dialog_body),
                style = PsType.body,
                color = c.inkMuted
            )
        },
        confirmButton = {
            PsButton(
                text = stringResource(R.string.permission_open_settings),
                onClick = {
                    openExactAlarmSettings(context)
                    onDismiss()
                }
            )
        },
        dismissButton = {
            PsButton(
                text = stringResource(R.string.permission_later),
                onClick = onDismiss,
                variant = PsButtonVariant.Ghost
            )
        }
    )
}
