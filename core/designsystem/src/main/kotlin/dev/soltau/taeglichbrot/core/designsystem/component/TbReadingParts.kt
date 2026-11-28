/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.soltau.taeglichbrot.core.designsystem.R
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviewSurface
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviews
import dev.soltau.taeglichbrot.core.designsystem.theme.TbMotion
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

/**
 * »Geschafft!«-Banner der Lese-Ansicht (docs/04): `primary-container`, Ecken `shape-large`, Innenabstand 16 dp,
 * Icon `check_circle`, Titel `headline-small`, Text `body-medium`, optional ein Text-Button (D30).
 * Zählt als die Gold-Fläche des Screens.
 */
@Composable
public fun TbDoneBanner(title: String, body: String, modifier: Modifier = Modifier, action: TbStatusAction? = null) {
    val colors = MaterialTheme.colorScheme
    val spacing = TbTheme.spacing
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
    ) {
        Column(Modifier.padding(spacing.space4), verticalArrangement = Arrangement.spacedBy(spacing.space2)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.space3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(TbIcons.checkCircle), contentDescription = null)
                Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
            }
            Text(body, style = MaterialTheme.typography.bodyMedium)
            if (action != null) {
                // Text-Button in der Textfarbe der Gold-Fläche: primary auf Gold hätte zu wenig Kontrast.
                TextButton(
                    onClick = action.onClick,
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.onPrimaryContainer),
                ) {
                    Text(action.text, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

/** Kapitelende (docs/04): Abstand `space-12`, dann ein tonaler Button über die volle Breite. */
@Composable
public fun TbChapterEnd(nextText: String, onNext: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Spacer(Modifier.height(TbTheme.spacing.space12))
        TbButton(
            text = nextText,
            onClick = onNext,
            modifier = Modifier.fillMaxWidth(),
            variant = TbButtonVariant.Tonal,
        )
    }
}

/**
 * Serie (docs/04): Zahl in `display-large`, darunter [label] in `body-large`, darunter [detail] (Joker/Rekord) in
 * `label-medium`. Eine neue Zahl blendet mit `defaultEffects` ein, sie zählt nicht hoch.
 */
@Composable
public fun TbStreak(count: Int, label: String, modifier: Modifier = Modifier, detail: String? = null) {
    val colors = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(TbTheme.spacing.space1)) {
        AnimatedContent(
            targetState = count,
            transitionSpec = { fadeIn(TbMotion.defaultEffects()) togetherWith fadeOut(TbMotion.defaultEffects()) },
            label = "streakCount",
        ) { value ->
            Text(value.toString(), style = MaterialTheme.typography.displayLarge, color = colors.onSurface)
        }
        Text(label, style = MaterialTheme.typography.bodyLarge, color = colors.onSurface)
        if (detail != null) {
            Text(detail, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        }
    }
}

@TbPreviews
@Composable
internal fun TbReadingPartsPreview() {
    TbPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(TbTheme.spacing.space4)) {
            TbDoneBanner(
                title = stringResource(R.string.preview_done_title),
                body = stringResource(R.string.preview_done_body),
                action = TbStatusAction(stringResource(R.string.preview_back_to_app)) {},
            )
            TbStreak(
                count = 7,
                label = stringResource(R.string.preview_streak_label),
                detail = stringResource(R.string.preview_joker_ready),
            )
            TbChapterEnd(stringResource(R.string.preview_chapter_next), {})
        }
    }
}
