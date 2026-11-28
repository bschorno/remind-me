package com.bschorno.remind_me.data.model

import androidx.annotation.StringRes
import com.bschorno.remind_me.R
import java.util.Calendar

/** The unit a task repeats in; how many of them is [ToDoItem.recurrenceEvery]. */
enum class RecurrenceInterval(@StringRes val labelRes: Int) {
    NONE(R.string.recurrence_none),
    DAILY(R.string.recurrence_daily),
    WEEKLY(R.string.recurrence_weekly),
    MONTHLY(R.string.recurrence_monthly),
    YEARLY(R.string.recurrence_yearly);

    /**
     * The next due date after completing a task: [every] units counted from the day it was
     * completed, whether it was early, on time or overdue. A weekly task done on a Wednesday
     * is next due the following Wednesday.
     *
     * The time of day is kept from [dueDateMillis], so a 9:00 reminder stays at 9:00; without
     * a due date the completion time is used. Month and year steps clamp to the last day of
     * shorter months (Jan 31 + 1 month = Feb 28).
     *
     * @param every how many units, at least 1.
     */
    fun nextDueDateAfterCompletion(completedAtMillis: Long, dueDateMillis: Long?, every: Int): Long {
        if (this == NONE) return dueDateMillis ?: completedAtMillis

        val calendar = Calendar.getInstance().apply { timeInMillis = completedAtMillis }
        if (dueDateMillis != null) {
            val due = Calendar.getInstance().apply { timeInMillis = dueDateMillis }
            for (field in TIME_OF_DAY_FIELDS) calendar.set(field, due.get(field))
        }

        val count = every.coerceAtLeast(1)
        when (this) {
            NONE -> Unit
            DAILY -> calendar.add(Calendar.DAY_OF_YEAR, count)
            WEEKLY -> calendar.add(Calendar.WEEK_OF_YEAR, count)
            MONTHLY -> calendar.add(Calendar.MONTH, count)
            YEARLY -> calendar.add(Calendar.YEAR, count)
        }
        return calendar.timeInMillis
    }

    private companion object {
        val TIME_OF_DAY_FIELDS = intArrayOf(
            Calendar.HOUR_OF_DAY, Calendar.MINUTE, Calendar.SECOND, Calendar.MILLISECOND
        )
    }
}
