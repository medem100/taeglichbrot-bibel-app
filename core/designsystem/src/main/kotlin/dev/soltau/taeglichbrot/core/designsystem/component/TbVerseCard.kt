/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.soltau.taeglichbrot.core.designsystem.R
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviewSurface
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviews
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

/** Varianten der Vers-Karte (design/components/VerseCard.md, mit den Abweichungen aus docs/04). */
public enum class TbVerseCardVariant {
    /** Gold-Fläche. Höchstens einmal pro Screen, zählt als die Gold-Fläche. */
    Today,

    /** Ruhige Karte (`surface-container-low`), z. B. Startseite (F06). */
    Standard,

    /** Großer Vers ohne Fläche (`verse-hero`), z. B. Onboarding. */
    Hero,
}

/**
 * Ein Bibelvers mit Stellenangabe und Übersetzung. Der Vers steht immer vollständig da: nie gekürzt, nie kursiv,
 * nie fett. Ecken `shape-large`, Innenabstand `space-6`.
 */
@Composable
public fun TbVerseCard(
    text: String,
    reference: String,
    modifier: Modifier = Modifier,
    variant: TbVerseCardVariant = TbVerseCardVariant.Standard,
    eyebrow: String? = null,
    title: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val (container, content, secondary) = when (variant) {
        TbVerseCardVariant.Today -> Triple(
            colors.primaryContainer,
            colors.onPrimaryContainer,
            colors.onPrimaryContainer,
        )

        TbVerseCardVariant.Standard -> Triple(colors.surfaceContainerLow, colors.onSurface, colors.onSurfaceVariant)

        TbVerseCardVariant.Hero -> Triple(Color.Transparent, colors.onSurface, colors.onSurfaceVariant)
    }
    val spacing = TbTheme.spacing
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = container,
        contentColor = content,
    ) {
        Column(Modifier.padding(spacing.space6), verticalArrangement = Arrangement.spacedBy(spacing.space3)) {
            if (eyebrow != null) {
                Text(eyebrow, style = MaterialTheme.typography.labelMedium, color = secondary)
            }
            if (title != null) {
                Text(title, style = TbTheme.verse.title, modifier = Modifier.semantics { heading() })
            }
            Text(
                text = text,
                style = if (variant == TbVerseCardVariant.Hero) TbTheme.verse.hero else TbTheme.verse.verse,
            )
            Text(reference, style = MaterialTheme.typography.bodySmall, color = secondary)
        }
    }
}

@TbPreviews
@Composable
internal fun TbVerseCardPreview() {
    TbPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(TbTheme.spacing.space3)) {
            val verse = stringResource(R.string.preview_verse)
            val reference = stringResource(R.string.preview_verse_reference)
            TbVerseCard(verse, reference, variant = TbVerseCardVariant.Today)
            TbVerseCard(verse, reference, eyebrow = stringResource(R.string.preview_verse_eyebrow))
            TbVerseCard(verse, reference, variant = TbVerseCardVariant.Hero)
        }
    }
}
