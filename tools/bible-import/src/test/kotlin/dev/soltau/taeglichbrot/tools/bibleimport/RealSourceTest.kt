/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.bibleimport

import com.google.common.truth.Truth.assertThat
import java.io.File
import org.junit.Test

/** Die eingecheckte Quelle samt Korrekturen besteht die komplette Validierung (wie beim echten Import). */
class RealSourceTest {
    private val root = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, Source.PATH).isFile }

    @Test
    fun sourceHashMatches() {
        assertThat(sha256(File(root, Source.PATH))).isEqualTo(Source.SHA256)
    }

    @Test
    fun fullSourceValidates() {
        val document = File(root, Source.PATH).inputStream().buffered().use { OsisParser.parse(it) }
        val bible = BibleBuilder.build(document, QuoteFixes.load(File(root, Source.FIXES)))
        assertThat(Validator.problems(bible)).isEmpty()
        assertThat(bible.verse(19, 23, 1)).startsWith("Ein Psalm Davids.")
    }
}
