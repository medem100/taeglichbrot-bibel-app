/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.bibleimport

/** Ein bereinigter Vers, fertig für die Datenbank. */
internal data class CleanVerse(val bookId: Int, val chapter: Int, val verse: Int, val osisId: String, val text: String)

/** Ein Buch mit Kapitelzahl. */
internal data class CleanBook(val info: BookInfo, val chapterCount: Int)

internal data class CleanBible(val books: List<CleanBook>, val verses: List<CleanVerse>) {
    fun verse(bookId: Int, chapter: Int, verse: Int): String? =
        verses.firstOrNull { it.bookId == bookId && it.chapter == chapter && it.verse == verse }?.text

    fun book(osisId: String): CleanBook = books.first { it.info.osisId == osisId }
}

/** Bilanz der Anführungszeichen eines Buchs. */
internal data class QuoteBalance(
    val bookOsisId: String,
    val open: Int,
    val close: Int,
    val unpairedVerses: List<String>,
) {
    val balanced: Boolean get() = open == close && unpairedVerses.isEmpty()
}

/** Parser-Ergebnis → bereinigte Bibel (Leerzeichen, Korrekturen, Anführungszeichen). */
internal object BibleBuilder {
    fun build(document: OsisDocument, fixes: QuoteFixes): CleanBible {
        fixes.requireAllUsed(document.verses.map { it.osisId }.toSet())
        val verses = document.verses.map { raw ->
            val book = BookCatalog.byOsisId(raw.bookOsisId)
            val normalized = fixes.apply(raw.osisId, TextCleaner.normalizeWhitespace(raw.text))
            CleanVerse(book.id, raw.chapter, raw.verse, raw.osisId, TextCleaner.typographicQuotes(normalized))
        }
        val books = verses.groupBy { it.bookId }.map { (bookId, bookVerses) ->
            CleanBook(BookCatalog.books[bookId - 1], bookVerses.maxOf { it.chapter })
        }.sortedBy { it.info.id }
        return CleanBible(books, verses)
    }

    /**
     * Prüft je Buch, ob `„` und `“` sich abwechseln (auch über Versgrenzen) und gleich oft vorkommen.
     * Meldet die Verse, an denen die Folge bricht.
     */
    fun quoteBalance(bible: CleanBible): List<QuoteBalance> = bible.books.map { book ->
        var open = false
        var opens = 0
        var closes = 0
        val unpaired = mutableListOf<String>()
        bible.verses.filter { it.bookId == book.info.id }.forEach { verse ->
            verse.text.forEach { char ->
                when (char) {
                    TextCleaner.OPEN_QUOTE -> {
                        opens++
                        if (open) unpaired += verse.osisId
                        open = true
                    }

                    TextCleaner.CLOSE_QUOTE -> {
                        closes++
                        if (!open) unpaired += verse.osisId
                        open = false
                    }
                }
            }
        }
        QuoteBalance(book.info.osisId, opens, closes, unpaired.distinct())
    }
}
