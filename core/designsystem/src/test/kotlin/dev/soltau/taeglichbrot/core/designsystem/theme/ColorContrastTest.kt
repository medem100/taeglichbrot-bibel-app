/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test

/**
 * Prüft Color.kt gegen design/tokens.json (jede Rolle, hell und dunkel) und die Lesbarkeits-Tabelle aus
 * design/README.md (WCAG AA: ≥ 4,5:1 für Text, ≥ 3:1 für Rahmen).
 */
class ColorContrastTest {
    @Test
    fun everyTokenMatchesColorScheme() {
        val tokens = Json.parseToJsonElement(tokensFile().readText())
            .jsonObject.getValue("color").jsonObject.getValue("tokens").jsonArray
        assertThat(tokens).isNotEmpty()
        tokens.map { it.jsonObject }.forEach { token ->
            val name = token.getValue("name").jsonPrimitive.content
            val value = token.getValue("value").jsonObject
            listOf("light" to LightColors, "dark" to DarkColors).forEach { (theme, scheme) ->
                val expected = parseHex(value.getValue(theme).jsonPrimitive.content)
                val actual = colorFor(name, scheme)
                assertWithMessage("$name ($theme)").that(actual).isEqualTo(expected)
            }
        }
    }

    @Test
    fun backgroundEqualsSurface() {
        listOf(LightColors, DarkColors).forEach { scheme ->
            assertThat(scheme.background).isEqualTo(scheme.surface)
            assertThat(scheme.onBackground).isEqualTo(scheme.onSurface)
        }
    }

    @Test
    fun textPairsReachAa() {
        listOf(LightColors, DarkColors).forEach { s ->
            assertContrast("onPrimary/primary", s.onPrimary, s.primary, TEXT)
            assertContrast("onPrimaryContainer/primaryContainer", s.onPrimaryContainer, s.primaryContainer, TEXT)
            assertContrast("onSurface/surface", s.onSurface, s.surface, TEXT)
            assertContrast("onSurfaceVariant/surface", s.onSurfaceVariant, s.surface, TEXT)
            assertContrast("primary/surface", s.primary, s.surface, TEXT)
            assertContrast(
                "onSecondaryContainer/secondaryContainer",
                s.onSecondaryContainer,
                s.secondaryContainer,
                TEXT,
            )
            assertContrast("onErrorContainer/errorContainer", s.onErrorContainer, s.errorContainer, TEXT)
            assertContrast("onSurface/surfaceContainerHigh", s.onSurface, s.surfaceContainerHigh, TEXT)
        }
        assertContrast("brandGold/brandForest", DefaultBrandColors.gold, DefaultBrandColors.forest, TEXT)
    }

    @Test
    fun outlineReachesThreeToOne() {
        listOf(LightColors, DarkColors).forEach { s ->
            assertContrast("outline/surface", s.outline, s.surface, BORDER)
        }
    }

    @Test
    fun goldIsNeverReadableTextOnLightSurface() {
        // design/README.md: brand-gold und primary-container nie als Textfarbe auf hellem Grund.
        assertThat(contrast(LightColors.primaryContainer, LightColors.surface)).isLessThan(TEXT)
    }

    private fun assertContrast(label: String, foreground: Color, background: Color, minimum: Double) {
        assertWithMessage(label).that(contrast(foreground, background)).isAtLeast(minimum)
    }

    private companion object {
        const val TEXT = 4.5
        const val BORDER = 3.0

        fun contrast(a: Color, b: Color): Double {
            val la = a.luminance().toDouble()
            val lb = b.luminance().toDouble()
            return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
        }

        fun parseHex(hex: String): Color = Color(0xFF000000 or hex.removePrefix("#").toLong(16))

        fun tokensFile(): File = generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "design/tokens.json") }
            .first { it.isFile }

        @Suppress("CyclomaticComplexMethod")
        fun colorFor(name: String, s: ColorScheme): Color = when (name) {
            "primary" -> s.primary
            "on-primary" -> s.onPrimary
            "primary-container" -> s.primaryContainer
            "on-primary-container" -> s.onPrimaryContainer
            "secondary" -> s.secondary
            "on-secondary" -> s.onSecondary
            "secondary-container" -> s.secondaryContainer
            "on-secondary-container" -> s.onSecondaryContainer
            "tertiary" -> s.tertiary
            "on-tertiary" -> s.onTertiary
            "tertiary-container" -> s.tertiaryContainer
            "on-tertiary-container" -> s.onTertiaryContainer
            "error" -> s.error
            "on-error" -> s.onError
            "error-container" -> s.errorContainer
            "on-error-container" -> s.onErrorContainer
            "surface" -> s.surface
            "surface-dim" -> s.surfaceDim
            "surface-bright" -> s.surfaceBright
            "surface-container-lowest" -> s.surfaceContainerLowest
            "surface-container-low" -> s.surfaceContainerLow
            "surface-container" -> s.surfaceContainer
            "surface-container-high" -> s.surfaceContainerHigh
            "surface-container-highest" -> s.surfaceContainerHighest
            "on-surface" -> s.onSurface
            "on-surface-variant" -> s.onSurfaceVariant
            "outline" -> s.outline
            "outline-variant" -> s.outlineVariant
            "inverse-surface" -> s.inverseSurface
            "inverse-on-surface" -> s.inverseOnSurface
            "inverse-primary" -> s.inversePrimary
            "surface-tint" -> s.surfaceTint
            "surface-variant" -> s.surfaceVariant
            "primary-fixed" -> s.primaryFixed
            "primary-fixed-dim" -> s.primaryFixedDim
            "on-primary-fixed" -> s.onPrimaryFixed
            "on-primary-fixed-variant" -> s.onPrimaryFixedVariant
            "secondary-fixed" -> s.secondaryFixed
            "secondary-fixed-dim" -> s.secondaryFixedDim
            "on-secondary-fixed" -> s.onSecondaryFixed
            "on-secondary-fixed-variant" -> s.onSecondaryFixedVariant
            "tertiary-fixed" -> s.tertiaryFixed
            "tertiary-fixed-dim" -> s.tertiaryFixedDim
            "on-tertiary-fixed" -> s.onTertiaryFixed
            "on-tertiary-fixed-variant" -> s.onTertiaryFixedVariant
            "scrim" -> s.scrim
            "brand-gold" -> DefaultBrandColors.gold
            "brand-forest" -> DefaultBrandColors.forest
            else -> error("Unbekannte Farbrolle in tokens.json: $name")
        }
    }
}
