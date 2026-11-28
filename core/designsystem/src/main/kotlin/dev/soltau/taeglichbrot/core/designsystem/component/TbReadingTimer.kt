/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.unit.dp
import dev.soltau.taeglichbrot.core.designsystem.R
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviewSurface
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviews
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

private val RingSize = 24.dp
private val RingStroke = 3.dp
private const val START_ANGLE = -90f
private const val FULL_CIRCLE = 360f

/**
 * Lese-Timer für die TopAppBar der Lese-Ansicht (docs/04): Ring 24 dp (Spur `surface-container-highest`, Fortschritt
 * `primary`, Strich 3 dp, runde Enden) und Restzeit in `label-large`. Nach »geschafft« Icon `check_circle` + Text.
 *
 * @param progress Anteil gelesen, 0 … 1.
 * @param contentDescription Text für Screenreader, z. B. »Noch 4 Minuten«. Nur volle Minuten übergeben: Die
 *   Anzeige ist eine Live-Region (`Polite`) und meldet jede Änderung.
 */
@Composable
public fun TbReadingTimer(
    progress: Float,
    remainingText: String,
    done: Boolean,
    doneText: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .padding(horizontal = TbTheme.spacing.space4)
            .clearAndSetSemantics {
                this.contentDescription = if (done) doneText else contentDescription
                liveRegion = LiveRegionMode.Polite
            },
        horizontalArrangement = Arrangement.spacedBy(TbTheme.spacing.space2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (done) {
            Icon(painterResource(TbIcons.checkCircle), contentDescription = null, tint = colors.primary)
            Text(doneText, style = MaterialTheme.typography.labelLarge, color = colors.onSurface)
        } else {
            val track = colors.surfaceContainerHighest
            val fill = colors.primary
            Canvas(Modifier.size(RingSize)) {
                val stroke = RingStroke.toPx()
                val inset = stroke / 2
                val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
                val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
                drawArc(track, 0f, FULL_CIRCLE, false, topLeft, arcSize, style = Stroke(stroke))
                drawArc(
                    color = fill,
                    startAngle = START_ANGLE,
                    sweepAngle = FULL_CIRCLE * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            Text(remainingText, style = MaterialTheme.typography.labelLarge, color = colors.onSurface)
        }
    }
}

@TbPreviews
@Composable
internal fun TbReadingTimerPreview() {
    TbPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(TbTheme.spacing.space3)) {
            TbReadingTimer(
                progress = 0.36f,
                remainingText = stringResource(R.string.preview_timer_remaining),
                done = false,
                doneText = stringResource(R.string.preview_timer_done),
                contentDescription = stringResource(R.string.preview_timer_a11y),
            )
            TbReadingTimer(
                progress = 1f,
                remainingText = stringResource(R.string.preview_timer_remaining),
                done = true,
                doneText = stringResource(R.string.preview_timer_done),
                contentDescription = stringResource(R.string.preview_timer_a11y),
            )
        }
    }
}
