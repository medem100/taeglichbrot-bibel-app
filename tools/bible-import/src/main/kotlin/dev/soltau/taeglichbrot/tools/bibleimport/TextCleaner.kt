/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.bibleimport

/**
 * Bereinigung nach docs/03-datenmodell.md. Am Wortlaut wird sonst nichts verändert (»daß« bleibt »daß«).
 */
internal object TextCleaner {
    private val whitespace = Regex("[\\s\\u00A0]+")
    private val spaceBeforePunctuation = Regex(" +([,.;:!?])")
    private val openingContext = setOf(' ', '(', ':')

    const val OPEN_QUOTE = '„'
    const val CLOSE_QUOTE = '“'
    const val APOSTROPHE = '’'

    /** Geschützte Leerzeichen und Whitespace-Läufe → ein Leerzeichen, trimmen, kein Leerzeichen vor Satzzeichen. */
    fun normalizeWhitespace(text: String): String =
        text.replace(whitespace, " ").trim().replace(spaceBeforePunctuation, "$1")

    /**
     * Gerade Anführungszeichen → deutsche: nach Textanfang, Leerzeichen, `(` oder `:` wird `„`, sonst `“`.
     * Apostroph `'` → `’`.
     */
    fun typographicQuotes(text: String): String = buildString(text.length) {
        text.forEachIndexed { index, char ->
            when (char) {
                '"' -> append(if (index == 0 || text[index - 1] in openingContext) OPEN_QUOTE else CLOSE_QUOTE)
                '\'' -> append(APOSTROPHE)
                else -> append(char)
            }
        }
    }

    fun clean(text: String): String = typographicQuotes(normalizeWhitespace(text))
}
