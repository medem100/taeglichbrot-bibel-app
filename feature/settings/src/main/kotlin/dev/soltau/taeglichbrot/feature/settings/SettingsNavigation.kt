/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

/** Einstellungen (F07), Unterseite der Startseite. */
@Serializable
public data object SettingsRoute

@Serializable
public data object PrivacyRoute

@Serializable
public data object LicensesRoute

/**
 * [onEnableService] führt über den Hinweis aus F01 zur Bedienungshilfe, [onChooseApps] zu F02.
 * [dataItems] sind die Einträge der Gruppe »Daten« (F09), die `:app` einsetzt.
 */
public fun NavGraphBuilder.settingsScreens(
    onBack: () -> Unit,
    onChooseApps: () -> Unit,
    onEnableService: () -> Unit,
    onPrivacy: () -> Unit,
    onLicenses: () -> Unit,
    dataItems: @Composable (SnackbarHostState) -> Unit = {},
) {
    composable<SettingsRoute> {
        SettingsRoute(onBack, onChooseApps, onEnableService, onPrivacy, onLicenses, dataItems)
    }
    composable<PrivacyRoute> { PrivacyRoute(onBack) }
    composable<LicensesRoute> { LicensesScreen(onBack) }
}

@Suppress("LongParameterList")
@Composable
private fun SettingsRoute(
    onBack: () -> Unit,
    onChooseApps: () -> Unit,
    onEnableService: () -> Unit,
    onPrivacy: () -> Unit,
    onLicenses: () -> Unit,
    dataItems: @Composable (SnackbarHostState) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val copied = stringResource(R.string.source_copied)
    val url = stringResource(R.string.source_url)
    LifecycleResumeEffect(viewModel) {
        viewModel.onResume()
        onPauseOrDispose { }
    }
    SettingsScreen(
        state = state,
        version = remember { appVersion(context) },
        snackbar = snackbar,
        dataItems = { dataItems(snackbar) },
        actions = SettingsActions(
            onBack = onBack,
            onLockEnabled = viewModel::setLockEnabled,
            onChooseApps = onChooseApps,
            onGoal = viewModel::setGoal,
            // Ist die Bedienungshilfe an, direkt zur Systemeinstellung (zum Ausschalten); sonst über den Hinweis.
            onAccessibility = {
                if (state.serviceEnabled) {
                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                } else {
                    onEnableService()
                }
            },
            onPosition = viewModel::setPosition,
            onFontStep = viewModel::setFontStep,
            onTheme = viewModel::setTheme,
            onPrivacy = onPrivacy,
            onLicenses = onLicenses,
            onCopySource = {
                val clipboard = context.getSystemService(ClipboardManager::class.java)
                clipboard.setPrimaryClip(ClipData.newPlainText(url, url))
                scope.launch { snackbar.showSnackbar(copied) }
            },
            // Ohne INTERNET-Permission: Der Browser öffnet die Seite, nicht die App.
            onOpenSource = { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) },
        ),
    )
}

@Composable
private fun PrivacyRoute(onBack: () -> Unit) {
    val context = LocalContext.current
    val blocks by produceState(emptyList<LegalBlock>()) {
        value = withContext(Dispatchers.IO) {
            context.assets.open(PRIVACY_ASSET).bufferedReader().use { LegalMarkdown.parse(it.readText()) }
        }
    }
    PrivacyScreen(blocks, onBack)
}

private fun appVersion(context: Context): AppVersion {
    val info = context.packageManager.getPackageInfo(context.packageName, 0)
    return AppVersion(info.versionName.orEmpty(), PackageInfoCompat.getLongVersionCode(info).toInt())
}

private const val PRIVACY_ASSET = "legal/datenschutz.md"
