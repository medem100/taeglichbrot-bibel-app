/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import dev.soltau.taeglichbrot.core.domain.DayRules
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.AppTheme
import dev.soltau.taeglichbrot.core.model.DayRecord
import dev.soltau.taeglichbrot.core.model.FontStep
import dev.soltau.taeglichbrot.core.model.GoalMinutes
import dev.soltau.taeglichbrot.core.model.LimitMinutes
import dev.soltau.taeglichbrot.core.model.LimitMode
import dev.soltau.taeglichbrot.core.model.ReadingPosition
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.char
import kotlinx.datetime.format.format
import kotlinx.datetime.format.optional
import kotlinx.datetime.format.parse
import kotlinx.datetime.offsetAt
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Warum eine Datei nicht importiert werden kann (F09, docs/06 `import_error_*`). */
public enum class ImportError { Format, Broken, Version, Read }

/** Ergebnis eines Imports: Anzahl Tage in der Datei und Serie danach (»Importiert: 23 Tage, Serie 8.«). */
public data class ImportResult(val days: Int, val streak: Int)

public class ImportException(public val error: ImportError, cause: Throwable? = null) : Exception(error.name, cause)

/** Inhalt einer Sicherung, unabhängig vom JSON (docs/03, Export-Format). */
public data class BackupData(
    val exportedAt: Instant,
    val lockEnabled: Boolean,
    /** `null`: Feld fehlt (z. B. Export von iOS), gesperrte Apps bleiben unverändert. */
    val lockedPackages: Set<String>?,
    val goalMinutes: Int,
    val fontStep: Int,
    val theme: AppTheme,
    val position: ReadingPosition?,
    val days: List<DayRecord>,
    val bestStreak: Int,
    /** `null`: Feld fehlt (Sicherung vor F11), das Limit bleibt unverändert. */
    val limitMinutes: Int? = null,
    val limitMode: LimitMode? = null,
)

/** JSON-Format `dev.soltau.taeglichbrot.backup`, Version 1. Unbekannte Felder werden ignoriert. */
public object BackupCodec {
    public const val FORMAT: String = "dev.soltau.taeglichbrot.backup"
    public const val VERSION: Int = 1
    private const val BOOKS = 66

    /**
     * Obergrenzen für den Import (docs/12-sicherheit.md): Eine echte Sicherung hat pro Tag rund 120 Zeichen, 2 MB
     * reichen also für Jahrzehnte. Größere Dateien, mehr Tage oder unmögliche Werte gelten als beschädigt.
     */
    public const val MAX_CHARS: Int = 2 * 1024 * 1024
    public const val MAX_DAYS: Int = 20_000
    private const val SECONDS_PER_DAY = 86_400

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
        explicitNulls = false
    }

    public fun encode(data: BackupData, timeZone: TimeZone): String = json.encodeToString(
        BackupJson.serializer(),
        BackupJson(
            format = FORMAT,
            version = VERSION,
            platform = backupPlatform,
            exportedAt = data.exportedAt.toOffsetString(timeZone),
            settings = SettingsJson(
                lockEnabled = data.lockEnabled,
                lockedPackages = data.lockedPackages?.sorted(),
                goalMinutes = data.goalMinutes,
                fontStep = data.fontStep,
                themeMode = data.theme.key,
                limitMinutes = data.limitMinutes,
                limitMode = data.limitMode?.key,
            ),
            position = data.position?.let { PositionJson(it.bookId, it.chapter, it.verse, it.completedBibleRounds) },
            days = data.days.sortedBy { it.date }.map {
                DayJson(it.date.toString(), it.goalSeconds, it.readSeconds, it.completedAt?.toOffsetString(timeZone))
            },
            bestStreak = data.bestStreak,
        ),
    )

    /** Prüft alles, bevor etwas verändert wird. Wirft [ImportException]. */
    public fun decode(text: String): BackupData {
        if (text.length > MAX_CHARS) throw ImportException(ImportError.Broken)
        val parsed = guard(if (text.contains(FORMAT)) ImportError.Broken else ImportError.Format) {
            json.decodeFromString(BackupJson.serializer(), text)
        }
        val error = when {
            parsed.format != FORMAT -> ImportError.Format
            parsed.version > VERSION -> ImportError.Version
            else -> null
        }
        if (error != null) throw ImportException(error)
        return guard(ImportError.Broken) { parsed.toData() }
    }

    /** Ungültiges JSON, falsche Werte oder Datumsangaben werden zu [error]. */
    private inline fun <T> guard(error: ImportError, block: () -> T): T = try {
        block()
    } catch (e: IllegalArgumentException) {
        // SerializationException ist eine IllegalArgumentException.
        throw ImportException(error, e)
    }

    private fun BackupJson.toData(): BackupData {
        val s = settings ?: SettingsJson()
        return BackupData(
            exportedAt = exportedAt?.let(::parseInstant) ?: Instant.fromEpochMilliseconds(0),
            lockEnabled = s.lockEnabled,
            lockedPackages = s.lockedPackages?.toSet(),
            goalMinutes = GoalMinutes.sanitize(s.goalMinutes),
            fontStep = FontStep.sanitize(s.fontStep),
            theme = AppTheme.fromKey(s.themeMode),
            position = position?.let {
                require(it.bookId in 1..BOOKS && it.chapter >= 1 && it.verse >= 1)
                ReadingPosition(it.bookId, it.chapter, it.verse, it.completedBibleRounds.coerceAtLeast(0))
            },
            days = days.map {
                require(it.goalSeconds in 1..SECONDS_PER_DAY && it.readSeconds in 0..SECONDS_PER_DAY)
                DayRecord(LocalDate.parse(it.date), it.goalSeconds, it.readSeconds, it.completedAt?.let(::parseInstant))
            }.also { list ->
                require(list.size <= MAX_DAYS)
                require(list.distinctBy { it.date }.size == list.size) { "Datum doppelt" }
            },
            bestStreak = bestStreak.coerceAtLeast(0),
            limitMinutes = s.limitMinutes?.let(LimitMinutes::sanitize),
            limitMode = s.limitMode?.let(LimitMode::fromKey),
        )
    }

    /**
     * ISO 8601 mit Offset wie `2026-11-28T08:15+01:00` oder `2026-11-28T08:15:30Z`. Sekunden und Bruchteile
     * sind optional und werden beim Schreiben weggelassen, wenn sie 0 sind (wie `OffsetDateTime.toString()`,
     * mit dem Android vor dem KMP-Umbau exportiert hat).
     */
    private val offsetDateTime = DateTimeComponents.Format {
        date(LocalDate.Formats.ISO)
        char('T')
        hour()
        char(':')
        minute()
        optional {
            char(':')
            second()
            optional {
                char('.')
                secondFraction(1, 9)
            }
        }
        offset(UtcOffset.Formats.ISO)
    }

    private fun parseInstant(text: String): Instant =
        DateTimeComponents.parse(text, offsetDateTime).toInstantUsingOffset()

    private fun Instant.toOffsetString(timeZone: TimeZone): String {
        val whole = Instant.fromEpochSeconds(epochSeconds)
        return offsetDateTime.format { setDateTimeOffset(whole, timeZone.offsetAt(whole)) }
    }
}

