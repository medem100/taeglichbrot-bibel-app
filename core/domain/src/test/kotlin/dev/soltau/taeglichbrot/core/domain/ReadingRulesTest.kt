/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.domain

import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.domain.TestClock.Companion.BERLIN
import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.ReadingPosition
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toInstant
import org.junit.Assert.assertThrows
import org.junit.Test

class ReadingRulesTest {
    /** Kapitelzahlen Luther 1912 (1. Mose 50 … Offenbarung 22), gekürzt auf die Werte, die die Tests brauchen. */
    private val chapterCounts = List(66) { index ->
        when (index) {
            0 -> 50
            65 -> 22
            else -> 4
        }
    }

    @Test
    fun R05_timerCountsOnlyWhileResumedAndScreenOn() {
        assertThat(ReadingRules.isCounting(resumed = true, screenOn = true)).isTrue()
        assertThat(ReadingRules.isCounting(resumed = false, screenOn = true)).isFalse()
        assertThat(ReadingRules.isCounting(resumed = true, screenOn = false)).isFalse()
    }

    @Test
    fun R06_sessionAcrossMidnightCountsForStartDay() {
        // Start 23:58, Ende 00:03 → 5 Minuten zählen für gestern.
        val nov28 = LocalDate(2026, 11, 28)
        val startElapsed = 1_000_000L
        val session = ReadingSession(day = nov28, startElapsedMs = startElapsed)
        val seconds = session.countedSeconds(startElapsed + 5 * 60_000)
        assertThat(seconds).isEqualTo(300)
        val yesterday = DayRules.addReading(DayRecord(nov28, 300), seconds, local(2026, 11, 29, 0, 3).toInstant(BERLIN))
        assertThat(yesterday.isCompleted).isTrue()
        // Der neue Tag ist davon nicht frei.
        assertThat(DayRules.isCompleted(yesterday, LocalDate(2026, 11, 29))).isFalse()
    }

    @Test
    fun R06a_sessionIsCappedAtSixtyMinutesAndMonotonic() {
        val session = ReadingSession(LocalDate(2026, 11, 28), startElapsedMs = 0)
        assertThat(session.countedSeconds(3 * 60 * 60 * 1000L)).isEqualTo(ReadingSession.MAX_SECONDS)
        assertThat(session.countedSeconds(-5_000)).isEqualTo(0)
        assertThat(session.countedSeconds(1_999)).isEqualTo(1)
    }

    @Test
    fun R06a_persistEveryFiveSecondsLosesAtMostFiveSeconds() {
        assertThat(ReadingRules.shouldPersist(lastPersistElapsedMs = 0, nowElapsedMs = 4_999)).isFalse()
        assertThat(ReadingRules.shouldPersist(lastPersistElapsedMs = 0, nowElapsedMs = 5_000)).isTrue()
        val session = ReadingSession(LocalDate(2026, 11, 28), startElapsedMs = 0)
        assertThat(session.unsavedSeconds(5_000)).isEqualTo(5)
        val saved = session.persisted(5_000)
        assertThat(saved.unsavedSeconds(7_000)).isEqualTo(2)
        assertThat(saved.unsavedSeconds(5_000)).isEqualTo(0)
    }

    @Test
    fun R06a_dstChangeDoesNotChangeMeasuredTime() {
        // Gemessen wird monoton: 10 Minuten Lesen über die Zeitumstellung (25.10.2026, 02:55–02:05) bleiben 10 Minuten.
        val session = ReadingSession(LocalDate(2026, 10, 25), startElapsedMs = 50_000)
        assertThat(session.countedSeconds(50_000 + 10 * 60_000)).isEqualTo(600)
    }

    @Test
    fun R23_positionSavedAtMostOncePerSecond() {
        assertThat(ReadingRules.shouldSavePosition(lastSaveElapsedMs = null, nowElapsedMs = 0)).isTrue()
        assertThat(ReadingRules.shouldSavePosition(lastSaveElapsedMs = 1_000, nowElapsedMs = 1_999)).isFalse()
        assertThat(ReadingRules.shouldSavePosition(lastSaveElapsedMs = 1_000, nowElapsedMs = 2_000)).isTrue()
        assertThat(ReadingRules.scrolledTo(ReadingPosition(43, 3), 16)).isEqualTo(ReadingPosition(43, 3, 16))
        assertThrows(IllegalArgumentException::class.java) { ReadingRules.scrolledTo(ReadingPosition(43, 3), 0) }
    }

    @Test
    fun R24_nextChapterOnlyViaButtonStartsAtVerseOne() {
        val position = ReadingPosition(bookId = 43, chapter = 3, verse = 21)
        assertThat(ReadingRules.nextChapter(position, chapterCounts)).isEqualTo(ReadingPosition(43, 4, 1))
    }

    @Test
    fun R25_lastChapterLeadsToNextBook() {
        assertThat(
            ReadingRules.nextChapter(ReadingPosition(1, 50, 26), chapterCounts),
        ).isEqualTo(ReadingPosition(2, 1, 1))
    }

    @Test
    fun R25_afterRevelation22ComesGenesis1AndRoundsIncrease() {
        val end = ReadingPosition(bookId = 66, chapter = 22, verse = 21, completedBibleRounds = 2)
        assertThat(ReadingRules.nextChapter(end, chapterCounts))
            .isEqualTo(ReadingPosition(bookId = 1, chapter = 1, verse = 1, completedBibleRounds = 3))
    }

    @Test
    fun R25_unknownPositionIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            ReadingRules.nextChapter(ReadingPosition(1, 51), chapterCounts)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ReadingRules.nextChapter(ReadingPosition(67, 1), chapterCounts)
        }
    }

    @Test
    fun R26_changingStartKeepsRounds() {
        val position = ReadingPosition(bookId = 19, chapter = 23, verse = 4, completedBibleRounds = 1)
        assertThat(ReadingRules.changeStart(position, bookId = 43, chapter = 1))
            .isEqualTo(ReadingPosition(43, 1, 1, completedBibleRounds = 1))
    }
}
