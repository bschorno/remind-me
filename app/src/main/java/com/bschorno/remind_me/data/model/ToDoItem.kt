package com.bschorno.remind_me.data.model

data class ToDoItem(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDateMillis: Long? = null,
    val recurrenceInterval: RecurrenceInterval = RecurrenceInterval.NONE,
    /** Date the recurring series was set to; next dates are computed from it so
     *  monthly/yearly series don't drift after a short month. Null = [dueDateMillis]. */
    val recurrenceAnchorMillis: Long? = null,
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
