/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import dev.soltau.taeglichbrot.core.designsystem.R

// Variable Fonts aus res/font, unverändert aus github.com/google/fonts (D25). Die Achsen werden fest gesetzt.
// Lizenzen: assets/licenses/.

/** Optische Größe »Text« der Newsreader (entspricht dem statischen Schnitt »16pt«). */
private const val NEWSREADER_TEXT_OPTICAL_SIZE = 16f

private fun variableFont(resId: Int, weight: FontWeight, vararg extra: FontVariation.Setting): Font = Font(
    resId = resId,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight), *extra),
)

internal val BricolageGrotesque: FontFamily = FontFamily(
    variableFont(R.font.bricolage_grotesque, FontWeight.W600),
    variableFont(R.font.bricolage_grotesque, FontWeight.W700),
)

internal val Newsreader: FontFamily = FontFamily(
    variableFont(R.font.newsreader, FontWeight.W400, FontVariation.Setting("opsz", NEWSREADER_TEXT_OPTICAL_SIZE)),
    variableFont(R.font.newsreader, FontWeight.W500, FontVariation.Setting("opsz", NEWSREADER_TEXT_OPTICAL_SIZE)),
)

internal val Roboto: FontFamily = FontFamily(
    variableFont(R.font.roboto, FontWeight.W400),
    variableFont(R.font.roboto, FontWeight.W500),
)
