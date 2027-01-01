/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.lock

import androidx.compose.foundation.Image
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.soltau.taeglichbrot.core.designsystem.R as DsR
import dev.soltau.taeglichbrot.core.designsystem.component.TbButton
import dev.soltau.taeglichbrot.core.designsystem.component.TbButtonSize
import dev.soltau.taeglichbrot.core.designsystem.component.TbButtonVariant
import dev.soltau.taeglichbrot.core.designsystem.component.TbVerseCard
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

private val AppIconSize = 48.dp

/** Aktionen des Sperrbildschirms. */
internal class LockActions(val onRead: () -> Unit, val onStartPause: () -> Unit, val onHome: () -> Unit)

/**
 * Sperrbildschirm (F04). Keine Gold-Fläche. TalkBack-Reihenfolge: App-Hinweis, Überschrift, Vers, Restzeit,
 * Buttons; beim Öffnen liegt der Fokus auf der Überschrift (docs/07).
 */
@Composable
internal fun LockScreen(
    state: LockUiState,
    appLabel: String,
    appIcon: Painter?,
    actions: LockActions,
    modifier: Modifier = Modifier,
) {
    var pauseDialog by rememberSaveable { mutableStateOf(false) }
    val spacing = TbTheme.spacing
    val headingFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { headingFocus.requestFocus() } }
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = spacing.space6, vertical = spacing.space6),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                Modifier
                    .weight(1f)
                    .widthIn(max = spacing.maxContentWidth)
                    .verticalScroll(rememberScrollState()),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (appIcon != null) Image(appIcon, contentDescription = null, Modifier.size(AppIconSize))
                    Spacer(Modifier.size(spacing.space3))
                    Text(
                        stringResource(R.string.lock_app_waiting, appLabel),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(spacing.space12))
                Text(
                    stringResource(if (state.limitReached) R.string.lock_limit_title else R.string.lock_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .focusRequester(headingFocus)
                        .focusable()
                        .semantics { heading() },
                )
                Spacer(Modifier.height(spacing.space6))
                state.verse?.let { verse ->
                    TbVerseCard(
                        text = verse.text,
                        reference = stringResource(
                            DsR.string.verse_reference,
                            verse.bookName,
                            verse.chapter,
                            verse.verse,
                        ),
                    )
                }
                Spacer(Modifier.height(spacing.space6))
                Text(
                    remainingText(state),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(
                Modifier
                    .widthIn(max = spacing.maxContentWidth)
                    .padding(top = spacing.space4),
                verticalArrangement = Arrangement.spacedBy(spacing.space2),
            ) {
                if (state.canRead) {
                    TbButton(
                        stringResource(R.string.lock_read_now),
                        actions.onRead,
                        Modifier.fillMaxWidth(),
                        size = TbButtonSize.Medium,
                        icon = TbIcons.menuBook,
                    )
                } else {
                    HomeButton(actions.onHome, filled = true)
                }
                TbButton(
                    stringResource(if (state.pauseAvailable) R.string.lock_emergency else R.string.lock_emergency_used),
                    { pauseDialog = true },
                    Modifier.fillMaxWidth(),
                    variant = TbButtonVariant.Outlined,
                    icon = TbIcons.pauseCircle,
                    enabled = state.pauseAvailable,
                )
                if (state.canRead) HomeButton(actions.onHome, filled = false)
            }
        }
    }
    if (pauseDialog) {
        PauseDialog(
            onStart = {
                pauseDialog = false
                actions.onStartPause()
            },
            onDismiss = { pauseDialog = false },
        )
    }
}

/** »Zum Startbildschirm«: Hauptaktion, wenn Lesen heute nichts mehr öffnet (F11), sonst leise. */
@Composable
private fun HomeButton(onHome: () -> Unit, filled: Boolean) {
    TbButton(
        stringResource(R.string.lock_home),
        onHome,
        Modifier.fillMaxWidth(),
        variant = if (filled) TbButtonVariant.Filled else TbButtonVariant.Quiet,
        size = if (filled) TbButtonSize.Medium else TbButtonSize.Small,
        icon = TbIcons.home,
    )
}

@Composable
private fun remainingText(state: LockUiState): String {
    val round = state.roundMinutes
    val limit = state.limit
    return when {
        limit != null && round != null ->
            pluralStringResource(R.plurals.lock_limit_read, round, round, limit.minutes)

        state.limitReached -> stringResource(R.string.lock_limit_stay)

        state.showProgress -> stringResource(R.string.lock_progress, state.readMinutes, state.goalMinutes)

        limit != null ->
            pluralStringResource(
                R.plurals.lock_remaining_limit,
                state.remainingMinutes,
                state.remainingMinutes,
                limit.minutes,
            )

        else -> pluralStringResource(R.plurals.lock_remaining, state.remainingMinutes, state.remainingMinutes)
    }
}

/** F08: Dialog vor dem Start, kein Schuldton. »Starten« text in `primary`, »Abbrechen« quiet. */
@Composable
private fun PauseDialog(onStart: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pause_dialog_title)) },
        text = { Text(stringResource(R.string.pause_dialog_body)) },
        confirmButton = {
            TextButton(onClick = onStart) { Text(stringResource(R.string.pause_dialog_start)) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
            ) { Text(stringResource(DsR.string.action_cancel)) }
        },
    )
}
