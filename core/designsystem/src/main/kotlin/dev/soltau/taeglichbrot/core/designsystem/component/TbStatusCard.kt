/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.soltau.taeglichbrot.core.designsystem.R
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviewSurface
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviews
import dev.soltau.taeglichbrot.core.designsystem.theme.BricolageGrotesque
import dev.soltau.taeglichbrot.core.designsystem.theme.TbMotion
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

/** Zustände der Status-Karte (design/components/StatusCard.md). */
public enum class TbStatus {
    /** Apps warten. Fläche `surface-container-high`, Icon `lock`. */
    Locked,

    /** Frei bis Mitternacht. Das Gold (`primary-container`), Icon `lock_open`. Die eine Gold-Fläche des Screens. */
    Free,

    /** Sperre aktiv (Einstellungen). `surface-container-low`, Icon `check_circle` in `primary`. */
    Ok,

    /** Sperre aus. `error-container`, Icon `error`, immer mit Text und Button. */
    Error,

    /** Notfall-Pause läuft (F06). `surface-container-high`, Icon `pause_circle`. Keine Gold-Fläche. */
    Pause,
}

private val StatusTitleSize = 22.sp

/** Eine Aktion in der Karte, z. B. »Einschalten« bei [TbStatus.Error] (filled, D33). */
public class TbStatusAction(public val text: String, public val onClick: () -> Unit)

/**
 * Zeigt, ob Apps gerade warten oder frei sind, und ob die Sperre läuft. Ecken `shape-large`, Innenabstand 16 dp,
 * kein Schatten. Ein Zustandswechsel blendet mit `defaultEffects` über, ohne Bewegung.
 * [compact]: Titel in Roboto 500 (16) statt Bricolage 600 (22), für die Einstellungen.
 */
@Composable
public fun TbStatusCard(
    status: TbStatus,
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    compact: Boolean = false,
    action: TbStatusAction? = null,
) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(
        targetValue = when (status) {
            TbStatus.Locked, TbStatus.Pause -> colors.surfaceContainerHigh
            TbStatus.Free -> colors.primaryContainer
            TbStatus.Ok -> colors.surfaceContainerLow
            TbStatus.Error -> colors.errorContainer
        },
        animationSpec = TbMotion.defaultEffects(),
        label = "statusContainer",
    )
    val content = when (status) {
        TbStatus.Free -> colors.onPrimaryContainer
        TbStatus.Error -> colors.onErrorContainer
        TbStatus.Locked, TbStatus.Ok, TbStatus.Pause -> colors.onSurface
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = container,
        contentColor = content,
    ) {
        AnimatedContent(
            targetState = StatusContent(status, title, body, action),
            transitionSpec = { fadeIn(TbMotion.defaultEffects()) togetherWith fadeOut(TbMotion.defaultEffects()) },
            contentKey = { Triple(it.status, it.title, it.body) },
            label = "statusContent",
        ) { state ->
            StatusBody(state, compact, iconTint(state.status, content))
        }
    }
}

private data class StatusContent(
    val status: TbStatus,
    val title: String,
    val body: String?,
    val action: TbStatusAction?,
)

@Composable
private fun iconTint(status: TbStatus, content: Color): Color =
    if (status == TbStatus.Ok) MaterialTheme.colorScheme.primary else content

@Composable
private fun StatusBody(state: StatusContent, compact: Boolean, iconTint: Color) {
    val spacing = TbTheme.spacing
    val titleStyle = if (compact) {
        MaterialTheme.typography.titleMedium
    } else {
        MaterialTheme.typography.titleLarge.copy(
            fontFamily = BricolageGrotesque,
            fontWeight = FontWeight.W600,
            fontSize = StatusTitleSize,
        )
    }
    Column(Modifier.padding(spacing.space4), verticalArrangement = Arrangement.spacedBy(spacing.space3)) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.space3), verticalAlignment = Alignment.Top) {
            Icon(painterResource(statusIcon(state.status)), contentDescription = null, tint = iconTint)
            Column(verticalArrangement = Arrangement.spacedBy(spacing.space1)) {
                Text(state.title, style = titleStyle)
                if (state.body != null) Text(state.body, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (state.action != null) {
            TbButton(text = state.action.text, onClick = state.action.onClick, variant = TbButtonVariant.Filled)
        }
    }
}

private fun statusIcon(status: TbStatus): Int = when (status) {
    TbStatus.Locked -> TbIcons.lock
    TbStatus.Free -> TbIcons.lockOpen
    TbStatus.Ok -> TbIcons.checkCircle
    TbStatus.Error -> TbIcons.error
    TbStatus.Pause -> TbIcons.pauseCircle
}

@TbPreviews
@Composable
internal fun TbStatusCardPreview() {
    TbPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(TbTheme.spacing.space3)) {
            TbStatusCard(
                TbStatus.Locked,
                stringResource(R.string.preview_status_locked),
                body = stringResource(R.string.preview_status_locked_body),
            )
            TbStatusCard(
                TbStatus.Free,
                stringResource(R.string.preview_status_free),
                body = stringResource(R.string.preview_status_free_body),
            )
            TbStatusCard(TbStatus.Ok, stringResource(R.string.preview_status_active), compact = true)
            TbStatusCard(
                TbStatus.Error,
                stringResource(R.string.preview_status_off),
                body = stringResource(R.string.preview_status_off_service),
                compact = true,
                action = TbStatusAction(stringResource(R.string.preview_turn_on)) {},
            )
        }
    }
}
