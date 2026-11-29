/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.model

/** Altes oder Neues Testament. */
public enum class Testament { Old, New }

/** Ein Buch der Bibel (1..66, kanonische Reihenfolge, Namen nach docs/03-datenmodell.md). */
public data class Book(
    val id: Int,
    val name: String,
    val shortName: String,
    val testament: Testament,
    val chapterCount: Int,
)

/** Ein Kapitel, z. B. Johannes 3 = ChapterRef(43, 3). */
public data class ChapterRef(val bookId: Int, val chapter: Int) {
    init {
        require(bookId in FIRST_BOOK..LAST_BOOK) { "bookId $bookId außerhalb 1..66" }
        require(chapter >= 1) { "chapter $chapter < 1" }
    }

    public companion object {
        public const val FIRST_BOOK: Int = 1
        public const val LAST_BOOK: Int = 66
    }
}

/** Eine Stelle, z. B. Matthäus 4,4 = VerseRef(40, 4, 4). Textform `40:4:4` wie in verses_of_the_day.txt. */
public data class VerseRef(val bookId: Int, val chapter: Int, val verse: Int) {
    val chapterRef: ChapterRef get() = ChapterRef(bookId, chapter)

    override fun toString(): String = "$bookId:$chapter:$verse"

    public companion object {
        /** Liest `buch:kapitel:vers`, z. B. `43:3:16`. */
        public fun parse(text: String): VerseRef {
            val parts = text.trim().split(":")
            require(parts.size == PARTS) { "Stelle »$text« ist nicht buch:kapitel:vers" }
            val (book, chapter, verse) = parts.map { it.toInt() }
            return VerseRef(book, chapter, verse)
        }

        private const val PARTS = 3
    }
}

/** Ein Vers mit Text (Luther 1912). */
public data class Verse(val ref: VerseRef, val text: String)
