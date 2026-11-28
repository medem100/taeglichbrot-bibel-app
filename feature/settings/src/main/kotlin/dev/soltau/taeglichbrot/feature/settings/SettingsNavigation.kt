/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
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
) {
    composable<SettingsRoute> {
        SettingsRoute(onBack, onChooseApps, onEnableService, onPrivacy, onLicenses)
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
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val importDialog by viewModel.importDialog.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val copied = stringResource(R.string.source_copied)
    val url = stringResource(R.string.source_url)
    val backupFiles = rememberBackupFiles(viewModel, snackbar)
    LifecycleResumeEffect(viewModel) {
        viewModel.onResume()
        onPauseOrDispose { }
    }
    SettingsScreen(
        state = state,
        version = remember { appVersion(context) },
        snackbar = snackbar,
        importDialog = importDialog,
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
            onExport = { backupFiles.export(viewModel.exportFileName()) },
            onImport = backupFiles.import,
            onConfirmImport = {
                viewModel.confirmImport { result ->
                    scope.launch {
                        snackbar.showSnackbar(resources.getString(R.string.import_done, result.days, result.streak))
                    }
                }
            },
            onDismissImport = viewModel::dismissImport,
        ),
    )
}

/** Export und Import über das Storage Access Framework, ohne Speicher-Permission (F09). */
private class BackupFiles(val export: (String) -> Unit, val import: () -> Unit)

@Composable
private fun rememberBackupFiles(viewModel: SettingsViewModel, snackbar: SnackbarHostState): BackupFiles {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val done = stringResource(R.string.export_done)
    val failed = stringResource(R.string.export_error)
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(MIME_JSON)) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = runCatching {
                val text = viewModel.exportText()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "wt").use { out ->
                        requireNotNull(out).write(text.toByteArray(Charsets.UTF_8))
                    }
                }
            }.isSuccess
            snackbar.showSnackbar(if (ok) done else failed)
        }
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri).use { input ->
                        requireNotNull(input).bufferedReader(Charsets.UTF_8).readText()
                    }
                }.getOrNull()
            }
            viewModel.onImportFile(text)
        }
    }
    return remember(exporter, importer) {
        BackupFiles(export = { exporter.launch(it) }, import = { importer.launch(IMPORT_TYPES) })
    }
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
private const val MIME_JSON = "application/json"
private val IMPORT_TYPES = arrayOf(MIME_JSON, "text/plain", "*/*")
