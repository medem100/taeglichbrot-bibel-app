/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.lock

import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.model.ElapsedTimeSource
import kotlinx.datetime.LocalDate
import org.junit.Test

/** F11: Zeitmessung und »was ist vorne« ohne Android. */
class AppUseMeterTest {
    private var now = 1_000L
    private val meter = AppUseMeter(ElapsedTimeSource { now })
    private val day = LocalDate(2027, 1, 4)

    @Test
    fun R29_countsOnlyWhileRunningAndAddsUp() {
        meter.update(day, 0, counting = true)
        now += 10_500
        meter.update(day, 0, counting = false)
        now += 60_000 // andere App, Bildschirm aus oder Täglich Brot
        meter.update(day, 10, counting = true)
        now += 5_500
        meter.update(day, 10, counting = true)
        assertThat(meter.usedSeconds).isEqualTo(16)
        assertThat(meter.isRunning).isTrue()
    }

    @Test
    fun R29_midnightStartsAtZeroAndStoredTimeSurvivesRestart() {
        meter.update(day, storedSeconds = 900, counting = true)
        assertThat(meter.usedSeconds).isEqualTo(900)
        now += 60_000
        meter.update(LocalDate(2027, 1, 5), 0, counting = true)
        assertThat(meter.usedSeconds).isEqualTo(0)
        now += 3_000
        meter.update(LocalDate(2027, 1, 5), 0, counting = true)
        assertThat(meter.usedSeconds).isEqualTo(3)
    }

    @Test
    fun readingInOwnAppIsNotAppTime() {
        val foreground = Foreground()
        foreground.onApp("com.instagram.android", nowMs = 0)
        assertThat(foreground.visiblePackage).isEqualTo("com.instagram.android")
        foreground.onOwnWindow("dev.soltau.taeglichbrot.MainActivity")
        assertThat(foreground.visiblePackage).isNull()
        assertThat(foreground.isOwnAppVisible).isTrue()
        foreground.onUnlocked() // nur der Sperrbildschirm schließt sich selbst
        assertThat(foreground.visiblePackage).isNull()
    }

    @Test
    fun appIsVisibleAgainWhenTheLockScreenCloses() {
        val foreground = Foreground()
        foreground.onApp("com.instagram.android", nowMs = 0)
        foreground.onOwnWindow(LockActivity::class.java.name)
        foreground.onOwnWindow("android.app.Dialog")
        assertThat(foreground.visiblePackage).isNull()
        assertThat(foreground.lastPackage).isEqualTo("com.instagram.android")
        foreground.onUnlocked()
        assertThat(foreground.visiblePackage).isEqualTo("com.instagram.android")
        foreground.onHome(nowMs = 5_000)
        assertThat(foreground.lastPackage).isNull()
    }

    /** D98: Der Startbildschirm meldet sich beim Öffnen einer App oft noch einmal nach ihr. */
    @Test
    fun lateHomeEventRightAfterOpeningIsIgnored() {
        val foreground = Foreground()
        foreground.onApp("com.instagram.android", nowMs = 10_000)
        foreground.onHome(nowMs = 10_027)
        foreground.onApp("com.instagram.android", nowMs = 10_050)
        foreground.onHome(nowMs = 10_133)
        assertThat(foreground.visiblePackage).isEqualTo("com.instagram.android")
        foreground.onApp("com.instagram.android", nowMs = 60_000) // neuer Screen in derselben App
        foreground.onHome(nowMs = 60_100)
        assertThat(foreground.visiblePackage).isNull()
    }
}
