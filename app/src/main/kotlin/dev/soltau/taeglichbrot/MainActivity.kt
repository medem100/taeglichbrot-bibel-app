/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dev.soltau.taeglichbrot.core.designsystem.theme.ReadingFontStep
import dev.soltau.taeglichbrot.core.designsystem.theme.TaeglichBrotTheme
import dev.soltau.taeglichbrot.core.designsystem.theme.ThemeMode
import dev.soltau.taeglichbrot.core.model.AppTheme
import dev.soltau.taeglichbrot.navigation.TbNavHost

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Splash bleibt nur, bis die Einstellungen geladen sind (F10). Animation folgt mit T49.
        installSplashScreen().setKeepOnScreenCondition { viewModel.settings.value == null }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val current = settings ?: return@setContent
            TaeglichBrotTheme(
                themeMode = when (current.theme) {
                    AppTheme.System -> ThemeMode.System
                    AppTheme.Light -> ThemeMode.Light
                    AppTheme.Dark -> ThemeMode.Dark
                },
                fontStep = ReadingFontStep.entries[current.fontStep],
            ) {
                TbNavHost()
            }
        }
    }
}
