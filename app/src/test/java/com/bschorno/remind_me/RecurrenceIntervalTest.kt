package com.bschorno.remind_me

import com.bschorno.remind_me.data.model.RecurrenceInterval
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class RecurrenceIntervalTest {

    private fun local(year: Int, month: Int, day: Int, hour: Int = 9, minute: Int = 0): Long =
        Calendar.getInstance().apply {
            clear()
            set(year, month, day, hour, minute)
        }.timeInMillis

    private fun next(
        interval: RecurrenceInterval,
        completedAt: Long,
        due: Long?,
        every: Int = 1
    ) = interval.nextDueDateAfterCompletion(completedAt, due, every)

    // Completed Wednesday 2027-03-10 at 14:30.
    private val wednesdayAfternoon = local(2027, Calendar.MARCH, 10, hour = 14, minute = 30)

    @Test
    fun weeklyCompletedBeforeDueCountsFromToday() {
        // Due next Sunday at 9:00, but done early on Wednesday: next Wednesday at 9:00,
        // not the Sunday after next.
        val due = local(2027, Calendar.MARCH, 14)
        assertEquals(local(2027, Calendar.MARCH, 17), next(RecurrenceInterval.WEEKLY, wednesdayAfternoon, due))
    }

    @Test
    fun weeklyCompletedOverdueCountsFromToday() {
        val dueLastMonth = local(2027, Calendar.FEBRUARY, 1)
        assertEquals(local(2027, Calendar.MARCH, 17), next(RecurrenceInterval.WEEKLY, wednesdayAfternoon, dueLastMonth))
    }

    @Test
    fun keepsTheDueTimeOfDay() {
        val due = local(2027, Calendar.MARCH, 9, hour = 7, minute = 15)
        assertEquals(
            local(2027, Calendar.MARCH, 11, hour = 7, minute = 15),
            next(RecurrenceInterval.DAILY, wednesdayAfternoon, due)
        )
    }

    @Test
    fun withoutDueDateUsesCompletionTime() {
        assertEquals(
            local(2027, Calendar.MARCH, 11, hour = 14, minute = 30),
            next(RecurrenceInterval.DAILY, wednesdayAfternoon, due = null)
        )
    }

    @Test
    fun customPeriodsMultiplyTheUnit() {
        val due = local(2027, Calendar.MARCH, 10)
        assertEquals(local(2027, Calendar.MARCH, 12), next(RecurrenceInterval.DAILY, wednesdayAfternoon, due, every = 2))
        assertEquals(local(2027, Calendar.MARCH, 31), next(RecurrenceInterval.WEEKLY, wednesdayAfternoon, due, every = 3))
        assertEquals(local(2027, Calendar.SEPTEMBER, 10), next(RecurrenceInterval.MONTHLY, wednesdayAfternoon, due, every = 6))
        assertEquals(local(2029, Calendar.MARCH, 10), next(RecurrenceInterval.YEARLY, wednesdayAfternoon, due, every = 2))
    }

    @Test
    fun everyBelowOneIsTreatedAsOne() {
        val due = local(2027, Calendar.MARCH, 10)
        assertEquals(local(2027, Calendar.MARCH, 11), next(RecurrenceInterval.DAILY, wednesdayAfternoon, due, every = 0))
    }

    @Test
    fun monthlyFromTheEndOfAMonthClampsToTheShorterMonth() {
        val jan31 = local(2027, Calendar.JANUARY, 31)
        assertEquals(local(2027, Calendar.FEBRUARY, 28), next(RecurrenceInterval.MONTHLY, jan31, jan31))
    }

    @Test
    fun nextDateIsAlwaysAfterCompletionEvenLateAtNight() {
        // Due at 00:05, completed at 23:59: tomorrow 00:05 is still in the future.
        val completedLate = local(2027, Calendar.MARCH, 10, hour = 23, minute = 59)
        val due = local(2027, Calendar.MARCH, 10, hour = 0, minute = 5)
        assertEquals(local(2027, Calendar.MARCH, 11, hour = 0, minute = 5), next(RecurrenceInterval.DAILY, completedLate, due))
    }

    @Test
    fun noneKeepsTheDueDate() {
        val due = local(2027, Calendar.MARCH, 14)
        assertEquals(due, next(RecurrenceInterval.NONE, wednesdayAfternoon, due))
    }
}
