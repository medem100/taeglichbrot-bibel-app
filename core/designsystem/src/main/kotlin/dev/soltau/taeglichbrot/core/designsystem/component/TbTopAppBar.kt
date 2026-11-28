/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import dev.soltau.taeglichbrot.core.designsystem.R
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviewSurface
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviews
import dev.soltau.taeglichbrot.core.designsystem.theme.BricolageGrotesque

/**
 * Small Top App Bar (design/components/TopAppBar.md). Unterseiten: Zurück-Pfeil und Titel in `title-large`.
 * Startseite ([isHome]): App-Name in Bricolage 600, kein Zurück-Pfeil. Höchstens eine Aktion rechts ([actions]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun TbTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    backContentDescription: String? = null,
    isHome: Boolean = false,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    onTitleClick: (() -> Unit)? = null,
    titleClickLabel: String? = null,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val titleStyle = if (isHome) {
        MaterialTheme.typography.titleLarge.copy(fontFamily = BricolageGrotesque, fontWeight = FontWeight.W600)
    } else {
        MaterialTheme.typography.titleLarge
    }
    TopAppBar(
        title = {
            val clickable = if (onTitleClick != null) {
                // T50: Der antippbare Titel sagt auch seine Aktion an, damit er sich von gleichlautenden
                // Überschriften im Inhalt unterscheidet (z. B. »Johannes 3« in der Lese-Ansicht).
                Modifier
                    .clickable(onClickLabel = titleClickLabel, onClick = onTitleClick)
                    .semantics(mergeDescendants = true) {
                        contentDescription = listOfNotNull(title, subtitle, titleClickLabel).joinToString(", ")
                    }
            } else {
                Modifier
            }
            Column(clickable) {
                Text(title, style = titleStyle, modifier = Modifier.semantics { heading() })
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
        },
        modifier = modifier,
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(painterResource(TbIcons.arrowBack), contentDescription = backContentDescription)
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colors.surface,
            scrolledContainerColor = colors.surfaceContainer,
            navigationIconContentColor = colors.onSurfaceVariant,
            actionIconContentColor = colors.onSurfaceVariant,
            titleContentColor = colors.onSurface,
        ),
        scrollBehavior = scrollBehavior,
    )
}

/** Icon-Button für die eine Aktion rechts in der [TbTopAppBar]. */
@Composable
public fun TbTopAppBarAction(iconRes: Int, contentDescription: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(painterResource(iconRes), contentDescription = contentDescription)
    }
}

@TbPreviews
@Composable
internal fun TbTopAppBarPreview() {
    TbPreviewSurface {
        Column {
            TbTopAppBar(title = stringResource(R.string.preview_app_name), isHome = true) {
                TbTopAppBarAction(TbIcons.settings, stringResource(R.string.preview_settings)) {}
            }
            TbTopAppBar(
                title = stringResource(R.string.preview_settings),
                onBack = {},
                backContentDescription = stringResource(R.string.preview_back),
            )
        }
    }
}
