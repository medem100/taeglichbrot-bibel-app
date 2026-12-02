/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.domain

import dev.soltau.taeglichbrot.core.model.StreakState
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/** Serie und Joker (docs/05, R07–R12). Die Serie wird immer neu berechnet, nie gezählt. */
public object StreakRules {
    /** R11: Ein Joker ist wieder bereit am Tag `lastJokerDay + 8` (7 volle Tage dazwischen). */
    public const val JOKER_COOLDOWN_DAYS: Int = 8

    /**
     * Berechnet die Serie vom ersten geschafften Tag an vorwärts (R10), damit die Joker eindeutig vergeben werden.
     *
     * - R07: Heute zählt mit, wenn geschafft; ein noch offener heutiger Tag bricht die Serie nicht.
     * - R08: Ein einzelner verpasster Tag wird überbrückt, wenn der letzte Joker mindestens 8 Tage zurückliegt.
     * - R09: Zwei verpasste Tage am Stück beenden die Serie, ohne einen Joker zu verbrauchen.
     * - R10: Ein Joker braucht eine laufende Serie vor dem verpassten Tag.
     * - R20: Tage nach [today] werden ignoriert.
     */
    public fun compute(completedDays: Set<LocalDate>, today: LocalDate): StreakState {
        val completed = completedDays.filter { it <= today }.toSet()
        val first = completed.minOrNull() ?: return StreakState.EMPTY
        val todayCompleted = today in completed
        val last = if (todayCompleted) today else today.plus(DatePeriod(days = -1))

        var current = 0
        var lastJoker: LocalDate? = null
        var day = first
        while (day <= last) {
            if (day in completed) {
                current++
            } else {
                val next = day.plus(ONE_DAY)
                val singleGap = next in completed || (next == today && !todayCompleted)
                if (current > 0 && singleGap && jokerReady(lastJoker, day)) {
                    lastJoker = day
                } else {
                    current = 0
                }
            }
            day = day.plus(ONE_DAY)
        }

        val available = jokerReady(lastJoker, today)
        return StreakState(
            current = current,
            jokerAvailable = available,
            jokerAvailableAgainOn = if (available) null else lastJoker?.plus(DatePeriod(days = JOKER_COOLDOWN_DAYS)),
            lastJokerDay = lastJoker,
        )
    }

    /** R12: Der Rekord sinkt nie. */
    public fun bestStreak(storedBest: Int, current: Int): Int = maxOf(storedBest, current)

    private fun jokerReady(lastJoker: LocalDate?, day: LocalDate): Boolean =
        lastJoker == null || day >= lastJoker.plus(DatePeriod(days = JOKER_COOLDOWN_DAYS))

    private val ONE_DAY = DatePeriod(days = 1)
}
