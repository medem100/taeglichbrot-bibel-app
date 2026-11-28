/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.bibleimport

/** Ein Buch: OSIS-Kürzel in der Quelle, Name und Kurzname für die App (docs/03-datenmodell.md, »Buchnamen«). */
internal data class BookInfo(
    val id: Int,
    val osisId: String,
    val name: String,
    val shortName: String,
    val testament: String,
)

/** Die 66 Bücher in kanonischer Reihenfolge (id 1..66). Namen kommen von hier, nicht aus der Quelldatei. */
internal object BookCatalog {
    private const val FIRST_NEW_TESTAMENT_BOOK = 40

    val books: List<BookInfo> = listOf(
        Triple("Gen", "1. Mose", "1Mo"),
        Triple("Exod", "2. Mose", "2Mo"),
        Triple("Lev", "3. Mose", "3Mo"),
        Triple("Num", "4. Mose", "4Mo"),
        Triple("Deut", "5. Mose", "5Mo"),
        Triple("Josh", "Josua", "Jos"),
        Triple("Judg", "Richter", "Ri"),
        Triple("Ruth", "Rut", "Rut"),
        Triple("1Sam", "1. Samuel", "1Sam"),
        Triple("2Sam", "2. Samuel", "2Sam"),
        Triple("1Kgs", "1. Könige", "1Kön"),
        Triple("2Kgs", "2. Könige", "2Kön"),
        Triple("1Chr", "1. Chronik", "1Chr"),
        Triple("2Chr", "2. Chronik", "2Chr"),
        Triple("Ezra", "Esra", "Esra"),
        Triple("Neh", "Nehemia", "Neh"),
        Triple("Esth", "Ester", "Est"),
        Triple("Job", "Hiob", "Hiob"),
        Triple("Ps", "Psalm", "Ps"),
        Triple("Prov", "Sprüche", "Spr"),
        Triple("Eccl", "Prediger", "Pred"),
        Triple("Song", "Hoheslied", "Hld"),
        Triple("Isa", "Jesaja", "Jes"),
        Triple("Jer", "Jeremia", "Jer"),
        Triple("Lam", "Klagelieder", "Klgl"),
        Triple("Ezek", "Hesekiel", "Hes"),
        Triple("Dan", "Daniel", "Dan"),
        Triple("Hos", "Hosea", "Hos"),
        Triple("Joel", "Joel", "Joel"),
        Triple("Amos", "Amos", "Am"),
        Triple("Obad", "Obadja", "Obd"),
        Triple("Jonah", "Jona", "Jona"),
        Triple("Mic", "Micha", "Mi"),
        Triple("Nah", "Nahum", "Nah"),
        Triple("Hab", "Habakuk", "Hab"),
        Triple("Zeph", "Zefanja", "Zef"),
        Triple("Hag", "Haggai", "Hag"),
        Triple("Zech", "Sacharja", "Sach"),
        Triple("Mal", "Maleachi", "Mal"),
        Triple("Matt", "Matthäus", "Mt"),
        Triple("Mark", "Markus", "Mk"),
        Triple("Luke", "Lukas", "Lk"),
        Triple("John", "Johannes", "Joh"),
        Triple("Acts", "Apostelgeschichte", "Apg"),
        Triple("Rom", "Römer", "Röm"),
        Triple("1Cor", "1. Korinther", "1Kor"),
        Triple("2Cor", "2. Korinther", "2Kor"),
        Triple("Gal", "Galater", "Gal"),
        Triple("Eph", "Epheser", "Eph"),
        Triple("Phil", "Philipper", "Phil"),
        Triple("Col", "Kolosser", "Kol"),
        Triple("1Thess", "1. Thessalonicher", "1Thess"),
        Triple("2Thess", "2. Thessalonicher", "2Thess"),
        Triple("1Tim", "1. Timotheus", "1Tim"),
        Triple("2Tim", "2. Timotheus", "2Tim"),
        Triple("Titus", "Titus", "Tit"),
        Triple("Phlm", "Philemon", "Phlm"),
        Triple("Heb", "Hebräer", "Hebr"),
        Triple("Jas", "Jakobus", "Jak"),
        Triple("1Pet", "1. Petrus", "1Petr"),
        Triple("2Pet", "2. Petrus", "2Petr"),
        Triple("1John", "1. Johannes", "1Joh"),
        Triple("2John", "2. Johannes", "2Joh"),
        Triple("3John", "3. Johannes", "3Joh"),
        Triple("Jude", "Judas", "Jud"),
        Triple("Rev", "Offenbarung", "Offb"),
    ).mapIndexed { index, (osisId, name, shortName) ->
        val id = index + 1
        BookInfo(id, osisId, name, shortName, if (id < FIRST_NEW_TESTAMENT_BOOK) "AT" else "NT")
    }

    private val byOsisId: Map<String, BookInfo> = books.associateBy { it.osisId }

    fun byOsisId(osisId: String): BookInfo =
        byOsisId[osisId] ?: throw ImportException("Unbekanntes OSIS-Buch »$osisId«")
}
