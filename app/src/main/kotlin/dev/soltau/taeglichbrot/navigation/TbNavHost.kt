/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import dev.soltau.taeglichbrot.core.designsystem.theme.TbMotion
import dev.soltau.taeglichbrot.feature.apps.AppsOnboardingStep
import dev.soltau.taeglichbrot.feature.apps.AppsRoute
import dev.soltau.taeglichbrot.feature.apps.appsScreen
import dev.soltau.taeglichbrot.feature.home.HomeRoute
import dev.soltau.taeglichbrot.feature.home.homeScreen
import dev.soltau.taeglichbrot.feature.onboarding.EnableServiceRoute
import dev.soltau.taeglichbrot.feature.onboarding.OnboardingRoute
import dev.soltau.taeglichbrot.feature.onboarding.enableServiceScreen
import dev.soltau.taeglichbrot.feature.onboarding.onboardingScreen
import dev.soltau.taeglichbrot.feature.reader.ReaderRoute
import dev.soltau.taeglichbrot.feature.reader.readerScreen
import dev.soltau.taeglichbrot.feature.settings.LicensesRoute
import dev.soltau.taeglichbrot.feature.settings.PrivacyRoute
import dev.soltau.taeglichbrot.feature.settings.SettingsRoute
import dev.soltau.taeglichbrot.feature.settings.settingsScreens

/**
 * Zentraler NavHost. Features hängen nie voneinander ab; die Routen werden hier verbunden.
 * Startseite → Lese-Ansicht und Sperrbildschirm → Lese-Ansicht: Fade Through (docs/04, Bewegung).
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
    NavHost(
        navController = navController,
        startDestination = start,
        modifier = modifier,
        enterTransition = { fadeIn(TbMotion.slowEffects()) },
        exitTransition = { fadeOut(TbMotion.defaultEffects()) },
    ) {
        onboardingScreen(
            appsStep = { onBack, onContinue -> AppsOnboardingStep(onBack, onContinue) },
            onFinished = {
                navController.navigate(HomeRoute) { popUpTo<OnboardingRoute> { inclusive = true } }
            },
        )
        enableServiceScreen(onDone = { navController.popBackStack() })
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
        )
        readerScreen(onBack = { navController.popBackStack() })
        appsScreen(onBack = { navController.popBackStack() }, onContinue = { navController.popBackStack() })
    }
}
