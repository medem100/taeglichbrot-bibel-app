/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.ReadingPosition
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProgressRepositoryTest {
    private val db = inMemoryDatabase()
    private val repository = RoomProgressRepository(db)
    private val nov28 = LocalDate(2026, 11, 28)

    @After
    fun close() = db.close()

    @Test
    fun R01_dayIsCreatedOnFirstAccessWithCurrentGoal() = runTest {
        val first = repository.ensureDay(nov28, goalMinutes = 10)
        assertThat(first.goalSeconds).isEqualTo(600)
        assertThat(repository.ensureDay(nov28, goalMinutes = 25)).isEqualTo(first)
        assertThat(repository.day(nov28).first()).isEqualTo(first)
    }

    @Test
    fun R02_readingCompletesDayAndIsPersisted() = runTest {
        repository.addReading(nov28, 200, at(2026, 11, 28, 8), goalMinutes = 5)
        val done = repository.addReading(nov28, 100, at(2026, 11, 28, 9), goalMinutes = 5)
        assertThat(done.completedAt).isEqualTo(at(2026, 11, 28, 9))
        assertThat(repository.days.first()).containsExactly(done)
    }

    @Test
    fun R01a_goalChangeBeforeReadingIsStoredForToday() = runTest {
        repository.ensureDay(nov28, goalMinutes = 5)
        val change = repository.changeGoal(nov28, newGoalMinutes = 1)
        assertThat(change.appliesToday).isTrue()
        assertThat(repository.day(nov28).first()?.goalSeconds).isEqualTo(60)
    }

    @Test
    fun R01a_goalChangeAfterReadingKeepsTodaysGoal() = runTest {
        repository.addReading(nov28, 10, at(2026, 11, 28), goalMinutes = 5)
        assertThat(repository.changeGoal(nov28, newGoalMinutes = 25).appliesToday).isFalse()
        assertThat(repository.day(nov28).first()?.goalSeconds).isEqualTo(300)
    }

    @Test
    fun R12_streakIsComputedAndBestStreakStoredNeverSinks() = runTest {
        (25..28).forEach { day ->
            repository.addReading(LocalDate(2026, 11, day), 300, at(2026, 11, day), goalMinutes = 5)
        }
        assertThat(repository.streak(nov28).current).isEqualTo(4)
        assertThat(repository.bestStreak.first()).isEqualTo(4)
        // 29. und 30.11. verpasst (zwei Tage, kein Joker): am 1.12. ist die Serie 0, der Rekord bleibt.
        assertThat(repository.streak(LocalDate(2026, 12, 1)).current).isEqualTo(0)
        assertThat(repository.bestStreak.first()).isEqualTo(4)
    }

    @Test
    fun R23_positionDefaultsToGenesisAndIsSaved() = runTest {
        assertThat(repository.position.first()).isEqualTo(ReadingPosition.START)
        repository.savePosition(ReadingPosition(43, 3, 16, completedBibleRounds = 1), at(2026, 11, 28))
        assertThat(repository.position.first()).isEqualTo(ReadingPosition(43, 3, 16, completedBibleRounds = 1))
    }

    @Test
    fun importMergesDaysKeepsCompletedAndTakesMaxima() = runTest {
        val existingDone = repository.addReading(LocalDate(2026, 11, 26), 300, at(2026, 11, 26), goalMinutes = 5)
        repository.addReading(nov28, 100, at(2026, 11, 28), goalMinutes = 5)
        repository.streak(LocalDate(2026, 11, 26)) // Rekord 1
        val future = DayRecord(LocalDate(2026, 12, 24), 300, 300, at(2026, 12, 24))
        repository.importProgress(
            days = listOf(
                DayRecord(LocalDate(2026, 11, 26), 300, 50, completedAt = null), // weniger gelesen, nicht geschafft
                DayRecord(nov28, 300, 320, at(2026, 11, 28, 20)), // mehr gelesen und geschafft
                future,
            ),
            position = ReadingPosition(19, 23),
            bestStreak = 8,
            now = at(2026, 11, 28),
        )
        val days = repository.days.first().associateBy { it.date }
        assertThat(days.getValue(LocalDate(2026, 11, 26))).isEqualTo(existingDone)
        assertThat(days.getValue(nov28).readSeconds).isEqualTo(320)
        assertThat(days.getValue(nov28).isCompleted).isTrue()
        // R20: Zukunftstage werden übernommen, zählen aber erst ab Erreichen.
        assertThat(days.getValue(LocalDate(2026, 12, 24))).isEqualTo(future)
        // 26. geschafft, 27. vom Joker überbrückt, 28. geschafft.
        assertThat(repository.streak(nov28).current).isEqualTo(2)
        assertThat(repository.position.first()).isEqualTo(ReadingPosition(19, 23))
        assertThat(repository.bestStreak.first()).isEqualTo(8)
    }
}
