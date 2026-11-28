package com.bschorno.remind_me

import com.bschorno.remind_me.data.local.ToDoEntity
import com.bschorno.remind_me.data.model.Priority
import com.bschorno.remind_me.data.model.RecurrenceInterval
import com.bschorno.remind_me.data.model.ToDoIcon
import com.bschorno.remind_me.data.model.ToDoItem
import org.junit.Assert.assertEquals
import org.junit.Test

class ToDoModelTest {

    @Test
    fun testEntityToDomainAndBack() {
        val originalItem = ToDoItem(
            id = 42,
            title = "Buy Groceries",
            description = "Milk, Eggs, Bread",
            dueDateMillis = 1700000000000L,
            recurrenceInterval = RecurrenceInterval.WEEKLY,
            icon = ToDoIcon.SHOPPING,
            category = "Personal",
            priority = Priority.HIGH,
            isCompleted = false,
            completedAtMillis = null,
            createdAtMillis = 1690000000000L,
            notificationEnabled = true
        )

        val entity = ToDoEntity.fromDomainModel(originalItem)
        assertEquals(42L, entity.id)
        assertEquals("Buy Groceries", entity.title)
        assertEquals("WEEKLY", entity.recurrenceInterval)
        assertEquals("shopping", entity.iconName)
        assertEquals("HIGH", entity.priority)

        val convertedItem = entity.toDomainModel()
        assertEquals(originalItem, convertedItem)
    }

    @Test
    fun testPriorityFromNameFallback() {
        assertEquals(Priority.HIGH, Priority.fromName("HIGH"))
        assertEquals(Priority.LOW, Priority.fromName("low"))
        assertEquals(Priority.MEDIUM, Priority.fromName("UNKNOWN_PRIORITY"))
        assertEquals(Priority.MEDIUM, Priority.fromName(null))
    }

    @Test
    fun testToDoIconFromNameFallback() {
        assertEquals(ToDoIcon.WORK, ToDoIcon.fromName("WORK"))
        assertEquals(ToDoIcon.FITNESS, ToDoIcon.fromName("fitness"))
        assertEquals(ToDoIcon.CHECK, ToDoIcon.fromName("INVALID_ICON"))
        assertEquals(ToDoIcon.CHECK, ToDoIcon.fromName(null))
    }

    @Test
    fun testReminderAtUsesSnoozeOnlyWhenLaterThanDueDate() {
        val due = 1_000_000L
        assertEquals(due, ToDoItem(title = "t", dueDateMillis = due).reminderAtMillis)
        assertEquals(due + 5, ToDoItem(title = "t", dueDateMillis = due, snoozedUntilMillis = due + 5).reminderAtMillis)
        // A stale snooze from before the due date was moved later must not fire early.
        assertEquals(due, ToDoItem(title = "t", dueDateMillis = due, snoozedUntilMillis = due - 5).reminderAtMillis)
        assertEquals(null, ToDoItem(title = "t", dueDateMillis = null, snoozedUntilMillis = due).reminderAtMillis)
    }

    @Test
    fun testSnoozeSurvivesEntityRoundTrip() {
        val item = ToDoItem(id = 3, title = "t", dueDateMillis = 10L, snoozedUntilMillis = 20L)
        assertEquals(item, ToDoEntity.fromDomainModel(item).toDomainModel())
    }
}
