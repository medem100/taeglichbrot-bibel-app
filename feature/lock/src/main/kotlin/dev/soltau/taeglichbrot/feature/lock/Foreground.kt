/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.lock

/**
 * Was gerade vorne ist, nur im Speicher (F03, F11). [lastPackage] bleibt stehen, wenn Täglich Brot selbst nach vorn
 * kommt, damit der Check zum Pausenende die App unter dem Sperrbildschirm kennt (R14).
 */
internal class Foreground {
    private enum class Own { None, LockScreen, App }

    private var own = Own.None
    private var openedAtMs = 0L

    /** Zuletzt gesehene fremde App; `null` auf dem Startbildschirm. */
    var lastPackage: String? = null
        private set

    /** Die fremde App, die wirklich vorne ist, oder `null`. */
    val visiblePackage: String? get() = lastPackage.takeIf { own == Own.None }

    /** Lese-Ansicht, Einstellungen usw.: Hier darf kein Sperrbildschirm darüber erscheinen. */
    val isOwnAppVisible: Boolean get() = own == Own.App

    /**
     * Startbildschirm. Beim Öffnen einer App meldet er sich oft noch einmal, kurz nachdem die App schon vorne ist
     * (D98); solche Nachzügler zählen nicht.
     */
    fun onHome(nowMs: Long) {
        if (lastPackage != null && own != Own.App && nowMs - openedAtMs < LATE_HOME_MS) return
        own = Own.None
        lastPackage = null
    }

    fun onApp(packageName: String, nowMs: Long) {
        if (visiblePackage != packageName) openedAtMs = nowMs
        own = Own.None
        lastPackage = packageName
    }

    /** Fenster von Täglich Brot. Dialoge (`android.app.Dialog` …) ändern nichts. */
    fun onOwnWindow(className: String?) {
        when {
            className == LockActivity::class.java.name -> own = Own.LockScreen
            className?.startsWith(OWN_CLASSES) == true -> own = Own.App
        }
    }

    /** Der Sperrbildschirm schließt sich selbst, sobald die App frei ist; dann ist sie wieder vorne. */
    fun onUnlocked() {
        if (own == Own.LockScreen) own = Own.None
    }

    private companion object {
        const val OWN_CLASSES = "dev.soltau.taeglichbrot."

        /** Gemessen bis 133 ms (Emulator API 34), mit Reserve für langsame Geräte. */
        const val LATE_HOME_MS = 500L
    }
}
