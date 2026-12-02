/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data.db

import androidx.room.ConstructedBy
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

// Nutzerdaten (docs/03-datenmodell.md, Room `app.db`, Version 1). Kein fallbackToDestructiveMigration.

@Entity(tableName = "day_record")
internal data class DayRecordEntity(
    @PrimaryKey val date: String,
    val goalSeconds: Int,
    val readSeconds: Int,
    val completedAtEpochMs: Long?,
)

@Entity(tableName = "reading_position")
internal data class ReadingPositionEntity(
    @PrimaryKey val id: Int = SINGLE_ROW,
    val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val completedBibleRounds: Int,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "stats")
internal data class StatsEntity(@PrimaryKey val id: Int = SINGLE_ROW, val bestStreak: Int)

internal const val SINGLE_ROW = 0

@Dao
internal interface ProgressDao {
    @Query("SELECT * FROM day_record ORDER BY date")
    fun days(): Flow<List<DayRecordEntity>>

    @Query("SELECT * FROM day_record ORDER BY date")
    suspend fun allDays(): List<DayRecordEntity>

    @Query("SELECT * FROM day_record WHERE date = :date")
    fun dayFlow(date: String): Flow<DayRecordEntity?>

    @Query("SELECT * FROM day_record WHERE date = :date")
    suspend fun day(date: String): DayRecordEntity?

    @Upsert
    suspend fun upsertDay(day: DayRecordEntity)

    @Upsert
    suspend fun upsertDays(days: List<DayRecordEntity>)

    @Query("SELECT * FROM reading_position WHERE id = 0")
    fun position(): Flow<ReadingPositionEntity?>

    @Upsert
    suspend fun upsertPosition(position: ReadingPositionEntity)

    @Query("SELECT bestStreak FROM stats WHERE id = 0")
    fun bestStreak(): Flow<Int?>

    @Query("SELECT bestStreak FROM stats WHERE id = 0")
    suspend fun currentBestStreak(): Int?

    @Upsert
    suspend fun upsertStats(stats: StatsEntity)
}

@Database(
    entities = [DayRecordEntity::class, ReadingPositionEntity::class, StatsEntity::class],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(AppDatabaseConstructor::class)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao
}

/** Von Room (KSP) je Plattform erzeugt; nötig für die Nicht-Android-Ziele (Room KMP). */
@Suppress("KotlinNoActualForExpect")
internal expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
