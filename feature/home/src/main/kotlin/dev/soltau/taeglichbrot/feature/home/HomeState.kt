/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.home

import dev.soltau.taeglichbrot.core.domain.DayRules
import dev.soltau.taeglichbrot.core.domain.PauseRules
import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.LockState
import dev.soltau.taeglichbrot.core.model.StreakState
import kotlin.time.Instant
import kotlinx.datetime.TimeZone

/** Zustand der Status-Karte (F06, F03 »Status Sperre aktiv«). */
internal enum class HomeStatus {
    Locked,
    Free,
    Pause,

    /** Tageslimit aufgebraucht (F11). */
    LimitReached,

    /** Bedienungshilfe aus. */
    OffService,

    /** Schalter »Sperre« aus. */
    OffSwitch,

    /** Keine App ausgewählt. */
    OffNoApps,
    ;

    val isOff: Boolean get() = this == OffService || this == OffSwitch || this == OffNoApps
}

/** Stil des Buttons »Jetzt lesen« (F06): höchstens ein Filled-Button pro Screen (D33). */
internal enum class ReadButtonStyle { Filled, Tonal, Text }

/** Karte »Weiter bei Johannes 3«. */
internal data class ContinueCard(val bookName: String, val chapter: Int, val firstVerse: String, val tomorrow: Boolean)

internal data class HomeUiState(
    val status: HomeStatus = HomeStatus.Locked,
    val lockedCount: Int = 0,
    val remainingMinutes: Int = 0,
    val readMinutes: Int = 0,
    val pauseMinutesLeft: Int = 0,
    val streak: StreakState = StreakState.EMPTY,
    val bestStreak: Int = 0,
    val continueCard: ContinueCard? = null,
    val oemKilled: Boolean = false,
    /** Erweiterter Schutz von Android verhindert die Sperre (F01, D45); ersetzt den Hersteller-Hinweis. */
    val advancedProtection: AdvancedProtectionHint? = null,
    /** Tageslimit in Minuten; `null` = aus (F11). */
    val limitMinutes: Int? = null,
    val limitMinutesLeft: Int = 0,
    /** »Nochmal lesen«: Minuten bis zur nächsten Runde; `null` bei »Gesperrt bleiben«. */
    val roundMinutes: Int? = null,
) {
    val readButton: ReadButtonStyle
        get() = when {
            status.isOff -> ReadButtonStyle.Tonal
            status == HomeStatus.Locked || roundMinutes != null -> ReadButtonStyle.Filled
            else -> ReadButtonStyle.Text
        }

    /** Fehler-Karten haben den Filled-Button »Einschalten« bzw. »Apps auswählen«. */
    val filledButtonCount: Int
        get() = (if (status.isOff && advancedProtection == null) 1 else 0) +
            (if (readButton == ReadButtonStyle.Filled) 1 else 0)
}

/** [Active]: vor der Einrichtung (`advanced_protection`), [Revoked]: Sperre war an (`advanced_protection_revoked`). */
internal enum class AdvancedProtectionHint { Active, Revoked }

private const val SECONDS_PER_MINUTE = 60

/** Reine Abbildung der Daten auf den Startseiten-Zustand (testbar ohne Android). */
internal object HomeStateMapper {
    @Suppress("LongParameterList")
    fun map(
        lock: LockState,
        today: DayRecord?,
        serviceEnabled: Boolean,
        serviceWasEnabled: Boolean,
        streak: StreakState,
        bestStreak: Int,
        continueCard: ContinueCard?,
        now: Instant,
        timeZone: TimeZone,
        advancedProtection: Boolean = false,
    ): HomeUiState {
        val completed = lock.todayCompleted && lock.today == DayRules.dateOf(now, timeZone)
        val status = status(lock, completed, serviceEnabled, PauseRules.isActive(lock.pauseUntil, now))
        val pauseLeftSeconds = lock.pauseUntil?.let { (it - now).inWholeSeconds.toInt() } ?: 0
        val round = lock.limit?.readSecondsLeft?.takeIf { status == HomeStatus.LimitReached }?.let(::ceilMinutes)
        return HomeUiState(
            status = status,
            lockedCount = lock.lockedPackages.size,
            remainingMinutes = ceilMinutes(lock.remainingSeconds),
            readMinutes = (today?.readSeconds ?: 0) / SECONDS_PER_MINUTE,
            pauseMinutesLeft = ceilMinutes(pauseLeftSeconds.coerceAtLeast(0)),
            streak = streak,
            bestStreak = bestStreak,
            continueCard = continueCard?.copy(tomorrow = completed && round == null),
            oemKilled = serviceWasEnabled && !serviceEnabled && !advancedProtection,
            advancedProtection = advancedProtectionHint(serviceEnabled, serviceWasEnabled, advancedProtection),
            limitMinutes = lock.limit?.minutes,
            limitMinutesLeft = ceilMinutes(lock.limit?.secondsLeft ?: 0),
            roundMinutes = round,
        )
    }

    private fun status(lock: LockState, completed: Boolean, serviceEnabled: Boolean, pauseActive: Boolean) = when {
        !serviceEnabled -> HomeStatus.OffService
        lock.lockedPackages.isEmpty() -> HomeStatus.OffNoApps
        !lock.enabled -> HomeStatus.OffSwitch
        completed && lock.limit?.isExhausted != true -> HomeStatus.Free
        pauseActive -> HomeStatus.Pause
        completed -> HomeStatus.LimitReached
        else -> HomeStatus.Locked
    }

    private fun advancedProtectionHint(enabled: Boolean, wasEnabled: Boolean, active: Boolean) = when {
        enabled || !active -> null
        wasEnabled -> AdvancedProtectionHint.Revoked
        else -> AdvancedProtectionHint.Active
    }

    private fun ceilMinutes(seconds: Int): Int = (seconds + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE
}
