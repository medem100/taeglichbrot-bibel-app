/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.lock

/**
 * Was gerade vorne ist, nur im Speicher (F03, F11). [lastPackage] bleibt stehen, wenn Täglich Brot selbst nach vorn
 * kommt, damit der Check zum Pausenende die App unter dem Sperrbildschirm kennt (R14).
 */
internal class Foreground {
    private enum class Own { None, LockScreen, App }

    private var own = Own.None

    /** Zuletzt gesehene fremde App; `null` auf dem Startbildschirm. */
    var lastPackage: String? = null
        private set

    /** Die fremde App, die wirklich vorne ist, oder `null`. */
    val visiblePackage: String? get() = lastPackage.takeIf { own == Own.None }

    /** Lese-Ansicht, Einstellungen usw.: Hier darf kein Sperrbildschirm darüber erscheinen. */
    val isOwnAppVisible: Boolean get() = own == Own.App

    fun onHome() {
        own = Own.None
        lastPackage = null
    }

    fun onApp(packageName: String) {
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
    }
}
