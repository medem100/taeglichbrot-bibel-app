/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.bible

import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.model.Book
import dev.soltau.taeglichbrot.core.model.ChapterRef
import dev.soltau.taeglichbrot.core.model.Testament
import org.junit.Assert.assertThrows
import org.junit.Test

class ChapterNavigationTest {
    private val books = (1..66).map { id ->
        Book(id, "Buch $id", "B$id", if (id < 40) Testament.Old else Testament.New, if (id == 66) 22 else 3)
    }

    @Test
    fun nextWithinBook() {
        assertThat(ChapterNavigation.next(books, ChapterRef(43, 2))).isEqualTo(ChapterRef(43, 3))
    }

    @Test
    fun nextCrossesBookBoundary() {
        assertThat(ChapterNavigation.next(books, ChapterRef(1, 3))).isEqualTo(ChapterRef(2, 1))
    }

    @Test
    fun nextAfterRevelation22IsGenesis1() {
        assertThat(ChapterNavigation.next(books, ChapterRef(66, 22))).isEqualTo(ChapterRef(1, 1))
    }

    @Test
    fun previousWithinBook() {
        assertThat(ChapterNavigation.previous(books, ChapterRef(43, 3))).isEqualTo(ChapterRef(43, 2))
    }

    @Test
    fun previousCrossesBookBoundaryToLastChapter() {
        assertThat(ChapterNavigation.previous(books, ChapterRef(2, 1))).isEqualTo(ChapterRef(1, 3))
    }

    @Test
    fun previousBeforeGenesis1IsRevelation22() {
        assertThat(ChapterNavigation.previous(books, ChapterRef(1, 1))).isEqualTo(ChapterRef(66, 22))
    }

    @Test
    fun unknownChapterIsRejected() {
        assertThrows(IllegalArgumentException::class.java) { ChapterNavigation.next(books, ChapterRef(1, 4)) }
    }

    @Test
    fun verseOfTheDayIndexWrapsAndStaysPositive() {
        assertThat(VerseOfTheDay.index(0, 126)).isEqualTo(0)
        assertThat(VerseOfTheDay.index(127, 126)).isEqualTo(1)
        assertThat(VerseOfTheDay.index(-1, 126)).isEqualTo(125)
    }
}
