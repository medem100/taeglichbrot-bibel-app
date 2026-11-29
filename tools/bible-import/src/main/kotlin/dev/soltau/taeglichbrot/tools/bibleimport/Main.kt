/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.bibleimport

import java.io.File
import java.security.MessageDigest
import java.time.LocalDate
import kotlin.system.exitProcess

/** Herkunft der Quelle (docs/03-datenmodell.md, tools/bible-import/SOURCE.md). */
internal object Source {
    const val PATH = "tools/bible-import/source/deu-luther1912.osis.xml"
    const val SHA256 = "5df33f4bf3e086b6490b467cf8ddbf4cf95126b2826efaddf17b223ddd07f92b"
    const val URL = "https://raw.githubusercontent.com/seven1m/open-bibles/master/deu-luther1912.osis.xml"
    const val FIXES = "tools/bible-import/quote_fixes.tsv"
    const val SCHEMA = "shared/bible/schemas/dev.soltau.taeglichbrot.core.bible.db.BibleDatabase/1.json"
    const val OUTPUT = "core/bible/src/main/assets/bible/luther1912.db"
}

private const val BOOK_COLUMN = 6

internal fun sha256(file: File): String = MessageDigest.getInstance("SHA-256")
    .digest(file.readBytes())
    .joinToString("") { "%02x".format(it) }

/**
 * Erzeugt `luther1912.db` aus der eingecheckten OSIS-Quelle. Lädt nichts herunter.
 * Aufruf aus dem Projektordner: `./gradlew :tools:bible-import:run`.
 */
fun main() {
    val root = File(".").absoluteFile
    try {
        run(root)
    } catch (e: ImportException) {
        System.err.println("Import abgebrochen: ${e.message}")
        exitProcess(1)
    }
}

@Suppress("ThrowsCount") // jede Prüfung bricht mit eigener Meldung ab
private fun run(root: File) {
    val source = File(root, Source.PATH)
    if (!source.isFile) throw ImportException("Quelle fehlt: ${source.path}")
    val hash = sha256(source)
    if (hash != Source.SHA256) throw ImportException("SHA-256 der Quelle ist $hash, erwartet ${Source.SHA256}")

    val document = source.inputStream().buffered().use { OsisParser.parse(it) }
    println("Quelle: ${document.description} · ${document.rights}")

    val fixes = QuoteFixes.load(File(root, Source.FIXES))
    val bible = BibleBuilder.build(document, fixes)
    println("Anführungszeichen (nach ${fixes.size} Korrekturen):")
    BibleBuilder.quoteBalance(bible).filter { it.open + it.close > 0 }.forEach {
        println(
            "  ${it.bookOsisId.padEnd(BOOK_COLUMN)} „${it.open} “${it.close}" +
                if (it.balanced) "" else "  UNPAARIG ${it.unpairedVerses}",
        )
    }

    val problems = Validator.problems(bible)
    if (problems.isNotEmpty()) throw ImportException("Validierung fehlgeschlagen:\n" + problems.joinToString("\n"))

    val meta = mapOf(
        "source_url" to Source.URL,
        "source_sha256" to hash,
        "source_format" to "OSIS 2.1.1",
        "source_origin" to "Zefania XML / seven1m/open-bibles",
        "imported_at" to LocalDate.now().toString(),
        "translation" to "Luther 1912",
        "license" to "Public Domain",
    )
    val output = File(root, Source.OUTPUT)
    DatabaseWriter.write(bible, File(root, Source.SCHEMA), meta, output)
    println(
        "Geschrieben: ${output.path} (${bible.books.size} Bücher, ${bible.verses.size} Verse, ${output.length()} Byte)",
    )
}
