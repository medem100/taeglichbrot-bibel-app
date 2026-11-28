/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.domain

import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.model.StreakState
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.junit.Test

/**
 * Serie und Joker (R07–R12) mit den Beispielen A–I aus docs/05-geschaeftsregeln.md.
 * Muster: `G` geschafft, `-` nicht geschafft, `o` heute noch offen. Das letzte Zeichen ist heute.
 */
class StreakRulesTest {
    private val start = LocalDate(2026, 11, 1)

    private fun streak(pattern: String): Pair<StreakState, List<LocalDate>> {
        val days = pattern.indices.map { start.plus(DatePeriod(days = it)) }
        val completed = pattern.indices.filter { pattern[it] == 'G' }.map { days[it] }.toSet()
        return StreakRules.compute(completed, days.last()) to days
    }

    @Test
    fun exampleA_R07_fourCompletedDays() {
        val (state, _) = streak("GGGG")
        assertThat(state.current).isEqualTo(4)
        assertThat(state.jokerAvailable).isTrue()
        assertThat(state.jokerAvailableAgainOn).isNull()
    }

    @Test
    fun exampleB_R07_openTodayDoesNotBreakStreak() {
        val (state, _) = streak("GGGo")
        assertThat(state.current).isEqualTo(3)
        assertThat(state.jokerAvailable).isTrue()
    }

    @Test
    fun exampleC_R08_R11_jokerBridgesSingleMissedDay() {
        val (state, days) = streak("GG-G")
        assertThat(state.current).isEqualTo(3)
        assertThat(state.jokerAvailable).isFalse()
        assertThat(state.lastJokerDay).isEqualTo(days[2])
        assertThat(state.jokerAvailableAgainOn).isEqualTo(days[2].plus(DatePeriod(days = 8)))
    }

    @Test
    fun exampleD_R09_twoMissedDaysEndStreakWithoutUsingJoker() {
        val (state, _) = streak("G--G")
        assertThat(state.current).isEqualTo(1)
        assertThat(state.jokerAvailable).isTrue()
        assertThat(state.lastJokerDay).isNull()
    }

    @Test
    fun exampleE_R08_secondGapWithinSevenDaysEndsStreak() {
        val (state, days) = streak("G-GG-G")
        assertThat(state.current).isEqualTo(1)
        assertThat(state.jokerAvailable).isFalse()
        assertThat(state.lastJokerDay).isEqualTo(days[1])
    }

    @Test
    fun exampleF_R08_R11_gapsEightDaysApartUseTwoJokers() {
        val (state, days) = streak("G-GGGGGGG-G")
        assertThat(state.current).isEqualTo(9)
        assertThat(state.jokerAvailable).isFalse()
        assertThat(state.lastJokerDay).isEqualTo(days[9])
    }

    @Test
    fun exampleG_R07_neverRead() {
        val (state, _) = streak("---")
        assertThat(state).isEqualTo(StreakState.EMPTY)
    }

    @Test
    fun exampleH_R08_yesterdayMissedTodayOpenUsesJoker() {
        val (state, days) = streak("GG-o")
        assertThat(state.current).isEqualTo(2)
        assertThat(state.jokerAvailable).isFalse()
        assertThat(state.lastJokerDay).isEqualTo(days[2])
    }

    @Test
    fun exampleI_R09_jokerShownYesterdayIsFreeAgainAfterSecondMiss() {
        val (yesterdayView, _) = streak("GG-o")
        assertThat(yesterdayView.jokerAvailable).isFalse()
        val (state, _) = streak("GG--o")
        assertThat(state.current).isEqualTo(0)
        assertThat(state.jokerAvailable).isTrue()
        assertThat(state.lastJokerDay).isNull()
    }

    @Test
    fun R10_noJokerWithoutRunningStreak() {
        // Erster Tag verpasst: Es gibt keine Serie davor, also wird kein Joker vergeben.
        val (state, _) = streak("-G")
        assertThat(state.current).isEqualTo(1)
        assertThat(state.lastJokerDay).isNull()
    }

    @Test
    fun R10_jokerAfterBrokenStreakStillCountsForCooldown() {
        // Joker an Tag 2, Serie bricht an Tag 4/5, neue Serie: eine Lücke an Tag 7 liegt im Abstand < 8 → kein Joker.
        val (state, days) = streak("G-G--GG-G")
        assertThat(state.current).isEqualTo(1)
        assertThat(state.lastJokerDay).isEqualTo(days[1])
    }

    @Test
    fun R11_jokerAvailableAgainExactlyEightDaysLater() {
        val (onDay8, _) = streak("GG-GGGGGGGG")
        // Joker an Index 2, heute = Index 10 = Joker + 8.
        assertThat(onDay8.jokerAvailable).isTrue()
        assertThat(onDay8.jokerAvailableAgainOn).isNull()
        assertThat(onDay8.current).isEqualTo(10)
    }

    @Test
    fun R07_todayCompletedCountsAndYesterdayGapIsBridged() {
        val (state, _) = streak("G-G")
        assertThat(state.current).isEqualTo(2)
    }

    @Test
    fun R12_bestStreakNeverSinks() {
        assertThat(StreakRules.bestStreak(storedBest = 8, current = 3)).isEqualTo(8)
        assertThat(StreakRules.bestStreak(storedBest = 8, current = 9)).isEqualTo(9)
    }

    @Test
    fun R20_futureDaysAreIgnoredUntilReached() {
        val today = start
        val future = start.plus(DatePeriod(days = 1))
        val state = StreakRules.compute(setOf(today, future), today)
        assertThat(state.current).isEqualTo(1)
        val later = StreakRules.compute(setOf(today, future), future)
        assertThat(later.current).isEqualTo(2)
    }
}
