/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import com.google.common.truth.Truth.assertThat
import dev.soltau.taeglichbrot.core.model.AppTheme
import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.LimitMode
import dev.soltau.taeglichbrot.core.model.ReadingPosition
import dev.soltau.taeglichbrot.core.model.Settings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** F09: Export-Format und Import-Regeln aus docs/03. */
@RunWith(RobolectricTestRunner::class)
class BackupTest {
    private val db = inMemoryDatabase()
    private val progress = RoomProgressRepository(db)
    private val clock = TestClock(at(2026, 11, 28, 12))
    private val nov26 = LocalDate(2026, 11, 26)
    private val nov27 = LocalDate(2026, 11, 27)

    @After
    fun close() = db.close()

    private fun TestScope.backup(
        installed: Set<String> = setOf("com.instagram.android"),
    ): Pair<BackupRepository, SettingsRepository> {
        val settings = DataStoreSettingsRepository(testDataStore(backgroundScope, "settings"))
        return BackupRepository(settings, progress, { installed }, clock) to settings
    }

    @Test
    fun exportRoundTripKeepsEverything() = runTest {
        val (repository, settings) = backup()
        settings.replace(
            Settings(
                onboardingDone = true,
                lockedPackages = setOf("com.instagram.android"),
                goalMinutes = 10,
                fontStep = 2,
                theme = AppTheme.Dark,
                limitMinutes = 30,
                limitMode = LimitMode.StayLocked,
            ),
        )
        progress.addReading(nov27, 600, at(2026, 11, 27, 7, 41), goalMinutes = 10)
        progress.savePosition(ReadingPosition(43, 3), clock.now())
        val text = repository.export()
        assertThat(text).contains("\"format\": \"dev.soltau.taeglichbrot.backup\"")
        assertThat(text).contains("\"platform\": \"android\"")
        assertThat(text).contains("\"exportedAt\": \"2026-11-28T12:00+01:00\"")
        assertThat(repository.fileName()).isEqualTo("taeglich-brot-backup-2026-11-28.json")

        val data = repository.check(text)
        assertThat(data.lockedPackages).containsExactly("com.instagram.android")
        assertThat(data.goalMinutes).isEqualTo(10)
        assertThat(data.theme).isEqualTo(AppTheme.Dark)
        assertThat(data.limitMinutes).isEqualTo(30)
        assertThat(data.limitMode).isEqualTo(LimitMode.StayLocked)
        assertThat(data.position).isEqualTo(ReadingPosition(43, 3))
        assertThat(data.days.single().completedAt).isEqualTo(at(2026, 11, 27, 7, 41))
    }

    @Test
    fun importWithoutLimitFieldsKeepsTheLimit() = runTest {
        val (repository, settings) = backup()
        settings.replace(Settings(limitMinutes = 60, limitMode = LimitMode.StayLocked))
        val old = """{"format":"dev.soltau.taeglichbrot.backup","version":1,"settings":{"goalMinutes":10}}"""
        repository.import(repository.check(old))
        assertThat(settings.settings.first().limitMinutes).isEqualTo(60)
        assertThat(settings.settings.first().limitMode).isEqualTo(LimitMode.StayLocked)
        val odd = """{"format":"dev.soltau.taeglichbrot.backup","version":1,"settings":{"limitMinutes":7}}"""
        assertThat(repository.check(odd).limitMinutes).isEqualTo(0)
    }

