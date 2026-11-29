/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import androidx.room.immediateTransaction
import androidx.room.useWriterConnection
import dev.soltau.taeglichbrot.core.data.db.AppDatabase
import dev.soltau.taeglichbrot.core.data.db.DayRecordEntity
import dev.soltau.taeglichbrot.core.data.db.ReadingPositionEntity
import dev.soltau.taeglichbrot.core.data.db.StatsEntity
import dev.soltau.taeglichbrot.core.domain.DayRules
import dev.soltau.taeglichbrot.core.domain.GoalChange
import dev.soltau.taeglichbrot.core.domain.StreakRules
import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.ReadingPosition
import dev.soltau.taeglichbrot.core.model.StreakState
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

/** Tage, Serie, Rekord und Leseposition (Room `app.db`, docs/03). */
public interface ProgressRepository {
    public val days: Flow<List<DayRecord>>

    public fun day(date: LocalDate): Flow<DayRecord?>

    /** R01: Legt den Tag beim ersten Zugriff mit dem aktuellen Ziel an. */
    public suspend fun ensureDay(date: LocalDate, goalMinutes: Int): DayRecord

    /** R02, R06, R06b: Gelesene Sekunden für [date] (Starttag der Sitzung) addieren. */
    public suspend fun addReading(date: LocalDate, seconds: Int, now: Instant, goalMinutes: Int): DayRecord

    /** R01/R01a: Neue Lesezeit; gilt heute nur, solange heute nichts gelesen wurde. */
    public suspend fun changeGoal(date: LocalDate, newGoalMinutes: Int): GoalChange

    /** R07–R12: Serie für [today]; der Rekord wird dabei mitgeführt und gespeichert. */
    public suspend fun streak(today: LocalDate): StreakState

    public val bestStreak: Flow<Int>

    public val position: Flow<ReadingPosition>

    public suspend fun savePosition(position: ReadingPosition, now: Instant)

    /** Import (F09): Tage zusammenführen, Position und Rekord ersetzen, alles in einer Transaktion. */
    public suspend fun importProgress(days: List<DayRecord>, position: ReadingPosition?, bestStreak: Int, now: Instant)
}

internal class RoomProgressRepository(private val db: AppDatabase) : ProgressRepository {
    private val dao = db.progressDao()

    override val days: Flow<List<DayRecord>> = dao.days().map { list -> list.map { it.toModel() } }

    override fun day(date: LocalDate): Flow<DayRecord?> = dao.dayFlow(date.toString()).map { it?.toModel() }

    override suspend fun ensureDay(date: LocalDate, goalMinutes: Int): DayRecord = db.transaction {
        dao.day(date.toString())?.toModel() ?: DayRules.recordFor(date, null, goalMinutes).also {
            dao.upsertDay(it.toEntity())
        }
    }

    override suspend fun addReading(date: LocalDate, seconds: Int, now: Instant, goalMinutes: Int): DayRecord =
        db.transaction {
            val existing = dao.day(date.toString())?.toModel()
            DayRules.addReading(DayRules.recordFor(date, existing, goalMinutes), seconds, now).also {
                dao.upsertDay(it.toEntity())
            }
        }

    override suspend fun changeGoal(date: LocalDate, newGoalMinutes: Int): GoalChange = db.transaction {
        val change = DayRules.changeGoal(date, dao.day(date.toString())?.toModel(), newGoalMinutes)
        dao.upsertDay(change.today.toEntity())
        change
    }

    override suspend fun streak(today: LocalDate): StreakState = db.transaction {
        val days = dao.allDays().map { it.toModel() }
        val state = StreakRules.compute(DayRules.completedDays(days, today), today)
        val best = StreakRules.bestStreak(dao.currentBestStreak() ?: 0, state.current)
        dao.upsertStats(StatsEntity(bestStreak = best))
        state
    }

    override val bestStreak: Flow<Int> = dao.bestStreak().map { it ?: 0 }

    override val position: Flow<ReadingPosition> = dao.position().map { it?.toModel() ?: ReadingPosition.START }

    override suspend fun savePosition(position: ReadingPosition, now: Instant) {
        dao.upsertPosition(position.toEntity(now))
    }

    override suspend fun importProgress(
        days: List<DayRecord>,
        position: ReadingPosition?,
        bestStreak: Int,
        now: Instant,
    ) = db.transaction {
        val merged = days.map { imported ->
            val existing = dao.day(imported.date.toString())?.toModel()
            if (existing == null) imported else merge(existing, imported)
        }
        dao.upsertDays(merged.map { it.toEntity() })
        if (position != null) dao.upsertPosition(position.toEntity(now))
        dao.upsertStats(StatsEntity(bestStreak = StreakRules.bestStreak(dao.currentBestStreak() ?: 0, bestStreak)))
    }

    /** Import-Regel (docs/03): ein geschaffter Tag bleibt geschafft, `readSeconds` = Maximum. */
    private fun merge(existing: DayRecord, imported: DayRecord): DayRecord = existing.copy(
        readSeconds = maxOf(existing.readSeconds, imported.readSeconds),
        completedAt = existing.completedAt ?: imported.completedAt,
    )
}

private fun DayRecordEntity.toModel() = DayRecord(
    date = LocalDate.parse(date),
    goalSeconds = goalSeconds,
    readSeconds = readSeconds,
    completedAt = completedAtEpochMs?.let(Instant::fromEpochMilliseconds),
)

private fun DayRecord.toEntity() = DayRecordEntity(
    date = date.toString(),
    goalSeconds = goalSeconds,
    readSeconds = readSeconds,
    completedAtEpochMs = completedAt?.toEpochMilliseconds(),
)

private fun ReadingPositionEntity.toModel() = ReadingPosition(bookId, chapter, verse, completedBibleRounds)

private fun ReadingPosition.toEntity(now: Instant) = ReadingPositionEntity(
    bookId = bookId,
    chapter = chapter,
    verse = verse,
    completedBibleRounds = completedBibleRounds,
    updatedAtEpochMs = now.toEpochMilliseconds(),
)

/** Eine Schreib-Transaktion; DAO-Aufrufe im Block laufen auf derselben Verbindung (Room KMP). */
private suspend fun <T> AppDatabase.transaction(block: suspend () -> T): T =
    useWriterConnection { transactor -> transactor.immediateTransaction { block() } }
