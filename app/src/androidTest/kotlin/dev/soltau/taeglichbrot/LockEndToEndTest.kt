/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot

import android.app.UiAutomation
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Configurator
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * T53: Sperre Ende-zu-Ende (F03, F08) mit den Test-Apps aus `:testapps:blocked`. Die Test-Apps installiert CI vor dem
 * Lauf (`installADebug`, `installBDebug`). Der Service wird über die Shell eingeschaltet (docs/07, Teststrategie).
 *
 * Ein Durchlauf, weil die Schritte aufeinander aufbauen: Onboarding mit Testapp A → A gesperrt (Latenz) → B frei,
 * auch mit Benachrichtigungsleiste → Notfall-Pause gibt A frei.
 */
@RunWith(AndroidJUnit4::class)
class LockEndToEndTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    // UiAutomator unterdrückt sonst alle anderen Bedienungshilfen – auch den Service, den wir testen.
    private val device = Configurator.getInstance()
        .setUiAutomationFlags(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        .let { UiDevice.getInstance(instrumentation) }
    private val context: Context = instrumentation.targetContext

    @Before
    fun enableService() {
        val component = "${context.packageName}/dev.soltau.taeglichbrot.feature.lock.BlockerAccessibilityService"
        // Erst leeren: Ist der Wert nach einer Neuinstallation schon gesetzt, bindet das System sonst nicht neu.
        device.executeShellCommand("settings put secure enabled_accessibility_services null")
        SystemClock.sleep(SETTLE_MS)
        device.executeShellCommand("settings put secure enabled_accessibility_services $component")
        device.executeShellCommand("settings put secure accessibility_enabled 1")
        SystemClock.sleep(SETTLE_MS)
    }

    @Test
    fun lockJourney() {
        openApp()
        finishOnboarding()
        if (!waitFor("1 App wartet")) lockTestAppAInSettings()
        assertWithMessage("Startseite: Testapp A ist gesperrt").that(waitFor("1 App wartet")).isTrue()

        // F03: Gesperrte App → Sperrbildschirm. Latenz über 10 Läufe, gemessen am Systemlog
        // (START Testapp → START LockActivity), damit die UiAutomator-Abfragen nicht mitzählen.
        val latencies = List(RUNS) {
            device.pressHome()
            device.waitForIdle()
            device.executeShellCommand("logcat -c")
            launch(APP_A)
            assertWithMessage("Sperrbildschirm vor Testapp A").that(waitFor(LOCK_TITLE)).isTrue()
            startLatencyMs()
        }.filterNotNull()
        assertWithMessage("Läufe mit Messwert im Systemlog").that(latencies.size).isAtLeast(RUNS / 2)
        val median = latencies.sorted()[latencies.size / 2]
        Log.i(TAG, "Sperrbildschirm-Latenz: Median $median ms, Läufe $latencies")
        assertWithMessage("Median der Latenz laut Systemlog (ms)").that(median).isLessThan(maxLatencyMs())

        // F03: Nicht gesperrte App → kein Sperrbildschirm, auch nicht mit Tastatur, Dialog oder Benachrichtigungsleiste.
        device.pressHome()
        launch(APP_B)
        assertThat(waitFor("Testapp B")).isTrue()
        assertThat(appears(LOCK_TITLE)).isFalse()
        device.wait(Until.findObject(By.text("Eingabe")), WAIT_MS)?.click() // Tastatur (falls der Emulator eine zeigt)
        device.waitForIdle()
        assertThat(appears(LOCK_TITLE)).isFalse()
        // Tastatur offen lassen: Ohne Bildschirmtastatur würde »Zurück« die Testapp verlassen. Der Knopf liegt oben.
        // Über den Typ suchen, weil Android ihn je nach Version in Großbuchstaben zeigt.
        val dialogButton = device.wait(Until.findObject(By.clazz("android.widget.Button")), WAIT_MS)
        assertWithMessage("Dialog-Knopf in Testapp B").that(dialogButton).isNotNull()
        dialogButton?.click()
        val ok = device.wait(Until.findObject(By.res("android", "button1")), WAIT_MS)
        assertWithMessage("Dialog offen").that(ok).isNotNull()
        assertThat(appears(LOCK_TITLE)).isFalse()
        ok?.click()
        device.openNotification()
        device.waitForIdle()
        device.pressBack()
        assertThat(appears(LOCK_TITLE)).isFalse()
        assertWithMessage("Testapp B bleibt vorne").that(waitFor("Testapp B")).isTrue()

        // F08: Notfall-Pause → Testapp A ist frei.
        device.pressHome()
        launch(APP_A)
        assertThat(waitFor(LOCK_TITLE)).isTrue()
        tap("Notfall-Pause")
        tap("Starten")
        assertThat(waitFor("Testapp A")).isTrue()
        device.pressHome()
        launch(APP_A)
        assertThat(waitFor("Testapp A")).isTrue()
        assertThat(appears(LOCK_TITLE)).isFalse()
    }

    /** Über die Shell starten: zuverlässig auch, wenn gerade eine andere App vorne ist. */
    private fun openApp() {
        device.pressHome()
        device.executeShellCommand("am start -W -n ${context.packageName}/dev.soltau.taeglichbrot.MainActivity")
        device.waitForIdle()
    }

    /**
     * Onboarding (F01) von jedem Schritt aus bis zur Startseite; im Schritt »Apps« wird Testapp A gesperrt.
     * Lokal kann die App schon einen Zwischenstand haben, in CI startet sie frisch.
     */
    private fun finishOnboarding() {
        repeat(ONBOARDING_ROUNDS) {
            device.waitForIdle()
            when {
                device.hasObject(By.desc("Einstellungen")) -> return

                device.hasObject(By.text("Los geht's")) -> tap("Los geht's")

                device.hasObject(By.text("Schritt 1 von 4")) -> {
                    checkTestAppA()
                    tap("Weiter")
                }

                device.hasObject(By.text("Schritt 2 von 4")) -> {
                    tap("1")
                    tap("Weiter")
                }

                device.hasObject(By.text("Schritt 3 von 4")) -> tap("Weiter")

                device.hasObject(By.text("Schritt 4 von 4")) -> tap("Nicht jetzt")

                device.hasObject(By.text("Zur Startseite")) -> tap("Zur Startseite")

                else -> SystemClock.sleep(POLL_MS * 10)
            }
        }
    }

    private fun lockTestAppAInSettings() {
        device.wait(Until.findObject(By.desc("Einstellungen")), WAIT_MS)?.click()
        tap("Gesperrte Apps")
        checkTestAppA()
        device.pressBack()
        device.pressBack()
        device.waitForIdle()
    }

    /** App-Auswahl (F02): Testapp A suchen und anhaken, falls sie es noch nicht ist. */
    private fun checkTestAppA() {
        // Wie eine Person tippen; Compose übernimmt einen per UiAutomator gesetzten Text nicht zuverlässig.
        device.wait(Until.findObject(By.clazz("android.widget.EditText")), WAIT_MS)?.click()
        device.executeShellCommand("input text Testapp")
        device.waitForIdle()
        device.pressBack() // Tastatur schließen (sie ist nach dem Tippen offen)
        device.waitForIdle()
        device.wait(Until.hasObject(By.text("Testapp A")), WAIT_MS)
        val checked = By.checked(true).hasDescendant(By.text("Testapp A"))
        // Mehrere Versuche: Direkt nach der Suche kann die Liste noch neu aufbauen und den ersten Klick verlieren.
        // Nur klicken, solange die Zeile sichtbar nicht angehakt ist; ein zweiter Klick würde den Haken wieder entfernen.
        repeat(ATTEMPTS) {
            if (device.wait(Until.hasObject(checked), WAIT_MS / ATTEMPTS)) return@repeat
            try {
                val row = device.findObject(By.checkable(true).hasDescendant(By.text("Testapp A")))
                if (row != null && !row.isChecked) row.click()
            } catch (_: StaleObjectException) {
                // Liste wurde neu aufgebaut; im nächsten Versuch neu suchen.
            }
        }
        assertWithMessage("Testapp A angehakt").that(device.wait(Until.hasObject(checked), WAIT_MS)).isTrue()
    }

    /**
     * Abstand zwischen dem Start von Testapp A und dem Start der LockActivity laut Systemlog (ms).
     * API 26–28 loggen unter `ActivityManager`, neuere unter `ActivityTaskManager`. `null`, wenn das System die
     * gesperrte App samt schon offenem Sperrbildschirm nur nach vorn holt (dann gibt es keinen START der LockActivity).
     */
    private fun startLatencyMs(): Long? {
        val log = device.executeShellCommand("logcat -d -v epoch -s ActivityManager:I ActivityTaskManager:I")
        val starts = log.lines().filter { "START u0" in it }
        fun timeOf(marker: String): Long? = starts.firstOrNull { marker in it }
            ?.trim()?.substringBefore(' ')?.toDoubleOrNull()?.let { (it * MS_PER_S).toLong() }
        val app = requireNotNull(timeOf(APP_A)) { "Kein START für $APP_A im Systemlog: $log" }
        val lock = timeOf("LockActivity") ?: return null
        return lock - app
    }

    /**
     * Android 8/9 verzögern Activity-Starts aus dem Hintergrund bis zu 5 s nach »Home« (App-Wechsel-Sperre im
     * ActivityManager); erst ab Android 10 gilt das nicht mehr für Bedienungshilfen (D55).
     */
    private fun maxLatencyMs(): Long =
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) MAX_LEGACY_LATENCY_MS else MAX_CI_LATENCY_MS

    private fun launch(packageName: String) {
        val intent = requireNotNull(context.packageManager.getLaunchIntentForPackage(packageName)) {
            "$packageName ist nicht installiert (CI: :testapps:blocked:installADebug installBDebug)"
        }
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun waitFor(text: String): Boolean {
        val end = SystemClock.elapsedRealtime() + WAIT_MS
        while (SystemClock.elapsedRealtime() < end) {
            if (device.hasObject(By.text(text))) return true
            SystemClock.sleep(POLL_MS)
        }
        return false
    }

    /** Erscheint [text] innerhalb kurzer Zeit? Für »darf nicht kommen«-Prüfungen. */
    private fun appears(text: String): Boolean = device.wait(Until.hasObject(By.text(text)), NEGATIVE_WAIT_MS)

    private fun tap(text: String, screen: String? = null): Boolean {
        if (screen != null && !waitFor(screen)) return false
        repeat(ATTEMPTS) {
            device.waitForIdle()
            val node = device.wait(Until.findObject(By.text(text)), WAIT_MS) ?: return false
            try {
                node.click()
                device.waitForIdle()
                return true
            } catch (_: StaleObjectException) {
                // Während einer Übergangsanimation neu suchen.
            }
        }
        return false
    }

    private companion object {
        const val TAG = "LockEndToEndTest"
        const val APP_A = "dev.soltau.taeglichbrot.testapp.a"
        const val APP_B = "dev.soltau.taeglichbrot.testapp.b"
        const val LOCK_TITLE = "Dein Brot für heute wartet."
        const val RUNS = 10
        const val WAIT_MS = 10_000L // Android 8/9: bis zu 5 s App-Wechsel-Sperre (D55)
        const val NEGATIVE_WAIT_MS = 2_000L
        const val POLL_MS = 20L
        const val ATTEMPTS = 3
        const val SETTLE_MS = 1_000L
        const val ONBOARDING_ROUNDS = 20

        const val MS_PER_S = 1_000

        /**
         * Grenze für die langsamen CI-Emulatoren (Software-Rendering). Das Kriterium < 300 ms aus F03 gilt für einen
         * schnellen Emulator bzw. das Gerät (lokal am 28.11.2026: 280–320 ms) und steht in docs/testplan.md.
         */
        const val MAX_CI_LATENCY_MS = 1_500L
        const val MAX_LEGACY_LATENCY_MS = 5_500L
    }
}
