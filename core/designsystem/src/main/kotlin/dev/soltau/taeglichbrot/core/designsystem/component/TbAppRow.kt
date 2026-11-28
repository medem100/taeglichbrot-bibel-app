/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.soltau.taeglichbrot.core.designsystem.R
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviewSurface
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviews

private val AppIconSize = 40.dp
private val MinRowHeight = 56.dp

/**
 * Zeile der App-Auswahl (docs/04): echtes App-Icon 40 dp, rund beschnitten (nie nachgezeichnet), Name in
 * `body-large`, M3-Checkbox hinten. Die ganze Zeile ist antippbar (`Role.Checkbox`).
 *
 * @param icon das Icon der fremden App (`PackageManager.getApplicationIcon`), `null` solange es lädt.
 */
@Composable
public fun TbAppRow(
    name: String,
    icon: Painter?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    ListItem(
        modifier = modifier
            .heightIn(min = MinRowHeight)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange),
        leadingContent = {
            Box(
                Modifier
                    .size(AppIconSize)
                    .clip(CircleShape)
                    .background(colors.surfaceContainerHigh),
            ) {
                if (icon != null) {
                    Image(icon, contentDescription = null, Modifier.size(AppIconSize), contentScale = ContentScale.Crop)
                }
            }
        },
        trailingContent = { Checkbox(checked = checked, onCheckedChange = null) },
        colors = ListItemDefaults.colors(containerColor = colors.surface, headlineColor = colors.onSurface),
    ) {
        Text(name, style = MaterialTheme.typography.bodyLarge)
    }
}

@TbPreviews
@Composable
internal fun TbAppRowPreview() {
    TbPreviewSurface {
        Column {
            TbAppRow(stringResource(R.string.preview_app_instagram), icon = null, checked = true, onCheckedChange = {})
            TbAppRow(stringResource(R.string.preview_app_name), icon = null, checked = false, onCheckedChange = {})
        }
    }
}
