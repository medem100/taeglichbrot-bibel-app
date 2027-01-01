/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.soltau.taeglichbrot.core.bible.BibleRepository
import dev.soltau.taeglichbrot.core.data.DeviceStateRepository
import dev.soltau.taeglichbrot.core.data.LockStateHolder
import dev.soltau.taeglichbrot.core.data.ProgressRepository
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.domain.DayRules
import dev.soltau.taeglichbrot.core.domain.ReadingRules
import dev.soltau.taeglichbrot.core.domain.ReadingSession
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.Book
import dev.soltau.taeglichbrot.core.model.ChapterRef
import dev.soltau.taeglichbrot.core.model.ElapsedTimeSource
import dev.soltau.taeglichbrot.core.model.ReadingPosition
import dev.soltau.taeglichbrot.core.model.Verse
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Ein geladenes Kapitel. [initialVerse] ist der Vers, zu dem beim Öffnen gescrollt wird (R23). */
internal data class ChapterContent(
    val book: Book,
    val chapter: Int,
    val verses: List<Verse>,
    val initialVerse: Int,
    val next: Pair<Book, Int>,
)

/** Zustand der Lese-Ansicht (F05). */
internal data class ReaderUiState(
    val content: ChapterContent? = null,
    val goalSeconds: Int = 0,
    val readSeconds: Int = 0,
    val done: Boolean = false,
    val showBanner: Boolean = false,
    val backToApp: BackToApp? = null,
    val books: List<Book> = emptyList(),
    /** Tageslimit an (F11): Minuten, die die Apps jetzt frei sind; `null` = frei bis Mitternacht. */
    val freeMinutes: Int? = null,
) {
    val remainingSeconds: Int get() = (goalSeconds - readSeconds).coerceAtLeast(0)
    val progress: Float get() = if (goalSeconds == 0) 1f else (readSeconds.toFloat() / goalSeconds).coerceAtMost(1f)
}

/** D30: Wurde die Ansicht vom Sperrbildschirm geöffnet, führt der Banner zurück zur gesperrten App. */
internal data class BackToApp(val packageName: String, val label: String)

