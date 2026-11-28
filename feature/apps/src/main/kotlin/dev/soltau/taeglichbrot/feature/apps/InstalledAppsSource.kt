/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import android.provider.ContactsContract
import android.provider.Settings
import android.provider.Telephony
import android.telecom.TelecomManager
import android.util.LruCache
import android.view.inputmethod.InputMethodManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.soltau.taeglichbrot.core.domain.AppSelection
import dev.soltau.taeglichbrot.core.domain.SystemRoles
import java.text.Collator
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Eine startbare App. */
internal data class InstalledApp(val packageName: String, val label: String)

/** Quelle der installierten Apps (F02). In Tests ersetzbar. */
internal interface InstalledAppsSource {
    /** Startbare, auswählbare Apps, alphabetisch (deutsch). */
    suspend fun apps(): List<InstalledApp>

    /** »Oft ablenkend«-Paketliste aus `res/raw/distracting_packages.txt`. */
    suspend fun distractingPackages(): List<String>

    /** Echtes App-Icon, 40 dp, gecacht. */
    suspend fun icon(packageName: String): ImageBitmap?
}

@Singleton
internal class PackageManagerAppsSource @Inject constructor(@ApplicationContext private val context: Context) :
    InstalledAppsSource {
    private val pm: PackageManager = context.packageManager
    private val iconSizePx = (ICON_DP * context.resources.displayMetrics.density).toInt()
    private val icons = LruCache<String, ImageBitmap>(ICON_CACHE_SIZE)
    private val collator = Collator.getInstance(Locale.GERMAN)

    override suspend fun apps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val roles = roles()
        resolve(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER))
            .distinctBy { it.activityInfo.packageName }
            .filter { AppSelection.isSelectable(it.activityInfo.packageName, roles) }
            .map { InstalledApp(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
            .sortedWith(compareBy(collator) { it.label })
    }

    override suspend fun distractingPackages(): List<String> = withContext(Dispatchers.IO) {
        context.resources.openRawResource(R.raw.distracting_packages).bufferedReader().use {
            AppSelection.parsePackageList(it.readText())
        }
    }

    override suspend fun icon(packageName: String): ImageBitmap? =
        icons.get(packageName) ?: withContext(Dispatchers.IO) {
            runCatching { pm.getApplicationIcon(packageName).toBitmap(iconSizePx, iconSizePx).asImageBitmap() }
                .getOrNull()
                ?.also { icons.put(packageName, it) }
        }

    /** Pakete mit Systemrollen (F02, »Nicht auswählbar«). */
    private fun roles(): SystemRoles = SystemRoles(
        ownPackage = context.packageName,
        launchers = packages(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)),
        dialers = packages(Intent(Intent.ACTION_DIAL)) +
            listOfNotNull(context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage),
        contacts = packages(Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI)),
        settings = packages(Intent(Settings.ACTION_SETTINGS)),
        defaultSms = Telephony.Sms.getDefaultSmsPackage(context),
        keyboards = context.getSystemService(InputMethodManager::class.java)
            ?.inputMethodList
            ?.map { it.packageName }
            ?.toSet()
            .orEmpty(),
    )

    private fun packages(intent: Intent): Set<String> = resolve(intent).map { it.activityInfo.packageName }.toSet()

    private fun resolve(intent: Intent): List<ResolveInfo> = if (Build.VERSION.SDK_INT >=
        Build.VERSION_CODES.TIRAMISU
    ) {
        pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
    } else {
        @Suppress("DEPRECATION")
        pm.queryIntentActivities(intent, 0)
    }

    private companion object {
        const val ICON_DP = 40
        const val ICON_CACHE_SIZE = 200
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class AppsModule {
    @Binds
    abstract fun bindAppsSource(source: PackageManagerAppsSource): InstalledAppsSource
}
