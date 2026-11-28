package dev.taeglichbrot.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Erzeugt aus tokens.json des Design Systems »Täglich Brot · M3« (Palette Weizenfeld).
// Nicht von Hand ändern, sondern tokens.json anpassen und neu erzeugen.

internal val primaryLight = Color(0xFF785900)
internal val onPrimaryLight = Color(0xFFFFFFFF)
internal val primaryContainerLight = Color(0xFFF2B705)
internal val onPrimaryContainerLight = Color(0xFF251A00)
internal val secondaryLight = Color(0xFF3E6656)
internal val onSecondaryLight = Color(0xFFFFFFFF)
internal val secondaryContainerLight = Color(0xFFC0ECD7)
internal val onSecondaryContainerLight = Color(0xFF002116)
internal val tertiaryLight = Color(0xFF2A6953)
internal val onTertiaryLight = Color(0xFFFFFFFF)
internal val tertiaryContainerLight = Color(0xFFAFF0D4)
internal val onTertiaryContainerLight = Color(0xFF002116)
internal val errorLight = Color(0xFFBA1B17)
internal val onErrorLight = Color(0xFFFFFFFF)
internal val errorContainerLight = Color(0xFFFFDAD5)
internal val onErrorContainerLight = Color(0xFF410001)
internal val surfaceLight = Color(0xFFF8FAF6)
internal val surfaceDimLight = Color(0xFFD8DBD7)
internal val surfaceBrightLight = Color(0xFFF8FAF6)
internal val surfaceContainerLowestLight = Color(0xFFFFFFFF)
internal val surfaceContainerLowLight = Color(0xFFF2F4F1)
internal val surfaceContainerLight = Color(0xFFECEEEB)
internal val surfaceContainerHighLight = Color(0xFFE6E9E5)
internal val surfaceContainerHighestLight = Color(0xFFE1E3E0)
internal val onSurfaceLight = Color(0xFF191C1A)
internal val onSurfaceVariantLight = Color(0xFF404944)
internal val outlineLight = Color(0xFF707974)
internal val outlineVariantLight = Color(0xFFBFC9C2)
internal val inverseSurfaceLight = Color(0xFF2E312F)
internal val inverseOnSurfaceLight = Color(0xFFEFF1EE)
internal val inversePrimaryLight = Color(0xFFF9BD14)
internal val surfaceTintLight = Color(0xFF785900)
internal val surfaceVariantLight = Color(0xFFDBE5DE)
internal val primaryFixedLight = Color(0xFFFFDF9D)
internal val primaryFixedDimLight = Color(0xFFF9BD14)
internal val onPrimaryFixedLight = Color(0xFF251A00)
internal val onPrimaryFixedVariantLight = Color(0xFF5B4300)
internal val secondaryFixedLight = Color(0xFFC0ECD7)
internal val secondaryFixedDimLight = Color(0xFFA4D0BC)
internal val onSecondaryFixedLight = Color(0xFF002116)
internal val onSecondaryFixedVariantLight = Color(0xFF264E3F)
internal val tertiaryFixedLight = Color(0xFFAFF0D4)
internal val tertiaryFixedDimLight = Color(0xFF94D4B8)
internal val onTertiaryFixedLight = Color(0xFF002116)
internal val onTertiaryFixedVariantLight = Color(0xFF09513C)
internal val scrimLight = Color(0xFF000000)

internal val primaryDark = Color(0xFFF9BD14)
internal val onPrimaryDark = Color(0xFF3F2E00)
internal val primaryContainerDark = Color(0xFFF2B705)
internal val onPrimaryContainerDark = Color(0xFF251A00)
internal val secondaryDark = Color(0xFFA4D0BC)
internal val onSecondaryDark = Color(0xFF0C3729)
internal val secondaryContainerDark = Color(0xFF264E3F)
internal val onSecondaryContainerDark = Color(0xFFC0ECD7)
internal val tertiaryDark = Color(0xFF94D4B8)
internal val onTertiaryDark = Color(0xFF003828)
internal val tertiaryContainerDark = Color(0xFF09513C)
internal val onTertiaryContainerDark = Color(0xFFAFF0D4)
internal val errorDark = Color(0xFFFFB4AA)
internal val onErrorDark = Color(0xFF690003)
internal val errorContainerDark = Color(0xFF930005)
internal val onErrorContainerDark = Color(0xFFFFDAD5)
internal val surfaceDark = Color(0xFF00170F)
internal val surfaceDimDark = Color(0xFF00170F)
internal val surfaceBrightDark = Color(0xFF243E34)
internal val surfaceContainerLowestDark = Color(0xFF00120A)
internal val surfaceContainerLowDark = Color(0xFF052017)
internal val surfaceContainerDark = Color(0xFF09241B)
internal val surfaceContainerHighDark = Color(0xFF142F25)
internal val surfaceContainerHighestDark = Color(0xFF1F3A2F)
internal val onSurfaceDark = Color(0xFFE1E3E0)
internal val onSurfaceVariantDark = Color(0xFFBFC9C2)
internal val outlineDark = Color(0xFF89938D)
internal val outlineVariantDark = Color(0xFF404944)
internal val inverseSurfaceDark = Color(0xFFE1E3E0)
internal val inverseOnSurfaceDark = Color(0xFF2E312F)
internal val inversePrimaryDark = Color(0xFF785900)
internal val surfaceTintDark = Color(0xFFF9BD14)
internal val surfaceVariantDark = Color(0xFF404944)
internal val primaryFixedDark = Color(0xFFFFDF9D)
internal val primaryFixedDimDark = Color(0xFFF9BD14)
internal val onPrimaryFixedDark = Color(0xFF251A00)
internal val onPrimaryFixedVariantDark = Color(0xFF5B4300)
internal val secondaryFixedDark = Color(0xFFC0ECD7)
internal val secondaryFixedDimDark = Color(0xFFA4D0BC)
internal val onSecondaryFixedDark = Color(0xFF002116)
internal val onSecondaryFixedVariantDark = Color(0xFF264E3F)
internal val tertiaryFixedDark = Color(0xFFAFF0D4)
internal val tertiaryFixedDimDark = Color(0xFF94D4B8)
internal val onTertiaryFixedDark = Color(0xFF002116)
internal val onTertiaryFixedVariantDark = Color(0xFF09513C)
internal val scrimDark = Color(0xFF000000)

