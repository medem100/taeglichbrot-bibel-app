/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.domain

import dev.soltau.taeglichbrot.core.domain.TestClock.Companion.BERLIN
import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.DeviceState
import dev.soltau.taeglichbrot.core.model.LimitMinutes
import dev.soltau.taeglichbrot.core.model.LimitMode
import dev.soltau.taeglichbrot.core.model.LimitUsage
import dev.soltau.taeglichbrot.core.model.Settings
import kotlin.test.Test
import kotlin.time.Duration.Companion.minutes
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toInstant

class LimitRulesTest {
    private val day = LocalDate(2027, 1, 4)
    private val noon = local(2027, 1, 4, 12).toInstant(BERLIN)
    private val app = "com.instagram.android"
    private val settings = Settings(lockedPackages = setOf(app), goalMinutes = 5, limitMinutes = 30)
    private val stay = settings.copy(limitMode = LimitMode.StayLocked)

    private fun read(seconds: Int) = DayRecord(day, 300, seconds, noon.takeIf { seconds >= 300 })

    private fun lock(usage: LimitUsage?, record: DayRecord, s: Settings = settings, d: DeviceState = DeviceState()) =
        LockRules.lockState(s, record, d.copy(limitUsage = usage), day)

    private fun blocked(usage: LimitUsage?, record: DayRecord, s: Settings = settings) =
        LockRules.isBlocked(lock(usage, record, s), app, noon, BERLIN)

    @Test
    fun R27_limitIsOffByDefaultAndChangesNothing() {
        assertThat(Settings().limitMinutes).isEqualTo(LimitMinutes.OFF)
        val off = settings.copy(limitMinutes = LimitMinutes.OFF)
        val state = lock(LimitUsage(day, usedSeconds = 80_000), read(300), off)
        assertThat(state.limit == null).isTrue()
        assertThat(LockRules.isUnlocked(state, noon, BERLIN)).isTrue()
    }

    @Test
    fun R27_limitNeedsConsentToTheNewDisclosure() {
        val old = DeviceState(disclosureAcceptedAt = noon, disclosureVersion = 1)
        assertThat(LimitRules.isActive(settings, old)).isFalse()
        assertThat(LimitRules.isActive(settings, old.copy(disclosureVersion = 2))).isTrue()
        assertThat(LimitRules.isActive(settings, DeviceState())).isTrue()
    }

    @Test
    fun R28_freeUntilTheLimitIsUsedUp() {
        assertThat(blocked(LimitUsage(day, 1799), read(300))).isFalse()
        assertThat(blocked(LimitUsage(day, 1800), read(300))).isTrue()
        assertThat(blocked(null, read(299))).isTrue()
        assertThat(lock(LimitUsage(day, 1080), read(300)).limit!!.secondsLeft).isEqualTo(720)
    }

    @Test
    fun R29_newDayStartsAtZero() {
        val yesterday = LimitUsage(LocalDate(2027, 1, 3), 1800, extraRounds = 2, readMark = 300)
        assertThat(LimitRules.usageFor(day, yesterday)).isEqualTo(LimitUsage(day))
        assertThat(LimitRules.usageFor(day, null)).isEqualTo(LimitUsage(day))
    }

    @Test
    fun R30_everyFullReadingTimeGivesAnotherFullLimit() {
        var usage = LimitUsage(day)
        for (round in 1..3) {
            usage = LimitRules.advance(usage.copy(usedSeconds = 1800 * round), settings, read(300 * round))
            assertThat(usage.readMark).isEqualTo(300 * round)
            val almost = LimitRules.advance(usage, settings, read(300 * round + 299))
            assertThat(almost).isEqualTo(usage)
            usage = LimitRules.advance(usage, settings, read(300 * round + 300))
            assertThat(usage).isEqualTo(LimitUsage(day, 1800 * round, extraRounds = round))
            assertThat(LimitRules.advance(usage, settings, read(300 * round + 300))).isEqualTo(usage)
        }
    }

    @Test
    fun R31_readingAheadGivesNoExtraRound() {
        // 10 Minuten am Stück gelesen: 30 Minuten frei, nicht 60.
        val ahead = read(600)
        assertThat(lock(LimitUsage(day), ahead).limit!!.allowedSeconds).isEqualTo(1800)
        val reached = LimitRules.advance(LimitUsage(day, 1800), settings, ahead)
        assertThat(blocked(reached, ahead)).isTrue()
        assertThat(lock(reached, ahead).limit!!.readSecondsLeft).isEqualTo(300)
        assertThat(blocked(reached, read(899))).isTrue()
        // Noch einmal 5 Minuten lesen: wieder 30 Minuten.
        val again = lock(reached, read(900))
        assertThat(LockRules.isUnlocked(again, noon, BERLIN)).isTrue()
        assertThat(again.limit!!.secondsLeft).isEqualTo(1800)
    }

    @Test
    fun R32_stayLockedIgnoresFurtherReadingButAllowsPauseAndSwitch() {
        val usage = LimitRules.advance(LimitUsage(day, 1800), stay, read(300))
        assertThat(usage.readMark == null).isTrue()
        assertThat(blocked(usage, read(3000), stay)).isTrue()
        val paused = lock(usage, read(300), stay, DeviceState(pauseUntil = noon + 5.minutes, pauseUsedOn = day))
        assertThat(LockRules.isUnlocked(paused, noon, BERLIN)).isTrue()
        assertThat(blocked(usage, read(300), stay.copy(lockEnabled = false))).isFalse()
    }

    @Test
    fun R33_changesApplyImmediately() {
        val reached = LimitRules.advance(LimitUsage(day, 1800), settings, read(300))
        val raised = settings.copy(limitMinutes = 60)
        assertThat(blocked(reached, read(300), raised)).isFalse()
        assertThat(LimitRules.advance(reached, raised, read(300)).readMark == null).isTrue()
        assertThat(blocked(LimitUsage(day, 1000), read(300), settings.copy(limitMinutes = 15))).isTrue()
        assertThat(lock(reached, read(300)).todayCompleted).isTrue()
    }

    @Test
    fun R33_switchingToReadAgainCountsReadingFromThen() {
        val usage = LimitRules.advance(LimitUsage(day, 1800), stay, read(900))
        assertThat(LimitRules.advance(usage, settings, read(900)).readMark).isEqualTo(900)
    }

    @Test
    fun unknownValuesFallBackToOffAndReadAgain() {
        assertThat(LimitMinutes.sanitize(17)).isEqualTo(LimitMinutes.OFF)
        assertThat(LimitMinutes.sanitize(60)).isEqualTo(60)
        assertThat(LimitMode.fromKey("x")).isEqualTo(LimitMode.ReadAgain)
        assertThat(LimitMode.fromKey("stay_locked")).isEqualTo(LimitMode.StayLocked)
    }
}
