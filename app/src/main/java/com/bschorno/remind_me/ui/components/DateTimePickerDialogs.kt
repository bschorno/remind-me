package com.bschorno.remind_me.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.bschorno.remind_me.R
import androidx.compose.ui.unit.dp
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDatePickerDialog(
    initialDateMillis: Long?,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    // DatePicker works in UTC-midnight millis; convert our local timestamps to/from that.
    val todayUtcMidnight = remember { utcMidnightOfLocalDay(System.currentTimeMillis()) }
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = utcMidnightOfLocalDay(initialDateMillis ?: System.currentTimeMillis()),
        selectableDates = object : SelectableDates {
            // Past days can never produce a reminder, so don't offer them.
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= todayUtcMidnight
            override fun isSelectableYear(year: Int) = year >= currentYear
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { onDateSelected(it) }
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.picker_confirm_date))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskTimePickerDialog(
    initialHour: Int = 9,
    initialMinute: Int = 0,
    onTimeSelected: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onTimeSelected(timePickerState.hour, timePickerState.minute)
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.picker_confirm_time))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        title = {
            Text(text = stringResource(R.string.picker_select_time))
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TimePicker(state = timePickerState)
            }
        }
    )
}

/**
 * Combines date selection (UTC millis from DatePicker) and time selection (hour/minute)
 * into local time millis.
 */
fun combineDateAndTime(dateMillis: Long, hour: Int, minute: Int): Long {
    val calendar = Calendar.getInstance()

    // DatePicker returns UTC millis for start of day, so read the date fields in UTC.
    // Reading them in local time shifts the date back a day west of UTC.
    val dateCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = dateMillis
    }

    calendar.set(Calendar.YEAR, dateCal.get(Calendar.YEAR))
    calendar.set(Calendar.MONTH, dateCal.get(Calendar.MONTH))
    calendar.set(Calendar.DAY_OF_MONTH, dateCal.get(Calendar.DAY_OF_MONTH))
    calendar.set(Calendar.HOUR_OF_DAY, hour)
    calendar.set(Calendar.MINUTE, minute)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)

    return calendar.timeInMillis
}

/**
 * The inverse direction: UTC midnight of the local calendar day containing [localMillis],
 * which is what DatePicker expects for its selection.
 */
fun utcMidnightOfLocalDay(localMillis: Long): Long {
    val local = Calendar.getInstance().apply { timeInMillis = localMillis }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

/**
 * True when the user picked a due time that has already passed. Such a reminder could
 * never fire. An unchanged due date (editing an already-overdue task) is allowed, so the
 * task can still be renamed etc. without re-picking a date.
 */
fun isNewDueDateInPast(dueDateMillis: Long?, originalDueDateMillis: Long?, nowMillis: Long): Boolean =
    dueDateMillis != null && dueDateMillis != originalDueDateMillis && dueDateMillis <= nowMillis
