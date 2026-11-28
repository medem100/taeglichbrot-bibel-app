/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.reader

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

/**
 * Route der Lese-Ansicht. [fromPackage] und [fromLabel] sind gesetzt, wenn sie vom Sperrbildschirm geöffnet wurde
 * (D30: Banner zeigt dann »Weiter zu <App>«).
 */
@Serializable
public data class ReaderRoute(val fromPackage: String? = null, val fromLabel: String? = null)

/** Bindet die Lese-Ansicht in den NavHost der App ein. */
public fun NavGraphBuilder.readerScreen(onBack: () -> Unit) {
    composable<ReaderRoute> { ReaderRoute(onBack = onBack) }
}

@Composable
internal fun ReaderRoute(onBack: () -> Unit, viewModel: ReaderViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    // R05: Der Timer zählt nur bei RESUMED; Pause oder Hintergrund stoppen ihn sofort.
    LifecycleResumeEffect(viewModel) {
        viewModel.onResume()
        onPauseOrDispose { viewModel.onPause() }
    }
    ScreenOffEffect(onScreenOff = viewModel::onPause)
    LaunchedEffect(viewModel) {
        viewModel.eventFlow.collect { event ->
            if (event == ReaderEvent.GoalReached && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            }
        }
    }

    ReaderScreen(
        state = state,
        onBack = onBack,
        onNextChapter = viewModel::nextChapter,
        onChooseChapter = viewModel::chooseChapter,
        onVisibleVerse = viewModel::onVisibleVerse,
        onDismissBanner = viewModel::dismissBanner,
        onBackToApp = { app ->
            context.packageManager.getLaunchIntentForPackage(app.packageName)?.let(context::startActivity)
        },
    )
}

/** R05: Bildschirm aus stoppt den Timer, auch wenn die Activity noch kurz sichtbar bleibt. */
@Composable
private fun ScreenOffEffect(onScreenOff: () -> Unit) {
    val context = LocalContext.current
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == Intent.ACTION_SCREEN_OFF) onScreenOff()
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(Intent.ACTION_SCREEN_OFF),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose { context.unregisterReceiver(receiver) }
    }
}
