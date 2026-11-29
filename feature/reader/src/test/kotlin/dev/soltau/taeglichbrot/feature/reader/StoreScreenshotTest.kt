/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.reader

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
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

private const val STORE_DIR = "../../fastlane/metadata/android/de-DE/images/phoneScreenshots"
private const val STORE_VERSE_JOHN_3_16 = "Also hat Gott die Welt geliebt, daß er seinen eingeborenen Sohn gab, " +
    "auf daß alle, die an ihn glauben, nicht verloren werden, sondern das ewige Leben haben."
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
    fun reader() {
        val john = Book(43, "Johannes", "Joh", Testament.New, 21)
        val verses = listOf(
            JOHN_3_1,
            "Der kam zu Jesu bei der Nacht und sprach zu ihm: Meister, wir wissen, daß du bist ein Lehrer von Gott " +
                "gekommen; denn niemand kann die Zeichen tun, die du tust, es sei denn Gott mit ihm.",
            "Jesus antwortete und sprach zu ihm: Wahrlich, wahrlich, ich sage dir: Es sei denn, daß jemand von neuem " +
                "geboren werde, so kann er das Reich Gottes nicht sehen.",
            "Nikodemus spricht zu ihm: Wie kann ein Mensch geboren werden wenn er alt ist? Kann er auch wiederum in " +
                "seiner Mutter Leib gehen und geboren werden?",
            "Jesus antwortete: Wahrlich, wahrlich ich sage dir: Es sei denn daß jemand geboren werde aus Wasser und " +
                "Geist, so kann er nicht in das Reich Gottes kommen.",
            "Was vom Fleisch geboren wird, das ist Fleisch; und was vom Geist geboren wird, das ist Geist.",
            "Laß dich’s nicht wundern, daß ich dir gesagt habe: Ihr müsset von neuem geboren werden.",
            "Der Wind bläst, wo er will, und du hörst sein Sausen wohl; aber du weißt nicht, woher er kommt und " +
                "wohin er fährt. Also ist ein jeglicher, der aus dem Geist geboren ist.",
            "Nikodemus antwortete und sprach zu ihm: Wie mag solches zugehen?",
            "Jesus antwortete und sprach zu ihm: Bist du ein Meister in Israel und weißt das nicht?",
            "Wahrlich, wahrlich ich sage dir: Wir reden, was wir wissen, und zeugen, was wir gesehen haben; und ihr " +
                "nehmt unser Zeugnis nicht an.",
            "Glaubet ihr nicht, wenn ich euch von irdischen Dingen sage, wie würdet ihr glauben, wenn ich euch von " +
                "himmlischen Dingen sagen würde?",
            "Und niemand fährt gen Himmel, denn der vom Himmel herniedergekommen ist, nämlich des Menschen Sohn, der " +
                "im Himmel ist.",
            "Und wie Mose in der Wüste eine Schlange erhöht hat, also muß des Menschen Sohn erhöht werden,",
            "auf das alle, die an ihn glauben, nicht verloren werden, sondern das ewige Leben haben.",
            STORE_VERSE_JOHN_3_16,
            "Denn Gott hat seinen Sohn nicht gesandt in die Welt, daß er die Welt richte, sondern daß die Welt durch " +
                "ihn selig werde.",
        ).mapIndexed { i, text -> Verse(VerseRef(43, 3, i + 1), text) }
        val state = ReaderUiState(
            content = ChapterContent(john, 3, verses, initialVerse = 1, next = john to 4),
            goalSeconds = 300,
            readSeconds = 130,
            books = listOf(john),
        )
        compose.setContent { TaeglichBrotTheme { ReaderScreen(state, {}, {}, { _, _ -> }, {}, {}, {}) } }
        compose.onRoot().captureRoboImage("$STORE_DIR/2_lesen.png")
    }
}
