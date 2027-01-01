/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import dev.soltau.taeglichbrot.core.data.ImportError
import dev.soltau.taeglichbrot.core.designsystem.R as DsR
import dev.soltau.taeglichbrot.core.designsystem.component.TbButton
import dev.soltau.taeglichbrot.core.designsystem.component.TbButtonVariant
import dev.soltau.taeglichbrot.core.designsystem.component.TbChapterChooserSheet
import dev.soltau.taeglichbrot.core.designsystem.component.TbChooserBook
import dev.soltau.taeglichbrot.core.designsystem.component.TbFontStepSegmentedButton
import dev.soltau.taeglichbrot.core.designsystem.component.TbListHeader
import dev.soltau.taeglichbrot.core.designsystem.component.TbListItem
import dev.soltau.taeglichbrot.core.designsystem.component.TbSegmentedButton
import dev.soltau.taeglichbrot.core.designsystem.component.TbStatus
import dev.soltau.taeglichbrot.core.designsystem.component.TbStatusAction
import dev.soltau.taeglichbrot.core.designsystem.component.TbStatusCard
import dev.soltau.taeglichbrot.core.designsystem.component.TbSwitchListItem
import dev.soltau.taeglichbrot.core.designsystem.component.TbTopAppBar
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.theme.LocalVerseTypography
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme
import dev.soltau.taeglichbrot.core.model.AppTheme
import dev.soltau.taeglichbrot.core.model.GoalMinutes
import dev.soltau.taeglichbrot.core.model.LimitMinutes
import dev.soltau.taeglichbrot.core.model.LimitMode
import dev.soltau.taeglichbrot.core.model.Testament

/** Was der Screen nach außen auslöst. Navigation und Intents macht die Route. */
internal class SettingsActions(
    val onBack: () -> Unit = {},
    val onLockEnabled: (Boolean) -> Unit = {},
    val onChooseApps: () -> Unit = {},
    val onGoal: (Int) -> Unit = {},
    val onLimit: (Int) -> Unit = {},
    val onLimitMode: (LimitMode) -> Unit = {},
    val onAccessibility: () -> Unit = {},
    val onPosition: (bookId: Int, chapter: Int) -> Unit = { _, _ -> },
    val onFontStep: (Int) -> Unit = {},
    val onTheme: (AppTheme) -> Unit = {},
    val onPrivacy: () -> Unit = {},
    val onLicenses: () -> Unit = {},
    val onCopySource: () -> Unit = {},
    val onOpenSource: () -> Unit = {},
    val onExport: () -> Unit = {},
    val onImport: () -> Unit = {},
    val onConfirmImport: () -> Unit = {},
    val onDismissImport: () -> Unit = {},
)

/** Version aus dem PackageManager, z. B. »1.0.0« und 10000. */
internal data class AppVersion(val name: String, val code: Int)

private enum class SettingsDialog { Bible, Source }

@Composable
internal fun SettingsScreen(
    state: SettingsUiState,
    version: AppVersion,
    actions: SettingsActions,
    modifier: Modifier = Modifier,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    importDialog: ImportDialog? = null,
) {
    var dialog by rememberSaveable { mutableStateOf<SettingsDialog?>(null) }
    var choosing by rememberSaveable { mutableStateOf(false) }
    val spacing = TbTheme.spacing
    Scaffold(
        modifier = modifier,
        topBar = {
            TbTopAppBar(
                title = stringResource(R.string.settings_title),
                onBack = actions.onBack,
                backContentDescription = stringResource(DsR.string.action_back),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = spacing.maxContentWidth).navigationBarsPadding()) {
                StatusCard(state, actions, Modifier.padding(horizontal = spacing.screenEdge, vertical = spacing.space2))
                LockGroup(state, actions)
                ReadingGroup(state, actions) { choosing = true }
                DataGroup(actions)
                AboutGroup(actions) { dialog = it }
                Text(
                    stringResource(R.string.set_version, version.name, version.code),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = spacing.screenEdge, vertical = spacing.space6),
                )
            }
        }
    }
    if (choosing) {
        TbChapterChooserSheet(
            books = state.books.map { TbChooserBook(it.id, it.name, it.chapterCount, it.testament == Testament.New) },
            currentBookId = state.position.bookId,
            currentChapter = state.position.chapter,
            onChoose = { book, chapter ->
                actions.onPosition(book, chapter)
                choosing = false
            },
            onDismiss = { choosing = false },
        )
    }
    when (dialog) {
        SettingsDialog.Bible -> InfoDialog(
            title = stringResource(R.string.set_bible),
            onDismiss = { dialog = null },
        ) { Text(stringResource(R.string.set_bible_info)) }

        SettingsDialog.Source -> InfoDialog(
            title = stringResource(R.string.set_source),
            onDismiss = { dialog = null },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.space4)) {
                Text(stringResource(R.string.set_source_body))
                SelectionContainer {
                    Text(stringResource(R.string.source_url), style = MaterialTheme.typography.bodyLarge)
                }
                TbButton(
                    stringResource(R.string.source_copy),
                    {
                        actions.onCopySource()
                        dialog = null
                    },
                    Modifier.fillMaxWidth(),
                    variant = TbButtonVariant.Tonal,
                )
                TbButton(
                    stringResource(R.string.source_open),
                    actions.onOpenSource,
                    Modifier.fillMaxWidth(),
                    variant = TbButtonVariant.Outlined,
                )
            }
        }

        null -> Unit
    }
    ImportDialogs(importDialog, actions)
}

