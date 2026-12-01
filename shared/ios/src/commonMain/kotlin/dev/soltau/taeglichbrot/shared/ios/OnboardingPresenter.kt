/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.shared.ios

import dev.soltau.taeglichbrot.core.bible.BibleRepository
import dev.soltau.taeglichbrot.core.data.DeviceStateRepository
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.model.VerseRef
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/** Stand des Onboardings (F01 auf iOS, docs/10-ios.md). */
public data class OnboardingSnapshot(val done: Boolean, val step: Int, val goalMinutes: Int)

/**
 * Onboarding auf iOS: 1 Willkommen, 2 Lesezeit, 3 Startpunkt, 4 Bildschirmzeit, 5 Apps, 6 Fertig. Der zuletzt offene
 * Schritt bleibt gespeichert (D43), `onboarding_done` beendet es.
 */
public class OnboardingPresenter internal constructor(
    private val scope: CoroutineScope,
    private val settings: SettingsRepository,
    private val device: DeviceStateRepository,
    private val bible: BibleRepository,
) {
    public val snapshots: Flow<OnboardingSnapshot> = combine(settings.settings, device.state) { s, d ->
        OnboardingSnapshot(
            done = s.onboardingDone,
            step = d.onboardingStep.coerceIn(FIRST, LAST),
            goalMinutes = s.goalMinutes,
        )
    }

    /** Matthäus 4,4 für den Willkommensschritt (wie Android): `[Text, Buchname]`. */
    public suspend fun welcomeVerse(): List<String> =
        listOf(bible.verse(WELCOME)?.text.orEmpty(), bible.book(MATTHEW).name)

    public fun setStep(step: Int) {
        scope.launch { device.setOnboardingStep(step.coerceIn(FIRST, LAST)) }
    }

    public fun finish() {
        scope.launch { settings.setOnboardingDone(true) }
    }

    public companion object {
        public const val FIRST: Int = 1
        public const val LAST: Int = 6
        private const val MATTHEW = 40

        /** Matthäus 4,4. */
        private val WELCOME = VerseRef(MATTHEW, 4, 4)
    }
}
