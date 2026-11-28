/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.bible.db

import androidx.room.Dao
import androidx.room.Query

@Dao
internal interface BibleDao {
    @Query("SELECT * FROM book ORDER BY id")
    suspend fun books(): List<BookEntity>

    @Query("SELECT * FROM verse WHERE book_id = :bookId AND chapter = :chapter ORDER BY verse")
    suspend fun chapter(bookId: Int, chapter: Int): List<VerseEntity>

    @Query("SELECT * FROM verse WHERE book_id = :bookId AND chapter = :chapter AND verse = :verse")
    suspend fun verse(bookId: Int, chapter: Int, verse: Int): VerseEntity?

    @Query("SELECT value FROM meta WHERE `key` = :key")
    suspend fun meta(key: String): String?
}
