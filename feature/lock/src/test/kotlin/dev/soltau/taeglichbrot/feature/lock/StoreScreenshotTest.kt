/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.lock

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.soltau.taeglichbrot.core.designsystem.theme.TaeglichBrotTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val STORE_DIR = "../../fastlane/metadata/android/de-DE/images/phoneScreenshots"
private const val STORE_VERSE_JOHN_3_16 = "Also hat Gott die Welt geliebt, daß er seinen eingeborenen Sohn gab, " +
    "auf daß alle, die an ihn glauben, nicht verloren werden, sondern das ewige Leben haben."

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
    fun lockScreen() {
        val verse = LockVerse(STORE_VERSE_JOHN_3_16, "Johannes", 3, 16)
        compose.setContent {
            TaeglichBrotTheme {
                LockScreen(
                    LockUiState(verse = verse, goalMinutes = 5, readSeconds = 0, remainingSeconds = 300),
                    "Feed",
                    null,
                    LockActions({}, {}, {}),
                )
            }
        }
        compose.onRoot().captureRoboImage("$STORE_DIR/1_sperrbildschirm.png")
    }
}
