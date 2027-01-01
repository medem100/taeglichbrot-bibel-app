/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.domain

import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.DeviceState
import dev.soltau.taeglichbrot.core.model.LockState
import dev.soltau.taeglichbrot.core.model.Settings
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus

/** Ergebnis von [PauseRules.start]. */
public data class PauseStart(val until: Instant, val usedOn: LocalDate)

/** Notfall-Pause (docs/05, R13–R15). */
public object PauseRules {
    /** R13: 5 Minuten, gemessen mit der Wanduhr ab Start. */
    public val DURATION: kotlin.time.Duration = 5.minutes

    /** R13/R15: Einmal pro Kalendertag; am neuen Tag ist wieder eine Pause verfügbar. */
    public fun canStart(pauseUsedOn: LocalDate?, today: LocalDate): Boolean = pauseUsedOn != today

    public fun start(now: Instant, today: LocalDate): PauseStart = PauseStart(until = now + DURATION, usedOn = today)

    /** R14/R15: Die Pause läuft bis `pauseUntil`, auch über Mitternacht hinweg. */
    public fun isActive(pauseUntil: Instant?, now: Instant): Boolean = pauseUntil != null && now < pauseUntil
}

/** Frei oder gesperrt (docs/05, R16–R18) und der nächste Zeitpunkt, an dem sich das ändern kann (R14, R14a). */
public object LockRules {
    /**
     * Baut den [LockState] für [today] aus Einstellungen, heutigem Eintrag und Gerätezustand.
     * [todayRecord] eines anderen Tages zählt nicht (R19, R20).
     */
    public fun lockState(
        settings: Settings,
        todayRecord: DayRecord?,
        device: DeviceState,
        today: LocalDate,
    ): LockState {
        val record = DayRules.recordFor(today, todayRecord?.takeIf { it.date == today }, settings.goalMinutes)
        val limit = if (LimitRules.isActive(settings, device)) {
            val usage = LimitRules.advance(LimitRules.usageFor(today, device.limitUsage), settings, record)
            LimitRules.status(usage, settings, record)
        } else {
            null
        }
        return LockState(
            enabled = settings.lockEnabled && settings.lockedPackages.isNotEmpty(),
            lockedPackages = settings.lockedPackages,
            today = today,
            todayCompleted = record.isCompleted,
            pauseUntil = device.pauseUntil,
            pauseUsedToday = device.pauseUsedOn == today,
            remainingSeconds = record.remainingSeconds,
            limit = limit,
        )
    }

    /**
     * Sind die gesperrten Apps gerade frei?
     *
     * - R16: Sperre aus (Schalter aus oder keine App).
     * - R17, R28: Heute ist geschafft und das Tageslimit ist aus oder nicht aufgebraucht. Ein [LockState] von gestern gilt nicht mehr (R03, R19).
     * - R18: Eine Notfall-Pause läuft.
     */
    public fun isUnlocked(state: LockState, now: Instant, timeZone: TimeZone): Boolean {
        val today = DayRules.dateOf(now, timeZone)
        return !state.enabled ||
            (state.todayCompleted && state.today == today && state.limit?.isExhausted != true) ||
            PauseRules.isActive(state.pauseUntil, now)
    }

    /** Ist [packageName] gerade gesperrt? */
    public fun isBlocked(state: LockState, packageName: String, now: Instant, timeZone: TimeZone): Boolean =
        packageName in state.lockedPackages && !isUnlocked(state, now, timeZone)

    /**
     * R14, R14a: Nächster Zeitpunkt, an dem eine freie App gesperrt werden kann: Ende der laufenden Pause oder
     * nächste Mitternacht (Ortszeit, auch an Tagen mit Zeitumstellung), je nachdem, was früher kommt.
     */
    public fun nextLockCheck(now: Instant, timeZone: TimeZone, pauseUntil: Instant?): Instant {
        val midnight = DayRules.dateOf(now, timeZone).plus(DatePeriod(days = 1)).atStartOfDayIn(timeZone)
        return if (pauseUntil != null && pauseUntil > now && pauseUntil < midnight) pauseUntil else midnight
    }
}
