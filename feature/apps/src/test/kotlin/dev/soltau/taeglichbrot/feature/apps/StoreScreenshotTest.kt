/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.apps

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
    fun appSelection() {
        val distracting = listOf(
            InstalledApp("demo.feed", "Feed"),
            InstalledApp("demo.clips", "Clips"),
            InstalledApp("demo.chat", "Chat"),
        )
        val others = listOf("Kalender", "Kamera", "Notizen", "Rechner", "Uhr", "Wetter")
            .map { InstalledApp("demo.${it.lowercase()}", it) }
        val state = AppsUiState(
            apps = distracting + others,
            distracting = distracting,
            all = others,
            selected = distracting.map { it.packageName }.toSet(),
        )
        compose.setContent {
            TaeglichBrotTheme { AppsScreen(state, AppsMode.Onboarding, {}, { _, _ -> }, {}, {}, { null }) }
        }
        compose.onRoot().captureRoboImage("$STORE_DIR/4_einrichten.png")
    }
}
