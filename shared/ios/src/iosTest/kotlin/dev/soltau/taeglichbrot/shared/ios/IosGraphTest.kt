/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.shared.ios

import dev.soltau.taeglichbrot.core.domain.DayRules
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID

/** I16: Der Graph startet auf iOS mit echtem Room und DataStore, und ein gelesener Tag ist geschafft (R02, R17). */
class IosGraphTest {
    private val directory = NSTemporaryDirectory() + "tb-" + NSUUID().UUIDString

    @Test
    fun graphStartsAndCompletesADay() = runTest {
        val graph = IosGraph(directory, bundledBiblePath = "", versesOfTheDay = "")
        try {
            val today = DayRules.today(graph.clock)
            graph.settings.setGoalMinutes(1)
            graph.progress.ensureDay(today, goalMinutes = 1)
            val record = graph.progress.addReading(today, 60, graph.clock.now(), goalMinutes = 1)
            assertTrue(record.completedAt != null, "Tag ist geschafft")
            assertEquals(1, graph.progress.streak(today).current)
            val state = graph.lockState.state.filterNotNull().first { it.todayCompleted }
            assertEquals(today, state.today)
        } finally {
            graph.close()
        }
    }

    @Test
    fun backupFromIosHasPlatformIosAndNoLockedPackages() = runTest {
        val graph = IosGraph(directory, bundledBiblePath = "", versesOfTheDay = "")
        try {
            val json = graph.backup.export()
            assertTrue(json.contains("\"platform\": \"ios\""), json)
            assertTrue(!json.contains("lockedPackages"), json)
        } finally {
            graph.close()
        }
    }
}
