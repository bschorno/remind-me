package com.bschorno.remind_me.ui

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.bschorno.remind_me.R
import com.bschorno.remind_me.data.model.RecurrenceInterval
import com.bschorno.remind_me.ui.viewmodel.UserMessage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Formats [millis] with a date pattern from strings.xml (R.string.date_time_pattern_*). */
fun Context.formatDateTime(@StringRes patternRes: Int, millis: Long): String =
    SimpleDateFormat(getString(patternRes), Locale.getDefault()).format(Date(millis))

/** Composable variant of [formatDateTime]; the formatter is cached per pattern. */
@Composable
fun formatDateTime(@StringRes patternRes: Int, millis: Long): String {
    val pattern = stringResource(patternRes)
    val format = remember(pattern) { SimpleDateFormat(pattern, Locale.getDefault()) }
    return format.format(Date(millis))
}

fun UserMessage.toText(context: Context): String = when (this) {
    UserMessage.TaskCreated -> context.getString(R.string.message_task_created)
    UserMessage.TaskUpdated -> context.getString(R.string.message_task_updated)
    is UserMessage.TaskRescheduled -> nextDueMillis
        ?.let {
            context.getString(
                R.string.message_task_rescheduled,
                context.formatDateTime(R.string.date_time_pattern_medium, it)
            )
        }
        ?: context.getString(R.string.message_task_rescheduled_next_cycle)
    UserMessage.TaskCompleted -> context.getString(R.string.message_task_completed)
    UserMessage.TaskMarkedActive -> context.getString(R.string.message_task_active)
    UserMessage.TaskDeleted -> context.getString(R.string.message_task_deleted)
}

/** "Daily" for every 1 day, "Every 3 days" otherwise; "No Recurrence" for NONE. */
@Composable
fun recurrenceLabel(interval: RecurrenceInterval, every: Int): String {
    val pluralRes = unitPlurals(interval)
    return if (every <= 1 || pluralRes == null) {
        stringResource(interval.labelRes)
    } else {
        pluralStringResource(pluralRes.everyRes, every, every)
    }
}

/** The bare unit for the dialog's stepper: "day" / "days", "week" / "weeks", … */
@Composable
fun recurrenceUnitLabel(interval: RecurrenceInterval, every: Int): String =
    unitPlurals(interval)?.let { pluralStringResource(it.unitRes, every) } ?: ""

private class UnitPlurals(@PluralsRes val everyRes: Int, @PluralsRes val unitRes: Int)

private fun unitPlurals(interval: RecurrenceInterval): UnitPlurals? = when (interval) {
    RecurrenceInterval.NONE -> null
    RecurrenceInterval.DAILY -> UnitPlurals(R.plurals.recurrence_every_days, R.plurals.recurrence_unit_days)
    RecurrenceInterval.WEEKLY -> UnitPlurals(R.plurals.recurrence_every_weeks, R.plurals.recurrence_unit_weeks)
    RecurrenceInterval.MONTHLY -> UnitPlurals(R.plurals.recurrence_every_months, R.plurals.recurrence_unit_months)
    RecurrenceInterval.YEARLY -> UnitPlurals(R.plurals.recurrence_every_years, R.plurals.recurrence_unit_years)
}