/** Markenfarben außerhalb der M3-Rollen (Logo, Werbung). In der UI immer über die Rollen gehen. */
object BrandColors {
    val gold = Color(0xFFF2B705)  // brand-gold
    val forest = Color(0xFF12372A)  // brand-forest
}

val LightColors = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,
    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,
    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,
    error = errorLight,
    onError = onErrorLight,
    errorContainer = errorContainerLight,
    onErrorContainer = onErrorContainerLight,
    surface = surfaceLight,
    surfaceDim = surfaceDimLight,
    surfaceBright = surfaceBrightLight,
    surfaceContainerLowest = surfaceContainerLowestLight,
    surfaceContainerLow = surfaceContainerLowLight,
    surfaceContainer = surfaceContainerLight,
    surfaceContainerHigh = surfaceContainerHighLight,
    surfaceContainerHighest = surfaceContainerHighestLight,
    onSurface = onSurfaceLight,
    onSurfaceVariant = onSurfaceVariantLight,
    outline = outlineLight,
    outlineVariant = outlineVariantLight,
    inverseSurface = inverseSurfaceLight,
    inverseOnSurface = inverseOnSurfaceLight,
    inversePrimary = inversePrimaryLight,
    surfaceTint = surfaceTintLight,
    surfaceVariant = surfaceVariantLight,
    scrim = scrimLight,
    background = surfaceLight,
    onBackground = onSurfaceLight,
)

val DarkColors = darkColorScheme(
    primary = primaryDark,
    onPrimary = onPrimaryDark,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,
    secondary = secondaryDark,
    onSecondary = onSecondaryDark,
    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,
    tertiary = tertiaryDark,
    onTertiary = onTertiaryDark,
    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,
    error = errorDark,
    onError = onErrorDark,
    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,
    surface = surfaceDark,
    surfaceDim = surfaceDimDark,
    surfaceBright = surfaceBrightDark,
    surfaceContainerLowest = surfaceContainerLowestDark,
    surfaceContainerLow = surfaceContainerLowDark,
    surfaceContainer = surfaceContainerDark,
    surfaceContainerHigh = surfaceContainerHighDark,
    surfaceContainerHighest = surfaceContainerHighestDark,
    onSurface = onSurfaceDark,
    onSurfaceVariant = onSurfaceVariantDark,
    outline = outlineDark,
    outlineVariant = outlineVariantDark,
    inverseSurface = inverseSurfaceDark,
    inverseOnSurface = inverseOnSurfaceDark,
    inversePrimary = inversePrimaryDark,
    surfaceTint = surfaceTintDark,
    surfaceVariant = surfaceVariantDark,
    scrim = scrimDark,
    background = surfaceDark,
    onBackground = onSurfaceDark,
)

/** M3-»Fixed«-Rollen: in beiden Modi gleich, z. B. für Karten, die im Dunkelmodus hell bleiben sollen. */
object FixedColors {
    val primaryFixed = Color(0xFFFFDF9D)
    val primaryFixedDim = Color(0xFFF9BD14)
    val onPrimaryFixed = Color(0xFF251A00)
    val onPrimaryFixedVariant = Color(0xFF5B4300)
    val secondaryFixed = Color(0xFFC0ECD7)
    val secondaryFixedDim = Color(0xFFA4D0BC)
    val onSecondaryFixed = Color(0xFF002116)
    val onSecondaryFixedVariant = Color(0xFF264E3F)
    val tertiaryFixed = Color(0xFFAFF0D4)
    val tertiaryFixedDim = Color(0xFF94D4B8)
    val onTertiaryFixed = Color(0xFF002116)
    val onTertiaryFixedVariant = Color(0xFF09513C)
}