    @Test
    fun importMergesDaysFiltersPackagesAndKeepsMaximumRecord() = runTest {
        val (repository, settings) = backup(installed = setOf("com.instagram.android"))
        settings.replace(Settings(onboardingDone = true))
        progress.addReading(nov27, 400, at(2026, 11, 27, 8), goalMinutes = 5)
        progress.addReading(nov26, 30, at(2026, 11, 26, 8), goalMinutes = 5)
        val data = repository.check(
            """
            {"format":"dev.soltau.taeglichbrot.backup","version":1,"unknown":true,
             "settings":{"lockEnabled":false,"lockedPackages":["com.instagram.android","com.gone.app"],"goalMinutes":25,"fontStep":3,"themeMode":"light"},
             "position":{"bookId":19,"chapter":23,"verse":1,"completedBibleRounds":1},
             "days":[{"date":"2026-11-26","goalSeconds":300,"readSeconds":320,"completedAt":"2026-11-26T09:00:00+01:00"},
                     {"date":"2026-11-27","goalSeconds":300,"readSeconds":100},
                     {"date":"2026-11-30","goalSeconds":300,"readSeconds":300,"completedAt":"2026-11-30T09:00:00+01:00"}],
             "bestStreak":42}
            """.trimIndent(),
        )
        val result = repository.import(data)

        val s = settings.settings.first()
        assertThat(s.onboardingDone).isTrue()
        assertThat(s.lockedPackages).containsExactly("com.instagram.android")
        assertThat(s.lockEnabled).isFalse()
        assertThat(s.goalMinutes).isEqualTo(25)
        assertThat(s.theme).isEqualTo(AppTheme.Light)
        val days = progress.days.first().associateBy(DayRecord::date)
        // Vorhandener geschaffter Tag bleibt geschafft, readSeconds = Maximum.
        assertThat(days.getValue(nov27).readSeconds).isEqualTo(400)
        assertThat(days.getValue(nov27).isCompleted).isTrue()
        assertThat(days.getValue(nov26).readSeconds).isEqualTo(320)
        assertThat(days.getValue(nov26).isCompleted).isTrue()
        // Zukunftstag wird übernommen, zählt aber erst ab seinem Datum (R20).
        assertThat(days).containsKey(LocalDate(2026, 11, 30))
        assertThat(result).isEqualTo(ImportResult(days = 3, streak = 2))
        assertThat(progress.bestStreak.first()).isEqualTo(42)
        assertThat(progress.position.first()).isEqualTo(ReadingPosition(19, 23, 1, 1))
    }

    @Test
    fun missingLockedPackagesLeavesThemUnchanged() = runTest {
        val (repository, settings) = backup()
        settings.replace(Settings(lockedPackages = setOf("com.instagram.android")))
        repository.import(
            repository.check(
                """{"format":"dev.soltau.taeglichbrot.backup","version":1,"platform":"ios","settings":{}}""",
            ),
        )
        assertThat(settings.settings.first().lockedPackages).containsExactly("com.instagram.android")
    }

    @Test
    fun brokenFilesAreRejectedBeforeAnythingChanges() {
        fun error(text: String) = assertThrows(ImportException::class.java) { BackupCodec.decode(text) }.error
        assertThat(error("""{"hello":"world"}""")).isEqualTo(ImportError.Format)
        assertThat(error("not json")).isEqualTo(ImportError.Format)
        assertThat(
            error("""{"format":"dev.soltau.taeglichbrot.backup","version":1,"days":["""),
        ).isEqualTo(ImportError.Broken)
        assertThat(error("""{"format":"dev.soltau.taeglichbrot.backup","version":2}""")).isEqualTo(ImportError.Version)
        // Grenzen (docs/12-sicherheit.md): zu groß, doppelte Tage, unmögliche Sekunden.
        assertThat(error(" ".repeat(BackupCodec.MAX_CHARS + 1))).isEqualTo(ImportError.Broken)
        val day = """{"date":"2026-11-27","goalSeconds":300,"readSeconds":300}"""
        assertThat(
            error("""{"format":"dev.soltau.taeglichbrot.backup","version":1,"days":[$day,$day]}"""),
        ).isEqualTo(ImportError.Broken)
        assertThat(
            error(
                """{"format":"dev.soltau.taeglichbrot.backup","version":1,""" +
                    """"days":[{"date":"2026-11-27","goalSeconds":300,"readSeconds":90000}]}""",
            ),
        ).isEqualTo(ImportError.Broken)
        assertThat(
            error(
                """{"format":"dev.soltau.taeglichbrot.backup","version":1,""" +
                    """"days":[{"date":"28.11.","goalSeconds":300}]}""",
            ),
        ).isEqualTo(ImportError.Broken)
        assertThat(
            error("""{"format":"dev.soltau.taeglichbrot.backup","version":1,"position":{"bookId":99,"chapter":1}}"""),
        ).isEqualTo(ImportError.Broken)
    }
}
