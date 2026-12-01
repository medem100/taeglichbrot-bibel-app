/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.shared.ios

import dev.soltau.taeglichbrot.core.bible.BibleRepository
import dev.soltau.taeglichbrot.core.bible.IosBible
import dev.soltau.taeglichbrot.core.data.BackupRepository
import dev.soltau.taeglichbrot.core.data.DeviceStateRepository
import dev.soltau.taeglichbrot.core.data.InstalledApps
import dev.soltau.taeglichbrot.core.data.IosStorage
import dev.soltau.taeglichbrot.core.data.LockStateHolder
import dev.soltau.taeglichbrot.core.data.ProgressRepository
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.data.SystemAppClock
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.ElapsedTimeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import platform.Foundation.NSProcessInfo

/**
 * Handgeschriebener Objekt-Graph für die iOS-App (D59, kein DI-Framework). Swift legt ihn einmal beim Start an.
 *
 * @param directory Application Support der App: Einstellungen, `app.db`, Kopie der Bibel.
 * @param bundledBiblePath Pfad der mitgelieferten `luther1912.db` im App-Bundle.
 * @param versesOfTheDay Inhalt von `verses_of_the_day.txt` aus dem App-Bundle.
 */
public class IosGraph(directory: String, bundledBiblePath: String, versesOfTheDay: String) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    public val clock: AppClock = SystemAppClock

    /** Monotone Zeit für den Lese-Timer (R06a). Pausiert ohnehin, sobald die App nicht aktiv ist (R05). */
    public val elapsed: ElapsedTimeSource = ElapsedTimeSource {
        (NSProcessInfo.processInfo.systemUptime * MILLIS).toLong()
    }

    public val settings: SettingsRepository = IosStorage.settingsRepository(directory)
    public val device: DeviceStateRepository = IosStorage.deviceStateRepository(directory)
    public val progress: ProgressRepository = IosStorage.progressRepository(directory)
    public val lockState: LockStateHolder = LockStateHolder(settings, progress, device, clock, scope)

    /** iOS hat keine Paketnamen: gesperrte Apps kommen nie ins Backup und werden beim Import nicht verändert (D73). */
    public val backup: BackupRepository = BackupRepository(settings, progress, InstalledApps { emptySet() }, clock)

    public val bible: BibleRepository by lazy { IosBible.repository(bundledBiblePath, directory, versesOfTheDay) }

    /** Lese-Ansicht (F05). Eine Instanz je geöffneter Ansicht. */
    public fun reader(): ReaderPresenter =
        ReaderPresenter(scope, bible, progress, settings, device, lockState, clock, elapsed)

    /** Startseite (F06). */
    public val home: HomePresenter by lazy { HomePresenter(scope, bible, progress, settings, lockState, clock) }

    /** Sperre (RI01–RI07): was der Shield tun soll und die Notfall-Pause. */
    public val lock: LockPresenter by lazy { LockPresenter(lockState, settings, device, bible, clock) }

    /** Onboarding (F01 auf iOS). */
    public val onboarding: OnboardingPresenter by lazy { OnboardingPresenter(scope, settings, device, bible) }

    /** Einstellungen (F07) mit Export/Import (F09). */
    public val settingsPresenter: SettingsPresenter by lazy {
        SettingsPresenter(scope, settings, progress, bible, lockState, clock, backup)
    }

    /**
     * Beobachtet [flow] auf dem Main-Thread und ruft [onEach] für jeden Wert auf, bis [Watch.cancel] gerufen wird.
     * Ersetzt SKIE (D62): Swift bekommt so Flows ohne Compiler-Plugin.
     */
    public fun <T> watch(flow: Flow<T>, onEach: (T) -> Unit): Watch =
        Watch(scope.launch(Dispatchers.Main) { flow.collect { onEach(it) } })

    /** Beendet alle Beobachtungen (nur für Tests). */
    public fun close() {
        scope.cancel()
    }

    private companion object {
        const val MILLIS = 1000.0
    }
}

/** Handle für eine laufende Beobachtung aus [IosGraph.watch]. */
public class Watch internal constructor(private val job: Job) {
    public fun cancel() {
        job.cancel()
    }
}
