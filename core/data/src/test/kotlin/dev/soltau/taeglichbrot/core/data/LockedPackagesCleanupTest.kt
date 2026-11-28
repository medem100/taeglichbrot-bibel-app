/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** F09: Nach einer Wiederherstellung bleiben nur installierte Apps gesperrt, der Rest bleibt unverändert. */
@RunWith(RobolectricTestRunner::class)
class LockedPackagesCleanupTest {
    @Test
    fun removesPackagesThatAreNotInstalled() = runTest {
        val settings = DataStoreSettingsRepository(testDataStore(backgroundScope, "s"))
        settings.setOnboardingDone(true)
        settings.setLockedPackages(setOf("com.instagram.android", "com.zhiliaoapp.musically"))
        val cleanup = LockedPackagesCleanup(settings) { setOf("com.instagram.android", "com.whatsapp") }
        assertThat(cleanup.run()).containsExactly("com.zhiliaoapp.musically")
        val after = settings.settings.first()
        assertThat(after.lockedPackages).containsExactly("com.instagram.android")
        assertThat(after.onboardingDone).isTrue()
    }

    @Test
    fun doesNothingWhenEverythingIsInstalled() = runTest {
        val settings = DataStoreSettingsRepository(testDataStore(backgroundScope, "s"))
        settings.setLockedPackages(setOf("com.instagram.android"))
        val cleanup = LockedPackagesCleanup(settings) { setOf("com.instagram.android") }
        assertThat(cleanup.run()).isEmpty()
        assertThat(LockedPackagesCleanup(settings) { emptySet() }.run()).containsExactly("com.instagram.android")
        assertThat(LockedPackagesCleanup(settings) { emptySet() }.run()).isEmpty()
    }
}
