package com.bschorno.remind_me

import com.bschorno.remind_me.data.model.RecurrenceInterval
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class RecurrenceIntervalTest {

    @Test
    fun testNoneRecurrenceReturnsSameTime() {
        val baseTime = System.currentTimeMillis() + 100000
        val nextTime = RecurrenceInterval.NONE.calculateNextDueDate(baseTime)
        assertEquals(baseTime, nextTime)
    }

    @Test
    fun testDailyRecurrenceInFuture() {
        val now = System.currentTimeMillis()
        val baseCalendar = Calendar.getInstance().apply {
            timeInMillis = now + 60000 // 1 minute in future
        }
        val expectedCalendar = (baseCalendar.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }

        val nextDueDate = RecurrenceInterval.DAILY.calculateNextDueDate(baseCalendar.timeInMillis)
        assertEquals(expectedCalendar.timeInMillis, nextDueDate)
        assertTrue(nextDueDate > now)
    }

    @Test
    fun testWeeklyRecurrence() {
        val now = System.currentTimeMillis()
        val baseCalendar = Calendar.getInstance().apply {
            timeInMillis = now + 60000
        }
        val expectedCalendar = (baseCalendar.clone() as Calendar).apply {
            add(Calendar.WEEK_OF_YEAR, 1)
        }

        val nextDueDate = RecurrenceInterval.WEEKLY.calculateNextDueDate(baseCalendar.timeInMillis)
        assertEquals(expectedCalendar.timeInMillis, nextDueDate)
        assertTrue(nextDueDate > now)
    }

    @Test
    fun testMonthlyRecurrence() {
        val now = System.currentTimeMillis()
        val baseCalendar = Calendar.getInstance().apply {
            timeInMillis = now + 60000
        }
        val expectedCalendar = (baseCalendar.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
        }

        val nextDueDate = RecurrenceInterval.MONTHLY.calculateNextDueDate(baseCalendar.timeInMillis)
        assertEquals(expectedCalendar.timeInMillis, nextDueDate)
        assertTrue(nextDueDate > now)
    }

    @Test
    fun testYearlyRecurrence() {
        val now = System.currentTimeMillis()
        val baseCalendar = Calendar.getInstance().apply {
            timeInMillis = now + 60000
        }
        val expectedCalendar = (baseCalendar.clone() as Calendar).apply {
            add(Calendar.YEAR, 1)
        }

        val nextDueDate = RecurrenceInterval.YEARLY.calculateNextDueDate(baseCalendar.timeInMillis)
        assertEquals(expectedCalendar.timeInMillis, nextDueDate)
        assertTrue(nextDueDate > now)
    }

    private fun local(year: Int, month: Int, day: Int, hour: Int = 9, minute: Int = 0): Long =
        Calendar.getInstance().apply {
            clear()
            set(year, month, day, hour, minute)
        }.timeInMillis

    /** A "now" well before every date used below, so only the series logic is tested. */
    private val longAgo = local(2000, Calendar.JANUARY, 1)

    @Test
    fun monthlyFromThe31stDoesNotDriftAfterShortMonths() {
        val anchor = local(2027, Calendar.JANUARY, 31)
        val expected = listOf(
            local(2027, Calendar.FEBRUARY, 28),
            local(2027, Calendar.MARCH, 31),
            local(2027, Calendar.APRIL, 30),
            local(2027, Calendar.MAY, 31)
        )

        var due = anchor
        val actual = expected.map {
            due = RecurrenceInterval.MONTHLY.calculateNextDueDate(due, anchor, longAgo)
            due
        }

        assertEquals(expected, actual)
    }

    @Test
    fun yearlyFromLeapDayReturnsToLeapDay() {
        val anchor = local(2028, Calendar.FEBRUARY, 29)
        val y2029 = RecurrenceInterval.YEARLY.calculateNextDueDate(anchor, anchor, longAgo)
        assertEquals(local(2029, Calendar.FEBRUARY, 28), y2029)

        val y2030 = RecurrenceInterval.YEARLY.calculateNextDueDate(y2029, anchor, longAgo)
        val y2031 = RecurrenceInterval.YEARLY.calculateNextDueDate(y2030, anchor, longAgo)
        val y2032 = RecurrenceInterval.YEARLY.calculateNextDueDate(y2031, anchor, longAgo)
        assertEquals(local(2032, Calendar.FEBRUARY, 29), y2032)
    }

    @Test
    fun overdueMonthlyCatchUpKeepsAnchorDay() {
        // Completed long after the due date: skip to the first occurrence after "now",
        // still on the 31st where the month has one (stepping used to land on the 28th).
        val anchor = local(2027, Calendar.JANUARY, 31)
        val now = local(2027, Calendar.MAY, 10)

        val next = RecurrenceInterval.MONTHLY.calculateNextDueDate(anchor, anchor, now)

        assertEquals(local(2027, Calendar.MAY, 31), next)
    }

    @Test
    fun overdueDailyCatchUpKeepsTimeOfDay() {
        val anchor = local(2027, Calendar.MARCH, 1, hour = 7, minute = 30)
        val now = local(2027, Calendar.MARCH, 5, hour = 12, minute = 0)

        val next = RecurrenceInterval.DAILY.calculateNextDueDate(anchor, anchor, now)

        assertEquals(local(2027, Calendar.MARCH, 6, hour = 7, minute = 30), next)
    }

    @Test
    fun testOverdueDailyTaskCalculatesFutureDueDate() {
        val now = System.currentTimeMillis()
        // Base time was 5 days ago
        val pastCalendar = Calendar.getInstance().apply {
            timeInMillis = now - (5 * 24 * 60 * 60 * 1000L)
        }

        val nextDueDate = RecurrenceInterval.DAILY.calculateNextDueDate(pastCalendar.timeInMillis)
        assertTrue("Next due date must be strictly in the future", nextDueDate > now)
    }
}
