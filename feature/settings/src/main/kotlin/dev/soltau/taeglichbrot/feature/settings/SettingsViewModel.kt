/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.soltau.taeglichbrot.core.bible.BibleRepository
import dev.soltau.taeglichbrot.core.data.AccessibilityStatus
import dev.soltau.taeglichbrot.core.data.BackupCodec
import dev.soltau.taeglichbrot.core.data.BackupData
import dev.soltau.taeglichbrot.core.data.BackupRepository
import dev.soltau.taeglichbrot.core.data.DeviceStateRepository
import dev.soltau.taeglichbrot.core.data.ImportError
import dev.soltau.taeglichbrot.core.data.ImportException
import dev.soltau.taeglichbrot.core.data.ImportResult
import dev.soltau.taeglichbrot.core.data.LockStateHolder
import dev.soltau.taeglichbrot.core.data.ProgressRepository
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.data.SystemRestrictions
import dev.soltau.taeglichbrot.core.domain.DayRules
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.AppTheme
import dev.soltau.taeglichbrot.core.model.Book
import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.LimitMinutes
import dev.soltau.taeglichbrot.core.model.LimitMode
import dev.soltau.taeglichbrot.core.model.ReadingPosition
import dev.soltau.taeglichbrot.core.model.Settings
import dev.soltau.taeglichbrot.core.model.VerseRef
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Dialoge des Imports (F09): erst bestätigen, bei Fehlern den Grund nennen. */
internal sealed interface ImportDialog {
    data class Confirm(val data: BackupData) : ImportDialog

    data class Failed(val error: ImportError) : ImportDialog
}

/** Einmalige Meldungen als Snackbar (F09). */
internal sealed interface SettingsMessage {
    data object ExportDone : SettingsMessage

    data object ExportFailed : SettingsMessage

    data class ImportDone(val result: ImportResult) : SettingsMessage
}

/** Statuskarte oben (F07): aktiv oder der Grund, warum die Sperre aus ist. */
internal enum class LockStatus { Active, OffService, OffNoApps, OffSwitch, AdvancedProtection }

