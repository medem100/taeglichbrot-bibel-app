/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.soltau.taeglichbrot.core.designsystem.R as DsR
import dev.soltau.taeglichbrot.core.designsystem.component.TbAppRow
import dev.soltau.taeglichbrot.core.designsystem.component.TbButton
import dev.soltau.taeglichbrot.core.designsystem.component.TbListHeader
import dev.soltau.taeglichbrot.core.designsystem.component.TbStepTopBar
import dev.soltau.taeglichbrot.core.designsystem.component.TbTopAppBar
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme
import kotlinx.coroutines.delay

/** Platzhalter erst nach 300 ms zeigen (F02, docs/04 »Was es nicht gibt«). */
private const val PLACEHOLDER_DELAY_MS = 300L
private const val PLACEHOLDER_ROWS = 8
private val PlaceholderIcon = 40.dp
private val PlaceholderTextHeight = 16.dp
private val PlaceholderTextWidth = 160.dp

/** Die App-Auswahl ist Schritt 1 von 4 mit Zähler (F01). */
private const val ONBOARDING_STEP = 1
private const val ONBOARDING_STEPS = 4

/** Wo die Auswahl erscheint: Einstellungen (Zurück-Pfeil) oder Onboarding (Button »Weiter« unten). */
internal enum class AppsMode { Settings, Onboarding }

@Composable
internal fun AppsScreen(
    state: AppsUiState,
    mode: AppsMode,
    onQueryChange: (String) -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    icon: suspend (String) -> ImageBitmap?,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            if (mode == AppsMode.Settings) {
                TbTopAppBar(
                    title = stringResource(R.string.apps_title),
                    subtitle = pluralStringResource(
                        R.plurals.set_apps_selected,
                        state.selected.size,
                        state.selected.size,
                    ),
                    onBack = onBack,
                    backContentDescription = stringResource(DsR.string.action_back),
                )
            } else {
                TbStepTopBar(step = ONBOARDING_STEP, total = ONBOARDING_STEPS, onBack = onBack)
            }
        },
        bottomBar = { if (mode == AppsMode.Onboarding) OnboardingBar(state, onContinue) },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            if (mode == AppsMode.Onboarding) OnboardingHeader()
            SearchField(state.query, onQueryChange)
            AppList(state, onToggle, icon)
        }
    }
}

@Composable
private fun OnboardingHeader() {
    val spacing = TbTheme.spacing
    Column(Modifier.padding(horizontal = spacing.screenEdge, vertical = spacing.space4)) {
        Text(
            stringResource(R.string.onb_apps_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(R.string.onb_apps_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun OnboardingBar(state: AppsUiState, onContinue: () -> Unit) {
    val spacing = TbTheme.spacing
    Column(
        Modifier
            .navigationBarsPadding()
            .padding(spacing.screenEdge),
        verticalArrangement = Arrangement.spacedBy(spacing.space2),
    ) {
        if (state.selected.isEmpty()) {
            Text(
                stringResource(R.string.onb_apps_none),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TbButton(stringResource(DsR.string.action_continue), onContinue, Modifier.fillMaxWidth())
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = TbTheme.spacing.screenEdge),
        placeholder = { Text(stringResource(R.string.apps_search)) },
        leadingIcon = { Icon(painterResource(TbIcons.search), contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(painterResource(TbIcons.close), contentDescription = stringResource(R.string.cd_clear_search))
                }
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.extraLarge,
    )
}

@Composable
private fun AppList(state: AppsUiState, onToggle: (String, Boolean) -> Unit, icon: suspend (String) -> ImageBitmap?) {
    if (state.loading) {
        LoadingPlaceholder()
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        section(R.string.apps_distracting, "distracting", state.distracting, state.selected, onToggle, icon)
        section(R.string.apps_all, "all", state.all, state.selected, onToggle, icon)
        if (state.noResults) {
            item(key = "empty") {
                Text(
                    stringResource(R.string.apps_empty_search),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(TbTheme.spacing.screenEdge),
                )
            }
        }
    }
}

@Suppress("LongParameterList")
private fun LazyListScope.section(
    title: Int,
    key: String,
    apps: List<InstalledApp>,
    selected: Set<String>,
    onToggle: (String, Boolean) -> Unit,
    icon: suspend (String) -> ImageBitmap?,
) {
    if (apps.isEmpty()) return
    item(key = "header-$key") { TbListHeader(stringResource(title)) }
    items(apps, key = { "$key-${it.packageName}" }) { app ->
        val bitmap by produceState<ImageBitmap?>(null, app.packageName) { value = icon(app.packageName) }
        TbAppRow(
            name = app.label,
            icon = bitmap?.let { remember(it) { BitmapPainter(it) } },
            checked = app.packageName in selected,
            onCheckedChange = { onToggle(app.packageName, it) },
        )
    }
}

/** Platzhalter in der Form des Inhalts (`surface-container-high`), ohne Schimmer, erst nach 300 ms. */
@Composable
private fun LoadingPlaceholder() {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(PLACEHOLDER_DELAY_MS)
        visible = true
    }
    if (!visible) return
    val description = stringResource(R.string.cd_apps_loading)
    val shade = MaterialTheme.colorScheme.surfaceContainerHigh
    val spacing = TbTheme.spacing
    Column(
        Modifier
            .padding(spacing.screenEdge)
            .semantics { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(spacing.space4),
    ) {
        repeat(PLACEHOLDER_ROWS) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(PlaceholderIcon)
                        .clip(CircleShape)
                        .background(shade),
                )
                Spacer(Modifier.width(spacing.space4))
                Box(
                    Modifier
                        .height(PlaceholderTextHeight)
                        .width(PlaceholderTextWidth)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(shade),
                )
            }
        }
    }
}
