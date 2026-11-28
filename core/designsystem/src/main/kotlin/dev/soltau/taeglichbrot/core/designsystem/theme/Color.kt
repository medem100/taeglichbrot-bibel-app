/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Alle Farbrollen aus design/tokens.json (color.tokens). Einzige Datei mit Farbwerten (CLAUDE.md).
// ColorContrastTest vergleicht jede Rolle mit tokens.json und prüft die Kontraste aus design/README.md.

internal val LightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF785900),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF2B705),
    onPrimaryContainer = Color(0xFF251A00),
    secondary = Color(0xFF3E6656),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC0ECD7),
    onSecondaryContainer = Color(0xFF002116),
    tertiary = Color(0xFF2A6953),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFAFF0D4),
    onTertiaryContainer = Color(0xFF002116),
    error = Color(0xFFBA1B17),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD5),
    onErrorContainer = Color(0xFF410001),
    surface = Color(0xFFF8FAF6),
    surfaceDim = Color(0xFFD8DBD7),
    surfaceBright = Color(0xFFF8FAF6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F4F1),
    surfaceContainer = Color(0xFFECEEEB),
    surfaceContainerHigh = Color(0xFFE6E9E5),
    surfaceContainerHighest = Color(0xFFE1E3E0),
    onSurface = Color(0xFF191C1A),
    onSurfaceVariant = Color(0xFF404944),
    outline = Color(0xFF707974),
    outlineVariant = Color(0xFFBFC9C2),
    inverseSurface = Color(0xFF2E312F),
    inverseOnSurface = Color(0xFFEFF1EE),
    inversePrimary = Color(0xFFF9BD14),
    surfaceTint = Color(0xFF785900),
    surfaceVariant = Color(0xFFDBE5DE),
    primaryFixed = Color(0xFFFFDF9D),
    primaryFixedDim = Color(0xFFF9BD14),
    onPrimaryFixed = Color(0xFF251A00),
    onPrimaryFixedVariant = Color(0xFF5B4300),
    secondaryFixed = Color(0xFFC0ECD7),
    secondaryFixedDim = Color(0xFFA4D0BC),
    onSecondaryFixed = Color(0xFF002116),
    onSecondaryFixedVariant = Color(0xFF264E3F),
    tertiaryFixed = Color(0xFFAFF0D4),
    tertiaryFixedDim = Color(0xFF94D4B8),
    onTertiaryFixed = Color(0xFF002116),
    onTertiaryFixedVariant = Color(0xFF09513C),
    scrim = Color(0xFF000000),
    // tokens.json kennt background/onBackground nicht: background = surface, onBackground = onSurface (docs/04).
    background = Color(0xFFF8FAF6),
    onBackground = Color(0xFF191C1A),
)

internal val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFF9BD14),
    onPrimary = Color(0xFF3F2E00),
    primaryContainer = Color(0xFFF2B705),
    onPrimaryContainer = Color(0xFF251A00),
    secondary = Color(0xFFA4D0BC),
    onSecondary = Color(0xFF0C3729),
    secondaryContainer = Color(0xFF264E3F),
    onSecondaryContainer = Color(0xFFC0ECD7),
    tertiary = Color(0xFF94D4B8),
    onTertiary = Color(0xFF003828),
    tertiaryContainer = Color(0xFF09513C),
    onTertiaryContainer = Color(0xFFAFF0D4),
    error = Color(0xFFFFB4AA),
    onError = Color(0xFF690003),
    errorContainer = Color(0xFF930005),
    onErrorContainer = Color(0xFFFFDAD5),
    surface = Color(0xFF00170F),
    surfaceDim = Color(0xFF00170F),
    surfaceBright = Color(0xFF243E34),
    surfaceContainerLowest = Color(0xFF00120A),
    surfaceContainerLow = Color(0xFF052017),
    surfaceContainer = Color(0xFF09241B),
    surfaceContainerHigh = Color(0xFF142F25),
    surfaceContainerHighest = Color(0xFF1F3A2F),
    onSurface = Color(0xFFE1E3E0),
    onSurfaceVariant = Color(0xFFBFC9C2),
    outline = Color(0xFF89938D),
    outlineVariant = Color(0xFF404944),
    inverseSurface = Color(0xFFE1E3E0),
    inverseOnSurface = Color(0xFF2E312F),
    inversePrimary = Color(0xFF785900),
    surfaceTint = Color(0xFFF9BD14),
    surfaceVariant = Color(0xFF404944),
    primaryFixed = Color(0xFFFFDF9D),
    primaryFixedDim = Color(0xFFF9BD14),
    onPrimaryFixed = Color(0xFF251A00),
    onPrimaryFixedVariant = Color(0xFF5B4300),
    secondaryFixed = Color(0xFFC0ECD7),
    secondaryFixedDim = Color(0xFFA4D0BC),
    onSecondaryFixed = Color(0xFF002116),
    onSecondaryFixedVariant = Color(0xFF264E3F),
    tertiaryFixed = Color(0xFFAFF0D4),
    tertiaryFixedDim = Color(0xFF94D4B8),
    onTertiaryFixed = Color(0xFF002116),
    onTertiaryFixedVariant = Color(0xFF09513C),
    scrim = Color(0xFF000000),
    // tokens.json kennt background/onBackground nicht: background = surface, onBackground = onSurface (docs/04).
    background = Color(0xFF00170F),
    onBackground = Color(0xFFE1E3E0),
)

/** Feste Markenfarben (Logo, Splash, Hero-Flächen). In hell und dunkel gleich. */
@Immutable
public data class BrandColors(val gold: Color, val forest: Color)

internal val DefaultBrandColors: BrandColors = BrandColors(gold = Color(0xFFF2B705), forest = Color(0xFF12372A))

public val LocalBrandColors: ProvidableCompositionLocal<BrandColors> =
    staticCompositionLocalOf { DefaultBrandColors }
