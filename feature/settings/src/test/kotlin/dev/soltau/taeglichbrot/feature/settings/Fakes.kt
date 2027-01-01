/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.settings

import android.net.Uri
import dev.soltau.taeglichbrot.core.bible.BibleRepository
import dev.soltau.taeglichbrot.core.data.DeviceStateRepository
import dev.soltau.taeglichbrot.core.data.ProgressRepository
import dev.soltau.taeglichbrot.core.data.SettingsRepository
import dev.soltau.taeglichbrot.core.data.SystemRestrictions
import dev.soltau.taeglichbrot.core.domain.DayRules
import dev.soltau.taeglichbrot.core.domain.GoalChange
import dev.soltau.taeglichbrot.core.domain.LimitRules
import dev.soltau.taeglichbrot.core.domain.StreakRules
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.AppTheme
import dev.soltau.taeglichbrot.core.model.Book
import dev.soltau.taeglichbrot.core.model.ChapterRef
import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.DeviceState
import dev.soltau.taeglichbrot.core.model.LimitMode
import dev.soltau.taeglichbrot.core.model.LimitUsage
import dev.soltau.taeglichbrot.core.model.ReadingPosition
import dev.soltau.taeglichbrot.core.model.Settings
import dev.soltau.taeglichbrot.core.model.StreakState
import dev.soltau.taeglichbrot.core.model.Testament
import dev.soltau.taeglichbrot.core.model.Verse
import dev.soltau.taeglichbrot.core.model.VerseRef
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

internal class FakeClock(var instant: Instant, private val zone: TimeZone = TimeZone.of("Europe/Berlin")) : AppClock {
    override fun now(): Instant = instant

    override fun timeZone(): TimeZone = zone
}

/** Drei Bücher mit je zwei Kapiteln und drei Versen. */
internal class FakeBible : BibleRepository {
    private val books = listOf(
        Book(1, "1. Mose", "1Mo", Testament.Old, 2),
        Book(2, "2. Mose", "2Mo", Testament.Old, 2),
        Book(3, "Offenbarung", "Offb", Testament.New, 2),
        Book(43, "Johannes", "Joh", Testament.New, 21),
    )

    override suspend fun books(): List<Book> = books

    override suspend fun book(id: Int): Book = books.first { it.id == id }

    override suspend fun chapter(ref: ChapterRef): List<Verse> =
        (1..3).map { Verse(VerseRef(ref.bookId, ref.chapter, it), "Vers $it") }

    override suspend fun verse(ref: VerseRef): Verse =
        Verse(ref, if (ref.bookId == JOHN) JOHN_3_16 else "Vers ${ref.verse}")

    override suspend fun nextChapter(ref: ChapterRef): ChapterRef = when {
        ref.chapter < 2 -> ChapterRef(ref.bookId, 2)
        ref.bookId < 3 -> ChapterRef(ref.bookId + 1, 1)
        else -> ChapterRef(1, 1)
    }

    override suspend fun previousChapter(ref: ChapterRef): ChapterRef = ref

    override suspend fun verseOfTheDay(epochDay: Long): Verse = verse(VerseRef(1, 1, 1))
}

internal class FakeSettings(initial: Settings = Settings()) : SettingsRepository {
    val flow = MutableStateFlow(initial)
    override val settings: Flow<Settings> = flow

    override suspend fun setOnboardingDone(done: Boolean) = flow.update { it.copy(onboardingDone = done) }

    override suspend fun setLockEnabled(enabled: Boolean) = flow.update { it.copy(lockEnabled = enabled) }

    override suspend fun setLockedPackages(packages: Set<String>) = flow.update { it.copy(lockedPackages = packages) }

    override suspend fun setGoalMinutes(minutes: Int) = flow.update { it.copy(goalMinutes = minutes) }

    override suspend fun setFontStep(step: Int) = flow.update { it.copy(fontStep = step) }

    override suspend fun setTheme(theme: AppTheme) = flow.update { it.copy(theme = theme) }

    override suspend fun setLimitMinutes(minutes: Int) = flow.update { it.copy(limitMinutes = minutes) }

    override suspend fun setLimitMode(mode: LimitMode) = flow.update { it.copy(limitMode = mode) }

