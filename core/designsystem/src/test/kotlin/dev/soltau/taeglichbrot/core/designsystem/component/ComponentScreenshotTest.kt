/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.component

import com.github.takahirom.roborazzi.captureRoboImage
import dev.soltau.taeglichbrot.core.designsystem.catalog.TbCatalogSections
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Screenshots aller Komponenten hell, dunkel und mit 200 % Schrift (T13). Die Bilder liegen unter
 * src/test/snapshots/ und werden vor dem Abhaken einer UI-Aufgabe angesehen (CLAUDE.md).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class ComponentScreenshotTest(private val section: String, private val mode: Mode) {
    enum class Mode(val qualifiers: String, val fontScale: Float) {
        Light("+notnight", 1f),
        Dark("+night", 1f),
        Font200("+notnight", 2f),
    }

    @Test
    fun capture() {
        RuntimeEnvironment.setQualifiers(mode.qualifiers)
        RuntimeEnvironment.setFontScale(mode.fontScale)
        val content = TbCatalogSections.first { it.name == section }.content
        captureRoboImage("src/test/snapshots/${fileName(section)}_${mode.name.lowercase()}.png") { content() }
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> =
            TbCatalogSections.flatMap { section -> Mode.entries.map { arrayOf<Any>(section.name, it) } }

        private fun fileName(section: String): String = section.substringBefore(",").trim()
    }
}
