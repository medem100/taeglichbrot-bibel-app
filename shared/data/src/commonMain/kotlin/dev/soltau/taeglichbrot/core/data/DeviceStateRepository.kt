/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.soltau.taeglichbrot.core.model.DeviceState
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

/** Gerätebezogener Zustand aus DataStore `device_state` (docs/03). Nicht im Backup, nicht im Export (L7). */
public interface DeviceStateRepository {
    public val state: Flow<DeviceState>

    public suspend fun setDisclosureAccepted(at: Instant)

    public suspend fun setServiceWasEnabled(enabled: Boolean)

    /** Notfall-Pause gestartet (R13). */
    public suspend fun startPause(until: Instant, usedOn: LocalDate)

    /** »Geschafft«-Banner weggetippt (F05). */
    public suspend fun dismissDoneBanner(on: LocalDate)

    /** Zuletzt offener Onboarding-Schritt (F01, Abbruch und Wiederaufnahme). */
    public suspend fun setOnboardingStep(step: Int)
}

internal class DataStoreDeviceStateRepository(private val store: DataStore<Preferences>) : DeviceStateRepository {
    override val state: Flow<DeviceState> = store.data.map { prefs ->
        DeviceState(
            disclosureAcceptedAt = prefs[DISCLOSURE_ACCEPTED_AT]?.takeIf {
                it > 0
            }?.let(Instant::fromEpochMilliseconds),
            serviceWasEnabled = prefs[SERVICE_WAS_ENABLED] ?: false,
            pauseUntil = prefs[PAUSE_UNTIL]?.takeIf { it > 0 }?.let(Instant::fromEpochMilliseconds),
            pauseUsedOn = prefs[PAUSE_USED_ON].toDateOrNull(),
            doneBannerDismissedOn = prefs[DONE_BANNER_DISMISSED_ON].toDateOrNull(),
            onboardingStep = prefs[ONBOARDING_STEP] ?: 1,
        )
    }

    override suspend fun setDisclosureAccepted(at: Instant) {
        store.edit { it[DISCLOSURE_ACCEPTED_AT] = at.toEpochMilliseconds() }
    }

    override suspend fun setServiceWasEnabled(enabled: Boolean) {
        store.edit { it[SERVICE_WAS_ENABLED] = enabled }
    }

    override suspend fun startPause(until: Instant, usedOn: LocalDate) {
        store.edit {
            it[PAUSE_UNTIL] = until.toEpochMilliseconds()
            it[PAUSE_USED_ON] = usedOn.toString()
        }
    }

    override suspend fun dismissDoneBanner(on: LocalDate) {
        store.edit { it[DONE_BANNER_DISMISSED_ON] = on.toString() }
    }

    override suspend fun setOnboardingStep(step: Int) {
        store.edit { it[ONBOARDING_STEP] = step }
    }

    /**
     * Ein beschädigter Wert (z. B. aus einer fremden Wiederherstellung) darf die App nicht bei jedem Start abstürzen
     * lassen: lieber `null` (Pause verfügbar, Banner sichtbar).
     */
    private fun String?.toDateOrNull(): LocalDate? =
        this?.takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    companion object {
        /** Dateiname `datastore/device_state.preferences_pb`, vom Backup ausgeschlossen (F09). */
        const val NAME = "device_state"

        val DISCLOSURE_ACCEPTED_AT = longPreferencesKey("disclosure_accepted_at")
        val SERVICE_WAS_ENABLED = booleanPreferencesKey("service_was_enabled")
        val PAUSE_UNTIL = longPreferencesKey("pause_until_epoch_ms")
        val PAUSE_USED_ON = stringPreferencesKey("pause_used_on")
        val DONE_BANNER_DISMISSED_ON = stringPreferencesKey("done_banner_dismissed_on")
        val ONBOARDING_STEP = intPreferencesKey("onboarding_step")
    }
}
