/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.bible

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import dev.soltau.taeglichbrot.core.model.ChapterRef
import dev.soltau.taeglichbrot.core.model.Testament
import dev.soltau.taeglichbrot.core.model.VerseRef
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Die eingecheckte luther1912.db öffnet sich mit Room createFromAsset (Pflicht-Test aus docs/03, L8). */
@RunWith(RobolectricTestRunner::class)
class BibleDatabaseTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val repository = BibleModule.createBibleRepository(context)

    @Test
    fun genesis1v1IsReadableFromAsset() = runTest {
        val verse = repository.verse(VerseRef(1, 1, 1))
        assertThat(verse?.text).isEqualTo("Am Anfang schuf Gott Himmel und Erde.")
    }

    @Test
    fun booksMatchLutherCounting() = runTest {
        val books = repository.books()
        assertThat(books).hasSize(66)
        assertThat(books.sumOf { it.chapterCount }).isEqualTo(1189)
        assertThat(repository.book(29).chapterCount).isEqualTo(4) // Joel
        assertThat(repository.book(39).chapterCount).isEqualTo(3) // Maleachi
        assertThat(repository.book(19).name).isEqualTo("Psalm")
        assertThat(repository.book(40).testament).isEqualTo(Testament.New)
    }

    @Test
    fun chapterReturnsVersesInOrder() = runTest {
        val john3 = repository.chapter(ChapterRef(43, 3))
        assertThat(john3).hasSize(36)
        assertThat(john3.map { it.ref.verse }).isEqualTo((1..36).toList())
        assertThat(john3[15].text).startsWith("Also hat Gott die Welt geliebt")
    }

    @Test
    fun navigationUsesRealChapterCounts() = runTest {
        assertThat(repository.nextChapter(ChapterRef(1, 50))).isEqualTo(ChapterRef(2, 1))
        assertThat(repository.previousChapter(ChapterRef(1, 1))).isEqualTo(ChapterRef(66, 22))
        assertThat(repository.nextChapter(ChapterRef(66, 22))).isEqualTo(ChapterRef(1, 1))
    }

    @Test
    fun everyVerseOfTheDayExistsInDatabase() = runTest {
        val text = context.assets.open("bible/verses_of_the_day.txt").bufferedReader().use { it.readText() }
        val refs = parseVerseRefs(text)
        assertThat(refs.size).isAtLeast(120)
        assertThat(refs.toSet()).hasSize(refs.size)
        refs.forEach { ref -> assertWithMessage("$ref").that(repository.verse(ref)).isNotNull() }
    }

    @Test
    fun verseOfTheDayIsStablePerDayAndChangesNextDay() = runTest {
        val today = repository.verseOfTheDay(20_000)
        assertThat(repository.verseOfTheDay(20_000)).isEqualTo(today)
        assertThat(repository.verseOfTheDay(20_001)).isNotEqualTo(today)
    }
}
