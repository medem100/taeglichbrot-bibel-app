/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.bible

import dev.soltau.taeglichbrot.core.bible.db.BibleDao
import dev.soltau.taeglichbrot.core.bible.db.BookEntity
import dev.soltau.taeglichbrot.core.bible.db.VerseEntity
import dev.soltau.taeglichbrot.core.model.Book
import dev.soltau.taeglichbrot.core.model.ChapterRef
import dev.soltau.taeglichbrot.core.model.Testament
import dev.soltau.taeglichbrot.core.model.Verse
import dev.soltau.taeglichbrot.core.model.VerseRef
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * [BibleRepository] über Room. Die 66 Bücher werden einmal geladen und im Speicher gehalten.
 * [verseRefs] liefert die Stellen für den Vers des Tages (aus dem Asset `verses_of_the_day.txt`).
 */
internal class RoomBibleRepository(private val dao: BibleDao, private val verseRefs: suspend () -> List<VerseRef>) :
    BibleRepository {
    private val mutex = Mutex()
    private var cachedBooks: List<Book>? = null
    private var cachedRefs: List<VerseRef>? = null

    override suspend fun books(): List<Book> = mutex.withLock {
        cachedBooks ?: dao.books().map { it.toModel() }.also { cachedBooks = it }
    }

    override suspend fun book(id: Int): Book = books().first { it.id == id }

    override suspend fun chapter(ref: ChapterRef): List<Verse> =
        dao.chapter(ref.bookId, ref.chapter).map { it.toModel() }

    override suspend fun verse(ref: VerseRef): Verse? = dao.verse(ref.bookId, ref.chapter, ref.verse)?.toModel()

    override suspend fun nextChapter(ref: ChapterRef): ChapterRef = ChapterNavigation.next(books(), ref)

    override suspend fun previousChapter(ref: ChapterRef): ChapterRef = ChapterNavigation.previous(books(), ref)

    override suspend fun verseOfTheDay(epochDay: Long): Verse {
        val refs = mutex.withLock { cachedRefs ?: verseRefs().also { cachedRefs = it } }
        val ref = refs[VerseOfTheDay.index(epochDay, refs.size)]
        return checkNotNull(verse(ref)) { "Vers des Tages $ref fehlt in der Datenbank" }
    }
}

private fun BookEntity.toModel() = Book(
    id = id,
    name = name,
    shortName = shortName,
    testament = if (testament == "AT") Testament.Old else Testament.New,
    chapterCount = chapterCount,
)

private fun VerseEntity.toModel() = Verse(VerseRef(bookId, chapter, verse), text)

/** Liest `verses_of_the_day.txt`: eine Stelle pro Zeile, `#` leitet Kommentare ein. */
internal fun parseVerseRefs(text: String): List<VerseRef> = text.lineSequence()
    .map { it.trim() }
    .filter { it.isNotEmpty() && !it.startsWith("#") }
    .map { VerseRef.parse(it) }
    .toList()
