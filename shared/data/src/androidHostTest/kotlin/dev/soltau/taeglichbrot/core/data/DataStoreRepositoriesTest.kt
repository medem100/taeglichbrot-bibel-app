/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import androidx.datastore.preferences.core.edit
import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.model.AppTheme
import dev.soltau.taeglichbrot.core.model.DeviceState
import dev.soltau.taeglichbrot.core.model.Settings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DataStoreRepositoriesTest {
    @Test
    fun settingsHaveDocumentedDefaults() = runTest {
        val repository = DataStoreSettingsRepository(testDataStore(backgroundScope, "settings"))
        assertThat(repository.settings.first()).isEqualTo(Settings())
        assertThat(Settings().lockEnabled).isTrue()
        assertThat(Settings().goalMinutes).isEqualTo(5)
        assertThat(Settings().fontStep).isEqualTo(1)
    }

    @Test
    fun settingsAreStoredAndSanitized() = runTest {
        val repository = DataStoreSettingsRepository(testDataStore(backgroundScope, "settings"))
        repository.setOnboardingDone(true)
        repository.setLockEnabled(false)
        repository.setLockedPackages(setOf("com.instagram.android"))
        repository.setGoalMinutes(7) // nicht erlaubt → Standard
        repository.setFontStep(9) // außerhalb → größte Stufe
        repository.setTheme(AppTheme.Dark)
        assertThat(repository.settings.first()).isEqualTo(
            Settings(
                onboardingDone = true,
                lockEnabled = false,
                lockedPackages = setOf("com.instagram.android"),
                goalMinutes = 5,
                fontStep = 3,
                theme = AppTheme.Dark,
            ),
        )
        val replacement = Settings(onboardingDone = true, goalMinutes = 25, theme = AppTheme.Light)
        repository.replace(replacement)
        assertThat(repository.settings.first()).isEqualTo(replacement)
    }

    @Test
    fun deviceStateStoresPauseAndFlags() = runTest {
        val repository = DataStoreDeviceStateRepository(testDataStore(backgroundScope, "device"))
        assertThat(repository.state.first()).isEqualTo(DeviceState())
        repository.startPause(until = at(2026, 11, 28, 12, 5), usedOn = LocalDate(2026, 11, 28))
        repository.setServiceWasEnabled(true)
        repository.setDisclosureAccepted(at(2026, 11, 28, 9))
        assertThat(repository.state.first()).isEqualTo(
            DeviceState(
                disclosureAcceptedAt = at(2026, 11, 28, 9),
                disclosureVersion = DeviceState.DISCLOSURE_WITH_LIMIT,
                serviceWasEnabled = true,
                pauseUntil = at(2026, 11, 28, 12, 5),
                pauseUsedOn = LocalDate(2026, 11, 28),
            ),
        )
    }

    @Test
    fun corruptDatesInDeviceStateAreIgnored() = runTest {
        val store = testDataStore(backgroundScope, "device")
        store.edit {
            it[DataStoreDeviceStateRepository.PAUSE_USED_ON] = "kaputt"
            it[DataStoreDeviceStateRepository.DONE_BANNER_DISMISSED_ON] = "2026-13-45"
        }
        val state = DataStoreDeviceStateRepository(store).state.first()
        assertThat(state.pauseUsedOn).isNull()
        assertThat(state.doneBannerDismissedOn).isNull()
    }
}
