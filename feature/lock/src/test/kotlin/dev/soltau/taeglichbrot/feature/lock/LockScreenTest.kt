/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

@file:OptIn(ExperimentalRoborazziApi::class)

package dev.soltau.taeglichbrot.feature.lock

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityCheckOptions
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityChecker
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.checkRoboAccessibility
import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.designsystem.theme.TaeglichBrotTheme
import dev.soltau.taeglichbrot.core.model.LimitMode
import dev.soltau.taeglichbrot.core.model.LimitStatus
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Regeln des Accessibility Scanners (ATF) auf jedem Screenshot; Warnungen lassen den Test scheitern (T50). */
private val A11yChecks = RoborazziATFAccessibilityCheckOptions(
    failureLevel = RoborazziATFAccessibilityChecker.CheckLevel.Warning,
)

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class LockScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val verse = LockVerse(
        "Der Mensch lebt nicht vom Brot allein, sondern von einem jeglichen Wort, das durch den Mund Gottes geht.",
        "Matthäus",
        4,
        4,
    )

    private fun show(state: LockUiState, actions: LockActions = LockActions({}, {}, {}), name: String? = null) {
        compose.setContent { TaeglichBrotTheme { LockScreen(state, "Instagram", null, actions) } }
        if (name != null) compose.onRoot().captureRoboImage("src/test/snapshots/lock_$name.png")
        compose.onRoot().checkRoboAccessibility(A11yChecks)
    }

    @Test
    fun remainingMinutesAreRoundedUpBeforeTheFirstFullMinute() {
        val state = LockUiState(verse = verse, goalMinutes = 5, readSeconds = 59, remainingSeconds = 241)
        assertThat(state.showProgress).isFalse()
        assertThat(state.remainingMinutes).isEqualTo(5)
        show(state, name = "locked")
        compose.onNodeWithText("Instagram wartet").assertExists()
        compose.onNodeWithText("Dein Brot für heute wartet.").assertExists()
        compose.onNodeWithText("Noch 5 Minuten lesen, dann ist alles frei bis Mitternacht.").assertExists()
        compose.onNodeWithText("Matthäus 4,4 · Luther 1912").assertExists()
    }

    @Test
    fun oneMinuteLeftUsesSingular() {
        show(LockUiState(verse = verse, goalMinutes = 1, remainingSeconds = 30))
        compose.onNodeWithText("Noch 1 Minute lesen, dann ist alles frei bis Mitternacht.").assertExists()
    }

    @Test
    fun progressTextAfterTwoMinutesTenSeconds() {
        // 2 Min 10 s gelesen bei Ziel 5: Restzeit 2:50 → aufgerundet 3 Minuten; angezeigt wird der Fortschritt (docs/06).
        val state = LockUiState(verse = verse, goalMinutes = 5, readSeconds = 130, remainingSeconds = 170)
        assertThat(state.remainingMinutes).isEqualTo(3)
        assertThat(state.showProgress).isTrue()
        show(state)
        compose.onNodeWithText("Heute schon 2 von 5 Minuten gelesen.").assertExists()
    }

    @Test
    fun usedPauseIsDisabledUntilTomorrow() {
        show(
            LockUiState(verse = verse, goalMinutes = 5, remainingSeconds = 300, pauseAvailable = false),
            name = "pause_used",
        )
        compose.onNodeWithText("Notfall-Pause morgen wieder").assertIsNotEnabled()
    }

    @Test
    fun pauseAsksBeforeStarting() {
        var started = false
        show(
            LockUiState(verse = verse, goalMinutes = 5, remainingSeconds = 300),
            LockActions(onRead = {}, onStartPause = { started = true }, onHome = {}),
        )
        compose.onNodeWithText("Notfall-Pause").performClick()
        compose.onNodeWithText("Notfall-Pause starten?").assertExists()
        assertThat(started).isFalse()
        compose.onNodeWithText("Starten").performClick()
        assertThat(started).isTrue()
    }

    private fun limit(used: Int, readLeft: Int?, mode: LimitMode = LimitMode.ReadAgain) =
        LimitStatus(30, mode, usedSeconds = used, allowedSeconds = 1800, extraRounds = 0, readSecondsLeft = readLeft)

    @Test
    fun R30_limitReachedOffersReadingAgain() {
        val state = LockUiState(verse = verse, goalMinutes = 5, readSeconds = 300, limit = limit(1800, 241))
        show(state, name = "limit_read")
        compose.onNodeWithText("Dein Limit für heute ist erreicht.").assertExists()
        compose.onNodeWithText("Noch 5 Minuten lesen, dann sind deine Apps wieder 30 Minuten frei.").assertExists()
        compose.onNodeWithText("Jetzt lesen").assertExists()
    }

    @Test
    fun R32_stayLockedHasNoReadButtonButPauseAndHome() {
        val limit = limit(1800, null, LimitMode.StayLocked)
        show(LockUiState(verse = verse, goalMinutes = 5, readSeconds = 300, limit = limit), name = "limit_stay")
        compose.onNodeWithText("Morgen nach dem Lesen sind deine Apps wieder frei.").assertExists()
        compose.onNodeWithText("Jetzt lesen").assertDoesNotExist()
        compose.onNodeWithText("Notfall-Pause").assertExists()
        compose.onNodeWithText("Zum Startbildschirm").assertExists()
    }

    @Test
    fun remainingTextNamesTheLimitBeforeReading() {
        show(LockUiState(verse = verse, goalMinutes = 5, remainingSeconds = 300, limit = limit(0, null)))
        compose.onNodeWithText("Noch 5 Minuten lesen, dann sind deine Apps 30 Minuten frei.").assertExists()
    }
}
