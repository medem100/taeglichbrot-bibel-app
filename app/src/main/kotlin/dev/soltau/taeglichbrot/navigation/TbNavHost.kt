/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import dev.soltau.taeglichbrot.core.designsystem.theme.TbMotion
import dev.soltau.taeglichbrot.feature.apps.AppsOnboardingStep
import dev.soltau.taeglichbrot.feature.apps.AppsRoute
import dev.soltau.taeglichbrot.feature.apps.appsScreen
import dev.soltau.taeglichbrot.feature.home.HomeRoute
import dev.soltau.taeglichbrot.feature.home.homeScreen
import dev.soltau.taeglichbrot.feature.onboarding.EnableServiceRoute
import dev.soltau.taeglichbrot.feature.onboarding.LimitConsentRoute
import dev.soltau.taeglichbrot.feature.onboarding.OnboardingRoute
import dev.soltau.taeglichbrot.feature.onboarding.enableServiceScreen
import dev.soltau.taeglichbrot.feature.onboarding.limitConsentScreen
import dev.soltau.taeglichbrot.feature.onboarding.onboardingScreen
import dev.soltau.taeglichbrot.feature.reader.ReaderRoute
import dev.soltau.taeglichbrot.feature.reader.readerScreen
import dev.soltau.taeglichbrot.feature.settings.LicensesRoute
import dev.soltau.taeglichbrot.feature.settings.PrivacyRoute
import dev.soltau.taeglichbrot.feature.settings.SettingsRoute
import dev.soltau.taeglichbrot.feature.settings.settingsScreens

/**
 * Zentraler NavHost. Features hängen nie voneinander ab; die Routen werden hier verbunden.
 * Übergänge nach docs/04 (Bewegung): zur Lese-Ansicht und zurück Fade Through, sonst Shared Axis X.
 * Gilt auch für die Zurück-Geste; sonst greift der Standard von Navigation Compose, der die Seite auf 70 % schrumpft.
 */
@Composable
internal fun TbNavHost(
    onboardingDone: Boolean,
    readerRequest: ReaderRoute?,
    onReaderRequestHandled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    // Nur der Wert beim Start zählt; danach führt »Zur Startseite« weiter (F01).
    val start: Any = remember { if (onboardingDone) HomeRoute else OnboardingRoute }
    LaunchedEffect(readerRequest) {
        if (readerRequest != null) {
            navController.navigate(readerRequest) { launchSingleTop = true }
            onReaderRequestHandled()
        }
    }
    val axisOffset = with(LocalDensity.current) { SHARED_AXIS_OFFSET.roundToPx() }
    val transitions = remember(axisOffset) { TbNavTransitions(axisOffset) }
    NavHost(
        navController = navController,
        startDestination = start,
        modifier = modifier,
        enterTransition = { transitions.enter(this, forward = true) },
        exitTransition = { transitions.exit(this, forward = true) },
        popEnterTransition = { transitions.enter(this, forward = false) },
        popExitTransition = { transitions.exit(this, forward = false) },
        predictivePopEnterTransition = { transitions.enter(this, forward = false) },
        predictivePopExitTransition = { transitions.exit(this, forward = false) },
    ) {
        onboardingScreen(
            appsStep = { onBack, onContinue -> AppsOnboardingStep(onBack, onContinue) },
            onFinished = {
                navController.navigate(HomeRoute) { popUpTo<OnboardingRoute> { inclusive = true } }
            },
        )
        enableServiceScreen(onDone = { navController.popBackStack() })
        limitConsentScreen(onDone = { navController.popBackStack() })
        homeScreen(
            onRead = { navController.navigate(ReaderRoute()) },
            onSettings = { navController.navigate(SettingsRoute) { launchSingleTop = true } },
            // F01: Immer über den Hinweis (Prominent Disclosure) zur Systemeinstellung.
            onEnableService = { navController.navigate(EnableServiceRoute) { launchSingleTop = true } },
            onChooseApps = { navController.navigate(AppsRoute()) },
        )
        settingsScreens(
            onBack = { navController.popBackStack() },
            onChooseApps = { navController.navigate(AppsRoute()) },
            onEnableService = { navController.navigate(EnableServiceRoute) { launchSingleTop = true } },
            onPrivacy = { navController.navigate(PrivacyRoute) },
            onLicenses = { navController.navigate(LicensesRoute) },
            onLimitConsent = { navController.navigate(LimitConsentRoute(it)) { launchSingleTop = true } },
        )
        readerScreen(onBack = { navController.popBackStack() })
        appsScreen(onBack = { navController.popBackStack() }, onContinue = { navController.popBackStack() })
    }
}

private val SHARED_AXIS_OFFSET = 30.dp
private const val FADE_THROUGH_SCALE = 0.92f

/** Shared Axis X und Fade Through mit den Federn aus [TbMotion] (design/motion.md). */
private class TbNavTransitions(private val axisOffsetPx: Int) {
    private val spatial: FiniteAnimationSpec<IntOffset> = TbMotion.defaultSpatial()

    fun enter(scope: AnimatedContentTransitionScope<NavBackStackEntry>, forward: Boolean): EnterTransition =
        if (scope.isFadeThrough()) {
            fadeIn(TbMotion.slowEffects()) + scaleIn(TbMotion.defaultSpatial(), initialScale = FADE_THROUGH_SCALE)
        } else {
            val from = if (forward) axisOffsetPx else -axisOffsetPx
            slideInHorizontally(spatial) { from } + fadeIn(TbMotion.defaultEffects())
        }

    fun exit(scope: AnimatedContentTransitionScope<NavBackStackEntry>, forward: Boolean): ExitTransition =
        if (scope.isFadeThrough()) {
            fadeOut(TbMotion.fastEffects())
        } else {
            val to = if (forward) -axisOffsetPx else axisOffsetPx
            slideOutHorizontally(spatial) { to } + fadeOut(TbMotion.fastEffects())
        }

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.isFadeThrough(): Boolean =
        initialState.destination.hasRoute<ReaderRoute>() || targetState.destination.hasRoute<ReaderRoute>()
}
