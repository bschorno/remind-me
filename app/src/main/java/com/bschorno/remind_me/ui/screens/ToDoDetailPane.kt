package com.bschorno.remind_me.ui.screens

import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bschorno.remind_me.R
import com.bschorno.remind_me.data.model.RecurrenceInterval
import com.bschorno.remind_me.data.model.ToDoItem
import com.bschorno.remind_me.ui.components.PsBadge
import com.bschorno.remind_me.ui.components.PsButton
import com.bschorno.remind_me.ui.components.PsButtonSize
import com.bschorno.remind_me.ui.components.PsButtonVariant
import com.bschorno.remind_me.ui.components.PsCard
import com.bschorno.remind_me.ui.components.PsDivider
import com.bschorno.remind_me.ui.components.PsIcon
import com.bschorno.remind_me.ui.components.PsIconButton
import com.bschorno.remind_me.ui.components.PsIconTile
import com.bschorno.remind_me.ui.components.PsOverline
import com.bschorno.remind_me.ui.components.PsTone
import com.bschorno.remind_me.ui.components.drawableRes
import com.bschorno.remind_me.ui.components.tone
import com.bschorno.remind_me.ui.formatDateTime
import com.bschorno.remind_me.ui.recurrenceLabel
import com.bschorno.remind_me.ui.theme.PersonalStyle
import com.bschorno.remind_me.ui.theme.PsType
import com.bschorno.remind_me.ui.theme.Radius

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ToDoDetailPane(
    item: ToDoItem?,
    onBack: () -> Unit,
    onEdit: (ToDoItem) -> Unit,
    onDelete: (Long) -> Unit,
    onToggleComplete: (ToDoItem) -> Unit,
    isSinglePane: Boolean,
    modifier: Modifier = Modifier
) {
    val c = PersonalStyle.colors
    val context = LocalContext.current
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    if (item == null) {
        // Placeholder when no task is selected in two-pane mode
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 480.dp)
            ) {
                PsIcon(R.drawable.ic_lucide_clipboard_list, contentDescription = null, size = 24.dp, tint = c.inkMuted)
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.detail_empty_title),
                    style = PsType.title2,
                    color = c.ink
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.detail_empty_body),
                    style = PsType.body,
                    color = c.inkMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    val now = System.currentTimeMillis()
    val isOverdue = !item.isCompleted && item.dueDateMillis != null && item.dueDateMillis < now
    val isRecurring = item.recurrenceInterval != RecurrenceInterval.NONE

    Scaffold(
        containerColor = c.surface0,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title), style = PsType.title3) },
                navigationIcon = {
                    if (isSinglePane) {
                        PsIconButton(
                            icon = R.drawable.ic_lucide_arrow_left,
                            contentDescription = stringResource(R.string.action_back),
                            onClick = onBack
                        )
                    }
                },
                actions = {
                    // Strings are resolved during composition (not in onClick) so they follow
                    // configuration changes such as a language switch.
                    val shareChooserTitle = stringResource(R.string.detail_share)
                    val shareSubject = stringResource(R.string.detail_share_subject, item.title)
                    val shareDue = item.dueDateMillis?.let {
                        stringResource(
                            R.string.detail_share_due,
                            formatDateTime(R.string.date_time_pattern_medium, it)
                        )
                    } ?: ""
                    PsIconButton(
                        icon = R.drawable.ic_lucide_share_2,
                        contentDescription = stringResource(R.string.detail_share),
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, shareSubject)
                                putExtra(Intent.EXTRA_TEXT, "${item.title}$shareDue\n\n${item.description}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, shareChooserTitle))
                        }
                    )
                    PsIconButton(
                        icon = R.drawable.ic_lucide_pencil,
                        contentDescription = stringResource(R.string.detail_edit),
                        onClick = { onEdit(item) }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = c.surface0,
                    scrolledContainerColor = c.surface0,
                    titleContentColor = c.ink,
                    navigationIconContentColor = c.ink,
                    actionIconContentColor = c.ink
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp)
        ) {
            // Header card: icon, title and status badges
            PsCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    PsIconTile(
                        icon = item.icon.drawableRes(),
                        contentDescription = stringResource(item.icon.labelRes),
                        tileSize = 48.dp,
                        iconSize = 24.dp
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = item.title, style = PsType.title2, color = c.ink)
                        Spacer(Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (item.isCompleted) {
                                PsBadge(
                                    text = stringResource(R.string.filter_completed),
                                    tone = PsTone.Success,
                                    icon = R.drawable.ic_lucide_circle_check
                                )
                            }
                            PsBadge(
                                text = stringResource(R.string.priority_label, stringResource(item.priority.labelRes)),
                                tone = item.priority.tone()
                            )
                            PsBadge(text = item.category)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // The main action
            PsButton(
                text = when {
                    item.isCompleted -> stringResource(R.string.detail_reopen)
                    isRecurring -> stringResource(R.string.detail_complete_recurring)
                    else -> stringResource(R.string.detail_mark_complete)
                },
                onClick = { onToggleComplete(item) },
                variant = if (item.isCompleted) PsButtonVariant.Secondary else PsButtonVariant.Primary,
                size = PsButtonSize.Large,
                icon = if (item.isCompleted) R.drawable.ic_lucide_rotate_ccw else R.drawable.ic_lucide_circle_check,
                modifier = Modifier.fillMaxWidth()
            )

            if (!item.isCompleted && isRecurring) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        R.string.detail_recurring_hint,
                        recurrenceLabel(item.recurrenceInterval, item.recurrenceEvery)
                    ),
                    style = PsType.small,
                    color = c.inkMuted
                )
            }

            Spacer(Modifier.height(32.dp))

            // Schedule
            PsOverline(stringResource(R.string.detail_schedule_header))
            Spacer(Modifier.height(8.dp))
            PsCard(modifier = Modifier.fillMaxWidth()) {
                val dueText = item.dueDateMillis?.let { formatDateTime(R.string.date_time_pattern_full, it) }
                DetailRow(
                    icon = if (isOverdue) R.drawable.ic_lucide_circle_alert else R.drawable.ic_lucide_calendar,
                    iconTint = if (isOverdue) c.danger else c.inkMuted,
                    label = stringResource(R.string.detail_due_date),
                    value = dueText ?: stringResource(R.string.no_due_date_set),
                    valueStyle = if (dueText != null) PsType.data else PsType.body,
                    valueColor = if (isOverdue) c.danger else c.ink,
                    trailing = if (isOverdue) {
                        { PsBadge(stringResource(R.string.notification_overdue), tone = PsTone.Danger) }
                    } else null
                )
                PsDivider()
                DetailRow(
                    icon = R.drawable.ic_lucide_repeat,
                    label = stringResource(R.string.detail_recurrence),
                    value = recurrenceLabel(item.recurrenceInterval, item.recurrenceEvery)
                )
                PsDivider()
                DetailRow(
                    icon = if (item.notificationEnabled) R.drawable.ic_lucide_bell else R.drawable.ic_lucide_bell_off,
                    label = stringResource(R.string.detail_notification),
                    value = stringResource(
                        when {
                            !item.notificationEnabled -> R.string.detail_notification_disabled
                            item.repeatReminderDaily -> R.string.detail_notification_daily
                            else -> R.string.detail_notification_enabled
                        }
                    )
                )
            }

            Spacer(Modifier.height(32.dp))

            // Description
            PsOverline(stringResource(R.string.detail_description))
            Spacer(Modifier.height(8.dp))
            PsCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = item.description.ifBlank { stringResource(R.string.detail_no_description) },
                    style = PsType.body,
                    color = if (item.description.isNotBlank()) c.ink else c.inkMuted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // Timestamps
            PsOverline(
                stringResource(
                    R.string.detail_created,
                    formatDateTime(R.string.date_time_pattern_medium, item.createdAtMillis)
                )
            )
            if (item.completedAtMillis != null) {
                Spacer(Modifier.height(4.dp))
                PsOverline(
                    stringResource(
                        R.string.detail_completed,
                        formatDateTime(R.string.date_time_pattern_medium, item.completedAtMillis)
                    )
                )
            }

            Spacer(Modifier.height(32.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PsButton(
                    text = stringResource(R.string.detail_edit),
                    onClick = { onEdit(item) },
                    variant = PsButtonVariant.Secondary,
                    icon = R.drawable.ic_lucide_pencil,
                    modifier = Modifier.weight(1f)
                )
                PsButton(
                    text = stringResource(R.string.detail_delete),
                    onClick = { showDeleteConfirmDialog = true },
                    variant = PsButtonVariant.DangerQuiet,
                    icon = R.drawable.ic_lucide_trash_2,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            shape = Radius.xl,
            containerColor = c.surface1,
            title = { Text(stringResource(R.string.detail_delete_title), style = PsType.title3, color = c.ink) },
            text = {
                Text(
                    stringResource(R.string.detail_delete_confirm, item.title),
                    style = PsType.body,
                    color = c.inkMuted
                )
            },
            confirmButton = {
                PsButton(
                    text = stringResource(R.string.detail_delete),
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDelete(item.id)
                    },
                    variant = PsButtonVariant.Danger
                )
            },
            dismissButton = {
                PsButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = { showDeleteConfirmDialog = false },
                    variant = PsButtonVariant.Ghost
                )
            }
        )
    }
}

/** One labelled value in a card: icon, muted label, value. */
@Composable
private fun DetailRow(
    @DrawableRes icon: Int,
    label: String,
    value: String,
    iconTint: Color = PersonalStyle.colors.inkMuted,
    valueStyle: TextStyle = PsType.body,
    valueColor: Color = PersonalStyle.colors.ink,
    trailing: (@Composable () -> Unit)? = null
) {
    val c = PersonalStyle.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        PsIcon(icon, contentDescription = null, tint = iconTint)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = PsType.small, color = c.inkMuted)
            Spacer(Modifier.height(4.dp))
            Text(value, style = valueStyle, color = valueColor)
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}
