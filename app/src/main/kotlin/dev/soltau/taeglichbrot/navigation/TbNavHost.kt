/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import dev.soltau.taeglichbrot.core.designsystem.theme.TbMotion
import dev.soltau.taeglichbrot.feature.apps.AppsRoute
import dev.soltau.taeglichbrot.feature.apps.appsScreen
import dev.soltau.taeglichbrot.feature.home.HomeRoute
import dev.soltau.taeglichbrot.feature.home.homeScreen
import dev.soltau.taeglichbrot.feature.reader.ReaderRoute
import dev.soltau.taeglichbrot.feature.reader.readerScreen

/**
 * Zentraler NavHost. Features hängen nie voneinander ab; die Routen werden hier verbunden.
 * Startseite → Lese-Ansicht: Fade Through (docs/04, Bewegung).
 */
@Composable
internal fun TbNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
        enterTransition = { fadeIn(TbMotion.slowEffects()) },
        exitTransition = { fadeOut(TbMotion.defaultEffects()) },
    ) {
        homeScreen(
            onRead = { navController.navigate(ReaderRoute()) },
            // Einstellungen (T47) und Bedienungshilfe mit Hinweis (T43/T46) folgen in M4.
            onSettings = {},
            onEnableService = {},
            onChooseApps = { navController.navigate(AppsRoute()) },
        )
        readerScreen(onBack = { navController.popBackStack() })
        appsScreen(onBack = { navController.popBackStack() }, onContinue = { navController.popBackStack() })
    }
}
