/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

@file:Suppress("MaxLineLength") // Erzeugter Swift-Quelltext

package dev.soltau.taeglichbrot.tools.iosresources

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

/** Platzhalter eines Textes in Reihenfolge: `s` (Text) oder `d` (Zahl). */
data class Placeholder(val position: Int, val type: Char)

/**
 * Wandelt Android-Texte in einen String Catalog (`Localizable.xcstrings`) und typsichere Swift-Zugriffe (`L10n`).
 * Platzhalter: `%1$s` → `%1$@`, `%1$d` → `%1$lld`, `%%` bleibt.
 */
object IosStrings {
    private val placeholder = Regex("""%(\d+)\$([sd])""")

    fun toIosFormat(android: String): String = placeholder.replace(android) {
        val (position, type) = it.destructured
        if (type == "s") "%$position\$@" else "%$position\$lld"
    }

    fun placeholders(android: String): List<Placeholder> = placeholder.findAll(android)
        .map { Placeholder(it.groupValues[1].toInt(), it.groupValues[2].single()) }
        .distinctBy { it.position }
        .sortedBy { it.position }
        .toList()

    fun catalog(strings: List<AndroidString>): JsonObject = buildJsonObject {
        put("sourceLanguage", "de")
        putJsonObject("strings") {
            strings.sortedBy { it.key }.forEach { entry ->
                putJsonObject(entry.key) {
                    put("extractionState", "manual")
                    putJsonObject("localizations") {
                        putJsonObject("de") {
                            when (entry) {
                                is AndroidString.Text -> unit(entry.value)

                                is AndroidString.Plural -> putJsonObject("variations") {
                                    putJsonObject("plural") {
                                        entry.forms.toSortedMap().forEach { (quantity, value) ->
                                            putJsonObject(quantity) { unit(value) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        put("version", "1.0")
    }

    private fun kotlinx.serialization.json.JsonObjectBuilder.unit(value: String) {
        putJsonObject("stringUnit") {
            put("state", "translated")
            put("value", toIosFormat(value))
        }
    }

    /** `L10n.swift`: eine Funktion oder Eigenschaft je Schlüssel, Parameter nach den Platzhaltern. */
    fun swift(strings: List<AndroidString>): String = buildString {
        appendLine(SWIFT_HEADER)
        appendLine("// Generiert von :tools:ios-resources aus den Android-strings.xml (D66). Nicht von Hand ändern.")
        appendLine()
        appendLine("import Foundation")
        appendLine()
        appendLine("// swiftlint:disable all")
        appendLine("public enum L10n {")
        strings.sortedBy { it.key }.forEach { entry ->
            val sample = when (entry) {
                is AndroidString.Text -> entry.value
                is AndroidString.Plural -> entry.forms["other"] ?: entry.forms.values.first()
            }
            val params = placeholders(sample)
            val name = Names.camel(entry.key)
            appendLine("    /// ${sample.replace("\n", " ")}")
            if (params.isEmpty()) {
                appendLine("    public static var $name: String { text(\"${entry.key}\") }")
            } else {
                val signature = params.joinToString(", ") {
                    "_ p${it.position}: ${if (it.type == 's') "String" else "Int"}"
                }
                val args = params.joinToString(", ") { "p${it.position}" }
                appendLine("    public static func $name($signature) -> String { format(\"${entry.key}\", $args) }")
            }
        }
        appendLine()
        appendLine("    /// Bundle mit `Localizable.xcstrings`; Erweiterungen setzen hier ihr eigenes Bundle.")
        appendLine("    public static var bundle: Bundle = .main")
        appendLine()
        appendLine("    private static func text(_ key: String) -> String {")
        appendLine("        NSLocalizedString(key, bundle: bundle, comment: \"\")")
        appendLine("    }")
        appendLine()
        appendLine("    private static func format(_ key: String, _ args: CVarArg...) -> String {")
        appendLine("        String(format: text(key), locale: Locale(identifier: \"de_DE\"), arguments: args)")
        appendLine("    }")
        appendLine("}")
        appendLine("// swiftlint:enable all")
    }
}
