/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.domain

import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.DayRecord
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

private const val SECONDS_PER_MINUTE = 60

/** Ergebnis einer Änderung der Lesezeit (R01, R01a). */
public data class GoalChange(val today: DayRecord, val appliesToday: Boolean)

/** Tag, Ziel und »geschafft« (docs/05, R01–R04, R19–R21). */
public object DayRules {
    /** R19: Es gilt immer das aktuelle Datum des Handys in der aktuellen Zeitzone. */
    public fun today(clock: AppClock): LocalDate = dateOf(clock.now(), clock.timeZone())

    public fun dateOf(instant: Instant, timeZone: TimeZone): LocalDate = instant.toLocalDateTime(timeZone).date

    /** R01: Beim ersten Zugriff auf einen Tag wird das Ziel aus der Einstellung festgeschrieben. */
    public fun recordFor(date: LocalDate, existing: DayRecord?, goalMinutes: Int): DayRecord =
        existing ?: DayRecord(date = date, goalSeconds = goalMinutes * SECONDS_PER_MINUTE)

    /**
     * R01/R01a: Eine geänderte Lesezeit gilt sofort, solange heute nichts gelesen und nichts geschafft ist;
     * sonst erst ab morgen (dann bleibt der heutige Eintrag unverändert).
     */
    public fun changeGoal(date: LocalDate, existing: DayRecord?, newGoalMinutes: Int): GoalChange {
        val today = recordFor(date, existing, newGoalMinutes)
        val untouched = today.readSeconds == 0 && !today.isCompleted
        return if (untouched) {
            GoalChange(today.copy(goalSeconds = newGoalMinutes * SECONDS_PER_MINUTE), appliesToday = true)
        } else {
            GoalChange(today, appliesToday = false)
        }
    }

    /**
     * R01/R01a: Hinweis »Gilt ab morgen.« – nur wenn heute schon gelesen oder geschafft ist und das heutige Ziel von
     * der Einstellung abweicht. Ist heute noch nichts gelesen, gilt die neue Zeit sofort (R01a); der Hinweis darf dann
     * auch nicht kurz aufblitzen, solange Einstellung und heutiger Eintrag nacheinander gespeichert werden.
     */
    public fun goalFromTomorrow(today: DayRecord?, goalMinutes: Int): Boolean = today != null &&
        (today.readSeconds > 0 || today.isCompleted) &&
        today.goalSeconds != goalMinutes * SECONDS_PER_MINUTE

    /**
     * R02, R06b: Gelesene Sekunden addieren. Erreicht der Tag sein Ziel, wird [now] als `completedAt` gesetzt und
     * danach nie mehr verändert. Weiterlesen zählt weiter, ändert aber nichts am Status.
     */
    public fun addReading(record: DayRecord, seconds: Int, now: Instant): DayRecord {
        require(seconds >= 0) { "Negative Lesezeit $seconds" }
        val read = record.readSeconds + seconds
        val completedAt = record.completedAt ?: now.takeIf { read >= record.goalSeconds }
        return record.copy(readSeconds = read, completedAt = completedAt)
    }

    /** R02/R03: Ist [date] (= heute) geschafft? Ein Eintrag für einen anderen Tag zählt nicht. */
    public fun isCompleted(record: DayRecord?, date: LocalDate): Boolean = record?.date == date && record.isCompleted

    /** R20: Einträge in der Zukunft bleiben gespeichert, zählen aber erst, wenn ihr Datum erreicht ist. */
    public fun relevant(records: Collection<DayRecord>, today: LocalDate): List<DayRecord> =
        records.filter { it.date <= today }

    /** Geschaffte Tage bis einschließlich heute, für [StreakRules.compute]. */
    public fun completedDays(records: Collection<DayRecord>, today: LocalDate): Set<LocalDate> =
        relevant(records, today).filter { it.isCompleted }.map { it.date }.toSet()
}
