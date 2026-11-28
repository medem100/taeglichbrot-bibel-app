/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.view.accessibility.AccessibilityManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Ist unser Accessibility Service eingeschaltet? (F03, »Status Sperre aktiv«)
 * Aktualisiert über den State-Listener des [AccessibilityManager], bei jedem `onResume` der App ([refresh]) und
 * wenn der Service sich verbindet oder trennt ([onServiceConnected], [onServiceDisconnected]).
 */
public class AccessibilityStatus(context: Context) {
    private val manager = context.getSystemService(AccessibilityManager::class.java)
    private val component = ComponentName(context.packageName, SERVICE_CLASS)
    private val enabled = MutableStateFlow(query())

    public val isEnabled: StateFlow<Boolean> = enabled.asStateFlow()

    init {
        manager.addAccessibilityStateChangeListener { refresh() }
    }

    public fun refresh() {
        enabled.value = query()
    }

    public fun onServiceConnected() {
        enabled.value = true
    }

    public fun onServiceDisconnected() {
        enabled.value = query()
    }

    private fun query(): Boolean = manager
        .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        .any { info ->
            val service = info.resolveInfo.serviceInfo
            ComponentName(service.packageName, service.name) == component
        }

    public companion object {
        /** Klasse des Service in :feature:lock (F03). */
        public const val SERVICE_CLASS: String = "dev.soltau.taeglichbrot.feature.lock.BlockerAccessibilityService"
    }
}
