/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.soltau.taeglichbrot.core.designsystem.R
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviews
import dev.soltau.taeglichbrot.core.designsystem.theme.TaeglichBrotTheme
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

private val DisclosureIconSize = 48.dp

/**
 * Vollbild-Hinweis zur Bedienungshilfe (F01, Prominent Disclosure). Icon `accessibility_new` 48 dp, Überschrift
 * `headline-medium`, Absätze in `body-large`, unten zwei Buttons: filled [acceptText], quiet [declineText].
 * Der Text ist wörtlich vorgegeben und kommt vom Aufrufer.
 */
@Composable
public fun TbDisclosure(
    title: String,
    paragraphs: List<String>,
    acceptText: String,
    declineText: String,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = TbTheme.spacing
    val colors = MaterialTheme.colorScheme
    Surface(modifier.fillMaxSize(), color = colors.surface, contentColor = colors.onSurface) {
        Column(
            Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = spacing.screenEdge, vertical = spacing.space6),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                Modifier
                    .weight(1f)
                    .widthIn(max = spacing.maxContentWidth)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spacing.space4),
            ) {
                Icon(
                    painterResource(TbIcons.accessibilityNew),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(DisclosureIconSize),
                )
                Text(
                    title,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.semantics { heading() },
                )
                paragraphs.forEach { Text(it, style = MaterialTheme.typography.bodyLarge) }
            }
            Column(
                Modifier
                    .widthIn(max = spacing.maxContentWidth)
                    .padding(top = spacing.space4),
                verticalArrangement = Arrangement.spacedBy(spacing.space2),
            ) {
                TbButton(acceptText, onAccept, Modifier.fillMaxWidth())
                TbButton(declineText, onDecline, Modifier.fillMaxWidth(), variant = TbButtonVariant.Quiet)
            }
        }
    }
}

@TbPreviews
@Composable
internal fun TbDisclosurePreview() {
    TaeglichBrotTheme {
        TbDisclosure(
            title = stringResource(R.string.preview_disclosure_title),
            paragraphs = listOf(stringResource(R.string.preview_disclosure_body)),
            acceptText = stringResource(R.string.preview_disclosure_accept),
            declineText = stringResource(R.string.preview_disclosure_decline),
            onAccept = {},
            onDecline = {},
        )
    }
}
