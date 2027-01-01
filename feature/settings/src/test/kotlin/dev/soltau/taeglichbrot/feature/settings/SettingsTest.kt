/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

@file:OptIn(ExperimentalRoborazziApi::class)

package dev.soltau.taeglichbrot.feature.settings

import android.net.Uri
import android.os.Looper
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityCheckOptions
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityChecker
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.checkRoboAccessibility
import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.data.AccessibilityStatus
import dev.soltau.taeglichbrot.core.data.BackupCodec
import dev.soltau.taeglichbrot.core.data.BackupRepository
import dev.soltau.taeglichbrot.core.data.ImportError
import dev.soltau.taeglichbrot.core.data.LockStateHolder
import dev.soltau.taeglichbrot.core.designsystem.theme.TaeglichBrotTheme
import dev.soltau.taeglichbrot.core.model.Book
import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.LimitMode
import dev.soltau.taeglichbrot.core.model.ReadingPosition
import dev.soltau.taeglichbrot.core.model.Settings
import dev.soltau.taeglichbrot.core.model.Testament
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Regeln des Accessibility Scanners (ATF) auf jedem Screenshot; Warnungen lassen den Test scheitern (T50). */
private val A11yChecks = RoborazziATFAccessibilityCheckOptions(
    failureLevel = RoborazziATFAccessibilityChecker.CheckLevel.Warning,
)

