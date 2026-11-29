/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.home

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.soltau.taeglichbrot.core.designsystem.theme.TaeglichBrotTheme
import dev.soltau.taeglichbrot.core.model.StreakState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val STORE_DIR = "../../fastlane/metadata/android/de-DE/images/phoneScreenshots"
private const val JOHN_3_1 = "Es war aber ein Mensch unter den Pharisäern mit Namen Nikodemus, ein Oberster unter " +
    "den Juden."

/**
 * T61: Store-Screenshot mit Demo-Daten (docs/08, Store-Eintrag). Schreibt beim Aufnehmen
 * (`./gradlew recordRoborazziDebug`) direkt nach fastlane/metadata/android/de-DE/images/phoneScreenshots/.
 * Nur Fantasie-Apps, keine fremden Marken (P3).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h731dp-xxhdpi")
class StoreScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun home() {
        val state = HomeUiState(
            status = HomeStatus.Locked,
            lockedCount = 3,
            remainingMinutes = 3,
            streak = StreakState(8, true, null, null),
            bestStreak = 21,
            continueCard = ContinueCard("Johannes", 3, JOHN_3_1, tomorrow = false),
        )
        compose.setContent { TaeglichBrotTheme { HomeScreen(state, HomeActions({}, {}, {}, {}, {}, {})) } }
        compose.onRoot().captureRoboImage("$STORE_DIR/3_startseite.png")
    }
}
