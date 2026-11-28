package com.bschorno.remind_me.data.model

import java.util.Calendar

enum class RecurrenceInterval(val displayName: String) {
    NONE("No Recurrence"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly");

    fun calculateNextDueDate(fromTimeMillis: Long): Long {
        if (this == NONE) return fromTimeMillis

        val calendar = Calendar.getInstance().apply {
            timeInMillis = fromTimeMillis
        }
        val now = System.currentTimeMillis()

        do {
            when (this) {
                NONE -> break
                DAILY -> calendar.add(Calendar.DAY_OF_YEAR, 1)
                WEEKLY -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
                MONTHLY -> calendar.add(Calendar.MONTH, 1)
                YEARLY -> calendar.add(Calendar.YEAR, 1)
            }
        } while (calendar.timeInMillis <= now)

        return calendar.timeInMillis
    }
}
