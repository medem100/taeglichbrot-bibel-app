/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Ist unser Accessibility Service eingeschaltet? (F03, »Status Sperre aktiv«)
 * Aktualisiert über den State-Listener des [AccessibilityManager], bei jedem `onResume` der App ([refresh]) und
 * wenn der Service sich verbindet oder trennt ([onServiceConnected], [onServiceDisconnected]).
 */
public class AccessibilityStatus(private val context: Context) {
    private val manager = context.getSystemService(AccessibilityManager::class.java)
    private val component = ComponentName(context.packageName, SERVICE_CLASS)

    /** Der Service läuft in diesem Prozess und ist verbunden. */
    @Volatile private var connected = false
    private val enabled = MutableStateFlow(query())

    public val isEnabled: StateFlow<Boolean> = enabled.asStateFlow()

    init {
        manager.addAccessibilityStateChangeListener { refresh() }
    }

    public fun refresh() {
        enabled.value = query()
    }

    public fun onServiceConnected() {
        connected = true
        enabled.value = true
    }

    public fun onServiceDisconnected() {
        connected = false
        enabled.value = query()
    }

    /**
     * T52: `getEnabledAccessibilityServiceList` lieferte auf Android 17 den eigenen, gebundenen Service nicht, und
     * `refresh` überschrieb dann den verbundenen Zustand. Maßgeblich sind jetzt die Systemeinstellung
     * `enabled_accessibility_services` und ein verbundener Service.
     */
    private fun query(): Boolean = connected || isEnabledInSettings(
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES),
        component,
    )

    public companion object {
        /** Eintrag der Form `paket/klasse` oder `paket/.klasse`, getrennt durch `:` (Systemeinstellung). */
        internal fun isEnabledInSettings(setting: String?, component: ComponentName): Boolean =
            setting.orEmpty().split(':').any { ComponentName.unflattenFromString(it.trim()) == component }

        /** Klasse des Service in :feature:lock (F03). */
        public const val SERVICE_CLASS: String = "dev.soltau.taeglichbrot.feature.lock.BlockerAccessibilityService"
    }
}
