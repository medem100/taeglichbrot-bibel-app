/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.shared.ios

import dev.soltau.taeglichbrot.core.bible.BibleRepository
import dev.soltau.taeglichbrot.core.data.DeviceStateRepository
import dev.soltau.taeglichbrot.core.data.LockStateHolder
import dev.soltau.taeglichbrot.core.data.ProgressRepository
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.domain.DayRules
import dev.soltau.taeglichbrot.core.domain.ReadingRules
import dev.soltau.taeglichbrot.core.domain.ReadingSession
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.ElapsedTimeSource
import dev.soltau.taeglichbrot.core.model.Testament
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Ein Vers für die Anzeige. */
public data class VerseItem(val number: Int, val text: String)

/** Ein Buch für die Kapitelwahl. */
public data class BookItem(val id: Int, val name: String, val chapterCount: Int, val oldTestament: Boolean)

/** Zustand der Lese-Ansicht (F05) in Swift-freundlichen Typen. */
public data class ReaderSnapshot(
    val bookId: Int,
    val bookName: String,
    val chapter: Int,
    val verses: List<VerseItem>,
    /** Vers, zu dem beim Öffnen gescrollt wird (R23). */
    val initialVerse: Int,
    /** »1. Mose 4« für den Button am Kapitelende (R24). */
    val nextBookName: String,
    val nextChapter: Int,
    val goalSeconds: Int,
    val readSeconds: Int,
    val done: Boolean,
    val showBanner: Boolean,
    /** Schriftgröße der Lese-Ansicht, 0 (klein) bis 3 (sehr groß). */
    val fontStep: Int,
) {
    val remainingSeconds: Int get() = (goalSeconds - readSeconds).coerceAtLeast(0)

    /** Aufgerundete Minuten für »Noch 3 Minuten lesen«. */
    val remainingMinutes: Int get() = (remainingSeconds + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE

    val progress: Double get() = if (goalSeconds == 0) 1.0 else (readSeconds.toDouble() / goalSeconds).coerceAtMost(1.0)

    private companion object {
        const val SECONDS_PER_MINUTE = 60
    }
}

/**
 * Logik der Lese-Ansicht für iOS (F05), nachgebaut nach dem Android-`ReaderViewModel`. Swift meldet nur, ob die
 * Ansicht aktiv ist (`scenePhase == .active`, R05) und welcher Vers oben sichtbar ist (R23).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("LongParameterList") // Handgeschriebener Graph statt DI (D59): alle Abhängigkeiten im Konstruktor.
public class ReaderPresenter internal constructor(
    private val scope: CoroutineScope,
    private val bible: BibleRepository,
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val device: DeviceStateRepository,
    private val lockState: LockStateHolder,
    private val clock: AppClock,
    private val elapsed: ElapsedTimeSource,
) {
    private val sessionMutex = Mutex()
    private var session: ReadingSession? = null
    private var lastPersistMs: Long = 0
    private var ticker: Job? = null
    private var lastVisibleVerse: Int? = null
    private var lastPositionSaveMs: Long? = null
    private val unsavedSeconds = MutableStateFlow(0)

    /** Wird aufgerufen, sobald das Tagesziel in dieser Sitzung erreicht ist (leichte Haptik, F05). */
    public var onGoalReached: (() -> Unit)? = null

    private val chapter = progress.position
        .distinctUntilChangedBy { it.chapterRef }
        .mapLatest { position ->
            val ref = position.chapterRef
            val next = bible.nextChapter(ref)
            Triple(position, bible.chapter(ref), bible.book(ref.bookId) to (bible.book(next.bookId) to next.chapter))
        }

    /** Alle Werte für die Ansicht. Mit `IosGraph.watch` beobachten. */
    public val snapshots: Flow<ReaderSnapshot> = combine(
        chapter,
        lockState.currentDay.flatMapLatest { progress.day(it) },
        combine(settings.settings, device.state, lockState.currentDay, ::Triple),
        unsavedSeconds,
    ) { (pos, verses, books), record, (s, d, day), live ->
        val base = DayRules.recordFor(day, record?.takeIf { it.date == day }, s.goalMinutes)
        val read = base.readSeconds + live
        val done = base.isCompleted || read >= base.goalSeconds
        val (book, next) = books
        ReaderSnapshot(
            bookId = book.id,
            bookName = book.name,
            chapter = pos.chapter,
            verses = verses.map { VerseItem(it.ref.verse, it.text) },
            initialVerse = pos.verse,
            nextBookName = next.first.name,
            nextChapter = next.second,
            goalSeconds = base.goalSeconds,
            readSeconds = read,
            done = done,
            showBanner = done && d.doneBannerDismissedOn != day,
            fontStep = s.fontStep,
        )
    }

    /** Alle 66 Bücher für die Kapitelwahl (R26). */
    public suspend fun books(): List<BookItem> = bible.books().map {
        BookItem(it.id, it.name, it.chapterCount, it.testament == Testament.Old)
    }

    /** R05/R06: Sitzung beginnt, sobald die Ansicht aktiv ist. Die Sekunden zählen für den Starttag. */
    public fun onActive() {
        if (session != null) return
        lockState.refreshDate()
        val now = elapsed.elapsedRealtimeMs()
        session = ReadingSession(day = lockState.currentDay.value, startElapsedMs = now)
        lastPersistMs = now
        ticker = scope.launch {
            while (true) {
                delay(TICK_MS)
                tick()
            }
        }
    }

    /** R05/R06a: Inaktiv, Hintergrund oder gesperrtes Display beenden die Sitzung sofort; der Rest wird gespeichert. */
    public fun onInactive() {
        ticker?.cancel()
        ticker = null
        scope.launch {
            withContext(NonCancellable) {
                persist(elapsed.elapsedRealtimeMs())
                sessionMutex.withLock { session = null }
                savePosition(force = true)
            }
        }
    }

    /** R23: Oberster sichtbarer Vers, höchstens einmal pro Sekunde gespeichert. */
    public fun onVisibleVerse(verse: Int) {
        lastVisibleVerse = verse
        scope.launch { savePosition(force = false) }
    }

    /** R24/R25: Button am Kapitelende. */
    public fun nextChapter() {
        scope.launch {
            val current = progress.position.first()
            lastVisibleVerse = null
            progress.savePosition(ReadingRules.nextChapter(current, bible.books().map { it.chapterCount }), clock.now())
        }
    }

    /** R26: Kapitelwahl setzt die Leseposition. */
    public fun chooseChapter(bookId: Int, chapter: Int) {
        scope.launch {
            val current = progress.position.first()
            lastVisibleVerse = null
            progress.savePosition(ReadingRules.changeStart(current, bookId, chapter), clock.now())
        }
    }

    /** Der »Geschafft«-Banner kommt an diesem Tag nicht wieder. */
    public fun dismissBanner() {
        val round = lockState.state.value?.limit?.extraRounds ?: 0
        scope.launch { device.dismissDoneBanner(lockState.currentDay.value, round) }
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
        val after = progress.addReading(current.day, seconds, clock.now(), goal)
        session = current.persisted(nowElapsedMs)
        unsavedSeconds.value = 0
        if (!before && after.isCompleted) onGoalReached?.invoke()
    }

    private suspend fun savePosition(force: Boolean) {
        val verse = lastVisibleVerse ?: return
        val current = progress.position.first()
        val now = elapsed.elapsedRealtimeMs()
        val due = force || ReadingRules.shouldSavePosition(lastPositionSaveMs, now)
        if (due && current.verse != verse) {
            lastPositionSaveMs = now
            progress.savePosition(ReadingRules.scrolledTo(current, verse), clock.now())
        }
    }

    private companion object {
        const val TICK_MS = 1_000L
    }
}
