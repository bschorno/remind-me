package com.bschorno.remind_me

import com.bschorno.remind_me.ui.components.combineDateAndTime
import com.bschorno.remind_me.ui.components.isNewDueDateInPast
import com.bschorno.remind_me.ui.components.utcMidnightOfLocalDay
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class DueDateTest {

    private lateinit var originalTimeZone: TimeZone

    @Before
    fun saveTimeZone() {
        originalTimeZone = TimeZone.getDefault()
    }

    @After
    fun restoreTimeZone() {
        TimeZone.setDefault(originalTimeZone)
    }

    /** UTC midnight of 2026-11-28, as DatePicker reports a selection of that day. */
    private val nov28UtcMidnight = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(2026, Calendar.NOVEMBER, 28)
    }.timeInMillis

    private fun assertLocal(millis: Long, year: Int, month: Int, day: Int, hour: Int, minute: Int) {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        assertEquals(year, cal.get(Calendar.YEAR))
        assertEquals(month, cal.get(Calendar.MONTH))
        assertEquals(day, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(hour, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(minute, cal.get(Calendar.MINUTE))
    }

    @Test
    fun combineKeepsPickedDayWestOfUtc() {
        // Previously produced Nov 27: UTC midnight is the previous evening in New York.
        TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
        assertLocal(combineDateAndTime(nov28UtcMidnight, 18, 30), 2026, Calendar.NOVEMBER, 28, 18, 30)
    }

    @Test
    fun combineKeepsPickedDayEastOfUtc() {
        TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Auckland"))
        assertLocal(combineDateAndTime(nov28UtcMidnight, 7, 5), 2026, Calendar.NOVEMBER, 28, 7, 5)
    }

    @Test
    fun utcMidnightRoundTripsLocalDay() {
        for (zone in listOf("America/Los_Angeles", "Europe/Zurich", "Pacific/Auckland")) {
            TimeZone.setDefault(TimeZone.getTimeZone(zone))
            // 23:30 local on Nov 28 must still map to the Nov 28 picker cell.
            val lateEvening = combineDateAndTime(nov28UtcMidnight, 23, 30)
            assertEquals(zone, nov28UtcMidnight, utcMidnightOfLocalDay(lateEvening))
            val earlyMorning = combineDateAndTime(nov28UtcMidnight, 0, 15)
            assertEquals(zone, nov28UtcMidnight, utcMidnightOfLocalDay(earlyMorning))
        }
    }

    @Test
    fun pastDueDateIsRejectedOnlyWhenNewlyPicked() {
        val now = 1_000_000L
        assertTrue(isNewDueDateInPast(now - 1, originalDueDateMillis = null, nowMillis = now))
        assertTrue(isNewDueDateInPast(now, originalDueDateMillis = null, nowMillis = now))
        assertTrue(isNewDueDateInPast(now - 1, originalDueDateMillis = now + 5, nowMillis = now))

        assertFalse(isNewDueDateInPast(now + 1, originalDueDateMillis = null, nowMillis = now))
        assertFalse(isNewDueDateInPast(null, originalDueDateMillis = null, nowMillis = now))
        // Editing an already-overdue task without touching its date stays allowed.
        assertFalse(isNewDueDateInPast(now - 1, originalDueDateMillis = now - 1, nowMillis = now))
    }
}
