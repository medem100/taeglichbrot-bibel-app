/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.domain.LockRules
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class LockStateHolderTest {
    private val db = inMemoryDatabase()
    private val progress = RoomProgressRepository(db)
    private val clock = TestClock(at(2026, 11, 28, 22))

    @After
    fun close() = db.close()

    @Test
    fun stateIsNullUntilLoadedThenReflectsSettings() = runTest(UnconfinedTestDispatcher()) {
        val settings = DataStoreSettingsRepository(testDataStore(backgroundScope, "s"))
        val device = DataStoreDeviceStateRepository(testDataStore(backgroundScope, "d"))
        settings.setLockedPackages(setOf("com.instagram.android"))
        val holder = LockStateHolder(settings, progress, device, clock, backgroundScope)
        val state = holder.state.filterNotNull().first { it.enabled }
        assertThat(state.lockedPackages).containsExactly("com.instagram.android")
        assertThat(state.today).isEqualTo(LocalDate(2026, 11, 28))
        assertThat(state.remainingSeconds).isEqualTo(300)
        assertThat(LockRules.isBlocked(state, "com.instagram.android", clock.now(), clock.timeZone())).isTrue()
    }

    @Test
    fun R17_readingUpdatesStateAndR03_midnightLocksAgain() = runTest(UnconfinedTestDispatcher()) {
        val settings = DataStoreSettingsRepository(testDataStore(backgroundScope, "s"))
        val device = DataStoreDeviceStateRepository(testDataStore(backgroundScope, "d"))
        settings.setLockedPackages(setOf("com.instagram.android"))
        val holder = LockStateHolder(settings, progress, device, clock, backgroundScope)
        progress.addReading(LocalDate(2026, 11, 28), 300, clock.now(), goalMinutes = 5)
        val done = holder.state.filterNotNull().first { it.todayCompleted }
        assertThat(LockRules.isUnlocked(done, clock.now(), clock.timeZone())).isTrue()

        clock.instant += 3.hours // 01:00 am 29.11.
        assertThat(holder.refreshDate()).isTrue()
        assertThat(holder.refreshDate()).isFalse()
        val next = holder.state.filterNotNull().first { it.today == LocalDate(2026, 11, 29) }
        assertThat(next.todayCompleted).isFalse()
        assertThat(holder.current()).isEqualTo(next)
    }

    @Test
    fun R18_pauseIsVisibleInState() = runTest(UnconfinedTestDispatcher()) {
        val settings = DataStoreSettingsRepository(testDataStore(backgroundScope, "s"))
        val device = DataStoreDeviceStateRepository(testDataStore(backgroundScope, "d"))
        settings.setLockedPackages(setOf("com.instagram.android"))
        val holder = LockStateHolder(settings, progress, device, clock, backgroundScope)
        device.startPause(clock.now() + 1.hours, LocalDate(2026, 11, 28))
        val paused = holder.state.filterNotNull().first { it.pauseUsedToday }
        assertThat(LockRules.isUnlocked(paused, clock.now(), clock.timeZone())).isTrue()
    }

    @Test
    fun R30_R31_limitLocksAndReadingAgainUnlocksAndIsStored() = runTest(UnconfinedTestDispatcher()) {
        val day = LocalDate(2026, 11, 28)
        val settings = DataStoreSettingsRepository(testDataStore(backgroundScope, "s"))
        val device = DataStoreDeviceStateRepository(testDataStore(backgroundScope, "d"))
        settings.setLockedPackages(setOf("com.instagram.android"))
        settings.setLimitMinutes(30)
        val holder = LockStateHolder(settings, progress, device, clock, backgroundScope)
        progress.addReading(day, 600, clock.now(), goalMinutes = 5)
        device.reportAppUse(day, 1800)
        device.reportAppUse(day, 900) // kleinere Meldung ändert nichts
        val locked = holder.state.filterNotNull().first { it.limit?.readSecondsLeft != null }
        assertThat(LockRules.isUnlocked(locked, clock.now(), clock.timeZone())).isFalse()
        assertThat(device.state.first { it.limitUsage?.readMark == 600 }.limitUsage?.usedSeconds).isEqualTo(1800)

        progress.addReading(day, 300, clock.now(), goalMinutes = 5)
        val stored = device.state.first { it.limitUsage?.extraRounds == 1 }.limitUsage
        assertThat(stored?.readMark).isNull()
        val free = holder.state.filterNotNull().first { it.limit?.extraRounds == 1 }
        assertThat(LockRules.isUnlocked(free, clock.now(), clock.timeZone())).isTrue()
        assertThat(free.limit?.secondsLeft).isEqualTo(1800)
    }
}
