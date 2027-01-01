/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.domain

import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.DeviceState
import dev.soltau.taeglichbrot.core.model.LimitMinutes
import dev.soltau.taeglichbrot.core.model.LimitMode
import dev.soltau.taeglichbrot.core.model.LimitStatus
import dev.soltau.taeglichbrot.core.model.LimitUsage
import dev.soltau.taeglichbrot.core.model.Settings
import kotlinx.datetime.LocalDate

/** Freiwilliges Tageslimit (docs/05, R27–R33; F11). */
public object LimitRules {
    private const val SECONDS_PER_MINUTE = 60

    /** R27: Gilt ein Limit? Auf Android nur mit Zustimmung zum Hinweis, der die Zeitmessung nennt. */
    public fun isActive(settings: Settings, device: DeviceState): Boolean =
        settings.limitMinutes != LimitMinutes.OFF && !device.needsLimitConsent

    /** R29: Der Stand eines anderen Tages zählt nicht, der neue Tag beginnt bei null. */
    public fun usageFor(today: LocalDate, stored: LimitUsage?): LimitUsage =
        stored?.takeIf { it.day == today } ?: LimitUsage(today)

    /** R28 */
    public fun allowedSeconds(limitMinutes: Int, extraRounds: Int): Int =
        limitMinutes * SECONDS_PER_MINUTE * (1 + extraRounds)

    /**
     * R30–R33: Nächster Stand aus genutzter und gelesener Zeit. Mehrfach anwendbar ohne weitere Wirkung, deshalb darf
     * er nach jeder Änderung neu berechnet werden.
     */
    public fun advance(usage: LimitUsage, settings: Settings, record: DayRecord): LimitUsage {
        val exhausted = usage.usedSeconds >= allowedSeconds(settings.limitMinutes, usage.extraRounds)
        val counts = exhausted && record.isCompleted && settings.limitMode == LimitMode.ReadAgain
        val mark = usage.readMark
        return when {
            !counts -> usage.copy(readMark = null)

            // R31: Erst ab hier zählt Lesen für die nächste Runde.
            mark == null -> usage.copy(readMark = record.readSeconds)

            record.readSeconds - mark >= record.goalSeconds ->
                usage.copy(extraRounds = usage.extraRounds + 1, readMark = null)

            else -> usage
        }
    }

    /** Stand für den `LockState`; [usage] ist schon mit [advance] fortgeschrieben. */
    public fun status(usage: LimitUsage, settings: Settings, record: DayRecord): LimitStatus = LimitStatus(
        minutes = settings.limitMinutes,
        mode = settings.limitMode,
        usedSeconds = usage.usedSeconds,
        allowedSeconds = allowedSeconds(settings.limitMinutes, usage.extraRounds),
        extraRounds = usage.extraRounds,
        readSecondsLeft = usage.readMark?.let { (record.goalSeconds - (record.readSeconds - it)).coerceAtLeast(0) },
    )
}
