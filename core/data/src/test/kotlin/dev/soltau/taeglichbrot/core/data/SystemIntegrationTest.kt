/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import android.app.AlarmManager
import android.content.ComponentName
import android.provider.Settings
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
        // Ein verbundener Service bleibt an, auch wenn onResume den Status neu liest.
        status.refresh()
        assertThat(status.isEnabled.value).isTrue()
        status.onServiceDisconnected()
        assertThat(status.isEnabled.value).isFalse()
    }

    @Test
    fun accessibilityStatusReadsSystemSetting() {
        val component = ComponentName(context().packageName, AccessibilityStatus.SERVICE_CLASS)
        val other = "com.example/com.example.Service"
        assertThat(AccessibilityStatus.isEnabledInSettings(null, component)).isFalse()
        assertThat(AccessibilityStatus.isEnabledInSettings(other, component)).isFalse()
        assertThat(AccessibilityStatus.isEnabledInSettings("$other:${component.flattenToString()}", component)).isTrue()
        assertThat(AccessibilityStatus.isEnabledInSettings(component.flattenToShortString(), component)).isTrue()

        Settings.Secure.putString(
            context().contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            component.flattenToString(),
        )
        assertThat(AccessibilityStatus(context()).isEnabled.value).isTrue()
    }
}
