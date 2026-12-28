package com.bschorno.remind_me.data.model

import java.util.Calendar

data class ToDoItem(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDateMillis: Long? = null,
    val recurrenceInterval: RecurrenceInterval = RecurrenceInterval.NONE,
    /** Repeat every this many [recurrenceInterval] units (2 + DAILY = every 2 days). At least 1. */
    val recurrenceEvery: Int = 1,
    val icon: ToDoIcon = ToDoIcon.CHECK,
    val category: String = "General",
    val priority: Priority = Priority.MEDIUM,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val notificationEnabled: Boolean = true,
    /** Set by the notification's Snooze action: re-notify then instead of at the due date.
     *  Does not move [dueDateMillis] (the task stays overdue); cleared on completion. */
    val snoozedUntilMillis: Long? = null,
    /** Once overdue, send the reminder again every day at the due time until the task is done. */
    val repeatReminderDaily: Boolean = false
) {
    /** When the next reminder should fire: the snooze if it is later than the due date. */
    val reminderAtMillis: Long?
        get() = dueDateMillis?.let { due -> maxOf(due, snoozedUntilMillis ?: due) }

    /**
     * The next reminder after [nowMillis]. Without [repeatReminderDaily] this is
     * [reminderAtMillis], which may already have passed. With it, an overdue task gets the
     * first daily repeat after now, at the due time of day (calendar days, so a DST change
     * doesn't shift it). A snooze still in the future wins.
     */
    fun nextReminderAtMillis(nowMillis: Long): Long? {
        val base = reminderAtMillis ?: return null
        if (!repeatReminderDaily || base > nowMillis) return base
        val due = dueDateMillis ?: return base
        val next = Calendar.getInstance().apply { timeInMillis = due }
        while (next.timeInMillis <= nowMillis) next.add(Calendar.DAY_OF_MONTH, 1)
        return next.timeInMillis
    }
}
