package com.bschorno.remind_me.notification

import com.bschorno.remind_me.data.model.ToDoItem

/**
 * What to do with each pending reminder when alarms have to be rebuilt
 * (after a reboot or app update, both of which clear AlarmManager).
 *
 * @property toSchedule reminders with a time still ahead: re-register their alarm. For a
 *   task that repeats daily this includes its next repeat, even when it is overdue.
 * @property overdue reminders whose due time passed while no alarm existed
 *   (e.g. the phone was off): post their notification right away, oldest first.
 *   A daily-repeating task can be in both lists.
 */
data class ReminderRestorePlan(
    val toSchedule: List<ToDoItem>,
    val overdue: List<ToDoItem>
)

fun planReminderRestore(items: List<ToDoItem>, nowMillis: Long): ReminderRestorePlan {
    val eligible = items.filter {
        it.notificationEnabled && !it.isCompleted && it.dueDateMillis != null
    }
    return ReminderRestorePlan(
        // nextReminderAtMillis: a task snoozed into the future is still pending, even though
        // overdue; so is the next daily repeat of an overdue one.
        toSchedule = eligible.filter { it.nextReminderAtMillis(nowMillis)!! > nowMillis },
        overdue = eligible.filter { it.reminderAtMillis!! <= nowMillis }.sortedBy { it.dueDateMillis }
    )
}
