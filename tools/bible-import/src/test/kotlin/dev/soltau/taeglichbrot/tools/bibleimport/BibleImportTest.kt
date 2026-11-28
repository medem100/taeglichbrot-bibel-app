/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.bibleimport

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class BibleImportTest {
    private fun fixture(name: String) = OsisParser.parse(javaClass.getResourceAsStream("/fixtures/$name")!!)

    private val small = fixture("small.osis.xml")
    private val bible = BibleBuilder.build(small, QuoteFixes(emptyMap()))

    @Test
    fun parserReadsBooksChaptersAndVersesFromOsisId() {
        assertThat(small.verses.map { it.osisId })
            .containsExactly("Gen.1.1", "Gen.1.2", "Gen.1.3", "Gen.1.4", "Gen.1.5", "John.3.16").inOrder()
        assertThat(bible.verse(43, 3, 16)).startsWith("Also hat Gott")
        assertThat(bible.book("John").chapterCount).isEqualTo(3)
    }

    @Test
    fun headerGoesToLogOnly() {
        assertThat(small.description).isEqualTo("Kleine Testbibel")
        assertThat(small.rights).isEqualTo("Public Domain")
        assertThat(bible.verses.none { "Testbibel" in it.text }).isTrue()
    }

    @Test
    fun noteContentIsDroppedAndSpaceBeforeCommaRemoved() {
        assertThat(bible.verse(1, 1, 2)).isEqualTo("Der Strom heißt Hiddekel, das fließt.")
    }

    @Test
    fun quotesBecomeGermanAcrossVerseBoundaries() {
        assertThat(bible.verse(1, 1, 3)).isEqualTo("Und Gott sprach: „Es werde Licht!")
        assertThat(bible.verse(1, 1, 4)).startsWith("Und es ward Licht“, sprach er.")
        assertThat(BibleBuilder.quoteBalance(bible).all { it.balanced }).isTrue()
    }

    @Test
    fun quoteAfterParenthesisOpens() {
        assertThat(bible.verse(43, 3, 16)).isEqualTo("Also hat Gott die Welt geliebt (sagt er: „so sehr“).")
    }

    @Test
    fun apostropheBecomesTypographic() {
        assertThat(bible.verse(1, 1, 4)).endsWith("Juda’s Stab ist’s.")
    }

    @Test
    fun nonBreakingSpacesAndWhitespaceRunsCollapse() {
        assertThat(bible.verse(1, 1, 5)).isEqualTo("Ein Tag, ein Abend.")
    }

    @Test
    fun unknownElementInVerseAborts() {
        val error = assertThrows(ImportException::class.java) { fixture("unknown-element.osis.xml") }
        assertThat(error).hasMessageThat().contains("Gen.1.1")
        assertThat(error).hasMessageThat().contains("<hi>")
    }

    @Test
    fun unbalancedQuotesAreReported() {
        val broken = OsisDocument(
            listOf(RawVerse("Gen.1.1", "Gen", 1, 1, "Er sprach: \"Ja.")),
            rights = null,
            description = null,
        )
        val balance = BibleBuilder.quoteBalance(BibleBuilder.build(broken, QuoteFixes(emptyMap()))).single()
        assertThat(balance.balanced).isFalse()
    }

    @Test
    fun quoteFixMayOnlyTouchQuotes() {
        val fixes = QuoteFixes.parse(listOf("# Kommentar", "Gen.1.1\tEr sprach: \"Ja.\"\tschließendes ergänzt"))
        assertThat(fixes.apply("Gen.1.1", "Er sprach: \"Ja.")).isEqualTo("Er sprach: \"Ja.\"")
        assertThrows(ImportException::class.java) { fixes.apply("Gen.1.1", "Er sagte: \"Ja.") }
    }

    @Test
    fun quoteFixForUnknownVerseAborts() {
        val fixes = QuoteFixes.parse(listOf("Gen.99.1\tx\ty"))
        assertThrows(ImportException::class.java) { BibleBuilder.build(small, fixes) }
    }

    @Test
    fun catalogHasAll66OsisIdsOnce() {
        val ids = BookCatalog.books.map { it.osisId }
        assertThat(ids).hasSize(66)
        assertThat(ids.toSet()).hasSize(66)
        assertThat(BookCatalog.books.map { it.id }).isEqualTo((1..66).toList())
        assertThat(BookCatalog.byOsisId("Ps").name).isEqualTo("Psalm")
        assertThat(BookCatalog.byOsisId("Matt").testament).isEqualTo("NT")
        assertThat(BookCatalog.byOsisId("Mal").testament).isEqualTo("AT")
    }

    @Test
    fun validatorRejectsIncompleteBible() {
        assertThat(Validator.problems(bible)).isNotEmpty()
    }
}
