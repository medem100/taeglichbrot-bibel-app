/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.lock

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dev.soltau.taeglichbrot.core.designsystem.theme.TaeglichBrotTheme
import dev.soltau.taeglichbrot.core.designsystem.theme.TbMotion
import dev.soltau.taeglichbrot.core.designsystem.theme.ThemeMode
import dev.soltau.taeglichbrot.core.model.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Sperrbildschirm (F04) im eigenen Task. Schließt sich selbst, sobald die App frei ist (geschafft, Pause, Sperre
 * aus). Zurück wirkt wie »Zum Startbildschirm«.
 */
@AndroidEntryPoint
public class LockActivity : ComponentActivity() {
    private val viewModel: LockViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val blockedPackage = intent.getStringExtra(EXTRA_PACKAGE).orEmpty()
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            // Name und Icon der fremden App im Hintergrund laden (kein I/O auf dem Main-Thread, StrictMode).
            val label by produceState(blockedPackage, blockedPackage) { value = loadLabel(blockedPackage) }
            val icon by produceState<Painter?>(null, blockedPackage) { value = loadIcon(blockedPackage) }
            LifecycleResumeEffect(viewModel) {
                viewModel.onResume()
                onPauseOrDispose { }
            }
            LaunchedEffect(state.unlocked) { if (state.unlocked) finish() }
            BackHandler { goHome() }
            var visible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { visible = true }
            TaeglichBrotTheme(themeMode = state.theme.toMode()) {
                // F04: Einblenden über die ganze Fläche (slowEffects), sonst keine Animation.
                AnimatedVisibility(visible, enter = fadeIn(TbMotion.slowEffects())) {
                    LockScreen(
                        state = state,
                        appLabel = label,
                        appIcon = icon,
                        actions = LockActions(
                            onRead = { openReader(blockedPackage, label) },
                            onStartPause = viewModel::startPause,
                            onHome = ::goHome,
                        ),
                    )
                }
            }
        }
    }

    /** »Jetzt lesen«: Lese-Ansicht im Haupt-Task, mit Herkunft für »Weiter zu <App>« (D30). */
    private fun openReader(blockedPackage: String, label: String) {
        // Ausdrücklich die MainActivity: Im Debug-Build gibt es einen zweiten Launcher-Eintrag (Komponenten-Katalog).
        val launch = Intent().setClassName(packageName, MAIN_ACTIVITY)
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(EXTRA_OPEN_READER, true)
            .putExtra(EXTRA_PACKAGE, blockedPackage)
            .putExtra(EXTRA_LABEL, label)
        startActivity(launch)
        finish()
    }

    private fun goHome() {
        startActivity(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        finish()
    }

    private suspend fun loadLabel(pkg: String): String = withContext(Dispatchers.IO) {
        runCatching {
            @Suppress("DEPRECATION")
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
        }.getOrDefault(pkg)
    }

    private suspend fun loadIcon(pkg: String): Painter? = withContext(Dispatchers.IO) {
        runCatching { BitmapPainter(packageManager.getApplicationIcon(pkg).toBitmap().asImageBitmap()) }.getOrNull()
    }

    public companion object {
        public const val EXTRA_PACKAGE: String = "blocked_package"
        public const val EXTRA_LABEL: String = "blocked_label"

        /** Hauptbildschirm der App (gleicher Klassenname wie `settingsActivity` in der Service-Konfiguration). */
        private const val MAIN_ACTIVITY = "dev.soltau.taeglichbrot.MainActivity"

        /** Für MainActivity: direkt die Lese-Ansicht öffnen. */
        public const val EXTRA_OPEN_READER: String = "open_reader"

        public fun intent(context: Context, blockedPackage: String): Intent = Intent(context, LockActivity::class.java)
            .addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NO_ANIMATION,
            )
            .putExtra(EXTRA_PACKAGE, blockedPackage)
    }
}

private fun AppTheme.toMode(): ThemeMode = when (this) {
    AppTheme.System -> ThemeMode.System
    AppTheme.Light -> ThemeMode.Light
    AppTheme.Dark -> ThemeMode.Dark
}
