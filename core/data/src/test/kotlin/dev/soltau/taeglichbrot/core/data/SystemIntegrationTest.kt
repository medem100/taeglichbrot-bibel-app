/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import android.app.AlarmManager
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class SystemIntegrationTest {
    @Test
    fun R14a_rolloverAlarmIsScheduledJustAfterNextMidnightWithoutExactAlarm() {
        val clock = TestClock(at(2026, 11, 28, 22))
        DayRolloverScheduler(context(), clock).schedule()
        val alarm = shadowOf(context().getSystemService(AlarmManager::class.java)).scheduledAlarms.single()
        assertThat(alarm.getTriggerAtMs()).isEqualTo(at(2026, 11, 29, 0).toEpochMilliseconds() + 1_000)
        assertThat(alarm.getType()).isEqualTo(AlarmManager.RTC_WAKEUP)
        assertThat(alarm.getWindowLengthMs()).isEqualTo(60_000)
    }

    @Test
    fun accessibilityStatusIsOffWhenServiceNotEnabled() {
        val status = AccessibilityStatus(context())
        assertThat(status.isEnabled.value).isFalse()
        status.onServiceConnected()
        assertThat(status.isEnabled.value).isTrue()
        status.onServiceDisconnected()
        assertThat(status.isEnabled.value).isFalse()
    }
}
