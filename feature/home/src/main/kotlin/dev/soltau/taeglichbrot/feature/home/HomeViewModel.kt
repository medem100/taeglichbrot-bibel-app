/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.soltau.taeglichbrot.core.bible.BibleRepository
import dev.soltau.taeglichbrot.core.data.AccessibilityStatus
import dev.soltau.taeglichbrot.core.data.DeviceStateRepository
import dev.soltau.taeglichbrot.core.data.LockStateHolder
import dev.soltau.taeglichbrot.core.data.ProgressRepository
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.data.SystemRestrictions
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.VerseRef
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class HomeViewModel @Inject constructor(
    private val bible: BibleRepository,
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    device: DeviceStateRepository,
    private val lockState: LockStateHolder,
    private val accessibility: AccessibilityStatus,
    private val restrictions: SystemRestrictions,
    private val clock: AppClock,
) : ViewModel() {
    private val advancedProtection = MutableStateFlow(restrictions.advancedProtectionEnabled())

    /** Jede Sekunde: Pausen-Restzeit live, Statuswechsel um Mitternacht sichtbar (F06). */
    private val ticker = flow {
        while (true) {
            lockState.refreshDate()
            emit(clock.now())
            delay(TICK_MS)
        }
    }

    private val streak = combine(progress.days, lockState.currentDay) { _, day -> day }
        .mapLatest { progress.streak(it) }

    private val continueCard = progress.position
        .distinctUntilChangedBy { it.chapterRef }
        .mapLatest { position ->
            val book = bible.book(position.bookId)
            val first = bible.verse(VerseRef(position.bookId, position.chapter, 1))?.text.orEmpty()
            ContinueCard(book.name, position.chapter, first, tomorrow = false)
        }

    private val today = lockState.currentDay.flatMapLatest { progress.day(it) }

    val state: StateFlow<HomeUiState> = combine(
        lockState.state.filterNotNull(),
        today,
        combine(accessibility.isEnabled, device.state, advancedProtection) { enabled, d, ap ->
            Triple(enabled, d.serviceWasEnabled, ap)
        },
        combine(streak, progress.bestStreak, continueCard, ::Triple),
        ticker,
    ) { lock, record, (enabled, wasEnabled, ap), (s, best, card), now ->
        HomeStateMapper.map(lock, record, enabled, wasEnabled, s, best, card, now, clock.timeZone(), ap)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), HomeUiState())

    /** F03: Bei jeder Rückkehr zur App den Status der Bedienungshilfe neu lesen. */
    fun onResume() {
        accessibility.refresh()
        advancedProtection.value = restrictions.advancedProtectionEnabled()
        lockState.refreshDate()
    }

    /** Fehler-Karte »Du hast die Sperre ausgeschaltet.« → Schalter wieder an. */
    fun turnLockOn() {
        viewModelScope.launch { settings.setLockEnabled(true) }
    }

    private companion object {
        const val TICK_MS = 1_000L
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
