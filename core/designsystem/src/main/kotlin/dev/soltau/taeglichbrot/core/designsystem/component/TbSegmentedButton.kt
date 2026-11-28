/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.soltau.taeglichbrot.core.designsystem.R
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviewSurface
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviews
import dev.soltau.taeglichbrot.core.designsystem.theme.BricolageGrotesque
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

/**
 * Einfachauswahl aus 2 bis 4 festen Werten (design/components/SegmentedButton.md). Gewählt: `secondary-container`
 * mit Haken. Die Änderung gilt sofort.
 *
 * @param labels kurze Beschriftungen, höchstens ein Wort.
 * @param contentDescriptions Namen für Screenreader, wenn die Beschriftung allein nicht reicht (Schriftgröße).
 */
@Composable
public fun TbSegmentedButton(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentDescriptions: List<String>? = null,
    label: @Composable (index: Int) -> Unit = { Text(labels[it], style = MaterialTheme.typography.labelLarge) },
) {
    require(labels.size in 2..MAX_SEGMENTS) { "2 bis 4 Werte, nicht ${labels.size}" }
    val colors = MaterialTheme.colorScheme
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        labels.forEachIndexed { index, _ ->
            val description = contentDescriptions?.getOrNull(index)
            SegmentedButton(
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                shape = SegmentedButtonDefaults.itemShape(index, labels.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = colors.secondaryContainer,
                    activeContentColor = colors.onSecondaryContainer,
                    activeBorderColor = colors.outline,
                    inactiveContainerColor = colors.surface,
                    inactiveContentColor = colors.onSurface,
                    inactiveBorderColor = colors.outline,
                ),
                modifier = if (description != null) {
                    Modifier.semantics { contentDescription = description }
                } else {
                    Modifier
                },
                label = { label(index) },
            )
        }
    }
}

/** Schriftgröße: vier »A« in steigender Größe (Bricolage 600), jedes mit Namen für Screenreader. */
@Composable
public fun TbFontStepSegmentedButton(
    letter: String,
    names: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    TbSegmentedButton(
        labels = List(names.size) { letter },
        selectedIndex = selectedIndex,
        onSelect = onSelect,
        modifier = modifier,
        contentDescriptions = names,
    ) { index ->
        Text(
            letter,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = BricolageGrotesque,
                fontWeight = FontWeight.W600,
                fontSize = FontStepLetterSizes.getOrElse(index) { FontStepLetterSizes.last() },
                lineHeight = FontStepLineHeight,
            ),
        )
    }
}

private const val MAX_SEGMENTS = 4
private val FontStepLetterSizes = listOf(13.sp, 16.sp, 19.sp, 22.sp)

// Gleiche Zeilenhöhe für alle »A«, damit die Segmente gleich hoch bleiben.
private val FontStepLineHeight = 22.sp

@TbPreviews
@Composable
internal fun TbSegmentedButtonPreview() {
    TbPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(TbTheme.spacing.space4)) {
            TbSegmentedButton(
                labels = listOf("1", "5", "10", "25"),
                selectedIndex = 1,
                onSelect = {},
                modifier = Modifier.fillMaxWidth(),
            )
            TbSegmentedButton(
                labels = listOf(
                    stringResource(R.string.preview_theme_system),
                    stringResource(R.string.preview_theme_light),
                    stringResource(R.string.preview_theme_dark),
                ),
                selectedIndex = 0,
                onSelect = {},
                modifier = Modifier.fillMaxWidth(),
            )
            TbFontStepSegmentedButton(
                letter = stringResource(R.string.preview_font_letter),
                names = listOf(
                    stringResource(R.string.preview_font_0),
                    stringResource(R.string.preview_font_1),
                    stringResource(R.string.preview_font_2),
                    stringResource(R.string.preview_font_3),
                ),
                selectedIndex = 1,
                onSelect = {},
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
