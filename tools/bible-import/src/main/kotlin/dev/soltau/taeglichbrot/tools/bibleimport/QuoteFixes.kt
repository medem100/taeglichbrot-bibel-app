/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.bibleimport

import java.io.File

/**
 * Korrekturen für unpaarige Anführungszeichen aus `quote_fixes.tsv`.
 *
 * Format: eine Zeile pro Vers, Tabulator-getrennt `osisID`, korrigierter Text (mit geraden Anführungszeichen, nach
 * der Leerzeichen-Bereinigung), Kommentar. Zeilen mit `#` am Anfang sind Kommentare. Eine Korrektur darf nur
 * Anführungszeichen hinzufügen, entfernen oder verschieben, nie ein Wort ändern: Ohne Anführungszeichen müssen
 * Vorlage und Korrektur gleich sein.
 */
internal class QuoteFixes(private val fixes: Map<String, String>) {
    val size: Int get() = fixes.size

    /** Wendet die Korrektur an. [normalized] ist der Text nach [TextCleaner.normalizeWhitespace]. */
    fun apply(osisId: String, normalized: String): String {
        val fixed = fixes[osisId] ?: return normalized
        if (fixed.withoutQuotes() != normalized.withoutQuotes()) {
            throw ImportException("Korrektur für $osisId ändert mehr als Anführungszeichen")
        }
        if (fixed == normalized) throw ImportException("Korrektur für $osisId ist überflüssig")
        return fixed
    }

    /** Alle Korrekturen müssen auf einen echten Vers treffen. */
    fun requireAllUsed(osisIds: Set<String>) {
        val unknown = fixes.keys - osisIds
        if (unknown.isNotEmpty()) throw ImportException("Korrekturen für unbekannte Verse: $unknown")
    }

    private fun String.withoutQuotes() = replace("\"", "").replace(" ", "")

    companion object {
        private const val COLUMNS = 3

        fun load(file: File): QuoteFixes = parse(file.readLines(Charsets.UTF_8))

        fun parse(lines: List<String>): QuoteFixes {
            val fixes = lines
                .filter { it.isNotBlank() && !it.startsWith("#") }
                .associate { line ->
                    val columns = line.split('\t')
                    if (columns.size != COLUMNS) throw ImportException("quote_fixes.tsv: »$line« hat nicht 3 Spalten")
                    columns[0] to columns[1]
                }
            return QuoteFixes(fixes)
        }
    }
}
