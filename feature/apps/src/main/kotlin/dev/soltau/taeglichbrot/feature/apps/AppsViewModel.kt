/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.apps

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.soltau.taeglichbrot.core.data.LockedPackagesCleanup
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.domain.AppSelection
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Zustand der App-Auswahl (F02). [apps] ist `null`, solange die Liste lädt. */
internal data class AppsUiState(
    val query: String = "",
    val apps: List<InstalledApp>? = null,
    val distracting: List<InstalledApp> = emptyList(),
    val all: List<InstalledApp> = emptyList(),
    val selected: Set<String> = emptySet(),
) {
    val loading: Boolean get() = apps == null
    val noResults: Boolean get() = apps != null && distracting.isEmpty() && all.isEmpty()
}

@HiltViewModel
internal class AppsViewModel @Inject constructor(
    private val source: InstalledAppsSource,
    private val settings: SettingsRepository,
    private val cleanup: LockedPackagesCleanup,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val loaded = MutableStateFlow<Pair<List<InstalledApp>, List<String>>?>(null)

    val state: StateFlow<AppsUiState> = combine(query, loaded, settings.settings) { q, data, s ->
        val (apps, distractingPackages) = data ?: return@combine AppsUiState(query = q, selected = s.lockedPackages)
        val filtered = apps.filter { AppSelection.matches(it.label, q) }
        val sections = AppSelection.sections(filtered, distractingPackages) { it.packageName }
        AppsUiState(q, apps, sections.distracting, sections.all, s.lockedPackages)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppsUiState())

    val searchQuery: StateFlow<String> = query.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            // F02/F09: Deinstallierte Apps verschwinden beim Öffnen der Liste aus den gesperrten Paketen.
            cleanup.run()
            loaded.value = source.apps() to source.distractingPackages()
        }
    }

    fun onQueryChange(value: String) {
        query.value = value
    }

    /** Änderungen gelten sofort (F02), kein Speichern-Button. */
    fun onToggle(packageName: String, checked: Boolean) {
        viewModelScope.launch {
            val current = settings.settings.first().lockedPackages
            settings.setLockedPackages(if (checked) current + packageName else current - packageName)
        }
    }

    suspend fun icon(packageName: String): ImageBitmap? = source.icon(packageName)

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
