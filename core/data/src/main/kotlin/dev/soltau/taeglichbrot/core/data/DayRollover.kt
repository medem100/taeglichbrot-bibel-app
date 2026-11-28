/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import dev.soltau.taeglichbrot.core.domain.LockRules
import dev.soltau.taeglichbrot.core.model.AppClock
import javax.inject.Inject

/**
 * Plant einen Broadcast kurz nach Mitternacht (docs/02, »Tageswechsel«) mit `AlarmManager.setWindow`; dafür ist
 * keine Exact-Alarm-Berechtigung nötig. Zusätzlich prüft der Service bei jedem Event das Datum selbst.
 */
public class DayRolloverScheduler(private val context: Context, private val clock: AppClock) {
    private val alarms = context.getSystemService(AlarmManager::class.java)

    public fun schedule() {
        val midnight = LockRules.nextLockCheck(clock.now(), clock.timeZone(), pauseUntil = null)
        alarms.setWindow(
            AlarmManager.RTC_WAKEUP,
            midnight.toEpochMilliseconds() + DELAY_AFTER_MIDNIGHT_MS,
            WINDOW_MS,
            pendingIntent(),
        )
    }

    private fun pendingIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(context, DayRolloverReceiver::class.java).setAction(ACTION_ROLLOVER),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    public companion object {
        public const val ACTION_ROLLOVER: String = "dev.soltau.taeglichbrot.action.DAY_ROLLOVER"
        private const val REQUEST_CODE = 1
        private const val DELAY_AFTER_MIDNIGHT_MS = 1_000L
        private const val WINDOW_MS = 60_000L
    }
}

/**
 * Reagiert auf Mitternacht (eigener Alarm), Neustart, Zeit-, Zeitzonen- und Datumsänderung (R19–R21): berechnet nur
 * `today` neu und plant den nächsten Alarm. Es wird nie ein Tag gelöscht oder verändert (R20).
 */
@AndroidEntryPoint
public class DayRolloverReceiver : BroadcastReceiver() {
    @Inject
    internal lateinit var lockStateHolder: LockStateHolder

    @Inject
    internal lateinit var scheduler: DayRolloverScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in HANDLED_ACTIONS) return
        lockStateHolder.refreshDate()
        scheduler.schedule()
    }

    private companion object {
        val HANDLED_ACTIONS = setOf(
            DayRolloverScheduler.ACTION_ROLLOVER,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
        )
    }
}
