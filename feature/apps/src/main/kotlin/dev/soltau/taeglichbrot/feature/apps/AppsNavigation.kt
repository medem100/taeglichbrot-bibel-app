/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.apps

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

/**
 * App-Auswahl (F02). [onboarding] = Schritt im Onboarding (F01) mit Button »Weiter« unten, sonst Unterseite der
 * Einstellungen mit Zurück-Pfeil.
 */
@Serializable
public data class AppsRoute(val onboarding: Boolean = false)

public fun NavGraphBuilder.appsScreen(onBack: () -> Unit, onContinue: () -> Unit) {
    composable<AppsRoute> { entry ->
        val route = entry.toRoute<AppsRoute>()
        AppsRoute(if (route.onboarding) AppsMode.Onboarding else AppsMode.Settings, onBack, onContinue)
    }
}

/** Schritt 2 des Onboardings (F01). Das Onboarding bindet ihn als Slot ein (D43). */
@Composable
public fun AppsOnboardingStep(onBack: () -> Unit, onContinue: () -> Unit) {
    AppsRoute(AppsMode.Onboarding, onBack, onContinue)
}

@Composable
private fun AppsRoute(
    mode: AppsMode,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    viewModel: AppsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AppsScreen(
        state = state,
        mode = mode,
        onQueryChange = viewModel::onQueryChange,
        onToggle = viewModel::onToggle,
        onBack = onBack,
        onContinue = onContinue,
        icon = viewModel::icon,
    )
}
