/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.flow.first

/** Pakete, die im Launcher erscheinen (über `<queries>`, ohne `QUERY_ALL_PACKAGES`). */
public fun interface InstalledApps {
    public fun launchablePackages(): Set<String>
}

/** Liest die Launcher-Apps über den PackageManager. Nicht auf dem Main-Thread aufrufen. */
public class PackageManagerInstalledApps(private val context: Context) : InstalledApps {
    override fun launchablePackages(): Set<String> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val activities = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.queryIntentActivities(intent, 0)
        }
        return activities.map { it.activityInfo.packageName }.toSet()
    }
}

/**
 * Nach einer Wiederherstellung aus dem Backup (F09) oder wenn eine App deinstalliert wurde: Gesperrte Pakete, die
 * nicht installiert sind, werden aus den Einstellungen entfernt. `onboarding_done` und alles andere bleibt.
 */
public class LockedPackagesCleanup(private val settings: SettingsRepository, private val installed: InstalledApps) {
    /** Gibt die entfernten Pakete zurück. */
    public suspend fun run(): Set<String> {
        val locked = settings.settings.first().lockedPackages
        if (locked.isEmpty()) return emptySet()
        val removed = locked - installed.launchablePackages()
        if (removed.isNotEmpty()) settings.setLockedPackages(locked - removed)
        return removed
    }
}
