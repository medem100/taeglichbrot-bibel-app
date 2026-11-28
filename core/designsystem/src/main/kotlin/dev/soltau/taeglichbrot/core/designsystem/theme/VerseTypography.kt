/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** Die vier Schriftgrößen der Lese-Ansicht (docs/04, »Schriftgröße«). Wirkt nur auf Bibeltext. */
public enum class ReadingFontStep(internal val verseSize: TextUnit, internal val verseLineHeight: TextUnit) {
    Small(17.sp, 28.sp),
    Normal(20.sp, 32.sp),
    Large(23.sp, 36.sp),
    ExtraLarge(27.sp, 42.sp),
}

/** Bibeltext-Stile (Newsreader). Nie kursiv, nie fett, linksbündig. */
@Immutable
public data class VerseTypography(val hero: TextStyle, val title: TextStyle, val verse: TextStyle)

internal fun verseTypographyFor(step: ReadingFontStep): VerseTypography {
    val factor = step.verseSize.value / ReadingFontStep.Normal.verseSize.value
    return VerseTypography(
        hero = VerseHeroStyle,
        title = VerseTitleStyle.copy(
            fontSize = (VerseTitleStyle.fontSize.value * factor).sp,
            lineHeight = (VerseTitleStyle.lineHeight.value * factor).sp,
        ),
        verse = VerseStyle.copy(fontSize = step.verseSize, lineHeight = step.verseLineHeight),
    )
}

public val LocalVerseTypography: ProvidableCompositionLocal<VerseTypography> =
    staticCompositionLocalOf { verseTypographyFor(ReadingFontStep.Normal) }
