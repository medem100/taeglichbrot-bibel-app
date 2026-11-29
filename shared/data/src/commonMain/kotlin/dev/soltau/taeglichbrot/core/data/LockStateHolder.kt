/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import dev.soltau.taeglichbrot.core.domain.DayRules
import dev.soltau.taeglichbrot.core.domain.LockRules
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.LockState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.LocalDate

/**
 * Hält den [LockState] im Speicher (docs/02), damit der Accessibility Service ohne I/O entscheiden kann.
 *
 * [state] ist `null`, bis Einstellungen und Daten einmal geladen sind; bis dahin sperrt der Service nicht
 * (docs/07, »lieber einmal frei als fälschlich gesperrt«).
 */
@OptIn(ExperimentalCoroutinesApi::class)
public class LockStateHolder(
    settings: SettingsRepository,
    progress: ProgressRepository,
    device: DeviceStateRepository,
    private val clock: AppClock,
    scope: CoroutineScope,
) {
    private val today = MutableStateFlow(DayRules.today(clock))

    /** Der Tag, für den [state] gerade berechnet wird. */
    public val currentDay: StateFlow<LocalDate> = today.asStateFlow()

    public val state: StateFlow<LockState?> = combine(
        settings.settings,
        today.flatMapLatest { progress.day(it) },
        device.state,
        today,
    ) { s, record, d, day -> LockRules.lockState(s, record, d, day) }
        .stateIn(scope, SharingStarted.Eagerly, null)

    /**
     * Prüft das Datum neu (R19, R20): nach Mitternacht, nach Zeit- oder Zeitzonenwechsel, nach einem Neustart oder
     * wenn der Service bei einem Event ein neues Datum sieht. Gibt `true` zurück, wenn sich der Tag geändert hat.
     */
    public fun refreshDate(): Boolean {
        val now = DayRules.today(clock)
        val changed = today.value != now
        today.value = now
        return changed
    }

    /**
     * Für den Service (F03): aktueller Zustand, rollt bei neuem Datum selbst. `null`, solange nichts geladen ist.
     * Läuft ohne I/O.
     */
    public fun current(): LockState? {
        refreshDate()
        return state.value
    }
}
