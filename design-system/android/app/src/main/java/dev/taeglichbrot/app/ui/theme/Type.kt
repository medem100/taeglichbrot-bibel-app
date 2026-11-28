package dev.taeglichbrot.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.taeglichbrot.app.R

// Schriften liegen in res/font (statische Schnitte, OFL). Roboto ist die Systemschrift von Android.
val Bricolage = FontFamily(
    Font(R.font.bricolage_grotesque_semibold, FontWeight.W600),
    Font(R.font.bricolage_grotesque_bold, FontWeight.W700),
)
val Newsreader = FontFamily(
    Font(R.font.newsreader_regular, FontWeight.W400),
    Font(R.font.newsreader_medium, FontWeight.W500),
)
val Roboto = FontFamily.Default

/** M3-Typo-Skala: Display/Headline in Bricolage Grotesque, Title/Body/Label in Roboto. */
val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.W700, fontSize = 57.sp, lineHeight = 60.sp, letterSpacing = (-1.5).sp),
    displayMedium = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.W700, fontSize = 45.sp, lineHeight = 48.sp, letterSpacing = (-1).sp),
    displaySmall = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.W700, fontSize = 36.sp, lineHeight = 40.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.W600, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.W600, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.25).sp),
    headlineSmall = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.W600, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (0).sp),
    titleLarge = TextStyle(fontFamily = Roboto, fontWeight = FontWeight.W400, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (0).sp),
    titleMedium = TextStyle(fontFamily = Roboto, fontWeight = FontWeight.W500, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = (0.15).sp),
    titleSmall = TextStyle(fontFamily = Roboto, fontWeight = FontWeight.W500, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = (0.1).sp),
    bodyLarge = TextStyle(fontFamily = Roboto, fontWeight = FontWeight.W400, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = (0.5).sp),
    bodyMedium = TextStyle(fontFamily = Roboto, fontWeight = FontWeight.W400, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = (0.25).sp),
    bodySmall = TextStyle(fontFamily = Roboto, fontWeight = FontWeight.W400, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = (0.4).sp),
    labelLarge = TextStyle(fontFamily = Roboto, fontWeight = FontWeight.W500, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = (0.1).sp),
    labelMedium = TextStyle(fontFamily = Roboto, fontWeight = FontWeight.W500, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = (0.5).sp),
    labelSmall = TextStyle(fontFamily = Roboto, fontWeight = FontWeight.W500, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = (0.5).sp),
)

/** Nur für Bibeltext. Nie kursiv, linksbündig, max. ~34 Zeichen pro Zeile. */
@Immutable
data class VerseTypography(
    val hero: TextStyle = TextStyle(fontFamily = Newsreader, fontWeight = FontWeight.W400, fontSize = 32.sp, lineHeight = 42.sp, letterSpacing = (-0.25).sp),
    val title: TextStyle = TextStyle(fontFamily = Newsreader, fontWeight = FontWeight.W500, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = (0).sp),
    val body: TextStyle = TextStyle(fontFamily = Newsreader, fontWeight = FontWeight.W400, fontSize = 20.sp, lineHeight = 32.sp, letterSpacing = (0).sp),
)

val LocalVerseTypography = staticCompositionLocalOf { VerseTypography() }
