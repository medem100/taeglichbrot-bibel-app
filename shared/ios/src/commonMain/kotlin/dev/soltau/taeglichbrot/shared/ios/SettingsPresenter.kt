/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.shared.ios

import dev.soltau.taeglichbrot.core.bible.BibleRepository
import dev.soltau.taeglichbrot.core.data.BackupData
import dev.soltau.taeglichbrot.core.data.BackupRepository
import dev.soltau.taeglichbrot.core.data.ImportException
import dev.soltau.taeglichbrot.core.data.LockStateHolder
import dev.soltau.taeglichbrot.core.data.ProgressRepository
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.AppTheme
import dev.soltau.taeglichbrot.core.model.ReadingPosition
import dev.soltau.taeglichbrot.core.model.VerseRef
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

/** Alles für die Einstellungen (F07) in Swift-freundlichen Typen. */
public data class SettingsSnapshot(
    val lockEnabled: Boolean,
    val goalMinutes: Int,
    /** Heutiges Ziel weicht ab: »Gilt ab morgen.« (R01). */
    val goalFromTomorrow: Boolean,
    val fontStep: Int,
    /** `system`, `light` oder `dark`. */
    val themeKey: String,
    val positionBookId: Int,
    val positionBookName: String,
    val positionChapter: Int,
)

/** Ergebnis der Prüfung einer Importdatei (F09): entweder Anzahl der Tage oder der Fehler. */
public data class ImportCheck(val days: Int, val error: String?)

/** Logik der Einstellungen für iOS, nach dem Android-`SettingsViewModel` (ohne Bedienungshilfe-Teile). */
@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("LongParameterList") // Handgeschriebener Graph statt DI (D59): alle Abhängigkeiten im Konstruktor.
public class SettingsPresenter internal constructor(
    private val scope: CoroutineScope,
    private val settings: SettingsRepository,
    private val progress: ProgressRepository,
    private val bible: BibleRepository,
    private val lockState: LockStateHolder,
    private val clock: AppClock,
    private val backup: BackupRepository,
) {
    private var pendingImport: BackupData? = null

    public val snapshots: Flow<SettingsSnapshot> = combine(
        settings.settings,
        lockState.currentDay.flatMapLatest { progress.day(it) },
        progress.position,
    ) { s, today, position ->
        SettingsSnapshot(
            lockEnabled = s.lockEnabled,
            goalMinutes = s.goalMinutes,
            goalFromTomorrow = today != null && today.goalSeconds != s.goalMinutes * SECONDS_PER_MINUTE,
            fontStep = s.fontStep,
            themeKey = s.theme.key,
            positionBookId = position.bookId,
            positionBookName = bible.book(position.bookId).name,
            positionChapter = position.chapter,
        )
    }

    /** Johannes 3,16 für die Vorschau der Schriftgröße. */
    public suspend fun previewVerse(): String = bible.verse(VerseRef(PREVIEW_BOOK, PREVIEW_CHAPTER, PREVIEW_VERSE))
        ?.text.orEmpty()

    /** D09: jederzeit, ohne Hürde. */
    public fun setLockEnabled(enabled: Boolean) {
        scope.launch { settings.setLockEnabled(enabled) }
    }

    /** R01/R01a: Die Einstellung gilt ab morgen; heute nur, solange heute nichts gelesen wurde. */
    public fun setGoal(minutes: Int) {
        scope.launch {
            settings.setGoalMinutes(minutes)
            progress.changeGoal(lockState.currentDay.value, minutes)
        }
    }

    public fun setFontStep(step: Int) {
        scope.launch { settings.setFontStep(step) }
    }

    public fun setTheme(key: String) {
        scope.launch { settings.setTheme(AppTheme.fromKey(key)) }
    }

    /** Leseposition (R26): Auswahl setzt die Position auf Vers 1. */
    public fun setPosition(bookId: Int, chapter: Int) {
        scope.launch {
            val current = progress.position.first()
            progress.savePosition(
                ReadingPosition(bookId, chapter, verse = 1, completedBibleRounds = current.completedBibleRounds),
                clock.now(),
            )
        }
    }

    /** Dateiname `taeglich-brot-backup-YYYY-MM-DD.json` (F09). */
    public fun exportFileName(): String = backup.fileName()

    public suspend fun exportText(): String = backup.export()

    /** Prüft eine Importdatei vollständig, bevor etwas geändert wird. `text == null`: Datei nicht lesbar. */
    public fun checkImport(text: String?): ImportCheck {
        pendingImport = null
        if (text == null) return ImportCheck(days = 0, error = "Read")
        return try {
            val data = backup.check(text)
            pendingImport = data
            ImportCheck(days = data.days.size, error = null)
        } catch (e: ImportException) {
            ImportCheck(days = 0, error = e.error.name)
        }
    }

    /** Nach der Bestätigung: übernehmen. Gibt `[Tage, Serie]` für »Importiert: 23 Tage, Serie 8.« zurück. */
    public suspend fun confirmImport(): List<Int> {
        val data = pendingImport ?: return emptyList()
        pendingImport = null
        val result = backup.import(data)
        return listOf(result.days, result.streak)
    }

    private companion object {
        const val SECONDS_PER_MINUTE = 60
        const val PREVIEW_BOOK = 43
        const val PREVIEW_CHAPTER = 3
        const val PREVIEW_VERSE = 16
    }
}
