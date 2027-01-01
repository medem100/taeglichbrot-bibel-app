/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.model

import kotlin.time.Instant
import kotlinx.datetime.LocalDate

/**
 * Ein Kalendertag (docs/03, `day_record`). [goalSeconds] wird beim ersten Zugriff festgeschrieben (R01),
 * [completedAt] beim Erreichen des Ziels gesetzt und danach nie verändert (R02).
 */
public data class DayRecord(
    val date: LocalDate,
    val goalSeconds: Int,
    val readSeconds: Int = 0,
    val completedAt: Instant? = null,
) {
    val isCompleted: Boolean get() = completedAt != null

    /** Noch zu lesende Sekunden bis zum Ziel, nie negativ. */
    val remainingSeconds: Int get() = (goalSeconds - readSeconds).coerceAtLeast(0)
}

/** Leseposition (docs/03, `reading_position`, R23–R26). */
public data class ReadingPosition(
    val bookId: Int,
    val chapter: Int,
    val verse: Int = 1,
    val completedBibleRounds: Int = 0,
) {
    val chapterRef: ChapterRef get() = ChapterRef(bookId, chapter)

    public companion object {
        /** Standard-Start: 1. Mose 1 (D07). */
        public val START: ReadingPosition = ReadingPosition(bookId = 1, chapter = 1)
    }
}

/** Ergebnis der Serienberechnung (R11). */
public data class StreakState(
    /** Geschaffte Tage in der laufenden Serie; Joker-Tage zählen nicht mit. */
    val current: Int,
    val jokerAvailable: Boolean,
    /** Tag, ab dem der Joker wieder bereit ist (`lastJokerDay + 8`), oder `null`, wenn er bereit ist. */
    val jokerAvailableAgainOn: LocalDate?,
    val lastJokerDay: LocalDate?,
) {
    public companion object {
        public val EMPTY: StreakState =
            StreakState(0, jokerAvailable = true, jokerAvailableAgainOn = null, lastJokerDay = null)
    }
}

/** Gerätebezogener Zustand aus DataStore `device_state` (nicht im Backup, nicht im Export, L7). */
public data class DeviceState(
    val disclosureAcceptedAt: Instant? = null,
    val serviceWasEnabled: Boolean = false,
    val pauseUntil: Instant? = null,
    val pauseUsedOn: LocalDate? = null,
    /** Tag, an dem der »Geschafft«-Banner weggetippt wurde; er kommt an diesem Tag nicht wieder (F05). */
    val doneBannerDismissedOn: LocalDate? = null,
    /** Zuletzt offener Onboarding-Schritt 1…6; nach einem Abbruch geht es dort weiter (F01). */
    val onboardingStep: Int = 1,
    /** Runde, in der der Banner an [doneBannerDismissedOn] weggetippt wurde (F11: jede Leserunde zeigt ihn neu). */
    val doneBannerDismissedRound: Int = 0,
    /** Zugestimmte Fassung des Hinweises zur Bedienungshilfe ([DISCLOSURE_WITH_LIMIT] nennt die Zeitmessung). */
    val disclosureVersion: Int = 1,
    val limitUsage: LimitUsage? = null,
) {
    /**
     * F11: Wer nur dem alten Hinweis zugestimmt hat, muss vor dem ersten Limit erneut zustimmen; bis dahin gilt das
     * Limit als aus. Auf iOS gibt es den Hinweis nicht, dort ist [disclosureAcceptedAt] immer `null`.
     */
    val needsLimitConsent: Boolean
        get() = disclosureAcceptedAt != null && disclosureVersion < DISCLOSURE_WITH_LIMIT

    public companion object {
        public const val DISCLOSURE_WITH_LIMIT: Int = 2
    }
}