@Composable
private fun DataGroup(actions: SettingsActions) {
    TbListHeader(stringResource(R.string.group_data))
    TbListItem(
        headline = stringResource(R.string.set_export),
        supporting = stringResource(R.string.set_export_body),
        leadingIcon = TbIcons.upload,
        onClick = actions.onExport,
    )
    TbListItem(
        headline = stringResource(R.string.set_import),
        leadingIcon = TbIcons.download,
        onClick = actions.onImport,
    )
}

@Composable
private fun ImportDialogs(dialog: ImportDialog?, actions: SettingsActions) {
    when (dialog) {
        is ImportDialog.Confirm -> AlertDialog(
            onDismissRequest = actions.onDismissImport,
            confirmButton = {
                TbButton(
                    stringResource(R.string.import_confirm_cta),
                    actions.onConfirmImport,
                    variant = TbButtonVariant.Text,
                )
            },
            dismissButton = {
                TbButton(
                    stringResource(DsR.string.action_cancel),
                    actions.onDismissImport,
                    variant = TbButtonVariant.Text,
                )
            },
            title = { Text(stringResource(R.string.import_confirm_title)) },
            text = { Text(stringResource(R.string.import_confirm_body)) },
        )

        is ImportDialog.Failed -> InfoDialog(stringResource(R.string.import_error), actions.onDismissImport) {
            Text(
                stringResource(
                    when (dialog.error) {
                        ImportError.Format -> R.string.import_error_format
                        ImportError.Broken -> R.string.import_error_broken
                        ImportError.Version -> R.string.import_error_version
                        ImportError.Read -> R.string.import_error_read
                    },
                ),
            )
        }

        null -> Unit
    }
}

@Composable
private fun StatusCard(state: SettingsUiState, actions: SettingsActions, modifier: Modifier) {
    if (!state.loaded) return
    val off = stringResource(R.string.status_off)
    when (state.status) {
        LockStatus.Active -> TbStatusCard(
            status = TbStatus.Ok,
            title = stringResource(R.string.status_active),
            compact = true,
            modifier = modifier,
        )

        LockStatus.OffService -> TbStatusCard(
            status = TbStatus.Error,
            title = off,
            body = stringResource(R.string.status_off_service),
            compact = true,
            action = TbStatusAction(stringResource(R.string.status_turn_on), actions.onAccessibility),
            modifier = modifier,
        )

        LockStatus.OffNoApps -> TbStatusCard(
            status = TbStatus.Error,
            title = off,
            body = stringResource(R.string.status_off_noapps),
            compact = true,
            action = TbStatusAction(stringResource(R.string.status_choose_apps), actions.onChooseApps),
            modifier = modifier,
        )

        LockStatus.OffSwitch -> TbStatusCard(
            status = TbStatus.Error,
            title = off,
            body = stringResource(R.string.status_off_switch),
            compact = true,
            action = TbStatusAction(stringResource(R.string.status_turn_on)) { actions.onLockEnabled(true) },
            modifier = modifier,
        )

        LockStatus.AdvancedProtection -> TbStatusCard(
            status = TbStatus.Error,
            title = off,
            body = stringResource(R.string.advanced_protection),
            compact = true,
            modifier = modifier,
        )
    }
}

