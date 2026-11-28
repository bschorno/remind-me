package com.bschorno.remind_me

import com.bschorno.remind_me.notification.AlarmRestoreReceiver
import com.bschorno.remind_me.notification.AlarmRestoreReceiver.RestoreMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlarmRestoreReceiverTest {

    // Literal action strings, as declared in AndroidManifest.xml: the receiver must accept
    // exactly what the manifest subscribes it to.
    @Test
    fun alarmsLostEventsAlsoPostMissedReminders() {
        assertEquals(RestoreMode.ALARMS_LOST, mode("android.intent.action.BOOT_COMPLETED"))
        assertEquals(RestoreMode.ALARMS_LOST, mode("android.intent.action.MY_PACKAGE_REPLACED"))
    }

    @Test
    fun clockZoneAndPermissionChangesOnlyReArmFutureAlarms() {
        assertEquals(RestoreMode.REFRESH, mode("android.intent.action.TIME_SET"))
        assertEquals(RestoreMode.REFRESH, mode("android.intent.action.TIMEZONE_CHANGED"))
        assertEquals(
            RestoreMode.REFRESH,
            mode("android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED")
        )
    }

    @Test
    fun unrelatedActionsAreIgnored() {
        assertNull(mode("android.intent.action.SCREEN_ON"))
        assertNull(mode(null))
    }

    private fun mode(action: String?) = AlarmRestoreReceiver.restoreModeFor(action)
}
