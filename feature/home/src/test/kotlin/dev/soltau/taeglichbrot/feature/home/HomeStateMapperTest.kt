/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.home

import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.LimitMode
import dev.soltau.taeglichbrot.core.model.LimitStatus
import dev.soltau.taeglichbrot.core.model.LockState
import dev.soltau.taeglichbrot.core.model.StreakState
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.junit.Test

class HomeStateMapperTest {
    private val berlin = TimeZone.of("Europe/Berlin")
    private val nov28 = LocalDate(2026, 11, 28)
    private val now = LocalDateTime(2026, 11, 28, 12, 0).toInstant(berlin)
    private val lock = LockState(
        enabled = true,
        lockedPackages = setOf("a", "b", "c", "d"),
        today = nov28,
        todayCompleted = false,
        pauseUntil = null,
        pauseUsedToday = false,
        remainingSeconds = 241,
    )

    private fun map(
        lock: LockState = this.lock,
        record: DayRecord? = null,
        service: Boolean = true,
        wasEnabled: Boolean = false,
        advanced: Boolean = false,
    ) = HomeStateMapper.map(lock, record, service, wasEnabled, StreakState.EMPTY, 0, null, now, berlin, advanced)

    @Test
    fun advancedProtectionReplacesOemHint() {
        val revoked = map(service = false, wasEnabled = true, advanced = true)
        assertThat(revoked.oemKilled).isFalse()
        assertThat(revoked.advancedProtection).isEqualTo(AdvancedProtectionHint.Revoked)
        assertThat(revoked.filledButtonCount).isEqualTo(0)
        assertThat(map(service = false, advanced = true).advancedProtection).isEqualTo(AdvancedProtectionHint.Active)
        assertThat(map(service = true, advanced = true).advancedProtection).isNull()
    }

    @Test
    fun lockedShowsAppCountAndRoundedUpMinutes() {
        val state = map()
        assertThat(state.status).isEqualTo(HomeStatus.Locked)
        assertThat(state.lockedCount).isEqualTo(4)
        assertThat(state.remainingMinutes).isEqualTo(5)
        assertThat(state.readButton).isEqualTo(ReadButtonStyle.Filled)
    }

    @Test
    fun freeShowsReadMinutesRoundedDownAndTomorrowCard() {
        val record = DayRecord(nov28, 300, readSeconds = 359, completedAt = now)
        val state = HomeStateMapper.map(
            lock.copy(todayCompleted = true, remainingSeconds = 0),
            record,
            serviceEnabled = true,
            serviceWasEnabled = true,
            streak = StreakState.EMPTY,
            bestStreak = 0,
            continueCard = ContinueCard("Johannes", 3, "Es war aber ein Mensch …", tomorrow = false),
            now = now,
            timeZone = berlin,
        )
        assertThat(state.status).isEqualTo(HomeStatus.Free)
        assertThat(state.readMinutes).isEqualTo(5)
        assertThat(state.continueCard?.tomorrow).isTrue()
        assertThat(state.readButton).isEqualTo(ReadButtonStyle.Text)
    }

    @Test
    fun completedYesterdayIsLockedAfterMidnight() {
        val state = map(lock.copy(today = LocalDate(2026, 11, 27), todayCompleted = true))
        assertThat(state.status).isEqualTo(HomeStatus.Locked)
    }

    @Test
    fun pauseShowsMinutesLeft() {
        val state = map(lock.copy(pauseUntil = now + 4.minutes + 1.seconds, pauseUsedToday = true))
        assertThat(state.status).isEqualTo(HomeStatus.Pause)
        assertThat(state.pauseMinutesLeft).isEqualTo(5)
        assertThat(state.readButton).isEqualTo(ReadButtonStyle.Text)
    }

    @Test
    fun offStatesInPriorityOrder() {
        assertThat(map(service = false).status).isEqualTo(HomeStatus.OffService)
        assertThat(map(lock.copy(enabled = false)).status).isEqualTo(HomeStatus.OffSwitch)
        assertThat(map(lock.copy(enabled = false, lockedPackages = emptySet())).status)
            .isEqualTo(HomeStatus.OffNoApps)
        assertThat(map(service = false).readButton).isEqualTo(ReadButtonStyle.Tonal)
    }

    @Test
    fun oemHintOnlyWhenServiceWasEnabledAndIsOff() {
        assertThat(map(service = false, wasEnabled = true).oemKilled).isTrue()
        assertThat(map(service = true, wasEnabled = true).oemKilled).isFalse()
        assertThat(map(service = false, wasEnabled = false).oemKilled).isFalse()
    }

    @Test
    fun atMostOneFilledButtonInEveryState() {
        HomeStatus.entries.forEach { status ->
            assertThat(HomeUiState(status = status).filledButtonCount).isAtMost(1)
        }
        // Im freien Zustand ist das Gold die Status-Karte: kein Filled-Button.
        assertThat(HomeUiState(status = HomeStatus.Free).filledButtonCount).isEqualTo(0)
    }

    private fun limited(used: Int, readLeft: Int?) = lock.copy(
        todayCompleted = true,
        limit = LimitStatus(30, LimitMode.ReadAgain, used, allowedSeconds = 1800, extraRounds = 0, readLeft),
    )

    @Test
    fun R28_limitShowsMinutesLeftAndThenReached() {
        val free = map(limited(used = 721, readLeft = null))
        assertThat(free.status).isEqualTo(HomeStatus.Free)
        assertThat(free.limitMinutesLeft).isEqualTo(18)
        val again = map(limited(used = 1800, readLeft = 241))
        assertThat(again.status).isEqualTo(HomeStatus.LimitReached)
        assertThat(again.roundMinutes).isEqualTo(5)
        assertThat(again.readButton).isEqualTo(ReadButtonStyle.Filled)
        val stay = map(limited(used = 1800, readLeft = null))
        assertThat(stay.roundMinutes).isNull()
        assertThat(stay.readButton).isEqualTo(ReadButtonStyle.Text)
        val pause = map(limited(used = 1800, readLeft = 241).copy(pauseUntil = now + 4.minutes))
        assertThat(pause.status).isEqualTo(HomeStatus.Pause)
        assertThat(pause.readButton).isEqualTo(ReadButtonStyle.Text)
    }
}
