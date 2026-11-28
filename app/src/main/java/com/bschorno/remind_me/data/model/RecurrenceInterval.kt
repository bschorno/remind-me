package com.bschorno.remind_me.data.model

import androidx.annotation.StringRes
import com.bschorno.remind_me.R

import java.util.Calendar

enum class RecurrenceInterval(@StringRes val labelRes: Int) {
    NONE(R.string.recurrence_none),
    DAILY(R.string.recurrence_daily),
    WEEKLY(R.string.recurrence_weekly),
    MONTHLY(R.string.recurrence_monthly),
    YEARLY(R.string.recurrence_yearly);

    /**
     * The first occurrence after both [fromTimeMillis] (the current due date) and [nowMillis].
     *
     * Occurrences are computed as `anchor + k intervals`, never by stepping from the previous
     * (possibly clamped) occurrence. Stepping drifts: monthly from Jan 31 would go
     * Feb 28 -> Mar 28 -> Apr 28 forever, and yearly from Feb 29 would stick to Feb 28.
     * Computed from the anchor it goes Feb 28 -> Mar 31 -> Apr 30, and Feb 28 -> Feb 29.
     *
     * @param anchorMillis the date the series was originally set to; defaults to
     *   [fromTimeMillis] for series that have no stored anchor yet.
     */
    fun calculateNextDueDate(
        fromTimeMillis: Long,
        anchorMillis: Long = fromTimeMillis,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        if (this == NONE) return fromTimeMillis

        val threshold = maxOf(fromTimeMillis, nowMillis)
        var k = 1
        while (true) {
            val candidate = occurrence(anchorMillis, k)
            if (candidate > threshold) return candidate
            k++
        }
    }

    /** The k-th occurrence after [anchorMillis]. Calendar.add clamps to the month's last day. */
    private fun occurrence(anchorMillis: Long, k: Int): Long {
        val calendar = Calendar.getInstance().apply { timeInMillis = anchorMillis }
        when (this) {
            NONE -> Unit
            DAILY -> calendar.add(Calendar.DAY_OF_YEAR, k)
            WEEKLY -> calendar.add(Calendar.WEEK_OF_YEAR, k)
            MONTHLY -> calendar.add(Calendar.MONTH, k)
            YEARLY -> calendar.add(Calendar.YEAR, k)
        }
        return calendar.timeInMillis
    }
}
