/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.soltau.taeglichbrot.core.designsystem.R
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviewSurface
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviews
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

private val BarHeight = 64.dp

/**
 * Kopfzeile der Onboarding-Schritte 2–5 (F01): Zurück-Pfeil und »Schritt [step] von [total]« in `label-medium`.
 */
@Composable
public fun TbStepTopBar(step: Int, total: Int, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .heightIn(min = BarHeight)
            .padding(end = TbTheme.spacing.screenEdge),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painterResource(TbIcons.arrowBack),
                contentDescription = stringResource(R.string.action_back),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            stringResource(R.string.onb_step, step, total),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@TbPreviews
@Composable
internal fun TbStepTopBarPreview() {
    TbPreviewSurface { TbStepTopBar(step = 2, total = 4, onBack = {}) }
}
