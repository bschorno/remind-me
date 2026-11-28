package com.bschorno.remind_me

import com.bschorno.remind_me.data.model.ToDoItem
import com.bschorno.remind_me.notification.planReminderRestore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderRestoreTest {

    private val now = 1_000_000_000L

    @Test
    fun futureRemindersAreRescheduledAndOverdueOnesNotifiedOldestFirst() {
        val future = ToDoItem(id = 1, title = "Future", dueDateMillis = now + 60_000)
        val overdueRecent = ToDoItem(id = 2, title = "Missed 1m ago", dueDateMillis = now - 60_000)
        val overdueOld = ToDoItem(id = 3, title = "Missed 1h ago", dueDateMillis = now - 3_600_000)

        val plan = planReminderRestore(listOf(future, overdueRecent, overdueOld), now)

        assertEquals(listOf(1L), plan.toSchedule.map { it.id })
        assertEquals(listOf(3L, 2L), plan.overdue.map { it.id })
    }

    @Test
    fun overdueButSnoozedIntoTheFutureIsRescheduledNotNotified() {
        val snoozed = ToDoItem(
            id = 1, title = "Snoozed", dueDateMillis = now - 60_000, snoozedUntilMillis = now + 60_000
        )
        val snoozeExpired = ToDoItem(
            id = 2, title = "Snooze ran out", dueDateMillis = now - 60_000, snoozedUntilMillis = now - 1
        )

        val plan = planReminderRestore(listOf(snoozed, snoozeExpired), now)

        assertEquals(listOf(1L), plan.toSchedule.map { it.id })
        assertEquals(listOf(2L), plan.overdue.map { it.id })
    }

    @Test
    fun dueExactlyNowCountsAsOverdue() {
        val item = ToDoItem(id = 1, title = "Now", dueDateMillis = now)

        val plan = planReminderRestore(listOf(item), now)

        assertTrue(plan.toSchedule.isEmpty())
        assertEquals(listOf(1L), plan.overdue.map { it.id })
    }

    @Test
    fun completedDisabledAndUndatedItemsAreIgnored() {
        val items = listOf(
            ToDoItem(id = 1, title = "Done", dueDateMillis = now - 1, isCompleted = true),
            ToDoItem(id = 2, title = "Muted", dueDateMillis = now - 1, notificationEnabled = false),
            ToDoItem(id = 3, title = "No date", dueDateMillis = null),
            ToDoItem(id = 4, title = "Muted future", dueDateMillis = now + 1, notificationEnabled = false)
        )

        val plan = planReminderRestore(items, now)

        assertTrue(plan.toSchedule.isEmpty())
        assertTrue(plan.overdue.isEmpty())
    }
}
