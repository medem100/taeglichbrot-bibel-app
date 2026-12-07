/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.domain

import dev.soltau.taeglichbrot.core.domain.TestClock.Companion.BERLIN
import dev.soltau.taeglichbrot.core.domain.TestClock.Companion.NEW_YORK
import dev.soltau.taeglichbrot.core.domain.TestClock.Companion.TOKYO
import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.DeviceState
import dev.soltau.taeglichbrot.core.model.Settings
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toInstant

class DayAndLockRulesTest {
    private val nov28 = LocalDate(2026, 11, 28)
    private val noon = local(2026, 11, 28, 12).toInstant(BERLIN)
    private val settings =
        Settings(lockEnabled = true, lockedPackages = setOf("com.instagram.android"), goalMinutes = 5)

    private fun state(
        record: DayRecord?,
        device: DeviceState = DeviceState(),
        s: Settings = settings,
        day: LocalDate = nov28,
    ) = LockRules.lockState(s, record, device, day)

    // R01, R01a

    @Test
    fun R01_goalIsFixedOnFirstAccess() {
        val record = DayRules.recordFor(nov28, existing = null, goalMinutes = 10)
        assertThat(record.goalSeconds).isEqualTo(600)
        assertThat(DayRules.recordFor(nov28, record, goalMinutes = 25)).isEqualTo(record)
    }

    @Test
    fun R01a_goalChangeBeforeReadingAppliesToday() {
        val today = DayRules.recordFor(nov28, null, 5)
        val change = DayRules.changeGoal(nov28, today, newGoalMinutes = 1)
        assertThat(change.appliesToday).isTrue()
        assertThat(change.today.goalSeconds).isEqualTo(60)
        assertThat(DayRules.changeGoal(nov28, existing = null, newGoalMinutes = 10).today.goalSeconds).isEqualTo(600)
    }

    @Test
    fun R01a_goalChangeAfterReadingAppliesTomorrow() {
        val today = DayRecord(nov28, goalSeconds = 300, readSeconds = 1)
        val change = DayRules.changeGoal(nov28, today, newGoalMinutes = 25)
        assertThat(change.appliesToday).isFalse()
        assertThat(change.today).isEqualTo(today)
    }

    @Test
    fun R01_goalChangeAfterCompletionAppliesTomorrow() {
        val done = DayRecord(nov28, goalSeconds = 0, readSeconds = 0, completedAt = noon)
        assertThat(DayRules.changeGoal(nov28, done, 5).appliesToday).isFalse()
    }

    @Test
    fun R01a_goalHintNeverShownBeforeReading() {
        // Einstellung schon gespeichert, heutiger Eintrag noch nicht: kein Hinweis (gilt gleich sofort).
        assertThat(DayRules.goalFromTomorrow(DayRecord(nov28, goalSeconds = 300), 10)).isFalse()
        assertThat(DayRules.goalFromTomorrow(null, 10)).isFalse()
    }

    @Test
    fun R01_goalHintAfterReadingOrCompletion() {
        val reading = DayRecord(nov28, goalSeconds = 300, readSeconds = 30)
        assertThat(DayRules.goalFromTomorrow(reading, 10)).isTrue()
        assertThat(DayRules.goalFromTomorrow(reading, 5)).isFalse()
        val done = DayRecord(nov28, goalSeconds = 300, readSeconds = 300, completedAt = noon)
        assertThat(DayRules.goalFromTomorrow(done, 1)).isTrue()
    }

    // R02, R03, R06b

    @Test
    fun R02_dayCompletesWhenGoalReachedAndCompletedAtNeverChanges() {
        val start = DayRecord(nov28, goalSeconds = 300)
        val almost = DayRules.addReading(start, 299, noon)
        assertThat(almost.isCompleted).isFalse()
        val done = DayRules.addReading(almost, 1, noon + 1.seconds)
        assertThat(done.completedAt).isEqualTo(noon + 1.seconds)
        val later = DayRules.addReading(done, 60, noon + 2.hours)
        assertThat(later.completedAt).isEqualTo(noon + 1.seconds)
    }

