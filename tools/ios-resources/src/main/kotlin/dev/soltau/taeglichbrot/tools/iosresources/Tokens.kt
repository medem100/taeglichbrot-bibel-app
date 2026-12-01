/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

@file:Suppress("MaxLineLength", "MagicNumber") // Erzeugter Swift-Quelltext

package dev.soltau.taeglichbrot.tools.iosresources

import java.util.Locale
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * `design/tokens.json` → `TbTokens.swift` (D66): Farben hell/dunkel, Typo-Skala, Abstände, Radien. Die einzige
 * Stelle mit Farbwerten im iOS-Code (SwiftLint verbietet Farb-Literale anderswo, D65).
 */
object Tokens {
    /** Schriftfamilien aus `type.families`: Display und Bibeltext eingebettet, UI-Text = Systemschrift (D67). */
    private val families = mapOf(
        "display" to "Bricolage Grotesque",
        "serif" to "Newsreader",
        "sans" to null,
    )

    /** Dynamic-Type-Bezug je Stil, damit die Schrift mit der Systemeinstellung wächst (docs/10-ios.md). */
    private fun textStyle(name: String): String = when {
        name.startsWith("display") -> ".largeTitle"
        name.startsWith("verse") -> ".body"
        else -> TEXT_STYLES[name] ?: ".caption2"
    }

    /** iOS-Textstile, deren Größe dem Token am nächsten liegt (Abweichung höchstens 1 pt). */
    private val TEXT_STYLES = mapOf(
        "headline-large" to ".title",
        "headline-medium" to ".title",
        "headline-small" to ".title2",
        "title-large" to ".title2",
        "title-medium" to ".callout",
        "title-small" to ".subheadline",
        "body-large" to ".callout",
        "body-medium" to ".subheadline",
        "body-small" to ".caption",
        "label-large" to ".subheadline",
        "label-medium" to ".caption",
    )

    fun swift(tokensJson: String): String {
        val root = Json.parseToJsonElement(tokensJson).jsonObject
        return buildString {
            appendLine(SWIFT_HEADER)
            appendLine("// Generiert von :tools:ios-resources aus design/tokens.json (D66). Nicht von Hand ändern.")
            appendLine()
            appendLine("import SwiftUI")
            appendLine("import UIKit")
            appendLine()
            appendLine("// swiftlint:disable all")
            appendLine("public enum TbTokens {")
            colors(root)
            typography(root)
            dimensions(root, "spacing", "Spacing")
            dimensions(root, "radius", "Radius")
            appendLine("}")
            appendLine()
            appendLine(HELPERS)
            appendLine("// swiftlint:enable all")
        }
    }

    private fun StringBuilder.colors(root: JsonObject) {
        appendLine("    /// Farbrollen (M3), hell und dunkel. Dynamic Color gibt es nicht.")
        appendLine("    public enum ColorRole {")
        root["color"]!!.jsonObject["tokens"]!!.jsonArray.forEach { token ->
            val obj = token.jsonObject
            val name = obj["name"]!!.jsonPrimitive.content
            val value = obj["value"]!!.jsonObject
            val light = value["light"]!!.jsonPrimitive.content
            val dark = value["dark"]!!.jsonPrimitive.content
            appendLine(
                "        public static let ${Names.camel(name)} = Color(tbLight: ${hex(light)}, dark: ${hex(dark)})",
            )
        }
        appendLine("    }")
        appendLine()
    }

    /** CSS-Farbe `#RRGGBB` oder `#RRGGBBAA` → Swift-Literal `0xRRGGBBAA`. */
    fun hex(value: String): String {
        val digits = value.removePrefix("#").uppercase(Locale.ROOT)
        require(digits.length == 6 || digits.length == 8) { "Farbe $value" }
        return "0x" + if (digits.length == 6) "${digits}FF" else digits
    }

