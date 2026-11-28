/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.benchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.Until

/** Paket der Release-Variante (ohne `.debug`). */
internal const val TARGET_PACKAGE = "dev.soltau.taeglichbrot"

private const val WAIT_MS = 5_000L
private const val ATTEMPTS = 3

/**
 * Tippt auf [text], sobald er da ist (nach [screen], falls angegeben). Während einer Übergangsanimation kann das
 * Element veralten; dann wird es neu gesucht. Gibt `false` zurück, wenn es nicht erscheint.
 */
internal fun MacrobenchmarkScope.tap(text: String, screen: String? = null): Boolean {
    if (screen != null && !device.wait(Until.hasObject(By.text(screen)), WAIT_MS)) return false
    repeat(ATTEMPTS) {
        device.waitForIdle()
        val node = device.wait(Until.findObject(By.text(text)), WAIT_MS) ?: return false
        try {
            node.click()
            device.waitForIdle()
            return true
        } catch (_: StaleObjectException) {
            // Neu suchen.
        }
    }
    return false
}

/** Onboarding (F01) mit Standardwerten durchlaufen; die Bedienungshilfe bleibt aus (»Nicht jetzt«). */
internal fun MacrobenchmarkScope.finishOnboardingIfShown() {
    if (!tap("Los geht's")) return
    scrollAppList()
    tap("Weiter", screen = "Schritt 1 von 4")
    tap("Weiter", screen = "Schritt 2 von 4")
    tap("Weiter", screen = "Schritt 3 von 4")
    tap("Nicht jetzt", screen = "Schritt 4 von 4")
    tap("Zur Startseite")
}

/** App-Auswahl (F02): die Liste einmal hinunter und wieder hinauf wischen. */
internal fun MacrobenchmarkScope.scrollAppList() {
    val list = device.wait(Until.findObject(By.scrollable(true)), WAIT_MS) ?: return
    list.setGestureMargin(device.displayWidth / GESTURE_MARGIN_DIVISOR)
    list.fling(Direction.DOWN)
    device.waitForIdle()
    list.fling(Direction.UP)
    device.waitForIdle()
}

/** Startseite → Lese-Ansicht (F05) und durch das Kapitel scrollen. */
internal fun MacrobenchmarkScope.readAndScroll() {
    if (!tap("Jetzt lesen") && !tap("Weiterlesen")) return
    val text = device.wait(Until.findObject(By.scrollable(true)), WAIT_MS) ?: return
    text.setGestureMargin(device.displayWidth / GESTURE_MARGIN_DIVISOR)
    repeat(FLINGS) {
        text.fling(Direction.DOWN)
        device.waitForIdle()
    }
    device.pressBack()
    device.waitForIdle()
}

private const val GESTURE_MARGIN_DIVISOR = 5
private const val FLINGS = 3
