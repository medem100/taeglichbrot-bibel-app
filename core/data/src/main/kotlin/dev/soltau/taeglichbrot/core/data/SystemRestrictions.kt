/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import android.content.Context
import android.os.Build
import android.security.advancedprotection.AdvancedProtectionManager

/**
 * Sonderfälle der Bedienungshilfe (F01, D44, D45): erweiterter Schutz von Android und eingeschränkte
 * Einstellungen bei Installation außerhalb des Play Store.
 */
public interface SystemRestrictions {
    /** Erweiterter Schutz aktiv: Android lässt die Bedienungshilfe nicht zu (ab API 36). */
    public fun advancedProtectionEnabled(): Boolean

    /** Android 13+ und nicht aus dem Play Store installiert: die Bedienungshilfe kann gesperrt sein. */
    public fun restrictedSettingsPossible(): Boolean
}

internal class AndroidSystemRestrictions(private val context: Context) : SystemRestrictions {
    override fun advancedProtectionEnabled(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.BAKLAVA) return false
        val manager = context.getSystemService(AdvancedProtectionManager::class.java) ?: return false
        return runCatching { manager.isAdvancedProtectionEnabled }.getOrDefault(false)
    }

    override fun restrictedSettingsPossible(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        val installer = runCatching {
            context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
        }.getOrNull()
        return installer != PLAY_STORE
    }

    private companion object {
        const val PLAY_STORE = "com.android.vending"
    }
}
