/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

@file:OptIn(ExperimentalRoborazziApi::class)

package dev.soltau.taeglichbrot.feature.onboarding

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityCheckOptions
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityChecker
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.checkRoboAccessibility
import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.data.AccessibilityStatus
import dev.soltau.taeglichbrot.core.designsystem.theme.TaeglichBrotTheme
import dev.soltau.taeglichbrot.core.model.ReadingPosition
import kotlin.time.Instant
import kotlinx.coroutines.flow.update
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

/**
 * F01: Kompletter Durchlauf des Onboardings mit simuliertem Service-Status, Disclosure wörtlich, Sonderfälle.
 * Screenshots unter src/test/snapshots/.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class OnboardingTest {
    @get:Rule
    val compose = createComposeRule()

    private val settings = FakeSettings()
    private val device = FakeDevice()
    private val progress = FakeProgress()
    private val restrictions = FakeRestrictions()
    private val clock = FakeClock(Instant.parse("2026-11-28T09:00:00Z"))
    private val accessibility = AccessibilityStatus(ApplicationProvider.getApplicationContext())
    private var finished = false
    private lateinit var viewModel: OnboardingViewModel

    private fun start() {
        viewModel = OnboardingViewModel(settings, device, progress, FakeBible(), accessibility, restrictions, clock)
        compose.setContent {
            TaeglichBrotTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                val setup by viewModel.setup.state.collectAsStateWithLifecycle()
                val enabled by viewModel.setup.serviceEnabled.collectAsStateWithLifecycle()
                OnboardingScreen(
                    state = state,
                    setup = setup,
                    serviceEnabled = enabled,
                    actions = OnboardingActions(
                        onNext = viewModel::next,
                        onBack = viewModel::back,
                        onGoal = viewModel::setGoal,
                        onChooseStart = viewModel::chooseStart,
                        onFinish = { viewModel.finish { finished = true } },
                        setup = ServiceSetupActions(
                            onAccept = viewModel.setup::accept,
                            onDismissHowto = viewModel.setup::dismissHowto,
                            onOpenAccessibilitySettings = viewModel.setup::onSettingsOpened,
                            onOpenAppInfo = viewModel.setup::onSettingsOpened,
                        ),
                    ),
                    appsStep = { _, onContinue -> Button(onClick = onContinue) { Text(APPS_STEP) } },
                )
            }
        }
        compose.waitForIdle()
    }

    private fun click(text: String) {
        compose.onNodeWithText(text).performClick()
        compose.waitForIdle()
    }

    /** F11: Wer nur der alten Fassung zugestimmt hat, stimmt vor dem ersten Limit erneut zu. */
    @Test
    fun R27_limitConsentStoresNewVersionAndLimit() {
        device.flow.update { it.copy(disclosureAcceptedAt = clock.instant, disclosureVersion = 1) }
        assertThat(device.flow.value.needsLimitConsent).isTrue()
        var done = false
        LimitConsentViewModel(device, settings, clock).accept(minutes = 30) { done = true }
        compose.waitForIdle()
        assertThat(device.flow.value.needsLimitConsent).isFalse()
        assertThat(settings.flow.value.limitMinutes).isEqualTo(30)
        assertThat(done).isTrue()
    }

    private fun capture(name: String) {
        compose.onRoot().captureRoboImage("src/test/snapshots/onboarding_$name.png")
        compose.onRoot().checkRoboAccessibility(A11yChecks)
    }

    @Test
    fun completeRunWithSimulatedService() {
        start()
        compose.onNodeWithText("Was wirklich satt macht.").assertExists()
        compose.onNodeWithText("Der Mensch lebt nicht vom Brot allein.").assertExists()
        compose.onNodeWithText("Matthäus 4,4 · Luther 1912").assertExists()
        capture("1_welcome")
        click("Los geht's")

        click(APPS_STEP)

        compose.onNodeWithText("Schritt 2 von 4").assertExists()
        compose.onNodeWithText("Wie lange willst du am Tag lesen?").assertExists()
        click("10")
        capture("3_goal")
        click("Weiter")
        assertThat(settings.flow.value.goalMinutes).isEqualTo(10)

        compose.onNodeWithText("Schritt 3 von 4").assertExists()
        compose.onNodeWithText("Am Anfang (1. Mose 1)").assertExists()
        capture("4_start")
        click("Weiter")
        assertThat(progress.positionFlow.value).isEqualTo(ReadingPosition.START)

        compose.onNodeWithText("Schritt 4 von 4").assertExists()
        DISCLOSURE.forEach { compose.onNodeWithText(it).assertExists() }
        capture("5_disclosure")
        click("Zustimmen")
        assertThat(device.flow.value.disclosureAcceptedAt).isEqualTo(clock.instant)
        compose.onNodeWithText(HOWTO).assertExists()
        click("Zu den Einstellungen")

        // Simuliert: Die Bedienungshilfe verbindet sich nach dem Einschalten in der Systemeinstellung.
        accessibility.onServiceConnected()
        compose.waitForIdle()
        compose.onNodeWithText("Alles bereit.").assertExists()
        compose.onNodeWithText("Ab jetzt wartet dein Brot für heute, bevor Instagram öffnet.").assertExists()
        capture("6_done")
        assertThat(device.flow.value.onboardingStep).isEqualTo(OnboardingStep.Done.number)

        click("Zur Startseite")
        assertThat(settings.flow.value.onboardingDone).isTrue()
        assertThat(finished).isTrue()
    }

    @Test
    fun notNowSkipsSystemSettingsAndShowsLaterHint() {
        device.flow.update { it.copy(onboardingStep = OnboardingStep.Lock.number) }
        start()
        click("Nicht jetzt")
        compose.onNodeWithText("Fast fertig.").assertExists()
        compose.onNodeWithText("Du kannst die Sperre später in den Einstellungen einschalten.").assertExists()
        assertThat(device.flow.value.disclosureAcceptedAt).isNull()
        capture("6_done_off")
    }

    @Test
    fun serviceAlreadyOnSkipsDisclosure() {
        device.flow.update { it.copy(onboardingStep = OnboardingStep.Start.number) }
        accessibility.onServiceConnected()
        start()
        click("Weiter")
        compose.onNodeWithText("Alles bereit.").assertExists()
        compose.onNodeWithText(DISCLOSURE.first()).assertDoesNotExist()
    }

    @Test
    fun resumesAtLastOpenStepAndGoesBack() {
        device.flow.update { it.copy(onboardingStep = OnboardingStep.Start.number) }
        start()
        compose.onNodeWithText("Wo willst du anfangen?").assertExists()
        viewModel.back()
        compose.waitForIdle()
        compose.onNodeWithText("Wie lange willst du am Tag lesen?").assertExists()
        assertThat(device.flow.value.onboardingStep).isEqualTo(OnboardingStep.Goal.number)
    }

    @Test
    fun customStartIsSaved() {
        device.flow.update { it.copy(onboardingStep = OnboardingStep.Start.number) }
        start()
        viewModel.chooseStart(StartPoint(bookId = 3, chapter = 2, custom = true))
        compose.waitForIdle()
        compose.onNodeWithText("Offenbarung 2").assertExists()
        click("Weiter")
        assertThat(progress.positionFlow.value).isEqualTo(ReadingPosition(3, 2))
    }

    @Test
    fun advancedProtectionReplacesDisclosure() {
        restrictions.advanced = true
        device.flow.update { it.copy(onboardingStep = OnboardingStep.Lock.number) }
        start()
        compose.onNodeWithText(ADVANCED).assertExists()
        compose.onNodeWithText(DISCLOSURE.first()).assertDoesNotExist()
        capture("5_advanced_protection")
    }

    @Test
    fun restrictedSettingsHintAfterUnsuccessfulReturn() {
        restrictions.restricted = true
        device.flow.update { it.copy(onboardingStep = OnboardingStep.Lock.number) }
        start()
        click("Zustimmen")
        click("Zu den Einstellungen")
        viewModel.onResume()
        compose.waitForIdle()
        compose.onNodeWithText(RESTRICTED).assertExists()
        compose.onNodeWithText("App-Info öffnen").assertExists()
    }

    private companion object {
        const val APPS_STEP = "Apps-Schritt"
        const val HOWTO =
            "Tippe auf »Installierte Apps« (oder »Heruntergeladene Apps«), dann auf »Täglich Brot« und schalte es ein."
        const val ADVANCED =
            "Die Sperre ist auf diesem Handy nicht möglich, weil der erweiterte Schutz von Android aktiv ist."
        const val RESTRICTED = "Android blockiert die Bedienungshilfe für Apps, die nicht aus dem Play Store " +
            "kommen. Öffne die App-Info, tippe oben rechts auf ⋮ und dann auf »Eingeschränkte Einstellungen zulassen«."

        /** Wortlaut aus F01, nicht kürzen. */
        val DISCLOSURE = listOf(
            "Täglich Brot braucht die Bedienungshilfe",
            "Damit Täglich Brot gesperrte Apps erkennen kann, nutzt die App die Bedienungshilfe-Schnittstelle " +
                "(AccessibilityService) von Android.",
            "Was die App damit tut: Sie erfährt, welche App gerade geöffnet wird. Ist es eine App, die du gesperrt " +
                "hast, und hast du heute noch nicht gelesen, zeigt Täglich Brot den Sperrbildschirm. " +
                "Nur wenn du ein Tageslimit einstellst, misst sie auch, wie lange deine gesperrten Apps heute " +
                "zusammen offen waren.",
            "Was die App nicht tut: Sie liest keine Inhalte von Bildschirmen, keine Eingaben, keine Nachrichten " +
                "und keine Passwörter. Sie speichert nicht, welche Apps du wann benutzt. Für ein Tageslimit merkt " +
                "sie sich nur eine Summe für heute, ohne App-Namen. Es werden keine Daten an irgendjemanden " +
                "gesendet – die App hat keinen Internetzugang.",
            "Du kannst die Bedienungshilfe jederzeit in den Android-Einstellungen wieder ausschalten.",
            "Zustimmen",
            "Nicht jetzt",
        )
    }
}
