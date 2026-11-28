/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.soltau.taeglichbrot.core.designsystem.R
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviewSurface
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviews
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

private val MinItemHeight = 56.dp
private val LeadingIconSize = 24.dp
private const val LARGE_FONT_SCALE = 1.5f

/** Gruppen-Überschrift (`title-small` in `primary`, 24 dp Abstand darüber). Keine Trennlinien zwischen Einträgen. */
@Composable
public fun TbListHeader(text: String, modifier: Modifier = Modifier) {
    val spacing = TbTheme.spacing
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .padding(start = spacing.space4, end = spacing.space4, top = spacing.space6, bottom = spacing.space2)
            .semantics { heading() },
    )
}

/**
 * Listen-Eintrag (design/components/ListItem.md): mind. 56 dp hoch, Icon vorne 24 dp in `on-surface-variant`,
 * Wert hinten in `body-medium`. [showChevron] nur, wenn der Eintrag eine Unterseite öffnet.
 * [below] ist eine Auswahl darunter (z. B. [TbSegmentedButton]); sie beginnt bündig mit dem Text, nicht mit dem Icon.
 */
@Composable
public fun TbListItem(
    headline: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    @DrawableRes leadingIcon: Int? = null,
    trailingText: String? = null,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    below: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val spacing = TbTheme.spacing
    // Große Systemschrift: Der Wert hinten wandert unter die Überschrift, damit sie nicht mitten im Wort umbricht.
    val valueBelow = trailingText != null && LocalDensity.current.fontScale >= LARGE_FONT_SCALE
    val supportingText = listOfNotNull(supporting, trailingText.takeIf { valueBelow }).joinToString("\n")
    Column(modifier) {
        ListItem(
            modifier = Modifier
                .heightIn(min = MinItemHeight)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            supportingContent = supportingText.takeIf { it.isNotEmpty() }?.let {
                { Text(it, style = MaterialTheme.typography.bodyMedium) }
            },
            leadingContent = leadingIcon?.let { { LeadingIcon(it) } },
            trailingContent = if ((trailingText != null && !valueBelow) || showChevron) {
                { Trailing(trailingText.takeUnless { valueBelow }, showChevron) }
            } else {
                null
            },
            colors = ListItemDefaults.colors(
                containerColor = colors.surface,
                headlineColor = colors.onSurface,
                supportingColor = colors.onSurfaceVariant,
                leadingIconColor = colors.onSurfaceVariant,
                trailingIconColor = colors.onSurfaceVariant,
            ),
        ) {
            Text(headline, style = MaterialTheme.typography.bodyLarge)
        }
        if (below != null) {
            val start = spacing.space4 + if (leadingIcon != null) LeadingIconSize + spacing.space4 else 0.dp
            Box(Modifier.padding(start = start, end = spacing.space4, bottom = spacing.space3)) { below() }
        }
    }
}

/** Eintrag mit Schalter hinten (D26, Schalter »Sperre«). Die ganze Zeile schaltet um. */
@Composable
public fun TbSwitchListItem(
    headline: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    @DrawableRes leadingIcon: Int? = null,
) {
    val colors = MaterialTheme.colorScheme
    ListItem(
        modifier = modifier
            .heightIn(min = MinItemHeight)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        supportingContent = supporting?.let { { Text(it, style = MaterialTheme.typography.bodyMedium) } },
        leadingContent = leadingIcon?.let { { LeadingIcon(it) } },
        trailingContent = { Switch(checked = checked, onCheckedChange = null) },
        colors = ListItemDefaults.colors(
            containerColor = colors.surface,
            headlineColor = colors.onSurface,
            supportingColor = colors.onSurfaceVariant,
            leadingIconColor = colors.onSurfaceVariant,
        ),
    ) {
        Text(headline, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun LeadingIcon(@DrawableRes icon: Int) {
    Icon(painterResource(icon), contentDescription = null)
}

@Composable
private fun Trailing(text: String?, showChevron: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (text != null) {
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (showChevron) {
            Icon(painterResource(TbIcons.chevronRight), contentDescription = null)
        }
    }
}

@TbPreviews
@Composable
internal fun TbListItemPreview() {
    TbPreviewSurface {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.Top) {
            TbListHeader(stringResource(R.string.preview_group_lock))
            TbSwitchListItem(
                headline = stringResource(R.string.preview_group_lock),
                supporting = stringResource(R.string.preview_lock_switch_body),
                checked = true,
                onCheckedChange = {},
                leadingIcon = TbIcons.lock,
            )
            TbListItem(
                headline = stringResource(R.string.preview_set_apps),
                leadingIcon = TbIcons.block,
                trailingText = stringResource(R.string.preview_set_apps_selected),
                showChevron = true,
                onClick = {},
            )
            TbListItem(
                headline = stringResource(R.string.preview_set_goal),
                supporting = stringResource(R.string.preview_set_goal_tomorrow),
                leadingIcon = TbIcons.timer,
            ) {
                TbSegmentedButton(listOf("1", "5", "10", "25"), 2, {}, Modifier.fillMaxWidth())
            }
        }
    }
}
