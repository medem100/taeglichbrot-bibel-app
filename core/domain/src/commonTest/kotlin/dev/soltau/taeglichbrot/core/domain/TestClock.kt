/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.domain

import dev.soltau.taeglichbrot.core.model.AppClock
import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

/** Verstellbare Uhr für Tests. */
class TestClock(var instant: Instant, var zone: TimeZone) : AppClock {
    override fun now(): Instant = instant

    override fun timeZone(): TimeZone = zone

    companion object {
        val BERLIN: TimeZone = TimeZone.of("Europe/Berlin")
        val NEW_YORK: TimeZone = TimeZone.of("America/New_York")
        val TOKYO: TimeZone = TimeZone.of("Asia/Tokyo")

        fun at(local: LocalDateTime, zone: TimeZone): TestClock = TestClock(local.toInstant(zone), zone)
    }
}

fun local(year: Int, month: Int, day: Int, hour: Int = 0, minute: Int = 0, second: Int = 0): LocalDateTime =
    LocalDateTime(year, month, day, hour, minute, second)