/** F07: Zustände, Statuskarte, »Gilt ab morgen.«, Schalter »Sperre«, Datenschutz-Markdown. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class SettingsTest {
    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate(2026, 11, 28)
    private val active = SettingsUiState(
        loaded = true,
        settings = Settings(lockedPackages = setOf("a", "b", "c"), goalMinutes = 10),
        serviceEnabled = true,
        goalFromTomorrow = true,
        position = ReadingPosition(JOHN, 3),
        books = listOf(Book(JOHN, "Johannes", "Joh", Testament.New, 21)),
        previewVerse = JOHN_3_16,
    )

    private fun show(state: SettingsUiState, name: String) {
        compose.setContent {
            TaeglichBrotTheme { SettingsScreen(state, AppVersion("1.0.0", 10000), SettingsActions()) }
        }
        compose.onRoot().captureRoboImage("src/test/snapshots/settings_$name.png")
        compose.onRoot().checkRoboAccessibility(A11yChecks)
    }

    @Test
    fun activeWithGoalFromTomorrow() {
        show(active, "active")
        compose.onNodeWithText("Sperre ist aktiv").assertExists()
        compose.onNodeWithText("3 ausgewählt").assertExists()
        compose.onNodeWithText("Gilt ab morgen.").assertExists()
        compose.onNodeWithText("An").assertExists()
        compose.onNodeWithText("Johannes 3").assertExists()
        compose.onNodeWithText(JOHN_3_16).assertExists()
    }

    @Test
    fun switchOffShowsErrorCard() {
        show(active.copy(settings = active.settings.copy(lockEnabled = false), goalFromTomorrow = false), "off_switch")
        compose.onNodeWithText("Sperre ist aus").assertExists()
        compose.onNodeWithText("Du hast die Sperre ausgeschaltet.").assertExists()
        compose.onNodeWithText("Gilt ab morgen.").assertDoesNotExist()
    }

    @Test
    fun importErrorShowsReason() {
        compose.setContent {
            TaeglichBrotTheme {
                SettingsScreen(
                    active,
                    AppVersion("1.0.0", 10000),
                    SettingsActions(),
                    importDialog = ImportDialog.Failed(ImportError.Version),
                )
            }
        }
        compose.onNodeWithText("Diese Datei kann nicht importiert werden.").assertExists()
        compose.onNodeWithText(
            "Die Sicherung stammt aus einer neueren Version. Aktualisiere zuerst Täglich Brot.",
        ).assertExists()
    }

    @Test
    fun statusOrder() {
        assertThat(active.status).isEqualTo(LockStatus.Active)
        assertThat(active.copy(serviceEnabled = false).status).isEqualTo(LockStatus.OffService)
        assertThat(active.copy(serviceEnabled = false, advancedProtection = true).status)
            .isEqualTo(LockStatus.AdvancedProtection)
        assertThat(active.copy(settings = Settings()).status).isEqualTo(LockStatus.OffNoApps)
    }

    @Test
    fun goalFromTomorrowOnlyWhenTodayDiffers_R01_R01a() {
        assertThat(SettingsUiState.goalFromTomorrow(null, 10)).isFalse()
        assertThat(SettingsUiState.goalFromTomorrow(DayRecord(today, 300), 5)).isFalse()
        assertThat(SettingsUiState.goalFromTomorrow(DayRecord(today, 300, readSeconds = 30), 10)).isTrue()
    }

    private fun viewModel(
        settings: FakeSettings = FakeSettings(Settings(lockedPackages = setOf("a"))),
        device: FakeDevice = FakeDevice(),
        progress: FakeProgress = FakeProgress(),
        documents: FakeBackupDocuments = FakeBackupDocuments(),
    ): SettingsViewModel {
        val clock = FakeClock(Instant.parse("2026-11-28T09:00:00Z"))
        val scope = CoroutineScope(Dispatchers.Unconfined)
        return SettingsViewModel(
            settings,
            progress,
            device,
            FakeBible(),
            LockStateHolder(settings, progress, device, clock, scope),
            AccessibilityStatus(ApplicationProvider.getApplicationContext()),
            FakeRestrictions(),
            clock,
            BackupRepository(settings, progress, { emptySet() }, clock),
            documents,
        )
    }

    @Test
    fun turningLockOffResetsServiceWasEnabledAndGoalAppliesToday() {
        val settings = FakeSettings(Settings(lockedPackages = setOf("a")))
        val device = FakeDevice().apply { flow.update { it.copy(serviceWasEnabled = true) } }
        val progress = FakeProgress()
        val viewModel = viewModel(settings, device, progress)
        viewModel.setLockEnabled(false)
        viewModel.setGoal(25)
        viewModel.setPosition(bookId = JOHN, chapter = 3)
        shadowOf(Looper.getMainLooper()).idle()
        assertThat(settings.flow.value.lockEnabled).isFalse()
        assertThat(device.flow.value.serviceWasEnabled).isFalse()
        assertThat(settings.flow.value.goalMinutes).isEqualTo(25)
        assertThat(progress.dayMap.value[today]?.goalSeconds).isEqualTo(25 * 60)
        assertThat(progress.positionFlow.value).isEqualTo(ReadingPosition(JOHN, 3, verse = 1))
    }

    /** F09: Export läuft im ViewModel (übersteht Drehen) und meldet Erfolg oder Fehler einmalig. */
    @Test
    fun exportWritesFileAndReportsResult() {
        val documents = FakeBackupDocuments()
        val viewModel = viewModel(documents = documents)
        val file = Uri.parse("content://test/backup.json")
        viewModel.export(file)
        shadowOf(Looper.getMainLooper()).idle()
        assertThat(documents.files[file]).contains(BackupCodec.FORMAT)
        assertThat(runBlocking { viewModel.messageFlow.first() }).isEqualTo(SettingsMessage.ExportDone)

        documents.failWrite = true
        viewModel.export(file)
        shadowOf(Looper.getMainLooper()).idle()
        assertThat(runBlocking { viewModel.messageFlow.first() }).isEqualTo(SettingsMessage.ExportFailed)
    }

    /** F09, docs/12-sicherheit.md: gelesen wird begrenzt; unlesbar → Fehlerdialog, gültig → Bestätigung. */
    @Test
    fun importReadsBoundedAndAsksForConfirmation() {
        val documents = FakeBackupDocuments()
        val viewModel = viewModel(documents = documents)
        val unreadable = Uri.parse("content://test/missing.json")
        documents.files[unreadable] = null
        viewModel.import(unreadable)
        shadowOf(Looper.getMainLooper()).idle()
        assertThat(documents.lastMaxChars).isEqualTo(BackupCodec.MAX_CHARS)
        assertThat(viewModel.importDialog.value).isEqualTo(ImportDialog.Failed(ImportError.Read))

        val valid = Uri.parse("content://test/backup.json")
        documents.files[valid] = """{"format":"${BackupCodec.FORMAT}","version":1}"""
        viewModel.import(valid)
        shadowOf(Looper.getMainLooper()).idle()
        assertThat(viewModel.importDialog.value).isInstanceOf(ImportDialog.Confirm::class.java)
    }

    /** T54: Die Datenschutzerklärung in der App ist dieselbe Fassung wie auf GitHub Pages. */
    @Test
    fun privacyAssetEqualsSiteVersion() {
        val asset = ApplicationProvider.getApplicationContext<android.content.Context>().assets
            .open("legal/datenschutz.md").bufferedReader().use { it.readText() }
        assertThat(asset).isEqualTo(java.io.File("../../site/datenschutz.md").readText())
    }

    @Test
    fun privacyMarkdownSkipsFrontMatter() {
        val blocks = LegalMarkdown.parse(
            "---\ntitle: x\n---\n\n# Titel\n\nZeile eins\nzeile zwei.\n\n- **Punkt**\n## Unter",
        )
        assertThat(blocks).containsExactly(
            LegalBlock.Heading(1, "Titel"),
            LegalBlock.Paragraph("Zeile eins zeile zwei."),
            LegalBlock.Bullet("Punkt"),
            LegalBlock.Heading(2, "Unter"),
        ).inOrder()
    }

    @Test
    fun limitShowsModeOnlyWhenOn() {
        val limited = active.settings.copy(limitMinutes = 30, limitMode = LimitMode.StayLocked)
        show(active.copy(settings = limited), "limit")
        compose.onNodeWithText("Limit pro Tag (Minuten)").assertExists()
        compose.onNodeWithText("Gesperrt bleiben").assertExists()
    }

    @Test
    fun R27_limitIsOffByDefaultAndWithoutConsent() {
        assertThat(active.limitMinutes).isEqualTo(0)
        val limited = active.copy(settings = active.settings.copy(limitMinutes = 30), limitNeedsConsent = true)
        assertThat(limited.limitMinutes).isEqualTo(0)
        show(active, "active")
        compose.onNodeWithText("Wenn das Limit erreicht ist").assertDoesNotExist()
    }

    @Test
    fun limitAppliesImmediately() {
        val settings = FakeSettings(Settings(lockedPackages = setOf("a")))
        val viewModel = viewModel(settings)
        viewModel.setLimit(60)
        viewModel.setLimitMode(LimitMode.StayLocked)
        shadowOf(Looper.getMainLooper()).idle()
        assertThat(settings.flow.value.limitMinutes).isEqualTo(60)
        assertThat(settings.flow.value.limitMode).isEqualTo(LimitMode.StayLocked)
    }
}