/** Einmalige Ereignisse an die Oberfläche. */
internal sealed interface ReaderEvent {
    /** Das Tagesziel ist gerade erreicht: leichte Haptik (F05). */
    data object GoalReached : ReaderEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class ReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val bible: BibleRepository,
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val device: DeviceStateRepository,
    private val lockState: LockStateHolder,
    private val clock: AppClock,
    private val elapsed: ElapsedTimeSource,
) : ViewModel() {
    /**
     * Herkunft aus dem Intent. Die `MainActivity` ist exportiert, die Werte können also von jeder App kommen
     * (docs/12-sicherheit.md): Sie gelten nur für eine App, die die Person selbst gesperrt hat, und das Label wird
     * gekürzt.
     */
    private val requestedBackToApp: BackToApp? = savedStateHandle.get<String>(ARG_PACKAGE)?.let { pkg ->
        val label = savedStateHandle.get<String>(ARG_LABEL)?.trim()?.take(MAX_LABEL_LENGTH)
        BackToApp(pkg, label?.takeIf { it.isNotEmpty() } ?: pkg)
    }

    private val sessionMutex = Mutex()
    private var session: ReadingSession? = null
    private var lastPersistMs: Long = 0
    private var ticker: Job? = null
    private var lastVisibleVerse: Int? = null
    private var lastPositionSaveMs: Long? = null

    /** Sekunden der laufenden Sitzung, die noch nicht gespeichert sind (für die Live-Anzeige). */
    private val unsavedSeconds = MutableStateFlow(0)

    private val events = Channel<ReaderEvent>(Channel.BUFFERED)
    val eventFlow: Flow<ReaderEvent> = events.receiveAsFlow()

    private val position: StateFlow<ReadingPosition?> =
        progress.position.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val content: Flow<ChapterContent> = progress.position
        .distinctUntilChangedBy { it.chapterRef }
        .mapLatest { loadChapter(it) }

    private val today = lockState.currentDay
    private val todayRecord = today.flatMapLatest { progress.day(it) }

    val state: StateFlow<ReaderUiState> = combine(
        content,
        todayRecord,
        combine(settings.settings, device.state, today, ::Triple),
        unsavedSeconds,
        lockState.state,
    ) { chapter, record, (s, d, day), live, lock ->
        val base = DayRules.recordFor(day, record?.takeIf { it.date == day }, s.goalMinutes)
        val limit = lock?.limit?.takeIf { lock.today == day }
        // R30/R31: Nach dem Limit beginnt der Timer der nächsten Runde wieder bei null.
        val round = limit?.readSecondsLeft
        val read = (if (round == null) base.readSeconds else base.goalSeconds - round) + live
        val done = (round == null && base.isCompleted) || read >= base.goalSeconds
        val dismissed = d.doneBannerDismissedOn == day && d.doneBannerDismissedRound == (limit?.extraRounds ?: 0)
        ReaderUiState(
            content = chapter,
            goalSeconds = base.goalSeconds,
            readSeconds = read,
            done = done,
            showBanner = done && !dismissed && limit?.isExhausted != true,
            backToApp = requestedBackToApp?.takeIf { it.packageName in s.lockedPackages },
            books = bible.books(),
            freeMinutes = limit?.let { (it.secondsLeft + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ReaderUiState())

    private suspend fun loadChapter(position: ReadingPosition): ChapterContent {
        val ref = position.chapterRef
        val next = bible.nextChapter(ref)
        return ChapterContent(
            book = bible.book(ref.bookId),
            chapter = ref.chapter,
            verses = bible.chapter(ref),
            initialVerse = position.verse,
            next = bible.book(next.bookId) to next.chapter,
        )
    }

    /** R05/R06: Sitzung beginnt bei `RESUMED`. Die Sekunden zählen für den Tag, an dem sie beginnt. */
    fun onResume() {
        if (session != null) return
        lockState.refreshDate()
        val now = elapsed.elapsedRealtimeMs()
        session = ReadingSession(day = today.value, startElapsedMs = now)
        lastPersistMs = now
        ticker = viewModelScope.launch {
            while (true) {
                delay(TICK_MS)
                tick()
            }
        }
    }

    /** R05: Pause, Hintergrund oder Bildschirm aus beenden die Sitzung sofort; der Rest wird gespeichert (R06a). */
    fun onPause() {
        ticker?.cancel()
        ticker = null
        viewModelScope.launch {
            withContext(NonCancellable) {
                persist(elapsed.elapsedRealtimeMs())
                sessionMutex.withLock { session = null }
                savePosition(force = true)
            }
        }
    }

    private suspend fun tick() {
        val now = elapsed.elapsedRealtimeMs()
        val current = session ?: return
        unsavedSeconds.value = current.unsavedSeconds(now)
        if (ReadingRules.shouldPersist(lastPersistMs, now)) persist(now)
    }

    private suspend fun persist(nowElapsedMs: Long) = sessionMutex.withLock {
        val current = session ?: return@withLock
        val seconds = current.unsavedSeconds(nowElapsedMs)
        lastPersistMs = nowElapsedMs
        if (seconds <= 0) return@withLock
        val goal = settings.settings.first().goalMinutes
        val before = progress.day(current.day).first()?.isCompleted == true
        val round = lockState.state.value?.takeIf { it.today == current.day }?.limit?.readSecondsLeft
        val after = progress.addReading(current.day, seconds, clock.now(), goal)
        session = current.persisted(nowElapsedMs)
        unsavedSeconds.value = 0
        val roundDone = round != null && seconds >= round
        if ((!before && after.isCompleted) || roundDone) events.send(ReaderEvent.GoalReached)
    }

    /** R23: Oberster sichtbarer Vers, höchstens einmal pro Sekunde gespeichert. */
    fun onVisibleVerse(verse: Int) {
        lastVisibleVerse = verse
        viewModelScope.launch { savePosition(force = false) }
    }

    private suspend fun savePosition(force: Boolean) {
        val verse = lastVisibleVerse
        val current = position.value
        val now = elapsed.elapsedRealtimeMs()
        val due = force || ReadingRules.shouldSavePosition(lastPositionSaveMs, now)
        val changed = verse != null && current != null && current.verse != verse
        if (due && changed) {
            lastPositionSaveMs = now
            progress.savePosition(ReadingRules.scrolledTo(checkNotNull(current), checkNotNull(verse)), clock.now())
        }
    }

    /** R24/R25: Button am Kapitelende. */
    fun nextChapter() {
        viewModelScope.launch {
            val current = position.value ?: return@launch
            val counts = bible.books().map { it.chapterCount }
            lastVisibleVerse = null
            progress.savePosition(ReadingRules.nextChapter(current, counts), clock.now())
        }
    }

    /** R26: Kapitelwahl setzt die Leseposition. */
    fun chooseChapter(bookId: Int, chapter: Int) {
        viewModelScope.launch {
            val current = position.value ?: ReadingPosition.START
            lastVisibleVerse = null
            progress.savePosition(ReadingRules.changeStart(current, bookId, chapter), clock.now())
        }
    }

    /** Der Banner kommt an diesem Tag nicht wieder. */
    fun dismissBanner() {
        viewModelScope.launch { device.dismissDoneBanner(today.value, lockState.state.value?.limit?.extraRounds ?: 0) }
    }

    override fun onCleared() {
        ticker?.cancel()
    }

    /** Für Tests und Previews: das aktuelle Kapitel. */
    val currentChapter: ChapterRef? get() = position.value?.chapterRef

    companion object {
        const val ARG_PACKAGE = "fromPackage"
        const val ARG_LABEL = "fromLabel"
        const val MAX_LABEL_LENGTH = 50
        private const val SECONDS_PER_MINUTE = 60
        private const val TICK_MS = 1_000L
        private const val STOP_TIMEOUT_MS = 5_000L
    }
}
