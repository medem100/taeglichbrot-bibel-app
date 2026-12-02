/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.domain

import dev.soltau.taeglichbrot.core.model.ReadingPosition
import kotlinx.datetime.LocalDate

/**
 * Eine Lesesitzung (R05–R06a). Sie beginnt bei `RESUMED` und endet bei `PAUSED`. Ihre Sekunden zählen für den Tag,
 * an dem sie begonnen hat ([day]), gemessen monoton ab [startElapsedMs], höchstens [MAX_SECONDS].
 */
public data class ReadingSession(val day: LocalDate, val startElapsedMs: Long, val persistedSeconds: Int = 0) {
    /** R06a: Gezählte Sekunden bis [nowElapsedMs], höchstens 60 Minuten pro Sitzung. */
    public fun countedSeconds(nowElapsedMs: Long): Int =
        ((nowElapsedMs - startElapsedMs).coerceAtLeast(0) / MS_PER_SECOND).coerceAtMost(MAX_SECONDS.toLong()).toInt()

    /** Sekunden, die seit dem letzten Speichern dazugekommen sind. */
    public fun unsavedSeconds(nowElapsedMs: Long): Int = countedSeconds(nowElapsedMs) - persistedSeconds

    /** Nach dem Speichern: Die bisher gezählten Sekunden gelten als gespeichert. */
    public fun persisted(nowElapsedMs: Long): ReadingSession = copy(persistedSeconds = countedSeconds(nowElapsedMs))

    public companion object {
        /** R06a: Schutz vor einem vergessenen Handy. */
        public const val MAX_SECONDS: Int = 60 * 60

        /** R06a: Gespeichert wird alle 5 Sekunden und bei `PAUSED`. */
        public const val PERSIST_INTERVAL_MS: Long = 5_000

        private const val MS_PER_SECOND = 1_000L
    }
}

/** Lese-Timer und Leseposition (docs/05, R05–R06b, R23–R26). */
public object ReadingRules {
    /** R23: Die Position wird beim Scrollen höchstens einmal pro Sekunde gespeichert. */
    public const val POSITION_THROTTLE_MS: Long = 1_000

    /** R05: Der Timer zählt nur, solange die Lese-Ansicht im Vordergrund ist und der Bildschirm an ist. */
    public fun isCounting(resumed: Boolean, screenOn: Boolean): Boolean = resumed && screenOn

    /** R06a: Alle 5 Sekunden speichern. */
    public fun shouldPersist(lastPersistElapsedMs: Long, nowElapsedMs: Long): Boolean =
        nowElapsedMs - lastPersistElapsedMs >= ReadingSession.PERSIST_INTERVAL_MS

    /** R23: Oberster sichtbarer Vers, gedrosselt auf einmal pro Sekunde. */
    public fun shouldSavePosition(lastSaveElapsedMs: Long?, nowElapsedMs: Long): Boolean =
        lastSaveElapsedMs == null || nowElapsedMs - lastSaveElapsedMs >= POSITION_THROTTLE_MS

    /** R23: Neue Position beim Scrollen im selben Kapitel. */
    public fun scrolledTo(position: ReadingPosition, verse: Int): ReadingPosition {
        require(verse >= 1) { "Vers $verse < 1" }
        return position.copy(verse = verse)
    }

    /**
     * R24/R25: Der Button am Kapitelende führt zum nächsten Kapitel, Vers 1. Nach dem letzten Kapitel eines Buchs
     * folgt Kapitel 1 des nächsten; nach Offenbarung 22 folgt 1. Mose 1 und `completedBibleRounds` steigt um 1.
     *
     * @param chapterCounts Kapitelzahl je Buch in kanonischer Reihenfolge (Index 0 = 1. Mose).
     */
    public fun nextChapter(position: ReadingPosition, chapterCounts: List<Int>): ReadingPosition {
        val chapters = chapterCounts.getOrNull(position.bookId - 1)
        require(chapters != null && position.chapter in 1..chapters) { "Unbekannte Stelle $position" }
        return when {
            position.chapter < chapters -> position.copy(chapter = position.chapter + 1, verse = 1)
            position.bookId < chapterCounts.size -> position.copy(bookId = position.bookId + 1, chapter = 1, verse = 1)
            else -> ReadingPosition.START.copy(completedBibleRounds = position.completedBibleRounds + 1)
        }
    }

    /** R26: Startpunkt ändern. Die Runden bleiben, Serie und gelesene Zeit sind nicht betroffen. */
    public fun changeStart(position: ReadingPosition, bookId: Int, chapter: Int): ReadingPosition =
        position.copy(bookId = bookId, chapter = chapter, verse = 1)
}
