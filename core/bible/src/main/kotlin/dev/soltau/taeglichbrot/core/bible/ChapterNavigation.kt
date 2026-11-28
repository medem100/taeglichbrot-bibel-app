/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.bible

import dev.soltau.taeglichbrot.core.model.Book
import dev.soltau.taeglichbrot.core.model.ChapterRef

/** Kapitel vor und zurück über Buchgrenzen, mit Rundlauf Offenbarung 22 ↔ 1. Mose 1 (D07). Reine Funktionen. */
internal object ChapterNavigation {
    fun next(books: List<Book>, ref: ChapterRef): ChapterRef {
        val book = books.byId(ref.bookId)
        require(ref.chapter <= book.chapterCount) { "$ref gibt es nicht" }
        return when {
            ref.chapter < book.chapterCount -> ChapterRef(ref.bookId, ref.chapter + 1)
            ref.bookId < books.size -> ChapterRef(ref.bookId + 1, 1)
            else -> ChapterRef(books.first().id, 1)
        }
    }

    fun previous(books: List<Book>, ref: ChapterRef): ChapterRef {
        val book = books.byId(ref.bookId)
        require(ref.chapter <= book.chapterCount) { "$ref gibt es nicht" }
        return when {
            ref.chapter > 1 -> ChapterRef(ref.bookId, ref.chapter - 1)
            ref.bookId > 1 -> books.byId(ref.bookId - 1).let { ChapterRef(it.id, it.chapterCount) }
            else -> books.last().let { ChapterRef(it.id, it.chapterCount) }
        }
    }

    private fun List<Book>.byId(id: Int): Book = first { it.id == id }
}

/** Vers des Tages: derselbe für alle am selben Tag, wechselt um Mitternacht (F04). */
internal object VerseOfTheDay {
    fun index(epochDay: Long, size: Int): Int {
        require(size > 0) { "Liste ist leer" }
        return Math.floorMod(epochDay, size.toLong()).toInt()
    }
}
