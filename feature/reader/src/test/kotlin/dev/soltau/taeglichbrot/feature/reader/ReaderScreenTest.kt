/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

@file:OptIn(ExperimentalRoborazziApi::class)

package dev.soltau.taeglichbrot.feature.reader

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityCheckOptions
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityChecker
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.checkRoboAccessibility
import dev.soltau.taeglichbrot.core.designsystem.theme.TaeglichBrotTheme
import dev.soltau.taeglichbrot.core.model.Book
import dev.soltau.taeglichbrot.core.model.Testament
import dev.soltau.taeglichbrot.core.model.Verse
import dev.soltau.taeglichbrot.core.model.VerseRef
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

/** Lese-Ansicht (F05) als Screenshot mit Accessibility-Prüfung. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class ReaderScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val john = Book(43, "Johannes", "Joh", Testament.New, 21)
    private val verses = listOf(
        "Es war aber ein Mensch unter den Pharisäern mit Namen Nikodemus, ein Oberster unter den Juden.",
        "Der kam zu Jesu bei der Nacht und sprach zu ihm: Meister, wir wissen, daß du bist ein Lehrer " +
            "von Gott gekommen.",
        "Jesus antwortete und sprach zu ihm: Wahrlich, wahrlich ich sage dir: Es sei denn, daß jemand " +
            "von neuem geboren werde.",
    ).mapIndexed { i, text -> Verse(VerseRef(43, 3, i + 1), text) }

    private fun show(state: ReaderUiState, name: String) {
        compose.setContent { TaeglichBrotTheme { ReaderScreen(state, {}, {}, { _, _ -> }, {}, {}, {}) } }
        compose.onRoot().captureRoboImage("src/test/snapshots/reader_$name.png")
        compose.onRoot().checkRoboAccessibility(A11yChecks)
    }

    private val reading = ReaderUiState(
        content = ChapterContent(john, 3, verses, initialVerse = 1, next = john to 4),
        goalSeconds = 300,
        readSeconds = 130,
        books = listOf(john),
    )

    @Test
    fun reading() {
        show(reading, "reading")
        compose.onNodeWithContentDescription("Johannes 3, Buch und Kapitel wählen").assertExists()
    }

    @Test
    fun doneWithBannerBackToApp() {
        show(
            reading.copy(readSeconds = 300, done = true, showBanner = true, backToApp = BackToApp("a", "Instagram")),
            "done",
        )
    }
}
