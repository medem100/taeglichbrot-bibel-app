/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.lock

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.soltau.taeglichbrot.core.bible.BibleRepository
import dev.soltau.taeglichbrot.core.data.DeviceStateRepository
import dev.soltau.taeglichbrot.core.data.LockStateHolder
import dev.soltau.taeglichbrot.core.data.ProgressRepository
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.domain.LockRules
import dev.soltau.taeglichbrot.core.domain.PauseRules
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.AppTheme
import dev.soltau.taeglichbrot.core.model.LimitStatus
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Vers des Tages mit Stellenangabe. */
internal data class LockVerse(val text: String, val bookName: String, val chapter: Int, val verse: Int)

/** Zustand des Sperrbildschirms (F04). */
internal data class LockUiState(
    val blockedPackage: String = "",
    val verse: LockVerse? = null,
    val goalMinutes: Int = 0,
    val readSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val pauseAvailable: Boolean = true,
    /** Heute geschafft, Pause läuft oder Sperre aus: der Sperrbildschirm schließt sich. */
    val unlocked: Boolean = false,
    val theme: AppTheme = AppTheme.System,
    /** Tageslimit (F11); `null` = aus. */
    val limit: LimitStatus? = null,
) {
    val limitReached: Boolean get() = limit?.isExhausted == true

    /** »Nochmal lesen«: Minuten bis zur nächsten Runde, aufgerundet. `null` bei »Gesperrt bleiben«. */
    val roundMinutes: Int?
        get() = limit?.takeIf { it.isExhausted }?.readSecondsLeft
            ?.let { (it + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE }

    /** »Jetzt lesen« nur, wenn Lesen die Apps öffnet. */
    val canRead: Boolean get() = !limitReached || roundMinutes != null

    /** `lock_progress` statt `lock_remaining`, sobald heute mindestens eine volle Minute gelesen wurde (docs/06). */
    val showProgress: Boolean get() = readSeconds >= SECONDS_PER_MINUTE
    val readMinutes: Int get() = readSeconds / SECONDS_PER_MINUTE
    val remainingMinutes: Int get() = (remainingSeconds + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE

    private companion object {
        const val SECONDS_PER_MINUTE = 60
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class LockViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val bible: BibleRepository,
    progress: ProgressRepository,
    settings: SettingsRepository,
    private val device: DeviceStateRepository,
    private val lockState: LockStateHolder,
    private val clock: AppClock,
) : ViewModel() {
    private val blockedPackage: String = savedStateHandle.get<String>(LockActivity.EXTRA_PACKAGE).orEmpty()

    private val verse = lockState.currentDay.mapLatest { day ->
        val verse = bible.verseOfTheDay(day.toEpochDays())
        LockVerse(verse.text, bible.book(verse.ref.bookId).name, verse.ref.chapter, verse.ref.verse)
    }

    val state: StateFlow<LockUiState> = combine(
        lockState.state.filterNotNull(),
        lockState.currentDay.flatMapLatest { progress.day(it) },
        settings.settings,
        verse,
    ) { lock, record, s, v ->
        val goalSeconds = record?.goalSeconds ?: (s.goalMinutes * SECONDS_PER_MINUTE)
        LockUiState(
            blockedPackage = blockedPackage,
            verse = v,
            goalMinutes = goalSeconds / SECONDS_PER_MINUTE,
            readSeconds = record?.readSeconds ?: 0,
            remainingSeconds = lock.remainingSeconds,
            pauseAvailable = !lock.pauseUsedToday,
            unlocked = LockRules.isUnlocked(lock, clock.now(), clock.timeZone()),
            theme = s.theme,
            limit = lock.limit?.takeIf { lock.todayCompleted || !it.isExhausted },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), LockUiState(blockedPackage))

    /** F08/R13: Notfall-Pause starten. Danach schließt sich der Sperrbildschirm über [LockUiState.unlocked]. */
    fun startPause() {
        viewModelScope.launch {
            lockState.refreshDate()
            val today = lockState.currentDay.value
            val current = lockState.state.value ?: return@launch
            if (current.pauseUsedToday) return@launch
            val pause = PauseRules.start(clock.now(), today)
            device.startPause(pause.until, pause.usedOn)
        }
    }

    fun onResume() {
        lockState.refreshDate()
    }

    private companion object {
        const val SECONDS_PER_MINUTE = 60
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
