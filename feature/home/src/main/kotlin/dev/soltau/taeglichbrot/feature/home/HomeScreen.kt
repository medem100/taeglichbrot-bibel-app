/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import dev.soltau.taeglichbrot.core.designsystem.R as DsR
import dev.soltau.taeglichbrot.core.designsystem.component.TbButton
import dev.soltau.taeglichbrot.core.designsystem.component.TbButtonVariant
import dev.soltau.taeglichbrot.core.designsystem.component.TbStatus
import dev.soltau.taeglichbrot.core.designsystem.component.TbStatusAction
import dev.soltau.taeglichbrot.core.designsystem.component.TbStatusCard
import dev.soltau.taeglichbrot.core.designsystem.component.TbStreak
import dev.soltau.taeglichbrot.core.designsystem.component.TbTopAppBar
import dev.soltau.taeglichbrot.core.designsystem.component.TbTopAppBarAction
import dev.soltau.taeglichbrot.core.designsystem.component.TbVerseCard
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.datetime.toJavaLocalDate

/** Kurzer Wochentag mit Punkt + Tag.Monat, z. B. »Mo., 7.12.« (D39). */
private val JokerDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d.M.", Locale.GERMAN)

/** Aktionen der Startseite. */
internal class HomeActions(
    val onRead: () -> Unit,
    val onSettings: () -> Unit,
    val onEnableService: () -> Unit,
    val onTurnLockOn: () -> Unit,
    val onChooseApps: () -> Unit,
    val onBatterySettings: () -> Unit,
)

/** Startseite (F06). Zustandslos; Daten kommen als [HomeUiState]. */
@Composable
internal fun HomeScreen(state: HomeUiState, actions: HomeActions, modifier: Modifier = Modifier) {
    val spacing = TbTheme.spacing
    Scaffold(
        modifier = modifier,
        topBar = {
            TbTopAppBar(title = stringResource(R.string.home_title), isHome = true) {
                TbTopAppBarAction(TbIcons.settings, stringResource(R.string.cd_settings), actions.onSettings)
            }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                Modifier
                    .widthIn(max = spacing.maxContentWidth)
                    .padding(horizontal = spacing.screenEdge, vertical = spacing.space4),
                verticalArrangement = Arrangement.spacedBy(spacing.space6),
            ) {
                if (state.oemKilled) OemHint(actions.onBatterySettings)
                Status(state, actions)
                Streak(state)
                state.continueCard?.let { card ->
                    TbVerseCard(
                        text = card.firstVerse,
                        reference = stringResource(DsR.string.verse_reference, card.bookName, card.chapter, 1),
                        eyebrow = stringResource(
                            if (card.tomorrow) R.string.continue_tomorrow else R.string.continue_at,
                        ),
                        title = stringResource(DsR.string.chapter_title, card.bookName, card.chapter),
                    )
                }
                ReadButton(state, actions.onRead)
            }
        }
    }
}

@Composable
private fun FreeCard(state: HomeUiState) {
    TbStatusCard(
        status = TbStatus.Free,
        title = state.limitMinutes?.let { limit ->
            // Nach einer Änderung des Limits kann mehr übrig sein als ein Limit.
            val left = state.limitMinutesLeft
            stringResource(R.string.status_limit_left, left, maxOf(limit, left))
        } ?: stringResource(R.string.status_free),
        body = pluralStringResource(R.plurals.status_free_body, state.readMinutes, state.readMinutes),
    )
}

/** F11: Tageslimit aufgebraucht. */
@Composable
private fun LimitReachedCard(state: HomeUiState) {
    TbStatusCard(
        status = TbStatus.Locked,
        title = stringResource(R.string.status_limit_reached),
        body = state.roundMinutes?.let { pluralStringResource(R.plurals.status_locked_body, it, it) }
            ?: stringResource(R.string.status_limit_tomorrow),
    )
}

