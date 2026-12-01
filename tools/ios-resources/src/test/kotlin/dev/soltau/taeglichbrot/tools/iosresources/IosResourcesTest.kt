/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

@file:Suppress("MaxLineLength") // Erzeugter Swift-Quelltext

package dev.soltau.taeglichbrot.tools.iosresources

import com.google.common.truth.Truth.assertThat
import java.io.File
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test

class IosResourcesTest {
    @Test
    fun placeholdersBecomeIosFormat() {
        assertThat(IosStrings.toIosFormat("%1\$s %2\$d,%3\$d")).isEqualTo("%1\$@ %2\$lld,%3\$lld")
        assertThat(IosStrings.toIosFormat("100 %% sicher")).isEqualTo("100 %% sicher")
        assertThat(
            IosStrings.placeholders("%2\$d von %1\$s"),
        ).containsExactly(Placeholder(1, 's'), Placeholder(2, 'd')).inOrder()
    }

    @Test
    fun androidEscapesAreResolved() {
        assertThat(AndroidStrings.unescape("Los geht\\'s")).isEqualTo("Los geht's")
        assertThat(AndroidStrings.unescape("\"  Rand  \"")).isEqualTo("  Rand  ")
        assertThat(AndroidStrings.unescape("Zeile\\nZwei")).isEqualTo("Zeile\nZwei")
    }

    @Test
    fun pluralsBecomeOneAndOtherTexts() {
        val plural = AndroidString.Plural("status", mapOf("one" to "1 App", "other" to "%1\$d Apps"))
        val strings = catalogValues(IosStrings.catalog(listOf(plural)))
        assertThat(strings).containsExactly("status.one", "1 App", "status.other", "%1\$lld Apps").inOrder()
        assertThat(IosStrings.swift(listOf(plural)))
            .contains(
                "public static func status(_ p1: Int) -> String { format(p1 == 1 ? \"status.one\" : \"status.other\", p1) }",
            )
        val label = AndroidString.Plural("streak", mapOf("one" to "Tag", "other" to "Tage"))
        assertThat(IosStrings.swift(listOf(label)))
            .contains(
                "public static func streak(count: Int) -> String { format(count == 1 ? \"streak.one\" : \"streak.other\") }",
            )
    }

    private fun catalogValues(catalog: kotlinx.serialization.json.JsonObject): Map<String, String> =
        catalog["strings"]!!.jsonObject.mapValues { (_, value) ->
            value.jsonObject["localizations"]!!.jsonObject["de"]!!.jsonObject["stringUnit"]!!
                .jsonObject["value"]!!.jsonPrimitive.content
        }

    @Test
    fun swiftAccessorsHaveTypedParameters() {
        val swift = IosStrings.swift(
            listOf(AndroidString.Text("chapter_title", "%1\$s %2\$d"), AndroidString.Text("action_back", "Zurück")),
        )
        assertThat(swift).contains("public static func chapterTitle(_ p1: String, _ p2: Int) -> String")
        assertThat(swift).contains("public static var actionBack: String { text(\"action_back\") }")
        assertThat(swift).startsWith(SWIFT_HEADER)
    }

    @Test
    fun namesAndValues() {
        assertThat(Names.camel("on-primary-container")).isEqualTo("onPrimaryContainer")
        assertThat(Names.camel("space-1")).isEqualTo("space1")
        assertThat(Names.camel("onb_done_cta")).isEqualTo("onbDoneCta")
        assertThat(Tokens.hex("#785900")).isEqualTo("0x785900FF")
        assertThat(Tokens.hex("#00000066")).isEqualTo("0x00000066")
        assertThat(Tokens.px("-1.5px")).isEqualTo("-1.5")
        assertThat(Tokens.px("57px")).isEqualTo("57")
    }

    @Test
    fun vectorBecomesSvgWithSamePath() {
        val svg = Icons.svg(
            """
            <vector xmlns:android="http://schemas.android.com/apk/res/android" android:viewportWidth="960" android:viewportHeight="960">
              <path android:fillColor="@android:color/white" android:pathData="M1,2L3,4Z"/>
            </vector>
            """.trimIndent(),
        )
        assertThat(svg).contains("viewBox=\"0 0 960 960\"")
        assertThat(svg).contains("<path d=\"M1,2L3,4Z\"")
    }

    /** Alle echten Quellen lassen sich lesen: keine doppelten Schlüssel, jede Farbe und jeder Textstil wird erzeugt. */
    @Test
    fun realSourcesGenerate() {
        val root = generateSequence(File(".").canonicalFile) {
            it.parentFile
        }.first { it.resolve("settings.gradle.kts").exists() }
        val strings = IosResources(root).strings()
        assertThat(strings.map { it.key }).containsAtLeast("app_name", "onb_welcome_cta", "status_locked")
        val tokens = Tokens.swift(root.resolve("design/tokens.json").readText())
        assertThat(tokens).contains("public static let primaryContainer = Color(tbLight: 0xF2B705FF, dark: 0xF2B705FF)")
        assertThat(tokens).contains("public static let verse = TbTextStyle(family: \"Newsreader\"")
    }
}