/** `platform` im Export: `android` oder `ios` (docs/03, D73). */
internal expect val backupPlatform: String

/**
 * Export und Import (F09). Der Import prüft die Datei vollständig, bevor er etwas ändert; dann werden die
 * Einstellungen ersetzt (`onboarding_done` bleibt), gesperrte Apps auf installierte gefiltert und die Tage
 * zusammengeführt (docs/03, Import-Regeln).
 */
public class BackupRepository(
    private val settings: SettingsRepository,
    private val progress: ProgressRepository,
    private val installed: InstalledApps,
    private val clock: AppClock,
) {
    public suspend fun export(): String {
        val s = settings.settings.first()
        return BackupCodec.encode(
            BackupData(
                exportedAt = clock.now(),
                lockEnabled = s.lockEnabled,
                // Paketnamen gibt es nur auf Android; ein iOS-Export lässt das Feld weg (docs/03, D73).
                lockedPackages = s.lockedPackages.takeIf { backupPlatform == "android" },
                goalMinutes = s.goalMinutes,
                fontStep = s.fontStep,
                theme = s.theme,
                position = progress.position.first(),
                days = progress.days.first(),
                bestStreak = progress.bestStreak.first(),
                limitMinutes = s.limitMinutes,
                limitMode = s.limitMode,
            ),
            clock.timeZone(),
        )
    }

    /** Dateiname `taeglich-brot-backup-YYYY-MM-DD.json`. */
    public fun fileName(): String = "taeglich-brot-backup-${DayRules.today(clock)}.json"

    /** Nur prüfen, vor dem Bestätigungsdialog. Wirft [ImportException]. */
    public fun check(text: String): BackupData = BackupCodec.decode(text)

    public suspend fun import(data: BackupData): ImportResult {
        val current = settings.settings.first()
        val packages =
            data.lockedPackages?.let { it intersect installed.launchablePackages() } ?: current.lockedPackages
        settings.replace(
            current.copy(
                lockEnabled = data.lockEnabled,
                lockedPackages = packages,
                goalMinutes = data.goalMinutes,
                fontStep = data.fontStep,
                theme = data.theme,
                limitMinutes = data.limitMinutes ?: current.limitMinutes,
                limitMode = data.limitMode ?: current.limitMode,
            ),
        )
        progress.importProgress(data.days, data.position, data.bestStreak, clock.now())
        return ImportResult(days = data.days.size, streak = progress.streak(DayRules.today(clock)).current)
    }
}

@Serializable
private data class BackupJson(
    val format: String? = null,
    val version: Int = 0,
    val platform: String? = null,
    val exportedAt: String? = null,
    val settings: SettingsJson? = null,
    val position: PositionJson? = null,
    val days: List<DayJson> = emptyList(),
    val bestStreak: Int = 0,
)

@Serializable
private data class SettingsJson(
    val lockEnabled: Boolean = true,
    val lockedPackages: List<String>? = null,
    val goalMinutes: Int = GoalMinutes.DEFAULT,
    val fontStep: Int = FontStep.DEFAULT,
    val themeMode: String = "system",
    val limitMinutes: Int? = null,
    val limitMode: String? = null,
)

@Serializable
private data class PositionJson(
    val bookId: Int,
    val chapter: Int,
    val verse: Int = 1,
    val completedBibleRounds: Int = 0,
)

@Serializable
private data class DayJson(
    val date: String,
    val goalSeconds: Int,
    val readSeconds: Int = 0,
    val completedAt: String? = null,
)
