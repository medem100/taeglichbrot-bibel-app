/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import dev.soltau.taeglichbrot.core.model.AppTheme
import dev.soltau.taeglichbrot.core.model.FontStep
import dev.soltau.taeglichbrot.core.model.GoalMinutes
import dev.soltau.taeglichbrot.core.model.LimitMinutes
import dev.soltau.taeglichbrot.core.model.LimitMode
import dev.soltau.taeglichbrot.core.model.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Einstellungen aus DataStore `settings` (docs/03). Im Backup und im Export. */
public interface SettingsRepository {
    public val settings: Flow<Settings>

    public suspend fun setOnboardingDone(done: Boolean)

    public suspend fun setLockEnabled(enabled: Boolean)

    public suspend fun setLockedPackages(packages: Set<String>)

    /** Nur die Einstellung. Für R01/R01a [ProgressRepository.changeGoal] benutzen. */
    public suspend fun setGoalMinutes(minutes: Int)

    public suspend fun setFontStep(step: Int)

    public suspend fun setTheme(theme: AppTheme)

    /** Tageslimit in Minuten, `0` = aus (F11). */
    public suspend fun setLimitMinutes(minutes: Int)

    public suspend fun setLimitMode(mode: LimitMode)

    /** Alle Einstellungen auf einmal (Import, F09). */
    public suspend fun replace(settings: Settings)
}

internal class DataStoreSettingsRepository(private val store: DataStore<Preferences>) : SettingsRepository {
    override val settings: Flow<Settings> = store.data.map { prefs ->
        Settings(
            onboardingDone = prefs[ONBOARDING_DONE] ?: false,
            lockEnabled = prefs[LOCK_ENABLED] ?: true,
            lockedPackages = prefs[LOCKED_PACKAGES] ?: emptySet(),
            goalMinutes = GoalMinutes.sanitize(prefs[GOAL_MINUTES] ?: GoalMinutes.DEFAULT),
            fontStep = FontStep.sanitize(prefs[FONT_STEP] ?: FontStep.DEFAULT),
            theme = AppTheme.fromKey(prefs[THEME_MODE]),
            limitMinutes = LimitMinutes.sanitize(prefs[LIMIT_MINUTES] ?: LimitMinutes.OFF),
            limitMode = LimitMode.fromKey(prefs[LIMIT_MODE]),
        )
    }

    override suspend fun setOnboardingDone(done: Boolean) = edit { it[ONBOARDING_DONE] = done }

    override suspend fun setLockEnabled(enabled: Boolean) = edit { it[LOCK_ENABLED] = enabled }

    override suspend fun setLockedPackages(packages: Set<String>) = edit { it[LOCKED_PACKAGES] = packages }

    override suspend fun setGoalMinutes(minutes: Int) = edit { it[GOAL_MINUTES] = GoalMinutes.sanitize(minutes) }

    override suspend fun setFontStep(step: Int) = edit { it[FONT_STEP] = FontStep.sanitize(step) }

    override suspend fun setTheme(theme: AppTheme) = edit { it[THEME_MODE] = theme.key }

    override suspend fun setLimitMinutes(minutes: Int) = edit { it[LIMIT_MINUTES] = LimitMinutes.sanitize(minutes) }

    override suspend fun setLimitMode(mode: LimitMode) = edit { it[LIMIT_MODE] = mode.key }

    override suspend fun replace(settings: Settings) = edit {
        it[ONBOARDING_DONE] = settings.onboardingDone
        it[LOCK_ENABLED] = settings.lockEnabled
        it[LOCKED_PACKAGES] = settings.lockedPackages
        it[GOAL_MINUTES] = GoalMinutes.sanitize(settings.goalMinutes)
        it[FONT_STEP] = FontStep.sanitize(settings.fontStep)
        it[THEME_MODE] = settings.theme.key
        it[LIMIT_MINUTES] = LimitMinutes.sanitize(settings.limitMinutes)
        it[LIMIT_MODE] = settings.limitMode.key
    }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        store.edit { block(it) }
    }

    companion object {
        /** Dateiname `datastore/settings.preferences_pb` (Backup-Regeln, F09). */
        const val NAME = "settings"

        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val LOCK_ENABLED = booleanPreferencesKey("lock_enabled")
        val LOCKED_PACKAGES = stringSetPreferencesKey("locked_packages")
        val GOAL_MINUTES = intPreferencesKey("goal_minutes")
        val FONT_STEP = intPreferencesKey("font_step")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LIMIT_MINUTES = intPreferencesKey("limit_minutes")
        val LIMIT_MODE = stringPreferencesKey("limit_mode")
    }
}
