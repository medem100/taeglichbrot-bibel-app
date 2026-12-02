/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.lock

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.inputmethod.InputMethodManager
import dagger.hilt.android.AndroidEntryPoint
import dev.soltau.taeglichbrot.core.data.AccessibilityStatus
import dev.soltau.taeglichbrot.core.data.ApplicationScope
import dev.soltau.taeglichbrot.core.data.DeviceStateRepository
import dev.soltau.taeglichbrot.core.data.LockStateHolder
import dev.soltau.taeglichbrot.core.domain.AppSelection
import dev.soltau.taeglichbrot.core.domain.LockRules
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.LockState
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

/**
 * Sperre über die Bedienungshilfe (F03). Liest nur `packageName` und `className` von
 * `TYPE_WINDOW_STATE_CHANGED`, nie Fensterinhalte. Die Entscheidung läuft auf dem Main-Thread ohne I/O
 * ([LockStateHolder.current] ist ein Wert im Speicher). Gespeichert wird nichts über App-Nutzung; das zuletzt
 * gesehene Paket lebt nur im Speicher.
 */
@AndroidEntryPoint
public class BlockerAccessibilityService : AccessibilityService() {
    @Inject
    internal lateinit var lockState: LockStateHolder

    @Inject
    internal lateinit var status: AccessibilityStatus

    @Inject
    internal lateinit var device: DeviceStateRepository

    @Inject
    internal lateinit var clock: AppClock

    @Inject
    @ApplicationScope
    internal lateinit var appScope: CoroutineScope

    private val handler = Handler(Looper.getMainLooper())
    private val scheduledCheck = Runnable { checkForeground() }
    private var stateJob: Job? = null

    /** Zuletzt gesehenes Paket (nur Activities, keine Tastatur/Dialoge/Systemoberfläche). [HOME] = Startbildschirm. */
    private var lastSeenPackage: String? = null
    private var lastLockStart: Pair<String, Long>? = null

    // Werden im Hintergrund berechnet und auf dem Main-Thread gelesen: @Volatile für die Sichtbarkeit.
    @Volatile
    private var keyboards: Set<String> = emptySet()

    @Volatile
    private var launchers: Set<String> = emptySet()
    private val activityCache = ConcurrentHashMap<String, Boolean>()

    /** Neue oder entfernte Tastaturen und Launcher (Installation, Update, Tastaturwechsel) neu einlesen. */
    private val packageChanges = PackageChanges(this) {
        activityCache.clear()
        refreshPackageSets()
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        status.onServiceConnected()
        appScope.launch(Dispatchers.IO) { device.setServiceWasEnabled(true) }
        refreshPackageSets()
        packageChanges.register()
        // R14/R14a: Nach jedem Zustandswechsel den nächsten Check neu planen.
        stateJob = appScope.launch(Dispatchers.Main) {
            lockState.state.filterNotNull().collect { scheduleCheck(it) }
        }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        status.onServiceDisconnected()
        stateJob?.cancel()
        handler.removeCallbacks(scheduledCheck)
        packageChanges.unregister()
        return super.onUnbind(intent)
    }

    @Suppress("DEPRECATION") // queryIntentActivities(Intent, Int): die Flags-Variante gibt es erst ab API 33
    private fun refreshPackageSets() {
        appScope.launch(Dispatchers.IO) {
            keyboards = getSystemService(InputMethodManager::class.java)?.inputMethodList
                ?.map { it.packageName }?.toSet().orEmpty()
            val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            launchers = packageManager.queryIntentActivities(home, 0).map { it.activityInfo.packageName }.toSet()
        }
    }

    override fun onInterrupt() = Unit

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName || pkg in ignoredPackages()) return
        if (pkg in launchers) {
            lastSeenPackage = HOME
            return
        }
        val className = event.className?.toString()
        if (className != null && !isActivity(pkg, className)) return
        lastSeenPackage = pkg
        lockIfBlocked(pkg)
    }

    private fun ignoredPackages(): Set<String> = keyboards + AppSelection.ALWAYS_EXCLUDED

    /** Entscheidet ohne I/O: gesperrt → LockActivity, mit 700 ms Entprellung je Paket. */
    private fun lockIfBlocked(pkg: String) {
        val state = lockState.current() ?: return // noch nicht geladen: lieber frei als fälschlich gesperrt
        if (!LockRules.isBlocked(state, pkg, clock.now(), clock.timeZone())) return
        val now = SystemClock.elapsedRealtime()
        val last = lastLockStart
        if (last != null && last.first == pkg && now - last.second < DEBOUNCE_MS) return
        lastLockStart = pkg to now
        startActivity(LockActivity.intent(this, pkg))
    }

    /** R14, R14a: Zum Ende der Pause oder um Mitternacht die offene App prüfen, auch ohne App-Wechsel. */
    private fun scheduleCheck(state: LockState) {
        handler.removeCallbacks(scheduledCheck)
        val next = LockRules.nextLockCheck(clock.now(), clock.timeZone(), state.pauseUntil)
        val delay = (next - clock.now()).inWholeMilliseconds.coerceAtLeast(0) + CHECK_GRACE_MS
        handler.postDelayed(scheduledCheck, delay)
    }

    private fun checkForeground() {
        lockState.refreshDate()
        lockState.state.value?.let(::scheduleCheck)
        val pkg = lastSeenPackage ?: return
        if (pkg != HOME) lockIfBlocked(pkg)
    }

    /**
     * L4: Nur Activities zählen. Ob `className` eine Activity des Pakets ist, wird einmal geprüft und gecacht;
     * der erste Aufruf läuft im Hintergrund, bis dahin gilt das Event als Activity.
     */
    private fun isActivity(pkg: String, className: String): Boolean {
        val key = "$pkg/$className"
        activityCache[key]?.let { return it }
        appScope.launch(Dispatchers.IO) {
            activityCache[key] = runCatching { packageManager.getActivityInfo(ComponentName(pkg, className), 0) }
                .isSuccess
        }
        return true
    }

    private companion object {
        const val HOME = "home"
        const val DEBOUNCE_MS = 700L

        /** Kleiner Puffer, damit der Check sicher nach Pausenende bzw. Mitternacht läuft (≤ 5 s, D31). */
        const val CHECK_GRACE_MS = 500L
    }
}
