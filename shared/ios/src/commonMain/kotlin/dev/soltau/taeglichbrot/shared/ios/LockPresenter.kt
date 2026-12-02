/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.shared.ios

import dev.soltau.taeglichbrot.core.bible.BibleRepository
import dev.soltau.taeglichbrot.core.data.DeviceStateRepository
import dev.soltau.taeglichbrot.core.data.LockStateHolder
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.domain.DayRules
import dev.soltau.taeglichbrot.core.domain.LockRules
import dev.soltau.taeglichbrot.core.domain.PauseRules
import dev.soltau.taeglichbrot.core.model.AppClock
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapLatest

/**
 * Was die Sperre auf iOS gerade tun soll (RI01–RI07). Swift setzt danach den Shield und schreibt den Snapshot für die
 * Erweiterungen in die App Group. Zeitpunkte als Millisekunden seit 1970 (`0` = keiner), Datum als `YYYY-MM-DD`.
 */
public data class LockDecision(
    /** RI01: Shield gesetzt genau dann, wenn nicht frei (R16–R18). */
    val shield: Boolean,
    val lockEnabled: Boolean,
    val hasSelection: Boolean,
    val today: String,
    val todayCompleted: Boolean,
    val pauseUntilEpochMs: Long,
    val pauseUsedToday: Boolean,
    val remainingSeconds: Int,
    val verseText: String,
    val verseBook: String,
    val verseChapter: Int,
    val verseNumber: Int,
) {
    /** Aufgerundete Minuten für »Noch 3 Minuten lesen«. */
    val remainingMinutes: Int get() = (remainingSeconds + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE

    private companion object {
        const val SECONDS_PER_MINUTE = 60
    }
}

/**
 * Entscheidet für iOS, ob der Shield stehen muss (docs/10-ios.md, »Sperre«), mit denselben Regeln wie Android
 * ([LockRules]). Paketnamen gibt es auf iOS nicht: Ob Apps gewählt sind, meldet Swift über [setSelectionCount]
 * (`FamilyActivitySelection`).
 */
@OptIn(ExperimentalCoroutinesApi::class)
public class LockPresenter internal constructor(
    private val lockState: LockStateHolder,
    private val settings: SettingsRepository,
    private val device: DeviceStateRepository,
    private val bible: BibleRepository,
    private val clock: AppClock,
) {
    private val selection = MutableStateFlow(0)

    /** Jede Sekunde neu prüfen: Pausenende und Mitternacht werden ohne weiteres Ereignis sichtbar (R14, R14a). */
    private val ticker = flow {
        while (true) {
            lockState.refreshDate()
            emit(clock.now())
            delay(TICK_MS)
        }
    }

    /** Vers des Tages für den Shield; fehlt er, bleibt der Text leer, die Sperre gilt trotzdem. */
    private val verse = lockState.currentDay.mapLatest { day ->
        runCatching {
            bible.verseOfTheDay(day.toEpochDays()).let { v ->
                Triple(v.text, bible.book(v.ref.bookId).name, v.ref.chapter to v.ref.verse)
            }
        }.getOrDefault(Triple("", "", 0 to 0))
    }

    public val decisions: Flow<LockDecision> = combine(
        lockState.state.filterNotNull(),
        settings.settings,
        selection,
        verse,
        ticker,
    ) { state, s, selected, (text, book, chapterVerse), now ->
        val enabled = s.lockEnabled && selected > 0
        val ios = state.copy(enabled = enabled)
        LockDecision(
            shield = enabled && !LockRules.isUnlocked(ios, now, clock.timeZone()),
            lockEnabled = s.lockEnabled,
            hasSelection = selected > 0,
            today = state.today.toString(),
            todayCompleted = state.todayCompleted,
            pauseUntilEpochMs = state.pauseUntil?.takeIf { PauseRules.isActive(it, now) }?.toEpochMilliseconds() ?: 0,
            pauseUsedToday = state.pauseUsedToday,
            remainingSeconds = state.remainingSeconds,
            verseText = text,
            verseBook = book,
            verseChapter = chapterVerse.first,
            verseNumber = chapterVerse.second,
        )
    }.distinctUntilChanged()

    /** Anzahl der gewählten Apps, Kategorien und Webseiten (`FamilyActivitySelection`). */
    public fun setSelectionCount(count: Int) {
        selection.value = count
    }

    /**
     * F08 aus der App: Notfall-Pause starten (R13). Gibt das Ende in Millisekunden zurück oder `0`, wenn die Pause
     * heute schon benutzt wurde.
     */
    public suspend fun startPause(): Long {
        lockState.refreshDate()
        val today = lockState.currentDay.value
        if (!PauseRules.canStart(device.state.first().pauseUsedOn, today)) return 0
        val pause = PauseRules.start(clock.now(), today)
        device.startPause(pause.until, pause.usedOn)
        return pause.until.toEpochMilliseconds()
    }

    /** RI03: Eine Pause, die der Shield gestartet hat, nachträglich übernehmen (Ereignis aus der App Group). */
    public suspend fun recordPauseStarted(atEpochMs: Long) {
        val at = Instant.fromEpochMilliseconds(atEpochMs)
        val day = DayRules.dateOf(at, clock.timeZone())
        val pause = PauseRules.start(at, day)
        if (device.state.first().pauseUsedOn != day) device.startPause(pause.until, pause.usedOn)
    }

    private companion object {
        const val TICK_MS = 1_000L
    }
}
