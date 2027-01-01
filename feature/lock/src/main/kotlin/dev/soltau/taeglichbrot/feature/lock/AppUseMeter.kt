/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.lock

import dev.soltau.taeglichbrot.core.model.ElapsedTimeSource
import kotlinx.datetime.LocalDate

/**
 * Misst für das Tageslimit (F11, R29), wie lange heute gewählte Apps vorne waren: eine Summe, ohne App-Namen, mit
 * monotoner Zeit. Um Mitternacht beginnt sie bei null.
 */
internal class AppUseMeter(private val elapsed: ElapsedTimeSource) {
    private var day: LocalDate? = null
    private var totalMs = 0L
    private var startedAtMs: Long? = null

    val isRunning: Boolean get() = startedAtMs != null

    /**
     * Schließt den laufenden Abschnitt ab und misst weiter, wenn [counting].
     *
     * @param storedSeconds schon gespeicherte Zeit für [today] (nach einem Neustart des Service).
     */
    fun update(today: LocalDate, storedSeconds: Int, counting: Boolean) {
        val now = elapsed.elapsedRealtimeMs()
        if (day == today) {
            totalMs += startedAtMs?.let { now - it } ?: 0
        } else {
            day = today
            totalMs = 0
        }
        totalMs = maxOf(totalMs, storedSeconds * MS_PER_SECOND)
        startedAtMs = now.takeIf { counting }
    }

    /** Ganze Sekunden bis zum letzten [update]. */
    val usedSeconds: Int get() = (totalMs / MS_PER_SECOND).toInt()

    private companion object {
        const val MS_PER_SECOND = 1_000L
    }
}
