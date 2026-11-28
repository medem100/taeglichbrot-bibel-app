/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.home

import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

/** Startseite, der einzige Hauptbildschirm (docs/04, Layout). */
@Serializable
public data object HomeRoute

/**
 * Bindet die Startseite ein. [onEnableService] führt zur Bedienungshilfe (über den Hinweis aus F01, falls nötig),
 * [onChooseApps] zur App-Auswahl (F02).
 */
public fun NavGraphBuilder.homeScreen(
    onRead: () -> Unit,
    onSettings: () -> Unit,
    onEnableService: () -> Unit,
    onChooseApps: () -> Unit,
) {
    composable<HomeRoute> {
        HomeRoute(onRead, onSettings, onEnableService, onChooseApps)
    }
}

@Composable
private fun HomeRoute(
    onRead: () -> Unit,
    onSettings: () -> Unit,
    onEnableService: () -> Unit,
    onChooseApps: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // F03: Nach Rückkehr (z. B. aus den Systemeinstellungen) innerhalb 1 s den Status der Bedienungshilfe zeigen.
    LifecycleResumeEffect(viewModel) {
        viewModel.onResume()
        onPauseOrDispose { }
    }
    HomeScreen(
        state = state,
        actions = HomeActions(
            onRead = onRead,
            onSettings = onSettings,
            onEnableService = onEnableService,
            onTurnLockOn = viewModel::turnLockOn,
            onChooseApps = onChooseApps,
            // F03: Ohne REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, nur die Übersicht der Akku-Optimierung öffnen.
            onBatterySettings = {
                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            },
        ),
    )
}