@Composable
private fun Status(state: HomeUiState, actions: HomeActions) {
    when (state.status) {
        HomeStatus.Locked -> TbStatusCard(
            status = TbStatus.Locked,
            title = pluralStringResource(R.plurals.status_locked, state.lockedCount, state.lockedCount),
            body = pluralStringResource(R.plurals.status_locked_body, state.remainingMinutes, state.remainingMinutes),
        )

        HomeStatus.Free -> FreeCard(state)

        HomeStatus.Pause -> TbStatusCard(
            status = TbStatus.Pause,
            title = stringResource(R.string.status_pause),
            body = pluralStringResource(R.plurals.status_pause_body, state.pauseMinutesLeft, state.pauseMinutesLeft),
        )

        HomeStatus.LimitReached -> LimitReachedCard(state)

        HomeStatus.OffService -> when (state.advancedProtection) {
            // D45: Die Sperre ist nicht möglich; die App bleibt eine Lese-App, ohne Button.
            AdvancedProtectionHint.Active -> AdvancedProtectionCard(R.string.advanced_protection)

            AdvancedProtectionHint.Revoked -> AdvancedProtectionCard(R.string.advanced_protection_revoked)

            null -> OffCard(R.string.status_off_service, R.string.status_turn_on, actions.onEnableService)
        }

        HomeStatus.OffSwitch -> OffCard(R.string.status_off_switch, R.string.status_turn_on, actions.onTurnLockOn)

        HomeStatus.OffNoApps -> OffCard(R.string.status_off_noapps, R.string.status_choose_apps, actions.onChooseApps)
    }
}

@Composable
private fun AdvancedProtectionCard(body: Int) {
    TbStatusCard(status = TbStatus.Error, title = stringResource(R.string.status_off), body = stringResource(body))
}

@Composable
private fun OffCard(body: Int, action: Int, onAction: () -> Unit) {
    TbStatusCard(
        status = TbStatus.Error,
        title = stringResource(R.string.status_off),
        body = stringResource(body),
        action = TbStatusAction(stringResource(action), onAction),
    )
}

@Composable
private fun Streak(state: HomeUiState) {
    val streak = state.streak
    val label = if (streak.current == 0) {
        stringResource(R.string.streak_zero)
    } else {
        pluralStringResource(R.plurals.streak_label, streak.current, streak.current)
    }
    val joker = if (streak.jokerAvailable) {
        stringResource(R.string.joker_ready)
    } else {
        stringResource(
            R.string.joker_used,
            streak.jokerAvailableAgainOn?.toJavaLocalDate()?.format(JokerDateFormat).orEmpty(),
        )
    }
    val record = if (state.bestStreak > streak.current) {
        pluralStringResource(R.plurals.streak_record, state.bestStreak, state.bestStreak)
    } else {
        null
    }
    TbStreak(count = streak.current, label = label, detail = listOfNotNull(joker, record).joinToString("\n"))
}

@Composable
private fun ReadButton(state: HomeUiState, onRead: () -> Unit) {
    val modifier = Modifier.fillMaxWidth()
    when (state.readButton) {
        ReadButtonStyle.Filled -> TbButton(stringResource(R.string.read_now), onRead, modifier, icon = TbIcons.menuBook)

        ReadButtonStyle.Tonal -> TbButton(
            stringResource(R.string.read_now),
            onRead,
            modifier,
            variant = TbButtonVariant.Tonal,
            icon = TbIcons.menuBook,
        )

        ReadButtonStyle.Text -> TbButton(
            stringResource(R.string.read_more),
            onRead,
            modifier,
            variant = TbButtonVariant.Text,
            icon = TbIcons.menuBook,
        )
    }
}

/** F03: Der Hersteller hat den Service beendet. */
@Composable
private fun OemHint(onBatterySettings: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = colors.tertiaryContainer,
        contentColor = colors.onTertiaryContainer,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            Modifier.padding(TbTheme.spacing.space4),
            verticalArrangement = Arrangement.spacedBy(TbTheme.spacing.space2),
        ) {
            Text(stringResource(R.string.oem_killed), style = MaterialTheme.typography.bodyMedium)
            TbButton(stringResource(R.string.oem_killed_cta), onBatterySettings, variant = TbButtonVariant.Outlined)
        }
    }
}
