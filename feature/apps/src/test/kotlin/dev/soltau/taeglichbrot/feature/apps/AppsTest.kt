/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

@file:OptIn(ExperimentalRoborazziApi::class)

package dev.soltau.taeglichbrot.feature.apps

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityCheckOptions
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityChecker
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.checkRoboAccessibility
import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.data.LockedPackagesCleanup
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.designsystem.theme.TaeglichBrotTheme
import dev.soltau.taeglichbrot.core.model.AppTheme
import dev.soltau.taeglichbrot.core.model.LimitMode
import dev.soltau.taeglichbrot.core.model.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private class FakeSource(private val apps: List<InstalledApp>) : InstalledAppsSource {
    override suspend fun apps(): List<InstalledApp> = apps

    override suspend fun distractingPackages(): List<String> =
        listOf("com.instagram.android", "com.zhiliaoapp.musically", "com.google.android.youtube")

    override suspend fun icon(packageName: String): ImageBitmap? = null
}

private class FakeSettings(initial: Settings) : SettingsRepository {
    val flow = MutableStateFlow(initial)
    override val settings: Flow<Settings> = flow

    override suspend fun setOnboardingDone(done: Boolean) = Unit

    override suspend fun setLockEnabled(enabled: Boolean) = Unit

    override suspend fun setLockedPackages(packages: Set<String>) = flow.update { it.copy(lockedPackages = packages) }

    override suspend fun setGoalMinutes(minutes: Int) = Unit

    override suspend fun setFontStep(step: Int) = Unit

    override suspend fun setTheme(theme: AppTheme) = Unit

    override suspend fun setLimitMinutes(minutes: Int) = Unit

    override suspend fun setLimitMode(mode: LimitMode) = Unit

    override suspend fun replace(settings: Settings) = Unit
}

/** Regeln des Accessibility Scanners (ATF) auf jedem Screenshot; Warnungen lassen den Test scheitern (T50). */
private val A11yChecks = RoborazziATFAccessibilityCheckOptions(
    failureLevel = RoborazziATFAccessibilityChecker.CheckLevel.Warning,
)

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class AppsTest {
    @get:Rule
    val compose = createComposeRule()

    private val installed = listOf(
        InstalledApp("de.bahn.dbnavigator", "DB Navigator"),
        InstalledApp("com.instagram.android", "Instagram"),
        InstalledApp("com.spotify.music", "Spotify"),
        InstalledApp("com.zhiliaoapp.musically", "TikTok"),
        InstalledApp("com.whatsapp", "WhatsApp"),
        InstalledApp("com.google.android.youtube", "YouTube"),
    )
    private val distractingLabels = setOf("Instagram", "TikTok", "YouTube")

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(settings: FakeSettings) = AppsViewModel(
        FakeSource(installed),
        settings,
        LockedPackagesCleanup(settings) { installed.map { it.packageName }.toSet() },
    )

    @Test
    fun distractingFirstNothingPreselectedAndSearchFilters() = runTest {
        val vm = viewModel(FakeSettings(Settings()))
        backgroundScope.launch { vm.state.collect {} }
        val state = vm.state.first { !it.loading }
        assertThat(state.distracting.map { it.label }).containsExactly("Instagram", "TikTok", "YouTube").inOrder()
        assertThat(state.all.map { it.label }).containsExactly("DB Navigator", "Spotify", "WhatsApp").inOrder()
        assertThat(state.selected).isEmpty()

        vm.onQueryChange("insta")
        assertThat(vm.state.first { it.query == "insta" }.distracting.single().label).isEqualTo("Instagram")
        vm.onQueryChange("tik")
        assertThat(vm.state.first { it.query == "tik" }.distracting.single().label).isEqualTo("TikTok")
        vm.onQueryChange("yöu")
        assertThat(vm.state.first { it.query == "yöu" }.noResults).isTrue()
        vm.onQueryChange("you")
        assertThat(vm.state.first { it.query == "you" }.distracting.single().label).isEqualTo("YouTube")
    }

    @Test
    fun toggleAppliesImmediatelyAndUninstalledAppsAreRemoved() = runTest {
        val settings = FakeSettings(Settings(lockedPackages = setOf("com.uninstalled.app")))
        val vm = viewModel(settings)
        backgroundScope.launch { vm.state.collect {} }
        vm.state.first { !it.loading }
        assertThat(settings.flow.value.lockedPackages).isEmpty()
        vm.onToggle("com.instagram.android", true)
        assertThat(settings.flow.value.lockedPackages).containsExactly("com.instagram.android")
        vm.onToggle("com.instagram.android", false)
        assertThat(settings.flow.value.lockedPackages).isEmpty()
    }

    @Test
    fun rowIsCheckboxForTalkBackAndScreenshot() {
        val state = AppsUiState(
            apps = installed,
            distracting = installed.filter { it.label in distractingLabels },
            all = installed.filterNot { it.label in distractingLabels },
            selected = setOf("com.zhiliaoapp.musically"),
        )
        compose.setContent {
            TaeglichBrotTheme {
                AppsScreen(state, AppsMode.Settings, {}, { _, _ -> }, {}, {}, { null })
            }
        }
        compose.onNodeWithText("Instagram")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Off))
        compose.onNodeWithText("Oft ablenkend").assertExists()
        compose.onNodeWithText("1 ausgewählt").assertExists()
        compose.onRoot().captureRoboImage("src/test/snapshots/apps_settings.png")
        compose.onRoot().checkRoboAccessibility(A11yChecks)
    }

    @Test
    fun onboardingShowsHintAndContinueButton() {
        compose.setContent {
            TaeglichBrotTheme {
                AppsScreen(
                    AppsUiState(apps = installed, all = installed),
                    AppsMode.Onboarding,
                    {},
                    { _, _ -> },
                    {},
                    {},
                    { null },
                )
            }
        }
        compose.onNodeWithText("Welche Apps sollen warten?").assertExists()
        compose.onNodeWithText("Ohne gesperrte Apps ist die Sperre aus.").assertExists()
        compose.onNodeWithText("Weiter").assertExists()
        compose.onRoot().captureRoboImage("src/test/snapshots/apps_onboarding.png")
        compose.onRoot().checkRoboAccessibility(A11yChecks)
    }
}
