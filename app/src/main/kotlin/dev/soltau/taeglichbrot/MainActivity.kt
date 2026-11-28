/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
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
import dev.soltau.taeglichbrot.feature.lock.LockActivity
import dev.soltau.taeglichbrot.feature.reader.ReaderRoute
import dev.soltau.taeglichbrot.navigation.TbNavHost
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    /** Vom Sperrbildschirm angeforderte Lese-Ansicht (F04 »Jetzt lesen«, D30). */
    private val readerRequest = MutableStateFlow<ReaderRoute?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        // F10: Splash nicht künstlich verlängern – nur bis die Einstellungen geladen sind, höchstens 500 ms.
        val splashStart = SystemClock.uptimeMillis()
        installSplashScreen().setKeepOnScreenCondition {
            viewModel.settings.value == null && SystemClock.uptimeMillis() - splashStart < MAX_SPLASH_MS
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) handleIntent(intent)
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val request by readerRequest.collectAsStateWithLifecycle()
            val current = settings ?: return@setContent
            TaeglichBrotTheme(
                themeMode = when (current.theme) {
                    AppTheme.System -> ThemeMode.System
                    AppTheme.Light -> ThemeMode.Light
                    AppTheme.Dark -> ThemeMode.Dark
                },
                fontStep = ReadingFontStep.entries[current.fontStep],
            ) {
                TbNavHost(
                    onboardingDone = current.onboardingDone,
                    readerRequest = request,
                    onReaderRequestHandled = { readerRequest.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(LockActivity.EXTRA_OPEN_READER, false) != true) return
        readerRequest.value = ReaderRoute(
            fromPackage = intent.getStringExtra(LockActivity.EXTRA_PACKAGE),
            fromLabel = intent.getStringExtra(LockActivity.EXTRA_LABEL),
        )
    }

    private companion object {
        const val MAX_SPLASH_MS = 500L
    }
}
