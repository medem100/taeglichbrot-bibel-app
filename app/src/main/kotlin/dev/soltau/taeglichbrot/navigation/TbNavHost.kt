/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.navigation

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
 * Startseite → Lese-Ansicht und Sperrbildschirm → Lese-Ansicht: Fade Through (docs/04, Bewegung).
 */
@Composable
internal fun TbNavHost(
    readerRequest: ReaderRoute?,
    onReaderRequestHandled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    LaunchedEffect(readerRequest) {
        if (readerRequest != null) {
            navController.navigate(readerRequest) { launchSingleTop = true }
            onReaderRequestHandled()
        }
    }
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
        enterTransition = { fadeIn(TbMotion.slowEffects()) },
        exitTransition = { fadeOut(TbMotion.defaultEffects()) },
    ) {
        homeScreen(
            onRead = { navController.navigate(ReaderRoute()) },
            // Einstellungen folgen mit T47.
            onSettings = {},
            // Bis zum Hinweis aus F01 (T46) direkt zur Systemeinstellung der Bedienungshilfe.
            onEnableService = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
            onChooseApps = { navController.navigate(AppsRoute()) },
        )
        readerScreen(onBack = { navController.popBackStack() })
        appsScreen(onBack = { navController.popBackStack() }, onContinue = { navController.popBackStack() })
    }
}
