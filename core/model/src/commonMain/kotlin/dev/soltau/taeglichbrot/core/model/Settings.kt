/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.model

/** Erscheinungsbild (Einstellung `theme_mode`). */
public enum class AppTheme(public val key: String) {
    System("system"),
    Light("light"),
    Dark("dark"),
    ;

    public companion object {
        public fun fromKey(key: String?): AppTheme = entries.firstOrNull { it.key == key } ?: System
    }
}

/** Erlaubte Lesezeiten in Minuten (docs/05, »Lesezeit (Ziel)«). */
public object GoalMinutes {
    public val allowed: List<Int> = listOf(1, 5, 10, 25)
    public const val DEFAULT: Int = 5

    /** Unbekannte Werte (z. B. aus einem Import) werden zum Standard. */
    public fun sanitize(minutes: Int): Int = if (minutes in allowed) minutes else DEFAULT
}

/** Schriftgröße der Lese-Ansicht, 0 Klein … 3 Sehr groß (docs/04). */
public object FontStep {
    public const val MIN: Int = 0
    public const val DEFAULT: Int = 1
    public const val MAX: Int = 3

    public fun sanitize(step: Int): Int = step.coerceIn(MIN, MAX)
}

/** Einstellungen aus DataStore `settings` (docs/03-datenmodell.md). Im Backup und im Export. */
public data class Settings(
    val onboardingDone: Boolean = false,
    val lockEnabled: Boolean = true,
    val lockedPackages: Set<String> = emptySet(),
    val goalMinutes: Int = GoalMinutes.DEFAULT,
    val fontStep: Int = FontStep.DEFAULT,
    val theme: AppTheme = AppTheme.System,
    /** Tageslimit (F11), `0` = aus. */
    val limitMinutes: Int = LimitMinutes.OFF,
    val limitMode: LimitMode = LimitMode.ReadAgain,
)
