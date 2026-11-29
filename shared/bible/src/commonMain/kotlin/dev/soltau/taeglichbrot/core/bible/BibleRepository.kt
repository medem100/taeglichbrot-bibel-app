/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.bible

import dev.soltau.taeglichbrot.core.model.Book
import dev.soltau.taeglichbrot.core.model.ChapterRef
import dev.soltau.taeglichbrot.core.model.Verse
import dev.soltau.taeglichbrot.core.model.VerseRef

/** Lesezugriff auf die Lutherbibel 1912 (schreibgeschützt). */
public interface BibleRepository {
    /** Alle 66 Bücher in kanonischer Reihenfolge. */
    public suspend fun books(): List<Book>

    public suspend fun book(id: Int): Book

    /** Alle Verse eines Kapitels in Reihenfolge. */
    public suspend fun chapter(ref: ChapterRef): List<Verse>

    public suspend fun verse(ref: VerseRef): Verse?

    /** Nächstes Kapitel; nach dem letzten Kapitel eines Buchs das erste des nächsten, nach Offenbarung 22 1. Mose 1 (D07). */
    public suspend fun nextChapter(ref: ChapterRef): ChapterRef

    /** Vorheriges Kapitel; vor 1. Mose 1 kommt Offenbarung 22. */
    public suspend fun previousChapter(ref: ChapterRef): ChapterRef

    /** Vers des Tages (F04): `index = epochDay % Listengröße`, Text aus der Datenbank. */
    public suspend fun verseOfTheDay(epochDay: Long): Verse
}
