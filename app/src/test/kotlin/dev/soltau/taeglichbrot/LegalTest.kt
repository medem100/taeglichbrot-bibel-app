/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test

/** T54: Lizenzliste vollständig (Schriften, Icons, Bibeltext) und mit vollem Lizenztext. */
class LegalTest {
    private val root = File("..").canonicalFile
    private val config = File(root, "config/aboutlibraries")

    private fun json(file: File): JsonObject = Json.parseToJsonElement(file.readText()).jsonObject

    private fun files(dir: String): List<File> = File(config, dir).listFiles().orEmpty().filter {
        it.extension == "json"
    }

    private fun ids(dir: String): List<String> = files(dir).map {
        json(it).let { o -> (o["uniqueId"] ?: o["hash"])!!.jsonPrimitive.content }
    }

    @Test
    fun everyBundledFontIconSetAndTheBibleHaveALicenseEntry() {
        val fonts = File(root, "core/designsystem/src/main/res/font").listFiles().orEmpty().map {
            it.nameWithoutExtension
        }
        assertThat(fonts).isNotEmpty()
        val libraries = ids("libraries")
        fonts.forEach { font ->
            assertWithMessage("Lizenzeintrag für Schrift $font").that(libraries)
                .contains("fonts:${font.replace('_', '-')}")
        }
        assertThat(libraries).containsAtLeast("google:material-symbols", "bible:luther1912")
    }

    @Test
    fun licenseTextsAreComplete() {
        files("licenses").forEach { file ->
            val content = json(file)["content"]!!.jsonPrimitive.content
            val minimum = if (file.nameWithoutExtension == "public-domain") 1 else MIN_LICENSE_TEXT
            assertWithMessage("Volltext in ${file.name}").that(content.length).isAtLeast(minimum)
        }
    }

    private companion object {
        /** Kürzer ist nur ein Verweis, kein Lizenztext (Apache 2.0 und OFL verlangen den Text). */
        const val MIN_LICENSE_TEXT = 1_000
    }
}
