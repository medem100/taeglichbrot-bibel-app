/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.soltau.taeglichbrot.core.bible.BibleRepository
import dev.soltau.taeglichbrot.core.data.AccessibilityStatus
import dev.soltau.taeglichbrot.core.data.DeviceStateRepository
import dev.soltau.taeglichbrot.core.data.ProgressRepository
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.data.SystemRestrictions
import dev.soltau.taeglichbrot.core.domain.DayRules
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.Book
import dev.soltau.taeglichbrot.core.model.GoalMinutes
import dev.soltau.taeglichbrot.core.model.ReadingPosition
import dev.soltau.taeglichbrot.core.model.VerseRef
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Die sechs Screens aus F01. Die Nummer wird als `onboarding_step` gespeichert (D43). */
internal enum class OnboardingStep {
    Welcome,
    Apps,
    Goal,
    Start,
    Lock,
    Done,
    ;

    val number: Int get() = ordinal + 1

    /** »Schritt 1 von 4« … »Schritt 4 von 4« nur auf den Schritten 2–5. */
    val counter: Int? get() = if (this in Apps..Lock) number - 1 else null

    companion object {
        const val COUNTED_STEPS: Int = 4

        fun of(number: Int): OnboardingStep = entries.firstOrNull { it.number == number } ?: Welcome
    }
}

/** Startpunkt aus Schritt 4: [custom] = »Selbst wählen«. */
internal data class StartPoint(val bookId: Int = 1, val chapter: Int = 1, val custom: Boolean = false)

internal data class OnboardingUiState(
    val loaded: Boolean = false,
    val step: OnboardingStep = OnboardingStep.Welcome,
    /** Richtung des letzten Wechsels für Shared Axis X. */
    val forward: Boolean = true,
    val goalMinutes: Int = GoalMinutes.DEFAULT,
    val start: StartPoint = StartPoint(),
    val books: List<Book> = emptyList(),
    /** Mt 4,4 für den Willkommens-Screen. */
    val welcomeVerse: String = "",
) {
    fun bookName(id: Int): String = books.firstOrNull { it.id == id }?.name.orEmpty()
}

@HiltViewModel
internal class OnboardingViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val device: DeviceStateRepository,
    private val progress: ProgressRepository,
    private val bible: BibleRepository,
    accessibility: AccessibilityStatus,
    restrictions: SystemRestrictions,
    private val clock: AppClock,
) : ViewModel() {
    private val mutable = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = mutable.asStateFlow()

    val setup = ServiceSetup(viewModelScope, device, accessibility, restrictions, clock)

    init {
        viewModelScope.launch {
            val books = bible.books()
            val verse = bible.verse(WELCOME_VERSE)?.text.orEmpty()
            val position = progress.position.first()
            val step = OnboardingStep.of(device.state.first().onboardingStep)
            mutable.value = OnboardingUiState(
                loaded = true,
                step = step,
                goalMinutes = settings.settings.first().goalMinutes,
                start = if (position == ReadingPosition.START) {
                    StartPoint()
                } else {
                    StartPoint(position.bookId, position.chapter, custom = true)
                },
                books = books,
                welcomeVerse = verse,
            )
        }
        // F01: Nach Aktivierung in der Systemeinstellung geht Schritt 5 von selbst weiter.
        viewModelScope.launch {
            setup.serviceEnabled.collect { enabled ->
                if (enabled && mutable.value.step == OnboardingStep.Lock) goTo(OnboardingStep.Done)
            }
        }
    }

    fun next() {
        val current = mutable.value.step
        if (current == OnboardingStep.Start) saveStart()
        if (current == OnboardingStep.Done) return
        val target = OnboardingStep.of(current.number + 1)
        // Ist die Bedienungshilfe schon an, braucht Schritt 5 weder Hinweis noch Systemeinstellung.
        goTo(if (target == OnboardingStep.Lock && setup.serviceEnabled.value) OnboardingStep.Done else target)
    }

    fun back() {
        val current = mutable.value.step
        if (current.number > 1) goTo(OnboardingStep.of(current.number - 1))
    }

    /** R01/R01a: Die neue Lesezeit gilt heute, solange heute nichts gelesen wurde. */
    fun setGoal(minutes: Int) {
        mutable.update { it.copy(goalMinutes = minutes) }
        viewModelScope.launch {
            settings.setGoalMinutes(minutes)
            progress.changeGoal(DayRules.today(clock), minutes)
        }
    }

    /** `StartPoint()` = »Am Anfang«, sonst »Selbst wählen« mit Buch und Kapitel. */
    fun chooseStart(start: StartPoint) {
        mutable.update { it.copy(start = start) }
    }

    /** »Zur Startseite«: `onboarding_done = true`, danach erscheint das Onboarding nie wieder. */
    fun finish(onFinished: () -> Unit) {
        viewModelScope.launch {
            settings.setOnboardingDone(true)
            onFinished()
        }
    }

    fun onResume() {
        setup.onResume()
        if (setup.serviceEnabled.value && mutable.value.step == OnboardingStep.Lock) goTo(OnboardingStep.Done)
    }

    private fun goTo(step: OnboardingStep) {
        val forward = step.number > mutable.value.step.number
        mutable.update { it.copy(step = step, forward = forward) }
        viewModelScope.launch { device.setOnboardingStep(step.number) }
    }

    private fun saveStart() {
        val start = mutable.value.start
        viewModelScope.launch {
            val current = progress.position.first()
            progress.savePosition(
                ReadingPosition(start.bookId, start.chapter, completedBibleRounds = current.completedBibleRounds),
                clock.now(),
            )
        }
    }

    private companion object {
        /** Matthäus 4,4 (F01, Willkommen). */
        val WELCOME_VERSE = VerseRef(40, 4, 4)
    }
}
