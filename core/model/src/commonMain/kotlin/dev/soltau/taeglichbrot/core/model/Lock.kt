/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.model

import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

/**
 * Zustand der Sperre im Speicher (docs/02, `LockStateHolder`). Der Accessibility Service entscheidet damit ohne I/O.
 *
 * @property enabled Schalter »Sperre« an **und** mindestens eine App gewählt.
 * @property today Tag, für den [todayCompleted] und [remainingSeconds] gelten.
 */
public data class LockState(
    val enabled: Boolean,
    val lockedPackages: Set<String>,
    val today: LocalDate,
    val todayCompleted: Boolean,
    val pauseUntil: Instant?,
    val pauseUsedToday: Boolean,
    val remainingSeconds: Int,
    /** Tageslimit (F11); `null` = aus. */
    val limit: LimitStatus? = null,
)

/** Wanduhr und Zeitzone des Handys (R19). In Tests ersetzbar. */
public interface AppClock {
    public fun now(): Instant

    public fun timeZone(): TimeZone
}

/** Monotone Zeit für den Lese-Timer (R06a, `SystemClock.elapsedRealtime()`). */
public fun interface ElapsedTimeSource {
    public fun elapsedRealtimeMs(): Long
}
