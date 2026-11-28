/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.bibleimport

/** Pflichtprüfungen vor dem Schreiben der Datenbank (docs/03-datenmodell.md, »Validierung«). */
internal object Validator {
    const val BOOKS = 66
    const val CHAPTERS = 1189
    const val VERSES = 31_171

    private val forbidden = listOf('"', '\'', '<')

    /** Gibt alle Verstöße zurück; leer heißt gültig. */
    fun problems(bible: CleanBible): List<String> = buildList {
        if (bible.books.size != BOOKS) add("${bible.books.size} Bücher statt $BOOKS")
        val chapters = bible.verses.map { it.bookId to it.chapter }.toSet()
        if (chapters.size != CHAPTERS) add("${chapters.size} Kapitel statt $CHAPTERS")
        if (bible.verses.size != VERSES) add("${bible.verses.size} Verse statt $VERSES")
        bible.books.forEach { book ->
            val present = chapters.filter { it.first == book.info.id }.map { it.second }.toSet()
            val missing = (1..book.chapterCount).toSet() - present
            if (missing.isNotEmpty()) add("${book.info.osisId}: Kapitel ohne Vers $missing")
        }
        val keys = bible.verses.map { Triple(it.bookId, it.chapter, it.verse) }
        if (keys.size != keys.toSet().size) add("Doppelte Verse")
        bible.verses.forEach { verse ->
            if (verse.text.isBlank()) add("${verse.osisId} ist leer")
            forbidden.filter { it in verse.text }.forEach { add("${verse.osisId} enthält »$it«") }
        }
        BibleBuilder.quoteBalance(bible).filterNot { it.balanced }.forEach {
            add("${it.bookOsisId}: Anführungszeichen „${it.open} “${it.close}, unpaarig in ${it.unpairedVerses}")
        }
        addAll(samples(bible))
    }

    // Stichproben mit festen Stellen aus docs/03-datenmodell.md.
    @Suppress("MagicNumber")
    private fun samples(bible: CleanBible): List<String> = buildList {
        fun check(label: String, text: String?, ok: (String) -> Boolean) {
            if (text == null || !ok(text)) add("Stichprobe $label: »$text«")
        }
        check("1. Mose 1,1", bible.verse(1, 1, 1)) { it == "Am Anfang schuf Gott Himmel und Erde." }
        check("1. Mose 2,14", bible.verse(1, 2, 14)) { "Hiddekel, das fließt" in it }
        check("Johannes 3,16", bible.verse(43, 3, 16)) { it.startsWith("Also hat Gott die Welt geliebt") }
        check("Matthäus 4,4", bible.verse(40, 4, 4)) { "„Der Mensch lebt nicht vom Brot allein" in it }
        check("Psalm 23,1", bible.verse(19, 23, 1)) { it.startsWith("Ein Psalm Davids.") }
        if (bible.books.firstOrNull { it.info.osisId == "Joel" }?.chapterCount !=
            JOEL_CHAPTERS
        ) {
            add("Joel hat nicht $JOEL_CHAPTERS Kapitel")
        }
        if (bible.books.firstOrNull { it.info.osisId == "Mal" }?.chapterCount !=
            MALACHI_CHAPTERS
        ) {
            add("Maleachi hat nicht $MALACHI_CHAPTERS Kapitel")
        }
    }

    private const val JOEL_CHAPTERS = 4
    private const val MALACHI_CHAPTERS = 3
}
