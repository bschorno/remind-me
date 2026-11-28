package com.bschorno.remind_me.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.bschorno.remind_me.R
import com.bschorno.remind_me.ui.formatDateTime
import com.bschorno.remind_me.ui.recurrenceUnitLabel
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.os.Build
import com.bschorno.remind_me.data.model.Priority
import com.bschorno.remind_me.data.model.RecurrenceInterval
import com.bschorno.remind_me.data.model.ToDoIcon
import com.bschorno.remind_me.data.model.ToDoItem
import com.bschorno.remind_me.ui.components.ExactAlarmPermissionDialog
import com.bschorno.remind_me.ui.components.hasExactAlarmPermission
import com.bschorno.remind_me.ui.components.hasNotificationPermission
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditToDoDialog(
    editingToDo: ToDoItem?,
    existingCategories: List<String>,
    onSave: (ToDoItem) -> Unit,
    onDismiss: () -> Unit
) {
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
            .padding(vertical = 16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = AlertDialogDefaults.TonalElevation
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Text(
                    text = stringResource(if (editingToDo == null) R.string.edit_title_new else R.string.edit_title_edit),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) titleError = false
                    },
                    label = { Text(stringResource(R.string.edit_task_title)) },
                    isError = titleError,
                    supportingText = if (titleError) {
                        { Text(stringResource(R.string.edit_title_error)) }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Description Input
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.edit_description)) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Priority Selection
                Text(
                    text = stringResource(R.string.edit_priority),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Priority.entries.forEach { p ->
                        val selected = p == priority
                        val color = when (p) {
                            Priority.LOW -> MaterialTheme.colorScheme.primary
                            Priority.MEDIUM -> MaterialTheme.colorScheme.tertiary
                            Priority.HIGH -> MaterialTheme.colorScheme.error
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { priority = p },
                            label = { Text(stringResource(p.labelRes), fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = color.copy(alpha = 0.2f),
                                selectedLabelColor = color
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Category Selection
                Text(
                    text = stringResource(R.string.edit_category),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(stringResource(R.string.edit_category_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    defaultCategories.forEach { catName ->
                        FilterChip(
                            selected = catName.equals(category, ignoreCase = true),
                            onClick = { category = catName },
                            label = { Text(catName) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Icon Selector
                Text(
                    text = stringResource(R.string.edit_icon),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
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
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { icon = iconItem }
                        ) {
                            ToDoIconImage(
                                icon = iconItem,
                                contentDescription = stringResource(iconItem.labelRes),
                                modifier = Modifier
                                    .size(24.dp)
                                    .then(
                                        if (isSelected) Modifier
                                        else Modifier
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Due Date & Time Card
                Text(
                    text = stringResource(R.string.edit_due_date_time),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                val dateStr = dueDateMillis?.let {
                                    formatDateTime(R.string.date_time_pattern_weekday, it)
                                } ?: stringResource(R.string.no_due_date_set)
                                Text(
                                    text = dateStr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (dueDateMillis != null) FontWeight.SemiBold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val dueDateInPast = isNewDueDateInPast(
                                    dueDateMillis, editingToDo?.dueDateMillis, System.currentTimeMillis()
                                )
                                if (dueDateInPast) {
                                    Text(
                                        text = stringResource(R.string.edit_due_in_past),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (dueDateMillis != null) {
                                IconButton(onClick = { dueDateMillis = null }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Clear,
                                        contentDescription = stringResource(R.string.edit_clear_due_date)
                                    )
                                }
                            }
                            Button(
                                onClick = { showDatePicker = true },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(stringResource(if (dueDateMillis == null) R.string.edit_set_due else R.string.edit_change_due))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Recurrence Selector
                Text(
                    text = stringResource(R.string.edit_repeat),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    RecurrenceInterval.entries.forEach { interval ->
                        FilterChip(
                            selected = interval == recurrenceInterval,
                            onClick = { recurrenceInterval = interval },
                            leadingIcon = if (interval != RecurrenceInterval.NONE) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Repeat,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            label = { Text(stringResource(interval.labelRes)) }
                        )
                    }
                }

                // Custom period: "Every [- N +] days". The chips above pick the unit.
                if (recurrenceInterval != RecurrenceInterval.NONE) {
                    Spacer(modifier = Modifier.height(8.dp))
                    RecurrenceEveryStepper(
                        interval = recurrenceInterval,
                        every = recurrenceEvery,
                        onEveryChange = { recurrenceEvery = it }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Notification Switch
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.edit_reminder),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = stringResource(R.string.edit_reminder_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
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
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.action_cancel))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                titleError = true
                                return@Button
                            }
                            // Re-checked at click time: the picked time may have passed while
                            // the dialog was open. The inline error above explains why.
                            if (isNewDueDateInPast(dueDateMillis, editingToDo?.dueDateMillis, System.currentTimeMillis())) {
                                return@Button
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
                                isCompleted = editingToDo?.isCompleted ?: false,
                                completedAtMillis = editingToDo?.completedAtMillis,
                                createdAtMillis = editingToDo?.createdAtMillis ?: System.currentTimeMillis()
                            )
                            onSave(newItem)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(if (editingToDo == null) R.string.edit_create else R.string.edit_save))
                    }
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

private const val MAX_RECURRENCE_EVERY = 365

/** "Every [-] 2 [+] days": how many [interval] units a task repeats after. */
@Composable
private fun RecurrenceEveryStepper(
    interval: RecurrenceInterval,
    every: Int,
    onEveryChange: (Int) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.edit_repeat_every),
            style = MaterialTheme.typography.bodyMedium
        )
        IconButton(
            onClick = { onEveryChange(every - 1) },
            enabled = every > 1
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = stringResource(R.string.edit_repeat_decrease)
            )
        }
        Text(
            text = every.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        IconButton(
            onClick = { onEveryChange(every + 1) },
            enabled = every < MAX_RECURRENCE_EVERY
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.edit_repeat_increase)
            )
        }
        Text(
            text = recurrenceUnitLabel(interval, every),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
