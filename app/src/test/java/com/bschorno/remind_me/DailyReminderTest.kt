package com.bschorno.remind_me

import com.bschorno.remind_me.data.local.ToDoEntity
import com.bschorno.remind_me.data.model.ToDoItem
import com.bschorno.remind_me.notification.planReminderRestore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

/** "Repeat daily until done": when an overdue task's reminder comes back. */
class DailyReminderTest {

    private lateinit var savedZone: TimeZone

    @Before
    fun useZoneWithDst() {
        savedZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Zurich"))
    }

    @After
    fun restoreZone() = TimeZone.setDefault(savedZone)

    private fun local(year: Int, month: Int, day: Int, hour: Int = 9, minute: Int = 0): Long =
        Calendar.getInstance().apply {
            clear()
            set(year, month, day, hour, minute)
        }.timeInMillis

    private val due = local(2027, Calendar.MARCH, 10)
    private fun task(repeat: Boolean = true, snoozedUntil: Long? = null) = ToDoItem(
        id = 1, title = "Water plants", dueDateMillis = due,
        repeatReminderDaily = repeat, snoozedUntilMillis = snoozedUntil
    )

    @Test
    fun beforeTheDueDateTheReminderIsTheDueDate() {
        assertEquals(due, task().nextReminderAtMillis(due - 1))
    }

    @Test
    fun overdueRepeatsTheNextDayAtTheDueTime() {
        val afternoon = local(2027, Calendar.MARCH, 10, hour = 15)
        assertEquals(local(2027, Calendar.MARCH, 11), task().nextReminderAtMillis(afternoon))
    }

    @Test
    fun firingExactlyAtTheDueTimeSchedulesTomorrow() {
        assertEquals(local(2027, Calendar.MARCH, 11), task().nextReminderAtMillis(due))
    }

    @Test
    fun manyDaysOverdueSkipsToTheNextRepeat() {
        val later = local(2027, Calendar.MARCH, 20, hour = 8)
        assertEquals(local(2027, Calendar.MARCH, 20), task().nextReminderAtMillis(later))
    }

    @Test
    fun keepsTheTimeOfDayAcrossDaylightSavingTime() {
        // Zurich moves to summer time on 2027-03-28; the repeat stays at 9:00 local.
        val beforeSwitch = local(2027, Calendar.MARCH, 27, hour = 10)
        assertEquals(local(2027, Calendar.MARCH, 28), task().nextReminderAtMillis(beforeSwitch))
    }

    @Test
    fun aSnoozeInTheFutureWins() {
        val now = local(2027, Calendar.MARCH, 12, hour = 9, minute = 5)
        val snooze = now + 15 * 60_000
        assertEquals(snooze, task(snoozedUntil = snooze).nextReminderAtMillis(now))
    }

    @Test
    fun anExpiredSnoozeFallsBackToTheDailyRepeat() {
        val now = local(2027, Calendar.MARCH, 12, hour = 10)
        val snooze = local(2027, Calendar.MARCH, 12, hour = 9, minute = 20)
        assertEquals(local(2027, Calendar.MARCH, 13), task(snoozedUntil = snooze).nextReminderAtMillis(now))
    }

    @Test
    fun withoutTheOptionAnOverdueReminderStaysInThePast() {
        val afternoon = local(2027, Calendar.MARCH, 10, hour = 15)
        assertEquals(due, task(repeat = false).nextReminderAtMillis(afternoon))
    }

    @Test
    fun restoreSchedulesTheNextRepeatAndStillPostsTheMissedOne() {
        val now = local(2027, Calendar.MARCH, 12, hour = 15)
        val plan = planReminderRestore(listOf(task(), task(repeat = false).copy(id = 2)), now)

        assertEquals(listOf(1L), plan.toSchedule.map { it.id })
        assertEquals(listOf(1L, 2L), plan.overdue.map { it.id }.sorted())
    }

    @Test
    fun restoreIgnoresCompletedAndMutedTasks() {
        val now = local(2027, Calendar.MARCH, 12, hour = 15)
        val plan = planReminderRestore(
            listOf(task().copy(isCompleted = true), task().copy(id = 2, notificationEnabled = false)),
            now
        )

        assertTrue(plan.toSchedule.isEmpty())
        assertTrue(plan.overdue.isEmpty())
    }

    @Test
    fun theOptionSurvivesTheEntityRoundTrip() {
        val item = task()
        assertEquals(item, ToDoEntity.fromDomainModel(item).toDomainModel())
    }
}
