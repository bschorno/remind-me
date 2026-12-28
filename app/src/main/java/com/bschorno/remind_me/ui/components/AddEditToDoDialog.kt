package com.bschorno.remind_me.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.bschorno.remind_me.R
import com.bschorno.remind_me.data.model.Priority
import com.bschorno.remind_me.data.model.RecurrenceInterval
import com.bschorno.remind_me.data.model.ToDoIcon
import com.bschorno.remind_me.data.model.ToDoItem
import com.bschorno.remind_me.ui.formatDateTime
import com.bschorno.remind_me.ui.recurrenceUnitLabel
import com.bschorno.remind_me.ui.theme.PersonalStyle
import com.bschorno.remind_me.ui.theme.PsType
import com.bschorno.remind_me.ui.theme.Radius
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditToDoDialog(
    editingToDo: ToDoItem?,
    existingCategories: List<String>,
    onSave: (ToDoItem) -> Unit,
    onDismiss: () -> Unit
) {
    val c = PersonalStyle.colors
    var title by remember { mutableStateOf(editingToDo?.title ?: "") }
    var description by remember { mutableStateOf(editingToDo?.description ?: "") }
    // Categories are stored as the text the user sees, so these are only suggestions.
    val generalCategory = stringResource(R.string.category_general)
    var category by remember { mutableStateOf(editingToDo?.category ?: generalCategory) }
    var priority by remember { mutableStateOf(editingToDo?.priority ?: Priority.MEDIUM) }
    var icon by remember { mutableStateOf(editingToDo?.icon ?: ToDoIcon.CHECK) }
    var recurrenceInterval by remember { mutableStateOf(editingToDo?.recurrenceInterval ?: RecurrenceInterval.NONE) }
    var recurrenceEvery by remember { mutableIntStateOf(editingToDo?.recurrenceEvery ?: 1) }
    var dueDateMillis by remember { mutableStateOf<Long?>(editingToDo?.dueDateMillis) }
    var notificationEnabled by remember { mutableStateOf(editingToDo?.notificationEnabled ?: true) }
    var repeatReminderDaily by remember { mutableStateOf(editingToDo?.repeatReminderDaily ?: false) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var tempDateMillis by remember { mutableLongStateOf(0L) }

    var titleError by remember { mutableStateOf(false) }

    val context = LocalContext.current
    var showExactAlarmDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val suggestedCategories = listOf(
        generalCategory,
        stringResource(R.string.category_work),
        stringResource(R.string.category_personal),
        stringResource(R.string.category_shopping),
        stringResource(R.string.category_health)
    )
    val defaultCategories = remember(existingCategories, suggestedCategories) {
        (suggestedCategories + existingCategories)
            .distinct()
            .take(6)
    }


    BasicAlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .widthIn(max = 680.dp)
            .padding(vertical = 16.dp)
    ) {
        Surface(
            shape = Radius.xl,
            color = c.surface1,
            contentColor = c.ink,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Text(
                    text = stringResource(if (editingToDo == null) R.string.edit_title_new else R.string.edit_title_edit),
                    style = PsType.title3,
                    color = c.ink
                )

                Spacer(Modifier.height(24.dp))

                PsTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) titleError = false
                    },
                    label = stringResource(R.string.edit_task_title),
                    error = if (titleError) stringResource(R.string.edit_title_error) else null,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))

                PsTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = stringResource(R.string.edit_description),
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))

                FieldLabel(stringResource(R.string.edit_priority))
                PsSegmentedControl(
                    options = Priority.entries.map { stringResource(it.labelRes) },
                    selectedIndex = priority.ordinal,
                    onSelect = { priority = Priority.entries[it] },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))

                PsTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = stringResource(R.string.edit_category),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    defaultCategories.forEach { catName ->
                        PsChip(
                            label = catName,
                            selected = catName.equals(category, ignoreCase = true),
                            onClick = { category = catName }
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                FieldLabel(stringResource(R.string.edit_icon))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ToDoIcon.entries.forEach { iconItem ->
                        val isSelected = iconItem == icon
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .background(if (isSelected) c.accentSoft else c.surface1, Radius.md)
                                .border(1.dp, if (isSelected) c.accent else c.line, Radius.md)
                                .clickable(role = Role.RadioButton) { icon = iconItem }
                        ) {
                            ToDoIconImage(
                                icon = iconItem,
                                contentDescription = stringResource(iconItem.labelRes),
                                size = 20.dp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Due date and time
                FieldLabel(stringResource(R.string.edit_due_date_time))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, c.lineStrong, Radius.md)
                        .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp)
                ) {
                    PsIcon(R.drawable.ic_lucide_calendar, contentDescription = null, tint = c.inkMuted)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = dueDateMillis?.let { formatDateTime(R.string.date_time_pattern_weekday, it) }
                            ?: stringResource(R.string.no_due_date_set),
                        style = if (dueDateMillis != null) PsType.data else PsType.body,
                        color = if (dueDateMillis != null) c.ink else c.inkMuted,
                        modifier = Modifier.weight(1f)
                    )
                    if (dueDateMillis != null) {
                        PsIconButton(
                            icon = R.drawable.ic_lucide_x,
                            contentDescription = stringResource(R.string.edit_clear_due_date),
                            onClick = { dueDateMillis = null },
                            tint = c.inkMuted
                        )
                    }
                    PsButton(
                        text = stringResource(if (dueDateMillis == null) R.string.edit_set_due else R.string.edit_change_due),
                        onClick = { showDatePicker = true },
                        variant = PsButtonVariant.Secondary,
                        size = PsButtonSize.Small
                    )
                }
                val dueDateInPast = isNewDueDateInPast(dueDateMillis, editingToDo?.dueDateMillis, System.currentTimeMillis())
                if (dueDateInPast) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PsIcon(R.drawable.ic_lucide_circle_alert, contentDescription = null, size = 16.dp, tint = c.danger)
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.edit_due_in_past), style = PsType.small, color = c.danger)
                    }
                }

                Spacer(Modifier.height(24.dp))

                FieldLabel(stringResource(R.string.edit_repeat))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    RecurrenceInterval.entries.forEach { interval ->
                        PsChip(
                            label = stringResource(interval.labelRes),
                            selected = interval == recurrenceInterval,
                            onClick = { recurrenceInterval = interval },
                            icon = if (interval != RecurrenceInterval.NONE) R.drawable.ic_lucide_repeat else null
                        )
                    }
                }

                // Custom period: "Every [- N +] days". The chips above pick the unit.
                if (recurrenceInterval != RecurrenceInterval.NONE) {
                    Spacer(Modifier.height(12.dp))
                    RecurrenceEveryStepper(
                        interval = recurrenceInterval,
                        every = recurrenceEvery,
                        onEveryChange = { recurrenceEvery = it }
                    )
                }

                Spacer(Modifier.height(24.dp))
                PsDivider()
                Spacer(Modifier.height(16.dp))

                // Reminder switch: applies to the task being edited
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PsIcon(R.drawable.ic_lucide_bell, contentDescription = null, tint = c.inkMuted)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.edit_reminder), style = PsType.label, color = c.ink)
                        Text(stringResource(R.string.edit_reminder_hint), style = PsType.small, color = c.inkMuted)
                    }
                    Spacer(Modifier.width(12.dp))
                    PsSwitch(
                        checked = notificationEnabled,
                        onCheckedChange = { checked ->
                            notificationEnabled = checked
                            if (checked) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission(context)) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !hasExactAlarmPermission(context)) {
                                    showExactAlarmDialog = true
                                }
                            }
                        }
                    )
                }

                // Daily repeat of the reminder: only meaningful while reminders are on. The
                // value is kept when reminders are switched off, so turning them back on
                // restores it.
                if (notificationEnabled) {
                    Spacer(Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PsIcon(R.drawable.ic_lucide_bell_ring, contentDescription = null, tint = c.inkMuted)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.edit_repeat_daily), style = PsType.label, color = c.ink)
                            Text(stringResource(R.string.edit_repeat_daily_hint), style = PsType.small, color = c.inkMuted)
                        }
                        Spacer(Modifier.width(12.dp))
                        PsSwitch(
                            checked = repeatReminderDaily,
                            onCheckedChange = { repeatReminderDaily = it }
                        )
                    }
                }

                Spacer(Modifier.height(32.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PsButton(
                        text = stringResource(R.string.action_cancel),
                        onClick = onDismiss,
                        variant = PsButtonVariant.Ghost
                    )
                    PsButton(
                        text = stringResource(if (editingToDo == null) R.string.edit_create else R.string.edit_save),
                        onClick = {
                            if (title.isBlank()) {
                                titleError = true
                                return@PsButton
                            }
                            // Re-checked at click time: the picked time may have passed while
                            // the dialog was open. The inline error above explains why.
                            if (isNewDueDateInPast(dueDateMillis, editingToDo?.dueDateMillis, System.currentTimeMillis())) {
                                return@PsButton
                            }
                            val newItem = ToDoItem(
                                id = editingToDo?.id ?: 0L,
                                title = title.trim(),
                                description = description.trim(),
                                category = category.trim().ifBlank { generalCategory },
                                priority = priority,
                                icon = icon,
                                recurrenceInterval = recurrenceInterval,
                                dueDateMillis = dueDateMillis,
                                recurrenceEvery = if (recurrenceInterval == RecurrenceInterval.NONE) 1 else recurrenceEvery,
                                // Keep an active snooze unless a new due date replaces it.
                                snoozedUntilMillis = editingToDo?.snoozedUntilMillis
                                    ?.takeIf { dueDateMillis == editingToDo?.dueDateMillis },
                                notificationEnabled = notificationEnabled,
                                repeatReminderDaily = repeatReminderDaily,
                                isCompleted = editingToDo?.isCompleted ?: false,
                                completedAtMillis = editingToDo?.completedAtMillis,
                                createdAtMillis = editingToDo?.createdAtMillis ?: System.currentTimeMillis()
                            )
                            onSave(newItem)
                        }
                    )
                }
            }
        }
    }

    // Pickers logic
    if (showDatePicker) {
        TaskDatePickerDialog(
            initialDateMillis = dueDateMillis,
            onDateSelected = { selectedDate ->
                tempDateMillis = selectedDate
                showDatePicker = false
                showTimePicker = true
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showTimePicker) {
        val cal = Calendar.getInstance()
        if (dueDateMillis != null) {
            cal.timeInMillis = dueDateMillis!!
        } else {
            cal.set(Calendar.HOUR_OF_DAY, 9)
            cal.set(Calendar.MINUTE, 0)
        }

        TaskTimePickerDialog(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            onTimeSelected = { hour, minute ->
                val combined = combineDateAndTime(tempDateMillis, hour, minute)
                dueDateMillis = combined
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }

    if (showExactAlarmDialog) {
        ExactAlarmPermissionDialog(
            onDismiss = { showExactAlarmDialog = false }
        )
    }
}


/** A field label 8dp above its control. */
@Composable
private fun FieldLabel(text: String) {
    Text(text, style = PsType.label, color = PersonalStyle.colors.ink)
    Spacer(Modifier.height(8.dp))
}

private const val MAX_RECURRENCE_EVERY = 365

/** "Every [-] 2 [+] days": how many [interval] units a task repeats after. */
@Composable
private fun RecurrenceEveryStepper(
    interval: RecurrenceInterval,
    every: Int,
    onEveryChange: (Int) -> Unit
) {
    val c = PersonalStyle.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.edit_repeat_every),
            style = PsType.body,
            color = c.ink
        )
        Spacer(Modifier.width(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.border(1.dp, c.lineStrong, Radius.md)
        ) {
            PsIconButton(
                icon = R.drawable.ic_lucide_minus,
                contentDescription = stringResource(R.string.edit_repeat_decrease),
                onClick = { onEveryChange(every - 1) },
                enabled = every > 1
            )
            Text(
                text = every.toString(),
                style = PsType.data,
                color = c.ink,
                modifier = Modifier.widthIn(min = 32.dp),
                textAlign = TextAlign.Center
            )
            PsIconButton(
                icon = R.drawable.ic_lucide_plus,
                contentDescription = stringResource(R.string.edit_repeat_increase),
                onClick = { onEveryChange(every + 1) },
                enabled = every < MAX_RECURRENCE_EVERY
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = recurrenceUnitLabel(interval, every),
            style = PsType.body,
            color = c.ink
        )
    }
}
