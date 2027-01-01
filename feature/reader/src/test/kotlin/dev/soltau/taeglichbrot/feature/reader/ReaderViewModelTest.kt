/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.reader

import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.data.LockStateHolder
import dev.soltau.taeglichbrot.core.model.ElapsedTimeSource
import dev.soltau.taeglichbrot.core.model.ReadingPosition
import dev.soltau.taeglichbrot.core.model.Settings
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReaderViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val berlin = TimeZone.of("Europe/Berlin")
    private val nov28 = LocalDate(2026, 11, 28)

    private lateinit var clock: FakeClock
    private val progress = FakeProgress()
    private val settings = FakeSettings(Settings(lockedPackages = setOf("com.instagram.android"), goalMinutes = 1))
    private val device = FakeDevice()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        clock = FakeClock(LocalDateTime(2026, 11, 28, 12, 0).toInstant(berlin))
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(args: SavedStateHandle = SavedStateHandle()): ReaderViewModel {
        val elapsed = ElapsedTimeSource { testScheduler.currentTime }
        val lock = LockStateHolder(settings, progress, device, clock, backgroundScope)
        return ReaderViewModel(args, FakeBible(), progress, settings, device, lock, clock, elapsed).also {
            backgroundScope.launch { it.state.collect {} }
            runCurrent()
        }
    }

    /** Wanduhr und monotone Zeit laufen im Test gemeinsam. */
    private fun TestScope.read(seconds: Int) {
        repeat(seconds) {
            clock.instant += 1.seconds
            advanceTimeBy(1_000)
            runCurrent()
        }
    }

    @Test
    fun R05_timerCountsOnlyWhileResumed() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onResume()
        read(10)
        vm.onPause()
        advanceUntilIdle()
        assertThat(progress.dayMap.value.getValue(nov28).readSeconds).isEqualTo(10)
        // Im Hintergrund läuft nichts weiter.
        read(30)
        assertThat(progress.dayMap.value.getValue(nov28).readSeconds).isEqualTo(10)
        vm.onResume()
        read(5)
        vm.onPause()
        advanceUntilIdle()
        assertThat(progress.dayMap.value.getValue(nov28).readSeconds).isEqualTo(15)
    }

    @Test
    fun R06a_readingIsPersistedEveryFiveSeconds() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onResume()
        read(4)
        assertThat(progress.dayMap.value[nov28]?.readSeconds ?: 0).isEqualTo(0)
        assertThat(vm.state.value.readSeconds).isEqualTo(4) // Anzeige läuft live
        read(1)
        assertThat(progress.dayMap.value.getValue(nov28).readSeconds).isEqualTo(5)
        vm.onPause()
        advanceUntilIdle()
    }

    @Test
    fun goalOfOneMinuteShowsBannerAndEmitsEventAfterSixtySeconds() = runTest(dispatcher) {
        val vm = viewModel()
        val event = backgroundScope.launch { assertThat(vm.eventFlow.first()).isEqualTo(ReaderEvent.GoalReached) }
        vm.onResume()
        read(59)
        assertThat(vm.state.value.done).isFalse()
        read(1)
        assertThat(vm.state.value.done).isTrue()
        assertThat(vm.state.value.showBanner).isTrue()
        assertThat(progress.dayMap.value.getValue(nov28).isCompleted).isTrue()
        runCurrent() // nicht advanceUntilIdle: der Sekunden-Takt läuft, solange die Sitzung offen ist
        assertThat(event.isCompleted).isTrue()
        vm.dismissBanner()
        runCurrent()
        assertThat(vm.state.value.showBanner).isFalse()
        vm.onPause()
        advanceUntilIdle()
    }

    @Test
    fun R06_sessionAcrossMidnightCountsForStartDay() = runTest(dispatcher) {
        clock.instant = LocalDateTime(2026, 11, 28, 23, 59, 50).toInstant(berlin)
        val vm = viewModel()
        vm.onResume()
        read(20) // bis 00:00:10
        vm.onPause()
        advanceUntilIdle()
        assertThat(progress.dayMap.value.getValue(nov28).readSeconds).isEqualTo(20)
        assertThat(progress.dayMap.value[LocalDate(2026, 11, 29)]).isNull()
    }

    @Test
    fun R24_R25_chapterEndMovesAcrossBooksAndWraps() = runTest(dispatcher) {
        val vm = viewModel()
        progress.positionFlow.value = ReadingPosition(bookId = 1, chapter = 2, verse = 3)
        vm.nextChapter()
        advanceUntilIdle()
        assertThat(progress.positionFlow.value).isEqualTo(ReadingPosition(2, 1, 1))
        progress.positionFlow.value = ReadingPosition(bookId = 3, chapter = 2)
        vm.nextChapter()
        advanceUntilIdle()
        assertThat(progress.positionFlow.value).isEqualTo(ReadingPosition(1, 1, 1, completedBibleRounds = 1))
    }

    @Test
    fun R23_R26_visibleVerseAndChooserUpdatePosition() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onVisibleVerse(3)
        advanceUntilIdle()
        assertThat(progress.positionFlow.value).isEqualTo(ReadingPosition(1, 1, 3))
        vm.chooseChapter(bookId = 2, chapter = 2)
        advanceUntilIdle()
        assertThat(progress.positionFlow.value).isEqualTo(ReadingPosition(2, 2, 1))
        assertThat(vm.state.value.content?.book?.name).isEqualTo("2. Mose")
        assertThat(vm.state.value.content?.next?.first?.name).isEqualTo("Offenbarung")
    }

    @Test
    fun backToAppOnlyForLockedPackageWithShortenedLabel() = runTest(dispatcher) {
        val locked = viewModel(
            SavedStateHandle(
                mapOf(
                    ReaderViewModel.ARG_PACKAGE to "com.instagram.android",
                    ReaderViewModel.ARG_LABEL to "x".repeat(200),
                ),
            ),
        )
        assertThat(locked.state.value.backToApp?.packageName).isEqualTo("com.instagram.android")
        assertThat(locked.state.value.backToApp?.label).hasLength(ReaderViewModel.MAX_LABEL_LENGTH)

        // Fremde Apps können MainActivity mit beliebigen Extras starten: kein Rücksprung zu nicht gesperrten Apps.
        val foreign = viewModel(
            SavedStateHandle(
                mapOf(ReaderViewModel.ARG_PACKAGE to "com.example.phishing", ReaderViewModel.ARG_LABEL to "Bank"),
            ),
        )
        assertThat(foreign.state.value.backToApp).isNull()
    }

    @Test
    fun R30_R31_afterTheLimitTheTimerStartsAgainAndUnlocks() = runTest(dispatcher) {
        settings.flow.value = settings.flow.value.copy(limitMinutes = 15)
        val vm = viewModel()
        vm.onResume()
        read(120) // doppelt so viel wie das Ziel: zählt nicht voraus
        assertThat(vm.state.value.freeMinutes).isEqualTo(15)
        vm.dismissBanner()
        device.reportAppUse(nov28, 900)
        runCurrent()
        assertThat(vm.state.value.done).isFalse()
        assertThat(vm.state.value.remainingSeconds).isEqualTo(60)
        assertThat(vm.state.value.showBanner).isFalse()
        read(30)
        assertThat(vm.state.value.remainingSeconds).isEqualTo(30)
        read(30)
        assertThat(vm.state.value.done).isTrue()
        assertThat(vm.state.value.showBanner).isTrue() // neue Runde, neuer Banner
        assertThat(vm.state.value.freeMinutes).isEqualTo(15)
        assertThat(device.flow.value.limitUsage?.extraRounds).isEqualTo(1)
        vm.onPause()
        advanceUntilIdle()
    }
}