    override suspend fun replace(settings: Settings) {
        flow.value = settings
    }
}

internal class FakeDevice : DeviceStateRepository {
    val flow = MutableStateFlow(DeviceState())
    override val state: Flow<DeviceState> = flow

    override suspend fun setDisclosureAccepted(at: Instant) =
        flow.update { it.copy(disclosureAcceptedAt = at, disclosureVersion = DeviceState.DISCLOSURE_WITH_LIMIT) }

    override suspend fun setServiceWasEnabled(enabled: Boolean) = flow.update { it.copy(serviceWasEnabled = enabled) }

    override suspend fun startPause(until: Instant, usedOn: LocalDate) =
        flow.update { it.copy(pauseUntil = until, pauseUsedOn = usedOn) }

    override suspend fun dismissDoneBanner(on: LocalDate, round: Int) =
        flow.update { it.copy(doneBannerDismissedOn = on, doneBannerDismissedRound = round) }

    override suspend fun reportAppUse(day: LocalDate, usedSeconds: Int) =
        updateLimitUsage(day) { it.copy(usedSeconds = maxOf(it.usedSeconds, usedSeconds)) }

    override suspend fun updateLimitUsage(day: LocalDate, transform: (LimitUsage) -> LimitUsage) =
        flow.update { it.copy(limitUsage = transform(LimitRules.usageFor(day, it.limitUsage))) }

    override suspend fun setOnboardingStep(step: Int) = flow.update { it.copy(onboardingStep = step) }
}

internal class FakeProgress : ProgressRepository {
    val dayMap = MutableStateFlow<Map<LocalDate, DayRecord>>(emptyMap())
    val positionFlow = MutableStateFlow(ReadingPosition.START)
    private val best = MutableStateFlow(0)

    override val days: Flow<List<DayRecord>> = dayMap.map { it.values.sortedBy(DayRecord::date) }

    override fun day(date: LocalDate): Flow<DayRecord?> = dayMap.map { it[date] }

    override suspend fun ensureDay(date: LocalDate, goalMinutes: Int): DayRecord =
        dayMap.value[date] ?: DayRules.recordFor(date, null, goalMinutes).also { put(it) }

    override suspend fun addReading(date: LocalDate, seconds: Int, now: Instant, goalMinutes: Int): DayRecord =
        DayRules.addReading(DayRules.recordFor(date, dayMap.value[date], goalMinutes), seconds, now).also { put(it) }

    override suspend fun changeGoal(date: LocalDate, newGoalMinutes: Int): GoalChange =
        DayRules.changeGoal(date, dayMap.value[date], newGoalMinutes).also { put(it.today) }

    override suspend fun streak(today: LocalDate): StreakState =
        StreakRules.compute(DayRules.completedDays(dayMap.value.values, today), today)

    override val bestStreak: Flow<Int> = best

    override val position: Flow<ReadingPosition> = positionFlow

    override suspend fun savePosition(position: ReadingPosition, now: Instant) {
        positionFlow.value = position
    }

    override suspend fun importProgress(
        days: List<DayRecord>,
        position: ReadingPosition?,
        bestStreak: Int,
        now: Instant,
    ) = Unit

    private fun put(record: DayRecord) = dayMap.update { it + (record.date to record) }
}

internal class FakeRestrictions(var advanced: Boolean = false, var restricted: Boolean = false) : SystemRestrictions {
    override fun advancedProtectionEnabled(): Boolean = advanced

    override fun restrictedSettingsPossible(): Boolean = restricted
}

/** Dateien im Speicher statt Storage Access Framework. `null` in [files]: Datei nicht lesbar. */
internal class FakeBackupDocuments(var failWrite: Boolean = false) : BackupDocuments {
    val files = mutableMapOf<Uri, String?>()
    var lastMaxChars: Int? = null

    override suspend fun write(uri: Uri, text: String) {
        check(!failWrite) { "Schreiben fehlgeschlagen" }
        files[uri] = text
    }

    override suspend fun read(uri: Uri, maxChars: Int): String? {
        lastMaxChars = maxChars
        return files[uri]
    }
}

internal const val JOHN = 43
internal const val JOHN_3_16 = "Also hat Gott die Welt geliebt, dass er seinen eingeborenen Sohn gab."