/** Freiwilliges Tageslimit (F11). Was danach gilt, erscheint erst mit einem Limit. */
@Composable
private fun LimitItems(state: SettingsUiState, actions: SettingsActions) {
    TbListItem(
        headline = stringResource(R.string.set_limit),
        supporting = stringResource(R.string.set_limit_body),
        leadingIcon = TbIcons.timer,
        below = {
            TbSegmentedButton(
                labels = LimitMinutes.allowed.map {
                    if (it == LimitMinutes.OFF) stringResource(R.string.set_limit_off) else it.toString()
                },
                selectedIndex = LimitMinutes.allowed.indexOf(state.limitMinutes).coerceAtLeast(0),
                onSelect = { actions.onLimit(LimitMinutes.allowed[it]) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
    )
    if (state.limitMinutes != LimitMinutes.OFF) {
        TbListItem(
            headline = stringResource(R.string.set_limit_mode),
            leadingIcon = TbIcons.lock,
            below = {
                TbSegmentedButton(
                    labels = listOf(stringResource(R.string.limit_mode_read), stringResource(R.string.limit_mode_stay)),
                    selectedIndex = LimitMode.entries.indexOf(state.settings.limitMode),
                    onSelect = { actions.onLimitMode(LimitMode.entries[it]) },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
        )
    }
}

@Composable
private fun LockGroup(state: SettingsUiState, actions: SettingsActions) {
    val settings = state.settings
    TbListHeader(stringResource(R.string.group_lock))
    TbSwitchListItem(
        headline = stringResource(R.string.set_lock_switch),
        checked = settings.lockEnabled,
        onCheckedChange = actions.onLockEnabled,
        supporting = stringResource(R.string.set_lock_switch_body),
        leadingIcon = TbIcons.lock,
    )
    TbListItem(
        headline = stringResource(R.string.set_apps),
        leadingIcon = TbIcons.block,
        trailingText = pluralStringResource(
            R.plurals.set_apps_selected,
            settings.lockedPackages.size,
            settings.lockedPackages.size,
        ),
        showChevron = true,
        onClick = actions.onChooseApps,
    )
    TbListItem(
        headline = stringResource(R.string.goal_label),
        leadingIcon = TbIcons.timer,
        below = {
            Column(verticalArrangement = Arrangement.spacedBy(TbTheme.spacing.space2)) {
                TbSegmentedButton(
                    labels = GoalMinutes.allowed.map(Int::toString),
                    selectedIndex = GoalMinutes.allowed.indexOf(settings.goalMinutes).coerceAtLeast(0),
                    onSelect = { actions.onGoal(GoalMinutes.allowed[it]) },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (state.goalFromTomorrow) {
                    Text(
                        stringResource(R.string.set_goal_tomorrow),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
    )
    LimitItems(state, actions)
    TbListItem(
        headline = stringResource(R.string.set_a11y),
        leadingIcon = TbIcons.accessibilityNew,
        trailingText = stringResource(if (state.serviceEnabled) R.string.on else R.string.off),
        onClick = actions.onAccessibility,
    )
}

@Composable
private fun ReadingGroup(state: SettingsUiState, actions: SettingsActions, onChoosePosition: () -> Unit) {
    val settings = state.settings
    TbListHeader(stringResource(R.string.group_reading))
    TbListItem(
        headline = stringResource(R.string.set_position),
        leadingIcon = TbIcons.bookmark,
        trailingText = if (state.books.isEmpty()) {
            null
        } else {
            stringResource(DsR.string.chapter_title, state.bookName(state.position.bookId), state.position.chapter)
        },
        showChevron = true,
        onClick = onChoosePosition,
    )
    TbListItem(
        headline = stringResource(R.string.set_font),
        leadingIcon = TbIcons.formatSize,
        below = {
            Column(verticalArrangement = Arrangement.spacedBy(TbTheme.spacing.space4)) {
                TbFontStepSegmentedButton(
                    letter = stringResource(R.string.font_letter),
                    names = listOf(
                        stringResource(R.string.font_0),
                        stringResource(R.string.font_1),
                        stringResource(R.string.font_2),
                        stringResource(R.string.font_3),
                    ),
                    selectedIndex = settings.fontStep,
                    onSelect = actions.onFontStep,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (state.previewVerse.isNotEmpty()) {
                    Text(state.previewVerse, style = LocalVerseTypography.current.verse)
                }
            }
        },
    )
    TbListItem(
        headline = stringResource(R.string.set_theme),
        leadingIcon = TbIcons.darkMode,
        below = {
            TbSegmentedButton(
                labels = listOf(
                    stringResource(R.string.theme_system),
                    stringResource(R.string.theme_light),
                    stringResource(R.string.theme_dark),
                ),
                selectedIndex = AppTheme.entries.indexOf(settings.theme),
                onSelect = { actions.onTheme(AppTheme.entries[it]) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
    )
}

@Composable
private fun AboutGroup(actions: SettingsActions, onDialog: (SettingsDialog) -> Unit) {
    TbListHeader(stringResource(R.string.group_about))
    TbListItem(
        headline = stringResource(R.string.set_bible),
        leadingIcon = TbIcons.autoStories,
        trailingText = stringResource(DsR.string.translation_name),
        onClick = { onDialog(SettingsDialog.Bible) },
    )
    TbListItem(
        headline = stringResource(R.string.set_privacy),
        leadingIcon = TbIcons.policy,
        showChevron = true,
        onClick = actions.onPrivacy,
    )
    TbListItem(
        headline = stringResource(R.string.set_source),
        leadingIcon = TbIcons.code,
        onClick = { onDialog(SettingsDialog.Source) },
    )
    TbListItem(
        headline = stringResource(R.string.set_licenses),
        leadingIcon = TbIcons.description,
        showChevron = true,
        onClick = actions.onLicenses,
    )
}

@Composable
private fun InfoDialog(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TbButton(stringResource(DsR.string.action_close), onDismiss, variant = TbButtonVariant.Text)
        },
        title = { Text(title) },
        text = content,
    )
}