internal data class SettingsUiState(
    val loaded: Boolean = false,
    val settings: Settings = Settings(),
    val serviceEnabled: Boolean = false,
    val advancedProtection: Boolean = false,
    /** Heutiges Ziel weicht von der Einstellung ab: »Gilt ab morgen.« (R01). */
    val goalFromTomorrow: Boolean = false,
    val position: ReadingPosition = ReadingPosition.START,
    val books: List<Book> = emptyList(),
    /** Joh 3,16 für die Vorschau der Schriftgröße. */
    val previewVerse: String = "",
    /** F11: Vor dem ersten Limit den Hinweis mit der Zeitmessung zeigen (bisher nur der alten Fassung zugestimmt). */
    val limitNeedsConsent: Boolean = false,
) {
    /** Ohne Zustimmung gilt kein Limit, auch nicht nach einem Import. */
    val limitMinutes: Int get() = if (limitNeedsConsent) LimitMinutes.OFF else settings.limitMinutes

    val status: LockStatus
        get() = when {
            !serviceEnabled && advancedProtection -> LockStatus.AdvancedProtection
            !serviceEnabled -> LockStatus.OffService
            settings.lockedPackages.isEmpty() -> LockStatus.OffNoApps
            !settings.lockEnabled -> LockStatus.OffSwitch
            else -> LockStatus.Active
        }

    fun bookName(id: Int): String = books.firstOrNull { it.id == id }?.name.orEmpty()

    companion object {
        /** R01/R01a: siehe [DayRules.goalFromTomorrow]. */
        fun goalFromTomorrow(today: DayRecord?, goalMinutes: Int): Boolean =
            DayRules.goalFromTomorrow(today, goalMinutes)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val progress: ProgressRepository,
    private val device: DeviceStateRepository,
    private val bible: BibleRepository,
    private val lockState: LockStateHolder,
    private val accessibility: AccessibilityStatus,
    private val restrictions: SystemRestrictions,
    private val clock: AppClock,
    private val backup: BackupRepository,
    private val documents: BackupDocuments,
) : ViewModel() {
    private val importDialogState = MutableStateFlow<ImportDialog?>(null)
    val importDialog: StateFlow<ImportDialog?> = importDialogState

    private val messages = Channel<SettingsMessage>(Channel.BUFFERED)
    val messageFlow: Flow<SettingsMessage> = messages.receiveAsFlow()

    private val static = MutableStateFlow<Pair<List<Book>, String>?>(null)
    private val advancedProtection = MutableStateFlow(restrictions.advancedProtectionEnabled())
    private val today = lockState.currentDay.flatMapLatest { progress.day(it) }

    val state: StateFlow<SettingsUiState> = combine(
        settings.settings,
        combine(accessibility.isEnabled, advancedProtection, device.state, ::Triple),
        today,
        progress.position,
        static,
    ) { s, (enabled, advanced, d), day, position, loaded ->
        SettingsUiState(
            loaded = loaded != null,
            settings = s,
            serviceEnabled = enabled,
            advancedProtection = advanced,
            goalFromTomorrow = SettingsUiState.goalFromTomorrow(day, s.goalMinutes),
            position = position,
            books = loaded?.first.orEmpty(),
            previewVerse = loaded?.second.orEmpty(),
            limitNeedsConsent = d.needsLimitConsent,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), SettingsUiState())

    init {
        viewModelScope.launch {
            static.value = bible.books() to bible.verse(PREVIEW_VERSE)?.text.orEmpty()
        }
    }

    fun onResume() {
        accessibility.refresh()
        advancedProtection.value = restrictions.advancedProtectionEnabled()
        lockState.refreshDate()
    }

    /** D26. Wer die Sperre selbst ausschaltet, bekommt keinen Hersteller-Hinweis (`service_was_enabled`, docs/03). */
    fun setLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settings.setLockEnabled(enabled)
            if (!enabled) device.setServiceWasEnabled(false)
        }
    }

    /** R01/R01a über [ProgressRepository.changeGoal]; die Einstellung gilt ab morgen in jedem Fall. */
    fun setGoal(minutes: Int) {
        viewModelScope.launch {
            settings.setGoalMinutes(minutes)
            progress.changeGoal(lockState.currentDay.value, minutes)
        }
    }

    /** F11: gilt sofort (D94). */
    fun setLimit(minutes: Int) {
        viewModelScope.launch { settings.setLimitMinutes(minutes) }
    }

    fun setLimitMode(mode: LimitMode) {
        viewModelScope.launch { settings.setLimitMode(mode) }
    }

    /** Auswahl setzt die Position auf Vers 1 (F07). */
    fun setPosition(bookId: Int, chapter: Int) {
        viewModelScope.launch {
            val current = progress.position.first()
            progress.savePosition(
                ReadingPosition(bookId, chapter, verse = 1, completedBibleRounds = current.completedBibleRounds),
                clock.now(),
            )
        }
    }

    fun setFontStep(step: Int) {
        viewModelScope.launch { settings.setFontStep(step) }
    }

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch { settings.setTheme(theme) }
    }

    fun exportFileName(): String = backup.fileName()

    /**
     * Export in die gewählte Datei. Läuft im `viewModelScope`, damit ein Drehen des Geräts den Schreibvorgang nicht
     * abbricht und eine leere Datei zurücklässt.
     */
    fun export(uri: Uri) {
        viewModelScope.launch {
            val ok = runCatching { documents.write(uri, backup.export()) }.isSuccess
            messages.send(if (ok) SettingsMessage.ExportDone else SettingsMessage.ExportFailed)
        }
    }

    /** Import aus der gewählten Datei: lesen (begrenzt), prüfen, dann bestätigen lassen. */
    fun import(uri: Uri) {
        viewModelScope.launch { onImportFile(documents.read(uri, BackupCodec.MAX_CHARS)) }
    }

    /** Datei gelesen (oder [text] `null`, wenn das Lesen scheiterte): prüfen, dann bestätigen lassen. */
    fun onImportFile(text: String?) {
        importDialogState.value = if (text == null) {
            ImportDialog.Failed(ImportError.Read)
        } else {
            try {
                ImportDialog.Confirm(backup.check(text))
            } catch (e: ImportException) {
                ImportDialog.Failed(e.error)
            }
        }
    }

    fun dismissImport() {
        importDialogState.value = null
    }

    fun confirmImport() {
        val dialog = importDialogState.value as? ImportDialog.Confirm ?: return
        importDialogState.value = null
        viewModelScope.launch { messages.send(SettingsMessage.ImportDone(backup.import(dialog.data))) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L

        /** Johannes 3,16. */
        val PREVIEW_VERSE = VerseRef(43, 3, 16)
    }
}
