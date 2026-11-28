package com.bschorno.remind_me.notification

import com.bschorno.remind_me.data.model.ToDoItem

/**
 * What to do with each pending reminder when alarms have to be rebuilt
 * (after a reboot or app update, both of which clear AlarmManager).
 *
 * @property toSchedule reminders still in the future: re-register their alarm.
 * @property overdue reminders whose due time passed while no alarm existed
 *   (e.g. the phone was off): post their notification right away, oldest first.
 */
data class ReminderRestorePlan(
    val toSchedule: List<ToDoItem>,
    val overdue: List<ToDoItem>
)

fun planReminderRestore(items: List<ToDoItem>, nowMillis: Long): ReminderRestorePlan {
    val eligible = items.filter {
        it.notificationEnabled && !it.isCompleted && it.dueDateMillis != null
    }
    // reminderAtMillis: a task snoozed into the future is still pending, even though overdue.
    val (future, past) = eligible.partition { it.reminderAtMillis!! > nowMillis }
    return ReminderRestorePlan(
        toSchedule = future,
        overdue = past.sortedBy { it.dueDateMillis }
    )
}
