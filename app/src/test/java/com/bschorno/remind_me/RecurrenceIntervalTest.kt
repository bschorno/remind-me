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
