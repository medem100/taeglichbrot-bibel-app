/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.model

import kotlinx.datetime.LocalDate

/** Erlaubte Tageslimits in Minuten (F11). `0` = aus (Standard, R27). */
public object LimitMinutes {
    public const val OFF: Int = 0
    public val allowed: List<Int> = listOf(OFF, 15, 30, 60, 120)

    /** Unbekannte Werte (z. B. aus einem Import) schalten das Limit aus. */
    public fun sanitize(minutes: Int): Int = if (minutes in allowed) minutes else OFF
}

/** Was nach dem Limit gilt (F11, D93). */
public enum class LimitMode(public val key: String) {
    /** R30: Eine volle Lesezeit gibt wieder ein volles Limit. */
    ReadAgain("read_again"),

    /** R32: Gesperrt bis Mitternacht. */
    StayLocked("stay_locked"),
    ;

    public companion object {
        public fun fromKey(key: String?): LimitMode = entries.firstOrNull { it.key == key } ?: ReadAgain
    }
}

/**
 * Stand des Tageslimits an [day] (docs/03, `limit_*`). Enthält bewusst keine App-Namen.
 *
 * @property usedSeconds Genutzte Zeit aller gewählten Apps zusammen (R29).
 * @property extraRounds Zusätzliche Runden durch erneutes Lesen (R30).
 * @property readMark Gelesene Sekunden beim Erreichen des Limits; `null` = nicht erreicht.
 */
public data class LimitUsage(
    val day: LocalDate,
    val usedSeconds: Int = 0,
    val extraRounds: Int = 0,
    val readMark: Int? = null,
)

/** Tageslimit im [LockState]. Im Zustand `null`, wenn das Limit aus ist (R27). */
public data class LimitStatus(
    val minutes: Int,
    val mode: LimitMode,
    val usedSeconds: Int,
    val allowedSeconds: Int,
    val extraRounds: Int,
    /** Noch zu lesen bis zur nächsten Runde; `null`, solange das Limit nicht erreicht ist oder keine Runde folgt. */
    val readSecondsLeft: Int?,
) {
    /** R28 */
    val isExhausted: Boolean get() = usedSeconds >= allowedSeconds
    val secondsLeft: Int get() = (allowedSeconds - usedSeconds).coerceAtLeast(0)
}
