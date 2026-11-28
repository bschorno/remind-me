package com.bschorno.remind_me.data.model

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
    val snoozedUntilMillis: Long? = null
) {
    /** When the next reminder should fire: the snooze if it is later than the due date. */
    val reminderAtMillis: Long?
        get() = dueDateMillis?.let { due -> maxOf(due, snoozedUntilMillis ?: due) }
}
