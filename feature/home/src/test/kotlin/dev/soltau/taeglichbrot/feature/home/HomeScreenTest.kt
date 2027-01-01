/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

@file:OptIn(ExperimentalRoborazziApi::class)

package dev.soltau.taeglichbrot.feature.home

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityCheckOptions
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityChecker
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.checkRoboAccessibility
import dev.soltau.taeglichbrot.core.designsystem.theme.TaeglichBrotTheme
import dev.soltau.taeglichbrot.core.model.StreakState
import kotlinx.datetime.LocalDate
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

/** Alle Zustände der Startseite (F06) mit festen UiStates, als Screenshot unter src/test/snapshots/. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class HomeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val card = ContinueCard(
        "Johannes",
        3,
        "Es war aber ein Mensch unter den Pharisäern mit Namen Nikodemus, ein Oberster unter den Juden.",
        tomorrow = false,
    )
    private val actions = HomeActions({}, {}, {}, {}, {}, {})

    private fun show(state: HomeUiState, name: String) {
        compose.setContent { TaeglichBrotTheme { HomeScreen(state, actions) } }
        compose.onRoot().captureRoboImage("src/test/snapshots/home_$name.png")
        compose.onRoot().checkRoboAccessibility(A11yChecks)
    }

    @Test
    fun locked() {
        val state = HomeUiState(
            status = HomeStatus.Locked,
            lockedCount = 4,
            remainingMinutes = 5,
            streak = StreakState(8, true, null, null),
            bestStreak = 21,
            continueCard = card,
        )
        show(state, "locked")
        compose.onNodeWithText("4 Apps warten").assertExists()
        compose.onNodeWithText("Noch 5 Minuten lesen").assertExists()
        compose.onNodeWithText("Tage am Stück gelesen").assertExists()
        compose.onNodeWithText("Rekord: 21 Tage", substring = true).assertExists()
        compose.onNodeWithText("Jetzt lesen").assertExists()
    }

    @Test
    fun freeWithUsedJoker() {
        val joker = LocalDate(2026, 11, 29)
        val state = HomeUiState(
            status = HomeStatus.Free,
            lockedCount = 1,
            readMinutes = 1,
            streak = StreakState(1, false, LocalDate(2026, 12, 7), joker),
            continueCard = card.copy(tomorrow = true),
        )
        show(state, "free")
        compose.onNodeWithText("Frei bis Mitternacht").assertExists()
        compose.onNodeWithText("Heute 1 Minute gelesen").assertExists()
        compose.onNodeWithText("Tag am Stück gelesen").assertExists()
        compose.onNodeWithText("Joker genutzt · wieder bereit ab Mo., 7.12.", substring = true).assertExists()
        compose.onNodeWithText("Morgen weiter bei").assertExists()
        compose.onNodeWithText("Weiterlesen").assertExists()
    }

    @Test
    fun pause() {
        show(HomeUiState(status = HomeStatus.Pause, pauseMinutesLeft = 4, continueCard = card), "pause")
        compose.onNodeWithText("Notfall-Pause").assertExists()
        compose.onNodeWithText("Noch 4 Minuten frei").assertExists()
    }

    @Test
    fun offService() {
        show(HomeUiState(status = HomeStatus.OffService, oemKilled = true, continueCard = card), "off_service")
        compose.onNodeWithText("Die Bedienungshilfe ist nicht eingeschaltet.").assertExists()
        compose.onNodeWithText("Einschalten").assertExists()
        compose.onNodeWithText("Akku-Einstellungen öffnen").assertExists()
    }

    @Test
    fun offSwitch() {
        show(HomeUiState(status = HomeStatus.OffSwitch, continueCard = card), "off_switch")
        compose.onNodeWithText("Du hast die Sperre ausgeschaltet.").assertExists()
    }

    @Test
    fun offNoApps() {
        show(HomeUiState(status = HomeStatus.OffNoApps, continueCard = card), "off_noapps")
        compose.onNodeWithText("Apps auswählen").assertExists()
        compose.onNodeWithText("Lies heute und starte deine Serie.").assertExists()
    }

    @Test
    fun freeWithLimit() {
        val state = HomeUiState(HomeStatus.Free, readMinutes = 5, limitMinutes = 30, limitMinutesLeft = 18)
        show(state.copy(continueCard = card.copy(tomorrow = true)), "limit_free")
        compose.onNodeWithText("Noch 18 von 30 Minuten").assertExists()
        compose.onNodeWithText("Frei bis Mitternacht").assertDoesNotExist()
    }

    @Test
    fun limitReachedReadAgain() {
        val state = HomeUiState(HomeStatus.LimitReached, limitMinutes = 30, roundMinutes = 5, continueCard = card)
        show(state, "limit_read")
        compose.onNodeWithText("Limit erreicht").assertExists()
        compose.onNodeWithText("Noch 5 Minuten lesen").assertExists()
        compose.onNodeWithText("Jetzt lesen").assertExists()
    }

    @Test
    fun limitReachedStayLocked() {
        show(HomeUiState(HomeStatus.LimitReached, limitMinutes = 30, continueCard = card), "limit_stay")
        compose.onNodeWithText("Morgen geht es weiter.").assertExists()
    }
}
