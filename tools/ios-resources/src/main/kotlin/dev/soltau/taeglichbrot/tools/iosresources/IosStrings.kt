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
 *
 * Plurale werden zu zwei einfachen Texten `<key>.one` und `<key>.other`; `L10n` wählt anhand der Zahl (Deutsch:
 * `one` genau bei 1). Pluralvarianten im String Catalog verlangen die Zahl in jeder Form, Android-Texte wie
 * »1 App wartet« oder »Tag am Stück gelesen« haben sie aber nicht.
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
            flatten(strings).forEach { entry ->
                putJsonObject(entry.key) {
                    put("extractionState", "manual")
                    putJsonObject("localizations") {
                        putJsonObject("de") {
                            unit(entry.value)
                        }
                    }
                }
            }
        }
        put("version", "1.0")
    }

    /** Plurale als `<key>.one`/`<key>.other`, sortiert nach Schlüssel. */
    fun flatten(strings: List<AndroidString>): List<AndroidString.Text> = strings.flatMap { entry ->
        when (entry) {
            is AndroidString.Text -> listOf(entry)

            is AndroidString.Plural -> {
                val other = entry.forms["other"] ?: error("Plural ${entry.key} ohne other")
                listOf(
                    AndroidString.Text("${entry.key}.one", entry.forms["one"] ?: other),
                    AndroidString.Text("${entry.key}.other", other),
                )
            }
        }
    }.sortedBy { it.key }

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
        strings.sortedBy { it.key }.forEach { appendLine(accessor(it)) }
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

    /**
     * Plural-Zugriff: Ist `%1$d` die Zahl, steuert sie die Form (`statusLocked(3)`), sonst kommt `count:` davor
     * (`streakLabel(count: 1)`).
     */
    private fun pluralAccessor(name: String, key: String, params: List<Placeholder>): String {
        val countIsFirst = params.firstOrNull()?.let { it.position == 1 && it.type == 'd' } == true
        val signature = buildList {
            if (!countIsFirst) add("count: Int")
            params.forEach { add("_ p${it.position}: ${if (it.type == 's') "String" else "Int"}") }
        }.joinToString(", ")
        val count = if (countIsFirst) "p1" else "count"
        val args = params.joinToString("") { ", p${it.position}" }
        val choice = "$count == 1 ? \"$key.one\" : \"$key.other\""
        return "    public static func $name($signature) -> String { format($choice$args) }"
    }

    private fun accessor(entry: AndroidString): String {
        val sample = when (entry) {
            is AndroidString.Text -> entry.value
            is AndroidString.Plural -> entry.forms["other"] ?: entry.forms.values.first()
        }
        val params = placeholders(sample)
        val name = Names.camel(entry.key)
        val doc = "    /// ${sample.replace('\n', ' ')}\n"
        if (entry is AndroidString.Plural) return doc + pluralAccessor(name, entry.key, params)
        if (params.isEmpty()) return doc + "    public static var $name: String { text(\"${entry.key}\") }"
        val signature = params.joinToString(", ") { "_ p${it.position}: ${if (it.type == 's') "String" else "Int"}" }
        val args = params.joinToString(", ") { "p${it.position}" }
        return doc + "    public static func $name($signature) -> String { format(\"${entry.key}\", $args) }"
    }
}