    private fun StringBuilder.typography(root: JsonObject) {
        appendLine("    /// Typo-Skala. Größen in pt; `lineHeight` als Zeilenhöhe, `tracking` als Laufweite.")
        appendLine("    public enum Typography {")
        root["type"]!!.jsonObject["groups"]!!.jsonArray.forEach { group ->
            val family = families.getValue(group.jsonObject["family"]!!.jsonPrimitive.content)
            group.jsonObject["styles"]!!.jsonArray.forEach { style ->
                val s = style.jsonObject
                val name = s["name"]!!.jsonPrimitive.content
                val size = px(s["fontSize"]!!.jsonPrimitive.content)
                val line = px(s["lineHeight"]!!.jsonPrimitive.content)
                val weight = s["fontWeight"]!!.jsonPrimitive.int
                val tracking = px(s["letterSpacing"]!!.jsonPrimitive.content)
                val familyArg = family?.let { "\"$it\"" } ?: "nil"
                val args = "family: $familyArg, size: $size, lineHeight: $line, weight: ${weightName(weight)}, " +
                    "tracking: $tracking, relativeTo: ${textStyle(name)}"
                appendLine(
                    "        public static let ${Names.camel(name)} = TbTextStyle($args)",
                )
            }
        }
        appendLine("    }")
        appendLine()
    }

    private fun StringBuilder.dimensions(root: JsonObject, section: String, type: String) {
        appendLine("    public enum $type {")
        root[section]!!.jsonObject["tokens"]!!.jsonArray.forEach { token ->
            val obj = token.jsonObject
            val name = obj["name"]!!.jsonPrimitive.content
            appendLine(
                "        public static let ${Names.camel(name)}: CGFloat = ${px(obj["value"]!!.jsonPrimitive.content)}",
            )
        }
        appendLine("    }")
        appendLine()
    }

    private fun weightName(weight: Int): String = when (weight) {
        in 0..349 -> ".light"
        in 350..449 -> ".regular"
        in 450..549 -> ".medium"
        in 550..649 -> ".semibold"
        else -> ".bold"
    }

    /** `57px` → `57`, `-1.5px` → `-1.5` (1 px im Design = 1 pt auf iOS). */
    fun px(value: String): String {
        val number = value.removeSuffix("px").trim().toDouble()
        return if (number % 1.0 == 0.0) number.toLong().toString() else number.toString()
    }

    private val HELPERS = """
        /// Ein Textstil aus den Tokens. `family == nil` heißt Systemschrift (SF Pro, D67).
        public struct TbTextStyle: Sendable {
            public let family: String?
            public let size: CGFloat
            public let lineHeight: CGFloat
            public let weight: Font.Weight
            public let tracking: CGFloat
            public let relativeTo: Font.TextStyle

            public init(
                family: String?, size: CGFloat, lineHeight: CGFloat, weight: Font.Weight, tracking: CGFloat,
                relativeTo: Font.TextStyle
            ) {
                self.family = family
                self.size = size
                self.lineHeight = lineHeight
                self.weight = weight
                self.tracking = tracking
                self.relativeTo = relativeTo
            }

            /// Schrift, die mit Dynamic Type skaliert: Markenschriften relativ zum Textstil, UI-Text als iOS-Textstil
            /// (die Größen entsprechen den Tokens bis auf 1 pt, D67).
            public var font: Font {
                if let family {
                    return Font.custom(family, size: size, relativeTo: relativeTo).weight(weight)
                }
                return Font.system(relativeTo, weight: weight)
            }

            /// Zusätzlicher Zeilenabstand, damit die Zeilenhöhe aus den Tokens erreicht wird.
            public var lineSpacing: CGFloat { max(0, lineHeight - size * 1.2) }
        }

        extension Color {
            /// Farbe, die sich mit dem Erscheinungsbild (hell/dunkel) ändert. Werte als 0xRRGGBBAA.
            init(tbLight light: UInt32, dark: UInt32) {
                self.init(uiColor: UIColor { traits in
                    let value = traits.userInterfaceStyle == .dark ? dark : light
                    return UIColor(
                        red: CGFloat((value >> 24) & 0xFF) / 255,
                        green: CGFloat((value >> 16) & 0xFF) / 255,
                        blue: CGFloat((value >> 8) & 0xFF) / 255,
                        alpha: CGFloat(value & 0xFF) / 255
                    )
                })
            }
        }
    """.trimIndent()
}
