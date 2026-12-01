/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.shared.ios

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID

/** I34, D73: Ein Android-Export lässt sich auf dem iPhone importieren; gesperrte Apps werden nie übertragen. */
class CrossPlatformBackupTest {
    private val directory = NSTemporaryDirectory() + "tb-" + NSUUID().UUIDString

    @Test
    fun androidExportImportsOnIos() = runTest {
        val graph = IosGraph(directory, bundledBiblePath = "", versesOfTheDay = "")
        try {
            val data = graph.backup.check(ANDROID_EXPORT)
            val result = graph.backup.import(data)
            assertEquals(2, result.days)
            val settings = graph.settings.settings.first()
            assertEquals(10, settings.goalMinutes)
            assertTrue(settings.lockedPackages.isEmpty(), "Paketnamen von Android bleiben auf iOS leer")
            assertEquals(19, graph.progress.position.first().bookId)
            assertEquals(12, graph.progress.bestStreak.first())

            val again = graph.backup.export()
            assertTrue(again.contains("\"platform\": \"ios\""), again)
            assertFalse(again.contains("lockedPackages"), again)
            assertTrue(again.contains("\"2026-11-26\""), again)
        } finally {
            graph.close()
        }
    }

    private companion object {
        /** So exportiert die Android-App (platform android, mit Paketnamen). */
        const val ANDROID_EXPORT = """
            {"format":"dev.soltau.taeglichbrot.backup","version":1,"platform":"android",
             "exportedAt":"2026-11-28T08:15+01:00",
             "settings":{"lockEnabled":true,"lockedPackages":["com.instagram.android"],"goalMinutes":10,
                         "fontStep":2,"themeMode":"dark"},
             "position":{"bookId":19,"chapter":23,"verse":4,"completedBibleRounds":0},
             "days":[{"date":"2026-11-26","goalSeconds":600,"readSeconds":620,"completedAt":"2026-11-26T09:00+01:00"},
                     {"date":"2026-11-27","goalSeconds":600,"readSeconds":100}],
             "bestStreak":12}
        """
    }
}
