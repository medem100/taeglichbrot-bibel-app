/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.bibleimport

import java.io.InputStream
import javax.xml.stream.XMLInputFactory
import javax.xml.stream.XMLStreamConstants
import javax.xml.stream.XMLStreamReader

/** Ein Fehler, der den Import abbricht. */
internal class ImportException(message: String) : Exception(message)

/** Vers aus der Quelle: Text noch roh (Notizen schon entfernt, sonst unverändert). */
internal data class RawVerse(
    val osisId: String,
    val bookOsisId: String,
    val chapter: Int,
    val verse: Int,
    val text: String,
)

/** Ergebnis des Parsers. [rights] und [description] stammen aus dem Header und gehen nur ins Log. */
internal data class OsisDocument(val verses: List<RawVerse>, val rights: String?, val description: String?)

/**
 * Streaming-Parser für die OSIS-Datei (docs/03-datenmodell.md, L9):
 * Bücher aus `<div type="book">`, Kapitel und Verse aus der `osisID`, `<note>` wird mit Inhalt verworfen,
 * der Header wird übersprungen. Jedes andere Element in einem Vers bricht den Import ab.
 */
internal object OsisParser {
    fun parse(input: InputStream): OsisDocument {
        val factory = XMLInputFactory.newInstance().apply {
            setProperty(XMLInputFactory.SUPPORT_DTD, false)
            setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false)
        }
        val reader = factory.createXMLStreamReader(input, Charsets.UTF_8.name())
        try {
            return State(reader).run()
        } finally {
            reader.close()
        }
    }

    private class State(private val reader: XMLStreamReader) {
        private val verses = mutableListOf<RawVerse>()
        private var rights: String? = null
        private var description: String? = null
        private var book: String? = null

        fun run(): OsisDocument {
            while (reader.hasNext()) {
                if (reader.next() == XMLStreamConstants.START_ELEMENT) startElement()
            }
            return OsisDocument(verses, rights, description)
        }

        private fun startElement() {
            when (reader.localName) {
                "header" -> readHeader()

                "div" -> if (reader.getAttributeValue(null, "type") == "book") {
                    book = reader.getAttributeValue(null, "osisID")
                }

                "verse" -> verses += readVerse()
            }
        }

        private fun readHeader() {
            var depth = 1
            while (depth > 0) {
                when (reader.next()) {
                    XMLStreamConstants.START_ELEMENT -> {
                        depth++
                        when (reader.localName) {
                            "rights" -> rights = reader.elementText.also { depth-- }
                            "description" -> description = reader.elementText.also { depth-- }
                        }
                    }

                    XMLStreamConstants.END_ELEMENT -> depth--
                }
            }
        }

        @Suppress("ThrowsCount") // jede Abweichung in der Quelle bricht mit eigener Meldung ab
        private fun readVerse(): RawVerse {
            val osisId = reader.getAttributeValue(null, "osisID")
                ?: throw ImportException("<verse> ohne osisID")
            val parts = osisId.split(".")
            if (parts.size != OSIS_ID_PARTS) throw ImportException("Ungültige osisID »$osisId«")
            val currentBook = book ?: throw ImportException("Vers $osisId steht in keinem Buch")
            if (parts[0] != currentBook) throw ImportException("Vers $osisId steht im Buch $currentBook")
            val text = StringBuilder()
            while (true) {
                when (reader.next()) {
                    XMLStreamConstants.CHARACTERS, XMLStreamConstants.CDATA, XMLStreamConstants.SPACE ->
                        text.append(reader.text)

                    XMLStreamConstants.START_ELEMENT -> when (reader.localName) {
                        "note" -> skipNote(osisId)
                        else -> throw ImportException("Unbekanntes Element <${reader.localName}> in $osisId")
                    }

                    XMLStreamConstants.END_ELEMENT -> break
                }
            }
            return RawVerse(osisId, currentBook, parts[1].toInt(), parts[2].toInt(), text.toString())
        }

        /** Notizen sind spätere Erklärungen, kein Bibeltext: Inhalt verwerfen. */
        private fun skipNote(osisId: String) {
            while (true) {
                when (reader.next()) {
                    XMLStreamConstants.START_ELEMENT ->
                        throw ImportException("Unbekanntes Element <${reader.localName}> in <note> von $osisId")

                    XMLStreamConstants.END_ELEMENT -> return
                }
            }
        }
    }

    private const val OSIS_ID_PARTS = 3
}
