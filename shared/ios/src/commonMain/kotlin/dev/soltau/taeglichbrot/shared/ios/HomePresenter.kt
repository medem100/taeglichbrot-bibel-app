/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.shared.ios

import dev.soltau.taeglichbrot.core.bible.BibleRepository
import dev.soltau.taeglichbrot.core.data.LockStateHolder
import dev.soltau.taeglichbrot.core.data.ProgressRepository
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.domain.DayRules
import dev.soltau.taeglichbrot.core.domain.PauseRules
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.VerseRef
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch

/** Zustand der Statuskarte auf iOS (F06, RI05). */
public enum class HomeStatus {
    Locked,
    Free,
    Pause,

    /** Bildschirmzeit nicht erlaubt (statt »Bedienungshilfe aus«). */
    OffPermission,

    /** Schalter »Sperre« aus. */
    OffSwitch,

    /** Keine App ausgewählt. */
    OffNoApps,
    ;

    public val isOff: Boolean get() = this == OffPermission || this == OffSwitch || this == OffNoApps
}

/** Alles für die Startseite (F06) in Swift-freundlichen Typen. */
public data class HomeSnapshot(
    val status: HomeStatus,
    val selectedCount: Int,
    val remainingMinutes: Int,
    val readMinutes: Int,
    val pauseMinutesLeft: Int,
    val streak: Int,
    val jokerAvailable: Boolean,
    val bestStreak: Int,
    val continueBook: String,
    val continueChapter: Int,
    val continueFirstVerse: String,
    /** Heute geschafft: »Morgen weiter bei …«. */
    val continueTomorrow: Boolean,
) {
    /** Höchstens ein gefüllter Button pro Screen (D33): »Jetzt lesen« ist nur bei `Locked` gefüllt. */
    val readButtonFilled: Boolean get() = status == HomeStatus.Locked
}

/**
 * Logik der Startseite für iOS, nach dem Android-`HomeStateMapper`. Ob die Bildschirmzeit erlaubt ist und wie viele
 * Apps gewählt sind, meldet Swift über [setLockAvailability] (FamilyControls, RI05).
 */
@OptIn(ExperimentalCoroutinesApi::class)
public class HomePresenter internal constructor(
    private val scope: CoroutineScope,
    private val bible: BibleRepository,
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val lockState: LockStateHolder,
    private val clock: AppClock,
) {
    private val availability = MutableStateFlow(Availability(permitted = false, selectedCount = 0))

    private data class Availability(val permitted: Boolean, val selectedCount: Int)

    /** Jede Sekunde neu: Pausen-Restzeit live, Wechsel um Mitternacht sichtbar (F06). */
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
            Triple(book.name, position.chapter, first)
        }

    public val snapshots: Flow<HomeSnapshot> = combine(
        lockState.state.filterNotNull(),
        lockState.currentDay.flatMapLatest { progress.day(it) },
        combine(availability, settings.settings, ::Pair),
        combine(streak, progress.bestStreak, continueCard, ::Triple),
        ticker,
    ) { lock, record, (available, s), (st, best, card), now ->
        val completed = lock.todayCompleted && lock.today == DayRules.dateOf(now, clock.timeZone())
        val status = when {
            !available.permitted -> HomeStatus.OffPermission
            available.selectedCount == 0 -> HomeStatus.OffNoApps
            !s.lockEnabled -> HomeStatus.OffSwitch
            completed -> HomeStatus.Free
            PauseRules.isActive(lock.pauseUntil, now) -> HomeStatus.Pause
            else -> HomeStatus.Locked
        }
        val pauseLeft = lock.pauseUntil?.let { (it - now).inWholeSeconds.toInt() }?.coerceAtLeast(0) ?: 0
        HomeSnapshot(
            status = status,
            selectedCount = available.selectedCount,
            remainingMinutes = ceilMinutes(lock.remainingSeconds),
            readMinutes = (record?.readSeconds ?: 0) / SECONDS_PER_MINUTE,
            pauseMinutesLeft = ceilMinutes(pauseLeft),
            streak = st.current,
            jokerAvailable = st.jokerAvailable,
            bestStreak = best,
            continueBook = card.first,
            continueChapter = card.second,
            continueFirstVerse = card.third,
            continueTomorrow = completed,
        )
    }

    /** RI05: Bildschirmzeit erlaubt? Wie viele Apps/Kategorien sind gewählt? Kommt aus Swift (FamilyControls). */
    public fun setLockAvailability(permitted: Boolean, selectedCount: Int) {
        availability.value = Availability(permitted, selectedCount)
    }

    /** Fehlerkarte »Du hast die Sperre ausgeschaltet.« → Schalter wieder an. */
    public fun turnLockOn() {
        scope.launch { settings.setLockEnabled(true) }
    }

    /** Bei jeder Rückkehr in den Vordergrund: Datum neu prüfen (R19). */
    public fun onForeground() {
        lockState.refreshDate()
    }

    private fun ceilMinutes(seconds: Int): Int = (seconds + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE

    private companion object {
        const val TICK_MS = 1_000L
        const val SECONDS_PER_MINUTE = 60
    }
}
