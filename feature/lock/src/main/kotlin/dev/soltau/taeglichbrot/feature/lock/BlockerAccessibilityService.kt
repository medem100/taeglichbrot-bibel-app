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
import dev.soltau.taeglichbrot.core.domain.DayRules
import dev.soltau.taeglichbrot.core.domain.LockRules
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.ElapsedTimeSource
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
 * ([LockStateHolder.current] ist ein Wert im Speicher). Welche App wann offen war, wird nie gespeichert; das zuletzt
 * gesehene Paket lebt nur im Speicher. Nur mit eingeschaltetem Tageslimit (F11) misst der Service die gemeinsame
 * Nutzungszeit der gewählten Apps und speichert davon die Summe für heute.
 */
@Suppress("TooManyFunctions") // ein Service, kleine Schritte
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

    @Inject
    internal lateinit var elapsed: ElapsedTimeSource

    private val handler = Handler(Looper.getMainLooper())
    private val scheduledCheck = Runnable { checkForeground() }
    private val meterTick = Runnable { updateMeter() }
    private var stateJob: Job? = null

    /** Nur Activities, keine Tastatur, Dialoge oder Systemoberfläche. */
    private val foreground = Foreground()
    private val meter by lazy { AppUseMeter(elapsed) }
    private val screen = ScreenState(this) { updateMeter() }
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
        screen.register()
        // R14/R14a: Nach jedem Zustandswechsel den nächsten Check neu planen.
        stateJob = appScope.launch(Dispatchers.Main) {
            lockState.state.filterNotNull().collect(::onState)
        }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        status.onServiceDisconnected()
        stateJob?.cancel()
        handler.removeCallbacks(scheduledCheck)
        updateMeter(stop = true)
        packageChanges.unregister()
        screen.unregister()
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
        val className = event.className?.toString()
        when {
            pkg == packageName -> foreground.onOwnWindow(className)

            pkg in ignoredPackages() -> return

            pkg in launchers -> foreground.onHome(elapsed.elapsedRealtimeMs())

            className != null && !isActivity(pkg, className) -> return

            else -> {
                foreground.onApp(pkg, elapsed.elapsedRealtimeMs())
                lockIfBlocked(pkg)
            }
        }
        updateMeter()
    }

    private fun onState(state: LockState) {
        if (LockRules.isUnlocked(state, clock.now(), clock.timeZone())) foreground.onUnlocked()
        // F11: Das Limit ist gerade erreicht und die App noch offen → sperren, auch ohne App-Wechsel.
        if (state.limit?.isExhausted == true) foreground.visiblePackage?.let(::lockIfBlocked)
        scheduleCheck(state)
        updateMeter()
    }

    /**
     * F11, R29: Misst, solange eine gewählte App frei und vorne ist. Meldet den Stand alle 15 s, beim Ende des
     * Abschnitts und genau zum Limit; gesperrt wird dann über [onState].
     */
    private fun updateMeter(stop: Boolean = false) {
        handler.removeCallbacks(meterTick)
        val state = lockState.current()
        val limit = state?.limit
        if (limit == null && !meter.isRunning) return
        val now = clock.now()
        val today = DayRules.dateOf(now, clock.timeZone())
        val counting = !stop && state != null && limit != null &&
            foreground.visiblePackage in state.lockedPackages &&
            LockRules.isUnlocked(state, now, clock.timeZone()) && screen.isInUse
        val stored = limit?.usedSeconds?.takeIf { state.today == today } ?: 0
        val wasRunning = meter.isRunning
        meter.update(today, stored, counting)
        val used = meter.usedSeconds
        if (wasRunning && used > stored) appScope.launch(Dispatchers.IO) { device.reportAppUse(today, used) }
        if (counting) handler.postDelayed(meterTick, nextTickMs(limit.allowedSeconds - used))
    }

    /** In der Notfall-Pause nach dem Limit ist nichts mehr übrig; dann reicht der normale Takt. */
    private fun nextTickMs(secondsLeft: Int): Long = if (secondsLeft > 0) {
        (secondsLeft * MS_PER_SECOND + CHECK_GRACE_MS).coerceAtMost(METER_INTERVAL_MS)
    } else {
        METER_INTERVAL_MS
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
        // Liest die Person gerade in Täglich Brot, bleibt die Lese-Ansicht offen (R14a).
        if (!foreground.isOwnAppVisible) foreground.lastPackage?.let(::lockIfBlocked)
        updateMeter()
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
        const val DEBOUNCE_MS = 700L

        /** Kleiner Puffer, damit der Check sicher nach Pausenende bzw. Mitternacht läuft (≤ 5 s, D31). */
        const val CHECK_GRACE_MS = 500L

        /** Höchstens so viel App-Zeit geht verloren, wenn das System den Service beendet (F11). */
        const val METER_INTERVAL_MS = 15_000L
        const val MS_PER_SECOND = 1_000L
    }
}
