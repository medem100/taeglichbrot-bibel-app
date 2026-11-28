/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** Erscheinungsbild aus den Einstellungen (F07). */
public enum class ThemeMode { System, Light, Dark }

/**
 * Theme von Täglich Brot nach design/tokens.json. Dynamic Color gibt es nicht (CLAUDE.md).
 * [fontStep] skaliert nur den Bibeltext ([LocalVerseTypography]); die Bedienoberfläche folgt der System-Schrift.
 */
@Composable
public fun TaeglichBrotTheme(
    themeMode: ThemeMode = ThemeMode.System,
    fontStep: ReadingFontStep = ReadingFontStep.Normal,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    SystemBarAppearance(dark)
    val verseTypography = remember(fontStep) { verseTypographyFor(fontStep) }
    CompositionLocalProvider(
        LocalBrandColors provides DefaultBrandColors,
        LocalSpacing provides Spacing(),
        LocalVerseTypography provides verseTypography,
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            motionScheme = MotionScheme.standard(),
            shapes = TbShapes,
            typography = TbTypography,
            content = content,
        )
    }
}

/** Edge-to-edge: Symbole der Status- und Navigationsleiste passend zum gewählten Erscheinungsbild. */
@Composable
private fun SystemBarAppearance(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}

/** Kurzer Zugriff auf die Tokens, die M3 nicht kennt. */
public object TbTheme {
    public val brand: BrandColors
        @Composable get() = LocalBrandColors.current

    public val spacing: Spacing
        @Composable get() = LocalSpacing.current

    public val verse: VerseTypography
        @Composable get() = LocalVerseTypography.current
}
