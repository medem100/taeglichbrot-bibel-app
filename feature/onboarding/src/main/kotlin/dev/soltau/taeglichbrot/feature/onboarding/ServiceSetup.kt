/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.onboarding

import dev.soltau.taeglichbrot.core.data.AccessibilityStatus
import dev.soltau.taeglichbrot.core.data.DeviceStateRepository
import dev.soltau.taeglichbrot.core.data.SystemRestrictions
import dev.soltau.taeglichbrot.core.model.AppClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Zustand des Wegs zur Bedienungshilfe (F01, Schritt 5 und »Sperre einschalten« von anderen Stellen). */
internal data class ServiceSetupState(
    /** Erweiterter Schutz aktiv: statt des Hinweises nur die Meldung `advanced_protection` (D45). */
    val advancedProtection: Boolean = false,
    /** Anleitung als Bottom-Sheet vor dem Öffnen der Systemeinstellung. */
    val showHowto: Boolean = false,
    /** Nach erfolgloser Rückkehr: Hinweis auf eingeschränkte Einstellungen (D44). */
    val restrictedHint: Boolean = false,
)

/**
 * Gemeinsame Logik für den Hinweis (Prominent Disclosure) und die Systemeinstellung. Der Hinweis erscheint immer
 * vor dem Öffnen der Bedienungshilfe-Einstellung; »Zustimmen« setzt `disclosure_accepted_at` (F01).
 */
internal class ServiceSetup(
    private val scope: CoroutineScope,
    private val device: DeviceStateRepository,
    private val accessibility: AccessibilityStatus,
    private val restrictions: SystemRestrictions,
    private val clock: AppClock,
) {
    private val mutable =
        MutableStateFlow(ServiceSetupState(advancedProtection = restrictions.advancedProtectionEnabled()))
    private var settingsOpened = false

    val state: StateFlow<ServiceSetupState> = mutable.asStateFlow()

    val serviceEnabled: StateFlow<Boolean> get() = accessibility.isEnabled

    fun accept() {
        scope.launch { device.setDisclosureAccepted(clock.now()) }
        mutable.update { it.copy(showHowto = true) }
    }

    fun dismissHowto() {
        mutable.update { it.copy(showHowto = false) }
    }

    /** Die Systemeinstellung (Bedienungshilfe oder App-Info) wurde geöffnet. */
    fun onSettingsOpened() {
        settingsOpened = true
        mutable.update { it.copy(showHowto = false) }
    }

    /** Bei jedem `onResume`: Status neu lesen; nach erfolgloser Rückkehr die Anleitung mit Zusatzhinweis zeigen. */
    fun onResume() {
        accessibility.refresh()
        val advanced = restrictions.advancedProtectionEnabled()
        val returnedWithout = settingsOpened && !accessibility.isEnabled.value
        settingsOpened = false
        val restricted = returnedWithout && !advanced && restrictions.restrictedSettingsPossible()
        mutable.update {
            it.copy(
                advancedProtection = advanced,
                showHowto = it.showHowto || restricted,
                restrictedHint = it.restrictedHint || restricted,
            )
        }
    }
}