    @Test
    fun R06b_readingAfterCompletionKeepsCounting() {
        val done = DayRecord(nov28, goalSeconds = 60, readSeconds = 60, completedAt = noon)
        val more = DayRules.addReading(done, 600, noon + 1.hours)
        assertThat(more.readSeconds).isEqualTo(660)
        assertThat(more.remainingSeconds).isEqualTo(0)
        assertThat(more.completedAt).isEqualTo(noon)
    }

    @Test
    fun R02_negativeReadingIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            DayRules.addReading(DayRecord(nov28, 300), -1, noon)
        }
    }

    @Test
    fun R03_completedDayUnlocksUntilMidnightOnly() {
        val done = DayRecord(nov28, 300, 300, completedAt = noon)
        val lock = state(done)
        assertThat(LockRules.isUnlocked(lock, local(2026, 11, 28, 23, 59, 59).toInstant(BERLIN), BERLIN)).isTrue()
        assertThat(LockRules.isUnlocked(lock, local(2026, 11, 29, 0, 0, 0).toInstant(BERLIN), BERLIN)).isFalse()
        assertThat(DayRules.isCompleted(done, nov28)).isTrue()
        assertThat(DayRules.isCompleted(done, LocalDate(2026, 11, 29))).isFalse()
        assertThat(DayRules.isCompleted(null, nov28)).isFalse()
    }

    @Test
    fun R04_lockAppliesImmediatelyOnSetupDay() {
        val lock = state(record = null)
        assertThat(lock.todayCompleted).isFalse()
        assertThat(lock.remainingSeconds).isEqualTo(300)
        assertThat(LockRules.isBlocked(lock, "com.instagram.android", noon, BERLIN)).isTrue()
        assertThat(LockRules.isBlocked(lock, "com.whatsapp", noon, BERLIN)).isFalse()
    }

    // R13–R15

    @Test
    fun R13_pauseOncePerDayForFiveMinutes() {
        assertThat(PauseRules.canStart(pauseUsedOn = null, today = nov28)).isTrue()
        val pause = PauseRules.start(noon, nov28)
        assertThat(pause.until).isEqualTo(noon + 5.minutes)
        assertThat(PauseRules.canStart(pause.usedOn, nov28)).isFalse()
        val lock = state(null, DeviceState(pauseUntil = pause.until, pauseUsedOn = pause.usedOn))
        assertThat(lock.pauseUsedToday).isTrue()
        assertThat(lock.todayCompleted).isFalse()
    }

    @Test
    fun R14_expiredPauseLocksAgain() {
        val until = noon + 5.minutes
        assertThat(PauseRules.isActive(until, noon + 4.minutes)).isTrue()
        assertThat(PauseRules.isActive(until, until)).isFalse()
        assertThat(PauseRules.isActive(null, noon)).isFalse()
        assertThat(LockRules.nextLockCheck(noon, BERLIN, until)).isEqualTo(until)
    }

    @Test
    fun R14a_nextCheckIsMidnightWhenNoPause() {
        val evening = local(2026, 11, 28, 23, 59, 50).toInstant(BERLIN)
        assertThat(LockRules.nextLockCheck(evening, BERLIN, pauseUntil = null))
            .isEqualTo(local(2026, 11, 29).toInstant(BERLIN))
        // Abgelaufene Pause zählt nicht.
        assertThat(LockRules.nextLockCheck(evening, BERLIN, pauseUntil = noon))
            .isEqualTo(local(2026, 11, 29).toInstant(BERLIN))
    }

    @Test
    fun R15_pauseAcrossMidnightEndsAfterFiveMinutesAndNewDayHasNewPause() {
        val start = local(2026, 11, 28, 23, 58).toInstant(BERLIN)
        val pause = PauseRules.start(start, nov28)
        assertThat(LockRules.nextLockCheck(start, BERLIN, pause.until)).isEqualTo(local(2026, 11, 29).toInstant(BERLIN))
        assertThat(PauseRules.isActive(pause.until, local(2026, 11, 29, 0, 2).toInstant(BERLIN))).isTrue()
        assertThat(PauseRules.isActive(pause.until, local(2026, 11, 29, 0, 3).toInstant(BERLIN))).isFalse()
        assertThat(PauseRules.canStart(pause.usedOn, LocalDate(2026, 11, 29))).isTrue()
    }

    // R16–R18

    @Test
    fun R16_switchOffOrNoAppsUnlocksEverything() {
        assertThat(LockRules.isUnlocked(state(null, s = settings.copy(lockEnabled = false)), noon, BERLIN)).isTrue()
        assertThat(LockRules.isUnlocked(state(null, s = settings.copy(lockedPackages = emptySet())), noon, BERLIN))
            .isTrue()
        assertThat(LockRules.isUnlocked(state(null), noon, BERLIN)).isFalse()
    }

    @Test
    fun R17_completedTodayUnlocks() {
        assertThat(LockRules.isUnlocked(state(DayRecord(nov28, 300, 300, noon)), noon, BERLIN)).isTrue()
    }

    @Test
    fun R18_runningPauseUnlocks() {
        val lock = state(null, DeviceState(pauseUntil = noon + 5.minutes, pauseUsedOn = nov28))
        assertThat(LockRules.isUnlocked(lock, noon + 1.minutes, BERLIN)).isTrue()
        assertThat(LockRules.isUnlocked(lock, noon + 6.minutes, BERLIN)).isFalse()
    }

    // R19–R22

    @Test
    fun R19_unlockUsesCurrentDeviceDate() {
        val clock = TestClock.at(local(2026, 11, 28, 22), BERLIN)
        assertThat(DayRules.today(clock)).isEqualTo(nov28)
        val lock = state(DayRecord(nov28, 300, 300, noon))
        assertThat(LockRules.isUnlocked(lock, clock.now(), clock.timeZone())).isTrue()
        clock.instant += 3.hours // 01:00 am 29.11.
        assertThat(DayRules.today(clock)).isEqualTo(LocalDate(2026, 11, 29))
        assertThat(LockRules.isUnlocked(lock, clock.now(), clock.timeZone())).isFalse()
    }

    @Test
    fun R19_recordOfAnotherDayDoesNotCountForToday() {
        val yesterday = DayRecord(LocalDate(2026, 11, 27), 300, 300, noon - 24.hours)
        val lock = state(yesterday)
        assertThat(lock.todayCompleted).isFalse()
        assertThat(lock.remainingSeconds).isEqualTo(300)
    }

    @Test
    fun R20_timezoneTravelWestKeepsCompletedDay() {
        // 29.11. um 00:30 in Berlin geschafft …
        val nov29 = LocalDate(2026, 11, 29)
        val completedAt = local(2026, 11, 29, 0, 30).toInstant(BERLIN)
        val records = listOf(
            DayRecord(nov28, 300, 300, local(2026, 11, 28, 8).toInstant(BERLIN)),
            DayRecord(nov29, 300, 300, completedAt),
        )
        // … Ankunft in New York am 28.11. um 20:00 → heute ist der 28.11.
        val clock = TestClock.at(local(2026, 11, 28, 20), NEW_YORK)
        val today = DayRules.today(clock)
        assertThat(today).isEqualTo(nov28)
        assertThat(DayRules.relevant(records, today).map { it.date }).containsExactly(nov28)
        assertThat(StreakRules.compute(DayRules.completedDays(records, today), today).current).isEqualTo(1)
        // Der 29.11. bleibt gespeichert und zählt, sobald er erreicht ist; die Serie bricht nicht.
        assertThat(StreakRules.compute(DayRules.completedDays(records, nov29), nov29).current).isEqualTo(2)
    }

    @Test
    fun R21_timezoneTravelEast() {
        // Abflug Berlin 28.11. 18:00, Ankunft Tokio: dort ist schon der 29.11. 02:00. Der Tag wird kürzer.
        val records = listOf(DayRecord(nov28, 300, 300, local(2026, 11, 28, 9).toInstant(BERLIN)))
        val clock = TestClock.at(local(2026, 11, 28, 18), BERLIN)
        clock.zone = TOKYO
        val today = DayRules.today(clock)
        assertThat(today).isEqualTo(LocalDate(2026, 11, 29))
        // Nichts geht verloren: der 28.11. zählt weiter, heute ist offen und bricht die Serie nicht.
        assertThat(StreakRules.compute(DayRules.completedDays(records, today), today).current).isEqualTo(1)
        assertThat(LockRules.isUnlocked(state(records.single()), clock.now(), clock.timeZone())).isFalse()
    }

    @Test
    fun R20_clockForwardAndBackKeepsRecordsButIgnoresFuture() {
        val dec5 = LocalDate(2026, 12, 5)
        val records = listOf(
            DayRecord(nov28, 300, 300, noon),
            DayRecord(dec5, 300, 300, local(2026, 12, 5, 9).toInstant(BERLIN)), // Uhr vorgestellt und gelesen
        )
        // Uhr zurück auf den 28.11.: der 5.12. bleibt gespeichert, zählt aber nicht.
        assertThat(DayRules.completedDays(records, nov28)).containsExactly(nov28)
        assertThat(DayRules.relevant(records, nov28)).hasSize(1)
        assertThat(records).hasSize(2)
        val lockForToday = state(records.first { it.date == nov28 })
        assertThat(LockRules.isUnlocked(lockForToday, noon, BERLIN)).isTrue()
    }

    @Test
    fun R22_clockChangeIsNotPrevented() {
        // Kein Schutz gegen Uhrverstellen: Wer die Uhr auf einen geschafften Tag stellt, ist frei.
        val done = state(DayRecord(nov28, 300, 300, noon))
        val clock = TestClock.at(local(2026, 12, 1, 10), BERLIN)
        assertThat(LockRules.isUnlocked(done, clock.now(), BERLIN)).isFalse()
        clock.instant = local(2026, 11, 28, 10).toInstant(BERLIN)
        assertThat(LockRules.isUnlocked(done, clock.now(), BERLIN)).isTrue()
    }

    // Sommer- und Winterzeit (docs/07): 29.03. und 25.10.2026, 28.03. und 31.10.2027

    @Test
    fun R14a_midnightAfterSpringForward2026() {
        val evening = local(2026, 3, 28, 23, 30).toInstant(BERLIN)
        val midnight = LockRules.nextLockCheck(evening, BERLIN, null)
        assertThat(midnight).isEqualTo(local(2026, 3, 29).toInstant(BERLIN))
        // Der 29.03. hat nur 23 Stunden.
        val nextMidnight = LockRules.nextLockCheck(midnight, BERLIN, null)
        assertThat(nextMidnight - midnight).isEqualTo(23.hours)
    }

    @Test
    fun R14a_midnightAfterFallBack2026() {
        val morning = local(2026, 10, 25, 1).toInstant(BERLIN)
        val nextMidnight = LockRules.nextLockCheck(morning, BERLIN, null)
        assertThat(nextMidnight).isEqualTo(local(2026, 10, 26).toInstant(BERLIN))
        val startOfDay = local(2026, 10, 25).toInstant(BERLIN)
        assertThat(nextMidnight - startOfDay).isEqualTo(25.hours)
    }

    @Test
    fun R19_dateStaysCorrectAcrossDstChanges2027() {
        val spring = local(2027, 3, 28, 2, 30).toInstant(BERLIN) // fällt in die Lücke, wird 03:30
        assertThat(DayRules.dateOf(spring, BERLIN)).isEqualTo(LocalDate(2027, 3, 28))
        val autumn = local(2027, 10, 31, 2, 30).toInstant(BERLIN) // doppelte Stunde
        assertThat(DayRules.dateOf(autumn, BERLIN)).isEqualTo(LocalDate(2027, 10, 31))
        assertThat(LockRules.nextLockCheck(autumn, BERLIN, null)).isEqualTo(local(2027, 11, 1).toInstant(BERLIN))
    }
}
