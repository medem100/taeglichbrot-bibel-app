/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.onboarding

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.soltau.taeglichbrot.core.data.AccessibilityStatus
import dev.soltau.taeglichbrot.core.data.DeviceStateRepository
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.data.SystemRestrictions
import dev.soltau.taeglichbrot.core.model.AppClock
import javax.inject.Inject
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

/** Onboarding beim ersten Start (F01), solange `onboarding_done == false`. */
@Serializable
public data object OnboardingRoute

/** Hinweis und Weg zur Bedienungshilfe von Startseite oder Einstellungen (F01, F03). */
@Serializable
public data object EnableServiceRoute

/** Hinweis mit der Zeitmessung vor dem ersten Tageslimit (F11), wenn nur der alten Fassung zugestimmt wurde. */
@Serializable
public data class LimitConsentRoute(val minutes: Int)

/**
 * [appsStep] ist die App-Auswahl aus `:feature:apps` als Schritt 2 (D43). [onFinished] nach »Zur Startseite«.
 */
public fun NavGraphBuilder.onboardingScreen(
    appsStep: @Composable (onBack: () -> Unit, onContinue: () -> Unit) -> Unit,
    onFinished: () -> Unit,
) {
    composable<OnboardingRoute> { OnboardingRoute(appsStep, onFinished) }
}

/** [onDone]: zurück, sobald die Bedienungshilfe an ist oder die Person »Nicht jetzt« wählt. */
public fun NavGraphBuilder.enableServiceScreen(onDone: () -> Unit) {
    composable<EnableServiceRoute> { EnableServiceRoute(onDone) }
}

/** »Zustimmen« schaltet das gewählte Limit ein, »Nicht jetzt« lässt es aus. */
public fun NavGraphBuilder.limitConsentScreen(onDone: () -> Unit) {
    composable<LimitConsentRoute> { entry ->
        val minutes = entry.toRoute<LimitConsentRoute>().minutes
        val viewModel: LimitConsentViewModel = hiltViewModel()
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            ServiceDisclosure(onAccept = { viewModel.accept(minutes, onDone) }, onDecline = onDone)
        }
    }
}

@Composable
private fun OnboardingRoute(
    appsStep: @Composable (onBack: () -> Unit, onContinue: () -> Unit) -> Unit,
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val setup by viewModel.setup.state.collectAsStateWithLifecycle()
    val enabled by viewModel.setup.serviceEnabled.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.onResume()
        onPauseOrDispose { }
    }
    OnboardingScreen(
        state = state,
        setup = setup,
        serviceEnabled = enabled,
        actions = OnboardingActions(
            onNext = viewModel::next,
            onBack = viewModel::back,
            onGoal = viewModel::setGoal,
            onChooseStart = viewModel::chooseStart,
            onFinish = { viewModel.finish(onFinished) },
            setup = setupActions(LocalContext.current, viewModel.setup),
        ),
        appsStep = appsStep,
    )
}

@HiltViewModel
internal class LimitConsentViewModel @Inject constructor(
    private val device: DeviceStateRepository,
    private val settings: SettingsRepository,
    private val clock: AppClock,
) : ViewModel() {
    fun accept(minutes: Int, onDone: () -> Unit) {
        viewModelScope.launch {
            device.setDisclosureAccepted(clock.now())
            settings.setLimitMinutes(minutes)
            onDone()
        }
    }
}

@HiltViewModel
internal class EnableServiceViewModel @Inject constructor(
    device: DeviceStateRepository,
    accessibility: AccessibilityStatus,
    restrictions: SystemRestrictions,
    clock: AppClock,
) : ViewModel() {
    val setup = ServiceSetup(viewModelScope, device, accessibility, restrictions, clock)
}

@Composable
private fun EnableServiceRoute(onDone: () -> Unit, viewModel: EnableServiceViewModel = hiltViewModel()) {
    val setup by viewModel.setup.state.collectAsStateWithLifecycle()
    val enabled by viewModel.setup.serviceEnabled.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.setup.onResume()
        onPauseOrDispose { }
    }
    LaunchedEffect(enabled) { if (enabled) onDone() }
    EnableServiceScreen(setup, setupActions(LocalContext.current, viewModel.setup), onClose = onDone)
}

private fun setupActions(context: Context, setup: ServiceSetup) = ServiceSetupActions(
    onAccept = setup::accept,
    onDismissHowto = setup::dismissHowto,
    onOpenAccessibilitySettings = {
        setup.onSettingsOpened()
        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    },
    onOpenAppInfo = {
        setup.onSettingsOpened()
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
        )
    },
)
