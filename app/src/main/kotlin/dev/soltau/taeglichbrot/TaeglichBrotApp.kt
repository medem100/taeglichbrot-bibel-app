/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot

import android.app.Application
import android.os.StrictMode
import dagger.hilt.android.HiltAndroidApp
import dev.soltau.taeglichbrot.core.data.ApplicationScope
import dev.soltau.taeglichbrot.core.data.DayRolloverScheduler
import dev.soltau.taeglichbrot.core.data.LockedPackagesCleanup
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@HiltAndroidApp
class TaeglichBrotApp : Application() {
    @Inject
    lateinit var dayRollover: DayRolloverScheduler

    @Inject
    lateinit var lockedPackagesCleanup: LockedPackagesCleanup

    @Inject
    @ApplicationScope
    lateinit var appScope: CoroutineScope

    override fun onCreate() {
        if (BuildConfig.DEBUG) enableStrictMode()
        super.onCreate()
        // Tageswechsel um Mitternacht (docs/02); nach einem Neustart plant der Receiver selbst neu.
        dayRollover.schedule()
        // Nach Wiederherstellung oder Deinstallation: nur installierte Apps bleiben gesperrt (F09).
        appScope.launch(Dispatchers.IO) { lockedPackagesCleanup.run() }
    }

    /** Debug: Disk- oder Netzwerkzugriff auf dem Main-Thread lässt die App abstürzen (docs/07-qualitaet.md). */
    private fun enableStrictMode() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectDiskReads()
                .detectDiskWrites()
                .detectNetwork()
                .penaltyLog()
                .penaltyDeath()
                .build(),
        )
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectLeakedClosableObjects()
                .detectLeakedSqlLiteObjects()
                .detectActivityLeaks()
                .penaltyLog()
                .build(),
        )
    }
}
